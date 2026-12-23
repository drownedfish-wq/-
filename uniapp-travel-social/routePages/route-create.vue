<template>
  <view class="rc-root">

    <!-- 顶部导航 -->
    <view class="rc-nav" :style="{ paddingTop: navPadTop + 'px' }">
      <view class="rc-nav__back" @click="goBack">
        <uni-icons type="left" size="20" color="#fff"></uni-icons>
      </view>
      <text class="rc-nav__title">行程规划</text>
      <view class="rc-nav__save" v-if="aiContent && savedItineraryId" @click="goStrategyDetail(savedItineraryId)">
        <uni-icons type="calendar" size="18" color="#fff"></uni-icons>
      </view>
    </view>

    <!-- 封面大图 Banner -->
    <view class="rc-banner">
      <image
        :src="route.image || 'https://pic4.zhimg.com/80/v2-d1c477cac4f61e373ea95593b45ef253_1440w.webp'"
        mode="aspectFill"
        class="rc-banner__img"
      ></image>
      <view class="rc-banner__mask"></view>
      <view class="rc-banner__info">
        <text class="rc-banner__title">{{ route.title || '精彩行程' }}</text>
        <view class="rc-banner__meta">
          <view class="rc-banner__meta-item">
            <uni-icons type="location" size="14" color="rgba(255,255,255,.85)"></uni-icons>
            <text>{{ route.destination || '目的地' }}</text>
          </view>
          <view class="rc-banner__meta-item">
            <uni-icons type="calendar" size="14" color="rgba(255,255,255,.85)"></uni-icons>
            <text>{{ route.days }}天{{ route.nights }}晚</text>
          </view>
        </view>
      </view>
    </view>

    <scroll-view scroll-y class="rc-body">

      <!-- 基础信息卡片 -->
      <view class="rc-section rc-card">
        <view class="rc-section__title">路线概览</view>
        <view class="rc-info-grid">
          <view class="rc-info-item">
            <text class="rc-info-item__label">目的地</text>
            <text class="rc-info-item__value">{{ route.destination || '-' }}</text>
          </view>
          <view class="rc-info-item">
            <text class="rc-info-item__label">行程</text>
            <text class="rc-info-item__value">{{ route.days }}天{{ route.nights }}晚</text>
          </view>
          <view class="rc-info-item">
            <text class="rc-info-item__label">旅行方式</text>
            <text class="rc-info-item__value">{{ route.travelType || '自由行' }}</text>
          </view>
          <view class="rc-info-item">
            <text class="rc-info-item__label">参考价格</text>
            <text class="rc-info-item__value rc-info-item__value--price">¥{{ route.price || 0 }}/人</text>
          </view>
        </view>
        <!-- 特色标签 -->
        <view class="rc-tags" v-if="displayTags.length">
          <text v-for="(tag, ti) in displayTags" :key="ti" class="rc-tag">{{ tag }}</text>
        </view>
      </view>

      <!-- 逐日行程 -->
      <view class="rc-section rc-card" v-if="itineraryDays.length">
        <view class="rc-section__title">行程安排</view>
        <view class="rc-timeline">
          <view
            v-for="(day, di) in itineraryDays"
            :key="di"
            class="rc-timeline-item"
          >
            <view class="rc-timeline-dot">
              <view class="rc-timeline-dot__inner"></view>
              <view v-if="di < itineraryDays.length - 1" class="rc-timeline-dot__line"></view>
            </view>
            <view class="rc-timeline-content">
              <view class="rc-timeline-day">第{{ di + 1 }}天</view>
              <text class="rc-timeline-desc">{{ day }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- AI 深度规划 -->
      <view class="rc-section rc-ai-panel">
        <view class="rc-ai-panel__header">
          <view class="rc-ai-panel__icon-wrap">
            <text class="rc-ai-panel__icon">🤖</text>
          </view>
          <view class="rc-ai-panel__title-wrap">
            <text class="rc-ai-panel__title">AI 深度规划</text>
            <text class="rc-ai-panel__sub">让 AI 为你生成精细化逐日行程</text>
          </view>
        </view>

        <!-- AI 回复内容（打字效果） -->
        <view v-if="aiContent" class="rc-ai-result">
          <rich-text :nodes="renderMd(aiDisplayText)" class="rc-ai-result__text"></rich-text>
          <text v-if="aiTyping" class="rc-ai-cursor">|</text>
        </view>

        <!-- 操作按钮 -->
        <view class="rc-ai-actions">
          <view
            v-if="!aiContent || aiError"
            class="rc-ai-btn rc-ai-btn--start"
            :class="{ 'rc-ai-btn--loading': aiLoading }"
            @click="startAIPlan"
          >
            <text v-if="!aiLoading">一键开启 AI 深度规划</text>
            <view v-else class="rc-ai-btn__dots">
              <view class="rc-ai-btn__dot"></view>
              <view class="rc-ai-btn__dot"></view>
              <view class="rc-ai-btn__dot"></view>
            </view>
          </view>

          <view v-if="aiContent && !aiTyping && !aiLoading" class="rc-ai-btn-group">
            <view class="rc-ai-btn rc-ai-btn--regen" @click="startAIPlan">
              <uni-icons type="refreshempty" size="16" color="#2563eb"></uni-icons>
              <text>重新规划</text>
            </view>
            <view
              class="rc-ai-btn rc-ai-btn--save"
              :class="{ 'rc-ai-btn--saved': savedItineraryId }"
              @click="saveItinerary"
            >
              <uni-icons
                :type="savedItineraryId ? 'checkmarkempty' : 'plusempty'"
                size="16"
                :color="savedItineraryId ? '#fff' : '#fff'"
              ></uni-icons>
              <text>{{ savedItineraryId ? '已保存到行程' : '保存到我的行程' }}</text>
            </view>
          </view>
        </view>

        <text v-if="aiError" class="rc-ai-error">{{ aiError }}</text>
      </view>

      <!-- 费用说明 -->
      <view class="rc-section rc-card" v-if="costItems.length">
        <view class="rc-section__title">费用说明</view>
        <view class="rc-cost-list">
          <view v-for="(item, ci) in costItems" :key="ci" class="rc-cost-item">
            <text class="rc-cost-item__key">{{ item.key }}</text>
            <text class="rc-cost-item__val">{{ item.val }}</text>
          </view>
        </view>
      </view>

      <!-- 预订须知 -->
      <view class="rc-section rc-card" v-if="noticeItems.length">
        <view class="rc-section__title">预订须知</view>
        <view v-for="(item, ni) in noticeItems" :key="ni" class="rc-notice-item">
          <view class="rc-notice-dot"></view>
          <text class="rc-notice-text">{{ item }}</text>
        </view>
      </view>

      <view style="height: 80rpx;"></view>
    </scroll-view>

  </view>
</template>

<script>
export default {
  name: 'RouteCreate',
  computed: {
    // 小程序模板不支持展开运算符，改为在脚本中预先合并
    displayTags() {
      return this.highlights.slice(0, 3).concat(this.features.slice(0, 3));
    }
  },
  data() {
    return {
      routeId: null,
      route: {
        title: '', destination: '', days: 3, nights: 2,
        travelType: '自由行', price: 0, image: '',
        highlights: '[]', itinerary: '[]', cost: '{}',
        notice: '[]', features: '[]'
      },
      highlights: [],
      features: [],
      itineraryDays: [],
      costItems: [],
      noticeItems: [],

      // AI 规划
      aiContent: '',
      aiDisplayText: '',
      aiTyping: false,
      aiLoading: false,
      aiError: '',
      savedItineraryId: null,
      sourceMessage: '',

      navPadTop: 44,
      typingTimer: null
    };
  },
  onLoad(options) {
    this.routeId = options.routeId || options.id;
    this.sourceMessage = options.message ? decodeURIComponent(options.message) : '';
    // 获取导航栏高度
    try {
      const si = uni.getSystemInfoSync();
      this.navPadTop = si.statusBarHeight || 44;
    } catch (e) {}
    if (this.routeId) {
      this.loadRoute();
    } else if (this.sourceMessage) {
      this.bootstrapRouteFromMessage();
    }
  },
  onUnload() {
    if (this.typingTimer) clearInterval(this.typingTimer);
  },
  methods: {
    goBack() { uni.navigateBack(); },

    async loadRoute() {
      try {
        const res = await uni.$http.get('/route/detail/' + this.routeId);
        if (res.data && res.data.code === 1) {
          this.route = res.data.data || this.route;
          this.parseFields();
        }
      } catch (e) {
        uni.showToast({ title: '加载失败', icon: 'none' });
      }
    },
    // 支持从“问答消息”直接生成路线并入库，形成闭环
    async bootstrapRouteFromMessage() {
      try {
        const genRes = await uni.$http.post('/ai/route/generate', {
          question: this.sourceMessage,
          count: 1
        });
        const genData = genRes && genRes.data ? genRes.data : {};
        if (genData.code !== 1 || !genData.data) {
          uni.showToast({ title: '生成路线失败', icon: 'none' });
          return;
        }
        const sessionId = genData.data.sessionId || ('route_' + Date.now());
        const routes = Array.isArray(genData.data.routes) ? genData.data.routes : [];
        const firstRoute = routes[0];
        if (!firstRoute) {
          uni.showToast({ title: '未生成可用路线', icon: 'none' });
          return;
        }
        this.applyRouteDraft(firstRoute);
        try {
          const saveRes = await uni.$http.post('/route/batchCreateByAI', {
            sessionId,
            routes: [firstRoute],
            userId: Number(uni.getStorageSync('userId') || 0)
          });
          const saveData = saveRes && saveRes.data ? saveRes.data : {};
          const routeIds = saveData.data && saveData.data.routeIds ? saveData.data.routeIds : [];
          if (routeIds.length) this.routeId = routeIds[0];
        } catch (e) {}
      } catch (e) {
        uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' });
      }
    },
    applyRouteDraft(raw) {
      const fallback = this.route;
      this.route = {
        ...fallback,
        title: raw.title || fallback.title || 'AI智能路线',
        destination: raw.destination || fallback.destination || '',
        days: Number(raw.days || fallback.days || 3),
        nights: Number(raw.nights || fallback.nights || 2),
        image: raw.image || fallback.image || '',
        price: Number(raw.price || fallback.price || 0),
        type: raw.type || fallback.type || 'AI推荐',
        travelType: raw.travel_type || raw.travelType || fallback.travelType || '自由行',
        highlights: JSON.stringify(raw.highlights || []),
        itinerary: JSON.stringify(raw.itinerary || []),
        cost: JSON.stringify(raw.cost || {}),
        notice: JSON.stringify(raw.notice || []),
        features: JSON.stringify(raw.features || [])
      };
      this.parseFields();
    },

    parseFields() {
      try { this.highlights = JSON.parse(this.route.highlights || '[]').filter(Boolean); } catch { this.highlights = []; }
      try { this.features   = JSON.parse(this.route.features   || '[]').filter(Boolean); } catch { this.features   = []; }
      try {
        const it = JSON.parse(this.route.itinerary || '[]');
        this.itineraryDays = it.map(i => (typeof i === 'string' ? i : JSON.stringify(i)));
      } catch { this.itineraryDays = []; }
      try {
        const c = JSON.parse(this.route.cost || '{}');
        this.costItems = Object.entries(c).map(([k, v]) => ({ key: k, val: String(v) }));
      } catch { this.costItems = []; }
      try { this.noticeItems = JSON.parse(this.route.notice || '[]').filter(Boolean); } catch { this.noticeItems = []; }
    },

    // 开启 AI 深度规划
    async startAIPlan() {
      if (this.aiLoading) return;
      this.aiLoading = true;
      this.aiError = '';
      this.aiContent = '';
      this.aiDisplayText = '';
      this.savedItineraryId = null;

      try {
        const payload = {
          userId: String(uni.getStorageSync('userId') || ''),
          routeId: this.routeId ? Number(this.routeId) : undefined,
          title: this.route.title || '',
          destination: this.route.destination || '',
          days: Number(this.route.days || 3),
          nights: Number(this.route.nights || 2),
          travelType: this.route.travelType || this.route.travel_type || '自由行',
          theme: this.route.type || '旅行',
          highlights: this.highlights || [],
          extra: this.sourceMessage || ''
        };
        const res = await uni.$http.post('/ai/itinerary/generate', payload);
        const data = res && res.data ? res.data : {};
        if (data.code === 1 && data.data) {
          const text = typeof data.data === 'string' ? data.data : (data.data.content || data.data.response || '');
          if (text) {
            this.aiContent = text;
            this.typeWriter(text);
          } else {
            this.aiError = 'AI 行程返回为空，请重试';
          }
        } else {
          this.aiError = (data && data.msg) || 'AI 行程生成失败，请重试';
        }
      } catch (e) {
        this.aiError = '网络错误：' + (e.message || '请稍后重试');
      } finally {
        this.aiLoading = false;
      }
    },

    typeWriter(text) {
      if (this.typingTimer) clearInterval(this.typingTimer);
      let idx = 0;
      this.aiTyping = true;
      this.aiDisplayText = '';
      this.typingTimer = setInterval(() => {
        if (idx >= text.length) {
          clearInterval(this.typingTimer);
          this.typingTimer = null;
          this.aiTyping = false;
          return;
        }
        this.aiDisplayText += text.charAt(idx);
        idx++;
      }, 30);
    },

    // 保存到 ai_itinerary 表
    async saveItinerary() {
      if (this.savedItineraryId) {
        this.goStrategyDetail(this.savedItineraryId);
        return;
      }
      const userId = uni.getStorageSync('userId');
      if (!userId) {
        uni.navigateTo({ url: '/homePages/login/login?index=1' });
        uni.showToast({ title: '请先登录', icon: 'none' });
        return;
      }
      try {
        const payload = {
          userId: Number(userId),
          title: this.route.title,
          destination: this.route.destination,
          days: this.route.days,
          routeId: this.routeId ? Number(this.routeId) : undefined,
          travelType: this.route.travelType || this.route.travel_type || '',
          theme: this.route.type || '旅行',
          content: this.aiContent,
          planDaysJson: this.extractPlanDays(this.aiContent),
          coverImg: this.route.image || '',
          isCollab: 0
        };
        const res = await uni.$http.post('/itinerary/save', payload);
        if (res.data && res.data.code === 1) {
          const raw = res.data.data;
          const id = raw && typeof raw === 'object' ? raw.id : (typeof raw === 'number' ? raw : null);
          this.savedItineraryId = id;
          uni.showToast({ title: '行程已保存！', icon: 'success' });
          if (this.savedItineraryId) {
            setTimeout(() => {
              this.goStrategyDetail(this.savedItineraryId);
            }, 1200);
          }
        } else {
          uni.showToast({ title: res.data ? res.data.msg : '保存失败', icon: 'none' });
        }
      } catch (e) {
        uni.showToast({ title: '保存失败', icon: 'none' });
      }
    },
    extractPlanDays(text) {
      if (!text) return [];
      const list = text.split(/\n+/).map((s) => s.trim()).filter(Boolean);
      return list.filter((s) => /^第?\d+天/.test(s) || /^day\s*\d+/i.test(s)).slice(0, 30);
    },

    goMyItinerary() {
      uni.navigateTo({ url: '/homePages/itinerary/itinerary' });
    },

    goStrategyDetail(itineraryId) {
      if (!itineraryId) return;
      uni.navigateTo({
        url: '/homePages/Strategy/Strategy?itineraryId=' + itineraryId,
        fail: () => {
          uni.showToast({ title: '打开攻略页失败', icon: 'none' });
        }
      });
    },

    renderMd(text) {
      if (!text) return '';
      return text
        .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/`([^`]+)`/g, '<code style="background:#f0f0f0;padding:2px 5px;border-radius:4px;font-size:.9em">$1</code>')
        .replace(/^#{1,2} (.*$)/gm, '<strong style="display:block;font-size:1.05em;margin:12px 0 4px;color:#1e293b">$1</strong>')
        .replace(/^[-*] (.*)/gm, '<span style="display:block;padding-left:14px;margin:4px 0">• $1</span>')
        .replace(/\n/g, '<br>');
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

.rc-root {
  min-height: 100vh;
  background: $bg;
}

/* 顶部导航（透明浮层） */
.rc-nav {
  position: fixed; top: 0; left: 0; right: 0; z-index: 200;
  display: flex; align-items: center; justify-content: space-between;
  padding-left: 24rpx; padding-right: 24rpx; padding-bottom: 16rpx;
  background: linear-gradient(to bottom, rgba(0,0,0,.45), transparent);

  &__back {
    width: 64rpx; height: 64rpx; border-radius: 50%;
    background: rgba(0,0,0,.3); backdrop-filter: blur(8px);
    display: flex; align-items: center; justify-content: center;
  }
  &__title { color: #fff; font-size: 30rpx; font-weight: 700; }
  &__save {
    width: 64rpx; height: 64rpx; border-radius: 50%;
    background: rgba(37,99,235,.85);
    display: flex; align-items: center; justify-content: center;
  }
}

/* Banner */
.rc-banner {
  position: relative; width: 100%; height: 520rpx; overflow: hidden;
  &__img { width: 100%; height: 100%; }
  &__mask {
    position: absolute; inset: 0;
    background: linear-gradient(to bottom, rgba(0,0,0,.2) 0%, rgba(0,0,0,.65) 100%);
  }
  &__info {
    position: absolute; bottom: 40rpx; left: 32rpx; right: 32rpx;
  }
  &__title {
    display: block; font-size: 42rpx; font-weight: 800; color: #fff;
    text-shadow: 0 2px 8px rgba(0,0,0,.4); margin-bottom: 16rpx;
  }
  &__meta { display: flex; gap: 24rpx; }
  &__meta-item {
    display: flex; align-items: center; gap: 8rpx;
    font-size: 26rpx; color: rgba(255,255,255,.88);
  }
}

/* 正文滚动区 */
.rc-body {
  height: calc(100vh - 520rpx);
}

/* 卡片公用 */
.rc-section { margin: 24rpx 24rpx 0; }
.rc-card {
  background: $white; border-radius: $radius;
  padding: 28rpx 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,.07);
}
.rc-section__title {
  font-size: 30rpx; font-weight: 700; color: $text;
  margin-bottom: 20rpx;
  padding-left: 16rpx;
  border-left: 6rpx solid $blue;
}

/* 信息格栅 */
.rc-info-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 16rpx;
  margin-bottom: 20rpx;
}
.rc-info-item {
  background: $bg; border-radius: 14rpx; padding: 16rpx 20rpx;
  &__label { display: block; font-size: 22rpx; color: $text-s; margin-bottom: 6rpx; }
  &__value { font-size: 28rpx; font-weight: 600; color: $text; }
  &__value--price { color: #ef4444; }
}

/* 标签 */
.rc-tags { display: flex; flex-wrap: wrap; gap: 12rpx; }
.rc-tag {
  padding: 6rpx 18rpx;
  background: $blue-l; color: $blue; border-radius: 20rpx;
  font-size: 22rpx; font-weight: 500;
}

/* 时间线 */
.rc-timeline { padding-top: 8rpx; }
.rc-timeline-item {
  display: flex; gap: 20rpx; padding-bottom: 32rpx;
  &:last-child { padding-bottom: 0; }
}
.rc-timeline-dot {
  display: flex; flex-direction: column; align-items: center;
  flex-shrink: 0; width: 28rpx;
  &__inner {
    width: 28rpx; height: 28rpx; border-radius: 50%;
    background: $blue; flex-shrink: 0;
    box-shadow: 0 0 0 6rpx $blue-l;
  }
  &__line {
    flex: 1; width: 4rpx; background: $border;
    margin-top: 8rpx;
  }
}
.rc-timeline-content { flex: 1; }
.rc-timeline-day {
  font-size: 26rpx; font-weight: 700; color: $blue; margin-bottom: 8rpx;
}
.rc-timeline-desc { font-size: 26rpx; color: $text; line-height: 1.7; }

/* AI 规划面板 */
.rc-ai-panel {
  background: linear-gradient(135deg, #1e1b4b, #1e3a5f);
  border-radius: $radius;
  padding: 28rpx 24rpx;
  box-shadow: 0 8rpx 32rpx rgba(37,99,235,.2);

  &__header { display: flex; align-items: center; gap: 20rpx; margin-bottom: 24rpx; }
  &__icon-wrap {
    width: 72rpx; height: 72rpx; border-radius: 20rpx;
    background: rgba(255,255,255,.12);
    display: flex; align-items: center; justify-content: center;
  }
  &__icon { font-size: 36rpx; }
  &__title { display: block; font-size: 32rpx; font-weight: 700; color: #fff; }
  &__sub  { display: block; font-size: 24rpx; color: rgba(255,255,255,.6); margin-top: 4rpx; }
}

/* AI 回复内容 */
.rc-ai-result {
  background: rgba(255,255,255,.07);
  border-radius: 14rpx; padding: 20rpx;
  margin-bottom: 20rpx;
  &__text { font-size: 26rpx; color: rgba(255,255,255,.9); line-height: 1.8; }
}
.rc-ai-cursor { color: $blue; font-weight: 700; animation: blink .8s infinite; }
@keyframes blink { 0%,100% { opacity:1; } 50% { opacity:0; } }

/* AI 操作按钮 */
.rc-ai-actions { }
.rc-ai-btn {
  display: flex; align-items: center; justify-content: center;
  gap: 12rpx; height: 88rpx; border-radius: 20rpx;
  font-size: 28rpx; font-weight: 600;

  &--start {
    background: linear-gradient(135deg, #7c3aed, $blue);
    color: #fff;
    &:active { opacity: .88; }
  }
  &--loading { opacity: .7; }

  &__dots { display: flex; gap: 8rpx; }
  &__dot {
    width: 14rpx; height: 14rpx; border-radius: 50%; background: #fff;
    animation: dot-bounce .8s infinite;
    &:nth-child(2) { animation-delay: .15s; }
    &:nth-child(3) { animation-delay: .3s; }
  }
}
@keyframes dot-bounce {
  0%,80%,100% { transform: translateY(0); }
  40% { transform: translateY(-8rpx); }
}

.rc-ai-btn-group {
  display: flex; gap: 16rpx;
}
.rc-ai-btn--regen {
  flex: 1; background: rgba(255,255,255,.12); color: #fff; border: 1rpx solid rgba(255,255,255,.25);
  &:active { opacity: .8; }
}
.rc-ai-btn--save {
  flex: 2; background: $blue; color: #fff;
  &:active { opacity: .88; }
}
.rc-ai-btn--saved { background: #16a34a; }

.rc-ai-error {
  display: block; margin-top: 16rpx;
  font-size: 24rpx; color: #fca5a5;
}

/* 费用说明 */
.rc-cost-list { display: flex; flex-direction: column; gap: 14rpx; }
.rc-cost-item {
  display: flex; justify-content: space-between;
  padding: 16rpx 0; border-bottom: 1rpx solid $border;
  &:last-child { border-bottom: none; }
  &__key { font-size: 26rpx; color: $text-s; }
  &__val { font-size: 26rpx; color: $text; font-weight: 600; }
}

/* 预订须知 */
.rc-notice-item {
  display: flex; gap: 16rpx; padding: 12rpx 0;
  align-items: flex-start;
}
.rc-notice-dot {
  width: 12rpx; height: 12rpx; border-radius: 50%;
  background: $blue; flex-shrink: 0; margin-top: 10rpx;
}
.rc-notice-text { font-size: 26rpx; color: $text; line-height: 1.7; }
</style>



