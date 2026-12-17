<template>
  <view class="modal-overlay">
    <view class="cabin-modal">
      <view class="modal-header">
        <text class="modal-title">🛳️ 我的船舱</text>
        <view class="modal-close" @tap="$emit('close')">✕</view>
      </view>
      
      <!-- 只保留商品数量统计 -->
      <view class="cabin-stats">
        <view class="stat-item">
          <text class="stat-label">商品数量</text>
          <text class="stat-value">{{ cabinGoods.length }}/{{ maxCapacity }}</text>
        </view>
      </view>
      
      <scroll-view class="cabin-list" scroll-y>
        <view v-if="cabinGoods.length === 0" class="empty-cabin">
          <text class="empty-icon">📦</text>
          <text class="empty-text">船舱空空如也</text>
          <text class="empty-tip">快去购买商品吧！</text>
        </view>
        
        <view class="cabin-item" v-for="(good, index) in cabinGoods" :key="index">
          <view class="goods-header">
            <!-- 保留商品图片 -->
            <image class="goods-img" :src="good.imgUrl || '/static/images/default-goods.jpg'" mode="aspectFill"></image>
            <view class="goods-basic-info">
              <!-- 保留商品名称 -->
              <text class="goods-name">{{ good.name }}</text>
              <!-- 保留商品分类 -->
              <text class="goods-category">{{ good.category }}</text>
              <view class="goods-meta">
                <!-- 保留基础元信息 -->
                <text class="meta-item">{{ good.period }}</text>
                <text class="meta-item">{{ good.voyageType }}</text>
              </view>
            </view>
          </view>
          
          <view class="goods-details">
            <!-- 保留获得信息 -->
            <text class="purchase-info">获得于：{{ good.purchaseLocation }} · {{ good.purchaseTime }}</text>
            <text class="goods-transfer">{{ good.transfer }}</text>
          </view>
          
          <!-- 保留出售按钮（仅保留功能，移除价格相关） -->
          <view class="goods-actions">
            <button class="sell-btn" @tap="handleSell(index)">出售该商品</button>
          </view>
        </view>
      </scroll-view>
      
      <view class="cabin-footer">
        <button class="close-btn" @tap="$emit('close')">关闭</button>
      </view>
    </view>
  </view>
</template>

<script setup>
// 移除利润相关的computed计算属性
const props = defineProps({
  cabinGoods: {
    type: Array,
    default: () => []
  },
  // 移除totalValue属性（利润相关）
  maxCapacity: {
    type: Number,
    default: 20
  }
})

const emit = defineEmits(['sell', 'close'])

// 保留出售功能，但移除利润计算逻辑
const handleSell = (index) => {
  emit('sell', index)
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 96vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.6); 
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 2vw;
}

.cabin-modal {
  width: 100%;
  height: 85vh;
  background: linear-gradient(135deg, #f2e6d0, #f8e7b8); 
  border-radius: 25rpx;
  display: flex;
  flex-direction: column;
  border: 3rpx solid rgba(139, 107, 45, 0.4); 
  box-shadow: 0 20rpx 60rpx rgba(139, 107, 45, 0.3); 
}

.modal-header {
  padding: 30rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1rpx solid rgba(139, 107, 45, 0.2);
}

.modal-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #8B4513; 
}

.modal-close {
  font-size: 36rpx;
  padding: 10rpx 20rpx;
  color: #5D4A20; 
  background: rgba(139, 107, 45, 0.1);
  border-radius: 50%;
  transition: all 0.2s;
}

.modal-close:active {
  background: rgba(139, 107, 45, 0.2);
  transform: scale(0.9);
}

/* 调整统计区域布局（仅保留一个统计项） */
.cabin-stats {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20rpx;
  padding: 20rpx 30rpx;
  background: rgba(139, 107, 45, 0.08);
  border-bottom: 1rpx solid rgba(139, 107, 45, 0.15);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.stat-label {
  font-size: 22rpx;
  color: #8B6B2D; 
  margin-bottom: 5rpx;
}

.stat-value {
  font-size: 26rpx;
  font-weight: bold;
  color: #8B4513; 
}

.cabin-list {
  flex: 1;
  width: 96%;
  padding: 2vw;
  overflow-y: auto;
}

.empty-cabin {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 20rpx;
}

.empty-icon {
  font-size: 100rpx;
  color: rgba(139, 107, 45, 0.2); 
}

.empty-text {
  font-size: 32rpx;
  color: #8B6B2D;
}

.empty-tip {
  font-size: 24rpx;
  color: rgba(139, 107, 45, 0.6); 
}

.cabin-item {
  background: rgba(255, 255, 255, 0.7);
  border-radius: 15rpx;
  margin-bottom: 25rpx;
  border: 1rpx solid rgba(139, 107, 45, 0.2); 
  box-shadow: 0 8rpx 20rpx rgba(139, 107, 45, 0.1);
  overflow: hidden;
  transition: all 0.3s;
}

.cabin-item:active {
  transform: scale(0.99);
  box-shadow: 0 4rpx 10rpx rgba(139, 107, 45, 0.15);
}

.goods-header {
  display: flex;
  padding: 20rpx;
  background: rgba(139, 107, 45, 0.05); 
}

.goods-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 10rpx;
  margin-right: 20rpx;
  flex-shrink: 0;
  border: 2rpx solid rgba(139, 107, 45, 0.3); 
  background: linear-gradient(135deg, #f8e7b8, #f2e6d0); 
}

.goods-basic-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.goods-name {
  font-size: 28rpx;
  font-weight: bold;
  color: #8B4513;
  margin-bottom: 5rpx;
}

.goods-category {
  font-size: 22rpx;
  color: #8B6B2D; 
  background: rgba(184, 134, 11, 0.15); 
  padding: 3rpx 10rpx;
  border-radius: 6rpx;
  align-self: flex-start;
  margin-bottom: 10rpx;
  border: 1rpx solid rgba(184, 134, 11, 0.2);
}

.goods-meta {
  display: flex;
  gap: 10rpx;
}

.meta-item {
  font-size: 20rpx;
  color: #5D4A20;
  background: rgba(139, 107, 45, 0.1);
  padding: 3rpx 8rpx;
  border-radius: 6rpx;
  border: 1rpx solid rgba(139, 107, 45, 0.15);
}

/* 移除价格相关样式 */
.goods-details {
  padding: 15rpx 20rpx;
  border-bottom: 1rpx solid rgba(139, 107, 45, 0.1);
}

.purchase-info {
  font-size: 22rpx;
  color: rgba(93, 74, 32, 0.8); 
  display: block;
  margin-bottom: 10rpx;
}

.goods-transfer {
  font-size: 22rpx;
  color: #5D4A20; 
  display: block;
  background: rgba(139, 107, 45, 0.08); 
  padding: 8rpx 12rpx;
  border-radius: 6rpx;
  border: 1rpx solid rgba(139, 107, 45, 0.1);
}

.goods-actions {
  padding: 15rpx 20rpx;
  display: flex;
  justify-content: center;
}

.sell-btn {
  background: linear-gradient(135deg, #B8860B, #8B6B2D); 
  color: white; 
  border: none;
  border-radius: 15rpx;
  padding: 15rpx 30rpx;
  font-size: 26rpx;
  font-weight: bold;
  transition: all 0.2s;
  box-shadow: 0 6rpx 15rpx rgba(139, 107, 45, 0.25);
  border: 1rpx solid rgba(184, 134, 11, 0.3);
}

.sell-btn:active {
  transform: scale(0.95);
  background: linear-gradient(135deg, #A6780A, #7A5C26); 
  box-shadow: 0 3rpx 8rpx rgba(139, 107, 45, 0.2);
}

.cabin-footer {
  padding: 20rpx 30rpx;
  border-top: 1rpx solid rgba(139, 107, 45, 0.15);
}

.close-btn {
  width: 100%;
  background: rgba(139, 107, 45, 0.12); 
  color: #5D4A20;
  border: 1rpx solid rgba(139, 107, 45, 0.25); 
  border-radius: 15rpx;
  padding: 20rpx;
  font-size: 28rpx;
  transition: all 0.2s;
  font-weight: bold;
}

.close-btn:active {
  background: rgba(139, 107, 45, 0.2);
  transform: scale(0.98);
}
</style>