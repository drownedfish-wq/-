package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Food;
import com.cxx.entity.R;
import com.cxx.mapper.FoodMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/food")
@Api("美食服务")
public class FoodController {

    @Autowired
    private FoodMapper foodMapper;

    /**
     * 获取所有美食分类
     * （对应food-list.vue中的分类标签）
     */
    @GetMapping("/getCategories")
    @ApiOperation(value = "获取美食分类列表", response = String.class)
    public R getCategories() {
        // 定义美食分类列表（与food-list.vue中的categories数据对应）
        List<String> categories = new ArrayList<>();
        categories.add("全部");
        categories.add("地方特色");
        categories.add("小吃美食");
        categories.add("海鲜料理");
        categories.add("甜品饮品");
        categories.add("素食料理");
        categories.add("异国风味");
        return R.success(categories);
    }

    /**
     * 根据分类查询美食列表
     * （对应food-list.vue中的分类筛选）
     */
    @GetMapping("/getFoodByCategory")
    @ApiOperation(value = "根据分类查询美食列表", response = Food.class)
    public R getFoodByCategory(
            @RequestParam(value = "category", defaultValue = "全部") String category,  // 美食分类
            @RequestParam(value = "keyword", required = false) String keyword       // 搜索关键词
    ) {
        // 构建查询条件
        LambdaQueryWrapper<Food> queryWrapper = new LambdaQueryWrapper<>();

        // 只查询有效状态的美食
        queryWrapper.eq(Food::getStatus, 0);

        // 根据分类筛选（"全部"时不筛选）
        if (!"全部".equals(category)) {
            queryWrapper.eq(Food::getCategory, category);
        }

        // 根据关键词搜索（名称或描述）
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                    .like(Food::getName, keyword)
                    .or().like(Food::getDescription, keyword)
            );
        }

        // 按评分降序排序
        queryWrapper.orderByDesc(Food::getRating);

        // 执行查询
        List<Food> foodList = foodMapper.selectList(queryWrapper);

        // 统一返回R对象
        return R.success(foodList);
    }

    /**
     * 根据ID查询美食详情
     * （对应food-detail.vue页面）
     */
    @GetMapping("/detail/{id}")
    @ApiOperation(value = "获取美食详情", response = Food.class)
    public R getFoodDetail(@PathVariable("id") Long id) {
        Food food = foodMapper.selectById(id);
        
        // 构建返回数据，适配前端需求
        Map<String, Object> result = new HashMap<>();
        if (food != null) {
            result.put("id", food.getId());
            result.put("name", food.getName());
            result.put("rating", food.getRating());
            result.put("reviewCount", (int) (Math.random() * 1000) + 100); // 模拟评价数量
            result.put("location", food.getLocation());
            result.put("avgPrice", food.getPrice());
            result.put("description", food.getDescription());
            result.put("category", food.getCategory());
            result.put("status", food.getStatus());
            result.put("createTime", food.getCreateTime());
            result.put("updateTime", food.getUpdateTime());
            
            // 处理图片（转换为数组格式）
            List<String> imageUrls = new ArrayList<>();
            if (food.getImage() != null && !food.getImage().isEmpty()) {
                imageUrls.add(food.getImage());
            }
            if (food.getDisplayImage() != null && !food.getDisplayImage().isEmpty() && !imageUrls.contains(food.getDisplayImage())) {
                imageUrls.add(food.getDisplayImage());
            }
            // 如果没有图片，添加默认图片
            if (imageUrls.isEmpty()) {
                imageUrls.add("/static/images/food-default.png");
            }
            result.put("images", imageUrls);
            
            // 模拟标签数据
            List<String> tags = new ArrayList<>();
            tags.add(food.getCategory());
            tags.add("人气推荐");
            tags.add("好评如潮");
            tags.add("性价比高");
            result.put("tags", tags);
            
            // 模拟营业时间
            result.put("businessHours", "09:00-22:00");
            
            // 模拟推荐菜品
            List<Map<String, Object>> recommendedDishes = new ArrayList<>();
            for (int i = 1; i <= 3; i++) {
                Map<String, Object> dish = new HashMap<>();
                dish.put("id", i);
                dish.put("name", "推荐菜品" + i);
                dish.put("price", new BigDecimal(Math.random() * 100 + 20).setScale(2, BigDecimal.ROUND_HALF_UP));
                dish.put("image", "/static/images/dish" + i + ".png");
                recommendedDishes.add(dish);
            }
            result.put("recommendedDishes", recommendedDishes);
            
            // 模拟用户评价
            List<Map<String, Object>> reviews = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                Map<String, Object> review = new HashMap<>();
                review.put("id", i);
                review.put("userName", "用户" + i);
                review.put("userAvatar", "/static/images/avatar" + i + ".png");
                review.put("rating", new BigDecimal(Math.random() * 1 + 4).setScale(1, BigDecimal.ROUND_HALF_UP));
                review.put("content", "这是一条好评，食物非常美味，服务态度很好，环境也不错。");
                review.put("createTime", new Date());
                
                // 模拟评价图片
                List<String> reviewImages = new ArrayList<>();
                for (int j = 1; j <= 2; j++) {
                    reviewImages.add("/static/images/review" + j + ".png");
                }
                review.put("images", reviewImages);
                
                reviews.add(review);
            }
            result.put("reviews", reviews);
        }
        
        return R.success(result);
    }

}