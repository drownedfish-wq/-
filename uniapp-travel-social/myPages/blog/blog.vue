<template>
	<view class="blog-page">
		<view class="page-glow page-glow--orange"></view>
		<view class="page-glow page-glow--blue"></view>
		<!-- 顶部自定义导航 -->
		<tn-nav-bar fixed :bottomShadow="true" backTitle=" ">
			<view>
				<text class="blog-nav__title">游记详情</text>
			</view>
		</tn-nav-bar>
		<view class="blog-swiper-wrap" :style="{paddingTop: vuex_custom_bar_height + 'px'}">
			<u-swiper :list="swiperList" indicator indicatorMode="dot" height="800rpx" rcular :autoplay="true"
				:displayMultipleItems="0" bgColor="#ffffff" interval="2000" :circular="true"></u-swiper>
		</view>
		<view class="blog-user-card">
			<view class="blog-user__avatar-wrap">
				<navigator :url="'/searchPages/userHome?userId='+blogData.userId">
					<image :src="blogData.avatar" class="blog-avatar"></image>
				</navigator>
			</view>
			<view class="blog-user__info">
				<view class="blog-user__name-row">
					<navigator :url="'/searchPages/userHome?userId='+blogData.userId">
						<text class="blog-user__name">{{ blogData.username }}</text>
					</navigator>
				</view>
				<text class="blog-user__time">{{ blogData.createTime}} 发布</text>
			</view>
			<view class="blog-user__btn" v-show="blogData.userId!=loginUserId">
				<u-button color="linear-gradient(to right, #ff6034, #ee0a24)" shape="circle"
					@click="goFollow">{{ isFollow ? '取消关注' : '关注Ta' }}</u-button>
			</view>
		</view>
		<view class="blog-tags">
			<u-tag :text="tag" v-for="tag of tagList" shape="circle" :key="tag.id"
				icon="https://cdn.uviewui.com/uview/example/tag.png" bgColor="#fcd912" color="#000000"></u-tag>
		</view>
		<view class="blog-content-card">
			<text class="u-line-1">{{blogData.title}}</text>
			<u-read-more :toggle="true" ref="uReadMore" showHeight="200">
				<u-parse :content="blogData.content" @load="load"></u-parse>
			</u-read-more>
		</view>
		<view class="blog-comment" v-if="showOpen">
			<u-divider text="评论列表" textColor="#FF6B35" lineColor="#FFD166"></u-divider>
			<view class="blog-comment__empty" v-if="commentsList.length===0">
				<tn-empty mode="comment"></tn-empty>
			</view>
			<view class="blog-comment__item animate-fadeIn" v-for="item of commentsList" :key="item.id">
				<!-- 图标logo/头像 -->
				<view class="tn-flex tn-flex-row-between tn-flex-col-center tn-margin-top-xl">
					<view class="justify-content-item">
						<view class="tn-flex tn-flex-col-center tn-flex-row-left">
							<view class="logo-pic tn-shadow">
								<view class="logo-image">
									<view class="tn-shadow-blur" @click="goUserHome(item.userId)"
										:style="{backgroundImage: 'url(' + item.avatar + ')',backgroundSize:'cover'}">
									</view>
								</view>
							</view>
							<view class="tn-padding-right tn-padding-left-sm">
								<view class="tn-padding-right tn-text-df tn-text-bold tn-color-black"
									style="display: flex;" @click="goUserHome(item.userId)">
									{{item.username}}
									<view style="margin-left: 12rpx;" v-if="item.userId===blogData.userId">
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
				<view class="blog-comment__text" style="margin: 20rpx 20rpx 20rpx 90rpx;">
					{{item.content}}
					<view class="justify-content-item tn-text-xs tn-color-gray" style="margin-top: 12rpx;">
						{{handlePublishTimeDesc(item.createTime)}}<text
							class="action-btn">· {{item.province}}</text>
						<text class="action-btn"
							@click="reply(item.username,item.id)">回复</text>
						<text class="action-btn" @click="report"
							v-if="item.userId!=loginUserId">举报</text>
						<text class="action-btn delete-btn"
							@click="openDelShow(item.id)" v-if="item.userId==loginUserId">删除</text>
					</view>
				</view>
				<view class="blog-sub-comment" v-for="children of item.children" :key="children.id"
					style="margin: 20rpx 30rpx 30rpx 90rpx;">
					<tn-avatar :src="children.avatar" backgroundColor="tn-color-white" size="sm"
						@click="goUserHome(children.userId)" border borderColor="#2b7dcb" shape="square"></tn-avatar>
					<text style="color: deepskyblue;font-size: 28rpx;margin-left: 12rpx;margin-right: 12rpx;"
						@click="goUserHome(children.userId)">{{children.username}}</text>
					<tn-tag backgroundColor="#ff007f" fontColor="#FFF" size="sm" width="80rpx" shape="circleLeft"
						v-if="children.userId===blogData.userId">作者</tn-tag>
					<text class="tn-text-bold tn-padding-right-xs"
						style="margin-left: 12rpx;">回复{{children.target}}:</text>
					<text style="line-height: 40rpx;font-size: 28rpx;color: #666;">{{children.content}}</text>
					<view class="tn-flex tn-flex-row-between tn-margin-top-xs">
						<view class="justify-content-item tn-text-xs tn-color-gray" style="padding-top: 8rpx;">
							{{handlePublishTimeDesc(children.createTime)}}<text
								class="action-btn">·{{children.province}}</text>
							<text class="action-btn"
								@click="reply(children.username,item.id)">回复</text>
							<text class="action-btn"
								@click="report" v-if="children.userId!=loginUserId">举报</text>
							<text class="action-btn delete-btn"
								@click="openDelShow(children.id)" v-if="children.userId==loginUserId">删除</text>
						</view>
						<view class="justify-content-item tn-text-xs tn-color-gray">
							<text class="tn-padding-xs" style="font-size: 24rpx;"
								@click="likeComment(children.id,children.isLike)">{{children.liked}}</text>
							<text class="tn-icon-like-fill" style="font-size: 28rpx;"
								:style="{color:children.isLike?'#fe3157':''}"
								@click="likeComment(children.id,children.isLike)"></text>
						</view>
					</view>
				</view>
			</view>
		</view>
		
		<view style="height: 200rpx;"></view>
		<view>
			<u-modal :show="delShow" @confirm="delComment" :asyncClose="true" title="确定删除评论？" :showCancelButton="true"
				@cancel="delShow=false"></u-modal>
		</view>
		<view>
			<u-overlay :show="show">
				<view class="warp">
					<view class="rect" @tap.stop>
						<u--textarea v-model="comment" :placeholder="placeholder" height="200"></u--textarea>
						<view style="display: flex;">
							<u-button type="error" :plain="true" text="取消" @click="closeShow"></u-button>
							<u-button type="primary" :plain="true" text="发表" @click="saveReply"></u-button>
						</view>
					</view>
				</view>
			</u-overlay>
		</view>
		<view style="border-radius: 30%;">
			<tn-popup v-model="showReport" mode="bottom" height="550rpx" width="750rpx" closeBtn borderRadius="30"
				@close="closeshowReport">
				<view class="report-title">评论举报</view>
				<u-line></u-line>
				<view class="report-label">
					<text style="margin-right: 8rpx;">举报原因</text>
					<text class="report-required">*</text>
				</view>
				<view class="report-tags">
					<view v-for="item of reportList" :key="item.id" style="padding: 10rpx 0;">
						<tn-tag :backgroundColor="item.backgroundColor" fontColor="#080808" width="200rpx"
							@click="selectReports(item.id-1)">{{item.title}}</tn-tag>
					</view>
				</view>
				<view class="footerfixed dd-glass tn-padding-left-sm tn-padding-right tn-padding-top-xs tn-padding-bottom-sm">
					<tn-button backgroundColor="tn-bg-red" fontColor="tn-color-white" width="100%"
						@click="submitReport">提交</tn-button>
				</view>
			</tn-popup>
		</view>
		<view class="blog-bottom-bar" style="position: fixed;bottom: 0rpx;left: 0rpx;right: 0rpx;" v-if="showOpen">
			<u-tabbar :placeholder="false" activeColor="#FF6B35" :value="selected">
				<view @click="publishComment" style="margin-top: 12rpx;margin-left: 16rpx;flex: 1;">
					<u--input placeholder="谈谈你的感受吧..." border="surround" shape="circle" :disabled="true"
						disabledColor="#fff"></u--input>
				</view>
				<u-tabbar-item :text="blogData.liked" icon="thumb-up" @click="goLiked"></u-tabbar-item>
				<u-tabbar-item :text="commentCount" icon="chat"></u-tabbar-item>
				<u-tabbar-item :text="browse>10000?1+'w+':browse" icon="eye"></u-tabbar-item>
			</u-tabbar>
		</view>
	</view>

</template>

<script>
	const innerAudioContext = uni.createInnerAudioContext();
	export default {
		name: 'Blog',
		data() {
			return {
				lastRecord: '',
				showChildrenComment: false,
				blogData: '',
				backgroundColor: '#90d7ec',
				placeholder: '亲,请输入你想说的吧...',
				delShow: false,
				showReport: false,
				swiperList: [],
				reportList: [{
						id: 1,
						backgroundColor: '#fffef9',
						title: '谩骂攻击'
					},
					{
						id: 2,
						backgroundColor: '#fffef9',
						title: '色情低俗'
					},
					{
						id: 3,
						backgroundColor: '#fffef9',
						title: '网络暴力'
					},
					{
						id: 4,
						backgroundColor: '#fffef9',
						title: '违法违规'
					},
					{
						id: 5,
						backgroundColor: '#fffef9',
						title: '政治敏感'
					},
					{
						id: 6,
						backgroundColor: '#fffef9',
						title: '垃圾广告'
					},
					{
						id: 7,
						backgroundColor: '#fffef9',
						title: '危害人身安全'
					},
					{
						id: 8,
						backgroundColor: '#fffef9',
						title: '未成年相关'
					},
					{
						id: 9,
						backgroundColor: '#fffef9',
						title: '其他'
					},
				],
				loginUserId: '',
				tagList: '', //标签集合
				commentsList: '', //评论列表
				blogUserId: '', //博主ID
				uId: '', //博主ID	
				commentCount: 0, //评论数量
				liked: false, //是否点赞过
				showOpen: false, 
				isFollow: false, //是否关注博主
				show: false, //遮罩层
				userId: '', //当前登录用户ID
				browse: 0, //当前博客浏览量
				comment: '', //顶级评论
				commentsForm: {}, //评论表单
				selected: 0, //点赞状态
				publishTimeDesc: '', //发布时间描述
				delId: 0, //删除评论的ID
				bId: '', //博客ID
				longitude: '', //经度
				latitude: '', //纬度
				id: '',
				bgMusic:''
			}
		},
		onShow() {
			this.queryBlogById()
			this.getComments()
			this.getBlogUserId()
			this.getPermission()
			setTimeout(()=>{
				this.playVoice(this.bgMusic)
			},500)
		},
		destroyed() {
		   	this.lastRecord=''
			innerAudioContext.stop();  
		},
		methods: {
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
			playVoice(url) { 
				if (url) {
					if (this.lastRecord == url && !innerAudioContext.paused) {
						innerAudioContext.stop();  
						return;
					}
					this.lastRecord = url; 			
					innerAudioContext.src = url;  	
					innerAudioContext.play();		
					innerAudioContext.loop = true
				}
			},
			load() {
				this.$refs.uReadMore.init();
			},
			openChildrenComment() {
				if (this.showChildrenComment === false) {
					this.showChildrenComment = true
				} else {
					this.showChildrenComment = false
				}
			},
			rightClick() {
				uni.navigateBack();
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
			goUserHome(userId) {
				uni.navigateTo({
					url: '/searchPages/userHome?userId=' + userId
				})
			},
			submitReport() {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					})
					uni.$showMsg('亲，先登录才能举报哦~')
					return
				}
				if (!this.reportList.map(item => item.backgroundColor).includes('#fe3157')) {
					uni.$showMsg('亲，请选择举报原因！')
					return
				}
				uni.showToast({
					title: '感谢您的举报~',
					icon: 'success'
				})
				setTimeout(() => {
					this.showReport = false
				}, 1000)
			},
			//举报评论
			report() {
				this.showReport = true
			},
			closeShow() {
				this.placeholder = '亲,请输入你想说的吧...'
				this.show = false
				this.comment = ''
			},
			//点赞评论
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
					uni.$showMsg('请先登录后在操作哦！~')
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
			//删除评论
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
						title: '删除评论成功',
						icon: 'success'
					})
					this.delShow = false
				} else {
					uni.showToast({
						title: '删除评论失败',
						icon: 'error'
					})
				}
			},

			async queryBlogById() {
				const {
					data
				} = await uni.$http.get('/blog/queryBlogById?id=' + this.bId)
				if (data.code === 1) {
					data.data.isLike ? this.selected = 0 : this.selected = 3
					this.swiperList = data.data.images.split(',')  //图片来源
					this.tagList = data.data.tag.split(',')
					this.liked = data.data.isLike
					this.bgMusic=data.data.musicUrl
					this.blogUserId = data.data.userId
					this.isFollowed()
					this.blogData = data.data
				} else {
					return uni.$showMsg()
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
				} = await uni.$http.get('/blog/queryBrowse?blogId=' + this.bId + '&id=' + this.id)
				this.browse = data.data.browse.toString()
			},

			async getComments() {
				const {
					data
				} = await uni.$http.get('/comments/getComments?foreignId=' + this.bId)
				if (data.code === 1) {
					this.commentCount = data.data.count.toString()
					this.commentsList = data.data.comments
					this.commentsList.createTime = this.handlePublishTimeDesc(data.data.comments.createTime)
				} else {
					return uni.$showMsg()
				}
			},
			goSee(userId) {
				uni.navigateTo({
					url: "/searchPages/userHome?userId=" + userId
				})
			},
			async goFollow() {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					})
					uni.$showMsg('亲，先登录哦~')
					return
				}
				uni.$http.put("/follow/" + this.blogUserId + "/" + !this.isFollow)
					.then(() => {
						uni.showToast({
							title: this.isFollow ? "已取消关注" : "关注成功"
						})
						this.isFollow = !this.isFollow
						this.queryBlogById()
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
					uni.$showMsg('亲，先登录哦~')
					return
				}
				const {
					data
				} = await uni.$http.put("/blog/like?id=" + this.bId)
				if (data.code === 1) {
					this.queryBlogById()
					uni.showToast({
						title: this.liked ? '取消点赞成功~' : '点赞成功~',
						icon: 'success',
						duration: 1500
					})
				} else {
					uni.showToast({
						title: '点赞失败~',
						icon: 'error'
					})
				}
			},
			reply(target, pId) {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/homePages/login/login?index=1'
					})
					uni.$showMsg('亲，先登录哦~')
					return
				}
				this.placeholder = '回复 @' + target
				this.commentsForm = {
					content: this.comment,
					foreignId: this.bId,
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
					uni.$showMsg('亲，先登录哦~')
					return
				}
				this.commentsForm = {
					content: this.comment,
					foreignId: this.bId,
					longitude: this.longitude,
					latitude: this.latitude
				}
				this.show = true
			},

			async saveReply() {
				if (this.comment === '') {
					uni.showToast({
						title: '亲，请输入评论内容~',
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
						title: '回复成功~',
						icon: 'success'
					})
					this.show = false
					this.comment = ''
					this.getComments()
				} else {
					
					uni.$showMsg(data.msg)
				}
			},

			async getBlogUserId() {
				const {
					data
				} = await uni.$http.get('/blog/getBlogUserId?blogId=' + this.bId)
				if (data.code === 1) {
					this.uId = data.data.userId
				}
			}
		},
		created() {
			var _this = this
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
			this.bId = options.blogId
			uni.startPullDownRefresh()
			this.queryBlogById()
			this.getComments()
			this.getBlogUserId()
			this.queryBrowse()
			this.loginUserId = uni.getStorageSync('userId')
		},
		onPullDownRefresh() {
			setTimeout(() => {
				this.queryBlogById()
				this.getComments()
				this.getBlogUserId()
				uni.stopPullDownRefresh();
			}, 1200)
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

	.blog-page {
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
	.blog-nav__title {
		font-size: 36rpx;
		font-weight: 700;
		color: #1f2d3d;
	}

	::v-deep .tn-nav-bar {
		background: rgba(255,255,255,0.92) !important;
		backdrop-filter: blur(18rpx) !important;
		box-shadow: 0 4rpx 20rpx rgba(15,23,42,0.08) !important;
	}

	/* ===== 轮播图 ===== */
	.blog-swiper-wrap {
		::v-deep .u-swiper {
			border-radius: 0 0 36rpx 36rpx;
			box-shadow: 0 20rpx 56rpx rgba(15,23,42,0.12);
		}
	}

	/* ===== 用户信息卡片 ===== */
	.blog-user-card {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 32rpx 28rpx 24rpx;
		margin: 24rpx 20rpx 0;
		background: rgba(255,255,255,0.90);
		border-radius: 36rpx;
		border: 1rpx solid rgba(255,255,255,0.92);
		box-shadow: 0 20rpx 56rpx rgba(15,23,42,0.10);
		backdrop-filter: blur(18rpx);
		transition: transform 0.15s ease;

		&:active {
			transform: scale(0.98);
		}

		.blog-user__avatar-wrap {
			flex-shrink: 0;
		}

		.blog-avatar {
			width: 96rpx;
			height: 96rpx;
			border-radius: 26rpx;
			border: 3rpx solid rgba(255,145,86,0.2);
			box-shadow: 0 8rpx 16rpx rgba(15,23,42,0.12);
			transition: transform 0.15s ease;

			&:active {
				transform: scale(0.95);
			}
		}

		.blog-user__info {
			flex: 1;
			margin-left: 22rpx;
		}

		.blog-user__name-row {
			display: flex;
			align-items: center;
		}

		.blog-user__name {
			font-size: 32rpx;
			font-weight: 700;
			color: #1f2d3d;
		}

		.blog-user__time {
			font-size: 24rpx;
			color: #8a94a6;
			margin-top: 8rpx;
			display: block;
		}

		.blog-user__btn {
			flex-shrink: 0;
			margin-left: 16rpx;

			::v-deep .u-button {
				background: linear-gradient(135deg, #ff9352, #ff6b4a) !important;
				border: none !important;
				border-radius: 999rpx !important;
				padding: 14rpx 36rpx !important;
				font-size: 28rpx !important;
				font-weight: 700 !important;
				box-shadow: 0 12rpx 28rpx rgba(255,107,53,0.36) !important;
				transition: all 0.15s ease !important;

				&:active {
					transform: scale(0.95);
					box-shadow: 0 6rpx 16rpx rgba(255,107,53,0.2) !important;
				}
			}
		}
	}

	/* ===== 标签区域 ===== */
	.blog-tags {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
		padding: 22rpx 28rpx;
		margin: 0 20rpx;
		background: rgba(255,255,255,0.88);
		border-radius: 36rpx;
		box-shadow: 0 6rpx 20rpx rgba(15,23,42,0.06);
		backdrop-filter: blur(12rpx);

		::v-deep .u-tag {
			background: linear-gradient(135deg, #FFD166, #FFE08A) !important;
			border: none !important;
			border-radius: 999rpx !important;
			padding: 10rpx 24rpx !important;
			font-size: 26rpx !important;
			font-weight: 600 !important;
			color: #333 !important;
			box-shadow: 0 4rpx 12rpx rgba(255,209,102,0.3) !important;
			transition: all 0.15s ease !important;

			&:active {
				transform: scale(0.95);
			}
		}
	}

	/* ===== 内容区域 ===== */
	.blog-content-card {
		padding: 32rpx 28rpx;
		margin: 24rpx 20rpx 0;
		background: rgba(255,255,255,0.90);
		border-radius: 36rpx;
		border: 1rpx solid rgba(255,255,255,0.92);
		box-shadow: 0 20rpx 56rpx rgba(15,23,42,0.10);
		backdrop-filter: blur(18rpx);

		.u-line-1 {
			font-size: 38rpx;
			font-weight: 800;
			color: #1f2d3d;
			line-height: 1.5;
			letter-spacing: 1rpx;
			margin-bottom: 24rpx;
			display: block;
		}

		::v-deep .u-read-more {
			font-size: 30rpx;
			line-height: 1.8;
			color: #697586;
			text-align: justify;
		}
	}

	/* ===== 评论区域 ===== */
	.blog-comment {
		padding: 24rpx 20rpx;
		margin: 24rpx 20rpx 0;
		background: rgba(255,255,255,0.88);
		border-radius: 36rpx;
		border: 1rpx solid rgba(255,255,255,0.90);
		box-shadow: 0 20rpx 56rpx rgba(15,23,42,0.10);
		backdrop-filter: blur(12rpx);

		.blog-comment__empty {
			margin-top: 50rpx;
		}

		::v-deep .u-divider {
			font-size: 30rpx;
			font-weight: 700;
			color: #FF6B35 !important;
			margin-bottom: 24rpx;
		}

		/* 评论项 */
		.blog-comment__item {
			margin-top: 30rpx;
			margin-bottom: 10rpx;
		}

		.logo-pic {
			width: 72rpx;
			height: 72rpx;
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
		.blog-comment__text {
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
		.blog-sub-comment {
			background: linear-gradient(135deg, rgba(248,251,255,0.98), rgba(238,248,246,0.96));
			border-radius: 24rpx;
			padding: 20rpx 22rpx;
			margin: 16rpx 0;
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
	.blog-bottom-bar {
		background: rgba(255,255,255,0.92);
		backdrop-filter: blur(18rpx);
		box-shadow: 0 -8rpx 24rpx rgba(15,23,42,0.08);
		border-top: 1rpx solid rgba(255,255,255,0.90);
		z-index: 99;
	}

	::v-deep .u-tabbar {
		background: transparent !important;
	}

	::v-deep .u-tabbar-item {
		flex: none !important;
		width: 120rpx !important;
		transition: all 0.15s ease;

		&:active {
			transform: scale(0.95);
		}
	}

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

	::v-deep .u-text__value.data-v-0a574502 {
		margin-right: 16rpx;
	}

	::v-deep .u-text__value.data-v-15831087 {
		padding-right: 10rpx;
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