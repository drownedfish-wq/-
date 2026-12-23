package com.cxx.controller;

import com.cxx.entity.Insurance;
import com.cxx.entity.InsuranceOrder;
import com.cxx.entity.R;
import com.cxx.service.InsuranceService;
import com.cxx.service.InsuranceOrderService;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/insurance")
@Api("保险服务")
public class InsuranceController {

    @Autowired
    private InsuranceService insuranceService;

    @Autowired
    private InsuranceOrderService insuranceOrderService;

    /**
     * 获取所有有效保险列表
     */
    @GetMapping("/list")
    @ApiOperation(value = "获取保险列表", response = Insurance.class)
    public R getInsuranceList() {
        try {
            List<Insurance> insuranceList = insuranceService.getAllValidInsurances();
            return R.success(insuranceList);
        } catch (Exception e) {
            return R.error("获取保险列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID获取保险详情
     */
    @GetMapping("/detail/{id}")
    @ApiOperation(value = "获取保险详情", response = Insurance.class)
    public R getInsuranceDetail(@PathVariable("id") Long id) {
        try {
            if (id == null) {
                return R.error("保险ID不能为空");
            }
            Insurance insurance = insuranceService.getInsuranceById(id);
            return R.success(insurance);
        } catch (Exception e) {
            return R.error("获取保险详情失败：" + e.getMessage());
        }
    }

    /**
     * 购买保险（适配实体时间格式）
     */
    @PostMapping("/buy")
    @ApiOperation(value = "购买保险", response = InsuranceOrder.class)
    public R buyInsurance(@RequestBody InsuranceOrderRequest request) {
        try {
            InsuranceOrder order = insuranceOrderService.createInsuranceOrder(
                    request.getUserId(),
                    request.getInsuranceId(),
                    request.getStartTime(),
                    request.getEndTime()
            );
            return R.success("保险购买成功"); // 返回格式化后的订单信息
        } catch (RuntimeException e) {
            return R.error(e.getMessage()); // 业务异常返回具体提示
        } catch (Exception e) {
            return R.error("购买保险异常：" + e.getMessage());
        }
    }

    /**
     * 获取我的保险订单列表
     */
    @GetMapping("/order/list")
    @ApiOperation(value = "获取保险订单列表", response = InsuranceOrder.class)
    public R getInsuranceOrderList(@RequestParam("userId") Long userId) {
        try {
            if (userId == null) {
                return R.error("用户ID不能为空");
            }
            List<InsuranceOrder> orderList = insuranceOrderService.getInsuranceOrdersByUserId(userId);
            return R.success(orderList);
        } catch (Exception e) {
            return R.error("获取保险订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取保险订单详情
     */
    @GetMapping("/order/detail/{id}")
    @ApiOperation(value = "获取保险订单详情", response = InsuranceOrder.class)
    public R getInsuranceOrderDetail(@PathVariable("id") Long id) {
        try {
            if (id == null) {
                return R.error("订单ID不能为空");
            }
            InsuranceOrder order = insuranceOrderService.getInsuranceOrderById(id);
            return R.success(order);
        } catch (Exception e) {
            return R.error("获取保险订单详情失败：" + e.getMessage());
        }
    }

    /**
     * 内部静态类：购买保险请求参数（适配实体时间格式）
     */
    public static class InsuranceOrderRequest {
        private Long userId;
        private Long insuranceId;

        // 严格匹配实体的时间格式化规则（GMT时区，带Z）
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "GMT")
        private Date startTime;

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "GMT")
        private Date endTime;

        // Getters & Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public Long getInsuranceId() { return insuranceId; }
        public void setInsuranceId(Long insuranceId) { this.insuranceId = insuranceId; }
        public Date getStartTime() { return startTime; }
        public void setStartTime(Date startTime) { this.startTime = startTime; }
        public Date getEndTime() { return endTime; }
        public void setEndTime(Date endTime) { this.endTime = endTime; }
    }
}