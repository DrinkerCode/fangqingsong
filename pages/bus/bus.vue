<template>
  <view class="page-container">
    <view class="header">
      <text class="header-title">班车时刻表</text>
    </view>

    <view class="main-content">
      <view class="route-section">
        <view class="section-header">
          <view class="route-indicator"></view>
          <text class="section-title">校区 A → 校区 B</text>
        </view>
        
        <view class="bus-card">
          <view class="table-head">
            <view class="cell">发车时间</view>
            <view class="cell">预计到达</view>
          </view>
          <view class="table-body">
            <view class="table-row" v-for="bus in aToBBuses" :key="bus.id">
              <view class="cell time-emphasis">{{ bus.departure_time }}</view>
              <view class="cell">{{ bus.arrival_time }}</view>
            </view>
          </view>
        </view>
      </view>
      
      <view class="route-section">
        <view class="section-header">
          <view class="route-indicator gold"></view>
          <text class="section-title">校区 B → 校区 A</text>
        </view>
        
        <view class="bus-card">
          <view class="table-head">
            <view class="cell">发车时间</view>
            <view class="cell">预计到达</view>
          </view>
          <view class="table-body">
            <view class="table-row" v-for="bus in bToABuses" :key="bus.id">
              <view class="cell time-emphasis">{{ bus.departure_time }}</view>
              <view class="cell">{{ bus.arrival_time }}</view>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-tips">
        <text>温馨提示：请提前5分钟到站等候鸭</text>
      </view>
    </view>
  </view>
</template>

<script>
import { ref, onMounted, computed } from 'vue';
import { busApi } from '@/utils/api';

export default {
  data() {
    return {
      busSchedule: []
    };
  },
  computed: {
    aToBBuses() {
      return this.busSchedule
        .filter(bus => bus.from_campus_id === 1 && bus.to_campus_id === 2)
        .sort((a, b) => a.departure_time.localeCompare(b.departure_time));
    },
    bToABuses() {
      return this.busSchedule
        .filter(bus => bus.from_campus_id === 2 && bus.to_campus_id === 1)
        .sort((a, b) => a.departure_time.localeCompare(b.departure_time));
    }
  },
  async mounted() {
    await this.loadBusSchedules();
  },
  methods: {
    async loadBusSchedules() {
      try {
        // 调用后端 API 获取班车时刻
        const schedules = await busApi.getBusSchedules();
        if (schedules && schedules.length > 0) {
          this.busSchedule = schedules;
        } else {
          // 使用默认数据
          this.setDefaultBusSchedule();
        }
      } catch (error) {
        console.error('加载班车时刻失败:', error);
        // 使用默认数据
        this.setDefaultBusSchedule();
      }
    },
    setDefaultBusSchedule() {
      // 模拟数据
      this.busSchedule = [
        { id: 1, from_campus_id: 1, to_campus_id: 2, departure_time: '07:30', arrival_time: '08:00' },
        { id: 2, from_campus_id: 1, to_campus_id: 2, departure_time: '09:00', arrival_time: '09:30' },
        { id: 3, from_campus_id: 1, to_campus_id: 2, departure_time: '11:30', arrival_time: '12:00' },
        { id: 4, from_campus_id: 2, to_campus_id: 1, departure_time: '14:00', arrival_time: '14:30' },
        { id: 5, from_campus_id: 2, to_campus_id: 1, departure_time: '16:30', arrival_time: '17:00' },
        { id: 6, from_campus_id: 2, to_campus_id: 1, departure_time: '18:30', arrival_time: '19:00' }
      ];
    }
  }
};
</script>

<style scoped>
/* 基础配色修复 */
.page-container {
  min-height: 100vh;
  background-color: #FFFDF5;
  color: #5C5237;
}

/* 顶部导航 */
.header {
  background-color: #E6C45E;
  color: #FFFFFF;
  padding: 40rpx 20rpx 30rpx;
  text-align: center;
  box-shadow: 0 4rpx 12rpx rgba(230, 196, 94, 0.15);
}

.header-title {
  font-size: 36rpx;
  font-weight: 900;
  letter-spacing: 2rpx;
}

.main-content {
  padding: 30rpx;
}

/* 路线标题区 */
.route-section {
  margin-bottom: 50rpx;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
  padding-left: 10rpx;
}

.route-indicator {
  width: 12rpx;
  height: 30rpx;
  background-color: #E6C45E;
  border-radius: 6rpx;
  margin-right: 16rpx;
}
.route-indicator.gold { background-color: #D9B341; }

.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #5C5237;
}

/* 班车卡片/表格 */
.bus-card {
  background-color: #FFFFFF;
  border-radius: 36rpx;
  overflow: hidden;
  box-shadow: 0 8rpx 24rpx rgba(220, 210, 170, 0.2);
  border: 1rpx solid #F0E6CC;
}

.table-head {
  display: flex;
  background-color: #F7F0D5; /* 奶油黄表头 */
  color: #8F815E;
  font-weight: bold;
}

.table-row {
  display: flex;
  border-bottom: 1rpx solid #FFFDF5;
}

.table-row:last-child {
  border-bottom: none;
}

/* 斑马纹 */
.table-row:nth-child(even) {
  background-color: #FFFDF9;
}

.cell {
  flex: 1;
  padding: 24rpx 10rpx;
  text-align: center;
  font-size: 28rpx;
}

.table-head .cell {
  font-size: 26rpx;
  padding: 20rpx 10rpx;
}

.time-emphasis {
  color: #D9B341;
  font-weight: 900;
  font-size: 32rpx;
}

/* 底部提示 */
.bottom-tips {
  text-align: center;
  margin-top: 20rpx;
}

.bottom-tips text {
  font-size: 24rpx;
  color: #D6C8A1;
  font-weight: bold;
}
</style>