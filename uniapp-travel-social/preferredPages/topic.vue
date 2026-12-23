<template>
  <view class="topic-page tn-safe-area-inset-bottom">
    <tn-nav-bar :isBack="true" backgroundColor="transparent" alpha></tn-nav-bar>
    <!-- 顶部封面 -->
    <view class="topic-hero">
      <view class="hero-overlay">
        <view class="hero-tag">编辑精选</view>
        <text class="hero-title">旅行装备精选</text>
        <text class="hero-sub">出发前必看 · 旅途好物合集</text>
        <view class="hero-stats">
          <text class="stat-item">🔥 2.3万次浏览</text>
          <text class="stat-item">❤️ 1.2万人收藏</text>
        </view>
      </view>
    </view>

    <view class="page-body" :style="{marginTop: '-40rpx'}">
      <!-- 专题简介 -->
      <view class="intro-card">
        <text class="intro-title">专题简介</text>
        <text class="intro-text">
          无论你是单反摄影爱好者、背包客还是自驾游达人，这里精选了旅行中最实用的装备好物。
          从相机配件到户外露营，每件商品均经过编辑团队严格筛选，性价比超高！
        </text>
      </view>

      <!-- 分类导航 -->
      <scroll-view scroll-x class="cat-scroll">
        <view class="cat-tabs">
          <view
            v-for="c in categories" :key="c"
            :class="['cat-tab', activeCategory===c?'cat-tab--active':'']"
            @click="activeCategory=c"
          >{{ c }}</view>
        </view>
      </scroll-view>

      <!-- 专题商品 -->
      <view class="section-header">
        <text class="section-title">精选商品</text>
        <text class="section-count">共 {{ filteredGoods.length }} 件</text>
      </view>

      <view v-if="filteredGoods.length===0" class="empty-wrap">
        <text class="empty-icon">📦</text>
        <text class="empty-text">该分类暂无商品</text>
      </view>

      <view class="goods-list">
        <view v-for="item in filteredGoods" :key="item.id" class="goods-row" @click="goDetail(item.id)">
          <view class="goods-thumb" :style="'background-image:url('+item.image+')'">
            <view v-if="item.stock===0" class="sold-out-mask"><text class="sold-out-text">已售罄</text></view>
          </view>
          <view class="goods-content">
            <view class="goods-tag-row">
              <text class="goods-tag">{{ item.goodsType || '精选' }}</text>
              <text class="goods-tag goods-tag--editor">编辑推荐</text>
            </view>
            <text class="goods-name">{{ item.goodsDesc }}</text>
            <text class="goods-reason">旅途必备，性价比之选</text>
            <view class="goods-footer">
              <view class="price-wrap">
                <text class="price-sym">¥</text>
                <text class="price-big">{{ item.price }}</text>
                <text class="price-origin">¥{{ Math.floor(item.price * 1.3) }}</text>
              </view>
              <view class="add-btn" @click.stop="addToCart(item.id)">
                <text class="add-text">加购</text>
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
  name: 'Topic',
  data() {
    return {
      goods: [],
      activeCategory: '全部',
      categories: ['全部', '摄影装备', '户外用品', '服饰配件', '美妆护肤'],
    }
  },
  computed: {
    filteredGoods() {
      if (this.activeCategory === '全部') return this.goods
      return this.goods.filter(g => g.goodsType === this.activeCategory)
    }
  },
  created() {
    this.loadGoods()
  },
  methods: {
    async loadGoods() {
      try {
        const { data } = await uni.$http.get('/goods/getGoodsList')
        if (data.code === 1) this.goods = data.data
      } catch (e) {}
    },
    goDetail(id) {
      uni.navigateTo({ url: '/preferredPages/product?id=' + id })
    },
    async addToCart(goodsId) {
      if (!uni.getStorageSync('token')) { uni.$showMsg('请先登录'); return }
      try {
        const userId = uni.getStorageSync('userId') || 1
        const { data } = await uni.$http.post('/cart/addToCart', { userId, goodsId, quantity: 1 })
        if (data.code === 1) uni.showToast({ title: '已加入购物车', icon: 'success' })
        else uni.showToast({ title: data.message || '加购失败', icon: 'none' })
      } catch (e) { uni.showToast({ title: '请求失败', icon: 'none' }) }
    }
  }
}
</script>

<style lang="scss" scoped>
.topic-page { background: #F5F7FA; min-height: 100vh; }

// 封面
.topic-hero {
  height: 440rpx;
  background: linear-gradient(160deg, #1a3a6b 0%, #FF6B35 60%, #FFD166 100%);
  position: relative;
}
.hero-overlay {
  position: absolute; inset: 0; padding: 160rpx 32rpx 40rpx;
  display: flex; flex-direction: column; gap: 12rpx;
}
.hero-tag {
  align-self: flex-start; background: rgba(255,255,255,0.2); color: #fff;
  font-size: 22rpx; border-radius: 20rpx; padding: 6rpx 20rpx;
}
.hero-title { font-size: 52rpx; font-weight: 800; color: #fff; }
.hero-sub { font-size: 26rpx; color: rgba(255,255,255,0.85); }
.hero-stats { display: flex; gap: 24rpx; margin-top: 8rpx; }
.stat-item { font-size: 22rpx; color: rgba(255,255,255,0.8); }

.page-body { background: #F5F7FA; border-radius: 40rpx 40rpx 0 0; padding: 32rpx 0 40rpx; }

// 简介
.intro-card { background: #fff; border-radius: 20rpx; margin: 0 24rpx 20rpx; padding: 28rpx 24rpx; }
.intro-title { display: block; font-size: 28rpx; font-weight: 700; color: #1a1a1a; margin-bottom: 16rpx; }
.intro-text { font-size: 26rpx; color: #666; line-height: 44rpx; }

// 分类
.cat-scroll { white-space: nowrap; padding: 0 24rpx 16rpx; }
.cat-tabs { display: flex; gap: 16rpx; }
.cat-tab {
  display: inline-flex; align-items: center; padding: 12rpx 28rpx;
  border-radius: 40rpx; background: #fff; font-size: 26rpx; color: #666;
  border: 1.5rpx solid #eee; flex-shrink: 0;
  &--active { background: linear-gradient(135deg, #FF6B35, #FFD166); color: #fff; border-color: transparent; font-weight: 600; }
}

// 分区标题
.section-header { display: flex; align-items: center; justify-content: space-between; padding: 8rpx 24rpx 16rpx; }
.section-title { font-size: 30rpx; font-weight: 700; color: #1a1a1a; border-left: 6rpx solid #FF6B35; padding-left: 14rpx; }
.section-count { font-size: 24rpx; color: #bbb; }

.empty-wrap { display: flex; flex-direction: column; align-items: center; padding: 80rpx 0; }
.empty-icon { font-size: 80rpx; margin-bottom: 16rpx; }
.empty-text { font-size: 26rpx; color: #bbb; }

// 商品列表（横向大图）
.goods-list { padding: 0 24rpx; display: flex; flex-direction: column; gap: 16rpx; }
.goods-row {
  display: flex; background: #fff; border-radius: 20rpx; overflow: hidden;
  box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.07); gap: 0;
  &:active { opacity: 0.92; }
}
.goods-thumb {
  width: 220rpx; flex-shrink: 0; background-size: cover; background-position: center; position: relative;
  min-height: 220rpx;
}
.sold-out-mask { position: absolute; inset: 0; background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; }
.sold-out-text { color: #fff; font-size: 24rpx; border: 1.5rpx solid #fff; border-radius: 6rpx; padding: 4rpx 12rpx; }
.goods-content { flex: 1; padding: 20rpx 20rpx 16rpx; display: flex; flex-direction: column; gap: 8rpx; }
.goods-tag-row { display: flex; gap: 8rpx; }
.goods-tag {
  font-size: 18rpx; font-weight: 600; border-radius: 6rpx; padding: 3rpx 12rpx;
  background: #FFF3EE; color: #FF6B35; border: 1rpx solid rgba(255,107,53,0.2);
  &--editor { background: #EEF6FF; color: #1565C0; border-color: rgba(21,101,192,0.2); }
}
.goods-name {
  font-size: 26rpx; color: #1a1a1a; font-weight: 600; line-height: 38rpx;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.goods-reason { font-size: 22rpx; color: #888; }
.goods-footer { display: flex; align-items: center; justify-content: space-between; margin-top: auto; }
.price-wrap { display: flex; align-items: baseline; gap: 6rpx; }
.price-sym { font-size: 22rpx; color: #FF6B35; font-weight: 600; }
.price-big { font-size: 36rpx; color: #FF6B35; font-weight: 800; }
.price-origin { font-size: 22rpx; color: #bbb; text-decoration: line-through; }
.add-btn {
  background: linear-gradient(135deg, #FF6B35, #FFD166); color: #fff;
  font-size: 24rpx; font-weight: 600; border-radius: 30rpx; padding: 10rpx 24rpx;
  &:active { opacity: 0.8; }
}
.add-text { color: #fff; }
</style>
