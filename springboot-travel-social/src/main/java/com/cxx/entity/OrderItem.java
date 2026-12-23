package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单商品实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long orderId; // 关联订单ID
    private Long goodsId; // 商品ID
    private String goodsName; // 商品名称
    private String goodsImage; // 商品图片
    private Double price; // 商品单价
    private Integer quantity; // 商品数量
}