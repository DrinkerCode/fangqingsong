<template>
  <view class="health-page">
    <view class="content">
      <view class="status-panel">
        <view class="status-item" @tap="goToSignIn">
          <view class="circle-btn" :class="{ 'inactive': !isSigned }">
            <text class="btn-label">每日签到</text>
            <text class="btn-status">{{ isSigned ? '已完成' : '去打卡' }}</text>
          </view>
        </view>

        <view class="status-item" @tap="goToChangZheng">
          <view class="circle-btn" :class="{ 'inactive': steps < 10000 }">
            <text class="btn-label">步数进度</text>
            <text class="step-count">{{ steps }}</text>
          </view>
        </view>
      </view>

      <view class="blessing-card">
        <view class="card-header">
          <view class="title-wrap">
            <view class="title-dot"></view>
            <text class="card-title">许愿板</text>
          </view>
          <view class="total-days">
            累计许愿 <text class="highlight">{{ totalPrayDays }}</text> 天
          </view>
        </view>

        <view class="blessing-body">
          <view class="subtitle">今日心愿</view>
          
          <view v-if="todayWish" class="wish-display">
            <text class="wish-text">{{ todayWish }}</text>
            <view class="wish-decoration"></view>
          </view>
          
          <view v-else class="empty-wish">
            写下你的愿望，让美好发生
          </view>

          <view class="input-area">
            <textarea
              class="wish-textarea"
              placeholder="请输入您的许愿内容（最多50字）"
              placeholder-style="color: #D6C8A1"
              v-model="prayContent"
              maxlength="50"
            ></textarea>
            <view class="count-tag">{{ prayContent.length }}/50</view>
          </view>

          <button class="action-btn" @click="handlePray">
            投递心愿
          </button>
        </view>

        <view class="history-section">
          <view class="subtitle">许愿记录</view>
          <!-- 调试：显示记录条数（正式使用时删除） -->
          <!-- <view class="debug-tip">记录数：{{ blessingHistory.length }}</view> -->
          <view v-if="blessingHistory.length > 0" class="history-list">
            <view v-for="(item, index) in blessingHistory" :key="index" class="history-item">
              <view class="item-content">{{ item.content }}</view>
              <view class="item-time">{{ formatTime(item.createTime) }}</view>
            </view>
          </view>
          <view v-else class="empty-state">
            <view class="empty-icon-css"></view>
            <text class="empty-txt">暂无许愿记录</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { onShow } from '@dcloudio/uni-app';  // ✅ 修复 1：导入 onShow
import { navigate } from '../../utils/route';
import { signInApi, stepApi, blessingApi } from '@/utils/api';

const steps = ref(0);
const isSigned = ref(false);
const totalPrayDays = ref(0);
const prayContent = ref('');
const todayWish = ref('');
const hasBlessedToday = ref(false);
const blessingHistory = ref([]);

const goToSignIn = () => navigate.to('/pages/qiandao/qiandao');
const goToChangZheng = () => navigate.to('/pages/walking/walking');

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  const month = (date.getMonth() + 1).toString().padStart(2, '0');
  const day = date.getDate().toString().padStart(2, '0');
  const hours = date.getHours().toString().padStart(2, '0');
  const minutes = date.getMinutes().toString().padStart(2, '0');
  return `${month}-${day} ${hours}:${minutes}`;
};

// 从本地存储加载数据（快速展示）
const loadLocalData = () => {
  const today = new Date().toISOString().split('T')[0];
  
  const signInData = uni.getStorageSync('todaySignIn');
  if (signInData && signInData.date === today) {
    isSigned.value = signInData.isSigned;
  }
  
  const stepsData = uni.getStorageSync('todaySteps');
  if (stepsData && stepsData.date === today) {
    steps.value = stepsData.steps || 0;
  }
  
  const blessingData = uni.getStorageSync('todayBlessing');
  if (blessingData && blessingData.date === today) {
    hasBlessedToday.value = blessingData.hasBlessedToday;
    todayWish.value = blessingData.wish || '';
  }
};

// 加载用户数据（从服务器）
const loadUserData = async () => {
  try {
    const token = uni.getStorageSync('token');
    if (!token) return;
    
    // 获取今日签到状态
    try {
      const signInStatus = await signInApi.getTodayStatus();
      isSigned.value = signInStatus.isSigned || false;
      console.log('✓ 加载签到状态:', isSigned.value);
    } catch (e) {
      console.log('获取签到状态失败', e);
    }
    
    // 获取步数数据
    try {
      const today = new Date().toISOString().split('T')[0];
      const stepRecords = await stepApi.getStepRecords({ date: today });
      if (stepRecords && stepRecords.length > 0) {
        steps.value = stepRecords[0].steps || 0;
        console.log('✓ 加载步数:', steps.value);
      } else {
        steps.value = 5000;
      }
    } catch (e) {
      console.log('获取步数失败', e);
      steps.value = 5000;
    }
    
    // 获取许愿历史（同时用于累计天数和记录列表）
    try {
      const historyList = await blessingApi.getHistory();
      // ✅ 修复 2：创建新数组引用，确保响应式更新
      blessingHistory.value = [...historyList];
          
      // 计算不同天数的许愿（累计天数）
      const uniqueDates = new Set(historyList.map(item => {
        const date = new Date(item.createTime);
        return date.toISOString().split('T')[0];
      }));
      totalPrayDays.value = uniqueDates.size;
          
      console.log('✓ 加载许愿历史:', blessingHistory.value.length, '条记录');
      // 调试：打印第一条数据字段
      if (blessingHistory.value.length > 0) {
        console.log('示例记录字段:', blessingHistory.value[0]);
      }
    } catch (e) {
      console.log('获取许愿统计失败', e);
    }
    
    // 获取今日心愿
    try {
      const result = await blessingApi.getTodayStatus();
      todayWish.value = result.content;
      hasBlessedToday.value = true;
      console.log('✓ 加载今日心愿:', todayWish.value);
    } catch (e) {
      console.log('获取今日心愿失败', e);
    }
    
  } catch (error) {
    console.error('加载数据失败:', error);
  }
};

// 提交许愿
const handlePray = async () => {
  if (!prayContent.value.trim()) {
    uni.showToast({ title: '愿望还空着呢', icon: 'none' });
    return;
  }
  
  try {
    uni.showLoading({ title: '心愿投递中' });
      
    const token = uni.getStorageSync('token');
    if (!token) {
      uni.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
      
    await blessingApi.submitBlessing({ content: prayContent.value });
      
    uni.hideLoading();
    uni.showToast({ title: '许愿成功', icon: 'success' });
      
    // 更新今日心愿
    todayWish.value = prayContent.value;
    hasBlessedToday.value = true;
    totalPrayDays.value += 1;
      
    // ✅ 修复 3：同时更新许愿记录列表，新增一条到最前面
    const newRecord = {
      content: prayContent.value,
      createTime: new Date().toISOString()
    };
    blessingHistory.value = [newRecord, ...blessingHistory.value];
      
    // 清空输入框
    prayContent.value = '';
      
    // 保存到本地存储
    const blessingData = {
      date: new Date().toISOString().split('T')[0],
      wish: todayWish.value,
      hasBlessedToday: true
    };
    uni.setStorageSync('todayBlessing', blessingData);
      
    // 发送事件通知其他页面更新
    uni.$emit('blessingUpdated', { 
      hasBlessedToday: true, 
      todayWish: todayWish.value 
    });
      
    console.log('✓ 保存并同步许愿数据');
      
    // 延迟跳转摇一摇
    setTimeout(() => {
      uni.navigateTo({ url: '/pages/shake/shake' });
    }, 1500);
  } catch (error) {
    console.error('许愿失败:', error);
    uni.hideLoading();
    uni.showToast({ title: '许愿失败，请稍后重试', icon: 'none' });
  }
};

// 页面生命周期
onMounted(() => {
  loadUserData();
  
  // 监听其他页面的数据更新事件
  uni.$on('signInUpdated', (data) => {
    console.log('收到签到更新:', data);
    isSigned.value = data.isSigned;
  });
  
  uni.$on('stepsUpdated', (data) => {
    console.log('收到步数更新:', data);
    steps.value = data.steps;
  });
  
  uni.$on('blessingUpdated', (data) => {
    console.log('收到许愿更新:', data);
    hasBlessedToday.value = data.hasBlessedToday;
    if (data.todayWish) {
      todayWish.value = data.todayWish;
    }
  });
});

// ✅ 修复4：页面显示时刷新数据（从服务器重新获取，保证最新）
onShow(() => {
  loadLocalData();      // 先快速用本地缓存展示
  loadUserData();       // 再请求服务器更新（会覆盖本地数据）
});
</script>

<style scoped>
.health-page {
  background-color: #FFFDF5;
  min-height: 100vh;
}

.content {
  padding: 30rpx;
}

/* 状态按钮区 */
.status-panel {
  display: flex;
  justify-content: space-between;
  margin-bottom: 40rpx;
}

.circle-btn {
  width: 320rpx;
  height: 180rpx;
  background: #FFFFFF;
  border-radius: 40rpx;
  border: 1rpx solid #F7F0D5;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 30rpx rgba(230, 196, 94, 0.1);
  transition: all 0.3s ease;
}

.circle-btn.inactive {
  background: #FFFDF5;
  border: 1rpx dashed #D6C8A1;
}

.btn-label {
  font-size: 24rpx;
  color: #B3A47D;
  margin-bottom: 10rpx;
}

.btn-status, .step-count {
  font-size: 36rpx;
  font-weight: bold;
  color: #E6C45E;
}

/* 许愿板卡片 */
.blessing-card {
  background: #FFFFFF;
  border-radius: 50rpx;
  padding: 40rpx;
  border: 1rpx solid #F7F0D5;
  box-shadow: 0 15rpx 40rpx rgba(230, 196, 94, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40rpx;
}

.title-wrap {
  display: flex;
  align-items: center;
}

.title-dot {
  width: 12rpx;
  height: 30rpx;
  background: #E6C45E;
  border-radius: 6rpx;
  margin-right: 15rpx;
}

.card-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #5C5237;
}

.total-days {
  font-size: 24rpx;
  color: #B3A47D;
}

.highlight {
  color: #E6C45E;
  font-weight: bold;
  margin: 0 6rpx;
}

.subtitle {
  font-size: 28rpx;
  font-weight: bold;
  color: #8C7E52;
  margin-bottom: 20rpx;
}

/* 今日心愿展示区 */
.wish-display {
  background: #FFFDF5;
  padding: 30rpx;
  border-radius: 24rpx;
  border: 1rpx solid #F7F0D5;
  position: relative;
  margin-bottom: 30rpx;
}

.wish-text {
  font-size: 28rpx;
  color: #5C5237;
  line-height: 1.6;
}

.empty-wish {
  text-align: center;
  padding: 40rpx 0;
  color: #D6C8A1;
  font-size: 26rpx;
  background: #FFFDF5;
  border-radius: 24rpx;
  margin-bottom: 30rpx;
  border: 1rpx dashed #F7F0D5;
}

/* 输入框 */
.input-area {
  position: relative;
  margin-bottom: 30rpx;
}

.wish-textarea {
  width: 100%;
  height: 200rpx;
  background: #F9F9F9;
  border-radius: 30rpx;
  padding: 30rpx;
  box-sizing: border-box;
  font-size: 28rpx;
  color: #5C5237;
  border: 1rpx solid #F0E6CC;
}

.count-tag {
  position: absolute;
  bottom: 20rpx;
  right: 30rpx;
  font-size: 22rpx;
  color: #D6C8A1;
}

/* 按钮 */
.action-btn {
  background: #E6C45E;
  color: #FFFFFF;
  border-radius: 30rpx 10rpx 30rpx 10rpx;
  font-size: 32rpx;
  font-weight: bold;
  height: 100rpx;
  line-height: 100rpx;
  border: none;
  box-shadow: 0 10rpx 20rpx rgba(230, 196, 94, 0.2);
}

.action-btn:active {
  transform: scale(0.98);
}

/* 历史记录 */
.history-section {
  margin-top: 50rpx;
  border-top: 1rpx dashed #F7F0D5;
  padding-top: 40rpx;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.history-item {
  background: #FFFDF5;
  border-radius: 20rpx;
  padding: 20rpx;
  border: 1rpx solid #F7F0D5;
}

.item-content {
  font-size: 28rpx;
  color: #5C5237;
  margin-bottom: 10rpx;
  line-height: 1.4;
}

.item-time {
  font-size: 22rpx;
  color: #D6C8A1;
  text-align: right;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 0;
}

.empty-icon-css {
  width: 60rpx;
  height: 40rpx;
  border: 3rpx solid #D6C8A1;
  border-radius: 8rpx;
  position: relative;
  margin-bottom: 20rpx;
}

.empty-icon-css::after {
  content: '';
  position: absolute;
  top: 50%; left: 50%;
  transform: translate(-50%, -50%);
  width: 20rpx; height: 4rpx;
  background: #D6C8A1;
}

.empty-txt {
  font-size: 24rpx;
  color: #D6C8A1;
}
</style>