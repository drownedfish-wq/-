<template>
  <view class="shop-home">
    <view class="search-bar" @click="goSearch">
      <view class="search-input">
        <text class="search-icon">S</text>
        <text class="placeholder">{{ text.searchPlaceholder }}</text>
      </view>
      <view class="scan-btn">{{ text.categoryShort }}</view>
    </view>

    <swiper class="banner" indicator-dots autoplay circular>
      <swiper-item v-for="item in banners" :key="item.id">
        <view class="banner-item" :style="'background:' + item.bg">
          <text class="banner-title">{{ item.title }}</text>
          <text class="banner-sub">{{ item.sub }}</text>
        </view>
      </swiper-item>
    </swiper>

    <view class="category-entrance">
      <view
        v-for="item in categories"
        :key="item.name"
        class="entrance-item"
        @click="goCategory(item)"
      >
        <view class="entrance-icon">{{ item.icon }}</view>
        <text>{{ item.name }}</text>
      </view>
    </view>

    <view class="nav-functions">
      <view class="nav-item" @click="goCategoryPage">{{ text.categoryShort }}</view>
      <view class="nav-item" @click="scrollToSeckill">{{ text.seckillShort }}</view>
      <view class="nav-item" @click="goUser">{{ text.mine }}</view>
      <view class="nav-item" @click="goCart">{{ text.cart }}</view>
    </view>

    <view v-if="loading" class="state-panel">
      <text class="state-title">{{ text.loading }}</text>
      <text class="state-desc">{{ text.loadingDesc }}</text>
    </view>

    <view v-else-if="errorText" class="state-panel">
      <text class="state-title">{{ text.loadFailed }}</text>
      <text class="state-desc">{{ errorText }}</text>
      <view class="state-btn" @click="loadGoods">{{ text.retry }}</view>
    </view>

    <view v-if="aiSummary" class="ai-summary-card" @click="goSearch">
      <view class="ai-summary-header">
        <text class="ai-summary-title">AI 导购推荐</text>
        <text class="ai-summary-badge">AI</text>
      </view>
      <text class="ai-summary-text">{{ aiSummary }}</text>
      <view class="ai-summary-footer">
        <text class="ai-summary-action">去逛逛 →</text>
      </view>
    </view>

    <view v-if="aiRecommend.length" class="ai-shop-recommend">
      <view class="section-header">
        <view>
          <text class="section-title">{{ text.aiRecommend }}</text>
          <text class="section-sub">{{ text.aiRecommendSub }}</text>
        </view>
        <text class="section-more" @click="goSearch">{{ text.goSearch }}</text>
      </view>
      <scroll-view scroll-x class="h-scroll">
        <view class="h-list">
          <view
            v-for="item in aiRecommend"
            :key="item.id"
            class="ai-card"
            @click="goDetail(item)"
          >
            <image :src="item.image" mode="aspectFill"></image>
            <view class="ai-card__info">
              <text class="ai-card__name">{{ item.goodsDesc }}</text>
              <text class="ai-card__reason">{{ item.aiReason }}</text>
              <text class="ai-card__score">{{ text.matchPrefix }} {{ item.matchScore }}%</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <view v-if="seckillList.length" class="section" id="seckill-section">
      <view class="section-header">
        <text class="section-title">{{ text.seckill }}</text>
        <text class="section-more">{{ text.featured }}</text>
      </view>
      <scroll-view scroll-x class="h-scroll">
        <view class="h-list">
          <view
            v-for="item in seckillList"
            :key="item.id"
            class="mini-card"
            @click="goDetail(item)"
          >
            <image :src="item.image" mode="aspectFill"></image>
            <text class="mini-name">{{ item.goodsDesc }}</text>
            <text class="mini-price">{{ text.currency }}{{ item.price }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <view class="section">
      <view class="section-header">
        <text class="section-title">{{ text.guessLike }}</text>
        <text class="section-more" @click="shuffleGoods">{{ text.refreshBatch }}</text>
      </view>
      <view class="recommend-grid">
        <view
          v-for="item in recommendList"
          :key="item.id"
          class="product-card"
          @click="goDetail(item)"
        >
          <image :src="item.image" mode="aspectFill" class="product-img"></image>
          <view class="product-info">
            <text class="product-name">{{ item.goodsDesc }}</text>
            <view class="product-price">
              <text class="price">{{ text.currency }}{{ item.price }}</text>
              <text class="sales">{{ text.soldPrefix }} {{ getSalesText(item) }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { agentService } from '../../services/agentService.js';

const TEXT = {
  searchPlaceholder: '\u641c\u7d22\u65c5\u884c\u597d\u7269',
  categoryShort: '\u5206\u7c7b',
  seckillShort: '\u9650\u65f6',
  mine: '\u6211\u7684',
  cart: '\u8d2d\u7269\u8f66',
  loading: '\u52a0\u8f7d\u4e2d...',
  loadingDesc: '\u6b63\u5728\u6574\u7406\u65c5\u884c\u597d\u7269',
  loadFailed: '\u52a0\u8f7d\u5931\u8d25',
  retry: '\u91cd\u8bd5',
  aiRecommend: '\u63a8\u8350',
  aiRecommendSub: '\u7cbe\u9009\u597d\u7269',
  goSearch: '\u53bb\u641c\u7d22',
  matchPrefix: '\u5339\u914d',
  seckill: '\u9650\u65f6\u7279\u60e0',
  featured: '\u7cbe\u9009',
  guessLike: '\u731c\u4f60\u559c\u6b22',
  refreshBatch: '\u6362\u4e00\u6279',
  soldPrefix: '\u5df2\u552e',
  currency: '\uffe5',
  noGoods: '\u5f53\u524d\u6682\u65e0\u5546\u54c1\u6570\u636e',
  loadGoodsFailed: '\u5546\u54c1\u6570\u636e\u52a0\u8f7d\u5931\u8d25'
};

export default {
  name: 'ShopHome',
  data() {
    return {
      text: TEXT,
      loading: false,
      errorText: '',
      aiSummary: '',
      goods: [],
      banners: [
        {
          id: 1,
          title: '\u65c5\u884c\u597d\u7269',
          sub: '\u8f7b\u88c5\u51fa\u53d1\uff0c\u88c5\u5907\u5148\u884c',
          bg: 'linear-gradient(135deg, #ff6b35, #ffd166)'
        },
        {
          id: 2,
          title: '\u6237\u5916\u88c5\u5907',
          sub: '\u9732\u8425\u3001\u5f92\u6b65\u3001\u6444\u5f71\u4e00\u7ad9\u914d\u9f50',
          bg: 'linear-gradient(135deg, #1a6bb5, #06d6a0)'
        }
      ],
      categories: [
        { name: '\u884c\u674e\u7bb1\u5305', icon: '\u7bb1' },
        { name: '\u6444\u5f71\u88c5\u5907', icon: '\u62cd' },
        { name: '\u9732\u8425\u7528\u54c1', icon: '\u8425' },
        { name: '\u9632\u6652\u51fa\u884c', icon: '\u6652' },
        { name: '\u65c5\u884c\u7eaa\u5ff5', icon: '\u793c' }
      ]
    };
  },
  computed: {
    recommendList() {
      return this.goods.slice(0, 10);
    },
    seckillList() {
      return this.goods.slice(0, 6);
    },
    aiRecommend() {
      const reasons = [
        '\u9002\u5408\u957f\u9014\u51fa\u884c',
        '\u62cd\u7167\u643a\u5e26\u65b9\u4fbf',
        '\u8f7b\u4fbf\u6613\u6536\u7eb3',
        '\u8fd1\u671f\u70ed\u5356',
        '\u8bc4\u4ef7\u8868\u73b0\u7a33\u5b9a'
      ];
      return this.goods.slice(0, 5).map((item, index) => ({
        ...item,
        aiReason: reasons[index] || '\u9002\u5408\u65c5\u884c\u4f7f\u7528',
        matchScore: 96 - index * 3
      }));
    }
  },
  onLoad() {
    this.loadGoods();
  },
  onPullDownRefresh() {
    this.loadGoods();
  },
  methods: {
    async loadGoods() {
      this.loading = true;
      this.errorText = '';
      try {
        const { data } = await uni.$http.get('/goods/getGoodsList');
        if (data && data.code === 1 && Array.isArray(data.data)) {
          this.goods = data.data;
          if (!this.goods.length) {
            this.errorText = this.text.noGoods;
          }
        } else {
          this.goods = [];
          this.errorText = (data && data.msg) || this.text.loadGoodsFailed;
        }
      } catch (e) {
        this.goods = [];
        this.errorText = this.text.loadGoodsFailed;
      } finally {
        this.loading = false;
        uni.stopPullDownRefresh();
      }
      // 商品加载成功后，异步拉取 AI 导购推荐（失败不阻塞页面）
      this.loadAiRecommend();
    },
    async loadAiRecommend() {
      try {
        const userId = uni.getStorageSync('userId') || '0';
        const res = await agentService.productRecommend({
          userId,
          message: '帮我推荐几款适合旅行携带的商品'
        });
        // 后端返回 { code, msg, data: { response, goodsCount } }
        if (res && res.code === 1 && res.data && res.data.response) {
          this.aiSummary = res.data.response;
        }
      } catch (e) {
        // AI 推荐失败静默降级，不影响商城正常展示
        console.warn('AI 导购推荐获取失败', e);
        this.aiSummary = '';
      }
    },
    shuffleGoods() {
      this.goods = [...this.goods].reverse();
    },
    getSalesText(item) {
      if (item && typeof item.sales !== 'undefined') {
        return item.sales;
      }
      if (item && typeof item.stock !== 'undefined') {
        return 500 - (item.stock % 500);
      }
      return 128;
    },
    goDetail(item) {
      if (!item || !item.id) return;
      uni.navigateTo({ url: '/shop/product-detail?id=' + item.id });
    },
    goSearch() {
      uni.navigateTo({ url: '/shop/search' });
    },
    goCategory(item) {
      uni.navigateTo({
        url: '/shop/category-list?type=' + encodeURIComponent(item.name)
      });
    },
    goCategoryPage() {
      uni.navigateTo({ url: '/shop/category' });
    },
    scrollToSeckill() {
      uni.pageScrollTo({
        selector: '#seckill-section',
        duration: 300
      });
    },
    goCart() {
      uni.navigateTo({ url: '/shop/cart' });
    },
    goUser() {
      uni.navigateTo({ url: '/shop/user' });
    }
  }
};
</script>

<style lang="scss" scoped>
.shop-home { min-height: 100vh; background: #f5f7fa; padding: 18rpx 22rpx 40rpx; }
.search-bar { display: flex; align-items: center; gap: 16rpx; margin-bottom: 18rpx; }
.search-input { flex: 1; height: 76rpx; border-radius: 999rpx; background: #fff; display: flex; align-items: center; gap: 12rpx; padding: 0 24rpx; }
.search-icon { width: 34rpx; height: 34rpx; border-radius: 50%; background: #ff6b35; color: #fff; font-size: 20rpx; text-align: center; line-height: 34rpx; }
.placeholder { color: #999; font-size: 26rpx; }
.scan-btn { width: 96rpx; height: 76rpx; border-radius: 20rpx; background: #fff; display: flex; align-items: center; justify-content: center; color: #333; font-size: 24rpx; }
.banner { height: 210rpx; border-radius: 24rpx; overflow: hidden; margin-bottom: 20rpx; }
.banner-item { height: 100%; padding: 34rpx; display: flex; flex-direction: column; justify-content: center; }
.banner-title { color: #fff; font-size: 40rpx; font-weight: 800; }
.banner-sub { color: rgba(255,255,255,.86); font-size: 24rpx; margin-top: 10rpx; }
.category-entrance, .nav-functions { display: flex; background: #fff; border-radius: 22rpx; padding: 22rpx 12rpx; margin-bottom: 18rpx; }
.entrance-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8rpx; color: #333; font-size: 22rpx; }
.entrance-icon { width: 58rpx; height: 58rpx; border-radius: 18rpx; background: #fff3ee; color: #ff6b35; display: flex; align-items: center; justify-content: center; font-weight: 800; }
.nav-item { flex: 1; text-align: center; font-size: 24rpx; color: #ff6b35; font-weight: 700; }
.state-panel { background: #fff; border-radius: 22rpx; padding: 42rpx 24rpx; margin-bottom: 18rpx; display: flex; flex-direction: column; align-items: center; gap: 12rpx; }
.state-title { color: #1f2937; font-size: 30rpx; font-weight: 800; }
.state-desc { color: #8a94a6; font-size: 24rpx; text-align: center; }
.state-btn { margin-top: 8rpx; padding: 14rpx 34rpx; border-radius: 999rpx; background: #ff6b35; color: #fff; font-size: 24rpx; font-weight: 800; }
.section, .ai-shop-recommend { background: #fff; border-radius: 22rpx; padding: 22rpx; margin-bottom: 18rpx; }
.ai-summary-card { background: linear-gradient(135deg, #eef4ff, #fdf6ec); border-radius: 22rpx; padding: 22rpx; margin-bottom: 18rpx; }
.ai-summary-header { display: flex; align-items: center; gap: 12rpx; margin-bottom: 12rpx; }
.ai-summary-title { font-size: 30rpx; font-weight: 800; color: #1a1a1a; }
.ai-summary-badge { font-size: 20rpx; font-weight: 800; color: #fff; background: #2563eb; border-radius: 8rpx; padding: 2rpx 12rpx; }
.ai-summary-text { font-size: 25rpx; color: #334155; line-height: 1.6; }
.ai-summary-footer { display: flex; justify-content: flex-end; margin-top: 14rpx; }
.ai-summary-action { font-size: 24rpx; color: #ff6b35; font-weight: 800; }
.section-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18rpx; }
.section-title { font-size: 30rpx; font-weight: 800; color: #1a1a1a; }
.section-sub { display: block; margin-top: 6rpx; color: #8a94a6; font-size: 22rpx; }
.section-more { font-size: 23rpx; color: #ff6b35; }
.h-scroll { white-space: nowrap; }
.h-list { display: flex; gap: 16rpx; }
.ai-card { width: 300rpx; flex-shrink: 0; background: #f8fbff; border-radius: 18rpx; overflow: hidden; }
.ai-card image { width: 300rpx; height: 180rpx; }
.ai-card__info { padding: 14rpx; display: flex; flex-direction: column; gap: 8rpx; }
.ai-card__name { color: #1f2937; font-size: 24rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ai-card__reason { color: #64748b; font-size: 21rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ai-card__score { color: #08a88f; font-size: 21rpx; font-weight: 800; }
.mini-card { width: 160rpx; flex-shrink: 0; display: flex; flex-direction: column; gap: 8rpx; }
.mini-card image { width: 160rpx; height: 150rpx; border-radius: 16rpx; }
.mini-name { font-size: 22rpx; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.mini-price, .price { color: #ff6b35; font-weight: 800; }
.recommend-grid { display: flex; flex-wrap: wrap; gap: 16rpx; }
.product-card { width: calc(50% - 8rpx); background: #f8fbff; border-radius: 18rpx; overflow: hidden; }
.product-img { width: 100%; height: 260rpx; }
.product-info { padding: 14rpx; }
.product-name { font-size: 25rpx; color: #333; line-height: 36rpx; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; min-height: 72rpx; }
.product-price { display: flex; align-items: center; justify-content: space-between; margin-top: 12rpx; gap: 12rpx; }
.sales { color: #999; font-size: 21rpx; }
</style>
