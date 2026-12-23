<template>
	<view class="ithui-content">
		<view class="upload">
			<view style="padding-top: 10rpx;">
				<u-steps :current="current">
					<u-steps-item title="开始"></u-steps-item>
					<u-steps-item title="实名认证"></u-steps-item>
					<u-steps-item title="人脸认证"></u-steps-item>
					<u-steps-item title="完成"></u-steps-item>
				</u-steps>
			</view>
			<h2>请拍摄并上传你的有效身份证照片</h2>
			<view class="upload-box">
				<view class="upload-item">
					<u-upload @afterRead="afterRead" :fileList="uploadA" @delete="deletePic" name="uploadA" multiple
						:maxCount="1" width="190" height="120">
						<image
							src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/097797e8-4a9b-424a-872a-986a90647125.png"
							style="width: 185px;height: 100px;padding: 15px;">
						</image>
					</u-upload>
					<view class="intro">上传身份证正面</view>
				</view>
			</view>
		</view>
		<view class="mt-20 expect">
			<h2>拍摄身份证要求：</h2>
			<view class="expect-text">大陆公民持本人有效的二代身份证；</view>
			<view class="expect-text">
				拍摄时确保身份证 <text>边框完整，字体清晰，亮度均匀</text>。
			</view>
			<view class="error">
				<div class="error-item">
					<image
						src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/7b30a099-df2e-4d67-b483-6b76deaa73b8.png" />
					<text>标准</text>
				</div>
				<div class="error-item">
					<image
						src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/8bd60b77-5b72-4ee2-aaae-1d376c772b18.png" />
					<text>边框缺失</text>
				</div>
				<div class="error-item">
					<image
						src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/46db5b16-c756-46a4-90e6-2998b59339ce.png" />
					<text>边框模糊</text>
				</div>
				<div class="error-item">
					<image
						src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/a157da37-3714-47da-9f3d-262967b8b690.png" />
					<text>闪光强烈</text>
				</div>
			</view>
		</view>
		<view class="confirm">
			<h2 class="mt-20 b-line">请确认你的身份信息：</h2>
			<view class="confirm-item">
				<view class="key">姓名</view>
				<text class="val">{{userInfo.name}}</text>
			</view>
			<view class="mt-20 confirm-item">
				<view class="key">身份证号</view>
				<text class="val">{{userInfo.code}}</text>
			</view>
		</view>
		<view class="submit">
			<u-button @click="next" shape="circle" type="primary" text="下一步"></u-button>
		</view>
	</view>
</template>

<script>
	let convert = require('@/components/lzc-OCR/common/base64.js')
	export default {
		data() {
			return {
				current: 1,
				userInfo: {
					name: '',
					code: '',
					nation: '汉族',
					faceImage: '',
					cardImage: ''
				},
				uploadA: []
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: '实名认证'
			})
		},
		methods: {
			// 选择图片
			afterRead(res) {
				convert.toBase64(res.file[0].url).then((res) => {
					this.getAccessToken(res)
				})
				this.uploadA.push({
					url: res.file[0].url
				})
			},
			// 删除图片
			deletePic(event) {
				this[event.name] = []
				this.userInfo.name = ''
				this.userInfo.code = ''
				this.userInfo.nation = ''
			},
			getAccessToken(path) {
				uni.request({
					url: 'https://aip.baidubce.com/oauth/2.0/token',
					data: {
						grant_type: 'client_credentials',
						client_id: 'g2KFpqbJTNYFkVJyy37un8lw',
						client_secret: 'k1ljIXnJOvfsHn90NkqHEtqs9qbabvWf'
					},
					method: 'POST',
					header: {
						'Content-Type': 'application/x-www-form-urlencoded'
					},
					success: (res) => {
						this.uploadImage(path, res.data.access_token)
					}
				})
			},
			uploadImage(path, token) {
				uni.request({
					url: 'https://aip.baidubce.com/rest/2.0/ocr/v1/accurate_basic',
					data: {
						image: path,
						access_token: token
					},
					method: 'POST',
					header: {
						'Content-Type': 'application/x-www-form-urlencoded'
					},
					success: (res) => {
						const arr=res.data.words_result.map(item => item.words)
						if (!arr.includes('公民身份号码')&&!arr.includes('姓名')) {
							uni.$showMsg('请上传身份证正面~')
							return
						}
						for (var i = 0; i < res.data.words_result.length; i++) {
							if (res.data.words_result[i].words == '姓名') {
								this.userInfo.name = this.noPassByName(res.data.words_result[i + 1].words)
							}
							if (res.data.words_result[i].words == '公民身份号码') {
								this.userInfo.code = this.cardHide(res.data.words_result[i + 1].words)
							}
							if (res.data.words_result[i].words.indexOf('民族') != -1) {
								this.userInfo.nation = res.data.words_result[i].words.substring(2, res.data
									.words_result[i].words.length)
							}
						}
						uni.showLoading({
							title: '校验中...'
						})
						setTimeout(() => {
							uni.hideLoading()
						}, 800)
					}
				})
			},
			noPassByName(name) {
				if (name.length == 2) {
					name = name.substring(0, 1) + '*'; // 截取name 字符串截取第一个字符，
					return name; // 张三显示为张*
				} else if (name.length == 3) {
					name = name.substring(0, 1) + '*' + name.substring(2, 3); // 截取第一个和第三个字符
					return name; // 李思思显示为李*思
				} else if (name.length > 3) {
					name = name.substring(0, 1) + '*' + '*' + name.substring(3, name.length); // 截取第一个和大于第4个字符
					return name; // 王五哈哈显示为王**哈
				}
			},
			cardHide(card) {
				const reg = /^(.{6})(?:\d+)(.{4})$/; // 匹配身份证号前6位和后4位的正则表达式
				const maskedIdCard = card.replace(reg, '$1******$2'); // 身份证号脱敏，将中间8位替换为“*”
				return maskedIdCard;
			},
			next() {
				if (this.uploadA.length === 0) {
					uni.showToast({
						title: '请上传身份证正面',
						icon: 'none',
						duration: 2000
					});
					return;
				}
				uni.uploadFile({
					url: 'http://127.0.0.1:8082/upload',
					filePath: this.uploadA[0].url,
					name: 'file',
					success: (res) => {
						uni.navigateTo({
							url: '/authentication/face-authentication?name=' + this.userInfo.name +
								'&code=' + this.userInfo.code + '&nation=' + this.userInfo.nation +
								'&cardImage=' + JSON.parse(res.data).data
						})
					},
					fail: (error) => {
						uni.$showMsg(error)
					}
				});

			}
		}
	}
</script>

<style>
	page {
		background-color: #f5f7fc;
	}
</style>

<style lang="scss" scoped>
	.ithui {
		&-content {
			.mt-20 {
				margin-top: 10rpx;
			}

			.upload {
				background: #fff;

				&-box {
					display: flex;
					justify-content: center;
					align-items: center;
					flex-wrap: wrap;
					padding: 0 20rpx 30rpx 20rpx;
				}

				h2 {
					color: #999;
					font-weight: normal;
					text-align: left;

					font-size: 32rpx;
					padding: 20rpx 0 30rpx 40rpx;
				}

				&-item {
					background: #f4f8fe;
					border-radius: 20rpx;
					margin: 0 16rpx;

					.intro {
						background: #5581ff;
						border-radius: 0 0 20rpx 20rpx;
						text-align: center;
						color: #fff;
						font-size: 28rpx;
						padding: 16rpx 0;
					}
				}
			}

			.expect {
				color: #333;
				font-size: 26rpx;
				padding: 40rpx 30rpx 10rpx 30rpx;
				background: #fff;

				h2 {
					color: #999999;
					font-weight: normal;
					font-size: 32rpx;
					margin-bottom: 20rpx;
				}

				&-text {
					text {
						font-style: normal;
						color: #ff5050;
					}
				}

				.error {
					display: flex;
					justify-content: space-between;
					align-items: center;

					&-item {
						text-align: center;
						padding: 20rpx 0;
						flex: 1;
						margin: 20rpx 5rpx;

						image {
							width: 160rpx;
							height: 120rpx;
							margin: 0 auto;
						}

						text {
							font-size: 24rpx;
							color: #919191;
						}
					}
				}
			}

			.confirm {
				h2 {
					color: #999;
					font-weight: normal;
					font-size: 32rpx;
					padding: 30rpx;
					background-color: #fff;
				}

				&-item {
					display: -webkit-box;
					display: -webkit-flex;
					display: flex;
					-webkit-box-align: center;
					-webkit-align-items: center;
					align-items: center;
					padding: 30rpx;
					position: relative;
					background-color: #fff;

					.key {
						-webkit-box-flex: 1;
						-webkit-flex: 1;
						flex: 1;
						min-width: 0;
						font-size: 32rpx;
						color: #333;
						font-weight: bold;
					}

					.val {}
				}

				.b-line {
					position: relative;

					&:after {
						content: '';
						position: absolute;
						z-index: 2;
						bottom: 0;
						left: 0;
						width: 100%;
						height: 2rpx;
						border-bottom: 2rpx solid #e2e2e2;
						transform: scaleY(0.5);
						transform-origin: 0 100%;
						-webkit-transform: scaleY(0.5);
						-webkit-transform-origin: 0 100%;
					}
				}
			}

			.submit {
				margin-top: 20rpx;
				padding: 20px;
			}
		}
	}
</style>