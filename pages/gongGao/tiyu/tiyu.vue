<template>
  <view class="topic-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">活力体育</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content" :style="{ marginTop: navHeight + 'px' }">
      <view class="topic-list">
        <view class="sport-card" v-for="i in 3" :key="i">
          <view class="card-side">
            <view class="track-line"></view>
            <view class="track-line short"></view>
          </view>
          
          <view class="card-main">
            <view class="card-header">
              <text class="sport-tag">阳光运动</text>
              <text class="sport-date">2026.04.02</text>
            </view>
            <view class="sport-title">体育公告内容区域鸭</view>
            <view class="sport-footer">
              奔跑吧，少年！流汗的感觉超棒鸭~
            </view>
          </view>
        </view>
      </view>

      <view class="sport-slogan">
        <view class="speed-line"></view>
        <text>READY GO!</text>
        <view class="speed-line"></view>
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

/* 导航栏：柠檬黄 */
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
  gap: 30rpx;
}

/* 体育主题非对称卡片 */
.sport-card {
  background-color: #FFF;
  /* 体育感圆角：稍微锐利一点点，增加动感 */
  border-radius: 40rpx 15rpx 40rpx 15rpx;
  display: flex;
  padding: 30rpx;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 8rpx 20rpx rgba(220, 210, 170, 0.1);
  position: relative;
  overflow: hidden;
}

/* 模拟跑道装饰 */
.card-side {
  width: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  padding-top: 10rpx;
}
.track-line {
  width: 8rpx;
  height: 40rpx;
  background-color: #E6C45E;
  border-radius: 10rpx;
}
.track-line.short {
  height: 20rpx;
  background-color: #F7F0D5;
}

.card-main {
  flex: 1;
  padding-left: 10rpx;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.sport-tag {
  font-size: 20rpx;
  color: #FFF;
  background-color: #E6C45E;
  padding: 4rpx 20rpx;
  border-radius: 8rpx;
  font-weight: 900;
  transform: skewX(-10deg); /* 倾斜字体增加速度感 */
}

.sport-date {
  font-size: 22rpx;
  color: #D6C8A1;
  font-family: 'Arial', sans-serif;
}

.sport-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 24rpx;
}

.sport-footer {
  font-size: 24rpx;
  color: #B3A47D;
  display: flex;
  align-items: center;
}
.sport-footer::before {
  content: '';
  width: 20rpx;
  height: 4rpx;
  background-color: #F7F0D5;
  margin-right: 10rpx;
}

/* 底部速度感标语 */
.sport-slogan {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20rpx;
  margin-top: 80rpx;
  padding-bottom: 60rpx;
}
.sport-slogan text {
  font-size: 32rpx;
  font-weight: 900;
  color: #E6C45E;
  font-style: italic;
  letter-spacing: 4rpx;
}
.speed-line {
  width: 60rpx;
  height: 6rpx;
  background: linear-gradient(to right, transparent, #F7F0D5);
  border-radius: 10rpx;
}