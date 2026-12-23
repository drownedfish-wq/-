<template>
	<view>
		<view class="tn-navbg" :style="{height: vuex_custom_bar_height + 'px'}">
			<!-- 顶部自定义导航 -->
			<tn-nav-bar fixed alpha customBack>
				<view slot="back" class='tn-custom-nav-bar__back' @click="cancle">
					<text class='icon tn-icon-left-arrow'></text>
				</view>
				<text style="font-weight: 600;">收货地址</text>
			</tn-nav-bar>
		</view>
		<view :style="{marginTop: vuex_custom_bar_height + 'px'}">
			<view v-if="addressList.length===0" style="padding-top: 300rpx;">
				<u-empty mode="address"></u-empty>
			</view>
			<!-- color：主题色 addressList:地址管理数据 @chooseClick：选择事件 @editClick：编辑事件  -->
			<cc-addressSet :colors="colors" :addressList="addressList"  @editClick="editClick"
				@load="load"></cc-addressSet>
			<view class="save">
				<view class="btn" :style="'background:' + colors" @tap="addAddress">添加收货地址</view>
			</view>
		</view>
	</view>
</template>
<script>
	export default {
		data() {
			return {
				colors: '#dd524d',
				addressList: []
			};
		},
		onShow() {
			this.getMyAddress()
		},
		methods: {
			load() {
				this.getMyAddress()
			},
			async getMyAddress() {
				const {
					data
				} = await uni.$http.get('/address/getMyAddress')
				this.addressList = data.data
			},
			cancle() {
				uni.navigateBack()
			},
			// 编辑地址
			editClick(item) {
				uni.navigateTo({
					url: '/addressPages/update-address?id=' + item.id
				})
			},
			// 增加地址
			addAddress() {
				uni.navigateTo({
					url: '/addressPages/add-address'
				})
			},
		}
	};
</script>
<style lang="scss" scoped>
	.tn-custom-nav-bar__back {
		width: 60%;
		height: 100%;
		position: relative;
		display: flex;
		justify-content: space-evenly;
		align-items: center;
		box-sizing: border-box;
		background-color: rgba(0, 0, 0, 0.15);
		border-radius: 1000rpx;
		border: 1rpx solid rgba(255, 255, 255, 0.5);
		color: #FFFFFF;
		font-size: 18px;

		.icon {
			display: block;
			flex: 1;
			margin: auto;
			text-align: center;
		}

	}

	.tn-navbg {
		background: linear-gradient(-120deg, #0976ea, #c471f5, #f956b6, #ea7e0a);
		background-size: 500% 500%;
		animation: gradientBG 15s ease infinite;
		position: fixed;
		top: 0;
		width: 100%;
		z-index: 100;
	}

	@keyframes gradientBG {
		0% {
			background-position: 0% 50%;
		}

		50% {
			background-position: 100% 50%;
		}

		100% {
			background-position: 0% 50%;
		}
	}

	.save {
		position: fixed;
		bottom: 0;
		width: 100%;
		height: 120upx;
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.save view {
		display: flex;
	}

	.save .btn {
		box-shadow: 0upx 5upx 10upx rgba(0, 0, 0, 0.4);
		width: 70%;
		height: 80upx;
		border-radius: 80upx;
		background-color: #f23a3a;
		color: #fff;
		justify-content: center;
		align-items: center;
		font-size: 30upx;
		margin-bottom: 60px;
	}
</style>