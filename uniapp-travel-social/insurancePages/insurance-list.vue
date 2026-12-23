<template>
	<view class="insurance-list">
		<!-- 顶部导航 - 仿酒店订单的fixed导航栏 -->
		<tn-nav-bar fixed :isBack="true" title="保险列表" :bottomShadow="false"></tn-nav-bar>
		
		<!-- 未登录状态 -->
		<view v-if="!token" class="login-wrap">
			<user-login></user-login>
		</view>
		
		<!-- 已登录状态 -->
		<view v-else>
			<!-- 保险分类筛选Tabs - 仿酒店订单的tab样式 -->
			<view class="order-tabs">
				<view 
					class="tab-item" 
					v-for="tab in insuranceTabs" 
					:key="tab.value"
					:class="{ active: activeTab === tab.value }"
					@click="switchTab(tab.value)"
				>
					<text class="tab-text">{{ tab.label }}</text>
				</view>
			</view>
			
			<!-- 保险列表区域 - 仿酒店订单的列表布局 -->
			<view class="order-list">
				<!-- 保险卡片 - 仿酒店订单卡片样式 -->
				<view 
				class="order-card" 
				v-for="(insurance, index) in filteredInsurances" 
				:key="index"
				@click="viewInsuranceDetail(insurance.insuranceId || insurance.id)"
			>
					<!-- 保险卡片头部 -->
					<view class="order-header">
						<view class="order-info">
							<text class="order-id">{{ insurance.name }}</text>
							<text class="order-time" v-if="activeTab === 1">
								订单编号: {{ insurance.orderId || '暂无编号' }} | 购买时间: {{ formatDate(insurance.createTime) }}
							</text>
							<text class="order-time" v-else>
								编号: {{ insurance.id || '暂无编号' }}
							</text>
						</view>
						<view class="order-status" :class="{
				'status-unpaid': (activeTab === 0 && insurance.status === 0) || (activeTab === 1 && insurance.status === 0),
				'status-paid': activeTab === 1 && insurance.status === 1,
				'status-canceled': (activeTab === 0 && insurance.status !== 0) || (activeTab === 1 && insurance.status === 2)
			}">
				{{ activeTab === 0 ? (insurance.status === 0 ? '有效' : '无效') : getOrderStatusText(insurance.status) }}
			</view>
					</view>
					
					<!-- 保险详情信息 -->
					<view class="hotel-info">
						<view class="hotel-base">
							<text class="hotel-address">价格：¥{{ insurance.price || 0 }}</text>
							<text class="hotel-phone" v-if="activeTab === 1">
								保障时间：{{ formatDate(insurance.startTime) }} 至 {{ formatDate(insurance.endTime) }}
							</text>
							<text class="hotel-phone" v-else>
								保障时长：{{ insurance.duration || 0 }}天
							</text>
						</view>
						
						<view class="check-info">
							<view class="check-item" v-if="insurance.coverage">
								<text class="check-label">保障范围:</text>
								<text class="check-value">{{ insurance.coverage }}</text>
							</view>
							<view class="check-item" v-if="insurance.type">
								<text class="check-label">保险类型:</text>
								<text class="check-value">{{ insurance.type }}</text>
							</view>
							<view class="check-item" v-if="activeTab === 1 && insurance.totalPrice">
								<text class="check-label">订单总价:</text>
								<text class="check-value">¥{{ insurance.totalPrice }}</text>
							</view>
						</view>
					</view>
					
					<!-- 保险卡片底部 -->
					<view class="order-footer">
						<view class="price-info">
							<text class="price-label">参考价:</text>
							<text class="price">¥{{ insurance.price || insurance.totalPrice || 0 }}</text>
						</view>
						
						<view class="order-actions">
							<view v-if="activeTab === 0" class="action-buttons">
								<view class="action-btn pay-btn" @click="buyInsurance(insurance.id)">
									立即购买
								</view>
							</view>
							<view v-else-if="activeTab === 1" class="action-buttons">
								<view 
									class="action-btn pay-btn" 
									v-if="insurance.status === 0"
									@click="cancelOrder(insurance.orderId)"
								>
									取消订单
								</view>
							</view>
						</view>
					</view>
				</view>
				
				<!-- 空状态 -->
				<view v-if="filteredInsurances.length === 0" class="empty-state">
					<view class="empty-icon"></view>
					<text class="empty-text">
						{{ activeTab === 0 ? '暂无可购买的保险' : '暂无已购买的保险' }}
					</text>
					<text class="empty-subtext">
						{{ activeTab === 0 ? '快去挑选合适的保险吧' : '快去购买第一份保险吧' }}
					</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'InsuranceList',
		data() {
			return {
				token: '',
				activeTab: 0,
				insuranceTabs: [
					{ label: '保险购买', value: 0 },
					{ label: '我的保险', value: 1 }
				],
				insuranceList: [],
				myInsuranceOrders: [],
				insuranceMap: {}
			}
		},
		created() {
		this.token = uni.getStorageSync('token')
		if (this.token) {
			this.getInsuranceList()
			this.getMyInsuranceOrders()
		}
	},
	onShow() {
		// 每次页面显示时重新获取URL参数，确保Tab状态正确
		this.token = uni.getStorageSync('token')
		const pages = getCurrentPages()
		const currentPage = pages[pages.length - 1]
		const options = currentPage.options || {}
		
		// 根据入口类型设置不同的显示逻辑
		if (options && options.tab !== undefined) {
			this.activeTab = parseInt(options.tab)
			// 如果是从我的保险进入，只显示我的保险Tab
			if (this.activeTab === 1) {
				this.insuranceTabs = [{ label: '我的保险', value: 1 }]
			} 
			// 如果是从保险购买进入，只显示保险购买Tab
			else {
				this.insuranceTabs = [{ label: '保险购买', value: 0 }]
			}
		}
		
		// 每次显示时刷新数据
		if (this.token) {
			this.getMyInsuranceOrders()
		}
	},
		computed: {
			filteredInsurances() {
				if (this.activeTab === 0) {
					return this.insuranceList
				} else {
					return this.myInsuranceOrders.map(order => {
						const insurance = this.insuranceMap[order.insuranceId] || {}
						return {
							...insurance,
							...order,
							orderId: order.id,
							insuranceId: order.insuranceId
						}
					})
				}
			}
		},
		methods: {
			switchTab(tabValue) {
				this.activeTab = tabValue
				if (tabValue === 1 && this.token) {
					this.getMyInsuranceOrders()
				}
			},
			
			formatDate(dateStr) {
				if (!dateStr) return '暂无'
				const date = new Date(dateStr)
				if (isNaN(date.getTime())) return '暂无'
				return `${date.getFullYear()}-${(date.getMonth()+1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
			},
			
			async getInsuranceList() {
				try {
					const { data } = await uni.$http.get('/insurance/list')
					if (data.code === 1) {
						this.insuranceList = data.data
						this.insuranceMap = data.data.reduce((map, item) => {
							map[item.id] = item
							return map
						}, {})
					} else {
						uni.$showMsg(data.msg)
					}
				} catch (error) {
					console.error('获取保险列表失败：', error)
					uni.$showMsg('获取保险列表失败')
				}
			},
			
			async getMyInsuranceOrders() {
				try {
					const userId = uni.getStorageSync('userId') || 0
					if (!userId) {
						uni.$showMsg('请先登录')
						return
					}
					const { data } = await uni.$http.get('/insurance/order/list', {
						userId: userId
					})
					if (data.code === 1) {
						this.myInsuranceOrders = data.data
					} else {
						uni.$showMsg(data.msg)
						this.myInsuranceOrders = []
					}
				} catch (error) {
					console.error('获取我的保险订单失败：', error)
					uni.$showMsg('获取我的保险订单失败')
					this.myInsuranceOrders = []
				}
			},
			
			viewInsuranceDetail(id) {
				uni.navigateTo({
					url: `/insurancePages/insurance-detail?id=${id}`
				})
			},
			
			viewOrderDetail(orderId) {
				if (!orderId) return
				uni.navigateTo({
					url: `/insurancePages/order-detail?id=${orderId}`
				})
			},
			
			async buyInsurance(insuranceId) {
				try {
					const userId = uni.getStorageSync('userId') || 0
					if (!userId) {
						uni.$showMsg('请先登录')
						return
					}
					const insurance = this.insuranceMap[insuranceId]
					if (!insurance) {
						uni.$showMsg('保险信息不存在')
						return
					}
					
					uni.showModal({
						title: '购买保险',
						content: `确定要购买【${insurance.name}】吗？价格：¥${insurance.price}`,
						confirmText: '确定',
						cancelText: '取消',
						success: async (res) => {
							if (res.confirm) {
								const startTime = new Date()
								const endTime = new Date()
								endTime.setDate(startTime.getDate() + (insurance.duration || 1))
								
								const { data } = await uni.$http.post('/insurance/buy', {
									userId: userId,
									insuranceId: insuranceId,
									startTime: startTime.toISOString(),
									endTime: endTime.toISOString()
								})
								if (data.code === 1) {
									uni.$showMsg('购买成功')
									this.getMyInsuranceOrders()
								} else {
									uni.$showMsg(data.msg)
								}
							}
						}
					})
				} catch (error) {
					console.error('购买保险失败：', error)
					uni.$showMsg('购买保险失败')
				}
			},
			
			// 修复核心：重新整理括号层级，解决语法错误
			async cancelOrder(orderId) {
				try {
					uni.showModal({
						title: '取消订单',
						content: '确定要取消该订单吗？',
						confirmText: '确定',
						cancelText: '取消',
						success: async (res) => {
							if (res.confirm) {
								const { data } = await uni.$http.post('/insurance/order/updateStatus', {
									id: orderId,
									status: 2
								})
								if (data.code === 1) {
									uni.$showMsg('订单已取消')
									this.getMyInsuranceOrders()
								} else {
									uni.$showMsg(data.msg)
								}
							}
						}
					})
				} catch (error) {
					console.error('取消订单失败：', error)
					uni.$showMsg('取消订单失败')
				}
			},
			
			getTabStatusClass(item) {
				if (this.activeTab === 0) {
					return item.status === 0 ? 'status-unpaid' : 'status-canceled'
				} else {
					const classMap = {
						0: 'status-unpaid',
						1: 'status-paid',
						2: 'status-canceled'
					}
					return classMap[item.status] || 'status-canceled'
				}
			},
			
			getOrderStatusText(status) {
				const statusMap = {
					0: '待支付',
					1: '已支付',
					2: '已取消',
					3: '已过期'
				}
				return statusMap[status] || '未知状态'
			}
		}
	}
</script>

<style lang="scss" scoped>
.insurance-list {
	padding-top: 100rpx;
	padding-bottom: 50rpx;
	background-color: #f8f9fa;
	min-height: 100vh;
	
	.login-wrap {
		padding: 50rpx 30rpx;
	}
}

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

.order-list {
	padding: 0 30rpx;
}

.order-card {
	background-color: #fff;
	border-radius: 20rpx;
	padding: 30rpx;
	margin-bottom: 25rpx;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
	transition: all 0.3s ease;
	cursor: pointer;
	&:active {
		transform: scale(0.98);
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
	}
}

.order-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 25rpx;
	padding-bottom: 20rpx;
	border-bottom: 2rpx solid #f0f0f0;
	
	.order-info {
		.order-id {
			font-size: 32rpx;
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

.hotel-info {
	margin-bottom: 25rpx;
	
	.hotel-base {
		margin-bottom: 20rpx;
		
		.hotel-address {
			font-size: 26rpx;
			color: #606266;
			display: block;
			margin-bottom: 8rpx;
		}
		
		.hotel-phone {
			font-size: 24rpx;
			color: #909399;
			display: block;
		}
	}
	
	.check-info {
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
		margin-bottom: 20rpx;
		padding: 20rpx;
		background-color: #f8f9fa;
		border-radius: 10rpx;
		
		.check-item {
			flex: 1;
			min-width: 180rpx;
			display: flex;
			flex-direction: column;
			
			.check-label {
				font-size: 24rpx;
				color: #909399;
				margin-bottom: 4rpx;
			}
			
			.check-value {
				font-size: 26rpx;
				color: #303133;
				font-weight: 500;
			}
		}
	}
}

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
	
	.order-actions {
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
		}
	}
}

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