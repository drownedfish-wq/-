<template>
  <view class="hotel-list-container">
    <!-- 顶部导航 -->
    <tn-nav-bar fixed :isBack="true" title="酒店列表" :bottomShadow="true"></tn-nav-bar>
    
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-box tn-flex tn-flex-row-center">
        <view class="search-icon tn-icon-search tn-color-gray"></view>
        <input type="text" placeholder="搜索酒店名称或地址" v-model="searchKeyword" class="search-input"/>
        <button class="search-btn" @click="searchHotel">搜索</button>
      </view>
    </view>
    <view v-if="aiRecommendKeyword" class="ai-recommend-banner">
      <text class="ai-recommend-banner__label">AI&#25512;&#33616;</text>
      <text class="ai-recommend-banner__text">{{ `为你推荐 ${aiRecommendKeyword} 相关酒店` }}</text>
    </view>
    
    
    <!-- 筛选栏 -->
    <view class="filter-bar tn-flex tn-flex-row-between">
      <view class="filter-item" @click="toggleFilter('star')">
        <text>星级筛选</text>
        <view class="arrow-icon">▼</view>
      </view>
      <view class="filter-item" @click="toggleFilter('price')">
        <text>价格排序</text>
        <view class="arrow-icon">▼</view>
      </view>
      <view class="filter-item" @click="toggleFilter('distance')">
        <text>距离排序</text>
        <view class="arrow-icon">▼</view>
      </view>
    </view>
    
    <!-- 酒店列表 -->
    <view class="hotel-list" v-if="!loading || hotels.length > 0">
      <view class="hotel-item" v-for="(hotel, index) in filteredHotels" :key="index" @click="viewHotelDetail(hotel.id)">
        <view class="hotel-image">
          <image :src="hotel.imageUrl" mode="aspectFill"></image>
        </view>
        <view class="hotel-info">
          <view class="hotel-name">{{ hotel.name }}</view>
          <view class="hotel-rating">
            <text class="star">星级：{{ hotel.star }}星级</text>
          </view>
          <view class="hotel-location">
            <text class="location-icon">📍</text>
            <text class="address">{{ hotel.address }}</text>
          </view>
          <view class="hotel-phone">
            <text class="phone-icon">📞</text>
            <text class="phone">{{ hotel.phone }}</text>
          </view>
          <view class="hotel-price">
            <text class="price">¥{{ hotel.price }}起</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 加载中状态 -->
    <view class="loading-state" v-if="loading && hotels.length === 0">
      <text class="loading-text">加载中...</text>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-if="!loading && hotels.length === 0">
      <view class="empty-icon"></view>
      <text class="empty-text">暂无符合条件的酒店</text>
      <text class="empty-subtext">请尝试调整搜索关键词或筛选条件</text>
    </view>
    
    <!-- 加载更多 -->
    <view class="load-more" v-if="hasMore && !loading">
      <text @click="loadMore">下拉加载更多</text>
    </view>
  </view>
</template>

<script>
export default {
  name: 'HotelList',
  data() {
    return {
      searchKeyword: '',
      aiRecommendKeyword: '',
      activeFilter: '',
      hotels: [],
      filteredHotels: [],
      hasMore: true, // 是否还有更多数据
      loading: false, // 加载状态
      page: 1, // 当前页码
      pageSize: 10 // 每页条数
    };
  },
  onLoad(options) {
    if (options && options.keyword) {
      this.searchKeyword = decodeURIComponent(options.keyword);
      this.aiRecommendKeyword = this.searchKeyword;
    }
    this.loadHotelData(this.searchKeyword, this.getSortByFromActiveFilter());
  },
  methods: {
    // 加载酒店数据
    loadHotelData(keyword = '', sortBy = '', isLoadMore = false) {
      // 如果是加载更多，不重置 loading 状态，避免重复请求
      if (!isLoadMore) {
        this.loading = true;
        this.page = 1; // 重置页码
      } else if (this.loading) {
        return; // 正在加载中，防止重复请求
      }
      
      // 打印请求参数
      console.log('请求参数:', {
        url: '/hotel/list',
        keyword: keyword,
        sortBy: sortBy,
        page: this.page,
        pageSize: this.pageSize
      });
      
      // 使用项目统一的uni.$http调用后端API获取酒店数据
      uni.$http.get('/hotel/list', {
        keyword: keyword,
        sortBy: sortBy,
        page: this.page,
        pageSize: this.pageSize
      }).then((res) => {
        // 打印完整响应数据
        console.log('API响应:', res);
        
        // 检查响应数据格式
        if (res.data && res.data.code === 1) {
          // 打印解析后的数据
          console.log('解析后的数据:', res.data.data);
          
          // 处理数据（如果后端返回格式需要转换）
          const hotelData = Array.isArray(res.data.data) ? res.data.data : (res.data.data.list || []);
          const total = res.data.data.total || hotelData.length;
          
          // 转换为前端需要的格式
          const formattedHotels = hotelData.map(item => {
            return {
              id: item.id || item.hotelId,
              name: item.name || item.hotelName || '未知酒店',
              star: item.star || item.hotelStar || 3,
              address: item.address || item.hotelAddress || '暂无地址信息',
              phone: item.phone || item.hotelPhone || '暂无联系电话',
              price: item.price || item.minPrice || 0,
              imageUrl: item.imageUrl || item.hotelImage || '/static/images/hotel-default.png',
              distance: item.distance || 0, // 距离（如果有）
              score: item.score || 4.5 // 评分（如果有）
            };
          });
          
          // 如果是加载更多，追加数据；否则替换数据
          if (isLoadMore) {
            this.hotels = [...this.hotels, ...formattedHotels];
          } else {
            this.hotels = formattedHotels;
          }
          
          this.filteredHotels = this.hotels;
          
          // 判断是否还有更多数据
          this.hasMore = this.hotels.length < total;
          
          // 页码递增
          this.page++;
        } else {
          console.error('获取酒店列表失败:', res.data ? res.data.msg : '未知错误');
          uni.$showMsg(res.data ? res.data.msg : '获取酒店列表失败');
          
          // 如果是首次加载失败，显示空状态
          if (!isLoadMore) {
            this.hotels = [];
            this.filteredHotels = [];
          }
        }
        
        this.loading = false;
      }).catch((err) => {
        console.error('请求失败:', err);
        uni.$showMsg('网络请求失败，请稍后重试');
        this.loading = false;
        
        // 如果是首次加载失败，显示空状态
        if (!isLoadMore) {
          this.hotels = [];
          this.filteredHotels = [];
        }
      });
    },
    
    // 搜索酒店
    searchHotel() {
      this.aiRecommendKeyword = this.searchKeyword.trim();
      this.loadHotelData(this.searchKeyword, this.getSortByFromActiveFilter());
    },
    
    // 切换筛选器
    toggleFilter(filterType) {
      this.activeFilter = this.activeFilter === filterType ? '' : filterType;
      const sortBy = this.getSortByFromActiveFilter();
      this.loadHotelData(this.searchKeyword, sortBy);
    },
    
    // 根据当前激活的筛选器获取排序字段
    getSortByFromActiveFilter() {
      let sortBy = '';
      switch (this.activeFilter) {
        case 'star':
          sortBy = 'star_desc';
          break;
        case 'price':
          sortBy = 'price_asc';
          break;
        case 'distance':
          sortBy = 'distance_asc'; // 实际应用中应该用真实的距离排序
          break;
      }
      return sortBy;
    },
    
    // 查看酒店详情
    viewHotelDetail(hotelId) {
      uni.navigateTo({
        url: '/hotelPages/hotel-detail?id=' + hotelId
      });
    },
    
    // 加载更多
    loadMore() {
      if (this.hasMore && !this.loading) {
        const sortBy = this.getSortByFromActiveFilter();
        this.loadHotelData(this.searchKeyword, sortBy, true);
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.hotel-list-container {
  padding-top: 80rpx; // 为固定导航栏留出空间
  background-color: #f5f5f5;
  min-height: 100vh;
}

.ai-recommend-banner {
  margin: 20rpx;
  padding: 18rpx 22rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: linear-gradient(135deg, rgba(59,130,246,0.12), rgba(14,165,233,0.08));
  border: 1rpx solid rgba(59,130,246,0.12);

  &__label {
    padding: 6rpx 14rpx;
    border-radius: 999rpx;
    background: #2563eb;
    color: #fff;
    font-size: 22rpx;
    font-weight: 600;
  }

  &__text {
    flex: 1;
    color: #1f2937;
    font-size: 24rpx;
    line-height: 1.5;
  }
}

.search-bar {
  padding: 20rpx;
  background-color: #fff;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.search-box {
  background-color: #f0f0f0;
  border-radius: 30rpx;
  padding: 0 20rpx;
  height: 70rpx;
}

.search-icon {
  margin-right: 10rpx;
  font-size: 30rpx;
}

.search-input {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: #333;
}

.search-btn {
  background-color: #007aff;
  color: #fff;
  border: none;
  border-radius: 20rpx;
  padding: 0 30rpx;
  margin-left: 20rpx;
  font-size: 28rpx;
}

.filter-bar {
  background-color: #fff;
  padding: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
  margin-top: 10rpx;
}

.filter-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  font-size: 28rpx;
  color: #333;
}

.arrow-icon {
  font-size: 20rpx;
  color: #999;
  margin-top: 4rpx;
}

.hotel-list {
  padding: 20rpx;
}

.hotel-item {
  background-color: #fff;
  border-radius: 10rpx;
  overflow: hidden;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
  display: flex;
  transition: transform 0.2s;
}

.hotel-item:active {
  transform: scale(0.98);
}

.hotel-image {
  width: 240rpx;
  height: 200rpx;
  overflow: hidden;
}

.hotel-image image {
  width: 100%;
  height: 100%;
}

.hotel-info {
  flex: 1;
  padding: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.hotel-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 8rpx;
}

.hotel-rating {
  font-size: 26rpx;
  color: #ff9500;
  margin-bottom: 8rpx;
}

.hotel-location,
.hotel-phone {
  font-size: 24rpx;
  color: #666;
  margin-bottom: 8rpx;
  display: flex;
  align-items: center;
}

.location-icon,
.phone-icon {
  margin-right: 8rpx;
  font-size: 24rpx;
}

.hotel-price {
  font-size: 30rpx;
  color: #ff3b30;
  font-weight: bold;
}

// 加载中状态
.loading-state {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
  font-size: 28rpx;
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
  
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

.load-more {
  text-align: center;
  padding: 20rpx;
  color: #999;
  font-size: 28rpx;
  cursor: pointer;
  
  &:active {
    color: #007aff;
  }
}
</style>

