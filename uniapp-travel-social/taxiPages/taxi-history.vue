<template>
  <view class="taxi-history">
    <!-- 页面标题 -->
    <view class="page-header">
      <view class="back-btn" @tap="goBack">
        <text class="back-text">返回</text>
      </view>
      <text class="header-title">历史订单</text>
      <view class="home-btn" @tap="goToHome">
        <text class="home-text">首页</text>
      </view>
    </view>
    
    <!-- 订单列表 -->
    <scroll-view 
      class="order-list-scroll"
      refresher-enabled
      refresher-threshold="80"
      refresher-color="#1989fa"
      refresher-background="#f5f5f5"
      @refresherpulling="onRefresherPulling"
      @refresherrefresh="onRefresherRefresh"
      @refresherrestore="onRefresherRestore"
      @refresherabort="onRefresherAbort"
    >
      <!-- 有订单时 -->
      <view v-if="orders.length > 0" class="order-list">
        <view 
          class="order-item" 
          v-for="order in orders" 
          :key="order.id"
        >
          <!-- 删除按钮 -->
          <view class="delete-btn" @tap.stop="deleteOrder(order.id)">
            <text class="delete-text">删除</text>
          </view>
          
          <!-- 订单状态 -->
          <view class="order-status" :class="{
            'pending': order.status === 0,
            'accepted': order.status === 1,
            'arrived': order.status === 2,
            'in-progress': order.status === 3,
            'unpaid': order.status === 4,
            'completed': order.status === 5,
            'cancelled': order.status === 6
          }">
            <text class="status-text">{{ getStatusText(order.status) }}</text>
          </view>
          

          
          <!-- 订单信息 -->
          <view class="order-content" @tap="viewOrder(order.id)">
            <view class="route-info">
              <view class="route-main">
                <view class="route-with-icons">
                  <image src="/static/img/start.png" mode="aspectFit" class="route-icon start-icon"></image>
                  <text class="route-text">{{ order.startAddress }}</text>
                  <image src="/static/img/arrow-right.png" mode="aspectFit" class="arrow-icon"></image>
                  <image src="/static/img/end.png" mode="aspectFit" class="route-icon end-icon"></image>
                  <text class="route-text">{{ order.endAddress }}</text>
                </view>
              </view>
              <text class="order-time">{{ formatTime(order.createTime) }}</text>
            </view>
            
            <view class="order-details">
              <view class="detail-left">
                <text class="detail-item">
                  <text class="detail-label">里程：</text>
                  <text class="detail-value">{{ order.distanceKm }} km</text>
                </text>
              </view>
              <view class="detail-right">
                <text class="order-price">{{ order.price }} 元</text>
                <text class="view-detail">查看详情</text>
              </view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-else class="empty-state">
        <image src="/static/img/empty.png" mode="aspectFit" class="empty-icon"></image>
        <text class="empty-text">暂无历史订单</text>
        <view class="empty-btn" @tap="goToHome">立即叫车</view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      orders: [],
      loading: false,
      refreshTimer: null
    };
  },
  onShow() {
    this.loadOrders();
    this.startStatusPolling();
    // 监听订单状态变化事件
    uni.$on('taxiOrderStatusChanged', this.loadOrders);
  },
  
  onHide() {
    this.stopStatusPolling();
    // 移除事件监听
    uni.$off('taxiOrderStatusChanged', this.loadOrders);
  },
  
  onUnload() {
    this.stopStatusPolling();
    // 移除事件监听
    uni.$off('taxiOrderStatusChanged', this.loadOrders);
  },
  methods: {
    
    // 开始状态轮询
    startStatusPolling() {
      // 每30秒刷新一次订单状态
      this.refreshTimer = setInterval(() => {
        this.loadOrders();
      }, 30000);
    },
    
    // 停止状态轮询
    stopStatusPolling() {
      if (this.refreshTimer) {
        clearInterval(this.refreshTimer);
        this.refreshTimer = null;
      }
    },
    
    // 加载历史订单
    async loadOrders() {
      this.loading = true;
      try {
        console.log('开始加载订单，token:', uni.getStorageSync('token'));
        const response = await uni.$http.get('/api/taxi/order/list');
        console.log('订单请求响应:', response);
        
        const { data } = response;
        console.log('订单数据:', data);
        
        if (data.code === 200 || data.code === 1) {
          this.orders = data.data || [];
          console.log('订单列表:', this.orders);
        } else {
          console.log('获取订单失败:', data.msg);
          this.orders = [];
        }
      } catch (error) {
        console.error('获取订单失败：', error);
        this.orders = [];
      } finally {
        this.loading = false;
      }
    },
    
    // 获取状态文本
    getStatusText(status) {
      const statusMap = {
        0: '待接单',
        1: '已接单',
        2: '已到达',
        3: '行程中',
        4: '未支付',
        5: '已完成',
        6: '已取消'
      };
      return statusMap[status] || '未知状态';
    },
    

    
    // 格式化时间
    formatTime(time) {
      if (!time) return '';
      const date = new Date(time);
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      });
    },
    
    // 查看订单详情
    viewOrder(orderId) {
      uni.navigateTo({
        url: `/taxiPages/taxi-order?id=${orderId}`
      });
    },
    
    // 去首页
    goToHome() {
      uni.navigateTo({
        url: '/pages/index'
      });
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 删除订单
    async deleteOrder(orderId) {
      // 显示删除确认弹窗
      uni.showModal({
        title: '删除订单',
        content: '确定要永久删除该历史订单吗？',
        confirmText: '删除',
        cancelText: '取消',
        confirmColor: '#ff4d4f',
        success: async (res) => {
          if (res.confirm) {
            this.loading = true;
            try {
              console.log('开始删除订单，orderId:', orderId, 'token:', uni.getStorageSync('token'));
              const response = await uni.$http.delete(`/api/taxi/order/delete/${orderId}`);
              console.log('删除订单响应:', response);
              
              const { data } = response;
              console.log('删除订单数据:', data);
              
              if (data.code === 200 || data.code === 1) {
                uni.$showMsg('删除成功');
                // 重新加载订单列表
                setTimeout(() => {
                  this.loadOrders();
                }, 500);
              } else {
                console.log('删除订单失败:', data.msg);
                uni.$showMsg(data.msg || '删除失败');
              }
            } catch (error) {
              console.error('删除订单失败：', error);
              uni.$showMsg('删除订单失败');
            } finally {
              this.loading = false;
            }
          }
        }
      });
    },
    
    // 下拉刷新事件
    onRefresherPulling() {
      // 下拉中
    },
    
    // 下拉刷新触发
    async onRefresherRefresh() {
      await this.loadOrders();
    },
    
    // 下拉刷新结束
    onRefresherRestore() {
      // 刷新完成
    },
    
    // 下拉刷新中止
    onRefresherAbort() {
      // 刷新中止
    }

  }
};
</script>

<style scoped>
.taxi-history {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.order-list-scroll {
  flex: 1;
  height: calc(100vh - 120rpx);
}

.page-header {
  padding: 30rpx;
  background-color: #fff;
  border-bottom: 1rpx solid #f0f0f0;
  display: flex;
  align-items: center;
  position: relative;
  justify-content: center;
}

.back-btn {
  position: absolute;
  left: 30rpx;
  top: 50%;
  transform: translateY(-50%);
  width: 80rpx;
  height: 80rpx;
  background-color: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 6rpx 24rpx rgba(0, 0, 0, 0.15);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10rpx);
}

.back-btn:active {
  background-color: rgba(255, 255, 255, 0.75);
  transform: translateY(-50%) scale(0.92) translateX(-5rpx);
  box-shadow: 0 3rpx 12rpx rgba(0, 0, 0, 0.1);
}

.back-text {
  font-size: 28rpx;
  color: rgba(51, 51, 51, 0.95);
  font-weight: bold;
  white-space: nowrap;
}

.home-btn {
  position: absolute;
  right: 30rpx;
  top: 50%;
  transform: translateY(-50%);
  width: 80rpx;
  height: 80rpx;
  background-color: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 6rpx 24rpx rgba(0, 0, 0, 0.15);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10rpx);
}

.home-btn:active {
  background-color: rgba(255, 255, 255, 0.75);
  transform: translateY(-50%) scale(0.92) translateX(5rpx);
  box-shadow: 0 3rpx 12rpx rgba(0, 0, 0, 0.1);
}

.home-text {
  font-size: 28rpx;
  color: rgba(51, 51, 51, 0.95);
  font-weight: bold;
  white-space: nowrap;
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin: 0 auto;
}

.order-list {
  padding: 20rpx;
}

.order-item {
  background-color: #fff;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
  position: relative;
}

.delete-btn {
  position: absolute;
  right: 20rpx;
  top: 20rpx;
  padding: 12rpx 24rpx;
  background: linear-gradient(135deg, #ff6b6b, #ff4d4f);
  color: #fff;
  font-size: 24rpx;
  border-radius: 20rpx;
  z-index: 10;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4rpx 12rpx rgba(255, 77, 79, 0.3);
  opacity: 0.85;
  display: inline-flex;
  justify-content: center;
  align-items: center;
}

.delete-btn:hover {
  opacity: 1;
  box-shadow: 0 6rpx 16rpx rgba(255, 77, 79, 0.4);
  transform: translateY(-2rpx);
}

.delete-btn:active {
  background: linear-gradient(135deg, #ff7875, #ff6b6b);
  transform: translateY(0) scale(0.96);
  box-shadow: 0 2rpx 8rpx rgba(255, 77, 79, 0.2);
}

.delete-text {
  font-weight: bold;
  letter-spacing: 1rpx;
}

.order-status {
  padding: 15rpx 30rpx;
  font-size: 28rpx;
  font-weight: bold;
}


.order-status.pending {
  background-color: #fffbe6;
  color: #faad14;
}

.order-status.accepted {
  background-color: #e6f7ff;
  color: #1890ff;
}

.order-status.arrived {
  background-color: #fff7e6;
  color: #fa8c16;
}

.order-status.in-progress {
  background-color: #f0f5ff;
  color: #722ed1;
}

.order-status.unpaid {
  background-color: #fff2f0;
  color: #ff4d4f;
}

.order-status.completed {
  background-color: #f6ffed;
  color: #52c41a;
}

.order-status.cancelled {
  background-color: #fff2f0;
  color: #ff4d4f;
}


.status-text {
  font-size: 28rpx;
  font-weight: bold;
}




.order-content {
  padding: 30rpx;
}

.route-info {
  margin-bottom: 20rpx;
}

.route-main {
  margin-bottom: 10rpx;
}

.route-with-icons {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10rpx;
}

.route-icon {
  width: 24rpx;
  height: 24rpx;
  vertical-align: middle;
}

.route-text {
  font-size: 32rpx;
  color: #333;
  line-height: 44rpx;
  flex: 1;
  min-width: 100rpx;
}

.arrow-icon {
  width: 20rpx;
  height: 20rpx;
  vertical-align: middle;
  margin: 0 10rpx;
}

.order-time {
  font-size: 26rpx;
  color: #999;
}

.order-details {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20rpx;
  border-top: 1rpx solid #f0f0f0;
}

.detail-left {
  flex: 1;
}

.detail-item {
  font-size: 28rpx;
  color: #666;
}

.detail-label {
  color: #999;
}

.detail-right {
  display: flex;
  align-items: center;
}

.order-price {
  font-size: 32rpx;
  font-weight: bold;
  color: #f53f3f;
  margin-right: 30rpx;
}

.view-detail {
  font-size: 28rpx;
  color: #1989fa;
  padding: 10rpx 20rpx;
  border: 1rpx solid #1989fa;
  border-radius: 20rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
}

.empty-icon {
  width: 200rpx;
  height: 200rpx;
  margin-bottom: 30rpx;
  opacity: 0.5;
}

.empty-text {
  font-size: 32rpx;
  color: #999;
  margin-bottom: 40rpx;
}

.empty-btn {
  padding: 20rpx 60rpx;
  background-color: #ff6b35;
  color: #fff;
  font-size: 32rpx;
  font-weight: bold;
  border-radius: 40rpx;
}
</style>
