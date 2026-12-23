<template>
  <view class="rl-root">
    <!-- 顶部沉浸式搜索栏 -->
    <view class="rl-header">
      <view class="rl-header__back" @click="goBack">
        <uni-icons type="left" size="20" color="#1e293b"></uni-icons>
      </view>
      <view class="rl-search-box">
        <uni-icons type="search" size="16" color="#94a3b8"></uni-icons>
        <input
          class="rl-search-input"
          v-model="searchKeyword"
          placeholder="搜索路线或目的地"
          placeholder-class="rl-search-placeholder"
          @confirm="handleSearch"
          confirm-type="search"
        />
        <view v-if="searchKeyword" class="rl-search-clear" @click="clearSearch">
          <uni-icons type="closeempty" size="14" color="#94a3b8"></uni-icons>
        </view>
      </view>
      <view class="rl-search-btn" @click="handleSearch">搜索</view>
    </view>

    <!-- AI推荐提示 -->
    <view v-if="fromAI" class="rl-ai-banner">
      <text class="rl-ai-banner__icon">✨</text>
      <text class="rl-ai-banner__text">以下路线由 AI 为你智能生成</text>
    </view>

    <!-- 分类筛选 Tab -->
    <scroll-view scroll-x class="rl-tabs" :scroll-left="tabScrollLeft">
      <view class="rl-tabs__inner">
        <view
          v-for="(cat, i) in categories"
          :key="i"
          class="rl-tab"
          :class="{ 'rl-tab--active': activeCategory === cat }"
          @click="selectCategory(cat)"
        >{{ cat }}</view>
      </view>
    </scroll-view>

    <!-- 路线列表 -->
    <scroll-view
      scroll-y
      class="rl-list"
      @scrolltolower="loadMore"
    >
      <!-- 加载中骨架 -->
      <view v-if="loading && routes.length === 0" class="rl-skeleton">
        <view v-for="i in 4" :key="i" class="rl-skeleton-card">
          <view class="rl-skeleton-img"></view>
          <view class="rl-skeleton-body">
            <view class="rl-skeleton-line rl-skeleton-line--lg"></view>
            <view class="rl-skeleton-line rl-skeleton-line--sm"></view>
          </view>
        </view>
      </view>

      <!-- 卡片列表 -->
      <view v-else class="rl-cards">
        <view
          v-for="(route, idx) in routes"
          :key="route.id"
          class="rl-card"
          @click="viewDetail(route.id)"
        >
          <!-- 封面图 + 渐变遮罩 -->
          <view class="rl-card__img-wrap">
            <image
              :src="route.image || 'https://pic4.zhimg.com/80/v2-d1c477cac4f61e373ea95593b45ef253_1440w.webp'"
              mode="aspectFill"
              class="rl-card__img"
            ></image>
            <view class="rl-card__mask"></view>
            <!-- 左下：天数晚数 -->
            <view class="rl-card__days-badge">{{ route.days }}天{{ route.nights }}晚</view>
            <!-- 右上：AI推荐标识 -->
            <view v-if="route.type === 'AI推荐'" class="rl-card__ai-badge">AI推荐</view>
          </view>
          <!-- 信息区 -->
          <view class="rl-card__body">
            <text class="rl-card__title">{{ route.title }}</text>
            <view class="rl-card__meta">
              <view class="rl-card__dest">
                <uni-icons type="location" size="12" color="#94a3b8"></uni-icons>
                <text>{{ route.destination }}</text>
              </view>
              <text class="rl-card__price">¥{{ route.price }}<text class="rl-card__price-unit">/人</text></text>
            </view>
            <!-- 特色标签 -->
            <view class="rl-card__tags">
              <text
                v-for="(tag, ti) in parseFeatures(route.features)"
                :key="ti"
                class="rl-card__tag"
              >{{ tag }}</text>
              <text class="rl-card__type">{{ route.type }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-if="!loading && routes.length === 0" class="rl-empty">
        <text class="rl-empty__icon">🗺️</text>
        <text class="rl-empty__text">暂无符合条件的路线</text>
        <text class="rl-empty__sub">换个关键词试试？</text>
      </view>

      <!-- 加载更多 -->
      <view class="rl-load-more" v-if="routes.length > 0">
        <text v-if="loading">加载中...</text>
        <text v-else-if="hasMore" @click="loadMore">上滑加载更多</text>
        <text v-else>已显示全部路线</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  name: 'RouteList',
  data() {
    return {
      searchKeyword: '',
      activeCategory: '全部',
      categories: ['全部'],
      routes: [],
      hasMore: true,
      loading: false,
      page: 1,
      pageSize: 10,
      fromAI: false,
      sessionId: '',
      tabScrollLeft: 0
    };
  },
  onLoad(options) {
    if (options.dest) {
      this.searchKeyword = decodeURIComponent(options.dest);
    }
    if (options.fromAI === '1') {
      this.fromAI = true;
    }
    if (options.sessionId) {
      this.sessionId = decodeURIComponent(options.sessionId);
    }
    this.loadCategories();
    this.loadRoutes(true);
  },
  methods: {
    goBack() {
      uni.navigateBack();
    },

    async loadCategories() {
      try {
        const res = await uni.$http.get('/route/getCategories');
        if (res.data && res.data.code === 1) {
          this.categories = ['全部', ...(res.data.data || []).filter(c => c !== '全部')];
        }
      } catch (e) {}
    },

    async loadRoutes(reset = false) {
      if (this.loading) return;
      if (reset) {
        this.page = 1;
        this.routes = [];
        this.hasMore = true;
      }
      this.loading = true;
      try {
        const params = {
          page: this.page,
          pageSize: this.pageSize,
          keyword: this.searchKeyword || '',
          category: this.activeCategory === '全部' ? '' : this.activeCategory
        };
        if (this.sessionId) {
          params.sessionId = this.sessionId;
        }
        const res = await uni.$http.get('/route/getRouteList', params);
        if (res.data && res.data.code === 1) {
          const raw = res.data.data || {};
          const list = Array.isArray(raw) ? raw : (raw.list || []);
          const total = raw.total || list.length;
          const mapped = list.map(item => ({
            id: item.id,
            title: item.title || '未知路线',
            destination: item.destination || '',
            days: item.days || 3,
            nights: item.nights || 2,
            type: item.type || 'AI推荐',
            price: item.price || 0,
            image: item.image || '',
            features: item.features || '[]'
          }));
          this.routes = reset ? mapped : [...this.routes, ...mapped];
          this.hasMore = this.routes.length < total;
          this.page++;
        } else if (this.fromAI && this.sessionId && reset) {
          // AI 会话进入时，明确提示暂无可用路线
          uni.showToast({ title: '当前 AI 暂未生成可用路线', icon: 'none' });
        }
      } catch (e) {
        uni.showToast({ title: '加载失败，请重试', icon: 'none' });
      } finally {
        this.loading = false;
      }
    },

    handleSearch() {
      this.loadRoutes(true);
    },

    clearSearch() {
      this.searchKeyword = '';
      this.loadRoutes(true);
    },

    selectCategory(cat) {
      this.activeCategory = cat;
      this.loadRoutes(true);
    },

    loadMore() {
      if (this.hasMore && !this.loading) {
        this.loadRoutes(false);
      }
    },

    viewDetail(id) {
      const sid = this.sessionId ? '&sessionId=' + encodeURIComponent(this.sessionId) : '';
      uni.navigateTo({ url: '/routePages/route-detail?id=' + id + sid });
    },

    parseFeatures(featuresStr) {
      try {
        const arr = JSON.parse(featuresStr || '[]');
        return arr.filter(Boolean).slice(0, 3);
      } catch {
        return [];
      }
    }
  }
};
</script>

<style lang="scss" scoped>
$blue: #2563eb;
$blue-l: #eff6ff;
$text: #1e293b;
$text-s: #64748b;
$border: #e2e8f0;
$bg: #f8fafc;
$white: #fff;
$radius: 20rpx;

.rl-root {
  min-height: 100vh;
  background: $bg;
  display: flex;
  flex-direction: column;
}

/* 顶部搜索栏 */
.rl-header {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-top));
  padding-top: calc(20rpx + env(safe-area-inset-top));
  background: rgba(255,255,255,.96);
  backdrop-filter: blur(16px);
  border-bottom: 1rpx solid $border;

  &__back {
    width: 64rpx; height: 64rpx;
    display: flex; align-items: center; justify-content: center;
    border-radius: 50%; background: $bg;
    flex-shrink: 0;
  }
}

.rl-search-box {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12rpx;
  height: 72rpx;
  background: $bg;
  border: 1rpx solid $border;
  border-radius: 36rpx;
  padding: 0 24rpx;
}

.rl-search-input {
  flex: 1;
  font-size: 28rpx;
  color: $text;
  height: 100%;
}

.rl-search-placeholder { color: #94a3b8; }

.rl-search-clear { display: flex; align-items: center; }

.rl-search-btn {
  flex-shrink: 0;
  height: 72rpx;
  padding: 0 28rpx;
  background: $blue;
  color: $white;
  border-radius: 36rpx;
  display: flex; align-items: center; justify-content: center;
  font-size: 26rpx; font-weight: 600;
}

/* AI推荐提示 */
.rl-ai-banner {
  margin: 20rpx 24rpx 0;
  padding: 18rpx 24rpx;
  background: linear-gradient(135deg, #eff6ff, #f0fdf4);
  border: 1rpx solid #bfdbfe;
  border-radius: $radius;
  display: flex; align-items: center; gap: 12rpx;
  &__icon { font-size: 28rpx; }
  &__text { font-size: 26rpx; color: $blue; font-weight: 600; }
}

/* 分类 Tab */
.rl-tabs {
  flex-shrink: 0;
  background: $white;
  border-bottom: 1rpx solid $border;
  &__inner {
    display: inline-flex;
    gap: 0;
    padding: 0 16rpx;
  }
}

.rl-tab {
  display: inline-flex; align-items: center; justify-content: center;
  height: 88rpx;
  padding: 0 28rpx;
  font-size: 28rpx;
  color: $text-s;
  white-space: nowrap;
  border-bottom: 4rpx solid transparent;
  transition: all .2s;

  &--active {
    color: $blue;
    font-weight: 700;
    border-bottom-color: $blue;
  }
}

/* 列表 */
.rl-list {
  flex: 1;
  height: 0;
}

.rl-cards {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

/* 卡片 */
.rl-card {
  background: $white;
  border-radius: $radius;
  overflow: hidden;
  box-shadow: 0 2rpx 16rpx rgba(0,0,0,.07);
  &:active { opacity: .92; transform: scale(.99); }

  &__img-wrap {
    position: relative;
    width: 100%;
    height: 380rpx;
    overflow: hidden;
  }
  &__img { width: 100%; height: 100%; }
  &__mask {
    position: absolute; inset: 0;
    background: linear-gradient(to bottom, transparent 40%, rgba(0,0,0,.55) 100%);
  }
  &__days-badge {
    position: absolute; left: 20rpx; bottom: 20rpx;
    background: rgba(0,0,0,.6);
    color: #fff; font-size: 22rpx; font-weight: 600;
    padding: 6rpx 16rpx; border-radius: 20rpx;
    backdrop-filter: blur(4px);
  }
  &__ai-badge {
    position: absolute; right: 20rpx; top: 20rpx;
    background: linear-gradient(135deg, #7c3aed, $blue);
    color: $white; font-size: 20rpx; font-weight: 700;
    padding: 6rpx 16rpx; border-radius: 20rpx;
  }

  &__body { padding: 24rpx; }
  &__title {
    display: block;
    font-size: 32rpx; font-weight: 700; color: $text;
    margin-bottom: 12rpx;
    overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  }
  &__meta {
    display: flex; align-items: center; justify-content: space-between;
    margin-bottom: 16rpx;
  }
  &__dest {
    display: flex; align-items: center; gap: 6rpx;
    font-size: 24rpx; color: $text-s;
  }
  &__price {
    font-size: 34rpx; font-weight: 800; color: #ef4444;
  }
  &__price-unit { font-size: 22rpx; font-weight: 400; }
  &__tags {
    display: flex; flex-wrap: wrap; gap: 10rpx;
    align-items: center;
  }
  &__tag {
    padding: 6rpx 16rpx;
    background: #f0fdf4; color: #16a34a;
    border-radius: 20rpx; font-size: 20rpx;
  }
  &__type {
    padding: 6rpx 16rpx;
    background: $blue-l; color: $blue;
    border-radius: 20rpx; font-size: 20rpx;
  }
}

/* 骨架屏 */
.rl-skeleton {
  padding: 24rpx;
  display: flex; flex-direction: column; gap: 24rpx;
}
.rl-skeleton-card {
  background: $white; border-radius: $radius; overflow: hidden;
}
.rl-skeleton-img {
  width: 100%; height: 380rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-shine 1.4s infinite;
}
.rl-skeleton-body { padding: 24rpx; }
.rl-skeleton-line {
  height: 24rpx; border-radius: 12rpx; margin-bottom: 16rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-shine 1.4s infinite;
  &--lg { width: 70%; }
  &--sm { width: 45%; }
}
@keyframes skeleton-shine {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* 空状态 */
.rl-empty {
  padding: 120rpx 0;
  display: flex; flex-direction: column; align-items: center; gap: 16rpx;
  &__icon { font-size: 80rpx; }
  &__text { font-size: 30rpx; color: $text-s; font-weight: 600; }
  &__sub { font-size: 26rpx; color: #94a3b8; }
}

/* 加载更多 */
.rl-load-more {
  text-align: center; padding: 32rpx;
  font-size: 26rpx; color: #94a3b8;
}
</style>



