<template>
  <view class="login-page">
    <view class="content">
      <view class="top-decoration">
        <view class="circle-big"></view>
        <view class="circle-small"></view>
      </view>

      <view class="logo-container">
        <view class="logo-wrapper">
          <image src="/static/images/school-logo.png" class="logo" mode="widthFix"></image>
        </view>
        <view class="app-name">放轻松系统</view>
        <view class="app-slogan">开启你的校园治愈之旅鸭~</view>
      </view>
      
      <!-- 账号密码登录表单 -->
      <view class="form-container">
        <view class="input-group">
          <input 
            v-model="username" 
            type="text" 
            placeholder="请输入用户名"
            class="input-field"
          />
        </view>
        <view class="input-group">
          <input 
            v-model="password" 
            type="text" 
            password
            placeholder="请输入密码"
            class="input-field"
          />
        </view>
        <button 
          class="login-btn" 
          @click="handleLogin" 
          :loading="isLoading"
        >
          <text>登录</text>
        </button>
      </view>
      
      <view class="login-desc">
        登录即表示同意
        <text class="link">《用户协议》</text>和<text class="link">《隐私政策》</text>
      </view>
      
      <!-- 注册链接 -->
      <view class="register-link">
        <text>还没有账号？</text>
        <text class="link-text" @click="goToRegister">立即注册</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { authApi } from '@/utils/api';
import { loginApi } from '@/utils/api';

const username = ref('');
const password = ref('');
const isLoading = ref(false);

const handleLogin = async () => {
  if (!username.value || !password.value) {
    uni.showToast({
      title: '请输入用户名和密码',
      icon: 'none'
    });
    return;
  }
  
  isLoading.value = true;
  
  try {
    console.log('========== 开始登录 ==========');
    console.log('用户名:', username.value);
    
    const result = await authApi.login({
      username: username.value,
      password: REDACTED
    });
    
    console.log('========== 登录响应 ==========');
    console.log('Token:', result.token);
    console.log('用户信息:', result.user);
    
    // 保存 token
    uni.setStorageSync('token', result.token);
    
    // 保存用户信息到本地缓存
    uni.setStorageSync('userInfo', {
      avatarUrl: result.user.avatar || '/static/images/default-avatar.png',
      nickName: result.user.username || result.user.realName || '',
      ...result.user
    });
    
    console.log('✓ 登录成功，Token 已保存');
    console.log('✓ 用户信息已保存:', result.user);
    
    uni.showToast({
      title: '登录成功',
      icon: 'success'
    });
    
    // 通知 woDe 页面刷新用户信息
    uni.$emit('refreshUserInfo');
    
    // 延迟跳转到我的页面（会显示用户信息）
    setTimeout(() => {
      uni.switchTab({
        url: '/pages/woDe/woDe'
      });
    }, 1500);
  } catch (error) {
    console.error('========== 登录异常 ==========');
    console.error('错误类型:', error);
    console.error('错误详情:', error.errMsg || error.message);
    uni.showToast({
      title: error?.data?.msg || '网络错误，请稍后重试',
      icon: 'none'
    });
  } finally {
    isLoading.value = false;
  }
};

/**
 * 跳转到注册页
 */
const goToRegister = () => {
  uni.navigateTo({
    url: '/pages/register/register'
  });
};
</script>

<style scoped>
.login-page {
  background-color: #FFFDF5; /* 柠檬奶黄底色 */
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

/* 顶部背景装饰，增加艺术感 */
.top-decoration {
  position: absolute;
  top: -100rpx;
  right: -100rpx;
  z-index: 0;
}
.circle-big {
  width: 400rpx;
  height: 400rpx;
  background-color: #F7F0D5;
  border-radius: 50%;
  opacity: 0.5;
}
.circle-small {
  width: 150rpx;
  height: 150rpx;
  background-color: #E6C45E;
  border-radius: 50%;
  position: absolute;
  left: -20rpx;
  bottom: 0;
  opacity: 0.3;
}

.content {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}

.logo-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 120rpx;
}

.logo-wrapper {
  width: 200rpx;
  height: 200rpx;
  background-color: #FFF;
  padding: 10rpx;
  border-radius: 60rpx 20rpx 60rpx 20rpx; /* 延续非对称圆角 */
  box-shadow: 0 15rpx 30rpx rgba(230, 196, 94, 0.2);
  margin-bottom: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo {
  width: 160rpx;
  height: 160rpx;
}

.app-name {
  font-size: 44rpx;
  font-weight: 900;
  color: #5C5237; /* 深咖色文字 */
  letter-spacing: 4rpx;
}

.app-slogan {
  font-size: 26rpx;
  color: #B3A47D;
  margin-top: 16rpx;
}

/* 登录表单样式 */
.form-container {
  width: 100%;
  max-width: 600rpx;
  padding: 0 40rpx;
  margin-bottom: 40rpx;
}

.input-group {
  margin-bottom: 30rpx;
}

.input-field {
  width: 100%;
  height: 90rpx;
  background-color: #FFF;
  border-radius: 45rpx;
  padding: 0 40rpx;
  font-size: 28rpx;
  box-shadow: 0 5rpx 15rpx rgba(0, 0, 0, 0.05);
  border: 2rpx solid transparent;
}

/* 小程序中密码输入框也显示为密文 */
.input-field[type="password"] {
  -webkit-text-security: disc;
}

.input-field:focus {
  border-color: #E6C45E;
}

.login-btn {
  width: 100%;
  height: 90rpx;
  background: linear-gradient(135deg, #F7E48A 0%, #E6C45E 100%);
  border-radius: 45rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  border: none;
  margin-top: 20rpx;
  box-shadow: 0 10rpx 25rpx rgba(230, 196, 94, 0.3);
}

.login-btn:active {
  transform: scale(0.98);
}

.btn-group {
  margin-top: 60rpx;
}

.login-btn {
  width: 580rpx;
  height: 110rpx;
  background-color: #E6C45E; /* 统一柠檬黄 */
  color: #fff;
  font-size: 32rpx;
  font-weight: bold;
  /* 按钮也采用非对称艺术圆角 */
  border-radius: 20rpx 50rpx 20rpx 50rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 25rpx rgba(230, 196, 94, 0.4);
  border: none;
}

.wechat-icon {
  width: 44rpx;
  height: 44rpx;
  margin-right: 20rpx;
}

.login-desc {
  position: fixed;
  bottom: 80rpx;
  width: 100%;
  text-align: center;
  font-size: 24rpx;
  color: #D6C8A1;
}

.link {
  color: #E6C45E;
  font-weight: bold;
  text-decoration: underline;
  margin: 0 4rpx;
}

/* 注册链接 */
.register-link {
  margin-top: 30rpx;
  font-size: 26rpx;
  color: #B3A47D;
  text-align: center;
}

.link-text {
  color: #E6C45E;
  font-weight: bold;
  text-decoration: underline;
  margin-left: 10rpx;
}
</style>