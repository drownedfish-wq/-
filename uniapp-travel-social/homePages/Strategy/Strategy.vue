<template>
	<view class="strategy-page">
		<view class="page-glow page-glow--orange"></view>
		<view class="page-glow page-glow--blue"></view>
		<view class="strategy-navbg" :style="{height: vuex_custom_bar_height + 'px'}">
			<tn-nav-bar fixed alpha customBack>
				<view slot="back" class="strategy-nav__back" @click="cancle">
					<text class="icon tn-icon-left-arrow"></text>
				</view>
				<text class="strategy-nav__title u-line-1">{{ isItineraryMode ? '行程详情' : '攻略详情' }}</text>
			</tn-nav-bar>
		</view>
		<view class="strategy-title" :style="{paddingTop: vuex_custom_bar_height + 'px'}">{{displayTitle}}</view>
		<!-- 图片展示区域 -->
		<view v-if="!isItineraryMode && articleInfo.images" class="strategy-swiper-wrap">
			<swiper class="strategy-swiper" indicator-dots autoplay circular>
				<swiper-item v-for="(img, index) in imageList" :key="index">
					<image :src="img" mode="aspectFill" class="strategy-swiper-img"></image>
				</swiper-item>
			</swiper>
		</view>
		<view v-if="isItineraryMode" class="strategy-content-card" style="padding-top: 0;">
			<view class="strategy-itinerary-meta" style="padding: 10rpx 0 18rpx;color:#697586;">
				<text>目的地：{{itineraryInfo.destination || '-'}}</text>
				<text style="margin-left: 16rpx;">天数：{{itineraryInfo.days || '-'}}天</text>
				<text style="margin-left: 16rpx;">主题：{{itineraryInfo.theme || itineraryInfo.travelType || '-'}}</text>
			</view>
		</view>
		<uni-list :border="false" v-if="!isItineraryMode">
			<uni-list-item thumbSize="lg" :thumb="articleInfo.avatar">
<template v-slot:body>
				<view class="strategy-author__info">
					<view class="strategy-author__name">
						<text
							style="margin-top: 6rpx;font-size: 30rpx;margin-right: 8rpx;" @click.stop="goUserHome(articleInfo.userId)">{{articleInfo.username}}</text>
						<u-tag text="官方" size="mini" bgColor="#ba21a8" v-if="articleInfo.userId===1"></u-tag>
					</view>
					<view class="strategy-author__time">发布于 {{articleInfo.createTime}} </view>
				</view>
				</template>
				<template v-slot:footer>
					<view class="strategy-author__action" v-if="articleInfo.userId!==loginUserId">
						<button class="strategy-author__btn" :style="{backgroundColor:isFollow?'#ff0000':'#3c9cff'}"
							@click.stop="goFollow">{{ isFollow ? '已关注' : '关注' }}</button>
					</view>
				</template>
			</uni-list-item>
		</uni-list>
		<view class="strategy-content-card" :class="{ 'strategy-content-card--itinerary': isItineraryMode }">
			<u-parse :content="displayContent"></u-parse>
		</view>
		<view style="position: relative;bottom: 50rpx;" v-if="!isItineraryMode && showOpen">
			<view class="strategy-comment">
				<u-divider text="评论" textColor="#FF6B35" lineColor="#FFD166"></u-divider>
				<view v-if="commentsList.length===0" style="margin-top: 50rpx;">
					<tn-empty mode="comment"></tn-empty>
				</view>
					<view class="strategy-comment__item" v-for="item of commentsList" :key="item.id">
<view class="tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-xl">
						<view class="justify-content-item">
							<view class="tn-flex tn-flex-col-center tn-flex-row-left">
								<view class="logo-pic tn-shadow">
									<view class="logo-image">
										<view class="tn-shadow-blur" @click="goUserHome(item.userId)"
											:style="{backgroundImage: 'url(' + item.avatar + ')',backgroundSize:'cover',width:'70rpx',height:'70rpx'}">
										</view>
									</view>
								</view>
								<view class="tn-padding-right tn-padding-left-sm">
									<view class="tn-padding-right tn-text-df tn-text-bold tn-color-black"
										style="display: flex;" @click="goUserHome(item.userId)">
										{{item.username}}
										<view style="margin-left: 6rpx;" v-if="item.userId===blogData.userId">
											<tn-tag backgroundColor="#ff007f" fontColor="#FFF" size="sm" width="100%"
												shape="circleLeft">作者</tn-tag>
										</view>
									</view>
								</view>
							</view>
						</view>
						<view class="justify-content-item tn-flex-row-center tn-flex-col-center tn-color-gray">
							<view class="tn-text-center">
								<text class="tn-icon-like-fill tn-padding-xs" :style="{color:item.isLike?'#fe3157':''}"
									@click="likeComment(item.id,item.isLike)"></text>
							</view>
							<view class="tn-text-center">
								<text class="tn-text-xs" @click="likeComment(item.id,item.isLike)">{{item.liked}}</text>
							</view>
						</view>
					</view>
						<view class="strategy-comment__text" style="margin: 20rpx 20rpx 20rpx 80rpx;">
						{{item.content}}
						<view class="justify-content-item tn-text-xs tn-color-gray" style="margin-top: 12rpx;">
							{{handlePublishTimeDesc(item.createTime)}}<text
								style="font-size: 12px;margin-left: 22rpx;font-weight: 700;">· {{item.province}}</text>
							<text style="font-size: 12px;margin-left: 22rpx;font-weight: 500;color: black;"
								@click="reply(item.username,item.id)">回复</text>
							<text style="font-size: 12px;margin-left: 13rpx;font-weight: 500;color: black;"
								@click="report" v-if="item.userId!=loginUserId">举报</text>
							<text style="font-size: 12px;margin-left: 13rpx;font-weight: 500;color: #ff4d4f;"
								@click="openDelShow(item.id)" v-if="item.userId==loginUserId">删除</text>
						</view>
					</view>
					<view class="strategy-sub-comment" v-for="children of item.children" :key="children.id">
						<tn-avatar :src="children.avatar" backgroundColor="tn-color-white" size="sm"
							@click="goUserHome(children.userId)" border borderColor="#2b7dcb"
							shape="square"></tn-avatar>
						<text style="color: deepskyblue;font-size: 14px;margin-left: 8rpx;margin-right: 8rpx;"
							@click="goUserHome(children.userId)">{{children.username}}</text>
						<tn-tag backgroundColor="#ff007f" fontColor="#FFF" size="sm" width="80rpx" shape="circleLeft"
							v-if="children.userId===blogData.userId">作者</tn-tag>
						<text class="tn-text-bold tn-padding-right-xs"
							style="margin-left: 8rpx;">回复 @{{children.target}}:</text>
						<text style="line-height: 40rpx;">{{children.content}}</text>
						<view class="tn-flex tn-flex-row-between tn-margin-top-xs">
							<view class="justify-content-item tn-text-xs tn-color-gray" style="padding-top: 5rpx;">
								{{handlePublishTimeDesc(children.createTime)}}<text
									style="font-size: 12px;margin-left: 22rpx;font-weight: 700;">·{{children.province}}</text>
								<text style="font-size: 12px;margin-left: 22rpx;font-weight: 500;color: black;"
									@click="reply(children.username,item.id)">回复</text>
								<text style="font-size: 12px;margin-left: 13rpx;font-weight: 500;color: black;"
									@click="report" v-if="children.userId!=loginUserId">举报</text>
								<text style="font-size: 12px;margin-left: 13rpx;font-weight: 500;color: #ff4d4f;"
									@click="openDelShow(children.id)" v-if="children.userId==loginUserId">删除</text>
							</view>
							<view class="justify-content-item tn-text-xs tn-color-gray">
								<text class="tn-padding-xs" style="font-size: 12px;"
									@click="likeComment(children.id,children.isLike)">{{children.liked}}</text>
								<text class="tn-icon-like-fill" style="font-size: 14px;"
									:style="{color:children.isLike?'#fe3157':''}"
									@click="likeComment(children.id,children.isLike)"></text>
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>
		<view v-if="!isItineraryMode">
			<u-modal :show="delShow" @confirm="delComment" :asyncClose="true" title="确定删除？" :showCancelButton="true"
				@cancel="delShow=false" negativeTop="200"></u-modal>
		</view>
		<u-overlay :show="!isItineraryMode && show">
			<view class="warp">
				<view class="rect" @tap.stop>
					<u--textarea v-model="comment" :placeholder="placeholder" height="200"></u--textarea>
					<view style="display: flex;">
						<u-button type="error" :plain="true" text="取消" @click="closeShow"></u-button>
						<u-button type="primary" :plain="true" text="发布" @click="saveReply"></u-button>
					</view>
				</view>
			</view>
		</u-overlay>
		<tn-popup v-model="showReport" mode="bottom" height="550rpx" width="750rpx" closeBtn borderRadius="30"
			v-if="!isItineraryMode"
			@close="closeshowReport">
			<view style="margin-top: 22rpx;font-weight: 700;margin-left: 20rpx;margin-bottom: 28rpx;">举报原因</view>
			<u-line></u-line>
			<view style="margin-top: 18rpx;margin-left: 20rpx;">
				<text style="margin-right: 8rpx;font-size: 600;">选择原因</text>
				<text style="color: red;margin-top: 30rpx;font-size: 22rpx;">*</text>
			</view>
			<view style="margin-top: 10rpx;display: flex;flex-wrap: wrap;">
				<view v-for="item of reportList" :key="item.id" style="padding: 20rpx;">
					<tn-tag :backgroundColor="item.backgroundColor" fontColor="#080808" width="200rpx"
						@click="selectReports(item.id-1)">{{item.title}}</tn-tag>
				</view>
			</view>
			<view
				class="footerfixed dd-glass tn-padding-left-sm tn-padding-right tn-padding-top-xs tn-padding-bottom-sm">
				<tn-button backgroundColor="tn-bg-red" fontColor="tn-color-white" width="100%"
					@click="submitReport">提交举报</tn-button>
			</view>
		</tn-popup>
		<view class="strategy-bottom-bar" v-if="!isItineraryMode && showOpen">
			<view class="tn-flex tn-flex-row-between tn-flex-col-center">
				<view class="justify-content-item tn-margin-top">
					<view class="tn-flex tn-flex-row-center tn-flex-col-center">
						<view class="tn-flex tn-flex-row-center tn-flex-col-center tn-padding-right tn-padding-left-sm">
						</view>
						<view
							class="topic__info__item__input tn-flex tn-flex-direction-row tn-flex-nowrap tn-flex-col-center tn-flex-row-left ">
							<view class="topic__info__item__input__content" style="width: 440rpx;"
								@click="publishComment">
								<u--input placeholder="说点什么..." maxlength="60" shape="circle" :cursor-spacing="18"
									disabled></u--input>
							</view>
						</view>
					</view>
				</view>
				<view
					class="justify-content-item tn-flex-row-center tn-flex-col-center tn-margin-top tn-margin-right-xs">
					<view style="display: flex;">
						<view style="display: flex;flex-direction: column;align-items: center;margin-right: 12rpx;">
							<view><u-icon name="thumb-up" size="22" @click="goLiked"
									:color="blogData.isLike?'#fa3534':''"></u-icon></view>
							<view><text>{{blogData.liked>1000?1+'k+':blogData.liked}}</text></view>
						</view>
						<view style="display: flex;flex-direction: column;margin-left: 16rpx;align-items: center;">
							<view><u-icon name="chat" size="22"></u-icon></view>
							<view><text>{{commentCount>1000?1+'k+':commentCount}}</text></view>
						</view>
						<view style="display: flex;flex-direction: column;margin-left: 16rpx;align-items: center;">
							<view><u-icon name="eye" size="22"></u-icon></view>
							<view><text>{{browse>10000?1+'w+':browse}}</text></view>
						</view>
					</view>
				</view>
			</view>
		</view>
		<view v-if="isItineraryMode" class="itinerary-footer">
			<view class="itinerary-footer__row">
				<view class="itinerary-footer__btn itinerary-footer__btn--ghost" @click="goRouteListFromItinerary">路线列表</view>
				<view class="itinerary-footer__btn itinerary-footer__btn--ghost" @click="goMyItineraryPage">我的行程</view>
			</view>
			<view
				class="itinerary-footer__btn itinerary-footer__btn--primary"
				:class="{ 'itinerary-footer__btn--disabled': !itineraryRouteId }"
				@click="goReplanItinerary"
			>重新规划</view>
		</view>
		<view class='tn-tabbar-height' v-if="!isItineraryMode"></view>
		<view v-else class="itinerary-footer-spacer"></view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				content: '',
				articleInfo: {},
				itineraryInfo: {},
				isItineraryMode: false,
				show: false,
				delShow: false,
				strategyId: '',
				commentCount: 0, //评论数
				commentsList: [],
				liked: false, //是否点赞
				blogData: '',
				browse: 0,
				id: 0,
				showOpen: false,
				imageList: [], //图片列表
				reportList: [{
						id: 1,
						backgroundColor: '#fffef9',
						title: '广告'
					},
					{
						id: 2,
						backgroundColor: '#fffef9',
						title: '色情低俗'
					},
					{
						id: 3,
						backgroundColor: '#fffef9',
						title: '政治敏感'
					},
					{
						id: 4,
						backgroundColor: '#fffef9',
						title: '违法犯罪'
					},
					{
						id: 5,
						backgroundColor: '#fffef9',
						title: '人身攻击'
					},
					{
						id: 6,
						backgroundColor: '#fffef9',
						title: '虚假信息'
					},
					{
						id: 7,
						backgroundColor: '#fffef9',
						title: '侵犯隐私'
					},
					{
						id: 8,
						backgroundColor: '#fffef9',
						title: '其他违规'
					},
					{
						id: 9,
						backgroundColor: '#fffef9',
						title: '恶意营销'
					},
				],
				loginUserId: '',
				placeholder: '说点什么...',
				longitude: '',
				delId: '',
				latitude: '',
				comment: '', //??
				commentsForm: {}, //??
				showReport: false,
				isFollow: false,
				blogUserId: '',
				currentItineraryId: '',
			}
		},
		created() {
			const _this = this
			uni.getLocation({
				type: 'wgs84',
				altitude: true,
				success: function(res) {
					_this.longitude = res.longitude
					_this.latitude = res.latitude
				}
			});
		},
		onLoad(options) {
			this.loginUserId = uni.getStorageSync('userId')
			this.strategyId = options.id
			if (options.itineraryId) {
				this.isItineraryMode = true
				this.currentItineraryId = options.itineraryId
				this.getItineraryDetail(options.itineraryId)
				return
			}
			this.getStrategy(options.id)
			this.getComments()
			this.queryBrowse()
			this.getPermission()
		},
		computed: {
			displayTitle() {
				if (this.isItineraryMode) {
					return this.itineraryInfo.title || '未命名行程'
				}
				return this.articleInfo.title || '未命名攻略'
			},
			displayContent() {
				if (this.isItineraryMode) {
					const raw = this.itineraryInfo.content || this.itineraryInfo.planContent || ''
					return String(raw).replace(/\n/g, '<br>')
				}
				return this.articleInfo.content || ''
			},
			itineraryRouteId() {
				const info = this.itineraryInfo || {}
				return info.routeId || info.route_id || null
			}
		},
		methods: {
			goRouteListFromItinerary() {
				uni.navigateTo({ url: '/routePages/route-list' })
			},
			goMyItineraryPage() {
				uni.navigateTo({ url: '/homePages/itinerary/itinerary' })
			},
			goReplanItinerary() {
				const rid = this.itineraryRouteId
				if (!rid) {
					uni.showToast({ title: '暂无路线信息', icon: 'none' })
					return
				}
				uni.navigateTo({ url: '/routePages/route-create,routeId=' + rid })
			},
			async getItineraryDetail(itineraryId) {
				try {
					let wrap = null
					try {
						const { data } = await uni.$http.get('/itinerary/detail/' + itineraryId)
						wrap = data
					} catch (e) {
						const { data } = await uni.$http.get('/itinerary/detail?id=' + itineraryId)
						wrap = data
					}
					if (wrap && wrap.code === 1) {
						this.itineraryInfo = wrap.data || {}
					} else {
						uni.$showMsg((wrap && wrap.msg) || '??')
					}
				} catch (e) {
					uni.$showMsg('??')
				}
			},
			async getPermission() {
				const {
					data
				} = await uni.$http.get('/permission/getStatus')
				if (data.code == 1) {
					this.showOpen = true
				} else {
					this.showOpen = false
				}
			},
			async goFollow() {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					})
					uni.$showMsg('Text,??~')
					return
				}
				uni.$http.put("/follow/" + this.blogUserId + "/" + !this.isFollow)
					.then(() => {
						uni.showToast({
							title: this.isFollow ? "?????" : "????",
							duration: 3000
						})
						this.isFollow = !this.isFollow
						setTimeout(() => {
							this.isFollowed()
						}, 1200)
					})
			},
			async isFollowed() {
				const {
					data
				} = await uni.$http.get('/follow/or/not?followUserId=' + this.blogUserId)
				if (data.code === 1) {
					this.isFollow = data.data
				} else {
					return uni.$showMsg()
				}
			},
			async goLiked() {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					})
					uni.$showMsg('Text,??~')
					return
				}
				const {
					data
				} = await uni.$http.put("/blog/like?id=" + this.strategyId)
				if (data.code === 1) {
					this.getStrategy()
					uni.showToast({
						title: this.liked ? '?????' : '????',
						icon: 'success',
						duration: 1500
					})
				} else {
					uni.showToast({
						title: '????',
						icon: 'error'
					})
				}
			},
			openDelShow(id) {
				this.delId = id
				this.delShow = true
			},

			async delComment() {
				const {
					data
				} = await uni.$http.delete('/comments/delComment?commentId=' + this.delId)
				if (data.code === 1) {
					this.getComments()
					uni.showToast({
						title: '??',
						icon: 'success'
					})
					this.delShow = false
				} else {
					uni.showToast({
						title: '??',
						icon: 'error'
					})
				}
			},
			reply(target, pId) {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					})
					uni.$showMsg('Text,??~')
					return
				}
				this.placeholder = '回复 @' + target
				this.commentsForm = {
					content: this.comment,
					foreignId: this.strategyId,
					target: target,
					parentId: pId,
					longitude: this.longitude,
					latitude: this.latitude
				}
				this.show = true
			},
			async publishComment() {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					})
					uni.$showMsg('Text,??~')
					return
				}
				this.commentsForm = {
					content: this.comment,
					foreignId: this.strategyId,
					longitude: this.longitude,
					latitude: this.latitude
				}
				this.show = true
			},
			async saveReply() {
				if (this.comment === '') {
					uni.showToast({
						title: 'Text,??~',
						icon: 'error'
					})
					return
				}
				this.commentsForm.content = this.comment
				const {
					data
				} = await uni.$http.post('/comments/save', this.commentsForm)
				if (data.code === 1) {
					uni.showToast({
						title: '????',
						icon: 'success'
					})
					this.show = false
					this.comment = ''
					this.getComments()
					uni.$showMsg('??~')
				} else {
					uni.$showMsg(data.msg)
				}
			},
			async queryBrowse() {
				if (!uni.getStorageSync('userId')) {
					this.id = 0
				} else {
					this.id = uni.getStorageSync('userId')
				}
				const {
					data
				} = await uni.$http.get('/blog/queryBrowse?blogId=' + this.strategyId + '&id=' + this.id)
				// 添加安全检查，防止 data.data 为 null
				if (data && data.data) {
					this.browse = data.data.browse ? data.data.browse.toString() : '0'
				} else {
					this.browse = '0'
				}
			},

			closeShow() {
				this.placeholder = '说点什么，聊聊吧...'
				this.show = false
				this.comment = ''
			},
			goUserHome(userId) {
				uni.navigateTo({
					url: '/searchPages/userHome?userId=' + userId
				})
			},
			closeshowReport() {
				for (var i = 0; i < this.reportList.length; i++) {
					this.reportList[i].backgroundColor = "#fffef9"
				}
			},
			selectReports(index) {
				if (this.reportList[index].backgroundColor === '#fffef9') {
					this.reportList[index].backgroundColor = '#fe3157'
				} else {
					this.reportList[index].backgroundColor = '#fffef9'
				}
			},
			submitReport() {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					})
					uni.$showMsg('Text,??~')
					return
				}
				if (!this.reportList.map(item => item.backgroundColor).includes('#fe3157')) {
					uni.$showMsg('Text,??!')
					return
				}
				uni.showToast({
					title: '????',
					icon: 'success'
				})
				setTimeout(() => {
					this.showReport = false
				}, 1000)
			},
			//??
			report() {
				this.showReport = true
			},
			//??
			async likeComment(commentId, isLike) {
				const {
					data
				} = await uni.$http.put('/comments/likeComment/' + commentId)
				if (data.code === 1) {
					if (isLike) {
						this.getComments()
					} else {
						this.getComments()
					}
				} else {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					})
					uni.$showMsg('??!~')
				}
			},
			async getComments() {
				const {
					data
				} = await uni.$http.get('/comments/getComments?foreignId=' + this.strategyId)
				if (data.code === 1) {
					this.commentsList = data.data.comments
					this.commentCount = data.data.count.toString()
					this.commentsList.createTime = this.handlePublishTimeDesc(data.data.comments.createTime)
				} else {
					return uni.$showMsg()
				}
			},
			handlePublishTimeDesc(createTime) {
				var curTime = new Date();
				var postTime = new Date(createTime);
				var timeDiff = curTime.getTime() - postTime.getTime();

				// ??
				var min = 60 * 1000;
				var hour = min * 60;
				var day = hour * 24;
				var week = day * 7;

				// ??,Text,Text,Text
				var exceedWeek = Math.floor(timeDiff / week);
				var exceedDay = Math.floor(timeDiff / day);
				var exceedHour = Math.floor(timeDiff / hour);
				var exceedMin = Math.floor(timeDiff / min);

				// ??,Textreturn
				if (exceedWeek > 0) {
					return createTime;
				} else {
					if (exceedDay < 7 && exceedDay > 0) {
						return exceedDay + '??';
					} else {
						if (exceedHour < 24 && exceedHour > 0) {
							return exceedHour + '??';
						} else {
							return exceedMin + '??';
						}
					}
				}
			},
			async getStrategy(id) {
				const {
					data
				} = await uni.$http.get('/blog/queryBlogById?id=' + this.strategyId)
				if (data.code === 1) {
					this.articleInfo = data.data
					this.blogData = data.data
					this.blogUserId = data.data.userId
					this.liked = data.data.isLike
					// 处理图片列表，从数据库获取的images字段是逗号分隔的字符串
					if (data.data.images) {
						this.imageList = data.data.images.split(',').filter(img => img.trim())
					}
					this.isFollowed()
				}
			},
			cancle() {
				uni.navigateBack()
			}
		}
	}
</script>

<style lang="scss" scoped>
	* {
		margin: 0;
		padding: 0;
		box-sizing: border-box;
	}

	/* ===== 页面基础 ===== */
	page {
		background-color: #F5F7FA;
	}

	.strategy-page {
		position: relative;
		background:
			radial-gradient(circle at top left, rgba(255, 180, 92, 0.24), transparent 28%),
			linear-gradient(180deg, #fff8f0 0%, #f6f8fc 24%, #f3f7fb 100%);
		overflow: hidden;
		min-height: 100vh;
	}

	/* ===== 页面光晕装饰 ===== */
	.page-glow {
		position: absolute;
		border-radius: 50%;
		filter: blur(18rpx);
		pointer-events: none;
		opacity: 0.8;
	}

	.page-glow--orange {
		top: 100rpx;
		left: -110rpx;
		width: 280rpx;
		height: 280rpx;
		background: radial-gradient(circle, rgba(255, 164, 76, 0.35), rgba(255, 164, 76, 0));
	}

	.page-glow--blue {
		top: 620rpx;
		right: -120rpx;
		width: 320rpx;
		height: 320rpx;
		background: radial-gradient(circle, rgba(56, 189, 248, 0.22), rgba(56, 189, 248, 0));
	}

	/* ===== 导航栏 ===== */
	.strategy-navbg {
		background: rgba(255,255,255,0.92);
		backdrop-filter: blur(18rpx);
		box-shadow: 0 4rpx 20rpx rgba(15,23,42,0.08);
		position: fixed;
		top: 0;
		width: 100%;
		z-index: 100;
	}

	.strategy-nav__title {
		font-size: 36rpx;
		font-weight: 700;
		color: #1f2d3d;
	}

	.strategy-nav__back {
		width: 60%;
		height: 100%;
		position: relative;
		display: flex;
		justify-content: space-evenly;
		align-items: center;
		box-sizing: border-box;
		background-color: rgba(255, 107, 53, 0.12);
		border-radius: 1000rpx;
		border: 1rpx solid rgba(255, 107, 53, 0.18);
		color: #FF6B35;
		font-size: 18px;
		transition: all 0.15s ease;

		&:active {
			background-color: rgba(255, 107, 53, 0.22);
			transform: scale(0.95);
		}

		.icon {
			display: block;
			flex: 1;
			margin: auto;
			text-align: center;
		}
	}

	::v-deep .tn-nav-bar {
		background: transparent !important;
	}

	/* ===== 标题 ===== */
	.strategy-title {
		padding: 24rpx 28rpx;
		margin-top: 16rpx;
		padding-bottom: 0;
		font-size: 40rpx;
		font-weight: 800;
		line-height: 1.4;
		color: #1f2d3d;
		letter-spacing: 1rpx;
	}

	/* ===== 轮播图 ===== */
	.strategy-swiper-wrap {
		margin: 0 20rpx;
		border-radius: 36rpx;
		overflow: hidden;
		box-shadow: 0 20rpx 56rpx rgba(15,23,42,0.12);

		.strategy-swiper {
			width: 100%;
			height: 400rpx;
		}

		.strategy-swiper-img {
			width: 100%;
			height: 100%;
		}
	}

	/* ===== 作者信息卡片 ===== */
	::v-deep .uni-list {
		background: rgba(255,255,255,0.90) !important;
		margin: 24rpx 20rpx 0 !important;
		border-radius: 36rpx !important;
		box-shadow: 0 20rpx 56rpx rgba(15,23,42,0.10) !important;
		backdrop-filter: blur(18rpx) !important;
		border: 1rpx solid rgba(255,255,255,0.92) !important;
		padding: 8rpx 0 !important;
	}

	.strategy-author__info {
		flex: 1;
		display: flex;
		flex-direction: column;
		font-size: 14px;
	}

	.strategy-author__name {
		display: flex;
		align-items: center;
		margin-bottom: 8rpx;
		font-size: 30rpx;
		color: #1f2d3d;
		font-weight: 700;
	}

	.strategy-author__time {
		color: #8a94a6;
		font-size: 24rpx;
	}

	.strategy-author__action {
		display: flex;
		align-items: center;
	}

	.strategy-author__btn {
		display: flex;
		align-items: center;
		font-size: 26rpx;
		height: 60rpx;
		padding: 0 28rpx;
		color: #fff;
		border-radius: 999rpx;
		border: none;
		background: linear-gradient(135deg, #ff9352, #ff6b4a);
		box-shadow: 0 12rpx 28rpx rgba(255,107,53,0.36);
		font-weight: 700;
		transition: all 0.15s ease;

		&:active {
			transform: scale(0.95);
			box-shadow: 0 6rpx 16rpx rgba(255,107,53,0.2);
		}
	}

	/* ===== 内容区域 ===== */
	.strategy-content-card {
		padding: 32rpx 28rpx;
		margin: 24rpx 20rpx 0;
		background: rgba(255,255,255,0.90);
		border-radius: 36rpx;
		border: 1rpx solid rgba(255,255,255,0.92);
		box-shadow: 0 20rpx 56rpx rgba(15,23,42,0.10);
		backdrop-filter: blur(18rpx);
		font-size: 28rpx;
		line-height: 1.8;
		color: #697586;
		overflow: hidden;

		::v-deep .u-parse {
			font-size: 28rpx;
			line-height: 1.8;
			color: #697586;
			text-align: justify;
		}
	}

	.strategy-content-card--itinerary {
		padding-bottom: calc(200rpx + env(safe-area-inset-bottom));
	}

	/* ===== 行程元信息 ===== */
	.strategy-itinerary-meta {
		font-size: 26rpx;
		color: #697586;
	}

	/* ===== 评论区 ===== */
	.strategy-comment {
		padding: 24rpx 20rpx;
		margin: 24rpx 20rpx 0;
		background: rgba(255,255,255,0.88);
		border-radius: 36rpx;
		border: 1rpx solid rgba(255,255,255,0.90);
		box-shadow: 0 20rpx 56rpx rgba(15,23,42,0.10);
		backdrop-filter: blur(12rpx);

		::v-deep .u-divider {
			font-size: 30rpx;
			font-weight: 700;
			color: #FF6B35 !important;
			margin-bottom: 24rpx;
		}

		.strategy-comment__item {
			margin-top: 30rpx;
			margin-bottom: 10rpx;
		}

		.logo-pic {
			width: 70rpx;
			height: 70rpx;
			border-radius: 26rpx;
			overflow: hidden;
			box-shadow: 0 6rpx 20rpx rgba(15,23,42,0.08);
			transition: transform 0.15s ease;

			&:active {
				transform: scale(0.95);
			}
		}

		.logo-image {
			width: 100%;
			height: 100%;
			background-size: cover;
			background-position: center;
			border-radius: 26rpx;
		}

		/* 评论用户名 */
		.tn-text-bold {
			font-size: 30rpx;
			font-weight: 700;
			color: #1f2d3d;
			transition: color 0.15s ease;

			&:active {
				color: #FF6B35;
			}
		}

		/* 作者标签 */
		::v-deep .tn-tag {
			background: linear-gradient(135deg, #ff9352, #ff6b4a) !important;
			border: none !important;
			border-radius: 999rpx !important;
			padding: 4rpx 16rpx !important;
			font-size: 22rpx !important;
			font-weight: 700 !important;
			box-shadow: 0 4rpx 12rpx rgba(255,107,53,0.3) !important;
		}

		/* 点赞图标 */
		.tn-icon-like-fill {
			font-size: 32rpx;
			transition: all 0.15s ease;

			&:active {
				transform: scale(1.2);
			}
		}

		/* 评论内容 */
		.strategy-comment__text {
			font-size: 28rpx;
			line-height: 1.7;
			color: #697586;
			margin: 16rpx 0;
			word-break: break-word;
		}

		/* 操作按钮 */
		.action-btn {
			font-size: 24rpx;
			color: #8a94a6;
			margin-left: 16rpx;
			transition: all 0.15s ease;

			&:active {
				color: #FF6B35;
			}
		}

		.delete-btn {
			color: #ff4d4f !important;

			&:active {
				color: #ff7875 !important;
			}
		}

		/* 子评论 */
		.strategy-sub-comment {
			background: linear-gradient(135deg, rgba(248,251,255,0.98), rgba(238,248,246,0.96));
			border-radius: 24rpx;
			padding: 20rpx 22rpx;
			margin: 16rpx 30rpx 30rpx 80rpx;
			border-left: 6rpx solid #FF6B35;
			box-shadow: 0 6rpx 20rpx rgba(15,23,42,0.06);
			transition: all 0.15s ease;

			&:active {
				box-shadow: 0 12rpx 24rpx rgba(15,23,42,0.1);
			}

			::v-deep .tn-avatar {
				border-radius: 50% !important;
				box-shadow: 0 4rpx 12rpx rgba(15,23,42,0.08) !important;
			}
		}
	}

	/* ===== 底部操作栏 ===== */
	.strategy-bottom-bar {
		position: fixed;
		width: 100%;
		bottom: 0;
		left: 0;
		right: 0;
		z-index: 999;
		align-items: center;
		min-height: 102rpx;
		padding: 0 10rpx;
		padding-bottom: calc(30rpx + env(safe-area-inset-bottom) / 2);
		background: rgba(255,255,255,0.92);
		backdrop-filter: blur(18rpx);
		box-shadow: 0 -8rpx 24rpx rgba(15,23,42,0.08);
		border-top: 1rpx solid rgba(255,255,255,0.90);

		::v-deep .u-input {
			background: #f5f7fa !important;
			border-radius: 999rpx !important;
			border: 2rpx solid transparent !important;
			transition: all 0.15s ease;

			&:focus {
				background: #fff !important;
				border-color: #FF6B35 !important;
				box-shadow: 0 0 0 4rpx rgba(255,107,53,0.1);
			}
		}
	}

	::v-deep .u-tabbar-item.data-v-b8fe2b06 {
		margin-right: -30rpx;
	}

	.tn-tabbar-height {
		min-height: 80rpx;
		height: calc(80rpx + env(safe-area-inset-bottom) / 2);
	}

	/* ===== 弹窗样式 ===== */
	.warp {
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 40rpx;

		.rect {
			width: 100%;
			max-width: 600rpx;
			background: rgba(255,255,255,0.92);
			border-radius: 36rpx;
			padding: 40rpx;
			box-shadow: 0 20rpx 56rpx rgba(15,23,42,0.12);
			backdrop-filter: blur(18rpx);

			::v-deep .u-textarea {
				background: #f8fbff;
				border-radius: 24rpx;
				padding: 24rpx;
				font-size: 28rpx;
				line-height: 1.7;
				color: #1f2d3d;
				border: 2rpx solid #edf2f7;
			}

			::v-deep .u-button {
				border-radius: 999rpx !important;
				font-size: 28rpx !important;
				font-weight: 700 !important;
				margin: 24rpx 10rpx 0;
				transition: all 0.15s ease !important;

				&:active {
					transform: scale(0.95);
				}
			}
		}
	}

	/* ===== 举报弹窗 ===== */
	::v-deep .tn-popup {
		border-radius: 36rpx 36rpx 0 0 !important;
		box-shadow: 0 -12rpx 32rpx rgba(15,23,42,0.12);
		background: rgba(255,255,255,0.96) !important;
		backdrop-filter: blur(18rpx) !important;

		.report-title {
			font-size: 34rpx;
			font-weight: 800;
			color: #1f2d3d;
			margin: 30rpx 30rpx 20rpx;
		}

		.report-label {
			font-size: 28rpx;
			font-weight: 600;
			color: #697586;
			margin: 20rpx 30rpx 16rpx;
		}

		.report-required {
			color: #ff4d4f;
			font-size: 24rpx;
		}

		.report-tags {
			display: flex;
			flex-wrap: wrap;
			gap: 16rpx;
			padding: 0 30rpx;

			::v-deep .tn-tag {
				background: #f8fbff !important;
				border: 2rpx solid #edf2f7 !important;
				border-radius: 999rpx !important;
				padding: 12rpx 24rpx !important;
				font-size: 26rpx !important;
				color: #2d3a48 !important;
				transition: all 0.15s ease !important;

				&:active {
					background: linear-gradient(135deg, #ff9352, #ff6b4a) !important;
					border-color: transparent !important;
					color: #fff !important;
					transform: scale(0.95);
					box-shadow: 0 8rpx 16rpx rgba(255,107,53,0.3) !important;
				}
			}
		}

		.footerfixed {
			position: sticky;
			bottom: 0;
			left: 0;
			right: 0;
			background: rgba(255,255,255,0.92);
			backdrop-filter: blur(18rpx);
			padding: 24rpx 30rpx;
			border-top: 1rpx solid #edf2f6;

			::v-deep .tn-button {
				background: linear-gradient(135deg, #ff9352, #ff6b4a) !important;
				border: none !important;
				border-radius: 999rpx !important;
				padding: 24rpx !important;
				font-size: 30rpx !important;
				font-weight: 700 !important;
				box-shadow: 0 12rpx 28rpx rgba(255,107,53,0.36) !important;
				transition: all 0.15s ease !important;

				&:active {
					transform: scale(0.98);
					box-shadow: 0 6rpx 16rpx rgba(255,107,53,0.2) !important;
				}
			}
		}
	}

	/* ===== 行程底部栏 ===== */
	.itinerary-footer {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 998;
		padding: 16rpx 24rpx;
		padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
		background: rgba(255,255,255,0.92);
		backdrop-filter: blur(18rpx);
		box-shadow: 0 -8rpx 24rpx rgba(15,23,42,0.08);
		border-top: 1rpx solid rgba(255,255,255,0.90);
	}

	.itinerary-footer__row {
		display: flex;
		gap: 16rpx;
		margin-bottom: 16rpx;
	}

	.itinerary-footer__btn {
		flex: 1;
		text-align: center;
		font-size: 28rpx;
		font-weight: 700;
		padding: 22rpx 16rpx;
		border-radius: 999rpx;
		transition: all 0.15s ease;

		&:active {
			transform: scale(0.96);
		}
	}

	.itinerary-footer__row .itinerary-footer__btn {
		flex: 1;
		margin-bottom: 0;
	}

	.itinerary-footer__btn--ghost {
		background: rgba(255,255,255,0.90);
		color: #1f2d3d;
		border: 2rpx solid #edf2f7;
		box-shadow: 0 4rpx 12rpx rgba(15,23,42,0.04);
	}

	.itinerary-footer__btn--primary {
		background: linear-gradient(135deg, #ff9352, #ff6b4a);
		color: #fff;
		box-shadow: 0 12rpx 28rpx rgba(255,107,53,0.36);
	}

	.itinerary-footer__btn--disabled {
		opacity: 0.45;
	}

	.itinerary-footer-spacer {
		height: calc(220rpx + env(safe-area-inset-bottom));
		min-height: 120rpx;
	}

	/* ===== 通用动画 ===== */
	@keyframes fadeIn {
		from {
			opacity: 0;
			transform: translateY(20rpx);
		}
		to {
			opacity: 1;
			transform: translateY(0);
		}
	}

	.animate-fadeIn {
		animation: fadeIn 0.4s ease-out;
	}
</style>
