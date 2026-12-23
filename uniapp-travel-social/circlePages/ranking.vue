<template>
	<view class="main">
		<tn-nav-bar fixed alpha customBack>
			<view slot="back" class='tn-custom-nav-bar__back' @click="goBack">
				<text class='icon tn-icon-left'></text>
				<text class='icon tn-icon-home-capsule-fill'></text>
			</view>
			<view slots="right" class="custom-nav__back" style="width: 310rpx;margin-left: 20rpx;">
				<tn-tabs :list="tabs" :isScroll="false" :current="current" name="name" @change="change"
					activeColor="#fff" :bold="true"></tn-tabs>
			</view>
		</tn-nav-bar>
		<view class="page" :style="{paddingTop: vuex_custom_bar_height + 'px'}">
			<view class="ranking">
				<view class="rangking-title">
					<text>排名</text>
					<text>昵称</text>
					<text>热度</text>
				</view>
				<view class="ranking-list">
					<view class="ranking-list-item" v-for="(item, key) in list" :key="item.userId">
						<view v-if="key < 3" class="ranking-list-number">
							<image :src="`../static/img/${key+1}.png`"></image>
						</view>
						<view v-else class="ranking-list-number">
							<text>{{key + 1}}</text>
						</view>
						<view class="ranking-list-nickname" @click="seeUser(item.userId)">
							<image :src="item.avatar"></image>
							<text>{{item.username}}</text>
						</view>
						<tn-count-to :startVal="0" :endVal="item.likedCount" fontColor="#555"
							fontSize="34"></tn-count-to>
					</view>
				</view>
			</view>
			<view style="text-align: center;">
				<text>
					tips:(热度每十分钟更新一次)
				</text>
			</view>
		</view>
		<view class="tabbar footerfixed dd-glass" v-if="userId">
			<view class="tn-flex tn-flex-row-between tn-flex-col-center">
				<view class="justify-content-item tn-margin-top">
					<view class="tn-flex tn-flex-row-center tn-flex-col-center">
						<view class="tn-flex tn-flex-row-center tn-flex-col-center">
							<view class="avatar-all" style="margin-left: 70rpx;">
								<view class="tn-shadow-blur"
									:style="{backgroundImage: 'url(' + avatar + ')', backgroundSize:'cover',width:'80rpx',height:'80rpx'}">
								</view>
							</view>
							<view class="tn-padding-right tn-text-ellipsis">
								<view class="tn-padding-right tn-padding-left-sm tn-text-bold tn-text-lg">{{username}}
								</view>
							</view>
						</view>
					</view>
				</view>
				<!-- <view class="justify-content-item tn-flex-row-center tn-margin-top tn-padding-right">
					<text class="tn-text-xl tn-padding-right">{{likedCount}}</text>
					<text class="tn-icon-fire icon-ranking"></text>
				</view> -->
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				current: 0,
				userId: uni.getStorageSync('userId'),
				username: '',
				avatar: '',
				likedCount: 0,
				tabs: [{
						name: '获赞榜'
					},
					{
						name: '活跃榜'
					},
					{
						name: '话痨榜'
					}
				],
				list: []
			}
		},
		methods: {
			goBack() {
				uni.navigateBack()
			},
			async getMyself() {
				const {
					data
				} = await uni.$http.get('/user/queryUserById?userId=' + this.userId)
				this.username = data.data.username
				this.avatar = data.data.avatar
			},
			async getUp() {
				const {
					data
				} = await uni.$http.get('/userInfo/getLikeRanking?pageNum=1' + '&pageSize=9')
				this.list = data.data
			},
			
			async getActiveRanking(){
				const {
					data
				} = await uni.$http.get('/userInfo/getActiveRanking')
				this.list = data.data
			},
			
			async getSpeakRanking(){
				const {
					data
				} = await uni.$http.get('/userInfo/getSpeakRanking')
				this.list = data.data
			},
			

			change(e) {
				switch (e) {
					case 0:
						this.current = 0
						this.getUp()
						break;
					case 1:
						this.current = 1
						this.getActiveRanking()
						break;
					case 2:
						this.current = 2
						this.getSpeakRanking()
						break;
				}
			},
			seeUser(userId) {
				uni.navigateTo({
					url: '/searchPages/userHome?userId=' + userId
				})
			}
		},
		created() {
			this.getUp()
			this.getMyself();
		}
	}
</script>

<style lang="scss" scoped>
	.main {
		position: relative;
		width: 100vw;
		height: 100vh;
		top: 0;
		background: linear-gradient(-120deg, #F15BB5, #9A5CE5, #01BEFF, #00F5D4);
		background-size: 100% 100%;
		animation: gradientBG 5s ease infinite;
	}

	/* 胶囊*/
	.tn-custom-nav-bar__back {
		width: 100%;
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

		&:before {
			content: " ";
			width: 1rpx;
			height: 110%;
			position: absolute;
			top: 22.5%;
			left: 0;
			right: 0;
			margin: auto;
			transform: scale(0.5);
			transform-origin: 0 0;
			pointer-events: none;
			box-sizing: border-box;
			opacity: 0.7;
			background-color: #FFFFFF;
		}
	}

	.page {
		padding-bottom: 20rpx;

		.tab {
			width: 700rpx;
			margin: auto;
			display: flex;
			justify-content: center;
			align-items: flex-end;
			padding: 25rpx;

			text {
				display: block;
				width: 120rpx;
				height: 60rpx;
				line-height: 60rpx;
				text-align: center;
				color: #fff;
				font-size: 14px;
			}

			.tab-active {
				font-size: 16px;
				font-weight: bold;
				position: relative;

				&::after {
					content: '';
					width: 40rpx;
					height: 6rpx;
					border-radius: 4rpx;
					background: #fff;
					position: absolute;
					left: 40rpx;
					bottom: 0;
				}
			}

		}

		.ranking {
			width: 700rpx;
			border-radius: 30rpx;
			margin: auto;
			box-sizing: border-box;
			padding: 20rpx;

			.rangking-title {
				display: flex;
				font-size: 12px;
				color: #f0f0f0;
				height: 50rpx;
				line-height: 50rpx;

				text {
					display: block;
					width: 100rpx;
					text-align: center;

					&:nth-child(2) {
						box-sizing: border-box;
						padding-left: 20rpx;
						text-align: left;
						width: calc(100% - 200rpx);
					}
				}
			}

			.ranking-list-item {
				height: 110rpx;
				border-radius: 20rpx;
				display: flex;
				align-items: center;
				font-size: 14px;
				background: rgba(255, 255, 255, 0.7);
				margin: 16rpx 0;

				&:nth-child(1) {
					background: #efb300;
				}

				&:nth-child(2) {
					background: #b4b0b0;
				}

				&:nth-child(3) {
					background: #e37d19;
				}

				.ranking-list-number {
					width: 100rpx;
					color: #777;
					display: flex;
					justify-content: center;

					image {
						width: 50rpx;
						height: 50rpx;
					}
				}

				.ranking-list-score {
					display: block;
					width: 100rpx;
					color: #555;
					font-size: 16px;
					text-align: center;
				}

				.ranking-list-nickname {
					display: flex;
					align-items: center;
					width: calc(100% - 200rpx);
					box-sizing: border-box;
					padding-left: 20rpx;

					image {
						width: 80rpx;
						height: 80rpx;
						border-radius: 50%;
						margin-right: 20rpx;
					}

					text {
						width: auto;
					}
				}
			}
		}
	}

	/* 底部 start*/
	.footerfixed {
		position: fixed;
		width: 100%;
		bottom: 0;
		z-index: 999;
		background-color: rgba(255, 255, 255, 0.5);
		box-shadow: 0rpx 0rpx 30rpx 0rpx rgba(0, 0, 0, 0.07);
	}

	.tabbar {
		align-items: center;
		min-height: 120rpx;
		padding: 0;
		height: calc(120rpx + env(safe-area-inset-bottom) / 2);
		padding-bottom: calc(20rpx + env(safe-area-inset-bottom) / 2);
		padding-left: 10rpx;
		padding-right: 10rpx;
	}

	/* 毛玻璃*/
	.dd-glass {
		width: 100%;
		backdrop-filter: blur(20rpx);
		-webkit-backdrop-filter: blur(20rpx);
	}
</style>