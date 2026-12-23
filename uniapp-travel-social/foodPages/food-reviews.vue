<template>
	<view class="food-reviews-page tn-safe-area-inset-bottom">
		<!-- 顶部自定义导航 -->
		<tn-nav-bar 
			fixed 
			alpha 
			:isBack="true" 
			:bottomShadow="false"
			z-index="9999"
			:customBack="true"
		>
			<!-- 自定义返回按钮 -->
			<template #back>
				<view 
					class="custom-back-btn"
					@click="handleCustomBack"
				>
					<view class="tn-icon-left tn-color-black tn-text-xl"></view>
				</view>
			</template>
			<view class="custom-nav tn-flex tn-flex-col-center tn-flex-row-left">
				<view class="custom-nav__title">
					<text class="tn-text-xxl tn-color-black tn-font-bold">用户评价</text>
				</view>
			</view>
		</tn-nav-bar>

		<!-- 评价统计 -->
		<view class="reviews-stats tn-margin">
			<view class="stats-overall tn-flex tn-flex-col-center">
				<view class="overall-rating tn-text-3xl tn-color-orange tn-font-bold">{{ overallRating }}</view>
				<view class="overall-count tn-text-sm tn-color-grey tn-margin-top-xs">{{ totalReviews }}条评价</view>
			</view>
			<view class="stats-details tn-flex tn-flex-col">
				<view class="stat-item tn-flex tn-flex-row-between tn-margin-top" v-for="(stat, index) in ratingStats" :key="index">
					<view class="stat-label tn-flex tn-flex-row-center">
						<text class="tn-text-sm tn-color-grey">{{ stat.rating }}分</text>
						<view class="tn-icon-star tn-color-yellow tn-text-sm tn-margin-left-xs"></view>
					</view>
					<view class="stat-bar tn-flex tn-flex-row-center">
						<view class="bar-bg" :style="{ width: '100%' }"></view>
						<view class="bar-fill tn-color-orange" :style="{ width: stat.percentage + '%' }"></view>
					</view>
					<view class="stat-count tn-text-xs tn-color-grey tn-margin-left">{{ stat.count }}</view>
				</view>
			</view>
		</view>

		<!-- 评价筛选 -->
		<view class="reviews-filter tn-padding">
			<scroll-view scroll-x="true" class="filter-scroll" enable-flex>
				<view class="filter-item" 
					:class="currentFilter === item.id ? 'active' : ''" 
					v-for="item in filterOptions" :key="item.id"
					@click="switchFilter(item.id)">
					{{ item.name }}
				</view>
			</scroll-view>
		</view>

		<!-- 评价列表 -->
		<view class="reviews-list">
			<view class="review-item tn-margin" v-for="review in filteredReviews" :key="review.id">
				<view class="review-item__header tn-flex tn-flex-row-between">
					<view class="review-item__user tn-flex tn-flex-row-center">
						<tn-avatar size="md" :src="review.userAvatar"></tn-avatar>
						<view class="user-info tn-margin-left">
							<view class="user-name tn-text tn-color-black">{{ review.userName }}</view>
							<view class="review-time tn-text-xs tn-color-grey tn-margin-top-xs">{{ review.createTime }}</view>
						</view>
					</view>
					<view class="review-item__rating tn-flex tn-flex-row-center">
						<view class="tn-icon-star tn-color-yellow tn-text-sm"></view>
						<text class="tn-text-sm tn-color-orange tn-padding-left-xs">{{ review.rating }}</text>
					</view>
				</view>
				<view class="review-item__content tn-margin-top">
					<text class="tn-text tn-color-black">{{ review.content }}</text>
				</view>
				<view class="review-item__images tn-flex tn-flex-wrap tn-margin-top" v-if="review.images && review.images.length > 0">
					<view class="review-image" v-for="(image, index) in review.images" :key="index">
						<image :src="image" mode="aspectFill" @click="previewImage(image, review.images)"></image>
					</view>
				</view>
				<view class="review-item__actions tn-flex tn-flex-row-center tn-margin-top">
					<view class="action-item tn-flex tn-flex-row-center" @click="likeReview(review)">
						<view class="tn-icon" :class="review.isLiked ? 'tn-icon-thumb-up tn-color-blue' : 'tn-icon-thumb-up-o tn-color-grey'"></view>
						<text class="tn-text-xs tn-color-grey tn-padding-left-xs">{{ review.likeCount }}</text>
					</view>
					<view class="action-item tn-flex tn-flex-row-center tn-margin-left">
						<view class="tn-icon-comment-o tn-color-grey tn-text-sm"></view>
						<text class="tn-text-xs tn-color-grey tn-padding-left-xs">回复</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 评价输入框 -->
		<view class="review-input-container">
			<view class="input-box tn-flex tn-flex-row-center">
				<tn-input 
					v-model="newReview.content" 
					placeholder="写下你的评价..." 
					type="textarea" 
					:rows="2"
					placeholder-style="color:#AAAAAA"
					style="flex: 1; margin-right: 20rpx;"
				></tn-input>
				<tn-button 
					backgroundColor="#ff6b6b" 
					color="#fff" 
					shape="round" 
					padding="16rpx 32rpx"
					@click="submitReview"
					:disabled="!canSubmit"
				>
					发布
				</tn-button>
			</view>
			<view class="input-actions tn-flex tn-flex-row-center tn-margin-top">
				<view class="action-item tn-flex tn-flex-row-center" @click="selectImages">
					<view class="tn-icon-camera tn-color-grey tn-text-lg"></view>
					<text class="tn-text-sm tn-color-grey tn-padding-left-xs">添加图片</text>
				</view>
				<view class="rating-selector tn-flex tn-flex-row-center tn-margin-left">
					<text class="tn-text-sm tn-color-grey">评分：</text>
					<view class="stars tn-flex tn-flex-row-center">
						<view 
							class="tn-icon" 
							:class="index < newReview.rating ? 'tn-icon-star tn-color-yellow' : 'tn-icon-star-o tn-color-grey'"
							@click="setRating(index + 1)"
							v-for="index in 5" :key="index"
						></view>
					</view>
				</view>
			</view>
		</view>

		<view class="tn-tabbar-height"></view>
	</view>
</template>

<script>
	export default {
		name: 'FoodReviews',
		data() {
			return {
				foodId: '',
				// 空的评价列表
				reviews: [],
				// 空的筛选后的评价
				filteredReviews: [],
				// 默认评分
				overallRating: 0,
				// 默认评价总数
				totalReviews: 0,
				// 空的评分统计
				ratingStats: [
					{ rating: 5, count: 0, percentage: 0 },
					{ rating: 4, count: 0, percentage: 0 },
					{ rating: 3, count: 0, percentage: 0 },
					{ rating: 2, count: 0, percentage: 0 },
					{ rating: 1, count: 0, percentage: 0 }
				],
				// 筛选选项
				filterOptions: [
					{ id: 1, name: '全部评价' },
					{ id: 2, name: '5分好评' },
					{ id: 3, name: '4分' },
					{ id: 4, name: '3分' },
					{ id: 5, name: '2分及以下' },
					{ id: 6, name: '有图评价' }
				],
				// 当前筛选
				currentFilter: 1,
				// 新评价（保留基本结构）
				newReview: {
					rating: 5,
					content: '',
					images: []
				}
			}
		},
		onLoad(options) {
			if (options && options.foodId) {
				this.foodId = options.foodId;
			}
		},
		computed: {
			// 是否可以提交评价
			canSubmit() {
				return this.newReview.content.trim().length > 0;
			}
		},
		methods: {
			// 切换筛选（简化版）
			switchFilter(filterId) {
				this.currentFilter = filterId;
				// 不再进行实际筛选
			},
			// 预览图片
			previewImage(image, images) {
				uni.previewImage({
					urls: images,
					current: image
				});
			},
			// 设置评分
			setRating(rating) {
				this.newReview.rating = rating;
			},
			// 提交评价（简化版）
			submitReview() {
				uni.showToast({
					title: '评价功能已关闭',
					icon: 'none'
				});
			},
			// 自定义返回按钮处理
			handleCustomBack() {
				// 获取当前页面栈
				const pages = getCurrentPages();
				if (pages.length <= 1) {
					// 如果页面栈只有一个页面，直接跳转到首页
					uni.reLaunch({
						url: '/pages/index'
					});
				} else {
					// 否则返回上一个页面
					uni.navigateBack({
						delta: 1
					});
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.food-reviews-page {
		background-color: #fafafa;
		min-height: 100vh;
	}

	.custom-nav {
		width: 100%;
		padding: 0 20rpx;
		pointer-events: none;
	}

	.custom-nav__title {
		pointer-events: auto;
	}

	/* 自定义返回按钮样式 */
	.custom-back-btn {
		width: 80rpx;
		height: 80rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		cursor: pointer;
		z-index: 10000;
		position: relative;
	}

	.custom-back-btn:hover {
		background-color: rgba(0, 0, 0, 0.05);
		border-radius: 50%;
	}

	/* 评价统计样式 */
	.reviews-stats {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		display: flex;
		flex-direction: row;
	}

	.stats-overall {
		flex: 1;
	}

	.stats-details {
		flex: 2;
	}

	.stat-bar {
		flex: 1;
		height: 20rpx;
		background-color: #f0f0f0;
		border-radius: 10rpx;
		position: relative;
		overflow: hidden;
	}

	.bar-bg {
		position: absolute;
		top: 0;
		left: 0;
		height: 100%;
		background-color: #f0f0f0;
		z-index: 1;
	}

	.bar-fill {
		position: absolute;
		top: 0;
		left: 0;
		height: 100%;
		background-color: #ff6b6b;
		border-radius: 10rpx;
		z-index: 2;
		transition: width 0.3s ease;
	}

	/* 评价筛选样式 */
	.reviews-filter {
		background-color: #fff;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.filter-scroll {
		white-space: nowrap;
	}

	.filter-item {
		display: inline-block;
		padding: 16rpx 36rpx;
		margin-right: 20rpx;
		background-color: #f7f7f7;
		border-radius: 40rpx;
		font-size: 28rpx;
		color: #666;
		transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
	}

	.filter-item.active {
		background: linear-gradient(135deg, #ff6b6b, #ffa500);
		color: #fff;
		font-weight: bold;
		box-shadow: 0 4rpx 16rpx rgba(255, 107, 107, 0.3);
	}

	/* 评价列表样式 */
	.reviews-list {
		padding-bottom: 20rpx;
	}

	.review-item {
		background-color: #fff;
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		transition: all 0.3s ease;
	}

	.review-item:hover {
		box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.12);
	}

	.review-item__images {
		margin-top: 20rpx;
	}

	.review-image {
		height: 120rpx;
		width: 120rpx;
		margin-right: 20rpx;
		margin-bottom: 20rpx;
		border-radius: 10rpx;
		overflow: hidden;
	}

	.review-image image {
		height: 100%;
		width: 100%;
	}

	.action-item {
		transition: all 0.3s ease;
	}

	.action-item:hover {
		transform: scale(1.1);
	}

	/* 评价输入框样式 */
	.review-input-container {
		background-color: #fff;
		border-top: 1rpx solid #f0f0f0;
		padding: 20rpx;
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		z-index: 100;
	}

	.input-box {
		display: flex;
		align-items: flex-end;
	}

	.input-actions {
		margin-top: 20rpx;
	}

	.stars .tn-icon {
		margin-right: 10rpx;
		transition: all 0.3s ease;
	}

	.stars .tn-icon:hover {
		transform: scale(1.2);
	}
</style>