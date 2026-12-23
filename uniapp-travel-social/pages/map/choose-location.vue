<template>
	<view class="choose-location-container">
		<!-- 头部导航栏 -->
		<view class="nav-bar">
			<text class="back-btn" @click="handleBack">返回</text>
			<text class="nav-title">选择地址</text>
			<text class="confirm-btn" @click="handleConfirm" :class="{ disabled: !selectedLocation }">确定</text>
		</view>
		
		<!-- 搜索栏 -->
		<view class="search-bar">
			<view class="search-input-wrapper">
				<text class="search-icon">🔍</text>
				<input 
					type="text" 
					class="search-input" 
					v-model="keyword" 
					placeholder="请输入地址" 
					@input="handleInput"
					@confirm="handleSearch"
				/>
				<text class="clear-icon" v-if="keyword" @click="clearKeyword">✕</text>
			</view>
		</view>
		
		<!-- 搜索结果列表 -->
		<view class="search-results" v-if="showResults">
			<view 
				class="result-item" 
				v-for="(item, index) in searchResults" 
				:key="index"
				@click="handleSelect(item)"
				:class="{ active: selectedLocation && selectedLocation.id === index }"
			>
				<text class="result-title">{{ item.name }}</text>
				<text class="result-address">{{ item.address }}</text>
			</view>
			<view class="no-results" v-if="searchResults.length === 0 && keyword">
				未找到相关地址
			</view>
		</view>
		
		<!-- 地图容器 -->
		<view id="map-container" class="map-container" ref="mapContainer"></view>
		
		<!-- 定位按钮 -->
		<view class="location-btn" @click="locateMe">📍</view>
		
		<!-- 选择提示 -->
		<view class="select-tip" v-if="!selectedLocation">点击地图选择位置或在上方搜索</view>
	</view>
</template>

<script>
export default {
	name: 'choose-location',
	data() {
		return {
			// 搜索相关
			keyword: '',
			searchResults: [],
			showResults: false,
			
			// 地图相关
			map: null,
			AMap: null,
			placeSearch: null,
			marker: null,
			
			// 选中的位置
			selectedLocation: null,
			
			// 初始位置
			initialLatitude: null,
			initialLongitude: null,
			initialCity: ''
		};
	},
	onLoad(options) {
		// 获取传入的参数
		this.initialLatitude = parseFloat(options.latitude || 39.908823);
		this.initialLongitude = parseFloat(options.longitude || 116.397470);
		this.initialCity = options.city || '北京';
		
		console.log('初始位置', this.initialLatitude, this.initialLongitude, this.initialCity);
		
		// 初始化地图
		this.initMap();
	},
	methods: {
		// 初始化地图
		initMap() {
			// 引入高德地图 JS API
			const script = document.createElement('script');
			script.type = 'text/javascript';
			script.src = 'https://webapi.amap.com/maps?v=1.4.15&key=5f5b3c5e78530355d6f2b0b6c1b1f8a4';
			script.onerror = () => {
				console.error('高德地图 API 加载失败');
				uni.showToast({
					title: '地图加载失败，请检查网络',
					icon: 'none'
				});
			};
			script.onload = () => {
				this.AMap = window.AMap;
				this.initAMap();
			};
			document.head.appendChild(script);
		},
		
		// 初始化高德地图实例
		initAMap() {
			if (!this.AMap) return;
			
			// 创建地图实例
			this.map = new this.AMap.Map('map-container', {
				zoom: 16,
				center: [this.initialLongitude, this.initialLatitude],
				resizeEnable: true
			});
			
			// 添加地图控件
			this.map.addControl(new this.AMap.ToolBar({
				direction: true
			}));
			
			// 添加定位控件
			this.map.addControl(new this.AMap.Geolocation({
				enableHighAccuracy: true,
				timeout: 10000,
				buttonOffset: new this.AMap.Pixel(10, 20),
				zoomToAccuracy: true
			}));
			
			// 初始化搜索服务
			this.placeSearch = new this.AMap.PlaceSearch({
				pageSize: 10,
				pageIndex: 1,
				city: this.initialCity,
				map: this.map,
				panel: null
			});
			
			// 监听地图点击事件
			this.map.on('click', (e) => {
				this.handleMapClick(e);
			});
			
			console.log('高德地图初始化完成');
		},
		
		// 输入处理
		handleInput() {
			if (this.keyword) {
				this.showResults = true;
				// 防抖处理，300ms 后执行搜索
				clearTimeout(this.searchTimer);
				this.searchTimer = setTimeout(() => {
					this.handleSearch();
				}, 300);
			} else {
				this.searchResults = [];
				this.showResults = false;
			}
		},
		
		// 搜索地址
		handleSearch() {
			if (!this.keyword || !this.placeSearch) return;
			
			this.placeSearch.search(this.keyword, (status, result) => {
				if (status === 'complete' && result.poiList) {
					this.searchResults = result.poiList.pois.map((item, index) => ({
						id: index,
						name: item.name,
						address: item.address,
						latitude: item.location.lat,
						longitude: item.location.lng
					}));
				} else {
					this.searchResults = [];
				}
			});
		},
		
		// 清除关键词
		clearKeyword() {
			this.keyword = '';
			this.searchResults = [];
			this.showResults = false;
		},
		
		// 地图点击事件
		handleMapClick(e) {
			const { lng, lat } = e.lnglat;
			
			// 逆地理编码，获取点击位置的地址信息
			this.AMap.plugin('AMap.Geocoder', () => {
				const geocoder = new this.AMap.Geocoder({
					radius: 100,
					extensions: 'all'
				});
				
				geocoder.getAddress([lng, lat], (status, result) => {
					if (status === 'complete' && result.regeocode) {
						const address = result.regeocode.formattedAddress;
						const location = {
							id: Date.now(),
							name: result.regeocode.addressComponent.building || address,
							address: address,
							latitude: lat,
							longitude: lng
						};
						this.selectedLocation = location;
						this.updateMarker(lat, lng);
						this.showResults = false;
					}
				});
			});
		},
		
		// 选择搜索结果
		handleSelect(item) {
			this.selectedLocation = item;
			this.updateMarker(item.latitude, item.longitude);
			this.showResults = false;
		},
		
		// 更新地图标记
		updateMarker(latitude, longitude) {
			if (!this.map) return;
			
			// 移除旧标记
			if (this.marker) {
				this.marker.setMap(null);
			}
			
			// 添加新标记
			this.marker = new this.AMap.Marker({
				position: [longitude, latitude],
				map: this.map,
				icon: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png',
				offset: new this.AMap.Pixel(-15, -30)
			});
			
			// 移动地图到新位置
			this.map.setCenter([longitude, latitude]);
		},
		
		// 定位到当前位置
		locateMe() {
			if (!this.AMap) return;
			
			uni.getLocation({
				type: 'gcj02',
				success: (res) => {
					this.map.setCenter([res.longitude, res.latitude]);
					this.map.setZoom(16);
					this.updateMarker(res.latitude, res.longitude);
					
					// 逆地理编码，获取当前位置的地址信息
					this.AMap.plugin('AMap.Geocoder', () => {
						const geocoder = new this.AMap.Geocoder({
							radius: 100,
							extensions: 'all'
						});
						
						geocoder.getAddress([res.longitude, res.latitude], (status, result) => {
							if (status === 'complete' && result.regeocode) {
								const address = result.regeocode.formattedAddress;
								this.selectedLocation = {
									id: Date.now(),
									name: result.regeocode.addressComponent.building || address,
									address: address,
									latitude: res.latitude,
									longitude: res.longitude
								};
							}
						});
					});
				},
				fail: (err) => {
					console.log('定位失败', err);
					uni.showToast({
						title: '定位失败，请检查权限',
						icon: 'none'
					});
				}
			});
		},
		
		// 返回上一页
		handleBack() {
			uni.navigateBack();
		},
		
		// 确认选择
		handleConfirm() {
			if (!this.selectedLocation) return;
			
			// 获取当前页面栈
			const pages = getCurrentPages();
			// 获取上一页
			const prevPage = pages[pages.length - 2];
			
			if (prevPage) {
				// 向上一页发送事件，传递选择的位置信息
				prevPage.$emit('selectLocation', this.selectedLocation);
			}
			
			// 返回上一页
			uni.navigateBack();
		}
	}
};
</script>

<style scoped>
.choose-location-container {
	position: relative;
	width: 100%;
	height: 100vh;
	background-color: #f5f5f5;
}

/* 导航栏 */
.nav-bar {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20rpx 40rpx;
	background-color: #ffffff;
	border-bottom: 1rpx solid #eeeeee;
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	z-index: 100;
}

.back-btn, .confirm-btn {
	font-size: 28rpx;
	color: #1989fa;
}

.confirm-btn.disabled {
	color: #c0c4cc;
}

.nav-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333333;
}

/* 搜索栏 */
.search-bar {
	padding: 20rpx 40rpx;
	background-color: #ffffff;
	border-bottom: 1rpx solid #eeeeee;
	position: fixed;
	top: 90rpx;
	left: 0;
	right: 0;
	z-index: 99;
}

.search-input-wrapper {
	display: flex;
	align-items: center;
	background-color: #f0f0f0;
	border-radius: 40rpx;
	padding: 0 20rpx;
	height: 70rpx;
}

.search-icon {
	font-size: 28rpx;
	color: #999999;
	margin-right: 10rpx;
}

.search-input {
	flex: 1;
	font-size: 28rpx;
	color: #333333;
	background-color: transparent;
	border: none;
	outline: none;
	height: 100%;
}

.clear-icon {
	font-size: 24rpx;
	color: #999999;
	margin-left: 10rpx;
}

/* 搜索结果 */
.search-results {
	position: fixed;
	top: 180rpx;
	left: 40rpx;
	right: 40rpx;
	max-height: 400rpx;
	background-color: #ffffff;
	border-radius: 20rpx;
	overflow-y: auto;
	z-index: 98;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.result-item {
	padding: 25rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.result-item:last-child {
	border-bottom: none;
}

.result-item.active {
	background-color: #e8f4fd;
}

.result-title {
	display: block;
	font-size: 28rpx;
	color: #333333;
	margin-bottom: 10rpx;
}

.result-address {
	display: block;
	font-size: 24rpx;
	color: #999999;
}

.no-results {
	padding: 40rpx;
	text-align: center;
	font-size: 28rpx;
	color: #999999;
}

/* 地图容器 */
.map-container {
	position: absolute;
	top: 180rpx;
	left: 0;
	right: 0;
	bottom: 0;
}

/* 定位按钮 */
.location-btn {
	position: absolute;
	bottom: 40rpx;
	right: 40rpx;
	width: 80rpx;
	height: 80rpx;
	background-color: #ffffff;
	border-radius: 50%;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.2);
	display: flex;
	justify-content: center;
	align-items: center;
	font-size: 40rpx;
	z-index: 97;
}

/* 选择提示 */
.select-tip {
	position: absolute;
	bottom: 140rpx;
	left: 50%;
	transform: translateX(-50%);
	padding: 20rpx 40rpx;
	background-color: rgba(0, 0, 0, 0.6);
	color: #ffffff;
	font-size: 24rpx;
	border-radius: 30rpx;
	z-index: 96;
}
</style>