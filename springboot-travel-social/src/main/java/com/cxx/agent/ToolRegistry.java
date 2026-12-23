package com.cxx.agent;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.dto.ChatRequest;
import com.cxx.entity.Attractions;
import com.cxx.entity.Delicacy;
import com.cxx.entity.Food;
import com.cxx.entity.Hotel;
import com.cxx.entity.Route;
import com.cxx.mapper.AttractionsMapper;
import com.cxx.mapper.DelicacyMapper;
import com.cxx.mapper.FoodMapper;
import com.cxx.mapper.HotelMapper;
import com.cxx.mapper.RouteMapper;
import com.cxx.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Agent 工具注册表
 * - getToolDefinitions(): 返回工具 schema，传给 DeepSeek function calling
 * - execute(name, args):  路由到对应 Service 执行，返回 JSON 字符串
 *
 * 工具数量控制在 7 个以内，避免 deepseek-chat 选择困难。
 * 每个工具对应项目里已有的 Controller/Service 能力，不新建业务逻辑。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolRegistry {

    private final BudgetService budgetService;
    private final LocalSpotService localSpotService;
    private final TripContextService tripContextService;
    private final RecommendService recommendService;
    private final UserPreferenceService userPreferenceService;
    private final BlogService blogService;
    private final AttractionsMapper attractionsMapper;   // 景点查询复用现有 Mapper
    private final HotelMapper hotelMapper;               // 酒店（景点同类，直接查表）
    private final RouteMapper routeMapper;               // 精品路线
    private final DelicacyMapper delicacyMapper;         // 地道美食（按省份）
    private final FoodMapper foodMapper;                 // 周边美食（按名称/位置）

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 是否启用「按问题动态裁剪工具清单」。
     * 关闭时退化为全量下发，行为与改造前一致。
     */
    @Value("${agent.dynamic-tools:true}")
    private boolean dynamicTools;

    // ======================== 1. 工具 Schema 定义 ========================

    /** 全量工具清单（兼容旧调用方） */
    public List<ChatRequest.Tool> getToolDefinitions() {
        return getToolDefinitions(null);
    }

    /**
     * 按用户问题动态裁剪的工具清单。
     *
     * <p>工具数量超过 8 个后，deepseek-chat 在「该选哪个」上会明显犹豫，误选率上升。
     * 这里不削减工具总数，而是根据问题里的意图线索只下发相关子集：问题明确指向
     * 「住宿/美食/路线」时，就不必把预算、小众点位等无关工具一起塞给模型。</p>
     *
     * <p>裁剪是保守的：只要问题没有任何可识别意图，或命中类别过多，就退回全量，
     * 宁可让模型多选，也不让它拿不到需要的工具。可通过 agent.dynamic-tools=false 关闭。</p>
     */
    public List<ChatRequest.Tool> getToolDefinitions(String question) {
        List<ChatRequest.Tool> tools = new ArrayList<>();

        // 1) 预算估算
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "estimate_budget",
            "估算旅行预算。当用户提到预算、花费、多少钱、费用、性价比时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"city\":     {\"type\": \"string\", \"description\": \"目的地城市，如 杭州或 成都\"},\n" +
                "    \"days\":     {\"type\": \"integer\", \"description\": \"旅行天数，默认 3\"},\n" +
                "    \"persons\":  {\"type\": \"integer\", \"description\": \"出行人数，默认 2\"},\n" +
                "    \"theme\":    {\"type\": \"string\", \"description\": \"出行主题：couple/family/photography/backpacking，默认 couple\"}\n" +
                "  },\n" +
                "  \"required\": [\"city\"]\n" +
                "}")
        )));

        // 2) 景点查询
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "search_attractions",
            "查询某个省份或城市的景点列表。当用户问哪里好玩、有什么景点、推荐景点时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"keyword\": {\"type\": \"string\", \"description\": \"省份名或景点关键词，如 浙江、西湖、成都\"}\n" +
                "  },\n" +
                "  \"required\": [\"keyword\"]\n" +
                "}")
        )));

        // 3) 小众地点检索
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "search_local_spot",
            "搜索小众、冷门、本地人才知道的旅行地点。当用户提到小众、冷门、人少、避开人流、本地人推荐时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"city\":         {\"type\": \"string\", \"description\": \"城市名\"},\n" +
                "    \"keyword\":      {\"type\": \"string\", \"description\": \"关键词，如 隐秘、拍照、文艺\"},\n" +
                "    \"category\":     {\"type\": \"string\", \"description\": \"分类：景点/美食/店铺/街区\"},\n" +
                "    \"limit\":        {\"type\": \"integer\", \"description\": \"返回数量，默认 5\"}\n" +
                "  },\n" +
                "  \"required\": [\"city\"]\n" +
                "}")
        )));

        // 4) 行程上下文（天气+节假日）
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "get_trip_context",
            "获取某城市某日期的天气、节假日、出行提示。当用户提到具体出行日期、问天气、问节假日安排、问适不适合出行时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"city\":      {\"type\": \"string\", \"description\": \"城市名\"},\n" +
                "    \"startDate\": {\"type\": \"string\", \"description\": \"出行日期 yyyy-MM-dd\"},\n" +
                "    \"days\":      {\"type\": \"integer\", \"description\": \"天数，默认 3\"}\n" +
                "  },\n" +
                "  \"required\": [\"city\", \"startDate\"]\n" +
                "}")
        )));

        // 5) 周边服务（摄影师/酒店/租车等）
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "get_nearby_services",
            "查询目的地的周边服务：摄影师/跟拍、酒店、租车、美食等。当用户提到拍写真、跟拍、住宿、租车、找美食时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"city\":  {\"type\": \"string\", \"description\": \"城市名\"},\n" +
                "    \"types\": {\"type\": \"string\", \"description\": \"服务类型，逗号分隔：photographer,hotel,rental,food\"},\n" +
                "    \"limit\": {\"type\": \"integer\", \"description\": \"每类返回数量，默认 3\"}\n" +
                "  },\n" +
                "  \"required\": [\"city\", \"types\"]\n" +
                "}")
        )));

        // 6) 用户画像
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "get_user_preference",
            "获取当前用户的旅行偏好画像（基于历史行为生成）。当需要个性化推荐、或用户问 根据我的喜好/适合我 时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"userId\": {\"type\": \"integer\", \"description\": \"用户ID\"}\n" +
                "  },\n" +
                "  \"required\": [\"userId\"]\n" +
                "}")
        )));

        // 7) 游记 RAG 检索
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "search_blog_rag",
            "检索本平台真实用户的游记经验。当用户问攻略、经验、真实体验、避坑、别人怎么玩时调用，用于增强回答可信度。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"keywords\": {\"type\": \"array\", \"items\": {\"type\": \"string\"}, \"description\": \"检索关键词列表，如 [\\\"杭州\\\", \\\"亲子\\\"]\"},\n" +
                "    \"limit\":    {\"type\": \"integer\", \"description\": \"返回游记数量，默认 3\"}\n" +
                "  },\n" +
                "  \"required\": [\"keywords\"]\n" +
                "}")
        )));

        // 8) 酒店查询
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "search_hotels",
            "查询目的地的酒店/住宿列表，返回名称、星级、价格、地址。当用户问住哪里、酒店、民宿、住宿推荐时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"keyword\": {\"type\": \"string\", \"description\": \"城市名或酒店关键词，如 杭州、西湖\"},\n" +
                "    \"limit\":   {\"type\": \"integer\", \"description\": \"返回数量，默认 5\"}\n" +
                "  },\n" +
                "  \"required\": [\"keyword\"]\n" +
                "}")
        )));

        // 9) 美食查询
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "search_food",
            "查询某地的特色美食与餐厅。当用户问吃什么、有什么好吃的、小吃、美食推荐、餐厅时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"keyword\": {\"type\": \"string\", \"description\": \"城市/省份名或美食关键词，如 成都、火锅\"},\n" +
                "    \"limit\":   {\"type\": \"integer\", \"description\": \"返回数量，默认 5\"}\n" +
                "  },\n" +
                "  \"required\": [\"keyword\"]\n" +
                "}")
        )));

        // 10) 精品路线查询
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "search_routes",
            "查询平台上已有的精品旅行路线（含天数、价格、亮点）。当用户问有什么路线、几天怎么玩、行程方案、经典玩法时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"keyword\": {\"type\": \"string\", \"description\": \"目的地或路线关键词，如 杭州、云南\"},\n" +
                "    \"days\":    {\"type\": \"integer\", \"description\": \"期望天数，可选，用于排序贴近的路线\"},\n" +
                "    \"limit\":   {\"type\": \"integer\", \"description\": \"返回数量，默认 5\"}\n" +
                "  },\n" +
                "  \"required\": [\"keyword\"]\n" +
                "}")
        )));

        return dynamicTools ? pruneByQuestion(tools, question) : tools;
    }

    // ======================== 1.1 动态工具裁剪 ========================

    /** 意图关键词 → 对应工具名。命中即保留该工具。 */
    private static final Map<String, String[]> INTENT_TOOLS = new LinkedHashMap<String, String[]>() {{
        put("estimate_budget", new String[]{"预算", "花费", "多少钱", "费用", "开销", "贵不贵", "便宜", "性价比", "够不够"});
        put("search_attractions", new String[]{"景点", "好玩", "哪里玩", "必去", "打卡", "门票", "景区", "玩什么"});
        put("search_local_spot", new String[]{"小众", "冷门", "人少", "避开", "本地人", "秘境", "私藏"});
        put("get_trip_context", new String[]{"天气", "下雨", "降温", "穿什么", "适合去", "节假日", "淡季", "旺季"});
        put("get_nearby_services", new String[]{"摄影", "跟拍", "写真", "拍写真", "租车", "用车", "包车"});
        put("get_user_preference", new String[]{"我的喜好", "适合我", "推荐我", "我喜欢", "根据我"});
        put("search_blog_rag", new String[]{"攻略", "经验", "避坑", "游记", "别人", "怎么玩", "注意事项", "真实"});
        put("search_hotels", new String[]{"酒店", "住宿", "住哪", "民宿", "客栈", "宾馆"});
        put("search_food", new String[]{"美食", "吃什么", "小吃", "餐厅", "好吃", "特色菜", "火锅"});
        put("search_routes", new String[]{"路线", "行程", "几天", "玩法", "方案", "规划"});
    }};

    /**
     * 按问题裁剪工具清单。
     * 规则：命中 1~7 个工具时下发「命中工具 + 游记检索兜底」；无命中或命中过多则全量下发。
     */
    private List<ChatRequest.Tool> pruneByQuestion(List<ChatRequest.Tool> all, String question) {
        if (question == null || question.trim().isEmpty()) {
            return all;
        }
        Set<String> hit = new LinkedHashSet<>();
        for (Map.Entry<String, String[]> e : INTENT_TOOLS.entrySet()) {
            for (String kw : e.getValue()) {
                if (question.contains(kw)) {
                    hit.add(e.getKey());
                    break;
                }
            }
        }
        // 无明确意图，或命中太多（说明问题很综合）→ 不裁剪
        if (hit.isEmpty() || hit.size() > 7) {
            return all;
        }
        // 游记检索始终兜底，它承载「真实经验」这一层可信度
        hit.add("search_blog_rag");

        List<ChatRequest.Tool> pruned = new ArrayList<>();
        for (ChatRequest.Tool t : all) {
            if (t.getFunction() != null && hit.contains(t.getFunction().getName())) {
                pruned.add(t);
            }
        }
        if (pruned.isEmpty() || pruned.size() == all.size()) {
            return all;
        }
        log.info("[ToolPrune] 问题命中 {} 类意图，工具由 {} 个裁剪为 {} 个: {}",
                hit.size() - 1, all.size(), pruned.size(), hit);
        return pruned;
    }

    // ======================== 2. 工具执行路由 ========================

    /**
     * 执行工具调用，返回 JSON 字符串（作为 role=tool 消息回灌给模型）
     */
    public String execute(String toolName, Map<String, Object> args) {
        long start = System.currentTimeMillis();
        try {
            Object result;
            switch (toolName) {
                case "estimate_budget":
                    result = budgetService.estimate(
                        str(args, "city", ""),
                        toInt(args.get("days"), 3),
                        toInt(args.get("persons"), 2),
                        str(args, "theme", "couple"));
                    break;

                case "search_attractions": {
                    // 复用 AttractionsController 的逻辑：先按名称模糊查，查不到再按省份
                    String kw = str(args, "keyword", "");
                    LambdaQueryWrapper<Attractions> qw = new LambdaQueryWrapper<>();
                    qw.like(Attractions::getName, kw);
                    qw.eq(Attractions::getStatus, 0);
                    qw.orderByDesc(Attractions::getRate);
                    List<Attractions> list = attractionsMapper.selectList(qw);
                    if (list == null || list.isEmpty()) {
                        // 名称查不到，按省份再查一次
                        qw = new LambdaQueryWrapper<>();
                        qw.eq(Attractions::getProvince, kw);
                        qw.eq(Attractions::getStatus, 0);
                        qw.orderByDesc(Attractions::getRate);
                        list = attractionsMapper.selectList(qw);
                    }
                    result = list != null ? list : Collections.emptyList();
                    break;
                }

                case "search_local_spot":
                    result = localSpotService.search(
                        str(args, "city", null),
                        str(args, "keyword", null),
                        str(args, "category", null),
                        toInt(args.get("limit"), 5),
                        false);
                    break;

                case "get_trip_context":
                    result = tripContextService.getTripContext(
                        str(args, "city", ""),
                        str(args, "startDate", ""),
                        toInt(args.get("days"), 3));
                    break;

                case "get_nearby_services":
                    result = recommendService.getNearbyServices(
                        str(args, "city", null),
                        str(args, "types", ""),
                        toInt(args.get("limit"), 3));
                    break;

                case "get_user_preference":
                    result = userPreferenceService.getPreference(
                        toLong(args.get("userId")), false);
                    break;

                case "search_blog_rag": {
                    List<String> kws = parseKeywordList(args.get("keywords"));
                    result = blogService.searchForRag(kws, 3, toInt(args.get("limit"), 5));
                    break;
                }

                case "search_hotels": {
                    String kw = str(args, "keyword", "");
                    int limit = toInt(args.get("limit"), 5);
                    LambdaQueryWrapper<Hotel> qw = new LambdaQueryWrapper<>();
                    qw.eq(Hotel::getStatus, 0);
                    qw.and(w -> w.like(Hotel::getName, kw).or().like(Hotel::getAddress, kw));
                    qw.orderByDesc(Hotel::getStar).orderByAsc(Hotel::getPrice);
                    qw.last("LIMIT " + Math.max(1, Math.min(limit, 20)));
                    List<Hotel> hotels = hotelMapper.selectList(qw);
                    result = hotels != null ? hotels : Collections.emptyList();
                    break;
                }

                case "search_food": {
                    String kw = str(args, "keyword", "");
                    int limit = toInt(args.get("limit"), 5);
                    // 地道美食按省份/名称匹配，周边美食按名称/位置匹配，两路合并去重
                    Map<Object, Object> merged = new LinkedHashMap<>();

                    LambdaQueryWrapper<Delicacy> dq = new LambdaQueryWrapper<>();
                    dq.and(w -> w.like(Delicacy::getProvince, kw).or().like(Delicacy::getName, kw));
                    dq.last("LIMIT " + Math.max(1, Math.min(limit, 20)));
                    List<Delicacy> delicacies = delicacyMapper.selectList(dq);
                    if (delicacies != null) {
                        for (Delicacy d : delicacies) {
                            merged.put("d" + d.getId(), d);
                        }
                    }

                    LambdaQueryWrapper<Food> fq = new LambdaQueryWrapper<>();
                    fq.eq(Food::getStatus, 0);
                    fq.and(w -> w.like(Food::getName, kw).or().like(Food::getLocation, kw));
                    fq.orderByDesc(Food::getRating);
                    fq.last("LIMIT " + Math.max(1, Math.min(limit, 20)));
                    List<Food> foods = foodMapper.selectList(fq);
                    if (foods != null) {
                        for (Food f : foods) {
                            merged.put("f" + f.getId(), f);
                        }
                    }
                    result = new ArrayList<>(merged.values());
                    break;
                }

                case "search_routes": {
                    String kw = str(args, "keyword", "");
                    int limit = toInt(args.get("limit"), 5);
                    int wantDays = toInt(args.get("days"), 0);
                    LambdaQueryWrapper<Route> qw = new LambdaQueryWrapper<>();
                    qw.eq(Route::getStatus, 0);
                    qw.and(w -> w.like(Route::getDestination, kw).or().like(Route::getTitle, kw));
                    // 用户给了天数时优先贴近的路线，天数差越小越靠前
                    if (wantDays > 0) {
                        qw.last("ORDER BY ABS(IFNULL(days,0) - " + wantDays + ") ASC LIMIT "
                                + Math.max(1, Math.min(limit, 20)));
                    } else {
                        qw.orderByDesc(Route::getCreateTime);
                        qw.last("LIMIT " + Math.max(1, Math.min(limit, 20)));
                    }
                    List<Route> routes = routeMapper.selectList(qw);
                    result = routes != null ? routes : Collections.emptyList();
                    break;
                }

                default:
                    return "{\"error\": \"未知工具: " + toolName + "\"}";
            }

            // 截断过长结果，防止 token 爆炸
            String json = objectMapper.writeValueAsString(result);
            if (json.length() > 2000) {
                json = json.substring(0, 2000) + "...(已截断)";
            }
            log.info("[ToolExec] {} 耗时{}ms 结果长度{}", toolName, System.currentTimeMillis() - start, json.length());
            return json;

        } catch (Exception e) {
            log.error("[ToolExec] {} 执行失败 耗时{}ms", toolName, System.currentTimeMillis() - start, e);
            return "{\"error\": \"" + e.getMessage() + "\"}";
        }
    }

    // ======================== 辅助方法 ========================

    /** 把 JSON Schema 字符串解析成 Map（DeepSeek 需要 JSONObject 形式的 parameters） */
    private Object schema(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("schema 解析失败", e);
        }
    }

    private String str(Map<String, Object> m, String k, String def) {
        Object v = m.get(k);
        return v == null ? def : v.toString();
    }

    private int toInt(Object v, int def) {
        if (v == null) return def;
        try { return ((Number) v).intValue(); }
        catch (Exception e) { try { return Integer.parseInt(v.toString()); }
        catch (Exception ex) { return def; } }
    }

    private long toLong(Object v) {
        if (v == null) return 0L;
        try { return ((Number) v).longValue(); }
        catch (Exception e) { try { return Long.parseLong(v.toString()); }
        catch (Exception ex) { return 0L; } }
    }

    /**
     * 解析 keywords 参数：兼容 List<String>、逗号/空格分隔的字符串、以及缺失/空的情况。
     * 防止 DeepSeek 传参类型不稳定（数组 vs 字符串）时抛 ClassCastException 导致检索失败。
     */
    private List<String> parseKeywordList(Object v) {
        if (v == null) return Collections.emptyList();
        if (v instanceof List) {
            List<String> result = new ArrayList<>();
            for (Object item : (List<?>) v) {
                if (item != null && !item.toString().trim().isEmpty()) {
                    result.add(item.toString().trim());
                }
            }
            return result;
        }
        // 字符串：按逗号/中文逗号/空格拆分
        String s = v.toString().trim();
        if (s.isEmpty()) return Collections.emptyList();
        String[] parts = s.split("[,，\\s]+");
        List<String> result = new ArrayList<>();
        for (String p : parts) {
            if (!p.isEmpty()) result.add(p);
        }
        return result;
    }
}
