<template>
	<view>
		<view v-if="!token">
			<user-login></user-login>
		</view>
		<view v-else>
			<view class="template-mine tn-safe-area-inset-bottom">
				<!-- 顶部自定义导航 -->
				<tn-nav-bar :isBack="true" :bottomShadow="false" backgroundColor="none" @clickLeft="goBack">
					<view slot="left" class="tn-icon-back"></view>
					<view slot="title" class="tn-text-xl tn-text-bold">保险详情</view>
				</tn-nav-bar>
				
				<!-- 保险详情信息 -->
				<view class="tn-margin-lg">
					<view class="tn-card tn-bg-white tn-margin-bottom-lg">
						<view class="tn-card__header">
							<view class="tn-text-xl tn-text-bold">{{ insurance.name }}</view>
						</view>
						<view class="tn-card__body">
							<view class="tn-text-sm tn-color-gray tn-margin-bottom-md">价格：¥{{ insurance.price }}</view>
							<view class="tn-text-sm tn-color-gray tn-margin-bottom-md">时长：{{ insurance.duration }}天</view>
							<view class="tn-text-sm tn-color-gray tn-margin-bottom-md">状态：{{ insurance.status === 0 ? '有效' : '无效' }}</view>
							<view class="tn-text-sm tn-color-gray tn-margin-bottom-md">创建时间：{{ formatDate(insurance.createTime) }}</view>
							<view class="tn-text-sm tn-color-gray tn-margin-bottom-md">更新时间：{{ formatDate(insurance.updateTime) }}</view>
							<view class="tn-text-sm tn-color-gray tn-margin-bottom-md">覆盖范围：{{ insurance.coverage }}</view>
							<view class="tn-text-sm tn-color-gray tn-margin-bottom-md">描述：{{ insurance.description }}</view>
						</view>
					</view>
					
					<!-- 购买按钮 -->
					<view class="tn-margin-lg">
						<button class="tn-button tn-button--primary tn-button--block" @click="buyInsurance">
							立即购买
						</button>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'InsuranceDetail',
		data() {
			return {
				token: '',
				insurance: {},
				id: '' // 存储保险ID
			}
		},
		// 关键修改：使用onLoad生命周期获取页面参数（uni-app官方标准）
		onLoad(options) {
			// options 中包含所有跳转时传递的参数，比如?id=123 会解析为 {id: '123'}
			this.id = options.id;
			this.token = uni.getStorageSync('token');
			
			// 验证参数和token是否存在，存在则请求详情
			if (this.token && this.id) {
				this.getInsuranceDetail();
			} else if (!this.token) {
				uni.$showMsg('请先登录');
				uni.navigateBack();
			} else if (!this.id) {
				uni.$showMsg('缺少保险ID参数');
				uni.navigateBack();
			}
		},
		methods: {
			goBack() {
				uni.navigateBack();
			},
			formatDate(dateString) {
				if (!dateString) return '';
				const date = new Date(dateString);
				return `${date.getFullYear()}-${(date.getMonth()+1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`;
			},
			async getInsuranceDetail() {
				try {
					const { data } = await uni.$http.get(`/insurance/detail/${this.id}`);
					if (data.code === 1) {
						this.insurance = data.data;
					} else {
						uni.$showMsg(data.msg);
					}
				} catch (error) {
					console.error('获取保险详情失败：', error);
					uni.$showMsg('获取保险详情失败，请稍后重试');
				}
			},
			// 购买保险 - 跳转到订单页面
			buyInsurance() {
				uni.navigateTo({
					url: `/insurancePages/insurance-order?id=${this.id}`
				});
			}
		}
	}
</script>

<style lang="scss" scoped>
	.tn-card {
		margin-bottom: 30rpx;
	}
	
	.tn-card__header {
		padding: 20rpx 0;
		border-bottom: 1px solid #eee;
	}
	
	.tn-card__body {
		padding: 20rpx 0;
		line-height: 1.6;
	}
	
	.tn-button--block {
		width: 100%;
	}
</style>