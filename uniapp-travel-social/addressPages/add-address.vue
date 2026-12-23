<template>
	<view>
		<view class="tn-navbg" :style="{height: vuex_custom_bar_height + 'px'}">
			<!-- 顶部自定义导航 -->
			<tn-nav-bar fixed alpha customBack>
				<view slot="back" class='tn-custom-nav-bar__back' @click="cancle">
					<text class='icon tn-icon-left-arrow'></text>
				</view>
				<text style="font-weight: 600;">新建地址</text>
			</tn-nav-bar>
		</view>
		<view :style="{marginTop: vuex_custom_bar_height + 'px'}">
			<AddressParse @addressConfirm="addressConfirm"></AddressParse>
		</view>
	</view>
</template>
<script>
	import AddressParse from '@/components/xghc-addrress/userAddress.vue'
	export default {
		data() {
			return {

			}
		},
		components: {
			AddressParse
		},
		onLoad() {

		},
		methods: {
			async addressConfirm(address) {
				if (address.name==='') {
					uni.$showMsg('姓名不能为空~')
					return
				}
				if (address.detail==='') {
					uni.$showMsg('详细地址不能为空~')
					return
				}
				if (address.region==='') {
					uni.$showMsg('所在地区不能为空~')
					return
				}
				if (address.phone==='') {
					uni.$showMsg('联系电话不能为空~')
					return
				}
				const {
					data
				} = await uni.$http.post('/address/add', address)
				if(data.code===1){
				    uni.navigateBack()
					setTimeout(()=>{
						uni.$showMsg(data.data)
					},800)
				}else{
					uni.$showMsg(data.msg)
				}
			},
			cancle() {
				uni.navigateBack()
			}
		},
	}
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
</style>