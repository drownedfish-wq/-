<template>
	<view class="ticket-list">
		<!-- 顶部导航 -->
		<tn-nav-bar fixed :isBack="true" title="车票列表"></tn-nav-bar>
		
		<!-- 路线信息卡片 -->
		<view class="route-card tn-margin">
			<view class="route-info">
				<view class="route-stations">
					<view class="station-item">
						<text class="station-name">{{routeInfo.from}}</text>
						<view class="station-icon"></view>
					</view>
					<view class="route-line">
					
					</view>
					<view class="station-item">
						<text class="station-name">{{routeInfo.to}}</text>
						<view class="station-icon"></view>
					</view>
				</view>
				<text class="travel-date">{{routeInfo.date}}</text>
			</view>
		</view>
		

		<!-- 车票列表 -->
		<view class="tickets-container">
			<view class="ticket-card" v-for="(ticket, index) in tickets" :key="index" @click="viewTicketDetail(ticket)">
				<view class="ticket-header">
					<text class="ticket-type">{{ticket.type}}</text>
					<text class="ticket-tag">{{ticket.tag || '准点'}}</text>
				</view>
				<view class="ticket-content">
					<view class="ticket-schedule">
						<text class="departure-time">{{ticket.departureTime}}</text>
						<view class="schedule-line">
							<view class="line-dot"></view>
							<view class="line-bar"></view>
							<view class="line-bar"></view>
							<view class="line-dot"></view>
						</view>
						<text class="arrival-time">{{ticket.arrivalTime}}</text>
					</view>
					<view class="ticket-stations">
						<text class="departure-station">{{ticket.departureStation}}</text>
						<text class="arrival-station">{{ticket.arrivalStation}}</text>
					</view>
					<view class="ticket-info">
						<text class="info-item">座位类型：{{ticket.seatType}}</text>
						<text class="info-item">剩余座位：{{ticket.remainingSeats}}张</text>
						<text class="info-item">票价类型：{{ticket.fareType}}</text>
					</view>
				</view>
				<view class="ticket-footer">
					<view class="ticket-price">
						<text class="price-symbol">¥</text>
						<text class="price-number">{{ticket.price}}</text>
					</view>
					<view class="ticket-actions">
						<view class="buy-button">
							<text class="buy-text">预订</text>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 加载更多 -->
			<view class="load-more" v-if="tickets.length > 0">
				<text class="load-text" v-if="loading">加载中...</text>
				<text class="load-text" @click="loadMore" v-else>加载更多</text>
			</view>
			
			<!-- 空状态 -->
			<view class="empty-state" v-if="tickets.length === 0">
				<view class="empty-icon"></view>
				<text class="empty-text">暂无符合条件的车票</text>
				<text class="empty-subtext">请尝试调整筛选条件</text>
			</view>
		</view>
		
		<!-- 筛选弹窗 -->
		<view class="filter-popup" v-if="showTimeFilter || showPriceFilter || showSortFilter">
			<view class="popup-overlay" @click="closeFilter"></view>
			<view class="popup-content">
				<view class="popup-header">
					<text class="popup-title">{{getFilterTitle()}}</text>
					<view class="popup-close" @click="closeFilter"></view>
				</view>
				<view class="popup-body">
					<!-- 这里可以根据筛选类型显示不同的筛选内容 -->
				</view>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			// 路线信息
			routeInfo: {
				from: '',
				to: '',
				date: '',
				duration: ''
			},
			// 交通方式选项卡
			transportTabs: [
				{ name: '全部', icon: 'tab-icon-all' },
				{ name: '高铁', icon: 'tab-icon-highspeed' },
				{ name: '火车', icon: 'tab-icon-train' },
				{ name: '汽车', icon: 'tab-icon-bus' }
			],
			// 当前选中的选项卡
			currentTab: 0,
			// 车票列表
		tickets: [], // 初始化为空数组，从后端API获取数据
			// 加载状态
			loading: false,
			// 筛选弹窗状态
			showTimeFilter: false,
			showPriceFilter: false,
			showSortFilter: false
		};
	},
	
	onLoad(options) {
		// 从URL参数中获取路线信息，对编码的城市名称进行解码
		this.routeInfo = {
			from: decodeURIComponent(options.from || ''),
			to: decodeURIComponent(options.to || ''),
			date: decodeURIComponent(options.date || ''),
			duration: this.calculateDuration(options.fromLatitude, options.fromLongitude, options.toLatitude, options.toLongitude),
			// 后端API需要的参数
			departureCity: decodeURIComponent(options.departureCity || options.from || ''),
			arrivalCity: decodeURIComponent(options.arrivalCity || options.to || '')
		};
		
		// 加载车票数据
		this.loadTickets();
	},
	
	methods: {
		// 计算行程时长（模拟）
		calculateDuration(fromLat, fromLng, toLat, toLng) {
			// 实际项目中应该根据两地距离计算
			return '2小时15分钟';
		},
		
		// 计算到达时间（模拟）
		calculateArrivalTime(departureTime) {
			// 解析出发时间
			const [hours, minutes] = departureTime.split(':').map(Number);
			// 假设行程时长为2小时15分钟
			const arrivalHours = hours + 2;
			const arrivalMinutes = minutes + 15;
			// 处理时间进位
			const finalHours = arrivalHours + Math.floor(arrivalMinutes / 60);
			const finalMinutes = arrivalMinutes % 60;
			// 格式化时间
			return `${finalHours.toString().padStart(2, '0')}:${finalMinutes.toString().padStart(2, '0')}`;
		},
		
		// 切换选项卡
		switchTab(index) {
			this.currentTab = index;
			// 根据选项卡筛选车票
			this.filterTickets();
		},
		
		// 筛选车票
		filterTickets() {
			// 这里可以根据当前选中的选项卡筛选车票
			// 为了演示，暂时不做实际筛选
		},
		
		// 加载车票数据
		loadTickets() {
			this.loading = true;
			
			// 打印请求参数
			console.log('请求参数:', {
				url: '/fare/getFareByCities',
				departureCity: this.routeInfo.departureCity,
				arrivalCity: this.routeInfo.arrivalCity
			});
			
			// 使用项目统一的uni.$http调用后端API获取车票数据
		uni.$http.get('/fare/getFareByCities', {
			departureCity: this.routeInfo.departureCity,
			arrivalCity: this.routeInfo.arrivalCity
		}).then((res) => {
				// 打印完整响应数据
				console.log('API响应:', res);
				
				// 检查响应数据格式
				if (res.data && res.data.code === 1) {
					// 打印解析后的数据
					console.log('解析后的数据:', res.data.data);
					
					// 将后端返回的数据转换为前端需要的格式
					this.tickets = res.data.data.map(item => {
						// 格式化时间
						const formatTime = (dateTime) => {
							if (!dateTime) return '';
							// 转换为iOS兼容的格式
							const iosCompatibleDate = dateTime.replace(/\s+/, 'T');
							const date = new Date(iosCompatibleDate);
							return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
						};
							
						// 计算时长
						const calculateDuration = (depTime, arrTime) => {
							if (!depTime || !arrTime) return '0小时0分钟';
							// 转换为iOS兼容的格式
							const iosCompatibleDepTime = depTime.replace(/\s+/, 'T');
							const iosCompatibleArrTime = arrTime.replace(/\s+/, 'T');
							const dep = new Date(iosCompatibleDepTime);
							const arr = new Date(iosCompatibleArrTime);
							const diff = arr - dep;
							const hours = Math.floor(diff / (1000 * 60 * 60));
							const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
							return `${hours}小时${minutes}分钟`;
						};
							
						return {
							id: item.id,
							type: item.trainNumber || `G${item.id}`.padStart(4, '0'), // 使用实际车次号或ID生成
							departureTime: formatTime(item.departureTime),
							arrivalTime: formatTime(item.arrivalTime),
							departureStation: `${this.routeInfo.from}站`,
							arrivalStation: `${this.routeInfo.to}站`,
							duration: calculateDuration(item.departureTime, item.arrivalTime),
							price: item.price ? item.price.toString() : '0',
							seatType: item.seatType || '',
							remainingSeats: item.remainingSeats || 0,
							fareType: item.fareType || '',
							tag: item.status === 0 ? '准点' : '停运',
							remark: item.remark || ''
						};
					});
				} else {
					console.error('获取车票数据失败:', res.data ? res.data.msg : '未知错误');
					uni.$showMsg(res.data ? res.data.msg : '获取车票数据失败');
				}
				this.loading = false;
			}).catch((err) => {
				console.error('请求失败:', err);
				uni.$showMsg('网络请求失败');
				this.loading = false;
			});
		},
		
		// 加载更多车票
		loadMore() {
			if (this.loading) return;
			this.loading = true;
			// 模拟加载更多数据
			setTimeout(() => {
				// 实际项目中应该从服务器获取下一页数据
				this.loading = false;
			}, 1000);
		},
		
		// 查看车票详情
		viewTicketDetail(ticket) {
			// 跳转到车票详情页
			uni.navigateTo({
				url: '/ticketPages/ticket-detail?' + 
					'from=' + encodeURIComponent(this.routeInfo.from) + 
					'&to=' + encodeURIComponent(this.routeInfo.to) + 
					'&date=' + encodeURIComponent(this.routeInfo.date) + 
					'&id=' + encodeURIComponent(ticket.id) +
					'&type=' + encodeURIComponent(ticket.type) +
					'&price=' + encodeURIComponent(ticket.price) +
					'&departureTime=' + encodeURIComponent(ticket.departureTime) +
					'&arrivalTime=' + encodeURIComponent(ticket.arrivalTime)
			});
		},
		
		// 关闭筛选弹窗
		closeFilter() {
			this.showTimeFilter = false;
			this.showPriceFilter = false;
			this.showSortFilter = false;
		},
		
		// 获取筛选弹窗标题
		getFilterTitle() {
			if (this.showTimeFilter) return '选择发车时间';
			if (this.showPriceFilter) return '选择价格区间';
			if (this.showSortFilter) return '选择排序方式';
			return '';
		}
	}
};
</script>

<style lang="scss" scoped>
.ticket-list {
	padding-top: 100rpx;
	padding-bottom: 50rpx;
	background-color: #f8f9fa;
	min-height: 100vh;
	
	// 路线信息卡片
	.route-card {
		background: linear-gradient(135deg, #1989fa 0%, #5ac8fa 100%);
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 8rpx 24rpx rgba(25, 137, 250, 0.3);
		transition: all 0.3s ease;
		
		.route-info {
			.route-stations {
				display: flex;
				align-items: center;
				justify-content: space-between;
				margin-bottom: 20rpx;
				
				.station-item {
					text-align: center;
					flex: 1;
					
					.station-name {
						color: #fff;
						font-size: 40rpx;
						font-weight: bold;
						display: block;
						margin-bottom: 10rpx;
					}
					
					.station-icon {
						width: 24rpx;
						height: 24rpx;
						background-color: #fff;
						border-radius: 50%;
						margin: 0 auto;
					}
				}
				
				.route-line {
					flex: 1.5;
					display: flex;
					align-items: center;
					justify-content: center;
					padding: 0 10rpx;
					position: relative;
					
					&::before {
						content: '';
						position: absolute;
						top: 50%;
						left: 10rpx;
						right: 10rpx;
						height: 2rpx;
						background-color: rgba(255, 255, 255, 0.6);
						z-index: 0;
					}
					
					.travel-time {
						color: #fff;
						font-size: 24rpx;
						background-color: rgba(255, 255, 255, 0.2);
						padding: 8rpx 20rpx;
						border-radius: 15rpx;
						position: relative;
						z-index: 1;
					}
				}
			}
			
			.travel-date {
				color: rgba(255, 255, 255, 0.9);
				font-size: 28rpx;
				text-align: center;
				display: block;
			}
		}
	}
	
	// 交通方式选项卡
	.transport-tabs {
		background-color: #fff;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
		position: sticky;
		top: 100rpx;
		z-index: 10;
		
		.tabs-scroll {
			display: flex;
			white-space: nowrap;
			
			.tab-item {
				display: inline-flex;
				align-items: center;
				justify-content: center;
				padding: 25rpx 40rpx;
				transition: all 0.3s ease;
				position: relative;
				
				&.active {
					color: #1989fa;
					font-weight: bold;
					
					&::after {
						content: '';
						position: absolute;
						bottom: 0;
						left: 40rpx;
						right: 40rpx;
						height: 6rpx;
						background-color: #1989fa;
						border-radius: 3rpx;
					}
				}
				
				.tab-icon {
					width: 40rpx;
					height: 40rpx;
					margin-right: 10rpx;
					background-size: contain;
					background-repeat: no-repeat;
					background-position: center;
				}
				
				.tab-text {
					font-size: 28rpx;
				}
			}
		}
	}
	
	// 筛选条件
	.filter-bar {
		display: flex;
		background-color: #fff;
		border-radius: 15rpx;
		padding: 0 20rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
		
		.filter-item {
			flex: 1;
			display: flex;
			align-items: center;
			justify-content: center;
			padding: 25rpx 0;
			position: relative;
			transition: all 0.3s ease;
			
			&:not(:last-child)::after {
				content: '';
				position: absolute;
				right: 0;
				top: 15rpx;
				bottom: 15rpx;
				width: 2rpx;
				background-color: #f0f0f0;
			}
			
			&:active {
				background-color: #f5f7fa;
			}
			
			.filter-text {
				font-size: 28rpx;
				color: #606266;
				margin-right: 8rpx;
			}
			
			.tn-icon-chevron-down {
				font-size: 24rpx;
				color: #909399;
			}
		}
	}
	
	// 车票列表
	.tickets-container {
		padding: 0 30rpx;
		
		.ticket-card {
			background-color: #fff;
			border-radius: 20rpx;
			padding: 30rpx;
			margin-bottom: 25rpx;
			box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
			transition: all 0.3s ease;
			position: relative;
			overflow: hidden;
			
			&:active {
				transform: translateY(4rpx);
				box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
			}
			
			.ticket-header {
				display: flex;
				justify-content: space-between;
				align-items: center;
				margin-bottom: 25rpx;
				
				.ticket-type {
					font-size: 32rpx;
					font-weight: bold;
					color: #303133;
				}
				
				.ticket-tag {
					font-size: 22rpx;
					color: #1989fa;
					background-color: #e8f4fd;
					padding: 4rpx 16rpx;
					border-radius: 10rpx;
				}
			}
			
			.ticket-content {
					margin-bottom: 25rpx;
					
					.ticket-schedule {
						display: flex;
						align-items: center;
						justify-content: space-between;
						margin-bottom: 15rpx;
						
						.departure-time,
						.arrival-time {
							font-size: 36rpx;
							font-weight: bold;
							color: #303133;
							min-width: 90rpx;
							text-align: center;
						}
						
						.schedule-line {
							flex: 1;
							display: flex;
							align-items: center;
							justify-content: center;
							padding: 0 10rpx;
							position: relative;
							
							.line-dot {
								width: 16rpx;
								height: 16rpx;
								background-color: #1989fa;
								border-radius: 50%;
							}
							
							.line-bar {
								flex: 1;
								height: 2rpx;
								background-color: #e0e0e0;
								margin: 0 8rpx;
							}
							
							.travel-duration {
								font-size: 20rpx;
								color: #909399;
								padding: 0 10rpx;
							}
						}
					}
					
					.ticket-stations {
						display: flex;
						justify-content: space-between;
						margin-bottom: 15rpx;
						
						.departure-station,
						.arrival-station {
							font-size: 28rpx;
							color: #606266;
							max-width: 180rpx;
							text-overflow: ellipsis;
							white-space: nowrap;
							overflow: hidden;
						}
						
						.departure-station {
							text-align: left;
						}
						
						.arrival-station {
							text-align: right;
						}
					}
					
					.ticket-info {
						display: flex;
						justify-content: space-between;
						background-color: #f8f9fa;
						padding: 15rpx;
						border-radius: 10rpx;
						font-size: 24rpx;
						
						.info-item {
							color: #606266;
							white-space: nowrap;
							overflow: hidden;
							text-overflow: ellipsis;
						}
					}
				}
			
			.ticket-footer {
				display: flex;
				justify-content: space-between;
				align-items: center;
				
				.ticket-price {
					display: flex;
					align-items: baseline;
					
					.price-symbol {
						font-size: 24rpx;
						color: #ff4d4f;
						margin-right: 2rpx;
					}
					
					.price-number {
						font-size: 40rpx;
						font-weight: bold;
						color: #ff4d4f;
					}
				}
				
				.ticket-actions {
					.buy-button {
						background: linear-gradient(135deg, #ff4d4f 0%, #ff7a7a 100%);
						padding: 16rpx 40rpx;
						border-radius: 50rpx;
						transition: all 0.3s ease;
						box-shadow: 0 4rpx 12rpx rgba(255, 77, 79, 0.3);
						
						&:active {
							transform: scale(0.95);
							box-shadow: 0 2rpx 6rpx rgba(255, 77, 79, 0.4);
						}
						
						.buy-text {
							color: #fff;
							font-size: 28rpx;
							font-weight: bold;
						}
					}
				}
			}
		}
		
		// 加载更多
		.load-more {
			text-align: center;
			padding: 30rpx 0;
			
			.load-text {
				font-size: 28rpx;
				color: #909399;
				transition: color 0.3s ease;
				
				&:active {
					color: #1989fa;
				}
			}
		}
		
		// 空状态
		.empty-state {
			display: flex;
			flex-direction: column;
			align-items: center;
			justify-content: center;
			padding: 100rpx 0;
			
			.empty-icon {
				width: 160rpx;
				height: 160rpx;
				background-color: #f5f7fa;
				border-radius: 50%;
				margin-bottom: 30rpx;
			}
			
			.empty-text {
				font-size: 30rpx;
				color: #606266;
				margin-bottom: 15rpx;
			}
			
			.empty-subtext {
				font-size: 26rpx;
				color: #909399;
			}
		}
	}
	
	// 筛选弹窗
	.filter-popup {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 100;
		
		.popup-overlay {
			position: absolute;
			top: 0;
			left: 0;
			right: 0;
			bottom: 0;
			background-color: rgba(0, 0, 0, 0.5);
			transition: all 0.3s ease;
		}
		
		.popup-content {
			position: absolute;
			bottom: 0;
			left: 0;
			right: 0;
			background-color: #fff;
			border-top-left-radius: 30rpx;
			border-top-right-radius: 30rpx;
			padding-bottom: 40rpx;
			transform: translateY(0);
			transition: all 0.3s ease;
			
			.popup-header {
				display: flex;
				justify-content: space-between;
				align-items: center;
				padding: 30rpx;
				border-bottom: 2rpx solid #f0f0f0;
				
				.popup-title {
					font-size: 32rpx;
					font-weight: bold;
					color: #303133;
				}
				
				.popup-close {
					width: 40rpx;
					height: 40rpx;
					background-color: #f0f0f0;
					border-radius: 50%;
				}
			}
			
			.popup-body {
				padding: 30rpx;
			}
		}
	}
}

// 响应式设计
@media screen and (min-width: 768px) {
	.ticket-list {
		max-width: 768rpx;
		margin: 0 auto;
		
		.tickets-container {
			.ticket-card {
				max-width: 600rpx;
				margin-left: auto;
				margin-right: auto;
			}
		}
	}
}

// 动画效果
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

.ticket-card {
	animation: fadeIn 0.4s ease;
}

.ticket-card:nth-child(2) {
	animation-delay: 0.1s;
}

.ticket-card:nth-child(3) {
	animation-delay: 0.2s;
}
</style>