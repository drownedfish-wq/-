<script>
	import Vue from 'vue'
	import store from './store/index.js'
	import updateCustomBarInfo from './tuniao-ui/libs/function/updateCustomBarInfo.js'
	const CUSTOM_BAR_STORE_FIELDS = [
		{
			name: 'vuex_status_bar_height',
			key: 'statusBarHeight'
		},
		{
			name: 'vuex_custom_bar_height',
			key: 'customBarHeight'
		}
	]

	export default {
		onLaunch: function() {
			uni.getSystemInfo({
				success: function(e) {
					// #ifndef H5
					// 获取手机系统版本
					const system = e.system.toLowerCase()
					const platform = e.platform.toLowerCase()
					// 判断是否为ios设备
					if (platform.indexOf('ios') != -1 && (system.indexOf('ios') != -1 || system.indexOf(
							'macos') != -1)) {
						Vue.prototype.SystemPlatform = 'apple'
					} else if (platform.indexOf('android') != -1 && (system.indexOf('android') != -1)) {
						Vue.prototype.SystemPlatform = 'android'
					} else {
						Vue.prototype.SystemPlatform = 'devtools'
					}
					// #endif
				}
			})

			// 获取设备的状态栏信息和自定义顶栏信息
			// store.dispatch('updateCustomBarInfo')
			updateCustomBarInfo().then((res) => {
				CUSTOM_BAR_STORE_FIELDS.forEach((field) => {
					store.commit('$tStore', {
						name: field.name,
						value: res[field.key]
					})
				})
			})

			// #ifdef MP-WEIXIN
			//更新检测
			if (wx.canIUse('getUpdateManager')) {
				const updateManager = wx.getUpdateManager();
				updateManager && updateManager.onCheckForUpdate((res) => {
					if (res.hasUpdate) {
						updateManager.onUpdateReady(() => {
							uni.showModal({
								title: '更新提示',
								content: '新版本已经准备就绪，是否需要重新启动应用？',
								success: (res) => {
									if (res.confirm) {
										uni.clearStorageSync() // 更新完成后刷新storage的数据
										updateManager.applyUpdate()
									}
								}
							})
						})

						updateManager.onUpdateFailed(() => {
							uni.showModal({
								title: '已有新版本上线',
								content: '小程序自动更新失败，请删除该小程序后重新搜索打开哟~~~',
								showCancel: false
							})
						})
					} else {
						//没有更新
					}
				})
			} else {
				uni.showModal({
					title: '提示',
					content: '当前微信版本过低，无法使用该功能，请更新到最新的微信后再重试。',
					showCancel: false
				})
			}
			// #endif
		},
		onShow: function() {
			// console.log('App Show')
		},
		onHide: function() {
			// console.log('App Hide')
		}
	}
</script>

<style lang="scss">
	/* 注意要写在第一行，同时给style标签加入lang="scss"属性 */
	@import "uview-ui/index.scss";
	@import './tuniao-ui/index.scss';
	@import './tuniao-ui/iconfont.css';

	/* ============================================================
	 * H5 端：桌面浏览器打开时，把页面收成居中的「手机画布」。
	 * 配合 manifest.json 的 rpxCalcMaxDeviceWidth=750，
	 * 使 750rpx 恒等于 750px，避免卡片在宽屏上被拉伸到整屏。
	 * 手机浏览器宽度 < 750px，不受此规则影响。
	 * ============================================================ */
	/* #ifdef H5 */
	html,
	body {
		height: 100%;
		margin: 0;
		background: #E7DDCD;
	}

	#app {
		width: 100%;
		max-width: 750px;
		min-height: 100vh;
		margin: 0 auto;
		background: #FBF7EF;
		box-shadow: 0 0 90rpx rgba(42, 38, 34, 0.16);
		overflow-x: hidden;
		position: relative;
		/* transform 让 #app 成为 fixed 元素的包含块：
		 * 页内那些 position: fixed 的悬浮按钮 / 底部操作栏 / 遮罩，
		 * 就会以画布为参照而不是以整个视口为参照，
		 * 避免在宽屏上飞出画布贴到浏览器最右侧。 */
		transform: translateZ(0);
	}
	/* #endif */
</style>
