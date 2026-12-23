<template>
	<view class="ticket-order">
		<!-- 顶部导航 -->
		<tn-nav-bar fixed :isBack="true" title="我的车票订单"></tn-nav-bar>
		
		<!-- 订单状态筛选 -->
		<view class="order-tabs">
			<view 
				class="tab-item" 
				v-for="tab in orderTabs" 
				:key="tab.value"
				:class="{ active: activeTab === tab.value }"
				@click="switchTab(tab.value)"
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
					<view class="order-status" :class="{
				'status-unpaid': order.status === 0,
				'status-paid': order.status === 1,
				'status-canceled': order.status === 2
			}">
				{{ getStatusText(order.status) }}
			</view>
				</view>
				
				<!-- 车票信息 -->
				<view class="ticket-info">
					<view class="route-info">
						<text class="city from-city">{{ order.departureCity }}</text>
						<view class="route-line">
							<view class="line"></view>
							<text class="train-number">{{ order.trainNumber }}</text>
						</view>
						<text class="city to-city">{{ order.arrivalCity }}</text>
					</view>
					
					<view class="time-info">
						<text class="time">{{ formatTime(order.departureTime) }}</text>
						<text class="duration">时长 {{ calculateDuration(order.departureTime, order.arrivalTime) }}</text>
						<text class="time">{{ formatTime(order.arrivalTime) }}</text>
					</view>
					
					<view class="ticket-details">
						<text class="detail-item">座位类型: {{ order.seatType }}</text>
						<text class="detail-item">票价类型: {{ order.fareType }}</text>
						<text class="detail-item">剩余座位: {{ order.remainingSeats }}张</text>
					</view>
				</view>
				
				<!-- 订单底部 -->
				<view class="order-footer">
					<view class="price-info">
						<text class="price-label">总价:</text>
						<text class="price">¥{{ order.price }}</text>
					</view>
					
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
				<text class="empty-subtext">快去预订车票吧</text>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			// 订单状态筛选 tabs
			orderTabs: [
				{ label: '全部', value: -1 },
				{ label: '未支付', value: 0 },
				{ label: '已支付', value: 1 },
				{ label: '已取消', value: 2 }
			],
			activeTab: -1, // 当前选中的tab，-1表示全部
			orders: [], // 订单列表
			loading: false // 加载状态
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
		// 切换订单状态tab
		switchTab(tabValue) {
			this.activeTab = tabValue;
		},
		
		// 获取订单列表
		loadOrders() {
			this.loading = true;
			
			// 调用后端API获取订单列表
			uni.$http.get('/fareOrder/getOrdersByUserId', {
				userId: uni.getStorageSync('userId') || 0
			}).then((res) => {
				this.loading = false;
				if (res.data && res.data.code === 1) {
					this.orders = res.data.data || [];
				} else {
					uni.$showMsg(res.data?.msg || '获取订单失败');
				}
			}).catch((err) => {
				this.loading = false;
				console.error('获取订单失败:', err);
				uni.$showMsg('网络请求失败');
			});
		},
		
		// 取消订单（已修复参数：orderId改为id）
		cancelOrder(orderId) {
			uni.showModal({
				title: '取消订单',
				content: '确定要取消该订单吗？',
				confirmText: '确定',
				cancelText: '取消',
				success: (res) => {
					if (res.confirm) {
						// 调用后端API取消订单：参数键名改为id
						uni.$http.post('/fareOrder/cancelOrder', {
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
		
		// 支付订单（已修复参数：orderId改为id）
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
							// 调用后端API完成支付：参数键名改为id
							uni.$http.post('/fareOrder/payOrder', {
								id: orderId
							}).then((res) => {
								uni.hideLoading();
								if (res.data && res.data.code === 1) {
									uni.showToast({
										title: '支付成功',
										icon: 'success'
									});
									// 延迟跳转到我的车票页面
									setTimeout(() => {
										uni.navigateTo({
											url: '/ticketPages/ticket-order'
										});
									}, 1500);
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
		
		// 查看订单详情
		viewOrderDetail(orderId) {
			uni.navigateTo({
				url: `/ticketPages/ticket-order-detail?orderId=${orderId}`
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
		
		// 格式化时间
		formatTime(dateTime) {
			if (!dateTime) return '';
			const date = new Date(dateTime);
			const hours = String(date.getHours()).padStart(2, '0');
			const minutes = String(date.getMinutes()).padStart(2, '0');
			return `${hours}:${minutes}`;
		},
		
		// 计算时长
		calculateDuration(depTime, arrTime) {
			if (!depTime || !arrTime) return '0小时0分钟';
			const dep = new Date(depTime);
			const arr = new Date(arrTime);
			const diff = arr - dep;
			const hours = Math.floor(diff / (1000 * 60 * 60));
			const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
			return `${hours}小时${minutes}分钟`;
		}
	}
};
</script>

<style lang="scss" scoped>
.ticket-order {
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

/* 车票信息 */
.ticket-info {
	margin-bottom: 25rpx;
	
	.route-info {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 20rpx;
		
		.city {
			font-size: 36rpx;
			font-weight: bold;
			color: #303133;
			min-width: 120rpx;
		}
		
		.from-city {
			text-align: right;
		}
		
		.to-city {
			text-align: left;
		}
		
		.route-line {
			flex: 1;
			display: flex;
			align-items: center;
			justify-content: center;
			position: relative;
			padding: 0 20rpx;
			
			.line {
				position: absolute;
				top: 50%;
				left: 20rpx;
				right: 20rpx;
				height: 2rpx;
				background-color: #e0e0e0;
			}
			
			.train-number {
				font-size: 28rpx;
				color: #1989fa;
				background-color: #e8f4fd;
				padding: 8rpx 20rpx;
				border-radius: 15rpx;
				position: relative;
				z-index: 1;
			}
		}
	}
	
	.time-info {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
		
		.time {
			font-size: 32rpx;
			font-weight: bold;
			color: #303133;
		}
		
		.duration {
			font-size: 24rpx;
			color: #909399;
		}
	}
	
	.ticket-details {
		display: flex;
		justify-content: space-between;
		background-color: #f8f9fa;
		padding: 20rpx;
		border-radius: 10rpx;
		font-size: 24rpx;
		
		.detail-item {
			color: #606266;
			white-space: nowrap;
			overflow: hidden;
			text-overflow: ellipsis;
		}
	}
}

/* 订单底部 */
.order-footer {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding-top: 20rpx;
	border-top: 2rpx solid #f0f0f0;
	
	.price-info {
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
		
		.detail-btn {
			color: #1989fa;
			background-color: #e8f4fd;
			border: 2rpx solid #91d5ff;
		}
		
		.canceled-btn {
			color: #909399;
			background-color: #f5f7fa;
			border: 2rpx solid #d9d9d9;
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