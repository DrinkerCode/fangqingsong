<template>
  <view class="mine-page">
    <!-- 主内容区 -->
    <view class="content">
      <!-- 用户信息区域 -->
      <view class="user-info">
        <!-- 已登录时显示服务器头像，未登录时显示临时头像 -->
        <view class="avatar-wrapper" @click="handleAvatarClick">
          <image class="avatar" :src="token ? avatarUrl : tempAvatarUrl"></image>
        </view>
        
        <!-- 已登录时显示服务器昵称，未登录时显示临时昵称 -->
        <view class="nickname-container">
          <input 
            type="nickname" 
            class="nickname-input" 
            :value="token ? nickName : tempNickname" 
            @input="token ? nickName = $event.detail.value : tempNickname = $event.detail.value"
            :placeholder="token ? '点击输入昵称' : '请输入昵称登录'" 
            @blur="handleNicknameBlur" 
          />
        </view>
      </view>

      <!-- 退出登录按钮（仅登录后可见） -->
      <view class="func-list" v-if="token">
        <view class="func-item logout-btn" @click="handleLogout">
          <text>退出登录</text>
          <uni-icons type="closeempty" size="24" color="#ff6b6b"></uni-icons>
        </view>
      </view>
      
      <!-- 登录按钮（仅未登录时可见） -->
      <view class="func-list" v-else>
        <view class="func-item" @click="handleLoginButtonClick">
          <text>登录/注册</text>
          <uni-icons type="right" size="24" color="#B3A47D"></uni-icons>
        </view>
      </view>
      
      <!-- 功能列表卡片 -->
      <view class="func-card">
        <view class="func-item" @click="showRuleModal = true">
          <text>使用说明</text>
          <uni-icons type="right" size="24" color="#B3A47D"></uni-icons>
        </view>
		
<!-- 		<view class="func-item" @click="showRuleModal = true">
		  <text>学生管理/公告管理</text>
		  <uni-icons type="right" size="24" color="#B3A47D"></uni-icons>
		</view> -->
        
        <view class="func-item" @click="showPhoneModal = true">
          <text>心理热线</text>
          <uni-icons type="right" size="24" color="#B3A47D"></uni-icons>
        </view>
        
        <view class="func-item" @click="navigateToBirthday">
          <text>生日福利</text>
          <uni-icons type="right" size="24" color="#B3A47D"></uni-icons>
        </view>
      </view>
      
    </view>

    <!-- 头像操作弹窗 -->
    <view class="modal-mask" v-if="showAvatarModal" @tap="showAvatarModal = false">
      <view class="modal-content avatar-modal" @tap.stop>
        <view class="modal-header">
          <text class="modal-title">头像操作</text>
          <view class="modal-close" @tap.stop="showAvatarModal = false">×</view>
        </view>
        <view class="modal-body avatar-modal-body">
          <view class="avatar-preview">
            <image class="avatar-preview-img" :src="token ? avatarUrl : tempAvatarUrl" mode="aspectFill"></image>
          </view>
          <view class="avatar-actions">
            <button class="action-btn change-avatar-btn" @tap="handleChooseAvatar">
              <uni-icons type="upload" size="20" color="#FFF"></uni-icons>
              <text>更换头像</text>
            </button>
            <button class="action-btn save-avatar-btn" @tap="handleSaveAvatar">
              <uni-icons type="download" size="20" color="#E6C45E"></uni-icons>
              <text>保存图片</text>
            </button>
          </view>
        </view>
      </view>
    </view>

    <!-- 规则介绍弹窗 -->
    <view class="modal-mask" v-if="showRuleModal" @tap="showRuleModal = false">
      <view class="modal-content" @tap.stop>
        <view class="modal-header">
          <text class="modal-title">规则介绍</text>
          <view class="modal-close" @tap.stop="showRuleModal = false">×</view>
        </view>
        <view class="modal-body">
          <text class="rule-text">
1. 登录后可修改个人头像和昵称
2. 退出登录将清空本地用户信息
3. 头像上传后会自动保存到服务器
4. 昵称修改需等待 500ms 防抖验证
          </text>
        </view>
      </view>
    </view>
    
    <!-- 电话热线弹窗 -->
    <view class="modal-mask" v-if="showPhoneModal" @tap="showPhoneModal = false">
      <view class="modal-content" @tap.stop style="width: 70%;">
        <view class="modal-header">
          <text class="modal-title">电话热线</text>
          <view class="modal-close" @tap.stop="showPhoneModal = false">×</view>
        </view>
        <view class="modal-body phone-modal-body">
          <view class="phone-info">
            <text class="person-name">唐老师</text>
            <text class="phone-number">15345188619</text>
          </view>
          <button class="call-btn" @tap.stop="showCallConfirm('15345188619')">
            立即拨打
          </button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { userApi, fileApi } from '@/utils/api';
import { baseUrl } from '@/utils/api';

const navHeight = ref(0);
const token = ref('');
const showRuleModal = ref(false);
const showPhoneModal = ref(false);
const showAvatarModal = ref(false); // 头像操作弹窗

const defaultAvatarUrl = '/static/images/default-avatar.png';
const avatarUrl = ref(defaultAvatarUrl);
const nickName = ref('');

// 临时头像和昵称（用于登录前选择）
const tempAvatarUrl = ref(defaultAvatarUrl);
const tempNickname = ref('');

// 防抖函数
const debounce = (fn, delay) => {
  let timer = null;
  return (...args) => {
    if (timer) clearTimeout(timer);
    timer = setTimeout(() => {
      fn.apply(this, args);
    }, delay);
  };
};

// ========== 头像和昵称处理（保留原有逻辑） ==========
// 处理头像点击 - 显示操作弹窗
const handleAvatarClick = () => {
  showAvatarModal.value = true;
};

// 选择头像 - 打开系统选择器
const handleChooseAvatar = () => {
  showAvatarModal.value = false;
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const tempFilePath = res.tempFilePaths[0];
      onChooseAvatar({ detail: { avatarUrl: tempFilePath } });
    },
    fail: (err) => {
      console.error('选择头像失败:', err);
      uni.showToast({ title: '选择失败，请重试', icon: 'none' });
    }
  });
};

// 保存头像图片
const handleSaveAvatar = () => {
  const currentAvatar = token ? avatarUrl.value : tempAvatarUrl.value;
  
  // 如果是网络图片，需要下载后保存
  if (currentAvatar.startsWith('http')) {
    uni.showLoading({ title: '下载中...' });
    
    uni.downloadFile({
      url: currentAvatar,
      success: (res) => {
        if (res.statusCode === 200) {
          saveImageToAlbum(res.tempFilePath);
        } else {
          uni.showToast({ title: '下载失败', icon: 'none' });
        }
      },
      fail: () => {
        uni.showToast({ title: '下载失败', icon: 'none' });
      },
      complete: () => {
        uni.hideLoading();
      }
    });
  } else {
    // 本地图片直接保存
    saveImageToAlbum(currentAvatar);
  }
};

// 保存图片到相册
const saveImageToAlbum = (filePath) => {
  // #ifdef MP-WEIXIN
  uni.saveImageToPhotosAlbum({
    filePath: filePath,
    success: () => {
      uni.showToast({ title: '保存成功', icon: 'success' });
      showAvatarModal.value = false;
    },
    fail: (err) => {
      console.error('保存失败:', err);
      if (err.errMsg.includes('auth deny')) {
        uni.showModal({
          title: '提示',
          content: '需要授权保存到相册，是否去设置？',
          success: (res) => {
            if (res.confirm) {
              uni.openSetting();
            }
          }
        });
      } else {
        uni.showToast({ title: '保存失败', icon: 'none' });
      }
    }
  });
  // #endif
  
  // #ifdef H5
  // H5 端使用下载方式
  const link = document.createElement('a');
  link.href = filePath;
  link.download = 'avatar_' + Date.now() + '.jpg';
  link.click();
  uni.showToast({ title: '开始下载', icon: 'success' });
  showAvatarModal.value = false;
  // #endif
};

// 上传头像到服务器（使用 Base64 方式，避免 CORS 警告）
const uploadAvatarToServer = async (tempAvatarPath) => {
  console.log('========== 开始上传头像 ==========');
  console.log('临时图片路径:', tempAvatarPath);
  
  try {
    // 将图片转换为 Base64
    let base64Data = null;
    
    // #ifdef MP-WEIXIN
    console.log('[MP-WEIXIN] 使用文件系统 API 读取 Base64');
    // 微信小程序：使用文件系统 API 读取为 Base64
    const fs = uni.getFileSystemManager();
    if (fs) {
      base64Data = await new Promise((resolve, reject) => {
        fs.readFile({
          filePath: tempAvatarPath,
          encoding: 'base64',
          success: (res) => {
            console.log('✓ 小程序读取文件成功，大小:', res.data.length);
            resolve('data:image/jpeg;base64,' + res.data);
          },
          fail: (err) => {
            console.error('✗ 小程序读取文件失败:', err);
            reject(err);
          }
        });
      });
    }
    // #endif
    
    // #ifdef H5
    console.log('[H5] 使用 FileReader 读取 Base64');
    // H5：使用 FileReader 读取为 Base64
    if (!base64Data) {
      base64Data = await new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = (e) => {
          console.log('✓ H5 FileReader 读取成功，大小:', e.target.result.length);
          resolve(e.target.result);
        };
        reader.onerror = () => {
          console.error('✗ H5 FileReader 读取失败');
          reject(new Error('读取文件失败'));
        };
        // 需要将 tempFilePath 转换为 File 对象
        // H5 的 tempFilePath 实际上是 Blob URL
        fetch(tempAvatarPath)
          .then(res => res.blob())
          .then(blob => {
            console.log('✓ H5 fetch blob 成功');
            reader.readAsDataURL(blob);
          })
          .catch(err => {
            console.error('✗ H5 fetch blob 失败:', err);
            reject(err);
          });
      });
    }
    // #endif
    
    console.log('Base64 数据准备完成，长度:', base64Data.length);
    console.log('开始调用后端 API...');
    
    // 调用 Base64 上传接口
    const result = await userApi.uploadAvatarBase64(base64Data);
    
    console.log('===== 后端响应 =====');
    console.log('返回路径:', result);
    
    // 更新头像显示，确保有默认值
    const newAvatarUrl = (result && typeof result === 'string') ? result : defaultAvatarUrl;
    console.log('新头像 URL:', newAvatarUrl);
    avatarUrl.value = newAvatarUrl + '?t=' + Date.now();
    
    // 同步更新本地缓存
    const userInfo = uni.getStorageSync('userInfo') || {};
    uni.setStorageSync('userInfo', {
      ...userInfo,
      avatarUrl: newAvatarUrl
    });
    
    // 发送全局事件，通知其他页面更新
    uni.$emit('userInfoUpdated', {
      avatarUrl: newAvatarUrl,
      nickName: nickName.value
    });
    
    uni.showToast({ title: '服务器同步成功', icon: 'success' });
    console.log('========== 上传流程结束 ==========');
  } catch (err) {
    console.error('========== 上传异常 ==========');
    console.error('错误信息:', err.message);
    console.error('完整错误:', err);
    throw new Error('头像上传失败，请重试');
  }
};

// 选择头像处理
const onChooseAvatar = async (e) => {
  const { avatarUrl: tempAvatarPath } = e.detail;
  
  if (!token.value) {
    // 未登录时，设置临时头像
    tempAvatarUrl.value = tempAvatarPath;
    console.log('未登录，设置临时头像:', tempAvatarPath);
  } else {
    // 已登录时，先更新本地显示，再异步上传到服务器
    try {
      // 1. 立即更新本地缓存和显示（无需等待后端）
      tempAvatarUrl.value = tempAvatarPath;
      avatarUrl.value = tempAvatarPath + '?t=' + Date.now();
      
      // 更新 localStorage
      const userInfo = uni.getStorageSync('userInfo') || {};
      uni.setStorageSync('userInfo', {
        ...userInfo,
        avatarUrl: tempAvatarPath
      });
      
      uni.showToast({ title: '头像已更新', icon: 'success' });
      
      // 2. 异步上传到服务器（不阻塞 UI）
      uploadAvatarToServer(tempAvatarPath).then((permanentAvatarUrl) => {
        console.log('后台上传成功，返回 URL:', permanentAvatarUrl);
        // 更新为服务器 URL
        const newUserInfo = uni.getStorageSync('userInfo') || {};
        uni.setStorageSync('userInfo', {
          ...newUserInfo,
          avatarUrl: permanentAvatarUrl
        });
        // 刷新显示（带时间戳）
        avatarUrl.value = permanentAvatarUrl + '?t=' + Date.now();
      }).catch((err) => {
        console.error('后台上传失败:', err);
        // 上传失败也不影响用户已经看到的头像
      });
      
    } catch (err) {
      console.error('更新头像失败:', err);
      uni.showToast({ title: '更新失败', icon: 'none' });
    }
  }
};

// 昵称更新逻辑
const updateNickname = async (newNickName) => {
  if (!token.value) {
    // 未登录时，只更新本地缓存
    const userInfo = uni.getStorageSync('userInfo') || {};
    uni.setStorageSync('userInfo', { ...userInfo, nickName: newNickName });
    return;
  }
  
  try {
    await userApi.updateNickname(newNickName);
    
    console.log('✓ 更新昵称成功');
    uni.showToast({ title: '更新成功', icon: 'success' });
    
    // 更新本地显示
    nickName.value = newNickName;
    
    // 同步更新本地缓存
    const userInfo = uni.getStorageSync('userInfo') || {};
    uni.setStorageSync('userInfo', { ...userInfo, nickName: newNickName });
    
    // 发送全局事件，通知其他页面更新
    uni.$emit('userInfoUpdated', {
      avatarUrl: avatarUrl.value,
      nickName: newNickName
    });
  } catch (err) {
    uni.showToast({ title: '更新昵称失败', icon: 'none' });
  }
};

const handleNicknameBlur = debounce((e) => {
  const newNickName = e.detail.value.trim();
  if (newNickName && newNickName !== nickName.value) {
    nickName.value = newNickName;
    updateNickname(newNickName);
  }
}, 500);

// 退出登录处理
const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        uni.removeStorageSync('token');
        uni.removeStorageSync('userInfo');
        token.value = '';
        avatarUrl.value = defaultAvatarUrl;
        nickName.value = '';
        tempAvatarUrl.value = defaultAvatarUrl;
        tempNickname.value = '';
        uni.showToast({ title: '退出成功', icon: 'success' });
      }
    }
  });
};

// 登录按钮处理（跳转到登录页）
const handleLoginButtonClick = () => {
  // 未登录时，跳转到登录/注册页面
  uni.navigateTo({
    url: '/pages/login/login'
  });
};

// 跳转到填写生日页面
const navigateToBirthday = () => {
  if (!token.value) {
    uni.showToast({ title: '请先登录', icon: 'none' });
    return;
  }
  uni.navigateTo({
    url: '/pages/birthday/birthday'
  });
};

// ========== 电话调用相关功能（保留） ==========
const showCallConfirm = (phoneNumber) => {
  if (!phoneNumber || phoneNumber === "暂无" || phoneNumber.trim() === "") {
    uni.showToast({
      title: "暂无可用电话号码",
      icon: "none",
      duration: 2000
    });
    return;
  }

  uni.showModal({
    title: "拨打电话",
    content: `是否确认拨打：${phoneNumber}`,
    confirmText: "拨打",
    cancelText: "取消",
    success: (res) => {
      if (res.confirm) {
        uni.makePhoneCall({
          phoneNumber: phoneNumber
        });
        showPhoneModal.value = false;
      } else if (res.cancel) {
        uni.showToast({
          title: "已取消拨号",
          icon: "none",
          duration: 1500
        });
      }
    }
  });
};

const callPhone = (phoneNumber) => {
  uni.makePhoneCall({
    phoneNumber: phoneNumber,
    success: () => {
      console.log('拨号成功');
    },
    fail: (err) => {
      console.error('拨打电话失败：', err);
      if (err.errMsg.includes("cancel")) {
        uni.showToast({ title: "已取消拨号", icon: "none" });
      } else {
        uni.showToast({ title: "拨号失败，请重试", icon: "none" });
      }
    }
  });
};

// ========== 页面生命周期 ==========
onMounted(() => {
  loadUserInfo();
  
  // 监听页面每次显示时刷新（用于登录后更新）
  uni.$on('refreshUserInfo', () => {
    loadUserInfo();
  });
});

// 加载用户信息的封装函数
const loadUserInfo = () => {
  const localToken = uni.getStorageSync('token') || '';
  const localUserInfo = uni.getStorageSync('userInfo') || {};
  
  if (localToken) {
    token.value = localToken;
    // 添加时间戳防止缓存，确保有默认值
    const avatar = localUserInfo.avatarUrl || defaultAvatarUrl;
    avatarUrl.value = avatar + (avatar.includes('?') ? '&' : '?t=') + Date.now();
    nickName.value = localUserInfo.nickName || '';
    
    // 如果有 token 但没有用户信息，尝试从后端获取
    if (!localUserInfo.avatarUrl || !localUserInfo.nickName) {
      fetchUserInfo();
    }
  }
};

// 从后端获取用户信息
const fetchUserInfo = async () => {
  try {
    const result = await userApi.getUserInfo();
    
    console.log('获取用户信息响应:', result);
    
    // 添加时间戳防止缓存，确保有默认值
    const avatar = result.avatar || defaultAvatarUrl;
    avatarUrl.value = avatar + (avatar.includes('?') ? '&' : '?t=') + Date.now();
    nickName.value = result.username || result.realName || '';
    
    // 保存到本地缓存
    uni.setStorageSync('userInfo', {
      avatarUrl: result.avatar || defaultAvatarUrl,
      nickName: result.username || result.realName || '',
      ...result
    });
    
    console.log('✓ 用户信息获取成功');
  } catch (error) {
    console.error('✗ 获取用户信息失败:', error);
  }
};
</script>

<style scoped>
/* 整体背景使用奶油色 */
.mine-page {
  background-color: #FFFDF5;
  min-height: 100vh;
}

.content {
  padding: 0 32rpx 60rpx;
}

/* 用户信息区域 - 暖色渐变背景 */
.user-info {
  background: linear-gradient(135deg, #F9F0D5, #F7E8C4);
  padding: 48rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  border-radius: 48rpx;
  margin-bottom: 32rpx;
  box-shadow: 0 8rpx 20rpx rgba(230, 196, 94, 0.15);
  border: 1rpx solid #F0E6CC;
}

/* 头像按钮样式 - 去除默认边框 */
.avatar-wrapper {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  overflow: hidden;
  background-color: #FFFFFF;
  padding: 0;
  margin-bottom: 24rpx;
  border: none !important;
  background: transparent !important;
  box-shadow: 0 4rpx 12rpx rgba(92, 82, 55, 0.1);
}

.avatar-wrapper::after {
  border: none !important;
}

.avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 2rpx solid #E6C45E;
}

/* 昵称输入容器 */
.nickname-container {
  width: 500rpx;
  background-color: rgba(230, 196, 94, 0.15);
  border-radius: 60rpx;
  padding: 0 32rpx;
  border: 1rpx solid #F0E6CC;
}

.nickname-input {
  width: 100%;
  height: 80rpx;
  line-height: 80rpx;
  color: #5C5237;
  font-size: 32rpx;
  text-align: center;
}

/* 登录/退出按钮卡片 */
.func-list {
  margin-bottom: 24rpx;
}

.func-list .func-item {
  background-color: #FFFFFF;
  border-radius: 32rpx;
  padding: 32rpx 40rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 32rpx;
  color: #5C5237;
  font-weight: 500;
  box-shadow: 0 4rpx 12rpx rgba(92, 82, 55, 0.06);
  border: 1rpx solid #F0E6CC;
  transition: all 0.2s;
}

.func-list .func-item:active {
  background-color: #FFFDF5;
  transform: scale(0.98);
}

/* 退出按钮特殊样式 */
.logout-btn {
  border-left: 4rpx solid #ff6b6b;
}

.logout-btn text {
  color: #ff6b6b;
  font-weight: 600;
}

/* 功能卡片组 */
.func-card {
  background-color: #FFFFFF;
  border-radius: 32rpx;
  overflow: hidden;
  border: 1rpx solid #F0E6CC;
  box-shadow: 0 4rpx 12rpx rgba(92, 82, 55, 0.06);
}

.func-card .func-item {
  padding: 32rpx 40rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 32rpx;
  color: #5C5237;
  font-weight: 500;
  border-bottom: 1rpx solid #F0E6CC;
  transition: background-color 0.2s;
}

.func-card .func-item:last-child {
  border-bottom: none;
}

.func-card .func-item:active {
  background-color: #FFFDF5;
}

/* 弹窗遮罩 */
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(92, 82, 55, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
  pointer-events: auto;
}

/* 弹窗内容 */
.modal-content {
  width: 85%;
  max-width: 600rpx;
  background-color: #FFFFFF;
  border-radius: 32rpx;
  overflow: hidden;
  pointer-events: auto;
  border: 1rpx solid #F0E6CC;
}

.modal-header {
  padding: 28rpx 32rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1rpx solid #F0E6CC;
}

.modal-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #E6C45E;
}

.modal-close {
  font-size: 40rpx;
  color: #B3A47D;
  width: 48rpx;
  height: 48rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  pointer-events: auto;
  border-radius: 50%;
  background-color: rgba(179, 164, 125, 0.1);
}

.modal-close:active {
  background-color: rgba(179, 164, 125, 0.2);
  color: #5C5237;
}

.modal-body {
  padding: 32rpx;
  max-height: 60vh;
  overflow-y: auto;
}

/* 头像操作弹窗特殊样式 */
.avatar-modal {
  width: 70%;
  max-width: 500rpx;
}

.avatar-modal-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 30rpx;
}

.avatar-preview {
  width: 200rpx;
  height: 200rpx;
  border-radius: 50%;
  overflow: hidden;
  margin-bottom: 40rpx;
  border: 4rpx solid #E6C45E;
  box-shadow: 0 8rpx 24rpx rgba(230, 196, 94, 0.3);
}

.avatar-preview-img {
  width: 100%;
  height: 100%;
}

.avatar-actions {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.action-btn {
  width: 100%;
  height: 88rpx;
  border-radius: 48rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12rpx;
  font-size: 32rpx;
  font-weight: 500;
  border: none;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.action-btn:active {
  transform: scale(0.96);
}

.change-avatar-btn {
  background: linear-gradient(135deg, #E6C45E, #D9B341);
  color: #FFF;
}

.save-avatar-btn {
  background-color: #FFF;
  color: #E6C45E;
  border: 2rpx solid #E6C45E;
}

.rule-text {
  font-size: 28rpx;
  line-height: 1.6;
  color: #5C5237;
  white-space: pre-line;
}

/* 电话热线弹窗样式 */
.phone-modal-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 30rpx;
}

.phone-info {
  text-align: center;
  margin-bottom: 40rpx;
}

.person-name {
  display: block;
  font-size: 32rpx;
  color: #5C5237;
  margin-bottom: 15rpx;
  font-weight: 500;
}

.phone-number {
  display: block;
  font-size: 40rpx;
  color: #E6C45E;
  font-weight: bold;
  letter-spacing: 2rpx;
}

.call-btn {
  width: 80%;
  height: 88rpx;
  line-height: 88rpx;
  background-color: #E6C45E;
  color: #5C5237;
  border-radius: 48rpx;
  font-size: 32rpx;
  font-weight: 500;
  border: none;
  box-shadow: 0 4rpx 12rpx rgba(230, 196, 94, 0.3);
}

.call-btn:active {
  background-color: #D9B341;
  transform: scale(0.96);
}
</style>