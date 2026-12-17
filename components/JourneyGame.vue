<template>
  <view class="journey-container">
    <!-- 标题栏 -->
    <view class="journey-header">
      <view class="header-back" @tap="goBack">← 返回</view>
      <text class="header-title">🌊 {{ selectedPeriod.name }}海丝航行</text>
      <text class="voyage-mode" style="color: #4CAF50">
        航行模式
      </text>
    </view>
    
    <!-- 航行地图区域 -->
    <view class="journey-content">
      <!-- 左边：港口航线图 -->
      <view class="port-map-container">
        <text class="section-title">🚢 航行路线</text>
        
        <view class="port-map">
          <view class="route-background">
            <view class="vertical-line"></view>
            
            <view class="port-nodes">
              <view 
                v-for="(port, index) in routePoints" 
                :key="index"
                class="port-node"
                :class="{ 
                  'active': index === currentStep, 
                  'passed': index < currentStep,
                  'start': index === 0,
                  'end': index === routePoints.length - 1
                }"
                :style="{ top: getPortPosition(index) }"
              >
                <view class="port-circle">
                  <text class="port-icon">{{ getPortIcon(index) }}</text>
                </view>
                
                <view class="port-label">
                  <text class="port-name">{{ getPointName(port) }}</text>
                  
                  <!-- 航行时的各种状态 -->
                  <text v-if="currentStep === 0 && index === 0" 
                        class="sail-indicator">(航行起点)</text>
                        
                  <text v-if="index === currentStep && currentStep > 0 && currentStep < routePoints.length - 1" 
                        class="sail-indicator">(航行中)</text>
                        
                  <text v-if="index === routePoints.length - 1 && currentStep === routePoints.length - 1" 
                        class="sail-indicator">(航行终点)</text>
                </view>
                
                <view 
                  v-if="index < routePoints.length - 1" 
                  class="node-connector"
                  :style="{ height: getConnectorHeight(index) }"
                  :class="{ 'active': index < currentStep }"
                ></view>
              </view>
            </view>
            
            <!-- 移动的小船动画 -->
            <view 
              class="moving-ship" 
              :style="getShipStyle()"
              :class="{ 'moving': isShipMoving }"
            >
              <text class="ship-emoji">🚢</text>
            </view>
          </view>
        </view>
        
        <view class="progress-indicator">
          <text class="progress-text">航行进度：</text>
          <view class="progress-bar">
            <view 
              class="progress-fill" 
              :style="{ width: getProgressPercentage() + '%' }"
            ></view>
          </view>
          <text class="progress-percentage">{{ getProgressPercentage() }}%</text>
        </view>
      </view>
      
      <!-- 右边：控制区域 -->
      <view class="journey-controls">
        <view class="current-location-card">
          <text class="card-title">📍 当前位置</text>
          <text class="location-name">{{ currentLocation }}</text>
          <text class="location-step">
            航行进度：第 {{ currentStep + 1 }} 步 / 共 {{ routePoints.length }} 步
          </text>
        </view>
        
        <!-- 航行按钮 -->
        <button 
          class="sail-button" 
          :class="{ 
            'disabled': !canSail,
            'end': isAtDestination
          }"
          @tap="handleSailForward"
        >
          <text class="btn-icon">{{ getButtonIcon() }}</text>
          <text class="btn-text">{{ getButtonText() }}</text>
        </button>
        
        <!-- 完成航行控制 -->
        <view class="voyage-controls" v-if="isAtDestination">
          <button class="control-btn new-btn" @tap="handleSelectOther">
            <text class="control-icon">🗺️</text>
            <text class="control-text">选择其他航线</text>
          </button>
        </view>
        
        <view class="impact-card" v-if="currentStep > 0">
          <text class="impact-title">📈 航行带来的影响</text>
          <view class="impact-content">
            <text class="impact-text">{{ getCurrentImpact() }}</text>
          </view>
        </view>
        
        <view class="cabin-preview" @tap="showCabin">
          <view class="cabin-header">
            <text class="cabin-title">🛳️ 船舱</text>
            <text class="cabin-count">{{ cabinGoods.length }}/50</text>
          </view>
          <view class="cabin-items">
            <!-- 显示最后获得的3件商品 -->
            <view 
              v-for="(good, index) in cabinGoods.slice(-3)" 
              :key="index"
              class="cabin-item"
            >
              <text class="item-emoji">{{ getGoodEmoji(good.category) }}</text>
            </view>
            <view v-if="cabinGoods.length > 3" class="cabin-more">
              +{{ cabinGoods.length - 3 }}
            </view>
          </view>
        </view>
        

      </view>
    </view>
    
  </view>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  selectedPeriod: {
    type: Object,
    default: () => ({})
  },
  currentStep: {
    type: Number,
    default: 0
  },
  canSail: {
    type: Boolean,
    default: true
  },
  cabinGoods: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits([
  'sail-forward',
  'new-journey',
  'open-cabin',
  'go-back'
])

// 状态
const showRewardPanel = ref(false)
const isShipMoving = ref(false)
const rewardItems = ref([])

// 朝代路由长度映射
const routeLengths = {
  1: 7, // 秦汉
  2: 7, // 宋代
  3: 8, // 元代
  4: 7, // 明代
  5: 8  // 现代
}

// 计算属性
const routePoints = computed(() => {
  const periodId = props.selectedPeriod?.id || 1
  const targetLength = routeLengths[periodId] || 7
  
  let points = []
  
  if (props.selectedPeriod?.routePoints) {
    if (typeof props.selectedPeriod.routePoints === 'string') {
      points = props.selectedPeriod.routePoints.split(/[↵\n]/).filter(p => p.trim())
    } else if (Array.isArray(props.selectedPeriod.routePoints)) {
      points = [...props.selectedPeriod.routePoints]
    }
  }
  
  // 如果点数少于目标长度，补充默认点
  if (points.length < targetLength) {
    const defaultPoints = {
      7: [
        '越秀（番禺港）',
        '珠江口',
        '南海港口',
        '马六甲港',
        '印度港口',
        '阿拉伯港',
        '终点港口'
      ],
      8: [
        '越秀（番禺港）',
        '珠江口',
        '南海港口',
        '马六甲港',
        '印度港口',
        '波斯湾',
        '红海港口',
        '终点港口'
      ]
    }
    
    const needed = targetLength - points.length
    const defaultList = defaultPoints[targetLength] || defaultPoints[7]
    
    for (let i = 0; i < needed && i < defaultList.length; i++) {
      points.push(defaultList[i])
    }
  }
  
  // 如果点数多于目标长度，截取
  if (points.length > targetLength) {
    return points.slice(0, targetLength)
  }
  
  return points
})

const currentLocation = computed(() => {
  const totalPoints = routePoints.value.length
  if (totalPoints > 0 && props.currentStep < totalPoints) {
    return getPointName(routePoints.value[props.currentStep])
  }
  return '未知位置'
})

const isAtDestination = computed(() => {
  const totalPoints = routePoints.value.length
  return props.currentStep >= totalPoints - 1
})

// 方法
const getPointName = (point) => {
  if (typeof point === 'string') {
    if (point.includes('→')) return point.split('→').pop().trim()
    if (point.includes('：')) return point.split('：').pop().trim()
    if (point.includes('；')) return point.split('；')[0].trim()
    return point.replace(/\([^)]*\)/g, '').trim()
  }
  return point || '未知港口'
}

const getPortIcon = (index) => {
  const icons = ['📍', '⚓', '🌊', '🏝️', '🏖️️', '🏰', '🏕️', '🎯']
  return icons[index % icons.length] || '📍'
}

// 根据港口数量（7个或8个）设置固定位置
const getPortPosition = (index) => {
  const totalPoints = routePoints.value.length
  
  if (totalPoints === 7) {
    // 7个港口的固定位置（从上到下）
    const positions = ['4%', '18%', '32%', '46%', '60%', '74%', '88%']
    return positions[index] || '0%'
  } else if (totalPoints === 8) {
    // 8个港口的固定位置（从上到下）
    const positions = ['2%', '15%', '28%', '40%', '53%', '65%', '78%', '91%']
    return positions[index] || '0%'
  } else {
    // 其他数量，均匀分布
    const startPercent = 10
    const endPercent = 90
    const positionPercent = startPercent + (index / (totalPoints - 1)) * (endPercent - startPercent)
    return `${positionPercent}%`
  }
}

// 船只位置计算
const getShipStyle = () => {
  const totalPoints = routePoints.value.length
  if (totalPoints <= 1) return { left: '20%', top: '10%' }
  
  const leftPercent = 20
  
  // 根据港口数量获取相应的位置数组
  let positions = []
  if (totalPoints === 7) {
    positions = [4, 18, 32, 46, 60, 74, 88]
  } else if (totalPoints === 8) {
    positions = [2, 15, 28, 40, 53, 65, 78, 91]
  } else {
    // 其他数量均匀分布
    const startPercent = 10
    const endPercent = 90
    for (let i = 0; i < totalPoints; i++) {
      const positionPercent = startPercent + (i / (totalPoints - 1)) * (endPercent - startPercent)
      positions.push(positionPercent)
    }
  }
  
  const currentIndex = props.currentStep
  // 确保索引在有效范围内
  const safeIndex = Math.max(0, Math.min(currentIndex, totalPoints - 1))
  
  // 获取对应港口的位置
  const topPercent = positions[safeIndex]
  
  // 船只相对于港口向下偏移6%
  const shipTopPercent = topPercent + 6
  
  return {
    left: `${leftPercent}%`,
    top: `${shipTopPercent}%`,
    transform: 'translate(-50%, -50%)'
  }
}

// 根据港口数量设置连接线高度
const getConnectorHeight = (index) => {
  const totalPoints = routePoints.value.length
  
  if (totalPoints === 7) {
    // 7个港口，连接线高度根据间距计算
    const positions = [4, 18, 32, 46, 60, 74, 88]
    if (index < positions.length - 1) {
      const height = positions[index + 1] - positions[index]
      return `${height}%`
    }
    return '14%'
  } else if (totalPoints === 8) {
    // 8个港口，连接线高度根据间距计算
    const positions = [2, 15, 28, 40, 53, 65, 78, 91]
    if (index < positions.length - 1) {
      const height = positions[index + 1] - positions[index]
      return `${height}%`
    }
    return '13%'
  } else {
    // 其他数量，固定高度
    return '80rpx'
  }
}

const getProgressPercentage = () => {
  const totalPoints = routePoints.value.length
  if (totalPoints <= 1) return 0
  
  const totalSteps = totalPoints - 1
  const currentProgress = props.currentStep
  return Math.round((currentProgress / totalSteps) * 100)
}

const getButtonIcon = () => {
  if (isAtDestination.value) {
    return '🎯'
  }
  return props.canSail ? '⛵' : '⏳'
}

const getButtonText = () => {
  if (isAtDestination.value) {
    return '已到达终点'
  }
  
  if (!props.canSail) {
    return '等待答题...'
  }
  
  return '向前航行'
}

const getCurrentImpact = () => {
  const impacts = [
    '越秀港的贸易量有所增加',
    '促进了与当地的文化交流',
    '引入了新的商品和技艺',
    '加强了海上丝绸之路的联系',
    '提升了越秀的国际贸易地位',
    '带来了新的贸易伙伴',
    '推动了航海技术的发展',
    '促进了经济的繁荣'
  ]
  
  const periodImpacts = {
    1: '秦汉时期：岭南地区外贸基础形成，越秀成为重要贸易枢纽',
    2: '宋代时期：海上贸易规模扩大，广州港成为全国第一大港',
    3: '元代时期：贸易规范化，市舶司设立促进外贸发展',
    4: '明代时期：一口通商政策确立广州唯一外贸港口地位',
    5: '现代时期：一带一路倡议下，越秀成为文化贸易交流中心'
  }
  
  const baseImpact = impacts[props.currentStep % impacts.length]
  const periodImpact = periodImpacts[props.selectedPeriod?.id] || ''
  
  return `${baseImpact}。${periodImpact}`
}

const getVoyageImpact = () => {
  const impacts = {
    1: '秦汉时期的海丝航行，为岭南地区的外贸奠定了基础，番禺港成为重要的贸易枢纽，促进了丝绸、漆器等商品的出口。',
    2: '宋代的海丝航行极大扩展了贸易网络，广州港成为全国最重要的外贸港口，陶瓷、茶叶等商品远销海外。',
    3: '元代的海丝航行促进了贸易规范化，市舶司的设立使外贸更加有序，航线延伸至波斯湾和东非。',
    4: '明代的海丝航行在一口通商政策下，确立了广州作为唯一外贸港口的地位，三角贸易带来大量白银流入。',
    5: '现代的海丝航行在"一带一路"倡议下，推动了文化、旅游、贸易的深度融合，越秀成为重要的文化交流中心。'
  }
  
  return impacts[props.selectedPeriod?.id] || '本次航行促进了海上丝绸之路的发展，加强了文化交流和贸易往来。'
}

const getGoodEmoji = (category) => {
  const emojiMap = {
    '动物类': '🐂',
    '丝绸织物': '👘',
    '特色作物': '🍍',
    '手工业技术': '⚒️',
    '天文与历法技术': '🔭',
    '珍宝类': '💎',
    '广绣制品': '🖼️',
    '陶瓷类': '🏺',
    '非遗手工技术': '🎨',
    '作物类': '🌾️',
    '茶类': '🌿',
    '香料类': '🫚',
    '医学知识': '💊',
    '陶瓷烧制技术': '🔥',
    '青铜器具': '🏺',
    '宗教与文化': '📚',
    '织物类': '🧵',
    '铁器农具': '🔨️',
  }
  return emojiMap[category] || '📦'
}

// 事件处理
const handleSailForward = () => {
  if (!props.canSail || isAtDestination.value) {
    return
  }
  
  // 触发小船移动动画
  isShipMoving.value = true
  
  // 触发答题逻辑
  emit('sail-forward')
  
  // 2秒后停止移动动画
  setTimeout(() => {
    isShipMoving.value = false
  }, 2000)
}

// 修改 handleSelectOther 函数
const handleSelectOther = () => {
  // 关闭奖励面板
  showRewardPanel.value = false
  
  // 触发选择其他航线的事件，让父组件处理
  console.log('选择其他航线，触发 new-journey 事件')
  emit('new-journey')
}

// 同时删除 closeRewardPanel 函数，因为它不再需要
// const closeRewardPanel = () => {
//   showRewardPanel.value = false
// }

const goBack = () => {
  emit('go-back')
}

const showCabin = () => {
  emit('open-cabin')
}

const closeRewardPanel = () => {
  showRewardPanel.value = false
}

// 生成奖励物品（航行时获取进口商品）
// 生成奖励物品（航行时获取进口商品）
const generateRewards = () => {
  const period = props.selectedPeriod
  
  // 航行时获取进口商品
  const importGoods = period?.importGoods || []
  let newRewards = []
  
  if (importGoods.length === 0) {
    newRewards = [
      {
        id: Date.now() + 1,
        name: '象牙',
        category: '珍宝类',
        desc: '珍贵的象牙制品，用于雕刻和装饰',
        location: '印度、非洲'
      },
      {
        id: Date.now() + 2,
        name: '香料',
        category: '香料类',
        desc: '丁香、胡椒等珍贵香料',
        location: '东南亚'
      }
    ]
  } else {
    // 随机选择2-3个商品
    const count = Math.min(3, Math.floor(Math.random() * 2) + 2)
    const shuffled = [...importGoods].sort(() => Math.random() - 0.5)
    newRewards = shuffled.slice(0, count).map((item, index) => ({
      id: Date.now() + index,
      ...item,
      location: item.location || '海外'
    }))
  }
  
  // 保存到奖励列表用于显示
  rewardItems.value = newRewards
  
  // 同时保存到本地存储或状态中，确保船舱显示的是相同的商品
  // 这里需要与父组件通信，或者使用全局状态管理
  console.log('新获得的商品:', newRewards)
  
  // 提示用户商品已添加到船舱
  uni.showToast({
    title: `商品已放入船舱`,
    icon: 'success'
  })
  
  return newRewards
}

watch(() => props.currentStep, (newStep, oldStep) => {
  console.log('步骤变化:', { oldStep, newStep })
  
  // 触发小船移动动画
  isShipMoving.value = true
  

  if (newStep >= routePoints.value.length - 1 && oldStep < routePoints.value.length - 1) {
    console.log('航行到达终点，等待父组件处理奖励')

    
    uni.showToast({
      title: '到达终点！',
      icon: 'success',
      duration: 2000
    })
  }
  
  setTimeout(() => {
    isShipMoving.value = false
  }, 1000)
})
</script>
<style scoped>
.journey-container {
  height: 100vh;
  background: linear-gradient(180deg, #f8e7b8, #f2ece0); 
  color: #5D4A20;
}

.header-back {
  font-size: 28rpx;
  padding: 10rpx 20rpx;
  background: rgba(139, 107, 45, 0.1);
  border-radius: 10rpx;
  color: #8B4513;
  border: 1rpx solid rgba(139, 107, 45, 0.2);
}

.header-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #8B4513; 
}

/* 航行模式标签 */
.voyage-mode {
  font-size: 24rpx;
  font-weight: bold;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  background: rgba(184, 134, 11, 0.15); 
  color: #8B6B2D !important;
  border: 1rpx solid rgba(184, 134, 11, 0.25);
}

.sail-indicator {
  font-size: 18rpx;
  color: #8B6B2D; 
  display: block;
  margin-top: 3rpx;
}

/* 控制按钮 */
.voyage-controls {
  display: flex;
  flex-direction: column;
  gap: 15rpx;
  margin-top: 10rpx;
}

.control-btn {
  border: none;
  border-radius: 15rpx;
  padding: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  font-size: 26rpx;
  font-weight: bold;
  color: white;
  margin: 0;
  line-height: normal;
  border: 1rpx solid rgba(255, 255, 255, 0.2);
}

.control-btn::after {
  border: none;
}

.control-btn.new-btn {
  background: linear-gradient(135deg, #8B6B2D, #5D4A20);
  box-shadow: 0 8rpx 20rpx rgba(93, 74, 32, 0.25);
}

.control-btn.new-btn:active {
  background: linear-gradient(135deg, #7A5C26, #4A3A19);
  transform: scale(0.95);
}

.control-icon {
  font-size: 28rpx;
}

.control-text {
  font-size: 24rpx;
}

/* 航行状态信息 */
.voyage-status {
  background: rgba(139, 107, 45, 0.08); 
  border-radius: 15rpx;
  padding: 20rpx;
  border-left: 6rpx solid #B8860B;
  border: 1rpx solid rgba(139, 107, 45, 0.15);
}

.status-title {
  font-size: 26rpx;
  font-weight: bold;
  color: #8B4513;
  display: block;
  margin-bottom: 15rpx;
}

.status-info {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.status-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.status-label {
  font-size: 24rpx;
  color: #8B6B2D; 
}

.status-value {
  font-size: 24rpx;
  font-weight: bold;
  color: #5D4A20; 
}

/* 主要内容区域 */
.journey-content {
  display: flex;
  height: calc(100vh - 100rpx);
}

.port-map-container {
  flex: 1.2;
  padding: 20rpx;
  display: flex;
  flex-direction: column;
  background: rgba(139, 107, 45, 0.05); 
}

.section-title {
  font-size: 30rpx;
  font-weight: bold;
  margin-bottom: 20rpx;
  color: #8B4513; 
  text-align: center;
}

.port-map {
  flex: 1;
  position: relative;
  margin: 0 20rpx;
}

.route-background {
  position: relative;
  height: 100%;
  background: rgba(184, 134, 11, 0.05);
  border-radius: 15rpx;
  border: 2rpx solid rgba(139, 107, 45, 0.2); 
}

/* 垂直线 */
.vertical-line {
  position: absolute;
  left: 50%;
  top: 2%;
  bottom: 2%;
  width: 4rpx;
  background: linear-gradient(to bottom, rgba(184, 134, 11, 0.2), rgba(139, 107, 45, 0.2)); 
  transform: translateX(-50%);
  z-index: 1;
}

/* 港口节点容器 */
.port-nodes {
  position: absolute;
  left: 50%;
  top: 2%;
  bottom: 2%;
  width: 100%;
  transform: translateX(-50%);
  z-index: 2;
}

.port-node {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 2;
}

/* 港口图标 */
.port-circle {
  width: 75rpx;
  height: 75rpx;
  border-radius: 50%;
  background: rgba(139, 107, 45, 0.1); /* 浅金色背景 */
  border: 3rpx solid rgba(139, 107, 45, 0.3); /* 金色边框 */
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  transition: all 0.3s;
}

.port-node.active .port-circle {
  background: rgba(184, 134, 11, 0.3); /* 深金色背景 */
  border-color: #B8860B; /* 深金色边框 */
  box-shadow: 0 0 25rpx rgba(184, 134, 11, 0.4);
  transform: scale(1.2);
}

.port-node.passed .port-circle {
  background: rgba(248, 231, 184, 0.4); /* 淡金色背景 */
  border-color: #F8E7B8; /* 淡金色边框 */
}

.port-node.start .port-circle {
  background: rgba(139, 107, 45, 0.3); /* 深棕色背景 */
  border-color: #8B6B2D; /* 深金色边框 */
}

.port-node.end .port-circle {
  background: rgba(139, 69, 19, 0.3); /* 深棕色背景 */
  border-color: #8B4513; /* 深棕色边框 */
}

.port-icon {
  font-size: 34rpx;
  color: #5D4A20; /* 中棕色图标 */
}

.port-label {
  margin-top: 8rpx;
  padding: 8rpx 12rpx;
  border-radius: 10rpx;
  text-align: center;
  max-width: 25vw;
  min-width: 22vw;
  /* background: rgba(93, 74, 32, 0.85); /* 中棕色背景 */ 
  /* border: 1rpx solid rgba(139, 107, 45, 0.3); */
}

.port-name {
  font-size: 24rpx;
  font-weight: bold;
  display: block;
  color: #ae8012; /* 淡金色文字 */
  line-height: 1.3;
}

.node-connector {
  position: absolute;
  bottom: -60rpx;
  left: 50%;
  width: 4rpx;
  background: rgba(139, 107, 45, 0.2); /* 浅金色连接线 */
  transform: translateX(-50%);
}

.node-connector.active {
  background: linear-gradient(to bottom, rgba(139, 107, 45, 0.5), rgba(184, 134, 11, 0.5)); /* 金色渐变连接线 */
}

/* 船的位置 */
.moving-ship {
  position: absolute;
  z-index: 10;
  transition: all 1s ease;
}

.moving-ship.moving {
  animation: moveShip 1s ease-in-out;
}

@keyframes moveShip {
  0% { transform: translate(-50%, -50%) rotate(0deg); }
  25% { transform: translate(-50%, -50%) rotate(5deg); }
  75% { transform: translate(-50%, -50%) rotate(-5deg); }
  100% { transform: translate(-50%, -50%) rotate(0deg); }
}

.ship-emoji {
  font-size: 65rpx;
  display: block;
  color: #8B4513; /* 深棕色船只 */
  filter: drop-shadow(0 4rpx 8rpx rgba(139, 107, 45, 0.4));
}

/* 返航时的船只方向 */
.moving-ship.returning .ship-emoji {
  transform: scaleX(-1);
}

.progress-indicator {
  margin-top: 20rpx;
  background: rgba(139, 107, 45, 0.08); /* 极浅金色背景 */
  border-radius: 12rpx;
  padding: 15rpx;
  display: flex;
  align-items: center;
  gap: 15rpx;
  border: 1rpx solid rgba(139, 107, 45, 0.15);
}

.progress-text {
  font-size: 24rpx;
  color: #5D4A20; /* 中棕色文字 */
  white-space: nowrap;
}

.progress-bar {
  flex: 1;
  height: 12rpx;
  background: rgba(139, 107, 45, 0.15); /* 浅金色背景 */
  border-radius: 6rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(to right, #8B6B2D, #B8860B); /* 金色渐变进度 */
  border-radius: 6rpx;
  transition: width 0.5s ease;
}

.progress-percentage {
  font-size: 24rpx;
  font-weight: bold;
  color: #8B4513; /* 深棕色百分比 */
  min-width: 50rpx;
  text-align: right;
}

/* 右边控制区域 */
.journey-controls {
  width: 40%;
  padding: 20rpx;
  background: rgba(139, 107, 45, 0.05); /* 极浅金色背景 */
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.current-location-card {
  background: rgba(255, 255, 255, 0.7); /* 半透明白色卡片 */
  border-radius: 15rpx;
  padding: 20rpx;
  border: 1rpx solid rgba(139, 107, 45, 0.2); /* 金色边框 */
  box-shadow: 0 8rpx 20rpx rgba(139, 107, 45, 0.1);
}

.card-title {
  font-size: 24rpx;
  color: #8B6B2D; /* 深金色标签 */
  display: block;
  margin-bottom: 8rpx;
}

.location-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #8B4513; /* 深棕色地名 */
  display: block;
  margin-bottom: 5rpx;
}

.location-step {
  font-size: 28rpx;
  color: rgba(93, 74, 32, 0.7); /* 半透明中棕色 */
}

/* 航行按钮 */
.sail-button {
  background: linear-gradient(135deg, #8B6B2D, #B8860B); /* 金色渐变 */
  border: none;
  border-radius: 20rpx;
  padding: 25rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  font-size: 30rpx;
  font-weight: bold;
  color: white; /* 白色文字 */
  box-shadow: 0 8rpx 16rpx rgba(139, 107, 45, 0.25);
  margin: 0;
  line-height: normal;
  border: 1rpx solid rgba(184, 134, 11, 0.3);
}

.sail-button::after {
  border: none;
}

.sail-button:active:not(.disabled) {
  transform: scale(0.95);
  background: linear-gradient(135deg, #7A5C26, #A6780A); /* 深金色渐变 */
}

.sail-button.disabled {
  background: linear-gradient(135deg, #A69B80, #8B7D66); /* 灰金色渐变 */
  opacity: 0.5;
}

.sail-button.end {
  background: linear-gradient(135deg, #B8860B, #8B4513); /* 深金色到深棕色 */
}

.btn-icon {
  font-size: 34rpx;
}

.btn-text {
  font-size: 28rpx;
}

.impact-card {
  background: rgba(255, 255, 255, 0.7); /* 半透明白色卡片 */
  border-radius: 15rpx;
  padding: 20rpx;
  border-left: 6rpx solid #B8860B; /* 深金色左侧边框 */
  border: 1rpx solid rgba(139, 107, 45, 0.2);
  box-shadow: 0 8rpx 20rpx rgba(139, 107, 45, 0.1);
}

.impact-title {
  font-size: 26rpx;
  font-weight: bold;
  color: #8B4513; /* 深棕色标题 */
  display: block;
  margin-bottom: 12rpx;
}

.impact-content {
  background: rgba(139, 107, 45, 0.08); 
  border-radius: 10rpx;
  padding: 15rpx;
  border: 1rpx solid rgba(139, 107, 45, 0.1);
}

.impact-text {
  font-size: 24rpx;
  line-height: 1.4;
  color: #5D4A20;
  display: block;
}

.cabin-preview {
  background: rgba(255, 255, 255, 0.7); 
  border-radius: 15rpx;
  padding: 20rpx;
  border: 1rpx solid rgba(139, 107, 45, 0.2); 
  box-shadow: 0 8rpx 20rpx rgba(139, 107, 45, 0.1);
}

.cabin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15rpx;
}

.cabin-title {
  font-size: 26rpx;
  font-weight: bold;
  color: #8B4513;
}

.cabin-count {
  font-size: 22rpx;
  color: #8B6B2D; 
}

.cabin-items {
  display: flex;
  gap: 12rpx;
  flex-wrap: wrap;
}

.cabin-item {
  width: 60rpx;
  height: 60rpx;
  background: rgba(139, 107, 45, 0.1);
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1rpx solid rgba(139, 107, 45, 0.2);
}

.item-emoji {
  font-size: 28rpx;
  color: #5D4A20; 
}

.cabin-more {
  width: 60rpx;
  height: 60rpx;
  background: rgba(139, 107, 45, 0.05); 
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  color: rgba(93, 74, 32, 0.6); 
  border: 1rpx dashed rgba(139, 107, 45, 0.3);
}

/* 奖励弹窗样式 */
.reward-panel-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7); /* 深色遮罩 */
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2000;
  animation: fadeIn 0.3s;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.reward-panel {
  width: 80%;
  max-width: 650rpx;
  max-height: 75vh;
  background: linear-gradient(135deg, #f2e6d0, #f8e7b8); 
  border-radius: 25rpx;
  border: 2rpx solid rgba(139, 107, 45, 0.4); 
  box-shadow: 0 15rpx 40rpx rgba(139, 107, 45, 0.3);
  position: relative;
  overflow-y: auto;
}

.reward-close {
  position: absolute;
  top: 15rpx;
  right: 15rpx;
  width: 50rpx;
  height: 50rpx;
  background: rgba(139, 107, 45, 0.15); 
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  color: #5D4A20; 
  z-index: 10;
  transition: all 0.2s;
}

.reward-close:active {
  background: rgba(139, 107, 45, 0.25);
  transform: scale(0.9);
}

.reward-content {
  padding: 40rpx 30rpx 30rpx;
}

.reward-header {
  text-align: center;
  margin-bottom: 30rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid rgba(139, 107, 45, 0.2); 
}
.reward-icon {
  font-size: 50rpx;
  display: block;
  margin-bottom: 15rpx;
  color: #B8860B;
}

.reward-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #8B4513; 
  display: block;
  margin-bottom: 8rpx;
}

.reward-subtitle {
  font-size: 28rpx;
  color: #5D4A20; 
  display: block;
}

.reward-details {
  margin-bottom: 40rpx;
}

.details-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #8B4513;
  display: block;
  margin-bottom: 25rpx;
  padding-left: 15rpx;
  border-left: 6rpx solid #B8860B; 
}

.reward-items {
  margin-bottom: 30rpx;
}

.reward-item {
  background: rgba(255, 255, 255, 0.7); 
  border-radius: 18rpx;
  padding: 25rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
  gap: 25rpx;
  border: 1rpx solid rgba(139, 107, 45, 0.2); 
  box-shadow: 0 8rpx 20rpx rgba(139, 107, 45, 0.1);
}

.reward-item:last-child {
  margin-bottom: 0;
}

.item-icon {
  width: 80rpx;
  height: 80rpx;
  background: linear-gradient(135deg, #8B6B2D, #B8860B); 
  border-radius: 15rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1rpx solid rgba(184, 134, 11, 0.3);
}

.item-emoji {
  font-size: 40rpx;
  color: white;
}

.item-info {
  flex: 1;
}

.item-name {
  font-size: 30rpx;
  font-weight: bold;
  color: #5D4A20; 
  display: block;
  margin-bottom: 8rpx;
}

.item-category {
  font-size: 24rpx;
  background: rgba(184, 134, 11, 0.15); 
  padding: 6rpx 15rpx;
  border-radius: 20rpx;
  color: #8B6B2D; 
  margin-right: 10rpx;
  margin-bottom: 10rpx;
  display: inline-block;
  border: 1rpx solid rgba(184, 134, 11, 0.25);
}

.item-desc {
  font-size: 24rpx;
  color: rgba(93, 74, 32, 0.8); 
  line-height: 1.4;
  display: block;
}

/* 奖励弹窗中的商品来源信息 */
.item-origin {
  font-size: 22rpx;
  color: rgba(93, 74, 32, 0.6); 
  display: block;
  margin-top: 5rpx;
  font-style: italic;
}

.total-reward {
  text-align: center;
  padding: 20rpx;
  background: rgba(184, 134, 11, 0.12); 
  border-radius: 15rpx;
  border: 1rpx solid rgba(184, 134, 11, 0.25); 
}

.reward-label {
  font-size: 28rpx;
  color: #5D4A20;
  margin-right: 15rpx;
}

.reward-value {
  font-size: 32rpx;
  font-weight: bold;
  color: #8B4513;
}

/* 航行影响总结 */
.voyage-impact {
  background: rgba(255, 255, 255, 0.7); 
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 40rpx;
  border: 1rpx solid rgba(139, 107, 45, 0.2);
  box-shadow: 0 8rpx 20rpx rgba(139, 107, 45, 0.1);
}

.voyage-impact .impact-title {
  font-size: 30rpx;
  margin-bottom: 20rpx;
  color: #8B4513;
}

.voyage-impact .impact-text {
  font-size: 26rpx;
  line-height: 1.6;
  color: #5D4A20; 
}

/* 操作按钮 */
.reward-actions {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.reward-btn {
  border: none;
  border-radius: 25rpx;
  padding: 30rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15rpx;
  font-size: 32rpx;
  font-weight: bold;
  color: white; 
  transition: all 0.3s;
  border: 1rpx solid rgba(255, 255, 255, 0.2);
}

.reward-btn:active {
  transform: scale(0.95);
}

.reward-btn.return {
  background: linear-gradient(135deg, #8B6B2D, #B8860B);
  box-shadow: 0 10rpx 20rpx rgba(139, 107, 45, 0.25);
}

.reward-btn.return:active {
  background: linear-gradient(135deg, #7A5C26, #A6780A);
}

.reward-btn.select {
  background: linear-gradient(135deg, #5D4A20, #8B4513); 
  box-shadow: 0 10rpx 20rpx rgba(93, 74, 32, 0.25);
}

.reward-btn.select:active {
  background: linear-gradient(135deg, #4A3A19, #6B2F19);
}
</style>