<template>
	<view class="mine-page">
		<view v-if="!token">
			<user-login></user-login>
		</view>
		<view v-else class="mine-page__content tn-safe-area-inset-bottom">

			<!-- 顶部背景 Header -->
			<view class="mine-header">
				<!-- 背景图片 -->
				<image class="mine-header__bg-img" src="https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?w=800&q=80" mode="aspectFill"></image>
				<!-- 深色遮罩保证文字可读 -->
				<view class="mine-header__mask"></view>
				<!-- 用户信息区 -->
				<view class="mine-header__user" @click="toSet">
					<view class="mine-avatar">
						<image class="mine-avatar__img" :src="avatar" mode="aspectFill"></image>
						<view class="mine-avatar__edit">
							<text class="mine-avatar__edit-icon tn-icon-edit"></text>
						</view>
					</view>
					<view class="mine-header__info">
						<text class="mine-header__name">{{username}}</text>
						<view class="mine-header__cert" v-if="showOpen">
							<text class="mine-header__cert-icon" :class="isFace ? 'tn-icon-success-circle-fill mine-cert--pass' : 'tn-icon-close-fill mine-cert--fail'"></text>
							<text class="mine-header__cert-text">{{isFace ? '已实名认证' : '未实名认证'}}</text>
						</view>
					</view>
					<text class="mine-header__arrow tn-icon-right"></text>
				</view>
			</view>

			<!-- 主要功能快捷入口（我的发布/订单/购物车/保险） -->
			<view class="mine-quick" v-if="showOpen">
				<view class="mine-quick__item" @click="goToMyPulish">
					<view class="mine-quick__icon" style="background: linear-gradient(135deg,#FF6B35,#FF8E53);">
						<text class="tn-icon-send"></text>
					</view>
					<text class="mine-quick__label">我的发布</text>
				</view>
				<view class="mine-quick__item" @click="tn('/preferredPages/order')">
					<view class="mine-quick__icon" style="background: linear-gradient(135deg,#9B59B6,#C39BD3);">
						<text class="tn-icon-order"></text>
					</view>
					<text class="mine-quick__label">我的订单</text>
				</view>
				<view class="mine-quick__item" @click="tn('/pages/preferredPages/cart')">
					<view class="mine-quick__icon" style="background: linear-gradient(135deg,#1E88E5,#64B5F6);">
						<text class="tn-icon-cart"></text>
					</view>
					<text class="mine-quick__label">购物车</text>
				</view>
				<view class="mine-quick__item" @click="goToInsuranceList">
					<view class="mine-quick__icon" style="background: linear-gradient(135deg,#26C6DA,#80DEEA);">
						<text class="tn-icon-safe-fill"></text>
					</view>
					<text class="mine-quick__label">我的保险</text>
				</view>
			</view>

			<!-- 旅行订单卡片 -->
			<view class="mine-card" v-if="showOpen">
				<view class="mine-card__header">
					<text class="mine-card__title">旅行订单</text>
				</view>
				<view class="mine-card__grid">
					<view class="mine-grid__item" @click="goToMyRoute">
						<view class="mine-grid__icon" style="background:linear-gradient(135deg,#1E88E5,#64B5F6);">
							<text class="tn-icon-map"></text>
						</view>
						<text class="mine-grid__label">路线</text>
					</view>
					<view class="mine-grid__item" @click="goToMyTicket">
						<view class="mine-grid__icon" style="background:linear-gradient(135deg,#4CAF50,#A5D6A7);">
							<text class="tn-icon-ticket"></text>
						</view>
						<text class="mine-grid__label">车票</text>
					</view>
					<view class="mine-grid__item" @click="goToMyHotel">
						<view class="mine-grid__icon" style="background:linear-gradient(135deg,#FFC107,#FFE082);">
							<text class="tn-icon-home"></text>
						</view>
						<text class="mine-grid__label">酒店</text>
					</view>
					<view class="mine-grid__item" @click="goToMyFood">
						<view class="mine-grid__icon" style="background:linear-gradient(135deg,#E91E63,#F48FB1);">
							<text class="tn-icon-food"></text>
						</view>
						<text class="mine-grid__label">美食</text>
					</view>
				</view>
			</view>

			<!-- 社区互动卡片 -->
			<view class="mine-card">
				<view class="mine-card__header">
					<text class="mine-card__title">我的社区</text>
				</view>
				<view class="mine-card__grid">
					<view class="mine-grid__item" @click="tn('/circlePages/blogger')">
						<view class="mine-grid__icon" style="background:linear-gradient(135deg,#FF6B35,#FFD166);">
							<text class="tn-icon-caring"></text>
						</view>
						<text class="mine-grid__label">我的圈子</text>
					</view>
					<view class="mine-grid__item" @click="seeMyLike">
						<view class="mine-grid__icon" style="background:linear-gradient(135deg,#EF5350,#EF9A9A);">
							<text class="tn-icon-star"></text>
						</view>
						<text class="mine-grid__label">点赞游记</text>
					</view>
					<view class="mine-grid__item" @click="seeMySave">
						<view class="mine-grid__icon" style="background:linear-gradient(135deg,#7B1FA2,#CE93D8);">
							<text class="tn-icon-video"></text>
						</view>
						<text class="mine-grid__label">视频收藏</text>
					</view>
					<view class="mine-grid__item" @click="tn('/minePages/set')">
						<view class="mine-grid__icon" style="background:linear-gradient(135deg,#546E7A,#90A4AE);">
							<text class="tn-icon-set"></text>
						</view>
						<text class="mine-grid__label">全局设置</text>
					</view>
				</view>
			</view>

			<!-- 常用功能列表 -->
			<view class="mine-card mine-card--list">
				<view class="mine-card__header">
					<text class="mine-card__title">常用功能</text>
				</view>
				<view class="mine-list">
					<view class="mine-list__item" @click="tn('/homePages/bigModel/bigModel')">
						<view class="mine-list__icon" style="background:linear-gradient(135deg,#00BFA5,#64FFDA);">
							<text class="tn-icon-share"></text>
						</view>
						<text class="mine-list__label">智能助手</text>
						<text class="mine-list__arrow tn-icon-right"></text>
					</view>
					<view class="mine-list__divider"></view>
					<view class="mine-list__item" @click="tn('/minePages/integral')">
						<view class="mine-list__icon" style="background:linear-gradient(135deg,#FF8F00,#FFD54F);">
							<text class="tn-icon-light-fill"></text>
						</view>
						<text class="mine-list__label">我的积分</text>
						<text class="mine-list__arrow tn-icon-right"></text>
					</view>
					<view class="mine-list__divider"></view>
					<view class="mine-list__item" @click="tn('/walletPages/my-wallet')">
						<view class="mine-list__icon" style="background:linear-gradient(135deg,#2979FF,#82B1FF);">
							<text class="tn-icon-piggy-bank"></text>
						</view>
						<text class="mine-list__label">我的钱包</text>
						<text class="mine-list__arrow tn-icon-right"></text>
					</view>
					<view class="mine-list__divider" v-if="showOpen"></view>
					<view class="mine-list__item" @click="goToQRCode" v-if="showOpen">
						<view class="mine-list__icon" style="background:linear-gradient(135deg,#00897B,#80CBC4);">
							<text class="tn-icon-qr-code"></text>
						</view>
						<text class="mine-list__label">二维码名片</text>
						<text class="mine-list__arrow tn-icon-right"></text>
					</view>
					<view class="mine-list__divider"></view>
					<view class="mine-list__item" @click="address">
						<view class="mine-list__icon" style="background:linear-gradient(135deg,#F57C00,#FFCC80);">
							<text class="tn-icon-add-square"></text>
						</view>
						<text class="mine-list__label">收货地址</text>
						<text class="mine-list__arrow tn-icon-right"></text>
					</view>
					<view class="mine-list__divider"></view>
					<button class="mine-list__item mine-list__item--btn" open-type="feedback">
						<view class="mine-list__icon" style="background:linear-gradient(135deg,#5C6BC0,#9FA8DA);">
							<text class="tn-icon-comment-fill"></text>
						</view>
						<text class="mine-list__label">问题反馈</text>
						<text class="mine-list__arrow tn-icon-right"></text>
					</button>
					<view class="mine-list__divider"></view>
					<view class="mine-list__item" @click="callPhoneNumber">
						<view class="mine-list__icon" style="background:linear-gradient(135deg,#E53935,#EF9A9A);">
							<text class="tn-icon-phone-fill"></text>
						</view>
						<text class="mine-list__label">技术支持</text>
						<text class="mine-list__phone">175****6546</text>
					</view>
				</view>
			</view>

			<view class="mine-bottom-safe"></view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'Mine',
		data() {
			return {
				token: '',
				username: '',
				avatar: '',
				level: '',
				isFace:false,
				showOpen:false
			}
		},
		created() {
			this.token = uni.getStorageSync('token')
			this.queryUserById()
			this.getUserInfoById()
			this.selectUserIsFace()
			this.getPermission()
		},
		methods: {
			async getPermission() {
				const {
					data
				} = await uni.$http.get('/permission/getStatus')
				if (data && data.code == 1) {
					this.showOpen = true
				} else {
					this.showOpen = false
				}
			},
			toSet(){
				uni.redirectTo({
					url:'/minePages/set?isFace='+this.isFace
				})
			},
			seeMySave(){
                 uni.navigateTo({
                 	url:'/interestPages/my-save-video'
                 })
			},
			async selectUserIsFace(){
				const {
					data
				} = await uni.$http.get('/face/selectUserIsFace')
				if(data.code===1){
					this.isFace=true
				}else{
					this.isFace=false
				}
			},
			seeMyLike(){
				uni.navigateTo({
					url:'/interestPages/my-like-blog'
				})
			},
			goToMyPulish(){
				uni.navigateTo({
					url:'/interestPages/publish'
				})
			},
			goToInsuranceList() {
				uni.navigateTo({
					url:'/insurancePages/insurance-list?tab=1'
				})
			},
			goToMyRoute() {
				uni.navigateTo({
					url:'/routePages/route-order'
				})
			},
			goToMyTicket() {
				uni.navigateTo({
					url:'/ticketPages/ticket-order'
				})
			},
			goToMyHotel() {
				uni.navigateTo({
					url:'/hotelPages/hotel-order'
				})
			},
			goToMyFood() {
				uni.navigateTo({
					url:'/foodPages/food-order'
				})
			},
			address() {
				uni.navigateTo({
					url:'/addressPages/address'
				})
			},
			goToQRCode() {
			    uni.navigateTo({
			    	url:'/searchPages/myQRCode'
			    })
			},
			async queryUserById() {
				const {
					data
				} = await uni.$http.get('/user/queryUserById?userId=' + uni.getStorageSync('userId'))
				if (data.data) {
					this.username = data.data.username
					this.avatar = data.data.avatar
				}
			},
			async getUserInfoById() {
				const {
					data
				} = await uni.$http.get('/userInfo/getUserInfoById?userId=' + uni.getStorageSync('userId'))
				if (data.data) {
					this.level = data.data.level
				}
			},
			tn(e) {
				uni.navigateTo({
					url: e,
				});
			},
			callPhoneNumber() {
				// #ifdef MP-WEIXIN
				uni.makePhoneCall({
					phoneNumber: "17585826546",
				});
				// #endif
				// #ifdef H5
				window.location.href = 'tel:17585826546';
				// #endif
			},
		}
	}
</script>

<style lang="scss" scoped>
	// ===== 页面容器 =====
	page {
		background-color: #F2F4F8;
	}

	.mine-page {
		background-color: #F2F4F8;
		min-height: 100vh;
	}

	.mine-page__content {
		background-color: #F2F4F8;
		padding-bottom: 120rpx;
	}

	// ===== Header 用户信息区 =====
	.mine-header {
		position: relative;
		padding-bottom: 48rpx;
		border-bottom-left-radius: 48rpx;
		border-bottom-right-radius: 48rpx;
		overflow: hidden; /* 配合border-radius裁剪背景图圆角 */
		
		&__bg-img {
			position: absolute;
			top: 0; left: 0; right: 0; bottom: 0;
			width: 100%;
			height: 100%;
			z-index: 0;
		}

		&__mask {
			position: absolute;
			top: 0; left: 0; right: 0; bottom: 0;
			background: linear-gradient(160deg, rgba(20,20,40,0.60) 0%, rgba(40,20,60,0.50) 50%, rgba(80,40,20,0.40) 100%);
			z-index: 1;
		}

		&__user {
			position: relative;
			z-index: 2;
			display: flex;
			align-items: center;
			gap: 28rpx;
			/* 顶部留出状态栏高度，使用 padding 而非 margin-top 固定值 */
			margin: 0 32rpx;
			padding: 100rpx 28rpx 28rpx;
			background: transparent;
			border: none;
			border-radius: 0;
		}

		&__info {
			flex: 1;
			display: flex;
			flex-direction: column;
			gap: 10rpx;
		}

		&__name {
			font-size: 38rpx;
			font-weight: 700;
			color: #fff;
			letter-spacing: 1rpx;
		}

		&__cert {
			display: flex;
			align-items: center;
			gap: 8rpx;
		}

		&__cert-icon {
			font-size: 26rpx;
		}

		&__cert-text {
			font-size: 24rpx;
			color: rgba(255,255,255,0.85);
		}

		&__arrow {
			font-size: 28rpx;
			color: rgba(255,255,255,0.7);
		}
	}

	.mine-cert--pass { color: #A5F3C8; }
	.mine-cert--fail { color: #FFB3B3; }

	// 头像
	.mine-avatar {
		position: relative;
		flex-shrink: 0;

		&__img {
			width: 110rpx;
			height: 110rpx;
			border-radius: 50%;
			border: 4rpx solid rgba(255,255,255,0.8);
			box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.15);
			display: block;
		}

		&__edit {
			position: absolute;
			bottom: 0; right: 0;
			width: 36rpx; height: 36rpx;
			border-radius: 50%;
			background: #fff;
			display: flex;
			align-items: center;
			justify-content: center;
			box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.15);
		}

		&__edit-icon {
			font-size: 20rpx;
			color: #FF6B35;
		}
	}

	// ===== 快捷入口条（4格）=====
	/* margin-top 与 header 底部拉开距离，确保不遮挡 */
	.mine-quick {
		display: flex;
		background: #fff;
		border-radius: 28rpx;
		margin: 24rpx 24rpx 0;
		padding: 32rpx 0 28rpx;
		box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.07);

		&__item {
			flex: 1;
			display: flex;
			flex-direction: column;
			align-items: center;
			gap: 14rpx;
		}

		&__icon {
			width: 88rpx;
			height: 88rpx;
			border-radius: 24rpx;
			/* 用 line-height 居中，比 flex 更稳定 */
			line-height: 88rpx;
			text-align: center;
			font-size: 40rpx;
			color: #fff;
			box-shadow: 0 6rpx 18rpx rgba(0,0,0,0.12);
			overflow: visible;
			/* 图标 text 子元素样式 */
			> text {
				display: block;
				line-height: 88rpx;
				text-align: center;
				font-size: 40rpx;
				color: #fff;
			}
		}

		&__label {
			font-size: 24rpx;
			color: #555;
			font-weight: 500;
		}
	}

	// ===== 卡片通用 =====
	.mine-card {
		background: #fff;
		border-radius: 28rpx;
		margin: 20rpx 24rpx 0;
		padding: 0 0 24rpx;
		box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.06);
		overflow: hidden;

		&__header {
			padding: 28rpx 32rpx 20rpx;
			border-bottom: 1rpx solid #F5F5F5;
		}

		&__title {
			font-size: 30rpx;
			font-weight: 700;
			color: #222;
			position: relative;
			padding-left: 18rpx;

			&::before {
				content: '';
				position: absolute;
				left: 0; top: 50%;
				transform: translateY(-50%);
				width: 6rpx; height: 28rpx;
				border-radius: 3rpx;
				background: linear-gradient(to bottom, #FF6B35, #FFD166);
			}
		}

		&__grid {
			display: flex;
			flex-wrap: wrap;
			padding: 24rpx 16rpx 0;
		}

		&--list {
			padding-bottom: 0;
		}
	}

	// ===== 网格图标项 =====
	.mine-grid__item {
		width: 25%;
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 14rpx;
		padding: 16rpx 0 8rpx;
	}

	.mine-grid__icon {
		width: 88rpx;
		height: 88rpx;
		border-radius: 24rpx;
		/* 用 line-height 居中，比 flex 更稳定 */
		line-height: 88rpx;
		text-align: center;
		font-size: 40rpx;
		color: #fff;
		box-shadow: 0 4rpx 14rpx rgba(0,0,0,0.12);
		overflow: visible;
		/* 图标 text 子元素样式 */
		> text {
			display: block;
			line-height: 88rpx;
			text-align: center;
			font-size: 40rpx;
			color: #fff;
		}
	}

	.mine-grid__label {
		font-size: 24rpx;
		color: #555;
		font-weight: 500;
	}

	// ===== 列表项 =====
	.mine-list {
		padding: 0 24rpx;

		&__item {
			display: flex;
			align-items: center;
			gap: 22rpx;
			padding: 28rpx 0;
			background: transparent;
			border: none;
			width: 100%;
			text-align: left;
			line-height: 1;

			&--btn {
				// button reset
				padding: 28rpx 0;
				margin: 0;
				font-size: inherit;
				color: inherit;
				border-radius: 0;
				&::after { border: none; }
			}
		}

		&__icon {
			width: 72rpx;
			height: 72rpx;
			border-radius: 18rpx;
			/* 用 line-height 居中，比 flex 更稳定 */
			line-height: 72rpx;
			text-align: center;
			font-size: 34rpx;
			color: #fff;
			flex-shrink: 0;
			box-shadow: 0 3rpx 10rpx rgba(0,0,0,0.1);
			overflow: visible;
			> text {
				display: block;
				line-height: 72rpx;
				text-align: center;
				font-size: 34rpx;
				color: #fff;
			}
		}

		&__label {
			flex: 1;
			font-size: 30rpx;
			color: #222;
			font-weight: 500;
		}

		&__arrow {
			font-size: 26rpx;
			color: #ccc;
		}

		&__phone {
			font-size: 24rpx;
			color: #FF6B35;
			background: rgba(255,107,53,0.08);
			padding: 6rpx 18rpx;
			border-radius: 20rpx;
			font-weight: 500;
		}

		&__divider {
			height: 1rpx;
			background: #F5F5F5;
			margin: 0 4rpx;
		}
	}

	// ===== 底部安全区 =====
	.mine-bottom-safe {
		height: calc(120rpx + env(safe-area-inset-bottom));
	}
</style>
