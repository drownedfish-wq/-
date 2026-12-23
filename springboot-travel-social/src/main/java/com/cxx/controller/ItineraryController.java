package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Itinerary;
import com.cxx.entity.R;
import com.cxx.mapper.ItineraryMapper;
import com.cxx.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * AI行程管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/itinerary")
@RequiredArgsConstructor
public class ItineraryController {

    private final ItineraryMapper itineraryMapper;

    /**
     * 保存行程
     * @param itinerary 行程信息
     * @return 保存结果
     */
    @PostMapping("/save")
    public R save(@RequestBody Itinerary itinerary) {
        try {
            // 尝试从 token 获取用户ID，若失败则使用请求体中的 userId
            try {
                Long userId = UserHolder.getUser().getId();
                itinerary.setUserId(userId);
            } catch (Exception ignore) {
                // 前端直接传入 userId
            }

            if (itinerary.getUserId() == null) {
                return R.error("用户未登录");
            }

            itinerary.setCreateTime(new Date());

            // 自动生成标题
            if (itinerary.getTitle() == null || itinerary.getTitle().isEmpty()) {
                String dest = itinerary.getDestination() != null ? itinerary.getDestination() : "未知目的地";
                int days = itinerary.getDays() != null ? itinerary.getDays() : 3;
                itinerary.setTitle(dest + " " + days + "天行程");
            }

            int rows = itineraryMapper.insert(itinerary);
            if (rows > 0) {
                log.info("行程保存成功，userId: {}, destination: {}", itinerary.getUserId(), itinerary.getDestination());
                return R.success(Map.of("id", itinerary.getId(), "title", itinerary.getTitle()));
            } else {
                return R.error("保存失败");
            }
        } catch (Exception e) {
            log.error("保存行程失败", e);
            return R.error("保存失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户的行程列表
     * @param userId 用户ID
     * @return 行程列表
     */
    @GetMapping("/list/{userId}")
    public R list(@PathVariable Long userId) {
        try {
            LambdaQueryWrapper<Itinerary> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Itinerary::getUserId, userId)
                   .orderByDesc(Itinerary::getCreateTime);
            List<Itinerary> list = itineraryMapper.selectList(wrapper);
            return R.success(list);
        } catch (Exception e) {
            log.error("查询行程列表失败，userId: {}", userId, e);
            return R.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取行程详情
     * @param id 行程ID
     * @return 行程详情
     */
    @GetMapping("/detail/{id}")
    public R detail(@PathVariable Long id) {
        try {
            Itinerary itinerary = itineraryMapper.selectById(id);
            if (itinerary == null) {
                return R.error("行程不存在");
            }
            return R.success(itinerary);
        } catch (Exception e) {
            log.error("查询行程详情失败，id: {}", id, e);
            return R.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 删除行程
     * @param id 行程ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public R delete(@PathVariable Long id) {
        try {
            int rows = itineraryMapper.deleteById(id);
            return rows > 0 ? R.success("删除成功") : R.error("删除失败");
        } catch (Exception e) {
            log.error("删除行程失败，id: {}", id, e);
            return R.error("删除失败：" + e.getMessage());
        }
    }
}
