<template>
  <view class="taxi-home">
    <!-- 地图组件 -->
    <view class="map-container">
      <map 
        id="map" 
        :longitude="longitude" 
        :latitude="latitude" 
        :scale="14" 
        :markers="markers" 
        :polyline="polyline" 
        @regionchange="regionChange" 
        @markertap="markerTap" 
        class="map"
      ></map>
      
      <!-- 返回按钮 -->
      <view class="back-btn" @tap="goBack">
        <text class="back-text">返回</text>
      </view>
      
      <!-- 定位按钮 -->
      <view class="location-btn" @tap="getLocation">
        <text class="location-text">定位</text>
      </view>
    </view>
    
    <!-- 未登录状态 -->
    <view v-if="!token" class="login-wrap">
      <user-login></user-login>
    </view>
    
    <!-- 已登录状态 -->
    <view v-else>
      <!-- 打车信息面板 -->
      <view class="taxi-panel">
        <view v-if="preferredDriver" class="preferred-driver-card">
          <view class="preferred-driver-card__header">
            <text class="preferred-driver-card__tag">AI 推荐司机</text>
            <text class="preferred-driver-card__hint">已为你智能匹配</text>
          </view>
          <view class="preferred-driver-card__body">
            <view class="preferred-driver-card__avatar">
              <text>{{ preferredDriver.name ? preferredDriver.name.charAt(0) : '司' }}</text>
            </view>
            <view class="preferred-driver-card__info">
              <text class="preferred-driver-card__name">{{ preferredDriver.name || '推荐司机' }}</text>
              <text class="preferred-driver-card__meta">{{ preferredDriver.vehicleModel || '舒适型轿车' }} · 评分 {{ preferredDriver.rating || '5.0' }}</text>
            </view>
          </view>
        </view>
        <!-- 起点终点选择 -->
        <view class="address-section">
          <view class="address-item" @tap="chooseStart">
            <view class="address-icon start-icon"></view>
            <view class="address-info">
              <text class="address-label">起点</text>
              <text class="address-text">{{ startAddress || '请选择起点' }}</text>
            </view>
            <image src="/static/img/arrow-right.png" mode="aspectFit" class="arrow-icon"></image>
          </view>
          
          <view class="address-arrow">
            <image src="/static/img/arrow-down.png" mode="aspectFit" class="arrow-down-icon"></image>
            <view class="switch-btn" @tap="switchStartEnd">
              <image src="/static/img/switch.png" mode="aspectFit" class="switch-icon"></image>
            </view>
          </view>
          
          <view class="address-item" @tap="chooseEnd">
            <view class="address-icon end-icon"></view>
            <view class="address-info">
              <text class="address-label">终点</text>
              <text class="address-text">{{ endAddress || '请选择终点' }}</text>
            </view>
            <image src="/static/img/arrow-right.png" mode="aspectFit" class="arrow-icon"></image>
          </view>
        </view>
        
        <!-- 预估信息 -->
        <view class="estimate-info" v-if="distance > 0">
          <view class="estimate-item">
            <text class="estimate-label">预估距离</text>
            <text class="estimate-value">{{ distance }} km</text>
          </view>
          <view class="estimate-item">
            <text class="estimate-label">预估价格</text>
            <text class="estimate-value price">{{ price }} 元</text>
          </view>
        </view>
        
        <!-- 叫车按钮 -->
        <view class="call-btn" @tap="callTaxi" :disabled="!startAddress || !endAddress">
          <text class="call-btn-text">立即叫车</text>
        </view>
      </view>
      
      <!-- 历史订单入口 -->
      <view class="history-entry" @tap="goToHistory">
        <text class="history-text">历史订单</text>
        <image src="/static/img/arrow-right.png" mode="aspectFit" class="history-arrow"></image>
      </view>
    </view>

  </view>
</template>

<script>
export default {
  data() {
    return {
      token: '',
      preferredDriverId: '',
      preferredDriver: null,
      longitude: 113.324520,
      latitude: 23.099994,
      markers: [],
      polyline: [],
      startAddress: '',
      endAddress: '',
      startLocation: null,
      endLocation: null,
      distance: 0,
      price: 0,
      loading: false
    };
  },

  onLoad(options) {
    this.token = uni.getStorageSync('token');
    this.preferredDriverId = options && options.driverId ? options.driverId : '';
    if (this.token) {
      if (this.preferredDriverId) {
        this.fetchPreferredDriver();
      }
      this.getLocation();
    }
  },
  
  onShow() {
    this.token = uni.getStorageSync('token');
  },

  methods: {
    async fetchPreferredDriver() {
      if (!this.preferredDriverId) return;
      try {
        const { data } = await uni.$http.get(`/designated-driver/${this.preferredDriverId}`);
        if (data && (data.code === 200 || data.code === 1) && data.data) {
          this.preferredDriver = data.data;
        }
      } catch (e) {
        console.log('fetch preferred driver fail', e);
      }
    },

    // 获取当前位置
    getLocation() {
      uni.getLocation({
        type: 'gcj02',
        success: (res) => {
          this.longitude = res.longitude;
          this.latitude = res.latitude;
          
          // 更新地图标记
        this.markers = [{
          id: 1,
          longitude: res.longitude,
          latitude: res.latitude,
          iconPath: '/static/img/car.png',
          width: 40,
          height: 40,
          rotate: 0,
          animation: {
            rotate: 360,
            duration: 2000,
            repeat: Number.MAX_SAFE_INTEGER
          },
          zIndex: 10
        }];
          
          // 逆地理编码获取地址
          this.reverseGeocode(res.longitude, res.latitude);
        },
        fail: (err) => {
          uni.showToast({
            title: '获取位置失败',
            icon: 'none'
          });
        }
      });
    },
    
    // 逆地理编码
    reverseGeocode(longitude, latitude) {
      // 当前暂未接入地图逆地理接口，先使用默认地址
      this.startAddress = '当前位置';
      this.startLocation = { longitude, latitude };
    },
    
    // 选择起点
    chooseStart() {
      let _this = this
      uni.chooseLocation({
        success: function(res) {
          if (res.name != '') {
            _this.startAddress = res.name
            _this.startLocation = {
              longitude: res.longitude,
              latitude: res.latitude
            };
            _this.updateMap();
          }
        }
      });
    },
    
    // 选择终点
    chooseEnd() {
      let _this = this
      uni.chooseLocation({
        success: function(res) {
          if (res.name != '') {
            _this.endAddress = res.name
            _this.endLocation = {
              longitude: res.longitude,
              latitude: res.latitude
            };
            _this.updateMap();
          }
        }
      });
    },
    
    // 更新地图显示
    updateMap() {
      // 如果同时选择了起点和终点，就绘制路线并更新地图
      if (this.startLocation && this.endLocation) {
        const polylinePoints = this.calculateRoutePoints();
        
        // 设置路线
        this.polyline = [{
          points: polylinePoints,
          color: '#007aff',
          width: 4,
          dottedLine: false
        }];
        
        // 更新地图中心点
        const centerLon = (this.startLocation.longitude + this.endLocation.longitude) / 2;
        const centerLat = (this.startLocation.latitude + this.endLocation.latitude) / 2;
        this.longitude = centerLon;
        this.latitude = centerLat;
        
        // 更新标记
        this.markers = [
          {
            id: 1,
            longitude: this.startLocation.longitude,
            latitude: this.startLocation.latitude,
            iconPath: '/static/img/start.png',
            width: 40,
            height: 40,
            anchor: { x: 0.5, y: 0.5 },
            zIndex: 20
          },
          {
            id: 2,
            longitude: this.endLocation.longitude,
            latitude: this.endLocation.latitude,
            iconPath: '/static/img/end.png',
            width: 40,
            height: 40,
            anchor: { x: 0.5, y: 0.5 },
            zIndex: 20
          }
        ];
        
        // 计算距离和价格
        this.calculateDistance();
        this.calculatePrice();
      } else {
        // 清空路线
        this.polyline = [];
        this.distance = 0;
        this.price = 0;
      }
    },
    
    // 计算路线点（模拟）
    calculateRoutePoints() {
      if (!this.startLocation || !this.endLocation) {
        return [];
      }
      
      const startLon = this.startLocation.longitude;
      const startLat = this.startLocation.latitude;
      const endLon = this.endLocation.longitude;
      const endLat = this.endLocation.latitude;
      
      // 生成模拟路线点
      const points = [];
      const steps = 20;
      for (let i = 0; i <= steps; i++) {
        const ratio = i / steps;
        // 添加一些随机偏移，使路线更自然
        const offset = Math.sin(ratio * Math.PI) * 0.001;
        const lon = startLon + (endLon - startLon) * ratio + offset;
        const lat = startLat + (endLat - startLat) * ratio + offset;
        points.push({ longitude: lon, latitude: lat });
      }
      
      return points;
    },
    
    // 计算两点之间的距离（Haversine）
    calculateDistance() {
      if (!this.startLocation || !this.endLocation) {
        this.distance = 0;
        return;
      }
      
      const startLon = this.startLocation.longitude * Math.PI / 180;
      const startLat = this.startLocation.latitude * Math.PI / 180;
      const endLon = this.endLocation.longitude * Math.PI / 180;
      const endLat = this.endLocation.latitude * Math.PI / 180;
      
      const R = 6371; // 地球半径（km）
      const dLon = endLon - startLon;
      const dLat = endLat - startLat;
      
      const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(startLat) * Math.cos(endLat) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2);
      const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
      const distance = R * c;
      
      // 保留一位小数
      this.distance = parseFloat(distance.toFixed(1));
    },
    
    // 计算预估价格
    calculatePrice() {
      // 起步价 10 元，3 公里内；超出后每公里 2.5 元
      if (this.distance <= 3) {
        this.price = 10;
      } else {
        this.price = parseFloat((10 + (this.distance - 3) * 2.5).toFixed(1));
      }
    },
    
    // 交换起点和终点
    switchStartEnd() {
      if (this.startAddress && this.endAddress) {
        // 交换地址
        const tempAddress = this.startAddress;
        this.startAddress = this.endAddress;
        this.endAddress = tempAddress;
        
        // 交换位置
        const tempLocation = this.startLocation;
        this.startLocation = this.endLocation;
        this.endLocation = tempLocation;
        
        // 更新地图
        this.updateMap();
      }
    },
    

    
    // 地图区域变化事件
    regionChange(e) {
      // console.log('regionChange', e);
    },
    
    // 标记点击事件
    markerTap(e) {
      // console.log('markerTap', e);
    },
    
    // 叫车
    async callTaxi() {
      if (!this.startAddress || !this.endAddress) {
        uni.showToast({
          title: '请选择起点和终点',
          icon: 'none'
        });
        return;
      }
      
      this.loading = true;
      
      const orderDTO = {
        startAddress: this.startAddress,
        startLon: this.startLocation.longitude,
        startLat: this.startLocation.latitude,
        endAddress: this.endAddress,
        endLon: this.endLocation.longitude,
        endLat: this.endLocation.latitude,
        distanceKm: this.distance,
        price: this.price
      };
      
      try {
        console.log('开始调用API创建订单:', orderDTO);
        const { data } = await uni.$http.post('/api/taxi/order/create', orderDTO);
        console.log('API响应:', data);
        
        if (data.code === 200 || data.code === 1) {
          const order = data.data;
          uni.showToast({
            title: '叫车成功',
            icon: 'success'
          });
          
          // 跳转到订单详情页
          uni.navigateTo({
            url: '/taxiPages/taxi-order?id=' + order.id
          });
        } else {
          console.log('API返回错误:', data.msg);
          uni.$showMsg(data.msg || '叫车失败');
        }
      } catch (error) {
        console.error('叫车失败：', error);
        uni.$showMsg('叫车失败');
      } finally {
        this.loading = false;
      }
    },
    
    // 跳转到历史订单
    goToHistory() {
      uni.navigateTo({
        url: '/taxiPages/taxi-history'
      });
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    }
  }
};
</script>

<style scoped>
.taxi-home {
  width: 100%;
  height: 100vh;
  position: relative;
}

.map-container {
  width: 100%;
  height: 100vh;
  position: absolute;
  top: 0;
  left: 0;
}

.map {
  width: 100%;
  height: 100%;
}

.location-btn {
  position: absolute;
  right: 20rpx;
  top: 20rpx;
  width: 80rpx;
  height: 80rpx;
  background-color: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 6rpx 24rpx rgba(0, 0, 0, 0.18);
  z-index: 10;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10rpx);
}

.location-btn:active {
  background-color: rgba(255, 255, 255, 0.75);
  transform: scale(0.92) translateX(5rpx);
  box-shadow: 0 3rpx 12rpx rgba(0, 0, 0, 0.12);
}

.location-text {
  font-size: 28rpx;
  color: rgba(51, 51, 51, 0.95);
  font-weight: bold;
  white-space: nowrap;
}

/* 返回按钮 */
.back-btn {
  position: absolute;
  left: 20rpx;
  top: 20rpx;
  width: 80rpx;
  height: 80rpx;
  background-color: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 6rpx 24rpx rgba(0, 0, 0, 0.18);
  z-index: 10;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10rpx);
}

.back-btn:active {
  background-color: rgba(255, 255, 255, 0.75);
  transform: scale(0.92) translateX(-5rpx);
  box-shadow: 0 3rpx 12rpx rgba(0, 0, 0, 0.12);
}

.back-text {
  font-size: 28rpx;
  color: rgba(51, 51, 51, 0.95);
  font-weight: bold;
  white-space: nowrap;
}

.taxi-panel {
  position: absolute;
  bottom: 200rpx;
  left: 0;
  right: 0;
  margin: 0 30rpx;
  background-color: #fff;
  border-radius: 28rpx;
  padding: 30rpx;
  box-shadow: 0 18rpx 48rpx rgba(15, 23, 42, 0.18);
  z-index: 20;
}

.preferred-driver-card {
  margin-bottom: 24rpx;
  padding: 22rpx 24rpx;
  border-radius: 22rpx;
  background: linear-gradient(135deg, #eff6ff, #f8fbff);
  border: 1rpx solid rgba(59, 130, 246, 0.12);
}

.preferred-driver-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.preferred-driver-card__tag {
  padding: 6rpx 16rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 600;
  color: #2563eb;
  background: rgba(37, 99, 235, 0.08);
}

.preferred-driver-card__hint {
  font-size: 22rpx;
  color: #64748b;
}

.preferred-driver-card__body {
  display: flex;
  align-items: center;
  gap: 18rpx;
}

.preferred-driver-card__avatar {
  width: 78rpx;
  height: 78rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #38bdf8);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 30rpx;
  font-weight: 700;
  flex-shrink: 0;
}

.preferred-driver-card__info {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  min-width: 0;
}

.preferred-driver-card__name {
  font-size: 30rpx;
  color: #0f172a;
  font-weight: 700;
}

.preferred-driver-card__meta {
  font-size: 24rpx;
  color: #64748b;
}

.address-section {
  margin-bottom: 30rpx;
}

.address-item {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
}

.address-icon {
  width: 24rpx;
  height: 24rpx;
  border-radius: 50%;
  margin-right: 20rpx;
  position: relative;
}

.start-icon {
  background-color: #00b42a;
}

.end-icon {
  background-color: #f53f3f;
}

.address-info {
  flex: 1;
}

.address-label {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-bottom: 5rpx;
}

.address-text {
  font-size: 32rpx;
  color: #333;
}

.arrow-icon {
  width: 20rpx;
  height: 20rpx;
  margin-left: 20rpx;
}

.address-arrow {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 10rpx 0;
  position: relative;
}

.arrow-down-icon {
  width: 24rpx;
  height: 24rpx;
  transform: rotate(90deg);
}

.switch-btn {
  position: absolute;
  right: 20rpx;
  top: 50%;
  transform: translateY(-50%);
  width: 50rpx;
  height: 50rpx;
  background-color: #f5f5f5;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.3s ease;
}

.switch-btn:active {
  background-color: #e0e0e0;
  transform: translateY(-50%) scale(0.9);
}

.switch-icon {
  width: 30rpx;
  height: 30rpx;
}

.estimate-info {
  display: flex;
  justify-content: space-between;
  padding: 20rpx 0;
  border-top: 1rpx solid #f0f0f0;
  margin-bottom: 20rpx;
}

.estimate-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.estimate-label {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 5rpx;
}

.estimate-value {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.estimate-value.price {
  color: #f53f3f;
}

.call-btn {
  width: 100%;
  height: 90rpx;
  background-color: #ff6b35;
  border-radius: 45rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 20rpx;
}

.call-btn-text {
  font-size: 36rpx;
  color: #fff;
  font-weight: bold;
}

.call-btn:disabled {
  background-color: #ccc;
}

.history-entry {
  position: absolute;
  bottom: 80rpx;
  left: 0;
  right: 0;
  margin: 0 30rpx;
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 20rpx rgba(0, 0, 0, 0.15);
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 20;
}

.history-text {
  font-size: 32rpx;
  color: #333;
}

.history-arrow {
  width: 20rpx;
  height: 20rpx;
}

.login-wrap {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 30;
}


</style>


