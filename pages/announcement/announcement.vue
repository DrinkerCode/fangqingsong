<template>
	<view class="page-container">
		<view class="header">
			<text class="header-title">公告管理后台</text>
		</view>

		<view class="main-body">
			<view class="status-bar">
				<view class="dot yellow"></view>
				<text class="status-text">系统运行中</text>
			</view>

			<view class="button-group">
				<view class="action-card highlight" @click="addAnnouncement">
					<view class="card-content">
						<text class="btn-title">发布新公告</text>
						<text class="btn-desc">推送实时校园动态</text>
					</view>
					<view class="arrow-icon"></view>
				</view>

				<view class="action-card" @click="deleteAnnouncement">
					<view class="card-content">
						<text class="btn-title">历史公告管理</text>
						<text class="btn-desc">编辑或下架过期内容</text>
					</view>
					<view class="arrow-icon"></view>
				</view>

				<view class="action-card bus-theme" @click="updateBusSchedule">
					<view class="card-content">
						<text class="btn-title">班车时刻维护</text>
						<text class="btn-desc">更新校车运行时间表</text>
					</view>
					<view class="arrow-icon"></view>
				</view>
			</view>

			<view class="footer-note">
				<text>请谨慎操作管理数据鸭</text>
			</view>
		</view>
	</view>
</template>

<script setup>
// 使用组合式 API 保持一致性，也可换回选项式
const addAnnouncement = () => {
	uni.showToast({ title: '准备发布公告', icon: 'none' });
};
const deleteAnnouncement = () => {
	uni.showToast({ title: '进入管理列表', icon: 'none' });
};
const updateBusSchedule = () => {
	uni.showToast({ title: '时刻表同步中', icon: 'none' });
};
</script>

<style scoped>
/* 核心配色：柠檬奶油黄系 */
.page-container {
	min-height: 100vh;
	background-color: #FFFDF5; /* 极浅奶油黄 */
	color: #5C5237;
	box-sizing: border-box;
}

/* 顶部导航 */
.header {
	background-color: #E6C45E; /* 标志性柠檬黄 */
	padding: 60rpx 40rpx 40rpx;
	text-align: center;
	box-shadow: 0 4rpx 20rpx rgba(230, 196, 94, 0.2);
}

.header-title {
	font-size: 38rpx;
	font-weight: 900;
	color: #FFFFFF;
	letter-spacing: 2rpx;
}

/* 主体容器 */
.main-body {
	padding: 40rpx;
}

/* 状态修饰 */
.status-bar {
	display: flex;
	align-items: center;
	margin-bottom: 40rpx;
	padding: 10rpx 20rpx;
}
.dot {
	width: 14rpx;
	height: 14rpx;
	border-radius: 50%;
	margin-right: 16rpx;
}
.yellow { background-color: #E6C45E; animation: blink 2s infinite; }
.status-text { font-size: 24rpx; color: #B3A47D; font-weight: bold; }

@keyframes blink {
	0% { opacity: 1; }
	50% { opacity: 0.4; }
	100% { opacity: 1; }
}

/* 按钮组卡片化 */
.button-group {
	display: flex;
	flex-direction: column;
	gap: 30rpx;
}

.action-card {
	background-color: #FFFFFF;
	border: 2rpx solid #F0E6CC;
	border-radius: 32rpx;
	padding: 40rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	box-shadow: 0 8rpx 16rpx rgba(220, 210, 170, 0.1);
	transition: all 0.2s;
}

/* 高亮样式 */
.highlight {
	background-color: #FFFAEA;
	border-color: #E6C45E;
}

/* 班车主题样式 */
.bus-theme {
	background-color: #F7F0D5;
}

.card-content {
	display: flex;
	flex-direction: column;
}

.btn-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #5C5237;
	margin-bottom: 8rpx;
}

.btn-desc {
	font-size: 22rpx;
	color: #B3A47D;
}

/* 箭头装饰 */
.arrow-icon {
	width: 16rpx;
	height: 16rpx;
	border-top: 4rpx solid #D9B341;
	border-right: 4rpx solid #D9B341;
	transform: rotate(45deg);
}

.footer-note {
	margin-top: 60rpx;
	text-align: center;
}

.footer-note text {
	font-size: 24rpx;
	color: #D6C8A1;
}

/* 点击反馈 */
.action-card:active {
	transform: scale(0.98);
	background-color: #F5F5F5;
}
</style>