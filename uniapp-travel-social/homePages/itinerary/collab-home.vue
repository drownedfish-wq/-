<template>
  <view class="ch-root">
    <view class="ch-bg">
      <view class="ch-bg__orb ch-bg__orb--violet"></view>
      <view class="ch-bg__orb ch-bg__orb--cyan"></view>
      <view class="ch-bg__grid"></view>
    </view>

    <view class="ch-nav" :style="{ paddingTop: statusBarH + 'px' }">
      <view class="ch-nav__back" @tap="goBack">
        <uni-icons type="arrowleft" size="22" color="#243041"></uni-icons>
      </view>
      <text class="ch-nav__title">协作房间</text>
      <view class="ch-nav__action" @tap="goBack">
        <text class="ch-nav__action-text">返回</text>
      </view>
    </view>

    <scroll-view class="ch-scroll" scroll-y>
      <view class="ch-hero">
        <view class="ch-hero__panel">
          <view class="ch-hero__noise"></view>
          <view class="ch-hero__topline">
            <view class="ch-hero__badge">多人协作 AI</view>
            <view class="ch-hero__signal">
              <view class="ch-hero__signal-dot"></view>
              <text>Room Link Active</text>
            </view>
          </view>

          <view class="ch-hero__visual">
            <view class="ch-hero__core">
              <text class="ch-hero__core-text">AI</text>
            </view>
            <view class="ch-hero__ring ch-hero__ring--one"></view>
            <view class="ch-hero__ring ch-hero__ring--two"></view>
            <view class="ch-hero__spark ch-hero__spark--one"></view>
            <view class="ch-hero__spark ch-hero__spark--two"></view>
          </view>

          <text class="ch-hero__title">先建一个房间，再一起问 AI</text>
          <text class="ch-hero__desc">你可以创建专属协作房间，也可以用邀请码加入。进房后，大家都能直接在房间里跟 AI 聊，边问边补需求。</text>

          <view class="ch-hero__meta">
            <view class="ch-hero__meta-card">
              <text class="ch-hero__meta-value">24H</text>
              <text class="ch-hero__meta-label">邀请码有效期</text>
            </view>
            <view class="ch-hero__meta-card">
              <text class="ch-hero__meta-value">AI</text>
              <text class="ch-hero__meta-label">多人共创问答</text>
            </view>
            <view class="ch-hero__meta-card">
              <text class="ch-hero__meta-value">SYNC</text>
              <text class="ch-hero__meta-label">房间状态同步</text>
            </view>
          </view>
        </view>
      </view>

      <view class="ch-card">
        <view class="ch-card__glow"></view>
        <view class="ch-tabs">
          <view
            class="ch-tab"
            :class="{ 'ch-tab--active': activeTab === 'create' }"
            @tap="activeTab = 'create'"
          >
            <text>创建房间</text>
          </view>
          <view
            class="ch-tab"
            :class="{ 'ch-tab--active': activeTab === 'join' }"
            @tap="activeTab = 'join'"
          >
            <text>加入房间</text>
          </view>
        </view>

        <view v-if="activeTab === 'create'" class="ch-panel">
          <view class="ch-panel__head">
            <text class="ch-label">房间名称</text>
            <text class="ch-panel__hint">创建后即可邀请朋友一起协作</text>
          </view>
          <input
            v-model="createForm.title"
            class="ch-input"
            maxlength="30"
            placeholder="例如：五一去云南、东京亲子自由行"
            placeholder-class="ch-placeholder"
          />

          <view class="ch-tips">
            <view class="ch-tip">
              <view class="ch-tip__icon-wrap"><text class="ch-tip__icon">⏱</text></view>
              <view class="ch-tip__body">
                <text class="ch-tip__title">时效协作</text>
                <text class="ch-tip__text">邀请码默认有效 24 小时</text>
              </view>
            </view>
            <view class="ch-tip">
              <view class="ch-tip__icon-wrap"><text class="ch-tip__icon">👥</text></view>
              <view class="ch-tip__body">
                <text class="ch-tip__title">多人共创</text>
                <text class="ch-tip__text">好友进房后可以一起提问 AI</text>
              </view>
            </view>
            <view class="ch-tip">
              <view class="ch-tip__icon-wrap"><text class="ch-tip__icon">🧭</text></view>
              <view class="ch-tip__body">
                <text class="ch-tip__title">结果沉淀</text>
                <text class="ch-tip__text">房主还能一键汇总生成正式行程</text>
              </view>
            </view>
          </view>

          <view
            class="ch-submit ch-submit--create"
            :class="{ 'ch-submit--disabled': loading }"
            @tap="createRoom"
          >
            <text>{{ loading ? '创建中...' : '创建协作房间' }}</text>
          </view>
        </view>

        <view v-else class="ch-panel">
          <view class="ch-panel__head">
            <text class="ch-label">邀请码</text>
            <text class="ch-panel__hint">输入后直接进入已有协作房间</text>
          </view>
          <input
            v-model="joinCode"
            class="ch-input ch-input--code"
            maxlength="6"
            placeholder="输入 6 位邀请码"
            placeholder-class="ch-placeholder"
          />
          <view class="ch-actions">
            <view class="ch-light-btn" @tap="pasteCode">粘贴邀请码</view>
            <view
              class="ch-submit ch-submit--join"
              :class="{ 'ch-submit--disabled': loading }"
              @tap="joinRoom"
            >
              <text>{{ loading ? '加入中...' : '进入协作房间' }}</text>
            </view>
          </view>
        </view>
      </view>

      <view v-if="lastRoom.roomId" class="ch-card ch-card--recent">
        <view class="ch-card__glow ch-card__glow--soft"></view>
        <view class="ch-section-head">
          <text class="ch-section-head__title">上次协作</text>
          <text class="ch-section-head__meta">{{ lastRoom.inviteCode || '无邀请码' }}</text>
        </view>
        <text class="ch-recent__title">{{ lastRoom.title || '协作行程规划' }}</text>
        <text class="ch-recent__desc">如果你刚刚建过房间，或者想继续上次讨论，可以直接回到那个房间。</text>
        <view class="ch-recent__btn" @tap="resumeLastRoom">继续进入</view>
      </view>

      <view class="ch-card ch-card--steps">
        <view class="ch-card__glow ch-card__glow--mint"></view>
        <text class="ch-section-head__title">怎么用</text>
        <view class="ch-step">
          <text class="ch-step__index">1</text>
          <text class="ch-step__text">先创建房间，系统会给你一个 6 位邀请码。</text>
        </view>
        <view class="ch-step">
          <text class="ch-step__index">2</text>
          <text class="ch-step__text">把邀请码发给朋友，他们加入后就能一起在房间里问 AI。</text>
        </view>
        <view class="ch-step">
          <text class="ch-step__index">3</text>
          <text class="ch-step__text">聊得差不多了，房主可以一键整理成正式行程。</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
const LAST_ROOM_KEY = 'lastCollabRoom';

export default {
  data() {
    return {
      activeTab: 'create',
      createForm: {
        title: ''
      },
      joinCode: '',
      loading: false,
      statusBarH: 44,
      lastRoom: {}
    };
  },

  onLoad(options) {
    try {
      const sys = uni.getSystemInfoSync();
      this.statusBarH = sys.statusBarHeight || 44;
    } catch (e) {}
    this.activeTab = options && options.tab === 'join' ? 'join' : 'create';
    this.restoreLastRoom();
  },

  methods: {
    getAuthHeaders(contentType = 'application/json') {
      const token = uni.getStorageSync('token') || '';
      const header = { token };
      if (contentType) {
        header['Content-Type'] = contentType;
      }
      return header;
    },

    goBack() {
      const pages = getCurrentPages();
      if (pages.length > 1) {
        uni.navigateBack();
        return;
      }
      uni.switchTab({
        url: '/tabbarPages/index-shell'
      });
    },

    restoreLastRoom() {
      const cached = uni.getStorageSync(LAST_ROOM_KEY);
      this.lastRoom = cached && typeof cached === 'object' ? cached : {};
    },

    cacheLastRoom(room, isOwner = false) {
      const payload = {
        roomId: room.roomId,
        inviteCode: room.inviteCode || '',
        title: room.title || '协作行程规划',
        isOwner: isOwner ? 1 : 0
      };
      uni.setStorageSync(LAST_ROOM_KEY, payload);
      this.lastRoom = payload;
    },

    ensureLogin() {
      if (uni.getStorageSync('token') && uni.getStorageSync('userId')) {
        return true;
      }
      uni.$showMsg('请先登录后再使用协作房间');
      setTimeout(() => {
        uni.navigateTo({ url: '/homePages/login/login' });
      }, 350);
      return false;
    },

    openRoom(room, isOwner = false, justCreated = false) {
      this.cacheLastRoom(room, isOwner);
      uni.navigateTo({
        url: `/homePages/itinerary/itinerary-collab?roomId=${room.roomId}&inviteCode=${room.inviteCode || ''}&title=${encodeURIComponent(room.title || '协作行程规划')}&isOwner=${isOwner ? 1 : 0}&created=${justCreated ? 1 : 0}`
      });
    },

    async createRoom() {
      if (this.loading || !this.ensureLogin()) return;
      const title = (this.createForm.title || '').trim() || 'AI 协作行程规划';
      const userId = uni.getStorageSync('userId');
      this.loading = true;
      uni.showLoading({
        title: '正在创建...'
      });
      try {
        const [err, res] = await uni.request({
          url: 'http://127.0.0.1:8082/itinerary/collab/create',
          method: 'POST',
          data: {
            creatorId: parseInt(userId, 10),
            title
          },
          header: this.getAuthHeaders()
        });
        if (!err && res.data && res.data.code === 1 && res.data.data) {
          const room = Object.assign({}, res.data.data, { title });
          this.openRoom(room, true, true);
        } else {
          uni.$showMsg((res && res.data && res.data.msg) || (err && err.errMsg) || '创建失败，请重试');
        }
      } catch (e) {
        uni.$showMsg((e && e.errMsg) || (e && e.message) || '网络异常，请稍后重试');
      } finally {
        uni.hideLoading();
        this.loading = false;
      }
    },

    async joinRoom() {
      if (this.loading || !this.ensureLogin()) return;
      const code = (this.joinCode || '').trim().toUpperCase();
      if (!code || code.length !== 6) {
        uni.$showMsg('请输入正确的 6 位邀请码');
        return;
      }
      const userId = uni.getStorageSync('userId');
      this.loading = true;
      uni.showLoading({
        title: '正在加入...'
      });
      try {
        const [err, res] = await uni.request({
          url: `http://127.0.0.1:8082/itinerary/collab/join/${code}`,
          method: 'POST',
          data: {
            userId: parseInt(userId, 10)
          },
          header: this.getAuthHeaders()
        });
        if (!err && res.data && res.data.code === 1 && res.data.data) {
          uni.hideLoading();
          const room = Object.assign({}, res.data.data, { inviteCode: code });
          this.openRoom(room, false);
        } else {
          uni.$showMsg((res && res.data && res.data.msg) || (err && err.errMsg) || '加入失败，请检查邀请码');
        }
      } catch (e) {
        uni.$showMsg((e && e.errMsg) || (e && e.message) || '加入失败，请稍后重试');
      } finally {
        uni.hideLoading();
        this.loading = false;
      }
    },

    pasteCode() {
      uni.getClipboardData({
        success: (res) => {
          this.joinCode = String(res.data || '').trim().toUpperCase().slice(0, 6);
        }
      });
    },

    resumeLastRoom() {
      if (!this.lastRoom.roomId) return;
      this.openRoom(this.lastRoom, !!this.lastRoom.isOwner);
    }
  }
};
</script>

<style lang="scss" scoped>
$bg: #edf3ff;
$text: #18212f;
$muted: #6b7790;
$line: rgba(255,255,255,.6);
$violet: #4c74ff;
$violet-deep: #3158e0;
$cyan: #65d8ff;
$navy: #11203d;
$mint: #d9fff0;

.ch-root {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  background:
    linear-gradient(180deg, #f4f8ff 0%, #eef5ff 22%, $bg 100%);
}

.ch-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.ch-bg__orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(12rpx);
  opacity: .8;
}

.ch-bg__orb--violet {
  top: 60rpx;
  right: -90rpx;
  width: 320rpx;
  height: 320rpx;
  background: radial-gradient(circle, rgba(76,116,255,.28) 0%, rgba(76,116,255,0) 72%);
}

.ch-bg__orb--cyan {
  top: 360rpx;
  left: -120rpx;
  width: 280rpx;
  height: 280rpx;
  background: radial-gradient(circle, rgba(101,216,255,.26) 0%, rgba(101,216,255,0) 72%);
}

.ch-bg__grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(86,115,180,.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(86,115,180,.06) 1px, transparent 1px);
  background-size: 38rpx 38rpx;
  mask-image: linear-gradient(180deg, rgba(0,0,0,.7), rgba(0,0,0,.14) 45%, transparent 78%);
}

.ch-nav {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14rpx 24rpx 20rpx;
}

.ch-nav__back,
.ch-nav__action {
  width: 72rpx;
  height: 72rpx;
}

.ch-nav__back {
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 18rpx;
  background: rgba(255,255,255,.62);
  backdrop-filter: blur(18rpx);
  box-shadow: 0 14rpx 28rpx rgba(43,70,130,.12);
  border: 1rpx solid rgba(255,255,255,.72);
}

.ch-nav__action {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 96rpx;
  padding: 0 18rpx;
  box-sizing: border-box;
  border-radius: 18rpx;
  background: rgba(255,255,255,.62);
  backdrop-filter: blur(18rpx);
  box-shadow: 0 14rpx 28rpx rgba(43,70,130,.12);
  border: 1rpx solid rgba(255,255,255,.72);
}

.ch-nav__title {
  font-size: 32rpx;
  font-weight: 700;
  color: $text;
}

.ch-nav__action-text {
  font-size: 24rpx;
  font-weight: 700;
  color: $text;
}

.ch-scroll {
  height: calc(100vh - 110rpx);
  position: relative;
  z-index: 1;
}

.ch-hero {
  padding: 10rpx 24rpx 24rpx;
}

.ch-hero__panel {
  position: relative;
  padding: 28rpx 28rpx 30rpx;
  border-radius: 34rpx;
  background:
    linear-gradient(145deg, rgba(15,34,76,.94), rgba(29,55,123,.9) 55%, rgba(55,101,225,.86));
  box-shadow: 0 22rpx 50rpx rgba(34,55,121,.26);
  overflow: hidden;
}

.ch-hero__noise {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 20% 20%, rgba(101,216,255,.22), transparent 26%),
    radial-gradient(circle at 80% 14%, rgba(255,255,255,.14), transparent 20%),
    linear-gradient(90deg, rgba(255,255,255,.04) 1px, transparent 1px),
    linear-gradient(rgba(255,255,255,.04) 1px, transparent 1px);
  background-size: auto, auto, 28rpx 28rpx, 28rpx 28rpx;
  opacity: .95;
}

.ch-hero__topline {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.ch-hero__badge {
  display: inline-flex;
  padding: 10rpx 18rpx;
  border-radius: 999rpx;
  background: rgba(255,255,255,.12);
  color: #dce9ff;
  font-size: 22rpx;
  font-weight: 700;
  border: 1rpx solid rgba(255,255,255,.14);
  backdrop-filter: blur(12rpx);
}

.ch-hero__signal {
  display: inline-flex;
  align-items: center;
  gap: 10rpx;
  padding: 10rpx 16rpx;
  border-radius: 999rpx;
  background: rgba(7,18,44,.26);
  color: rgba(234,245,255,.78);
  font-size: 20rpx;
  border: 1rpx solid rgba(255,255,255,.12);
}

.ch-hero__signal-dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: #7dffbb;
  box-shadow: 0 0 0 8rpx rgba(125,255,187,.12);
}

.ch-hero__visual {
  position: relative;
  z-index: 1;
  width: 220rpx;
  height: 220rpx;
  margin: 28rpx auto 18rpx;
}

.ch-hero__core {
  position: absolute;
  inset: 50rpx;
  border-radius: 34rpx;
  background: linear-gradient(135deg, #4f78ff 0%, #3a63f4 55%, #6ee1ff 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow:
    0 0 0 1rpx rgba(255,255,255,.24) inset,
    0 18rpx 40rpx rgba(41,103,255,.35);
}

.ch-hero__core-text {
  color: #fff;
  font-size: 54rpx;
  font-weight: 900;
  letter-spacing: 4rpx;
}

.ch-hero__ring {
  position: absolute;
  border-radius: 50%;
  border: 1.5rpx solid rgba(255,255,255,.18);
}

.ch-hero__ring--one {
  inset: 18rpx;
}

.ch-hero__ring--two {
  inset: 0;
  border-color: rgba(101,216,255,.32);
}

.ch-hero__spark {
  position: absolute;
  width: 18rpx;
  height: 18rpx;
  border-radius: 50%;
  background: #fff;
  box-shadow: 0 0 24rpx rgba(255,255,255,.85);
}

.ch-hero__spark--one {
  top: 26rpx;
  right: 34rpx;
}

.ch-hero__spark--two {
  left: 18rpx;
  bottom: 42rpx;
  background: $cyan;
  box-shadow: 0 0 24rpx rgba(101,216,255,.9);
}

.ch-hero__title {
  position: relative;
  z-index: 1;
  display: block;
  margin-top: 10rpx;
  font-size: 52rpx;
  line-height: 1.18;
  font-weight: 800;
  color: #fff;
  text-align: center;
}

.ch-hero__desc {
  position: relative;
  z-index: 1;
  display: block;
  margin-top: 16rpx;
  font-size: 27rpx;
  line-height: 1.75;
  color: rgba(228,238,255,.78);
  text-align: center;
}

.ch-hero__meta {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 14rpx;
  margin-top: 26rpx;
}

.ch-hero__meta-card {
  flex: 1;
  min-width: 0;
  padding: 18rpx 14rpx;
  border-radius: 24rpx;
  background: rgba(255,255,255,.08);
  border: 1rpx solid rgba(255,255,255,.12);
  backdrop-filter: blur(14rpx);
}

.ch-hero__meta-value {
  display: block;
  color: #fff;
  font-size: 28rpx;
  font-weight: 800;
}

.ch-hero__meta-label {
  display: block;
  margin-top: 6rpx;
  color: rgba(226,236,255,.72);
  font-size: 20rpx;
  line-height: 1.45;
}

.ch-card {
  position: relative;
  margin: 0 24rpx 24rpx;
  padding: 26rpx;
  border-radius: 30rpx;
  background: rgba(255,255,255,.68);
  backdrop-filter: blur(26rpx);
  box-shadow:
    0 24rpx 50rpx rgba(33,59,124,.1),
    inset 0 1rpx 0 rgba(255,255,255,.72);
  border: 1rpx solid rgba(255,255,255,.82);
  overflow: hidden;
}

.ch-card--recent {
  background:
    linear-gradient(145deg, rgba(255,252,246,.86), rgba(255,255,255,.76));
}

.ch-card--steps {
  background:
    linear-gradient(145deg, rgba(244,255,250,.84), rgba(255,255,255,.74));
}

.ch-card__glow {
  position: absolute;
  top: -80rpx;
  right: -40rpx;
  width: 220rpx;
  height: 220rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(76,116,255,.16) 0%, rgba(76,116,255,0) 72%);
  pointer-events: none;
}

.ch-card__glow--soft {
  background: radial-gradient(circle, rgba(255,196,112,.18) 0%, rgba(255,196,112,0) 72%);
}

.ch-card__glow--mint {
  background: radial-gradient(circle, rgba(95,225,177,.18) 0%, rgba(95,225,177,0) 72%);
}

.ch-tabs {
  position: relative;
  display: flex;
  gap: 14rpx;
  padding: 8rpx;
  border-radius: 24rpx;
  background: rgba(232,238,251,.72);
  border: 1rpx solid rgba(255,255,255,.7);
}

.ch-tab {
  flex: 1;
  height: 80rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: $muted;
  font-size: 27rpx;
  font-weight: 600;
}

.ch-tab--active {
  background: linear-gradient(135deg, $violet 0%, $violet-deep 75%, #62cdfc 100%);
  color: #fff;
  box-shadow: 0 12rpx 30rpx rgba(76,116,255,.28);
}

.ch-panel {
  margin-top: 24rpx;
}

.ch-panel__head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 18rpx;
  margin-bottom: 14rpx;
}

.ch-label {
  display: block;
  font-size: 24rpx;
  color: #5d6d88;
  font-weight: 700;
}

.ch-panel__hint {
  font-size: 20rpx;
  color: #8c97aa;
}

.ch-input {
  width: 100%;
  height: 92rpx;
  padding: 0 28rpx;
  border-radius: 24rpx;
  background: rgba(255,255,255,.76);
  border: 1.5rpx solid rgba(203,219,245,.9);
  box-shadow:
    inset 0 1rpx 0 rgba(255,255,255,.92),
    0 8rpx 20rpx rgba(92,117,170,.08);
  font-size: 28rpx;
  color: $text;
  box-sizing: border-box;
}

.ch-input--code {
  text-align: center;
  letter-spacing: 10rpx;
  font-size: 42rpx;
  font-weight: 800;
}

.ch-placeholder {
  color: #9aa6bb;
}

.ch-tips {
  margin-top: 18rpx;
  padding: 4rpx 0;
}

.ch-tip {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 16rpx 0;
}

.ch-tip__icon-wrap {
  width: 64rpx;
  height: 64rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(76,116,255,.14), rgba(101,216,255,.16));
  box-shadow: inset 0 1rpx 0 rgba(255,255,255,.55);
}

.ch-tip__icon {
  font-size: 28rpx;
}

.ch-tip__body {
  flex: 1;
  min-width: 0;
}

.ch-tip__title {
  display: block;
  color: $navy;
  font-size: 24rpx;
  font-weight: 700;
}

.ch-tip__text {
  display: block;
  margin-top: 6rpx;
  font-size: 25rpx;
  color: $muted;
  line-height: 1.6;
}

.ch-actions {
  margin-top: 20rpx;
}

.ch-light-btn,
.ch-submit,
.ch-recent__btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 90rpx;
  border-radius: 24rpx;
  font-size: 28rpx;
  font-weight: 700;
}

.ch-light-btn {
  margin-bottom: 14rpx;
  background: rgba(246,248,252,.92);
  color: $text;
  border: 1.5rpx dashed #c7d6f0;
}

.ch-submit {
  margin-top: 24rpx;
  color: #fff;
  background: linear-gradient(135deg, $violet 0%, $violet-deep 70%, #62cdfc 100%);
  box-shadow:
    0 18rpx 34rpx rgba(76,116,255,.28),
    inset 0 1rpx 0 rgba(255,255,255,.3);
}

.ch-submit--join {
  margin-top: 0;
}

.ch-submit--disabled {
  opacity: .55;
}

.ch-section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.ch-section-head__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $navy;
}

.ch-section-head__meta {
  font-size: 22rpx;
  color: $violet-deep;
  font-weight: 700;
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  background: rgba(76,116,255,.1);
}

.ch-recent__title {
  display: block;
  font-size: 34rpx;
  font-weight: 800;
  color: $navy;
}

.ch-recent__desc {
  display: block;
  margin-top: 10rpx;
  font-size: 25rpx;
  line-height: 1.7;
  color: $muted;
}

.ch-recent__btn {
  margin-top: 20rpx;
  background: linear-gradient(135deg, #162546 0%, #26437e 100%);
  color: #fff;
  box-shadow: 0 16rpx 32rpx rgba(22,37,70,.18);
}

.ch-step {
  display: flex;
  gap: 16rpx;
  align-items: flex-start;
  padding-top: 20rpx;
  position: relative;
}

.ch-step::before {
  content: '';
  position: absolute;
  left: 20rpx;
  top: 60rpx;
  bottom: -10rpx;
  width: 2rpx;
  background: linear-gradient(180deg, rgba(96,213,178,.35), rgba(96,213,178,0));
}

.ch-step:last-child::before {
  display: none;
}

.ch-step__index {
  width: 42rpx;
  height: 42rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #67e2b8, #3cc9e7);
  color: #083b4f;
  font-size: 24rpx;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 10rpx 18rpx rgba(60,201,231,.18);
}

.ch-step__text {
  flex: 1;
  font-size: 25rpx;
  line-height: 1.7;
  color: $muted;
}
</style>
