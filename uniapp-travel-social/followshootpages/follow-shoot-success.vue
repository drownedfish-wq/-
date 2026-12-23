<template>
	<view class="follow-shoot-success">
		<!-- 顶部导航栏 -->
		<tn-nav-bar fixed title="预约成功" :isBack="true" :bg-color="'#7b68ee'" :title-color="'#fff'"></tn-nav-bar>
		
		<!-- 成功提示 -->
		<view class="success-info tn-margin tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center">
			<view class="success-icon tn-icon-check-circle tn-text-5xl tn-color-green tn-margin-top"></view>
			<view class="success-title tn-text-2xl tn-text-bold tn-color-black tn-margin-top">
				预约成功
			</view>
			<view class="success-desc tn-text-lg tn-color-grey tn-margin-top-sm">
				摄影师已锁定，我们会在拍摄前与您联系
			</view>
		</view>
		
		<!-- 订单信息 -->
		<view class="order-info tn-margin">
			<view class="section-title tn-text-bold tn-text-lg tn-color-black">
				订单信息
			</view>
			
			<view class="info-list tn-margin-top">
				<view class="info-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
					<view class="info-label tn-text-lg tn-color-grey">
						订单编号
					</view>
					<view class="info-value tn-text-lg tn-color-black">
						{{ orderId }}
					</view>
				</view>
				
				<view class="info-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
					<view class="info-label tn-text-lg tn-color-grey">
						拍摄日期
					</view>
					<view class="info-value tn-text-lg tn-color-black">
						{{ orderData.date }}
					</view>
				</view>
				
				<view class="info-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
					<view class="info-label tn-text-lg tn-color-grey">
						拍摄时间
					</view>
					<view class="info-value tn-text-lg tn-color-black">
						{{ orderData.time }}
					</view>
				</view>
				
				<view class="info-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
					<view class="info-label tn-text-lg tn-color-grey">
						拍摄地点
					</view>
					<view class="info-value tn-text-lg tn-color-black">
						{{ orderData.location }}
					</view>
				</view>
				
				<view class="info-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
					<view class="info-label tn-text-lg tn-color-grey">
						服务套餐
					</view>
					<view class="info-value tn-text-lg tn-color-black">
						{{ getPackageName(orderData.packageId) }}
					</view>
				</view>
				
				<view class="info-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
					<view class="info-label tn-text-lg tn-color-grey">
						支付状态
					</view>
					<view class="info-value tn-text-lg tn-color-green">
						已支付
					</view>
				</view>
			</view>
		</view>
		
		<!-- 服务说明 -->
		<view class="service-notes tn-margin">
			<view class="notes-title tn-text-bold tn-text-lg tn-color-black">
				服务说明
			</view>
			<view class="notes-list tn-margin-top">
				<view class="note-item tn-flex tn-margin-top-sm">
					<view class="note-dot tn-bg-purple tn-margin-right-sm"></view>
					<view class="note-text tn-text-lg tn-color-grey">
						摄影师会在约定时间和地点等候您
					</view>
				</view>
				<view class="note-item tn-flex tn-margin-top-sm">
					<view class="note-dot tn-bg-purple tn-margin-right-sm"></view>
					<view class="note-text tn-text-lg tn-color-grey">
						行程结束30分钟内，AI会完成照片和视频的处理
					</view>
				</view>
			</view>
		</view>
		
		<!-- 底部操作按钮 -->
		<view class="bottom-actions tn-margin tn-fixed bottom-0 left-0 right-0">
			<tn-button 
				type="default" 
				size="large" 
				@click="viewOrder"
				style="width: 100%;"
			>
				查看订单
			</tn-button>
			<tn-button 
				type="default" 
				size="large" 
				@click="goBack"
				style="width: 100%;"
			>
				返回上一页
			</tn-button>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'FollowShootSuccess',
		data() {
			return {
				orderId: '',
				orderData: {},
				packages: [
					{
						id: 1,
						name: '基础套餐'
					},
					{
						id: 2,
						name: '标准套餐'
					},
					{
						id: 3,
						name: '高级套餐'
					}
				]
			}
		},
		onLoad() {
			// 调用后端接口获取最新订单
			const userId = uni.getStorageSync('userId');
			if (!userId) {
				console.log('用户未登录，跳转到登录页面');
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				});
				setTimeout(() => {
					uni.redirectTo({
						url: '/homePages/login/login'
					});
				}, 1000);
				return;
			}
			
			uni.$http.get('/genpai/getOrders', {
				userId: userId
			}).then((res) => {
				if (res.data.code === 1 && res.data.data.length > 0) {
					const latestOrder = res.data.data[0];
					this.orderId = latestOrder.ddBh;
					// 确保日期格式正确处理
					let formattedDate = latestOrder.rq;
					try {
						// 如果是字符串格式的日期，直接使用
						if (typeof latestOrder.rq === 'string') {
							formattedDate = latestOrder.rq;
						} else {
							// 如果是时间戳或其他格式，使用formatDate方法
							formattedDate = this.formatDate(new Date(latestOrder.rq).getTime());
						}
					} catch (e) {
						console.error('日期格式化错误:', e);
					}
					this.orderData = {
						date: formattedDate,
						time: latestOrder.sj,
						location: latestOrder.dd,
						packageId: latestOrder.tcId,
						totalPrice: latestOrder.je / 100
					};
				}
			}).catch((err) => {
				console.error('获取订单信息失败:', err);
			});
		},
		methods: {
			// 获取套餐名称
			getPackageName(packageId) {
				const pkg = this.packages.find(p => p.id === packageId);
				return pkg ? pkg.name : '';
			},
			// 格式化日期
			formatDate(timestamp) {
				if (!timestamp) return '请选择日期';
				const date = new Date(timestamp);
				const year = date.getFullYear();
				const month = date.getMonth() + 1;
				const day = date.getDate();
				return `${year}年${month}月${day}日`;
			},
			// 查看订单
			viewOrder() {
				console.log('点击查看订单，准备跳转到订单页面');
				uni.navigateTo({
					url: '/followshootpages/follow-shoot-orders',
					success: function(res) {
						console.log('页面跳转成功:', res);
					},
					fail: function(err) {
						console.error('页面跳转失败:', err);
						uni.showToast({
							title: '跳转失败，请稍后重试',
							icon: 'none'
						});
					}
				});
			},
			// 返回上一页
			goBack() {
				console.log('点击返回上一页');
				uni.navigateBack({
					delta: 1
				});
			}
		}
	}
</script>

<style lang="scss" scoped>
	.follow-shoot-success {
		padding-top: 100rpx;
		padding-bottom: 250rpx;
		background-color: #f5f5f5;
		min-height: 100vh;
	}
	
	.success-info {
		background: linear-gradient(135deg, #4caf50, #45a049);
		border-radius: 20rpx;
		padding: 40rpx;
		box-shadow: 0 4rpx 15rpx rgba(76, 175, 80, 0.3);
		text-align: center;
	}
	
	.success-icon {
		animation: pulse 2s infinite;
	}
	
	@keyframes pulse {
		0% { transform: scale(1); }
		50% { transform: scale(1.1); }
		100% { transform: scale(1); }
	}
	
	.success-title {
		color: #fff;
		text-shadow: 0 2rpx 4rpx rgba(0,0,0,0.1);
	}
	
	.success-desc {
		color: rgba(255,255,255,0.9);
	}
	
	.order-info {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.05);
		transition: all 0.3s ease;
		
		&:hover {
			box-shadow: 0 4rpx 15rpx rgba(0,0,0,0.1);
		}
	}
	
	.service-notes {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.05);
		transition: all 0.3s ease;
		
		&:hover {
			box-shadow: 0 4rpx 15rpx rgba(0,0,0,0.1);
		}
	}
	
	.note-dot {
		width: 10rpx;
		height: 10rpx;
		border-radius: 50%;
		margin-top: 15rpx;
		background-color: #7b68ee;
	}
	
	.bottom-actions {
		background-color: #fff;
		padding: 20rpx;
		box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.05);
	}
	
	.bottom-actions tn-button {
		border-radius: 30rpx;
		margin-bottom: 15rpx;
	}
	
	.bottom-actions tn-button[type="primary"] {
		background-color: #7b68ee;
	}
</style>