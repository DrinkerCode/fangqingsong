<template>
  <view class="topic-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">爱眼小课堂</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content" :style="{ marginTop: navHeight + 'px' }">
      <view class="topic-list">
        <view class="topic-card" v-for="i in 3" :key="i">
          <view class="card-decorator"></view>
          <view class="card-body">
            <view class="card-header">
              <text class="tag">科普</text>
              <text class="date">2026-04-02</text>
            </view>
            <view class="card-title">近视防控公告内容区域鸭</view>
            <view class="card-desc">科学用眼，让视界更明亮。记得每天坚持户外活动2小时鸭~</view>
          </view>
        </view>
      </view>

      <view class="bottom-tips">
        <text>—— 已经到底啦 ——</text>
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
  background-color: #FFFDF5; /* 极淡奶黄 */
  min-height: 100vh;
}

/* 导航栏样式 */
.navbar {
  width: 100%;
  height: 44px;
  background-color: #E6C45E; /* 柠檬黄 */
  position: fixed;
  top: 0; left: 0; z-index: 999;
  display: flex;
  align-items: center;
  padding: 0 30rpx;
  box-sizing: content-box;
}

.navbar-left, .navbar-right { width: 80rpx; }
.back-arrow {
  width: 20rpx; height: 20rpx;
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

/* 公告卡片设计 */
.topic-card {
  width: 100%;
  background-color: #FFF;
  border-radius: 24rpx;
  display: flex;
  overflow: hidden;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 8rpx 20rpx rgba(220, 210, 170, 0.1);
  position: relative;
}

/* 左侧彩色装饰条 */
.card-decorator {
  width: 12rpx;
  background: linear-gradient(to bottom, #E6C45E, #F7F0D5);
}

.card-body {
  flex: 1;
  padding: 30rpx;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.tag {
  font-size: 20rpx;
  background-color: #FFFAEA;
  color: #D9B341;
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
  font-weight: bold;
}

.date {
  font-size: 22rpx;
  color: #D6C8A1;
}

.card-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 12rpx;
}

.card-desc {
  font-size: 26rpx;
  color: #B3A47D;
  line-height: 1.5;
}

.bottom-tips {
  text-align: center;
  padding: 60rpx 0;
  color: #D6C8A1;
  font-size: 24rpx;
}
</style>