package com.cxx.controller;

import com.cxx.entity.DesignatedDriver;
import com.cxx.entity.R;
import com.cxx.service.DesignatedDriverService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 代驾司机控制器
 */
@RestController
@RequestMapping("/designated-driver")
@Slf4j
public class DesignatedDriverController {
    @Resource
    private DesignatedDriverService designatedDriverService;

    /**
     * 添加代驾司机
     */
    @PostMapping
    public R addDriver(@RequestBody DesignatedDriver driver) {
        log.info("添加代驾司机: {}", driver);
        boolean success = designatedDriverService.save(driver);
        return success ? R.success("添加成功") : R.error("添加失败");
    }

    /**
     * 更新代驾司机信息
     */
    @PutMapping
    public R updateDriver(@RequestBody DesignatedDriver driver) {
        log.info("更新代驾司机: {}", driver);
        boolean success = designatedDriverService.updateById(driver);
        return success ? R.success("更新成功") : R.error("更新失败");
    }

    /**
     * 删除代驾司机
     */
    @DeleteMapping("/{id}")
    public R deleteDriver(@PathVariable Long id) {
        log.info("删除代驾司机: {}", id);
        boolean success = designatedDriverService.removeById(id);
        return success ? R.success("删除成功") : R.error("删除失败");
    }

    /**
     * 根据ID获取代驾司机
     */
    @GetMapping("/{id}")
    public R getDriverById(@PathVariable Long id) {
        log.info("获取代驾司机: {}", id);
        DesignatedDriver driver = designatedDriverService.getById(id);
        return R.success(driver);
    }

    /**
     * 获取所有可用的代驾司机
     */
    @GetMapping("/available")
    public R getAvailableDrivers() {
        log.info("获取可用代驾司机列表");
        // 这里可以根据实际需求添加查询条件，比如按距离排序等
        return R.success(designatedDriverService.list(null));
    }
}