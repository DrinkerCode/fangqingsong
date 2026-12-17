<template>
  <view class="topic-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">美育空间</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content" :style="{ marginTop: navHeight + 'px' }">
      <view class="topic-list">
        <view class="art-card" v-for="i in 3" :key="i">
          <view class="card-side">
            <view class="dot yellow"></view>
            <view class="dot cream"></view>
          </view>
          
          <view class="card-main">
            <view class="card-header">
              <text class="art-tag">艺术展讯</text>
              <text class="art-date">2026.04.02</text>
            </view>
            <view class="art-title">美育公告内容区域鸭</view>
            <view class="art-footer">
              发现美、欣赏美、创造美鸭~
            </view>
          </view>
        </view>
      </view>

      <view class="art-signature">
        <text>Art & Life</text>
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

/* 内容区 */
.content {
  padding: 30rpx;
}

.topic-list {
  display: flex;
  flex-direction: column;
  gap: 30rpx;
}

/* 艺术感卡片 */
.art-card {
  background-color: #FFF;
  /* 艺术感圆角：不规则的柔和感 */
  border-radius: 40rpx 10rpx 40rpx 10rpx;
  display: flex;
  padding: 30rpx;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 10rpx 20rpx rgba(220, 210, 170, 0.15);
  overflow: hidden;
}

.card-side {
  width: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  padding-top: 10rpx;
}

/* 装饰小圆点 */
.dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
}
.dot.yellow { background-color: #E6C45E; }
.dot.cream { background-color: #F7F0D5; }

.card-main {
  flex: 1;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.art-tag {
  font-size: 20rpx;
  color: #B3A47D;
  border: 2rpx solid #F7F0D5;
  padding: 2rpx 16rpx;
  border-radius: 20rpx;
}

.art-date {
  font-size: 22rpx;
  color: #D6C8A1;
  font-family: serif; /* 增加一点书卷气 */
}

.art-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 24rpx;
  letter-spacing: 2rpx;
}

.art-footer {
  font-size: 24rpx;
  color: #D9B341;
  font-style: italic; /* 斜体增加动感 */
}

/* 底部签名设计 */
.art-signature {
  text-align: center;
  margin-top: 100rpx;
  opacity: 0.3;
}
.art-signature text {
  font-size: 40rpx;
  color: #D6C8A1;
  font-family: "Times New Roman", serif;
  letter-spacing: 8rpx;
}
</style>