<template>
	<view class="hotel-detail">
		<tn-nav-bar fixed :isBack="true" title="酒店详情"></tn-nav-bar>
		<view class="hotel-header-card tn-margin">
			<swiper class="hotel-swiper" indicator-dots circular autoplay interval="5000">
				<swiper-item v-for="(img, index) in hotelImages" :key="index">
					<image :src="img" mode="aspectFill" class="swiper-img"></image>
				</swiper-item>
			</swiper>
			<view class="hotel-basic-info">
				<text class="hotel-name">{{ hotelInfo.name || '未知酒店' }}</text>
				<view class="hotel-star-price">
					<text class="hotel-star">
						<text class="star-icon">⭐</text>
						{{ hotelInfo.star || 3 }}星级
					</text>
					<text class="hotel-price">¥ {{ hotelInfo.price || 0 }}/晚</text>
				</view>
			</view>
		</view>

		<view class="hotel-info-card tn-margin" v-if="hotelInfo">
			<view class="info-header">
				<text class="hotel-tag">{{ hotelInfo.star >= 4 ? 'High Star' : 'Standard' }}</text>
				<text class="update-time">更新于{{ formatUpdateTime(hotelInfo.updateTime) }}</text>
			</view>
			<view class="info-content">
				<view class="info-item">
					<text class="info-icon">📍</text>
					<text class="info-text">{{ hotelInfo.address || '暂无地址' }}</text>
				</view>
				<view class="info-item">
					<text class="info-icon">📞</text>
					<text class="info-text">{{ hotelInfo.phone || '暂无电话' }}</text>
				</view>
			</view>
		</view>

		<view class="hotel-details tn-margin" v-if="hotelInfo && !loading">
			<view class="detail-section">
				<text class="section-title">基本信息</text>
				<view class="detail-item">
					<text class="item-label">星级</text>
					<text class="item-value">{{ hotelInfo.star || 3 }}星级</text>
				</view>
				<view class="detail-item">
					<text class="item-label">价格</text>
					<text class="item-value price">¥ {{ hotelInfo.price || 0 }}/晚</text>
				</view>
				<view class="detail-item">
					<text class="item-label">状态</text>
					<text class="item-value">{{ hotelInfo.status || '暂无状态' }}</text>
				</view>
			</view>

			<view class="detail-section">
				<text class="section-title">酒店介绍</text>
				<view class="intro-content">
					<text class="intro-text">{{ hotelInfo.intro || '暂无介绍' }}</text>
				</view>
			</view>

			<view class="detail-section" v-if="hotelInfo.facilities && hotelInfo.facilities.length">
				<text class="section-title">设施服务</text>
				<view class="facility-content">
					<view class="facility-tags">
						<view class="facility-tag" v-for="(facility, index) in hotelInfo.facilities" :key="index">
							{{ facility }}
						</view>
					</view>
				</view>
			</view>

			<view class="detail-section">
				<text class="section-title">预订入住</text>
				<view class="booking-form">
					<view class="form-group">
						<text class="form-label">入住日期</text>
						<picker mode="date" :value="checkInDate" :start="today" @change="onCheckInDateChange">
							<view class="picker-input">{{ checkInDate }}</view>
						</picker>
					</view>
					<view class="form-group">
						<text class="form-label">退房日期</text>
						<picker mode="date" :value="checkOutDate" :start="checkInDateNextDay" @change="onCheckOutDateChange">
							<view class="picker-input">{{ checkOutDate }}</view>
						</picker>
					</view>
					<view class="form-group">
						<text class="form-label">入住人数</text>
						<input 
							type="number" 
							v-model.number="guestCount" 
							placeholder="请输入人数(1-6人)" 
							class="form-input" 
							@input="handleGuestCountInput"
							min="1"
							max="6"
						/>
					</view>
					<view class="form-group">
						<text class="form-label">联系电话</text>
						<input type="number" v-model="contactPhone" placeholder="请输入11位手机号码" class="form-input" maxlength="11" />
					</view>
					<view class="booking-summary">
						<view class="summary-item">
							<text class="summary-label">入住天数</text>
							<text class="summary-value">{{ bookingDays }} 天</text>
						</view>
						<view class="summary-item">
							<text class="summary-label">总价格</text>
							<text class="summary-value price">¥ {{ totalPrice }}</text>
						</view>
					</view>
				</view>
			</view>

			<view class="detail-section booking-section">
				<view class="booking-button" @click="submitBooking" :class="{ disabled: !isBookingValid }">
					<text class="booking-text">提交预订</text>
				</view>
			</view>
		</view>

		<view class="tips tn-margin" v-if="hotelInfo && !loading">
			<text class="tips-title">温馨提示</text>
			<view class="tips-content">
				<text class="tips-item">• 入住时需出示身份证</text>
				<text class="tips-item">• 退房时间为中午12点</text>
				<text class="tips-item">• 入住24小时可免费取消</text>
				<text class="tips-item">• 预订成功后不可改日期</text>
			</view>
		</view>

		<view class="loading-state tn-margin" v-if="loading && !hotelInfo">
			<text class="loading-text">加载中...</text>
		</view>
		<view class="error-state tn-margin" v-if="!loading && !hotelInfo">
			<text class="error-text">加载失败</text>
			<button class="retry-btn" @click="loadHotelDetail">重新加载</button>
		</view>

		<view class="bottom-bar" v-if="hotelInfo && !loading">
			<view class="price-info">
				<text class="price-symbol">¥ </text>
				<text class="price-number">{{ totalPrice || hotelInfo.price }}</text>
				<text class="price-desc">每晚</text>
			</view>
			<view class="buy-button" @click="submitBooking" :class="{ disabled: !isBookingValid }">
				<text class="buy-text">立即预订</text>
			</view>
		</view>

		<tn-modal v-model="isBookingSuccess" title="预订成功" :showCancel="false">
			<view class="success-content">
				<view class="success-icon">✅</view>
				<text class="success-text">预订成功！</text>
				<text class="success-subtext">您的酒店已预订成功</text>
				<view class="order-info">
					<text class="order-label">订单号：</text>
					<text class="order-no">{{ bookingOrderNo }}</text>
				</view>
				<text class="success-subtext" style="margin-top: 15rpx;">点击"我的"查看订单详情</text>
			</view>
		</tn-modal>
	</view>
</template>

<script>
export default {
	name: 'HotelDetail',
	data() {
		return {
			hotelId: '',
			hotelInfo: null,
			hotelImages: [],
			loading: false,
			
			// 预订参数
			checkInDate: '',
			checkOutDate: '',
			guestCount: 1, // 默认1人
			contactPhone: '',
			isBookingSuccess: false,
			bookingOrderNo: '',
			
			// 最低入住天数
			minStayDays: 1,
			// 日期相关
			today: '',
			checkInDateNextDay: ''
		};
	},
	computed: {
		// 计算入住天数
		bookingDays() {
			if (!this.checkInDate || !this.checkOutDate) return 0;
			
			const inDate = new Date(this.checkInDate);
			const outDate = new Date(this.checkOutDate);
			
			if (outDate <= inDate) return 0;
			
			const diffTime = outDate - inDate;
			const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
			
			return diffDays;
		},
		// 计算总价
		totalPrice() {
			return this.bookingDays * (this.hotelInfo?.price || 0);
		},
		// 验证预订(合法性)
		isBookingValid() {
			return (
				this.checkInDate && 
				this.checkOutDate && 
				this.bookingDays >= this.minStayDays && 
				this.contactPhone && 
				this.contactPhone.length === 11 &&
				this.guestCount >= 1 && // 最少1人
				this.guestCount <= 6 // 最多6人
			);
		}
	},
	onLoad(options) {
		// 获取酒店ID
		if (options.id) {
			this.hotelId = options.id;
			this.initDate();
			this.loadHotelDetail();
			// 初始化日期(缓存)
			this.today = this.formatDate(new Date());
		} else {
			uni.showToast({ title: '参数错误', icon: 'none' });
			setTimeout(() => {
				uni.navigateBack();
			}, 1500);
		}
	},
	methods: {
		// 格式化更新时间
		formatUpdateTime(time) {
			if (!time) return '';
			const date = new Date(time);
			return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
		},
		// 初始化日期(今天、明天)
		initDate() {
			const today = new Date();
			const tomorrow = new Date(today);
			tomorrow.setDate(today.getDate() + 1);
			
			this.checkInDate = this.formatDate(today);
			this.checkOutDate = this.formatDate(tomorrow);
			// 退房日期最小值(入住+1天)
				this.checkInDateNextDay = this.formatDate(tomorrow);
		},
		// 格式化 yyyy-MM-dd
		formatDate(date) {
			const year = date.getFullYear();
			const month = String(date.getMonth() + 1).padStart(2, '0');
			const day = String(date.getDate()).padStart(2, '0');
			return `${year}-${month}-${day}`;
		},
		// 加载酒店详情
		loadHotelDetail() {
			console.log('加载酒店,hotelId:', this.hotelId);
			this.loading = true;
			
			// 构建请求URL
			const url = `/hotel/detail/${this.hotelId}`;
			console.log('请求URL:', url);
			
			uni.$http.get(url).then((res) => {
				console.log('酒店详情:', res);
				
				if (res.statusCode === 200) {
					if (res.data && res.data.code === 1) {
						const data = res.data.data;
						console.log('酒店数据:', data);
						
						// 组装数据(兼容字段)
						this.hotelInfo = {
							id: data.id || data.hotelId,
							name: data.name || data.hotelName || '未知酒店',
							star: data.star || data.hotelStar || 3,
							address: data.address || data.hotelAddress || '暂无地址',
							phone: data.phone || data.hotelPhone || '暂无电话',
							price: data.price || data.minPrice || 0,
							intro: data.intro || data.description || '',
							facilities: data.facilities || data.hotelFacilities || [],
							latitude: data.latitude || 0,
							longitude: data.longitude || 0,
							status: data.status || '暂无状态',
							updateTime: data.updateTime
						};
						
						// 图片处理(多图/单图)
						if (data.imageUrls && Array.isArray(data.imageUrls)) {
							this.hotelImages = data.imageUrls.filter(img => img);
						} else if (data.imageUrl) {
							this.hotelImages = [data.imageUrl];
						} else {
							// 默认图片
							this.hotelImages = ['/static/images/hotel-default.png'];
						}
						
						// 单图时隐藏指示点
						if (this.hotelImages.length <= 1) {
							this.$nextTick(() => {
								const swiper = uni.createSelectorQuery().select('.hotel-swiper');
								swiper.fields({ node: true }, (res) => {
									if (res.node) {
										res.node.setIndicatorDots(false);
									}
								}).exec();
							});
						}
					} else {
						console.error('获取失败,消息:', res.data?.msg);
						uni.$showMsg(res.data?.msg || '获取失败');
					}
				} else {
					console.error('HTTP错误,状态:', res.statusCode);
					uni.$showMsg('网络异常,请重试');
				}
				
				this.loading = false;
			}).catch((err) => {
				console.error('请求异常:', err);
				uni.$showMsg('预订失败,请重试');
				this.loading = false;
			});
		},
		// 入住日期变更
		onCheckInDateChange(e) {
			this.checkInDate = e.detail.value;
			// 计算退房最小日期+1天
			const nextDay = new Date(this.checkInDate);
			nextDay.setDate(nextDay.getDate() + 1);
			this.checkInDateNextDay = this.formatDate(nextDay);
			
			// 自动调整退房日期
			if (new Date(this.checkOutDate) < nextDay) {
				this.checkOutDate = this.formatDate(nextDay);
			}
		},
		// 退房日期变更
		onCheckOutDateChange(e) {
			this.checkOutDate = e.detail.value;
		},
		// 校验人数(1-6人)
		handleGuestCountInput() {
			// 强制转整数
			this.guestCount = parseInt(this.guestCount) || 1;
			// 下限1
			if (this.guestCount < 1) {
				this.guestCount = 1;
				uni.$showMsg('最少1人');
			}
			// 上限6
			if (this.guestCount > 6) {
				this.guestCount = 6;
				uni.$showMsg('最多6人');
			}
		},
		// 提交预订
		submitBooking() {
			if (!this.isBookingValid) {
				// 参数验证(逐项提示)
				if (!this.contactPhone || this.contactPhone.length !== 11) {
					uni.$showMsg('请输入11位手机号');
				} else if (this.bookingDays < this.minStayDays) {
					uni.$showMsg(`最少住${this.minStayDays}天`);
				} else if (this.guestCount < 1 || this.guestCount > 6) {
					uni.$showMsg('人数1-6人');
				} else {
					uni.$showMsg('信息不完整');
				}
				return;
			}
			
			// 检查登录
			const token = uni.getStorageSync('token');
			const currentUser = uni.getStorageSync('currentUser') || uni.$currentUser;
			
			if (!token || !currentUser) {
				// 未登录,提示登录
				uni.showModal({
					title: '提示',
					content: '您未登录，是否前往登录？',
					confirmText: '登录',
					cancelText: '取消',
					success: (res) => {
						if (res.confirm) {
							// 确认,跳转登录页
							uni.navigateTo({
								url: '/homePages/login/login?index=1'
							});
						}
					}
				});
				return;
			}
			
			// 组装预订参数(对应HotelOrder实体)
			const bookingParams = {
				userId: currentUser.userId || 1,
				hotelId: this.hotelId,
				checkinDate: this.checkInDate, // 入住日期checkin_date
				checkoutDate: this.checkOutDate, // 退房日期checkout_date
				guestNum: this.guestCount, // 入住人数guest_num
				contactPhone: this.contactPhone, // 联系电话contact_phone
				totalPrice: this.totalPrice, // 总价total_price
				days: this.bookingDays // 入住天数(计算值)
			};
			
			console.log('预订参数:', bookingParams);
			
			uni.showLoading({
				title: '提交中...',
				mask: true
			});
			
			// 调用预订API
			uni.$http.post('/hotelOrder/createOrder', bookingParams).then((res) => {
				uni.hideLoading();
				console.log('预订结果:', res);
				
				if (res.data && res.data.code === 1) {
					const createdOrder = res.data.data;
					// 取订单号(兼容)
					this.bookingOrderNo = createdOrder.orderNo || this.generateOrderNo();
					// 显示成功弹窗
					this.isBookingSuccess = true;
					
					// 延迟跳转订单页
					setTimeout(() => {
						this.isBookingSuccess = false;
						uni.navigateTo({
							url: '/hotelPages/hotel-order'
						});
					}, 3000);
				} else {
					uni.$showMsg(res.data?.msg || '预订失败,请重试');
				}
			}).catch((err) => {
				uni.hideLoading();
				console.error('预订异常:', err);
				uni.$showMsg('预订失败,请重试');
			});
		},
		// 生成订单号(备用)
		generateOrderNo() {
			const prefix = 'HOTEL';
			const date = new Date().getTime();
			const random = Math.floor(Math.random() * 1000).toString().padStart(3, '0');
			return `${prefix}${date}${random}`;
		},
		// 导航到酒店
		navigateToHotel() {
			if (!this.hotelInfo.latitude || !this.hotelInfo.longitude) {
				uni.$showMsg('暂无位置信息');
				return;
			}
			
			// 打开地图导航
			uni.openLocation({
				latitude: this.hotelInfo.latitude,
				longitude: this.hotelInfo.longitude,
				name: this.hotelInfo.name,
				address: this.hotelInfo.address,
				scale: 18
			});
		}
	}
};
</script>

<style lang="scss" scoped>
.hotel-detail {
	padding-top: 100rpx;
	padding-bottom: 150rpx; // 
	background-color: #f8f9fa;
	min-height: 100vh;
	
	// 
	.hotel-header-card {
		background: linear-gradient(135deg, #1989fa 0%, #5ac8fa 100%);
		border-radius: 20rpx;
		padding: 0;
		box-shadow: 0 8rpx 24rpx rgba(25, 137, 250, 0.3);
		overflow: hidden;
		
		.hotel-swiper {
			height: 400rpx;
			width: 100%;
		}
		
		.swiper-img {
			width: 100%;
			height: 100%;
		}
		
		.hotel-basic-info {
			padding: 30rpx;
			
			.hotel-name {
				color: #fff;
				font-size: 40rpx;
				font-weight: bold;
				display: block;
				margin-bottom: 15rpx;
			}
			
			.hotel-star-price {
				display: flex;
				justify-content: space-between;
				align-items: center;
				
				.hotel-star {
					color: rgba(255, 255, 255, 0.9);
					font-size: 28rpx;
					display: flex;
					align-items: center;
					
					.star-icon {
						margin-right: 8rpx;
						font-size: 30rpx;
					}
				}
				
				.hotel-price {
					color: #fff;
					font-size: 32rpx;
					font-weight: bold;
				}
			}
		}
	}
	
	// 
	.hotel-info-card {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		
		.info-header {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 25rpx;
			
			.hotel-tag {
				font-size: 22rpx;
				color: #1989fa;
				background-color: #e8f4fd;
				padding: 4rpx 16rpx;
				border-radius: 10rpx;
			}
			
			.update-time {
				font-size: 24rpx;
				color: #909399;
			}
		}
		
		.info-content {
			.info-item {
				display: flex;
				align-items: center;
				margin-bottom: 15rpx;
				
				&:last-child {
					margin-bottom: 0;
				}
				
				.info-icon {
					font-size: 30rpx;
					margin-right: 15rpx;
					width: 30rpx;
					text-align: center;
				}
				
				.info-text {
					font-size: 28rpx;
					color: #303133;
					flex: 1;
				}
			}
		}
	}
	
	// 
	.hotel-details {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		
		.detail-section {
			margin-bottom: 30rpx;
			
			&:last-child {
				margin-bottom: 0;
			}
			
			.section-title {
				font-size: 30rpx;
				font-weight: bold;
				color: #303133;
				display: block;
				margin-bottom: 20rpx;
				padding-left: 10rpx;
				border-left: 6rpx solid #1989fa;
			}
			
			.detail-item {
				display: flex;
				justify-content: space-between;
				align-items: center;
				padding: 20rpx 0;
				border-bottom: 2rpx solid #f0f0f0;
				
				&:last-child {
					border-bottom: none;
				}
				
				.item-label {
					font-size: 28rpx;
					color: #606266;
				}
				
				.item-value {
					font-size: 28rpx;
					color: #303133;
					
					&.price {
						color: #ff4d4f;
						font-weight: bold;
					}
				}
			}
			
			.intro-content {
				padding: 10rpx 0;
				
				.intro-text {
					font-size: 26rpx;
					color: #606266;
					line-height: 1.8;
					white-space: pre-line;
				}
			}
			
			.facility-content {
				padding: 10rpx 0;
				
				.facility-tags {
					display: flex;
					flex-wrap: wrap;
					gap: 15rpx;
				}
				
				.facility-tag {
					background-color: #e8f4fd;
					color: #1989fa;
					padding: 8rpx 20rpx;
					border-radius: 30rpx;
					font-size: 24rpx;
				}
			}
			
			.booking-form {
				.form-group {
					margin-bottom: 20rpx;
					
					.form-label {
						font-size: 28rpx;
						color: #606266;
						display: block;
						margin-bottom: 10rpx;
					}
					
					.picker-input {
						width: 100%;
						height: 70rpx;
						background-color: #f5f7fa;
						border-radius: 10rpx;
						padding: 0 20rpx;
						font-size: 28rpx;
						color: #303133;
						line-height: 70rpx;
					}
					
					.form-input {
						width: 100%;
						height: 70rpx;
						background-color: #f5f7fa;
						border-radius: 10rpx;
						padding: 0 20rpx;
						font-size: 28rpx;
						color: #303133;
					}
				}
				
				.booking-summary {
					background-color: #f5f7fa;
					border-radius: 10rpx;
					padding: 20rpx;
					margin-top: 20rpx;
					
					.summary-item {
						display: flex;
						justify-content: space-between;
						margin-bottom: 10rpx;
						
						&:last-child {
							margin-bottom: 0;
						}
						
						.summary-label {
							font-size: 28rpx;
							color: #606266;
						}
						
						.summary-value {
							font-size: 28rpx;
							color: #303133;
							
							&.price {
								color: #ff4d4f;
								font-weight: bold;
							}
						}
					}
				}
			}
			
			.booking-section {
				margin-bottom: 0;
				
				.booking-button {
					background: linear-gradient(135deg, #ff4d4f 0%, #ff7a7a 100%);
					padding: 20rpx 0;
					border-radius: 50rpx;
					transition: all 0.3s ease;
					box-shadow: 0 4rpx 12rpx rgba(255, 77, 79, 0.3);
					display: flex;
					justify-content: center;
					align-items: center;
					
					&.disabled {
						background: #ccc;
						box-shadow: none;
						pointer-events: none;
						opacity: 0.7;
					}
					
					&:active:not(.disabled) {
						transform: scale(0.95);
						box-shadow: 0 2rpx 6rpx rgba(255, 77, 79, 0.4);
					}
					
					.booking-text {
						color: #fff;
						font-size: 32rpx;
						font-weight: bold;
					}
				}
			}
		}
	}
	
	// 
	.tips {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		
		.tips-title {
			font-size: 30rpx;
			font-weight: bold;
			color: #303133;
			display: block;
			margin-bottom: 20rpx;
			padding-left: 10rpx;
			border-left: 6rpx solid #1989fa;
		}
		
		.tips-content {
			padding: 10rpx 0;
			
			.tips-item {
				font-size: 26rpx;
				color: #606266;
				display: block;
				margin-bottom: 15rpx;
				line-height: 1.5;
				
				&:last-child {
					margin-bottom: 0;
				}
			}
		}
	}
	
	// 
	.loading-state {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 80rpx 0;
		text-align: center;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		
		.loading-text {
			font-size: 28rpx;
			color: #909399;
		}
	}
	
	// 
	.error-state {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 80rpx 30rpx;
		text-align: center;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		
		.error-text {
			font-size: 30rpx;
			color: #606266;
			display: block;
			margin-bottom: 30rpx;
		}
		
		.retry-btn {
			background: linear-gradient(135deg, #1989fa 0%, #5ac8fa 100%);
			color: #fff;
			border: none;
			border-radius: 50rpx;
			padding: 15rpx 60rpx;
			font-size: 28rpx;
		}
	}
	
	// 
	.bottom-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		display: flex;
		align-items: center;
		justify-content: space-between;
		background-color: #fff;
		padding: 20rpx 30rpx;
		box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.08);
		
		.price-info {
			display: flex;
			align-items: baseline;
			
			.price-symbol {
				font-size: 24rpx;
				color: #ff4d4f;
				margin-right: 2rpx;
			}
			
			.price-number {
				font-size: 40rpx;
				font-weight: bold;
				color: #ff4d4f;
			}
			
			.price-desc {
				font-size: 24rpx;
				color: #909399;
				margin-left: 8rpx;
			}
		}
		
		.buy-button {
			background: linear-gradient(135deg, #ff4d4f 0%, #ff7a7a 100%);
			padding: 20rpx 60rpx;
			border-radius: 50rpx;
			transition: all 0.3s ease;
			box-shadow: 0 4rpx 12rpx rgba(255, 77, 79, 0.3);
			
			&.disabled {
				background: #ccc;
				box-shadow: none;
				pointer-events: none;
				opacity: 0.7;
			}
			
			&:active:not(.disabled) {
				transform: scale(0.95);
				box-shadow: 0 2rpx 6rpx rgba(255, 77, 79, 0.4);
			}
			
			.buy-text {
				color: #fff;
				font-size: 32rpx;
				font-weight: bold;
			}
		}
	}
	
	// 
	.success-content {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 20rpx 0;
		
		.success-icon {
			font-size: 80rpx;
			margin-bottom: 20rpx;
		}
		
		.success-text {
			font-size: 30rpx;
			color: #333;
			margin-bottom: 15rpx;
			text-align: center;
		}
		
		.success-subtext {
			font-size: 26rpx;
			color: #666;
			margin-bottom: 30rpx;
			text-align: center;
		}
		
		.order-info {
			width: 100%;
			padding: 15rpx;
			background-color: #f5f7fa;
			border-radius: 10rpx;
			font-size: 26rpx;
			
			.order-label {
				color: #666;
			}
			
			.order-no {
				color: #007aff;
				font-weight: 500;
				word-break: break-all;
			}
		}
	}
}

// 
@media screen and (min-width: 768px) {
	.hotel-detail {
		max-width: 768rpx;
		margin: 0 auto;
	}
}