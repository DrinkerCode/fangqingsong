<template>
  <view class="topic-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">食品安全健康</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content" :style="{ marginTop: navHeight + 'px' }">
      <view class="topic-list">
        <view class="food-card" v-for="i in 3" :key="i">
          <view class="card-side">
            <view class="plate-deco"></view>
            <view class="dot-small"></view>
          </view>
          
          <view class="card-main">
            <view class="card-header">
              <text class="food-tag">食安科普</text>
              <text class="food-date">2026.04.02</text>
            </view>
            <view class="food-title">食品安全公告内容区域鸭</view>
            <view class="food-footer">
              均衡营养，食之有道鸭~
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-tips">
        <view class="line"></view>
        <text>舌尖上的安全 ‧ 我们的守护</text>
        <view class="line"></view>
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
.food-card {
  background-color: #FFF;
  /* 艺术感圆角：左上和右下大圆角 */
  border-radius: 40rpx 12rpx 40rpx 12rpx;
  display: flex;
  padding: 30rpx;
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

/* 装饰：餐盘感圆弧 */
.plate-deco {
  width: 24rpx;
  height: 24rpx;
  border: 4rpx solid #E6C45E;
  border-radius: 50% 50% 0 50%; /* 独特形状 */
  transform: rotate(-45deg);
}
.dot-small {
  width: 10rpx;
  height: 10rpx;
  background-color: #F7F0D5;
  border-radius: 50%;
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

.food-tag {
  font-size: 20rpx;
  color: #D9B341;
  background-color: #FFFAEA;
  padding: 4rpx 18rpx;
  border-radius: 20rpx;
  font-weight: bold;
}

.food-date {
  font-size: 22rpx;
  color: #D6C8A1;
  font-family: serif;
}

.food-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 24rpx;
  line-height: 1.5;
}

.food-footer {
  font-size: 24rpx;
  color: #B3A47D;
  border-top: 1rpx dashed #F7F0D5;
  padding-top: 16rpx;
  font-style: italic;
}

/* 底部标语 */
.bottom-tips {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20rpx;
  margin-top: 80rpx;
  padding-bottom: 40rpx;
}
.bottom-tips text {
  font-size: 24rpx;
  color: #D6C8A1;
  font-weight: bold;
}
.bottom-tips .line {
  width: 40rpx;
  height: 2rpx;
  background-color: #F7F0D5;
}
</style>