<template>
	<view class="start-index">
		<!-- 页面内容区 -->
		<view class="tab-page-wrap">
			<view v-if="tabberPageLoadFlag[0]" :style="{display: currentIndex === 0 ? '' : 'none'}">
				<scroll-view class="custom-tabbar-page" scroll-y enable-back-to-top @scrolltolower="tabbarPageScrollLower">
					<home ref="home"></home>
				</scroll-view>
			</view>
			<view v-if="tabberPageLoadFlag[1]" :style="{display: currentIndex === 1 ? '' : 'none'}">
				<scroll-view class="custom-tabbar-page" scroll-y enable-back-to-top @scrolltolower="tabbarPageScrollLower">
					<circle-page ref="circleRef"></circle-page>
				</scroll-view>
			</view>
			<view v-if="tabberPageLoadFlag[2]" :style="{display: currentIndex === 2 ? '' : 'none'}">
				<scroll-view class="custom-tabbar-page" scroll-y enable-back-to-top @scrolltolower="tabbarPageScrollLower">
					<message ref="message"></message>
				</scroll-view>
			</view>
			<view v-if="tabberPageLoadFlag[3]" :style="{display: currentIndex === 3 ? '' : 'none'}">
				<scroll-view class="custom-tabbar-page" scroll-y enable-back-to-top @scrolltolower="tabbarPageScrollLower">
					<preferred ref="preferredRef"></preferred>
				</scroll-view>
			</view>
			<view v-if="tabberPageLoadFlag[4]" :style="{display: currentIndex === 4 ? '' : 'none'}">
				<scroll-view class="custom-tabbar-page" scroll-y enable-back-to-top @scrolltolower="tabbarPageScrollLower">
					<mine ref="mine"></mine>
				</scroll-view>
			</view>
		</view>

		<!-- 淘宝风自定义底栏 -->
		<view class="tb-tabbar" :class="{'tb-tabbar--hidden': !hiddenTabbarStatus}">
			<view class="tb-tabbar__inner">
				<view
					v-for="(item, idx) in tabbarList"
					:key="idx"
					:class="['tb-tabbar__item', currentIndex === idx ? 'tb-tabbar__item--active' : '']"
					@tap="switchTabbar(idx)"
				>
					<!-- 中间凸起按钮 -->
					<view v-if="item.out" class="tb-tabbar__center">
						<view class="tb-tabbar__center-bg">
							<image
								class="tb-tabbar__center-icon"
								:src="currentIndex === idx ? item.activeIcon : item.inactiveIcon"
								mode="aspectFit"
							></image>
						</view>
					</view>
					<!-- 普通Tab项 -->
					<template v-else>
						<view class="tb-tabbar__icon-box">
							<image
								class="tb-tabbar__icon"
								:src="currentIndex === idx ? item.activeIcon : item.inactiveIcon"
								mode="aspectFit"
							></image>
							<view v-if="currentIndex === idx" class="tb-tabbar__dot"></view>
						</view>
					</template>
					<text class="tb-tabbar__label">
						{{ item.title }}
					</text>
				</view>
			</view>
		</view>

		<!-- AI小精灵悬浮组件 -->
		<ai-sprite></ai-sprite>
	</view>
</template>

<script>
	import Home from './home.vue'
	import CirclePage from './circle.vue'
	import Message from './message.vue'
	import Mine from './mine.vue'
	import Preferred from './preferred.vue'
	import AiSprite from '@/components/ai-sprite/ai-sprite.vue'

	export default {
		components: {
			Home,
			CirclePage,
			Message,
			Mine,
			Preferred,
			AiSprite
		},
		data() {
			return {
				hiddenTabbarStatus: true,
				// 底部tabbar菜单数据
				tabbarList: [{
						title: '首页',
						activeIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/eee705da-cfa4-46e9-99fd-196735f49752.png',
						inactiveIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/d4fd713a-1a7b-45c3-b457-a9e2f6e7c0bb.png'
					},
					{
						title: '社区',
						activeIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/a7c61afa-78f8-47d4-8dc5-cbc7bf2225ab.png',
						inactiveIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/7baa0814-e60c-4111-9068-7eb55996bc1d.png',
					},
					{
						title: '消息',
						activeIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/a7c61afa-78f8-47d4-8dc5-cbc7bf2225ab.png',
						inactiveIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/7baa0814-e60c-4111-9068-7eb55996bc1d.png',
						out: true
					},
					{
						title: '周边',
						activeIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/d93f1343-aa6a-4571-9c00-185af2c285b3.png',
						inactiveIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/22c5e20b-f176-4963-989a-10bf2537eb3a.png',
					},
					{
						title: '我的',
						activeIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/891bd57c-b3bc-4bd1-b434-24af869dbaee.png',
						inactiveIcon: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/df820914-cd79-426e-aca6-ecf9d0209c71.png'
					}
				],
				// tabbar当前被选中的序号
				currentIndex: 0,
				// 自定义底栏对应页面的加载情况
				tabberPageLoadFlag: [],
				index: ''
			}
		},
		onLoad(options) {
			const index = Number(options.index || 0)
			// 根据底部tabbar菜单列表设置对应页面的加载情况
			this.tabberPageLoadFlag = this.tabbarList.map((item, tabbar_index) => {
				return index === tabbar_index
			})
			this.switchTabbar(index)
		},
		methods: {
			
			hiddenTabbar() {
				this.hiddenTabbarStatus = false
			},
			showTabbar() {
				this.hiddenTabbarStatus = true
			},
			// 切换导航
			switchTabbar(index) {
				this._switchTabbarPage(index)
				if (index !== 2) {
					this.$refs?.circleRef?.stopAllVideo()
				}
				if (index === 2) {
					 // this.$refs.message.flushed()
				}
				if (index === 1) {
					this.$nextTick(() => {
						this.$refs.circleRef.getBlogList()
					})
				}
				if (index === 3) {
					this.$nextTick(() => {
						this.$refs.preferredRef.getGoodsList()
					})
				}
				if (index === 0) {
					this.$nextTick(() => {
						this.$refs.home.getBlogList() && this.$refs.home.getRecommendUp()
					})
				}
				if (index === 4) {
					if (!uni.getStorageSync('token')) {
						uni.redirectTo({
							url: '/homePages/login/login'
						})
						return
					}
					this.$nextTick(() => {
						this.$refs.mine.queryUserById() && this.$refs.mine.getUserInfoById()
					})
				}
			},

			// 导航页面滚动到底部
			tabbarPageScrollLower(e) {
				if (this.currentIndex === 3) {
					// this.$refs.preferredRef.getRandomData && this.$refs.preferredRef.getRandomData()
				}
			},

			// 切换导航页面
			_switchTabbarPage(index) {
				const selectPageFlag = this.tabberPageLoadFlag[index]
				if (selectPageFlag === undefined) {
					return
				}
				if (selectPageFlag === false) {
					this.tabberPageLoadFlag[index] = true
				}
				this.currentIndex = index
			}
		}
	}
</script>

<style lang="scss" scoped>
	// ===== Meridian Warm：颜色走全局 token（uni.scss 注入），不再硬编码散色 =====

	// ===== 页面容器 =====
	.start-index {
		width: 100%;
		height: 100vh;
		overflow: hidden;
		display: flex;
		flex-direction: column;
		background: $warm-cream;
	}

	// ===== 页面内容区 =====
	.tab-page-wrap {
		flex: 1;
		overflow: hidden;
	}

	// 每个 tab 页的可滚动容器
	.custom-tabbar-page {
		width: 100%;
		height: calc(100vh - 110rpx - env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	// ===== 底部导航（Meridian Warm 重构）=====
	.tb-tabbar {
		flex-shrink: 0;
		background: $warm-paper;
		border-top: 1rpx solid $warm-line;
		box-shadow: 0 -2rpx 16rpx rgba(42, 38, 34, .05);
		transition: transform .3s ease, opacity .3s ease;
		padding-bottom: env(safe-area-inset-bottom);
		z-index: 100;

		&--hidden {
			transform: translateY(100%);
			opacity: 0;
			pointer-events: none;
		}

		&__inner {
			display: flex;
			align-items: flex-end;
			height: 110rpx;
			padding: 0 8rpx;
		}

		&__item {
			flex: 1;
			display: flex;
			flex-direction: column;
			align-items: center;
			justify-content: flex-end;
			padding-bottom: 8rpx;
			transition: transform .2s ease;

			&:active {
				transform: scale(.92);
			}

			&--active {
				.tb-tabbar__label {
					font-weight: 700;
					color: $warm-horizon;
				}
			}
		}

		// 普通图标
		&__icon-box {
			position: relative;
			width: 52rpx;
			height: 52rpx;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		&__icon {
			width: 48rpx;
			height: 48rpx;
		}

		&__dot {
			position: absolute;
			bottom: -2rpx;
			left: 50%;
			transform: translateX(-50%);
			width: 8rpx;
			height: 8rpx;
			border-radius: 50%;
			background: $warm-horizon;
		}

		// 中间凸起按钮（陶土渐变，去掉霓虹橙）
		&__center {
			display: flex;
			align-items: center;
			justify-content: center;
			margin-bottom: 12rpx;
		}

		&__center-bg {
			width: 100rpx;
			height: 100rpx;
			border-radius: 50%;
			background: linear-gradient(135deg, $warm-horizon, $warm-horizon-deep);
			box-shadow: 0 8rpx 24rpx rgba(199, 91, 38, .30);
			display: flex;
			align-items: center;
			justify-content: center;
			margin-top: -44rpx;
			transition: transform .2s ease, box-shadow .2s ease;

			&:active {
				transform: scale(.9);
				box-shadow: 0 4rpx 12rpx rgba(199, 91, 38, .22);
			}
		}

		&__center-icon {
			width: 52rpx;
			height: 52rpx;
		}

		// 标签文字：默认暖墨炭低明度，激活态由 &--active 覆盖
		&__label {
			font-size: 20rpx;
			line-height: 1.2;
			margin-top: 4rpx;
			color: $warm-ink-40;
			transition: color .2s ease;
		}
	}
</style>
