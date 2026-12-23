package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.dto.RouteBatchCreateRequest;
import com.cxx.entity.Attractions;
import com.cxx.entity.Food;
import com.cxx.entity.Hotel;
import com.cxx.entity.R;
import com.cxx.entity.Route;
import com.cxx.mapper.AttractionsMapper;
import com.cxx.mapper.FoodMapper;
import com.cxx.mapper.HotelMapper;
import com.cxx.mapper.RouteMapper;
import com.cxx.service.RouteAiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/route")
@Api("Route service")
public class RouteController {

    @Autowired
    private RouteMapper routeMapper;
    @Autowired
    private RouteAiService routeAiService;
    @Autowired
    private HotelMapper hotelMapper;
    @Autowired
    private FoodMapper foodMapper;
    @Autowired
    private AttractionsMapper attractionsMapper;
    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/getCategories")
    @ApiOperation(value = "Get route categories")
    public R getCategories() {
        LambdaQueryWrapper<Route> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(Route::getType).eq(Route::getStatus, 0).groupBy(Route::getType);

        List<Route> routeList = routeMapper.selectList(queryWrapper);
        List<String> categoryList = new ArrayList<>();
        categoryList.add("全部");

        for (Route route : routeList) {
            if (route.getType() != null && !route.getType().isEmpty()) {
                categoryList.add(route.getType());
            }
        }
        return R.success(categoryList);
    }

    @GetMapping("/getRouteList")
    @ApiOperation(value = "Get route list", response = Route.class)
    public R getRouteList(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize
    ) {
        LambdaQueryWrapper<Route> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Route::getStatus, 0);

        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(wrapper -> wrapper.like(Route::getTitle, keyword).or().like(Route::getDestination, keyword));
        }

        if (category != null && !category.isEmpty() && !"全部".equals(category)) {
            queryWrapper.eq(Route::getType, category);
        }

        List<Route> routeList = routeMapper.selectList(queryWrapper);
        for (Route route : routeList) {
            if (route.getFeatures() == null || route.getFeatures().isEmpty()) {
                route.setFeatures("[]");
            }
        }

        long total = routeList.size();
        int startIndex = Math.max((page - 1) * pageSize, 0);
        int endIndex = Math.min(startIndex + pageSize, routeList.size());
        List<Route> pagedList = startIndex < routeList.size() ? routeList.subList(startIndex, endIndex) : Collections.emptyList();

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", pagedList);
        resultMap.put("total", total);
        resultMap.put("page", page);
        resultMap.put("pageSize", pageSize);

        return R.success(resultMap);
    }

    @GetMapping("/search")
    @ApiOperation(value = "Search local routes")
    public R searchRoutes(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "destination", required = false) String destination,
            @RequestParam(value = "days", required = false) Integer days,
            @RequestParam(value = "limit", defaultValue = "5") Integer limit
    ) {
        LambdaQueryWrapper<Route> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Route::getStatus, 0);

        if (destination != null && !destination.trim().isEmpty()) {
            wrapper.like(Route::getDestination, destination.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(Route::getTitle, kw).or().like(Route::getDestination, kw));
        }
        if (days != null && days > 0) {
            wrapper.eq(Route::getDays, days);
        }
        wrapper.last("limit " + Math.max(1, Math.min(limit, 20)));

        List<Route> routes = routeMapper.selectList(wrapper);
        for (Route route : routes) {
            if (route.getFeatures() == null || route.getFeatures().isEmpty()) {
                route.setFeatures("[]");
            }
        }
        return R.success(routes);
    }

    @GetMapping("/detail/{id}")
    @ApiOperation(value = "Get route detail", response = Route.class)
    public R getRouteDetail(@PathVariable("id") Long id) {
        Route route = routeMapper.selectById(id);
        if (route == null || route.getStatus() != 0) {
            return R.error("Route not found");
        }

        Map<String, Object> routeData = objectMapper.convertValue(route, new TypeReference<Map<String, Object>>() {});

        List<Long> hotelIds = parseIdList(route.getRelatedHotelIds());
        if (hotelIds.isEmpty()) {
            hotelIds = parseIdListFromRouteDetail(route.getRouteDetail(), "relatedHotelIds");
        }

        List<Long> foodIds = parseIdList(route.getRelatedFoodIds());
        if (foodIds.isEmpty()) {
            foodIds = parseIdListFromRouteDetail(route.getRouteDetail(), "relatedFoodIds");
        }

        List<Long> poiIds = parseIdList(route.getRelatedPoiIds());
        if (poiIds.isEmpty()) {
            poiIds = parseIdListFromRouteDetail(route.getRouteDetail(), "relatedPoiIds");
        }

        routeData.put("relatedHotels", queryHotelsByIds(hotelIds));
        routeData.put("relatedFoods", queryFoodsByIds(foodIds));
        routeData.put("relatedPois", queryPoisByIds(poiIds));

        return R.success(routeData);
    }

    @PostMapping("/batchCreateByAI")
    @ApiOperation(value = "Batch create routes by AI")
    public R batchCreateByAI(@RequestBody RouteBatchCreateRequest request) {
        if (request == null || request.getRoutes() == null || request.getRoutes().isEmpty()) {
            return R.error("routes cannot be empty");
        }
        return R.success(routeAiService.batchCreateByAI(
                request.getUserId(),
                request.getSessionId(),
                request.getRoutes()
        ));
    }

    private List<Long> parseIdList(String json) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            List<?> raw = objectMapper.readValue(json, new TypeReference<List<?>>() {});
            List<Long> ids = new ArrayList<>();
            for (Object item : raw) {
                if (item == null) continue;
                if (item instanceof Number) {
                    ids.add(((Number) item).longValue());
                } else {
                    String text = item.toString().trim();
                    if (!text.isEmpty()) {
                        ids.add(Long.parseLong(text));
                    }
                }
            }
            return ids;
        } catch (Exception ignore) {
            return Collections.emptyList();
        }
    }

    private List<Long> parseIdListFromRouteDetail(String routeDetailJson, String key) {
        if (routeDetailJson == null || routeDetailJson.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            Map<String, Object> detail = objectMapper.readValue(routeDetailJson, new TypeReference<Map<String, Object>>() {});
            Object ids = detail.get(key);
            if (ids == null) {
                return Collections.emptyList();
            }
            String json = objectMapper.writeValueAsString(ids);
            return parseIdList(json);
        } catch (Exception ignore) {
            return Collections.emptyList();
        }
    }

    private List<Hotel> queryHotelsByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Hotel::getId, ids).eq(Hotel::getStatus, 0);
        List<Hotel> list = hotelMapper.selectList(wrapper);
        Map<Long, Hotel> map = list.stream().filter(Objects::nonNull)
                .collect(Collectors.toMap(Hotel::getId, h -> h, (a, b) -> a, LinkedHashMap::new));
        List<Hotel> ordered = new ArrayList<>();
        for (Long id : ids) {
            Hotel hotel = map.get(id);
            if (hotel != null) ordered.add(hotel);
        }
        return ordered;
    }

    private List<Food> queryFoodsByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        LambdaQueryWrapper<Food> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Food::getId, ids).eq(Food::getStatus, 0);
        List<Food> list = foodMapper.selectList(wrapper);
        Map<Long, Food> map = list.stream().filter(Objects::nonNull)
                .collect(Collectors.toMap(Food::getId, f -> f, (a, b) -> a, LinkedHashMap::new));
        List<Food> ordered = new ArrayList<>();
        for (Long id : ids) {
            Food food = map.get(id);
            if (food != null) ordered.add(food);
        }
        return ordered;
    }

    private List<Attractions> queryPoisByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        LambdaQueryWrapper<Attractions> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Attractions::getId, ids).eq(Attractions::getStatus, 0);
        List<Attractions> list = attractionsMapper.selectList(wrapper);
        Map<Long, Attractions> map = list.stream().filter(Objects::nonNull)
                .collect(Collectors.toMap(Attractions::getId, p -> p, (a, b) -> a, LinkedHashMap::new));
        List<Attractions> ordered = new ArrayList<>();
        for (Long id : ids) {
            Attractions poi = map.get(id);
            if (poi != null) ordered.add(poi);
        }
        return ordered;
    }
}
