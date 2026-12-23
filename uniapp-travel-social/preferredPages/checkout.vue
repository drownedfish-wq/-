<template>
  <view class="template-checkout tn-safe-area-inset-bottom">
    <!-- 顶部自定义导航 -->
    <tn-nav-bar fixed alpha customBack>
      <view slot="back" class='tn-custom-nav-bar__back' @click="goBack">
        <text class='icon tn-icon-left'></text>
        <text class='icon tn-icon-home-capsule-fill'></text>
      </view>
      <view style="font-weight: bold;">确认订单</view>
    </tn-nav-bar>

    <!-- 购物车商品列表 -->
    <view class="section-card tn-margin">
      <view class="card-title">
        <text class="card-title-bar"></text>
        <text class="card-title-text">商品清单</text>
      </view>
      <view v-for="(item, index) in cartItems" :key="item.id" class="cart-item">
        <!-- 商品图片 -->
        <view class="cart-item__image" :style="'background-image:url(' + item.goodsImage + ')'">
        </view>
        <!-- 商品信息 -->
        <view class="cart-item__info">
          <view class="cart-item__name u-line-2">{{ item.goodsName }}</view>
          <view class="cart-item__price">¥{{ item.price }}</view>
          <view class="cart-item__quantity">数量: {{ item.quantity }}</view>
        </view>
      </view>
    </view>

    <!-- 配送信息 -->
    <view class="section-card tn-margin">
      <view class="card-title">
        <text class="card-title-bar"></text>
        <text class="card-title-text">配送信息</text>
      </view>
      <view class="address-item">
        <text class="address-label">收货人</text>
        <text class="address-val">{{ name }} {{ phone }}</text>
      </view>
      <view class="address-item" @click="getLocation">
        <text class="address-label">收货地址</text>
        <view class="address-row">
          <text class="address-val u-line-2">{{ address }}</text>
          <text class="tn-icon-right address-arrow"></text>
        </view>
      </view>
      <view class="address-item">
        <text class="address-label">运费</text>
        <text class="address-val">¥{{ freight }}</text>
      </view>
    </view>

    <!-- 优惠券选择 -->
    <view class="section-card tn-margin" @click="showCouponPop = true">
      <view class="card-title">
        <text class="card-title-bar"></text>
        <text class="card-title-text">优惠券</text>
      </view>
      <view class="coupon-row">
        <text v-if="!selectedCoupon" class="coupon-placeholder">点击选择优惠券</text>
        <view v-else class="coupon-selected">
          <text class="coupon-name">{{ selectedCoupon.name }}</text>
          <text class="coupon-save">-¥{{ selectedCoupon.discount }}</text>
        </view>
        <text class="tn-icon-right coupon-arrow"></text>
      </view>
    </view>

    <!-- 备注 -->
    <view class="section-card tn-margin">
      <view class="card-title">
        <text class="card-title-bar"></text>
        <text class="card-title-text">买家备注</text>
      </view>
      <textarea
        v-model="remark"
        class="remark-input"
        placeholder="选填，备注给卖家（如颜色、尺码等）"
        maxlength="100"
        auto-height
      ></textarea>
      <text class="remark-count">{{ remark.length }}/100</text>
    </view>

    <!-- 支付方式 -->
    <view class="section-card tn-margin">
      <view class="card-title">
        <text class="card-title-bar"></text>
        <text class="card-title-text">支付方式</text>
      </view>
      <view
        v-for="p in payMethods"
        :key="p.key"
        class="pay-method-row"
        @click="payMethod = p.key"
      >
        <view class="pay-method-left">
          <text :class="['pay-icon', p.iconClass]"></text>
          <text class="pay-label">{{ p.label }}</text>
        </view>
        <view :class="['pay-radio', { active: payMethod === p.key }]">
          <view v-if="payMethod === p.key" class="pay-radio-dot"></view>
        </view>
      </view>
    </view>

    <!-- 价格合计 -->
    <view class="section-card price-card tn-margin">
      <view class="price-row">
        <text class="price-row-label">商品总价</text>
        <text class="price-row-val">¥{{ totalPrice }}</text>
      </view>
      <view class="price-row">
        <text class="price-row-label">运费</text>
        <text class="price-row-val">¥{{ freight }}</text>
      </view>
      <view v-if="selectedCoupon" class="price-row">
        <text class="price-row-label">优惠券</text>
        <text class="price-row-val price-save">-¥{{ selectedCoupon.discount }}</text>
      </view>
      <view class="price-divider"></view>
      <view class="price-row price-row--total">
        <text class="price-row-label">实付金额</text>
        <text class="price-row-val price-row-val--big">¥{{ finalPrice }}</text>
      </view>
    </view>

    <!-- 优惠券弹窗 -->
    <tn-popup v-model="showCouponPop" mode="bottom" borderRadius="15" height="700rpx" :closeBtn="true">
      <view class="coupon-pop-wrap">
        <view class="coupon-pop-title">选择优惠券</view>
        <view
          v-for="c in coupons"
          :key="c.id"
          class="coupon-pop-item"
          :class="{ 'coupon-pop-item--active': selectedCoupon && selectedCoupon.id === c.id }"
          @click="chooseCoupon(c)"
        >
          <view class="coupon-pop-left">
            <text class="coupon-pop-amount">¥{{ c.discount }}</text>
            <text class="coupon-pop-cond">满{{ c.minAmount }}元可用</text>
          </view>
          <view class="coupon-pop-right">
            <text class="coupon-pop-name">{{ c.name }}</text>
            <text class="coupon-pop-expire">有效期至 {{ c.expire }}</text>
          </view>
          <text v-if="selectedCoupon && selectedCoupon.id === c.id" class="coupon-check tn-icon-check"></text>
        </view>
        <view class="coupon-pop-item coupon-no-use" @click="chooseCoupon(null)">
          <text class="coupon-no-use-txt">不使用优惠券</text>
        </view>
      </view>
    </tn-popup>

    <!-- 底部结算按钮 -->
    <view class="footerfixed dd-glass">
      <view class="footer-bar">
        <view class="footer-total">
          <text class="footer-total-label">实付：</text>
          <text class="footer-total-price">¥{{ finalPrice }}</text>
        </view>
        <view class="submit-btn" @click="submit">
          <text class="submit-plus">+</text>
        </view>
      </view>
    </view>

    <!-- 收货地址选择弹窗 -->
    <tn-popup  v-model="show" @close="close" @open="open" 
      height="800rpx" mode="bottom" borderRadius="15" :closeBtn="true">
      <view style="text-align: center;margin-top: 18rpx;">
        <text>选择收货地址</text>
      </view>
      <view v-if="addressList.length===0" style="margin-top: 80rpx;">
        <u-empty text="暂无收货地址,快去个人中心添加再来吧~" mode="address"></u-empty>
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
    name: 'TemplateCheckout',
    mixins: [template_page_mixin],
    data() {
      return {
        colors: '#dd524d',
        addressList: [],
        address: '请选择配送地址',
        name: '',
        phone: '',
        show: false,
        freight: 0,
        totalPrice: 0,
        cartItems: [],
        // 优惠券
        showCouponPop: false,
        selectedCoupon: null,
        coupons: [
          { id: 1, name: '新人专属券', discount: 10, minAmount: 50, expire: '2026-12-31' },
          { id: 2, name: '满减优惠券', discount: 20, minAmount: 100, expire: '2026-06-30' },
          { id: 3, name: '旅行装备券', discount: 30, minAmount: 200, expire: '2026-09-30' },
        ],
        // 备注
        remark: '',
        // 支付方式
        payMethod: 'wechat',
        payMethods: [
          { key: 'wechat', label: '微信支付', iconClass: 'tn-icon-wechat' },
          { key: 'alipay', label: '支付宝', iconClass: 'tn-icon-alipay' },
          { key: 'wallet', label: '余额支付', iconClass: 'tn-icon-wallet' },
        ]
      }
    },
    onLoad(options) {
      this.getCartItems()
    },
    computed: {
      finalPrice() {
        const base = this.totalPrice + this.freight
        const discount = this.selectedCoupon ? this.selectedCoupon.discount : 0
        return Math.max(0, base - discount)
      }
    },
    methods: {
      goBack() {
        uni.navigateBack()
      },
      close() {
        this.show = false
      },
      open() {
        this.getMyAddress()
      },
      // 选择优惠券
      chooseCoupon(c) {
        if (c && c.minAmount > this.totalPrice) {
          uni.showToast({ title: `需满¥${c.minAmount}才可用`, icon: 'none' })
          return
        }
        this.selectedCoupon = c
        this.showCouponPop = false
      },
      async getMyAddress() {
        const { data } = await uni.$http.get('/address/getMyAddress')
        this.addressList = data.data
      },
      chooseClick(item) {
        this.name = item.name
        this.phone = item.phone
        this.address = item.region + item.detail
        this.show = false
      },
      async getCartItems() {
        try {
          // 从本地存储中获取选中的商品数据
          const selectedItems = uni.getStorageSync('selectedCartItems')
          
          if (selectedItems && selectedItems.length > 0) {
            this.cartItems = selectedItems
            this.calculateTotalPrice()
            // 获取数据后清空本地存储，避免下次进入时数据残留
            uni.removeStorageSync('selectedCartItems')
          } else {
            // 如果本地没有数据，调用API获取购物车商品
            const userId = 1;
            const {data} = await uni.$http.get(`/cart/getCartItems/${userId}`)
            if (data.code === 1) {
              this.cartItems = data.data
              this.calculateTotalPrice()
            }
          }
        } catch (error) {
          console.error('获取购物车失败:', error)
          uni.showToast({
            title: '获取购物车失败',
            icon: 'none'
          })
        }
      },
      calculateTotalPrice() {
        this.totalPrice = this.cartItems.reduce((total, item) => {
          return total + (item.price * item.quantity)
        }, 0)
      },
      getLocation() {
        this.show = true
      },
      async submit() {
        if (!uni.getStorageSync('token')) {
          uni.navigateTo({
            url: '/homePages/login/login'
          })
          uni.$showMsg('亲，先登录才能购买哦~')
          return
        }
        if (this.address === '请选择配送地址') {
          uni.$showMsg('请选择配送地址！')
          return
        }
        
        // 构造订单数据
        const orderData = {
          consigneeName: this.name,
          consigneePhone: this.phone,
          consigneeAddress: this.address,
          freight: this.freight,
          totalPrice: this.finalPrice,
          remark: this.remark,
          payMethod: this.payMethod,
          couponId: this.selectedCoupon ? this.selectedCoupon.id : null,
          orderItems: this.cartItems.map(item => ({
            goodsId: item.goodsId,
            goodsName: item.goodsName,
            goodsImage: item.goodsImage,
            price: item.price,
            quantity: item.quantity
          }))
        }
        
        try {
          // 调用后端API提交订单
          const { data } = await uni.$http.post('/order/create', orderData)
          
          if (data.code === 1) {
            uni.showToast({
              title: '订单提交成功！',
              icon: 'success'
            })
            
            // 跳转到订单列表页面
            setTimeout(() => {
              uni.navigateTo({
                url: '/preferredPages/order'
              })
            }, 1500)
          } else {
            uni.$showMsg(data.msg || '订单提交失败')
          }
        } catch (error) {
          console.error('订单提交失败:', error)
          uni.$showMsg('订单提交失败，请稍后重试')
        }
      }
    }
  }
</script>

<style lang="scss" scoped>
  .template-checkout {
    background-color: #F5F7FA;
    min-height: 100vh;
  }

  .tn-tabbar-height {
    min-height: 120rpx;
    height: calc(140rpx + env(safe-area-inset-bottom) / 2);
  }

  /* 自定义导航样式 */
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

  /* 卡片容器 */
  .section-card {
    background: #fff;
    border-radius: 20rpx;
    padding: 24rpx 24rpx 16rpx;
    box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.08);
    margin-top: 16rpx;
  }
  .card-title {
    display: flex;
    align-items: center;
    gap: 12rpx;
    margin-bottom: 20rpx;
  }
  .card-title-bar {
    display: inline-block;
    width: 6rpx;
    height: 32rpx;
    border-radius: 3rpx;
    background: linear-gradient(135deg, #FF6B35, #FFD166);
  }
  .card-title-text {
    font-size: 30rpx;
    font-weight: 700;
    color: #222;
  }

  /* 地址區域 */
  .address-item {
    display: flex;
    align-items: flex-start;
    padding: 14rpx 0;
    border-bottom: 1rpx solid #f5f5f5;
    &:last-child { border-bottom: none; }
  }
  .address-label {
    width: 120rpx;
    font-size: 26rpx;
    color: #999;
    flex-shrink: 0;
    padding-top: 2rpx;
  }
  .address-row {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .address-val {
    flex: 1;
    font-size: 28rpx;
    color: #333;
    line-height: 40rpx;
  }
  .address-arrow {
    font-size: 24rpx;
    color: #ccc;
    margin-left: 8rpx;
  }

  /* 商品列表 */
  .cart-item {
    display: flex;
    padding: 18rpx 0;
    border-bottom: 1rpx solid #f5f5f5;
    &:last-child { border-bottom: none; }
  }
  .cart-item__image {
    width: 120rpx;
    height: 120rpx;
    background-size: cover;
    background-repeat: no-repeat;
    background-position: center;
    border-radius: 14rpx;
    margin-right: 20rpx;
    flex-shrink: 0;
  }
  .cart-item__info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
  }
  .cart-item__name {
    font-size: 28rpx;
    color: #333;
    line-height: 36rpx;
  }
  .cart-item__price {
    font-size: 30rpx;
    color: #FF6B35;
    font-weight: 700;
  }
  .cart-item__quantity {
    font-size: 24rpx;
    color: #999;
  }

  /* 价格卡片 */
  .price-card { padding-bottom: 20rpx; }
  .price-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12rpx 0;
    &--total { padding-top: 16rpx; }
  }
  .price-divider {
    height: 1rpx;
    background: #f0f0f0;
    margin: 8rpx 0;
  }
  .price-row-label {
    font-size: 28rpx;
    color: #888;
  }
  .price-row-val {
    font-size: 28rpx;
    color: #FF6B35;
    font-weight: 600;
    &--big {
      font-size: 36rpx;
      font-weight: 700;
    }
  }

  /* 底部结算 */
  .footerfixed {
    position: fixed;
    width: 100%;
    bottom: 0;
    z-index: 999;
    background-color: #FFFFFF;
    box-shadow: 0rpx 0rpx 30rpx 0rpx rgba(0, 0, 0, 0.07);
  }
  .footer-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
    gap: 24rpx;
  }
  .footer-total {
    flex: 1;
    display: flex;
    align-items: baseline;
    gap: 4rpx;
  }
  .footer-total-label {
    font-size: 24rpx;
    color: #888;
  }
  .footer-total-price {
    font-size: 36rpx;
    color: #FF6B35;
    font-weight: 700;
  }
  .submit-btn {
    width: 96rpx;
    height: 96rpx;
    border-radius: 50%;
    border: 4rpx solid #FF6B35;
    background: rgba(255,107,53,0.12);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    &:active { opacity: 0.7; }
  }
  .submit-plus {
    font-size: 52rpx;
    font-weight: 300;
    color: #FF6B35;
    line-height: 1;
    margin-top: -4rpx;
  }

  /* 毛玻瓃 */
  .dd-glass {
    width: 100%;
    backdrop-filter: blur(20rpx);
    -webkit-backdrop-filter: blur(20rpx);
  }

  .u-line-2 {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  /* 购物车块顶部 */
  .cart-items {
    margin-top: 100rpx;
  }

  /* ===== 优惠券入口行 ===== */
  .coupon-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 6rpx 0;
  }
  .coupon-placeholder { font-size: 28rpx; color: #bbb; flex: 1; }
  .coupon-selected { flex: 1; display: flex; align-items: center; gap: 16rpx; }
  .coupon-name { font-size: 28rpx; color: #333; }
  .coupon-save { font-size: 28rpx; color: #FF6B35; font-weight: 700; }
  .coupon-arrow { font-size: 24rpx; color: #ccc; }

  /* ===== 备注 ===== */
  .remark-input {
    width: 100%;
    min-height: 80rpx;
    font-size: 26rpx;
    color: #333;
    line-height: 40rpx;
    background: #f9f9f9;
    border-radius: 10rpx;
    padding: 12rpx 16rpx;
    box-sizing: border-box;
  }
  .remark-count { font-size: 22rpx; color: #bbb; display: block; text-align: right; margin-top: 8rpx; }

  /* ===== 支付方式 ===== */
  .pay-method-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f5f5f5;
    &:last-child { border-bottom: none; }
  }
  .pay-method-left { display: flex; align-items: center; gap: 16rpx; }
  .pay-icon { font-size: 40rpx; color: #555; }
  .pay-label { font-size: 28rpx; color: #333; }
  .pay-radio {
    width: 40rpx; height: 40rpx;
    border-radius: 50%;
    border: 2rpx solid #ddd;
    display: flex; align-items: center; justify-content: center;
    &.active { border-color: #FF6B35; }
  }
  .pay-radio-dot {
    width: 22rpx; height: 22rpx;
    border-radius: 50%;
    background: #FF6B35;
  }

  /* ===== 优惠券弹窗 ===== */
  .coupon-pop-wrap { padding: 30rpx; }
  .coupon-pop-title { font-size: 32rpx; font-weight: 700; color: #222; text-align: center; margin-bottom: 24rpx; }
  .coupon-pop-item {
    display: flex;
    align-items: center;
    border-radius: 16rpx;
    background: #fff;
    box-shadow: 0 2rpx 12rpx rgba(0,0,0,.06);
    margin-bottom: 20rpx;
    overflow: hidden;
    position: relative;
    &--active { box-shadow: 0 2rpx 14rpx rgba(255,107,53,.25); }
  }
  .coupon-pop-left {
    width: 160rpx;
    background: linear-gradient(135deg, #FF6B35, #FFD166);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 30rpx 0;
    flex-shrink: 0;
  }
  .coupon-pop-amount { font-size: 44rpx; font-weight: 800; color: #fff; }
  .coupon-pop-cond { font-size: 20rpx; color: rgba(255,255,255,.85); margin-top: 4rpx; }
  .coupon-pop-right { flex: 1; padding: 20rpx 24rpx; }
  .coupon-pop-name { font-size: 28rpx; font-weight: 700; color: #333; display: block; margin-bottom: 8rpx; }
  .coupon-pop-expire { font-size: 22rpx; color: #bbb; }
  .coupon-check { position: absolute; right: 20rpx; top: 50%; transform: translateY(-50%); font-size: 32rpx; color: #FF6B35; }
  .coupon-no-use { justify-content: center; background: #f9f9f9; padding: 20rpx; box-shadow: none; }
  .coupon-no-use-txt { font-size: 26rpx; color: #999; }

  /* 价格节省 */
  .price-save { color: #FF3B30; }
</style>
