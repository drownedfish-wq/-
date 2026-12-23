<template>
	<view class="ticket-detail">
		<!-- 顶部导航 -->
		<tn-nav-bar fixed :isBack="true" title="车票详情"></tn-nav-bar>
		
		<!-- 路线信息卡片 -->
		<view class="route-card tn-margin">
			<view class="route-info">
				<view class="route-stations">
					<view class="station-item">
						<text class="station-name">{{routeInfo.from}}</text>
						<view class="station-icon"></view>
					</view>
					<view class="route-line">
						<text class="travel-time">{{ticketInfo.duration || '2小时15分钟'}}</text>
					</view>
					<view class="station-item">
						<text class="station-name">{{routeInfo.to}}</text>
						<view class="station-icon"></view>
					</view>
				</view>
				<text class="travel-date">{{routeInfo.date}}</text>
			</view>
		</view>
		
		<!-- 车票基本信息 -->
		<view class="ticket-info-card tn-margin">
			<view class="ticket-header">
				<text class="ticket-type">{{ticketInfo.type}}</text>
				<text class="ticket-tag">{{ticketInfo.tag || '准点'}}</text>
			</view>
			
			<view class="ticket-schedule">
				<view class="schedule-item">
					<text class="time">{{ticketInfo.departureTime}}</text>
					<text class="station">{{ticketInfo.departureStation}}</text>
				</view>
				<view class="schedule-line">
					<view class="line-dot"></view>
					<view class="line-bar"></view>
					<view class="line-dot"></view>
				</view>
				<view class="schedule-item">
					<text class="time">{{ticketInfo.arrivalTime}}</text>
					<text class="station">{{ticketInfo.arrivalStation}}</text>
				</view>
			</view>
		</view>
		
		<!-- 车票详情信息 -->
		<view class="ticket-details tn-margin">
			<view class="detail-section">
				<text class="section-title">车次信息</text>
				<view class="detail-item">
					<text class="item-label">车次类型</text>
					<text class="item-value">{{ticketInfo.type}}</text>
				</view>
				<view class="detail-item">
					<text class="item-label">车次状态</text>
					<text class="item-value">{{ticketInfo.tag || '准点'}}</text>
				</view>
			</view>
			
			<view class="detail-section">
				<text class="section-title">票价信息</text>
				<view class="detail-item">
					<text class="item-label">票价</text>
					<text class="item-value price">¥{{ticketInfo.price}}</text>
				</view>
				<view class="detail-item">
					<text class="item-label">座位类型</text>
					<text class="item-value">{{ticketInfo.seatType || '二等座'}}</text>
				</view>
				<view class="detail-item">
					<text class="item-label">剩余座位</text>
					<text class="item-value">{{ticketInfo.remainingSeats || 0}}张</text>
				</view>
				<view class="detail-item">
					<text class="item-label">票价类型</text>
					<text class="item-value">{{ticketInfo.fareType || '成人票'}}</text>
				</view>
			</view>
			
			<view class="detail-section">
				<text class="section-title">退改签政策</text>
				<view class="policy-content">
					<text class="policy-item">• 开车前15天（不含）以上退票的，不收取退票费</text>
					<text class="policy-item">• 开车前48小时以上、不足15天的，按票价5%计</text>
					<text class="policy-item">• 开车前24小时以上、不足48小时的，按票价10%计</text>
					<text class="policy-item">• 开车前不足24小时的，按票价20%计</text>
				</view>
			</view>
			
			<!-- 详情页中间预订按钮 -->
			<view class="detail-section booking-section">
				<view class="booking-button" @click="bookTicket">
					<text class="booking-text">立即预订</text>
				</view>
			</view>
		</view>
		
		<!-- 温馨提示 -->
		<view class="tips tn-margin">
			<text class="tips-title">温馨提示</text>
			<view class="tips-content">
				<text class="tips-item">• 请提前30分钟到达车站，以免误车</text>
				<text class="tips-item">• 请携带有效身份证件原件进站乘车</text>
				<text class="tips-item">• 儿童票需与成人票一同购买</text>
			</view>
		</view>
		
		<!-- 底部预订按钮 -->
		<view class="bottom-bar">
			<view class="price-info">
				<text class="price-symbol">¥</text>
				<text class="price-number">{{ticketInfo.price}}</text>
				<text class="price-desc">起</text>
			</view>
			<view class="buy-button" @click="bookTicket">
				<text class="buy-text">立即预订</text>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			// 路线信息
			routeInfo: {
				from: '',
				to: '',
				date: ''
			},
			// 车票信息
		ticketInfo: {
				type: '',
				departureTime: '',
				arrivalTime: '',
				departureStation: '',
				arrivalStation: '',
				duration: '',
				price: '',
				seatType: '',
				remainingSeats: 0,
				fareType: '',
				tag: '准点',
				remark: ''
			}
		};
	},
	
	onLoad(options) {
		// 从URL参数中获取路线信息和车票信息
		this.routeInfo = {
			from: decodeURIComponent(options.from || ''),
			to: decodeURIComponent(options.to || ''),
			date: decodeURIComponent(options.date || '')
		};
		
		// 从URL参数中获取车票信息
		this.ticketInfo = {
			id: decodeURIComponent(options.id || ''),
			type: decodeURIComponent(options.type || ''),
			departureTime: decodeURIComponent(options.departureTime || ''),
			arrivalTime: decodeURIComponent(options.arrivalTime || ''),
			departureStation: `${this.routeInfo.from}站`,
			arrivalStation: `${this.routeInfo.to}站`,
			price: decodeURIComponent(options.price || '0'),
			// 可以根据出发和到达时间计算时长
			duration: this.calculateDuration(options.departureTime, options.arrivalTime)
		};
		
		// 可以在这里调用API获取更详细的车票信息
		this.loadTicketDetail();
	},
	
	methods: {
		// 计算行程时长
		calculateDuration(departureTime, arrivalTime) {
			if (!departureTime || !arrivalTime) return '2小时15分钟';
			
			// 解析时间
			const [depHour, depMin] = departureTime.split(':').map(Number);
			const [arrHour, arrMin] = arrivalTime.split(':').map(Number);
			
			// 计算总分钟数
			const depTotal = depHour * 60 + depMin;
			const arrTotal = arrHour * 60 + arrMin;
			const diff = arrTotal - depTotal;
			
			// 转换为小时和分钟
			const hours = Math.floor(diff / 60);
			const minutes = diff % 60;
			
			return `${hours}小时${minutes}分钟`;
		},
		
		// 加载车票详细信息
		loadTicketDetail() {
			// 这里可以调用API获取更详细的车票信息
			// 例如：
			/*
			uni.$http.get('/fare/getFareDetail', {
				fareId: this.ticketInfo.id
			}).then((res) => {
				if (res.data && res.data.code === 1) {
					// 更新车票详情信息
					this.ticketInfo = {
						...this.ticketInfo,
						...res.data.data
					};
				}
			}).catch((err) => {
				console.error('获取车票详情失败:', err);
			});
			*/
		},
		
		// 预订车票
			bookTicket() {
				// 检查用户是否已登录
				const token = uni.getStorageSync('token');
				const currentUser = uni.getStorageSync('currentUser') || uni.$currentUser;
				
				if (!token || !currentUser) {
					// 用户未登录，跳转到登录页面
					uni.showModal({
						title: '请先登录',
						content: '预订车票需要先登录账号，是否立即登录？',
						confirmText: '立即登录',
						cancelText: '取消',
						success: (res) => {
							if (res.confirm) {
								// 跳转到登录页面，并设置登录成功后返回当前页面
								uni.navigateTo({
									url: '/homePages/login/login?index=1'
								});
							}
						}
					});
					return;
				}
				
				// 用户已登录，创建订单
				uni.showLoading({
					title: '创建订单中...',
					mask: true
				});
				
				// 构建订单数据
				const orderData = {
					userId: currentUser.userId || 1, // 使用当前用户ID
					fareId: this.ticketInfo.id || 1 // 使用车票ID
				};
				
				// 调用API创建订单
				uni.$http.post('/fareOrder/createOrder', orderData).then((res) => {
					uni.hideLoading();
					
					if (res.data && res.data.code === 1) {
						// 订单创建成功，跳转到订单列表页面
						uni.showToast({
							title: '订单创建成功',
							icon: 'success'
						});
						
						// 延迟跳转到订单列表页面
						setTimeout(() => {
							uni.navigateTo({
								url: '/ticketPages/ticket-order'
							});
						}, 1500);
					} else {
						console.error('创建订单失败:', res.data ? res.data.msg : '未知错误');
						uni.$showMsg(res.data ? res.data.msg : '创建订单失败');
					}
				}).catch((err) => {
					uni.hideLoading();
					console.error('创建订单请求失败:', err);
					uni.$showMsg('网络请求失败');
				});
			}
	}
};
</script>

<style lang="scss" scoped>
.ticket-detail {
	padding-top: 100rpx;
	padding-bottom: 150rpx; // 为底部按钮留出空间
	background-color: #f8f9fa;
	min-height: 100vh;
	
	// 路线信息卡片
	.route-card {
		background: linear-gradient(135deg, #1989fa 0%, #5ac8fa 100%);
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 8rpx 24rpx rgba(25, 137, 250, 0.3);
		transition: all 0.3s ease;
		
		.route-info {
			.route-stations {
				display: flex;
				align-items: center;
				justify-content: space-between;
				margin-bottom: 20rpx;
				
				.station-item {
					text-align: center;
					flex: 1;
					
					.station-name {
						color: #fff;
						font-size: 40rpx;
						font-weight: bold;
						display: block;
						margin-bottom: 10rpx;
					}
					
					.station-icon {
						width: 24rpx;
						height: 24rpx;
						background-color: #fff;
						border-radius: 50%;
						margin: 0 auto;
					}
				}
				
				.route-line {
					flex: 1.5;
					display: flex;
					align-items: center;
					justify-content: center;
					padding: 0 10rpx;
					position: relative;
					
					&::before {
						content: '';
						position: absolute;
						top: 50%;
						left: 10rpx;
						right: 10rpx;
						height: 2rpx;
						background-color: rgba(255, 255, 255, 0.6);
						z-index: 0;
					}
					
					.travel-time {
						color: #fff;
						font-size: 24rpx;
						background-color: rgba(255, 255, 255, 0.2);
						padding: 8rpx 20rpx;
						border-radius: 15rpx;
						position: relative;
						z-index: 1;
					}
				}
			}
			
			.travel-date {
				color: rgba(255, 255, 255, 0.9);
				font-size: 28rpx;
				text-align: center;
				display: block;
			}
		}
	}
	
	// 车票基本信息
	.ticket-info-card {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		
		.ticket-header {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 25rpx;
			
			.ticket-type {
				font-size: 32rpx;
				font-weight: bold;
				color: #303133;
			}
			
			.ticket-tag {
				font-size: 22rpx;
				color: #1989fa;
				background-color: #e8f4fd;
				padding: 4rpx 16rpx;
				border-radius: 10rpx;
			}
		}
		
		.ticket-schedule {
			display: flex;
			align-items: center;
			
			.schedule-item {
				flex: 1;
				text-align: center;
				
				.time {
					font-size: 36rpx;
					font-weight: bold;
					color: #303133;
					display: block;
					margin-bottom: 8rpx;
				}
				
				.station {
					font-size: 28rpx;
					color: #606266;
				}
			}
			
			.schedule-line {
				flex: 1.5;
				display: flex;
				align-items: center;
				justify-content: center;
				padding: 0 10rpx;
				
				.line-dot {
					width: 16rpx;
					height: 16rpx;
					background-color: #1989fa;
					border-radius: 50%;
				}
				
				.line-bar {
					flex: 1;
					height: 2rpx;
					background-color: #e0e0e0;
					margin: 0 8rpx;
				}
			}
		}
	}
	
	// 车票详情信息
	.ticket-details {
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
			
			.policy-content {
				padding: 10rpx 0;
				
				.policy-item {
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
					
					&:active {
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
	
	// 温馨提示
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
	
	// 底部预订按钮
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
			
			&:active {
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
}

// 响应式设计
@media screen and (min-width: 768px) {
	.ticket-detail {
		max-width: 768rpx;
		margin: 0 auto;
	}
}
</style>