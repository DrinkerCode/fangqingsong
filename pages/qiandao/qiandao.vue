<template>
  <view class="sign-in-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-content">
        <view class="back-btn" @click="goBack"></view>
        <text class="navbar-title">校园签到</text>
      </view>
    </view>
    
    <view class="content">
      <view class="records-entry" @click="goToRecords">
        <text class="records-text">签到记录</text>
        <view class="arrow-right"></view>
      </view>
      
      <view class="status-card">
        <view class="status-inner">
          <view class="avatar-wrap">
            <image class="avatar" :src="userAvatar" mode="aspectFill"></image>
            <view class="status-badge" v-if="isSigned"></view>
          </view>
          
          <view class="status-info">
            <text class="status-text">{{ isSigned ? '今日已签到' : '等待打卡中' }}</text>
            <text class="status-time" v-if="isSigned">签到时间: {{ signTime }}</text>
            
            <view class="blessing-status" v-if="isSigned && hasBlessedToday">
              <view class="check-icon"></view>
              <text class="blessing-text">今日已完成许愿</text>
            </view>
          </view>
        </view>
      </view>
      
      <view class="map-container">
        <map 
          class="map"
          :latitude="schoolLatitude"
          :longitude="schoolLongitude"
          :scale="16"
          :markers="markers"
          show-location
        ></map>
        <view class="location-dot-decor"></view>
      </view>
      
      <view class="button-group">
        <button 
          class="sign-btn" 
          :class="{ 'signed-style': isSigned }"
          :disabled="isSigned || isSigning"
          @click="handleSignIn"
        >
          {{ isSigning ? '正在识别位置...' : (isSigned ? '今日打卡已达成' : '立即打卡') }}
        </button>
      </view>
      
      <view class="range-info">
        <view class="info-dot"></view>
        <text>需在三江学院范围内（400米内）</text>
      </view>
    </view>
    
    <view class="custom-popup-mask" v-if="showResultPopup" @click="closePopup"></view>
    <view class="custom-popup" v-if="showResultPopup" :class="{ 'popup-enter': showResultPopup }">
      <view class="popup-content">
        <view class="res-icon-box" :class="resultSuccess ? 'success-bg' : 'error-bg'">
          <view :class="resultSuccess ? 'draw-check' : 'draw-cross'"></view>
        </view>
        
        <text class="popup-title">{{ resultTitle }}</text>
        <text class="popup-desc">{{ resultDesc }}</text>
        
        <view class="popup-buttons" v-if="resultSuccess && resultType === 'signIn'">
          <button class="p-btn p-secondary" @click.stop="closePopup">关闭</button>
          <button class="p-btn p-primary" @click.stop="goToBlessing">去许愿</button>
        </view>
        
        <button class="p-btn p-primary single" v-else @click.stop="closePopup">
          确定
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';

// 基础状态
const statusBarHeight = ref(20);
const userAvatar = ref('/static/default-avatar.png'); 
const schoolLatitude = ref(31.958136);
const schoolLongitude = ref(118.752072);
const userLocation = ref(null);

// 业务状态
const isSigned = ref(false);
const isSigning = ref(false);
const signTime = ref('');
const hasBlessedToday = ref(false);

// 弹窗控制
const showResultPopup = ref(false);
const resultSuccess = ref(true);
const resultTitle = ref('');
const resultDesc = ref('');
const resultType = ref('');

// 初始化系统栏高度
onMounted(() => {
  const info = uni.getSystemInfoSync();
  statusBarHeight.value = info.statusBarHeight || 20;
  
  // 模拟已登录头像
  const userInfo = uni.getStorageSync('userInfo');
  if (userInfo?.avatarUrl) userAvatar.value = userInfo.avatarUrl;
});

// 模拟签到动作
const handleSignIn = () => {
  isSigning.value = true;
  // 模拟网络延迟
  setTimeout(() => {
    isSigning.value = false;
    isSigned.value = true;
    signTime.value = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    
    // 弹出成功
    resultSuccess.value = true;
    resultTitle.value = '签到成功';
    resultDesc.value = '你已获得一颗幸运星，快去许愿吧';
    resultType.value = 'signIn';
    showResultPopup.value = true;
  }, 1500);
};

const closePopup = () => showResultPopup.value = false;
const goBack = () => uni.navigateBack();
const goToRecords = () => uni.navigateTo({ url: '/pages/records/records' });
const goToBlessing = () => {
  closePopup();
  uni.navigateTo({ url: '/pages/qifu/qifu' });
};
</script>

<style scoped>
.sign-in-page {
  background-color: #FFFDF9;
  min-height: 100vh;
}

/* 导航栏 */
.navbar {
  background: linear-gradient(180deg, #E6C45E, #EDD182);
  position: sticky; top: 0; z-index: 100;
}
.navbar-content {
  height: 44px; display: flex; align-items: center; padding: 0 30rpx;
}
.back-btn {
  width: 20rpx; height: 20rpx; border-left: 4rpx solid #fff;
  border-bottom: 4rpx solid #fff; transform: rotate(45deg);
}
.navbar-title {
  flex: 1; text-align: center; color: #fff; font-size: 34rpx; font-weight: 900; margin-right: 20rpx;
}

.content { padding: 30rpx; display: flex; flex-direction: column; align-items: center; }

/* 记录入口 */
.records-entry {
  align-self: flex-start;
  background-color: #FDF5E6;
  padding: 15rpx 25rpx;
  border-radius: 25rpx 25rpx 0 0;
  display: flex; align-items: center;
  border: 2rpx solid #F7F0D5; border-bottom: none;
}
.records-text { font-size: 26rpx; color: #B3A47D; font-weight: bold; }
.arrow-right {
  width: 10rpx; height: 10rpx; border-top: 3rpx solid #D6C8A1;
  border-right: 3rpx solid #D6C8A1; transform: rotate(45deg); margin-left: 10rpx;
}

/* 状态卡片 */
.status-card {
  width: 690rpx; background-color: #ffffff; border-radius: 0 40rpx 40rpx 40rpx;
  padding: 50rpx 40rpx; margin-bottom: 30rpx;
  box-shadow: 0 15rpx 40rpx rgba(230, 196, 94, 0.08);
  border: 2rpx solid #FDF5E6;
}
.status-inner { display: flex; align-items: center; }

.avatar-wrap { position: relative; margin-right: 30rpx; }
.avatar { width: 130rpx; height: 130rpx; border-radius: 50%; border: 6rpx solid #FFF9E6; }
.status-badge {
  position: absolute; bottom: 0; right: 0; width: 36rpx; height: 36rpx;
  background-color: #E6C45E; border-radius: 50%; border: 4rpx solid #fff;
}

.status-text { font-size: 38rpx; font-weight: 900; color: #5C5237; display: block; }
.status-time { font-size: 24rpx; color: #B3A47D; margin-top: 10rpx; display: block; }

.blessing-status { display: flex; align-items: center; margin-top: 15rpx; }
.check-icon {
  width: 18rpx; height: 10rpx; border-left: 4rpx solid #E6C45E;
  border-bottom: 4rpx solid #E6C45E; transform: rotate(-45deg); margin-right: 10rpx;
}
.blessing-text { font-size: 24rpx; color: #E6C45E; font-weight: bold; }

/* 地图 */
.map-container {
  width: 690rpx; height: 450rpx; border-radius: 40rpx;
  overflow: hidden; border: 4rpx solid #fff; box-shadow: 0 10rpx 30rpx rgba(0,0,0,0.05);
  margin-bottom: 40rpx; position: relative;
}
.map { width: 100%; height: 100%; }

/* 按钮 */
.sign-btn {
  width: 600rpx; height: 110rpx; line-height: 110rpx;
  background: linear-gradient(90deg, #E6C45E, #EDD182);
  color: #fff; font-size: 34rpx; font-weight: 900; border-radius: 55rpx;
  box-shadow: 0 10rpx 25rpx rgba(230, 196, 94, 0.3);
}
.signed-style { background: #D6C8A1; box-shadow: none; }

.range-info { display: flex; align-items: center; margin-top: 30rpx; }
.info-dot { width: 12rpx; height: 12rpx; background: #EDD182; border-radius: 50%; margin-right: 15rpx; }
.range-info text { font-size: 24rpx; color: #B3A47D; }

/* 弹窗核心样式 */
.custom-popup-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(92, 82, 55, 0.4); z-index: 998;
}
.custom-popup {
  position: fixed; top: 50%; left: 50%; transform: translate(-50%, -50%);
  z-index: 999; width: 560rpx;
}
.popup-content {
  background: #fff; border-radius: 50rpx; padding: 60rpx 40rpx;
  display: flex; flex-direction: column; align-items: center;
}

.res-icon-box {
  width: 120rpx; height: 120rpx; border-radius: 50%;
  display: flex; align-items: center; justify-content: center; margin-bottom: 30rpx;
}
.success-bg { background-color: #FFF9E6; border: 4rpx solid #E6C45E; }
.draw-check {
  width: 40rpx; height: 20rpx; border-left: 6rpx solid #E6C45E;
  border-bottom: 6rpx solid #E6C45E; transform: rotate(-45deg) translateY(-5rpx);
}

.popup-title { font-size: 36rpx; font-weight: 900; color: #5C5237; margin-bottom: 15rpx; }
.popup-desc { font-size: 28rpx; color: #B3A47D; text-align: center; margin-bottom: 40rpx; }

.popup-buttons { display: flex; width: 100%; gap: 20rpx; }
.p-btn {
  flex: 1; height: 90rpx; line-height: 90rpx; border-radius: 45rpx; font-size: 28rpx; font-weight: bold;
}
.p-primary { background: #E6C45E; color: #fff; }
.p-secondary { background: #FDF5E6; color: #B3A47D; }
.single { width: 300rpx; flex: none; }
</style>