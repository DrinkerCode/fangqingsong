<template>
  <view class="custom-navbar" :style="{ height: navHeight + 'px' }">
    <view class="navbar-content" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-title">{{ title }}</view>
      <view class="navbar-left" v-if="showLeft" @click="leftClick">
        {{ leftText }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';

// 接收父组件参数
const props = defineProps({
  title: {
    type: String,
    default: '页面标题'
  },
  showLeft: {
    type: Boolean,
    default: false
  },
  leftText: {
    type: String,
    default: '按钮'
  },
});

// 向父组件传递事件
const emit = defineEmits(['leftClick']);
const leftClick = () => {
  emit('leftClick');
};

// 导航栏高度相关
const statusBarHeight = ref(0);
const navHeight = ref(0);

onMounted(() => {
  // 使用微信新API获取窗口信息（替代 uni.getSystemInfoSync()）
  const windowInfo = wx.getWindowInfo(); 
  // 从窗口信息中获取状态栏高度
  statusBarHeight.value = windowInfo.statusBarHeight;
  
  // 计算导航栏总高度（状态栏高度 + 导航栏内容高度44px）
  navHeight.value = statusBarHeight.value + 44;
});
</script>

<style scoped>
.custom-navbar {
  width: 100%;
  background-color: #E6C45E; /* 主色调暖黄 */
  position: fixed;
  top: 0;
  left: 0;
  z-index: 999;
}

.navbar-content {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  box-sizing: border-box;
}

.navbar-title {
  color: #5C5237; /* 大地色文字 */
  font-size: 36rpx;
  font-weight: bold;
}

.navbar-left {
  position: absolute;
  left: 30rpx;
  color: #5C5237; /* 大地色文字 */
  font-size: 32rpx;
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
  background-color: rgba(92, 82, 55, 0.15); /* 半透明大地色背景 */
}
</style>