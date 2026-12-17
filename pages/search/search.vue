<template>
  <view class="search-page">
    <view class="status-bar" :style="{ height: statusBarHeight + 'px' }"></view>

    <view class="search-header">
      <view class="search-input-container">
        <view class="icon-search-box">
          <view class="search-circle"></view>
          <view class="search-handle"></view>
        </view>
        
        <input 
          type="text" 
          class="search-input" 
          placeholder="发现更多美好..." 
          placeholder-style="color: #D6C8A1"
          v-model="searchText"
          @input="onSearch"
        />
        
        <view class="clear-wrap" @click="clearSearch" v-if="searchText">
          <view class="clear-circle">
            <view class="line p1"></view>
            <view class="line p2"></view>
          </view>
        </view>
      </view>
      <view class="cancel-text" @click="goBack">取消</view>
    </view>
    
    <view class="content">
      <view class="result-list" v-if="searchResults.length > 0">
        <view 
          class="result-card" 
          v-for="(item, index) in searchResults" 
          :key="index"
          @click="handleItemClick(item)"
        >
          <text class="result-text">{{ item }}</text>
          <view class="arrow-right"></view>
        </view>
      </view>
      
      <view class="empty-state" v-else>
        <view class="empty-icon"></view>
        <text class="empty-text">这里空空如也，换个词试试吧</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';

const statusBarHeight = ref(20);
const searchText = ref('');
const searchResults = ref([]);

// 热门搜索关键词（可以从后端获取）
const hotKeywords = ['打卡攻略', '三江学院美食', '今日签到提醒', '柠檬味心情'];

onMounted(() => {
  const info = uni.getSystemInfoSync();
  statusBarHeight.value = info.statusBarHeight || 20;
  // 初始化显示热门搜索
  searchResults.value = hotKeywords;
});

const goBack = () => uni.navigateBack();

const clearSearch = () => {
  searchText.value = '';
  searchResults.value = hotKeywords;
};

const onSearch = async (e) => {
  const keyword = e.detail.value;
  
  if (!keyword || keyword.trim() === '') {
    searchResults.value = hotKeywords;
    return;
  }
  
  try {
    // TODO: 调用后端搜索 API
    // const results = await searchApi.search({ keyword });
    // searchResults.value = results;
    
    // 临时前端搜索模拟
    await new Promise(resolve => setTimeout(resolve, 300));
    
    // 简单的本地过滤
    const allItems = [
      '打卡攻略', '三江学院美食', '今日签到提醒', '柠檬味心情',
      '心理健康讲座', '春季运动会', '校园绘画大赛', '图书馆开放时间'
    ];
    searchResults.value = allItems.filter(item => item.includes(keyword));
    
  } catch (error) {
    console.error('搜索失败:', error);
    searchResults.value = [];
  }
};

const handleItemClick = (item) => {
  console.log('点击了结果:', item);
  // TODO: 根据搜索结果类型跳转到不同页面
};
</script>

<style scoped>
.search-page {
  background-color: #FFFDF9;
  min-height: 100vh;
}

/* 头部搜索栏 */
.search-header {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  background: linear-gradient(180deg, #E6C45E, #EDD182);
  box-shadow: 0 4rpx 20rpx rgba(230, 196, 94, 0.1);
}

.search-input-container {
  flex: 1;
  display: flex;
  align-items: center;
  background-color: #ffffff;
  border-radius: 40rpx;
  padding: 0 24rpx;
  height: 72rpx;
  margin-right: 24rpx;
  border: 2rpx solid #FDF5E6;
}

/* CSS 搜索图标 */
.icon-search-box {
  width: 32rpx;
  height: 32rpx;
  position: relative;
  margin-right: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.search-circle {
  width: 20rpx;
  height: 20rpx;
  border: 3.5rpx solid #E6C45E;
  border-radius: 50%;
}
.search-handle {
  width: 10rpx;
  height: 3.5rpx;
  background-color: #E6C45E;
  position: absolute;
  bottom: 2rpx;
  right: 0rpx;
  transform: rotate(45deg);
  border-radius: 2rpx;
}

.search-input {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: #5C5237;
}

/* CSS 清除按钮 */
.clear-wrap {
  padding: 10rpx;
}
.clear-circle {
  width: 30rpx;
  height: 30rpx;
  background-color: #F7F0D5;
  border-radius: 50%;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}
.clear-circle .line {
  width: 16rpx;
  height: 2rpx;
  background-color: #ffffff;
  position: absolute;
}
.p1 { transform: rotate(45deg); }
.p2 { transform: rotate(-45deg); }

.cancel-text {
  font-size: 30rpx;
  color: #ffffff;
  font-weight: 900;
}

/* 结果列表 */
.content {
  padding: 30rpx;
}

.result-card {
  background-color: #ffffff;
  padding: 35rpx 30rpx;
  border-radius: 30rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border: 2rpx solid #FDF5E6;
  box-shadow: 0 8rpx 20rpx rgba(230, 196, 94, 0.05);
}

.result-text {
  font-size: 28rpx;
  color: #5C5237;
  font-weight: 500;
}

/* CSS 箭头 */
.arrow-right {
  width: 14rpx;
  height: 14rpx;
  border-top: 3rpx solid #D6C8A1;
  border-right: 3rpx solid #D6C8A1;
  transform: rotate(45deg);
}

/* 空状态 */
.empty-state {
  padding-top: 200rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.empty-icon {
  width: 120rpx;
  height: 120rpx;
  background-color: #FDF5E6;
  border-radius: 50%;
  margin-bottom: 30rpx;
  border: 4rpx dashed #E6C45E;
}

.empty-text {
  color: #B3A47D;
  font-size: 26rpx;
}
</style>