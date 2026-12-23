<template>
  <view class="cart-page tn-safe-area-inset-bottom">
    <!-- 顶部自定义导航 -->
    <tn-nav-bar :isBack="true" :bottomShadow="false" backgroundColor="#FFFFFF">
      <view class="nav-title-wrap">
        <text class="nav-title">我的购物车</text>
        <text v-if="cartItems.length > 0" class="nav-count">({{ cartItems.length }}件)</text>
      </view>
    </tn-nav-bar>

    <!-- 购物车主内容区 -->
    <view :style="{paddingTop: vuex_custom_bar_height + 'px'}" class="cart-content">
      <!-- 空购物车提示 -->
      <view v-if="cartItems.length === 0" class="empty-cart">
        <text class="empty-icon">🛍️</text>
        <view class="empty-text">购物车还是空的~快去选购吧</view>
        <button class="go-shop-btn" @click="goToShop">去逛逛</button>
      </view>

      <!-- 购物车商品列表 -->
      <view v-else class="cart-list">
        <view
          v-for="(item, index) in cartItems"
          :key="item.id"
          class="cart-item"
          :class="{ 'cart-item--selected': selectedIds.includes(item.goodsId) }"
        >
          <!-- 左侧勾选框 -->
          <view class="item-check" @click="toggleItem(item.goodsId)">
            <view :class="['check-circle', selectedIds.includes(item.goodsId) ? 'check-circle--on' : '']">
              <text v-if="selectedIds.includes(item.goodsId)" class="tn-icon-success check-tick"></text>
            </view>
          </view>
      
          <!-- 商品图片 -->
          <view class="goods-image" :style="'background-image:url(' + item.goodsImage + ')'"></view>
      
          <!-- 商品信息 -->
          <view class="goods-info">
            <text class="goods-name">{{ item.goodsName }}</text>
            <text class="goods-price">¥{{ item.price.toFixed(2) }}</text>
          </view>
      
          <!-- 数量 + 删除 -->
          <view class="item-right">
            <view class="quantity-control">
              <view
                class="qty-btn"
                :class="{ 'qty-btn--disabled': item.quantity <= 1 }"
                @click="updateQuantity(item.goodsId, item.quantity - 1)"
              ><text class="qty-icon">-</text></view>
              <input
                type="number"
                v-model="item.quantity"
                class="quantity-input"
                @change="handleQuantityChange(item.goodsId, item.quantity)"
              />
              <view class="qty-btn" @click="updateQuantity(item.goodsId, item.quantity + 1)">
                <text class="qty-icon">+</text>
              </view>
            </view>
            <view class="delete-btn" @click="removeFromCart(item.goodsId)">
              <text class="tn-icon-trash delete-icon"></text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 底部操作栏 -->
    <view v-if="cartItems.length > 0" class="cart-footer">
      <!-- 全选 -->
      <view class="footer-left" @click="toggleAll">
        <view :class="['check-circle', allSelected ? 'check-circle--on' : '']">
          <text v-if="allSelected" class="tn-icon-success check-tick"></text>
        </view>
        <text class="select-all-text">全选</text>
      </view>
    
      <!-- 价格 -->
      <view class="footer-total">
        <text class="total-label">合计：</text>
        <view class="total-price-wrap">
          <text class="total-symbol">¥</text>
          <text class="total-num">{{ selectedTotal.toFixed(2) }}</text>
        </view>
      </view>
    
      <!-- 结算按钮 -->
      <view
        :class="['checkout-btn', selectedIds.length === 0 ? 'checkout-btn--disabled' : '']"
        @click="goToCheckout"
      >
        <text class="checkout-text">结算({{ selectedCount }}件)</text>
      </view>
    </view>

    <!-- 底部占位 -->
    <view class='tn-tabbar-height'></view>
  </view>
</template>

<script>
export default {
  name: 'Cart',
  data() {
    return {
      cartItems: [],
      selectedIds: [],
      userId: uni.getStorageSync('userId') || 1
    }
  },
  computed: {
    allSelected() {
      return this.cartItems.length > 0 &&
             this.selectedIds.length === this.cartItems.length
    },
    selectedTotal() {
      return this.cartItems
        .filter(i => this.selectedIds.includes(i.goodsId))
        .reduce((s, i) => s + i.price * i.quantity, 0)
    },
    selectedCount() {
      return this.cartItems
        .filter(i => this.selectedIds.includes(i.goodsId))
        .reduce((s, i) => s + i.quantity, 0)
    }
  },
  onShow() {
    this.getCartItems()
  },
  methods: {
    async getCartItems() {
      try {
        const { data } = await uni.$http.get(`/cart/getCartItems/${this.userId}`)
        if (data.code === 1) {
          this.cartItems = data.data || []
          // 默认全选
          this.selectedIds = this.cartItems.map(i => i.goodsId)
        }
      } catch (error) {
        uni.showToast({ title: '获取购物车失败', icon: 'none' })
      }
    },
    toggleAll() {
      this.selectedIds = this.allSelected
        ? [] : this.cartItems.map(i => i.goodsId)
    },
    toggleItem(goodsId) {
      const idx = this.selectedIds.indexOf(goodsId)
      idx === -1 ? this.selectedIds.push(goodsId) : this.selectedIds.splice(idx, 1)
    },
    async updateQuantity(goodsId, quantity) {
      if (quantity < 1) return
      try {
        const { data } = await uni.$http.put('/cart/updateQuantity', {
          userId: this.userId, goodsId, quantity
        })
        if (data.code === 1) {
          const item = this.cartItems.find(item => item.goodsId === goodsId)
          if (item) item.quantity = quantity
        } else {
          uni.showToast({ title: data.message || '更新失败', icon: 'none' })
        }
      } catch (error) {
        uni.showToast({ title: '请求失败', icon: 'none' })
      }
    },
    handleQuantityChange(goodsId, quantity) {
      const num = Number(quantity)
      if (isNaN(num) || num < 1) {
        const item = this.cartItems.find(item => item.goodsId === goodsId)
        if (item) item.quantity = 1
        return
      }
      this.updateQuantity(goodsId, num)
    },
    async removeFromCart(goodsId) {
      uni.showModal({
        title: '提示',
        content: '确定要删除该商品吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              const { data } = await uni.$http.delete(`/cart/removeFromCart?userId=${this.userId}&goodsId=${goodsId}`)
              if (data.code === 1) {
                this.cartItems = this.cartItems.filter(item => item.goodsId !== goodsId)
                this.selectedIds = this.selectedIds.filter(id => id !== goodsId)
                uni.showToast({ title: '删除成功', icon: 'success' })
              }
            } catch (error) {
              uni.showToast({ title: '请求失败', icon: 'none' })
            }
          }
        }
      })
    },
    async clearCart() {
      uni.showModal({
        title: '提示',
        content: '确定要清空购物车吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              const { data } = await uni.$http.delete(`/cart/clearCart/${this.userId}`)
              if (data.code === 1) {
                this.cartItems = []
                this.selectedIds = []
                uni.showToast({ title: '清空成功', icon: 'success' })
              }
            } catch (error) {
              uni.showToast({ title: '请求失败', icon: 'none' })
            }
          }
        }
      })
    },
    goToShop() {
      uni.redirectTo({
        url: '/pages/index?index=3',
        fail: () => {
          uni.reLaunch({
            url: '/pages/index?index=3'
          })
        }
      })
    },
    goToCheckout() {
      const selected = this.cartItems.filter(i => this.selectedIds.includes(i.goodsId))
      if (!selected.length) return uni.showToast({ title: '请先选择商品', icon: 'none' })
      uni.setStorageSync('selectedCartItems', selected)
      uni.navigateTo({ url: '/preferredPages/checkout' })
    }
  }
}
</script>

<style lang="scss" scoped>
.cart-page {
  background-color: #F5F7FA;
  min-height: 100vh;
}

// 导航
.nav-title-wrap {
  display: flex;
  align-items: baseline;
  gap: 6rpx;
}
.nav-title {
  font-size: 34rpx;
  font-weight: 700;
  color: #222;
}
.nav-count {
  font-size: 24rpx;
  color: #FF6B35;
  font-weight: 500;
}

// 空购物车
.empty-cart {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;

  .empty-icon {
    font-size: 120rpx;
    margin-bottom: 32rpx;
  }
  .empty-text {
    font-size: 28rpx;
    color: #aaa;
    margin-bottom: 48rpx;
  }
  .go-shop-btn {
    background: linear-gradient(135deg, #FF6B35, #FFD166);
    color: #fff;
    border: none;
    border-radius: 50rpx;
    padding: 20rpx 60rpx;
    font-size: 28rpx;
    font-weight: 600;
    box-shadow: 0 6rpx 20rpx rgba(255,107,53,0.35);
  }
}

// 商品列表
.cart-list {
  padding: 16rpx 20rpx 200rpx;
}
.cart-item {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 20rpx;
  padding: 20rpx 16rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
  transition: all 0.2s;
  &--selected {
    border: 1.5rpx solid rgba(255,107,53,0.3);
  }
}

// 勾选框
.item-check {
  width: 60rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}
.check-circle {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  border: 2rpx solid #ddd;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  &--on {
    background: linear-gradient(135deg, #FF6B35, #FFD166);
    border-color: transparent;
  }
}
.check-tick {
  font-size: 24rpx;
  color: #fff;
  font-weight: 700;
}

// 商品图片
.goods-image {
  width: 120rpx;
  height: 120rpx;
  background-size: cover;
  background-repeat: no-repeat;
  background-position: center;
  border-radius: 14rpx;
  margin-right: 18rpx;
  flex-shrink: 0;
}

// 商品信息
.goods-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 10rpx;
  overflow: hidden;
}
.goods-name {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-size: 26rpx;
  color: #333;
  line-height: 38rpx;
}
.goods-price {
  font-size: 30rpx;
  color: #FF6B35;
  font-weight: 700;
}

// 右侧数量区
.item-right {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  margin-left: 12rpx;
  flex-shrink: 0;
}
.quantity-control {
  display: flex;
  align-items: center;
  border: 1.5rpx solid #FF6B35;
  border-radius: 10rpx;
  overflow: hidden;
}
.qty-btn {
  width: 52rpx;
  height: 52rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255,107,53,0.08);
  &--disabled { opacity: 0.3; }
  &:active { background: rgba(255,107,53,0.2); }
}
.qty-icon {
  font-size: 28rpx;
  color: #FF6B35;
  font-weight: 700;
  line-height: 1;
}
.quantity-input {
  width: 64rpx;
  height: 52rpx;
  text-align: center;
  font-size: 26rpx;
  color: #333;
  font-weight: 600;
  border: none;
  background: #fff;
}
.delete-btn {
  width: 52rpx;
  height: 52rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff3f0;
  border-radius: 12rpx;
  &:active { opacity: 0.7; }
}
.delete-icon {
  font-size: 30rpx;
  color: #FF6B35;
}

// 底部 bar
.cart-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  background: #fff;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.08);
  z-index: 99;
  gap: 16rpx;
}
.footer-left {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex-shrink: 0;
}
.select-all-text {
  font-size: 26rpx;
  color: #555;
}
.footer-total {
  flex: 1;
  display: flex;
  align-items: baseline;
  gap: 4rpx;
}
.total-label {
  font-size: 24rpx;
  color: #888;
}
.total-price-wrap {
  display: flex;
  align-items: baseline;
  gap: 2rpx;
}
.total-symbol {
  font-size: 22rpx;
  color: #FF6B35;
  font-weight: 600;
}
.total-num {
  font-size: 34rpx;
  color: #FF6B35;
  font-weight: 700;
}
.checkout-btn {
  background: linear-gradient(135deg, #FF6B35, #FFD166);
  border-radius: 50rpx;
  padding: 18rpx 36rpx;
  box-shadow: 0 4rpx 16rpx rgba(255,107,53,0.4);
  flex-shrink: 0;
  &--disabled {
    background: #ccc;
    box-shadow: none;
  }
  &:active { opacity: 0.85; }
}
.checkout-text {
  font-size: 28rpx;
  color: #fff;
  font-weight: 600;
}

.tn-tabbar-height {
  min-height: 120rpx;
  height: calc(140rpx + env(safe-area-inset-bottom) / 2);
}
</style>
