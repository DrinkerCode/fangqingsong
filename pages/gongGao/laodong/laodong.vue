<template>
  <view class="topic-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">劳动教育实践</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content" :style="{ marginTop: navHeight + 'px' }">
      <view class="topic-list">
        <view class="topic-card" v-for="i in 3" :key="i">
          <view class="card-icon-area">
            <view class="leaf-icon"></view>
          </view>
          <view class="card-content">
            <view class="card-top">
              <text class="status-tag">进行中</text>
              <text class="date-text">2026-04-02</text>
            </view>
            <view class="card-title">劳动教育公告内容区域鸭</view>
            <view class="card-footer">
              <text>让劳动成为最亮丽的底色鸭~</text>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-area">
        <view class="decoration-dot"></view>
        <text>一分耕耘，一分收获</text>
        <view class="decoration-dot"></view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';

const navHeight = ref(0);
const statusBarHeight = ref(0);

const getNavHeight = () => {
  const windowInfo = uni.getWindowInfo ? uni.getWindowInfo() : uni.getSystemInfoSync();
  statusBarHeight.value = windowInfo.statusBarHeight;
  navHeight.value = windowInfo.statusBarHeight + 44;
};

const goBack = () => {
  uni.navigateBack();
};

onMounted(() => {
  getNavHeight();
});
</script>

<style scoped>
.topic-page {
  background-color: #FFFDF5; /* 柠檬奶黄背景 */
  min-height: 100vh;
}

/* 导航栏样式：柠檬黄 */
.navbar {
  width: 100%;
  height: 44px;
  background-color: #E6C45E;
  position: fixed;
  top: 0; left: 0; z-index: 999;
  display: flex;
  align-items: center;
  padding: 0 30rpx;
  box-sizing: content-box;
}

.navbar-left, .navbar-right { width: 80rpx; }
.back-arrow {
  width: 22rpx; height: 22rpx;
  border-left: 5rpx solid #FFF;
  border-bottom: 5rpx solid #FFF;
  transform: rotate(45deg);
}

.navbar-title {
  flex: 1;
  text-align: center;
  color: #FFF;
  font-size: 34rpx;
  font-weight: 900;
}

/* 主内容区 */
.content {
  padding: 30rpx;
}

.topic-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

/* 劳动公告卡片设计 */
.topic-card {
  background-color: #FFF;
  border-radius: 30rpx;
  display: flex;
  padding: 30rpx;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 6rpx 16rpx rgba(220, 210, 170, 0.1);
  position: relative;
}

/* 左侧图标装饰区 */
.card-icon-area {
  width: 80rpx;
  display: flex;
  justify-content: flex-start;
}
.leaf-icon {
  width: 40rpx;
  height: 40rpx;
  background-color: #F7F0D5;
  border-radius: 12rpx;
  position: relative;
}
/* 用CSS画个简单的嫩芽感 */
.leaf-icon::after {
  content: '';
  position: absolute;
  top: 10rpx; left: 10rpx;
  width: 20rpx; height: 20rpx;
  background-color: #E6C45E;
  border-radius: 0 100% 0 100%;
}

.card-content {
  flex: 1;
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.status-tag {
  font-size: 20rpx;
  background-color: #E6C45E;
  color: #FFF;
  padding: 4rpx 16rpx;
  border-radius: 30rpx;
  font-weight: bold;
}

.date-text {
  font-size: 22rpx;
  color: #D6C8A1;
}

.card-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 20rpx;
}

.card-footer {
  font-size: 24rpx;
  color: #B3A47D;
  border-top: 1rpx dashed #F7F0D5;
  padding-top: 16rpx;
}

/* 底部文案装饰 */
.bottom-area {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 60rpx;
  gap: 20rpx;
}
.bottom-area text {
  font-size: 24rpx;
  color: #D6C8A1;
  font-weight: bold;
}
.decoration-dot {
  width: 8rpx; height: 8rpx;
  background-color: #F7F0D5;
  border-radius: 50%;
}
</style>