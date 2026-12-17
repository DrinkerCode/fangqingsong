<template>
  <view class="topic-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">体重管理中心</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content" :style="{ marginTop: navHeight + 'px' }">
      <view class="topic-list">
        <view class="weight-card" v-for="i in 3" :key="i">
          <view class="card-side">
            <view class="balance-line"></view>
            <view class="dot-float"></view>
          </view>
          
          <view class="card-main">
            <view class="card-header">
              <text class="weight-tag">健康生活</text>
              <text class="weight-date">2026.04.02</text>
            </view>
            <view class="weight-title">体重管理公告内容区域鸭</view>
            <view class="weight-footer">
              管住嘴，迈开腿，轻盈人生鸭~
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-slogan">
        <text>保持平衡 ‧ 悦纳自己</text>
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
  background-color: #FFFDF5; /* 柠檬奶黄 */
  min-height: 100vh;
}

/* 导航栏：统一柠檬黄 */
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

/* 内容区 */
.content {
  padding: 30rpx;
}

.topic-list {
  display: flex;
  flex-direction: column;
  gap: 30rpx;
}

/* 体重管理感非对称卡片 */
.weight-card {
  background-color: #FFF;
  /* 柔和的非对称圆角 */
  border-radius: 40rpx 12rpx 40rpx 12rpx;
  display: flex;
  padding: 32rpx;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 10rpx 20rpx rgba(220, 210, 170, 0.12);
}

.card-side {
  width: 44rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding-top: 10rpx;
}

/* 装饰：平衡感线条 */
.balance-line {
  width: 6rpx;
  height: 30rpx;
  background: linear-gradient(to bottom, #E6C45E, #F7F0D5);
  border-radius: 10rpx;
}
.dot-float {
  width: 12rpx;
  height: 12rpx;
  background-color: #E6C45E;
  border-radius: 50%;
  box-shadow: 0 4rpx 8rpx rgba(230, 196, 94, 0.3);
}

.card-main {
  flex: 1;
  padding-left: 14rpx;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18rpx;
}

.weight-tag {
  font-size: 20rpx;
  color: #D9B341;
  border: 2rpx solid #F7F0D5;
  padding: 2rpx 18rpx;
  border-radius: 20rpx;
  font-weight: bold;
}

.weight-date {
  font-size: 22rpx;
  color: #D6C8A1;
  font-family: serif;
}

.weight-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 24rpx;
  line-height: 1.5;
}

.weight-footer {
  font-size: 24rpx;
  color: #B3A47D;
  background-color: #FFFDF5; /* 淡淡的底色块 */
  padding: 8rpx 20rpx;
  border-radius: 12rpx;
  display: inline-block;
}

/* 底部标语 */
.bottom-slogan {
  text-align: center;
  margin-top: 80rpx;
  padding-bottom: 60rpx;
  opacity: 0.6;
}
.bottom-slogan text {
  font-size: 24rpx;
  color: #D6C8A1;
  letter-spacing: 6rpx;
  font-weight: bold;
}
</style>