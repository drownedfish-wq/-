<template>
	<view class="search-page">
		<view class="search-hero tn-safe-area-inset-bottom">
			<view class="tn-navbg" :style="{height: vuex_custom_bar_height + 'px'}">
				<tn-nav-bar fixed alpha customBack>
					<view slot="back" class="tn-custom-nav-bar__back" @click="cancle">
						<text class="icon tn-icon-left-arrow"></text>
					</view>
				</tn-nav-bar>
			</view>
			<view class="search-top" :style="{paddingTop: vuex_custom_bar_height + 'px'}">
				<view class="search-top__inner">
					<view class="search-box" @click="cancle">
						<u-search v-model="searchKey" placeholderColor="#7b8798" :showAction="false" :clearabled="false"
							disabled></u-search>
					</view>
					<view class="cancel-chip" @click="cancle">取消</view>
				</view>
				<view class="search-summary">
					<text class="search-summary__label">探索结果</text>
					<text class="search-summary__key">“{{ searchKey }}”</text>
				</view>
			</view>
		</view>

		<view class="tabs-shell">
			<tn-tabs :list="list" :isScroll="false" :current="current" barStyle="{background:'#2563eb'}"
				activeColor="#111827" inactiveColor="#7b8798" :bold="true" @change="change" :top="0"></tn-tabs>
		</view>

		<view class="result-body">
			<view v-if="current===5">
				<view v-show="dataList.length===0" class="empty-wrap">
					<tn-empty mode="search"></tn-empty>
				</view>
				<view class="Index">
					<view class="pubuBox">
						<view class="pubuItem">
							<view class="item-masonry" v-for="(item, index) in dataList" :key="item.id">
								<navigator :url="'/myPages/blog/blog?blogId='+item.id">
									<image :src="item.images" mode="widthFix"></image>
								</navigator>
								<view class="masonry-meta">
									<text class="tn-icon-location-fill masonry-meta__icon"></text>
									<text class="text-show masonry-meta__location">{{ item.location }}</text>
									<view class="masonry-type">{{item.type}}</view>
								</view>
								<view class="listtitle">
									<view class="listtitle1">{{ item.title }}</view>
									<view class="user">
										<image :src="item.avatar" class="image" @click="goHome(item.userId)"></image>
										<text class="username">{{ item.username }}</text>
									</view>
								</view>
							</view>
						</view>
					</view>
				</view>
			</view>

			<view v-if="current===0">
				<view v-show="attractions.length===0" class="empty-wrap">
					<tn-empty mode="search"></tn-empty>
				</view>
				<view class="attraction-list">
					<view class="attraction-card" v-for="(item,index) of attractions" :key="item.id"
						@click="seeAttractionInfo(item.id)">
						<view class="attraction-card__image">
							<u--image :src="item.image" width="220rpx" height="170rpx" :lazy-load="true" radius="10">
								<template v-slot:loading>
									<u-loading-icon color="#2563eb"></u-loading-icon>
								</template>
							</u--image>
						</view>
						<view class="attraction-card__content">
							<view class="attraction-card__title u-line-1">{{item.name}}</view>
							<view class="attraction-card__rate">
								<u-rate count="5" :value="item.rate" :readonly="true" size="15"></u-rate>
								<text class="attraction-card__score">{{item.rate}}.0</text>
							</view>
							<view class="attraction-card__address u-line-2">{{item.address}}</view>
						</view>
						<view class="attraction-card__arrow">
							<u-icon name="arrow-right" color="#94a3b8"></u-icon>
						</view>
					</view>
				</view>
			</view>

			<view v-if="current===1">
				<view v-show="dataList.length===0" class="empty-wrap">
					<tn-empty mode="search"></tn-empty>
				</view>
				<waterFall :list="dataList"></waterFall>
			</view>

			<view v-if="current===2">
				<view v-show="strategyList.length===0" class="empty-wrap">
					<tn-empty mode="search"></tn-empty>
				</view>
				<view class="strategy-list">
					<view class="strategy-card" hover-class="strategy-card--hover" v-for="(value,key) in strategyList" :key="key"
						@click="goDetail(value.id)">
						<image class="strategy-card__image" :src="value.images" mode="aspectFill"></image>
						<view class="strategy-card__body">
							<view class="strategy-card__label">攻略</view>
							<view class="strategy-card__title u-line-2">{{value.title}}</view>
							<view class="strategy-card__meta">
								<text>{{value.username}}</text>
								<text>{{value.createTime}}</text>
							</view>
						</view>
					</view>
				</view>
			</view>

			<view v-if="current===3">
				<view v-show="userList.length===0" class="empty-wrap">
					<tn-empty mode="search"></tn-empty>
				</view>
				<view class="user-list">
					<view class="user-card" v-for="(item, index) in userList" :key="item.id" @click="seeInfo(item.id)">
						<image class="user-card__avatar" :src="item.avatar" mode="aspectFill"></image>
						<view class="user-card__main">
							<view class="user-card__name u-line-1">{{item.username}}</view>
							<view class="user-card__stats">
								<text>{{item.follow}}关注</text>
								<text>{{item.fans}}粉丝</text>
							</view>
						</view>
						<view class="user-card__level">SVIP{{item.level}}</view>
					</view>
				</view>
			</view>
		</view>
		<view class="tn-tabbar-height"></view>
	</view>
</template>

<script>
	 var dateUtils = require('./utils/util.js').dateUtils;
	import waterFall from './components/waterFall/waterFall.vue'
	export default {
		components: {
			waterFall
		},
		data() {
			return {
				searchKey: '',
				current: 0,
				type: '',
				attractions:[],
				dataList: [],
				strategyList: [],
				userList: [],
				list: [
				{
					name:'景点'
				},{
					name: '游记'
				}, {
					name: '攻略'
				}, {
					name: '用户'
				}]
			}
		},
		onLoad(options) {
			this.searchKey = options.searchKey
			this.getAttractions()
		},
		methods: {
			cancle() {
				uni.navigateBack()
			},
			seeInfo(userId) {
				uni.navigateTo({
					url: '/searchPages/userHome?userId=' + userId
				})
			},
			goDetail(id){
				uni.navigateTo({
					url:'/homePages/Strategy/Strategy?id='+id
				})
			},
			seeAttractionInfo(attractionId) {
				uni.navigateTo({
					url: '/searchPages/attractionInfo?attractionId=' + attractionId
				})
			},
			async getAttractions() {
				const {
					data
				} = await uni.$http.get('/attractions/getAttractionByName/' + this.searchKey)
				data.data.forEach(item => item.image = item.image.split(",")[0]);
				this.attractions = data.data
			},
			change(index) {
				this.current = index;
				if (this.current === 0) {
					this.getAttractions()
				}
				if (this.current === 1) {
					this.type = '游记'
					this.searchBlog()
				}
				
				if (this.current === 2) {
					this.type = '攻略'
					this.searchStrategy()
				}
				if (this.current === 3) {
					this.searchUser()
				}
			},
			async searchBlog() {
				const {
					data
				} = await uni.$http.get('/queryAll/searchByKey?key=' + this.searchKey + '&type=' + this.type)
				if (data.code === 1) {
					data.data.forEach(item => item.images = item.images.split(",")[0]);
					this.dataList = data.data
				} else {
					uni.$showMsg('获取数据失败！')
				}
			},
			handlePublishTimeDesc(createTime) {
				var curTime = new Date();
				var postTime = new Date(createTime);
				var timeDiff = curTime.getTime() - postTime.getTime();
			
				// 单位换算
				var min = 60 * 1000;
				var hour = min * 60;
				var day = hour * 24;
				var week = day * 7;
			
				// 计算发布时间距离当前时间的周、天、时、分
				var exceedWeek = Math.floor(timeDiff / week);
				var exceedDay = Math.floor(timeDiff / day);
				var exceedHour = Math.floor(timeDiff / hour);
				var exceedMin = Math.floor(timeDiff / min);
			
				// 最后判断时间差到底是属于哪个区间，然后return
				if (exceedWeek > 0) {
					return createTime;
				} else {
					if (exceedDay < 7 && exceedDay > 0) {
						return exceedDay + '天前';
					} else {
						if (exceedHour < 24 && exceedHour > 0) {
							return exceedHour + '小时前';
						} else {
							return exceedMin + '分钟前';
						}
					}
				}
			},
			async searchStrategy() {
				const {
					data
				} = await uni.$http.get('/queryAll/searStrategychByKey?key=' + this.searchKey + '&type=' + this.type)
				if (data.code === 1) {
					data.data.forEach(item=>item.createTime=this.handlePublishTimeDesc(item.createTime))
					this.strategyList = data.data
				} else {
					uni.$showMsg('获取数据失败！')
				}
			},
			async getAll() {
				const {
					data
				} = await uni.$http.get('/queryAll/getAll?key=' + this.searchKey)
				if (data.code === 1) {
					data.data.forEach(item => item.images = item.images.split(",")[0]);
					this.dataList = data.data
				} else {
					uni.$showMsg('获取数据失败！')
				}
			},
			async searchUser() {
				const {
					data
				} = await uni.$http.get('/queryAll/searchUser?key=' + this.searchKey)
				if (data.code === 1) {
					this.userList = data.data
				} else {
					uni.$showMsg('获取用户数据失败！')
				}
			},
		}
	}
</script>

<style lang="scss">
	page {
		min-height: 100%;
		background: #f5f7fb;
	}

	.search-page {
		min-height: 100vh;
		background:
			radial-gradient(circle at 12% 8%, rgba(37, 99, 235, .14), transparent 34%),
			linear-gradient(180deg, #f8fbff 0%, #f3f6fb 45%, #eef3f8 100%);
		color: #111827;
	}

	.search-hero {
		position: relative;
		z-index: 5;
	}

	.tn-navbg {
		position: fixed;
		top: 0;
		width: 100%;
		z-index: 100;
		background: linear-gradient(135deg, #0f172a 0%, #2563eb 58%, #14b8a6 100%);
		box-shadow: 0 18rpx 48rpx rgba(37, 99, 235, .18);
	}

	.tn-custom-nav-bar__back {
		width: 64rpx;
		height: 64rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 50%;
		background: rgba(255, 255, 255, .18);
		border: 1rpx solid rgba(255, 255, 255, .32);
		color: #fff;
		box-shadow: inset 0 1rpx 0 rgba(255, 255, 255, .2);

		.icon {
			font-size: 34rpx;
			line-height: 1;
		}
	}

	.search-top {
		position: sticky;
		top: 0;
		z-index: 20;
		padding-left: 26rpx;
		padding-right: 26rpx;
		padding-bottom: 24rpx;
		background: linear-gradient(135deg, rgba(15, 23, 42, .98), rgba(37, 99, 235, .92) 62%, rgba(20, 184, 166, .9));
		border-bottom-left-radius: 34rpx;
		border-bottom-right-radius: 34rpx;
		box-shadow: 0 18rpx 48rpx rgba(37, 99, 235, .18);
	}

	.search-top__inner {
		display: flex;
		align-items: center;
		gap: 18rpx;
	}

	.search-box {
		flex: 1;
		min-width: 0;
		padding: 6rpx;
		border-radius: 24rpx;
		background: rgba(255, 255, 255, .96);
		box-shadow: 0 12rpx 36rpx rgba(15, 23, 42, .16);
	}

	.cancel-chip {
		width: 118rpx;
		height: 70rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 22rpx;
		background: rgba(255, 255, 255, .16);
		color: #fff;
		font-size: 27rpx;
		font-weight: 700;
		border: 1rpx solid rgba(255, 255, 255, .22);
	}

	.search-summary {
		margin-top: 22rpx;
		display: flex;
		align-items: center;
		gap: 14rpx;
		color: rgba(255, 255, 255, .82);
	}

	.search-summary__label {
		font-size: 24rpx;
		padding: 8rpx 18rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, .14);
	}

	.search-summary__key {
		flex: 1;
		min-width: 0;
		font-size: 34rpx;
		font-weight: 800;
		color: #fff;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.tabs-shell {
		position: sticky;
		top: 0;
		z-index: 10;
		margin: 20rpx 24rpx 0;
		overflow: hidden;
		border-radius: 24rpx;
		background: rgba(255, 255, 255, .92);
		box-shadow: 0 14rpx 36rpx rgba(15, 23, 42, .08);
	}

	.result-body {
		padding: 22rpx 24rpx 0;
	}

	.empty-wrap {
		margin-top: 120rpx;
	}

	.attraction-list,
	.strategy-list,
	.user-list {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.attraction-card {
		position: relative;
		display: flex;
		align-items: stretch;
		gap: 20rpx;
		padding: 18rpx;
		border-radius: 24rpx;
		background: rgba(255, 255, 255, .96);
		box-shadow: 0 18rpx 44rpx rgba(15, 23, 42, .08);
		border: 1rpx solid rgba(226, 232, 240, .9);
		overflow: hidden;
		transition: transform .18s ease, box-shadow .18s ease;

		&:active {
			transform: scale(.985);
			box-shadow: 0 10rpx 28rpx rgba(15, 23, 42, .1);
		}
	}

	.attraction-card__image {
		width: 220rpx;
		height: 170rpx;
		flex: 0 0 220rpx;
		border-radius: 20rpx;
		overflow: hidden;
		background: #e2e8f0;
	}

	.attraction-card__content {
		flex: 1;
		min-width: 0;
		padding: 4rpx 0;
	}

	.attraction-card__title,
	.strategy-card__title,
	.user-card__name {
		color: #111827;
		font-weight: 800;
	}

	.attraction-card__title {
		font-size: 32rpx;
		line-height: 42rpx;
	}

	.attraction-card__rate {
		display: flex;
		align-items: center;
		gap: 10rpx;
		margin-top: 14rpx;
	}

	.attraction-card__score {
		color: #2563eb;
		font-size: 24rpx;
		font-weight: 800;
	}

	.attraction-card__address {
		margin-top: 14rpx;
		color: #64748b;
		font-size: 25rpx;
		line-height: 34rpx;
	}

	.attraction-card__arrow {
		width: 34rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.strategy-card {
		display: flex;
		gap: 20rpx;
		padding: 18rpx;
		border-radius: 24rpx;
		background: rgba(255, 255, 255, .96);
		box-shadow: 0 18rpx 44rpx rgba(15, 23, 42, .08);
		border: 1rpx solid rgba(226, 232, 240, .9);
		transition: transform .18s ease;

		&--hover,
		&:active {
			transform: scale(.985);
		}
	}

	.strategy-card__image {
		width: 190rpx;
		height: 150rpx;
		flex: 0 0 190rpx;
		border-radius: 20rpx;
		background: #e2e8f0;
	}

	.strategy-card__body {
		flex: 1;
		min-width: 0;
		display: flex;
		flex-direction: column;
	}

	.strategy-card__label {
		align-self: flex-start;
		padding: 6rpx 16rpx;
		border-radius: 999rpx;
		background: #eff6ff;
		color: #2563eb;
		font-size: 22rpx;
		font-weight: 800;
	}

	.strategy-card__title {
		margin-top: 12rpx;
		font-size: 29rpx;
		line-height: 38rpx;
	}

	.strategy-card__meta {
		margin-top: auto;
		display: flex;
		justify-content: space-between;
		gap: 16rpx;
		color: #64748b;
		font-size: 23rpx;
	}

	.user-card {
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 20rpx;
		border-radius: 24rpx;
		background: rgba(255, 255, 255, .96);
		box-shadow: 0 18rpx 44rpx rgba(15, 23, 42, .08);
		border: 1rpx solid rgba(226, 232, 240, .9);

		&:active {
			transform: scale(.985);
		}
	}

	.user-card__avatar {
		width: 92rpx;
		height: 92rpx;
		border-radius: 24rpx;
		background: #e2e8f0;
	}

	.user-card__main {
		flex: 1;
		min-width: 0;
	}

	.user-card__name {
		font-size: 30rpx;
		line-height: 38rpx;
	}

	.user-card__stats {
		margin-top: 10rpx;
		display: flex;
		gap: 18rpx;
		color: #64748b;
		font-size: 24rpx;
	}

	.user-card__level {
		padding: 10rpx 18rpx;
		border-radius: 999rpx;
		background: linear-gradient(135deg, #111827, #2563eb);
		color: #fff;
		font-size: 22rpx;
		font-weight: 800;
		box-shadow: 0 10rpx 22rpx rgba(37, 99, 235, .18);
	}

	.pubuBox {
		padding: 0;
	}

	.pubuItem {
		column-count: 2;
		column-gap: 20rpx;
	}

	.item-masonry {
		box-sizing: border-box;
		border-radius: 24rpx;
		overflow: hidden;
		background: rgba(255, 255, 255, .96);
		break-inside: avoid;
		margin-bottom: 20rpx;
		box-shadow: 0 18rpx 44rpx rgba(15, 23, 42, .08);
		border: 1rpx solid rgba(226, 232, 240, .9);
	}

	.item-masonry image {
		width: 100%;
		display: block;
		background: #e2e8f0;
	}

	.masonry-meta {
		position: relative;
		display: flex;
		align-items: center;
		gap: 8rpx;
		padding: 14rpx 18rpx 4rpx;
	}

	.masonry-meta__icon {
		color: #2563eb;
		font-size: 30rpx;
	}

	.masonry-meta__location {
		flex: 1;
		min-width: 0;
		color: #475569;
		font-size: 23rpx;
		font-weight: 700;
	}

	.masonry-type {
		padding: 5rpx 12rpx;
		border-radius: 999rpx;
		background: #eff6ff;
		color: #2563eb;
		font-size: 20rpx;
		font-weight: 800;
	}

	.text-show {
		display: -webkit-box;
		text-overflow: ellipsis;
		overflow: hidden;
		-webkit-line-clamp: 1;
		-webkit-box-orient: vertical;
	}

	.listtitle {
		padding: 10rpx 18rpx 20rpx;

		.listtitle1 {
			line-height: 36rpx;
			overflow: hidden;
			font-size: 27rpx;
			text-overflow: ellipsis;
			display: -webkit-box;
			-webkit-line-clamp: 2;
			line-clamp: 2;
			-webkit-box-orient: vertical;
			min-height: 36rpx;
			max-height: 72rpx;
			color: #111827;
			font-weight: 800;
		}
	}

	.Index {
		width: 100%;
		height: 100%;
	}

	.user {
		margin-top: 14rpx;
		display: flex;
		align-items: center;
		gap: 10rpx;

		image {
			border-radius: 50%;
			width: 48rpx;
			height: 48rpx;
			background: #e2e8f0;
		}

		.username {
			font-size: 23rpx;
			font-weight: 700;
			color: #64748b;
		}
	}

	.tn-tabbar-height {
		min-height: 70rpx;
		height: calc(70rpx + env(safe-area-inset-bottom) / 2);
	}
</style>
