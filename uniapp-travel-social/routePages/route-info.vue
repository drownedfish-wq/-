<template>
	<view>
		<view class="tn-navbg" :style="{height: vuex_custom_bar_height + 'px'}">
			<!-- 顶部自定义导航 -->
			<tn-nav-bar fixed alpha customBack>
				<view slot="back" class='tn-custom-nav-bar__back' @click="cancle">
					<text class='icon tn-icon-left-arrow'></text>
				</view>
				<text class="u-line-1">行程规划</text>
			</tn-nav-bar>
		</view>
		<view :style="{paddingTop: vuex_custom_bar_height + 'px'}">
			<view>
				<image
					src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/97da8810-5e2a-415e-bd1b-4b413ad4743f.gif"
					class="img" mode="aspectFill"></image>
			</view>
			<view style="padding: 25rpx;">
				<view @click="getStartAddress" style="display: flex;align-items: center;">
					<text style="margin-bottom: 10rpx;margin-right: 15rpx;">出发地址</text>
					<u--input placeholder="请选择出发地..." disabled v-model="startAddress" suffixIcon="map-fill"
						suffixIconStyle="color: #909399"></u--input>
				</view>
				<view style="margin-bottom: 15rpx;margin-top: 15rpx;display: flex;
				align-items: center;" @click="getEndAddress">
					<text style="margin-bottom: 10rpx;margin-right: 15rpx;">目的地址</text>
					<u--input placeholder="请选择目的地..." v-model="endAddress" disabled suffixIcon="map-fill"
						suffixIconStyle="color: #909399"></u--input>
				</view>
				<view style="margin-bottom: 15rpx;margin-top: 15rpx;display: flex;
				align-items: center" @click="showTrvelType=true">
					<text style="margin-bottom: 10rpx;margin-right: 15rpx;">出行类型</text>
					<u--input placeholder="请选择出行类型..." v-model="travelType" disabled suffixIcon="tags-fill"
						suffixIconStyle="color: #909399"></u--input>
					<tn-select v-model="showTrvelType" mode="single" :list="list" @confirm="confirmTravelType"
						title="出行类型"></tn-select>
				</view>
				<view style="margin-bottom: 15rpx;margin-top: 15rpx;display: flex;
				align-items: center" @click="showTravelCount=true">
					<text style="margin-bottom: 10rpx;margin-right: 15rpx;">出行人数</text>
					<u--input placeholder="请选择出行人数..." v-model="travelCount" disabled suffixIcon="man-add-fill"
						suffixIconStyle="color: #909399"></u--input>
				</view>
				<tn-calendar v-model="showCalendar" mode="range" :toolTips="toolTips" :minYear="minYear" closeBtn
					:maxDate="maxDate" :minDate="minDate" @change="getCalendarInfo"></tn-calendar>
				<u-picker :show="showTravelCount" :columns="columns" @cancel="showTravelCount=false"
					@confirm="confirtravelCount" :closeOnClickOverlay="true" title="选择出行人数"></u-picker>
			</view>
			<view style="display: flex;padding: 8rpx 25rpx 25rpx 25rpx;">
				<view class="left" @click="showCalendarModel">
					<text class="tn-icon-calendar-fill"
						style="margin-right: 10rpx;font-size: 22px;margin-left: 20rpx;"></text>
					{{startDate}}
				</view>
				<view class="right" @click="showCalendarModel">
					<text class="tn-icon-calendar-fill"
						style="margin-right: 10rpx;font-size: 22px;margin-left: 20rpx;"></text>
					{{endDate}}
				</view>
			</view>
			<view class="tn-padding-left-sm tn-padding-right tn-padding-top-xs tn-padding-bottom-sm" @click="goTo">
				<tn-button backgroundColor="#3D7EFF" fontColor="tn-color-white" width="100%">出发吧！</tn-button>
			</view>
			<view class="footerfixed">
				<image
					src="https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/1acc5991-4027-4d13-8fca-ca0f7d473a47.png"
					style="width: 100%;height: 200rpx;"></image>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				showCalendar: false,
				showTrvelType: false,
				showTravelCount: false,
				columns: [
					[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15]
				],
				list: [{
						value: '亲子游',
						label: '亲子游'
					},
					{
						value: '自驾游',
						label: '自驾游'
					},
					{
						value: '户外探险游',
						label: '户外探险游'
					},
					{
						value: '徒步',
						label: '徒步'
					},
					{
						value: '摄影',
						label: '摄影'
					},
					{
						value: '人文',
						label: '人文'
					},
					{
						value: '自由行',
						label: '自由行'
					},
					{
						value: '露营',
						label: '露营'
					}
				],
				toolTips: '选择起止日期 (需点击2次日期)',
				placeholder: '请简要描述行程信息...',
				minDate: '',
				maxDate: '',
				minYear: 2024,
				travelType: '',
				startAddress: '',
				endAddress: '',
				maxDate: '',
				startDate: '开始日期',
				endDate: '结束日期',
				days: 1,
				travelCount: '',
			};
		},
		methods: {
			getNowFormatDate() {
				let date = new Date(),
					year = date.getFullYear(), //获取完整的年份(4位)
					month = date.getMonth() + 1, //获取当前月份(0-11,0代表1月)
					strDate = date.getDate() // 获取当前日(1-31)
				if (month < 10) month = `0${month}` // 如果月份是个位数，在前面补0
				if (strDate < 10) strDate = `0${strDate}` // 如果日是个位数，在前面补0
				this.minDate = `${year}-${month}-${strDate}`
				this.minYear = year
				this.maxDate = `${year+1}-${month}-${strDate}`
			},
			confirmTravelType(envent) {
				this.travelType = envent[0].label
			},
			async goTo(){
				if(!this.startAddress){
					uni.$showMsg('请选择出发地址~')
					return
				}
				if(!this.endAddress){
					uni.$showMsg('请选择目的地址~')
					return
				}
				if(!this.travelType){
					uni.$showMsg('请选择出行类型~')
					return
				}
				if(!this.travelCount){
					uni.$showMsg('请选择出行人数~')
					return
				}
				if(this.startDate==='开始日期'){
					uni.$showMsg('请选择开始日期~')
					return
				}
				if(this.endDate==='结束日期'){
					uni.$showMsg('请选择结束日期~')
					return
				}
				const message='帮我制定一个从'+this.startAddress+'到'+this.endAddress+'的'+this.days+'天'+this.travelCount+'人'+this.travelType+'的行程规划。'
				uni.navigateTo({
					url:'/routePages/route-create?message='+message
				})
			},
			getCalendarInfo(envent) {
				this.startDate = envent.startDate
				this.endDate = envent.endDate
				this.days = this.getDaysBetween(envent.startDate, envent.endDate)
			},
			confirtravelCount(envent) {
				this.travelCount = envent.value.pop()
				this.showTravelCount = false
			},
			//获取出发地
			getStartAddress() {
				let _this = this
				uni.chooseLocation({
					success: function(res) {
						if (res.name != '') {
							_this.startAddress = res.name
						}
					}
				});
			},
			//获取目的地
			getEndAddress() {
				let _this = this
				uni.chooseLocation({
					success: function(res) {
						if (res.name != '') {
							_this.endAddress = res.name
						}
					}
				});
			},
			getDaysBetween(date1, date2) {
				var startDate = Date.parse(date1);
				var endDate = Date.parse(date2);
				if (startDate > endDate) {
					return 0;
				}
				if (startDate == endDate) {
					return 1;
				}
				var days = (endDate - startDate) / (1 * 24 * 60 * 60 * 1000);
				return days + 1;
			},
			cancle() {
				uni.navigateBack()
			},
			showCalendarModel() {
				this.showCalendar = true
				this.$nextTick(() => {
					this.getNowFormatDate()
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	::v-deep .tn-input__textarea.data-v-628dad5c {
		background-color: #f6f6f7;
	}

	.img {
		width: 100vw;
		height: 420rpx;
		background: linear-gradient(-180deg, #eef2f5 0%, #d2dfe8 100%);
		box-sizing: border-box;
	}

	.left {
		width: 312rpx;
		height: 80rpx;
		background-color: #f6f6f7;
		justify-content: flex-start;
		display: flex;
		align-items: center;
	}

	.footerfixed {
		position: fixed;
		width: 100%;
		bottom: 0;
		z-index: 999;
		background-color: #FFFFFF;
		box-shadow: 0rpx 0rpx 30rpx 0rpx rgba(0, 0, 0, 0.07);
	}

	.dd-glass {
		width: 100%;
		backdrop-filter: blur(20rpx);
		-webkit-backdrop-filter: blur(20rpx);
	}

	.right {
		position: absolute;
		right: 25rpx;
		background-color: #f6f6f7;
		height: 80rpx;
		width: 312rpx;
		display: flex;
		align-items: center;
	}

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