<template>
	<view class="weather-home tn-safe-area-inset-bottom">
		<!-- 顶部导航栏 -->
		<tn-nav-bar fixed title="出行先知" :isBack="true" :bottomShadow="false"></tn-nav-bar>
		
		<!-- 天气搜索区域 -->
		<view class="search-container tn-margin">
			<view class="search-box tn-flex tn-flex-row-center tn-flex-col-center">
				<view class="search-icon tn-icon-search tn-color-grey"></view>
				<input type="text" class="search-input" placeholder="请输入城市名称查询天气" v-model="cityName" @confirm="searchWeather" />
				<view class="search-btn tn-color-blue tn-text-lg" @click="searchWeather">查询</view>
			</view>
		</view>
		

		
		<!-- 天气信息展示区域 -->
		<view class="weather-container" v-if="weatherData">
			<!-- 今日天气 -->
			<view class="today-weather">
				<view class="city-name">{{ weatherData.city }}</view>
				<view class="current-date">{{ currentDate }}</view>
				<view class="weather-info tn-flex tn-flex-row-between">
					<view class="weather-main tn-flex tn-flex-direction-column">
						<view class="temp">{{ weatherData.temp }}</view>
						<view class="weather-desc">{{ weatherData.weather }}</view>
					</view>
					<view class="weather-details">
						<view class="detail-item">
							<text>风向</text>
							<text>{{ weatherData.windDirection }}</text>
						</view>
						<view class="detail-item">
							<text>风力</text>
							<text>{{ weatherData.windForce }}</text>
						</view>
						<view class="detail-item">
							<text>湿度</text>
							<text>{{ weatherData.humidity }}</text>
						</view>
						<view class="detail-item">
							<text>气压</text>
							<text>{{ weatherData.pressure }}</text>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 未来天气预报 -->
			<view class="forecast-container">
				<view class="forecast-title">未来天气预报</view>
				<view class="forecast-list">
					<view class="forecast-item" v-for="(item, index) in weatherData.forecast" :key="index">
						<view class="forecast-date">
							<view class="day-name">{{ item.date }}</view>
							<view class="full-date">{{ item.fullDate }}</view>
						</view>
						<view class="forecast-weather">{{ item.weather }}</view>
						<view class="forecast-temp">{{ item.tempRange }}</view>
					</view>
				</view>
			</view>
			
			<!-- 天气预警 -->
			<view class="warning-container" v-if="weatherData.warning">
				<view class="warning-title">天气预警</view>
				<view class="warning-content">
					{{ weatherData.warning }}
				</view>
			</view>
		</view>
		
		<!-- 加载状态 -->
		<view class="loading-container" v-else-if="loading">
			<tn-loading type="spinner" size="large" color="#FFFFFF"></tn-loading>
			<view class="loading-text">正在查询天气...</view>
		</view>
		
		<!-- 初始状态 -->
		<view class="initial-container" v-else>
			<view class="initial-icon tn-icon-cloud"></view>
			<view class="initial-text">请输入城市名称查询天气</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'weather-home',
		data() {
			return {
				cityName: '',
				weatherData: null,
				loading: false,

			}
		},
		computed: {
			currentDate() {
				const now = new Date();
				const year = now.getFullYear();
				const month = String(now.getMonth() + 1).padStart(2, '0');
				const day = String(now.getDate()).padStart(2, '0');
				const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
				const weekDay = weekDays[now.getDay()];
				return `${year}-${month}-${day} ${weekDay}`;
			}
		},
		created() {
		},
		methods: {

			// 搜索天气
			async searchWeather() {
				if (!this.cityName.trim()) {
					uni.showToast({
						title: '请输入城市名称',
						icon: 'none'
					});
					return;
				}
				
				this.loading = true;
				try {
					// 并行获取实时天气、天气预报和天气预警
					const [realtimeData, forecastData, warningData] = await Promise.all([
						this.getRealTimeWeather(this.cityName),
						this.get7DayForecast(this.cityName),
						this.getWeatherWarning(this.cityName)
					]);
					
					// 构建天气数据对象
					this.weatherData = {
						city: this.cityName,
						temp: `${realtimeData.now.temp}°C`,
						weather: realtimeData.now.text,
						windDirection: realtimeData.now.windDir,
						windForce: `${realtimeData.now.windScale}级`,
						humidity: `${realtimeData.now.humidity}%`,
						pressure: `${realtimeData.now.pressure}hPa`,
						forecast: forecastData.daily.map(item => {
							const date = new Date(item.fxDate);
							const month = String(date.getMonth() + 1).padStart(2, '0');
							const day = String(date.getDate()).padStart(2, '0');
							return {
								date: this.formatDate(item.fxDate),
								fullDate: `${month}-${day}`,
								weather: item.textDay,
								tempRange: `${item.tempMin}°C ~ ${item.tempMax}°C`
							};
						}),
						warning: warningData.warning && warningData.warning.length > 0 
							? warningData.warning[0].text 
							: null
					};
				} catch (error) {
					console.error('查询天气失败:', error);
					// 更详细的错误提示
					let errorMessage = '查询天气失败';
					if (error.message.includes('403')) {
						errorMessage = '天气API访问受限，请检查API Key';
					} else if (error.message.includes('500')) {
						errorMessage = '天气服务暂时不可用，请稍后重试';
					} else if (error.message.includes('获取位置信息失败')) {
						errorMessage = '无法获取当前位置，请手动输入城市';
					}
					uni.showToast({
						title: errorMessage,
						icon: 'none',
						duration: 2000
					});
				} finally {
					this.loading = false;
				}
			},
			
			// 获取实时天气
			async getRealTimeWeather(location) {
				const { data } = await uni.$http.get(`/api/weather/realtime?location=${encodeURIComponent(location)}`);
				if (data.code !== 1) {
					throw new Error('获取实时天气失败');
				}
				if (data.data.code === '500') {
					throw new Error(data.data.msg || '获取天气数据失败');
				}
				return data.data;
			},
			
			// 获取7天天气预报
			async get7DayForecast(location) {
				const { data } = await uni.$http.get(`/api/weather/forecast?location=${encodeURIComponent(location)}`);
				if (data.code !== 1) {
					throw new Error('获取天气预报失败');
				}
				if (data.data.code === '500') {
					throw new Error(data.data.msg || '获取天气预报数据失败');
				}
				return data.data;
			},
			
			// 获取天气预警
			async getWeatherWarning(location) {
				const { data } = await uni.$http.get(`/api/weather/warning?location=${encodeURIComponent(location)}`);
				if (data.code !== 1) {
					throw new Error('获取天气预警失败');
				}
				if (data.data.code === '500') {
					throw new Error(data.data.msg || '获取天气预警数据失败');
				}
				return data.data;
			},
			

			// 格式化日期
			formatDate(dateString) {
				const date = new Date(dateString);
				const today = new Date();
				const tomorrow = new Date(today);
				tomorrow.setDate(tomorrow.getDate() + 1);
				
				if (date.toDateString() === today.toDateString()) {
					return '今天';
				} else if (date.toDateString() === tomorrow.toDateString()) {
					return '明天';
				} else {
					const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
					return weekDays[date.getDay()];
				}
			},
			

		}
	}
</script>

<style lang="scss" scoped>
	// 颜色变量
	$primary-color: #4A90E2;
	$secondary-color: #50E3C2;
	$accent-color: #F5A623;
	$text-primary: #333333;
	$text-secondary: #666666;
	$text-light: #999999;
	$background: #F8F9FA;
	$card-bg: #FFFFFF;
	$border-color: #E9ECEF;
	$success-color: #7ED321;
	$warning-color: #F8E71C;
	$error-color: #D0021B;
	
	.weather-home {
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		min-height: 100vh;
		padding-bottom: 30rpx;
	}
	
	// 搜索区域
	.search-container {
		margin-top: 180rpx;
		padding: 0 30rpx;
	}
	
	.search-box {
		background-color: rgba(255, 255, 255, 0.95);
		border-radius: 30rpx;
		padding: 0 25rpx;
		height: 88rpx;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
		transition: all 0.3s ease;
	}
	
	.search-icon {
		font-size: 36rpx;
		margin-right: 15rpx;
		color: $text-light;
	}
	
	.search-input {
		flex: 1;
		height: 100%;
		font-size: 30rpx;
		color: $text-primary;
		padding: 0 15rpx;
		background: transparent;
		border: none;
		outline: none;
	}
	
	.search-btn {
		margin-left: 25rpx;
		font-weight: 600;
		color: $primary-color;
		font-size: 32rpx;
		transition: all 0.2s ease;
	}
	

	
	// 天气信息展示区域
	.weather-container {
		margin-top: 40rpx;
		padding: 0 30rpx;
	}
	
	// 今日天气
	.today-weather {
		background-color: rgba(255, 255, 255, 0.95);
		border-radius: 24rpx;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
		padding: 35rpx;
		transition: all 0.3s ease;
		animation: fadeInUp 0.6s ease;
	}
	
	.city-name {
		font-size: 40rpx;
		color: $text-primary;
		font-weight: 700;
		margin-bottom: 10rpx;
		text-align: center;
		text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.05);
	}
	
	.current-date {
		font-size: 26rpx;
		color: $text-secondary;
		text-align: center;
		margin-bottom: 25rpx;
	}
	
	.weather-info {
		align-items: flex-start;
	}
	
	.weather-main {
		align-items: center;
		background: linear-gradient(135deg, rgba($primary-color, 0.1) 0%, rgba($secondary-color, 0.1) 100%);
		padding: 30rpx;
		border-radius: 16rpx;
		margin-right: 25rpx;
		min-width: 200rpx;
		justify-content: center;
	}
	
	.temp {
		font-size: 72rpx;
		color: $primary-color;
		font-weight: 700;
		line-height: 1;
		text-shadow: 0 4rpx 8rpx rgba($primary-color, 0.2);
	}
	
	.weather-desc {
		color: $text-secondary;
		font-size: 32rpx;
		margin-top: 15rpx;
		text-align: center;
	}
	
	.weather-details {
		flex: 1;
		padding: 25rpx;
		background-color: $background;
		border-radius: 16rpx;
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;
	}

	.detail-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 15rpx;
		background-color: white;
		border-radius: 12rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
		transition: all 0.2s ease;
		width: calc(50% - 7.5rpx);
		margin-bottom: 15rpx;
	}
	
	.detail-item text:first-child {
		font-size: 24rpx;
		color: $text-light;
		margin-bottom: 8rpx;
	}
	
	.detail-item text:last-child {
		font-size: 28rpx;
		color: $text-primary;
		font-weight: 500;
	}
	
	// 天气预报
	.forecast-container {
		margin-top: 35rpx;
	}
	
	.forecast-title {
		padding-left: 20rpx;
		color: rgba(255, 255, 255, 0.9);
		font-size: 32rpx;
		font-weight: 700;
		margin-bottom: 20rpx;
		text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
	}
	
	.forecast-list {
		background-color: rgba(255, 255, 255, 0.95);
		border-radius: 24rpx;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
		padding: 25rpx;
		animation: fadeInUp 0.8s ease;
	}
	
	.forecast-item {
		padding: 20rpx 0;
		border-bottom: 1rpx solid $border-color;
		display: flex;
		justify-content: space-between;
		align-items: center;
		transition: all 0.2s ease;
		
		&:last-child {
			border-bottom: none;
			margin-bottom: 0;
		}
	}
	
	.forecast-date {
		display: flex;
		flex-direction: column;
		min-width: 100rpx;
	}
	
	.day-name {
		font-size: 28rpx;
		color: $text-secondary;
		font-weight: 500;
	}
	
	.full-date {
		font-size: 24rpx;
		color: $text-light;
		margin-top: 4rpx;
	}
	
	.forecast-weather {
		font-size: 28rpx;
		color: $text-primary;
		flex: 1;
		text-align: center;
	}
	
	.forecast-temp {
		font-size: 28rpx;
		color: $primary-color;
		font-weight: 500;
		min-width: 180rpx;
		text-align: right;
	}
	
	// 天气预警
	.warning-container {
		margin-top: 35rpx;
	}
	
	.warning-title {
		padding-left: 20rpx;
		color: rgba(255, 255, 255, 0.9);
		font-size: 32rpx;
		font-weight: 700;
		margin-bottom: 20rpx;
		text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
	}
	
	.warning-content {
		background-color: rgba(255, 255, 255, 0.95);
		border-radius: 24rpx;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
		padding: 30rpx;
		color: $error-color;
		font-size: 28rpx;
		line-height: 1.5;
		border-left: 8rpx solid $error-color;
		animation: fadeInUp 1s ease;
	}
	
	// 加载状态
	.loading-container {
		margin-top: 200rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}
	
	.loading-text {
		color: rgba(255, 255, 255, 0.9);
		font-size: 32rpx;
		margin-top: 30rpx;
		text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
	}
	
	// 初始状态
	.initial-container {
		margin-top: 200rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 0 30rpx;
	}
	
	.initial-icon {
		font-size: 120rpx;
		color: rgba(255, 255, 255, 0.8);
		margin-bottom: 30rpx;
		animation: float 3s ease-in-out infinite;
	}
	
	.initial-text {
		color: rgba(255, 255, 255, 0.9);
		font-size: 34rpx;
		text-align: center;
		text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
		line-height: 1.4;
	}
	
	// 动画效果
	@keyframes fadeInUp {
		from {
			opacity: 0;
			transform: translateY(30rpx);
		}
		to {
			opacity: 1;
			transform: translateY(0);
		}
	}
	
	@keyframes float {
		0%, 100% {
			transform: translateY(0);
		}
		50% {
			transform: translateY(-15rpx);
		}
	}
	
	// 响应式设计
	@media (max-width: 375px) {
		.search-container {
			margin-top: 100rpx;
		}
		
		.temp {
			font-size: 60rpx;
		}
		
		.weather-details {
			grid-template-columns: 1fr;
		}
		
		.forecast-item {
			flex-direction: column;
			align-items: flex-start;
			padding: 15rpx;
		}
		
		.forecast-date,
		.forecast-weather,
		.forecast-temp {
			margin-bottom: 10rpx;
			text-align: left;
		}
	}
</style>
