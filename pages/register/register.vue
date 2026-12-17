<template>
  <view class="register-page">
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
      
      <!-- 注册表单 -->
      <view class="form-container">
        <!-- 头像上传 -->
        <view class="avatar-section">
          <view class="avatar-label">上传头像</view>
          <view class="avatar-upload" @click="chooseAvatar">
            <image v-if="avatarBase64" :src="avatarBase64" class="avatar-preview" mode="aspectFill"></image>
            <view v-else class="avatar-placeholder">
              <text class="avatar-icon"></text>
              <text class="avatar-text">点击上传</text>
            </view>
          </view>
        </view>
        
        <view class="input-group">
          <input 
            v-model="username" 
            type="text" 
            placeholder="请输入用户名（4-20 位字母数字）"
            class="input-field"
            maxlength="20"
          />
        </view>
        
        <view class="input-group">
          <input 
            v-model="password" 
            type="text" 
            password
            placeholder="请输入密码（6-20 位）"
            class="input-field"
            maxlength="20"
          />
        </view>
        
        <view class="input-group">
          <input 
            v-model="confirmPassword" 
            type="text" 
            password
            placeholder="请确认密码"
            class="input-field"
            maxlength="20"
          />
        </view>
        
        <view class="input-group">
          <input 
            v-model="realName" 
            type="text" 
            placeholder="请输入真实姓名"
            class="input-field"
            maxlength="50"
          />
        </view>
        
        <view class="input-group">
          <input 
            v-model="phone" 
            type="number" 
            placeholder="请输入手机号"
            class="input-field"
            maxlength="11"
          />
        </view>
        
        <button 
          class="register-btn" 
          @click="handleRegister" 
          :loading="isRegistering"
        >
          <text>立即注册</text>
        </button>
      </view>
      
      <view class="login-link">
        <text>已有账号？</text>
        <text class="link-text" @click="goToLogin">立即登录</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { authApi } from '@/utils/api';

const username = ref('');
const password = ref('');
const confirmPassword = ref('');
const realName = ref('');
const phone = ref('');
const avatarBase64 = ref('');
const isRegistering = ref(false);

/**
 * 选择并转换为 Base64
 */
const chooseAvatar = async () => {
  try {
    // 选择图片
    const chooseImageRes = await uni.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera']
    });
    
    const tempFilePath = chooseImageRes.tempFilePaths[0];
    console.log('临时文件路径:', tempFilePath);
    
    // #ifdef MP-WEIXIN
    // 微信小程序端：使用 getFileSystemManager
    const fs = uni.getFileSystemManager();
    const base64Data = await new Promise((resolve, reject) => {
      fs.readFile({
        filePath: tempFilePath,
        encoding: 'base64',
        success: (res) => resolve(res.data),
        fail: (err) => reject(err)
      });
    });
    avatarBase64.value = `data:image/png;base64,${base64Data}`;
    console.log('微信端头像已转换:', avatarBase64.value.substring(0, 50) + '...');
    // #endif
    
    // #ifdef H5
    // H5 端：直接使用 FileReader
    const file = chooseImageRes.tempFiles[0];
    const reader = new FileReader();
    reader.onload = (e) => {
      avatarBase64.value = e.target.result;
      console.log('H5 端头像已转换:', avatarBase64.value.substring(0, 50) + '...');
    };
    reader.readAsDataURL(file);
    // #endif
    
  } catch (error) {
    console.error('选择头像失败:', error);
    uni.showToast({
      title: '选择头像失败',
      icon: 'none'
    });
  }
};

/**
 * 处理注册逻辑
 */
const handleRegister = async () => {
  // 表单验证
  if (!username.value || username.value.length < 4) {
    uni.showToast({
      title: '用户名至少 4 位',
      icon: 'none'
    });
    return;
  }
  
  if (!password.value || password.value.length < 6) {
    uni.showToast({
      title: '密码至少 6 位',
      icon: 'none'
    });
    return;
  }
  
  if (password.value !== confirmPassword.value) {
    uni.showToast({
      title: '两次密码不一致',
      icon: 'none'
    });
    return;
  }
  
  if (!realName.value) {
    uni.showToast({
      title: '请输入真实姓名',
      icon: 'none'
    });
    return;
  }
  
  if (!phone.value || phone.value.length !== 11) {
    uni.showToast({
      title: '请输入正确的手机号',
      icon: 'none'
    });
    return;
  }
  
  isRegistering.value = true;
  
  try {
    await authApi.register({
      username: username.value,
      password: REDACTED
      realName: realName.value,
      phone: phone.value,
      avatar: avatarBase64.value || '' // 可选的头像
    });
    
    console.log('========== 注册响应 ==========');
    console.log('✓ 注册成功');
    
    uni.showToast({
      title: '注册成功',
      icon: 'success'
    });
    
    // 延迟跳转到登录页
    setTimeout(() => {
      uni.redirectTo({
        url: '/pages/login/login'
      });
    }, 1500);
  } catch (error) {
    console.error('========== 注册请求错误 ==========');
    console.error('错误详情:', error);
    uni.showToast({
      title: error?.data?.msg || '网络错误，请稍后重试',
      icon: 'none'
    });
  } finally {
    isRegistering.value = false;
  }
};

/**
 * 跳转到登录页
 */
const goToLogin = () => {
  uni.redirectTo({
    url: '/pages/login/login'
  });
};
</script>

<style scoped>
.register-page {
  background-color: #FFFDF5; /* 柠檬奶黄底色 */
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

/* 顶部背景装饰 */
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
  padding-top: 150rpx;
  padding-bottom: 40rpx;
}

.logo-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 60rpx;
}

.logo-wrapper {
  width: 200rpx;
  height: 200rpx;
  background-color: #FFF;
  padding: 10rpx;
  border-radius: 60rpx 20rpx 60rpx 20rpx;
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
  color: #5C5237;
  letter-spacing: 4rpx;
}

.app-slogan {
  font-size: 26rpx;
  color: #B3A47D;
  margin-top: 16rpx;
}

/* 注册表单样式 */
.form-container {
  width: 100%;
  max-width: 600rpx;
  padding: 0 40rpx;
  margin-bottom: 40rpx;
  box-sizing: border-box;
}

/* 头像上传区域 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 40rpx;
}

.avatar-label {
  font-size: 28rpx;
  color: #5C5237;
  font-weight: bold;
  margin-bottom: 20rpx;
}

.avatar-upload {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  border: 4rpx dashed #E6C45E;
  background-color: #FFF;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-shadow: 0 5rpx 15rpx rgba(230, 196, 94, 0.2);
}

.avatar-preview {
  width: 100%;
  height: 100%;
}

.avatar-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar-icon {
  font-size: 48rpx;
  margin-bottom: 10rpx;
}

.avatar-text {
  font-size: 22rpx;
  color: #B3A47D;
}

/* 输入框组 */
.input-group {
  width: 100%;
  margin-bottom: 25rpx;
  box-sizing: border-box;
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
  box-sizing: border-box;
  text-align: left;
}

.input-field:focus {
  border-color: #E6C45E;
}

/* 注册按钮 */
.register-btn {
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

.register-btn:active {
  transform: scale(0.98);
}

/* 登录链接 */
.login-link {
  margin-top: 40rpx;
  font-size: 26rpx;
  color: #B3A47D;
}

.link-text {
  color: #E6C45E;
  font-weight: bold;
  text-decoration: underline;
  margin-left: 10rpx;
}
</style>
