package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Attractions;
import com.cxx.entity.R;
import com.cxx.mapper.AttractionsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 目的地/景点列表控制器
 * 入口：GET /destination/list
 *
 * 补齐前端 aiChat.vue 的景点推荐兜底分支（此前后端缺失，调用返回 404）。
 * 复用 Attractions 表数据，返回前端期望的字段结构。
 *
 * 前端期望返回：
 *   { code, msg, data: { list: [ { destinationName, type, destinationImg, destinationDesc, score, price, destinationId } ] } }
 */
@Slf4j
@RestController
@RequestMapping("/destination")
@RequiredArgsConstructor
public class DestinationController {

    private final AttractionsMapper attractionsMapper;

    @GetMapping("/list")
    public R list(@RequestParam(required = false) String keyword,
                  @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            int limit = (pageSize == null || pageSize <= 0) ? 10 : Math.min(pageSize, 50);

            LambdaQueryWrapper<Attractions> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Attractions::getStatus, 0)
                    .orderByDesc(Attractions::getRate);
            if (keyword != null && !keyword.trim().isEmpty()) {
                wrapper.and(q -> q.like(Attractions::getName, keyword.trim())
                        .or().like(Attractions::getProvince, keyword.trim())
                        .or().like(Attractions::getAddress, keyword.trim()));
            }
            wrapper.last("limit " + limit);

            List<Attractions> attractions = attractionsMapper.selectList(wrapper);

            List<Map<String, Object>> list = new ArrayList<>();
            if (attractions != null) {
                for (Attractions a : attractions) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("destinationId", a.getId());
                    item.put("destinationName", a.getName());
                    item.put("type", "景点");
                    item.put("destinationImg", a.getImage());
                    item.put("destinationDesc", a.getIntroduce());
                    item.put("score", a.getRate() != null ? a.getRate().doubleValue() : 4.5);
                    item.put("price", a.getPrice() != null ? a.getPrice() : "待确认");
                    list.add(item);
                }
            }

            Map<String, Object> data = new HashMap<>();
            data.put("list", list);
            data.put("total", list.size());
            return R.success(data);
        } catch (Exception e) {
            log.error("查询目的地列表失败", e);
            return R.error("查询目的地列表失败：" + e.getMessage());
        }
    }
}
