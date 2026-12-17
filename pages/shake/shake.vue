<template>
  <view class="shake-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-content">
        <text class="navbar-title">摇一摇好礼</text>
        <view class="close-wrap" @click="handleClose">
          <view class="close-icon"></view>
        </view>
      </view>
    </view>
    
    <view class="content">
      <view class="shake-main" :class="{ 'is-shaking': isShaking }">
        <view class="shake-box">
          <view class="phone-icon" :class="{ 'animate-shake': isShaking }">
            <view class="phone-screen"></view>
            <view class="phone-button"></view>
          </view>
        </view>
        <text class="shake-tip">{{ shakeTip }}</text>
        <view class="shake-bottom-shadow"></view>
      </view>
      
      <view class="coupon-mask" v-if="showCoupon">
        <view class="coupon-popup">
          <view class="coupon-card">
            <view class="coupon-sawtooth"></view>
            
            <view class="coupon-inner">
              <text class="congrats-text">心动达成</text>
              <view class="value-box">
                <text class="currency">￥</text>
                <text class="amount">{{ currentCoupon.value }}</text>
              </view>
              <text class="desc-text">{{ currentCoupon.description }}</text>
              
              <view class="coupon-line"></view>
              
              <view class="collect-btn" @click="collectCoupon">
                立即收进钱包
              </view>
            </view>
          </view>
          <view class="retry-text" @click="resetShake">重新摇一摇</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { couponApi } from '@/utils/api';

const statusBarHeight = ref(20);
const isShaking = ref(false);
const shakeTip = ref('握紧手机摇一摇');
const showCoupon = ref(false);
const currentCoupon = ref({});

const coupons = [
  { value: '5', description: '柠檬茶专项券' },
  { value: '10', description: '全场通用奶油券' },
  { value: '20', description: '满 199 减 20 元' }
];

let lastX = 0, lastY = 0, lastZ = 0;
let lastUpdate = 0;
const shakeThreshold = 80; // 灵敏度

const initSystem = () => {
  const info = uni.getSystemInfoSync();
  statusBarHeight.value = info.statusBarHeight || 20;
};

// 实际摇动检测
const onShake = (res) => {
  const now = Date.now();
  if (now - lastUpdate > 100) {
    const diffTime = now - lastUpdate;
    lastUpdate = now;
    const speed = Math.abs(res.x + res.y + res.z - lastX - lastY - lastZ) / diffTime * 10000;

    if (speed > shakeThreshold && !isShaking.value && !showCoupon.value) {
      triggerShake();
    }
    lastX = res.x; lastY = res.y; lastZ = res.z;
  }
};

const triggerShake = async () => {
  isShaking.value = true;
  shakeTip.value = '好运正在降临...';
  
  // 模拟手机震动反馈
  uni.vibrateShort();

  try {
    // TODO: 调用后端 API 获取优惠券
    // const coupon = await couponApi.getRandomCoupon();
    // currentCoupon.value = coupon;
    
    // 临时模拟
    await new Promise(resolve => setTimeout(resolve, 1200));
    
    const randomIndex = Math.floor(Math.random() * coupons.length);
    currentCoupon.value = coupons[randomIndex];
    showCoupon.value = true;
    shakeTip.value = '摇到宝啦！';
  } catch (error) {
    console.error('获取优惠券失败:', error);
    isShaking.value = false;
    shakeTip.value = '摇动失败，请重试';
  }
};

const resetShake = () => {
  showCoupon.value = false;
  shakeTip.value = '握紧手机摇一摇';
};

const collectCoupon = async () => {
  try {
    // TODO: 调用后端 API 领取优惠券
    // await couponApi.collectCoupon({
    //   couponId: currentCoupon.value.id
    // });
    
    uni.showToast({ title: '已领取', icon: 'none' });
    setTimeout(() => { handleClose(); }, 1000);
  } catch (error) {
    console.error('领取优惠券失败:', error);
    uni.showToast({ title: '领取失败', icon: 'none' });
  }
};

const handleClose = () => uni.navigateBack();

onMounted(() => {
  initSystem();
  uni.onAccelerometerChange(onShake);
});

onUnmounted(() => {
  uni.offAccelerometerChange();
});
</script>

<style scoped>
.shake-page {
  background-color: #FFFDF9;
  min-height: 100vh;
}

/* 导航栏 */
.navbar {
  background: linear-gradient(180deg, #E6C45E, #EDD182);
}
.navbar-content {
  height: 44px;
  display: flex;
  align-items: center;
  padding: 0 40rpx;
  justify-content: space-between;
}
.navbar-title { color: #fff; font-size: 32rpx; font-weight: 900; }

.close-icon {
  width: 32rpx; height: 4rpx; background: #fff;
  transform: rotate(45deg); position: relative;
}
.close-icon::after {
  content: ''; width: 32rpx; height: 4rpx; background: #fff;
  transform: rotate(-90deg); position: absolute;
}

.content {
  display: flex; flex-direction: column; align-items: center; padding-top: 150rpx;
}

/* 摇一摇手机图标 (纯CSS) */
.phone-icon {
  width: 100rpx; height: 180rpx;
  border: 6rpx solid #E6C45E; border-radius: 15rpx;
  background: #fff; position: relative;
  display: flex; justify-content: center;
}
.phone-screen {
  width: 80%; height: 70%; background: #FFF9E6;
  margin-top: 15rpx; border-radius: 5rpx;
}
.phone-button {
  width: 12rpx; height: 12rpx; border: 3rpx solid #E6C45E;
  border-radius: 50%; position: absolute; bottom: 10rpx;
}

.animate-shake {
  animation: deviceShake 0.4s infinite cubic-bezier(.36,.07,.19,.97);
}

@keyframes deviceShake {
  0% { transform: rotate(0); }
  25% { transform: rotate(15deg) translate(10rpx, -10rpx); }
  75% { transform: rotate(-15deg) translate(-10rpx, 10rpx); }
}

.shake-main {
  display: flex; flex-direction: column; align-items: center;
}
.shake-box {
  width: 280rpx; height: 280rpx; background: #fff;
  border-radius: 50%; display: flex; align-items: center;
  justify-content: center; border: 4rpx solid #FDF5E6;
  box-shadow: 0 20rpx 40rpx rgba(230, 196, 94, 0.1);
  margin-bottom: 50rpx;
}

.shake-tip { font-size: 30rpx; color: #B3A47D; font-weight: bold; }

/* 优惠券弹窗 */
.coupon-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(92, 82, 55, 0.4);
  display: flex; align-items: center; justify-content: center; z-index: 999;
}
.coupon-card {
  width: 500rpx; background: #fff; border-radius: 30rpx;
  overflow: hidden; box-shadow: 0 20rpx 60rpx rgba(0,0,0,0.1);
}
.coupon-inner { padding: 50rpx; display: flex; flex-direction: column; align-items: center; }
.congrats-text { font-size: 26rpx; color: #B3A47D; margin-bottom: 20rpx; }

.value-box { display: flex; align-items: baseline; color: #E6C45E; margin-bottom: 10rpx; }
.currency { font-size: 40rpx; font-weight: 900; }
.amount { font-size: 90rpx; font-weight: 900; line-height: 1; }

.desc-text { font-size: 28rpx; color: #5C5237; margin-bottom: 40rpx; }
.coupon-line {
  width: 100%; border-top: 4rpx dashed #F7F0D5; margin-bottom: 40rpx;
}

.collect-btn {
  width: 100%; height: 90rpx; background: #E6C45E;
  border-radius: 20rpx; color: #fff; display: flex;
  align-items: center; justify-content: center;
  font-weight: 900; font-size: 30rpx;
}

.retry-text {
  color: #fff; font-size: 28rpx; text-align: center;
  margin-top: 40rpx; text-decoration: underline;
}
</style>