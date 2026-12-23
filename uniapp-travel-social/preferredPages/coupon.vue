<template>
  <view class="coupon-page tn-safe-area-inset-bottom">
    <tn-nav-bar :isBack="true" title="优惠券中心" backgroundColor="#fff"></tn-nav-bar>
    <view class="page-wrap" :style="{paddingTop: vuex_custom_bar_height + 'px'}">
      <!-- Tab -->
      <view class="tab-row">
        <view
          v-for="t in tabs" :key="t.key"
          :class="['tab-item', activeTab===t.key?'tab-item--active':'']"
          @click="activeTab=t.key"
        >{{ t.label }}</view>
      </view>

      <!-- 优惠券列表 -->
      <scroll-view scroll-y class="coupon-list">
        <view v-if="filteredCoupons.length===0" class="empty-wrap">
          <text class="empty-icon">🎟️</text>
          <text class="empty-text">暂无优惠券</text>
        </view>
        <view v-for="item in filteredCoupons" :key="item.id" :class="['coupon-card', item.status!=='unused'?'coupon-card--disabled':'']">
          <!-- 左侧：金额 -->
          <view class="coupon-left">
            <view class="coupon-amount">
              <text class="coupon-unit">¥</text>
              <text class="coupon-num">{{ item.amount }}</text>
            </view>
            <text class="coupon-condition">满{{ item.minAmount }}元可用</text>
          </view>
          <!-- 中间锯齿 -->
          <view class="coupon-divider">
            <view class="coupon-dot coupon-dot--top"></view>
            <view class="coupon-dot coupon-dot--bottom"></view>
            <view class="coupon-dash-line"></view>
          </view>
          <!-- 右侧：信息 -->
          <view class="coupon-right">
            <text class="coupon-name">{{ item.name }}</text>
            <text class="coupon-scope">{{ item.scope }}</text>
            <text class="coupon-expire">有效期至 {{ item.expire }}</text>
            <view v-if="item.status==='unused'" class="coupon-use-btn" @click="goToShop">去使用</view>
            <view v-else class="coupon-status-tag">
              <text>{{ item.status==='used'?'已使用':'已过期' }}</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'Coupon',
  data() {
    return {
      activeTab: 'unused',
      tabs: [
        { key: 'unused', label: '未使用' },
        { key: 'used',   label: '已使用' },
        { key: 'expired',label: '已过期' },
      ],
      coupons: [
        { id: 1, amount: 20,  minAmount: 100, name: '新人专享券',    scope: '全场通用', expire: '2026-06-30', status: 'unused' },
        { id: 2, amount: 50,  minAmount: 200, name: '旅行装备专属券', scope: '摄影/户外', expire: '2026-05-31', status: 'unused' },
        { id: 3, amount: 10,  minAmount: 50,  name: '满减优惠券',    scope: '全场通用', expire: '2026-04-30', status: 'unused' },
        { id: 4, amount: 30,  minAmount: 150, name: '618大促券',    scope: '全场通用', expire: '2026-01-01', status: 'expired' },
        { id: 5, amount: 15,  minAmount: 80,  name: '节日特惠券',   scope: '全场通用', expire: '2025-12-31', status: 'used' },
      ],
    }
  },
  computed: {
    filteredCoupons() {
      return this.coupons.filter(c => c.status === this.activeTab)
    }
  },
  methods: {
    goToShop() {
      uni.navigateBack()
    }
  }
}
</script>

<style lang="scss" scoped>
.coupon-page { background: #F5F7FA; min-height: 100vh; }
.page-wrap { padding-bottom: 40rpx; }

.tab-row {
  display: flex; background: #fff;
  border-bottom: 1rpx solid #f0f0f0; margin-bottom: 24rpx;
}
.tab-item {
  flex: 1; text-align: center; padding: 28rpx 0; font-size: 28rpx; color: #888;
  &--active { color: #FF6B35; font-weight: 700; border-bottom: 4rpx solid #FF6B35; }
}

.coupon-list { padding: 0 24rpx; }
.empty-wrap { display: flex; flex-direction: column; align-items: center; padding: 120rpx 0; }
.empty-icon { font-size: 100rpx; margin-bottom: 24rpx; }
.empty-text { font-size: 28rpx; color: #bbb; }

.coupon-card {
  display: flex; align-items: stretch; background: #fff;
  border-radius: 20rpx; margin-bottom: 20rpx;
  overflow: hidden; box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.07);
  &--disabled { opacity: 0.55; }
}
.coupon-left {
  width: 200rpx; flex-shrink: 0;
  background: linear-gradient(135deg, #FF6B35, #FFD166);
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 32rpx 16rpx; gap: 8rpx;
}
.coupon-amount { display: flex; align-items: baseline; color: #fff; }
.coupon-unit { font-size: 24rpx; font-weight: 600; }
.coupon-num { font-size: 64rpx; font-weight: 800; line-height: 1; }
.coupon-condition { font-size: 20rpx; color: rgba(255,255,255,0.85); }

.coupon-divider {
  width: 2rpx; position: relative; background: #F5F7FA; flex-shrink: 0;
  display: flex; flex-direction: column; align-items: center; justify-content: space-between;
}
.coupon-dot {
  width: 28rpx; height: 28rpx; border-radius: 50%; background: #F5F7FA;
  position: absolute; left: -14rpx;
  &--top { top: -14rpx; }
  &--bottom { bottom: -14rpx; }
}
.coupon-dash-line {
  width: 2rpx; height: 100%;
  background: repeating-linear-gradient(to bottom, #eee 0, #eee 8rpx, transparent 8rpx, transparent 16rpx);
}

.coupon-right {
  flex: 1; padding: 24rpx 24rpx 24rpx 20rpx;
  display: flex; flex-direction: column; justify-content: center; gap: 8rpx;
}
.coupon-name { font-size: 28rpx; font-weight: 700; color: #1a1a1a; }
.coupon-scope { font-size: 22rpx; color: #888; }
.coupon-expire { font-size: 22rpx; color: #bbb; }
.coupon-use-btn {
  align-self: flex-start; margin-top: 8rpx;
  background: linear-gradient(135deg, #FF6B35, #FFD166);
  color: #fff; font-size: 24rpx; font-weight: 600;
  border-radius: 30rpx; padding: 8rpx 28rpx;
  &:active { opacity: 0.85; }
}
.coupon-status-tag {
  align-self: flex-start; margin-top: 8rpx;
  border: 1rpx solid #ddd; color: #bbb; font-size: 22rpx;
  border-radius: 30rpx; padding: 6rpx 20rpx;
}
</style>
