<template>
  <view class="coupons-page">
    <view class="navbar">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">校园优惠券</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content">
      <view class="top-info">
        <view class="info-line"></view>
        <text>领券下单更实惠鸭</text>
      </view>

      <view class="coupons-list">
        <view 
          class="coupon-card" 
          v-for="(coupon, index) in couponsList" 
          :key="coupon.id"
          :class="{ 'is-disabled': coupon.status === 0 }"
        >
          <view class="coupon-main">
            <view class="value-box">
              <text class="value-text">{{ coupon.value }}</text>
            </view>
            <view class="name-box">
              <text class="coupon-name">{{ coupon.name }}</text>
              <text class="coupon-type">类型：{{ coupon.type }}</text>
            </view>
          </view>
          
          <view class="coupon-side">
            <view class="side-content">
              <text class="expire-date">{{ formatDate(coupon.expire_date) }}</text>
              <view class="status-btn" :class="{ 'btn-gray': coupon.status === 0 }">
                {{ coupon.status === 1 ? '立即使用' : '已失效' }}
              </view>
            </view>
            <view class="dot-line"></view>
          </view>
        </view>

        <view v-if="couponsList.length === 0" class="empty-state">
          <view class="empty-circle"></view>
          <text>暂时没有可用的优惠券鸭</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { couponApi } from '@/utils/api';

const couponsList = ref([]);

const goBack = () => { uni.navigateBack(); };

// 加载优惠券列表
const loadCoupons = async () => {
  try {
    const token = uni.getStorageSync('token');
    if (!token) {
      // 未登录，显示默认数据
      setDefaultCoupons();
      return;
    }
    
    // 调用后端 API 获取优惠券
    const coupons = await couponApi.getCoupons();
    if (coupons && coupons.length > 0) {
      couponsList.value = coupons.map(coupon => ({
        id: coupon.id,
        name: coupon.name || coupon.title,
        type: coupon.type || '满减券',
        value: coupon.value || coupon.amount,
        expire_date: coupon.expireDate || coupon.expire_date,
        status: coupon.status !== undefined ? coupon.status : 1
      }));
    } else {
      setDefaultCoupons();
    }
  } catch (error) {
    console.error('加载优惠券失败:', error);
    // 使用默认数据
    setDefaultCoupons();
  }
};

// 设置默认优惠券（模拟数据）
const setDefaultCoupons = () => {
  couponsList.value = [
    { id: 1, name: '洗衣店满 30 减 10 元', type: '满减券', value: '10', expire_date: '2026-12-31', status: 1 },
    { id: 2, name: '理发店剪发 8 折', type: '折扣券', value: '8.0 折', expire_date: '2026-06-30', status: 1 },
    { id: 3, name: '超市满 50 减 15 元', type: '满减券', value: '15', expire_date: '2026-09-30', status: 1 },
    { id: 4, name: '水果店满 20 减 5 元', type: '满减券', value: '5', expire_date: '2026-08-31', status: 1 },
    { id: 5, name: '邮寄服务满 10 减 3 元', type: '满减券', value: '3', expire_date: '2026-12-31', status: 1 },
    { id: 8, name: '洗衣店满 50 减 20 元', type: '满减券', value: '20', expire_date: '2026-04-30', status: 0 }
  ];
};

const formatDate = (dateString) => {
  if (!dateString) return '';
  return dateString.replace(/-/g, '.');
};

onMounted(() => {
  loadCoupons();
});
</script>

<style scoped>
.coupons-page {
  background-color: #FFFDF5;
  min-height: 100vh;
  color: #5C5237;
}

/* 导航栏样式 */
.navbar {
  width: 100%;
  height: 88rpx;
  background-color: #E6C45E;
  position: fixed;
  top: 0; left: 0; z-index: 999;
  display: flex;
  align-items: center;
  padding: var(--status-bar-height) 30rpx 0;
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
  flex: 1; text-align: center;
  color: #FFF; font-size: 34rpx; font-weight: 900;
}

/* 内容区 */
.content {
  padding: 40rpx 30rpx;
  padding-top: calc(100rpx + var(--status-bar-height) + 40rpx);
}

.top-info {
  display: flex; align-items: center;
  margin-bottom: 30rpx; padding-left: 10rpx;
}
.info-line { width: 8rpx; height: 24rpx; background: #E6C45E; margin-right: 16rpx; border-radius: 4rpx; }
.top-info text { font-size: 24rpx; color: #B3A47D; font-weight: bold; }

/* 优惠券卡片设计 */
.coupons-list { display: flex; flex-direction: column; gap: 30rpx; }

.coupon-card {
  background-color: #FFF;
  display: flex;
  height: 200rpx;
  border-radius: 24rpx;
  overflow: hidden;
  position: relative;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 8rpx 20rpx rgba(220, 210, 170, 0.1);
}

/* 停用状态 */
.is-disabled {
  filter: grayscale(1);
  opacity: 0.6;
}

/* 左侧主体 */
.coupon-main {
  flex: 1;
  display: flex;
  align-items: center;
  padding: 0 30rpx;
  background-color: #FFF;
}

.value-box {
  margin-right: 30rpx;
  min-width: 120rpx;
  text-align: center;
}
.value-text {
  font-size: 44rpx;
  font-weight: 900;
  color: #D9B341;
}
.value-text::before { content: '¥'; font-size: 24rpx; margin-right: 4rpx; }

.name-box { display: flex; flex-direction: column; }
.coupon-name { font-size: 28rpx; font-weight: bold; color: #5C5237; margin-bottom: 8rpx; }
.coupon-type { font-size: 20rpx; color: #B3A47D; }

/* 右侧侧边 */
.coupon-side {
  width: 220rpx;
  background-color: #FFFAEA;
  border-left: 2rpx dashed #F0E6CC;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

/* 侧边上下半圆装饰 */
.coupon-side::before, .coupon-side::after {
  content: '';
  position: absolute;
  width: 24rpx; height: 24rpx;
  background-color: #FFFDF5;
  border-radius: 50%;
  left: -13rpx;
  border: 1rpx solid #F0E6CC;
}
.coupon-side::before { top: -13rpx; }
.coupon-side::after { bottom: -13rpx; }

.side-content {
  display: flex; flex-direction: column; align-items: center;
}
.expire-date { font-size: 18rpx; color: #D6C8A1; margin-bottom: 16rpx; }

.status-btn {
  padding: 10rpx 24rpx;
  background-color: #E6C45E;
  color: #FFF;
  font-size: 22rpx;
  font-weight: bold;
  border-radius: 40rpx;
}
.btn-gray { background-color: #D6C8A1; }

/* 空状态 */
.empty-state {
  padding: 100rpx 0;
  display: flex; flex-direction: column; align-items: center;
}
.empty-circle {
  width: 80rpx; height: 80rpx;
  border: 6rpx solid #F7F0D5;
  border-radius: 50%;
  margin-bottom: 20rpx;
}
.empty-state text { font-size: 26rpx; color: #D6C8A1; }
</style>