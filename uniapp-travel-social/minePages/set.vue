<template>
	<view class="template-set">
		<!-- 顶部自定义导航 -->
		<tn-nav-bar fixed alpha customBack>
			<view slot="back" class='tn-custom-nav-bar__back' @click="goBack">
				<text class='icon tn-icon-left-arrow'></text>
			</view>
		</tn-nav-bar>

		<view class="tn-margin-top" :style="{paddingTop: vuex_custom_bar_height + 'px'}">
			<view class="tn-flex tn-flex-row-between tn-strip-bottom-min tn-padding" @click="toFace" v-if="showOpen">
				<view class="justify-content-item">
					<view class="tn-text-bold tn-text-lg">
						实名认证
					</view>
					<view class="tn-color-gray tn-padding-top-xs">
						认证之后，更具魅力
					</view>
				</view>
				<view class="justify-content-item tn-text-lg tn-color-grey">
					<view class="tn-icon-right tn-padding-top"></view>
				</view>
			</view>

			<view class="tn-flex tn-flex-row-between tn-strip-bottom-min tn-padding" @click="tn('/myPages/avatar')">
				<view class="justify-content-item">
					<view class="tn-text-bold tn-text-lg">
						用户头像
					</view>
					<view class="tn-color-gray tn-padding-top-xs">
						有趣的头像，百里挑一
					</view>
				</view>
				<view class="justify-content-item tn-text-lg tn-color-grey">
					<view class="tn-icon-right tn-padding-top"></view>
				</view>
			</view>

			<view class="tn-flex tn-flex-row-between tn-strip-bottom tn-padding" @click="tn('/minePages/safety')">
				<view class="justify-content-item">
					<view class="tn-text-bold tn-text-lg">
						账号安全
					</view>
					<view class="tn-color-gray tn-padding-top-xs">
						修改用户昵称、密码
					</view>
				</view>
				<view class="justify-content-item tn-text-lg tn-color-grey">
					<view class="tn-icon-right tn-padding-top"></view>
				</view>
			</view>

			<view class="tn-flex tn-flex-row-between tn-strip-bottom-min tn-padding" @click="toLocalGuide">
				<view class="justify-content-item">
					<view class="tn-text-bold tn-text-lg">
						申请本地向导
					</view>
					<view class="tn-color-gray tn-padding-top-xs">
						成为达人，让更多人发现你的城市
					</view>
				</view>
				<view class="justify-content-item tn-text-lg tn-color-grey">
					<view class="tn-icon-right tn-padding-top"></view>
				</view>
			</view>

			<view class="tn-flex tn-flex-row-between tn-strip-bottom-min tn-padding tn-margin-top-xs"
				v-for="(item, index) in setList" :key="index" @click="tn(item.url)">
				<view class="justify-content-item">
					<view class="tn-text-bold tn-text-lg">
						{{ item.title }}
					</view>
				</view>
				<view class="justify-content-item tn-text-lg tn-color-grey">
					<view class="tn-icon-right"></view>
				</view>
			</view>
			<!-- 悬浮按钮-->
			<view class="tn-flex  tn-footerfixed">
				<view class="tn-flex-1 justify-content-item tn-margin-sm tn-text-center" @click="gologout">
					<tn-button shape="round" backgroundColor="tn-cool-bg-color-15" padding="40rpx 0" width="60%" shadow
						fontBold>
						<text class="tn-color-white">退出登录</text>
					</tn-button>
				</view>
			</view>
			<view>
				<u-modal :show="show" @confirm="confirm" :asyncClose="true" title="你确定要退出登录吗？" :showCancelButton="true"
					@cancel="show=false" cancelColor="#ff0000" confirmColor="#4c99fe"></u-modal>
			</view>
			<u-modal :show="faceShow" title="系统提示" :content='content' @confirm="faceShow=false"></u-modal>
		</view>
	</view>
</template>

<script>
	import template_page_mixin from './mixins/template_page_mixin.js'
	export default {
		name: 'TemplateSet',
		mixins: [template_page_mixin],
		data() {
			return {
				show: false,
				isFace: false,
				faceShow: false,
				showOpen: false,
				content: '',
				setList: [{
						title: "隐私政策",
						url: "/minePages/content",
					},
					{
						title: "帮助中心",
						url: "/minePages/help",
					}
				]
			}
		},
		methods: {
			gologout() {
				this.show = true
			},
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
			async toFace() {
				const {
					data
				} = await uni.$http.get('/face/selectUserIsFace')
				if (data.code === 1) {
					//已认证
					this.content = `亲，您于 ${data.data} 已完成全部认证，无需重复认证！`
					this.faceShow = true
				} else {
					//未认证
					uni.navigateTo({
						url: '/authentication/real-authentication'
					})
				}

			},
			goBack() {
				uni.redirectTo({
					url: '/pages/index?index=4'
				})
			},
			confirm() {
				uni.removeStorageSync('userId')
				uni.removeStorageSync('token')
				uni.removeStorageSync('username')
				uni.removeStorageSync('currentUser')
				uni.reLaunch({
					url: '/pages/index'
				})
				uni.showToast({
					title: '退出成功',
					icon: 'success'
				})
			},
			tn(url) {
				try {
					uni.navigateTo({
						url,
					});
				} catch(e) {}
			},
			toLocalGuide() {
				const userId = uni.getStorageSync('userId');
				if (!userId) {
					uni.showToast({ title: '请先登录', icon: 'none' });
					return;
				}
				uni.navigateTo({ url: '/authentication/local-guide-apply' });
			},
		},
		onLoad() {
			 this.getPermission()
		}
	}
</script>

<style lang="scss" scoped>
	/* 胶囊*/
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


	/* 间隔线 start*/
	.tn-strip-bottom-min {
		width: 100%;
		border-bottom: 1rpx solid #F8F9FB;
	}

	.tn-strip-bottom {
		width: 100%;
		border-bottom: 20rpx solid rgba(241, 241, 241, 0.8);
	}

	/* 间隔线 end*/



	/* 底部悬浮按钮 start*/
	.tn-tabbar-height {
		min-height: 100rpx;
		height: calc(120rpx + env(safe-area-inset-bottom) / 2);
	}

	.tn-footerfixed {
		position: fixed;
		width: 100%;
		bottom: calc(30rpx + env(safe-area-inset-bottom));
		z-index: 1024;
		box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0);

	}

	/* 底部悬浮按钮 end*/
</style>
