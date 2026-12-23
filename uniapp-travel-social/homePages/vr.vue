<template>
	<view>
		<view class="tn-navbg" :style="{height: vuex_custom_bar_height + 'px'}">
			<!-- 顶部自定义导航 -->
			<tn-nav-bar fixed alpha customBack>
				<view slot="back" class='tn-custom-nav-bar__back' @click="cancle">
					<text class='icon tn-icon-left-arrow'></text>
				</view>
				<text>VR专区</text>
			</tn-nav-bar>
		</view>
		<view :style="{marginTop: vuex_custom_bar_height + 'px'}">
			<view class="tn-strip-bottom">
				<vrList :list="vrList"></vrList>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				vrList: [],
				pageNum: 1,
				pageSize: 6,
			};
		},
		created() {
			this.getVrList()
		},
		methods: {
			cancle() {
				uni.navigateBack()
			},
			async getVrList() {
				const {
					data
				} = await uni.$http.get(`/vr/getAllVrList?pageNum=${this.pageNum}&pageSize=${this.pageSize}`)
				this.vrList = data.data
			},
		},
		async onReachBottom() {
			this.pageNum++
			const {
				data
			} = await uni.$http.get(`/vr/getAllVrList?pageNum=${this.pageNum}&pageSize=${this.pageSize}`)
			this.vrList = [...this.vrList, ...data.data]
			if (data.data.length == 0) {
				uni.$showMsg('客官！暂时没有更多啦~')
			}
		},
		onPullDownRefresh() {
			this.pageNum = 1
			this.getVrList()
			setTimeout(() => {
				uni.stopPullDownRefresh()
				uni.$showMsg('刷新成功~')
			}, 400)
		}
	}
</script>

<style lang="scss">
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

	/* 顶部渐变*/
	.tn-navbg {
		background: linear-gradient(-120deg, #00aa7f, #aaff00, #00ffff, #ea7e0a);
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