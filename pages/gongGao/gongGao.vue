<template>
  <view class="gonggao-page">
    <view class="navbar-fixed" :style="{ backgroundColor: '#E6C45E' }">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      
      <view class="title-bar" :style="{ height: titleBarHeight + 'px' }">
        <view class="nav-left" @click="goBack" :style="{ width: navSideWidth + 'px' }">
          <view class="back-arrow"></view>
        </view>
        <view class="nav-title">校园公告中心</view>
        <view class="nav-right" :style="{ width: navSideWidth + 'px' }"></view>
      </view>
    </view>
    
    <view class="content" :style="{ paddingTop: (statusBarHeight + titleBarHeight) + 'px' }">
      
      <view class="directory-box">
        <view class="directory-grid">
          <view 
            v-for="(label, key) in typeMap" 
            :key="key"
            class="directory-item" 
            :class="{ active: selectedTopic === key }" 
            @click="selectTopic(key)"
          >
            <text class="item-text">{{ label }}</text>
            <view class="active-dot" v-if="selectedTopic === key"></view>
          </view>
        </view>
        <view v-if="selectedTopic" class="reset-btn" @click="selectedTopic = ''">显示全部公告</view>
      </view>
      
      <view class="topic-list">
        <view class="art-card" v-for="item in filteredGonggaoList" :key="item.id">
          <view class="card-side">
            <view class="dot yellow"></view>
            <view class="dot-ring"></view>
          </view>
          
          <view class="card-main">
            <view class="card-header">
              <text class="art-tag">{{ item.type }}</text>
              <text class="art-date">{{ formatSimpleTime(item.publish_time) }}</text>
            </view>
            <view class="art-title">{{ item.title }}</view>
            <view class="art-content">{{ item.content }}</view>
            <view class="art-footer">
              <text>时刻关注校园动态</text>
            </view>
          </view>
        </view>

        <view v-if="filteredGonggaoList.length === 0" class="empty-state">
          <view class="empty-art-box">
            <view class="empty-line"></view>
          </view>
          <text>暂时没有相关公告内容</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { announcementApi } from '@/utils/api';

// 导航栏高度状态
const statusBarHeight = ref(0);
const titleBarHeight = ref(44);
const navSideWidth = ref(100);

const selectedTopic = ref('');

// 映射关系
const typeMap = {
  'tiyu': '体育',
  'meiyu': '美育',
  'laodong': '劳动',
  'xinli': '心理',
  'jinshi': '近视',
  'tizhong': '体重',
  'shipin': '食品',
  'shengming': '生命'
};

// 公告数据
const gonggaoList = ref([]);

// 导航栏动态适配逻辑
const initNavigation = () => {
  const systemInfo = uni.getSystemInfoSync();
  statusBarHeight.value = systemInfo.statusBarHeight;
  
  // #ifdef MP-WEIXIN
  const menuButton = uni.getMenuButtonBoundingClientRect();
  // 计算标题栏高度：确保文字在胶囊按钮正中间
  titleBarHeight.value = menuButton.height + (menuButton.top - systemInfo.statusBarHeight) * 2;
  // 计算侧边对齐宽度：利用胶囊按钮到右边缘的距离，在左侧做等量偏移实现真正居中
  navSideWidth.value = systemInfo.screenWidth - menuButton.left;
  // #endif
};

// 加载公告列表
const loadAnnouncements = async () => {
  try {
    // 调用后端 API 获取公告
    const announcements = await announcementApi.getAnnouncements({});
    if (announcements && announcements.length > 0) {
      gonggaoList.value = announcements.map(item => ({
        id: item.id,
        title: item.title,
        content: item.content,
        type: item.type || '系统通知',
        publish_time: item.publishTime || item.publish_time
      }));
    } else {
      // 使用默认数据
      setDefaultAnnouncements();
    }
  } catch (error) {
    console.error('加载公告失败:', error);
    // 使用默认数据
    setDefaultAnnouncements();
  }
};

// 设置默认公告（模拟数据）
const setDefaultAnnouncements = () => {
  gonggaoList.value = [
    { id: 1, title: '系统更新公告', content: '系统将于 2026 年 3 月 20 日进行优化维护，期间部分功能可能受限。', type: '系统通知', publish_time: '2026-03-18 10:00:00' },
    { id: 2, title: '心理健康讲座', content: '邀请资深心理咨询师开展考前压力疏导讲座，欢迎同学们参加。', type: '心理健康', publish_time: '2026-03-15 09:30:00' },
    { id: 3, title: '新学期心理测评', content: '本周将启动全体学生心理健康普查，请在规定时间内完成问卷。', type: '心理健康', publish_time: '2026-03-01 14:00:00' },
    { id: 4, title: '春季运动会报名', content: '学校春季运动会将于下月举行，请各班体育委员提交报名表。', type: '体育公告', publish_time: '2026-03-10 16:00:00' },
    { id: 5, title: '校园绘画大赛', content: '美育中心举办校园写生比赛，入选作品将在图书馆大厅展出。', type: '美育空间', publish_time: '2026-03-20 11:00:00' },
    { id: 6, title: '校园农场实践', content: '劳动课外实践基地开放预约，同学们可体验播种与耕作。', type: '劳动教育', publish_time: '2026-03-15 14:00:00' },
    { id: 7, title: '爱眼日检查', content: '校医务室将联合专业机构开展视力筛查，请按年级顺序参与。', type: '近视防控', publish_time: '2026-03-18 15:00:00' },
    { id: 8, title: '健康减重指导', content: '针对超重学生开展科学健身与饮食干预方案，名额有限。', type: '体重管理', publish_time: '2026-03-12 10:00:00' },
    { id: 9, title: '食堂卫生监督', content: '本周将对校园餐厅进行食品安全抽检，结果将面向全校公示。', type: '食品安全', publish_time: '2026-03-20 09:00:00' },
    { id: 10, title: '消防演习通知', content: '为强化生命安全意识，宿舍区将于周五进行疏散演练。', type: '生命安全教育', publish_time: '2026-03-22 14:00:00' }
  ];
};

const filteredGonggaoList = computed(() => {
  let list = [...gonggaoList.value];
  if (selectedTopic.value) {
    const targetKey = typeMap[selectedTopic.value];
    list = list.filter(item => item.type.includes(targetKey));
  }
  return list.sort((a, b) => new Date(b.publish_time) - new Date(a.publish_time));
});

const selectTopic = (topic) => {
  selectedTopic.value = (selectedTopic.value === topic) ? '' : topic;
};

const formatSimpleTime = (timeString) => {
  const date = new Date(timeString);
  return `${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`;
};

const goBack = () => uni.navigateBack();

onMounted(() => {
  initNavigation();
  loadAnnouncements();
});
</script>

<style scoped>
.gonggao-page { background-color: #FFFDF5; min-height: 100vh; }

/* 导航栏物理对齐样式 */
.navbar-fixed {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 1000;
}

.title-bar {
  display: flex;
  align-items: center;
  position: relative;
}

.nav-left {
  height: 100%;
  display: flex;
  align-items: center;
  padding-left: 30rpx;
  box-sizing: border-box;
}

.nav-title {
  flex: 1;
  text-align: center;
  color: #FFFFFF;
  font-size: 32rpx;
  font-weight: bold;
}

.back-arrow {
  width: 18rpx;
  height: 18rpx;
  border-left: 4rpx solid #FFFFFF;
  border-bottom: 4rpx solid #FFFFFF;
  transform: rotate(45deg);
}

/* 内容区域样式 */
.content {
  box-sizing: border-box;
}

.directory-box {
  padding: 30rpx; background-color: #FFF; border-radius: 0 0 40rpx 40rpx;
  margin-bottom: 30rpx; box-shadow: 0 10rpx 30rpx rgba(230, 196, 94, 0.1);
}
.directory-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20rpx; }
.directory-item {
  height: 70rpx; background-color: #FFFDF5; border-radius: 15rpx;
  display: flex; align-items: center; justify-content: center;
  border: 1rpx solid #F0E6CC; transition: all 0.2s;
}
.item-text { font-size: 24rpx; color: #8C7E52; font-weight: bold; }
.directory-item.active { background-color: #E6C45E; border-color: #E6C45E; }
.directory-item.active .item-text { color: #FFF; }
.reset-btn { text-align: center; font-size: 22rpx; color: #D6C8A1; margin-top: 20rpx; text-decoration: underline; }

.topic-list { padding: 0 30rpx 60rpx; display: flex; flex-direction: column; gap: 30rpx; }
.art-card {
  background-color: #FFF; border-radius: 40rpx 15rpx 40rpx 15rpx;
  display: flex; padding: 30rpx; border: 1rpx solid #F0E6CC;
  box-shadow: 0 8rpx 20rpx rgba(220, 210, 170, 0.1);
}
.card-side { width: 40rpx; display: flex; flex-direction: column; gap: 12rpx; }
.dot.yellow { width: 14rpx; height: 14rpx; background-color: #E6C45E; border-radius: 50%; }
.dot-ring { width: 14rpx; height: 14rpx; border: 3rpx solid #F7F0D5; border-radius: 50%; }

.card-main { flex: 1; padding-left: 10rpx; }
.card-header { display: flex; justify-content: space-between; margin-bottom: 15rpx; }
.art-tag { font-size: 20rpx; color: #B3A47D; background-color: #FFFAEA; padding: 4rpx 16rpx; border-radius: 8rpx; font-weight: bold; }
.art-date { font-size: 22rpx; color: #D6C8A1; }
.art-title { font-size: 30rpx; font-weight: bold; color: #5C5237; margin-bottom: 12rpx; }
.art-content { font-size: 26rpx; color: #8C7E52; line-height: 1.5; margin-bottom: 20rpx; }
.art-footer { font-size: 22rpx; color: #D9B341; border-top: 1rpx dashed #F7F0D5; padding-top: 15rpx; }

/* 纯 CSS 几何图形空状态 */
.empty-state { text-align: center; padding-top: 120rpx; color: #D6C8A1; font-size: 26rpx; }
.empty-art-box { width: 100rpx; height: 100rpx; background-color: #F7F0D5; border-radius: 30rpx; margin: 0 auto 30rpx; display: flex; align-items: center; justify-content: center; }
.empty-line { width: 40rpx; height: 6rpx; background-color: #E6C45E; border-radius: 3rpx; }
</style>