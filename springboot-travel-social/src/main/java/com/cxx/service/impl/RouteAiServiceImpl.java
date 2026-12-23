package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.dto.RouteGenerateRequest;
import com.cxx.entity.Attractions;
import com.cxx.entity.Food;
import com.cxx.entity.Hotel;
import com.cxx.entity.Route;
import com.cxx.mapper.AttractionsMapper;
import com.cxx.mapper.FoodMapper;
import com.cxx.mapper.HotelMapper;
import com.cxx.mapper.RouteMapper;
import com.cxx.service.DeepSeekService;
import com.cxx.service.RouteAiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RouteAiServiceImpl implements RouteAiService {

    private final RouteMapper routeMapper;
    private final HotelMapper hotelMapper;
    private final FoodMapper foodMapper;
    private final AttractionsMapper attractionsMapper;
    private final DeepSeekService deepSeekService;
    private final ObjectMapper objectMapper;

    @Override
    public Map<String, Object> generateRoutes(RouteGenerateRequest request) {
        String destination = normalizeDestination(request);
        int days = request.getDays() != null && request.getDays() > 0 ? request.getDays() : 3;
        int count = request.getCount() != null && request.getCount() > 0 ? request.getCount() : 3;
        Long sessionId = request.getSessionId() != null ? request.getSessionId() : System.currentTimeMillis();

        List<Hotel> hotels = queryHotels(destination, Math.max(count, 3));
        List<Food> foods = queryFoods(destination, Math.max(count * 2, 6));
        List<Attractions> pois = queryPois(destination, Math.max(days * 2, 6));

        List<Map<String, Object>> routes = tryGenerateByAi(request, destination, days, count, hotels, foods, pois);
        if (routes.isEmpty()) {
            routes = buildFallbackRoutes(request, destination, days, count, hotels, foods, pois);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("sessionId", sessionId);
        data.put("source", "ai");
        data.put("hitLocal", !hotels.isEmpty() || !foods.isEmpty() || !pois.isEmpty());
        data.put("routes", routes);
        return data;
    }

    @Override
    public Map<String, Object> batchCreateByAI(Long userId, Long sessionId, List<Map<String, Object>> routes) {
        List<Long> routeIds = new ArrayList<>();
        if (routes == null || routes.isEmpty()) {
            Map<String, Object> empty = new LinkedHashMap<>();
            empty.put("sessionId", sessionId);
            empty.put("routeIds", routeIds);
            empty.put("count", 0);
            return empty;
        }

        for (Map<String, Object> draft : routes) {
            Route route = toRouteEntity(draft, sessionId);
            Route existed = findByRequestKey(route.getRequestKey());
            if (existed != null) {
                routeIds.add(existed.getId());
                continue;
            }
            routeMapper.insert(route);
            routeIds.add(route.getId());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("userId", userId);
        result.put("sessionId", sessionId);
        result.put("routeIds", routeIds);
        result.put("count", routeIds.size());
        return result;
    }

    private Route findByRequestKey(String requestKey) {
        if (requestKey == null || requestKey.isEmpty()) return null;
        LambdaQueryWrapper<Route> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Route::getRequestKey, requestKey).last("limit 1");
        return routeMapper.selectOne(wrapper);
    }

    private Route toRouteEntity(Map<String, Object> draft, Long sessionId) {
        Route route = new Route();
        route.setTitle(str(draft.get("title"), "AI智能路线"));
        route.setDestination(str(draft.get("destination"), ""));
        route.setDays(toInt(draft.get("days"), 3));
        route.setNights(toInt(draft.get("nights"), Math.max(route.getDays() - 1, 1)));
        route.setTravelType(str(firstNonNull(draft.get("travelType"), draft.get("travel_type")), "自由行"));
        route.setType(str(draft.get("type"), "AI推荐"));
        route.setImage(str(draft.get("image"), ""));
        route.setPrice(toBigDecimal(draft.get("price"), BigDecimal.ZERO));
        route.setFeatures(toJsonString(draft.get("features"), List.of()));
        route.setHighlights(toJsonString(draft.get("highlights"), List.of()));
        route.setItinerary(toJsonString(draft.get("itinerary"), List.of()));
        route.setCost(toJsonString(draft.get("cost"), Map.of()));
        route.setNotice(toJsonString(draft.get("notice"), List.of()));
        route.setSource(str(draft.get("source"), "ai"));
        route.setCreatedBy(str(draft.get("createdBy"), "ai"));
        route.setTags(toJsonString(draft.get("tags"), draft.get("features")));
        route.setRouteDetail(toJsonString(firstNonNull(draft.get("routeDetail"), draft.get("route_detail")), Map.of()));
        route.setRelatedFoodIds(toJsonString(firstNonNull(draft.get("relatedFoodIds"), draft.get("related_food_ids")), List.of()));
        route.setRelatedHotelIds(toJsonString(firstNonNull(draft.get("relatedHotelIds"), draft.get("related_hotel_ids")), List.of()));
        route.setRelatedPoiIds(toJsonString(firstNonNull(draft.get("relatedPoiIds"), draft.get("related_poi_ids")), List.of()));
        route.setAiSessionId(sessionId);
        route.setRequestKey(buildRequestKey(route.getTitle(), route.getDestination(), route.getDays(), sessionId));
        route.setStatus(0);
        route.setCreateTime(new Date());
        route.setUpdateTime(new Date());
        return route;
    }

    private List<Map<String, Object>> tryGenerateByAi(RouteGenerateRequest request, String destination, int days, int count,
                                                      List<Hotel> hotels, List<Food> foods, List<Attractions> pois) {
        try {
            String systemPrompt = "你是旅游路线规划助手。必须严格输出JSON，不要输出markdown，不要输出解释。";
            String prompt = buildAiPrompt(request, destination, days, count, hotels, foods, pois);
            String raw = deepSeekService.chat(systemPrompt, prompt);
            String json = extractJson(raw);
            if (json == null || json.isEmpty()) return List.of();

            Map<String, Object> root = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
            Object routesObj = root.get("routes");
            if (!(routesObj instanceof List)) return List.of();

            List<Map<String, Object>> routes = new ArrayList<>();
            for (Object item : (List<?>) routesObj) {
                if (item instanceof Map) {
                    Map<String, Object> normalized = normalizeRouteDraft((Map<String, Object>) item, destination, days, hotels, foods, pois);
                    routes.add(normalized);
                }
            }
            return routes;
        } catch (Exception e) {
            log.warn("generate route by ai failed, fallback to local template", e);
            return List.of();
        }
    }

    private String buildAiPrompt(RouteGenerateRequest request, String destination, int days, int count,
                                 List<Hotel> hotels, List<Food> foods, List<Attractions> pois) {
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("destination", destination);
        context.put("days", days);
        context.put("count", count);
        context.put("budget", request.getBudget());
        context.put("preferences", request.getPreferences());
        context.put("question", request.getQuestion());
        context.put("hotels", hotels.stream().limit(5).map(h -> Map.of(
                "id", h.getId(),
                "name", h.getName(),
                "price", h.getPrice(),
                "address", h.getAddress()
        )).collect(Collectors.toList()));
        context.put("foods", foods.stream().limit(8).map(f -> Map.of(
                "id", f.getId(),
                "name", f.getName(),
                "price", f.getPrice(),
                "location", f.getLocation()
        )).collect(Collectors.toList()));
        context.put("pois", pois.stream().limit(8).map(p -> Map.of(
                "id", p.getId(),
                "name", p.getName(),
                "price", p.getPrice(),
                "address", p.getAddress()
        )).collect(Collectors.toList()));

        return "基于以下本地数据生成旅游路线，输出格式必须是 {\"routes\":[...]}。\n"
                + "每条路线必须包含字段：title,destination,days,nights,travelType,type,price,image,features,highlights,itinerary,cost,notice,relatedFoodIds,relatedHotelIds,relatedPoiIds,routeDetail。\n"
                + "routeDetail 内必须包含 dayPlans 数组。优先使用本地数据中的 id。\n"
                + "本地数据如下：\n" + toJsonString(context, Map.of());
    }

    private List<Map<String, Object>> buildFallbackRoutes(RouteGenerateRequest request, String destination, int days, int count,
                                                          List<Hotel> hotels, List<Food> foods, List<Attractions> pois) {
        List<Map<String, Object>> routes = new ArrayList<>();
        List<String> preferences = request.getPreferences() != null ? request.getPreferences() : List.of();
        String featureA = preferences.isEmpty() ? "轻松游" : preferences.get(0);
        String featureB = preferences.size() > 1 ? preferences.get(1) : "本地体验";

        for (int i = 0; i < count; i++) {
            List<Attractions> poiSlice = sliceLoop(pois, i, Math.min(days + 1, Math.max(pois.size(), 1)));
            List<Food> foodSlice = sliceLoop(foods, i, Math.min(days + 2, Math.max(foods.size(), 1)));
            List<Hotel> hotelSlice = sliceLoop(hotels, i, Math.min(2, Math.max(hotels.size(), 1)));

            Map<String, Object> route = new LinkedHashMap<>();
            route.put("title", destination + days + "日" + featureA + "路线" + (count > 1 ? " " + (i + 1) : ""));
            route.put("destination", destination);
            route.put("days", days);
            route.put("nights", Math.max(days - 1, 1));
            route.put("travelType", "自由行");
            route.put("type", "AI推荐");
            route.put("image", firstImage(poiSlice, hotelSlice, foodSlice));
            route.put("price", estimatePrice(days, hotelSlice, foodSlice));
            route.put("features", List.of(featureA, featureB, "本地数据驱动"));
            route.put("highlights", poiSlice.stream().map(Attractions::getName).filter(Objects::nonNull).limit(3).collect(Collectors.toList()));
            route.put("itinerary", buildItinerarySummary(days, poiSlice, foodSlice, hotelSlice));
            route.put("cost", buildCost(days, hotelSlice, foodSlice));
            route.put("notice", List.of("热门资源建议提前预订", "路线可在详情页继续AI深度规划"));
            route.put("relatedFoodIds", foodSlice.stream().map(Food::getId).filter(Objects::nonNull).collect(Collectors.toList()));
            route.put("relatedHotelIds", hotelSlice.stream().map(Hotel::getId).filter(Objects::nonNull).collect(Collectors.toList()));
            route.put("relatedPoiIds", poiSlice.stream().map(Attractions::getId).filter(Objects::nonNull).collect(Collectors.toList()));
            route.put("routeDetail", buildRouteDetail(days, poiSlice, foodSlice, hotelSlice));
            route.put("source", "ai");
            route.put("createdBy", "ai");
            route.put("tags", List.of(featureA, featureB));
            routes.add(normalizeRouteDraft(route, destination, days, hotels, foods, pois));
        }
        return routes;
    }

    private Map<String, Object> normalizeRouteDraft(Map<String, Object> route, String destination, int days,
                                                    List<Hotel> hotels, List<Food> foods, List<Attractions> pois) {
        Map<String, Object> normalized = new LinkedHashMap<>(route);
        normalized.putIfAbsent("title", destination + days + "日AI路线");
        normalized.putIfAbsent("destination", destination);
        normalized.putIfAbsent("days", days);
        normalized.putIfAbsent("nights", Math.max(days - 1, 1));
        normalized.putIfAbsent("travelType", "自由行");
        normalized.putIfAbsent("type", "AI推荐");
        normalized.putIfAbsent("price", estimatePrice(days, hotels, foods));
        normalized.putIfAbsent("image", firstImage(pois, hotels, foods));
        normalized.putIfAbsent("features", List.of("AI推荐", "本地数据驱动"));
        normalized.putIfAbsent("highlights", pois.stream().map(Attractions::getName).filter(Objects::nonNull).limit(3).collect(Collectors.toList()));
        normalized.putIfAbsent("itinerary", buildItinerarySummary(days, pois, foods, hotels));
        normalized.putIfAbsent("cost", buildCost(days, hotels, foods));
        normalized.putIfAbsent("notice", List.of("路线由AI生成，可继续深度规划"));
        normalized.putIfAbsent("relatedFoodIds", foods.stream().map(Food::getId).filter(Objects::nonNull).limit(4).collect(Collectors.toList()));
        normalized.putIfAbsent("relatedHotelIds", hotels.stream().map(Hotel::getId).filter(Objects::nonNull).limit(3).collect(Collectors.toList()));
        normalized.putIfAbsent("relatedPoiIds", pois.stream().map(Attractions::getId).filter(Objects::nonNull).limit(6).collect(Collectors.toList()));
        normalized.putIfAbsent("routeDetail", buildRouteDetail(days, pois, foods, hotels));
        normalized.putIfAbsent("source", "ai");
        normalized.putIfAbsent("createdBy", "ai");
        normalized.putIfAbsent("tags", normalized.get("features"));
        return normalized;
    }

    private Map<String, Object> buildRouteDetail(int days, List<Attractions> pois, List<Food> foods, List<Hotel> hotels) {
        List<Map<String, Object>> dayPlans = new ArrayList<>();
        for (int day = 1; day <= days; day++) {
            List<Map<String, Object>> items = new ArrayList<>();
            Attractions poiA = pois.isEmpty() ? null : pois.get((day - 1) % pois.size());
            Attractions poiB = pois.size() > 1 ? pois.get(day % pois.size()) : poiA;
            Food food = foods.isEmpty() ? null : foods.get((day - 1) % foods.size());
            Hotel hotel = hotels.isEmpty() ? null : hotels.get((day - 1) % hotels.size());

            if (poiA != null) {
                items.add(buildPlanItem("09:00", "poi", poiA.getId(), poiA.getName(), poiA.getAddress()));
            }
            if (food != null) {
                items.add(buildPlanItem("12:00", "food", food.getId(), food.getName(), food.getLocation()));
            }
            if (poiB != null) {
                items.add(buildPlanItem("15:00", "poi", poiB.getId(), poiB.getName(), poiB.getAddress()));
            }
            if (hotel != null) {
                items.add(buildPlanItem("19:00", "hotel", hotel.getId(), hotel.getName(), hotel.getAddress()));
            }

            Map<String, Object> dayPlan = new LinkedHashMap<>();
            dayPlan.put("day", day);
            dayPlan.put("items", items);
            dayPlans.add(dayPlan);
        }
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("dayPlans", dayPlans);
        return detail;
    }

    private Map<String, Object> buildPlanItem(String time, String type, Long refId, String name, String address) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("time", time);
        item.put("type", type);
        item.put("refId", refId);
        item.put("name", name);
        item.put("address", address);
        return item;
    }

    private List<String> buildItinerarySummary(int days, List<Attractions> pois, List<Food> foods, List<Hotel> hotels) {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            String poiName = !pois.isEmpty() ? str(pois.get(i % pois.size()).getName(), "景点漫游") : "城市漫游";
            String foodName = !foods.isEmpty() ? str(foods.get(i % foods.size()).getName(), "本地美食") : "特色美食";
            String hotelName = !hotels.isEmpty() ? str(hotels.get(i % hotels.size()).getName(), "舒适住宿") : "舒适住宿";
            list.add("第" + (i + 1) + "天：" + poiName + " - " + foodName + " - " + hotelName);
        }
        return list;
    }

    private Map<String, Object> buildCost(int days, List<Hotel> hotels, List<Food> foods) {
        BigDecimal hotelPrice = hotels.stream()
                .map(Hotel::getPrice).filter(Objects::nonNull)
                .findFirst().orElse(BigDecimal.valueOf(300));
        BigDecimal foodPrice = foods.stream()
                .map(Food::getPrice).filter(Objects::nonNull)
                .findFirst().orElse(BigDecimal.valueOf(80));
        Map<String, Object> cost = new LinkedHashMap<>();
        cost.put("交通", 200 + days * 50);
        cost.put("住宿", hotelPrice.multiply(BigDecimal.valueOf(Math.max(days - 1, 1))));
        cost.put("餐饮", foodPrice.multiply(BigDecimal.valueOf(days * 2L)));
        cost.put("门票", days * 100);
        return cost;
    }

    private BigDecimal estimatePrice(int days, List<Hotel> hotels, List<Food> foods) {
        BigDecimal hotelPrice = hotels.stream().map(Hotel::getPrice).filter(Objects::nonNull)
                .findFirst().orElse(BigDecimal.valueOf(300));
        BigDecimal foodPrice = foods.stream().map(Food::getPrice).filter(Objects::nonNull)
                .findFirst().orElse(BigDecimal.valueOf(80));
        return hotelPrice.multiply(BigDecimal.valueOf(Math.max(days - 1, 1)))
                .add(foodPrice.multiply(BigDecimal.valueOf(days * 2L)))
                .add(BigDecimal.valueOf(days * 150L));
    }

    private String firstImage(List<Attractions> pois, List<Hotel> hotels, List<Food> foods) {
        for (Attractions poi : pois) {
            if (poi != null && poi.getImage() != null && !poi.getImage().isEmpty()) return poi.getImage();
        }
        for (Hotel hotel : hotels) {
            if (hotel != null && hotel.getImageUrl() != null && !hotel.getImageUrl().isEmpty()) return hotel.getImageUrl();
        }
        for (Food food : foods) {
            if (food != null && food.getImage() != null && !food.getImage().isEmpty()) return food.getImage();
        }
        return "";
    }

    private String normalizeDestination(RouteGenerateRequest request) {
        if (request.getDestination() != null && !request.getDestination().trim().isEmpty()) {
            return request.getDestination().trim();
        }
        String question = request.getQuestion() != null ? request.getQuestion() : "";
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("([\\u4e00-\\u9fa5]{2,8})(?:市|州|县|区|景区|古镇)?").matcher(question);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "热门目的地";
    }

    private List<Hotel> queryHotels(String destination, int limit) {
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hotel::getStatus, 0);
        if (destination != null && !destination.isEmpty()) {
            wrapper.like(Hotel::getAddress, destination);
        }
        wrapper.last("limit " + limit);
        return hotelMapper.selectList(wrapper);
    }

    private List<Food> queryFoods(String destination, int limit) {
        LambdaQueryWrapper<Food> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Food::getStatus, 0);
        if (destination != null && !destination.isEmpty()) {
            wrapper.like(Food::getLocation, destination);
        }
        wrapper.last("limit " + limit);
        return foodMapper.selectList(wrapper);
    }

    private List<Attractions> queryPois(String destination, int limit) {
        LambdaQueryWrapper<Attractions> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attractions::getStatus, 0);
        if (destination != null && !destination.isEmpty()) {
            wrapper.and(q -> q.like(Attractions::getProvince, destination)
                    .or().like(Attractions::getAddress, destination)
                    .or().like(Attractions::getName, destination));
        }
        wrapper.last("limit " + limit);
        return attractionsMapper.selectList(wrapper);
    }

    private <T> List<T> sliceLoop(List<T> list, int start, int size) {
        if (list == null || list.isEmpty() || size <= 0) return List.of();
        List<T> result = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            result.add(list.get((start + i) % list.size()));
        }
        return result;
    }

    private String extractJson(String raw) {
        if (raw == null) return null;
        String text = raw.trim();
        if (text.startsWith("```")) {
            text = text.replaceAll("^```json", "").replaceAll("^```", "").replaceAll("```$", "").trim();
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return null;
    }

    private Object firstNonNull(Object a, Object b) {
        return a != null ? a : b;
    }

    private String toJsonString(Object value, Object fallback) {
        try {
            return objectMapper.writeValueAsString(value != null ? value : fallback);
        } catch (Exception e) {
            try {
                return objectMapper.writeValueAsString(fallback);
            } catch (Exception ex) {
                return "[]";
            }
        }
    }

    private String str(Object value, String def) {
        return value == null ? def : String.valueOf(value);
    }

    private int toInt(Object value, int def) {
        if (value == null) return def;
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return def;
        }
    }

    private BigDecimal toBigDecimal(Object value, BigDecimal def) {
        if (value == null) return def;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (Exception e) {
            return def;
        }
    }

    private String buildRequestKey(String title, String destination, Integer days, Long sessionId) {
        String raw = String.join("|",
                str(title, ""),
                str(destination, ""),
                String.valueOf(days != null ? days : 0),
                String.valueOf(sessionId != null ? sessionId : 0L));
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(raw.hashCode());
        }
    }
}
