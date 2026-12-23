<template>
	<view class="at-root">
		<!-- ===== Hero 区域 ===== -->
		<view class="at-hero">
			<swiper class="at-hero__swiper" :circular="true" :autoplay="true" duration="500" interval="3000"
				@change="onSwiperChange">
				<swiper-item v-for="(img, i) in swiperList" :key="i">
					<image :src="img.image" mode="aspectFill" class="at-hero__img"></image>
				</swiper-item>
			</swiper>
			<view class="at-hero__overlay-top"></view>
			<view class="at-hero__overlay-bottom"></view>

			<!-- 导航栏（玻璃态） -->
			<view class="at-nav" :style="{ paddingTop: statusBarH + 'px', height: (statusBarH + 44) + 'px' }">
				<view class="at-nav__back" @click="goBack">
					<uni-icons type="back" size="20" color="#fff"></uni-icons>
				</view>
				<text class="at-nav__title">景点详情</text>
			</view>

			<!-- 底部信息浮层 -->
			<view class="at-hero__info" :style="{ top: (statusBarH + 44 + 8) + 'px' }">
				<view class="at-hero__dots">
					<view v-for="(img, i) in swiperList" :key="i" class="at-hero__dot"
						:class="{ 'at-hero__dot--active': swiperCur === i }"></view>
				</view>
			</view>
		</view>

		<!-- ===== 信息主体 ===== -->
		<view class="at-body">
			<!-- 名称 + 评分 卡片 -->
			<view class="at-card at-card--name">
				<view class="at-name-row">
					<text class="at-name">{{ attractionInfo.name || '加载中...' }}</text>
					<view class="at-rate-wrap">
						<text class="at-rate-num">{{ attractionInfo.rate || 0 }}.0</text>
						<text class="at-rate-label">分</text>
					</view>
				</view>
				<view class="at-star-row">
					<u-rate count="5" :value="attractionInfo.rate || 0" :readonly="true" size="18" gutter="4"
						activeColor="#FF6B35"></u-rate>
				</view>
			</view>

			<!-- 地址导航 -->
			<view class="at-card at-card--location" @click="openMap(attractionInfo.location)">
				<view class="at-loc-icon">
					<uni-icons type="map-pin" size="18" color="#118AB2"></uni-icons>
				</view>
				<text class="at-loc-text">{{ attractionInfo.address || '暂无地址信息' }}</text>
				<view class="at-loc-btn">
					<text class="at-loc-btn__text">导航</text>
				</view>
			</view>

			<!-- 景点介绍 -->
			<view class="at-card at-card--desc">
				<view class="at-section-head">
					<view class="at-section-head__bar"></view>
					<text class="at-section-head__title">景点介绍</text>
				</view>
				<u-read-more :toggle="true" ref="uReadMore" showHeight="200">
					<u-parse :content="attractionInfo.introduce || ''" @load="load"></u-parse>
				</u-read-more>
			</view>

			<!-- 门票价格 -->
			<view class="at-card at-card--price">
				<view class="at-section-head">
					<view class="at-section-head__bar at-section-head__bar--orange"></view>
					<text class="at-section-head__title">门票价格</text>
				</view>
				<view class="at-price-row">
					<text class="at-price">{{ attractionInfo.price || '暂无' }}</text>
					<text class="at-price-unit">{{ attractionInfo.price ? '/人' : '' }}</text>
				</view>
			</view>

			<!-- 底部间距 -->
			<view class="at-bottom-pad"></view>
		</view>

		<!-- ===== 底部操作栏 ===== -->
		<view class="at-action-bar" :style="{ paddingBottom: safeBottom + 'px' }">
			<view class="at-action-item" @click="openMap(attractionInfo.location)">
				<uni-icons type="map" size="22" color="#118AB2"></uni-icons>
				<text class="at-action-item__label">导航</text>
			</view>
			<view class="at-action-item" @click="shareAttraction">
				<uni-icons type="redo" size="22" color="#FF6B35"></uni-icons>
				<text class="at-action-item__label">分享</text>
			</view>
			<view class="at-action-item" @click="collectAttraction">
				<uni-icons :type="collected ? 'heart-filled' : 'heart'" size="22"
					:color="collected ? '#EF4444' : '#6b7280'"></uni-icons>
				<text class="at-action-item__label" :class="{ 'at-action-item__label--active': collected }">收藏</text>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				attractionInfo: {},
				swiperList: [],
				swiperCur: 0,
				statusBarH: 0,
				safeBottom: 0,
				collected: false
			};
		},
		methods: {
			goBack() {
				uni.navigateBack();
			},
			onSwiperChange(e) {
				this.swiperCur = e.detail.current;
			},
			load() {
				this.$refs.uReadMore && this.$refs.uReadMore.init();
			},
			async getAttractionsById(attractionId) {
				const {
					data
				} = await uni.$http.get('/attractions/getAttractionsById/' + attractionId)
				if (data.code === 1) {
					const images = data.data.image.split(',')
					for (var i = 0; i < images.length; i++) {
						this.swiperList.push({
							image: images[i]
						})
					}
					this.attractionInfo = data.data
				} else {
					uni.$showMsg('获取失败!')
				}
			},
			openMap(location) {
				if (!location) return uni.showToast({ title: '暂无位置信息', icon: 'none' });
				const locations = location.split(',')
				const lon = locations[0]
				const lat = locations[1]
				uni.getLocation({
					success: res => {
						uni.openLocation({
							latitude: parseFloat(lat),
							longitude: parseFloat(lon),
							scale: 18
						})
					}
				})
			},
			shareAttraction() {
				uni.showActionSheet({
					itemList: ['复制景点名称', '分享到社区'],
					success: ({ tapIndex }) => {
						if (tapIndex === 0) {
							uni.setClipboardData({
								data: this.attractionInfo.name || '',
								success: () => uni.showToast({ title: '已复制', icon: 'success' })
							});
						} else if (tapIndex === 1) {
							uni.navigateTo({
								url: '/circlePages/create?summary=' + encodeURIComponent(this.attractionInfo.name || '')
							});
						}
					}
				});
			},
			collectAttraction() {
				this.collected = !this.collected;
				uni.showToast({
					title: this.collected ? '已收藏' : '已取消',
					icon: 'none'
				});
			}
		},
		onLoad(options) {
			try {
				const info = uni.getSystemInfoSync();
				this.statusBarH = info.statusBarHeight || 0;
				this.safeBottom = info.safeAreaInsets ? info.safeAreaInsets.bottom : 0;
			} catch (e) { this.statusBarH = 20; this.safeBottom = 0; }
			this.getAttractionsById(options.attractionId)
		}
	}
</script>

<style lang="scss" scoped>
// =====================
//  Token
// =====================
$blue:     #118AB2;
$blue-d:   #0a6e93;
$orange:   #FF6B35;
$orange-l: #FFD166;
$green:    #06D6A0;
$text:     #1f2937;
$text-s:   #6b7280;
$border:   #e5e7eb;
$bg:       #f5f7fa;
$white:    #ffffff;
$radius:   24rpx;
$shadow:   0 8rpx 32rpx rgba(10,37,64,.12);

// =====================
//  Root
// =====================
.at-root {
	width: 100vw;
	min-height: 100vh;
	background: $bg;
	position: relative;
}

// =====================
//  Hero
// =====================
.at-hero {
	position: relative;
	width: 100%;
	height: 480rpx;
	overflow: hidden;

	&__swiper {
		position: absolute;
		top: 0; left: 0; right: 0; bottom: 0;
		width: 100%; height: 100%;
	}

	&__img {
		width: 100%; height: 100%;
		display: block;
	}

	&__overlay-top {
		position: absolute;
		top: 0; left: 0; right: 0;
		height: 200rpx;
		background: linear-gradient(to bottom, rgba(0,0,0,0.45) 0%, transparent 100%);
		z-index: 2;
		pointer-events: none;
	}

	&__overlay-bottom {
		position: absolute;
		bottom: 0; left: 0; right: 0;
		height: 220rpx;
		background: linear-gradient(to top, rgba(0,0,0,0.55) 0%, transparent 100%);
		z-index: 2;
		pointer-events: none;
	}

	&__info {
		position: absolute;
		right: 28rpx;
		z-index: 5;
	}

	&__dots {
		display: flex;
		gap: 8rpx;
	}

	&__dot {
		width: 12rpx; height: 12rpx;
		border-radius: 50%;
		background: rgba(255,255,255,0.5);
		transition: all .3s ease;

		&--active {
			width: 32rpx;
			border-radius: 12rpx;
			background: linear-gradient(90deg, $orange, $orange-l);
		}
	}
}

// =====================
//  Nav
// =====================
.at-nav {
	position: absolute;
	top: 0; left: 0; right: 0;
	display: flex;
	align-items: center;
	padding: 0 20rpx;
	z-index: 10;

	&__back {
		width: 64rpx; height: 64rpx;
		display: flex; align-items: center; justify-content: center;
		background: rgba(0,0,0,0.2);
		border-radius: 50%;
		border: 1rpx solid rgba(255,255,255,0.3);
		backdrop-filter: blur(6px);
		flex-shrink: 0;
		&:active { background: rgba(0,0,0,0.35); }
	}

	&__title {
		flex: 1;
		text-align: center;
		font-size: 32rpx;
		font-weight: 600;
		color: #fff;
		text-shadow: 0 2rpx 8rpx rgba(0,0,0,0.3);
	}
}

// =====================
//  Body
// =====================
.at-body {
	padding: 0 20rpx;
	position: relative;
	z-index: 3;
	margin-top: -60rpx;
}

// =====================
//  Card
// =====================
.at-card {
	background: $white;
	border-radius: $radius;
	padding: 28rpx 24rpx;
	margin-bottom: 16rpx;
	box-shadow: $shadow;

	&--name {
		display: flex;
		flex-direction: column;
		gap: 12rpx;
	}

	&--location {
		display: flex;
		align-items: center;
		gap: 12rpx;
		&:active { background: #f8fafc; }
	}

	&--desc {
		// 
	}

	&--price {
		//
	}
}

// =====================
//  Name & Rate
// =====================
.at-name-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.at-name {
	font-size: 38rpx;
	font-weight: 700;
	color: $text;
	flex: 1;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.at-rate-wrap {
	display: flex;
	align-items: baseline;
	gap: 4rpx;
	flex-shrink: 0;
}

.at-rate-num {
	font-size: 36rpx;
	font-weight: 800;
	color: $orange;
}

.at-rate-label {
	font-size: 22rpx;
	color: $orange;
	font-weight: 600;
}

.at-star-row {
	display: flex;
	align-items: center;
}

// =====================
//  Location
// =====================
.at-loc-icon {
	width: 48rpx; height: 48rpx;
	display: flex; align-items: center; justify-content: center;
	background: rgba(17,138,178,0.08);
	border-radius: 12rpx;
	flex-shrink: 0;
}

.at-loc-text {
	flex: 1;
	font-size: 26rpx;
	color: $text-s;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.at-loc-btn {
	height: 56rpx;
	padding: 0 24rpx;
	display: flex; align-items: center; justify-content: center;
	background: linear-gradient(135deg, $blue, $blue-d);
	border-radius: 28rpx;
	flex-shrink: 0;
	box-shadow: 0 4rpx 12rpx rgba(17,138,178,0.3);

	&__text {
		font-size: 24rpx;
		color: #fff;
		font-weight: 600;
	}
}

// =====================
//  Section Head
// =====================
.at-section-head {
	display: flex;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 20rpx;

	&__bar {
		width: 8rpx;
		height: 32rpx;
		border-radius: 4rpx;
		background: linear-gradient(180deg, $blue, $green);
		flex-shrink: 0;

		&--orange {
			background: linear-gradient(180deg, $orange, $orange-l);
		}
	}

	&__title {
		font-size: 30rpx;
		font-weight: 700;
		color: $text;
	}
}

// =====================
//  Price
// =====================
.at-price-row {
	display: flex;
	align-items: baseline;
	gap: 4rpx;
}

.at-price {
	font-size: 42rpx;
	font-weight: 800;
	color: $blue;
}

.at-price-unit {
	font-size: 24rpx;
	color: $text-s;
}

// =====================
//  Action Bar
// =====================
.at-action-bar {
	position: fixed;
	bottom: 0; left: 0; right: 0;
	display: flex;
	align-items: center;
	gap: 0;
	background: $white;
	border-top: 1rpx solid $border;
	padding: 12rpx 20rpx 0;
	z-index: 100;
	box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.05);
}

.at-action-item {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 4rpx;
	padding: 8rpx 0;

	&__label {
		font-size: 22rpx;
		color: $text-s;

		&--active {
			color: #EF4444;
			font-weight: 600;
		}
	}

	&:active {
		opacity: 0.7;
	}
}

// =====================
//  Misc
// =====================
.at-bottom-pad {
	height: 120rpx;
}
</style>
