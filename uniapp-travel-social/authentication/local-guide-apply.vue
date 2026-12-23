<template>
  <view class="lg-apply">
    <!-- 顶部 Banner -->
    <view class="lg-apply__banner">
      <text class="lg-apply__banner-icon">🏮</text>
      <text class="lg-apply__banner-title">申请本地向导</text>
      <text class="lg-apply__banner-sub">分享你对城市的独家了解，帮助更多旅行者</text>
    </view>

    <!-- 认证状态展示（已申请时显示） -->
    <view v-if="certList.length" class="lg-apply__status-card">
      <text class="lg-apply__status-title">我的认证</text>
      <view v-for="(cert, ci) in certList" :key="ci" class="lg-apply__cert-item">
        <view class="lg-apply__cert-left">
          <text class="lg-apply__cert-city">{{ cert.city }}</text>
          <text class="lg-apply__cert-level">{{ cert.certLevelLabel }}</text>
        </view>
        <view class="lg-apply__cert-status" :class="'lg-apply__cert-status--' + cert.status">
          {{ cert.statusLabel }}
        </view>
      </view>
    </view>

    <!-- 申请表单 -->
    <view class="lg-apply__form">
      <text class="lg-apply__form-title">填写申请信息</text>

      <!-- 擅长城市 -->
      <view class="lg-apply__field">
        <text class="lg-apply__label">擅长城市 <text class="lg-apply__required">*</text></text>
        <input
          v-model="form.city"
          class="lg-apply__input"
          placeholder="请输入您最了解的城市，如：成都"
          maxlength="20"
        />
      </view>

      <!-- 个人简介 -->
      <view class="lg-apply__field">
        <text class="lg-apply__label">个人简介 <text class="lg-apply__required">*</text></text>
        <textarea
          v-model="form.intro"
          class="lg-apply__textarea"
          placeholder="请简要介绍您对该城市的了解，如在当地生活多久、擅长哪类推荐（美食/景点/小众地点等），最多100字"
          maxlength="100"
          auto-height
        ></textarea>
        <text class="lg-apply__count">{{ form.intro.length }}/100</text>
      </view>

      <!-- 代表作游记提示 -->
      <view class="lg-apply__tips-block">
        <text class="lg-apply__tips-icon">💡</text>
        <text class="lg-apply__tips-text">提交申请后，运营团队将审核您在平台发布的游记质量，请确保您已发布至少1篇关于该城市的高质量游记。</text>
      </view>

      <!-- 等级说明 -->
      <view class="lg-apply__level-intro">
        <text class="lg-apply__level-title">认证等级说明</text>
        <view class="lg-apply__level-item">
          <text class="lg-apply__level-badge lg-apply__level-badge--1">本地达人</text>
          <text class="lg-apply__level-desc">有真实在地生活/旅行经历，游记质量优秀</text>
        </view>
        <view class="lg-apply__level-item">
          <text class="lg-apply__level-badge lg-apply__level-badge--2">资深向导</text>
          <text class="lg-apply__level-desc">多篇高赞游记，社区贡献突出</text>
        </view>
        <view class="lg-apply__level-item">
          <text class="lg-apply__level-badge lg-apply__level-badge--3">官方推荐</text>
          <text class="lg-apply__level-desc">经平台官方认证，权威推荐</text>
        </view>
      </view>

      <!-- 提交按钮 -->
      <view class="lg-apply__submit-btn" :class="{ 'lg-apply__submit-btn--disabled': submitting }" @click="onSubmit">
        <text v-if="submitting">提交中...</text>
        <text v-else>提交申请</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      userId: null,
      form: {
        city: '',
        intro: ''
      },
      certList: [],
      submitting: false
    };
  },

  onLoad() {
    this.userId = uni.getStorageSync('userId');
    if (this.userId) {
      this.loadStatus();
    }
  },

  methods: {
    async loadStatus() {
      try {
        const [err, res] = await uni.request({
          url: `http://127.0.0.1:8082/local-guide/status/${this.userId}`,
          method: 'GET'
        });
        if (!err && res.data && res.data.code === 1) {
          this.certList = res.data.data.certifications || [];
        }
      } catch (e) {}
    },

    async onSubmit() {
      if (!this.form.city.trim()) {
        uni.showToast({ title: '请填写擅长城市', icon: 'none' });
        return;
      }
      if (!this.form.intro.trim() || this.form.intro.trim().length < 10) {
        uni.showToast({ title: '请填写至少10字的个人简介', icon: 'none' });
        return;
      }
      if (this.submitting) return;
      this.submitting = true;
      uni.showLoading({ title: '提交中...' });
      try {
        const [err, res] = await uni.request({
          url: 'http://localhost:8082/local-guide/apply',
          method: 'POST',
          data: {
            userId: parseInt(this.userId),
            city:   this.form.city.trim(),
            intro:  this.form.intro.trim(),
            blogIds: []
          },
          header: { 'Content-Type': 'application/json' }
        });
        if (!err && res.data && res.data.code === 1) {
          const msg = res.data.data && res.data.data.message ? res.data.data.message : '申请成功';
          uni.showModal({
            title: '申请结果',
            content: msg,
            showCancelButton: false,
            success: () => {
              this.form.city  = '';
              this.form.intro = '';
              this.loadStatus();
            }
          });
        } else {
          uni.showToast({ title: (res.data && res.data.msg) || '提交失败，请重试', icon: 'none' });
        }
      } catch (e) {
        uni.showToast({ title: '网络错误，请重试', icon: 'none' });
      } finally {
        this.submitting = false;
        uni.hideLoading();
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.lg-apply {
  min-height: 100vh;
  background: #FFF8F0;
  padding-bottom: 60rpx;

  &__banner {
    background: linear-gradient(135deg, #F97316, #ea580c);
    padding: 60rpx 40rpx 48rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12rpx;
  }

  &__banner-icon { font-size: 72rpx; }

  &__banner-title {
    font-size: 40rpx;
    font-weight: 800;
    color: #fff;
  }

  &__banner-sub {
    font-size: 24rpx;
    color: rgba(255,255,255,.8);
    text-align: center;
  }

  &__status-card {
    margin: 32rpx 32rpx 0;
    background: #fff;
    border-radius: 20rpx;
    padding: 28rpx;
    box-shadow: 0 4rpx 16rpx rgba(0,0,0,.06);
  }

  &__status-title {
    display: block;
    font-size: 28rpx;
    font-weight: 700;
    color: #1e293b;
    margin-bottom: 16rpx;
  }

  &__cert-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16rpx 0;
    border-bottom: 1rpx solid #f1f5f9;
    &:last-child { border-bottom: none; }
  }

  &__cert-left {
    display: flex;
    align-items: center;
    gap: 16rpx;
  }

  &__cert-city {
    font-size: 28rpx;
    font-weight: 600;
    color: #1e293b;
  }

  &__cert-level {
    font-size: 22rpx;
    color: #ea580c;
    background: rgba(249,115,22,.1);
    padding: 4rpx 14rpx;
    border-radius: 20rpx;
  }

  &__cert-status {
    font-size: 24rpx;
    font-weight: 600;
    padding: 6rpx 20rpx;
    border-radius: 20rpx;

    &--0 { background: #fffbeb; color: #92400e; }
    &--1 { background: #f0fdf4; color: #15803d; }
    &--2 { background: #fef2f2; color: #991b1b; }
  }

  &__form {
    margin: 32rpx 32rpx 0;
    background: #fff;
    border-radius: 20rpx;
    padding: 32rpx 28rpx;
    box-shadow: 0 4rpx 16rpx rgba(0,0,0,.06);
  }

  &__form-title {
    display: block;
    font-size: 30rpx;
    font-weight: 700;
    color: #1e293b;
    margin-bottom: 28rpx;
  }

  &__field {
    margin-bottom: 28rpx;
  }

  &__label {
    display: block;
    font-size: 26rpx;
    font-weight: 600;
    color: #374151;
    margin-bottom: 12rpx;
  }

  &__required { color: #ef4444; }

  &__input {
    width: 100%;
    height: 80rpx;
    padding: 0 24rpx;
    background: #f8fafc;
    border: 1.5rpx solid #e2e8f0;
    border-radius: 12rpx;
    font-size: 28rpx;
    color: #1e293b;
    box-sizing: border-box;
  }

  &__textarea {
    width: 100%;
    min-height: 160rpx;
    padding: 20rpx 24rpx;
    background: #f8fafc;
    border: 1.5rpx solid #e2e8f0;
    border-radius: 12rpx;
    font-size: 26rpx;
    color: #1e293b;
    box-sizing: border-box;
    line-height: 1.6;
  }

  &__count {
    display: block;
    text-align: right;
    font-size: 20rpx;
    color: #94a3b8;
    margin-top: 6rpx;
  }

  &__tips-block {
    display: flex;
    gap: 12rpx;
    padding: 20rpx;
    background: #fffbeb;
    border-radius: 12rpx;
    border: 1rpx solid #fde68a;
    margin-bottom: 28rpx;
  }

  &__tips-icon { font-size: 28rpx; flex-shrink: 0; }

  &__tips-text {
    font-size: 22rpx;
    color: #92400e;
    line-height: 1.6;
  }

  &__level-intro {
    margin-bottom: 36rpx;
  }

  &__level-title {
    display: block;
    font-size: 26rpx;
    font-weight: 700;
    color: #374151;
    margin-bottom: 16rpx;
  }

  &__level-item {
    display: flex;
    align-items: center;
    gap: 16rpx;
    margin-bottom: 14rpx;
  }

  &__level-badge {
    font-size: 20rpx;
    font-weight: 700;
    padding: 6rpx 18rpx;
    border-radius: 20rpx;
    flex-shrink: 0;

    &--1 { background: rgba(249,115,22,.15); color: #c2410c; }
    &--2 { background: rgba(139,92,246,.12); color: #7c3aed; }
    &--3 { background: rgba(234,179,8,.15);  color: #854d0e; }
  }

  &__level-desc {
    font-size: 22rpx;
    color: #64748b;
  }

  &__submit-btn {
    height: 96rpx;
    border-radius: 48rpx;
    background: linear-gradient(135deg, #F97316, #ea580c);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 32rpx;
    font-weight: 700;
    color: #fff;
    box-shadow: 0 8rpx 24rpx rgba(249,115,22,.35);

    &--disabled { opacity: 0.6; }
    &:active { opacity: 0.8; }
  }
}
</style>
