<template>
  <view class="map-section">
    <text class="section-title">🗺️ {{ period.name }}{{ direction === 'northwest' ? '西北' : '西南' }}航线图</text>
    <view class="sea-map">
      <view class="map-background" :style="{ backgroundImage: `url(${period.imgUrl})` }">
        
        <!-- 航线起点（越秀） -->
        <view class="route-start" :style="startPositionStyle">
          <view class="start-marker">
            <text class="marker-icon">📍</text>
          </view>
          <text class="start-label">越秀</text>
        </view>
        
        <!-- 航线节点 -->
        <view class="route-nodes">
          <view class="route-node" 
                v-for="(node, index) in routeNodes" 
                :key="index"
                :style="getNodeStyle(node, index)"
                :class="{ 
                  active: currentStep >= index, 
                  passed: currentStep > index,
                  start: index === 0,
                  end: index === routeNodes.length - 1
                }"
                @tap="onNodeTap(node)">
            <view class="node-marker">
              <text class="node-icon">{{ getNodeIcon(node) }}</text>
              <view class="node-badge" v-if="index === currentStep">🚢</view>
            </view>
            <view class="node-info" v-if="currentStep >= index">
              <text class="node-name">{{ node.name }}</text>
              <text class="node-step">第{{ index + 1 }}站</text>
            </view>
          </view>
        </view>
        
        <!-- 航线连线 -->
        <view class="route-lines">
          <view class="route-line" 
                v-for="(line, index) in routeLines" 
                :key="index"
                :style="getLineStyle(line)">
            <view class="line-progress" :style="{ width: line.progress + '%' }"></view>
          </view>
        </view>
        
        <!-- 船只位置 - 放在节点左侧 -->
        <view class="player-ship" :style="shipPositionStyle" v-if="routeNodes.length > 0 && currentStep < routeNodes.length">
          <text class="ship-icon">🚢</text>
          <view class="ship-trail"></view>
        </view>
        
        <!-- 方向指示 -->
        <view class="direction-indicator" :class="direction">
          <text class="direction-arrow">{{ direction === 'northwest' ? '⬈' : '⬊' }}</text>
          <text class="direction-text">{{ direction === 'northwest' ? '西北航线' : '西南航线' }}</text>
        </view>
      </view>
      
      <!-- 地图图例 -->
      <view class="map-legend">
        <view class="legend-item">
          <view class="legend-marker start">
            <text class="legend-icon">📍</text>
          </view>
          <text class="legend-text">起点</text>
        </view>
        <view class="legend-item">
          <view class="legend-marker active">
            <text class="legend-icon">🔵</text>
          </view>
          <text class="legend-text">当前位置</text>
        </view>
        <view class="legend-item">
          <view class="legend-marker passed">
            <text class="legend-icon">⚪</text>
          </view>
          <text class="legend-text">已航行</text>
        </view>
        <view class="legend-item">
          <view class="legend-marker">
            <text class="legend-icon">🚢</text>
          </view>
          <text class="legend-text">航行中</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: "RouteMap",
  props: {
    period: {
      type: Object,
      required: true
    },
    direction: {
      type: String,
      required: true,
      validator: value => ['northwest', 'southwest'].includes(value)
    },
    currentStep: {
      type: Number,
      default: 0
    },
    currentLocation: {
      type: Object,
      default: () => ({})
    }
  },
  data() {
    return {
      routeNodes: [],
      routeLines: []
    };
  },
  computed: {
    // 航线配置（根据朝代和方向）- 调整节点间距使其更分散
    routeConfigs() {
      const northwest = {
        1: [ // 秦汉西北航线
          { id: 0, name: '越秀', x: 15, y: 70 }, // 起点稍微左移
          { id: 1, name: '长安', x: 25, y: 60 },
          { id: 2, name: '河西走廊', x: 38, y: 50 },
          { id: 3, name: '西域', x: 50, y: 40 },
          { id: 4, name: '中亚', x: 62, y: 30 },
          { id: 5, name: '波斯', x: 74, y: 20 },
          { id: 6, name: '罗马', x: 86, y: 10 }
        ],
        2: [ // 宋代西北航线
          { id: 0, name: '越秀', x: 15, y: 70 },
          { id: 1, name: '汴京', x: 25, y: 60 },
          { id: 2, name: '丝绸之路', x: 40, y: 50 },
          { id: 3, name: '西夏', x: 52, y: 40 },
          { id: 4, name: '西辽', x: 64, y: 30 },
          { id: 5, name: '阿拉伯', x: 76, y: 20 },
          { id: 6, name: '欧洲', x: 88, y: 10 }
        ],
        3: [ // 元代西北航线
          { id: 0, name: '越秀', x: 15, y: 70 },
          { id: 1, name: '大都', x: 30, y: 60 },
          { id: 2, name: '丝绸之路', x: 45, y: 50 },
          { id: 3, name: '察合台汗国', x: 56, y: 40 },
          { id: 4, name: '伊儿汗国', x: 68, y: 30 },
          { id: 5, name: '金帐汗国', x: 76, y: 20 },
          { id: 6, name: '欧洲各国', x: 88, y: 10 }
        ],
        4: [ // 明代西北航线
          { id: 0, name: '越秀', x: 15, y: 70 },
          { id: 1, name: '北京', x: 25, y: 60 },
          { id: 2, name: '丝绸之路', x: 40, y: 50 },
          { id: 3, name: '哈密', x: 52, y: 40 },
          { id: 4, name: '帖木儿帝国', x: 64, y: 30 },
          { id: 5, name: '奥斯曼帝国', x: 76, y: 20 },
          { id: 6, name: '欧洲市场', x: 88, y: 10 }
        ],
        5: [ // 现代西北航线
          { id: 0, name: '越秀', x: 15, y: 70 },
          { id: 1, name: '一带一路', x: 30, y: 60 },
          { id: 2, name: '中亚各国', x: 45, y: 50 },
          { id: 3, name: '俄罗斯', x: 56, y: 40 },
          { id: 4, name: '中东欧', x: 68, y: 30 },
          { id: 5, name: '西欧各国', x: 80, y: 20 },
          { id: 6, name: '全球化网络', x: 92, y: 10 }
        ]
      };
      
      const southwest = {
        1: [ // 秦汉西南航线
          { id: 0, name: '越秀', x: 15, y: 30 },
          { id: 1, name: '珠江口', x: 25, y: 35 },
          { id: 2, name: '中南半岛', x: 36, y: 40 },
          { id: 3, name: '马六甲', x: 48, y: 45 },
          { id: 4, name: '印度东海岸', x: 60, y: 50 },
          { id: 5, name: '斯里兰卡', x: 72, y: 55 },
          { id: 6, name: '阿拉伯海', x: 84, y: 60 }
        ],
        2: [ // 宋代西南航线
          { id: 0, name: '越秀', x: 15, y: 30 },
          { id: 1, name: '南海', x: 25, y: 35 },
          { id: 2, name: '东南亚', x: 40, y: 40 },
          { id: 3, name: '马六甲海峡', x: 52, y: 45 },
          { id: 4, name: '印度洋', x: 64, y: 50 },
          { id: 5, name: '阿拉伯半岛', x: 76, y: 55 },
          { id: 6, name: '东非沿岸', x: 88, y: 60 }
        ],
        3: [ // 元代西南航线
          { id: 0, name: '越秀', x: 15, y: 30 },
          { id: 1, name: '南海', x: 30, y: 35 },
          { id: 2, name: '马六甲海峡', x: 45, y: 40 },
          { id: 3, name: '印度洋', x: 56, y: 45 },
          { id: 4, name: '南亚', x: 68, y: 50 },
          { id: 5, name: '波斯湾', x: 76, y: 55 },
          { id: 6, name: '东非', x: 88, y: 60 }
        ],
        4: [ // 明代西南航线
          { id: 0, name: '越秀', x: 15, y: 30 },
          { id: 1, name: '南海', x: 25, y: 35 },
          { id: 2, name: '东南亚', x: 40, y: 40 },
          { id: 3, name: '印度洋', x: 56, y: 45 },
          { id: 4, name: '非洲好望角', x: 68, y: 50 },
          { id: 5, name: '西非沿岸', x: 76, y: 55 },
          { id: 6, name: '美洲', x: 88, y: 60 }
        ],
        5: [ // 现代西南航线
          { id: 0, name: '越秀', x: 15, y: 30 },
          { id: 1, name: '东南亚', x: 30, y: 35 },
          { id: 2, name: '南亚', x: 45, y: 40 },
          { id: 3, name: '中东', x: 60, y: 45 },
          { id: 4, name: '东非', x: 72, y: 50 },
          { id: 5, name: '南非', x: 80, y: 55 },
          { id: 6, name: '南美', x: 92, y: 60 }
        ]
      };
      
      return {
        northwest,
        southwest
      };
    },
    
    // 起点位置样式
    startPositionStyle() {
      const startNode = this.routeNodes[0];
      if (!startNode) return {};
      return {
        left: startNode.x + '%',
        top: startNode.y + '%'
      };
    },
    
    // 船只位置样式 - 修改为在节点左侧同一高度
    shipPositionStyle() {
      const currentNode = this.routeNodes[this.currentStep];
      if (!currentNode) return {};
      
      // 船在节点左侧，与节点保持同一高度（top值相同）
      return {
        left: (currentNode.x - 20) + '%', // 向左偏移20%
        top: currentNode.y + '%', // 与节点保持同一高度
        transform: 'translate(-50%, -50%)' // 居中定位
      };
    }
  },
  watch: {
    period: {
      immediate: true,
      handler() {
        this.generateRoute();
      }
    },
    direction: {
      immediate: true,
      handler() {
        this.generateRoute();
      }
    }
  },
  methods: {
    // 生成航线
    generateRoute() {
      if (!this.period || !this.direction) return;
      
      const periodId = this.period.id;
      this.routeNodes = this.routeConfigs[this.direction][periodId] || [];
      
      // 生成航线连线
      this.generateRouteLines();
    },
    
    // 生成航线连线
    generateRouteLines() {
      this.routeLines = [];
      for (let i = 0; i < this.routeNodes.length - 1; i++) {
        const fromNode = this.routeNodes[i];
        const toNode = this.routeNodes[i + 1];
        
        const dx = toNode.x - fromNode.x;
        const dy = toNode.y - fromNode.y;
        const length = Math.sqrt(dx * dx + dy * dy);
        const angle = Math.atan2(dy, dx) * 180 / Math.PI;
        
        const line = {
          fromX: fromNode.x,
          fromY: fromNode.y,
          toX: toNode.x,
          toY: toNode.y,
          length,
          angle,
          progress: Math.min(100, (this.currentStep - i) * 100)
        };
        
        this.routeLines.push(line);
      }
    },
    
    // 获取节点样式
    getNodeStyle(node, index) {
      return {
        left: node.x + '%',
        top: node.y + '%',
        zIndex: 100 - index
      };
    },
    
    // 获取连线样式
    getLineStyle(line) {
      return {
        width: line.length + '%',
        left: line.fromX + '%',
        top: line.fromY + '%',
        transform: `rotate(${line.angle}deg)`,
        transformOrigin: '0 0'
      };
    },
    
    // 获取节点图标
    getNodeIcon(node) {
      const iconMap = {
        '越秀': '📍',
        '长安': '🏯', '汴京': '🏮', '大都': '🏛️', '北京': '🏯',
        '河西走廊': '🏜️', '丝绸之路': '🐫', '西域': '🏜️', '西夏': '🛡️',
        '中亚': '🌍', '西辽': '👑', '察合台汗国': '👑', '伊儿汗国': '👑', '金帐汗国': '👑',
        '波斯': '🕌', '阿拉伯': '🕌', '帖木儿帝国': '👑', '奥斯曼帝国': '🕌',
        '罗马': '🏛️', '欧洲': '🏰', '欧洲各国': '🏰', '欧洲市场': '🏰',
        '一带一路': '🛣️', '中亚各国': '🌍', '俄罗斯': '🏔️', '中东欧': '🏰', '西欧各国': '🏰', '全球化网络': '🌐',
        '珠江口': '🌊', '南海': '🌊',
        '中南半岛': '🏝️', '东南亚': '🌴', '菲律宾': '🏝️', '印尼': '🌋',
        '马六甲': '🚢', '马六甲海峡': '🚢', '印度东海岸': '🏝️',
        '印度洋': '🌊', '南亚': '🐘', '斯里兰卡': '🐘',
        '阿拉伯海': '🌊', '阿拉伯半岛': '🐪', '波斯湾': '🛢️',
        '东非沿岸': '🦒', '东非': '🦁', '索马里': '🦁', '肯尼亚': '🦒',
        '非洲好望角': '🗺️', '西非沿岸': '🦒',
        '美洲': '🌽', '南美': '🌽',
        '迪拜': '🏙️', '德黑兰': '🕌', '南非': '🦁',
        '哈密': '🍈'
      };
      return iconMap[node.name] || '📍';
    },
    
    // 节点点击事件
    onNodeTap(node) {
      this.$emit('node-selected', node);
    }
  },
  mounted() {
    this.generateRoute();
  }
};
</script>

<style scoped>
.map-section {
  margin-bottom: 30rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: black;
  margin-bottom: 20rpx;
  display: block;
}

.sea-map {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 15rpx;
  padding: 20rpx;
  backdrop-filter: blur(10rpx);
}

.map-background {
  height: 400rpx;
  border-radius: 10rpx;
  position: relative;
  background-size: cover;
  background-position: center;
  overflow: hidden;
  margin-bottom: 20rpx;
}

/* 航线起点 */
.route-start {
  position: absolute;
  transform: translate(-50%, -50%);
  text-align: center;
  z-index: 100;
}

.start-marker {
  background: rgba(76, 175, 80, 0.9);
  width: 80rpx; /* 增大图标 */
  height: 80rpx; /* 增大图标 */
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 10rpx;
  border: 4rpx solid white;
  box-shadow: 0 0 30rpx rgba(76, 175, 80, 0.8);
}

.marker-icon {
  font-size: 40rpx; /* 增大图标字体 */
}

.start-label {
  font-size: 24rpx;
  font-weight: bold;
  background: rgba(0, 0, 0, 0.7);
  padding: 6rpx 12rpx;
  border-radius: 10rpx;
  display: inline-block;
}

/* 航线节点 */
.route-nodes {
  position: absolute;
  width: 100%;
  height: 100%;
}

.route-node {
  position: absolute;
  transform: translate(-50%, -50%);
  transition: all 0.5s;
}

.route-node.start .node-marker {
  background: rgba(76, 175, 80, 0.9);
  transform: scale(1.3); /* 增大起点图标 */
}

.route-node.end .node-marker {
  background: rgba(255, 152, 0, 0.9);
  transform: scale(1.2); /* 增大终点图标 */
}

.route-node.passed .node-marker {
  background: rgba(255, 193, 7, 0.7);
}

.route-node.active .node-marker {
  background: rgba(33, 150, 243, 0.9);
  transform: scale(1.3); /* 增大当前节点图标 */
  box-shadow: 0 0 40rpx rgba(33, 150, 243, 0.8);
}

.node-marker {
  width: 70rpx; /* 增大节点图标 */
  height: 70rpx; /* 增大节点图标 */
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 10rpx;
  border: 3rpx solid white;
  transition: all 0.3s;
  position: relative;
}

.node-icon {
  font-size: 36rpx; /* 增大图标字体 */
}

.node-badge {
  position: absolute;
  top: -10rpx;
  right: -10rpx;
  background: rgba(244, 67, 54, 0.9);
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  display: none;
  align-items: center;
  justify-content: center;
  border: 2rpx solid white;
  font-size: 20rpx;
}

.route-node.active .node-badge {
  display: block;
}

.node-info {
  background: rgba(0, 0, 0, 0.8);
  padding: 10rpx 15rpx;
  border-radius: 12rpx;
  text-align: center;
  min-width: 160rpx;
  transform: translateY(10rpx);
  opacity: 0;
  transition: all 0.3s;
}

.route-node.active .node-info {
  transform: translateY(0);
  opacity: 1;
}

.node-name {
  font-size: 28rpx;
  font-weight: bold;
  display: block;
  margin-bottom: 3rpx;
}

.node-step {
  font-size: 18rpx;
  color: rgba(0, 0, 0, 0.7);
  display: block;
}

/* 航线连线 */
.route-lines {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.route-line {
  position: absolute;
  height: 6rpx;
  background: rgba(0, 0, 0, 0.3);
  transform-origin: 0 0;
  z-index: 10;
  border-radius: 3rpx;
}

.line-progress {
  height: 100%;
  background: linear-gradient(90deg, rgba(33, 150, 243, 0.8), rgba(76, 175, 80, 0.8));
  border-radius: 3rpx;
  transition: width 1s ease-in-out;
}

/* 船只位置 - 修改为在节点左侧 */
.player-ship {
  position: absolute;
  text-align: center;
  z-index: 1000;
  transition: all 1s ease-in-out;
}

.ship-icon {
  font-size: 80rpx; /* 增大船图标 */
  display: block;
  filter: drop-shadow(0 0 15rpx rgba(255, 255, 255, 0.8));
  animation: shipFloat 2s ease-in-out infinite;
}

@keyframes shipFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15rpx); }
}

.ship-trail {
  position: absolute;
  bottom: -25rpx;
  left: 22%;
  transform: translateX(-50%);
  width: 40rpx;
  height: 40rpx;
  background: radial-gradient(circle, rgba(33, 150, 243, 0.5) 0%, rgba(33, 150, 243, 0) 70%);
}

/* 方向指示 */
.direction-indicator {
  position: absolute;
  top: 20rpx;
  right: 20rpx;
  background: rgba(0, 0, 0, 0.6);
  padding: 10rpx 20rpx;
  border-radius: 25rpx;
  display: flex;
  align-items: center;
  gap: 10rpx;
  z-index: 50;
}

.direction-indicator.northwest {
  background: rgba(33, 150, 243, 0.6);
}

.direction-indicator.southwest {
  background: rgba(76, 175, 80, 0.6);
}

.direction-arrow {
  font-size: 28rpx;
}

.direction-text {
  font-size: 24rpx;
  font-weight: bold;
}

/* 地图图例 */
.map-legend {
  display: flex;
  justify-content: space-around;
  padding: 15rpx;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10rpx;
}

.legend-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.legend-marker {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.legend-marker.start {
  background: rgba(76, 175, 80, 0.7);
}

.legend-marker.active {
  background: rgba(33, 150, 243, 0.7);
}

.legend-marker.passed {
  background: rgba(255, 193, 7, 0.7);
}

.legend-icon {
  font-size: 20rpx;
}

.legend-text {
  font-size: 20rpx;
  color: rgba(255, 255, 255, 0.8);
}
</style>