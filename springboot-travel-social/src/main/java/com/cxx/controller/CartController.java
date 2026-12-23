package com.cxx.controller;

import com.cxx.dto.CartDTO;
import com.cxx.entity.Cart;
import com.cxx.entity.CartItem;
import com.cxx.entity.R;
import com.cxx.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 根据用户ID获取购物车
     */
    @GetMapping("/getCartByUserId/{userId}")
    public R getCartByUserId(@PathVariable Long userId) {
        Cart cart = cartService.getCartByUserId(userId);
        return R.success(cart);
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/addToCart")
    public R addToCart(@RequestBody CartDTO cartDTO) {
        try {
            cartService.addToCart(cartDTO.getUserId(), cartDTO.getGoodsId(), cartDTO.getQuantity());
            return R.success("添加成功");
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }

    /**
     * 从购物车移除商品
     */
    @DeleteMapping("/removeFromCart")
    public R removeFromCart(@RequestParam Long userId, @RequestParam Long goodsId) {
        cartService.removeFromCart(userId, goodsId);
        return R.success("移除成功");
    }
    /**
     * 更新购物车商品数量
     */
    @PutMapping("/updateQuantity")
    public R updateCartItemQuantity(@RequestBody CartDTO cartDTO) {
        cartService.updateCartItemQuantity(cartDTO.getUserId(), cartDTO.getGoodsId(), cartDTO.getQuantity());
        return R.success("更新成功");
    }

    /**
     * 获取购物车商品列表
     */
    @GetMapping("/getCartItems/{userId}")
    public R getCartItems(@PathVariable Long userId) {
        List<CartItem> cartItems = cartService.getCartItems(userId);
        return R.success(cartItems);
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clearCart/{userId}")
    public R clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return R.success("清空成功");
    }

    /**
     * 使用钱包支付购物车
     */
    @PostMapping("/payWithWallet")
    public R payWithWallet(@RequestParam Long userId, @RequestParam String orderId) {
        try {
            boolean result = cartService.payCartWithWallet(userId, orderId);
            if (result) {
                return R.success("支付成功");
            } else {
                return R.error("支付失败，可能原因：购物车为空、余额不足或钱包禁用");
            }
        } catch (Exception e) {
            return R.error("支付异常：" + e.getMessage());
        }
    }
}