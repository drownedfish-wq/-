<template>
  <view class="route-detail-container">
    <tn-nav-bar fixed :isBack="true" title="??" :bottomShadow="true"></tn-nav-bar>

    <view class="route-banner">
      <swiper :autoplay="true" :interval="3000" :duration="500" indicator-dots>
        <swiper-item v-for="(img, index) in routeImages" :key="index">
          <image :src="img" mode="aspectFill" class="banner-img"></image>
        </swiper-item>
      </swiper>
    </view>

    <view class="route-info-section">
      <view class="route-title">{{ routeDetail.title || 'AI??' }}</view>
      <view class="route-basic-info tn-flex tn-flex-row-wrap">
        <view class="info-item">
          <text class="info-label">???</text>
          <text class="info-value">{{ routeDetail.destination || '-' }}</text>
        </view>
        <view class="info-item">
          <text class="info-label">???</text>
          <text class="info-value">{{ routeDetail.days || 0 }}Text{{ routeDetail.nights || 0 }}Text</text>
        </view>
        <view class="info-item">
          <text class="info-label">???</text>
          <text class="info-value">{{ routeDetail.travelType || '??' }}</text>
        </view>
      </view>
      <view class="route-price-section tn-flex tn-flex-row-between tn-flex-row-center">
        <view class="price-info">
          <text class="price-label">???</text>
          <text class="price-value">? {{ routeDetail.price || 0 }}Text</text>
        </view>
        <button class="ai-plan-btn" @click="goAIPlan">AI??</button>
      </view>
    </view>

    <view class="features-section" v-if="features.length">
      <view class="section-title">??</view>
      <view class="features-list tn-flex tn-flex-row-wrap">
        <view class="feature-tag" v-for="(feature, index) in features" :key="index">{{ feature }}</view>
      </view>
    </view>

    <view class="highlights-section" v-if="highlights.length">
      <view class="section-title">??</view>
      <view class="highlights-list">
        <view class="highlight-item tn-flex" v-for="(item, index) in highlights" :key="index">
          <view class="highlight-icon">{{ index + 1 }}</view>
          <view class="highlight-text">{{ item }}</view>
        </view>
      </view>
    </view>

    <view class="itinerary-section" v-if="itinerary.length">
      <view class="section-title">??</view>
      <view class="itinerary-list">
        <view class="itinerary-day" v-for="(day, index) in itinerary" :key="index">
          <view class="day-header tn-flex tn-flex-row-between">
            <view class="day-title">Text{{ index + 1 }}Text</view>
            <view class="day-date">{{ day.date || '' }}</view>
          </view>
          <view class="day-content" v-html="day.content"></view>
        </view>
      </view>
    </view>

    <view class="service-section" v-if="recommendedHotels.length">
      <view class="section-title tn-flex tn-flex-row-between tn-flex-row-center">
        <text>推荐酒店</text>
        <text class="section-link" @click="goHotelList">更多</text>
      </view>
      <scroll-view scroll-x class="service-scroll">
        <view class="service-row">
          <view class="service-card" v-for="hotel in recommendedHotels" :key="hotel.id" @click="goHotelDetail(hotel)">
            <image class="service-image" :src="hotel.image" mode="aspectFill"></image>
            <view class="service-body">
              <text class="service-name">{{ hotel.name }}</text>
              <text class="service-meta">⭐ {{ hotel.rating }} · {{ hotel.price }}</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>
    <view class="service-section" v-else-if="routeDetail.destination">
      <view class="section-title tn-flex tn-flex-row-between tn-flex-row-center">
        <text>推荐酒店</text>
        <text class="section-link" @click="goHotelList">去看看</text>
      </view>
      <view class="empty-hint">
        <text class="empty-hint-text">暂无推荐酒店，点击去看看全部酒店</text>
      </view>
    </view>

    <view class="service-section" v-if="recommendedFoods.length">
      <view class="section-title tn-flex tn-flex-row-between tn-flex-row-center">
        <text>推荐美食</text>
        <text class="section-link" @click="goFoodList">更多</text>
      </view>
      <scroll-view scroll-x class="service-scroll">
        <view class="service-row">
          <view class="service-card" v-for="food in recommendedFoods" :key="food.id" @click="goFoodDetail(food)">
            <image class="service-image" :src="food.image" mode="aspectFill"></image>
            <view class="service-body">
              <text class="service-name">{{ food.name }}</text>
              <text class="service-meta">⭐ {{ food.rating }} · {{ food.price }}</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>
    <view class="service-section" v-else-if="routeDetail.destination">
      <view class="section-title tn-flex tn-flex-row-between tn-flex-row-center">
        <text>推荐美食</text>
        <text class="section-link" @click="goFoodList">去看看</text>
      </view>
      <view class="empty-hint">
        <text class="empty-hint-text">暂无推荐美食，点击去看看全部美食</text>
      </view>
    </view>

    <view class="cost-section" v-if="costIncludes.length || costExcludes.length">
      <view class="section-title">??</view>
      <view class="cost-content">
        <view class="cost-item" v-for="(item, index) in costIncludes" :key="index">
          <view class="cost-icon">✓</view>
          <view class="cost-text">{{ item }}</view>
        </view>
        <view class="cost-divider" v-if="costExcludes.length"></view>
        <view class="cost-excludes-title" v-if="costExcludes.length">???</view>
        <view class="cost-item" v-for="(item, index) in costExcludes" :key="index">
          <view class="cost-icon">×</view>
          <view class="cost-text">{{ item }}</view>
        </view>
      </view>
    </view>

    <view class="notice-section" v-if="notices.length">
      <view class="section-title">??</view>
      <view class="notice-list">
        <view class="notice-item" v-for="(item, index) in notices" :key="index">
          <view class="notice-text">{{ item }}</view>
        </view>
      </view>
    </view>

    <view class="bottom-action-bar tn-flex tn-flex-row-between tn-flex-row-center">
      <view class="action-right tn-flex">
        <button class="action-btn ai-entry-btn" @click="goAIPlan">AI??</button>
        <button class="action-btn book-btn" @click="bookRoute">??</button>
      </view>
    </view>

    <view class="loading-state" v-if="loading">
      <text class="loading-text">??...</text>
    </view>

    <view class="error-state" v-if="error">
      <text class="error-text">{{ error }}</text>
      <button class="retry-btn" @click="loadRouteDetail">??</button>
    </view>
  </view>
</template>

<script>
export default {
  name: 'RouteDetail',
  data() {
    return {
      routeId: '',
      routeDetail: {
        title: '',
        destination: '',
        days: 0,
        nights: 0,
        travelType: '',
        category: '',
        price: 0,
        sales: 0,
        image: '',
        features: '',
        highlights: '',
        itinerary: '',
        cost: '',
        notice: '',
        relatedHotelIds: '[]',
        relatedFoodIds: '[]',
        routeDetail: '{}'
      },
      routeImages: [],
      features: [],
      highlights: [],
      itinerary: [],
      costIncludes: [],
      costExcludes: [],
      notices: [],
      relatedHotelIds: [],
      relatedFoodIds: [],
      recommendedHotels: [],
      recommendedFoods: [],
      loading: true,
      error: ''
    };
  },
  onLoad(options) {
    if (options.id) {
      this.routeId = options.id;
      this.loadRouteDetail();
    } else {
      this.error = '??ID';
      this.loading = false;
    }
  },
  methods: {
    parseJsonArray(value, fallback = []) {
      if (Array.isArray(value)) return value;
      if (!value) return fallback;
      try {
        const data = JSON.parse(value);
        return Array.isArray(data) ? data : fallback;
      } catch (e) {
        return fallback;
      }
    },
    parseJsonObject(value, fallback = {}) {
      if (value && typeof value === 'object' && !Array.isArray(value)) return value;
      if (!value) return fallback;
      try {
        const data = JSON.parse(value);
        return data && typeof data === 'object' ? data : fallback;
      } catch (e) {
        return fallback;
      }
    },
    loadRouteDetail() {
      this.loading = true;
      this.error = '';
      uni.$http.get(`/route/detail/${this.routeId}`).then((res) => {
        if (res.data && res.data.code === 1) {
          this.routeDetail = res.data.data || {};
          this.initRouteData();
          this.loadRelatedServices();
        } else {
          this.error = res.data ? res.data.msg : '??';
        }
        this.loading = false;
      }).catch((err) => {
        console.error('??:', err);
        this.error = '??,??';
        this.loading = false;
      });
    },
    initRouteData() {
      if (this.routeDetail.image) {
        if (typeof this.routeDetail.image === 'string') {
          this.routeImages = [this.routeDetail.image];
        } else if (Array.isArray(this.routeDetail.image)) {
          this.routeImages = this.routeDetail.image;
        }
      } else {
        this.routeImages = ['/static/images/route-default.png'];
      }

      this.features = this.parseJsonArray(this.routeDetail.features, []);
      this.highlights = this.parseJsonArray(this.routeDetail.highlights, []);

      const itineraryData = this.parseJsonArray(this.routeDetail.itinerary, []);
      this.itinerary = itineraryData.map((item, index) => {
        return {
          date: `Text${index + 1}Text`,
          content: typeof item === 'string' ? item : JSON.stringify(item)
        };
      });

      const costData = this.parseJsonObject(this.routeDetail.cost, {});
      this.costIncludes = Array.isArray(costData.includes) ? costData.includes : [];
      this.costExcludes = Array.isArray(costData.excludes) ? costData.excludes : [];
      this.notices = this.parseJsonArray(this.routeDetail.notice, []);

      const detailExt = this.parseJsonObject(this.routeDetail.routeDetail, {});
      const extHotelIds = this.parseJsonArray(detailExt.relatedHotelIds, []);
      const extFoodIds = this.parseJsonArray(detailExt.relatedFoodIds, []);

      this.relatedHotelIds = this.parseJsonArray(this.routeDetail.relatedHotelIds, extHotelIds).map(id => Number(id)).filter(Boolean);
      this.relatedFoodIds = this.parseJsonArray(this.routeDetail.relatedFoodIds, extFoodIds).map(id => Number(id)).filter(Boolean);
    },
    async loadRelatedServices() {
      const directHotels = Array.isArray(this.routeDetail.relatedHotels) ? this.routeDetail.relatedHotels : [];
      const directFoods = Array.isArray(this.routeDetail.relatedFoods) ? this.routeDetail.relatedFoods : [];

      if (directHotels.length) {
        this.recommendedHotels = directHotels.slice(0, 6).map(item => ({
          id: item.id || item.hotelId,
          name: item.name || item.hotelName || '??',
          image: item.imageUrl || item.hotelImage || item.hotelImg || item.image || '/static/images/hotel-default.png',
          rating: item.score || item.rating || 4.6,
          price: item.price || item.minPrice ? `? ${item.price || item.minPrice}/Text` : '??'
        }));
      }
      if (directFoods.length) {
        this.recommendedFoods = directFoods.slice(0, 6).map(item => ({
          id: item.id || item.foodId,
          name: item.name || '??',
          image: item.displayImage || item.image || '/static/images/food-default.png',
          rating: item.rating || 4.6,
          price: item.avgPrice || item.price ? `? ${item.avgPrice || item.price}/Text` : '??'
        }));
      }

      const tasks = [];
      if (!this.recommendedHotels.length) tasks.push(this.loadRelatedHotels());
      if (!this.recommendedFoods.length) tasks.push(this.loadRelatedFoods());
      if (tasks.length) {
        await Promise.all(tasks);
      }
    },
    async loadRelatedHotels() {
      try {
        const res = await uni.$http.get('/hotel/list', {
          keyword: this.routeDetail.destination || '',
          page: 1,
          pageSize: 20
        });
        const data = res && res.data ? res.data : {};
        if (data.code !== 1) return;
        const list = Array.isArray(data.data) ? data.data : ((data.data && data.data.list) || []);
        const matched = this.relatedHotelIds.length
          ? list.filter(item => this.relatedHotelIds.includes(Number(item.id || item.hotelId)))
          : list;
        this.recommendedHotels = matched.slice(0, 6).map(item => ({
          id: item.id || item.hotelId,
          name: item.name || item.hotelName || '??',
          image: item.imageUrl || item.hotelImage || item.hotelImg || item.image || '/static/images/hotel-default.png',
          rating: item.score || item.rating || 4.6,
          price: item.price || item.minPrice ? `? ${item.price || item.minPrice}/Text` : '??'
        }));
      } catch (e) {
        this.recommendedHotels = [];
      }
    },
    async loadRelatedFoods() {
      try {
        const res = await uni.$http.get('/food/getFoodByCategory', {
          category: 'Text',
          keyword: this.routeDetail.destination || ''
        });
        const data = res && res.data ? res.data : {};
        if (data.code !== 1) return;
        const list = Array.isArray(data.data) ? data.data : [];
        const matched = this.relatedFoodIds.length
          ? list.filter(item => this.relatedFoodIds.includes(Number(item.id || item.foodId)))
          : list;
        this.recommendedFoods = matched.slice(0, 6).map(item => ({
          id: item.id || item.foodId,
          name: item.name || '??',
          image: item.displayImage || item.image || '/static/images/food-default.png',
          rating: item.rating || 4.6,
          price: item.avgPrice || item.price ? `? ${item.avgPrice || item.price}/Text` : '??'
        }));
      } catch (e) {
        this.recommendedFoods = [];
      }
    },
    goAIPlan() {
      uni.navigateTo({
        url: '/routePages/route-create,routeId=' + this.routeId
      });
    },
    goHotelList() {
      const keyword = encodeURIComponent(this.routeDetail.destination || '');
      uni.navigateTo({
        url: '/hotelPages/hotel-list' + (keyword ? ('?keyword=' + keyword) : '')
      });
    },
    goFoodList() {
      const keyword = encodeURIComponent(this.routeDetail.destination || '');
      uni.navigateTo({
        url: '/foodPages/food-list' + (keyword ? ('?keyword=' + keyword) : '')
      });
    },
    goHotelDetail(hotel) {
      if (!hotel || !hotel.id) return;
      uni.navigateTo({ url: '/hotelPages/hotel-detail?id=' + hotel.id });
    },
    goFoodDetail(food) {
      if (!food || !food.id) return;
      uni.navigateTo({ url: '/foodPages/food-detail?id=' + food.id });
    },
    bookRoute() {
      uni.$http.post('/routeOrder/createOrder', {
        userId: uni.getStorageSync('userId') || 1,
        routeId: this.routeId,
        routeTitle: this.routeDetail.title,
        routeImage: this.routeImages[0] || '',
        destination: this.routeDetail.destination,
        days: this.routeDetail.days,
        nights: this.routeDetail.nights,
        price: this.routeDetail.price
      }).then((res) => {
        if (res.data && res.data.code === 1) {
          uni.$showMsg('??');
          uni.navigateTo({ url: '/routePages/route-order' });
        } else {
          uni.$showMsg(res.data ? res.data.msg : '??');
        }
      }).catch((err) => {
        console.error('??:', err);
        uni.$showMsg('??,??');
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.route-detail-container {
  padding-top: 80rpx;
  background-color: #f5f7fb;
  min-height: 100vh;
}

.route-banner {
  width: 100%;
  height: 400rpx;
  overflow: hidden;
}

.banner-img {
  width: 100%;
  height: 100%;
}

.route-info-section,
.features-section,
.highlights-section,
.itinerary-section,
.service-section,
.cost-section,
.notice-section {
  padding: 20rpx;
  background-color: #fff;
  margin-bottom: 12rpx;
}

.empty-hint {
  padding: 30rpx 20rpx;
  text-align: center;
}

.empty-hint-text {
  font-size: 26rpx;
  color: #9ca3af;
}

.route-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #222;
  margin-bottom: 16rpx;
}

.route-basic-info {
  gap: 20rpx;
  margin-bottom: 16rpx;
}

.info-label {
  font-size: 26rpx;
  color: #667085;
}

.info-value {
  font-size: 26rpx;
  color: #1f2937;
}

.route-price-section {
  padding-top: 16rpx;
  border-top: 1px solid #eef2f6;
}

.price-label {
  font-size: 28rpx;
  color: #667085;
}

.price-value {
  font-size: 40rpx;
  font-weight: 700;
  color: #ef4444;
}

.ai-plan-btn {
  min-width: 180rpx;
  height: 64rpx;
  line-height: 64rpx;
  border-radius: 32rpx;
  border: none;
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
  color: #fff;
  font-size: 24rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 14rpx;
}

.section-link {
  font-size: 24rpx;
  color: #2563eb;
}

.features-list {
  gap: 12rpx;
}

.feature-tag {
  padding: 8rpx 18rpx;
  border-radius: 20rpx;
  font-size: 24rpx;
  background-color: #eaf2ff;
  color: #2563eb;
}

.highlight-item {
  margin-bottom: 14rpx;
  gap: 12rpx;
}

.highlight-icon {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  background: #2563eb;
  color: #fff;
  text-align: center;
  line-height: 36rpx;
  font-size: 22rpx;
}

.highlight-text {
  flex: 1;
  font-size: 26rpx;
  color: #1f2937;
  line-height: 1.5;
}

.itinerary-day {
  margin-bottom: 16rpx;
  padding: 16rpx;
  background: #f8fbff;
  border-radius: 12rpx;
}

.day-title {
  font-size: 26rpx;
  font-weight: 700;
  color: #1f2937;
}

.day-date {
  font-size: 22rpx;
  color: #6b7280;
}

.day-content {
  margin-top: 10rpx;
  font-size: 24rpx;
  line-height: 1.6;
  color: #334155;
}

.service-scroll {
  white-space: nowrap;
}

.service-row {
  display: inline-flex;
  gap: 16rpx;
  padding-bottom: 6rpx;
}

.service-card {
  width: 280rpx;
  border-radius: 14rpx;
  overflow: hidden;
  background: #fff;
  border: 1px solid #edf2f7;
  box-shadow: 0 6rpx 20rpx rgba(15, 23, 42, 0.06);
}

.service-image {
  width: 100%;
  height: 160rpx;
}

.service-body {
  padding: 12rpx;
}

.service-name {
  display: block;
  font-size: 24rpx;
  color: #1f2937;
  font-weight: 600;
}

.service-meta {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #64748b;
}

.cost-item {
  display: flex;
  gap: 10rpx;
  margin-bottom: 10rpx;
}

.cost-icon {
  width: 28rpx;
  text-align: center;
  color: #10b981;
  font-weight: 700;
}

.cost-text {
  flex: 1;
  font-size: 24rpx;
  color: #334155;
}

.cost-divider {
  height: 1px;
  background: #e5e7eb;
  margin: 12rpx 0;
}

.cost-excludes-title {
  font-size: 24rpx;
  color: #ef4444;
  margin-bottom: 8rpx;
}

.notice-item {
  margin-bottom: 10rpx;
}

.notice-text {
  font-size: 24rpx;
  color: #334155;
  line-height: 1.5;
}

.bottom-action-bar {
  position: sticky;
  bottom: 0;
  z-index: 20;
  background: #fff;
  border-top: 1px solid #e5e7eb;
  padding: 14rpx 20rpx calc(14rpx + env(safe-area-inset-bottom));
}

.action-right {
  width: 100%;
  gap: 12rpx;
}

.action-btn {
  flex: 1;
  height: 76rpx;
  border-radius: 38rpx;
  border: none;
  font-size: 28rpx;
  font-weight: 600;
}

.ai-entry-btn {
  background: #eff6ff;
  color: #1d4ed8;
}

.book-btn {
  background: linear-gradient(135deg, #f97316, #ef4444);
  color: #fff;
}

.loading-state,
.error-state {
  padding: 60rpx 20rpx;
  text-align: center;
}

.loading-text,
.error-text {
  font-size: 26rpx;
  color: #667085;
}

.retry-btn {
  margin-top: 16rpx;
  padding: 0 30rpx;
  height: 64rpx;
  line-height: 64rpx;
  border-radius: 32rpx;
  border: none;
  background: #2563eb;
  color: #fff;
  font-size: 24rpx;
}
</style>
