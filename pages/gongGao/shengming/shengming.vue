<template>
  <view class="topic-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">生命安全教育</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content" :style="{ marginTop: navHeight + 'px' }">
      <view class="topic-list">
        <view class="safety-card" v-for="i in 3" :key="i">
          <view class="card-side">
            <view class="safe-ring"></view>
            <view class="dot yellow"></view>
          </view>
          
          <view class="card-main">
            <view class="card-header">
              <text class="safe-tag">安全须知</text>
              <text class="safe-date">2026.04.02</text>
            </view>
            <view class="safe-title">生命安全教育内容区域鸭</view>
            <view class="safe-footer">
              珍爱生命，安全伴我行鸭~
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-slogan">
        <text>守护每一个精彩的明天</text>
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
  background-color: #FFFDF5; /* 柠檬奶黄底色 */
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

/* 沿用非对称圆角设计 */
.safety-card {
  background-color: #FFF;
  /* 调整圆角方向：左上和右下大圆角，增加稳重感 */
  border-radius: 40rpx 12rpx 40rpx 12rpx;
  display: flex;
  padding: 34rpx;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 10rpx 20rpx rgba(220, 210, 170, 0.12);
}

.card-side {
  width: 50rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

/* 装饰：圆环与圆点 */
.safe-ring {
  width: 20rpx;
  height: 20rpx;
  border: 4rpx solid #F7F0D5;
  border-radius: 50%;
}
.dot.yellow {
  width: 12rpx;
  height: 12rpx;
  background-color: #E6C45E;
  border-radius: 50%;
}

.card-main {
  flex: 1;
  padding-left: 10rpx;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18rpx;
}

.safe-tag {
  font-size: 20rpx;
  color: #5C5237;
  background-color: #F7F0D5;
  padding: 4rpx 18rpx;
  border-radius: 10rpx;
  font-weight: bold;
}

.safe-date {
  font-size: 22rpx;
  color: #D6C8A1;
  font-family: serif;
}

.safe-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 20rpx;
  line-height: 1.4;
}

.safe-footer {
  font-size: 24rpx;
  color: #B3A47D;
  /* 加一个浅浅的底纹区分感 */
  display: inline-block;
  border-bottom: 4rpx solid #FFFDF5;
}

/* 底部标语 */
.bottom-slogan {
  text-align: center;
  margin-top: 80rpx;
  padding-bottom: 40rpx;
}
.bottom-slogan text {
  font-size: 26rpx;
  color: #D6C8A1;
  letter-spacing: 4rpx;
  font-weight: bold;
}
</style>