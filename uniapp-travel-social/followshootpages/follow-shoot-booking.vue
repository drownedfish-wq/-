<template>
	<view class="follow-shoot-booking">
		<!-- 顶部导航栏 -->
		<tn-nav-bar fixed title="AI 跟拍写真" :isBack="true" @click-left="goBack" :bg-color="'#7b68ee'" :title-color="'#fff'"></tn-nav-bar>
		
		<!-- 服务说明 -->
		<view class="service-intro tn-margin">
			<view class="service-banner">
				<view class="banner-content">
					<view class="banner-icon tn-icon-camera tn-text-3xl tn-color-white"></view>
					<view class="service-title tn-text-bold tn-text-xl tn-color-white">
						一键跟拍，AI 行程写真
					</view>
					<view class="service-desc tn-margin-top-sm tn-text-lg tn-color-white tn-opacity-90">
						你负责玩，我负责拍；回家就能收到一条 already-cut 的 Vlog + 9 张精修大片。
					</view>
				</view>
			</view>
		</view>
		
		<view v-if="preferredPhotographer" class="preferred-photographer tn-margin">
			<view class="preferred-photographer__tag">AI 推荐摄影师</view>
			<view class="preferred-photographer__body">
				<image
					v-if="preferredPhotographer.tx"
					:src="preferredPhotographer.tx"
					mode="aspectFill"
					class="preferred-photographer__avatar"
				></image>
				<view v-else class="preferred-photographer__avatar preferred-photographer__avatar--placeholder">
					<text>{{ preferredPhotographer.xm ? preferredPhotographer.xm.charAt(0) : '摄' }}</text>
				</view>
				<view class="preferred-photographer__info">
					<text class="preferred-photographer__name">{{ preferredPhotographer.xm || '摄影师' }}</text>
					<text class="preferred-photographer__meta">{{ formatPhotographerLevel(preferredPhotographer.jb) }} · 评分 {{ preferredPhotographer.rating || '5.0' }}</text>
					<text class="preferred-photographer__meta">{{ preferredPhotographer.priceDesc || '价格面议' }} · {{ preferredPhotographer.city || '全国可约' }}</text>
				</view>
			</view>
		</view>
		
		<!-- 主要内容区 -->
		<view class="booking-content">
			<!-- 日期选择 -->
			<view class="booking-section tn-margin">
				<view class="section-title tn-text-bold tn-text-lg tn-color-black">
					选择日期
				</view>
				<view class="calendar-container tn-margin-top">
					<view class="calendar-picker">
						<view class="picker-trigger tn-flex tn-flex-row-between tn-flex-col-center" @click="openDatePicker">
							<view class="picker-value tn-text-lg tn-color-black">
								{{ formatDate(selectedDate) }}
							</view>
							<view class="tn-icon-arrow-down tn-color-grey"></view>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 时间选择 -->
			<view class="booking-section tn-margin">
				<view class="section-title tn-text-bold tn-text-lg tn-color-black">
					选择时间
				</view>
				<view class="time-slots tn-margin-top tn-flex tn-flex-wrap">
					<view 
						v-for="timeSlot in timeSlots" 
						:key="timeSlot"
						class="time-slot"
						:class="{ active: selectedTime === timeSlot }"
						@click="selectTime(timeSlot)"
					>
						{{ timeSlot }}
					</view>
				</view>
			</view>
			
			<!-- 人数选择 -->
			<view class="booking-section tn-margin">
				<view class="section-title tn-text-bold tn-text-lg tn-color-black">
					拍摄人数
				</view>
				<view class="people-selector tn-margin-top tn-flex tn-flex-wrap">
					<view 
						v-for="people in peopleOptions" 
						:key="people"
						class="people-option"
						:class="{ active: selectedPeople === people }"
						@click="selectPeople(people)"
					>
						{{ people }}人
					</view>
				</view>
			</view>
			
			<!-- 地点选择 -->
			<view class="booking-section tn-margin">
				<view class="section-title tn-text-bold tn-text-lg tn-color-black">
					拍摄地点
				</view>
				<view class="map-container tn-margin-top">
					<view class="map-placeholder tn-flex tn-flex-row-center tn-flex-col-center" @click="selectLocation">
						<view class="map-icon tn-icon-location tn-text-xxl tn-color-blue"></view>
						<view class="map-text tn-margin-top-sm tn-text-lg tn-color-grey">
							{{ selectedLocation || '点击选择拍摄地点' }}
						</view>
					</view>
				</view>
			</view>
			

			
			<!-- 服务套餐 -->
			<view class="booking-section tn-margin">
				<view class="section-title tn-text-bold tn-text-lg tn-color-black">
					服务套餐
				</view>
				<view class="package-options tn-margin-top">
					<view 
						v-for="pkg in packages" 
						:key="pkg.id"
						class="package-item"
						:class="{ active: selectedPackage === pkg.id }"
						@click="selectPackage(pkg.id)"
					>
						<view class="package-name tn-text-bold tn-text-lg tn-color-black">
							{{ pkg.name }}
						</view>
						<view class="package-desc tn-margin-top-xs tn-text-sm tn-color-grey">
							{{ pkg.desc }}
						</view>
						<view class="package-price tn-margin-top tn-text-bold tn-text-xl tn-color-red">
							¥{{ pkg.price }}
							<text class="tn-text-sm tn-color-grey tn-text-normal">/{{ pkg.duration }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 底部提交按钮 -->
		<view class="bottom-action tn-fixed bottom-0 left-0 right-0 tn-margin">
			<view class="price-info tn-flex tn-flex-row-between tn-flex-col-center tn-margin-bottom">
				<view class="total-price">
					<text class="tn-text-bold tn-text-xl tn-color-black">总价：</text>
					<text class="tn-text-bold tn-text-xxl tn-color-red">¥{{ totalPrice }}</text>
				</view>
			</view>
			<tn-button 
				type="primary" 
				size="large" 
				:disabled="!isFormValid"
				@click="submitOrder"
				style="width: 100%; background-color: #7b68ee; border-radius: 30rpx;"
			>
				立即预约
			</tn-button>
		</view>
		
		<view class="bottom-padding"></view>
		
		<!-- 日期选择器 -->
		<u-datetime-picker
			:show="showDatePicker"
			:value="selectedDate"
			mode="date"
			:min-date="minDate"
			:max-date="maxDate"
			title="选择拍摄日期"
			@confirm="confirmDate"
			@cancel="cancelDate"
		></u-datetime-picker>
	</view>
</template>

<script>
	export default {
		name: 'FollowShootBooking',
		data() {
			return {
				preferredPhotographerId: '',
				preferredPhotographer: null,
				// 日期选择
				minDate: new Date().getTime(),
				maxDate: new Date(new Date().setMonth(new Date().getMonth() + 3)).getTime(),
				selectedDate: new Date().getTime(),
				showDatePicker: false,
				// 时间选择
				timeSlots: ['09:00', '10:00', '11:00', '14:00', '15:00', '16:00', '17:00', '18:00'],
				selectedTime: '',
				// 人数选择
				peopleOptions: [1, 2, 3, 4, 5],
				selectedPeople: 1,
				// 地点选择
				selectedLocation: '',

				// 套餐选择
				packages: [
					{
						id: 1,
						name: '基础套餐',
						desc: '1小时拍摄，1个机位',
						price: 79,
						duration: '小时'
					},
					{
						id: 2,
						name: '标准套餐',
						desc: '2小时拍摄，2个机位',
						price: 129,
						duration: '小时'
					},
					{
						id: 3,
						name: '高级套餐',
						desc: '3小时拍摄，含无人机',
						price: 199,
						duration: '小时'
					}
				],
				selectedPackage: 1
			}
		},
		onLoad(options) {
			// 检查用户是否已登录
			const token = uni.getStorageSync('token');
			const userId = uni.getStorageSync('userId');
			this.preferredPhotographerId = options && options.photographerId ? options.photographerId : '';
			if (!token || !userId) {
				// 未登录，先提示再跳转登录
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				});
				setTimeout(() => {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					});
				}, 1000);
				return;
			}
			if (this.preferredPhotographerId) {
				this.fetchPreferredPhotographer();
			}
		},
		computed: {
			// 计算总价
			totalPrice() {
				const selectedPack = this.packages.find(p => p.id === this.selectedPackage);
				return selectedPack ? selectedPack.price : 0;
			},
			// 表单是否有效
				isFormValid() {
					return this.selectedDate && this.selectedTime && this.selectedPeople && this.selectedLocation;
				}
		},
		methods: {
			async fetchPreferredPhotographer() {
				if (!this.preferredPhotographerId) return;
				try {
					const { data } = await uni.$http.get('/genpai/getPhotographers');
					const list = data && (data.code === 1 || data.code === 200) ? (data.data || []) : [];
					this.preferredPhotographer = list.find(item => String(item.id) === String(this.preferredPhotographerId)) || null;
				} catch (e) {
					console.log('fetch preferred photographer fail', e);
				}
			},
			formatPhotographerLevel(level) {
				if (Number(level) === 3) return '首席摄影师';
				if (Number(level) === 2) return '高级摄影师';
				return '专业摄影师';
			},
			// 返回上一页
			goBack() {
				uni.navigateBack();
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
			// 打开日期选择器
			openDatePicker() {
				this.showDatePicker = true;
			},
			// 确认日期选择
			confirmDate(e) {
				this.selectedDate = e.value;
				this.showDatePicker = false;
			},
			// 取消日期选择
			cancelDate() {
				this.showDatePicker = false;
			},

			// 选择时间
			selectTime(time) {
				this.selectedTime = time;
			},
			// 选择人数
			selectPeople(people) {
				this.selectedPeople = people;
			},
			// 选择地点
			selectLocation() {
				uni.chooseLocation({
					success: (res) => {
						this.selectedLocation = res.name;
					},
					fail: (err) => {
						console.log('选择地点失败:', err);
					}
				});
			},
			// 选择套餐
			selectPackage(packageId) {
				this.selectedPackage = packageId;
			},
			// 提交订单
		submitOrder() {
			if (!this.isFormValid) {
				// 完善错误提示
				uni.showToast({
					title: '请完善预约信息',
					icon: 'none'
				});
				return;
			}
			
			// 获取用户ID
			const userId = Number(uni.getStorageSync('userId'));
			if (!userId) {
				return uni.showToast({
					title: '用户ID不存在，请重新登录',
					icon: 'none'
				});
			}
			
			// 显示加载状态
			uni.showLoading({
				title: '检查余额中...',
				mask: true
			});
			
			// 先检查钱包余额
			uni.$http.get(`/wallet/getBalance?userId=${userId}`)
				.then((balanceRes) => {
					if (balanceRes.data && balanceRes.data.code === 1) {
						const wallet = balanceRes.data.data;
						const balance = Number(wallet.balance || 0);
						
						// 余额不足直接提示
						if (balance < this.totalPrice) {
							uni.hideLoading();
							return uni.showToast({
								title: '钱包余额不足，请先充值',
								icon: 'none'
							});
						}
						
						// 余额足够，继续创建订单
						uni.showLoading({
							title: '创建订单中...',
							mask: true
						});
						
						// 准备订单数据
						const date = new Date(this.selectedDate);
						const year = date.getFullYear();
						const month = String(date.getMonth() + 1).padStart(2, '0');
						const day = String(date.getDate()).padStart(2, '0');
						const formattedDate = `${year}-${month}-${day}`;
						
						const orderData = {
							yhId: userId,
							rq: formattedDate,
							sj: this.selectedTime,
							dd: this.selectedLocation,
							tcId: this.selectedPackage,
							rs: this.selectedPeople,
							je: this.totalPrice * 100 // 转换为分
						};
						
						console.log('准备提交订单:', orderData);
						
						// 调用后端接口创建订单
						uni.$http.post('/genpai/createOrder', orderData).then((res) => {
							console.log('订单创建响应:', res);
							console.log('响应状态码:', res.statusCode);
							console.log('响应数据:', res.data);
							
							if (res.data && res.data.code === 1) {
								// 订单创建成功，获取最新订单并支付
								uni.showLoading({
									title: '获取订单中...',
									mask: true
								});
								
								// 获取用户最新的跟拍订单
								uni.$http.get('/genpai/getOrders', {
									userId: userId
								}).then((ordersRes) => {
									if (ordersRes.data && ordersRes.data.code === 1 && ordersRes.data.data && ordersRes.data.data.length > 0) {
										// 获取最新的订单
										const orders = ordersRes.data.data;
										orders.sort((a, b) => new Date(b.createTime) - new Date(a.createTime));
										const latestOrder = orders[0];
										const orderNo = latestOrder.ddBh || latestOrder.orderNo;
										
										if (orderNo) {
											// 进行支付
											uni.showLoading({
												title: '支付中...',
												mask: true
											});
											
											// 调用支付接口
											uni.$http.post(`/genpai/payOrder?orderNo=${orderNo}`).then((payRes) => {
												uni.hideLoading();
												if (payRes.data && payRes.data.code === 1) {
													// 支付成功，跳转到成功页面
													console.log('支付成功，准备跳转');
													uni.navigateTo({
														url: '/followshootpages/follow-shoot-success',
														fail: function(err) {
															console.error('跳转失败:', err);
															uni.showToast({
																title: '跳转失败，请重试',
																icon: 'none'
															});
														}
													});
												} else {
													console.log('支付失败，返回码:', payRes.data ? payRes.data.code : '未知');
													console.log('支付失败，返回消息:', payRes.data ? payRes.data.msg : '无消息');
													uni.showToast({
														title: payRes.data && payRes.data.msg ? payRes.data.msg : '支付失败，请重试',
														icon: 'none'
													});
												}
											}).catch((payErr) => {
												uni.hideLoading();
												console.error('支付请求失败:', payErr);
												uni.showToast({
													title: '支付失败，请稍后重试',
													icon: 'none'
												});
											});
										} else {
											uni.hideLoading();
											console.log('获取订单成功但未找到订单编号');
											uni.showToast({
												title: '订单创建成功但支付失败',
												icon: 'none'
											});
										}
									} else {
										uni.hideLoading();
										console.log('获取订单列表失败');
										uni.showToast({
											title: '订单创建成功但获取订单失败',
											icon: 'none'
										});
									}
								}).catch((ordersErr) => {
									uni.hideLoading();
									console.error('获取订单列表失败:', ordersErr);
									uni.showToast({
										title: '订单创建成功但获取订单失败',
										icon: 'none'
									});
								});
							} else {
								uni.hideLoading();
								console.log('订单创建失败，返回码:', res.data ? res.data.code : '未知');
								console.log('订单创建失败，返回消息:', res.data ? res.data.msg : '无消息');
								uni.showToast({
									title: res.data && res.data.msg ? res.data.msg : '预约失败，请重试',
									icon: 'none'
								});
							}
						}).catch((err) => {
							uni.hideLoading();
							console.error('网络请求失败:', err);
							uni.showToast({
								title: '网络错误，请稍后重试',
								icon: 'none'
							});
						});
					} else {
						uni.hideLoading();
						uni.showToast({
							title: '获取余额失败',
							icon: 'none'
						});
					}
				})
				.catch((err) => {
					uni.hideLoading();
					console.error('获取余额失败:', err);
					uni.showToast({
						title: '网络请求失败',
						icon: 'none'
					});
				});
		},

		}
	}
</script>

<style lang="scss" scoped>
	.follow-shoot-booking {
		padding-top: 100rpx;
		padding-bottom: 200rpx;
		background-color: #f5f5f5;
		min-height: 100vh;
	}
	
	.service-intro {
		background: linear-gradient(135deg, #7b68ee, #9370db);
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 15rpx rgba(123, 104, 238, 0.3);
	}
	
	.service-banner {
		width: 100%;
	}
	
	.banner-content {
		display: flex;
		flex-direction: column;
		align-items: center;
		text-align: center;
	}
	
	.banner-icon {
		animation: pulse 2s infinite;
	}
	
	@keyframes pulse {
		0% { transform: scale(1); }
		50% { transform: scale(1.1); }
		100% { transform: scale(1); }
	}
	
	.service-title {
		margin-top: 20rpx;
		text-shadow: 0 2rpx 4rpx rgba(0,0,0,0.1);
	}
	
	.service-desc {
		line-height: 1.5;
	}

	.preferred-photographer {
		background: #fff;
		border-radius: 20rpx;
		padding: 24rpx;
		box-shadow: 0 10rpx 28rpx rgba(123, 104, 238, 0.12);
	}

	.preferred-photographer__tag {
		display: inline-flex;
		align-items: center;
		padding: 8rpx 18rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		font-weight: 600;
		color: #7b68ee;
		background: rgba(123, 104, 238, 0.1);
		margin-bottom: 18rpx;
	}

	.preferred-photographer__body {
		display: flex;
		align-items: center;
		gap: 18rpx;
	}

	.preferred-photographer__avatar {
		width: 96rpx;
		height: 96rpx;
		border-radius: 50%;
		flex-shrink: 0;
	}

	.preferred-photographer__avatar--placeholder {
		display: flex;
		align-items: center;
		justify-content: center;
		background: linear-gradient(135deg, #7b68ee, #9f7aea);
		color: #fff;
		font-size: 34rpx;
		font-weight: 700;
	}

	.preferred-photographer__info {
		display: flex;
		flex-direction: column;
		gap: 8rpx;
		min-width: 0;
	}

	.preferred-photographer__name {
		font-size: 32rpx;
		font-weight: 700;
		color: #1f2937;
	}

	.preferred-photographer__meta {
		font-size: 24rpx;
		color: #6b7280;
		line-height: 1.5;
	}
	
	.booking-content {
		background-color: #fff;
		border-radius: 20rpx;
		margin: 0 20rpx;
		padding: 30rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.05);
	}
	
	.booking-section {
		margin-bottom: 40rpx;
		
		&:last-child {
			margin-bottom: 0;
		}
	}
	
	.calendar-container {
		background-color: #f9f9f9;
		border-radius: 10rpx;
		padding: 20rpx;
	}
	
	.picker-trigger {
		padding: 20rpx;
		background-color: #fff;
		border-radius: 10rpx;
		box-shadow: 0 1rpx 5rpx rgba(0,0,0,0.05);
		transition: all 0.3s ease;
		
		&:hover {
			box-shadow: 0 3rpx 10rpx rgba(0,0,0,0.1);
		}
	}
	
	.time-slots {
		gap: 20rpx;
	}
	
	.time-slot {
		padding: 15rpx 30rpx;
		background-color: #f9f9f9;
		border-radius: 25rpx;
		font-size: 28rpx;
		color: #333;
		text-align: center;
		cursor: pointer;
		transition: all 0.3s ease;
		
		&.active {
			background-color: #7b68ee;
			color: #fff;
			box-shadow: 0 2rpx 10rpx rgba(123, 104, 238, 0.4);
			transform: translateY(-2rpx);
		}
		
		&:hover:not(.active) {
			background-color: #f0f0f0;
		}
	}
	
	.people-selector {
		gap: 20rpx;
	}
	
	.people-option {
		padding: 15rpx 30rpx;
		background-color: #f9f9f9;
		border-radius: 25rpx;
		font-size: 28rpx;
		color: #333;
		text-align: center;
		cursor: pointer;
		transition: all 0.3s ease;
		
		&.active {
			background-color: #7b68ee;
			color: #fff;
			box-shadow: 0 2rpx 10rpx rgba(123, 104, 238, 0.4);
			transform: translateY(-2rpx);
		}
		
		&:hover:not(.active) {
			background-color: #f0f0f0;
		}
	}
	
	.map-container {
		background-color: #f9f9f9;
		border-radius: 10rpx;
		padding: 20rpx;
	}
	
	.map-placeholder {
		height: 200rpx;
		background-color: #fff;
		border-radius: 10rpx;
		box-shadow: 0 1rpx 5rpx rgba(0,0,0,0.05);
		cursor: pointer;
		transition: all 0.3s ease;
		
		&:hover {
			box-shadow: 0 4rpx 15rpx rgba(0,0,0,0.1);
			transform: translateY(-2rpx);
		}
	}
	
	.package-options {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}
	
	.package-item {
		padding: 25rpx;
		background-color: #f9f9f9;
		border-radius: 15rpx;
		cursor: pointer;
		transition: all 0.3s ease;
		border: 2rpx solid transparent;
		
		&.active {
			background-color: #fff;
			border-color: #7b68ee;
			box-shadow: 0 2rpx 10rpx rgba(123, 104, 238, 0.2);
			transform: translateY(-2rpx);
		}
		
		&:hover:not(.active) {
			background-color: #f5f5f5;
			box-shadow: 0 1rpx 5rpx rgba(0,0,0,0.05);
		}
	}
	
	.package-header {
		width: 100%;
	}
	
	.package-tag {
		padding: 5rpx 15rpx;
		border-radius: 15rpx;
		font-weight: bold;
	}
	
	.deposit-info {
		background-color: #fff3cd;
		border-radius: 10rpx;
		padding: 20rpx;
		border-left: 4rpx solid #ffc107;
	}
	
	.bottom-action {
		background-color: #fff;
		padding: 20rpx;
		box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.05);
	}
	
	.form-input {
		width: 100%;
		height: 70rpx;
		background-color: #f5f7fa;
		border-radius: 10rpx;
		padding: 0 20rpx;
		font-size: 28rpx;
		color: #303133;
		border: none;
		outline: none;
		box-sizing: border-box;
		cursor: text;
		transition: all 0.3s ease;
		
		&:focus {
			background-color: #fff;
			box-shadow: 0 2rpx 10rpx rgba(123, 104, 238, 0.2);
		}
	}
	
	.bottom-padding {
		height: 200rpx;
	}
</style>

