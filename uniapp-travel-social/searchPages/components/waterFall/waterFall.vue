<template>
	<view class="Index">
		<view class="pubuBox">
			<view class="pubuItem">
				<view class="item-masonry" v-for="(item, index) in list" :key="item.id">
					<navigator :url="'/myPages/blog/blog?blogId='+item.id">
						<image :src="item.images" mode="widthFix"></image>
					</navigator>
					<view
						style="display: flex;align-items: center;padding-left: 18rpx;padding-bottom: 10rpx;padding-top: 12rpx;position: relative;">
						<text class="tn-icon-location-fill"
							style="color:black;font-size: 18px;margin-right: 8rpx;"></text>
						<text class="text-show" style="color: black;font-weight: 650">{{ item.location }}</text>
						<view style="position: absolute;left: 18rpx;bottom:30rpx;padding-bottom: 18rpx;">
							<tn-tag backgroundColor="#ffc20e" width="60rpx" height="32rpx" fontColor="#080808">{{item.type}}</tn-tag>
						</view>
					</view>
					<view class="listtitle">
						<view class="listtitle1">{{ item.content }}</view>
						<view class="user" style="position: relative;">
							<image :src="item.avatar" class="image" @click="tn('/searchPages/userHome?userId='+item.userId)"></image>
							<text class="username">{{ item.username }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'waterFall',
		props:{
			list:{
				type:Array,
				default:''
			}
		},
		methods:{
			goTo(id){
				
			},
			tn(e) {
				uni.navigateTo({
					url: e,
				});
			},
		}
	}
</script>

<style scoped="scoped" lang="scss">
	page {
		background-color: #f5f7fb;
		height: 100%;
	}
	.text-show {
		display: -webkit-box;
		text-overflow: ellipsis;
		overflow: hidden;
		-webkit-line-clamp: 1;
		-webkit-box-orient: vertical;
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

	.listtitle {
		padding: 10rpx 18rpx 20rpx;

		.listtitle1 {
			line-height: 36rpx;
			text-overflow: -o-ellipsis-lastline;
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

		.listtitle2 {
			color: #ff0000;
			font-size: 32rpx;
			line-height: 32rpx;
			font-weight: bold;
			padding-top: 22rpx;

			.listtitle2son {
				font-size: 32rpx;
			}
		}

		.listtitle3 {
			font-size: 28rpx;
			color: #909399;
			line-height: 32rpx;
			padding-top: 22rpx;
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
</style>
