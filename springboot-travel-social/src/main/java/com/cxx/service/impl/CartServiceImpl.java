package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Address;
import com.cxx.entity.Cart;
import com.cxx.entity.CartItem;
import com.cxx.entity.Goods;
import com.cxx.entity.OrderItem;
import com.cxx.entity.Orders;
import com.cxx.entity.R;
import com.cxx.mapper.CartMapper;
import com.cxx.mapper.CartItemMapper;
import com.cxx.service.CartService;
import com.cxx.service.AddressService;
import com.cxx.service.GoodsService;
import com.cxx.service.OrderService;
import com.cxx.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList; // 新增：导入ArrayList（Java8必备）
import java.util.List;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private WalletService walletService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private AddressService addressService;

    @Override
    public Cart getCartByUserId(Long userId) {
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId);
        return cartMapper.selectOne(queryWrapper);
    }

    @Override
    @Transactional
    public void addToCart(Long userId, Long goodsId, Integer quantity) {
        // 1. 获取或创建购物车
        Cart cart = getCartByUserId(userId);
        if (cart == null) {
            cart = Cart.builder()
                    .userId(userId)
                    .totalCount(0)
                    .totalPrice(0)
                    .build();
            cartMapper.insert(cart);
        }

        // 2. 检查商品是否存在
        Goods goods = goodsService.getById(goodsId);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }

        // 3. 检查购物车中是否已存在该商品
        LambdaQueryWrapper<CartItem> itemQueryWrapper = new LambdaQueryWrapper<>();
        itemQueryWrapper.eq(CartItem::getCartId, cart.getId())
                .eq(CartItem::getGoodsId, goodsId);
        CartItem existingItem = cartItemMapper.selectOne(itemQueryWrapper);

        if (existingItem != null) {
            // 4. 已存在，更新数量
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            cartItemMapper.updateById(existingItem);
        } else {
            // 5. 不存在，创建新的购物车商品项
            CartItem cartItem = CartItem.builder()
                    .cartId(cart.getId())
                    .goodsId(goodsId)
                    .quantity(quantity)
                    .price(goods.getPrice())
                    .goodsName(goods.getGoodsDesc())
                    .goodsImage(goods.getImage())
                    .build();
            cartItemMapper.insert(cartItem);
        }

        // 6. 更新购物车总数量和总价格
        updateCartSummary(cart.getId());
    }

    @Override
    @Transactional
    public void removeFromCart(Long userId, Long goodsId) {
        // 1. 获取购物车
        Cart cart = getCartByUserId(userId);
        if (cart == null) {
            return;
        }

        // 2. 删除购物车商品项
        LambdaQueryWrapper<CartItem> itemQueryWrapper = new LambdaQueryWrapper<>();
        itemQueryWrapper.eq(CartItem::getCartId, cart.getId())
                .eq(CartItem::getGoodsId, goodsId);
        cartItemMapper.delete(itemQueryWrapper);

        // 3. 更新购物车总数量和总价格
        updateCartSummary(cart.getId());
    }

    @Override
    @Transactional
    public void updateCartItemQuantity(Long userId, Long goodsId, Integer quantity) {
        // 1. 获取购物车
        Cart cart = getCartByUserId(userId);
        if (cart == null) {
            return;
        }

        // 2. 更新购物车商品数量
        LambdaQueryWrapper<CartItem> itemQueryWrapper = new LambdaQueryWrapper<>();
        itemQueryWrapper.eq(CartItem::getCartId, cart.getId())
                .eq(CartItem::getGoodsId, goodsId);
        CartItem cartItem = cartItemMapper.selectOne(itemQueryWrapper);

        if (cartItem != null) {
            if (quantity <= 0) {
                // 如果数量为0或负数，移除商品
                cartItemMapper.deleteById(cartItem.getId());
            } else {
                // 更新数量
                cartItem.setQuantity(quantity);
                cartItemMapper.updateById(cartItem);
            }

            // 3. 更新购物车总数量和总价格
            updateCartSummary(cart.getId());
        }
    }

    @Override
    public List<CartItem> getCartItems(Long userId) {
        // 1. 获取购物车
        Cart cart = getCartByUserId(userId);
        if (cart == null) {
            // 关键修改：替换List.of()为new ArrayList<>()（Java8兼容）
            return new ArrayList<>();
        }

        // 2. 获取购物车商品列表
        LambdaQueryWrapper<CartItem> itemQueryWrapper = new LambdaQueryWrapper<>();
        itemQueryWrapper.eq(CartItem::getCartId, cart.getId());
        return cartItemMapper.selectList(itemQueryWrapper);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        // 1. 获取购物车
        Cart cart = getCartByUserId(userId);
        if (cart == null) {
            return;
        }

        // 2. 删除所有购物车商品项
        LambdaQueryWrapper<CartItem> itemQueryWrapper = new LambdaQueryWrapper<>();
        itemQueryWrapper.eq(CartItem::getCartId, cart.getId());
        cartItemMapper.delete(itemQueryWrapper);

        // 3. 更新购物车总数量和总价格
        updateCartSummary(cart.getId());
    }

    /**
     * 更新购物车总数量和总价格
     */
    private void updateCartSummary(Long cartId) {
        // 1. 获取购物车所有商品项
        LambdaQueryWrapper<CartItem> itemQueryWrapper = new LambdaQueryWrapper<>();
        itemQueryWrapper.eq(CartItem::getCartId, cartId);
        List<CartItem> cartItems = cartItemMapper.selectList(itemQueryWrapper);

        // 2. 计算总数量和总价格
        int totalCount = 0;
        int totalPrice = 0;
        for (CartItem item : cartItems) {
            totalCount += item.getQuantity();
            totalPrice += item.getPrice() * item.getQuantity();
        }

        // 3. 更新购物车
        Cart cart = cartMapper.selectById(cartId);
        if (cart != null) {
            cart.setTotalCount(totalCount);
            cart.setTotalPrice(totalPrice);
            cartMapper.updateById(cart);
        }
    }

    @Override
    @Transactional
    public boolean payCartWithWallet(Long userId, String orderId) {
        // 1. 获取用户购物车
        Cart cart = getCartByUserId(userId);
        if (cart == null || cart.getTotalCount() == 0) {
            return false; // 购物车为空
        }

        // 2. 获取购物车商品列表
        List<CartItem> cartItems = getCartItems(userId);
        if (cartItems == null || cartItems.isEmpty()) {
            return false; // 购物车商品为空
        }

        // 3. 计算购物车总金额（转换为BigDecimal）
        BigDecimal totalAmount = BigDecimal.valueOf(cart.getTotalPrice());

        // 4. 调用钱包服务进行支付
        boolean payResult = walletService.payOrderFromWallet(userId, totalAmount, orderId);

        // 5. 支付成功后处理
        if (payResult) {
            // 6. 创建订单
            Orders orders = new Orders();
            orders.setUserId(userId);
            orders.setFreight(0.0); // 假设运费为0
            orders.setTotalPrice(totalAmount);
            orders.setStatus(0); // 待发货状态
            
            // 7. 获取用户默认地址
            R addressR = addressService.getMyAddress();
            if (addressR.getCode() == 1 && addressR.getData() != null) {
                List<Address> addresses = (List<Address>) addressR.getData();
                if (!addresses.isEmpty()) {
                    Address defaultAddress = addresses.get(0); // 默认地址排在第一位
                    orders.setConsigneeName(defaultAddress.getName());
                    orders.setConsigneePhone(defaultAddress.getPhone());
                    orders.setConsigneeAddress(defaultAddress.getRegion() + defaultAddress.getDetail());
                }
            }
            
            // 8. 转换购物车商品为订单商品
            List<OrderItem> orderItems = new ArrayList<>();
            for (CartItem cartItem : cartItems) {
                OrderItem orderItem = new OrderItem();
                orderItem.setGoodsId(cartItem.getGoodsId());
                orderItem.setGoodsName(cartItem.getGoodsName());
                orderItem.setGoodsImage(cartItem.getGoodsImage());
                orderItem.setPrice((double) cartItem.getPrice());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItems.add(orderItem);
            }
            orders.setOrderItems(orderItems);
            
            // 9. 创建订单
            orderService.createOrder(orders);
            
            // 10. 清空购物车
            clearCart(userId);
        }

        return payResult;
    }
}