<template>
  <view class="collect-page tn-safe-area-inset-bottom">
    <tn-nav-bar :isBack="true" title="我的收藏" backgroundColor="#fff"></tn-nav-bar>
    <view class="page-wrap" :style="{paddingTop: vuex_custom_bar_height + 'px'}">
      <!-- 操作栏 -->
      <view class="action-bar" v-if="favGoods.length">
        <text class="action-count">共 {{ favGoods.length }} 件收藏</text>
        <view class="action-btn" @click="batchAddToCart">批量加购</view>
      </view>

      <!-- 空状态 -->
      <view v-if="favGoods.length===0" class="empty-wrap">
        <text class="empty-icon">❤️</text>
        <text class="empty-text">还没有收藏任何商品</text>
        <view class="go-shop-btn" @click="goShop">去逛逛</view>
      </view>

      <!-- 收藏商品列表 -->
      <view class="goods-grid" v-if="favGoods.length">
        <view
          v-for="item in favGoods" :key="item.id"
          class="goods-card"
          @click="goDetail(item.id)"
        >
          <view class="goods-img" :style="'background-image:url('+item.image+')'">
            <view v-if="item.stock===0" class="sold-out-mask"><text class="sold-out-text">已售罄</text></view>
            <!-- 取消收藏 -->
            <view class="remove-btn" @click.stop="removeFav(item.id)">
              <text class="remove-icon">✕</text>
            </view>
          </view>
          <view class="goods-info">
            <text class="goods-name">{{ item.goodsDesc }}</text>
            <view class="goods-bottom">
              <view class="price-wrap">
                <text class="price-sym">¥</text>
                <text class="price-num">{{ item.price }}</text>
              </view>
              <view class="add-btn" @click.stop="addToCart(item.id)">
                <text class="tn-icon-plus add-icon"></text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'Collect',
  data() {
    return {
      favIds: [],
      allGoods: [],
    }
  },
  computed: {
    favGoods() {
      return this.allGoods.filter(g => this.favIds.includes(g.id))
    }
  },
  onShow() {
    this.favIds = uni.getStorageSync('favIds') || []
    this.loadGoods()
  },
  methods: {
    async loadGoods() {
      try {
        const { data } = await uni.$http.get('/goods/getGoodsList')
        if (data.code === 1) this.allGoods = data.data
      } catch (e) {}
    },
    removeFav(id) {
      const idx = this.favIds.indexOf(id)
      if (idx !== -1) this.favIds.splice(idx, 1)
      uni.setStorageSync('favIds', this.favIds)
      uni.showToast({ title: '已取消收藏', icon: 'none' })
    },
    goDetail(id) {
      uni.navigateTo({ url: '/preferredPages/product?id=' + id })
    },
    goShop() {
      uni.navigateBack()
    },
    async addToCart(goodsId) {
      if (!uni.getStorageSync('token')) { uni.$showMsg('请先登录'); return }
      try {
        const userId = uni.getStorageSync('userId') || 1
        const { data } = await uni.$http.post('/cart/addToCart', { userId, goodsId, quantity: 1 })
        if (data.code === 1) uni.showToast({ title: '已加入购物车', icon: 'success' })
        else uni.showToast({ title: data.message || '加购失败', icon: 'none' })
      } catch (e) { uni.showToast({ title: '请求失败', icon: 'none' }) }
    },
    async batchAddToCart() {
      if (!uni.getStorageSync('token')) { uni.$showMsg('请先登录'); return }
      uni.showLoading({ title: '批量加购中...' })
      let count = 0
      for (const item of this.favGoods) {
        try {
          const userId = uni.getStorageSync('userId') || 1
          const { data } = await uni.$http.post('/cart/addToCart', { userId, goodsId: item.id, quantity: 1 })
          if (data.code === 1) count++
        } catch (e) {}
      }
      uni.hideLoading()
      uni.showToast({ title: `已加购 ${count} 件`, icon: 'success' })
    }
  }
}
</script>

<style lang="scss" scoped>
.collect-page { background: #F5F7FA; min-height: 100vh; }
.page-wrap { padding: 0 0 40rpx; }

.action-bar {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 24rpx; background: #fff; margin-bottom: 16rpx;
}
.action-count { font-size: 26rpx; color: #888; }
.action-btn {
  font-size: 26rpx; color: #FF6B35; font-weight: 600;
  border: 1.5rpx solid #FF6B35; border-radius: 30rpx; padding: 8rpx 24rpx;
  &:active { opacity: 0.8; }
}

.empty-wrap { display: flex; flex-direction: column; align-items: center; padding: 160rpx 0 0; }
.empty-icon { font-size: 100rpx; margin-bottom: 24rpx; }
.empty-text { font-size: 28rpx; color: #bbb; margin-bottom: 40rpx; }
.go-shop-btn {
  background: linear-gradient(135deg, #FF6B35, #FFD166); color: #fff;
  font-size: 28rpx; font-weight: 600; border-radius: 50rpx; padding: 18rpx 60rpx;
  &:active { opacity: 0.85; }
}

.goods-grid { display: flex; flex-wrap: wrap; padding: 0 16rpx; gap: 16rpx; }
.goods-card {
  width: calc(50% - 8rpx); background: #fff; border-radius: 20rpx;
  overflow: hidden; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.08);
  &:active { opacity: 0.92; }
}
.goods-img {
  width: 100%; height: 260rpx; background-size: cover;
  background-position: center; position: relative;
}
.sold-out-mask { position: absolute; inset: 0; background: rgba(0,0,0,0.35); display: flex; align-items: center; justify-content: center; }
.sold-out-text { color: #fff; font-size: 28rpx; font-weight: 600; border: 2rpx solid #fff; border-radius: 8rpx; padding: 6rpx 18rpx; }
.remove-btn {
  position: absolute; top: 10rpx; right: 10rpx;
  width: 48rpx; height: 48rpx; border-radius: 50%;
  background: rgba(0,0,0,0.45); display: flex; align-items: center; justify-content: center;
}
.remove-icon { font-size: 24rpx; color: #fff; }
.goods-info { padding: 16rpx; }
.goods-name {
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;
  overflow: hidden; font-size: 26rpx; color: #333; line-height: 38rpx; margin-bottom: 12rpx;
}
.goods-bottom { display: flex; align-items: center; justify-content: space-between; }
.price-wrap { display: flex; align-items: baseline; gap: 2rpx; }
.price-sym { font-size: 22rpx; color: #FF6B35; font-weight: 600; }
.price-num { font-size: 32rpx; color: #FF6B35; font-weight: 700; }
.add-btn {
  width: 52rpx; height: 52rpx; border-radius: 50%;
  background: linear-gradient(135deg, #FF6B35, #FFD166);
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4rpx 12rpx rgba(255,107,53,0.4);
  &:active { opacity: 0.8; }
}
.add-icon { font-size: 28rpx; color: #fff; font-weight: 700; }
</style>
