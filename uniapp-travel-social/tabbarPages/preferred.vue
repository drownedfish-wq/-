<template>
  <view class="template-preferred tn-safe-area-inset-bottom">
    <view class="nav-bar">
      <text class="nav-title">优选商城</text>
      <view class="nav-cart" @click="goToCart">
        <text class="tn-icon-cart nav-cart-icon"></text>
        <view v-if="cartCount > 0" class="cart-badge">{{ cartCount > 99 ? '99+' : cartCount }}</view>
      </view>
    </view>

    <view class="page-body">
      <view class="new-shop-entry" @click="goNewShop">
        <view>
          <text class="new-shop-entry__title">商家中心</text>
          <text class="new-shop-entry__desc">店铺管理、商品上架、订单处理一站完成</text>
        </view>
        <text class="new-shop-entry__arrow">进入</text>
      </view>

      <!-- Toolbar: search, favorites and coupons -->
      <view class="toolbar-row">
        <view class="search-bar" style="flex:1;padding:0;">
          <view class="search-inner">
            <text class="tn-icon-search search-icon"></text>
            <input
              v-model="keyword"
              class="search-input"
              placeholder="搜索旅行好物..."
              placeholder-class="search-ph"
              confirm-type="search"
            />
            <view v-if="keyword" class="search-clear" @click="keyword = ''">
              <text class="tn-icon-close-circle-fill"></text>
            </view>
          </view>
        </view>
        <view class="toolbar-btns">
          <view class="toolbar-btn" @click="goCollect">
            <text class="tn-icon-heart toolbar-btn-icon"></text>
            <text class="toolbar-btn-text">收藏</text>
          </view>
          <view class="toolbar-btn" @click="goCoupon">
            <text class="tn-icon-coupon toolbar-btn-icon toolbar-btn-icon--orange"></text>
            <text class="toolbar-btn-text">优惠券</text>
          </view>
        </view>
      </view>
<view class="banner-wrap">
        <swiper class="banner-swiper" circular autoplay interval="4000" duration="400"
          indicator-dots indicator-color="rgba(255,255,255,0.5)" indicator-active-color="#FF6B35">
          <swiper-item v-for="(b, i) in banners" :key="i" @click="goTopic(b)">
            <view class="banner-item" :style="'background:'+b.bg">
              <view class="banner-content">
                <text class="banner-tag">{{ b.tag }}</text>
                <text class="banner-title">{{ b.title }}</text>
                <text class="banner-sub">{{ b.sub }}</text>
              </view>
            </view>
          </swiper-item>
        </swiper>
      </view>

      <view class="ai-shop-recommend" v-if="aiRecommend.length">
        <view class="ai-shop-recommend__header">
          <view>
            <text class="ai-shop-recommend__title">推荐</text>
            <text class="ai-shop-recommend__desc">精选好物</text>
          </view>
          <text class="ai-shop-recommend__refresh" @click="changeRecommend">换一换</text>
        </view>
        <scroll-view scroll-x class="ai-shop-recommend__scroll">
          <view class="ai-shop-recommend__list">
            <view v-for="item in aiRecommend" :key="item.id" class="ai-shop-card" @click="tn('/preferredPages/product?id='+item.id)">
              <image :src="item.image" mode="aspectFill" class="ai-shop-card__img"></image>
              <view class="ai-shop-card__info">
                <text class="ai-shop-card__name">{{ item.goodsDesc }}</text>
                <text class="ai-shop-card__reason">{{ item.aiReason }}</text>
                <view class="ai-shop-card__score">
                  <text>AI匹配</text>
                  <text class="ai-shop-card__score-num">{{ item.matchScore }}%</text>
                </view>
              </view>
            </view>
          </view>
        </scroll-view>
      </view>

      <view class="hot-section" v-if="hotList.length">
        <view class="hot-header">
          <view class="hot-fire">热</view>
          <text class="hot-title">热卖榜单</text>
          <text class="hot-more" @click="activeSort='sales'">更多 ></text>
        </view>
        <scroll-view scroll-x class="hot-scroll">
          <view class="hot-list">
            <view v-for="(item, i) in hotList" :key="item.id" class="hot-card"
              @click="tn('/preferredPages/product?id='+item.id)">
              <view class="hot-rank" :class="'hot-rank--'+(i+1)">{{ i+1 }}</view>
              <view class="hot-thumb" :style="'background-image:url('+item.image+')'">
                <view v-if="item.stock===0" class="sold-out-mask">
                  <text class="sold-out-text">已售罄</text>
                </view>
              </view>
              <view class="hot-info">
                <text class="hot-name">{{ item.goodsDesc }}</text>
                <text class="hot-price">￥{{ item.price }}</text>
              </view>
            </view>
          </view>
        </scroll-view>
      </view>

      <view class="topic-entry" @click="goTopic(null)">
        <view class="topic-left">
          <text class="topic-icon">题</text>
          <view>
            <text class="topic-name">旅行主题馆</text>
            <text class="topic-desc">按目的地和玩法挑选装备</text>
          </view>
        </view>
        <text class="topic-arrow">></text>
      </view>

      <view class="section-title-row">
        <text class="section-title">全部商品</text>
        <view class="sort-bar">
          <view :class="['sort-btn', activeSort==='default' ? 'sort-btn--active' : '']" @click="activeSort='default'">综合</view>
          <view :class="['sort-btn', (activeSort==='price_asc'||activeSort==='price_desc') ? 'sort-btn--active' : '']" @click="togglePriceSort">
            价格<text :class="activeSort==='price_asc' ? 'sort-asc' : 'sort-desc'">^</text>
          </view>
          <view :class="['sort-btn', activeSort==='sales' ? 'sort-btn--active' : '']" @click="activeSort='sales'">销量</view>
          <view :class="['sort-btn', activeSort==='newest' ? 'sort-btn--active' : '']" @click="activeSort='newest'">最新</view>
        </view>
      </view>
<scroll-view scroll-x class="category-scroll" v-if="tabs.length > 1">
        <view class="category-tabs">
          <view
            v-for="tab in tabs"
            :key="tab"
            :class="['tab-item', activeTab === tab ? 'tab-item--active' : '']"
            @click="activeTab = tab"
          >{{ tab }}</view>
        </view>
      </scroll-view>

      <!-- Empty state -->
      <view v-if="filteredContent.length === 0" class="empty-state">
        <text class="empty-icon">空</text>
        <text class="empty-text">暂无相关商品</text>
      </view>

      <view class="goods-grid">
        <view
          v-for="item in filteredContent"
          :key="item.id"
          class="goods-card"
          @click="tn('/preferredPages/product?id='+item.id)"
        >
          <view class="goods-img" :style="'background-image:url(' + item.image + ')'">
            <view v-if="item.stock === 0" class="sold-out-mask">
              <text class="sold-out-text">已售罄</text>
            </view>
            <view class="goods-fav-btn" @click.stop="toggleFav(item.id)">
              <text :class="['fav-icon', favIds.includes(item.id) ? 'fav-icon--on' : '']">心</text>
            </view>
          </view>
          <view class="goods-info">
            <view v-if="item.goodsType" class="goods-tag-row">
              <text class="goods-tag">{{ item.goodsType }}</text>
            </view>
            <text class="goods-name">{{ item.goodsDesc }}</text>
            <view class="goods-price-row">
              <view class="goods-price-wrap">
                <text class="price-symbol">￥</text>
                <text class="price-num">{{ item.price }}</text>
              </view>
              <text class="price-origin">￥{{ Math.floor(item.price * 1.3) }}</text>
            </view>
            <view class="goods-bottom">
              <text class="goods-sales">已售 {{ item.stock ? (500 - item.stock % 500) : 128 }}</text>
              <view class="add-btn" @click.stop="addToCart(item.id)">
                <text class="tn-icon-plus add-icon"></text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="ai-customer-service">
      <view class="ai-customer-service__header" @click="showCS = !showCS">
        <text class="ai-customer-service__icon">AI</text>
        <text class="ai-customer-service__title">AI客服</text>
        <text class="ai-customer-service__arrow">{{ showCS ? '收起' : '展开' }}</text>
      </view>
      <view class="ai-customer-service__content" v-show="showCS">
        <view class="ai-customer-service__input">
          <input v-model="csQuestion" placeholder="想咨询什么商品？" />
          <button @click="askAI">发送</button>
        </view>
        <view class="ai-customer-service__history">
          <text v-for="qa in csHistory" :key="qa.id" class="ai-customer-service__item">{{ qa.question }} -> {{ qa.answer }}</text>
        </view>
      </view>
    </view>

    <view class='tn-tabbar-height'></view>
  </view>
</template>

<script>
export default {
  name: 'Preferred',
  data() {
    return {
      content: [],
      keyword: '',
      activeTab: '??',
      cartCount: 0,
      activeSort: 'default',
      favIds: [],
      showCS: false,
      csQuestion: '',
      csHistory: [
        { id: 1, question: '?????', answer: '?????? 24 ????????' }
      ],
      banners: [
        { tag: '??', title: '????', sub: '?????????', bg: 'linear-gradient(135deg,#1a6bb5,#06D6A0)' },
        { tag: '??', title: '????', sub: '????????', bg: 'linear-gradient(135deg,#FF6B35,#FFD166)' },
        { tag: '??', title: '????', sub: '???????????', bg: 'linear-gradient(135deg,#6a11cb,#2575fc)' }
      ]
    }
  },
  computed: {
    tabs() {
      const types = [...new Set(this.content.map(i => i.goodsType).filter(Boolean))]
      return ['??', ...types]
    },
    hotList() {
      return [...this.content].sort((a, b) => (b.price || 0) - (a.price || 0)).slice(0, 5)
    },
    aiRecommend() {
      return this.content.slice(0, 6).map((item, index) => ({
        ...item,
        aiReason: ['??????', '??????', '???????', '???????'][index % 4],
        matchScore: 96 - index * 3
      }))
    },
    filteredContent() {
      let list = this.content.filter(item => {
        const text = `${item.goodsDesc || ''} ${item.goodsType || ''}`.toLowerCase()
        const matchTab = this.activeTab === '??' || item.goodsType === this.activeTab
        const matchKey = !this.keyword || text.includes(this.keyword.toLowerCase())
        return matchTab && matchKey
      })
      if (this.activeSort === 'price_asc') list = [...list].sort((a, b) => a.price - b.price)
      else if (this.activeSort === 'price_desc') list = [...list].sort((a, b) => b.price - a.price)
      else if (this.activeSort === 'sales') list = [...list].sort((a, b) => (b.stock || 0) - (a.stock || 0))
      else if (this.activeSort === 'newest') list = [...list].sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
      return list
    }
  },
  onShow() {
    this.getCartCount()
    this.favIds = uni.getStorageSync('favIds') || []
  },
  created() {
    this.getGoodsList()
  },
  methods: {
    tn(e) {
      uni.navigateTo({ url: e })
    },
    async getGoodsList() {
      const { data } = await uni.$http.get('/goods/getGoodsList')
      if (data.code === 1) this.content = data.data
    },
    async getCartCount() {
      const userId = uni.getStorageSync('userId')
      if (!userId) {
        this.cartCount = 0
        return
      }
      try {
        const { data } = await uni.$http.get(`/cart/getCartItems/${userId}`)
        if (data.code === 1) {
          this.cartCount = (data.data || []).reduce((s, i) => s + Number(i.quantity || 1), 0)
          return
        }
      } catch (e) {}
      this.cartCount = 0
    },
    togglePriceSort() {
      this.activeSort = this.activeSort === 'price_asc' ? 'price_desc' : 'price_asc'
    },
    changeRecommend() {
      this.activeSort = this.activeSort === 'default' ? 'newest' : 'default'
      uni.showToast({ title: '?????', icon: 'none' })
    },
    askAI() {
      const question = (this.csQuestion || '').trim()
      if (!question) return
      const answer = question.indexOf('退') !== -1 || /refund/i.test(question)
        ? '????????????????????????????'
        : '????????????????????????????'
      this.csHistory.unshift({ id: Date.now(), question, answer })
      this.csQuestion = ''
    },
    toggleFav(id) {
      const idx = this.favIds.indexOf(id)
      if (idx === -1) {
        this.favIds.push(id)
        uni.showToast({ title: '???', icon: 'none' })
      }
      uni.setStorageSync('favIds', this.favIds)
    },
    goCollect() { uni.navigateTo({ url: '/preferredPages/collect' }) },
    goCoupon() { uni.navigateTo({ url: '/preferredPages/coupon' }) },
    goTopic() { uni.navigateTo({ url: '/preferredPages/topic' }) },
    goNewShop() { uni.navigateTo({ url: '/shop/home' }) },
    async addToCart(goodsId) {
      const userId = uni.getStorageSync('userId')
      if (!userId) {
        uni.showToast({ title: '????', icon: 'none' })
        return
      }
      try {
        const { data } = await uni.$http.post('/cart/addToCart', { userId, goodsId, quantity: 1 })
        if (data.code === 1) {
          uni.showToast({ title: '??????', icon: 'success' })
        } else {
          uni.showToast({ title: data.msg || '???????', icon: 'none' })
        }
      } catch (error) {
        uni.showToast({ title: '???????', icon: 'none' })
      }
      this.getCartCount()
    },
    goToCart() { uni.navigateTo({ url: '/shop/cart' }) }
  }
}
</script>

<style lang="scss" scoped>
.template-preferred {
  background: linear-gradient(180deg, #fff8f0 0%, #F5F7FA 20%, #f3f7fb 100%);
  min-height: 100vh;
}
.tn-tabbar-height {
  min-height: 120rpx;
  height: calc(140rpx + env(safe-area-inset-bottom) / 2);
}
.nav-bar {
  width: 100%;
  height: 96rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24rpx;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(16rpx);
  box-shadow: 0 6rpx 24rpx rgba(15, 23, 42, 0.08);
  box-sizing: border-box;
}
.nav-title { font-size: 36rpx; font-weight: 800; color: #FF6B35; letter-spacing: 1rpx; }
.nav-cart { position: relative; width: 64rpx; height: 64rpx; display: flex; align-items: center; justify-content: center; }
.nav-cart-icon { font-size: 44rpx; color: #FF6B35; }
.cart-badge {
  position: absolute; top: 0; right: 0;
  min-width: 34rpx; height: 34rpx; border-radius: 17rpx;
  background: linear-gradient(135deg, #FF6B35, #FFD166);
  color: #fff; font-size: 20rpx; font-weight: 700;
  display: flex; align-items: center; justify-content: center; padding: 0 6rpx;
}
.page-body { padding: 0 0 20rpx; }
.new-shop-entry {
  display: flex; align-items: center; justify-content: space-between;
  margin: 16rpx 24rpx 0; padding: 24rpx 26rpx;
  border-radius: 24rpx; background: linear-gradient(135deg,#fff8f5,#eefaf6);
  border: 1rpx solid rgba(255,107,53,.18);
  box-shadow: 0 10rpx 28rpx rgba(255,107,53,0.08);
  transition: transform .15s;
  &:active { transform: scale(.97); }
}
.new-shop-entry__title { display: block; font-size: 30rpx; font-weight: 800; color: #1f2d3d; }
.new-shop-entry__desc { display: block; font-size: 22rpx; color: #7c8a9a; margin-top: 6rpx; }
.new-shop-entry__arrow { color: #ff6b35; font-size: 25rpx; font-weight: 800; }

.toolbar-row {
  display: flex; align-items: center;
  padding: 16rpx 24rpx 12rpx; gap: 16rpx;
}
.toolbar-btns { display: flex; gap: 8rpx; flex-shrink: 0; }
.toolbar-btn {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  width: 80rpx; height: 76rpx; background: #fff; border-radius: 16rpx;
  box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.07); gap: 4rpx;
  &:active { opacity: 0.8; }
}
.toolbar-btn-icon { font-size: 34rpx; color: #aaa; &--orange { color: #FF6B35; } }
.toolbar-btn-text { font-size: 18rpx; color: #999; }

// Banner
.banner-wrap { padding: 0 24rpx 16rpx; }
.banner-swiper { height: 220rpx; border-radius: 24rpx; overflow: hidden; }
.banner-item {
  width: 100%; height: 100%; display: flex; align-items: center;
  padding: 28rpx 32rpx; position: relative; overflow: hidden;
}
.banner-content { display: flex; flex-direction: column; gap: 8rpx; z-index: 2; }
.banner-tag {
  display: inline-block; background: rgba(255,255,255,0.25); color: #fff;
  font-size: 20rpx; border-radius: 20rpx; padding: 4rpx 16rpx; align-self: flex-start;
}
.banner-title { font-size: 38rpx; font-weight: 800; color: #fff; line-height: 1.2; }
.banner-sub { font-size: 22rpx; color: rgba(255,255,255,0.85); }

.hot-section {
  background: rgba(255,255,255,0.94); border-radius: 28rpx; margin: 0 24rpx 16rpx;
  padding: 22rpx 22rpx 26rpx; box-shadow: 0 8rpx 28rpx rgba(15,23,42,0.08);
  backdrop-filter: blur(12rpx);
}
.hot-header { display: flex; align-items: center; margin-bottom: 16rpx; gap: 8rpx; }
.hot-fire { font-size: 30rpx; }
.hot-title { font-size: 32rpx; font-weight: 800; color: #1f2d3d; flex: 1; }
.hot-more { font-size: 24rpx; color: #FF6B35; }
.hot-scroll { white-space: nowrap; }
.hot-list { display: flex; flex-direction: row; gap: 20rpx; }
.hot-card {
  display: flex; flex-direction: column; align-items: center;
  width: 150rpx; flex-shrink: 0;
  &:active { opacity: 0.85; }
}
.hot-rank {
  width: 36rpx; height: 36rpx; border-radius: 10rpx;
  background: #eee; color: #999; font-size: 22rpx; font-weight: 700;
  display: flex; align-items: center; justify-content: center;
  align-self: flex-start; margin-bottom: 8rpx;
  &--1 { background: #FF6B35; color: #fff; }
  &--2 { background: #FFD166; color: #c0420a; }
  &--3 { background: #aaa; color: #fff; }
}
.hot-thumb {
  width: 150rpx; height: 150rpx; border-radius: 14rpx;
  background-size: cover; background-position: center; background-repeat: no-repeat;
  position: relative; margin-bottom: 10rpx;
}
.hot-info { width: 100%; display: flex; flex-direction: column; gap: 4rpx; }
.hot-name {
  font-size: 22rpx; color: #333;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;
  overflow: hidden; line-height: 32rpx;
}
.hot-price { font-size: 26rpx; color: #FF6B35; font-weight: 700; }

// 
.topic-entry {
  display: flex; align-items: center; justify-content: space-between;
  background: linear-gradient(135deg, #fff8f5, #fff3e0);
  border: 1.5rpx solid rgba(255,107,53,0.2); border-radius: 20rpx;
  margin: 0 24rpx 16rpx; padding: 24rpx;
  &:active { opacity: 0.9; }
}
.topic-left { display: flex; align-items: center; gap: 20rpx; }
.topic-icon { font-size: 52rpx; }
.topic-name { display: block; font-size: 28rpx; font-weight: 700; color: #1a1a1a; margin-bottom: 6rpx; }
.topic-desc { display: block; font-size: 22rpx; color: #999; }
.topic-arrow { font-size: 40rpx; color: #FF6B35; }

// +
.section-title-row {
  display: flex; align-items: center; justify-content: space-between;
  padding: 8rpx 24rpx 12rpx;
}
.section-title { font-size: 30rpx; font-weight: 700; color: #1a1a1a; border-left: 6rpx solid #FF6B35; padding-left: 14rpx; }
.sort-bar { display: flex; gap: 8rpx; }
.sort-btn {
  font-size: 22rpx; color: #888; padding: 6rpx 16rpx;
  border-radius: 20rpx; background: #fff; border: 1rpx solid #eee;
  &--active { background: linear-gradient(135deg, #FF6B35, #FFD166); color: #fff; border-color: transparent; font-weight: 600; }
}
.sort-asc { color: #FF6B35; }
.sort-desc { color: #aaa; }

.search-bar { padding: 0; }
.search-inner {
  display: flex; align-items: center; background: rgba(255,255,255,0.96);
  border-radius: 999rpx; padding: 0 24rpx; height: 78rpx;
  box-shadow: 0 6rpx 24rpx rgba(15,23,42,0.08); border: 1.5rpx solid rgba(255,107,53,0.15);
  backdrop-filter: blur(12rpx);
}
.search-icon { font-size: 32rpx; color: #FF6B35; margin-right: 14rpx; flex-shrink: 0; }
.search-input { flex: 1; font-size: 28rpx; color: #333; height: 100%; background: transparent; }
.search-ph { color: #bbb; }
.search-clear { font-size: 32rpx; color: #ccc; margin-left: 10rpx; flex-shrink: 0; }

//  Tab
.category-scroll { white-space: nowrap; padding: 0 24rpx 16rpx; }
.category-tabs { display: flex; flex-direction: row; gap: 16rpx; }
.tab-item {
  display: inline-flex; align-items: center; padding: 12rpx 30rpx;
  border-radius: 40rpx; background: #fff; font-size: 26rpx; color: #666;
  border: 1.5rpx solid #eee; flex-shrink: 0; transition: all 0.2s;
  &--active { background: linear-gradient(135deg, #FF6B35, #FFD166); color: #fff; border-color: transparent; font-weight: 600; }
}

.empty-state { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 120rpx 0; }
.empty-icon { font-size: 100rpx; margin-bottom: 24rpx; }
.empty-text { font-size: 28rpx; color: #bbb; }

// 
.goods-grid { display: flex; flex-wrap: wrap; padding: 0 16rpx; gap: 16rpx; }
.goods-card {
  width: calc(50% - 8rpx); background: rgba(255,255,255,0.96); border-radius: 24rpx;
  overflow: hidden; box-shadow: 0 8rpx 28rpx rgba(15,23,42,0.10);
  transition: transform .15s;
  &:active { transform: scale(.97); }
}
.goods-img {
  width: 100%; height: 260rpx; background-size: cover;
  background-position: center; background-repeat: no-repeat; position: relative;
}
.sold-out-mask { position: absolute; inset: 0; background: rgba(0,0,0,0.35); display: flex; align-items: center; justify-content: center; }
.sold-out-text { color: #fff; font-size: 28rpx; font-weight: 600; border: 2rpx solid #fff; border-radius: 8rpx; padding: 6rpx 18rpx; }
// 
.goods-fav-btn {
  position: absolute; top: 12rpx; right: 12rpx;
  width: 52rpx; height: 52rpx; border-radius: 50%;
  background: rgba(255,255,255,0.85); display: flex; align-items: center; justify-content: center;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.1);
}
.fav-icon { font-size: 30rpx; color: #ccc; &--on { color: #FF6B35; } }
.goods-info { padding: 16rpx 16rpx 14rpx; }
.goods-tag-row { margin-bottom: 8rpx; }
.goods-tag {
  display: inline-block; background: #FFF3EE; color: #FF6B35;
  font-size: 20rpx; font-weight: 600; border-radius: 6rpx; padding: 3rpx 12rpx;
  border: 1rpx solid rgba(255,107,53,0.25);
}
.goods-name {
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;
  overflow: hidden; font-size: 26rpx; color: #333; line-height: 38rpx;
  margin-bottom: 16rpx; min-height: 76rpx;
}
.goods-price-row { display: flex; align-items: baseline; gap: 10rpx; margin-bottom: 10rpx; }
.price-origin { font-size: 22rpx; color: #bbb; text-decoration: line-through; }
.goods-bottom { display: flex; align-items: center; justify-content: space-between; }
.goods-sales { font-size: 22rpx; color: #999; }
.goods-price-wrap { display: flex; align-items: baseline; gap: 2rpx; }
.price-symbol { font-size: 22rpx; color: #FF6B35; font-weight: 600; }
.price-num { font-size: 32rpx; color: #FF6B35; font-weight: 700; }
.add-btn {
  width: 52rpx; height: 52rpx; border-radius: 50%;
  background: linear-gradient(135deg, #FF6B35, #FFD166);
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4rpx 12rpx rgba(255,107,53,0.4);
  &:active { opacity: 0.8; }
}
.add-icon { font-size: 28rpx; color: #fff; font-weight: 700; }
.ai-shop-recommend {
  background: rgba(255,255,255,0.96); border-radius: 28rpx; margin: 0 24rpx 16rpx;
  padding: 24rpx 0 26rpx; box-shadow: 0 8rpx 28rpx rgba(15,23,42,0.10);
  backdrop-filter: blur(12rpx);
}
.ai-shop-recommend__header {
  display: flex; align-items: flex-end; justify-content: space-between;
  padding: 0 22rpx 18rpx;
}
.ai-shop-recommend__title { display: block; font-size: 30rpx; font-weight: 800; color: #1a1a1a; }
.ai-shop-recommend__desc { display: block; font-size: 22rpx; color: #999; margin-top: 6rpx; }
.ai-shop-recommend__refresh { font-size: 24rpx; color: #FF6B35; font-weight: 600; }
.ai-shop-recommend__scroll { white-space: nowrap; }
.ai-shop-recommend__list { display: flex; flex-direction: row; gap: 18rpx; padding: 0 22rpx; }
.ai-shop-card {
  width: 430rpx; border-radius: 22rpx; overflow: hidden; background: #f8fbff;
  border: 1rpx solid #edf2f7; display: inline-flex; flex-shrink: 0;
  box-shadow: 0 6rpx 20rpx rgba(15,23,42,0.06);
  transition: transform .15s;
  &:active { transform: scale(.97); }
}
.ai-shop-card__img { width: 150rpx; height: 170rpx; flex-shrink: 0; }
.ai-shop-card__info { flex: 1; padding: 18rpx 18rpx 14rpx; display: flex; flex-direction: column; gap: 8rpx; }
.ai-shop-card__name {
  font-size: 25rpx; color: #333; font-weight: 700; line-height: 34rpx;
  white-space: normal; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.ai-shop-card__reason { font-size: 22rpx; color: #697586; white-space: normal; }
.ai-shop-card__score { margin-top: auto; display: flex; align-items: center; justify-content: space-between; font-size: 21rpx; color: #999; }
.ai-shop-card__score-num { color: #08a88f; font-weight: 800; }
.ai-customer-service {
  position: fixed; right: 24rpx; bottom: calc(150rpx + env(safe-area-inset-bottom));
  width: 520rpx; border-radius: 22rpx; overflow: hidden; background: #fff;
  box-shadow: 0 12rpx 36rpx rgba(15,23,42,.18); z-index: 1200;
}
.ai-customer-service__header {
  display: flex; align-items: center; gap: 12rpx; padding: 18rpx 20rpx;
  background: linear-gradient(135deg, #1a6bb5, #06D6A0); color: #fff;
}
.ai-customer-service__icon { width: 42rpx; height: 42rpx; border-radius: 12rpx; background: rgba(255,255,255,.2); text-align: center; line-height: 42rpx; font-weight: 800; }
.ai-customer-service__title { flex: 1; font-size: 26rpx; font-weight: 800; }
.ai-customer-service__arrow { font-size: 22rpx; color: rgba(255,255,255,.85); }
.ai-customer-service__content { padding: 16rpx; }
.ai-customer-service__input { display: flex; gap: 10rpx; }
.ai-customer-service__input input { flex: 1; height: 62rpx; padding: 0 16rpx; border-radius: 14rpx; background: #f5f7fa; font-size: 24rpx; }
.ai-customer-service__input button { width: 110rpx; height: 62rpx; line-height: 62rpx; padding: 0; border-radius: 14rpx; background: #FF6B35; color: #fff; font-size: 24rpx; }
.ai-customer-service__history { margin-top: 14rpx; display: flex; flex-direction: column; gap: 8rpx; }
.ai-customer-service__item { font-size: 22rpx; line-height: 1.5; color: #697586; }
</style>



