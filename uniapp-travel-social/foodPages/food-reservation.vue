<template>
	<!-- 根容器 -->
	<view>
		<!-- 主页面内容 -->
		<view class="food-reservation-page tn-safe-area-inset-bottom">
			<!-- 顶部自定义导航 -->
			<tn-nav-bar fixed alpha :isBack="true" :bottomShadow="false">
				<view class="custom-nav tn-flex tn-flex-col-center tn-flex-row-left">
					<view class="custom-nav__title">
						<text class="tn-text-xl tn-color-white tn-font-bold">美食预订</text>
					</view>
				</view>
			</tn-nav-bar>

			<!-- 预订内容 -->
			<view class="reservation-content tn-margin-top">
				<!-- 美食信息 -->
				<view class="food-info tn-flex tn-flex-row-between tn-padding">
					<view class="food-info__left tn-flex tn-flex-row-left">
						<view class="food-info__image">
							<image :src="foodImage" mode="aspectFill"></image>
						</view>
						<view class="food-info__detail tn-padding-left">
							<view class="food-info__name tn-font-bold tn-text-lg tn-color-black">
								{{ foodInfo.name }}
							</view>
							<view class="food-info__location tn-flex tn-flex-row-center tn-margin-top-xs">
								<view class="tn-icon-location tn-color-orange tn-text-xs"></view>
								<text class="tn-text-xs tn-color-grey tn-padding-left-xs">{{ restaurantInfo.location }}</text>
							</view>
						</view>
					</view>
					<view class="food-info__price tn-text-lg tn-color-red tn-font-bold">
						¥{{ foodInfo.price }}
					</view>
				</view>

				<!-- 预订表单 -->
				<view class="reservation-form tn-margin-top">
					<!-- 预订日期 -->
			<view class="form-item tn-flex tn-flex-row-between tn-flex-col-center">
				<view class="form-item__label">
					<text class="tn-text tn-color-black">预订日期</text>
				</view>
				<view class="form-item__value tn-flex tn-flex-row-center" @click="openDatePicker">
					<text class="tn-text tn-color-grey">{{ selectedDate }}</text>
					<view class="tn-icon-arrow-right tn-color-grey tn-margin-left"></view>
				</view>
			</view>

			<!-- 预订时间 -->
			<view class="form-item tn-flex tn-flex-row-between tn-flex-col-center">
				<view class="form-item__label">
					<text class="tn-text tn-color-black">预订时间</text>
				</view>
				<view class="form-item__value tn-flex tn-flex-row-center" @click="openTimePicker">
					<text class="tn-text tn-color-grey">{{ selectedTime }}</text>
					<view class="tn-icon-arrow-right tn-color-grey tn-margin-left"></view>
				</view>
			</view>

					<!-- 用餐人数 -->
					<view class="form-item tn-flex tn-flex-row-between tn-flex-col-center">
						<view class="form-item__label">
							<text class="tn-text tn-color-black">用餐人数</text>
						</view>
						<view class="form-item__value tn-flex tn-flex-row-center">
							<button class="count-btn tn-padding-lr-xs" size="mini" type="default" 
								:disabled="personCount <= 1" @click="decreasePerson">-</button>
							<text class="tn-text tn-color-black tn-padding-lr-lg">{{ personCount }}</text>
							<button class="count-btn tn-padding-lr-xs" size="mini" type="default" 
								:disabled="personCount >= 10" @click="increasePerson">+</button>
						</view>
					</view>

					<!-- 联系人 -->
					<view class="form-item tn-flex tn-flex-row-between tn-flex-col-center">
						<view class="form-item__label">
							<text class="tn-text tn-color-black">联系人</text>
						</view>
						<view class="form-item__value">
							<input type="text" class="input" placeholder="请输入联系人姓名" v-model="contactName">
						</view>
					</view>

					<!-- 联系电话 -->
					<view class="form-item tn-flex tn-flex-row-between tn-flex-col-center">
						<view class="form-item__label">
							<text class="tn-text tn-color-black">联系电话</text>
						</view>
						<view class="form-item__value">
							<input type="number" class="input" placeholder="请输入联系电话" v-model="contactPhone">
						</view>
					</view>

					<!-- 备注信息 -->
					<view class="form-item form-item__textarea">
						<view class="form-item__label">
							<text class="tn-text tn-color-black">备注信息</text>
						</view>
						<view class="form-item__value">
							<textarea class="textarea" placeholder="如有特殊需求，请在此说明" v-model="remark" 
								maxlength="100" auto-height></textarea>
						</view>
					</view>
				</view>

				<!-- 预订须知 -->
				<view class="reservation-notice tn-margin-top">
					<view class="notice-title tn-padding">
						<text class="tn-text-lg tn-color-black tn-font-bold">预订须知</text>
					</view>
					<view class="notice-content tn-padding">
						<view class="notice-item tn-margin-bottom-xs">
							<text class="tn-text-sm tn-color-grey">1. 预订成功后，我们会通过短信通知您预订详情</text>
						</view>
						<view class="notice-item tn-margin-bottom-xs">
							<text class="tn-text-sm tn-color-grey">2. 如需取消预订，请提前2小时联系餐厅</text>
						</view>
						<view class="notice-item tn-margin-bottom-xs">
							<text class="tn-text-sm tn-color-grey">3. 到达餐厅后，请向服务员出示预订信息</text>
						</view>
						<view class="notice-item tn-margin-bottom-xs">
							<text class="tn-text-sm tn-color-grey">4. 如遇特殊情况，请及时联系客服</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 底部结算栏 -->
			<view class="bottom-bar tn-flex tn-flex-row-between tn-padding">
				<view class="bottom-bar__price">
					<text class="tn-text-sm tn-color-grey">总价：</text>
					<text class="tn-text-lg tn-color-red tn-font-bold">¥{{ totalPrice }}</text>
				</view>
				<view class="bottom-bar__button">
					<button class="submit-btn tn-width-full tn-padding-lr-lg" size="default" type="primary" @click="submitReservation">
						立即预订
					</button>
				</view>
			</view>

			<view class="tn-tabbar-height"></view>
		</view>

		<!-- 选择器容器 -->
		<view>
			<!-- 日期选择器 -->
			<tn-picker 
				:value="showDatePicker" 
				mode="time" 
				title="选择日期" 
				:params="{year:true, month:true, day:true, hour:false, minute:false}" 
				:defaultTime="selectedDate" 
				@confirm="onDateConfirm" 
				@close="showDatePicker = false"
			></tn-picker>

			<!-- 时间选择器 -->
			<tn-picker 
				:value="showTimePicker" 
				mode="time" 
				title="选择时间" 
				:params="{year:false, month:false, day:false, hour:true, minute:true}" 
				:defaultTime="selectedTime" 
				@confirm="onTimeConfirm" 
				@close="showTimePicker = false"
			></tn-picker>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'FoodReservation',
		data() {
			return {
				// 空的美食信息
				foodInfo: {
					id: '',
					name: '美食预订',
					price: 0
				},
				// 空的美食图片
				foodImage: '',
				// 空的餐厅信息
				restaurantInfo: {
					location: '',
					phone: ''
				},
				// 默认值
				selectedDate: '2023-01-01',
				selectedTime: '12:00',
				personCount: 1,
				contactName: '',
				contactPhone: '',
				remark: '',
				// 显示控制变量
				showDatePicker: false,
				showTimePicker: false
			}
		},
		computed: {
			// 计算总价
			totalPrice() {
				return this.foodInfo.price * this.personCount;
			}
		},
		onLoad(options) {
			// 获取传入的参数
			if (options) {
				if (options.id || options.foodId) {
					this.foodInfo.id = options.id || options.foodId;
				}
				if (options.name || options.foodName) {
					const foodName = decodeURIComponent(options.name || options.foodName);
					this.foodInfo.name = foodName;
					// 设置页面标题
					uni.setNavigationBarTitle({
						title: `${foodName} - 预订`
					});
				}
			}
		},
		methods: {
			// 显示日期选择器
			openDatePicker() {
				this.showDatePicker = true;
			},
			// 日期选择确认
			onDateConfirm(e) {
				this.selectedDate = `${e.year}-${e.month}-${e.day}`;
				this.showDatePicker = false;
			},
			// 显示时间选择器
			openTimePicker() {
				this.showTimePicker = true;
			},
			// 时间选择确认
			onTimeConfirm(e) {
				this.selectedTime = `${e.hour}:${e.minute}`;
				this.showTimePicker = false;
			},
			// 增加人数
			increasePerson() {
				if (this.personCount < 10) {
					this.personCount++;
				}
			},
			// 减少人数
			decreasePerson() {
				if (this.personCount > 1) {
					this.personCount--;
				}
			},
			// 提交预订
			submitReservation() {
				// 简化的提交逻辑，仅显示提示
				uni.showToast({
					title: '预订功能已关闭',
					icon: 'none'
				});
			}
		}
	}
</script>

<style lang="scss" scoped>
	.food-reservation-page {
		background-color: #f8f8f8;
		min-height: 100vh;
	}

	.reservation-content {
		padding-top: 100rpx;
	}

	.food-info {
		background-color: #fff;
	}

	.food-info__image {
		height: 120rpx;
		width: 120rpx;
		border-radius: 10rpx;
		overflow: hidden;
	}

	.food-info__image image {
		height: 100%;
		width: 100%;
	}

	.reservation-form {
		background-color: #fff;
	}

	.form-item {
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.form-item__label {
		width: 150rpx;
	}

	.form-item__value {
		flex: 1;
		display: flex;
		justify-content: flex-end;
	}

	.form-item__textarea {
		flex-direction: column;
		align-items: flex-start;
	}

	.input {
		text-align: right;
		color: #333;
		font-size: 28rpx;
		width: 300rpx;
	}

	.textarea {
		width: 100%;
		min-height: 120rpx;
		font-size: 28rpx;
		color: #333;
		padding: 0;
	}

	.count-btn {
		background-color: #f0f0f0;
		color: #666;
		font-size: 32rpx;
		padding: 10rpx 20rpx;
		height: auto;
		line-height: 1.5;
	}

	.reservation-notice {
		background-color: #fff;
	}

	.bottom-bar {
		background-color: #fff;
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		padding-top: 20rpx;
		padding-bottom: 30rpx;
		border-top: 1rpx solid #f0f0f0;
	}

	.submit-btn {
		background-color: #ff6b6b;
		color: #fff;
		font-size: 28rpx;
		height: auto;
		line-height: 1.5;
		padding: 20rpx 60rpx;
	}
</style>