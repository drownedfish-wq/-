<template>
	<view class="myaddress">
		<view v-for="(item, index) in addressList" :key="index" class="order_address">
			<view class="address_box">
				<view class="weizhi_icon">
					<text class="tn-icon-location" :style="'color:' + colors"></text>
				</view>
				<view @click="onsetAddress(item)">
					<view class="center">
						<view class="name">
							<text class="text1">{{noPassByName(item.name)}}</text>
							<text class="phones">{{item.phone}}</text>
							<tn-tag :backgroundColor="colors" fontColor="#080808"
							 v-if="item.isDefault == true" width="65rpx" height="40rpx">默认</tn-tag>
						</view>
						<view class="address_name">{{item.region}}{{item.detail}}</view>
					</view>
				</view>
				<view class="caozuo" v-if="show">
					<view class="del" @tap="delAddress(item,index)">
						<text class="tn-icon-delete"></text>
						删除
					</view>
					<view class="edit" @tap="editAddress(item)">
						<text class="tn-icon-edit"></text>
						编辑
					</view>
				</view>
			</view>
		</view>

	</view>
</template>

<script>
	export default {
		data() {
			return {

			};
		},
		props: {
			colors: {
				type: String
			},
			show:{
				type: Boolean,
				default:true
			},
			addressList: {
				type: Array
			}
		},
		methods: {
			editAddress(item) {
				this.$emit("editClick", item)
			},
			//选择收货地址后 返回上一层路由
			onsetAddress(item) {
				this.$emit("chooseClick", item)
			},
			noPassByName(name) {
				if (name.length == 2) {
					name = name.substring(0, 1) + '*'; // 截取name 字符串截取第一个字符，
					return name; 
				} else if (name.length == 3) {
					name = name.substring(0, 1) + '*' + name.substring(2, 3); // 截取第一个和第三个字符
					return name;
				} else if (name.length > 3) {
					name = name.substring(0, 1) + '*' + '*' + name.substring(3, name.length); // 截取第一个和大于第4个字符
					return name;
				}
			},
			async deleteAddress(id){
				const {data}=await uni.$http.delete('/address/delete?id='+id)
				if(data.code===1){
					uni.$showMsg('删除成功~')
				}else{
					uni.$showMsg('删除失败~')
				}
			},
			delAddress(item, index) {
				uni.showModal({
					title: '提示',
					content: '确认要删除该地址吗?',
					confirmText: '删除',
					confirmColor: this.colors,
					success: (res) => {
						if (res.confirm) {
							this.deleteAddress(item.id)
							uni.redirectTo({
								url:'/addressPages/address'
							})
						}
					}
				})
			}
		}
	};
</script>


<style lang="scss" scoped>
	.myaddress {
		padding: 10upx 4%;
		padding-bottom: 140upx;
		margin-top: 10upx;
	}
	.order_address {
		height: 180upx;
		width: 100%;
		background-color: #fff;
		border-radius: 10upx;
		position: relative;
		box-shadow: 0upx 0upx 10upx #ddd;
		margin-bottom: 20upx;
	}
	.order_address image {
		width: 100%;
		height: 100%;
		display: block;
		position: absolute;
		top: 0;
		left: 0;
		z-index: 10;
	}

	.address_box {
		width: 100%;
		height: 100%;
		display: block;
		z-index: 10;
		box-sizing: border-box;
		padding: 20upx;
		display: flex;
		align-items: center;
	}


	.address_box .center {
		margin-left: 20upx;
	}

	.address_box .center .name {
		height: 60upx;
		line-height: 60upx;
	}

	.address_box .center .name .text1 {
		font-size: 26upx;
		font-weight: bold;
		color: #333;
		display: inline-block;
		margin-right: 20upx;
	}

	.phones {
		font-size: 24upx;
		margin-right: 8rpx;
		color: #999;
		z-index: 0;
	}

	.address_box .address_name {
		font-size: 26upx;
		font-weight: bold;
		color: #333;
	}

	.noaddress {
		margin-left: 40upx;
		font-weight: bold;
		color: #333;
		font-size: 26upx;
	}

	.caozuo {
		position: absolute;
		right: 20upx;
		display: flex;
		top: 20upx;
	}

	.caozuo view {
		font-size: 24upx;
		color: #666;
		margin-left: 30upx;
	}

	.caozuo view text {
		font-size: 24upx;
	}
</style>