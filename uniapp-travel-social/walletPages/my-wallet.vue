<template>
  <view class="wallet-page-container">
    <tn-nav-bar
      fixed
      :isBack="true"
      title="我的钱包"
      :bottomShadow="true"
      class="custom-nav-bar"
    ></tn-nav-bar>

    <view class="content-wrap">
      <!-- 余额卡片 -->
      <view class="balance-card">
        <view class="balance-header">
          <text class="balance-title">当前余额</text>
          <text class="balance-tip">实时更新</text>
        </view>
        <view class="balance-amount">
          <text class="amount-symbol">¥</text>
          <text class="amount-number">{{ wallet.balance || '0.00' }}</text>
        </view>
        <view class="balance-btn-group">
          <button class="operation-btn recharge-btn" @click="showRecharge = true">充值</button>
          <button class="operation-btn withdraw-btn" @click="showWithdraw = true">提现</button>
        </view>
      </view>

      <!-- 快捷入口 -->
      <view class="quick-actions">
        <view class="quick-item" @click="viewAllRecords">
          <view class="quick-icon quick-icon--records">
            <text class="quick-icon-text">记</text>
          </view>
          <text class="quick-label">全部记录</text>
        </view>
        <view class="quick-item" @click="goShop">
          <view class="quick-icon quick-icon--shop">
            <text class="quick-icon-text">购</text>
          </view>
          <text class="quick-label">去购物</text>
        </view>
        <view class="quick-item" @click="goHotel">
          <view class="quick-icon quick-icon--hotel">
            <text class="quick-icon-text">住</text>
          </view>
          <text class="quick-label">订酒店</text>
        </view>
        <view class="quick-item" @click="goFood">
          <view class="quick-icon quick-icon--food">
            <text class="quick-icon-text">吃</text>
          </view>
          <text class="quick-label">订美食</text>
        </view>
      </view>

      <!-- 最近交易 -->
      <view class="record-section">
        <view class="record-header">
          <text class="record-title">最近交易</text>
          <text class="record-more" @click="viewAllRecords" v-if="recentRecords.length > 0">查看全部 ></text>
        </view>

        <view class="record-list" v-if="!loading">
          <view class="record-item" v-for="(item, index) in recentRecords" :key="index">
            <view class="record-icon" :class="item.iconClass">
              <text class="icon-text">{{ item.iconText }}</text>
            </view>
            <view class="record-info">
              <text class="record-type">{{ item.typeName }}</text>
              <text class="record-time">{{ formatTime(item.tradeTime || item.createTime) }}</text>
            </view>
            <text class="record-amount" :class="item.type === 'income' ? 'income-amount' : 'expense-amount'">
              {{ item.type === 'income' ? '+' : '-' }}¥{{ Math.abs(Number(item.amount || 0)).toFixed(2) }}
            </text>
          </view>
        </view>

        <view class="loading-state" v-if="loading && recentRecords.length === 0">
          <view class="loading-spinner"></view>
          <text class="loading-text">加载中...</text>
        </view>

        <view class="empty-state" v-if="!loading && recentRecords.length === 0">
          <text class="empty-text">暂无交易记录</text>
          <text class="empty-subtext">充值或消费后将显示在这里</text>
        </view>
      </view>
    </view>

    <!-- 充值弹窗 -->
    <tn-popup v-model="showRecharge" mode="center" width="680rpx" @close="showRecharge = false">
      <view class="popup-form">
        <view class="popup-header">
          <text class="popup-title">钱包充值</text>
        </view>
        <view class="form-item">
          <tn-input
            v-model="rechargeAmount"
            placeholder="请输入充值金额"
            type="digit"
            label="充值金额"
            class="form-input"
          ></tn-input>
        </view>
        <view class="form-item">
          <tn-input
            v-model="rechargeBizId"
            placeholder="请输入订单号"
            label="订单号"
            class="form-input"
          ></tn-input>
        </view>
        <button class="popup-btn recharge-popup-btn" @click="handleRecharge">确认充值</button>
      </view>
    </tn-popup>

    <!-- 提现弹窗 -->
    <tn-popup v-model="showWithdraw" mode="center" width="680rpx" @close="showWithdraw = false">
      <view class="popup-form">
        <view class="popup-header">
          <text class="popup-title">钱包提现</text>
        </view>
        <view class="form-item">
          <tn-input
            v-model="withdrawAmount"
            placeholder="请输入提现金额"
            type="digit"
            label="提现金额"
            class="form-input"
          ></tn-input>
        </view>
        <view class="balance-tip-row">
          <text class="balance-tip-text">当前余额：¥ {{ wallet.balance || '0.00' }}</text>
        </view>
        <view class="form-item">
          <tn-input
            v-model="withdrawBizId"
            placeholder="请输入订单号"
            label="订单号"
            class="form-input"
          ></tn-input>
        </view>
        <button class="popup-btn withdraw-popup-btn" @click="handleWithdraw">确认提现</button>
      </view>
    </tn-popup>
  </view>
</template>

<script>
export default {
  name: 'MyWallet',
  data() {
    return {
      wallet: { balance: 0 },
      recentRecords: [],
      loading: true,
      showRecharge: false,
      showWithdraw: false,
      rechargeAmount: '',
      rechargeBizId: '',
      withdrawAmount: '',
      withdrawBizId: ''
    }
  },
  created() {
    this.getWalletBalance()
    this.getRecentRecords()
  },
  methods: {
    async getWalletBalance() {
      const userId = Number(uni.getStorageSync('userId'))
      if (!userId) {
        this.loading = false
        return uni.$showMsg('用户ID不存在，请重新登录')
      }
      try {
        const { data } = await uni.$http.get(`/wallet/getBalance?userId=${userId}`)
        if (data.code === 1) {
          this.wallet = data.data
          this.wallet.balance = Number(this.wallet.balance || 0)
        } else {
          uni.$showMsg(data.msg || '查询余额失败')
        }
      } catch (e) {
        uni.$showMsg('网络异常，查询余额失败')
      }
    },

    async getRecentRecords() {
      const userId = Number(uni.getStorageSync('userId'))
      if (!userId) {
        this.loading = false
        return
      }
      try {
        const { data } = await uni.$http.get(`/wallet/getRecentRecords?userId=${userId}&limit=5`)
        if (data.code === 1) {
          this.recentRecords = (data.data || []).map(item => ({
            ...item,
            amount: Number(item.amount) || 0,
            iconClass: this.getRecordIconClass(item.bizType),
            iconText: this.getRecordIconText(item.bizType),
            typeName: this.getRecordTypeName(item.bizType, item.bizId)
          }))
        } else {
          uni.$showMsg(data.msg || '查询记录失败')
        }
      } catch (e) {
        uni.$showMsg('网络异常，查询记录失败')
      } finally {
        this.loading = false
      }
    },

    viewAllRecords() {
      uni.navigateTo({
        url: '/walletPages/all-records'
      })
    },

    goShop() {
      uni.switchTab({
        url: '/pages/index'
      })
    },

    goHotel() {
      uni.navigateTo({
        url: '/hotelPages/hotel-list'
      })
    },

    goFood() {
      uni.navigateTo({
        url: '/foodPages/food-list'
      })
    },

    async handleRecharge() {
      const userId = Number(uni.getStorageSync('userId'))
      const amount = Number(this.rechargeAmount)
      const bizId = this.rechargeBizId.trim()

      if (!userId) return uni.$showMsg('用户ID不存在，请重新登录')
      if (!bizId) return uni.$showMsg('请输入充值订单号')
      if (isNaN(amount) || amount <= 0) return uni.$showMsg('请输入有效的充值金额（大于0）')

      try {
        const { data } = await uni.$http.post(`/wallet/recharge?userId=${userId}&amount=${amount}&bizId=${bizId}`)
        if (data.code === 1) {
          uni.$showMsg('充值成功')
          this.showRecharge = false
          await this.getWalletBalance()
          this.getRecentRecords()
          this.rechargeAmount = ''
          this.rechargeBizId = ''
        } else {
          uni.$showMsg(data.msg || '充值失败')
        }
      } catch (e) {
        uni.$showMsg('网络异常，充值请求失败')
      }
    },

    async handleWithdraw() {
      const userId = Number(uni.getStorageSync('userId'))
      const amount = Number(this.withdrawAmount)
      const bizId = this.withdrawBizId.trim()
      const currentBalance = Number(this.wallet.balance || 0)

      if (!userId) return uni.$showMsg('用户ID不存在，请重新登录')
      if (!bizId) return uni.$showMsg('请输入提现订单号')
      if (isNaN(amount) || amount <= 0) return uni.$showMsg('请输入有效的提现金额（大于0）')
      if (amount > currentBalance) return uni.$showMsg('提现金额不能超过当前余额')

      try {
        const { data } = await uni.$http.post(`/wallet/withdraw?userId=${userId}&amount=${amount}&bizId=${bizId}`)
        if (data.code === 1) {
          uni.$showMsg('提现申请成功')
          this.showWithdraw = false
          await this.getWalletBalance()
          this.getRecentRecords()
          this.withdrawAmount = ''
          this.withdrawBizId = ''
        } else {
          uni.$showMsg(data.msg || '提现失败')
        }
      } catch (e) {
        uni.$showMsg('网络异常，提现请求失败')
      }
    },

    formatTime(time) {
      if (!time) return ''
      try {
        const date = new Date(time)
        return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
      } catch (e) {
        return time
      }
    },

    getRecordIconClass(bizType) {
      switch(bizType) {
        case 'recharge': return 'recharge-icon'
        case 'withdraw': return 'withdraw-icon'
        case 'order_pay': return 'payment-icon'
        default: return 'withdraw-icon'
      }
    },

    getRecordIconText(bizType) {
      switch(bizType) {
        case 'recharge': return '充'
        case 'withdraw': return '提'
        case 'order_pay': return '付'
        default: return '其'
      }
    },

    getRecordTypeName(bizType, bizId) {
      switch(bizType) {
        case 'recharge': return '充值'
        case 'withdraw': return '提现'
        case 'order_pay': return `订单支付(${bizId || '未知订单'})`
        default: return '其他'
      }
    }
  }
}
</script>

<style lang="scss" scoped>
$primary-blue: #1677ff;
$primary-orange: #ff7d00;
$success-green: #00b42a;
$danger-red: #f53f3f;
$light-gray: #f8f9fa;
$border-gray: #e5e7eb;
$text-primary: #1f2937;
$text-secondary: #6b7280;
$text-tertiary: #9ca3af;
$spacing-xs: 8rpx;
$spacing-sm: 16rpx;
$spacing-md: 24rpx;
$spacing-lg: 32rpx;
$spacing-xl: 40rpx;

.custom-nav-bar {
  z-index: 999;
}

.wallet-page-container {
  background-color: $light-gray;
  min-height: 100vh;
}

.content-wrap {
  padding-top: 92rpx;
  padding-left: $spacing-md;
  padding-right: $spacing-md;
  padding-bottom: $spacing-lg;
}

// 余额卡片
.balance-card {
  background: linear-gradient(135deg, $primary-blue 0%, #4096ff 100%);
  border-radius: 20rpx;
  margin-bottom: $spacing-lg;
  box-shadow: 0 8rpx 24rpx rgba(22, 119, 255, 0.15);
  padding: $spacing-xl $spacing-lg $spacing-lg;

  .balance-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-sm;
  }

  .balance-title {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.9);
    font-weight: 400;
  }

  .balance-tip {
    font-size: 22rpx;
    color: rgba(255, 255, 255, 0.7);
  }

  .balance-amount {
    display: flex;
    align-items: baseline;
    margin-bottom: $spacing-xl;
  }

  .amount-symbol {
    font-size: 36rpx;
    color: #fff;
    font-weight: 600;
    margin-right: 8rpx;
  }

  .amount-number {
    font-size: 56rpx;
    font-weight: 700;
    color: #fff;
    letter-spacing: 2rpx;
  }

  .balance-btn-group {
    display: flex;
    gap: $spacing-md;
  }

  .operation-btn {
    flex: 1;
    border: none;
    border-radius: 12rpx;
    padding: 18rpx 0;
    font-size: 30rpx;
    font-weight: 500;

    &:active {
      transform: translateY(1rpx);
    }
  }

  .recharge-btn {
    background-color: rgba(255, 255, 255, 0.95);
    color: $primary-blue;
  }

  .withdraw-btn {
    background-color: rgba(255, 255, 255, 0.2);
    color: #fff;
  }
}

// 快捷入口
.quick-actions {
  display: flex;
  background: #fff;
  border-radius: 20rpx;
  padding: $spacing-lg 0;
  margin-bottom: $spacing-lg;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.quick-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
}

.quick-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-icon--records {
  background: linear-gradient(135deg, $success-green 0%, #00c853 100%);
}

.quick-icon--shop {
  background: linear-gradient(135deg, #ff7d00 0%, #ff9741 100%);
}

.quick-icon--hotel {
  background: linear-gradient(135deg, $primary-blue 0%, #4096ff 100%);
}

.quick-icon--food {
  background: linear-gradient(135deg, $danger-red 0%, #ff5722 100%);
}

.quick-icon-text {
  font-size: 32rpx;
  font-weight: 700;
  color: #fff;
}

.quick-label {
  font-size: 24rpx;
  color: $text-secondary;
  font-weight: 500;
}

// 记录区域
.record-section {
  background-color: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $spacing-md;
  border-bottom: 1px solid $border-gray;
}

.record-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
}

.record-more {
  font-size: 26rpx;
  color: $primary-blue;
}

.record-list {
  padding: 0 $spacing-md;
}

.record-item {
  display: flex;
  align-items: center;
  padding: $spacing-md 0;
  border-bottom: 1px solid $border-gray;

  &:last-child {
    border-bottom: none;
  }

  .record-info {
    flex: 1;
    margin: 0 $spacing-md;
  }
}

// 记录图标
.record-icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  .icon-text {
    font-size: 26rpx;
    font-weight: 600;
    color: #fff;
  }
}

.recharge-icon {
  background: linear-gradient(135deg, $success-green 0%, #00c853 100%);
  box-shadow: 0 4rpx 12rpx rgba(0, 180, 42, 0.2);
}

.withdraw-icon {
  background: linear-gradient(135deg, $danger-red 0%, #ff5722 100%);
  box-shadow: 0 4rpx 12rpx rgba(245, 63, 63, 0.2);
}

.payment-icon {
  background: linear-gradient(135deg, $primary-blue 0%, #4096ff 100%);
  box-shadow: 0 4rpx 12rpx rgba(22, 119, 255, 0.2);
}

.record-type {
  font-size: 30rpx;
  color: $text-primary;
  margin-bottom: $spacing-xs;
  font-weight: 500;
  display: block;
}

.record-time {
  font-size: 24rpx;
  color: $text-tertiary;
  display: block;
}

.record-amount {
  font-size: 30rpx;
  font-weight: 600;
  flex-shrink: 0;
}

.income-amount {
  color: $success-green;
}

.expense-amount {
  color: $danger-red;
}

// 状态提示
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60rpx 0;
  color: $text-tertiary;

  .loading-spinner {
    width: 36rpx;
    height: 36rpx;
    border: 3rpx solid $border-gray;
    border-top-color: $primary-blue;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    margin-bottom: $spacing-sm;
  }

  .loading-text {
    font-size: 28rpx;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60rpx 0;

  .empty-text {
    font-size: 30rpx;
    color: $text-secondary;
    margin-bottom: $spacing-xs;
    font-weight: 500;
  }

  .empty-subtext {
    font-size: 26rpx;
    color: $text-tertiary;
  }
}

// 弹窗
.popup-form {
  width: 680rpx;
  max-width: 90vw;
  background-color: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  padding: $spacing-lg;
}

.popup-header {
  text-align: center;
  margin-bottom: $spacing-md;
  padding-bottom: $spacing-sm;
  border-bottom: 1px solid $border-gray;
}

.popup-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
}

.form-item {
  margin-bottom: $spacing-md;
}

.form-input {
  --tn-input-label-width: 120rpx;
}

.balance-tip-row {
  padding: 0 0 $spacing-md 0;
}

.balance-tip-text {
  font-size: 26rpx;
  color: $text-tertiary;
}

.popup-btn {
  width: 100%;
  border: none;
  border-radius: 12rpx;
  padding: 20rpx 0;
  font-size: 30rpx;
  font-weight: 500;
  margin-top: $spacing-sm;

  &:active {
    transform: scale(0.98);
  }
}

.recharge-popup-btn {
  background: linear-gradient(135deg, $primary-blue 0%, #4096ff 100%);
  color: #fff;
  box-shadow: 0 4rpx 12rpx rgba(22, 119, 255, 0.2);
}

.withdraw-popup-btn {
  background: linear-gradient(135deg, $primary-orange 0%, #ff9741 100%);
  color: #fff;
  box-shadow: 0 4rpx 12rpx rgba(255, 125, 0, 0.2);
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
