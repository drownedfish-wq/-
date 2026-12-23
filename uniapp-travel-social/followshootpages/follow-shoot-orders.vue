<template>
	<view class="follow-shoot-orders">
		<!-- 顶部导航栏 -->
		<tn-nav-bar fixed title="我的跟拍订单" :isBack="true" @click-left="goBack" :bg-color="'#7b68ee'" :title-color="'#fff'"></tn-nav-bar>
		
		<!-- 订单列表 -->
		<view class="orders-list tn-margin">
			<view v-if="orders.length > 0" class="order-item tn-margin-top" v-for="(order, index) in orders" :key="index">
				<view class="order-header tn-flex tn-flex-row-between tn-flex-col-center">
					<view class="order-id tn-text-lg tn-color-black">
						订单编号：{{ order.orderId }}
					</view>
				</view>
				
				<view class="order-content tn-margin-top">
					<view class="content-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
						<view class="content-label tn-text-lg tn-color-grey">
							拍摄日期
						</view>
						<view class="content-value tn-text-lg tn-color-black">
							{{ order.date }}
						</view>
					</view>
					
					<view class="content-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
						<view class="content-label tn-text-lg tn-color-grey">
							拍摄时间
						</view>
						<view class="content-value tn-text-lg tn-color-black">
							{{ order.time }}
						</view>
					</view>
					
					<view class="content-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
						<view class="content-label tn-text-lg tn-color-grey">
							拍摄地点
						</view>
						<view class="content-value tn-text-lg tn-color-black">
							{{ order.location }}
						</view>
					</view>
					
					<view class="content-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
						<view class="content-label tn-text-lg tn-color-grey">
							服务套餐
						</view>
						<view class="content-value tn-text-lg tn-color-black">
							{{ getPackageName(order.packageId) }}
						</view>
					</view>
					
					<view class="content-item tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-sm">
						<view class="content-label tn-text-lg tn-color-grey">
							总价
						</view>
						<view class="content-value tn-text-lg tn-color-red">
							¥{{ order.totalPrice }}
						</view>
					</view>
				</view>
				
				<view class="order-actions tn-flex tn-flex-row-end tn-flex-col-center tn-margin-top">
					<tn-button 
						type="default" 
						size="small" 
						@click="deleteOrder(order.orderId)"
						style="border-color: #ff4d4f; color: #ff4d4f;"
					>
						删除订单
					</tn-button>
				</view>
			</view>
			
			<view v-else class="empty-orders tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center tn-margin-top">
				<view class="empty-icon tn-icon-order tn-text-4xl tn-color-grey tn-margin-top"></view>
				<view class="empty-text tn-text-lg tn-color-grey tn-margin-top">
					暂无跟拍订单
				</view>
				<tn-button 
					type="primary" 
					size="small" 
					@click="goBooking"
					style="margin-top: 30rpx;"
				>
					立即预约
				</tn-button>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'FollowShootOrders',
		data() {
			return {
				orders: [],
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
			console.log('进入订单页面，开始加载订单数据');
			this.loadOrders();
		},
		methods: {
			// 返回上一页
			goBack() {
				uni.navigateBack();
			},
			// 加载订单
			loadOrders() {
				console.log('开始加载订单数据');
				// 检查是否有登录token
				const token = uni.getStorageSync('token');
				const userId = uni.getStorageSync('userId');
				
				if (!token || !userId) {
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
				
				// 调用后端接口获取订单列表
				uni.$http.get('/genpai/getOrders', {
					userId: userId
				}).then((res) => {
					console.log('获取订单数据成功:', res);
					if (res.data.code === 1) {
						console.log('订单数据:', res.data.data);
						// 处理订单数据，确保日期格式正确
						this.orders = res.data.data.map(order => {
							// 确保日期格式正确处理
							let formattedDate = order.rq;
							try {
								// 如果是字符串格式的日期，直接使用
								if (typeof order.rq === 'string') {
									formattedDate = order.rq;
								} else {
									// 如果是时间戳或其他格式，转换为字符串
									formattedDate = new Date(order.rq).toISOString().split('T')[0];
								}
							} catch (e) {
								console.error('日期格式化错误:', e);
							}
							return {
								...order,
								orderId: order.ddBh, // 映射订单编号字段
								date: formattedDate,
								// 确保其他字段名称与模板中使用的一致
								time: order.sj,
								location: order.dd,
								packageId: order.tcId,
								totalPrice: order.je / 100
							};
						});
						console.log('处理后的订单数据:', this.orders);
					} else {
						console.log('获取订单数据失败:', res.data.msg);
						uni.showToast({
							title: res.data.msg,
							icon: 'none'
						});
					}
				}).catch((err) => {
					console.error('网络请求失败:', err);
					uni.showToast({
						title: '网络错误，请稍后重试',
						icon: 'none'
					});
				});
			},
			// 获取套餐名称
			getPackageName(packageId) {
				const pkg = this.packages.find(p => p.id === packageId);
				return pkg ? pkg.name : '';
			},



			// 删除订单
			deleteOrder(orderId) {
				uni.showModal({
					title: '确认删除',
					content: '确定要删除该订单吗？删除后无法恢复。',
					success: (res) => {
						if (res.confirm) {
							console.log('开始删除订单，订单ID:', orderId);
							// 调用后端接口删除订单
							uni.$http.post(`/genpai/deleteOrder?orderNo=${orderId}`).then((res) => {
								console.log('删除订单响应:', res);
								console.log('响应状态码:', res.statusCode);
								console.log('响应数据:', res.data);
								
								if (res.data && res.data.code === 1) {
									uni.showToast({
										title: '删除成功',
										icon: 'success'
									});
									// 重新加载订单列表
									this.loadOrders();
								} else {
									console.log('删除失败，返回码:', res.data ? res.data.code : '未知');
									uni.showToast({
										title: res.data && res.data.msg ? res.data.msg : '删除失败，请重试',
										icon: 'none'
									});
								}
							}).catch((err) => {
								console.error('网络请求失败:', err);
								uni.showToast({
									title: '网络错误，请稍后重试',
									icon: 'none'
								});
							});
						}
					}
				});
			},
			// 去预约
			goBooking() {
				uni.navigateTo({
					url: '/followshootpages/follow-shoot-booking'
				});
			}
		}
	}
</script>

<style lang="scss" scoped>
	.follow-shoot-orders {
		padding-top: 100rpx;
		background-color: #f5f5f5;
		min-height: 100vh;
	}
	
	.order-item {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.05);
		margin-bottom: 20rpx;
		transition: all 0.3s ease;
		
		&:hover {
			box-shadow: 0 4rpx 15rpx rgba(0,0,0,0.1);
			transform: translateY(-2rpx);
		}
	}
	

	
	.empty-orders {
		height: 500rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}
	
	.empty-icon {
		animation: pulse 2s infinite;
	}
	
	@keyframes pulse {
		0% { transform: scale(1); }
		50% { transform: scale(1.1); }
		100% { transform: scale(1); }
	}
</style>