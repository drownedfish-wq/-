<template>
	<view>
		<view class="tn-navbg" :style="{height: vuex_custom_bar_height + 'px'}">
			<!-- 顶部自定义导航 -->
			<tn-nav-bar fixed alpha customBack>
				<view slot="back" class='tn-custom-nav-bar__back' @click="cancle">
					<text class='icon tn-icon-left-arrow'></text>
				</view>
				<text style="font-weight: 600;">编辑地址</text>
			</tn-nav-bar>
		</view>
		<view class="container" :style="{marginTop: vuex_custom_bar_height + 'px'}">
			<form @submit="formSubmit">
				<view class='addAddress'>
					<view class="pad30 mt-22">
						<view class='list borderRadius15'>
							<view class='item acea-row row-between-wrapper'>
								<view class='name'>姓名</view>
								<input type='text' placeholder='请输入姓名' name='name' v-model="userAddress.name"
									placeholder-class='placeholder'></input>
							</view>
							<view class='item acea-row row-between-wrapper'>
								<view class='name'>联系电话</view>
								<input type='number' placeholder='请输入联系电话' name="phone" v-model='userAddress.phone'
									placeholder-class='placeholder' pattern="\d*"></input>
							</view>
							<view class='item acea-row row-between-wrapper'>
								<view class='name'>所在地区</view>
								<view class="address acea-row row-between">
									<input type='text' placeholder='请填写具体地址' name='region'
										placeholder-class='placeholder' v-model='userAddress.region'
										class="detail"></input>
								</view>
							</view>
							<view class='item acea-row row-between-wrapper'>
								<view class='name'>详细地址</view>
								<view class="address">
									<input type='text' placeholder='请填写具体地址' name='detail'
										placeholder-class='placeholder' v-model='userAddress.detail'
										class="detail"></input>
								</view>
							</view>
							<view class='item acea-row row-between-wrapper'>
								<view class='name'>设为默认</view>
								<view>
									<u-switch v-model="userAddress.isDefault"></u-switch>
								</view>
							</view>
						</view>
					</view>
					<button class='keepBnt bg-color' form-type="submit">立即保存</button>
				</view>
			</form>
		</view>
	</view>
</template>
<script>
	export default {
		data() {
			return {
				id: '',
				userAddress: {
					id: '',
					name: "",
					phone: "",
					region: "",
					detail: "",
					isDefault: false
				}, //地址详情
			}
		},
		onLoad(options) {
			this.id = options.id
			this.$nextTick(() => {
				this.getAddressById()
			})
		},
		methods: {
			async getAddressById() {
				const {
					data
				} = await uni.$http.get('/address/getAddressById/' + this.id)
				this.userAddress = data.data
			},
			async formSubmit() {
				if (this.userAddress.name === '') {
					uni.$showMsg('姓名不能为空~')
					return
				}
				if (this.userAddress.detail === '') {
					uni.$showMsg('详细地址不能为空~')
					return
				}
				if (this.userAddress.region === '') {
					uni.$showMsg('所在地区不能为空~')
					return
				}
				if (this.userAddress.phone === '') {
					uni.$showMsg('联系电话不能为空~')
					return
				}
				const {
					data
				} = await uni.$http.put('/address/update', this.userAddress)
				if (data.code === 1) {
					uni.navigateBack()
					setTimeout(() => {
						uni.$showMsg('编辑成功~')
					}, 800)
				} else {
					uni.$showMsg(data.msg)
				}
			},
			cancle() {
				uni.navigateBack()
			}
		}
	}
</script>
<style scoped lang="scss">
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

	.container {
		background-color: #f5f5f5;
		height: 100vh;
		padding-top: 10rpx;
	}

	.pad30 {
		padding: 0 30rpx
	}

	.p_center {
		text-align: center;
	}

	.acea-row {
		display: flex;
	}

	.row-middle {
		align-items: center
	}

	.row-between-wrapper {
		align-items: center;
		justify-content: space-between
	}

	.borderRadius15 {
		border-radius: 15rpx !important;
	}

	.fontcolor {
		color: var(--view-theme);
	}

	.addAddress .list {
		background-color: #fff;
	}

	.addAddress .list .item {
		padding: 30rpx;
		border-top: 1rpx solid #eee;
		position: relative;
	}

	.addAddress .list .item .detail {
		width: 368rpx;
	}

	.addAddress .list .item .location {
		position: absolute;
		right: 46rpx;
		top: 50%;
		margin-top: -40rpx !important;
		font-size: 24rpx;
		text-align: center;
	}

	.addAddress .list .item .icon-dizhi {
		font-size: 36rpx !important;
	}

	.addAddress .list .item .name {
		width: 195rpx;
		font-size: 30rpx;
		color: #333;
	}

	.addAddress .list .item .address {
		flex: 1;
	}

	.addAddress .list .item .address .addressCon {
		width: 360rpx;
	}

	.addAddress .list .item .address .addressCon .tip {
		font-size: 21rpx;
		margin-top: 4rpx;
	}

	.addAddress .list .item input {
		// width: 475rpx;
		flex: 1;
		font-size: 30rpx;
	}

	.placeholder {
		color: #ccc;
	}

	.addAddress .list .item .picker {
		width: 430rpx;
		font-size: 30rpx;
	}

	.addAddress .list .item .iconfont {
		font-size: 30rpx;
		margin-top: 4rpx;
	}

	.addAddress .default {
		padding: 0 30rpx;
		height: 90rpx;
		background-color: #fff;
	}

	.addAddress .default checkbox {
		margin-right: 15rpx;
	}

	.addAddress .keepBnt {
		width: 690rpx;
		height: 86rpx;
		border-radius: 50rpx;
		text-align: center;
		line-height: 86rpx;
		margin: 50rpx auto;
		font-size: 32rpx;
		color: #fff;
	}


	.mt-22 {
		margin-top: 22rpx;
	}

	.bg-color {
		background-color: #dd524d;
	}

	.address_val {
		padding: 10rpx 30rpx;
		min-height: 90rpx;
		background-color: #fff;
	}
</style>