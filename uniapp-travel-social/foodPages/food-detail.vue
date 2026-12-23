<template>
		<view class="food-detail-page tn-safe-area-inset-bottom">
<tn-nav-bar fixed alpha :isBack="true" :bottomShadow="false">
				<view class="custom-nav tn-flex tn-flex-col-center tn-flex-row-left">
					<view class="custom-nav__title">
                        <text class="tn-text-xl tn-color-white tn-font-bold">美食详情</text>
					</view>
				</view>
			</tn-nav-bar>
<view class="loading-state" v-if="loading">
                <text class="loading-text">加载中...</text>
			</view>
<view class="food-image-container" v-if="foodDetail.images && foodDetail.images.length > 0">
				<swiper class="food-image-swiper" 
					autoplay 
					:indicator-dots="foodDetail.images.length > 1"
					indicator-color="rgba(255,255,255,0.5)" 
					indicator-active-color="#fff"
					@change="swiperChange"
					speed="800"
					circular
				>
					<swiper-item v-for="(image, index) in foodDetail.images" :key="index">
						<view class="swiper-item-container">
							<image :src="image" 
								mode="aspectFill"
								class="food-image"
								:class="{ 'animate-fade-in': currentSwiperIndex === index }"
							></image>
<view class="image-counter">
								{{ currentSwiperIndex + 1 }} / {{ foodDetail.images.length }}
							</view>
						</view>
					</swiper-item>
				</swiper>
			</view>
<view class="food-info" v-if="foodDetail.name">
				<view class="food-info__header">
					<view class="food-info__name tn-font-bold tn-text-xxl tn-color-black">
						{{ foodDetail.name }}
					</view>
					<view class="food-info__rating tn-flex tn-flex-row-center tn-margin-top-xs">
						<view class="tn-icon-star tn-color-yellow tn-text-sm"></view>
						<text class="tn-text-sm tn-color-orange tn-padding-left-xs">{{ foodDetail.rating }}</text>
					</view>
					<view class="food-info__price tn-margin-top">
						<text class="tn-text-xl tn-color-red tn-font-bold">? {{ foodDetail.avgPrice }}</text>
						<text class="tn-text-sm tn-color-grey tn-padding-left-xs">/?</text>
					</view>
				</view>
<view class="food-info__tags tn-flex tn-flex-wrap tn-margin-top" v-if="foodDetail.tags && foodDetail.tags.length > 0">
					<view class="tag-item tn-flex tn-flex-col-center tn-flex-row-center" 
						v-for="tag in foodDetail.tags" :key="tag">
						{{ tag }}
					</view>
				</view>
<view class="food-info__location tn-flex tn-flex-row-center tn-margin-top">
					<view class="tn-icon-location tn-color-orange tn-text-sm"></view>
					<text class="tn-text-sm tn-color-grey tn-padding-left-xs">{{ foodDetail.location }}</text>
				</view>
			</view>
<view class="food-intro tn-margin-top" 
				:class="{ 'animate-section': animateSections.intro }"
				v-if="(animateSections.intro || scrollTop > 800) && foodDetail.description">
				<view class="section-title">
                    <text class="tn-text-lg tn-color-black tn-font-bold">商家介绍</text>
				</view>
				<view class="intro-content tn-padding">
					<text class="tn-text tn-color-black">{{ foodDetail.description }}</text>
				</view>
			</view>
<view class="recommended-dishes tn-margin-top" 
				:class="{ 'animate-section': animateSections.dishes }"
				v-if="(animateSections.dishes || scrollTop > 1200) && foodDetail.recommendedDishes && foodDetail.recommendedDishes.length > 0">
				<view class="section-title">
                    <text class="tn-text-lg tn-color-black tn-font-bold">推荐菜品</text>
				</view>
				<view class="dishes-list tn-padding">
					<view class="dish-item tn-flex tn-flex-col-center tn-flex-row-left tn-margin-bottom" 
						v-for="(dish, index) in foodDetail.recommendedDishes" 
						:key="dish.id"
						:class="{ 'animate-dish': animateSections.dishes }"
						:style="{ animationDelay: `${index * 0.1}s` }">
						<view class="dish-item__image">
							<image :src="dish.image" mode="aspectFill"></image>
						</view>
						<view class="dish-item__info tn-padding-left">
							<view class="dish-item__name tn-text tn-color-black">{{ dish.name }}</view>
							<view class="dish-item__price tn-text-sm tn-color-orange tn-margin-top-xs">? {{ dish.price }}</view>
						</view>
					</view>
				</view>
			</view>
<view class="user-reviews tn-margin-top" 
				:class="{ 'animate-section': animateSections.reviews }"
				v-if="(animateSections.reviews || scrollTop > 1800) && foodDetail.reviews && foodDetail.reviews.length > 0">
				<view class="section-title">
                    <text class="tn-text-lg tn-color-black tn-font-bold">用户评价</text>
					<view class="view-all" @click="viewAllReviews">
                        <text class="tn-text-sm tn-color-blue">查看全部 ></text>
					</view>
				</view>
				<view class="reviews-list tn-padding">
					<view class="review-item tn-margin-bottom" 
						v-for="(review, index) in foodDetail.reviews" 
						:key="review.id"
						:class="{ 'animate-review': animateSections.reviews }"
						:style="{ animationDelay: `${index * 0.15}s` }">
						<view class="review-item__header tn-flex tn-flex-row-between">
							<view class="review-item__user tn-flex tn-flex-row-center">
								<tn-avatar size="sm" :src="review.userAvatar"></tn-avatar>
								<text class="tn-text tn-color-black tn-padding-left">
									{{ review.userName }}
								</text>
							</view>
							<view class="review-item__rating tn-flex tn-flex-row-center">
								<view class="tn-icon-star tn-color-yellow tn-text-xs"></view>
								<text class="tn-text-xs tn-color-orange tn-padding-left-xs">{{ review.rating }}</text>
							</view>
						</view>
						<view class="review-item__content tn-margin-top">
							<text class="tn-text tn-color-black">{{ review.content }}</text>
						</view>
						<view class="review-item__images tn-flex tn-flex-wrap tn-margin-top">
							<view class="review-image" v-for="(image, index) in review.images" :key="index">
								<image :src="image" mode="aspectFill" @click="previewImage(image)"></image>
							</view>
						</view>
						<view class="review-item__time tn-margin-top-xs">
							<text class="tn-text-xs tn-color-grey">{{ review.createTime }}</text>
						</view>
					</view>
				</view>
			</view>
<view class="error-state" v-if="!loading && (!foodDetail.name || foodDetail.name === '暂无数据')">
                <text class="error-text">暂无美食信息</text>
                <button class="retry-btn" @click="loadFoodDetail">重试</button>
			</view>
<view class="bottom-bar tn-flex tn-flex-row-between tn-padding" v-if="foodDetail.name && foodDetail.name !== '暂无数据'">
				<view class="bottom-bar__price">
					<view class="price-label">
                        <text class="tn-text-sm tn-color-grey">人均</text>
					</view>
					<view class="price-value">
						<text class="tn-text-xl tn-color-red tn-font-bold">? {{ foodDetail.avgPrice }}</text>
					</view>
				</view>
				<view class="bottom-bar__buttons tn-flex tn-flex-row-center">
					<button class="reserve-btn tn-padding-lr-lg tn-margin-left" size="mini" type="primary" @click="makeReservation">
                        立即预订
					</button>
				</view>
			</view>

			<view class="tn-tabbar-height"></view>
		</view>
	</template>

<script>
	export default {
		name: 'FoodDetail',
		data() {
			return {
				foodId: '',
				foodName: '',
				// ??
				currentSwiperIndex: 0,
				// ??
				scrollTop: 0,
				// ??
				animateSections: {
					intro: false,
					dishes: false,
					reviews: false
				},
				// ??
				loading: false,
				// ??
				foodDetail: {
                    name: '暂无数据',
				rating: 0,
				reviewCount: 0,
				images: [],
				tags: [],
				location: '',
				businessHours: '',
				avgPrice: 0,
				description: '',
				recommendedDishes: [],
				reviews: [],
				latitude: 0, // Text(??)
				longitude: 0  // Text(??)
			}
			}
		},
		onLoad(options) {
			// ??
			if (options && options.id) {
				// ??,??LongText
				this.foodId = parseInt(options.id);
				if (options.name) {
					this.foodName = decodeURIComponent(options.name);
					// ??
					uni.setNavigationBarTitle({
                        title: this.foodName || '美食详情'
					});
				}
				// ??
				this.loadFoodDetail();
			} else {
                uni.showToast({ title: '参数错误', icon: 'none' });
				setTimeout(() => {
					uni.navigateBack();
				}, 1500);
			}
		},
		onPageScroll(e) {
			// ??
			this.scrollTop = e.scrollTop;
			
			// ??
			if (this.scrollTop > 800 && !this.animateSections.intro) {
				this.animateSections.intro = true;
			}
			if (this.scrollTop > 1200 && !this.animateSections.dishes) {
				this.animateSections.dishes = true;
			}
			if (this.scrollTop > 1800 && !this.animateSections.reviews) {
				this.animateSections.reviews = true;
			}
		},
		methods: {
			// ??
			loadFoodDetail() {
				console.log('??,foodId:', this.foodId);
				
				// TextfoodId??
				if (!this.foodId || isNaN(this.foodId) || this.foodId <= 0) {
					console.error('??foodId:', this.foodId);
                    uni.$showMsg('参数错误，请重试');
					this.loading = false;
					return;
				}
				
				this.loading = true;
				
				// ??URL
				const url = `/food/detail/${this.foodId}`;
				console.log('TextURL:', url);
				
				uni.$http.get(url).then((res) => {
					console.log('??:', res);
					console.log('??:', res.statusCode);
					console.log('??:', res.data);
					
					if (res.statusCode === 200) {
						if (res.data && res.data.code === 1) {
							const data = res.data.data;
							console.log('??:', data);
							
							// ??
							if (!data || !data.id) {
								console.error('??:', data);
                                uni.$showMsg('暂无美食信息');
								this.loading = false;
								return;
							}
							
							// ??
							this.foodDetail = {
								id: data.id || '',
                                name: data.name || '暂无数据',
								rating: data.rating || 0,
								reviewCount: data.reviewCount || 0,
								images: data.images || [],
								tags: data.tags || [],
                                location: data.location || '暂无地址',
                                businessHours: data.businessHours || '暂无营业时间',
								avgPrice: data.avgPrice || 0,
								description: data.description || '',
								recommendedDishes: data.recommendedDishes || [],
								reviews: data.reviews || [],
								category: data.category || '',
								latitude: data.latitude || 30.242768, // Text(??,??)
								longitude: data.longitude || 120.139221  // Text(??,??)
							};
							console.log('??:', this.foodDetail);
							
							// ??,??
							if (!this.foodDetail.images || this.foodDetail.images.length === 0) {
								this.foodDetail.images = ['/static/images/food-default.png'];
							}
							console.log('??:', this.foodDetail.images);
						} else {
							console.error('??,??:', res.data?.msg);
                            uni.$showMsg(res.data?.msg || '加载失败');
						}
					} else {
						console.error('HTTP??,??:', res.statusCode);
                        uni.$showMsg('网络异常，请稍后重试');
					}
					
					this.loading = false;
				}).catch((err) => {
					console.error('??:', err);
                    uni.$showMsg('网络异常，请稍后重试');
					this.loading = false;
				});
			},
			// ??
			shareFood() {
				uni.showShareMenu({
					withShareTicket: true
				});
			},
			// ??
			callPhone() {
				uni.makePhoneCall({
					phoneNumber: '0571-87654321'
				});
			},
			// ??
			makeReservation() {
				// ??
				const token = uni.getStorageSync('token');
				const currentUser = uni.getStorageSync('currentUser') || uni.$currentUser;
				
				if (!token || !currentUser) {
					// ??,??
					uni.showModal({
                        title: '提示',
                        content: '请先登录，是否前往登录？',
                        confirmText: '去登录',
                        cancelText: '取消',
						success: (res) => {
							if (res.confirm) {
								// ??,??
								uni.navigateTo({
									url: '/homePages/login/login?index=1'
								});
							}
						}
					});
					return;
				}
				
				// ??,??
				uni.showLoading({
                    title: '提交中...',
					mask: true
				});
				
				// ??
				const orderData = {
					userId: currentUser.userId || 1, // ??ID
					foodId: this.foodId // ??ID
				};
				
				// ????
				uni.$http.post('/foodOrder/createOrder', orderData).then((res) => {
					uni.hideLoading();
					
					if (res.data && res.data.code === 1) {
						// ??,??
						uni.showToast({
                            title: '预订成功',
							icon: 'success'
						});
						
						// ??
						setTimeout(() => {
							uni.navigateTo({
								url: '/foodPages/food-order'
							});
						}, 1500);
					} else {
						console.error('??:', res.data ? res.data.msg : '??');
                        uni.$showMsg(res.data ? res.data.msg : '预订失败');
					}
				}).catch((err) => {
					uni.hideLoading();
					console.error('??:', err);
                    uni.$showMsg('预订失败');
				});
			},
			// ??
			openLocation() {
				uni.openLocation({
					latitude: this.foodDetail.latitude,
					longitude: this.foodDetail.longitude,
					name: this.foodDetail.name,
					address: this.foodDetail.location
				});
			},
			// ??
			previewImage(image) {
				uni.previewImage({
					urls: this.foodDetail.images
				});
			},
			// ??
			viewAllReviews() {
				uni.navigateTo({
					url: '/foodPages/food-reviews?foodId=' + this.foodId
				});
			},
			// ??
			swiperChange(e) {
				this.currentSwiperIndex = e.detail.current;
			}
		},
	}
</script>

<style lang="scss" scoped>
	.food-detail-page {
		background-color: #f8f8f8;
		min-height: 100vh;
	}

	.food-image-container {
		position: relative;
		overflow: hidden;
	}

	.food-image-swiper {
		height: 640rpx;
		width: 100%;
		overflow: hidden;
	}

	.food-image-swiper swiper-item {
		height: 100%;
		overflow: hidden;
	}

	.swiper-item-container {
		position: relative;
		height: 100%;
		width: 100%;
	}

	.food-image-swiper image {
		height: 100%;
		width: 100%;
		transition: transform 0.8s cubic-bezier(0.4, 0, 0.2, 1);
		object-fit: cover;
	}

	.food-image-swiper swiper-item:active image {
		transform: scale(1.05);
	}

	.image-counter {
		position: absolute;
		bottom: 24rpx;
		right: 24rpx;
		background: rgba(0, 0, 0, 0.6);
		color: #fff;
		padding: 12rpx 20rpx;
		border-radius: 24rpx;
		font-size: 24rpx;
		font-weight: 500;
		z-index: 10;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.3);
		transition: all 0.3s ease;
	}

	.image-counter:hover {
		background: rgba(0, 0, 0, 0.8);
		transform: scale(1.1);
	}

	/*  */
	.animate-section {
		animation: fadeInUp 0.8s ease-out forwards;
	}

	@keyframes fadeInUp {
		from {
			opacity: 0;
			transform: translateY(40rpx);
		}
		to {
			opacity: 1;
			transform: translateY(0);
		}
	}

	/*  */
	.animate-dish {
		animation: slideInLeft 0.6s ease-out forwards;
		opacity: 0;
	}

	@keyframes slideInLeft {
		from {
			opacity: 0;
			transform: translateX(-30rpx);
		}
		to {
			opacity: 1;
			transform: translateX(0);
		}
	}

	/*  */
	.animate-review {
		animation: fadeInUp 0.8s ease-out forwards;
		opacity: 0;
		transform-origin: left bottom;
	}

	/*  */
	.animate-fade-in {
		animation: fadeIn 0.8s ease-in-out forwards;
	}

	@keyframes fadeIn {
		from {
			opacity: 0;
			transform: scale(1.1);
		}
		to {
			opacity: 1;
			transform: scale(1);
		}
	}

	/*  */
	.nav-bar-scroll {
		background: rgba(255, 255, 255, 0.95) !important;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.1) !important;
	}

	.nav-bar-scroll .custom-nav__title text {
		color: #222 !important;
	}

	/*  */
	.nav-btn {
		background-color: #f0f0f0;
		color: #666;
		font-size: 26rpx;
		padding: 10rpx 28rpx;
		height: auto;
		line-height: 1.5;
		border-radius: 24rpx;
		transition: all 0.3s ease;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
		border: none;
	}

	.nav-btn:hover {
		background-color: #ff6b6b;
		color: #fff;
		transform: translateY(-4rpx);
		box-shadow: 0 6rpx 16rpx rgba(255, 107, 107, 0.3);
	}

	.food-info {
		background-color: #fff;
		padding: 30rpx;
		margin-top: -30rpx;
		border-radius: 30rpx 30rpx 0 0;
		position: relative;
		z-index: 10;
	}

	.food-info__header {
		padding-bottom: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.tag-item {
		padding: 12rpx 28rpx;
		background: linear-gradient(135deg, #f0f0f0 0%, #e0e0e0 100%);
		border-radius: 24rpx;
		margin-right: 24rpx;
		margin-bottom: 20rpx;
		font-size: 26rpx;
		color: #666;
		font-weight: 500;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
		transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
		cursor: pointer;
		user-select: none;
		position: relative;
		overflow: hidden;
	}

	.tag-item::before {
		content: '';
		position: absolute;
		top: 0;
		left: -100%;
		width: 100%;
		height: 100%;
		background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
		transition: left 0.5s;
	}

	.tag-item:hover {
		transform: translateY(-4rpx);
		box-shadow: 0 6rpx 16rpx rgba(0, 0, 0, 0.15);
		background: linear-gradient(135deg, #ff6b6b 0%, #ffa500 100%);
		color: #fff;
	}

	.tag-item:hover::before {
		left: 100%;
	}

	.tag-item:active {
		transform: translateY(-2rpx);
	}

	.nav-btn {
		background-color: #f0f0f0;
		color: #666;
		font-size: 26rpx;
		padding: 6rpx 20rpx;
		height: auto;
		line-height: 1.5;
	}

	.food-intro,
	.recommended-dishes,
	.user-reviews {
		background-color: #fff;
		margin-top: 20rpx;
	}

	.section-title {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.intro-content text {
		line-height: 50rpx;
		font-size: 28rpx;
	}

	.dish-item {
		height: 140rpx;
		padding: 16rpx 0;
		transition: all 0.3s ease;
		border-radius: 16rpx;
		margin-bottom: 8rpx;
	}

	.dish-item:hover {
		background-color: #fafafa;
		transform: translateX(10rpx);
	}

	.dish-item__image {
		height: 140rpx;
		width: 140rpx;
		border-radius: 20rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
		transition: all 0.3s ease;
	}

	.dish-item:hover .dish-item__image {
		transform: scale(1.05);
		box-shadow: 0 6rpx 16rpx rgba(0, 0, 0, 0.15);
	}

	.dish-item__image image {
		height: 100%;
		width: 100%;
		transition: transform 0.3s ease;
		object-fit: cover;
	}

	.dish-item:hover .dish-item__image image {
		transform: scale(1.1);
	}

	.dish-item__info {
		flex: 1;
		justify-content: space-between;
		flex-direction: column;
		display: flex;
		padding-left: 24rpx;
	}

	.dish-item__name {
		font-size: 30rpx;
		font-weight: 500;
		color: #222;
		transition: color 0.3s ease;
	}

	.dish-item:hover .dish-item__name {
		color: #ff6b6b;
	}

	.dish-item__price {
		font-size: 32rpx;
		font-weight: bold;
		color: #ff6b6b;
		margin-top: 12rpx !important;
	}

	.review-item {
		padding: 30rpx 0;
		border-bottom: 1rpx solid #f0f0f0;
		transition: all 0.3s ease;
		border-radius: 20rpx;
		margin-bottom: 10rpx;
	}

	.review-item:hover {
		background-color: #fafafa;
		transform: translateY(-4rpx);
	}

	.review-item__header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}

	.review-item__user {
		display: flex;
		align-items: center;
		transition: all 0.3s ease;
	}

	.review-item:hover .review-item__user {
		transform: translateX(10rpx);
	}

	.review-item__user tn-avatar {
		border: 3rpx solid #fff;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.15);
		transition: all 0.3s ease;
	}

	.review-item:hover .review-item__user tn-avatar {
		transform: scale(1.1);
	}

	.review-item__user text {
		font-size: 28rpx;
		font-weight: 500;
		color: #222;
		padding-left: 16rpx;
		transition: color 0.3s ease;
	}

	.review-item:hover .review-item__user text {
		color: #ff6b6b;
	}

	.review-item__rating {
		display: flex;
		align-items: center;
		transition: all 0.3s ease;
	}

	.review-item:hover .review-item__rating {
		transform: scale(1.1);
	}

	.review-item__rating .tn-icon-star {
		font-size: 24rpx;
		transition: all 0.3s ease;
	}

	.review-item:hover .review-item__rating .tn-icon-star {
		color: #ffd700;
		transform: scale(1.2) rotate(10deg);
	}

	.review-item__rating text {
		font-size: 24rpx;
		font-weight: bold;
		padding-left: 8rpx;
	}

	.review-item__content {
		margin-top: 16rpx;
		transition: all 0.3s ease;
	}

	.review-item:hover .review-item__content {
		transform: translateX(10rpx);
	}

	.review-item__content text {
		line-height: 52rpx;
		font-size: 28rpx;
		color: #333;
		display: block;
	}

	.review-item__images {
		display: flex;
		flex-wrap: wrap;
		margin-top: 20rpx;
		gap: 20rpx;
	}

	.review-image {
		height: 160rpx;
		width: 160rpx;
		border-radius: 20rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.15);
		transition: all 0.3s ease;
		cursor: pointer;
		position: relative;
		overflow: hidden;
	}

	.review-image:hover {
		transform: scale(1.08);
		box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.2);
		z-index: 10;
	}

	.review-image image {
		height: 100%;
		width: 100%;
		transition: transform 0.3s ease;
		object-fit: cover;
	}

	.review-image:hover image {
		transform: scale(1.15);
	}

	.review-item__time {
		margin-top: 20rpx;
		font-size: 24rpx;
		color: #999;
		text-align: right;
		transition: color 0.3s ease;
	}

	.review-item:hover .review-item__time {
		color: #666;
	}

	.bottom-bar {
				background: rgba(255, 255, 255, 0.98);
				position: fixed;
				bottom: 0;
				left: 0;
				right: 0;
				padding: 20rpx 30rpx;
				border-top: 1rpx solid rgba(240, 240, 240, 0.8);
				box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
				backdrop-filter: blur(10rpx);
				z-index: 1000;
			}
			
			.bottom-bar__price {
				display: flex;
				flex-direction: column;
				justify-content: center;
				margin-right: 20rpx;
			}
			
			.price-label {
				font-size: 24rpx;
				color: #999;
				margin-bottom: 4rpx;
			}
			
			.price-value {
				font-size: 36rpx;
				font-weight: bold;
				color: #ff6b6b;
			}

	.bottom-bar__actions {
		display: flex;
		align-items: center;
		gap: 60rpx;
	}

	.action-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		cursor: pointer;
		transition: all 0.3s ease;
		padding: 10rpx;
		border-radius: 16rpx;
	}

	.action-item:hover {
		background-color: #f0f0f0;
		transform: translateY(-4rpx);
	}

	.action-item .tn-icon {
		font-size: 40rpx;
		transition: all 0.3s ease;
	}

	.action-item:hover .tn-icon {
		transform: scale(1.2);
	}

	.action-item:hover .tn-icon-star {
		color: #ffd700 !important;
		transform: scale(1.2) rotate(15deg);
	}

	.action-item:hover .tn-icon-share {
		color: #409eff !important;
		transform: scale(1.2) rotate(180deg);
	}

	.action-item text {
		font-size: 24rpx;
		font-weight: 500;
		transition: all 0.3s ease;
		margin-top: 8rpx;
	}

	.action-item:hover text {
		color: #ff6b6b !important;
	}

	.bottom-bar__buttons {
				display: flex;
				align-items: center;
				gap: 20rpx;
			}

			.call-btn {
				background: linear-gradient(135deg, #f0f0f0 0%, #e0e0e0 100%);
				color: #666;
				font-size: 28rpx;
				font-weight: 500;
				padding: 20rpx 48rpx;
				height: auto;
				line-height: 1.5;
				border-radius: 50rpx;
				transition: all 0.3s ease;
				box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
				border: none;
			}

			.call-btn:hover {
				background: linear-gradient(135deg, #ff8c00 0%, #ffa500 100%);
				color: #fff;
				transform: translateY(-4rpx);
				box-shadow: 0 6rpx 16rpx rgba(255, 140, 0, 0.3);
			}

			.call-btn:active {
				transform: translateY(-2rpx);
			}

			.reserve-btn {
				background: linear-gradient(135deg, #ff6b6b 0%, #ff8e8e 100%);
				color: #fff;
				font-size: 28rpx;
				font-weight: 500;
				padding: 20rpx 48rpx;
				height: auto;
				line-height: 1.5;
				border-radius: 50rpx;
				transition: all 0.3s ease;
				box-shadow: 0 4rpx 12rpx rgba(255, 107, 107, 0.3);
				border: none;
				position: relative;
				overflow: hidden;
			}

			.reserve-btn::before {
				content: '';
				position: absolute;
				top: 0;
				left: -100%;
				width: 100%;
				height: 100%;
				background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
				transition: left 0.6s;
			}

			.reserve-btn:hover {
				background: linear-gradient(135deg, #ff5252 0%, #ff6b6b 100%);
				transform: translateY(-4rpx);
				box-shadow: 0 8rpx 20rpx rgba(255, 107, 107, 0.4);
			}

			.reserve-btn:hover::before {
				left: 100%;
			}

			.reserve-btn:active {
				transform: translateY(-2rpx);
			}

			/*  */
			.loading-state {
				text-align: center;
				padding: 100rpx 0;
				color: #999;
				font-size: 28rpx;
				background-color: #fff;
				margin-top: 20rpx;
			}

			/*  */
			.error-state {
				display: flex;
				flex-direction: column;
				align-items: center;
				justify-content: center;
				padding: 100rpx 0;
				background-color: #fff;
				margin-top: 20rpx;
				
				.error-text {
					font-size: 30rpx;
					color: #606266;
					margin-bottom: 30rpx;
				}
				
				.retry-btn {
					background-color: #007aff;
					color: #fff;
					border: none;
					border-radius: 20rpx;
					padding: 0 40rpx;
					height: 70rpx;
					font-size: 28rpx;
				}
			}
		</style>
