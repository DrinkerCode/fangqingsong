<template>
  <view class="container">
    <view class="custom-navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="nav-content">
        <text class="nav-title">漫步长征</text>
      </view>
    </view>

    <view class="stats-card">
      <view class="stat-main">
        <view class="stat-item">
          <text class="stat-label">当前进度</text>
          <text class="stat-value">{{ progress }}%</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-label">已走步数</text>
          <text class="stat-value">{{ currentSteps }}</text>
        </view>
      </view>
      <view class="progress-bar-container">
        <view class="progress-fill" :style="{ width: progress + '%' }"></view>
      </view>
      <view v-if="isRunning" class="timer-tag">
        <text class="timer-icon">⏳</text>
        <text>{{ remainingTime }}</text>
      </view>
    </view>

    <scroll-view scroll-y class="route-scroll" :scroll-with-animation="true">
      <view class="route-container">
        <view class="path-line"></view>
        
        <view 
          v-for="(cell, index) in fullRoute" 
          :key="index"
          class="node-wrapper"
          :class="[index % 2 === 0 ? 'node-left' : 'node-right']"
          @click="selectGridCell(cell.name)"
        >
          <view 
            class="route-node"
            :class="{ 
              'node-active': currentRouteName === cell.name,
              'node-passed': isNodePassed(index)
            }"
          >
            <view class="node-content">
              <text class="node-name">{{ cell.name }}</text>
              <view v-if="index === 0" class="badge start-badge">
                <text class="badge-text">起点</text>
              </view>
              <view v-if="index === fullRoute.length - 1" class="badge end-badge">
                <text class="badge-text">终点</text>
              </view>
            </view>
            <view class="node-shadow"></view>
            <view v-if="currentRouteName === cell.name" class="current-pointer">
              <view class="pointer-dot"></view>
            </view>
          </view>
        </view>
      </view>
      <view class="scroll-footer"></view>
    </scroll-view>

    <view class="control-panel">
      <view class="panel-header">
        <view class="location-info">
          <text class="current-city">{{ currentRouteName }}</text>
          <text class="city-distance">距离下一站：{{ sectionDistance }} km</text>
        </view>
        <button class="detail-link" @click="showDetail = true">路段故事 ></button>
      </view>

      <view class="action-area">
        <button v-if="!isRunning" class="main-btn start-btn" @click="startWalking">开始今日漫步</button>
        <button v-else class="main-btn stop-btn" @click="stopWalking">结束漫步</button>
      </view>
    </view>

    <view class="modal-mask" v-if="showDetail" @click="showDetail = false">
      <view class="modal-card" @click.stop>
        <view class="modal-header">
          <text class="modal-title">{{ currentRouteName }}</text>
          <view class="modal-close" @click="showDetail = false">×</view>
        </view>
        <scroll-view scroll-y class="modal-body" style="max-height: 600rpx;">
          <view class="history-item">
            <text class="h-label">历史会议</text>
            <text class="h-text">{{ locationDetail.meetings }}</text>
          </view>
          <view class="history-item">
            <text class="h-label">英勇战役</text>
            <text class="h-text">{{ locationDetail.battles }}</text>
          </view>
          <view class="history-item">
            <text class="h-label">重要人物</text>
            <text class="h-text">{{ locationDetail.people }}</text>
          </view>
        </scroll-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { onShow } from '@dcloudio/uni-app';  // 导入 onShow

const statusBarHeight = ref(20);
const currentRouteName = ref('江西瑞金');
const sectionDistance = ref(120);
const isRunning = ref(false);
const progress = ref(0);
const currentSteps = ref(0);
const remainingTime = ref('00:00:00');
const showDetail = ref(false);

// 路线数组：索引 0 是起点，最后一位是终点
const fullRoute = [
  { name: '江西瑞金' }, { name: '血战湘江' }, { name: '遵义会议' }, 
  { name: '四渡赤水' }, { name: '巧渡金沙江' }, { name: '强渡大渡河' }, 
  { name: '飞夺泸定桥' }, { name: '爬雪山' }, { name: '懋功会师' }, 
  { name: '过草地' }, { name: '激战腊子口' }, { name: '会宁大会师' }, 
  { name: '延安吴起镇' }
];

const locationDetails = {
  '江西瑞金': { meetings: '中华苏维埃第一次全国代表大会', battles: '反“围剿”战争', people: '毛泽东、朱德' },
  '遵义会议': { meetings: '遵义会议', battles: '娄山关大捷', people: '毛泽东、周恩来' },
  '飞夺泸定桥': { meetings: '无', battles: '飞夺泸定桥', people: '红四团二十二勇士' },
  '延安吴起镇': { meetings: '吴起镇会议', battles: '切尾巴战役', people: '毛泽东、彭德怀' }
};

const locationDetail = computed(() => locationDetails[currentRouteName.value] || { meetings: '资料整理中', battles: '资料整理中', people: '革命英雄' });

// 判定逻辑：索引小于当前选中项的索引，即为“已走过”
const isNodePassed = (index) => {
  const currentIndex = fullRoute.findIndex(item => item.name === currentRouteName.value);
  return index < currentIndex;
};

// 加载今日步数
const loadTodaySteps = () => {
  const stepsData = uni.getStorageSync('todaySteps');
  if (stepsData && stepsData.date === new Date().toISOString().split('T')[0]) {
    currentSteps.value = stepsData.steps || 0;
    progress.value = Math.min((currentSteps.value / 10000) * 100, 100);
    console.log('✓ 加载步数:', currentSteps.value);
  }
};

onMounted(() => {
  try {
    const info = uni.getSystemInfoSync();
    statusBarHeight.value = info.statusBarHeight || 20;
  } catch (e) {
    statusBarHeight.value = 20;
  }
  
  // 加载今日步数
  loadTodaySteps();
});

// 页面显示时刷新（用于从 qifu 返回时）
onShow(() => {
  loadTodaySteps();
});

const selectGridCell = (name) => {
  if (isRunning.value) return;
  currentRouteName.value = name;
  sectionDistance.value = Math.floor(Math.random() * 300) + 50;
};

let timer = null;
const startWalking = () => {
  isRunning.value = true;
  let s = 3600; 
  timer = setInterval(() => {
    s--;
    currentSteps.value += Math.floor(Math.random() * 5) + 1;
    progress.value = Math.min(Math.floor((currentSteps.value / 10000) * 100), 100);
    
    const h = Math.floor(s / 3600).toString().padStart(2, '0');
    const m = Math.floor((s % 3600) / 60).toString().padStart(2, '0');
    const sec = (s % 60).toString().padStart(2, '0');
    remainingTime.value = `${h}:${m}:${sec}`;
    if (s <= 0) stopWalking();
  }, 1000);
};

const stopWalking = () => {
  clearInterval(timer);
  isRunning.value = false;
  
  // 保存步数到本地存储
  const stepsData = {
    date: new Date().toISOString().split('T')[0],
    steps: currentSteps.value,
    updateTime: new Date().toLocaleTimeString()
  };
  uni.setStorageSync('todaySteps', stepsData);
  
  // 发送事件通知其他页面更新
  uni.$emit('stepsUpdated', { steps: currentSteps.value });
  
  console.log('✓ 保存并同步步数:', currentSteps.value);
};

onUnmounted(() => clearInterval(timer));
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #FFFDF9;
  display: flex;
  flex-direction: column;
}

.custom-navbar { background: linear-gradient(180deg, #E6C45E, #EDD182); }
.nav-content { height: 88rpx; display: flex; align-items: center; justify-content: center; }
.nav-title { color: #FFFFFF; font-size: 36rpx; font-weight: 900; letter-spacing: 4rpx; }

.stats-card {
  margin: 30rpx 40rpx;
  background: #FFFFFF;
  border-radius: 40rpx;
  padding: 40rpx;
  border: 4rpx solid #FDF5E6;
  box-shadow: 0 12rpx 0 #F7F0D5;
  position: relative;
  z-index: 10;
}
.stat-main { display: flex; justify-content: space-around; margin-bottom: 30rpx; }
.stat-item { text-align: center; }
.stat-label { font-size: 24rpx; color: #B3A47D; display: block; }
.stat-value { font-size: 44rpx; font-weight: 900; color: #5C5237; }
.stat-divider { width: 2rpx; height: 60rpx; background: #FDF5E6; align-self: center; }

.progress-bar-container { height: 20rpx; background: #FDF5E6; border-radius: 10rpx; overflow: hidden; }
.progress-fill { height: 100%; background: linear-gradient(90deg, #E6C45E, #EDD182); transition: width 0.3s; }
.timer-tag {
  position: absolute; top: -20rpx; right: 40rpx;
  background: #5C5237; color: #fff; font-size: 22rpx; padding: 8rpx 20rpx; border-radius: 30rpx;
}

.route-scroll { flex: 1; padding: 40rpx 0; }
.route-container { position: relative; width: 100%; display: flex; flex-direction: column; }
.path-line {
  position: absolute; top: 0; bottom: 0; left: 50%;
  width: 4rpx; border-left: 4rpx dashed #EDD182; transform: translateX(-50%); z-index: 0;
}

.node-wrapper { width: 100%; display: flex; margin-bottom: 100rpx; z-index: 1; }
.node-left { justify-content: flex-start; padding-left: 15%; }
.node-right { justify-content: flex-end; padding-right: 15%; }

.route-node { width: 260rpx; height: 110rpx; position: relative; }
.node-content {
  width: 100%; height: 100%; background: #FFFFFF; border: 4rpx solid #FDF5E6;
  border-radius: 30rpx; display: flex; align-items: center; justify-content: center; position: relative; z-index: 2;
}
.node-shadow {
  position: absolute; bottom: -8rpx; left: 0; right: 0; height: 100%;
  background: #F7F0D5; border-radius: 30rpx; z-index: 1;
}
.node-name { font-size: 28rpx; font-weight: bold; color: #5C5237; }

/* 状态样式 */
.node-active .node-content { border-color: #E6C45E; background: #FFFDF0; transform: scale(1.05); }
.node-active .node-name { color: #E6C45E; }
.node-passed .node-content { background: #FAFAFA; border-color: #F0F0F0; }
.node-passed .node-name { color: #D6C8A1; }

/* 标记样式 */
.badge { position: absolute; top: -18rpx; right: -18rpx; padding: 4rpx 14rpx; border-radius: 12rpx; }
.start-badge { background: #9DBE95; }
.end-badge { background: #D6A085; }
.badge-text { color: #fff; font-size: 20rpx; font-weight: bold; }

.current-pointer { position: absolute; left: 50%; top: -40rpx; transform: translateX(-50%); }
.pointer-dot {
  width: 28rpx; height: 28rpx; background: #E6C45E; border: 4rpx solid #fff;
  border-radius: 50%; box-shadow: 0 0 15rpx rgba(230,196,94,0.6);
}

.scroll-footer { height: 400rpx; }

/* 底部面板 */
.control-panel {
  position: fixed; bottom: 0; left: 0; right: 0; background: #FFFFFF;
  padding: 40rpx 40rpx calc(40rpx + env(safe-area-inset-bottom));
  border-radius: 60rpx 60rpx 0 0; border-top: 8rpx solid #FDF5E6;
  box-shadow: 0 -10rpx 30rpx rgba(0,0,0,0.05); z-index: 20;
}
.panel-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 40rpx; }
.current-city { font-size: 40rpx; font-weight: 900; color: #5C5237; }
.city-distance { font-size: 24rpx; color: #B3A47D; display: block; margin-top: 5rpx; }
.detail-link { background: none; font-size: 26rpx; color: #E6C45E; padding: 0; margin: 0; }
.detail-link::after { border: none; }

.action-area { display: flex; gap: 20rpx; }
.main-btn { flex: 1; height: 100rpx; line-height: 100rpx; border-radius: 50rpx; font-weight: 900; font-size: 32rpx; }
.start-btn { background: linear-gradient(90deg, #E6C45E, #EDD182); color: #fff; box-shadow: 0 8rpx 20rpx rgba(230, 196, 94, 0.3); }
.stop-btn { background: #F5F5F5; color: #B3A47D; }

/* 弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(92, 82, 55, 0.4); z-index: 1000;
  display: flex; align-items: center; justify-content: center;
}
.modal-card { width: 85%; background: #fff; border-radius: 50rpx; padding: 50rpx; border: 8rpx solid #FFFDF9; }
.modal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 40rpx; }
.modal-title { font-size: 40rpx; font-weight: 900; color: #5C5237; }
.modal-close { font-size: 50rpx; color: #B3A47D; padding: 10rpx; }
.history-item { margin-bottom: 30rpx; }
.h-label { font-size: 22rpx; color: #B3A47D; display: block; margin-bottom: 8rpx; }
.h-text { font-size: 28rpx; color: #5C5237; line-height: 1.6; }
</style>