<template>
	<view class="template-login">
		<!-- 顶部自定义导航 -->
		<tn-nav-bar fixed alpha customBack>
			<view slot="back" class='tn-custom-nav-bar__back' @click="goBack">
				<text class='icon tn-icon-left'></text>
				<text class='icon tn-icon-home-capsule-fill'></text>
			</view>
		</tn-nav-bar>

		<view class="login">
			<!-- 顶部背景图片-->
			<view class="login__bg login__bg--top">
				<image class="bg"
					src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/433553d5-0f79-474b-a266-4e883979fd9b.jpg"
					mode="widthFix"></image>
			</view>
			<view class="login__bg login__bg--top">
				<image class="rocket rocket-sussuspension"
					src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/10ba43e8-53eb-4f78-b577-91204f35de60.png"
					mode="widthFix"></image>
			</view>

			<view class="login__wrapper">
				<!-- 登录/注册切换 -->
				<view
					class="login__mode tn-flex tn-flex-direction-row tn-flex-nowrap tn-flex-col-center tn-flex-row-center">
					<view class="login__mode__item tn-flex-1"
						:class="[{'login__mode__item--active': currentModeIndex === 0}]" @tap.stop="modeSwitch(0)">
						快捷登
					</view>
					<view class="login__mode__item tn-flex-1"
						:class="[{'login__mode__item--active': currentModeIndex === 1}]" @tap.stop="modeSwitch(1)">
						密码登
					</view>

					<!-- 滑块-->
					<view class="login__mode__slider tn-cool-bg-color-15--reverse" :style="[modeSliderStyle]"></view>
				</view>

				<!-- 输入框内容-->
				<view class="login__info tn-flex tn-flex-direction-column tn-flex-col-center tn-flex-row-center">
					<!-- 快捷登录 -->
					<block v-if="currentModeIndex === 1">
						<view
							class="login__info__item__input tn-flex tn-flex-direction-row tn-flex-nowrap tn-flex-col-center tn-flex-row-left">
							<view class="login__info__item__input__left-icon">
								<view class="tn-icon-qq"></view>
							</view>
							<view class="login__info__item__input__content">
								<input maxlength="20" placeholder-class="input-placeholder" placeholder="请输入登录QQ号码"
									v-model="email" />
							</view>
						</view>

						<view
							class="login__info__item__input tn-flex tn-flex-direction-row tn-flex-nowrap tn-flex-col-center tn-flex-row-left">
							<view class="login__info__item__input__left-icon">
								<view class="tn-icon-lock"></view>
							</view>
							<view class="login__info__item__input__content">
								<input :password="!showPassword" placeholder-class="input-placeholder"
									placeholder="请输入登录密码" v-model="password" />
							</view>
							<view class="login__info__item__input__right-icon" @click="showPassword = !showPassword">
								<view :class="[showPassword ? 'tn-icon-eye' : 'tn-icon-eye-hide']"></view>
							</view>
						</view>
					</block>
					<!-- 密码登录 -->
					<block v-if="currentModeIndex === 0">
						<view
							class="login__info__item__input tn-flex tn-flex-direction-row tn-flex-nowrap tn-flex-col-center tn-flex-row-left">
							<view class="login__info__item__input__left-icon">
								<view class="tn-icon-qq"></view>
							</view>
							<view class="login__info__item__input__content">
								<input maxlength="20" placeholder-class="input-placeholder" placeholder="请输入登录QQ号码"
									v-model="email" />
							</view>
						</view>

						<view
							class="login__info__item__input tn-flex tn-flex-direction-row tn-flex-nowrap tn-flex-col-center tn-flex-row-left">
							<view class="login__info__item__input__left-icon">
								<view class="tn-icon-code"></view>
							</view>
							<view
								class="login__info__item__input__content login__info__item__input__content--verify-code">
								<input placeholder-class="input-placeholder" placeholder="请输入验证码" v-model="code" />
							</view>
							<view class="login__info__item__input__right-verify-code" @tap.stop="getCode">
								<tn-button backgroundColor="#01BEFF" fontColor="#FFFFFF" size="sm" padding="5rpx 10rpx"
									width="100%" shape="round">{{ tips }}</tn-button>
							</view>
						</view>
					</block>
					<view class="">
					</view>
					<view class="tn-flex login__info__item__button">
						<view class="tn-flex-1 justify-content-item tn-text-center">
							<tn-button v-if="currentModeIndex === 0" shape="round"
								backgroundColor="tn-cool-bg-color-7--reverse" padding="40rpx 0" width="100%" shadow
								fontBold @click="login">
								<text class="tn-color-white" hover-class="tn-hover" :hover-stay-time="150">
									登录
								</text>
							</tn-button>
							<tn-button v-if="currentModeIndex === 1" shape="round"
								backgroundColor="tn-cool-bg-color-7--reverse" padding="40rpx 0" width="100%" shadow
								fontBold @click="passwordLogin">
								<text class="tn-color-white" hover-class="tn-hover" :hover-stay-time="150">
									登录
								</text>
							</tn-button>
						</view>
					</view>
				</view>
				<!-- 其他登录方式 -->
				<view class="login__way tn-flex tn-flex-col-center tn-flex-row-center">
					<view class="tn-padding-sm tn-margin-xs">
						<view
							class="login__way__item--icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-bg-green tn-color-white">
							<view class="tn-icon-wechat-fill" @click="other"></view>
						</view>
					</view>
					<view class="tn-padding-sm tn-margin-xs">
						<view
							class="login__way__item--icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-bg-red tn-color-white">
							<view class="tn-icon-sina" @click="other"></view>
						</view>
					</view>
					<view class="tn-padding-sm tn-margin-xs">
						<view
							class="login__way__item--icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-bg-blue tn-color-white">
							<view class="tn-icon-qq" @click="other"></view>
						</view>
					</view>
				</view>
			</view>
<!-- 			<view class="beian">
				<view class="icp">
					<a target="_blank" href="https://beian.miit.gov.cn/">
						<p>黔ICP备2023006961号</p>
					</a>
				</view>
				<view class="gongan">
					<a target="_blank"
						href="http://www.beian.gov.cn/portal/registerSystemInfo?recordcode=52062402000215">
						<image src="@/static/img/备案图标.png" style="float:left;width: 40rpx;height: 40rpx;" />
						<p>贵公网安备 52062402000215号</p>
					</a>
				</view>
			</view> -->

			<!-- 底部背景图片-->
<!-- 			<view class="login__bg login__bg--bottom">
				<image
					src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/cae6c1c5-e69a-44a6-b94a-1226178e6500.jpg"
					mode="widthFix"></image>
			</view> -->
		</view>



		<!-- 验证码倒计时 -->
		<tn-verification-code ref="code" uniqueKey="login-demo-1" :seconds="30" @change="codeChange">
		</tn-verification-code>
	</view>
</template>

<script>
	import template_page_mixin from '../mixins/template_page_mixin.js'
	export default {
		name: 'templateLogin',
		mixins: [template_page_mixin],
		data() {
			return {
				email: '',
				password: '',
				currentUser: '',
				code: '',
				// 当前选中的模式
				currentModeIndex: 0,
				// 模式选中滑块
				modeSliderStyle: {
					left: 0
				},
				// 是否显示密码
				showPassword: false,
				// 倒计时提示文字
				tips: '获取验证码',
				index: '',
			}
		},
		watch: {
			currentModeIndex(value) {
				const sliderWidth = uni.upx2px(476 / 2)
				this.modeSliderStyle.left = `${sliderWidth * value}px`
			}
		},
		onLoad(options) {
			this.index = Number(options.index || 0)
		},
		methods: {
			goBack() {
				uni.navigateTo({
					url: '/pages/index'
				})
			},
			other() {
				uni.$showMsg('暂未开通此方式登录！')
			},
			// 跳转
			tn(e) {
				uni.navigateTo({
					url: e,
				});
			},
			// 切换模式
			modeSwitch(index) {
				this.currentModeIndex = index
				this.showPassword = false
			},
			// 获取验证码
			async getCode() {
				if (this.email === '') {
					uni.$showMsg('请输入qq账号在获取验证码~')
					return
				}
				if (this.$refs.code.canGetCode) {
					this.$t.message.loading('正在获取验证码')
					setTimeout(() => {
						this.$t.message.closeLoading()
						// 通知组件开始计时
						this.$refs.code.start()
					}, 2000)
				} else {
					this.$t.message.toast(this.$refs.code.secNum + '秒后再重试')
				}
				const {
					data
				} = await uni.$http.post("/user/sendMsg", {
					email: this.email + '@qq.com',
					code: this.code
				})
				if (data.code === 1) {
					await this.$t.message.toast(data.data)
				} else {
					await uni.$showMsg(data.msg)
				}
			},
			// 获取验证码倒计时被修改
			codeChange(event) {
				this.tips = event
			},
			async login() {
				if (!this.email && !this.code) {
					uni.$showMsg('亲，QQ账号和验证码不能为空！')
					return
				}
				if (!this.email) {
					uni.$showMsg('亲，QQ账号不能为空！')
					return
				}
				if (!this.code) {
					uni.$showMsg('亲，验证码不能为空！')
					return
				}
				const {
					data
				} = await uni.$http.post('/user/login', {
					email: this.email + '@qq.com',
					code: this.code
				})
				if (data.code === 1) {
					uni.setStorageSync('token', data.data.token)
					uni.setStorageSync('userId', data.data.userId)
					uni.setStorageSync('username', data.data.username)
					uni.setStorageSync('currentUser', data.data)
					uni.$currentUser = uni.getStorageSync('currentUser');
					if (this.index === 1) {
						uni.navigateBack()
					} else {
						uni.redirectTo({
							url: '/pages/index'
						})
					}
				} else {
					uni.$showMsg(data.msg)
				}
			},
			async passwordLogin() {
				if (!this.email && !this.password) {
					uni.$showMsg('亲，QQ账号和密码不能为空！')
					return
				}
				if (!this.email) {
					uni.$showMsg('亲，QQ账号不能为空！')
					return
				}
				if (!this.password) {
					uni.$showMsg('亲，密码不能为空！')
					return
				}
				const {
					data
				} = await uni.$http.post('/user/login/email', {
					email: this.email + '@qq.com',
					password: this.password
				})
				if (data.code === 1) {
					uni.setStorageSync('token', data.data.token)
					uni.setStorageSync('userId', data.data.userId)
					uni.setStorageSync('username', data.data.username)
					uni.setStorageSync('currentUser', data.data)
					uni.$currentUser = uni.getStorageSync('currentUser');
					if (this.index === 1) {
						uni.navigateBack()
					} else {
						uni.redirectTo({
							url: '/pages/index'
						})
					}
				} else {
					uni.$showMsg(data.msg)
				}

			}
		}
	}
</script>

<style lang="scss" scoped>
	.beian {
		position: fixed;
		bottom: 8%;
		left: 15%;

		.gongan {
			width: 300px;

			a {
				font-size: 18px;
				line-height: 20px;
				color: #939393;
			}
		}

		.icp {
			width: 300px;

			a {
				display: block;
				font-size: 18px;
				color: #939393;
				margin-left: 20px;
			}
		}
	}

	::v-deep .login__mode__item.data-v-b237504c {
		font-size: 24rpx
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

	/* 悬浮 */
	.rocket-sussuspension {
		animation: suspension 3s ease-in-out infinite;
	}

	@keyframes suspension {

		0%,
		100% {
			transform: translate(0, 0);
		}

		50% {
			transform: translate(-0.8rem, 1rem);
		}
	}

	.login {
		position: relative;
		height: 100%;
		z-index: 1;

		/* 背景图片 start */
		&__bg {
			z-index: -1;
			position: fixed;

			&--top {
				top: 0;
				left: 0;
				right: 0;
				width: 100%;

				.bg {
					width: 750rpx;
					will-change: transform;
				}

				.rocket {
					margin: 50rpx 28%;
					width: 400rpx;
					will-change: transform;
				}
			}

			&--bottom {
				bottom: -10rpx;
				left: 0;
				right: 0;
				width: 100%;
				// height: 144px;
				// margin-bottom: env(safe-area-inset-bottom);

				image {
					width: 750rpx;
					will-change: transform;
				}
			}
		}

		/* 背景图片 end */

		/* 内容 start */
		&__wrapper {
			margin-top: 403rpx;
			width: 100%;
		}

		/* 切换 start */
		&__mode {
			position: relative;
			margin: 0 auto;
			width: 476rpx;
			height: 77rpx;
			background-color: rgba(255, 255, 255, 0.9);
			box-shadow: 0rpx 10rpx 50rpx 0rpx rgba(0, 3, 72, 0.1);
			border-radius: 39rpx;

			&__item {
				height: 77rpx;
				width: 100%;
				line-height: 77rpx;
				text-align: center;
				font-size: 31rpx;
				color: #78909C;
				letter-spacing: 1em;
				text-indent: 1em;
				z-index: 2;
				transition: all 0.4s;

				&--active {
					font-weight: bold;
					color: #FFFFFF;
				}
			}

			&__slider {
				position: absolute;
				height: inherit;
				width: calc(476rpx / 2);
				border-radius: inherit;
				box-shadow: 0rpx 18rpx 72rpx 18rpx rgba(0, 195, 255, 0.1);
				z-index: 1;
				transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
			}
		}

		/* 切换 end */

		/* 登录注册信息 start */
		&__info {
			margin: 0 30rpx;
			margin-top: 105rpx;
			padding: 30rpx 51rpx;
			padding-bottom: 0;
			border-radius: 20rpx;
			background-color: rgba(255, 255, 255, 0.9);
			box-shadow: 0rpx 0rpx 80rpx 0rpx rgba(0, 0, 0, 0.07);

			&__item {

				&__input {
					margin-top: 59rpx;
					width: 100%;
					height: 77rpx;
					border: 1rpx solid #C6D1D8;
					border-radius: 39rpx;

					&__left-icon {
						width: 10%;
						font-size: 44rpx;
						margin-left: 20rpx;
						color: #78909C;
					}

					&__content {
						width: 80%;
						padding-left: 10rpx;

						&--verify-code {
							width: 56%;
						}

						input {
							font-size: 30rpx;
							color: #78909C;
							// letter-spacing: 0.1em;
						}
					}

					&__right-icon {
						width: 10%;
						font-size: 44rpx;
						margin-right: 20rpx;
						color: #78909C;
					}

					&__right-verify-code {
						width: 34%;
						margin-right: 20rpx;
					}
				}

				&__button {
					margin-top: 75rpx;
					margin-bottom: 39rpx;
					width: 100%;
					letter-spacing: 0.5em;
				}

				&__tips {
					margin: 30rpx 0;
					color: #AAAAAA;
				}
			}
		}

		/* 登录注册信息 end */

		/* 登录方式切换 start */
		&__way {
			margin: 0 auto;
			margin-top: 110rpx;

			&__item {
				&--icon {
					width: 77rpx;
					height: 77rpx;
					font-size: 50rpx;
					border-radius: 100rpx;
					margin-bottom: 18rpx;
					position: relative;
					z-index: 1;

					&::after {
						content: " ";
						position: absolute;
						z-index: -1;
						width: 100%;
						height: 100%;
						left: 0;
						bottom: 0;
						border-radius: inherit;
						opacity: 1;
						transform: scale(1, 1);
						background-size: 100% 100%;
						background-image: url(https://resource.tuniaokj.com/images/cool_bg_image/icon_bg5.png);
					}
				}
			}
		}

		/* 登录方式切换 end */
		/* 内容 end */

	}

	/deep/.input-placeholder {
		font-size: 30rpx;
		color: #C6D1D8;
	}
</style>
