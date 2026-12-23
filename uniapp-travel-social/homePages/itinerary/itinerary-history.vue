<template>
  <view class="ih-root">

    <!-- 导航 -->
    <view class="ih-nav">
      <view class="ih-nav__back" @click="goBack">
        <uni-icons type="arrowleft" size="22" color="#fff"></uni-icons>
      </view>
      <text class="ih-nav__title">我的行程</text>
      <view class="ih-nav__right" @click="goAiChat">
        <uni-icons type="compose" size="20" color="#fff"></uni-icons>
        <text class="ih-nav__right-text">新建</text>
      </view>
    </view>

    <scroll-view class="ih-scroll" scroll-y enable-back-to-top @refresherrefresh="onRefresh" :refresher-enabled="true" :refresher-triggered="refreshing">

      <!-- 空状态 -->
      <view v-if="!loading && !list.length" class="ih-empty">
        <text class="ih-empty__icon">🧳</text>
        <text class="ih-empty__title">还没有保存的行程</text>
        <text class="ih-empty__desc">在 AI 对话后，点击「保存行程」即可在这里看到</text>
        <view class="ih-empty__btn" @click="goAiChat">立即规划行程</view>
      </view>

      <!-- 行程列表 -->
      <view v-else class="ih-list">
        <view
          v-for="(item, idx) in list"
          :key="idx"
          class="ih-card"
          @click="viewDetail(item)"
        >
          <!-- 封面 -->
          <view class="ih-card__cover">
            <image
              v-if="item.coverImg"
              :src="item.coverImg"
              mode="aspectFill"
              class="ih-card__img"
            ></image>
            <view v-else class="ih-card__cover-placeholder" :style="{ background: GRADIENTS[idx % GRADIENTS.length] }">
              <text class="ih-card__cover-emoji">✈️</text>
            </view>
            <view class="ih-card__badge">AI 行程</view>
          </view>

          <!-- 内容 -->
          <view class="ih-card__body">
            <view class="ih-card__title-row">
              <text class="ih-card__title">{{ item.title || (item.destination + ' ' + item.days + '天行程') }}</text>
              <view class="ih-card__del" @click.stop="deleteItem(item, idx)">
                <uni-icons type="trash" size="16" color="#bbb"></uni-icons>
              </view>
            </view>
            <view class="ih-card__meta">
              <text class="ih-card__dest">📍 {{ item.destination }}</text>
              <text class="ih-card__days">{{ item.days }}天{{ Math.max((item.days || 1) - 1, 0) }}晚</text>
            </view>
            <view v-if="item.theme" class="ih-card__theme">{{ item.theme }}</view>
            <view class="ih-card__footer">
              <text class="ih-card__date">{{ item.createTime || '' }}</text>
              <text class="ih-card__budget" v-if="item.budget">{{ item.budget }}</text>
            </view>
          </view>
        </view>
      </view>

      <view style="height:40rpx;"></view>
    </scroll-view>

  </view>
</template>

<script>
const GRADIENTS = [
  'linear-gradient(135deg,#4e84ff,#2563eb)',
  'linear-gradient(135deg,#FF6B35,#FFD166)',
  'linear-gradient(135deg,#06D6A0,#1a6bb5)',
  'linear-gradient(135deg,#6a11cb,#2575fc)',
  'linear-gradient(135deg,#f093fb,#f5576c)',
];

export default {
  data() {
    return {
      GRADIENTS,
      list: [],
      loading: true,
      refreshing: false,
      userId: null
    };
  },
  onLoad() {
    this.userId = uni.getStorageSync('userId');
    this.loadList();
  },
  onShow() {
    this.loadList();
  },
  methods: {
    async loadList() {
      this.loading = true;
      try {
        // 优先从后端拉取
        if (this.userId) {
          const [err, res] = await uni.request({
            url: `http://127.0.0.1:8082/itinerary/list/${this.userId}`,
            method: 'GET'
          });
          if (!err && res.statusCode === 200 && res.data && res.data.code === 1) {
            this.list = (res.data.data || []).map(item => ({
              ...item,
              createTime: item.createTime ? item.createTime.slice(0, 10) : ''
            }));
            this.loading = false;
            return;
          }
        }
        // 降级：本地存储
        this.list = uni.getStorageSync('savedItineraries') || [];
      } catch (e) {
        this.list = uni.getStorageSync('savedItineraries') || [];
      } finally {
        this.loading = false;
        this.refreshing = false;
      }
    },
    onRefresh() {
      this.refreshing = true;
      this.loadList();
    },
    viewDetail(item) {
      if (item && item.id) {
        uni.navigateTo({
          url: `/homePages/Strategy/Strategy?itineraryId=${item.id}`
        });
        return;
      }
      // 跳转行程详情页，传入目的地和天数
      const dest = encodeURIComponent(item.destination || '');
      const days = item.days || 3;
      const theme = encodeURIComponent(item.theme || '');
      uni.navigateTo({
        url: `/homePages/itinerary/itinerary?dest=${dest}&days=${days}&theme=${theme}`
      });
    },
    deleteItem(item, idx) {
      uni.showModal({
        title: '删除行程',
        content: '确定删除这个行程吗？',
        success: async ({ confirm }) => {
          if (!confirm) return;
          // 后端删除
          if (item.id && typeof item.id === 'number' && item.id < 1e13) {
            try {
              await uni.request({
                url: `http://127.0.0.1:8082/itinerary/delete/${item.id}`,
                method: 'DELETE'
              });
            } catch (e) {}
          }
          // 本地移除
          this.list.splice(idx, 1);
          const local = uni.getStorageSync('savedItineraries') || [];
          const newLocal = local.filter(i => i.id !== item.id);
          uni.setStorageSync('savedItineraries', newLocal);
          uni.showToast({ title: '已删除', icon: 'success' });
        }
      });
    },
    goAiChat() {
      uni.navigateTo({ url: '/homePages/aiChat/aiChat' });
    },
    goBack() { uni.navigateBack(); }
  }
};
</script>

<style lang="scss" scoped>
$blue:   #4e84ff;
$blue-d: #2563eb;
$bg:     #f4f6fb;
$white:  #ffffff;
$text:   #111827;
$text-s: #6b7280;
$border: #e5e7eb;
$r:      16rpx;

.ih-root {
  width: 100vw; height: 100vh;
  display: flex; flex-direction: column;
  background: $bg; overflow: hidden;
}

// ===== 导航 =====
.ih-nav {
  height: 96rpx;
  background: linear-gradient(135deg, #0a2540, #1a3a6b);
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 20rpx; flex-shrink: 0;

  &__back {
    width: 72rpx; height: 72rpx;
    display: flex; align-items: center; justify-content: center;
    border-radius: 12rpx;
    &:active { background: rgba(255,255,255,.1); }
  }
  &__title { font-size: 32rpx; font-weight: 700; color: #fff; }
  &__right {
    display: flex; align-items: center; gap: 6rpx;
    padding: 0 12rpx;
    &:active { opacity: .7; }
  }
  &__right-text { font-size: 24rpx; color: rgba(255,255,255,.85); }
}

// ===== 滚动 =====
.ih-scroll { flex: 1; height: 0; }

// ===== 空状态 =====
.ih-empty {
  display: flex; flex-direction: column; align-items: center;
  padding: 120rpx 60rpx 60rpx;

  &__icon { font-size: 80rpx; margin-bottom: 24rpx; }
  &__title { font-size: 32rpx; font-weight: 700; color: $text; margin-bottom: 12rpx; }
  &__desc { font-size: 26rpx; color: $text-s; text-align: center; line-height: 1.6; margin-bottom: 48rpx; }
  &__btn {
    padding: 22rpx 60rpx;
    background: linear-gradient(135deg, $blue, $blue-d);
    border-radius: 44rpx;
    font-size: 28rpx; font-weight: 600; color: #fff;
    box-shadow: 0 6rpx 20rpx rgba(78,132,255,.35);
    &:active { opacity: .85; transform: scale(.97); }
  }
}

// ===== 列表 =====
.ih-list {
  padding: 20rpx;
  display: flex; flex-direction: column; gap: 20rpx;
}

.ih-card {
  background: $white;
  border-radius: $r;
  overflow: hidden;
  box-shadow: 0 2rpx 16rpx rgba(0,0,0,.07);
  border: 1rpx solid $border;
  &:active { transform: scale(.99); }

  &__cover {
    height: 220rpx;
    position: relative;
    overflow: hidden;
  }
  &__img { width: 100%; height: 100%; }
  &__cover-placeholder {
    width: 100%; height: 100%;
    display: flex; align-items: center; justify-content: center;
  }
  &__cover-emoji { font-size: 60rpx; }
  &__badge {
    position: absolute; top: 16rpx; right: 16rpx;
    background: rgba(78,132,255,.85);
    color: #fff; font-size: 20rpx;
    padding: 4rpx 14rpx; border-radius: 20rpx;
  }

  &__body { padding: 20rpx 24rpx; }
  &__title-row { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 10rpx; }
  &__title { flex: 1; font-size: 30rpx; font-weight: 700; color: $text; line-height: 1.4; }
  &__del { padding: 4rpx 8rpx; &:active { opacity: .6; } }

  &__meta { display: flex; align-items: center; gap: 16rpx; margin-bottom: 10rpx; }
  &__dest { font-size: 24rpx; color: $text-s; }
  &__days { font-size: 22rpx; color: $blue; background: rgba(78,132,255,.1); padding: 2rpx 12rpx; border-radius: 20rpx; }

  &__theme {
    font-size: 24rpx; color: $text-s;
    background: #f9fafb;
    padding: 6rpx 16rpx; border-radius: 10rpx;
    margin-bottom: 10rpx;
    display: inline-block;
  }

  &__footer { display: flex; align-items: center; justify-content: space-between; }
  &__date { font-size: 22rpx; color: #bbb; }
  &__budget { font-size: 22rpx; color: #ef4444; font-weight: 600; }
}
</style>

