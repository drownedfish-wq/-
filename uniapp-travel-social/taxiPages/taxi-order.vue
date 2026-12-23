<template>
  <view class="taxi-order">
    <!-- 顶部导航栏 -->
    <view class="navbar">
      <view class="back-btn" @tap="goBack">
        <text class="back-text">返回</text>
      </view>
      <view class="title">订单详情</view>
      <view class="placeholder"></view>
    </view>
    
    <!-- 订单状态 -->
    <view class="status-section" :class="orderStatusClass">
      <text class="status-icon">{{ orderStatusIcon }}</text>
      <text class="status-text">{{ orderStatusText }}</text>
      <text class="status-desc">{{ orderStatusDesc }}</text>
    </view>
    
    <!-- 地图展示已移除 -->
    
    <!-- 行程信息 -->
    <view class="info-section">
      <view class="info-title">行程信息</view>
      
      <!-- 起点终点 -->
      <view class="trip-info">
        <view class="trip-item">
          <view class="trip-icon start-icon"></view>
          <text class="trip-text">{{ order.startAddress }}</text>
        </view>
        <view class="trip-arrow"></view>
        <view class="trip-item">
          <view class="trip-icon end-icon"></view>
          <text class="trip-text">{{ order.endAddress }}</text>
        </view>
      </view>
      
      <!-- 行程详情 -->
      <view class="detail-grid">
        <view class="detail-item">
          <text class="detail-label">行程距离</text>
          <text class="detail-value">{{ order.distanceKm }} km</text>
        </view>
        <view class="detail-item">
          <text class="detail-label">订单金额</text>
          <text class="detail-value price">{{ order.price }} 元</text>
        </view>
        <view class="detail-item">
          <text class="detail-label">订单编号</text>
          <text class="detail-value">{{ order.orderNo }}</text>
        </view>
        <view class="detail-item">
          <text class="detail-label">创建时间</text>
          <text class="detail-value">{{ formatTime(order.createTime) }}</text>
        </view>
      </view>
    </view>
    
    <!-- 司机信息 -->
    <view class="driver-section" v-if="order.driverName">
      <view class="info-title">司机信息</view>
      <view class="driver-info">
        <view class="driver-avatar">
          <text class="avatar-text">{{ order.driverName.charAt(0) }}</text>
        </view>
        <view class="driver-details">
          <view class="driver-name">{{ order.driverName }}</view>
          <view class="car-info">
            <text class="car-type">{{ order.carType }}</text>
            <text class="car-number">{{ order.carNumber }}</text>
          </view>
        </view>
        <view class="contact-btn">
          <text class="contact-icon">📞</text>
        </view>
      </view>
    </view>
    
    <!-- 操作按钮 -->
    <view class="action-section">



      <view 
        v-if="order.status === 2" 
        class="action-btn confirm-btn" 
        @tap="startTrip"
      >
        <text class="btn-text">开始行程</text>
      </view>

      <view 
        v-if="order.status === 3" 
        class="action-btn confirm-btn" 
        @tap="confirmDelivery"
      >
        <text class="btn-text">确认送达</text>
      </view>

      <view 
        v-if="order.status === 0" 
        class="action-btn cancel-btn" 
        @tap="cancelOrder"
      >
        <text class="btn-text">取消订单</text>
      </view>

      <view 
        v-if="order.status === 4" 
        class="action-btn confirm-btn" 
        @tap="payOrder"
      >
        <text class="btn-text">支付订单</text>
      </view>
    </view>
    
    <!-- 加载中 -->
    <view class="loading" v-if="loading">
      <uni-load-more :loading="true" :text="loadingText"></uni-load-more>
    </view>
    
    <!-- 错误提示 -->
    <view class="error" v-if="error">
      <text class="error-text">{{ error }}</text>
      <view class="retry-btn" @tap="getOrderDetail">
        <text class="btn-text">重新加载</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      orderId: '',
      order: {
        id: '',
        userId: '',
        orderNo: '',
        startAddress: '',
        endAddress: '',
        distanceKm: '',
        price: '',
        status: 0,
        driverName: '',
        carNumber: '',
        carType: '',
        createTime: ''
      },
      // 地图相关属性已移除，使用模拟地图
      loading: false,
      loadingText: '加载中...',
      error: '',
      // 定时器引用
      timers: {
        orderStatus: null,
        driverArrival: null,
        tripStart: null,
        tripComplete: null
      }
    };
  },
  
  onLoad(options) {
    this.orderId = options.id;
    this.getOrderDetail();
  },
  
  onShow() {
    if (this.orderId) {
      this.getOrderDetail();
    }
  },
  
  computed: {
    // 订单状态样式类
    orderStatusClass() {
      const classMap = {
        0: 'status-pending',
        1: 'status-accepted',
        2: 'status-arrived',
        3: 'status-in-progress',
        4: 'status-unpaid',
        5: 'status-completed',
        6: 'status-canceled'
      };
      return classMap[this.order.status] || '';
    },
    
    // 订单状态图标
    orderStatusIcon() {
      const iconMap = {
        0: '⏳',
        1: '👤',
        2: '🚕',
        3: '🗺️',
        4: '📍',
        5: '✅',
        6: '❌'
      };
      return iconMap[this.order.status] || '📋';
    },
    
    // 订单状态文本
    orderStatusText() {
      const textMap = {
        0: '待接单',
        1: '已接单',
        2: '已到达',
        3: '行程中',
        4: '已送达',
        5: '已完成',
        6: '已取消'
      };
      return textMap[this.order.status] || '未知状态';
    },
    
    // 订单状态描述
    orderStatusDesc() {
      const descMap = {
        0: '正在等待司机接单',
        1: '司机已接单，正在前往起点',
        2: '司机已到达起点，请上车',
        3: '行程中，请注意安全',
        4: '您已安全送达目的地，请尽快支付',
        5: '行程已完成，感谢您的使用',
        6: '订单已取消'
      };
      return descMap[this.order.status] || '';
    }
  },
  
  methods: {
    
    // 格式化时间
    formatTime(timeString) {
      if (!timeString) return '';
      const date = new Date(timeString);
      const year = date.getFullYear();
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const day = date.getDate().toString().padStart(2, '0');
      const hours = date.getHours().toString().padStart(2, '0');
      const minutes = date.getMinutes().toString().padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    },
    
    // 模拟订单状态变化
    simulateOrderStatus() {
      // 只有待接单状态才需要模拟
      if (this.order.status !== 0) return;
      
      // 清除之前的定时器
      if (this.timers.orderStatus) {
        clearTimeout(this.timers.orderStatus);
      }
      
      // 模拟5秒后司机接单（延长了时间）
      this.timers.orderStatus = setTimeout(() => {
        if (this.order.status === 0) {
          // 重新获取订单详情，使用后端返回的真实数据
          this.getOrderDetailFromBackend();
        }
      }, 5000);
    },
    
    // 从后端获取订单详情
    async getOrderDetailFromBackend() {
      try {
        const { data } = await uni.$http.get(`/api/taxi/order/detail/${this.orderId}`);
        if (data.code === 1 && data.data) {
          // 更新订单状态为已接单
          this.order = {
            ...data.data,
            status: 1
          };
          uni.showToast({
            title: '司机已接单',
            icon: 'success'
          });
          
          // 模拟司机前往起点
          this.simulateDriverArrival();
        }
      } catch (err) {
        console.error('获取订单详情失败:', err);
      }
    },
    
    // 模拟司机到达起点
    simulateDriverArrival() {
      if (this.order.status !== 1) return;
      
      // 清除之前的定时器
      if (this.timers.driverArrival) {
        clearTimeout(this.timers.driverArrival);
      }
      
      // 模拟5秒后司机到达起点
      this.timers.driverArrival = setTimeout(() => {
        if (this.order.status === 1) {
          this.order.status = 2;
          uni.showToast({
            title: '司机已到达起点',
            icon: 'success'
          });
          
          // 模拟行程开始
          this.simulateTripStart();
        }
      }, 5000);
    },
    
    // 模拟行程开始
    simulateTripStart() {
      if (this.order.status !== 2) return;
      
      // 清除之前的定时器
      if (this.timers.tripStart) {
        clearTimeout(this.timers.tripStart);
      }
      
      // 模拟2秒后行程开始
      this.timers.tripStart = setTimeout(() => {
        if (this.order.status === 2) {
          this.order.status = 3;
          uni.showToast({
            title: '行程已开始',
            icon: 'success'
          });
          
          // 模拟行程完成
          this.simulateTripComplete();
        }
      }, 2000);
    },
    
    // 模拟行程完成
    simulateTripComplete() {
      if (this.order.status !== 3) return;
      
      // 清除之前的定时器
      if (this.timers.tripComplete) {
        clearTimeout(this.timers.tripComplete);
      }
      
      // 模拟8秒后行程完成
      this.timers.tripComplete = setTimeout(() => {
        if (this.order.status === 3) {
          this.order.status = 4;
          uni.showToast({
            title: '已送达',
            icon: 'success'
          });
        }
      }, 8000);
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    

    
    // 获取订单详情
    async getOrderDetail() {
      this.error = '';
      try {
        const { data } = await uni.$http.get(`/api/taxi/order/detail/${this.orderId}`);
        if (data.code === 1 && data.data) {
          this.order = data.data;
          // 地图更新方法已移除，使用模拟地图
          
          // 只有非已取消状态才启动订单状态模拟
          if (this.order.status !== 6) {
            this.simulateOrderStatus();
          }
        } else {
          this.error = data.msg || '获取失败';
        }
      } catch (err) {
        console.error(err);
        this.error = '网络异常';
      }
    },
    

    
    // 开始行程
    startTrip() {
      uni.showModal({
        title: '开始行程',
        content: '确认开始行程吗？',
        confirmText: '确认',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            uni.showLoading({
              title: '处理中...',
              mask: true
            });
            
            uni.$http.post(`/api/taxi/order/confirm/${this.order.id}`)
              .then((res) => {
                uni.hideLoading();
                if (res.data && res.data.code === 1) {
                  uni.showToast({
                    title: '行程已开始',
                    icon: 'success'
                  });
                  // 重新获取订单详情
                  this.getOrderDetail();
                } else {
                  uni.$showMsg(res.data?.msg || '操作失败');
                }
              })
              .catch((err) => {
                uni.hideLoading();
                console.error('开始行程失败:', err);
                uni.$showMsg('网络请求失败');
              });
          }
        }
      });
    },
    
    // 确认送达
    confirmDelivery() {
      uni.showModal({
        title: '确认送达',
        content: '确认已送达目的地吗？',
        confirmText: '确认',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            uni.showLoading({
              title: '处理中...',
              mask: true
            });
            
            uni.$http.post(`/api/taxi/order/confirm/${this.order.id}`)
              .then((res) => {
                uni.hideLoading();
                if (res.data && res.data.code === 1) {
                  uni.showToast({
                    title: '已送达',
                    icon: 'success'
                  });
                  // 重新获取订单详情
                  this.getOrderDetail();
                } else {
                  uni.$showMsg(res.data?.msg || '确认失败');
                }
              })
              .catch((err) => {
                uni.hideLoading();
                console.error('确认送达失败:', err);
                uni.$showMsg('网络请求失败');
              });
          }
        }
      });
    },
    
    // 取消订单
    cancelOrder() {
      uni.showModal({
        title: '取消订单',
        content: '确定要取消该订单吗？',
        confirmText: '确定取消',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            uni.showLoading({
              title: '处理中...',
              mask: true
            });
            
            uni.$http.post(`/api/taxi/order/cancel/${this.order.id}`)
              .then((res) => {
                uni.hideLoading();
                if (res.data && res.data.code === 1) {
                  // 清除所有定时器，终止模拟状态
                  this.clearAllTimers();
                  
                  // 立即更新本地订单状态为已取消
                  this.order.status = 6;
                  
                  uni.showToast({
                    title: '订单已取消',
                    icon: 'success'
                  });
                  // 重新获取订单详情，确保数据一致性
                  this.getOrderDetail();
                  // 触发全局事件，通知历史订单页面更新
                  uni.$emit('taxiOrderStatusChanged');
                } else {
                  uni.$showMsg(res.data?.msg || '取消失败');
                }
              })
              .catch((err) => {
                uni.hideLoading();
                console.error('取消订单失败:', err);
                uni.$showMsg('网络请求失败');
              });
          }
        }
      });
    },
    
    // 清除所有定时器
    clearAllTimers() {
      // 清除所有定时器
      Object.values(this.timers).forEach(timer => {
        if (timer) {
          clearTimeout(timer);
        }
      });
      
      // 重置定时器对象
      this.timers = {
        orderStatus: null,
        driverArrival: null,
        tripStart: null,
        tripComplete: null
      };
    },
    
    // 支付订单
    payOrder() {
      uni.showModal({
        title: '支付订单',
        content: '确定要支付该订单吗？',
        confirmText: '确定支付',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            // 显示加载中状态
            uni.showLoading({
              title: '检查余额中...',
              mask: true
            });
            
            // 调用钱包支付API
            const userId = Number(uni.getStorageSync('userId'));
            const amount = Number(this.order.price);
            const bizId = `taxi_${this.order.id}`;
            
            if (!userId) {
              uni.hideLoading();
              return uni.$showMsg('用户ID不存在，请重新登录');
            }
            
            // 先检查钱包余额
            uni.$http.get(`/wallet/getBalance?userId=${userId}`)
              .then((balanceRes) => {
                if (balanceRes.data && balanceRes.data.code === 1) {
                  const wallet = balanceRes.data.data;
                  const balance = Number(wallet.balance || 0);
                  
                  // 检查余额是否足够
                  if (balance < amount) {
                    uni.hideLoading();
                    return uni.$showMsg('钱包余额不足，请先充值');
                  }
                  
                  // 余额足够，继续支付
                  uni.showLoading({
                    title: '支付中...',
                    mask: true
                  });
                  
                  // 调用钱包支付接口
                  uni.$http.post(`/api/taxi/order/confirm/${this.order.id}`)
                    .then((res) => {
                      uni.hideLoading();
                      if (res.data && res.data.code === 1) {
                        uni.$showMsg('支付成功');
                        // 重新获取订单详情
                        this.getOrderDetail();
                        // 触发全局事件，通知历史订单页面更新
                        uni.$emit('taxiOrderStatusChanged');
                      } else {
                        uni.$showMsg(res.data?.msg || '支付失败');
                      }
                    })
                    .catch((err) => {
                      uni.hideLoading();
                      console.error('支付失败:', err);
                      uni.$showMsg('网络请求失败');
                    });
                } else {
                  uni.hideLoading();
                  uni.$showMsg('获取余额失败');
                }
              })
              .catch((err) => {
                uni.hideLoading();
                console.error('获取余额失败:', err);
                uni.$showMsg('网络请求失败');
              });
          }
        }
      });
    },
    

    
    // 地图相关方法已移除，使用模拟地图
    
  }
};
</script>

<style scoped>
.taxi-order {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 导航栏 */
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 120rpx;
  background-color: #fff;
  padding: 0 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-btn {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-text {
  font-size: 32rpx;
  color: #333;
}

.title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.placeholder {
  width: 80rpx;
}

/* 订单状态 */
.status-section {
  padding: 60rpx 30rpx;
  text-align: center;
}

.status-pending {
  background-color: #fffbe6;
}

.status-accepted {
  background-color: #e6f7ff;
}

.status-arrived {
  background-color: #fff7e6;
}

.status-in-progress {
  background-color: #f0f5ff;
}

.status-unpaid {
  background-color: #fff2f0;
}

.status-completed {
  background-color: #f6ffed;
}

.status-canceled {
  background-color: #fff2f0;
}



.status-icon {
  font-size: 80rpx;
  display: block;
  margin-bottom: 20rpx;
}

.status-text {
  font-size: 40rpx;
  font-weight: bold;
  margin-bottom: 10rpx;
}

.status-desc {
  font-size: 28rpx;
  opacity: 0.8;
}

.status-pending .status-text {
  color: #faad14;
}

.status-accepted .status-text {
  color: #1890ff;
}

.status-arrived .status-text {
  color: #fa8c16;
}

.status-in-progress .status-text {
  color: #722ed1;
}

.status-unpaid .status-text {
  color: #ff4d4f;
}

.status-completed .status-text {
  color: #52c41a;
}

.status-canceled .status-text {
  color: #ff4d4f;
}



/* 地图容器已移除 */

/* 信息区块 */
.info-section, .driver-section {
  background-color: #fff;
  margin: 20rpx;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.info-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
  padding-bottom: 15rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

/* 行程信息 */
.trip-info {
  margin-bottom: 30rpx;
}

.trip-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 20rpx;
}

.trip-icon {
  width: 24rpx;
  height: 24rpx;
  border-radius: 50%;
  margin-right: 20rpx;
  margin-top: 4rpx;
}

.start-icon {
  background-color: #00b42a;
}

.end-icon {
  background-color: #f53f3f;
}

.trip-text {
  flex: 1;
  font-size: 32rpx;
  color: #333;
  line-height: 44rpx;
}

.trip-arrow {
  width: 2rpx;
  height: 40rpx;
  background-color: #e8e8e8;
  margin-left: 11rpx;
  margin-bottom: 10rpx;
}

/* 详情网格 */
.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}

.detail-item {
  display: flex;
  flex-direction: column;
}

.detail-label {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 5rpx;
}

.detail-value {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.detail-value.price {
  color: #f53f3f;
  font-weight: bold;
}

/* 司机信息 */
.driver-info {
  display: flex;
  align-items: center;
}

.driver-avatar {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background-color: #1890ff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 30rpx;
}

.avatar-text {
  font-size: 40rpx;
  color: #fff;
  font-weight: bold;
}

.driver-details {
  flex: 1;
}

.driver-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 10rpx;
}

.car-info {
  font-size: 28rpx;
  color: #666;
}

.car-type {
  margin-right: 20rpx;
}

.contact-btn {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.contact-icon {
  font-size: 40rpx;
}

/* 操作按钮 */
.action-section {
  padding: 30rpx;
  display: flex;
  gap: 20rpx;
  position: sticky;
  bottom: 0;
  background-color: #f5f5f5;
  border-top: 1rpx solid #e8e8e8;
}

.action-btn {
  flex: 1;
  height: 90rpx;
  border-radius: 45rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  font-weight: bold;
}



.confirm-btn {
  background-color: #52c41a;
  color: #fff;
}

.cancel-btn {
  background-color: #ff4d4f;
  color: #fff;
}

.history-btn {
  background-color: #f0f0f0;
  color: #333;
}

/* 加载和错误 */
.loading {
  padding: 60rpx 0;
  text-align: center;
}

.error {
  padding: 60rpx 30rpx;
  text-align: center;
  color: #ff4d4f;
}

.error-text {
  display: block;
  margin-bottom: 30rpx;
  font-size: 28rpx;
}

.retry-btn {
  width: 200rpx;
  height: 80rpx;
  background-color: #1890ff;
  color: #fff;
  border-radius: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
}

/* 响应式调整 */
@media (max-width: 750rpx) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
  
  .action-section {
    flex-direction: column;
  }
  
  .action-btn {
    width: 100%;
  }
}




</style>