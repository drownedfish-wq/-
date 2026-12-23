<template>
  <view class="reviews-page tn-safe-area-inset-bottom">
    <tn-nav-bar :isBack="true" title="商品评价" backgroundColor="#fff"></tn-nav-bar>
    <view class="page-wrap">
      <!-- 评分总览 -->
      <view class="score-overview">
        <view class="score-big">
          <text class="score-num">{{ avgScore }}</text>
          <text class="score-label">综合评分</text>
        </view>
        <view class="score-bars">
          <view v-for="s in starList" :key="s.star" class="score-bar-row">
            <text class="star-label">{{ s.star }}星</text>
            <view class="bar-track">
              <view class="bar-fill" :style="'width:'+s.pct+'%'"></view>
            </view>
            <text class="bar-pct">{{ s.pct }}%</text>
          </view>
        </view>
      </view>

      <!-- 筛选标签 -->
      <scroll-view scroll-x class="filter-scroll">
        <view class="filter-tabs">
          <view
            v-for="f in filters" :key="f"
            :class="activeFilter===f ? 'filter-tag filter-tag--active' : 'filter-tag'"
            @click="activeFilter=f"
          >{{ f }}</view>
        </view>
      </scroll-view>

      <!-- 评价列表 -->
      <view class="review-list">
        <view v-for="r in filteredReviews" :key="r.id" class="review-card">
          <view class="review-header">
            <view class="avatar" :style="'background:'+r.avatarBg">
              <image v-if="r.avatar" :src="r.avatar" class="avatar-img" mode="aspectFill"></image>
              <text v-else class="avatar-text">{{ r.nickname ? r.nickname[0] : '匿' }}</text>
            </view>
            <view class="review-meta">
              <text class="reviewer-name">{{ r.nickname || '匿名用户' }}</text>
              <view class="star-row">
                <text v-for="i in starRange" :key="i" :class="i<=(r.rating||5) ? 'star star--on' : 'star'">★</text>
              </view>
            </view>
            <text class="review-date">{{ r.displayDate }}</text>
          </view>
          <text class="review-content">{{ r.content }}</text>
          <!-- 图片 -->
          <view v-if="r.images && r.images.length" class="review-imgs">
            <image v-for="(img,i) in r.images" :key="i" :src="img" class="review-img" mode="aspectFill"></image>
          </view>
        </view>
        <!-- 空状态 -->
        <view v-if="filteredReviews.length === 0" class="review-empty">
          <text>暂无评价</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
// mock 降级数据
const MOCK_REVIEWS = [
  { id: 1, nickname: '旅行达人小李', rating: 5, createTime: '2026-03-10 12:00', content: '质量非常好！拍照效果一流，旅途中用着特别顺手，包装也很精致，快递很快，好评！', images: [], avatar: '' },
  { id: 2, nickname: '露营爱好者',   rating: 5, createTime: '2026-03-08 09:00', content: '一直在这家买旅行装备，品质有保证，客服服务也很好，值得推荐给朋友们！', images: [], avatar: '' },
  { id: 3, nickname: '摄影小白',     rating: 4, createTime: '2026-03-05 18:00', content: '整体不错，就是说明书有点简单，摸索了一会儿才搞明白。功能挺全的。', images: [], avatar: '' },
  { id: 4, nickname: '户外探险家',   rating: 5, createTime: '2026-02-28 15:00', content: '超级满意！颜值高，手感好，性价比超高，同类产品里算最好的了！', images: [], avatar: '' },
]

const BG_LIST = [
  'linear-gradient(135deg,#FF6B35,#FFD166)',
  'linear-gradient(135deg,#1a6bb5,#06D6A0)',
  'linear-gradient(135deg,#6a11cb,#2575fc)',
  'linear-gradient(135deg,#06D6A0,#118AB2)',
]

export default {
  name: 'Reviews',
  data() {
    return {
      goodsId: 0,
      activeFilter: '全部',
      filters: ['全部', '好评', '中评', '差评'],
      starList: [
        { star: 5, pct: 72 },
        { star: 4, pct: 18 },
        { star: 3, pct: 6  },
        { star: 2, pct: 2  },
        { star: 1, pct: 2  },
      ],
      reviews: [],        // 全量评价
      avgScore: '4.8',
      starRange: [1, 2, 3, 4, 5],  // 用数组替代 v-for="i in 5"
    }
  },
  computed: {
    filteredReviews() {
      if (this.activeFilter === '全部') return this.reviews
      if (this.activeFilter === '好评') return this.reviews.filter(r => r.rating >= 4)
      if (this.activeFilter === '中评') return this.reviews.filter(r => r.rating === 3)
      if (this.activeFilter === '差评') return this.reviews.filter(r => r.rating <= 2)
      return this.reviews
    }
  },
  onLoad(options) {
    if (options.id) this.goodsId = Number(options.id)
    this.loadReviews()
  },
  methods: {
    async loadReviews() {
      try {
        const { data } = await uni.$http.get('/goods/getReviews?goodsId=' + this.goodsId)
        if (data.code === 1 && data.data && data.data.length) {
          this.reviews = data.data.map((r, i) => {
            let imgs = []
            try { imgs = r.images ? JSON.parse(r.images) : [] } catch(e) { imgs = [] }
            return {
              ...r,
              images: imgs,
              avatarBg: BG_LIST[i % BG_LIST.length],
              displayDate: r.createTime ? String(r.createTime).substring(0, 10) : '',
            }
          })
          const sum = this.reviews.reduce((acc, r) => acc + (r.rating || 5), 0)
          this.avgScore = (sum / this.reviews.length).toFixed(1)
          this.calcStarBars()
        } else {
          this.useMock()
        }
      } catch (e) {
        this.useMock()
      }
    },
    useMock() {
      this.reviews = MOCK_REVIEWS.map((r, i) => ({
        ...r,
        avatarBg: BG_LIST[i % BG_LIST.length],
        displayDate: r.createTime ? r.createTime.substring(0, 10) : '',
      }))
    },
    calcStarBars() {
      const total = this.reviews.length || 1
      // Vue 2 响应式更新数组对象属性，必须用 $set 或整体替换数组
      this.starList = this.starList.map(s => {
        const count = this.reviews.filter(r => r.rating === s.star).length
        return { ...s, pct: Math.round((count / total) * 100) }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.reviews-page { background: #F5F7FA; min-height: 100vh; }
.page-wrap { padding-bottom: 40rpx; }

// 评分总览
.score-overview {
  display: flex; align-items: center; gap: 32rpx;
  background: #fff; padding: 32rpx 24rpx; margin-bottom: 16rpx;
}
.score-big { display: flex; flex-direction: column; align-items: center; flex-shrink: 0; }
.score-num { font-size: 72rpx; font-weight: 800; color: #FF6B35; line-height: 1; }
.score-label { font-size: 22rpx; color: #888; margin-top: 6rpx; }
.score-bars { flex: 1; display: flex; flex-direction: column; gap: 10rpx; }
.score-bar-row { display: flex; align-items: center; gap: 10rpx; }
.star-label { font-size: 22rpx; color: #888; width: 50rpx; flex-shrink: 0; }
.bar-track { flex: 1; height: 10rpx; background: #f0f0f0; border-radius: 10rpx; overflow: hidden; }
.bar-fill { height: 100%; background: linear-gradient(90deg, #FF6B35, #FFD166); border-radius: 10rpx; }
.bar-pct { font-size: 20rpx; color: #bbb; width: 60rpx; text-align: right; flex-shrink: 0; }

// 筛选
.filter-scroll { white-space: nowrap; background: #fff; padding: 0 24rpx 16rpx; margin-bottom: 16rpx; }
.filter-tabs { display: flex; gap: 16rpx; padding-top: 16rpx; }
.filter-tag {
  display: inline-flex; align-items: center; padding: 10rpx 24rpx;
  border-radius: 40rpx; background: #F5F7FA; font-size: 24rpx; color: #666;
  flex-shrink: 0;
  &--active { background: linear-gradient(135deg, #FF6B35, #FFD166); color: #fff; font-weight: 600; }
}

// 评价列表
.review-list { padding: 0 24rpx; }
.review-card {
  background: #fff; border-radius: 20rpx; padding: 24rpx;
  margin-bottom: 16rpx; box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.06);
}
.review-header { display: flex; align-items: center; gap: 16rpx; margin-bottom: 16rpx; }
.avatar {
  width: 68rpx; height: 68rpx; border-radius: 50%; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
}
.avatar-text { font-size: 28rpx; color: #fff; font-weight: 700; }
.review-meta { flex: 1; display: flex; flex-direction: column; gap: 6rpx; }
.reviewer-name { font-size: 26rpx; color: #333; font-weight: 600; }
.star-row { display: flex; gap: 4rpx; }
.star { font-size: 22rpx; color: #ddd; &--on { color: #FFD166; } }
.review-date { font-size: 22rpx; color: #bbb; flex-shrink: 0; }
.review-content { font-size: 28rpx; color: #444; line-height: 44rpx; margin-bottom: 16rpx; }
.review-imgs { display: flex; gap: 12rpx; margin-bottom: 14rpx; }
.review-img { width: 160rpx; height: 160rpx; border-radius: 12rpx; }
.review-spec { font-size: 22rpx; color: #bbb; }
.avatar-img { width: 68rpx; height: 68rpx; border-radius: 50%; }
.review-empty { text-align: center; color: #bbb; font-size: 26rpx; padding: 60rpx 0; }
</style>
