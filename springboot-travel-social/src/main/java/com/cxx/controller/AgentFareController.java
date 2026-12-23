package com.cxx.controller;

import com.cxx.entity.Fare;
import com.cxx.entity.FareOrder;
import com.cxx.entity.R;
import com.cxx.service.FareOrderService;
import com.cxx.service.FareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Agent 车票/订单控制器
 * 入口：/api/agent/tools/*
 *
 *   - fare/search              车票查询（复用 FareService）
 *   - fare/create-pending-order 创建待支付车票订单（status=0）
 *   - order/prepare-action      订单动作预生成（返回带二次确认标记的 action）
 *
 * 关键设计：下单/支付/退款属高风险操作，返回的 action 必须带
 * requiresUserConfirmation=true，由前端 agentActionService 弹窗确认后再执行。
 */
@Slf4j
@RestController
@RequestMapping("/api/agent/tools")
@RequiredArgsConstructor
public class AgentFareController {

    private final FareService fareService;
    private final FareOrderService fareOrderService;

    /** 车票查询：POST /api/agent/tools/fare/search */
    @PostMapping("/fare/search")
    public R searchFare(@RequestBody Map<String, Object> req) {
        try {
            String departureCity = strVal(req, "departureCity");
            String arrivalCity = strVal(req, "arrivalCity");
            if (departureCity == null || departureCity.trim().isEmpty()
                    || arrivalCity == null || arrivalCity.trim().isEmpty()) {
                return R.error("出发城市和到达城市不能为空");
            }

            List<Fare> fares = fareService.getFareByCities(departureCity.trim(), arrivalCity.trim());

            Map<String, Object> data = new HashMap<>();
            data.put("fares", fares);
            data.put("count", fares != null ? fares.size() : 0);
            return R.success(data);
        } catch (Exception e) {
            log.error("车票查询失败", e);
            return R.error("车票查询失败：" + e.getMessage());
        }
    }

    /** 创建待支付车票订单：POST /api/agent/tools/fare/create-pending-order */
    @PostMapping("/fare/create-pending-order")
    public R createPendingOrder(@RequestBody Map<String, Object> req) {
        try {
            Long userId = parseLong(strVal(req, "userId"));
            Long fareId = parseLong(strVal(req, "fareId"));
            if (userId == null || fareId == null) {
                return R.error("缺少 userId 或 fareId");
            }

            Fare fare = fareService.getById(fareId);
            if (fare == null) {
                return R.error("车票不存在");
            }

            FareOrder order = new FareOrder();
            order.setUserId(userId);
            order.setFareId(fareId);
            order.setDepartureCity(fare.getDepartureCity());
            order.setArrivalCity(fare.getArrivalCity());
            order.setTrainNumber(fare.getTrainNumber());
            order.setDepartureTime(fare.getDepartureTime());
            order.setArrivalTime(fare.getArrivalTime());
            order.setPrice(fare.getPrice());
            order.setSeatType(fare.getSeatType());
            order.setRemainingSeats(fare.getRemainingSeats());
            order.setFareType(fare.getFareType());
            order.setStatus(0);   // 0 = 未支付（待支付）
            order.setCreateTime(new Date());
            order.setUpdateTime(new Date());

            FareOrder created = fareOrderService.createOrder(order);

            // 返回待支付订单 + 二次确认标记（前端确认后才真正支付）
            Map<String, Object> data = new HashMap<>();
            data.put("order", created);
            data.put("action", buildAction("confirm_pay_order", "fare", created.getId(), "支付车票订单"));
            return R.success(data);
        } catch (Exception e) {
            log.error("创建待支付订单失败", e);
            return R.error("创建订单失败：" + e.getMessage());
        }
    }

    /** 订单动作预生成：POST /api/agent/tools/order/prepare-action */
    @PostMapping("/order/prepare-action")
    public R prepareAction(@RequestBody Map<String, Object> req) {
        try {
            Long orderId = parseLong(strVal(req, "orderId"));
            String actionType = strVal(req, "actionType");
            if (orderId == null || actionType == null || actionType.trim().isEmpty()) {
                return R.error("缺少 orderId 或 actionType");
            }

            // 根据动作类型生成 action（统一带二次确认标记）
            Map<String, Object> action;
            switch (actionType) {
                case "pay":
                    action = buildAction("confirm_pay_order", "fare", orderId, "支付订单");
                    break;
                case "cancel":
                    action = buildAction("confirm_cancel_order", "fare", orderId, "取消订单");
                    break;
                case "refund":
                    action = buildAction("confirm_refund_order", "fare", orderId, "退款");
                    break;
                default:
                    return R.error("不支持的动作类型：" + actionType);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("action", action);
            return R.success(data);
        } catch (Exception e) {
            log.error("订单动作预生成失败", e);
            return R.error("生成动作失败：" + e.getMessage());
        }
    }

    // ==================== 辅助方法 ====================

    /** 构建带二次确认标记的 action（供前端 agentActionService 执行） */
    private Map<String, Object> buildAction(String type, String orderType, Long orderId, String label) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("orderId", orderId);
        payload.put("orderType", orderType);
        payload.put("requiresUserConfirmation", true);   // 高风险操作必须二次确认
        payload.put("autoExecute", false);

        Map<String, Object> action = new HashMap<>();
        action.put("type", type);
        action.put("label", label);
        action.put("payload", payload);
        return action;
    }

    private String strVal(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : v.toString();
    }

    private Long parseLong(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return null; }
    }
}
