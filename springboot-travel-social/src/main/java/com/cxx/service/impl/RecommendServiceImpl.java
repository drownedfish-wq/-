package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.core.UserCF;
import com.cxx.entity.Blog;
import com.cxx.entity.DesignatedDriver;
import com.cxx.entity.Food;
import com.cxx.entity.Hist;
import com.cxx.entity.Hotel;
import com.cxx.entity.Sheyingshi;
import com.cxx.entity.User;
import com.cxx.mapper.BlogMapper;
import com.cxx.mapper.DesignatedDriverMapper;
import com.cxx.mapper.FoodMapper;
import com.cxx.mapper.HistMapper;
import com.cxx.mapper.HotelMapper;
import com.cxx.mapper.SheyingshiMapper;
import com.cxx.mapper.UserMapper;
import com.cxx.service.BlogService;
import com.cxx.service.RecommendService;
import com.cxx.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 推荐服务实现（个性化推荐 + 周边服务直连）
 */
@Slf4j
@Service
public class RecommendServiceImpl implements RecommendService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BlogMapper blogMapper;
    @Autowired
    private HistMapper histMapper;
    @Autowired
    private BlogService blogService;
    @Autowired
    private UserService userService;
    @Autowired
    private SheyingshiMapper sheyingshiMapper;
    @Autowired
    private DesignatedDriverMapper driverMapper;
    @Autowired
    private HotelMapper hotelMapper;
    @Autowired
    private FoodMapper foodMapper;
    @Override
    public List<Blog> userCfRecommend(int userId) {
        List<Hist> data = histMapper.selectList(null);
        List<Integer> recommendations = UserCF.recommend(userId, data);
        if(recommendations.isEmpty()){
            LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Blog::getType, "游记");
            queryWrapper.eq(Blog::getDeleted, 0);
            List<Blog> list = blogMapper.getBlogsRecommend(blogService.list(queryWrapper).size());
            list.forEach(item -> {
                User user = userService.getById(item.getUserId());
                item.setUsername(user.getUsername());
                item.setAvatar(user.getAvatar());
            });
            return list;
        }
        List<Blog> list = blogMapper.selectBatchIds(recommendations);
        list.forEach(item -> {
            User user = userMapper.selectById(item.getUserId());
            item.setUsername(user.getUsername());
            item.setAvatar(user.getAvatar());
        });
        return list.stream().filter(item->item.getType().equals("游记")).collect(Collectors.toList());
    }

    // ===== 周边服务推荐 =====
    @Override
    public Map<String, Object> getNearbyServices(String city, String types, int limit) {
        Set<String> typeSet = new HashSet<>();
        if (types != null && !types.trim().isEmpty()) {
            for (String t : types.split(",")) { typeSet.add(t.trim().toLowerCase()); }
        }
        List<Map<String, Object>> services = new ArrayList<>();
        int total = 0;

        // photographer
        if (typeSet.contains("photographer")) {
            try {
                LambdaQueryWrapper<Sheyingshi> qw = new LambdaQueryWrapper<>();
                qw.eq(Sheyingshi::getZt, 1).eq(Sheyingshi::getScbz, 0).last("LIMIT " + limit);
                List<Sheyingshi> ps = sheyingshiMapper.selectList(qw);
                List<Map<String, Object>> items = ps.stream().map(s -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("serviceType", "photographer");
                    m.put("id",          s.getId());
                    m.put("sheyingshiId",s.getId());
                    m.put("name",        s.getXm());
                    m.put("avatar",      s.getTx());
                    m.put("level",       s.getJb());
                    m.put("levelLabel",  levelLabel(s.getJb()));
                    m.put("rating",      s.getRating() != null ? s.getRating() : 5.0);
                    m.put("priceDesc",   s.getPriceDesc() != null ? s.getPriceDesc() : "价格面话");
                    m.put("city",        s.getCity() != null ? s.getCity() : "全国");
                    m.put("available",   true);
                    m.put("bookingUrl",  "/followshootpages/follow-shoot-booking?photographerId=" + s.getId());
                    return m;
                }).collect(Collectors.toList());
                if (!items.isEmpty()) {
                    services.add(buildGroup("photographer", "旅行摔影师", items));
                    total += items.size();
                }
            } catch (Exception e) { log.warn("摔影师查询失败", e); }
        }

        // driver
        if (typeSet.contains("driver")) {
            try {
                LambdaQueryWrapper<DesignatedDriver> qw = new LambdaQueryWrapper<>();
                qw.eq(DesignatedDriver::getStatus, 1).last("LIMIT " + limit);
                List<DesignatedDriver> ds = driverMapper.selectList(qw);
                List<Map<String, Object>> items = ds.stream().map(d -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("serviceType", "driver");
                    m.put("id",           d.getId());
                    m.put("driverId",     d.getId());
                    m.put("name",         d.getName());
                    m.put("avatar",       null);
                    m.put("rating",       d.getRating() != null ? d.getRating() : 5.0);
                    m.put("priceDesc",    "按里程计费");
                    m.put("vehicleModel", d.getVehicleModel());
                    m.put("available",    true);
                    m.put("bookingUrl",   "/taxiPages/taxi-home?driverId=" + d.getId());
                    return m;
                }).collect(Collectors.toList());
                if (!items.isEmpty()) {
                    services.add(buildGroup("driver", "代驾司机", items));
                    total += items.size();
                }
            } catch (Exception e) { log.warn("代驾查询失败", e); }
        }

        // hotel
        if (typeSet.contains("hotel")) {
            try {
                LambdaQueryWrapper<Hotel> qw = new LambdaQueryWrapper<>();
                qw.eq(Hotel::getStatus, 0);
                if (city != null && !city.trim().isEmpty()) { qw.like(Hotel::getAddress, city); }
                qw.last("LIMIT " + limit);
                List<Hotel> hs = hotelMapper.selectList(qw);
                List<Map<String, Object>> items = hs.stream().map(h -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("serviceType", "hotel");
                    m.put("id",       h.getId());
                    m.put("hotelId",  h.getId());
                    m.put("name",     h.getName());
                    m.put("star",     h.getStar());
                    m.put("address",  h.getAddress());
                    m.put("priceDesc",h.getPrice() != null ? "¥" + h.getPrice().toPlainString() + "/晚" : "价格面话");
                    m.put("imageUrl", h.getImageUrl());
                    m.put("rating",   4.5);
                    m.put("bookingUrl","/hotelPages/hotel-detail?id=" + h.getId());
                    return m;
                }).collect(Collectors.toList());
                if (!items.isEmpty()) {
                    services.add(buildGroup("hotel", "推荐酒店", items));
                    total += items.size();
                }
            } catch (Exception e) { log.warn("酒店查询失败", e); }
        }

        // food
        if (typeSet.contains("food")) {
            try {
                LambdaQueryWrapper<Food> qw = new LambdaQueryWrapper<>();
                qw.eq(Food::getStatus, 0);
                if (city != null && !city.trim().isEmpty()) { qw.like(Food::getLocation, city); }
                qw.last("LIMIT " + limit);
                List<Food> fs = foodMapper.selectList(qw);
                List<Map<String, Object>> items = fs.stream().map(f -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("serviceType", "food");
                    m.put("id",       f.getId());
                    m.put("foodId",   f.getId());
                    m.put("name",     f.getName());
                    m.put("imageUrl", f.getImage());
                    m.put("rating",   f.getRating() != null ? f.getRating() : 4.5);
                    m.put("priceDesc",f.getPrice() != null ? "人均¥" + f.getPrice().toPlainString() : "价格面话");
                    m.put("location", f.getLocation());
                    m.put("bookingUrl","/foodPages/food-detail?id=" + f.getId());
                    return m;
                }).collect(Collectors.toList());
                if (!items.isEmpty()) {
                    services.add(buildGroup("food", "美食餐厅", items));
                    total += items.size();
                }
            } catch (Exception e) { log.warn("餐厅查询失败", e); }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("services",   services);
        result.put("totalCount", total);
        return result;
    }

    private Map<String, Object> buildGroup(String type, String label, List<Map<String, Object>> items) {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("type",      type);
        g.put("typeLabel", label);
        g.put("items",     items);
        return g;
    }

    private String levelLabel(Integer jb) {
        if (jb == null) return "普通摔影师";
        switch (jb) {
            case 2:  return "高级摔影师";
            case 3:  return "首席摔影师";
            default: return "普通摔影师";
        }
    }
}
