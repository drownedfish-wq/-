package com.cxx.controller;

import com.cxx.dto.TaxiOrderCreateDTO;
import com.cxx.entity.R;
import com.cxx.entity.TaxiOrder;
import com.cxx.entity.Wallet;
import com.cxx.service.TaxiOrderService;
import com.cxx.service.WalletService;
import com.cxx.utils.UserHolder;
import com.cxx.vo.TaxiOrderVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 打车订单控制器
 */
@RestController
@RequestMapping("/api/taxi/order")
public class TaxiOrderController {

    @Resource
    private TaxiOrderService taxiOrderService;

    @Resource
    private WalletService walletService;

    /**
     * 创建打车订单
     */
    @PostMapping("/create")
    public R createOrder(@RequestBody TaxiOrderCreateDTO dto) {
        try {
            if (UserHolder.getUser() == null) {
                return R.error("用户未登录");
            }
            Long userId = UserHolder.getUser().getId();
            TaxiOrder taxiOrder = taxiOrderService.createOrder(userId, dto);
            return R.success(taxiOrder);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("创建订单失败");
        }
    }

    /**
     * 获取用户的订单列表
     */
    @GetMapping("/list")
    public R getOrders() {
        try {
            if (UserHolder.getUser() == null) {
                return R.error("用户未登录");
            }
            Long userId = UserHolder.getUser().getId();
            List<TaxiOrderVO> orders = taxiOrderService.getOrdersByUserId(userId);
            return R.success(orders);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取订单列表失败");
        }
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/detail/{id}")
    public R getOrderDetail(@PathVariable Long id) {
        try {
            if (UserHolder.getUser() == null) {
                return R.error("用户未登录");
            }
            Long userId = UserHolder.getUser().getId();
            TaxiOrderVO orderVO = taxiOrderService.getOrderById(id);
            if (orderVO != null && !orderVO.getUserId().equals(userId)) {
                return R.error("无权访问该订单");
            }
            return R.success(orderVO);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取订单详情失败");
        }
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel/{id}")
    public R cancelOrder(@PathVariable Long id) {
        try {
            if (UserHolder.getUser() == null) {
                return R.error("用户未登录");
            }
            Long userId = UserHolder.getUser().getId();
            boolean result = taxiOrderService.cancelOrder(id, userId);
            return R.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("取消订单失败");
        }
    }

    /**
     * 确认到达
     */
    @PostMapping({"/confirm/{id}", "/confirm-arrival"})
    public R confirmArrival(@PathVariable(required = false) Long id, 
                           @RequestParam(required = false) Long orderId,
                           @RequestBody(required = false) Map<String, Object> requestBody) {
        try {
            if (UserHolder.getUser() == null) {
                return R.error("用户未登录");
            }
            Long userId = UserHolder.getUser().getId();
            // 优先级：路径参数id > 查询参数orderId > 请求体orderId
            Long targetId = id;
            if (targetId == null) {
                targetId = orderId;
            }
            if (targetId == null && requestBody != null) {
                Object orderIdObj = requestBody.get("orderId");
                if (orderIdObj != null) {
                    if (orderIdObj instanceof Number) {
                        targetId = ((Number) orderIdObj).longValue();
                    } else if (orderIdObj instanceof String) {
                        try {
                            targetId = Long.parseLong((String) orderIdObj);
                        } catch (NumberFormatException e) {
                            // 忽略格式错误
                        }
                    }
                }
            }
            if (targetId == null) {
                return R.error("订单ID不能为空");
            }
            boolean result = taxiOrderService.confirmArrival(targetId, userId);
            return R.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("确认到达失败");
        }
    }
    
    /**
     * 快速更新状态到行程中（用于测试和紧急情况）
     */
    @PostMapping("/quick-status/{id}")
    public R quickStatusUpdate(@PathVariable Long id) {
        try {
            if (UserHolder.getUser() == null) {
                return R.error("用户未登录");
            }
            Long userId = UserHolder.getUser().getId();
            TaxiOrder taxiOrder = taxiOrderService.getById(id);
            if (taxiOrder == null) {
                return R.error("订单不存在");
            }
            if (!taxiOrder.getUserId().equals(userId)) {
                return R.error("无权操作该订单");
            }
            // 直接更新状态为行程中
            boolean result = taxiOrderService.updateOrderStatus(id, 3);
            return R.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("状态更新失败");
        }
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/delete/{id}")
    public R deleteOrder(@PathVariable Long id) {
        try {
            if (UserHolder.getUser() == null) {
                return R.error("用户未登录");
            }
            Long userId = UserHolder.getUser().getId();
            boolean result = taxiOrderService.deleteOrder(id, userId);
            return R.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("删除订单失败");
        }
    }

    /**
     * 查询钱包余额
     */
    @GetMapping("/wallet/balance")
    public R getWalletBalance() {
        try {
            if (UserHolder.getUser() == null) {
                return R.error("用户未登录");
            }
            Long userId = UserHolder.getUser().getId();
            Wallet wallet = walletService.getWalletByUserId(userId);
            return R.success(wallet.getBalance());
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("查询钱包余额失败");
        }
    }
}