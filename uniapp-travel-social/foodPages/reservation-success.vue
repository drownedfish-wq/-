<template>
	<view class="reservation-success-page tn-safe-area-inset-bottom tn-flex tn-flex-col-center">
		<!-- 顶部自定义导航 -->
		<tn-nav-bar fixed alpha :isBack="false" :bottomShadow="false">
			<view class="custom-nav tn-flex tn-flex-col-center tn-flex-row-center">
				<view class="custom-nav__title">
					<text class="tn-text-xl tn-color-white tn-font-bold">预订成功</text>
				</view>
			</view>
		</tn-nav-bar>

		<!-- 成功提示 -->
		<view class="success-content tn-margin-top">
			<view class="success-icon">
				<image src="https://img.51miz.com/Element/00/73/63/57/389E3441_E736357_321a2c99.png" mode="aspectFit"></image>
			</view>

			<view class="success-text tn-margin-top">
				<view class="success-text__title tn-text-xxl tn-color-black tn-font-bold">预订成功</view>
				<view class="success-text__desc tn-text tn-color-grey tn-margin-top">
					我们已向您的手机发送预订信息
				</view>
			</view>

			<!-- 预订详情卡片 -->
			<view class="reservation-card tn-margin-top">
				<view class="card-header tn-padding tn-flex tn-flex-row-between">
					<view class="card-header__title tn-text-lg tn-color-black tn-font-bold">预订信息</view>
					<view class="card-header__status tn-text-sm tn-color-green">待使用</view>
				</view>

				<view class="card-body tn-padding">
					<!-- 美食名称 -->
					<view class="info-item tn-flex tn-flex-row-between">
						<view class="info-item__label tn-text tn-color-grey">美食名称</view>
						<view class="info-item__value tn-text tn-color-black">西湖醋鱼</view>
					</view>

					<!-- 预订时间 -->
					<view class="info-item tn-flex tn-flex-row-between tn-margin-top">
						<view class="info-item__label tn-text tn-color-grey">预订时间</view>
						<view class="info-item__value tn-text tn-color-black">{{ reservationDateTime }}</view>
					</view>

					<!-- 用餐人数 -->
					<view class="info-item tn-flex tn-flex-row-between tn-margin-top">
						<view class="info-item__label tn-text tn-color-grey">用餐人数</view>
						<view class="info-item__value tn-text tn-color-black">2人</view>
					</view>

					<!-- 联系人 -->
					<view class="info-item tn-flex tn-flex-row-between tn-margin-top">
						<view class="info-item__label tn-text tn-color-grey">联系人</view>
						<view class="info-item__value tn-text tn-color-black">张先生</view>
					</view>

					<!-- 联系电话 -->
					<view class="info-item tn-flex tn-flex-row-between tn-margin-top">
						<view class="info-item__label tn-text tn-color-grey">联系电话</view>
						<view class="info-item__value tn-text tn-color-black">138****8888</view>
					</view>

					<!-- 订单金额 -->
					<view class="info-item tn-flex tn-flex-row-between tn-margin-top">
						<view class="info-item__label tn-text tn-color-grey">订单金额</view>
						<view class="info-item__value tn-text-lg tn-color-red tn-font-bold">¥176.00</view>
					</view>

					<!-- 订单号 -->
					<view class="info-item tn-flex tn-flex-row-between tn-margin-top">
						<view class="info-item__label tn-text tn-color-grey">订单号</view>
						<view class="info-item__value tn-text-sm tn-color-grey">2024011500012345</view>
					</view>
				</view>
			</view>

			<!-- 提示信息 -->
			<view class="tips tn-margin-top">
				<view class="tips-item tn-flex tn-flex-row-left tn-margin-bottom-xs">
					<view class="tn-icon-exclamation-circle tn-color-orange tn-text-sm"></view>
					<text class="tn-text-sm tn-color-grey tn-padding-left-xs">请在预订时间前到达餐厅</text>
				</view>
				<view class="tips-item tn-flex tn-flex-row-left tn-margin-bottom-xs">
					<view class="tn-icon-exclamation-circle tn-color-orange tn-text-sm"></view>
					<text class="tn-text-sm tn-color-grey tn-padding-left-xs">如需取消，请提前2小时联系餐厅</text>
				</view>
				<view class="tips-item tn-flex tn-flex-row-left">
					<view class="tn-icon-exclamation-circle tn-color-orange tn-text-sm"></view>
					<text class="tn-text-sm tn-color-grey tn-padding-left-xs">到达餐厅后，请出示预订信息</text>
				</view>
			</view>

			<!-- 操作按钮 -->
			<view class="action-buttons tn-margin-top">
				<button class="action-btn primary tn-width-full tn-margin-bottom" type="primary" @click="viewReservation">
					查看我的预订
				</button>
				<button class="action-btn default tn-width-full" type="default" @click="backToList">
					返回美食列表
				</button>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'ReservationSuccess',
		data() {
			return {
				reservationDateTime: ''
			}
		},
		onLoad() {
			// 设置默认的预订时间为当前时间加1小时
			const now = new Date();
			now.setHours(now.getHours() + 1);
			const year = now.getFullYear();
			const month = String(now.getMonth() + 1).padStart(2, '0');
			const day = String(now.getDate()).padStart(2, '0');
			const hours = String(now.getHours()).padStart(2, '0');
			const minutes = String(now.getMinutes()).padStart(2, '0');
			this.reservationDateTime = `${year}-${month}-${day} ${hours}:${minutes}`;
		},
		methods: {
			// 查看我的预订
			viewReservation() {
				uni.navigateTo({
					url: '/minePages/orders?type=food'
				});
			},
			// 返回美食列表
			backToList() {
				uni.navigateTo({
					url: '/foodPages/food-list'
				});
			}
		}
	}
</script>

<style lang="scss" scoped>
	.reservation-success-page {
		background-color: #f8f8f8;
		min-height: 100vh;
	}

	.success-content {
		padding-top: 120rpx;
		padding-left: 40rpx;
		padding-right: 40rpx;
	}

	.success-icon {
		height: 200rpx;
		width: 200rpx;
		margin: 0 auto;
	}

	.success-icon image {
		height: 100%;
		width: 100%;
	}

	.success-text {
		text-align: center;
	}

	.reservation-card {
		background-color: #fff;
		border-radius: 20rpx;
		overflow: hidden;
		box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
	}

	.info-item {
		padding: 10rpx 0;
	}

	.tips {
		padding: 20rpx;
		background-color: #fff3cd;
		border-radius: 15rpx;
	}

	.action-buttons {
		padding: 20rpx 0;
	}

	.action-btn {
		font-size: 28rpx;
		padding: 20rpx;
		height: auto;
		line-height: 1.5;
	}

	.action-btn.primary {
		background-color: #ff6b6b;
		color: #fff;
	}

	.action-btn.default {
		background-color: #f0f0f0;
		color: #666;
	}
</style>