<template>
  <view class="route-order">
    <!-- 顶部导航 -->
    <tn-nav-bar fixed :isBack="true" title="我的路线订单"></tn-nav-bar>
    
    <!-- 订单状态筛选 -->
    <view class="order-tabs">
      <view 
        class="tab-item" 
        v-for="tab in orderTabs" 
        :key="tab.value"
        :class="{ active: activeTab === tab.value }"
        @click="switchStatus(tab.value)"
      >
        <text class="tab-text">{{ tab.label }}</text>
      </view>
    </view>
    
    <!-- 订单列表 -->
    <view class="order-list">
      <!-- 订单卡片 -->
      <view 
        class="order-card" 
        v-for="order in filteredOrders" 
        :key="order.id"
      >
        <!-- 订单头部 -->
        <view class="order-header">
          <view class="order-info">
            <text class="order-id">订单号: {{ order.id }}</text>
            <text class="order-time">{{ formatDate(order.createTime) }}</text>
          </view>
          <view class="order-status" :class="order.status === 0 ? 'status-unpaid' : order.status === 1 ? 'status-paid' : order.status === 2 ? 'status-canceled' : ''">
            {{ getStatusText(order.status) }}
          </view>
        </view>
        
        <!-- 路线信息 -->
        <view class="route-info">
          <view class="route-image">
            <image :src="order.routeImage" mode="aspectFill"></image>
          </view>
          <view class="route-details">
            <view class="route-title">{{ order.routeTitle }}</view>
            <view class="route-meta">
              <text class="destination">{{ order.destination }}</text>
              <text class="days">{{ order.days }}天{{ order.nights }}晚</text>
            </view>
            <view class="order-price">
              <text class="price-label">总价:</text>
              <text class="price">¥{{ order.price }}</text>
            </view>
          </view>
        </view>
        
        <!-- 订单底部 -->
        <view class="order-footer">
          <view class="order-actions">
            <!-- 未支付状态 -->
            <view v-if="order.status === 0" class="action-buttons">
              <view class="action-btn cancel-btn" @click="cancelOrder(order.id)">
                取消订单
              </view>
              <view class="action-btn pay-btn" @click="payOrder(order.id)">
                立即支付
              </view>
            </view>
            
            <!-- 已支付状态 -->
            <view v-else-if="order.status === 1" class="action-buttons">
              <view class="action-btn completed-btn">
                已完成
              </view>
            </view>
            
            <!-- 已取消状态 -->
            <view v-else-if="order.status === 2" class="action-buttons">
              <view class="action-btn canceled-btn">
                已取消
              </view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-if="filteredOrders.length === 0" class="empty-state">
        <view class="empty-icon"></view>
        <text class="empty-text">暂无订单</text>
        <text class="empty-subtext">快去下单吧</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'RouteOrder',
  data() {
    return {
      // 订单状态筛选 tabs
      orderTabs: [
        { label: '全部', value: -1 },
        { label: '待支付', value: 0 },
        { label: '已支付', value: 1 },
        { label: '已取消', value: 2 }
      ],
      activeTab: -1, // 当前选中的tab，-1表示全部
      orders: [], // 订单列表
      loading: false, // 加载状态
      userId: uni.getStorageSync('userId') || 0 // 从本地存储获取userId，如果没有则使用0
    };
  },
  
  onLoad() {
    // 页面加载时获取订单列表
    this.loadOrders();
  },
  
  computed: {
    // 根据当前选中的tab筛选订单
    filteredOrders() {
      if (this.activeTab === -1) {
        return this.orders;
      } else {
        return this.orders.filter(order => order.status === this.activeTab);
      }
    }
  },
  
  methods: {
    // 加载订单数据
    loadOrders() {
      this.loading = true;
      
      uni.$http.get('/routeOrder/getOrdersByUserId', {
        userId: this.userId
      }).then((res) => {
        this.loading = false;
        if (res.data && res.data.code === 1) {
          this.orders = res.data.data || [];
        } else {
          uni.$showMsg(res.data?.msg || '获取订单列表失败');
          this.orders = [];
        }
      }).catch((err) => {
        this.loading = false;
        console.error('获取订单失败:', err);
        uni.$showMsg('网络请求失败，请稍后重试');
        this.orders = [];
      });
    },
    
    // 切换订单状态tab
    switchStatus(tabValue) {
      this.activeTab = tabValue;
    },
    
    // 查看订单详情
    viewOrderDetail(orderId) {
      uni.navigateTo({
        url: '/routePages/route-order-detail?id=' + orderId
      });
    },
    
    // 取消订单
    cancelOrder(orderId) {
      uni.showModal({
        title: '取消订单',
        content: '确定要取消该订单吗？',
        confirmText: '确定',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            uni.$http.post('/routeOrder/cancelOrder', {
              id: orderId
            }).then((res) => {
              if (res.data && res.data.code === 1) {
                uni.$showMsg('订单已取消');
                // 重新加载订单列表
                this.loadOrders();
              } else {
                uni.$showMsg(res.data?.msg || '取消订单失败');
              }
            }).catch((err) => {
              console.error('取消订单失败:', err);
              uni.$showMsg('网络请求失败');
            });
          }
        }
      });
    },
    
    // 支付订单
    payOrder(orderId) {
      uni.showModal({
        title: '支付订单',
        content: '确定要支付该订单吗？',
        confirmText: '确定支付',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            // 模拟支付过程
            uni.showLoading({
              title: '支付中...',
              mask: true
            });
            
            setTimeout(() => {
              // 调用后端API完成支付
              uni.$http.post('/routeOrder/payOrder', {
                id: orderId
              }).then((res) => {
                uni.hideLoading();
                if (res.data && res.data.code === 1) {
                  uni.$showMsg('支付成功');
                  // 重新加载订单列表
                  this.loadOrders();
                } else {
                  uni.$showMsg(res.data?.msg || '支付失败');
                }
              }).catch((err) => {
                uni.hideLoading();
                console.error('支付失败:', err);
                uni.$showMsg('网络请求失败');
              });
            }, 1500);
          }
        }
      });
    },
    
    // 获取订单状态文本
    getStatusText(status) {
      const statusMap = {
        0: '未支付',
        1: '已支付',
        2: '已取消'
      };
      return statusMap[status] || '未知状态';
    },
    
    // 获取订单状态样式类
    getStatusClass(status) {
      const classMap = {
        0: 'status-unpaid',
        1: 'status-paid',
        2: 'status-canceled'
      };
      return classMap[status] || '';
    },
    
    // 格式化日期
    formatDate(dateTime) {
      if (!dateTime) return '';
      const date = new Date(dateTime);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    

  }
};
</script>

<style lang="scss" scoped>
.route-order {
  padding-top: 100rpx;
  padding-bottom: 50rpx;
  background-color: #f8f9fa;
  min-height: 100vh;
}

/* 订单状态筛选 tabs */
.order-tabs {
  display: flex;
  background-color: #fff;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 100rpx;
  z-index: 10;
  
  .tab-item {
    flex: 1;
    text-align: center;
    padding: 25rpx 0;
    transition: all 0.3s ease;
    position: relative;
    
    .tab-text {
      font-size: 28rpx;
      color: #606266;
      transition: all 0.3s ease;
    }
    
    &.active {
      .tab-text {
        color: #1989fa;
        font-weight: bold;
      }
      
      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 50%;
        transform: translateX(-50%);
        width: 60rpx;
        height: 6rpx;
        background-color: #1989fa;
        border-radius: 3rpx;
      }
    }
  }
}

/* 订单列表 */
.order-list {
  padding: 0 30rpx;
}

/* 订单卡片 */
.order-card {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 25rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

/* 订单头部 */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #f0f0f0;
  
  .order-info {
    .order-id {
      font-size: 28rpx;
      font-weight: bold;
      color: #303133;
      display: block;
      margin-bottom: 8rpx;
    }
    
    .order-time {
      font-size: 24rpx;
      color: #909399;
    }
  }
  
  .order-status {
    font-size: 28rpx;
    font-weight: bold;
    padding: 8rpx 20rpx;
    border-radius: 20rpx;
    
    &.status-unpaid {
      color: #ff4d4f;
      background-color: #fff1f0;
    }
    
    &.status-paid {
      color: #52c41a;
      background-color: #f6ffed;
    }
    
    &.status-canceled {
      color: #909399;
      background-color: #f5f7fa;
    }
  }
}

/* 路线信息 */
.route-info {
  display: flex;
  margin-bottom: 25rpx;
  
  .route-image {
    width: 200rpx;
    height: 160rpx;
    border-radius: 10rpx;
    overflow: hidden;
    margin-right: 20rpx;
    
    image {
      width: 100%;
      height: 100%;
    }
  }
  
  .route-details {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    
    .route-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #303133;
      margin-bottom: 10rpx;
    }
    
    .route-meta {
      font-size: 24rpx;
      color: #606266;
      margin-bottom: 10rpx;
      display: flex;
      gap: 20rpx;
    }
    
    .order-price {
      display: flex;
      align-items: baseline;
      
      .price-label {
        font-size: 26rpx;
        color: #606266;
        margin-right: 8rpx;
      }
      
      .price {
        font-size: 40rpx;
        font-weight: bold;
        color: #ff4d4f;
      }
    }
  }
}

/* 订单底部 */
.order-footer {
  padding-top: 20rpx;
  border-top: 2rpx solid #f0f0f0;
  
  .order-actions {
    display: flex;
    justify-content: flex-end;
    
    .action-buttons {
      display: flex;
      gap: 16rpx;
      
      .action-btn {
        padding: 16rpx 32rpx;
        border-radius: 50rpx;
        font-size: 26rpx;
        font-weight: bold;
        transition: all 0.3s ease;
        box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
        
        &:active {
          transform: scale(0.95);
          box-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.2);
        }
      }
      
      .cancel-btn {
        color: #606266;
        background-color: #f5f7fa;
      }
      
      .pay-btn {
        color: #fff;
        background: linear-gradient(135deg, #1989fa 0%, #5ac8fa 100%);
      }
      
      .completed-btn {
        color: #52c41a;
        background-color: #f6ffed;
        border: 2rpx solid #b7eb8f;
      }
      
      .canceled-btn {
        color: #909399;
        background-color: #f5f7fa;
        border: 2rpx solid #d9d9d9;
      }
    }
  }
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 150rpx 0;
  
  .empty-icon {
    width: 160rpx;
    height: 160rpx;
    background-color: #f5f7fa;
    border-radius: 50%;
    margin-bottom: 30rpx;
  }
  
  .empty-text {
    font-size: 30rpx;
    color: #606266;
    margin-bottom: 15rpx;
  }
  
  .empty-subtext {
    font-size: 26rpx;
    color: #909399;
  }
}
</style>