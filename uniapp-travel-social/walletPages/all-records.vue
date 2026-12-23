<template>
  <view class="all-records-page">
    <tn-nav-bar
      fixed
      :isBack="true"
      title="全部记录"
      :bottomShadow="true"
      class="custom-nav-bar"
    ></tn-nav-bar>

    <view class="content-wrap">
      <view class="record-list" v-if="!loading">
        <view class="record-item" v-for="(item, index) in records" :key="index">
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

      <view class="loading-state" v-if="loading && records.length === 0">
        <view class="loading-spinner"></view>
        <text class="loading-text">加载中...</text>
      </view>

      <view class="empty-state" v-if="!loading && records.length === 0">
        <text class="empty-text">暂无收支记录</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'AllRecords',
  data() {
    return {
      records: [],
      loading: true
    }
  },
  created() {
    this.getAllRecords()
  },
  methods: {
    async getAllRecords() {
      const userId = Number(uni.getStorageSync('userId'))
      if (!userId) {
        this.loading = false
        return
      }
      try {
        const { data } = await uni.$http.get(`/wallet/getAllRecords?userId=${userId}`)
        if (data.code === 1) {
          this.records = (data.data || []).map(item => ({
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
$success-green: #00b42a;
$danger-red: #f53f3f;
$light-gray: #f8f9fa;
$border-gray: #e5e7eb;
$text-primary: #1f2937;
$text-secondary: #6b7280;
$text-tertiary: #9ca3af;
$spacing-md: 24rpx;
$spacing-sm: 16rpx;

.custom-nav-bar {
  z-index: 999;
}

.all-records-page {
  background-color: $light-gray;
  min-height: 100vh;
}

.content-wrap {
  padding-top: 92rpx;
  padding-left: $spacing-md;
  padding-right: $spacing-md;
  padding-bottom: 40rpx;
}

.record-list {
  background-color: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.record-item {
  display: flex;
  align-items: center;
  padding: $spacing-md;
  border-bottom: 1px solid $border-gray;

  &:last-child {
    border-bottom: none;
  }

  .record-info {
    flex: 1;
    margin: 0 $spacing-md;
  }
}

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
  margin-bottom: 8rpx;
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

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 0;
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
  align-items: center;
  justify-content: center;
  padding: 80rpx 0;
  background-color: #fff;
  border-radius: 20rpx;

  .empty-text {
    font-size: 28rpx;
    color: $text-tertiary;
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
