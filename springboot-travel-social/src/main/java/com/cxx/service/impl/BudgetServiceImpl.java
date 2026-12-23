package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Attractions;
import com.cxx.entity.Food;
import com.cxx.entity.Hotel;
import com.cxx.entity.TransportFare;
import com.cxx.mapper.AttractionsMapper;
import com.cxx.mapper.FoodMapper;
import com.cxx.mapper.HotelMapper;
import com.cxx.mapper.TransportFareMapper;
import com.cxx.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final AttractionsMapper attractionsMapper;
    private final HotelMapper       hotelMapper;
    private final FoodMapper        foodMapper;
    private final TransportFareMapper transportFareMapper;

    // 全国默认均值（数据库无数据时降级）
    private static final double DEFAULT_TICKET  = 80.0;   // 元/人·景区
    private static final double DEFAULT_HOTEL   = 300.0;  // 元/晚
    private static final double DEFAULT_FOOD    = 120.0;  // 元/人·天
    private static final double DEFAULT_LONG_DIST = 600.0;// 元/人 往返大交通
    private static final double DEFAULT_LOCAL   = 50.0;   // 元/人·天 市内

    // 主题系数（兜底值）
    private static final Map<String, double[]> THEME_FACTORS = new HashMap<>();
    static {
        // [hotelFactor, foodFactor, ticketFactor, miscFactor]
        THEME_FACTORS.put("backpacker", new double[]{0.60, 0.70, 0.80, 0.08});
        THEME_FACTORS.put("couple",     new double[]{1.00, 1.00, 1.00, 0.10});
        THEME_FACTORS.put("family",     new double[]{1.20, 1.20, 1.10, 0.15});
        THEME_FACTORS.put("luxury",     new double[]{3.00, 2.50, 1.50, 0.20});
    }

    @Override
    public Map<String, Object> estimate(String city, int days, int persons, String theme) {
        if (city == null || city.isEmpty()) city = "全国均值";
        if (days    <= 0) days    = 3;
        if (persons <= 0) persons = 2;
        if (theme   == null || theme.isEmpty()) theme = "couple";

        // 取主题系数
        double[] factors = THEME_FACTORS.getOrDefault(theme, THEME_FACTORS.get("couple"));
        double hotelFactor  = factors[0];
        double foodFactor   = factors[1];
        double ticketFactor = factors[2];
        double miscFactor   = factors[3];

        // ===== 1. 景点票价 =====
        List<Attractions> spots = attractionsMapper.selectList(
            new LambdaQueryWrapper<Attractions>()
                .like(Attractions::getProvince, city)
                .or().like(Attractions::getAddress, city)
                .eq(Attractions::getStatus, 0)
                .last("LIMIT 8")
        );
        List<Map<String, Object>> spotList = new ArrayList<>();
        double ticketTotal = 0;
        boolean useDefaultTicket = false;
        if (spots != null && !spots.isEmpty()) {
            for (Attractions s : spots) {
                double p = parsePrice(s.getPrice());
                ticketTotal += p;
                spotList.add(buildSpot(s.getName(), p));
            }
            ticketTotal = Math.round(ticketTotal * ticketFactor * persons);
        } else {
            useDefaultTicket = true;
            ticketTotal = Math.round(DEFAULT_TICKET * ticketFactor * persons * Math.min(days, 4));
            spotList.add(buildSpot("景区门票（全国均值）", DEFAULT_TICKET));
        }

        // ===== 2. 住宿费用 =====
        List<Hotel> hotels = hotelMapper.selectList(
            new LambdaQueryWrapper<Hotel>()
                .like(Hotel::getAddress, city)
                .eq(Hotel::getStatus, 0)
                .last("LIMIT 10")
        );
        int nights = Math.max(days - 1, 1);
        double hotelPerNight;
        boolean useDefaultHotel = false;
        if (hotels != null && !hotels.isEmpty()) {
            double sum = 0;
            int cnt = 0;
            for (Hotel h : hotels) {
                if (h.getPrice() != null && h.getPrice().compareTo(BigDecimal.ZERO) > 0) {
                    sum += h.getPrice().doubleValue();
                    cnt++;
                }
            }
            hotelPerNight = cnt > 0 ? sum / cnt : DEFAULT_HOTEL;
        } else {
            useDefaultHotel = true;
            hotelPerNight = DEFAULT_HOTEL;
        }
        double hotelTotal = Math.round(hotelPerNight * hotelFactor * nights);

        // ===== 3. 餐饮费用 =====
        List<Food> foods = foodMapper.selectList(
            new LambdaQueryWrapper<Food>()
                .like(Food::getLocation, city)
                .eq(Food::getStatus, 0)
                .last("LIMIT 10")
        );
        double foodPerPersonDay;
        boolean useDefaultFood = false;
        if (foods != null && !foods.isEmpty()) {
            double sum = 0;
            int cnt = 0;
            for (Food f : foods) {
                if (f.getPrice() != null && f.getPrice().compareTo(BigDecimal.ZERO) > 0) {
                    sum += f.getPrice().doubleValue();
                    cnt++;
                }
            }
            // 餐厅人均客单价作为每日三餐参考：餐厅价格 × 3 顿，取合理下限 80 元
            double rawPerMeal = cnt > 0 ? sum / cnt : DEFAULT_FOOD / 3;
            foodPerPersonDay = Math.max(rawPerMeal * 2.5, 80.0); // 早+午+晚折算
        } else {
            useDefaultFood = true;
            foodPerPersonDay = DEFAULT_FOOD;
        }
        double foodTotal = Math.round(foodPerPersonDay * foodFactor * days * persons);

        // ===== 4. 交通费用 =====
        List<TransportFare> fares = transportFareMapper.selectList(
            new LambdaQueryWrapper<TransportFare>()
                .eq(TransportFare::getCity, city)
        );
        double longDist = DEFAULT_LONG_DIST;
        double localPerDay = DEFAULT_LOCAL;
        String transportDetail;
        if (fares != null && !fares.isEmpty()) {
            // 优先取 flight 的均价
            OptionalDouble flightAvg = fares.stream()
                .filter(f -> "flight".equals(f.getType()) || "train".equals(f.getType()))
                .mapToDouble(f -> (f.getPriceMin().doubleValue() + f.getPriceMax().doubleValue()) / 2)
                .average();
            if (flightAvg.isPresent()) longDist = flightAvg.getAsDouble();

            OptionalDouble localAvg = fares.stream()
                .filter(f -> "local".equals(f.getType()))
                .mapToDouble(f -> (f.getPriceMin().doubleValue() + f.getPriceMax().doubleValue()) / 2)
                .average();
            if (localAvg.isPresent()) localPerDay = localAvg.getAsDouble();
        }
        double localTransport = Math.round(localPerDay * days * persons);
        double longDistTotal  = Math.round(longDist * persons);
        double transportTotal = localTransport + longDistTotal;
        transportDetail = String.format("市内交通约%.0f元（%.0f元/人/天×%d天×%d人）+ 往返大交通参考%.0f元",
            localTransport, localPerDay, days, persons, longDistTotal);

        // ===== 5. 汇总 =====
        double subTotal = ticketTotal + hotelTotal + foodTotal + transportTotal;
        double misc     = Math.round(subTotal * miscFactor);
        double total    = subTotal + misc;
        double totalPerPerson = Math.round(total / persons);

        // ===== 6. 降级提示标记 =====
        boolean hasFallback = useDefaultTicket || useDefaultHotel || useDefaultFood;

        // ===== 7. 省钱建议 =====
        List<String> savingTips = buildSavingTips(city, theme, hotels, fares);

        // ===== 8. AI 摘要 =====
        String cityLabel = hasFallback ? city + "（部分数据参考全国均值）" : city;
        String themeName = themeLabel(theme);
        String aiSummary = String.format(
            "%s%d天%d人旅行，%s参考预算约%.0f元（人均%.0f元）。" +
            "景点门票%.0f元、住宿%.0f元（%d晚）、餐饮%.0f元、交通%.0f元、其他%.0f元。",
            cityLabel, days, persons, themeName,
            total, totalPerPerson,
            ticketTotal, hotelTotal, nights, foodTotal, transportTotal, misc
        );

        // ===== 9. 组装返回 =====
        Map<String, Object> breakdown = new LinkedHashMap<>();

        Map<String, Object> ticketMap = new LinkedHashMap<>();
        ticketMap.put("label", "景点门票");
        ticketMap.put("totalYuan", (long) ticketTotal);
        ticketMap.put("perPersonYuan", (long) Math.round(ticketTotal / persons));
        ticketMap.put("spots", spotList.stream()
            .map(s -> s.get("name") + "（" + (((double)s.get("price")) == 0 ? "免费" : "¥" + (long)(double)s.get("price") + "元") + "）")
            .collect(Collectors.toList()));
        ticketMap.put("detail", useDefaultTicket ? "参考全国景点均价估算" : city + "主要景区参考价格");
        breakdown.put("tickets", ticketMap);

        Map<String, Object> hotelMap = new LinkedHashMap<>();
        hotelMap.put("label", "住宿费用");
        hotelMap.put("totalYuan", (long) hotelTotal);
        hotelMap.put("perNightYuan", (long) Math.round(hotelPerNight * hotelFactor));
        hotelMap.put("nights", nights);
        hotelMap.put("detail", String.format("按%s酒店均价%.0f元/晚×%d晚估算",
            useDefaultHotel ? "全国均值" : city, hotelPerNight * hotelFactor, nights));
        breakdown.put("hotel", hotelMap);

        Map<String, Object> foodMap = new LinkedHashMap<>();
        foodMap.put("label", "餐饮费用");
        foodMap.put("totalYuan", (long) foodTotal);
        foodMap.put("perPersonPerDayYuan", (long) Math.round(foodPerPersonDay * foodFactor));
        foodMap.put("detail", String.format("按%s餐饮均价%.0f元/人/天估算",
            useDefaultFood ? "全国均值" : city, foodPerPersonDay * foodFactor));
        breakdown.put("food", foodMap);

        Map<String, Object> transMap = new LinkedHashMap<>();
        transMap.put("label", "交通费用");
        transMap.put("totalYuan", (long) transportTotal);
        transMap.put("localTransport", (long) localTransport);
        transMap.put("longDistance", (long) longDistTotal);
        transMap.put("detail", transportDetail);
        breakdown.put("transport", transMap);

        Map<String, Object> miscMap = new LinkedHashMap<>();
        miscMap.put("label", "其他杂费");
        miscMap.put("totalYuan", (long) misc);
        miscMap.put("detail", String.format("购物/纪念品/临时支出，按总费用%.0f%%估算", miscFactor * 100));
        breakdown.put("misc", miscMap);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("city",          city);
        result.put("days",          days);
        result.put("persons",       persons);
        result.put("theme",         theme);
        result.put("breakdown",     breakdown);
        result.put("total",         (long) total);
        result.put("totalPerPerson",(long) totalPerPerson);
        result.put("aiSummary",     aiSummary);
        result.put("savingTips",    savingTips);

        return result;
    }

    // ===== 工具方法 =====

    /** 解析价格字符串：提取第一个数字，"免费"/"0"返回0 */
    private double parsePrice(String price) {
        if (price == null || price.isEmpty()) return DEFAULT_TICKET;
        String p = price.trim();
        if (p.contains("免费") || p.equals("0") || p.equals("¥0")) return 0.0;
        Matcher m = Pattern.compile("(\\d+(\\.\\d+)?)").matcher(p);
        if (m.find()) return Double.parseDouble(m.group(1));
        return DEFAULT_TICKET;
    }

    private Map<String, Object> buildSpot(String name, double price) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("price", price);
        return m;
    }

    private String themeLabel(String theme) {
        switch (theme) {
            case "backpacker": return "背包客";
            case "family":     return "亲子家庭";
            case "luxury":     return "豪华";
            default:           return "情侣/标准";
        }
    }

    private List<String> buildSavingTips(String city, String theme,
                                          List<Hotel> hotels, List<TransportFare> fares) {
        List<String> tips = new ArrayList<>();
        tips.add("提前7天在平台预订酒店可享受更多优惠折扣");
        if (fares != null && fares.stream().anyMatch(f -> "train".equals(f.getType()))) {
            tips.add(city + "有高铁直达，火车票价格比机票更实惠");
        }
        if ("backpacker".equals(theme)) {
            tips.add("青旅/民宿价格更低，推荐使用平台筛选低价住宿");
        } else if ("couple".equals(theme)) {
            tips.add("选择含早餐的酒店套餐，餐饮费可节省约15%");
        } else if ("family".equals(theme)) {
            tips.add("亲子景区多有儿童优惠，提前查询官方票价可节省门票");
        }
        tips.add("使用平台AI行程规划功能，智能推荐性价比最高路线");
        return tips;
    }
}
