<template>
	<view class="template-index tn-safe-area-inset-bottom">
		<view class="page-glow page-glow--orange"></view>
		<view class="page-glow page-glow--blue"></view>

		<view class="hero-section">
			<swiper class="card-swiper" :circular="true" :autoplay="true" duration="700" interval="4500" easing-function="easeInOutCubic" @change="cardSwiper">
				<swiper-item v-for="(item,index) in swiperList" :key="index" :class="cardCur==index?'cur':''">
					<view class="swiper-item image-banner" @click="seeAttractionInfo(item.id)">
						<image :src="item.url" mode="aspectFill"></image>
					</view>
				</swiper-item>
			</swiper>

			<view class="hero-overlay"></view>

			<view class="hero-top">
				<view class="hero-top__content">
					<view class="hero-logo">
						<view class="logo-pic" style="background-image:url('https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/5d61615a-4a36-4c5b-ace6-d3ffde8e1ba4.png')"></view>
						<view class="hero-logo__text">
							<text class="hero-logo__name">旅途Go</text>
							<text class="hero-logo__desc">旅行社交与智能路线规划</text>
						</view>
					</view>
					<view class="hero-chip"><text class="hero-chip__text">城市漫游</text></view>
				</view>
			</view>

			<view class="hero-bottom">
				<view class="hero-copy">
					<text class="hero-copy__eyebrow">发现下一段旅程</text>
					<text class="hero-copy__title">把灵感变成路线</text>
					<text class="hero-copy__desc">景点、攻略、社区游记与AI规划一站整合，快速生成适合你的旅行方案。</text>
				</view>
				<view class="indication">
					<block v-for="(item,index) in swiperList" :key="index">
						<view class="spot" :class="cardCur==index?'active':''"></view>
					</block>
				</view>
				<view class="hero-search" @click="tn('/homePages/search')">
					<view class="hero-search__inner"><text class="hero-search__icon tn-icon-search"></text><text class="hero-search__text">搜索城市 / 景点 / 攻略</text></view>
					<view class="hero-search__btn"><text class="hero-search__btn-text">搜索</text></view>
				</view>
				<view class="hero-stats">
					<view class="hero-stat"><text class="hero-stat__value">{{ swiperList.length }}</text><text class="hero-stat__label">精选目的地</text></view>
					<view class="hero-stat"><text class="hero-stat__value">{{ strategyList.length }}</text><text class="hero-stat__label">攻略</text></view>
					<view class="hero-stat"><text class="hero-stat__value">{{ list.length }}</text><text class="hero-stat__label">游记</text></view>
				</view>
			</view>
		</view>

		<view class="ai-entry">
			<!-- 科技感装饰层：光球 + 网格 -->
			<view class="ai-entry__deco">
				<view class="ai-entry__orb ai-entry__orb--violet"></view>
				<view class="ai-entry__orb ai-entry__orb--cyan"></view>
				<view class="ai-entry__grid"></view>
			</view>
			<!-- 流光边框动画 -->
			<view class="ai-entry__shimmer"></view>
			<!-- 旅行路线微装饰 -->
			<view class="ai-entry__route-deco">
				<view class="ai-entry__route-dot"></view>
				<view class="ai-entry__route-line"></view>
				<view class="ai-entry__route-dot ai-entry__route-dot--end"></view>
			</view>
			<!-- 点击整个AI助手卡片跳转到aiChat页面 -->
			<view class="ai-entry__header" @click="goToAiChat">
				<view class="ai-entry__icon-wrap"><text class="ai-entry__icon-text">AI</text></view>
				<view class="ai-entry__title-group"><text class="ai-entry__title">AI旅行助手</text><text class="ai-entry__sub">智能规划，快速解答旅行问题</text></view>
				<view class="ai-entry__badge">新</view>
			</view>
			<view class="ai-entry__input-wrap">
				<view class="ai-entry__input" :class="{ 'ai-entry__input--active': aiInputFocus }">
					<input v-model="aiInputText" class="ai-entry__input-field" placeholder="试试：规划 5 天云南行程" placeholder-class="ai-entry__input-ph" @focus="aiInputFocus = true" @blur="aiInputFocus = false" @confirm="sendAiQuestion(aiInputText)" />
					<view class="ai-entry__send-btn" :class="{ 'ai-entry__send-btn--on': aiInputText.trim() }" @click="sendAiQuestion(aiInputText)"><text class="ai-entry__send-icon">发送</text></view>
				</view>
			</view>
			<view v-if="aiLoading" class="ai-entry__typing">
				<view class="ai-entry__dot"></view>
				<view class="ai-entry__dot"></view>
				<view class="ai-entry__dot"></view>
			</view>
			<view v-if="aiReply" class="ai-entry__reply" @click="openAiChat(aiLastQ)">
				<text class="ai-entry__reply-text">{{ aiReply }}</text>
				<text class="ai-entry__reply-more">打开完整对话</text>
			</view>
			<!-- 点击提示词标签，携带问题跳转到aiChat页面并生成回答 -->
			<scroll-view scroll-x class="ai-entry__tags-scroll"><view class="ai-entry__tags"><view v-for="(tag, i) in aiTags" :key="i" class="ai-entry__tag" @click="sendAiQuestion(tag.q)"><text class="ai-entry__tag-icon">{{ tag.icon }}</text><text class="ai-entry__tag-text">{{ tag.label }}</text></view></view></scroll-view>
		</view>

		<view class="function-container" v-if="showOpen">
			<view class="function-head"><view><text class="function-head__title">旅行服务</text><text class="function-head__sub">常用出行工具快捷入口</text></view></view>
			<view class="function-row tn-flex tn-flex-row">
				<view class="function-item tn-flex-1" @click="openTicket"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur" :class="isAndroid ? 'tn-main-gradient-indigo--light tn-color-indigo' : 'tn-main-gradient-purplered--light tn-color-purplered'"><view class="tn-icon-ticket"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">机票</text></view></view></view>
				<view class="function-item tn-flex-1" @click="openRouteInfo"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-aquablue--light tn-color-indigo--dark"><view class="tn-icon-route"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">路线规划</text></view></view></view>
				<view class="function-item tn-flex-1" @click="openRouteList"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-green--light tn-color-green"><view class="tn-icon-map"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">我的路线</text></view></view></view>
				<view class="function-item tn-flex-1" @click="tn('/activityPages/activity')"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-orange--light tn-color-orange"><view class="tn-icon-footprint"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">结伴活动</text></view></view></view>
			</view>
			<view class="function-row tn-flex tn-flex-row">
				<view class="function-item tn-flex-1" @click="tn('/interestPages/turntable')"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-purple--light tn-color-purple"><view class="tn-icon-prize"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">幸运转盘</text></view></view></view>
				<view class="function-item tn-flex-1" @click="openTrainTicket"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-blue--light tn-color-blue"><view class="tn-icon-train"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">火车票</text></view></view></view>
				<view class="function-item tn-flex-1" @click="openHotel"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-cyan--light tn-color-cyan"><view class="tn-icon-home"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">酒店</text></view></view></view>
				<view class="function-item tn-flex-1" @click="openFood"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-red--light tn-color-red"><view class="tn-icon-food"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">美食</text></view></view></view>
			</view>
			<view class="function-row tn-flex tn-flex-row">
				<view class="function-item tn-flex-1" @click="openTravelService"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-green--light tn-color-green"><view class="tn-icon-taxi-fill"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">打车</text></view></view></view>
				<view class="function-item tn-flex-1" @click="openInsurance"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-blue--light tn-color-blue"><view class="tn-icon-safe-fill"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">保险</text></view></view></view>
				<view class="function-item tn-flex-1" @click="openWeather"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-blue--light tn-color-blue"><view class="tn-icon-wea-cloud-sun"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">天气</text></view></view></view>
				<view class="function-item tn-flex-1" @click="openFollowShoot"><view class="function-item__inner tn-flex tn-flex-direction-column tn-flex-row-center tn-flex-col-center"><view class="function-item__icon tn-flex tn-flex-row-center tn-flex-col-center tn-shadow-blur tn-main-gradient-purple--light tn-color-purple"><view class="tn-icon-camera"></view></view><view class="function-item__text tn-color-black tn-text-center tn-margin-top-xs"><text class="tn-text-ellipsis">跟拍</text></view></view></view>
			</view>
		</view>

		<view class="section-header tn-flex tn-flex-row-between tn-margin-top"><view class="section-title-wrap tn-margin"><text class="section-kicker">达人推荐</text><view class="section-title tn-text-bold tn-text-xxl">旅行创作者</view></view></view>
		<view class="up-panel"><swiper class="card-swiper2 tn-margin-top-sm" :circular="true" :autoplay="false" duration="500" interval="5000" @change="resume"><swiper-item v-for="(item,index) in resumeList" :key="index" :class="cardCur2==index?'cur':''" @click="goSee(item.userId)"><view class="swiper-item1 image-banner tn-shadow-blur" style="background-image:url('https://resource.tuniaokj.com/images/resume/resume-bg2.jpg');width: 660rpx;height: 100%;background-size: cover;border-radius: 15rpx;"></view><view class="swiper-item2 image-banner tn-shadow-blur" :style="'background-image:url('+ item.avatar +');width: 120rpx;height: 120rpx;background-size: cover;'"></view><view class="swiper-item-text tn-text-shadow-indigo"><view class="up-card__badge">推荐达人</view><view class="tn-text-bold tn-color-blue--dark up-card__name">{{item.username}}</view><view class="tn-color-blue--dark tn-padding-top-sm up-card__intro">{{item.introduce!==null?item.introduce:'这个人很懒，还没有填写简介'}}</view><view class="up-card__stats"><view class="up-card__stat"><view class="tn-text-xxl tn-color-blue">{{item.likedCount}}</view><view class="tn-margin-top-xs tn-color-grey tn-text-df tn-text-center"><text class="tn-icon-praise"></text><text class="tn-padding-left-xs">获赞</text></view></view><view class="up-card__stat"><view class="tn-text-xxl tn-color-orange">{{item.follow}}</view><view class="tn-margin-top-xs tn-color-grey tn-text-df tn-text-center"><text class="tn-icon-my-add"></text><text class="tn-padding-left-xs">关注</text></view></view><view class="up-card__stat"><view class="tn-text-xxl tn-color-red">{{item.fans}}</view><view class="tn-margin-top-xs tn-color-grey tn-text-df tn-text-center"><text class="tn-icon-flower"></text><text class="tn-padding-left-xs">粉丝</text></view></view></view></view></swiper-item></swiper></view>

		<view class="section-header tn-flex tn-flex-row-between tn-margin-top"><view class="section-title-wrap tn-margin"><text class="section-kicker">热门攻略</text><view class="section-title tn-text-bold tn-text-xxl">精选玩法</view></view><view class="section-more tn-margin tn-text-lg tn-color-grey" @click="goStrategy"><text class="tn-padding-xs">查看更多</text><text class="tn-icon-topics"></text></view></view>
		<view class="strategy-list">
			<view class="strategy-card" v-for="(value,key) in strategyList" :key="key" @click="goDetail(value.id)">
				<view class="strategy-card__cover">
					<image class="strategy-card__img" :src="value.images" mode="aspectFill"></image>
					<view class="strategy-card__badge">攻略</view>
				</view>
				<view class="strategy-card__body">
					<view class="strategy-card__title">{{value.title}}</view>
					<view class="strategy-card__meta">
						<text class="strategy-card__author">{{value.username}}</text>
						<text class="strategy-card__time">{{value.createTime}}</text>
					</view>
				</view>
			</view>
		</view>

		<view class="home-ai-recommend"><view class="home-ai-recommend__header"><view><text class="home-ai-recommend__kicker">AI路线</text><text class="home-ai-recommend__title">AI灵感推荐</text></view><text class="home-ai-recommend__sub">点一下即可让AI继续细化行程</text></view><scroll-view scroll-x class="home-ai-recommend__scroll"><view class="home-ai-recommend__list"><view v-for="route in aiRoutes" :key="route.id" class="home-ai-route" @click="openAiChat(route.prompt)"><image :src="route.cover" mode="aspectFill" class="home-ai-route__img"></image><view class="home-ai-route__body"><text class="home-ai-route__name">{{ route.name }}</text><text class="home-ai-route__desc">{{ route.aiDesc }}</text><view class="home-ai-route__tags"><text v-for="tag in route.tags" :key="tag" class="home-ai-route__tag">{{ tag }}</text></view></view><view class="home-ai-route__badge">AI生成</view></view></view></scroll-view></view>

		<view class="section-header tn-flex tn-flex-row-between tn-margin-top"><view class="section-title-wrap tn-margin"><text class="section-kicker">社区游记</text><view class="section-title tn-text-bold tn-text-xxl">旅行发现</view></view><view class="section-more tn-margin tn-text-lg tn-color-grey" @click="goTravel"><text class="tn-padding-xs">查看更多</text><text class="tn-icon-topics"></text></view></view>
		<view class="Index"><view class="pubuBox"><view class="pubuItem"><view class="item-masonry" v-for="(item, index) in list" :key="item.id"><navigator :url="'/myPages/blog/blog?blogId='+item.id"><view class="item-masonry__cover"><image :src="item.images" mode="widthFix"></image></view></navigator><view class="location-tag" style="display: flex;align-items: center;padding-left: 18rpx;padding-bottom: 10rpx;padding-top: 12rpx;position: relative;"><text class="tn-icon-location-fill" style="color:black;font-size: 18px;margin-right: 8rpx;"></text><text class="text-show" style="color: black;font-weight: 650">{{ item.location }}</text><view style="position: absolute;left: 18rpx;bottom:30rpx;padding-bottom: 18rpx;"><tn-tag backgroundColor="#ffc20e" width="60rpx" height="32rpx" fontColor="#080808">{{item.type}}</tn-tag></view></view><view class="listtitle"><view class="listtitle1">{{ item.content }}</view><view class="user"><image :src="item.avatar" class="image" @click="tn('/searchPages/userHome?userId='+item.userId)"></image><text class="username">{{ item.username }}</text></view></view></view></view></view></view>

		<view class="tn-tabbar-height"></view>
	</view>
</template>
<script>
	export default {
		name: 'Index',
		data() {
			return {
				cardCur: 0,
				isAndroid: true,
				useRemoteHomeData: true,
				aiTags: [
					{ icon: 'AI', label: '周末灵感', q: '推荐适合周末出游的目的地' },
					{ icon: '3D', label: 'VR看景', q: '推荐可以线上预览的旅行景点' },
					{ icon: 'SEA', label: '海滨城市', q: '推荐适合度假的海滨城市' },
					{ icon: 'FOOD', label: '美食路线', q: '推荐一条以美食为主题的旅行路线' },
					{ icon: 'PIC', label: '拍照打卡', q: '推荐适合拍照打卡的景点' },
					{ icon: 'FAM', label: '亲子旅行', q: '推荐适合亲子出游的目的地' }
				],
				aiInputText: '',
				aiInputFocus: false,
				aiLoading: false,
				aiReply: '',
				aiLastQ: '',
				aiRoutes: [
					{
						id: 1,
						name: '云南慢游 5 日',
						aiDesc: '古城、雪山和洱海串联，适合第一次去云南。',
						cover: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=800&q=80',
						tags: ['古城', '雪山', '拍照'],
						prompt: '规划一条丽江、大理、玉龙雪山 5 天云南慢游路线'
					},
					{
						id: 2,
						name: '江南周末漫步',
						aiDesc: '适合短途周末的两日路线，兼顾园林和小吃。',
						cover: 'https://images.unsplash.com/photo-1528127269322-539801943592?auto=format&fit=crop&w=800&q=80',
						tags: ['周末', '轻预算', '城市漫步'],
						prompt: '规划一条江南两日周末城市漫步路线'
					},
					{
						id: 3,
						name: '亲子海滨假期',
						aiDesc: '少折腾、节奏轻，适合家庭一起去海边放松。',
						cover: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80',
						tags: ['亲子', '海边', '轻松'],
						prompt: '推荐一条适合亲子家庭的海滨度假路线'
					}
				],
				swiperList: [{
						id: 1,
						url: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?auto=format&fit=crop&w=800&q=80',
					}, {
						id: 11,
						url: 'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=800&q=80',
					}, {
						id: 16,
						url: 'https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?auto=format&fit=crop&w=800&q=80',
					}, {
						id: 24,
						url: 'https://images.unsplash.com/photo-1488646953014-85cb44e25828?auto=format&fit=crop&w=800&q=80',
					},
					{
						id: 32,
						url: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80',
					}
				],
				cardCur2: 0,
				resumeList: [
					{
						userId: 1,
						username: '路线达人',
						avatar: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80',
						introduce: '专注轻松城市漫步和短途度假路线。',
						likedCount: 1280,
						follow: 86,
						fans: 3420
					},
					{
						userId: 2,
						username: '户外规划师',
						avatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=80',
						introduce: '分享徒步、露营和适合拍照的旅行玩法。',
						likedCount: 960,
						follow: 64,
						fans: 2180
					}
				],
				list: [
					{
						id: 1,
						images: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=800&q=80',
						location: '大理',
						type: '游记',
						content: '在洱海边慢慢喝咖啡，等风和日落。',
						avatar: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=160&q=80',
						username: '米娅',
						userId: 1
					},
					{
						id: 2,
						images: 'https://images.unsplash.com/photo-1528127269322-539801943592?auto=format&fit=crop&w=800&q=80',
						location: '苏州',
						type: '漫步',
						content: '周末穿过园林、河道和本地小吃的一条轻路线。',
						avatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=160&q=80',
						username: '阿乐',
						userId: 2
					}
				],
				showOpen: true,
				strategyList: [
					{
						id: 1,
						title: '云南 5 日慢游攻略',
						username: 'AI规划师',
						createTime: '今天',
						images: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=800&q=80'
					},
					{
						id: 2,
						title: '江南周末城市漫步',
						username: '旅途Go',
						createTime: '昨天',
						images: 'https://images.unsplash.com/photo-1528127269322-539801943592?auto=format&fit=crop&w=800&q=80'
					}
				]
			}
		},
		created() {
			const systemInfo = uni.getSystemInfoSync()
			this.isAndroid = !systemInfo.system.toLocaleLowerCase().includes('ios');
			if (this.useRemoteHomeData) {
				this.getBlogList()
				this.getRecommendUp()
				this.searchStrategy()
				this.getPermission()
			}
		},
		methods: {
			// 点击AI助手卡片空白区域，跳转到aiChat页面（不带问题）
			goToAiChat() {
				uni.navigateTo({ url: '/homePages/aiChat/aiChat' });
			},
			async sendAiQuestion(question) {
				const text = (question || this.aiInputText || '').trim();
				if (!text) return;
				this.aiInputText = '';
				// 直接跳转到 aiChat 页面，传递问题参数
				this.openAiChat(text);
			},
			openAiChat(question) {
				const q = encodeURIComponent(question || '');
				uni.navigateTo({ url: '/homePages/aiChat/aiChat?q=' + q });
			},
			openItinerary() {
				uni.navigateTo({ url: '/homePages/itinerary/itinerary' });
			},
			async getPermission() {
				if (!this.useRemoteHomeData) return
				try {
					const { data } = await uni.$http.get('/permission/getStatus')
					this.showOpen = data && data.code === 1;
				} catch (e) {
					this.showOpen = false;
				}
			},
			goStrategy() {
				uni.navigateTo({
					url: '/activityPages/strategyPages/strategyPages'
				})
			},
			goTravel() {
				uni.navigateTo({
					url: '/activityPages/travelPages/travelPages'
				})
			},
			seeAttractionInfo(attractionId) {
				uni.navigateTo({
					url: '/searchPages/attractionInfo?attractionId=' + attractionId
				})
			},
			goDetail(id) {
				uni.navigateTo({
					url: '/homePages/Strategy/Strategy?id=' + id
				})
			},
			handlePublishTimeDesc(createTime) {
				var curTime = new Date();
				var postTime = new Date(createTime);
				var timeDiff = curTime.getTime() - postTime.getTime();
				var min = 60 * 1000;
				var hour = min * 60;
				var day = hour * 24;
				var week = day * 7;
				var exceedWeek = Math.floor(timeDiff / week);
				var exceedDay = Math.floor(timeDiff / day);
				var exceedHour = Math.floor(timeDiff / hour);
				var exceedMin = Math.floor(timeDiff / min);
				if (exceedWeek > 0) {
					return createTime;
				}
				if (exceedDay < 7 && exceedDay > 0) return exceedDay + '天前';
				if (exceedHour < 24 && exceedHour > 0) return exceedHour + '小时前';
				return Math.max(exceedMin, 1) + '分钟前';
			},
			async searchStrategy() {
				if (!this.useRemoteHomeData) return
				try {
					const { data } = await uni.$http.get('/queryAll/getStrategy')
					const rows = data && data.code === 1 && Array.isArray(data.data) ? data.data : []
					rows.forEach(item => item.createTime = this.handlePublishTimeDesc(item.createTime))
					this.strategyList = rows
				} catch (e) {
					this.strategyList = []
				}
			},
			goSee(userId) {
				uni.navigateTo({
					url: "/searchPages/userHome?userId=" + userId
				})
			},
			seeAll() {
				const parent = this.$parent
				if (parent && typeof parent.switchTabbar === 'function') {
					parent.switchTabbar(1)
					return
				}
				uni.redirectTo({
					url: '/pages/index?index=1'
				})
			},
			async getBlogList() {
				if (!this.useRemoteHomeData) return
				try {
					const { data } = await uni.$http.get('/blog/hot?pageNum=1' + '&pageSize=8')
					const rows = data && Array.isArray(data.data) ? data.data : []
					rows.forEach(item => {
						item.images = typeof item.images === 'string' ? item.images.split(",")[0] : item.images
					});
					this.list = rows
				} catch (e) {
					this.list = []
				}
			},
			async getRecommendUp() {
				if (!this.useRemoteHomeData) return
				try {
					const { data } = await uni.$http.get('/userInfo/getRecommendUp?pageNum=1' + '&pageSize=5')
					this.resumeList = data && Array.isArray(data.data) ? data.data : []
				} catch (e) {
					this.resumeList = []
				}
			},
			openTicket() {
				uni.openEmbeddedMiniProgram({
					appId: 'wx728045e6b59d11ef'
				})
			},
			// cardSwiper
			cardSwiper(e) {
				this.cardCur = e.detail.current
			},
			// resume
			resume(e) {
				this.cardCur2 = e.detail.current
			},
			tn(e) {
				uni.navigateTo({
					url: e,
					fail: (err) => {
						console.error('页面跳转失败', e, err)
						uni.$showMsg('页面跳转失败')
					}
				});
			},
			openRouteInfo() {
				uni.navigateTo({
					url: '/routePages/route-info',
					fail: (err) => {
						console.error('打开路线规划失败', err)
						uni.$showMsg('打开路线规划失败')
					}
				})
			},
			openRouteList() {
				uni.navigateTo({
					url: '/routePages/route-list',
					fail: (err) => {
						console.error('打开路线列表失败', err)
						uni.$showMsg('打开路线列表失败')
					}
				})
			},
			openTrainTicket() {
				uni.navigateTo({
					url: '/ticketPages/ticket-search'
				})
			},
			openHotel() {
				uni.navigateTo({
					url: '/hotelPages/hotel-list'
				})
			},
			openFood() {
				uni.navigateTo({
					url: '/foodPages/food-list'
				})
			},
			openTravelService() {
			uni.navigateTo({
				url: '/taxiPages/taxi-home'
			});
		},
		openTaxi() {
			uni.navigateTo({
				url: '/taxiPages/taxi-home'
			});
		},
		openInsurance() {
			uni.navigateTo({
				url: '/insurancePages/insurance-list?tab=0'
			});
		},
		openWeather() {
			uni.navigateTo({
				url: '/weatherPages/weather-home'
			});
		},
		openFollowShoot() {
			uni.navigateTo({
				url: '/followshootpages/follow-shoot-booking'
			});
		}
	}
};
</script>

<style lang="scss" scoped>
	* {
		margin: 0;
		padding: 0;
		box-sizing: border-box;
	}

	page {
		background-color: $warm-cream;
		height: 100%;
	}

	.template-index {
		background-color: $warm-cream;
	}

	.tn-tabbar-height {
		min-height: 100rpx;
		height: calc(120rpx + env(safe-area-inset-bottom) / 2);
	}

	.section-header {
		align-items: center;
		padding: 0 20rpx;
		
		.section-title {
			color: #2A2622;
			font-size: 36rpx;
			font-weight: 700;
			border-left: 6rpx solid $warm-horizon;
			padding-left: 14rpx;
		}
		
		.section-more {
			display: flex;
			align-items: center;
			font-size: 28rpx;
			color: $warm-horizon;
			cursor: pointer;
		}
	}

	// Function icon area
	.function-container {
		background-color: $warm-paper;
		margin: 20rpx;
		border-radius: 28rpx;
		padding: 24rpx 20rpx 20rpx;
		border-top: 4rpx solid $warm-horizon;
		box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.08);
	}

	.function-row {
		width: 100%;
		margin-bottom: 20rpx;
		
		&:last-child {
			margin-bottom: 0;
		}
	}

	.function-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		height: 140rpx;
		padding: 0 5rpx;
		
		&__inner {
			width: 100%;
			height: 100%;
			display: flex;
			flex-direction: column;
			align-items: center;
			justify-content: center;
		}
		
		&__icon {
			width: 88rpx;
			height: 88rpx;
			border-radius: 50%;
			font-size: 46rpx;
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
				opacity: 0.8;
				background-size: 100% 100%;
				background-image: url(https://resource.tuniaokj.com/images/cool_bg_image/icon_bg6.png);
			}
		}
		
		&__text {
			font-size: 26rpx;
			color: #444;
			margin-top: 10rpx;
			width: 100%;
			text-align: center;
		}
	}

	// ===== Hero ?+ ?====
	.hero-section {
		position: relative;
		width: 100%;
		height: 500rpx;
		overflow: hidden;
	}

	.card-swiper {
		position: absolute !important;
		top: 0; left: 0; right: 0; bottom: 0;
		width: 100% !important;
		height: 100% !important;
		margin: 0;
		border-radius: 0;
		z-index: 1;
	}

	.card-swiper swiper-item {
		width: 100% !important;
		height: 100% !important;
		.swiper-item {
			width: 100%;
			height: 100%;
			overflow: hidden;
			image {
				width: 100%;
				height: 100%;
				display: block;
				// 当前张缓慢推近，形成"呼吸感"（Ken Burns），避免整屏死图
				transform: scale(1);
				transition: transform 6s ease-out;
			}
		}

		&.cur .swiper-item image {
			transform: scale(1.08);
		}
	}

	// Hero top overlay
	.hero-overlay {
		position: absolute;
		top: 0; left: 0; right: 0;
		height: 200rpx;
		background: linear-gradient(to bottom, rgba(0,0,0,0.45) 0%, transparent 100%);
		z-index: 2;
		pointer-events: none;
	}

	// Hero bottom overlay
	.hero-bottom {
		position: absolute;
		bottom: 0; left: 0; right: 0;
		padding: 60rpx 24rpx 24rpx;
		background: linear-gradient(to top, rgba(0,0,0,0.55) 0%, transparent 100%);
		z-index: 3;
		display: flex;
		flex-direction: column;
		gap: 16rpx;
	}

	// Hero top bar
	.hero-top {
		position: absolute;
		top: 0; left: 0; right: 0;
		padding: 60rpx 28rpx 0;
		z-index: 4;
		display: flex;
		align-items: center;
	}

	.hero-logo {
		display: flex;
		align-items: center;
		gap: 14rpx;
		.logo-pic {
			width: 72rpx;
			height: 72rpx;
			border-radius: 50%;
			background-size: cover;
			background-position: center;
			box-shadow: 0 0 0 3rpx rgba(255,255,255,0.55);
		}
		&__name {
			font-size: 34rpx;
			font-weight: 700;
			color: #fff;
			letter-spacing: 2rpx;
			text-shadow: 0 2rpx 8rpx rgba(0,0,0,0.3);
		}
	}

	.indication {
		display: flex;
		flex-direction: row;
		align-items: center;
		justify-content: center;
		gap: 0;
	}

	.spot {
		background-color: rgba(255,255,255,0.6);
		width: 12rpx;
		height: 12rpx;
		border-radius: 50%;
		margin: 0 8rpx;
		transition: all 0.3s ease;
	}

	.spot.active {
		opacity: 1;
		width: 36rpx;
		border-radius: 12rpx;
		background: linear-gradient(90deg, $warm-horizon, $warm-horizon-soft);
	}

	.hero-search {
		display: flex;
		align-items: center;
		gap: 16rpx;
		&__inner {
			flex: 1;
			display: flex;
			align-items: center;
			gap: 14rpx;
			height: 76rpx;
			padding: 0 28rpx;
			background: rgba(255,255,255,0.18);
			border: 1.5rpx solid rgba(255,255,255,0.35);
			border-radius: 50rpx;
			backdrop-filter: blur(8px);
		}
		&__icon {
			font-size: 34rpx;
			color: rgba(255,255,255,0.85);
		}
		&__text {
			font-size: 28rpx;
			color: rgba(255,255,255,0.75);
			flex: 1;
		}
		&__btn {
			height: 76rpx;
			padding: 0 36rpx;
			background: linear-gradient(135deg, $warm-horizon, $warm-horizon-deep);
			border-radius: 50rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			box-shadow: 0 4rpx 16rpx rgba(255,107,53,0.5);
			flex-shrink: 0;
		}
		&__btn-text {
			font-size: 28rpx;
			color: #fff;
			font-weight: 700;
		}
	}

	.card-swiper2 {
		height: 420rpx !important;
		overflow: hidden;
		margin: 0 20rpx;
	}

	.card-swiper2 swiper-item {
		width: 680rpx !important;
		left: 30rpx;
		box-sizing: border-box;
		overflow: initial;
		padding: 0 0rpx 40rpx 0;
	}

	.card-swiper2 swiper-item .swiper-item1 {
		width: 100%;
		display: block;
		height: 100%;
		transform: scale(0.97);
		transition: all 0.2s ease-in 0s;
		will-change: transform;
		background-color: #F3E4D8;
	}

	.card-swiper2 swiper-item.cur .swiper-item1 {
		transform: none;
		transition: all 0.2s ease-in 0s;
		will-change: transform;
	}

	.card-swiper2 swiper-item .swiper-item2 {
		margin-top: -180rpx;
		width: 100%;
		display: block;
		height: 50%;
		border-radius: 50%;
		transform: translate(510rpx, -160rpx) scale(0.9, 0.9);
		transition: all 0.3s ease 0s;
		will-change: transform;
	}

	.card-swiper2 swiper-item.cur .swiper-item2 {
		margin-top: -180rpx;
		width: 100%;
		transform: translate(510rpx, -150rpx) scale(0.9, 0.9);
		transition: all 0.3s ease 0s;
		will-change: transform;
	}

	.card-swiper2 swiper-item .swiper-item-text {
		margin-top: -270rpx;
		width: 100%;
		display: block;
		height: 100%;
		border-radius: 10rpx;
		transform: translate(30rpx, -20rpx) scale(0.8, 0.8);
		transition: all 0.6s ease 0s;
		will-change: transform;
		overflow: hidden;
	}

	.card-swiper2 swiper-item.cur .swiper-item-text {
		margin-top: -270rpx;
		width: 100%;
		transform: translate(20rpx, 0rpx) scale(0.9, 0.9);
		transition: all 0.6s ease 0s;
		will-change: transform;
	}

	.text-show {
		display: -webkit-box;
		text-overflow: ellipsis;
		overflow: hidden;
		-webkit-line-clamp: 1;
		-webkit-box-orient: vertical;
	}

	.pubuBox {
		padding: 22rpx;
	}

	.pubuItem {
		column-count: 2;
		column-gap: 20rpx;
	}

	.item-masonry {
		box-sizing: border-box;
		border-radius: 18rpx;
		overflow: hidden;
		background-color: $warm-paper;
		break-inside: avoid;
		margin-bottom: 20rpx;
		box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.10);
	}

	.item-masonry image {
		width: 100%;
	}

	.listtitle {
		padding: 0 22rpx 22rpx;
		font-size: 24rpx;
		
		.listtitle1 {
			line-height: 39rpx;
			text-overflow: -o-ellipsis-lastline;
			overflow: hidden;
			font-size: 28rpx;
			text-overflow: ellipsis;
			display: -webkit-box;
			-webkit-line-clamp: 2;
			-webkit-box-orient: vertical;
			min-height: 39rpx;
			max-height: 78rpx;
			color: #2A2622;
		}
	}

	.location-tag {
		display: flex;
		align-items: center;
		padding: 12rpx 18rpx;
		position: relative;
		border-bottom: 1rpx solid $warm-cream;
	}

	.user {
		margin-top: 16rpx;
		display: flex;
		align-items: center;
		
		image {
			border-radius: 50%;
			width: 44rpx;
			height: 44rpx;
			margin-right: 12rpx;
		}
		
		.username {
			font-size: 26rpx;
			color: #888;
		}
	}

	// 
		.uni-list {
			background-color: $warm-paper;
			margin: 0 20rpx 20rpx;
			border-radius: 24rpx;
			overflow: hidden;
			box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.08);
		}

		.uni-list-cell {
			position: relative;
			display: flex;
			flex-direction: row;
			justify-content: space-between;
			align-items: center;
		}

		.uni-list-cell-hover {
			background-color: #FBF7EF;
		}

		.uni-list-cell::after {
			position: absolute;
			z-index: 3;
			right: 0;
			bottom: 0;
			left: 30upx;
			height: 1px;
			content: '';
			-webkit-transform: scaleY(.5);
			transform: scaleY(.5);
			background-color: $warm-cream;
		}

		.uni-list .uni-list-cell:last-child::after {
			height: 0upx;
		}

		.uni-media-list {
			padding: 22upx 30upx;
			box-sizing: border-box;
			display: flex;
			width: 100%;
			flex-direction: row;
		}

		.uni-media-list-logo {
			width: 180upx;
			height: 140upx;
			border-radius: 16rpx;
			overflow: hidden;
			margin-right: 20upx;
		}

		.uni-media-list-body {
			display: flex;
			flex: 1;
			flex-direction: column;
			justify-content: space-between;
			align-items: flex-start;
			overflow: hidden;
			height: auto;
		}

		.uni-media-list-text-top {
			width: 100%;
			line-height: 36upx;
			font-size: 28upx;
			color: #2A2622;
			height: 74upx;
			overflow: hidden;
			display: -webkit-box;
			-webkit-line-clamp: 2;
			-webkit-box-orient: vertical;
		}

		.uni-media-list-text-bottom {
			display: flex;
			flex-direction: row;
			justify-content: space-between;
			width: 100%;
			line-height: 30upx;
			font-size: 24upx;
			color: #8B8378;
		}

	// ===== AI ?=====
	.ai-entry {
		margin: 20rpx 20rpx 0;
		background: linear-gradient(135deg, #7A3416 0%, #C75B26 38%, #A8471C 72%, #D2703A 100%);
		border-radius: 24rpx;
		padding: 32rpx 28rpx 24rpx;
		position: relative;
		overflow: hidden;
		box-shadow: 0 8rpx 32rpx rgba(10,37,64,.30);

		// 
		&::before {
			content: '';
			position: absolute;
			right: -40rpx; top: -40rpx;
			width: 200rpx; height: 200rpx;
			border-radius: 50%;
			background: rgba(255,255,255,.03);
			z-index: 0;
		}
		&::after {
			content: '';
			position: absolute;
			right: 60rpx; top: 60rpx;
			width: 120rpx; height: 120rpx;
			border-radius: 50%;
			background: rgba(255,255,255,.05);
			z-index: 0;
		}

		// ===== 科技感装饰层 =====
		&__deco {
			position: absolute;
			inset: 0;
			overflow: hidden;
			pointer-events: none;
			z-index: 0;
		}

		&__orb {
			position: absolute;
			border-radius: 50%;
			filter: blur(18rpx);
			opacity: .85;

			&--violet {
				top: -60rpx;
				right: -100rpx;
				width: 280rpx;
				height: 280rpx;
				background: radial-gradient(circle, rgba(78,132,255,.18) 0%, rgba(78,132,255,0) 72%);
			}

			&--cyan {
				bottom: -80rpx;
				left: -80rpx;
				width: 240rpx;
				height: 240rpx;
				background: radial-gradient(circle, rgba(56,189,248,.16) 0%, rgba(56,189,248,0) 72%);
			}
		}

		&__grid {
			position: absolute;
			inset: 0;
			background-image:
				linear-gradient(rgba(78,132,255,.04) 1rpx, transparent 1rpx),
				linear-gradient(90deg, rgba(78,132,255,.04) 1rpx, transparent 1rpx);
			background-size: 32rpx 32rpx;
			mask-image: linear-gradient(180deg, rgba(0,0,0,.5), rgba(0,0,0,.12) 50%, transparent 85%);
		}

		// 流光边框
		&__shimmer {
			position: absolute;
			inset: 0;
			border-radius: inherit;
			border: 1.5rpx solid transparent;
			background: linear-gradient(var(--shimmer-angle, 135deg), rgba(255,255,255,.0), rgba(255,255,255,.10), rgba(255,255,255,.0)) border-box;
			mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0) border-box;
			mask-composite: exclude;
			animation: aiShimmer 4s ease-in-out infinite;
			z-index: 1;
			pointer-events: none;
		}

		// 旅行路线微装饰
		&__route-deco {
			position: absolute;
			top: 36rpx;
			right: 30rpx;
			display: flex;
			align-items: center;
			gap: 0;
			z-index: 1;
			pointer-events: none;
			opacity: .22;
		}

		&__route-dot {
			width: 10rpx;
			height: 10rpx;
			border-radius: 50%;
			background: rgba(255,255,255,.8);

			&--end {
				width: 14rpx;
				height: 14rpx;
				background: rgba(255,209,102,.9);
				box-shadow: 0 0 8rpx rgba(255,209,102,.5);
			}
		}

		&__route-line {
			width: 40rpx;
			height: 2rpx;
			background: rgba(255,255,255,.4);
		}

		&__header {
			display: flex;
			align-items: center;
			gap: 16rpx;
			margin-bottom: 24rpx;
			position: relative;
			z-index: 2;
		}

		&__icon-wrap {
			width: 64rpx; height: 64rpx;
			border-radius: 18rpx;
			background: linear-gradient(135deg, $warm-horizon, $warm-horizon-soft);
			display: flex; align-items: center; justify-content: center;
			box-shadow: 0 4rpx 16rpx rgba(255,107,53,.5), 0 0 24rpx rgba(255,107,53,.15);
			flex-shrink: 0;
			position: relative;
			overflow: hidden;
			animation: aiIconGlow 3s ease-in-out infinite;
			&::after {
				content: ''; position: absolute;
				inset: 4rpx; border-radius: 14rpx;
				background: rgba(255,255,255,.15);
			}
		}

		&__icon-text {
			font-size: 24rpx; font-weight: 800; color: #fff;
			letter-spacing: 1rpx; position: relative; z-index: 1;
		}

		&__title-group {
			flex: 1;
			display: flex;
			flex-direction: column;
			gap: 4rpx;
		}

		&__title {
			font-size: 30rpx; font-weight: 700; color: #fff;
			letter-spacing: 1rpx;
		}

		&__sub {
			font-size: 22rpx; color: rgba(255,255,255,.62);
		}

		&__badge {
			padding: 4rpx 14rpx; border-radius: 20rpx;
			background: linear-gradient(90deg, #ff9800, #f44336);
			font-size: 20rpx; color: #fff; font-weight: 700;
			letter-spacing: 1rpx;
			box-shadow: 0 4rpx 12rpx rgba(244,67,54,.3);
		}

		&__reply {
			margin-bottom: 18rpx;
			background: rgba(255,255,255,.1);
			border: 1rpx solid rgba(255,255,255,.15);
			border-radius: 16rpx;
			padding: 20rpx 24rpx 14rpx;
			position: relative; z-index: 2;
			backdrop-filter: blur(8rpx);
		}
		&__reply-text {
			font-size: 26rpx;
			color: rgba(255,255,255,.9);
			line-height: 1.7;
			display: block;
			margin-bottom: 10rpx;
			display: -webkit-box;
			-webkit-line-clamp: 5;
			-webkit-box-orient: vertical;
			overflow: hidden;
		}
		&__reply-more {
			display: inline-flex;
			align-items: center;
			font-size: 22rpx;
			color: #F6E3D2;
			&:active { opacity: .7; }
		}
		// AI 思考动画 - 增强发光效果
		&__typing {
			display: flex; align-items: center;
			gap: 10rpx; padding: 4rpx 0 10rpx;
			position: relative; z-index: 2;
		}
		&__dot {
			width: 14rpx; height: 14rpx;
			border-radius: 50%;
			background: rgba(255,255,255,.8);
			box-shadow: 0 0 8rpx rgba(255,255,255,.4), 0 0 16rpx rgba(6,214,160,.2);
			animation: aiDotBounce 1.2s infinite;
			&:nth-child(2) { animation-delay: .2s; }
			&:nth-child(3) { animation-delay: .4s; }
		}

		&__input-wrap {
			margin-bottom: 20rpx; position: relative; z-index: 2;
		}

		&__input {
			background: rgba(255,255,255,.12);
			border: 1.5rpx solid rgba(255,255,255,.2);
			border-radius: 50rpx;
			padding: 18rpx 18rpx 18rpx 28rpx;
			display: flex; align-items: center;
			backdrop-filter: blur(8rpx);
			transition: all .3s ease;
			&--active {
				background: rgba(255,255,255,.18);
				border-color: rgba(78,132,255,.6);
				box-shadow: 0 0 20rpx rgba(78,132,255,.15), inset 0 1rpx 0 rgba(255,255,255,.22);
			}
		}
		&__input-field {
			flex: 1; font-size: 28rpx; color: #fff;
			background: transparent; min-height: 44rpx;
		}
		&__input-ph {
			color: rgba(255,255,255,.5);
		}

		&__send-btn {
			width: 60rpx; height: 60rpx; border-radius: 50%;
			background: linear-gradient(135deg, $warm-horizon, $warm-horizon-deep);
			display: flex; align-items: center; justify-content: center;
			box-shadow: 0 4rpx 12rpx rgba(255,107,53,.5);
			transition: all .2s ease;
			&--on {
				box-shadow: 0 6rpx 18rpx rgba(255,107,53,.6), 0 0 24rpx rgba(255,107,53,.2);
				transform: scale(1.05);
			}
			&:active {
				transform: scale(.92);
				box-shadow: 0 2rpx 8rpx rgba(255,107,53,.4);
			}
		}

		&__send-icon {
			font-size: 28rpx; color: #fff; font-weight: 700;
		}

		&__tags-scroll {
			white-space: nowrap; position: relative; z-index: 2;
		}

		&__tags {
			display: flex;
			gap: 14rpx;
			flex-direction: row;
		}

		&__tag {
			display: inline-flex; align-items: center; gap: 8rpx;
			padding: 12rpx 24rpx; border-radius: 40rpx;
			background: rgba(255,255,255,.12);
			border: 1rpx solid rgba(255,255,255,.22);
			flex-shrink: 0;
			backdrop-filter: blur(6rpx);
			transition: all .2s ease;
			&:active {
				background: rgba(255,107,53,.45);
				transform: scale(.95);
			}
		}

		&__tag-icon {
			font-size: 26rpx;
		}

		&__tag-text {
			font-size: 24rpx; color: rgba(255,255,255,.85); white-space: nowrap;
		}
	}

	.template-index {
		position: relative;
		background:
			radial-gradient(circle at top left, rgba(255, 180, 92, 0.24), transparent 28%),
			linear-gradient(180deg, #FBF7EF 0%, #FBF7EF 24%, #F5EEE3 100%);
		overflow: hidden;
	}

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

	.section-header {
		align-items: flex-end;
		padding: 0 24rpx;
		margin-top: 18rpx;

		.section-title-wrap {
			display: flex;
			flex-direction: column;
			gap: 8rpx;
		}

		.section-kicker {
			font-size: 20rpx;
			letter-spacing: 4rpx;
			color: #C75B26;
			font-weight: 700;
		}

		.section-title {
			color: #2A2622;
			font-size: 40rpx;
			font-weight: 700;
			padding-left: 18rpx;
			position: relative;
			border-left: none;

			&::before {
				content: '';
				position: absolute;
				left: 0;
				top: 6rpx;
				bottom: 6rpx;
				width: 8rpx;
				border-radius: 999rpx;
				background: linear-gradient(180deg, #D2703A, #E0BFA6);
			}
		}

		.section-more {
			display: inline-flex;
			align-items: center;
			height: 56rpx;
			padding: 0 18rpx;
			border-radius: 28rpx;
			font-size: 24rpx;
			color: #C75B26;
			background: rgba(255, 122, 61, 0.08);
			border: 1rpx solid rgba(255, 122, 61, 0.12);
		}
	}

	.hero-section {
		height: 680rpx;
		border-bottom-left-radius: 40rpx;
		border-bottom-right-radius: 40rpx;
		box-shadow: 0 24rpx 60rpx rgba(15, 23, 42, 0.16);
	}

	.hero-overlay {
		inset: 0;
		height: auto;
		background:
			linear-gradient(180deg, rgba(6, 15, 25, 0.62) 0%, rgba(6, 15, 25, 0.16) 28%, rgba(6, 15, 25, 0.74) 100%),
			linear-gradient(135deg, rgba(255, 146, 74, 0.16), rgba(14, 165, 233, 0.16));
	}

	.hero-top {
		padding: 76rpx 28rpx 0;

		&__content {
			display: flex;
			align-items: center;
			justify-content: space-between;
			gap: 16rpx;
		}
	}

	.hero-logo {
		gap: 16rpx;

		.logo-pic {
			width: 78rpx;
			height: 78rpx;
			border-radius: 26rpx;
			box-shadow:
				0 0 0 3rpx rgba(255, 255, 255, 0.18),
				0 16rpx 30rpx rgba(0, 0, 0, 0.18);
		}

		&__text {
			display: flex;
			flex-direction: column;
			gap: 6rpx;
		}

		&__name {
			font-size: 36rpx;
		}

		&__desc {
			font-size: 20rpx;
			color: rgba(255, 255, 255, 0.75);
			letter-spacing: 1rpx;
		}
	}

	.hero-chip {
		padding: 10rpx 18rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.12);
		border: 1rpx solid rgba(255, 255, 255, 0.2);
		backdrop-filter: blur(10rpx);

		&__text {
			font-size: 22rpx;
			font-weight: 700;
			color: #fff;
			letter-spacing: 2rpx;
		}
	}

	.hero-bottom {
		padding: 0 24rpx 28rpx;
		gap: 18rpx;
		background: linear-gradient(to top, rgba(0,0,0,0.18) 0%, transparent 100%);
	}

	.hero-copy {
		display: flex;
		flex-direction: column;
		gap: 10rpx;
		padding-right: 60rpx;

		&__eyebrow {
			font-size: 20rpx;
			letter-spacing: 5rpx;
			color: rgba(255, 240, 212, 0.86);
			font-weight: 700;
		}

		&__title {
			font-size: 48rpx;
			line-height: 1.2;
			font-weight: 700;
			color: #fff;
			text-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.22);
		}

		&__desc {
			font-size: 24rpx;
			line-height: 1.7;
			color: rgba(255, 255, 255, 0.82);
		}
	}

	.indication {
		justify-content: flex-start;
	}

	.spot {
		margin: 0 10rpx 0 0;
	}

	.spot.active {
		width: 40rpx;
		border-radius: 999rpx;
		background: linear-gradient(90deg, #E0BFA6, #C75B26);
	}

	.hero-search {
		&__inner {
			height: 84rpx;
			padding: 0 30rpx;
			background: rgba(255, 255, 255, 0.16);
			border: 1.5rpx solid rgba(255, 255, 255, 0.26);
			border-radius: 999rpx;
			backdrop-filter: blur(14rpx);
			box-shadow: inset 0 1rpx 0 rgba(255, 255, 255, 0.22);
		}

		&__icon {
			color: rgba(255, 255, 255, 0.92);
		}

		&__text {
			color: rgba(255, 255, 255, 0.78);
		}

		&__btn {
			height: 84rpx;
			padding: 0 40rpx;
			background: linear-gradient(135deg, #D2703A, #A8471C);
			border-radius: 999rpx;
			box-shadow: 0 12rpx 28rpx rgba(255, 107, 74, 0.36);
		}

		&__btn-text {
			letter-spacing: 2rpx;
		}
	}

	.hero-stats {
		display: flex;
		gap: 14rpx;
	}

	.hero-stat {
		flex: 1;
		padding: 18rpx 0 16rpx;
		border-radius: 22rpx;
		background: rgba(255, 255, 255, 0.12);
		border: 1rpx solid rgba(255, 255, 255, 0.14);
		backdrop-filter: blur(10rpx);
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 4rpx;

		&__value {
			font-size: 34rpx;
			font-weight: 700;
			color: #fff;
		}

		&__label {
			font-size: 20rpx;
			color: rgba(255, 255, 255, 0.74);
		}
	}

	.function-container {
		background: rgba(255, 255, 255, 0.90);
		margin: 24rpx 20rpx 0;
		border-radius: 36rpx;
		padding: 32rpx 20rpx 22rpx;
		border-top: none;
		border: 1rpx solid rgba(255, 255, 255, 0.92);
		box-shadow: 0 20rpx 56rpx rgba(15, 23, 42, 0.10);
		backdrop-filter: blur(18rpx);
	}

	.function-head {
		padding: 0 12rpx 20rpx;

		&__title {
			display: block;
			font-size: 34rpx;
			font-weight: 800;
			color: #2A2622;
			margin-bottom: 10rpx;
		}

		&__desc {
			display: block;
			font-size: 24rpx;
			line-height: 1.6;
			color: #7c8a9a;
		}
	}

	.function-row {
		margin-bottom: 16rpx;
	}

	.function-item {
		height: 158rpx;
		padding: 0 6rpx;

		&__inner {
			border-radius: 30rpx;
			background: linear-gradient(180deg, rgba(255, 255, 255, 0.94), rgba(246, 249, 252, 0.98));
			box-shadow: 0 6rpx 20rpx rgba(15, 23, 42, 0.06), inset 0 1rpx 0 rgba(255, 255, 255, 0.95);
			transition: transform .15s;
			&:active {
				transform: scale(.96);
			}
		}

		&__icon {
			width: 96rpx;
			height: 96rpx;
			border-radius: 30rpx;
			box-shadow: 0 16rpx 28rpx rgba(15, 23, 42, 0.10);
			transition: transform .15s;
			&:active {
				transform: scale(.92);
			}

			&::after {
				content: '';
				inset: 6rpx;
				border-radius: inherit;
				background: rgba(255, 255, 255, 0.42);
			}
		}

		&__text {
			font-size: 26rpx;
			color: #2d3a48;
			margin-top: 14rpx;
			font-weight: 700;
		}
	}

	.up-panel {
		margin: 0 20rpx;
		padding: 10rpx 0 12rpx;
		border-radius: 36rpx;
		background: linear-gradient(180deg, rgba(255, 255, 255, 0.88), rgba(244, 248, 255, 0.96));
		box-shadow: 0 20rpx 52rpx rgba(31, 41, 55, 0.10);
		backdrop-filter: blur(12rpx);
	}

	.card-swiper2 {
		height: 430rpx !important;
		margin: 0;
	}

	.card-swiper2 swiper-item .swiper-item1 {
		transform: scale(0.965);
		border-radius: 30rpx !important;
		box-shadow: inset 0 0 0 1rpx rgba(255, 255, 255, 0.5);
	}

	.card-swiper2 swiper-item .swiper-item2 {
		border-radius: 34rpx;
		transform: translate(500rpx, -154rpx) scale(0.92);
		box-shadow: 0 18rpx 36rpx rgba(15, 23, 42, 0.24);
	}

	.card-swiper2 swiper-item.cur .swiper-item2 {
		transform: translate(500rpx, -144rpx) scale(0.92);
	}

	.card-swiper2 swiper-item .swiper-item-text {
		margin-top: -278rpx;
		transform: translate(34rpx, -6rpx) scale(0.84);
	}

	.card-swiper2 swiper-item.cur .swiper-item-text {
		margin-top: -278rpx;
		transform: translate(20rpx, 8rpx) scale(0.9);
	}

	.up-card__badge {
		display: inline-flex;
		align-items: center;
		height: 42rpx;
		padding: 0 18rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.82);
		color: #C75B26;
		font-size: 20rpx;
		font-weight: 700;
	}

	.up-card__name {
		margin-top: 12rpx;
	}

	.up-card__intro {
		max-width: 420rpx;
		line-height: 1.6;
	}

	.up-card__stats {
		display: flex;
		padding-top: 32rpx;
		margin-left: -28rpx;
	}

	.up-card__stat {
		flex: 1;
		padding: 18rpx 12rpx;
		background: rgba(255, 255, 255, 0.54);
		border-radius: 22rpx;
		margin-right: 16rpx;

		&:last-child {
			margin-right: 0;
		}
	}

	.uni-list {
		background-color: rgba(255, 255, 255, 0.92);
		margin: 0 20rpx 20rpx;
		border-radius: 32rpx;
		box-shadow: 0 18rpx 48rpx rgba(15, 23, 42, 0.10);
		border: 1rpx solid rgba(255, 255, 255, 0.90);
		backdrop-filter: blur(12rpx);
	}

	.uni-list-cell-hover {
		background-color: #FBF7EF;
	}

	.uni-list-cell::after {
		right: 24rpx;
		left: 24rpx;
		background-color: #EFE7DA;
	}

	.uni-media-list {
		padding: 26rpx 24rpx;
		align-items: center;
	}

	.uni-media-list-cover {
		position: relative;
		width: 188rpx;
		height: 144rpx;
		margin-right: 22rpx;
		flex-shrink: 0;
	}

	.uni-media-list-logo {
		width: 100%;
		height: 100%;
		border-radius: 24rpx;
		margin-right: 0;
	}

	.uni-media-list-mask {
		position: absolute;
		inset: 0;
		border-radius: 24rpx;
		background: linear-gradient(180deg, rgba(0, 0, 0, 0), rgba(0, 0, 0, 0.36));
		display: flex;
		align-items: flex-end;
		padding: 12rpx;
	}

	.uni-media-list-tag {
		padding: 4rpx 12rpx;
		border-radius: 999rpx;
		font-size: 20rpx;
		color: #fff;
		background: rgba(255, 255, 255, 0.2);
		border: 1rpx solid rgba(255, 255, 255, 0.22);
	}

	.uni-media-list-body {
		height: 144rpx;
	}

	.uni-media-list-text-top {
		line-height: 42rpx;
		font-size: 30rpx;
		color: #2A2622;
		height: 84rpx;
		font-weight: 700;
	}

	.uni-media-list-text-bottom {
		color: #6B6358;
	}

	.pubuBox {
		padding: 22rpx 20rpx 10rpx;
	}

	.item-masonry {
		border-radius: 28rpx;
		background: rgba(255, 255, 255, 0.94);
		box-shadow: 0 16rpx 38rpx rgba(15, 23, 42, 0.10);
		border: 1rpx solid rgba(255, 255, 255, 0.92);
		overflow: hidden;
		transition: transform .15s;
		&:active {
			transform: scale(.97);
		}
	}

	.item-masonry__cover {
		overflow: hidden;

		image {
			display: block;
		}
	}

	.location-tag {
		padding: 16rpx 18rpx 12rpx;
		border-bottom: 1rpx solid #EFE7DA;
		background: linear-gradient(180deg, rgba(255, 248, 240, 0.8), rgba(255, 255, 255, 0));
	}

	.listtitle .listtitle1 {
		line-height: 40rpx;
		min-height: 40rpx;
		max-height: 80rpx;
		color: #2A2622;
		font-weight: 600;
	}

	.user image {
		border: 2rpx solid rgba(255, 145, 86, 0.2);
	}

	.user .username {
		color: #5F574C;
	}

	.ai-entry {
		margin: 24rpx 20rpx 0;
		border-radius: 34rpx;
		padding: 36rpx 30rpx 28rpx;
		background: linear-gradient(135deg, #6E2F13 0%, #C75B26 38%, #A8471C 72%, #D2703A 100%);
		box-shadow: 0 20rpx 48rpx rgba(9, 38, 66, 0.28);
	}

	.ai-entry__header {
		position: relative;
		z-index: 2;
	}

	.ai-entry__icon-wrap {
		width: 72rpx;
		height: 72rpx;
		border-radius: 22rpx;
		box-shadow: 0 6rpx 18rpx rgba(255,107,53,.55), 0 0 28rpx rgba(255,107,53,.18);
	}

	.ai-entry__title {
		font-size: 32rpx;
		letter-spacing: 1rpx;
	}

	.ai-entry__sub {
		color: rgba(255,255,255,.72);
	}

	.ai-entry__input {
		background: rgba(255,255,255,.14);
		border-color: rgba(255,255,255,.16);
		backdrop-filter: blur(10rpx);
	}

	.ai-entry__input--active {
		box-shadow: 0 0 22rpx rgba(78,132,255,.18), inset 0 1rpx 0 rgba(255,255,255,.22);
	}

	.ai-entry__send-btn {
		width: 64rpx;
		height: 64rpx;
		box-shadow: 0 10rpx 24rpx rgba(255,107,53,.36);
		transition: all .2s ease;
	}

	.ai-entry__send-btn--on {
		box-shadow: 0 8rpx 22rpx rgba(255,107,53,.55), 0 0 28rpx rgba(255,107,53,.2);
		transform: scale(1.05);
	}

	.ai-entry__tag {
		background: rgba(255,255,255,.14);
		border-color: rgba(255,255,255,.16);
		backdrop-filter: blur(8rpx);
	}

	.home-ai-recommend {
		margin: 24rpx 20rpx 0;
		padding: 30rpx 0 28rpx;
		border-radius: 34rpx;
		background: $warm-paper;
		box-shadow: 0 18rpx 48rpx rgba(15, 23, 42, 0.10);
		backdrop-filter: blur(12rpx);
		overflow: hidden;
	}

	.home-ai-recommend__header {
		display: flex;
		align-items: flex-end;
		justify-content: space-between;
		padding: 0 28rpx 20rpx;
	}

	.home-ai-recommend__kicker {
		display: block;
		font-size: 20rpx;
		font-weight: 700;
		letter-spacing: 4rpx;
		color: #08a88f;
		margin-bottom: 8rpx;
	}

	.home-ai-recommend__title {
		display: block;
		font-size: 34rpx;
		font-weight: 800;
		color: #162434;
	}

	.home-ai-recommend__sub {
		font-size: 23rpx;
		color: #6B6358;
	}

	.home-ai-recommend__scroll {
		white-space: nowrap;
	}

	.home-ai-recommend__list {
		display: flex;
		flex-direction: row;
		gap: 20rpx;
		padding: 0 28rpx;
	}

	.home-ai-route {
		position: relative;
		display: inline-flex;
		width: 560rpx;
		min-height: 210rpx;
		border-radius: 28rpx;
		background: linear-gradient(180deg, #f8fbff, #eef8f6);
		overflow: hidden;
		border: 1rpx solid #edf2f7;
		flex-shrink: 0;
		transition: transform .15s;
		&:active {
			transform: scale(.97);
		}
	}

	.home-ai-route__img {
		width: 200rpx;
		height: 210rpx;
		flex-shrink: 0;
	}

	.home-ai-route__body {
		flex: 1;
		padding: 24rpx 22rpx 20rpx;
		display: flex;
		flex-direction: column;
		gap: 10rpx;
	}

	.home-ai-route__name {
		font-size: 29rpx;
		font-weight: 800;
		color: #2A2622;
	}

	.home-ai-route__desc {
		font-size: 23rpx;
		color: #5F574C;
		line-height: 1.55;
		white-space: normal;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}

	.home-ai-route__tags {
		display: flex;
		flex-wrap: wrap;
		gap: 8rpx;
		margin-top: auto;
	}

	.home-ai-route__tag {
		padding: 5rpx 12rpx;
		border-radius: 999rpx;
		background: rgba(8, 178, 154, 0.1);
		color: #078a78;
		font-size: 20rpx;
	}

	.home-ai-route__badge {
		position: absolute;
		top: 12rpx;
		left: 12rpx;
		padding: 5rpx 12rpx;
		border-radius: 999rpx;
		background: rgba(0, 0, 0, 0.48);
		color: #fff;
		font-size: 20rpx;
	}

	@keyframes aiDotBounce {
		0%, 80%, 100% { transform: translateY(0); opacity: .6; }
		40% { transform: translateY(-10rpx); opacity: 1; }
	}

	@keyframes aiShimmer {
		0% { opacity: .3; }
		50% { opacity: .8; }
		100% { opacity: .3; }
	}

	@keyframes aiIconGlow {
		0%, 100% { box-shadow: 0 4rpx 16rpx rgba(255,107,53,.5), 0 0 24rpx rgba(255,107,53,.15); }
		50% { box-shadow: 0 4rpx 16rpx rgba(255,107,53,.5), 0 0 32rpx rgba(255,107,53,.25); }
	}

	// ===== 精选玩法：卡片式列表（替代原 uni-media-list 行列表）=====
	.strategy-list {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
		padding: 4rpx 20rpx 12rpx;
	}

	.strategy-card {
		display: flex;
		align-items: stretch;
		background: rgba(255, 255, 255, 0.94);
		border: 1rpx solid rgba(42, 38, 34, 0.06);
		border-radius: 28rpx;
		box-shadow: 0 12rpx 30rpx rgba(42, 38, 34, 0.07);
		overflow: hidden;
		transition: transform .18s ease, box-shadow .18s ease;

		&:active {
			transform: scale(.985);
		}

		&__cover {
			position: relative;
			width: 212rpx;
			flex-shrink: 0;
			overflow: hidden;
		}

		&__img {
			width: 100%;
			height: 100%;
			display: block;
			background: $warm-horizon-soft;
		}

		&__badge {
			position: absolute;
			left: 12rpx;
			bottom: 12rpx;
			padding: 4rpx 14rpx;
			border-radius: 999rpx;
			font-size: 20rpx;
			line-height: 1.5;
			color: #FBF7EF;
			background: rgba(199, 91, 38, 0.88);
			backdrop-filter: blur(6rpx);
		}

		&__body {
			flex: 1;
			min-width: 0;
			padding: 22rpx 24rpx;
			display: flex;
			flex-direction: column;
			justify-content: space-between;
			gap: 18rpx;
		}

		&__title {
			font-size: 30rpx;
			line-height: 42rpx;
			font-weight: 700;
			color: $warm-ink;
			display: -webkit-box;
			-webkit-line-clamp: 2;
			-webkit-box-orient: vertical;
			overflow: hidden;
		}

		&__meta {
			display: flex;
			align-items: center;
			justify-content: space-between;
			gap: 12rpx;
			font-size: 22rpx;
			color: $warm-ink-40;
		}

		&__author {
			font-weight: 600;
			color: $warm-ink-60;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
		}

		&__time {
			flex-shrink: 0;
		}
	}

	/* #ifdef H5 */
	// 鼠标悬停反馈：仅在桌面浏览器打开 H5 时生效
	.strategy-card:hover {
		transform: translateY(-4rpx);
		box-shadow: 0 18rpx 42rpx rgba(42, 38, 34, 0.12);
	}

	.item-masonry:hover {
		transform: translateY(-4rpx);
		box-shadow: 0 20rpx 44rpx rgba(42, 38, 34, 0.14);
	}
	/* #endif */
	</style>


