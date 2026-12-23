<template>
	<view class="food-list-page tn-safe-area-inset-bottom">
		<!-- 顶部自定义导航 -->
		<tn-nav-bar 
			fixed 
			alpha 
			:isBack="true" 
			:bottomShadow="false"
			:z-index="9999"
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
					<text class="tn-text-xxl tn-color-black tn-font-bold">美食推荐</text>
				</view>
			</view>
		</tn-nav-bar>

		<!-- 搜索栏 -->
		<view class="search-bar tn-margin tn-padding">
			<view class="search-bar__box tn-flex tn-flex-col-center tn-flex-row-left" 
				style="background-color: rgba(230,230,230,0.8);">
				<view class="search-bar__icon tn-icon-search tn-color-grey"></view>
				<input 
					type="text" 
					v-model="searchKeyword" 
					placeholder="搜索美食、餐厅"
					placeholder-class="search-placeholder" 
					class="search-input" 
					@input="handleSearchInput" 
					@confirm="handleSearch"
				/>
				<view v-if="searchKeyword" class="search-clear" @click="clearSearch">
					<view class="tn-icon-close tn-color-grey"></view>
				</view>
				<view class="search-bar__btn" @click="handleSearch">搜索</view>
			</view>
		</view>

		<!-- 分类标签 -->
		<view v-if="aiRecommendKeyword" class="ai-recommend-banner tn-margin-left tn-margin-right">
			<text class="ai-recommend-banner__label">AI&#25512;&#33616;</text>
			<text class="ai-recommend-banner__text">{{ `为你推荐 ${aiRecommendKeyword} 相关美食` }}</text>
		</view>

		<scroll-view scroll-x="true" class="category-scroll" enable-flex>
			<view class="category-item" 
				:class="currentCategory === item.id ? 'active' : ''" 
				v-for="item in categories" :key="item.id"
				@click="switchCategory(item.id)">
				{{ item.name }}
			</view>
		</scroll-view>

		<!-- 美食列表 -->
		<view class="food-list">
			<view class="food-item" v-for="item in foodList" :key="item.id" @click="goDetail(item.id)">
				<view class="food-item__image">
					<!-- 分类标签 -->
					<view class="food-item__category">
						{{ item.category || '美食' }}
					</view>
					<!-- 评分标签 -->
					<view class="food-item__rating-tag">
						<view class="tn-icon-star tn-color-yellow tn-text-xs"></view>
						{{ item.rating }}
					</view>
					<!-- 图片加载状态 -->
					<view class="image-loader" v-if="!item.imageLoaded">
						<view class="loading-spinner"></view>
					</view>
					<image 
						:src="item.displayImage || defaultImage" 
						mode="aspectFill"
						@load="handleImageLoad(item)"
						@error="handleImageError(item)"
						:class="{ 'image-loaded': item.imageLoaded }"
					></image>
				</view>
				<view class="food-item__info">
					<view class="food-item__name tn-font-bold tn-text-lg">{{ item.name }}</view>
					<view class="food-item__description tn-color-grey tn-text-sm tn-margin-top-xs">
						{{ item.description }}
					</view>
					<view class="food-item__bottom tn-flex tn-flex-row-between tn-margin-top">
						<view class="food-item__location tn-flex tn-flex-row-center">
							<view class="tn-icon-location tn-color-orange tn-text-sm"></view>
							<text class="tn-text-sm tn-color-grey tn-padding-left-xs">{{ item.location }}</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 暂无数据 -->
			<tn-empty v-if="foodList.length === 0" text="暂无美食数据" mode="food"></tn-empty>
			
			<!-- 加载状态指示器 -->
			<view class="loading-more" v-if="foodList.length > 0">
				<view v-if="loading" class="loading-more__loading">
					<view class="loading-spinner small"></view>
					<text class="tn-text-sm tn-color-grey tn-margin-left-xs">加载中...</text>
				</view>
				<view v-else-if="!hasMore" class="loading-more__end">
					<text class="tn-text-sm tn-color-grey">已经到底了~</text>
				</view>
			</view>
		</view>

		<view class="tn-tabbar-height"></view>
	</view>
</template>

<script>
	export default {
		name: 'FoodList',
		data() {
			return {
				currentCategory: 1,
				categories: [
					{ id: 1, name: '全部' },
					{ id: 2, name: '地方特色' },
					{ id: 3, name: '小吃美食' },
					{ id: 4, name: '海鲜料理' },
					{ id: 5, name: '甜品饮品' },
					{ id: 6, name: '素食料理' },
					{ id: 7, name: '异国风味' }
				],
				// 默认图片，用于加载失败时显示
				defaultImage: 'https://via.placeholder.com/300x200?text=美食图片',
				foodList: [],
				// 搜索相关数据
				aiRecommendKeyword: '',
				searchKeyword: '',
				// 加载状态
				loading: false,
				hasMore: true
			}
		},
		onLoad(options) {
			if (options && options.keyword) {
				this.searchKeyword = decodeURIComponent(options.keyword);
				this.aiRecommendKeyword = this.searchKeyword;
			}
			this.getFoodList();
		},
		methods: {
			// 获取美食列表
			getFoodList() {
				this.loading = true;
				// 根据currentCategory获取分类名称
				const currentCategoryName = this.categories.find(cat => cat.id === this.currentCategory)?.name || '全部';
				
				uni.$http.get('/food/getFoodByCategory', {
				category: currentCategoryName,
				keyword: this.searchKeyword
			}).then(res => {
				if (res.data.code === 1) {
					// 处理返回的美食数据
					this.foodList = res.data.data.map(item => ({
						...item,
						imageLoaded: false,
						displayImage: item.image || this.defaultImage
					}));
					this.hasMore = this.foodList.length > 0;
				} else {
					uni.showToast({
						title: '获取美食数据失败',
						icon: 'error'
					});
					this.foodList = [];
					this.hasMore = false;
				}
				}).catch(err => {
					console.error('获取美食数据失败:', err);
					uni.showToast({
						title: '网络错误',
						icon: 'error'
					});
					this.foodList = [];
					this.hasMore = false;
				}).finally(() => {
					this.loading = false;
				});
			},
			// 切换分类
			switchCategory(categoryId) {
				this.currentCategory = categoryId;
				console.log('切换到分类', categoryId);
				// 切换分类后重新获取数据
				this.getFoodList();
			},
			// 搜索输入处理
			handleSearchInput() {
				// 搜索输入处理
			},
			// 执行搜索
			handleSearch() {
				console.log('执行搜索，关键词:', this.searchKeyword);
				this.aiRecommendKeyword = this.searchKeyword.trim();
				this.getFoodList();
			},
			clearSearch() {
				this.searchKeyword = '';
				this.aiRecommendKeyword = '';
				this.getFoodList();
			},
			// 跳转到美食详情页
			goDetail(foodId) {
				uni.navigateTo({
					url: `/foodPages/food-detail?id=${foodId}`
				});
			},
			// 自定义返回按钮处理
			handleCustomBack() {
				console.log('点击自定义返回按钮');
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
			},
			// 图片加载完成
			handleImageLoad(item) {
				item.imageLoaded = true;
			},
			// 图片加载失败
			handleImageError(item) {
				item.imageLoaded = true;
				item.displayImage = this.defaultImage;
			}
		}
	}
</script>

<style lang="scss" scoped>
	.food-list-page {
		background-color: #fafafa;
		min-height: 100vh;
		background-image: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
		background-attachment: fixed;
	}

	.custom-nav {
		width: 100%;
		padding: 0 20rpx;
		pointer-events: none;
	}

	.ai-recommend-banner {
		display: flex;
		align-items: center;
		gap: 12rpx;
		padding: 18rpx 22rpx;
		border-radius: 20rpx;
		background: linear-gradient(135deg, rgba(16,185,129,0.1), rgba(59,130,246,0.08));
		border: 1rpx solid rgba(16,185,129,0.12);

		&__label {
			padding: 6rpx 14rpx;
			border-radius: 999rpx;
			background: #10b981;
			color: #fff;
			font-size: 22rpx;
			font-weight: 600;
		}

		&__text {
			flex: 1;
			font-size: 24rpx;
			color: #1f2937;
			line-height: 1.5;
		}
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

	.search-bar {
		padding-top: 100rpx;
		padding-bottom: 20rpx;
	}

	.search-bar__box {
			padding: 22rpx 30rpx;
			border-radius: 40rpx;
			background-color: rgba(255, 255, 255, 0.9) !important;
			box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
			transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
			display: flex;
			align-items: center;
		}

		.search-bar__box:hover {
			box-shadow: 0 6rpx 20rpx rgba(0, 0, 0, 0.12);
			transform: translateY(-2rpx);
		}

		.search-input {
			flex: 1;
			padding: 0 20rpx;
			font-size: 28rpx;
			color: #333;
			background: transparent;
			border: none;
			outline: none;
			height: 50rpx;
		}

		.search-placeholder {
			color: #999;
			font-size: 28rpx;
		}

		.search-bar__btn {
			padding: 10rpx 20rpx;
			background: linear-gradient(135deg, #ff6b6b, #ffa500);
			color: #fff;
			font-size: 26rpx;
			border-radius: 20rpx;
			font-weight: bold;
			transition: all 0.3s ease;
			box-shadow: 0 2rpx 8rpx rgba(255, 107, 107, 0.3);
		}

		.search-bar__btn:hover {
			transform: scale(1.05);
			box-shadow: 0 4rpx 12rpx rgba(255, 107, 107, 0.4);
		}

		.search-clear {
			padding: 10rpx;
			margin-left: 10rpx;
			border-radius: 50%;
			background-color: rgba(0, 0, 0, 0.05);
			transition: all 0.3s ease;
		}

		.search-clear:hover {
			background-color: rgba(0, 0, 0, 0.1);
			transform: scale(1.1);
		}

		.search-clear .tn-icon-close {
			font-size: 24rpx;
		}

	.category-scroll {
		white-space: nowrap;
		padding: 24rpx 20rpx;
		background-color: #fff;
		border-bottom: 1rpx solid #f0f0f0;
		position: sticky;
		top: 0;
		z-index: 100;
	}

	.category-item {
		display: inline-block;
		padding: 18rpx 40rpx;
		margin-right: 24rpx;
		background-color: #f7f7f7;
		border-radius: 48rpx;
		font-size: 28rpx;
		color: #666;
		transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
		position: relative;
		overflow: hidden;
		cursor: pointer;
		user-select: none;
	}

	.category-item::before {
		content: '';
		position: absolute;
		top: 0;
		left: -100%;
		width: 100%;
		height: 100%;
		background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
		transition: left 0.6s;
	}

	.category-item:hover {
		background-color: #f0f0f0;
		transform: translateY(-4rpx);
		box-shadow: 0 6rpx 16rpx rgba(0, 0, 0, 0.12);
	}

	.category-item:active {
		transform: translateY(-2rpx);
	}

	.category-item.active {
		background: linear-gradient(135deg, #ff6b6b, #ffa500);
		color: #fff;
		font-weight: bold;
		box-shadow: 0 6rpx 20rpx rgba(255, 107, 107, 0.4);
		transform: translateY(-2rpx) scale(1.05);
		animation: pulse 0.3s ease-in-out;
	}

	@keyframes pulse {
		0% {
			transform: translateY(-2rpx) scale(1);
		}
		50% {
			transform: translateY(-2rpx) scale(1.08);
		}
		100% {
			transform: translateY(-2rpx) scale(1.05);
		}
	}

	.category-item.active::before {
		left: 100%;
		transition: left 0.4s;
	}

	/* 添加最后一个标签的特殊样式，确保间距一致 */
	.category-item:last-child {
		margin-right: 0;
	}

	.food-list {
		padding: 20rpx;
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 24rpx;
	}

	.food-item {
		background-color: #fff;
		border-radius: 28rpx;
		overflow: hidden;
		box-shadow: 0 6rpx 20rpx rgba(0, 0, 0, 0.1);
		transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
		position: relative;
		cursor: pointer;
		transform: translateY(0);
		display: flex;
		flex-direction: column;
		height: 100%;
	}

	.food-item:hover {
		transform: translateY(-12rpx);
		box-shadow: 0 16rpx 40rpx rgba(0, 0, 0, 0.18);
	}

	.food-item:active {
		transform: translateY(-6rpx);
	}

	.food-item__image {
		width: 100%;
		height: 340rpx;
		overflow: hidden;
		border-radius: 28rpx 28rpx 0 0;
		position: relative;
		background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
	}

	.food-item__image::after {
		content: '';
		position: absolute;
		bottom: 0;
		left: 0;
		right: 0;
		height: 120rpx;
		background: linear-gradient(transparent, rgba(0, 0, 0, 0.2));
		pointer-events: none;
		z-index: 5;
	}

	/* 评分标签 */
	.food-item__rating-tag {
		position: absolute;
		top: 16rpx;
		right: 16rpx;
		background: rgba(255, 255, 255, 0.95);
		color: #ff6b6b;
		padding: 8rpx 16rpx;
		border-radius: 20rpx;
		font-size: 24rpx;
		font-weight: bold;
		z-index: 10;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.15);
		transition: all 0.3s ease;
		display: flex;
		align-items: center;
		gap: 6rpx;
	}

	.food-item:hover .food-item__rating-tag {
		transform: scale(1.05);
		background: rgba(255, 255, 255, 1);
	}

	/* 图片加载状态 */
	.image-loader {
		position: absolute;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
		display: flex;
		justify-content: center;
		align-items: center;
		z-index: 10;
		transition: opacity 0.3s ease;
	}

	.loading-spinner {
		width: 64rpx;
		height: 64rpx;
		border: 8rpx solid rgba(255, 255, 255, 0.3);
		border-top: 8rpx solid #ff6b6b;
		border-radius: 50%;
		animation: spin 1s linear infinite;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
	}

	@keyframes spin {
		0% { transform: rotate(0deg); }
		100% { transform: rotate(360deg); }
	}

	.food-item__image image {
		width: 100%;
		height: 100%;
		transition: transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
		opacity: 0;
		transition: opacity 0.4s ease-in-out, transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
		position: relative;
		z-index: 5;
		object-fit: cover;
	}

	.image-loaded {
		opacity: 1 !important;
	}

	.food-item:hover .food-item__image image {
		transform: scale(1.08);
	}

	.food-item__info {
		padding: 28rpx;
		background-color: #fff;
		flex: 1;
		display: flex;
		flex-direction: column;
	}

	.food-item__name {
		color: #222;
		font-size: 32rpx;
		line-height: 48rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		transition: color 0.3s ease;
	}

	.food-item:hover .food-item__name {
		color: #ff6b6b;
	}

	.food-item__description {
		line-height: 44rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		margin-top: 8rpx;
		flex: 1;
	}

	.food-item__bottom {
		margin-top: 20rpx;
		padding-top: 20rpx;
		border-top: 1rpx solid #f5f5f5;
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.food-item__location {
		display: flex;
		align-items: center;
		gap: 8rpx;
		flex: 1;
	}

	.food-item__location .tn-icon-location {
		font-size: 26rpx;
	}

	.food-item__location text {
		font-size: 26rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		flex: 1;
	}

	.food-item__rating {
		display: flex;
		align-items: center;
		gap: 6rpx;
	}

	.food-item__rating .tn-icon-star {
		font-size: 26rpx;
	}

	.food-item__rating text {
		font-size: 26rpx;
		font-weight: bold;
	}

	/* 添加页面加载动画 */
	.food-item {
		animation: fadeInUp 0.6s ease-out forwards;
		opacity: 0;
	}

	@keyframes fadeInUp {
		from {
			opacity: 0;
			transform: translateY(30rpx);
			box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
		}
		to {
			opacity: 1;
			transform: translateY(0);
		}
	}

	/* 为不同的食物项添加延迟动画 */
	.food-item:nth-child(1) { animation-delay: 0.1s; }
	.food-item:nth-child(2) { animation-delay: 0.15s; }
	.food-item:nth-child(3) { animation-delay: 0.2s; }
	.food-item:nth-child(4) { animation-delay: 0.25s; }
	.food-item:nth-child(5) { animation-delay: 0.3s; }
	.food-item:nth-child(6) { animation-delay: 0.35s; }
	.food-item:nth-child(7) { animation-delay: 0.4s; }
	.food-item:nth-child(8) { animation-delay: 0.45s; }

	/* 优化评分和位置图标样式 */
	.tn-icon-location,
	.tn-icon-star {
		transition: all 0.3s ease;
	}

	.food-item:hover .tn-icon-location {
		transform: scale(1.2);
		color: #ff8c00;
	}

	.food-item:hover .tn-icon-star {
		transform: scale(1.2) rotate(10deg);
		color: #ffd700;
	}

	/* 骨架屏效果优化 */
	.image-loader {
		display: flex;
		justify-content: center;
		align-items: center;
	}

	/* 添加分类标签 */
	.food-item__category {
		position: absolute;
		top: 16rpx;
		left: 16rpx;
		background: rgba(255, 107, 107, 0.95);
		color: #fff;
		padding: 6rpx 14rpx;
		border-radius: 16rpx;
		font-size: 22rpx;
		font-weight: bold;
		z-index: 10;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.15);
		transition: all 0.3s ease;
	}

	.food-item:hover .food-item__category {
		transform: scale(1.05);
		background: rgba(255, 107, 107, 1);
	}

	/* 加载状态指示器样式 */
	.loading-more {
		padding: 40rpx 0;
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.loading-more__loading {
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.loading-more__end {
		text-align: center;
	}

	.loading-spinner.small {
		width: 40rpx;
		height: 40rpx;
		border: 4rpx solid #f3f3f3;
		border-top: 4rpx solid #ff6b6b;
		animation: spin 1s linear infinite;
	}

	.loading-spinner.small::after {
		content: none;
	}
</style>

