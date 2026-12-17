<template>
  <view class="page-container">
    <view class="header">
      <text class="header-title">步数转换鸭</text>
    </view>

    <view class="main-content">
      <view class="calculator-card">
        <view class="card-indicator"></view>
        <view class="convert-row">
          <view class="input-group">
            <text class="label">步数 (Steps)</text>
            <view class="input-wrapper">
              <input 
                type="number" 
                v-model="steps" 
                placeholder="0" 
                placeholder-class="p-color"
                class="main-input"
                @input="calculateFromSteps"
              />
            </view>
          </view>

          <view class="transfer-icon">
            <view class="line"></view>
            <view class="dot"></view>
            <view class="line"></view>
          </view>

          <view class="input-group">
            <text class="label">大卡 (kcal)</text>
            <view class="input-wrapper">
              <input 
                type="number" 
                v-model="calories" 
                placeholder="0.00" 
                placeholder-class="p-color"
                class="main-input"
                @input="calculateFromCalories"
              />
            </view>
          </view>
        </view>
        <text class="formula-tips">计算基准：1 步 ≈ 0.04 大卡</text>
      </view>

      <view class="food-section">
        <view class="section-head">
          <view class="title-decorator"></view>
          <text class="section-title">消耗参考</text>
        </view>
        
        <view class="food-grid">
          <view class="food-card" v-for="(item, index) in foodList" :key="index">
            <view class="food-info">
              <text class="food-name">{{ item.name }}</text>
              <view class="food-stats">
                <text class="stat-kcal">{{ item.kcal }} kcal</text>
                <text class="stat-steps">需走 {{ item.steps }} 步</text>
              </view>
            </view>
            <view class="food-rank-dot" :style="{ backgroundColor: item.color }"></view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      steps: '',
      calories: '',
      foodList: [
        { name: '中等苹果', kcal: 80, steps: 1600, color: '#E6C45E' },
        { name: '一根香蕉', kcal: 105, steps: 2100, color: '#D9B341' },
        { name: '一颗橙子', kcal: 60, steps: 1200, color: '#F7F0D5' },
        { name: '水煮蛋', kcal: 70, steps: 1400, color: '#E6C45E' },
        { name: '无糖酸奶', kcal: 70, steps: 1400, color: '#B3A47D' },
        { name: '小黄瓜', kcal: 20, steps: 400, color: '#A0BDBB' }
      ]
    };
  },
  // 页面显示时加载数据
  onShow() {
    this.loadTodayData();
  },
  methods: {
    // 从本地存储加载今日步数和卡路里
    loadTodayData() {
      const stepsData = uni.getStorageSync('todaySteps');
      const today = new Date().toISOString().split('T')[0];
      
      if (stepsData && stepsData.date === today) {
        // 有今日步数数据
        this.steps = stepsData.steps.toString();
        this.calories = (stepsData.steps * 0.04).toFixed(2);
        console.log('✓ 从本地加载今日步数:', this.steps);
      } else {
        // 没有数据，清空
        this.steps = '';
        this.calories = '';
        console.log('没有今日步数数据');
      }
    },
    calculateFromSteps() {
      if (this.steps) {
        this.calories = (parseFloat(this.steps) * 0.04).toFixed(2);
        // 同步保存到本地存储
        this.saveToLocalStorage();
      } else {
        this.calories = '';
      }
    },
    calculateFromCalories() {
      if (this.calories) {
        this.steps = Math.round(parseFloat(this.calories) / 0.04);
        // 同步保存到本地存储
        this.saveToLocalStorage();
      } else {
        this.steps = '';
      }
    },
    // 保存到本地存储（和首页同步）
    saveToLocalStorage() {
      const today = new Date().toISOString().split('T')[0];
      const stepsData = {
        date: today,
        steps: parseInt(this.steps) || 0
      };
      uni.setStorageSync('todaySteps', stepsData);
      console.log('✓ 步数数据已同步到本地存储:', stepsData);
    }
  }
};
</script>

<style scoped>
/* 全局背景 */
.page-container {
  min-height: 100vh;
  background-color: #FFFDF5;
  color: #5C5237;
}

/* 导航栏 */
.header {
  background-color: #E6C45E;
  padding: 40rpx 20rpx 30rpx;
  text-align: center;
  box-shadow: 0 4rpx 10rpx rgba(230, 196, 94, 0.1);
}
.header-title {
  color: #FFF;
  font-size: 34rpx;
  font-weight: 900;
}

.main-content {
  padding: 30rpx;
}

/* 转换器卡片 */
.calculator-card {
  background-color: #FFF;
  border-radius: 40rpx;
  padding: 40rpx;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 10rpx 30rpx rgba(220, 210, 170, 0.2);
  margin-bottom: 50rpx;
  position: relative;
  overflow: hidden;
}
.card-indicator {
  position: absolute;
  top: 0; left: 0; width: 100%; height: 8rpx;
  background: linear-gradient(90deg, #E6C45E, #F7F0D5);
}

.convert-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.input-group {
  flex: 1;
}
.label {
  font-size: 22rpx;
  color: #B3A47D;
  margin-bottom: 12rpx;
  display: block;
}
.input-wrapper {
  background-color: #FFFDF5;
  border-radius: 20rpx;
  padding: 20rpx;
  border: 2rpx solid #F7F0D5;
}
.main-input {
  font-size: 36rpx;
  font-weight: 900;
  color: #D9B341;
  text-align: center;
}
.p-color { color: #E8E0C5; }

.transfer-icon {
  padding: 0 20rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.transfer-icon .line { width: 2rpx; height: 20rpx; background-color: #F0E6CC; }
.transfer-icon .dot { 
  width: 10rpx; height: 10rpx; 
  background-color: #E6C45E; 
  border-radius: 50%;
  margin: 10rpx 0;
}

.formula-tips {
  display: block;
  text-align: center;
  margin-top: 30rpx;
  font-size: 20rpx;
  color: #D6C8A1;
}

/* 食物对照表 */
.section-head {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
}
.title-decorator {
  width: 8rpx; height: 32rpx;
  background-color: #E6C45E;
  border-radius: 4rpx;
  margin-right: 16rpx;
}
.section-title {
  font-size: 30rpx;
  font-weight: bold;
}

.food-grid {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}
.food-card {
  background-color: #FFF;
  border-radius: 30rpx;
  padding: 30rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1rpx solid #F0E6CC;
}
.food-name {
  font-size: 28rpx;
  font-weight: bold;
  margin-bottom: 8rpx;
  display: block;
}
.stat-kcal {
  font-size: 24rpx;
  color: #E6C45E;
  font-weight: bold;
  margin-right: 20rpx;
}
.stat-steps {
  font-size: 24rpx;
  color: #B3A47D;
}
.food-rank-dot {
  width: 16rpx; height: 16rpx;
  border-radius: 50%;
}
</style>