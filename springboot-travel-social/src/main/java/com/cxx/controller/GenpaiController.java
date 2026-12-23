package com.cxx.controller;

import com.cxx.entity.GenpaiDingdan;
import com.cxx.entity.R;
import com.cxx.entity.Sheyingshi;
import com.cxx.mapper.SheyingshiMapper;
import com.cxx.service.GenpaiDingdanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 跟拍控制器
 */
@RestController
@RequestMapping("/genpai")
public class GenpaiController {

    @Autowired
    private GenpaiDingdanService genpaiDingdanService;

    @Autowired
    private SheyingshiMapper sheyingshiMapper;

    /**
     * 创建跟拍订单
     * @param genpaiDingdan 订单信息
     * @return 创建结果
     */
    @PostMapping("/createOrder")
    public R createOrder(@RequestBody GenpaiDingdan genpaiDingdan) {
        try {
            // 从本地获取用户ID
            Long userId = com.cxx.utils.UserHolder.getUser().getId();
            genpaiDingdan.setYhId(userId);
            boolean result = genpaiDingdanService.createOrder(genpaiDingdan);
            if (result) {
                return R.success("订单创建成功");
            } else {
                return R.error("订单创建失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("订单创建失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户的订单列表
     * @return 订单列表
     */
    @GetMapping("/getOrders")
    public R getOrders() {
        try {
            Long userId = com.cxx.utils.UserHolder.getUser().getId();
            List<GenpaiDingdan> orders = genpaiDingdanService.getOrdersByUserId(userId);
            return R.success(orders);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取订单列表失败");
        }
    }

    /**
     * 获取订单详情
     * @param orderNo 订单编号
     * @return 订单详情
     */
    @GetMapping("/getOrder")
    public R getOrder(@RequestParam String orderNo) {
        try {
            GenpaiDingdan order = genpaiDingdanService.getOrderByOrderNo(orderNo);
            if (order != null) {
                // 验证订单所有权
                Long userId = com.cxx.utils.UserHolder.getUser().getId();
                if (!order.getYhId().equals(userId)) {
                    return R.error("无权查看此订单");
                }
                return R.success(order);
            } else {
                return R.error("订单不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取订单详情失败");
        }
    }

    /**
     * 支付订单
     * @param orderNo 订单编号
     * @return 支付结果
     */
    @PostMapping("/payOrder")
    public R payOrder(@RequestParam String orderNo) {
        try {
            // 验证订单所有权
            GenpaiDingdan order = genpaiDingdanService.getOrderByOrderNo(orderNo);
            if (order == null) {
                return R.error("订单不存在");
            }
            Long userId = com.cxx.utils.UserHolder.getUser().getId();
            if (!order.getYhId().equals(userId)) {
                return R.error("无权操作此订单");
            }
            boolean result = genpaiDingdanService.payOrder(orderNo);
            if (result) {
                return R.success("支付成功");
            } else {
                return R.error("支付失败：余额不足或订单状态异常");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("支付失败：" + e.getMessage());
        }
    }

    /**
     * 联系摄影师
     * @param orderNo 订单编号
     * @return 联系结果
     */
    @PostMapping("/contactPhotographer")
    public R contactPhotographer(@RequestParam String orderNo) {
        try {
            // 验证订单所有权
            GenpaiDingdan order = genpaiDingdanService.getOrderByOrderNo(orderNo);
            if (order == null) {
                return R.error("订单不存在");
            }
            Long userId = com.cxx.utils.UserHolder.getUser().getId();
            if (!order.getYhId().equals(userId)) {
                return R.error("无权操作此订单");
            }
            // 这里可以实现联系摄影师的逻辑，比如发送消息或生成联系方式
            // 暂时返回成功
            return R.success("正在联系摄影师，请稍候...");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("联系摄影师失败");
        }
    }

    /**
     * 获取在岗的摄影师列表
     * @return 摄影师列表
     */
    @GetMapping("/getPhotographers")
    public R getPhotographers() {
        try {
            List<Sheyingshi> photographers = sheyingshiMapper.selectOnDuty();
            return R.success(photographers);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取摄影师列表失败");
        }
    }

    /**
     * 删除订单
     * @param orderNo 订单编号
     * @return 删除结果
     */
    @PostMapping("/deleteOrder")
    public R deleteOrder(@RequestParam String orderNo) {
        try {
            // 验证订单所有权
            GenpaiDingdan order = genpaiDingdanService.getOrderByOrderNo(orderNo);
            if (order == null) {
                return R.error("订单不存在");
            }
            Long userId = com.cxx.utils.UserHolder.getUser().getId();
            if (!order.getYhId().equals(userId)) {
                return R.error("无权操作此订单");
            }
            boolean result = genpaiDingdanService.deleteOrder(orderNo);
            if (result) {
                return R.success("订单删除成功");
            } else {
                return R.error("订单删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("订单删除失败：" + e.getMessage());
        }
    }
}