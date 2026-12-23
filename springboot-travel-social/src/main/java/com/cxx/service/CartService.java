package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Cart;
import com.cxx.entity.CartItem;

import java.math.BigDecimal;
import java.util.List;

public interface CartService extends IService<Cart> {
    // 根据用户ID获取购物车
    Cart getCartByUserId(Long userId);
    
    // 添加商品到购物车
    void addToCart(Long userId, Long goodsId, Integer quantity);
    
    // 从购物车移除商品
    void removeFromCart(Long userId, Long goodsId);
    
    // 更新购物车商品数量
    void updateCartItemQuantity(Long userId, Long goodsId, Integer quantity);
    
    // 获取购物车商品列表
    List<CartItem> getCartItems(Long userId);
    
    // 清空购物车
    void clearCart(Long userId);
    
    // 使用钱包支付购物车
    boolean payCartWithWallet(Long userId, String orderId);
}