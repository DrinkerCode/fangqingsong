<template>
  <view class="period-selection-container">
    <text class="section-title">🏮 选择航海时代</text>
    <text class="section-subtitle">选择不同朝代体验独特的航海贸易</text>
    
    <scroll-view class="period-list" scroll-y>
      <view class="period-item" 
            v-for="period in periodList" 
            :key="period.id"
            @tap="$emit('select-period', period)">
        <view class="period-header">
          <text class="period-icon">{{ getPeriodIcon(period.id) }}</text>
          <text class="period-name">{{ period.name }}</text>
          <text class="period-time">{{ getPeriodTime(period.id) }}</text>
        </view>
        
        <view class="period-content">
          <text class="period-desc">{{ period.desc }}</text>
          
          <view class="period-trade">
            <view class="trade-item export">
              <text class="trade-label">主要出口：</text>
              <view class="goods-tags">
                <text class="goods-tag" v-for="(good, index) in period.exportGoods.slice(0, 3)" :key="index">
                  {{ good.name }}
                </text>
              </view>
            </view>
            
            <view class="trade-item import">
              <text class="trade-label">主要进口：</text>
              <view class="goods-tags">
                <text class="goods-tag" v-for="(good, index) in period.importGoods.slice(0, 3)" :key="index">
                  {{ good.name }}
                </text>
              </view>
            </view>
          </view>
        </view>
        
        <view class="period-footer">
          <text class="start-btn">开始航海 →</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
defineProps({
  periodList: {
    type: Array,
    required: true
  }
})

defineEmits(['select-period'])

const getPeriodIcon = (periodId) => {
  const icons = ['🏛️', '🎎', '🏯', '🏰', '🌐']
  return icons[periodId - 1] || '🏮'
}

const getPeriodTime = (periodId) => {
  const times = ['公元前221年-220年', '960年-1279年', '1271年-1368年', '1368年-1644年', '现代']
  return times[periodId - 1] || ''
}
</script>
<style scoped>
.period-selection-container {
  flex: 1;
  padding: 30rpx;
}

.section-title {
  font-size: 42rpx;
  font-weight: bold;
  color: #8B6B2D; /* 深金色 - 与背景形成良好对比 */
  display: block;
  text-align: center;
  margin-bottom: 10rpx;
}

.section-subtitle {
  font-size: 24rpx;
  color: rgba(102, 87, 49, 0.8); /* 柔和的金棕色 */
  display: block;
  text-align: center;
  margin-bottom: 40rpx;
}

.period-list {
  height: calc(100vh - 200rpx);
}

.period-item {
  background: rgba(255, 255, 255, 0.7); /* 半透明白色 - 保持卡片清晰度 */
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  border: 2rpx solid rgba(139, 107, 45, 0.2); /* 金色边框 */
  box-shadow: 0 8rpx 20rpx rgba(139, 107, 45, 0.08); /* 柔和金色阴影 */
  transition: all 0.3s;
}

.period-item:active {
  transform: scale(0.98);
  background: rgba(255, 255, 255, 0.85);
  border-color: #B8860B; /* 更深的金色 */
  box-shadow: 0 4rpx 10rpx rgba(139, 107, 45, 0.15);
}

.period-header {
  display: flex;
  align-items: center;
  margin-bottom: 25rpx;
}

.period-icon {
  font-size: 50rpx;
  margin-right: 20rpx;
  color: #8B6B2D; /* 深金色图标 */
}

.period-name {
  font-size: 36rpx;
  font-weight: bold;
  color: #8B4513; /* 深棕色 - 强调标题 */
  flex: 1;
}

.period-time {
  font-size: 22rpx;
  color: #8B6B2D; /* 深金色文字 */
  background: rgba(139, 107, 45, 0.12); /* 浅金色背景 */
  padding: 5rpx 15rpx;
  border-radius: 15rpx;
}

.period-content {
  margin-bottom: 25rpx;
}

.period-desc {
  font-size: 26rpx;
  line-height: 1.6;
  color: #5D4A20; /* 中棕色 - 良好的可读性 */
  margin-bottom: 20rpx;
  display: block;
}

.period-trade {
  display: flex;
  flex-direction: column;
  gap: 15rpx;
}

.trade-item {
  display: flex;
  align-items: flex-start;
  gap: 10rpx;
}

.trade-label {
  font-size: 24rpx;
  color: #8B6B2D; /* 深金色标签 */
  flex-shrink: 0;
  width: 120rpx;
}

.goods-tags {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
}

.goods-tag {
  font-size: 22rpx;
  padding: 5rpx 12rpx;
  border-radius: 8rpx;
  background: rgba(139, 107, 45, 0.15); /* 浅金色背景 */
  color: #5D4A20; /* 中棕色文字 */
}

.trade-item.export .goods-tag {
  background: rgba(139, 107, 45, 0.3); /* 更深的金色背景 */
  color: #5D4A20; /* 保持一致的深色文字 */
  border-left: 4rpx solid #8B6B2D; /* 金色边框增强 */
}

.trade-item.import .goods-tag {
  background: rgba(184, 134, 11, 0.25); /* 暗金色背景 */
  color: #5D4A20; /* 保持一致的深色文字 */
  border-left: 4rpx solid #B8860B; /* 深金色边框 */
}

.period-footer {
  text-align: center;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(139, 107, 45, 0.15); /* 金色分隔线 */
}

.start-btn {
  font-size: 28rpx;
  color: #8B4513; /* 深棕色文字 */
  font-weight: bold;
  padding: 10rpx 30rpx;
  border-radius: 25rpx;
  background: rgba(139, 107, 45, 0.18); /* 浅金色背景 */
  border: 2rpx solid rgba(139, 107, 45, 0.3); /* 金色边框 */
  display: inline-block;
  transition: all 0.3s;
}

.start-btn:active {
  background: rgba(139, 107, 45, 0.25);
  transform: scale(0.95);
}
</style>