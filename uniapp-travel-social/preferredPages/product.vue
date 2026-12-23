<template>
	<view class="template-product tn-safe-area-inset-bottom">
<tn-nav-bar fixed alpha customBack>
			<view slot="back" class='tn-custom-nav-bar__back' @click="goBack">
				<text class='icon tn-icon-left'></text>
				<text class='icon tn-icon-home-capsule-fill'></text>
			</view>
		</tn-nav-bar>

		<swiper class="card-swiper" :circular="true" :autoplay="true" duration="500" interval="5000"
			@change="cardSwiper">
			<swiper-item :class="cardCur==index?'cur':''">
				<view class="swiper-item image-banner">
					<image :src="image" mode="aspectFill"></image>
				</view>
			</swiper-item>
		</swiper>
		<view class="indication">
			<block v-for="(item,index) in swiperList" :key="index">
				<view class="spot" :class="cardCur==index?'active':''"></view>
			</block>
		</view>
<view class="pd-price-block">
			<view class="pd-price-main">
				<text class="pd-price-symbol">? </text>
				<text class="pd-price-num">{{ price }}</text>
				<text class="pd-price-origin">? {{ Math.floor(price * 1.3) }}</text>
				<view class="pd-discount-tag">??</view>
			</view>
			<view class="pd-sales-info">
				<text class="pd-sales-text">Text1000+</text>
				<text class="pd-score">?? 4.8</text>
			</view>
		</view>
<view class="pd-title-block">
			<view class="pd-badge-row">
				<view class="pd-badge pd-badge--hot">??</view>
				<view class="pd-badge pd-badge--free">??</view>
				<view class="pd-badge pd-badge--new">??</view>
			</view>
			<text class="pd-title">{{ goodsDesc }}</text>
			<text class="pd-sub-title">????.</text>
		</view>
		
		<!-- Spec area -->
		<view class="pd-section-card" @click="getLocation">
			<view class="pd-section-row">
				<text class="pd-section-label">??</text>
				<text class="pd-section-value pd-section-value--link">{{ address }}
					<text class="pd-arrow">></text>
				</text>
			</view>
			<view class="pd-section-row">
				<text class="pd-section-label">??</text>
				<text class="pd-section-value" v-if="stock > 0">{{ stock }}{{ unit }},??</text>
				<text class="pd-section-value pd-section-value--warn" v-else>??</text>
			</view>
			<view class="pd-section-row">
				<text class="pd-section-label">??</text>
				<text class="pd-section-value pd-section-value--link">?? <text class="pd-arrow">></text></text>
			</view>
		</view>
<view class="pd-service-card">
			<text class="pd-service-title">??</text>
			<view class="pd-service-list">
				<view class="pd-service-item">
					<text class="pd-service-icon">OK</text>
					<text class="pd-service-text">??</text>
				</view>
				<view class="pd-service-item">
					<text class="pd-service-icon">OK</text>
					<text class="pd-service-text">??</text>
				</view>
				<view class="pd-service-item">
					<text class="pd-service-icon">OK</text>
					<text class="pd-service-text">??</text>
				</view>
				<view class="pd-service-item">
					<text class="pd-service-icon">OK</text>
					<text class="pd-service-text">??</text>
				</view>
			</view>
		</view>
<view class="ai-enhanced-desc">
			<view class="ai-enhanced-desc__header">
				<text class="ai-enhanced-desc__title">AI??</text>
				<text class="ai-enhanced-desc__tag">??</text>
			</view>
			<view class="ai-enhanced-desc__points">
				<view v-for="point in aiPoints" :key="point.title" class="ai-enhanced-desc__point">
					<text class="ai-enhanced-desc__point-title">{{ point.title }}</text>
					<text class="ai-enhanced-desc__point-content">{{ point.content }}</text>
				</view>
			</view>
			<view class="ai-enhanced-desc__summary">
				<text>AI ??? {{ aiSummary }}</text>
			</view>
		</view>

		<view class="pd-detail-section">
			<view class="pd-detail-header">
				<view class="pd-detail-line"></view>
				<text class="pd-detail-title">??</text>
				<view class="pd-detail-line"></view>
			</view>
			<view class="pd-detail-body">
				<image :src="image" mode="widthFix" class="pd-detail-img"></image>
				<view class="pd-detail-item">
					<text class="pd-detail-item-title">??</text>
					<text class="pd-detail-item-val">{{ goodsDesc }}</text>
				</view>
				<view class="pd-detail-item">
					<text class="pd-detail-item-title">??</text>
					<text class="pd-detail-item-val pd-detail-item-val--price">? {{ price }}</text>
				</view>
				<view class="pd-detail-item">
					<text class="pd-detail-item-title">??</text>
					<text class="pd-detail-item-val" v-if="stock > 0">{{ stock }}{{ unit }}</text>
					<text class="pd-detail-item-val pd-detail-item-val--warn" v-else>??</text>
				</view>
				<view class="pd-detail-item">
					<text class="pd-detail-item-title">??</text>
					<text class="pd-detail-item-val">??(0.00 ?)</text>
				</view>
				<view class="pd-detail-item pd-detail-item--last">
					<text class="pd-detail-item-title">??</text>
				</view>
			</view>
		</view>
<view class="pd-review-entry" @click="goReviews">
			<view class="pd-review-left">
				<text class="pd-review-title">??</text>
				<view class="pd-star-row">
					<text v-for="i in 5" :key="i" class="pd-star">*</text>
					<text class="pd-review-score">4.8</text>
				</view>
			</view>
			<text class="pd-review-count">97?? ></text>
		</view>
<view class="pd-recommend-section" v-if="recommendList.length">
			<view class="pd-rec-header">
				<text class="pd-rec-title">??</text>
			</view>
			<scroll-view scroll-x class="pd-rec-scroll">
				<view class="pd-rec-list">
					<view v-for="item in recommendList" :key="item.id" class="pd-rec-card" @click="goProduct(item.id)">
						<view class="pd-rec-img" :style="'background-image:url('+item.image+')'">
							<view v-if="item.stock===0" class="sold-out-mask"><text class="sold-out-text">??</text></view>
						</view>
						<text class="pd-rec-name">{{ item.goodsDesc }}</text>
						<text class="pd-rec-price">? {{ item.price }}</text>
					</view>
				</view>
			</scroll-view>
		</view>
<tn-popup v-model="showSku" mode="bottom" borderRadius="15" height="600rpx" :closeBtn="true">
			<view class="sku-wrap">
				<view class="sku-header">
					<view class="sku-thumb" :style="'background-image:url('+image+')'">
					</view>
					<view class="sku-header-info">
						<text class="sku-price">? {{ price }}</text>
						<text class="sku-stock">?? {{ stock }}{{ unit }}</text>
						<text class="sku-selected">?? {{ selectedSku }}</text>
					</view>
				</view>
				<view class="sku-group">
					<text class="sku-group-label">??</text>
					<view class="sku-options">
						<view v-for="c in skuColors" :key="c"
							:class="['sku-option', selectedColor===c?'sku-option--active':'']" @click="selectedColor=c">{{ c }}</view>
					</view>
				</view>
				<view class="sku-group">
					<text class="sku-group-label">??</text>
					<view class="sku-options">
						<view v-for="s in skuSpecs" :key="s"
							:class="['sku-option', selectedSpec===s?'sku-option--active':'']" @click="selectedSpec=s">{{ s }}</view>
					</view>
				</view>
				<view class="sku-qty-row">
					<text class="sku-group-label">??</text>
					<view class="qty-ctrl">
						<view class="qty-btn" @click="skuQty > 1 && skuQty--">-</view>
						<text class="qty-num">{{ skuQty }}</text>
						<view class="qty-btn" @click="skuQty++">+</view>
					</view>
				</view>
				<view class="sku-footer">
					<view class="sku-add-btn" @click="confirmSku('cart')">??</view>
					<view class="sku-buy-btn" @click="confirmSku('buy')">??</view>
				</view>
			</view>
		</tn-popup>
		
		<view class="footerfixed dd-glass tn-padding-left-sm tn-padding-right tn-padding-top-xs tn-padding-bottom-sm">
			<view class="footer-action-bar">
				<button class="btn-cart" @click="openSku">
					<text class="tn-icon-cart btn-cart-icon"></text>
					<text>??</text>
				</button>
				<button class="btn-cart-link" @click="goShopCart">Cart</button>
				<button class="btn-buy" @click="openSku">Buy Now</button>
			</view>
		</view>
		<tn-popup  v-model="show" @close="close" @open="open" 
		height="800rpx" mode="bottom" borderRadius="15" :closeBtn="true">
			<view style="text-align: center;margin-top: 18rpx;">
				<text>??</text>
			</view>
			<view v-if="addressList.length===0" style="margin-top: 80rpx;">
				<u-empty text="????" mode="address"></u-empty>
			</view>
			<view style="margin-top: 12rpx;">
				<cc-addressSet :colors="colors" :show="false" :addressList="addressList" @chooseClick="chooseClick"></cc-addressSet>
			</view>
		</tn-popup>
		<view class='tn-tabbar-height'></view>
	</view>
</template>

<script>
	import template_page_mixin from './mixins/template_page_mixin.js'
	export default {
		name: 'TemplateProduct',
		mixins: [template_page_mixin],
		data() {
			return {
				cardCur: 0,
				id: 0,
				name:'',
				phone:'',
				swiperList: [],
				goodsDesc: '',
				colors: '#dd524d',
				addressList: [],
				price: '',
				address: '?????',
				unit: '',
				stock: '',
				image: '',
				show: false,
				showSku: false,
				skuColors: ['Black', 'White', 'Silver'],
				skuSpecs: ['Standard', 'Protective case', 'Outdoor set'],
				selectedColor: 'Black',
				selectedSpec: 'Standard',
				skuQty: 1,
				recommendList: []
			}
		},
		onLoad(options) {
			this.id = options.id
			this.getGoodsInfoById()
			this.loadRecommend()
		},
		methods: {
			close() {
				this.show = false
			},
			open() {
				this.getMyAddress()
			},
			async getMyAddress() {
				const { data } = await uni.$http.get('/address/getMyAddress')
				this.addressList = data.data
			},
			chooseClick(item){
				this.name=item.name
				this.phone=item.phone
				this.address=item.region+item.detail
				this.show = false
			},
			async getGoodsInfoById() {
				const { data } = await uni.$http.get('/goods/getGoodsInfoById/' + this.id)
				if (data.code === 1) {
					this.image = data.data.image
					this.goodsDesc = data.data.goodsDesc
					this.price = data.data.price
					this.unit = data.data.unit
					this.stock = data.data.stock
				}
			},
			getLocation() {
				this.show=true
			},
			async submit() {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({ url: '/homePages/login/login' })
					uni.$showMsg('????~')
					return
				}
				if (this.address === '?????') {
					uni.$showMsg('?????')
					return
				}
				const orderDTO = {
					goodsId: this.id,
					name: this.name,
					phone: this.phone,
					address: this.address
				}
				const { data } = await uni.$http.post('/order/createOrder', orderDTO)
				if (data.code === 1) {
					this.getGoodsInfoById()
					uni.showToast({ title: '????', icon: 'success' })
				} else {
					uni.$showMsg(data.msg)
				}
			},
			async addToCart() {
				await this.addSkuToCart(1)
			},
			async addSkuToCart(quantity) {
				const userId = uni.getStorageSync('userId')
				if (!userId) {
					uni.showToast({ title: '????', icon: 'none' })
					return
				}
				const qty = Number(quantity || 1)
				try {
					const { data } = await uni.$http.post('/cart/addToCart', {
						userId,
						goodsId: this.id,
						quantity: qty
					})
					if (data.code !== 1) {
						uni.showToast({ title: data.msg || '???????', icon: 'none' })
						return
					}
				} catch (e) {
					uni.showToast({ title: '???????', icon: 'none' })
					return
				}
				uni.showToast({ title: '????', icon: 'success' })
			},
			cardSwiper(e) {
				this.cardCur = e.detail.current
			},
			tn(e) {
				uni.navigateTo({ url: e })
			},
			tabChange(index) {
				this.current = index
			},
			getRandomCoolBg() {
				return this.$t.colorUtils.getRandomCoolBgClass()
			},
			async loadRecommend() {
				try {
					const { data } = await uni.$http.get('/goods/getGoodsList')
					if (data.code === 1) {
						this.recommendList = data.data.filter(g => g.id != this.id).slice(0, 6)
					}
				} catch (e) {}
			},
			goReviews() {
				uni.navigateTo({ url: '/preferredPages/reviews?id=' + this.id })
			},
			goProduct(id) {
				uni.redirectTo({ url: '/preferredPages/product?id=' + id })
			},
			openSku() {
				this.showSku = true
			},
			goShopCart() {
				uni.navigateTo({ url: '/shop/cart' })
			},
			async confirmSku(action) {
				this.showSku = false
				if (action === 'cart') {
					await this.addSkuToCart(this.skuQty)
				} else {
					this.submit()
				}
			}
		},
		computed: {
			selectedSku() {
				return `${this.selectedColor} / ${this.selectedSpec}`
			},
			aiPoints() {
				return [
					{ title: '????', content: `${this.goodsDesc || '???'}????????????????????` },
					{ title: '????', content: Number(this.stock) > 0 ? `???? ${this.stock}${this.unit || ''}????????` : '??????????????' },
					{ title: '????', content: `???? ${this.price || '--'} ?????????????` }
				]
			},
			aiSummary() {
				if (!this.goodsDesc) return '??????'
				return `${this.goodsDesc}?????????????????????`
			}
		}
	}
</script>

<style lang="scss" scoped>
	.template-product {}

	.tn-tabbar-height {
		min-height: 120rpx;
		height: calc(140rpx + env(safe-area-inset-bottom) / 2);
	}

	/* section 1 */
	.logo-image {
		width: 110rpx;
		height: 110rpx;
		position: relative;
	}

	.logo-pic {
		background-size: cover;
		background-repeat: no-repeat;
		background-position: top;
		box-shadow: 0rpx 0rpx 80rpx 0rpx rgba(0, 0, 0, 0.15);
		border-radius: 10rpx;
		overflow: hidden;
	}

	/* section 2 */
	.tn-custom-nav-bar__back {
		width: 100%;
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

		&:before {
			content: " ";
			width: 1rpx;
			height: 110%;
			position: absolute;
			top: 22.5%;
			left: 0;
			right: 0;
			margin: auto;
			transform: scale(0.5);
			transform-origin: 0 0;
			pointer-events: none;
			box-sizing: border-box;
			opacity: 0.7;
			background-color: #FFFFFF;
		}
	}

	/* section 3 */
	.card-swiper {
		height: 750rpx !important;
	}

	.card-swiper swiper-item {
		width: 750rpx !important;
		left: 0rpx;
		box-sizing: border-box;
		overflow: initial;
	}

	.card-swiper swiper-item .swiper-item {
		width: 100%;
		display: block;
		height: 100%;
		transform: scale(1);
		transition: all 0.2s ease-in 0s;
		overflow: hidden;
	}

	.card-swiper swiper-item.cur .swiper-item {
		transform: none;
		transition: all 0.2s ease-in 0s;
	}

	.image-banner {
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.image-banner image {
		width: 100%;
		height: 100%;
	}

	/* section 4 */
	.indication {
		z-index: 9999;
		width: 100%;
		height: 36rpx;
		position: absolute;
		display: flex;
		flex-direction: row;
		align-items: center;
		justify-content: center;
	}

	.spot {
		background-color: #FFFFFF;
		opacity: 0.6;
		width: 10rpx;
		height: 10rpx;
		border-radius: 20rpx;
		top: -60rpx;
		margin: 0 8rpx !important;
		position: relative;
	}

	.spot.active {
		opacity: 1;
		width: 30rpx;
		background-color: #FFFFFF;
	}

	/* section 5 */
	.tn-strip-bottom-min {
		width: 100%;
		border-bottom: 1rpx solid #F8F9FB;
	}

	/* section 6 */
	.tn-strip-bottom {
		width: 100%;
		border-bottom: 20rpx solid rgba(241, 241, 241, 0.8);
	}

	/* section 7 */
	/* section 8 */
	.nav_title {
		-webkit-background-clip: text;
		color: transparent;

		&--wrap {
			position: relative;
			display: flex;
			height: 120rpx;
			font-size: 46rpx;
			align-items: center;
			justify-content: center;
			font-weight: bold;
			background-image: url(https://resource.tuniaokj.com/images/title_bg/title44.png);
			background-size: cover;
		}
	}

	/* section 9 */

	/* section 10 */
	.footerfixed {
		position: fixed;
		width: 100%;
		bottom: 0;
		z-index: 999;
		background-color: #FFFFFF;
		box-shadow: 0rpx 0rpx 30rpx 0rpx rgba(0, 0, 0, 0.07);
		padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
	}
	.footer-action-bar {
		display: flex;
		align-items: center;
		gap: 20rpx;
	}
	.btn-cart {
		width: 180rpx;
		height: 88rpx;
		border-radius: 44rpx;
		background: #fff3ee;
		border: 2rpx solid #FF6B35;
		color: #FF6B35;
		font-size: 28rpx;
		font-weight: 600;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
		flex-shrink: 0;
		&:active { opacity: 0.8; }
	}
	.btn-cart-icon {
		font-size: 30rpx;
	}
	.btn-cart-link {
		width: 150rpx;
		height: 88rpx;
		border-radius: 44rpx;
		background: #f5f7fa;
		border: 2rpx solid #e5e7eb;
		color: #334155;
		font-size: 28rpx;
		font-weight: 700;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		&:active { opacity: 0.8; }
	}
	.btn-buy {
		flex: 1;
		height: 88rpx;
		border-radius: 44rpx;
		background: linear-gradient(135deg, #FF6B35, #FFD166);
		color: #fff;
		font-size: 30rpx;
		font-weight: 700;
		border: none;
		box-shadow: 0 6rpx 20rpx rgba(255,107,53,0.4);
		&:active { opacity: 0.85; }
	}

	/* section 11 */
	.tn-tag-content {
		&__item {
			display: inline-block;
			line-height: 45rpx;
			padding: 10rpx 30rpx;
			margin: 20rpx 20rpx 5rpx 0rpx;

			&--prefix {
				padding-right: 10rpx;
			}
		}
	}

	/* section 12 */

	/* section 13 */
	.content-backgroup {
		z-index: -1;

		.backgroud-image {
			border-radius: 15rpx;
			width: 100%;
		}
	}

	/* section 14 */

	/* section 15 */
	.tn-blogger-content {
		&__wrap {
			box-shadow: 0rpx 0rpx 50rpx 0rpx rgba(0, 0, 0, 0.07);
			border-radius: 20rpx;
			margin: 15rpx;
		}

		&__info {
			&__btn {
				margin-right: -12rpx;
				opacity: 0.5;
			}
		}

		&__label {
			&__item {
				line-height: 45rpx;
				padding: 0 15rpx;
				margin: 5rpx 18rpx 0 0;
				background-color: #fff1f0 !important;
				
				&--prefix {
					color: #E83A30;
					padding-right: 10rpx;
				}
			}

			&__desc {
				line-height: 35rpx;
			}
		}

		&__main-image {
			border-radius: 16rpx 16rpx 0 0;

			&--1 {
				max-width: 690rpx;
				min-width: 690rpx;
				max-height: 400rpx;
				min-height: 400rpx;
			}

			&--2 {
				max-width: 260rpx;
				max-height: 260rpx;
			}

			&--3 {
				height: 212rpx;
				width: 100%;
			}
		}

		&__count-icon {
			font-size: 24rpx;
			padding-right: 5rpx;
		}
	}

	.image-book {
		padding: 150rpx 0rpx;
		font-size: 16rpx;
		font-weight: 300;
		position: relative;
	}

	.image-picbook {
		background-size: cover;
		background-repeat: no-repeat;
		background-position: top;
		border-radius: 15rpx 15rpx 0 0;
	}

	/* section 16 */
	.dd-glass {
		width: 100%;
		backdrop-filter: blur(20rpx);
		-webkit-backdrop-filter: blur(20rpx);
	}

	/* section 17 */
	.pd-price-block {
		background: linear-gradient(135deg, #ff6b35 0%, #ff8e53 100%);
		padding: 28rpx 30rpx 22rpx;
		margin-bottom: 0;
	}
	.pd-price-main {
		display: flex;
		align-items: baseline;
		gap: 10rpx;
		margin-bottom: 10rpx;
	}
	.pd-price-symbol {
		font-size: 28rpx;
		color: #fff;
		font-weight: 600;
	}
	.pd-price-num {
		font-size: 60rpx;
		color: #fff;
		font-weight: 800;
		line-height: 1;
	}
	.pd-price-origin {
		font-size: 24rpx;
		color: rgba(255,255,255,0.65);
		text-decoration: line-through;
	}
	.pd-discount-tag {
		background: #FFD166;
		color: #c0420a;
		font-size: 20rpx;
		font-weight: 700;
		border-radius: 6rpx;
		padding: 3rpx 10rpx;
		margin-left: 8rpx;
	}
	.pd-sales-info {
		display: flex;
		align-items: center;
		gap: 24rpx;
	}
	.pd-sales-text, .pd-score {
		font-size: 24rpx;
		color: rgba(255,255,255,0.82);
	}

	/* section 18 */
	.pd-title-block {
		background: #fff;
		padding: 24rpx 30rpx 20rpx;
		margin-bottom: 16rpx;
	}
	.pd-badge-row {
		display: flex;
		gap: 12rpx;
		margin-bottom: 14rpx;
	}
	.pd-badge {
		font-size: 20rpx;
		font-weight: 700;
		border-radius: 6rpx;
		padding: 4rpx 12rpx;
		&--hot { background: #FFECEC; color: #E53935; }
		&--free { background: #E8F5E9; color: #2E7D32; }
		&--new { background: #E3F2FD; color: #1565C0; }
	}
	.pd-title {
		display: block;
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1a1a;
		line-height: 48rpx;
		margin-bottom: 10rpx;
	}
	.pd-sub-title {
		display: block;
		font-size: 24rpx;
		color: #999;
		line-height: 38rpx;
	}

	/* section 19 */
	.pd-section-card {
		background: #fff;
		margin-bottom: 16rpx;
		padding: 0 30rpx;
	}
	.pd-section-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 24rpx 0;
		border-bottom: 1rpx solid #f5f5f5;
		&:last-child { border-bottom: none; }
	}
	.pd-section-label {
		font-size: 28rpx;
		color: #888;
		width: 80rpx;
		flex-shrink: 0;
	}
	.pd-section-value {
		flex: 1;
		font-size: 28rpx;
		color: #333;
		text-align: right;
		&--link { color: #333; }
		&--warn { color: #E53935; }
	}
	.pd-arrow {
		color: #ccc;
		margin-left: 8rpx;
		font-size: 32rpx;
	}

	/* section 20 */
	.pd-service-card {
		background: #fff;
		padding: 24rpx 30rpx;
		margin-bottom: 16rpx;
	}
	.pd-service-title {
		font-size: 26rpx;
		font-weight: 600;
		color: #666;
		display: block;
		margin-bottom: 18rpx;
	}
	.pd-service-list {
		display: flex;
		wrap: wrap;
		gap: 16rpx 0;
		flex-wrap: wrap;
		flex-direction: row;
		flex-wrap: wrap;
	}
	.pd-service-item {
		width: 50%;
		display: flex;
		align-items: center;
		gap: 10rpx;
	}
	.pd-service-icon {
		width: 32rpx;
		height: 32rpx;
		border-radius: 50%;
		background: linear-gradient(135deg, #FF6B35, #FFD166);
		color: #fff;
		font-size: 20rpx;
		font-weight: 700;
		display: flex;
		align-items: center;
		justify-content: center;
		text-align: center;
		line-height: 32rpx;
	}
	.pd-service-text {
		font-size: 26rpx;
		color: #555;
	}

	/* section 21 */
	.pd-detail-section {
		background: #fff;
		margin-bottom: 180rpx;
	}
	.pd-detail-header {
		display: flex;
		align-items: center;
		padding: 28rpx 30rpx 0;
		gap: 16rpx;
	}
	.pd-detail-line {
		flex: 1;
		height: 1rpx;
		background: linear-gradient(90deg, transparent, #FFD166);
		&:last-child { background: linear-gradient(90deg, #FFD166, transparent); }
	}
	.pd-detail-title {
		font-size: 28rpx;
		font-weight: 700;
		color: #FF6B35;
		flex-shrink: 0;
	}
	.pd-detail-body {
		padding: 24rpx 30rpx 30rpx;
	}
	.pd-detail-img {
		width: 100%;
		border-radius: 16rpx;
		margin-bottom: 24rpx;
	}
	.pd-detail-item {
		display: flex;
		align-items: flex-start;
		gap: 20rpx;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f5f5f5;
		&--last { border-bottom: none; }
	}
	.pd-detail-item-title {
		width: 130rpx;
		flexShrink: 0;
		flex-shrink: 0;
		font-size: 26rpx;
		color: #aaa;
		line-height: 40rpx;
	}
	.pd-detail-item-val {
		flex: 1;
		font-size: 28rpx;
		color: #333;
		line-height: 40rpx;
		&--price { color: #FF6B35; font-weight: 700; font-size: 32rpx; }
		&--warn { color: #E53935; }
	}

	/* section 22 */
	.tn-icon-money {
		font-size: 24rpx;
	}

	/* section 23 */
	.pd-review-entry {
		display: flex;
		align-items: center;
		justify-content: space-between;
		background: #fff;
		border-radius: 20rpx;
		margin: 20rpx 30rpx;
		padding: 28rpx 30rpx;
		box-shadow: 0 2rpx 12rpx rgba(0,0,0,.06);
	}
	.pd-review-left { display: flex; flex-direction: column; gap: 8rpx; }
	.pd-review-title { font-size: 28rpx; font-weight: 700; color: #333; }
	.pd-star-row { display: flex; align-items: center; gap: 4rpx; }
	.pd-star { font-size: 24rpx; color: #FFD166; }
	.pd-review-score { font-size: 24rpx; color: #FF6B35; margin-left: 6rpx; }
	.pd-review-count { font-size: 24rpx; color: #999; }

	/* section 24 */
	.pd-recommend-section {
		margin: 20rpx 0 30rpx;
		padding-left: 30rpx;
	}
	.pd-rec-title {
		font-size: 28rpx;
		font-weight: 700;
		color: #333;
		margin-bottom: 18rpx;
	}
	.pd-rec-scroll { white-space: nowrap; }
	.pd-rec-list { display: inline-flex; gap: 20rpx; padding-right: 30rpx; }
	.pd-rec-card {
		display: inline-flex;
		flex-direction: column;
		width: 220rpx;
		background: #fff;
		border-radius: 16rpx;
		overflow: hidden;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,.08);
		flex-shrink: 0;
	}
	.pd-rec-img { width: 220rpx; height: 200rpx; }
	.pd-rec-info { padding: 12rpx 14rpx; }
	.pd-rec-name {
		font-size: 22rpx;
		color: #333;
		white-space: normal;
		word-break: break-all;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
		margin-bottom: 8rpx;
	}
	.pd-rec-price { font-size: 26rpx; font-weight: 700; color: #FF6B35; }

	/* section 25 */
	.sku-wrap { padding: 30rpx; }
	.sku-header { display: flex; align-items: center; gap: 24rpx; margin-bottom: 30rpx; }
	.sku-preview-img { width: 160rpx; height: 160rpx; border-radius: 16rpx; }
	.sku-header-info { flex: 1; }
	.sku-cur-price { font-size: 44rpx; font-weight: 800; color: #FF6B35; }
	.sku-symbol { font-size: 28rpx; }
	.sku-selected-txt { font-size: 24rpx; color: #999; margin-top: 8rpx; }
	.sku-block { margin-bottom: 28rpx; }
	.sku-label { font-size: 26rpx; font-weight: 700; color: #333; margin-bottom: 14rpx; }
	.sku-tags { display: flex; flex-wrap: wrap; gap: 16rpx; }
	.sku-tag {
		padding: 10rpx 28rpx;
		border: 2rpx solid #ddd;
		border-radius: 10rpx;
		font-size: 24rpx;
		color: #555;
		background: #f9f9f9;
	}
	.sku-tag.active {
		border-color: #FF6B35;
		color: #FF6B35;
		background: rgba(255,107,53,.08);
	}
	.sku-qty-row { display: flex; align-items: center; gap: 20rpx; }
	.sku-qty-btn {
		width: 60rpx; height: 60rpx;
		border-radius: 50%;
		background: #f2f2f2;
		display: flex; align-items: center; justify-content: center;
		font-size: 36rpx; color: #555;
	}
	.sku-qty-val { font-size: 32rpx; font-weight: 700; color: #333; min-width: 50rpx; text-align: center; }
	.sku-footer { display: flex; gap: 20rpx; margin-top: 20rpx; }
	.sku-btn-cart {
		flex: 1; height: 90rpx; border-radius: 45rpx;
		background: linear-gradient(135deg, #FFD166, #FF6B35);
		color: #fff; font-size: 28rpx; font-weight: 700;
		display: flex; align-items: center; justify-content: center;
		border: none;
	}
	.sku-btn-buy {
		flex: 1; height: 90rpx; border-radius: 45rpx;
		background: linear-gradient(135deg, #FF6B35, #e0392d);
		color: #fff; font-size: 28rpx; font-weight: 700;
		display: flex; align-items: center; justify-content: center;
		border: none;
	}
	.ai-enhanced-desc {
		background: #fff;
		margin-bottom: 16rpx;
		padding: 26rpx 30rpx;
	}
	.ai-enhanced-desc__header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 18rpx;
	}
	.ai-enhanced-desc__title {
		font-size: 28rpx;
		font-weight: 800;
		color: #1f2d3d;
	}
	.ai-enhanced-desc__tag {
		padding: 5rpx 14rpx;
		border-radius: 999rpx;
		background: #eafaf7;
		color: #08a88f;
		font-size: 21rpx;
		font-weight: 700;
	}
	.ai-enhanced-desc__points {
		display: flex;
		flex-direction: column;
		gap: 14rpx;
	}
	.ai-enhanced-desc__point {
		padding: 18rpx;
		border-radius: 16rpx;
		background: #f8fbff;
		border: 1rpx solid #edf2f7;
	}
	.ai-enhanced-desc__point-title {
		display: block;
		font-size: 25rpx;
		font-weight: 800;
		color: #FF6B35;
		margin-bottom: 8rpx;
	}
	.ai-enhanced-desc__point-content {
		font-size: 24rpx;
		color: #556070;
		line-height: 1.6;
	}
	.ai-enhanced-desc__summary {
		margin-top: 18rpx;
		padding: 18rpx;
		border-radius: 16rpx;
		background: linear-gradient(135deg, #fff8f5, #eefaf6);
		color: #334155;
		font-size: 25rpx;
		line-height: 1.6;
	}
</style>

