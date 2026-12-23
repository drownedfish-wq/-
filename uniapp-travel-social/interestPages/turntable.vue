<template>
	<view class="body">
		<view class="tn-navbg" :style="{height: vuex_custom_bar_height + 'px'}">
			<!-- 顶部自定义导航 -->
			<tn-nav-bar fixed alpha customBack>
				<view slot="back" class='tn-custom-nav-bar__back' @click="cancle">
					<text class='icon tn-icon-left-arrow'></text>
				</view>
				<text class="u-line-1">幸运大抽奖</text>
			</tn-nav-bar>
		</view>
		<view :style="{paddingTop: vuex_custom_bar_height + 'px'}">
			<tn-notice-bar :list="list" mode="vertical" backgroundColor="#ed18e4" fontColor="#FFFFFF"></tn-notice-bar>
			<gb-choujiang :nImg='nImg' :AwardList="AwardList" :sjNum="sjNum" @updateMoney="updateMoney"></gb-choujiang>
			<view style="position: fixed;bottom: 84rpx;margin-left: 32%;" v-if="userId">
				<view class="tn-flex tn-flex-direction-column tn-flex-col-center tn-flex-row-center">
					<view class="tn-text-bold tn-text-xxl" style="color: #00BCD4;">当前可用积分</view>
					<view class="tn-text-bold tn-text-xxl tn-padding-top-sm" style="color: #00BCD4;">{{credits}}</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				userId: '',
				credits: '',
				list: [],
				nImg: 'https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/e7b0c470-dddd-42b7-9c90-9c71fdfd1ce1.png',
				// 中奖的索引，也就是AwardList数组的索引，sjNum不能等于4，4是立即抽奖
				sjNum: 0,
				// false前端，true后端
				isQd: false,
				// percentage为概率 10代表10%   100代表100%   注意：必须要有一个概率为100%，
				AwardList: []
			};
		},
		created() {
			this.userId = uni.getStorageSync('userId')
			this.getPrizeList()
			if(uni.getStorageSync('token')){
				this.getCredits()
			}
			this.getWinningList()
			setTimeout(()=>{
				this.getData()
			},600)
		},
		methods: {
			async getCredits() {
				const {
					data
				} = await uni.$http.get('/userInfo/getCredits/' + this.userId)
				this.credits = data.data
			},
			async getWinningList() {
				const {
					data
				} = await uni.$http.get('/prize/getWinningList')
				this.list = data.data.map(item => this.noPassByName(item.message))
			},
			async getPrizeList() {
				const {
					data
				} = await uni.$http.get('/prize/getPrizeList')
				this.AwardList = data.data
			},
			noPassByName(name) {
				name = name.substring(0, 3) + '*'+'*' + name.substring(4, name.length); 
				return name; 
			},
			cancle() {
				uni.navigateBack()
			},
			async updateMoney(money) {
				// 中奖后获取最新状态
				await this.getData()
				await this.getCredits()
				uni.showToast({
					title: '恭喜获得：' + this.AwardList[money].name + '积分',
					icon: "none",
					position: 'bottom',
					duration:4000
				})
				
			},
			// 获取本次中奖的
			getData() {
				// 概率指定，如果是前端控制，如果后端控制下面步骤判断步骤可以省略  直接后端获取sjNum值即可
				if (this.isQd) {
					this.sjNum = 1
				} else {
					// 概率控制  概率100%
					let sj = Math.round(Math.random() * 99 + 1)
					// 前端控制概率
					let arr = []
					for (let i = 0; i < this.AwardList.length; i++) {
						if (this.AwardList[i].percentage >= sj) {
							arr.push(this.AwardList[i])
						}
					}
					// 随机获得索引
					if (arr.length > 1) {
						this.sjNum = arr[Math.round(Math.random() * arr.length)].indexNum
					} else {
						this.sjNum = arr[0].indexNum
					}
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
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
		background: linear-gradient(-120deg, #0000ff, #9A5CE5, #01BEFF, #00F5D4);
		background-size: 500% 500%;
		animation: gradientBG 5s ease infinite;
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