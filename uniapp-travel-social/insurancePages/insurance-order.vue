<template>
	<view class="insurance-order">
		<!-- 顶部导航 -->
		<tn-nav-bar fixed :isBack="true" title="保险订单" :bottomShadow="false"></tn-nav-bar>
		
		<!-- 未登录状态 -->
		<view v-if="!token" class="login-wrap">
			<user-login></user-login>
		</view>
		
		<!-- 已登录状态 -->
		<view v-else class="order-content">
			<!-- 订单信息 -->
			<view class="order-info">
				<view class="order-item">
					<text class="label">保险名称：</text>
					<text class="value">{{ insurance.name }}</text>
				</view>
				<view class="order-item">
					<text class="label">保险价格：</text>
					<text class="value price">¥{{ insurance.price }}</text>
				</view>
				<view class="order-item">
					<text class="label">保障时长：</text>
					<text class="value">{{ insurance.duration }}天</text>
				</view>
			</view>
			
			<!-- 时间选择 -->
			<view class="time-select">
				<view class="time-item">
					<text class="label">开始时间：</text>
					<view class="picker-wrap">
						<picker mode="date" :value="startTime" :start="minDate" :end="maxDate" @change="startTimeChange">
							<view class="picker">
								{{ startTime }}
							</view>
						</picker>
					</view>
				</view>
				<view class="time-item">
					<text class="label">结束时间：</text>
					<view class="picker-wrap">
						<picker mode="date" :value="endTime" :start="startTime" :end="maxDate" @change="endTimeChange">
							<view class="picker">
								{{ endTime }}
							</view>
						</picker>
					</view>
				</view>
			</view>
			
			<!-- 底部操作栏 -->
			<view class="order-footer">
				<view class="total-price">
					<text class="label">合计：</text>
					<text class="price">¥{{ insurance.price }}</text>
				</view>
				<view class="submit-btn" @click="submitOrder">
					立即支付
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'InsuranceOrder',
		data() {
			return {
				token: '',
				insuranceId: '',
				insurance: {},
				startTime: '',
				endTime: '',
				minDate: '',
				maxDate: ''
			}
		},
		onLoad(options) {
			this.token = uni.getStorageSync('token')
			this.insuranceId = options.id
			this.initDate()
			this.getInsuranceDetail()
		},
		methods: {
			// 初始化日期
			initDate() {
				const today = new Date()
				const endDate = new Date()
				endDate.setFullYear(endDate.getFullYear() + 1)
				
				this.minDate = this.formatDate(today)
				this.maxDate = this.formatDate(endDate)
				this.startTime = this.minDate
				
				// 结束时间默认为开始时间加上保险时长
				const defaultEndDate = new Date(today)
				defaultEndDate.setDate(defaultEndDate.getDate() + (this.insurance.duration || 1))
				this.endTime = this.formatDate(defaultEndDate)
			},
			
			// 格式化日期
			formatDate(date) {
				const year = date.getFullYear()
				const month = (date.getMonth() + 1).toString().padStart(2, '0')
				const day = date.getDate().toString().padStart(2, '0')
				return `${year}-${month}-${day}`
			},
			
			// 获取保险详情
			async getInsuranceDetail() {
				try {
					const { data } = await uni.$http.get(`/insurance/detail/${this.insuranceId}`)
					if (data.code === 1) {
						this.insurance = data.data
						// 重新初始化结束时间，确保与保险时长匹配
						const startDate = new Date(this.startTime)
						const defaultEndDate = new Date(startDate)
						defaultEndDate.setDate(defaultEndDate.getDate() + this.insurance.duration)
						this.endTime = this.formatDate(defaultEndDate)
					} else {
						uni.$showMsg(data.msg)
					}
				} catch (error) {
					console.error('获取保险详情失败：', error)
					uni.$showMsg('获取保险详情失败')
				}
			},
			
			// 开始时间变化
			startTimeChange(e) {
				this.startTime = e.detail.value
				
				// 结束时间不能早于开始时间，且需匹配保险时长
				const startDate = new Date(this.startTime)
				const newEndDate = new Date(startDate)
				newEndDate.setDate(newEndDate.getDate() + this.insurance.duration)
				this.endTime = this.formatDate(newEndDate)
			},
			
			// 结束时间变化
			endTimeChange(e) {
				this.endTime = e.detail.value
			},
			
			// 提交订单
			async submitOrder() {
				try {
					// 验证时间
					if (this.endTime <= this.startTime) {
						uni.$showMsg('结束时间必须晚于开始时间')
						return
					}
					
					uni.showModal({
						title: '确认订单',
						content: `确认购买${this.insurance.name}，开始时间：${this.startTime}，结束时间：${this.endTime}`,
						confirmText: '确认支付',
						cancelText: '取消',
						success: async (res) => {
							if (res.confirm) {
								const userId = uni.getStorageSync('userId') || 0
								const { data } = await uni.$http.post('/insurance/buy', {
									userId,
									insuranceId: this.insuranceId,
									startTime: new Date(this.startTime),
									endTime: new Date(this.endTime)
								})
								
								if (data.code === 1) {
									uni.$showMsg('购买成功')
									// 跳转到我的保险列表
									uni.navigateTo({
										url: '/insurancePages/insurance-list?tab=1'
									})
								} else {
									uni.$showMsg(data.msg)
								}
							}
						}
					})
				} catch (error) {
					console.error('提交订单失败：', error)
					uni.$showMsg('提交订单失败')
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.insurance-order {
		padding-top: 100rpx;
		padding-bottom: 150rpx;
		background-color: #f8f9fa;
		min-height: 100vh;
	}
	
	.login-wrap {
		padding: 50rpx 30rpx;
	}
	
	.order-content {
		padding: 0 30rpx;
	}
	
	.order-info {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		margin-bottom: 25rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
	}
	
	.order-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
		
		&:last-child {
			margin-bottom: 0;
		}
	}
	
	.label {
		font-size: 28rpx;
		color: #606266;
	}
	
	.value {
		font-size: 28rpx;
		color: #303133;
		
		&.price {
			color: #ff4d4f;
			font-weight: bold;
			font-size: 32rpx;
		}
	}
	
	.time-select {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		margin-bottom: 25rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
	}
	
	.time-item {
		display: flex;
		align-items: center;
		margin-bottom: 20rpx;
		
		&:last-child {
			margin-bottom: 0;
		}
	}
	
	.picker-wrap {
		flex: 1;
		margin-left: 20rpx;
	}
	
	.picker {
		font-size: 28rpx;
		color: #303133;
		text-align: right;
		padding: 15rpx 0;
	}
	
	.order-footer {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: #fff;
		box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.08);
		padding: 20rpx 30rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	
	.total-price {
		display: flex;
		align-items: baseline;
	}
	
	.total-price .price {
		font-size: 36rpx;
		color: #ff4d4f;
		font-weight: bold;
		margin-left: 8rpx;
	}
	
	.submit-btn {
		padding: 20rpx 60rpx;
		background: linear-gradient(135deg, #1989fa 0%, #5ac8fa 100%);
		color: #fff;
		font-size: 28rpx;
		font-weight: bold;
		border-radius: 50rpx;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
		transition: all 0.3s ease;
	}
	
	.submit-btn:active {
		transform: scale(0.95);
		box-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.2);
	}
</style>