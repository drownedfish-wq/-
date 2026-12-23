<template>
	<view class="ticket-search">
		<!-- 顶部导航 -->
		<tn-nav-bar fixed :isBack="true" title="车票查询"></tn-nav-bar>
		
		<!-- 背景装饰 -->
		<view class="bg-decoration"></view>
		
		<!-- 搜索表单卡片 -->
		<view class="search-form-container tn-margin">
			<view class="search-form tn-radius tn-shadow">
				<view class="station-selector">
					<view class="station-item" @click="showCitySelector('from')" :class="{ active: fromStation }">
						<text class="station-label">出发地</text>
						<text class="station-name">{{fromStation || '请选择'}}</text>
						<view class="tn-icon-location tn-color-blue"></view>
					</view>
					<view class="station-switch" @click="switchStations" :class="{ active: fromStation && toStation }">
						<view class="switch-icon">
							<view class="switch-arrow switch-arrow-up"></view>
							<view class="switch-arrow switch-arrow-down"></view>
						</view>
					</view>
					<view class="station-item" @click="showCitySelector('to')" :class="{ active: toStation }">
						<text class="station-label">目的地</text>
						<text class="station-name">{{toStation || '请选择'}}</text>
						<view class="tn-icon-location tn-color-blue"></view>
					</view>
				</view>
				
				<!-- 日期选择 -->
				<view class="date-selector" @click="showDatePicker = true">
					<text class="date-label">出发日期</text>
					<text class="date-value">{{travelDate || '请选择'}}</text>
					<view class="tn-icon-calendar tn-color-blue"></view>
				</view>
				
				<!-- 查询按钮 -->
				<view class="search-button" @click="searchTickets">
					<text class="search-text">查询车票</text>
				</view>
			</view>
		</view>
		
		
		<!-- 日期选择器弹窗 -->
		<tn-picker :value="showDatePicker" mode="time" title="选择出发日期" :params="{year:true, month:true, day:true, hour:false, minute:false}" :defaultTime="travelDate" @confirm="onDateConfirm" @close="showDatePicker = false"></tn-picker>
		
		<!-- 城市选择器弹窗 -->
		<view class="city-picker-container" v-if="showCityPicker">
			<!-- 遮罩层 -->
			<view class="city-picker-mask" @click="showCityPicker = false"></view>
			
			<!-- 选择器内容 -->
			<view class="city-picker-content">
				<!-- 头部 -->
				<view class="city-picker-header">
					<text class="city-picker-title">{{cityPickerType === 'from' ? '选择出发地' : '选择目的地'}}</text>
					<text class="city-picker-close" @click="showCityPicker = false">✕</text>
				</view>
				<!-- 城市列表 -->
				<scroll-view class="city-picker-scroll" scroll-y="true">
					<view class="city-group" v-if="!searchCityText">
						<view v-for="(cities, province) in cityGroups" :key="province" class="city-province-group">
							<text class="city-province-title">{{province}}</text>
							<view class="city-list">
								<view 
									class="city-item" 
									v-for="city in cities" 
									:key="city.city"
									@click="selectCity(city)"
									:class="{ active: (cityPickerType === 'from' && fromStation === city.city) || (cityPickerType === 'to' && toStation === city.city) }"
								>
									{{city.city}}
								</view>
							</view>
						</view>
					</view>
					
					<!-- 搜索结果 -->
					<view class="city-search-result" v-else>
						<text class="search-result-title">搜索结果</text>
						<view class="city-list">
							<view 
								class="city-item" 
								v-for="city in getFilteredCities" 
								:key="city.city"
								@click="selectCity(city)"
								:class="{ active: (cityPickerType === 'from' && fromStation === city.city) || (cityPickerType === 'to' && toStation === city.city) }"
							>
								<text v-html="highlightText(city.city, this.searchCityText)"></text>
								<text class="city-province-text"> ({{city.province}})</text>
							</view>
							<view class="no-result" v-if="getFilteredCities.length === 0">
								未找到匹配的城市
							</view>
						</view>
					</view>
				</scroll-view>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
			return {
				fromStation: '',
				toStation: '',
				toStationInfo: null, // 存储目的地的详细信息
				fromStationInfo: null, // 存储出发地的详细信息
				travelDate: '',
				showDatePicker: false,
	// 历史查询记录
			historyList: [], // 初始化为空数组，可以从本地存储或后端API获取
			// 城市选择相关
			showCityPicker: false,
				cityPickerType: 'from', // 'from' 或 'to'
				cities: [],
				cityGroups: {},
				searchCityText: '',
				filteredCities: [],
				// 搜索防抖相关
				searchTimeout: null,
			};
		},
	onLoad() {
		// 设置默认日期为今天
		let today = new Date();
		let year = today.getFullYear();
		let month = String(today.getMonth() + 1).padStart(2, '0');
		let day = String(today.getDate()).padStart(2, '0');
		this.travelDate = `${year}-${month}-${day}`;
		
		// 加载城市数据
		this.loadCities();
		
		// 加载历史查询记录
		this.loadHistoryRecords();
	},
	

	
	computed: {
			// 根据搜索文本过滤城市
			getFilteredCities() {
				if (!this.searchCityText) {
					return this.cities;
				}
				let text = this.searchCityText.toLowerCase();
				return this.cities
					.filter(city => 
						city.city.toLowerCase().includes(text) || 
						city.province.toLowerCase().includes(text)
					)
					.sort((a, b) => {
						// 排序逻辑：城市名完全匹配 > 城市名包含 > 省份包含
						const aCityMatch = a.city.toLowerCase() === text;
						const bCityMatch = b.city.toLowerCase() === text;
						if (aCityMatch && !bCityMatch) return -1;
						if (!aCityMatch && bCityMatch) return 1;
						
						const aCityIncludes = a.city.toLowerCase().includes(text);
						const bCityIncludes = b.city.toLowerCase().includes(text);
						if (aCityIncludes && !bCityIncludes) return -1;
						if (!aCityIncludes && bCityIncludes) return 1;
						
						// 按城市名字母顺序排序
						return a.city.localeCompare(b.city);
					});
			}
		},
	
	methods: {
			// 搜索输入防抖处理
			onSearchInput() {
				if (this.searchTimeout) {
					clearTimeout(this.searchTimeout);
				}
				this.searchTimeout = setTimeout(() => {
					// 搜索逻辑已经在computed中处理
				}, 300);
			},
			
			// 清空搜索
			clearSearch() {
				this.searchCityText = '';
				if (this.searchTimeout) {
					clearTimeout(this.searchTimeout);
				}
			},
			
			// 高亮显示搜索结果
			highlightText(text, highlight) {
				if (!highlight) return text;
				const regex = new RegExp(`(${highlight})`, 'gi');
				return text.replace(regex, '<span class="highlight-text">$1</span>');
			},
			
			// 加载城市数据
			loadCities() {
			try {
				console.log('开始加载城市数据...');
				// 直接使用备用城市数据，避免文件加载问题
				console.log('使用备用城市数据');
				this.cities = [
					{ province: '北京', city: '北京市' },
					{ province: '上海', city: '上海市' },
					{ province: '广州', city: '广州市' },
					{ province: '深圳', city: '深圳市' },
					{ province: '杭州', city: '杭州市' },
					{ province: '成都', city: '成都市' },
					{ province: '西安', city: '西安市' },
					{ province: '重庆', city: '重庆市' }
				];
				this.groupCities();
				console.log('城市分组完成，省份数量:', Object.keys(this.cityGroups).length);
			} catch (err) {
				console.error('加载城市数据失败:', err);
			}
		},
		
		// 按省份分组城市
		groupCities() {
			if (!this.cities || !Array.isArray(this.cities)) {
				console.error('城市数据格式错误，无法分组:', this.cities);
				return;
			}
			
			this.cityGroups = {};
			this.cities.forEach(city => {
				if (!city || !city.province || !city.city) {
					console.warn('无效的城市数据:', city);
					return;
				}
				if (!this.cityGroups[city.province]) {
					this.cityGroups[city.province] = [];
				}
				this.cityGroups[city.province].push(city);
			});
			console.log('城市分组完成，省份数量:', Object.keys(this.cityGroups).length);
		},
		
		// 显示城市选择器
		showCitySelector(type) {
			this.cityPickerType = type;
			this.showCityPicker = true;
			this.searchCityText = '';
		},
		
		// 选择城市
		selectCity(city) {
			if (this.cityPickerType === 'from') {
				this.fromStation = city.city;
				this.fromStationInfo = city;
			} else {
				this.toStation = city.city;
				this.toStationInfo = city;
			}
			this.showCityPicker = false;
		},
		
		// 交换出发地和目的地
		switchStations() {
			let temp = this.fromStation;
			this.fromStation = this.toStation;
			this.toStation = temp;
			
			// 同时交换详细信息
			temp = this.fromStationInfo;
			this.fromStationInfo = this.toStationInfo;
			this.toStationInfo = temp;
		},
		
		// 日期选择确认
		onDateConfirm(e) {
			if (e && e.year && e.month && e.day) {
				this.travelDate = `${e.year}-${e.month}-${e.day}`
			} else if (e && Array.isArray(e) && e.length >= 3) {
				this.travelDate = `${String(e[0]).padStart(4, '0')}-${String(e[1]).padStart(2, '0')}-${String(e[2]).padStart(2, '0')}`
			} else if (e && e.detail && e.detail.value) {
				this.travelDate = e.detail.value;
			}
			this.showDatePicker = false;
		},
		
		// 加载历史查询
		loadHistory(item) {
			this.fromStation = item.from;
			this.toStation = item.to;
			this.travelDate = item.date;
		},
		
		// 查询车票
		async searchTickets() {
			if (!this.fromStation || !this.toStation || !this.travelDate) {
				uni.showToast({
					title: '请填写完整信息',
					icon: 'none'
				});
				return;
			}
			
			try {
				// 显示加载提示
				uni.showLoading({
					title: '查询中...',
					mask: true
				});
				
				// 保存到历史记录
				await this.saveHistory();
				
				// 构建URL参数，与后端API参数名称保持一致
				let queryParams = {
					from: this.fromStation,
					to: this.toStation,
					date: this.travelDate,
					// 后端API需要的参数名称
					departureCity: this.fromStation,
					arrivalCity: this.toStation
				};
				
				// 如果有详细位置信息，也添加到参数中
				if (this.fromStationInfo) {
					queryParams.fromLatitude = this.fromStationInfo.latitude || '';
					queryParams.fromLongitude = this.fromStationInfo.longitude || '';
					queryParams.fromAddress = this.fromStationInfo.address || '';
				}
				if (this.toStationInfo) {
					queryParams.toLatitude = this.toStationInfo.latitude || '';
					queryParams.toLongitude = this.toStationInfo.longitude || '';
					queryParams.toAddress = this.toStationInfo.address || '';
				}
				
				// 构建URL
				let url = '/ticketPages/ticket-list?' + Object.keys(queryParams)
					.map(key => `${key}=${encodeURIComponent(queryParams[key])}`)
					.join('&');
				
				// 关闭加载提示
				uni.hideLoading();
				
				// 跳转到车票列表页
				uni.navigateTo({
					url: url
				});
			} catch (err) {
				// 关闭加载提示
				uni.hideLoading();
				console.error('查询车票失败:', err);
				// 显示错误提示
				uni.showToast({
					title: '查询失败，请稍后重试',
					icon: 'none',
					duration: 2000
				});
			}
		},
		
		// 加载历史查询记录
	async loadHistoryRecords() {
		try {
			// 显示加载提示
			uni.showLoading({
				title: '加载历史记录...',
				mask: true
			});
			
			// 调用后端API获取历史记录，默认用户ID为0（未登录用户）
			// 使用更通用的错误处理和响应结构
			const res = await uni.$http.get('/fareHistory/getFareHistory', {
				params: {
					userId: 0
				}
			});
			
			console.log('历史记录原始响应:', res);
			
			// 关闭加载提示
			uni.hideLoading();
			
			// 检查响应状态
			if (res && res.data && res.data.code === 1) {
				// 获取数据（兼容不同的响应格式）
				const data = res.data.data || [];
				
				// 确保data是数组
				if (!Array.isArray(data)) {
					console.warn('历史记录数据格式错误，期望数组:', data);
					this.historyList = [];
					return;
				}
				
				// 将后端返回的数据转换为前端需要的格式
				const historyData = data.map(item => {
					// 确保item是对象
					if (!item || typeof item !== 'object') {
						return null;
					}
					
					// 处理日期格式，确保是字符串
					let travelDateStr = '';
					if (item.travelDate) {
						if (typeof item.travelDate === 'string') {
							travelDateStr = item.travelDate;
						} else if (item.travelDate instanceof Date) {
							travelDateStr = item.travelDate.toISOString().split('T')[0];
						} else if (typeof item.travelDate === 'object' && item.travelDate !== null) {
							// 处理可能的日期对象格式
							travelDateStr = String(item.travelDate);
						}
					}
					
					return {
						from: item.departureCity || item.from || '',
						to: item.arrivalCity || item.to || '',
						date: travelDateStr || item.date || '',
						createTime: item.createTime ? new Date(item.createTime).getTime() : Date.now()
					};
				}).filter(item => item && item.from && item.to && item.date); // 过滤无效数据
				
				// 更新页面显示的历史记录
				this.historyList = historyData;
				console.log('加载历史查询记录成功:', historyData);
				
				// 如果没有历史记录，给出提示
				if (historyData.length === 0) {
					// 可以选择显示空状态提示
				}
			} else {
				// 处理错误响应
				const errorMsg = res.data?.msg || res.data?.message || '获取历史记录失败';
				console.error('获取历史记录失败:', errorMsg);
				this.historyList = [];
				
				// 显示错误提示（可选，根据需求调整）
				// uni.showToast({
				//  title: errorMsg,
				//  icon: 'none'
				// });
			}
		} catch (err) {
			// 关闭加载提示
			uni.hideLoading();
			
			console.error('请求历史记录异常:', err);
			this.historyList = [];
			
			// 显示网络错误提示
			uni.showToast({
				title: '网络请求失败，请稍后重试',
				icon: 'none'
			});
		}
	},
	
	// 保存历史记录
	async saveHistory() {
		try {
			// 创建新的历史记录
			const newHistory = {
				departureCity: this.fromStation,
				arrivalCity: this.toStation,
				travelDate: this.travelDate,
				// 用户ID默认为0（未登录用户）
				userId: 0
			};
			
			console.log('准备保存查询历史:', newHistory);
			
			// 调用后端API保存历史记录
			const res = await uni.$http.post('/fareHistory/saveFareHistory', newHistory);
			
			console.log('保存查询历史响应:', res);
			
			if (res && res.data && res.data.code === 1) {
				console.log('保存查询历史成功');
				// 保存成功后，重新加载历史记录列表
				this.loadHistoryRecords();
			} else {
				console.error('保存查询历史失败:', res.data?.msg || res.data?.message || '未知错误');
				
				// 显示保存失败提示
				uni.showToast({
					title: '保存历史记录失败',
					icon: 'none',
					duration: 2000
				});
			}
		} catch (err) {
			console.error('保存查询历史请求失败:', err);
		}
	}
	}
};
</script>

<style lang="scss" scoped>
.ticket-search {
	padding-top: 100rpx;
	padding-bottom: 50rpx;
	min-height: 100vh;
	background-color: #f8f9fa;
	position: relative;
	
	// 背景装饰
	.bg-decoration {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		height: 300rpx;
		background: linear-gradient(135deg, #1989fa 0%, #5ac8fa 100%);
		z-index: 0;
		border-bottom-left-radius: 40rpx;
		border-bottom-right-radius: 40rpx;
	}
	
	.search-form-container {
		position: relative;
		z-index: 1;
	}
	
	.search-form {
		background-color: #fff;
		padding: 30rpx;
		border-radius: 20rpx;
		box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.1);
		transition: all 0.3s ease;
		
		&:active {
			transform: scale(0.98);
		}
		
		.station-selector {
			display: flex;
			align-items: center;
			margin-bottom: 30rpx;
			
			.station-item {
				flex: 1;
				text-align: center;
				padding: 25rpx 0;
				border-radius: 15rpx;
				transition: all 0.3s ease;
				background-color: #f5f7fa;
				
				&.active {
					background-color: #e8f4fd;
					transform: translateY(-4rpx);
					box-shadow: 0 4rpx 12rpx rgba(25, 137, 250, 0.2);
				}
				
				&:active {
					transform: scale(0.96);
				}
				
				.station-label {
					font-size: 24rpx;
					color: #606266;
					display: block;
					margin-bottom: 8rpx;
				}
				
				.station-name {
					font-size: 36rpx;
					font-weight: bold;
					color: #303133;
					display: block;
					margin-bottom: 8rpx;
				}
				
				.tn-icon-location {
					font-size: 28rpx;
				}
			}
			
			.station-switch {
					width: 80rpx;
					height: 80rpx;
					display: flex;
					align-items: center;
					justify-content: center;
					margin: 0 20rpx;
					border-radius: 50%;
					background-color: #f5f7fa;
					transition: all 0.3s ease;
					
					&.active {
						background-color: #1989fa;
						box-shadow: 0 4rpx 12rpx rgba(25, 137, 250, 0.3);
					}
					
					&:active {
						transform: scale(0.9);
					}
					
					.switch-icon {
						display: flex;
						flex-direction: column;
						align-items: center;
						justify-content: center;
						height: 40rpx;
						width: 40rpx;
					}
					
					.switch-arrow {
						width: 0;
						height: 0;
						border-left: 12rpx solid transparent;
						border-right: 12rpx solid transparent;
						transition: all 0.3s ease;
					}
					
					.switch-arrow-up {
						border-bottom: 18rpx solid #909399;
						margin-bottom: 4rpx;
					}
					
					.switch-arrow-down {
						border-top: 18rpx solid #909399;
						margin-top: 4rpx;
					}
					
					&.active .switch-arrow-up {
						border-bottom-color: #fff;
						transform: translateY(4rpx);
					}
					
					&.active .switch-arrow-down {
						border-top-color: #fff;
						transform: translateY(-4rpx);
					}
				}
		}
		
		.date-selector {
			display: flex;
			align-items: center;
			justify-content: space-between;
			background-color: #f5f7fa;
			padding: 25rpx 30rpx;
			border-radius: 15rpx;
			margin-bottom: 30rpx;
			transition: all 0.3s ease;
			
			&:active {
				background-color: #e8f4fd;
				transform: scale(0.98);
			}
			
			.date-label {
				font-size: 28rpx;
				color: #606266;
			}
			
			.date-value {
				font-size: 30rpx;
				color: #303133;
				font-weight: 500;
				flex: 1;
				text-align: center;
			}
			
			.tn-icon-calendar {
				font-size: 32rpx;
			}
		}
		
		.search-button {
			background: linear-gradient(135deg, #1989fa 0%, #5ac8fa 100%);
			padding: 28rpx;
			border-radius: 50rpx;
			text-align: center;
			transition: all 0.3s ease;
			box-shadow: 0 6rpx 16rpx rgba(25, 137, 250, 0.3);
			
			&:active {
				transform: scale(0.98);
				box-shadow: 0 3rpx 8rpx rgba(25, 137, 250, 0.4);
			}
			
			.search-text {
				color: #fff;
				font-size: 34rpx;
				font-weight: bold;
				letter-spacing: 2rpx;
			}
		}
	}
	
	.history-section {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		position: relative;
		z-index: 1;
		
		.history-header {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 25rpx;
			
			.history-title {
				font-size: 30rpx;
				font-weight: bold;
				color: #303133;
			}
		}
		
		.history-list {
			.history-item {
				background-color: #f5f7fa;
				padding: 25rpx;
				border-radius: 15rpx;
				margin-bottom: 15rpx;
				transition: all 0.3s ease;
				cursor: pointer;
				
				&:active {
					transform: scale(0.98);
				}
				
				&.active {
					background-color: #e8f4fd;
					border-left: 6rpx solid #1989fa;
				}
				
				.history-route {
					font-size: 28rpx;
					font-weight: bold;
					color: #303133;
					display: block;
					margin-bottom: 8rpx;
				}
				
				.history-date {
					font-size: 24rpx;
					color: #909399;
					display: block;
				}
			}
			
			// 空状态
			&:empty {
				text-align: center;
				color: #909399;
				font-size: 28rpx;
				padding: 50rpx 0;
			}
		}
	}
}

// 响应式设计
@media screen and (min-width: 768px) {
	.ticket-search {
		padding-top: 120rpx;
		
		.search-form-container,
		.history-section {
			max-width: 600rpx;
			margin-left: auto;
			margin-right: auto;
		}
	}
}

// 动画效果
@keyframes float {
	0%, 100% {
		transform: translateY(0);
	}
	50% {
		transform: translateY(-10rpx);
	}
}

.bg-decoration {
	animation: float 8s ease-in-out infinite;
}

// 城市选择器样式
.city-picker-container {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	z-index: 9999;
	display: flex;
	justify-content: center;
	align-items: center;
}

.city-picker-mask {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
}

.city-picker-content {
	width: 100%;
	max-width: 800rpx;
	height: 80vh;
	max-height: 900rpx;
	background-color: #fff;
	border-radius: 30rpx;
	overflow: hidden;
	position: relative;
	z-index: 10000;
	box-shadow: 0 10rpx 50rpx rgba(0, 0, 0, 0.2);
}

.city-picker-header {
	padding: 30rpx;
	border-bottom: 1rpx solid #ebeef5;
	display: flex;
	justify-content: space-between;
	align-items: center;
	background-color: #f8f9fa;
}

.city-picker-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #303133;
}

.city-picker-close {
	font-size: 40rpx;
	color: #909399;
	padding: 10rpx;
}

.city-picker-search {
	padding: 30rpx;
	border-bottom: 1rpx solid #ebeef5;
	display: flex;
	align-items: center;
	position: relative;
	background-color: #fff;
}

.city-search-input {
	width: 100%;
	padding: 25rpx 70rpx 25rpx 30rpx;
	border: 2rpx solid #e4e7ed;
	border-radius: 50rpx;
	font-size: 28rpx;
	box-sizing: border-box;
}

.city-search-input:focus {
	border-color: #1989fa;
	outline: none;
}

.city-picker-search .tn-icon-search {
	position: absolute;
	right: 60rpx;
	font-size: 32rpx;
}

.city-picker-scroll {
	height: calc(100% - 220rpx);
	padding: 20rpx;
}

.city-province-group {
	margin-bottom: 30rpx;
}

.city-province-title {
	display: block;
	font-size: 26rpx;
	font-weight: bold;
	color: #606266;
	margin-bottom: 20rpx;
	padding: 0 10rpx;
}

.city-list {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;
}

.city-item {
	padding: 20rpx 40rpx;
	background-color: #f5f7fa;
	border-radius: 40rpx;
	font-size: 28rpx;
	color: #303133;
	transition: all 0.3s ease;
	border: 2rpx solid transparent;
}

.city-item:active {
	transform: scale(0.95);
}

.city-item.active {
	background-color: #e8f4fd;
	color: #1989fa;
	border-color: #1989fa;
}

.city-search-result {
	padding: 0 10rpx;
}

.search-result-title {
	display: block;
	font-size: 26rpx;
	font-weight: bold;
	color: #606266;
	margin-bottom: 20rpx;
}

.no-result {
	width: 100%;
	text-align: center;
	padding: 100rpx 0;
	color: #909399;
	font-size: 28rpx;
}

// 响应式设计
@media screen and (min-width: 768px) {
	.city-picker-content {
		width: 80%;
		height: 70vh;
	}
}
</style>