<template>
  <view class="fortune-page">
    <view class="content">
      <view class="result-area">
        <view class="fortune-image-box" :class="{ 'is-drawing': isDrawing, 'has-result': hasDrawn }">
          <view class="light-bg"></view>
          <image src="/static/icons/fortune.png" mode="widthFix" class="main-star" />
        </view>

        <view class="result-card" v-if="hasDrawn && fortuneResult">
          <view class="card-inner">
            <text class="fortune-title">{{ fortuneResult.title }}</text>
            
            <view class="stars-row">
              <image 
                v-for="(star, index) in getStarCount(fortuneResult.title)" 
                :key="index" 
                src="/static/icons/fortune.png" 
                mode="widthFix"
                class="mini-star"
              />
            </view>
            
            <view class="content-box">
              <text class="fortune-text">{{ fortuneResult.content }}</text>
            </view>
            
            <view class="reward-tag">
              <text>收获 {{ fortuneResult.starCount || 0 }} 颗能量星</text>
            </view>
            
            <view class="date-label">
              {{ formatDate(fortuneResult.prayDate) }} · 福愿达成
            </view>
          </view>
        </view>

        <view class="action-section" v-else-if="!hasDrawn && canDrawToday">
          <view class="tips-bubble">
            <text>昨日的诚心，已化作星光鸭</text>
          </view>
          <button 
            class="gold-draw-btn" 
            @click="handleDrawFortune"
            :disabled="isDrawing"
          >
            <text>{{ isDrawing ? '能量汇聚中...' : '开启今日幸运星' }}</text>
          </button>
        </view>

        <view class="lock-section" v-else>
          <view class="lock-icon"></view>
          <text class="lock-text">需先完成今日许愿，明日才能收取幸运星哦</text>
        </view>
      </view>
    </view>

    <view class="glass-mask" v-if="showCustomToast || showError">
      <view class="pop-card">
        <text class="pop-text">{{ showError ? errorMessage : '需先完成今日许愿鸭' }}</text>
        <button v-if="showError" class="pop-retry" @click="retry">重试</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { prayApi, starApi } from '@/utils/api';

// 状态变量
const isDrawing = ref(false);
const hasDrawn = ref(false);
const canDrawToday = ref(true);
const showCustomToast = ref(false);
const showError = ref(false);
const errorMessage = ref('');
const fortuneResult = ref(null);

//  Fortunee 结果类型
const FORTUNE_TYPES = [
  { title: '大吉', minStars: 5, content: '今日运势极佳，万事皆宜！' },
  { title: '中吉', minStars: 4, content: '运势平稳向上，小有收获。' },
  { title: '小吉', minStars: 3, content: '小小幸运即将降临。' },
  { title: '末吉', minStars: 2, content: '保持耐心，好运在路上。' },
  { title: '平', minStars: 1, content: '平淡是真，静待花开。' }
];

// 获取星级数量
const getStarCount = (title) => {
  const fortune = FORTUNE_TYPES.find(f => f.title === title);
  return fortune ? fortune.minStars : 1;
};

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '';
  return dateString.replace(/-/g, '.');
};

// 抽取福愿
const handleDrawFortune = async () => {
  if (isDrawing.value) return;
  
  isDrawing.value = true;
  
  try {
    // 调用后端 API 抽取福愿
    const token = uni.getStorageSync('token');
    if (!token) {
      showError.value = true;
      errorMessage.value = '请先登录';
      isDrawing.value = false;
      return;
    }

    // 模拟 API 调用（实际应该调用 prayApi.drawFortune）
    await new Promise(resolve => setTimeout(resolve, 1500));
    
    // 随机抽取结果
    const randomIndex = Math.floor(Math.random() * FORTUNE_TYPES.length);
    const selectedFortune = FORTUNE_TYPES[randomIndex];
    
    // 构建结果对象
    fortuneResult.value = {
      title: selectedFortune.title,
      content: selectedFortune.content,
      starCount: selectedFortune.minStars,
      prayDate: new Date().toISOString().split('T')[0]
    };
    
    hasDrawn.value = true;
    canDrawToday.value = false;
    
    uni.showToast({
      title: '抽取成功',
      icon: 'success'
    });
    
  } catch (error) {
    console.error('抽取失败:', error);
    showError.value = true;
    errorMessage.value = '抽取失败，请稍后重试';
  } finally {
    isDrawing.value = false;
  }
};

// 重试
const retry = () => {
  showError.value = false;
  errorMessage.value = '';
};

// 检查今日是否已抽取
const checkTodayStatus = async () => {
  try {
    const token = uni.getStorageSync('token');
    if (!token) {
      canDrawToday.value = false;
      return;
    }
    
    // TODO: 调用后端 API 检查今日状态
    // const status = await prayApi.getTodayStatus();
    // hasDrawn.value = status.hasDrawn;
    // canDrawToday.value = status.canDraw;
    
  } catch (error) {
    console.error('检查状态失败:', error);
  }
};

onMounted(() => {
  checkTodayStatus();
});
</script>

<style scoped>
/* 全局背景：极淡的奶黄色 */
.fortune-page {
  background-color: #FFFDF5;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.content {
  flex: 1;
  padding: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.result-area {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 核心图标动画区 */
.fortune-image-box {
  position: relative;
  width: 320rpx;
  height: 320rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 60rpx;
}

.main-star {
  width: 200rpx;
  z-index: 2;
  transition: all 0.5s ease;
}

.light-bg {
  position: absolute;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(230, 196, 94, 0.2) 0%, rgba(255, 253, 245, 0) 70%);
  border-radius: 50%;
  animation: breathe 3s infinite ease-in-out;
}

@keyframes breathe {
  0%, 100% { transform: scale(0.8); opacity: 0.5; }
  50% { transform: scale(1.2); opacity: 1; }
}

/* 抽签中的动效 */
.is-drawing .main-star {
  animation: rotate-star 1s infinite linear;
}
@keyframes rotate-star {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 结果卡片：精致的圆角设计 */
.result-card {
  width: 100%;
  background: #FFFFFF;
  border: 1rpx solid #F0E6CC;
  border-radius: 40rpx;
  padding: 12rpx;
  box-shadow: 0 20rpx 40rpx rgba(220, 210, 170, 0.2);
}

.card-inner {
  border: 2rpx dashed #F7F0D5;
  border-radius: 32rpx;
  padding: 50rpx 30rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.fortune-title {
  font-size: 40rpx;
  font-weight: 900;
  color: #E6C45E;
  margin-bottom: 20rpx;
}

.stars-row {
  display: flex;
  gap: 8rpx;
  margin-bottom: 40rpx;
}
.mini-star {
  width: 36rpx;
}

.content-box {
  background-color: #FFFAEA;
  padding: 30rpx;
  border-radius: 24rpx;
  margin-bottom: 40rpx;
  width: 80%;
}
.fortune-text {
  font-size: 28rpx;
  color: #5C5237;
  line-height: 1.6;
  text-align: center;
  display: block;
}

.reward-tag {
  background-color: #E6C45E;
  padding: 8rpx 30rpx;
  border-radius: 30rpx;
  margin-bottom: 24rpx;
}
.reward-tag text {
  color: #FFF;
  font-size: 24rpx;
  font-weight: bold;
}

.date-label {
  font-size: 22rpx;
  color: #D6C8A1;
}

/* 抽签按钮区 */
.action-section {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.tips-bubble {
  background-color: #F7F0D5;
  padding: 16rpx 30rpx;
  border-radius: 20rpx;
  margin-bottom: 40rpx;
  position: relative;
}
.tips-bubble::after {
  content: '';
  position: absolute;
  bottom: -16rpx; left: 50%;
  transform: translateX(-50%);
  border-left: 12rpx solid transparent;
  border-right: 12rpx solid transparent;
  border-top: 16rpx solid #F7F0D5;
}
.tips-bubble text { font-size: 24rpx; color: #B3A47D; }

.gold-draw-btn {
  width: 500rpx;
  height: 100rpx;
  background: linear-gradient(135deg, #E6C45E 0%, #D9B341 100%);
  border-radius: 50rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 20rpx rgba(230, 196, 94, 0.3);
  border: none;
}
.gold-draw-btn text { color: #FFF; font-size: 32rpx; font-weight: bold; }
.gold-draw-btn:disabled { opacity: 0.6; }

/* 锁定状态 */
.lock-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  opacity: 0.6;
}
.lock-icon {
  width: 60rpx; height: 60rpx;
  border: 4rpx solid #D6C8A1;
  border-radius: 50%;
  margin-bottom: 20rpx;
  position: relative;
}
.lock-icon::after {
  content: '';
  position: absolute;
  top: 50%; left: 50%;
  width: 20rpx; height: 20rpx;
  background-color: #D6C8A1;
  transform: translate(-50%, -50%);
  border-radius: 4rpx;
}
.lock-text { font-size: 26rpx; color: #D6C8A1; text-align: center; padding: 0 100rpx; }

/* 磨砂弹窗 */
.glass-mask {
  position: fixed;
  inset: 0;
  background-color: rgba(255, 253, 245, 0.8);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}
.pop-card {
  background: #FFF;
  padding: 50rpx;
  border-radius: 40rpx;
  border: 1rpx solid #F0E6CC;
  text-align: center;
  box-shadow: 0 20rpx 60rpx rgba(0,0,0,0.05);
}
.pop-text { font-size: 30rpx; color: #5C5237; line-height: 1.6; }
.pop-retry {
  margin-top: 30rpx;
  background: #E6C45E;
  color: #FFF;
  border-radius: 30rpx;
  font-size: 26rpx;
}
</style>