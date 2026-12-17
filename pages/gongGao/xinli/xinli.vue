<template>
  <view class="topic-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">心灵之窗</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content" :style="{ marginTop: navHeight + 'px' }">
      <view class="topic-list">
        <view class="psy-card" v-for="item in gonggaoList" :key="item.id">
          <view class="card-side">
            <view class="psy-dot outer"></view>
            <view class="psy-dot inner"></view>
          </view>
          
          <view class="card-main">
            <view class="card-header">
              <text class="psy-tag">{{ item.type }}</text>
              <text class="psy-date">{{ formatTime(item.publish_time) }}</text>
            </view>
            <view class="psy-title">{{ item.title }}</view>
            <view class="psy-content">{{ item.content }}</view>
            <view class="psy-footer">
              <text>愿你的世界充满阳光鸭~</text>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-slogan">
        <text>每一个心情都值得被温柔以待</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';

const navHeight = ref(0);
const statusBarHeight = ref(0);

// 模拟数据
const gonggaoList = ref([
  { id: 2, title: '心理健康讲座通知', content: '为了促进同学们的心理健康，学校将于3月25日举办心理健康讲座，欢迎大家积极参与。', type: '专家讲座', publish_time: '2026-03-15 09:30:00' },
  { id: 3, title: '新学期活动安排', content: '新学期开始，我们将组织一系列心理健康活动，包括心理测评、团体辅导等，详情请关注后续通知。', type: '活动预告', publish_time: '2026-03-01 14:00:00' },
  { id: 6, title: '心理测评通知', content: '为了了解同学们的心理健康状况，学校将于3月20日组织心理测评，请大家积极参与。', type: '常规测评', publish_time: '2026-03-12 10:00:00' }
]);

const getNavHeight = () => {
  const windowInfo = uni.getWindowInfo ? uni.getWindowInfo() : uni.getSystemInfoSync();
  statusBarHeight.value = windowInfo.statusBarHeight;
  navHeight.value = windowInfo.statusBarHeight + 44;
};

const goBack = () => {
  uni.navigateBack();
};

const formatTime = (timeString) => {
  if (!timeString) return '';
  const date = new Date(timeString);
  return `${date.getMonth() + 1}月${date.getDate()}日`; // 采用更简洁的日期格式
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
  gap: 32rpx;
}

/* 心理健康感非对称卡片 */
.psy-card {
  background-color: #FFF;
  border-radius: 40rpx 15rpx 40rpx 15rpx;
  display: flex;
  padding: 34rpx;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 12rpx 24rpx rgba(220, 210, 170, 0.1);
}

.card-side {
  width: 44rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 10rpx;
}

/* 装饰：治愈系嵌套圆 */
.psy-dot {
  border-radius: 50%;
}
.psy-dot.outer {
  width: 20rpx;
  height: 20rpx;
  background-color: #F7F0D5;
}
.psy-dot.inner {
  width: 12rpx;
  height: 12rpx;
  background-color: #E6C45E;
  margin-top: -8rpx;
  border: 2rpx solid #FFF;
}

.card-main {
  flex: 1;
  padding-left: 16rpx;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.psy-tag {
  font-size: 20rpx;
  color: #B3A47D;
  background-color: #FFFAEA;
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
  font-weight: bold;
}

.psy-date {
  font-size: 22rpx;
  color: #D6C8A1;
  font-family: serif;
}

.psy-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 16rpx;
}

.psy-content {
  font-size: 26rpx;
  color: #8C7E52;
  line-height: 1.6;
  margin-bottom: 24rpx;
}

.psy-footer {
  font-size: 22rpx;
  color: #D9B341;
  border-top: 1rpx dashed #F7F0D5;
  padding-top: 16rpx;
  font-style: italic;
}

/* 底部标语 */
.bottom-slogan {
  text-align: center;
  margin-top: 80rpx;
  padding-bottom: 60rpx;
}
.bottom-slogan text {
  font-size: 26rpx;
  color: #D6C8A1;
  letter-spacing: 4rpx;
  font-weight: bold;
}
</style>