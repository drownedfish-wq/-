<template>
	<view>
		<view v-if="loading">
			<Loading></Loading>
		</view>
		<view v-if="show">
			<view>
				<web-view :src="src"></web-view>
			</view>
		</view>
	</view>
</template>

<script>
	import Loading from './components/loading/loading.vue'
	export default {
		components: {
			Loading
		},
		data() {
			return {
				src: '',
				loading: true,
				show: false
			};
		},
		onLoad(options) {
			this.src = 'http://127.0.0.1:8082/vr?id='+options.id
			setTimeout(() => {
				this.loading = false
				this.show = true
			}, 1200)
		},
		methods: {
			cancle() {
				uni.navigateBack()
			},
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
		background: linear-gradient(-120deg, #F15BB5, #9A5CE5, #01BEFF, #00F5D4);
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
