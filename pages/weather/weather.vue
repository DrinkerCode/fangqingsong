<template>
  <view class="container" :style="{ background: `linear-gradient(180deg, ${weatherBackground} 0%, #FFFDF9 100%)` }">
    <view class="weather-header">
      <view class="header-top">
        <view class="city-info">
          <text class="city-name">{{ weatherData.city }}</text>
          <text class="update-time">{{ formatTime(weatherData.current.time) }} 更新</text>
        </view>
      </view>
      
      <view class="weather-main">
        <view class="temperature-area">
          <text class="current-temp">{{ weatherData.current.temp }}°</text>
        </view>
        
        <view class="weather-info">
          <text class="weather-text">{{ weatherData.weather }}</text>
          <text class="wind-info">{{ weatherData.wind }} {{ weatherData.windSpeed }}</text>
        </view>
      </view>
    </view>

    <view v-if="weatherData.warning && weatherData.warning.length > 0" class="warning-card">
      <view class="warning-header">
        <text class="warning-icon">⚠️</text>
        <text class="warning-title">气象预警</text>
      </view>
      <view v-for="(warn, index) in weatherData.warning" :key="index" class="warning-item">
        <view class="warning-type" :style="{ backgroundColor: getWarningColor(warn.color) }">
          <text class="warning-type-text">{{ warn.wind }}</text>
        </view>
        <text class="warning-content">{{ warn.warning }}</text>
      </view>
    </view>

    <view class="detail-grid">
      <view class="detail-item">
        <text class="detail-label">体感温度</text>
        <text class="detail-value">{{ weatherData.current.temp }}°C</text>
        <view class="detail-dot" style="background: #EDD182"></view>
      </view>
      
      <view class="detail-item">
        <text class="detail-label">空气质量</text>
        <text class="detail-value">{{ getAirQuality(weatherData.current.air) }}</text>
        <view class="detail-dot" style="background: #9DBE95"></view>
      </view>
    </view>

    <view class="special-card dressing-card">
      <view class="card-header">
        <view class="card-title-area">
          <text class="card-emoji">👕</text>
          <text class="card-title">AI 穿衣指南</text>
        </view>
        <text class="ai-badge" :style="{ background: aiDressing.loading ? '#E6C45E' : '#9DBE95' }">
          {{ aiDressing.loading ? 'AI 思考中...' : 'AI 智能推荐' }}
        </text>
      </view>
      <view class="ai-dressing-content">
        <text class="dressing-tips">{{ aiDressing.suggestion }}</text>
      </view>
      <view class="dressing-details">
        <view class="detail-row">
          <text class="detail-icon">🌡️</text>
          <text class="detail-text">温度：{{ weatherData.current.temp }}°C</text>
        </view>
        <view class="detail-row">
          <text class="detail-icon">☁️</text>
          <text class="detail-text">天气：{{ weatherData.weather }}</text>
        </view>
        <view class="detail-row">
          <text class="detail-icon">💨</text>
          <text class="detail-text">风力：{{ weatherData.wind }}风 {{ weatherData.windSpeed }}级</text>
        </view>
      </view>
    </view>

    <view class="important-indices">
      <text class="section-title">校园生活指数</text>
      <view class="indices-grid">
        <view class="index-item" @click="showIndexDetail({name: '外出指数', index: schoolIndices.outdoorIndex.status, tips: schoolIndices.outdoorIndex.basis})">
          <view class="index-icon" :style="{ backgroundColor: getIndexBgColor(schoolIndices.outdoorIndex.status) }">
            <text class="index-emoji">🚪</text>
          </view>
          <text class="index-name">外出指数</text>
          <text class="index-value" :style="{ color: getIndexColor(schoolIndices.outdoorIndex.status) }">{{ schoolIndices.outdoorIndex.status }}</text>
        </view>
        <view class="index-item" @click="showIndexDetail({name: '运动指数', index: schoolIndices.sportIndex.status, tips: schoolIndices.sportIndex.basis})">
          <view class="index-icon" :style="{ backgroundColor: getIndexBgColor(schoolIndices.sportIndex.status) }">
            <text class="index-emoji">🏃</text>
          </view>
          <text class="index-name">运动指数</text>
          <text class="index-value" :style="{ color: getIndexColor(schoolIndices.sportIndex.status) }">{{ schoolIndices.sportIndex.status }}</text>
        </view>
        <view class="index-item" @click="showIndexDetail({name: '防晒提醒', index: schoolIndices.sunProtection.status, tips: schoolIndices.sunProtection.basis})">
          <view class="index-icon" :style="{ backgroundColor: getIndexBgColor(schoolIndices.sunProtection.status) }">
            <text class="index-emoji">🧴</text>
          </view>
          <text class="index-name">防晒提示</text>
          <text class="index-value" :style="{ color: getIndexColor(schoolIndices.sunProtection.status) }">{{ schoolIndices.sunProtection.status }}</text>
        </view>
      </view>
    </view>

    <view class="more-indices">
      <view class="section-header" @click="showAllIndices = !showAllIndices">
        <text class="section-title">更多校园动态</text>
        <text class="icon-arrow" :class="{ 'arrow-active': showAllIndices }">▼</text>
      </view>
      <view v-if="showAllIndices" class="indices-list">
        <view class="more-index-item" v-for="(item, idx) in campusNews" :key="idx">
          <text class="index-name">{{ item.tag }}</text>
          <view class="index-right">
            <text class="index-value" :style="{ color: item.color }">{{ item.content }}</text>
            <text class="icon-right">▶</text>
          </view>
        </view>
      </view>
    </view>

    <view v-if="currentIndex" class="index-detail-modal">
      <view class="modal-mask" @click="closeIndexDetail"></view>
      <view class="modal-content detail-modal">
        <view class="popup-header">
          <view class="popup-title-area">
            <text class="popup-emoji">{{ getLivingIndexEmoji(currentIndex.name) }}</text>
            <text class="popup-title">{{ currentIndex.name }}</text>
          </view>
          <text class="close-btn" @click="closeIndexDetail">×</text>
        </view>
        <view class="popup-content">
          <view class="index-level-display">
            <text class="level-label">指数等级：</text>
            <text class="level-value" :style="{ color: getIndexColor(currentIndex.index) }">{{ currentIndex.index }}</text>
          </view>
          <view class="index-tips-box">
            <text class="tips-label">生活建议：</text>
            <text class="tips-content">{{ currentIndex.tips }}</text>
          </view>
        </view>
        <view class="popup-footer">
          <button class="popup-btn" @click="closeIndexDetail">知道了</button>
        </view>
      </view>
    </view>

    <view v-if="loading" class="loading-overlay">
      <view class="loading-content">
        <view class="loading-spinner">🍋</view>
        <text class="loading-text">正在同步天气...</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      weatherData: {
        city: "南京",
        weather: "--",
        wind: "--",
        windSpeed: "--",
        warning: [],
        current: { humidity: "--", temp: "--", visibility: "--", air: "--", time: "--" },
        living: []
      },
      currentIndex: null,
      showAllIndices: true,
      loading: false,
      fixedCity: "南京",
      apiUrl: "https://api.lolimi.cn/API/weather/api",
      schoolIndices: {
        outdoorIndex: { status: '适宜', basis: '天气晴好，适合外出' },
        sportIndex: { status: '适宜', basis: '天气晴好，温度适宜，适合户外运动' },
        sunProtection: { status: '弱', basis: '紫外线强度弱，无需特别防护' }
      },
      campusNews: [
        { tag: '校园活动', content: '3 月 25 日心理健康讲座', color: '#9DBE95' },
        { tag: '社团招新', content: '本周六社团广场招新', color: '#E6C45E' },
        { tag: '校园通知', content: '4 月 1 日开放二期选课', color: '#B3A47D' },
        { tag: '食堂特色', content: '今日特色：红烧肉', color: '#D6A085' }
      ],
      // AI 穿衣建议
      aiDressing: {
        suggestion: '正在为您分析天气数据...',
        loading: true
      },
      // 预报天气数据
      forecastData: []
    };
  },
  computed: {
    weatherBackground() {
      const weather = this.weatherData.weather || '';
      if (weather.includes('雨')) return '#E6E9E0';
      if (weather.includes('晴')) return '#FFFDF9';
      return '#FEF9E7';
    }
  },
  onLoad() {
    this.getWeatherData();
  },
  methods: {
    async getWeatherData() {
      this.loading = true;
      try {
        // 先获取用户位置
        const location = await this.getUserLocation();
        
        // 使用高德地图天气 API
        const key = 'e51909ed9365073bcf91da4175424042';
        const city = location ? location.adcode : '320100'; // 使用定位到的城市或默认南京
        const extensions = 'all'; // 返回预报天气
        const output = 'JSON';
        
        console.log('========== 高德天气 API 请求 ==========');
        console.log('当前城市代码:', city);
        console.log('请求地址:', `https://restapi.amap.com/v3/weather/weatherInfo?key=${key}&city=${city}&extensions=${extensions}&output=${output}`);
        
        const res = await uni.request({
          url: 'https://restapi.amap.com/v3/weather/weatherInfo',
          data: {
            key: key,
            city: city,
            extensions: extensions,
            output: output
          }
        });
        
        console.log('========== 高德天气 API 响应 ==========');
        console.log('状态码:', res.statusCode);
        console.log('返回数据:', res.data);
        
        if (res.statusCode === 200 && res.data && res.data.status === '1') {
          // 解析实况天气数据
          this.parseGaodeWeather(res.data);
        } else {
          console.error('高德天气 API 请求失败:', res.data?.info || res.data);
          uni.showToast({
            title: '天气数据获取失败',
            icon: 'none'
          });
        }
      } catch (e) {
        console.error('========== 天气请求错误 ==========');
        console.error('错误详情:', e);
        uni.showToast({
          title: '网络错误，请稍后重试',
          icon: 'none'
        });
      } finally {
        this.loading = false;
      }
    },
    
    /**
     * 获取用户当前位置
     */
    getUserLocation() {
      return new Promise((resolve, reject) => {
        uni.getLocation({
          type: 'gcj02',
          success: (res) => {
            console.log('✓ 定位成功:', res.latitude, res.longitude);
            // 使用高德逆地理编码获取城市信息
            this.getCityByCoordinates(res.latitude, res.longitude)
              .then(resolve)
              .catch(reject);
          },
          fail: (err) => {
            console.error('✗ 定位失败:', err);
            // 定位失败时尝试使用 IP 定位
            this.getCityByIP().then(resolve).catch(() => {
              console.log('使用默认城市');
              resolve(null);
            });
          }
        });
      });
    },
    
    /**
     * 通过坐标获取城市信息
     */
    async getCityByCoordinates(latitude, longitude) {
      try {
        const key = 'e51909ed9365073bcf91da4175424042';
        const res = await uni.request({
          url: 'https://restapi.amap.com/v3/geocode/regeo',
          method: 'GET',
          data: {
            key: key,
            location: `${longitude},${latitude}`,
            poitype: '',
            radius: '1000',
            extensions: 'base'
          }
        });
        
        if (res.data?.regeocode?.addressComponent?.adcode) {
          const adcode = res.data.regeocode.addressComponent.adcode;
          const city = res.data.regeocode.addressComponent.city || '南京';
          console.log('✓ 逆地理编码成功:', city, adcode);
          return { adcode, city };
        }
        return null;
      } catch (error) {
        console.error('✗ 逆地理编码失败:', error);
        return null;
      }
    },
    
    /**
     * 通过 IP 获取城市信息（备用方案）
     */
    async getCityByIP() {
      try {
        const res = await uni.request({
          url: 'https://restapi.amap.com/v3/ip',
          method: 'GET',
          data: {
            key: 'e51909ed9365073bcf91da4175424042'
          }
        });
        
        if (res.data?.adcode) {
          const adcode = res.data.adcode;
          const city = res.data.city || '南京';
          console.log('✓ IP 定位成功:', city, adcode);
          return { adcode, city };
        }
        return null;
      } catch (error) {
        console.error('✗ IP 定位失败:', error);
        return null;
      }
    },
    
    /**
     * 解析高德天气数据
     */
    parseGaodeWeather(data) {
      console.log('开始解析天气数据...');
      
      // 实况天气数据（只在标准模式下返回）
      const live = data.lives && data.lives[0] ? data.lives[0] : null;
      // 预报天气数据
      const forecasts = data.forecasts && data.forecasts[0] ? data.forecasts[0] : null;
      
      if (live) {
        // 更新实况天气
        this.weatherData.city = live.city || '南京';
        this.weatherData.weather = live.weather || '--';
        this.weatherData.wind = live.winddirection || '--';
        this.weatherData.windSpeed = live.windpower || '--';
        this.weatherData.current = {
          humidity: live.humidity || '--',
          temp: live.temperature || '--',
          visibility: live.visibility || '--',
          air: live.aqi || '--',
          time: live.reporttime || '--'
        };
        
        console.log('✓ 实况天气解析成功:', this.weatherData);
      } else if (forecasts) {
        // 如果没有实况数据，使用预报数据的第一天
        const todayForecast = forecasts.casts && forecasts.casts[0] ? forecasts.casts[0] : null;
        if (todayForecast) {
          this.weatherData.city = forecasts.city || '南京';
          this.weatherData.weather = todayForecast.dayweather || '--';
          this.weatherData.wind = todayForecast.daywind || '--';
          this.weatherData.windSpeed = todayForecast.daypower || '--';
          this.weatherData.current = {
            humidity: '--',
            temp: todayForecast.daytemp || '--',
            visibility: '--',
            air: '--',
            time: forecasts.reporttime || ''
          };
          
          console.log('✓ 使用预报天气数据:', this.weatherData);
        }
      }
      
      if (forecasts && forecasts.casts && forecasts.casts.length > 0) {
        // 保存未来几天的天气数据
        this.forecastData = forecasts.casts;
        console.log('✓ 预报天气数据:', forecasts.casts);
      }
      
      // 调用 AI 获取穿衣建议
      if (this.weatherData.current.temp !== '--') {
        this.getAIDressingSuggestion(this.weatherData.weather, this.weatherData.current.temp);
      }
      
      // 计算校园指数
      this.getSchoolIndices();
    },
    getSchoolIndices() {
      // 模拟计算逻辑
      const temp = parseInt(this.weatherData.current.temp) || 23;
      const weather = this.weatherData.weather || '';
      if (weather.includes('雨')) {
        this.schoolIndices.outdoorIndex = { status: '不适宜', basis: '阴雨绵绵，建议室内自习哦' };
        this.schoolIndices.sportIndex = { status: '不适宜', basis: '地面湿滑，不建议户外运动' };
      }
    },
    
    /**
     * 调用 AI 获取穿衣建议
     */
    async getAIDressingSuggestion(weather, temperature) {
      try {
        const API_KEY = 'sk-REDACTED';
        const BASE_URL = 'https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions';
        
        const prompt = `今天天气${weather}，气温${temperature}度。请用简短的一段话（不超过 80 字）给出详细的穿衣搭配建议，包括上衣、裤子、鞋子等，语气要可爱温馨。`;
        
        console.log('========== AI 穿衣建议请求 ==========');
        console.log('提示词:', prompt);
        
        const aiRes = await uni.request({
          url: BASE_URL,
          method: 'POST',
          header: { 
            'Authorization': `Bearer ${API_KEY}`,
            'Content-Type': 'application/json'
          },
          data: {
            model: "qwen-turbo",
            messages: [
              { 
                role: "system", 
                content: "你是一个温柔可爱的小黄鸭时尚搭配师，擅长根据天气用温馨的语气给出详细的穿衣搭配建议。"
              }, 
              { 
                role: "user", 
                content: prompt
              }
            ]
          }
        });
        
        console.log('========== AI 穿衣建议响应 ==========');
        console.log('状态码:', aiRes.statusCode);
        console.log('AI 回复:', aiRes.data?.choices?.[0]?.message?.content);
        
        if (aiRes.statusCode === 200 && aiRes.data?.choices?.[0]?.message?.content) {
          this.aiDressing.suggestion = aiRes.data.choices[0].message.content;
          this.aiDressing.loading = false;
        } else {
          this.aiDressing.suggestion = '天气多变，注意保暖哦~ 建议穿着舒适得体的衣物。';
          this.aiDressing.loading = false;
        }
      } catch (error) {
        console.error('AI 穿衣建议获取失败:', error);
        this.aiDressing.suggestion = '天气多变，注意保暖哦~ 建议穿着舒适得体的衣物。';
        this.aiDressing.loading = false;
      }
    },
    showIndexDetail(index) { this.currentIndex = index; },
    closeIndexDetail() { this.currentIndex = null; },
    getWarningColor(color) {
      const colorMap = { "蓝色": "#5D9CEC", "黄色": "#E6C45E", "橙色": "#D6A085", "红色": "#FF6B6B" };
      return colorMap[color] || "#E6C45E";
    },
    getAirQuality(aqi) {
      const val = parseInt(aqi);
      if (val <= 50) return "优";
      if (val <= 100) return "良";
      return "一般";
    },
    getIndexColor(index) {
      if (!index) return "#B3A47D";
      if (index.includes("适宜") || index.includes("优")) return "#9DBE95";
      if (index.includes("一般") || index.includes("中等")) return "#E6C45E";
      return "#D6A085";
    },
    getIndexBgColor(index) { return this.getIndexColor(index) + "20"; },
    getLivingIndexEmoji(name) {
      const map = { "外出指数": "🚪", "运动指数": "🏃", "防晒提醒": "🧴", "穿衣指数": "👕" };
      return map[name] || "📊";
    },
    getDressingSuggestion(index) {
      if (index.includes("寒冷")) return "羽绒服、厚毛衣、围巾";
      if (index.includes("凉") || index.includes("冷")) return "夹克、风衣、长裤";
      return "T恤、薄外套、休闲裤";
    },
    formatTime(time) {
      if (!time || time === "--") return "--:--";
      return time.includes(' ') ? time.split(' ')[1].substring(0, 5) : time;
    }
  }
};
</script>

<style scoped>
.container {
  min-height: 100vh;
  padding-bottom: 60rpx;
}

/* 顶部天气信息 */
.weather-header {
  padding: 100rpx 50rpx 60rpx;
}
.city-info {
  display: inline-flex;
  align-items: center;
  background: rgba(230, 196, 94, 0.15);
  padding: 10rpx 30rpx;
  border-radius: 40rpx;
}
.city-name {
  font-size: 36rpx;
  font-weight: 900;
  color: #5C5237;
  margin-right: 15rpx;
}
.update-time {
  font-size: 22rpx;
  color: #B3A47D;
}
.weather-main {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-top: 30rpx;
}
.current-temp {
  font-size: 140rpx;
  font-weight: 900;
  color: #E6C45E;
  text-shadow: 4rpx 4rpx 0 #fff;
}
.weather-text {
  font-size: 44rpx;
  font-weight: 900;
  color: #5C5237;
  display: block;
}
.wind-info {
  font-size: 26rpx;
  color: #B3A47D;
}

/* 通用卡片样式：积木质感 */
.warning-card, .detail-item, .special-card, .important-indices, .more-indices {
  background: #FFFFFF;
  border: 4rpx solid #FDF5E6;
  border-radius: 40rpx;
  box-shadow: 0 10rpx 0 #F7F0D5;
  margin: 0 40rpx 35rpx;
  padding: 35rpx;
}

/* 详情格子 */
.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 25rpx;
  margin: 0 40rpx 35rpx;
}
.detail-item {
  margin: 0;
  text-align: center;
  position: relative;
}
.detail-label { font-size: 24rpx; color: #B3A47D; display: block; }
.detail-value { font-size: 36rpx; font-weight: 900; color: #5C5237; margin-top: 10rpx; display: block;}
.detail-dot {
  width: 12rpx; height: 12rpx; border-radius: 50%;
  position: absolute; top: 20rpx; right: 20rpx;
}

/* 穿衣指数 */
.dressing-card { border-left: 12rpx solid #E6C45E; }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.card-title-area { display: flex; align-items: center; }
.card-emoji { font-size: 40rpx; margin-right: 15rpx; }
.card-title { font-size: 34rpx; font-weight: 900; color: #5C5237; }
.ai-badge {
  font-size: 22rpx;
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  color: #fff;
  font-weight: bold;
}
.ai-dressing-content {
  background: #FFFDF9;
  border: 2rpx dashed #EDD182;
  border-radius: 24rpx;
  padding: 25rpx;
  margin-bottom: 20rpx;
}
.dressing-tips { 
  font-size: 28rpx; 
  color: #5C5237; 
  line-height: 1.8;
  font-weight: 500;
}
.dressing-details {
  background: rgba(230, 196, 94, 0.08);
  border-radius: 20rpx;
  padding: 20rpx;
}
.detail-row {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
  font-size: 24rpx;
  color: #B3A47D;
}
.detail-row:last-child { margin-bottom: 0; }
.detail-icon { margin-right: 10rpx; font-size: 28rpx; }
.detail-text { flex: 1; }

/* 校园指数 */
.section-title { font-size: 34rpx; font-weight: 900; color: #5C5237; margin-bottom: 30rpx; display: block; }
.indices-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20rpx; }
.index-item { text-align: center; }
.index-icon {
  width: 90rpx; height: 90rpx; border-radius: 30rpx;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 15rpx;
}
.index-emoji { font-size: 44rpx; }
.index-name { font-size: 24rpx; color: #B3A47D; display: block; }
.index-value { font-size: 26rpx; font-weight: 900; }

/* 更多列表 */
.section-header { display: flex; justify-content: space-between; align-items: center; }
.icon-arrow { color: #EDD182; transition: transform 0.3s; }
.arrow-active { transform: rotate(180deg); }
.indices-list { margin-top: 20rpx; border-top: 2rpx solid #FDF5E6; }
.more-index-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 25rpx 0; border-bottom: 2rpx solid #FFFDF9;
}
.index-right { display: flex; align-items: center; }
.icon-right { font-size: 20rpx; margin-left: 10rpx; color: #F7F0D5; }

/* 弹窗样式 */
.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(92, 82, 55, 0.4); z-index: 100; }
.modal-content {
  position: fixed; top: 50%; left: 50%; transform: translate(-50%, -50%);
  width: 80%; background: #fff; border-radius: 50rpx; border: 8rpx solid #FFFDF9;
  padding: 50rpx; z-index: 101;
}
.popup-header { display: flex; justify-content: space-between; margin-bottom: 30rpx; }
.popup-title { font-size: 38rpx; font-weight: 900; color: #5C5237; }
.index-tips-box { background: #FFFDF9; border: 2rpx solid #FDF5E6; border-radius: 30rpx; padding: 25rpx; }
.popup-btn {
  background: linear-gradient(90deg, #E6C45E, #EDD182);
  color: #fff; border-radius: 50rpx; margin-top: 40rpx; font-weight: bold;
}

/* 预警 */
.warning-header { display: flex; align-items: center; margin-bottom: 15rpx; }
.warning-title { font-size: 30rpx; font-weight: 900; color: #D6A085; }
.warning-item { background: #FFF5F5; border-radius: 20rpx; padding: 15rpx; margin-top: 10rpx; }
.warning-type { display: inline-block; padding: 4rpx 12rpx; border-radius: 10rpx; margin-right: 10rpx; }
.warning-type-text { font-size: 20rpx; color: #fff; font-weight: bold; }
.warning-content { font-size: 24rpx; color: #5C5237; }

/* 加载 */
.loading-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: #FFFDF9; display: flex; align-items: center; justify-content: center; z-index: 999;
}
.loading-spinner { font-size: 80rpx; animation: bounce 1s infinite; }
@keyframes bounce { 0%, 100% { transform: translateY(0); } 50% { transform: translateY(-20rpx); } }
.loading-text { color: #E6C45E; font-weight: 900; margin-top: 20rpx; display: block;}
</style>