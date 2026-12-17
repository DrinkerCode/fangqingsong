<template> 
	<view class="page-container"> 
		<view class="search-section">
			<view class="search-bar" @click="navigateToSearch" hover-class="search-bar-hover">
				<view class="search-dot"></view>
				<text class="search-txt">搜索校内服务...</text>
			</view>
		</view>

		<view class="tag-row">
			<view class="tag-card" @click="navigateToEmotion" hover-class="tag-card-hover">
				<view class="indicator yellow"></view>
				<text class="tag-label">情绪日记</text>
			</view>
			<view class="tag-card" @click="navigateToSleep" hover-class="tag-card-hover">
				<view class="indicator blue"></view>
				<text class="tag-label">白音入眠</text>
			</view>
			<view class="tag-card" @click="navigateToMap" hover-class="tag-card-hover">
				<view class="indicator gold"></view>
				<text class="tag-label">我的位置</text>
			</view>
		</view>

		<view class="main-content"> 
			<view class="weather-card" @click="navigateToWeather" :style="weatherBackground" hover-class="weather-card-hover">
				<view class="weather-main">
					<view class="temp-row">
						<text class="temp-num">{{ weatherData.temperature }}°</text>
						<text class="weather-status">{{ weatherData.description }}</text>
					</view>
					<text class="city-name">{{ fixedCity }}</text>
				</view>
				<view class="weather-tips">
					<text class="tips-txt">建议：{{ weatherData.dressingSuggestion }}</text>
				</view>
			</view>

			<!-- <view class="grid-row">
				<view class="info-box gonggao" @click="navigateToGongGao">
					<image src="../../static/images/gonggao.png" class="box-bg-img" mode="aspectFill"></image>
					<view class="box-mask"></view>
					<view class="box-content">
						<text class="box-tag">校园</text>
						<text class="box-main-title">最新公告</text>
					</view>
				</view>
				
				<view class="info-box bus" @click="navigateToBus">
					<image src="../../static/images/bcskb.png" class="box-bg-img" mode="aspectFill"></image>
					<view class="box-mask dark"></view>
					<view class="box-content">
						<text class="bus-title">班车时刻表</text>
					</view>
				</view>
			</view> -->

			<!-- <view class="stats-container">
				<view class="stat-item" @click="navigateToRiLi">
					<text class="stat-val">{{ signDays }}</text>
					<text class="stat-name">签到天数</text>
				</view>
				<view class="stat-item" @click="navigateToCoupons">
					<text class="stat-val">{{ couponCount }}</text>
					<text class="stat-name">优惠券</text>
				</view>
				<view class="stat-item" @click="navigateToChart">
					<text class="stat-val">{{ stepCount }}</text>
					<text class="stat-name">今日步数</text>
				</view>
				<view class="stat-item" @click="navigateToCalorie">
					<text class="stat-val">{{ calorieCount }}</text>
					<text class="stat-name">卡路里</text>
				</view>
			</view> -->
		
			<view class="action-group">
				<view class="list-btn wenda" @click="navigateToWenDa" hover-class="list-btn-hover">
					<text class="list-btn-txt">心理小问答</text>
					<view class="arrow-icon"></view>
				</view>
				<view class="list-btn walking" @click="navigateToWalking" hover-class="list-btn-hover">
					<text class="list-btn-txt">阳光漫步</text>
					<view class="arrow-icon"></view>
				</view>
				<view class="list-btn game" @click="navigateToGame" hover-class="list-btn-hover">
					<text class="list-btn-txt">文化科普</text>
					<view class="arrow-icon"></view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
// 核心修复 1: 从正确的包导入页面生命周期
import { onShow } from '@dcloudio/uni-app';
import { signInApi, couponApi, healthApi } from '@/utils/api';
	
// 天气数据
const weatherData = ref({
	temperature: '--',
	description: '加载中',
	dressingSuggestion: '加载中...',
	image: '',
	city: '南京'
});
	
// 统计数据
const signDays = ref(0);
const couponCount = ref(0);
const stepCount = ref(0);
const calorieCount = ref(0);
	
// 固定城市
const fixedCity = ref('南京');
	
// 天气背景计算
const weatherBackground = computed(() => {
	const weather = weatherData.value.description || '';
	if (weather.includes('雨')) return { backgroundColor: '#A8B8D0' };
	if (weather.includes('晴')) return { backgroundColor: '#FFB347' };
	if (weather.includes('云')) return { backgroundColor: '#B8C8D8' };
	if (weather.includes('阴')) return { backgroundColor: '#98A8B8' };
	return { background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' };
});
	
// 页面显示时加载数据
onShow(() => {
	loadStatistics();
	// 刷新天气数据（确保显示当前位置的天气）
	getWeatherData();
	
	// 从本地缓存加载用户信息
	const userInfo = uni.getStorageSync('userInfo');
	if (userInfo) {
		console.log('✓ 首页同步用户信息:', userInfo);
	}
	
	// 注册事件监听器（每次页面显示时都确保注册）
	uni.$on('userInfoUpdated', handleUserInfoUpdate);
});

// 监听用户信息更新事件
const handleUserInfoUpdate = (data) => {
	console.log('🔄 首页收到用户信息更新:', data);
	// 可以在这里更新首页显示的用户相关信息
};

onMounted(() => {
	// 首次加载时获取天气
	getWeatherData();
	
	// 注册事件监听器
	uni.$on('userInfoUpdated', handleUserInfoUpdate);
});

// 页面卸载时移除事件监听器
onUnmounted(() => {
	uni.$off('userInfoUpdated', handleUserInfoUpdate);
});
	
// 加载统计数据
const loadStatistics = async () => {
	const token = uni.getStorageSync('token');
	if (!token) {
		console.log('未登录，不加载统计数据');
		return;
	}
		
	try {
		// 1. 签到天数
		try {
			const result = await signInApi.getTodayStatus();
			signDays.value = result.totalDays || 0;
			console.log('✓ 签到天数:', signDays.value);
		} catch (e) {
			console.log('加载签到天数失败', e);
		}
			
		// 2. 优惠券
		try {
			const result = await couponApi.getCoupons();
			couponCount.value = result.length || 0;
			console.log('✓ 优惠券数量:', couponCount.value);
		} catch (e) {
			console.log('加载优惠券失败', e);
		}
			
		// 3. 步数与卡路里
		// 优先从本地存储获取今日步数
		const stepsData = uni.getStorageSync('todaySteps');
		const today = new Date().toISOString().split('T')[0];
		
		if (stepsData && stepsData.date === today) {
			// 有本地步数数据，直接使用
			stepCount.value = stepsData.steps || 0;
			console.log('✓ 从本地加载今日步数:', stepCount.value);
			
			// 根据步数计算卡路里：1 步 ≈ 0.04 大卡
			const calculatedCalorie = (stepCount.value * 0.04).toFixed(0);
			calorieCount.value = parseInt(calculatedCalorie);
			console.log('✓ 根据步数计算卡路里:', calorieCount.value);
		} else {
			// 没有本地数据，尝试从后端获取
			try {
				const result = await healthApi.getHealthRecords();
				console.log('健康数据响应:', result);
				const data = result || [];
				console.log('健康数据列表:', data);
				const steps = data.find(item => item.type === 'steps');
				const calorie = data.find(item => item.type === 'calorie');
				
				if (steps) {
					stepCount.value = steps.value || 0;
					console.log('✓ 从后端加载今日步数:', stepCount.value);
				}
				
				// 优先使用后端返回的卡路里，如果没有则根据步数计算
				if (calorie) {
					calorieCount.value = calorie.value || 0;
					console.log('✓ 从后端加载卡路里:', calorieCount.value);
				} else if (steps) {
					// 后端没有卡路里数据，根据步数计算
					const calculatedCalorie = (stepCount.value * 0.04).toFixed(0);
					calorieCount.value = parseInt(calculatedCalorie);
					console.log('✓ 根据步数计算卡路里:', calorieCount.value);
				}
			} catch (e) {
				console.log('加载健康数据失败', e);
			}
		}
	} catch (error) {
		console.error('统计加载失败:', error);
	}
};

// 获取天气数据
const getWeatherData = async () => {
	try {
		console.log('========== 开始获取天气 ==========');
		const location = await getUserLocation();
		console.log('定位结果:', location);
		
		const key = 'e51909ed9365073bcf91da4175424042';
		const cityCode = location ? location.adcode : '320100'; // 默认为南京
		console.log('使用城市代码:', cityCode, location ? location.city : '默认城市');
		
		const res = await uni.request({
			url: 'https://restapi.amap.com/v3/weather/weatherInfo',
			method: 'GET',
			data: { key: key, city: cityCode, extensions: 'all', output: 'JSON' }
		});
			
		console.log('天气 API 响应:', res.data);
		if (res.statusCode === 200 && res.data.status === '1') {
			const forecasts = res.data.forecasts?.[0];
			console.log('天气预报数据:', forecasts);
			if (forecasts?.casts?.length > 0) {
				const today = forecasts.casts[0];
				weatherData.value.temperature = today.daytemp;
				weatherData.value.description = today.dayweather;
				weatherData.value.city = forecasts.city || '未知城市';
				
				console.log('✓ 天气更新成功:', weatherData.value);
				
				// 获取穿衣建议（限制 15 字以内）
				await getAIDressingSuggestion(today.dayweather, today.daytemp);
			} else {
				console.log('✗ 没有预报数据');
			}
		} else {
			console.log('✗ 天气 API 请求失败:', res.data?.info || res.data);
		}
	} catch (e) { 
		console.error('天气获取异常:', e);
	}
};

// 获取用户当前位置
const getUserLocation = () => {
	return new Promise((resolve) => {
		uni.getLocation({
			type: 'gcj02',
			success: async (res) => {
				console.log('✓ 定位成功:', res.latitude, res.longitude);
				// 使用高德逆地理编码获取城市信息
				try {
					const key = 'e51909ed9365073bcf91da4175424042';
					const regeo = await uni.request({
						url: 'https://restapi.amap.com/v3/geocode/regeo',
						data: { 
							key: key, 
							location: `${res.longitude},${res.latitude}`,
							poitype: '',
							radius: '1000',
							extensions: 'base'
						}
					});
					
					if (regeo.data?.regeocode?.addressComponent?.adcode) {
						const adcode = regeo.data.regeocode.addressComponent.adcode;
						const city = regeo.data.regeocode.addressComponent.city || '南京';
						console.log('✓ 逆地理编码成功:', city, adcode);
						fixedCity.value=city
						resolve({ adcode, city });
					} else {
						resolve(null);
					}
				} catch (error) {
					console.error('✗ 逆地理编码失败:', error);
					resolve(null);
				}
			},
			fail: (err) => {
				console.error('✗ 定位失败:', err);
				// 定位失败时尝试使用 IP 定位
				getCityByIP().then(resolve).catch(() => {
					console.log('使用默认城市');
					resolve(null);
				});
			}
		});
	});
};

// 通过 IP 获取城市信息（备用方案）
const getCityByIP = async () => {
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
};

// 获取 AI 穿衣建议（限制 15 字以内）
const getAIDressingSuggestion = async (weather, temperature) => {
	try {
		const API_KEY = 'sk-REDACTED';
		const aiRes = await uni.request({
			url: 'https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions',
			method: 'POST',
			header: { 'Authorization': `Bearer ${API_KEY}`, 'Content-Type': 'application/json' },
			data: {
				model: "qwen-turbo",
				messages: [
					{ role: "system", content: "你是一个温柔可爱的小黄鸭助手，用 15 字以内给出简短穿衣建议，不要标点符号。" },
					{ role: "user", content: `今天${weather}，气温${temperature}度，怎么穿？` }
				]
			}
		});
		let suggestion = aiRes.data?.choices?.[0]?.message?.content || '注意保暖鸭~';
		// 确保不超过 15 字
		if (suggestion.length > 15) {
			suggestion = suggestion.substring(0, 15) + '...';
		}
		weatherData.value.dressingSuggestion = suggestion;
	} catch (e) {
		weatherData.value.dressingSuggestion = '注意天气变化鸭~';
	}
};

// 路由跳转方法
const navigateToSearch = () => uni.navigateTo({ url: '/pages/search/search' });
const navigateToEmotion = () => uni.navigateTo({ url: '/pages/emotionDate/emotionDate' });
const navigateToSleep = () => uni.navigateTo({ url: '/pages/music/music' });
const navigateToMap = () => uni.navigateTo({ url: '/pages/map/map' });
const navigateToWeather = () => uni.navigateTo({ url: '/pages/weather/weather' });
const navigateToGongGao = () => uni.navigateTo({ url: '/pages/gongGao/gongGao' });
const navigateToBus = () => uni.navigateTo({ url: '/pages/bus/bus' });
const navigateToRiLi = () => uni.navigateTo({ url: '/pages/riLi/riLi' });
const navigateToCoupons = () => uni.navigateTo({ url: '/pages/coupons/coupons' });
const navigateToChart = () => uni.navigateTo({ url: '/pages/chart/chart' });
const navigateToCalorie = () => uni.navigateTo({ url: '/pages/calorie/calorie' });
const navigateToWenDa = () => uni.navigateTo({ url: '/pages/wenDa/wenDa' });
const navigateToWalking = () => uni.navigateTo({ url: '/pages/walking/walking' });
const navigateToGame = () => uni.navigateTo({ url: '/pages/navigation-game/index' });
</script>

<style scoped>
.page-container {
	min-height: 100vh;
	background: linear-gradient(180deg, #FFFDF5 0%, #FDF8E8 100%);
	color: #5C5237;
	box-sizing: border-box;
	padding-bottom: 30rpx;
	display: flex;
	flex-direction: column;
}

.search-section { 
	padding: 44rpx 40rpx 28rpx; 
}

.search-bar {
	background: #FFFFFF;
	border: 2rpx solid #F5EAC8;
	border-radius: 52rpx;
	height: 96rpx;
	display: flex;
	align-items: center;
	padding: 0 40rpx;
	box-shadow: 0 10rpx 28rpx rgba(230, 196, 94, 0.18);
	transition: all 0.3s ease;
}

.search-bar:active {
	transform: scale(0.98);
	box-shadow: 0 4rpx 14rpx rgba(230, 196, 94, 0.12);
}

.search-dot { 
	width: 18rpx; 
	height: 18rpx; 
	background: linear-gradient(135deg, #E6C45E 0%, #D9B341 100%); 
	border-radius: 50%; 
	margin-right: 22rpx;
	box-shadow: 0 3rpx 10rpx rgba(230, 196, 94, 0.35);
}

.search-txt { 
	font-size: 30rpx; 
	color: #C4B68D;
	font-weight: 500;
}

.tag-row { 
	display: flex; 
	justify-content: space-between; 
	padding: 0 40rpx 36rpx;
	gap: 24rpx;
}

.tag-card { 
	background: #FFFFFF; 
	padding: 30rpx 24rpx; 
	border-radius: 40rpx; 
	border: 2rpx solid #F5EAC8; 
	display: flex; 
	align-items: center;
	flex: 1;
	justify-content: center;
	min-width: 0;
	box-shadow: 0 6rpx 20rpx rgba(230, 196, 94, 0.1);
	transition: all 0.3s ease;
}

.tag-card view {
	flex-shrink: 0;
}

.tag-label {
	white-space: nowrap;
	font-size: 28rpx; 
	font-weight: 750;
	letter-spacing: 0.5rpx;
}

.tag-card:active {
	transform: translateY(4rpx);
	box-shadow: 0 2rpx 10rpx rgba(230, 196, 94, 0.14);
}

.indicator { 
	width: 18rpx; 
	height: 18rpx; 
	border-radius: 7rpx; 
	margin-right: 16rpx;
	box-shadow: 0 3rpx 8rpx rgba(0, 0, 0, 0.12);
}

.yellow { 
	background: linear-gradient(135deg, #E6C45E 0%, #D9B341 100%); 
}

.blue { 
	background: linear-gradient(135deg, #A0BDBB 0%, #88A8A6 100%); 
}

.gold { 
	background: linear-gradient(135deg, #D9B341 0%, #C49F3A 100%); 
}

.tag-label { 
	font-size: 28rpx; 
	font-weight: 750;
	letter-spacing: 0.5rpx;
}

.main-content { 
	padding: 0 40rpx;
	flex: 1;
	display: flex;
	flex-direction: column;
	justify-content: flex-start;
}

.weather-card { 
	min-height: 340rpx; 
	border-radius: 52rpx; 
	padding: 56rpx; 
	display: flex; 
	flex-direction: column; 
	justify-content: space-between; 
	color: #FFFFFF; 
	box-sizing: border-box; 
	margin-bottom: 36rpx; 
	box-shadow: 0 20rpx 48rpx rgba(0, 0, 0, 0.2);
	transition: all 0.3s ease;
	position: relative;
	overflow: hidden;
}

.weather-card::before {
	content: '';
	position: absolute;
	top: -50%;
	right: -50%;
	width: 200%;
	height: 200%;
	background: radial-gradient(circle, rgba(255,255,255,0.12) 0%, transparent 60%);
	pointer-events: none;
}

.weather-card:active {
	transform: translateY(4rpx) scale(0.99);
	box-shadow: 0 10rpx 28rpx rgba(0, 0, 0, 0.16);
}

.weather-main {
	position: relative;
	z-index: 1;
}

.temp-row { 
	display: flex; 
	align-items: baseline;
	margin-bottom: 10rpx;
}

.temp-num { 
	font-size: 104rpx; 
	font-weight: 800; 
	text-shadow: 0 5rpx 16rpx rgba(0, 0, 0, 0.22);
	letter-spacing: -2rpx;
	line-height: 1;
}

.weather-status { 
	font-size: 34rpx; 
	margin-left: 18rpx;
	font-weight: 500;
	opacity: 0.95;
}

.city-name { 
	font-size: 28rpx; 
	opacity: 0.9;
	font-weight: 500;
	letter-spacing: 1rpx;
}

.weather-tips { 
	font-size: 26rpx; 
	border-top: 2rpx solid rgba(255,255,255,0.28); 
	padding-top: 22rpx;
	position: relative;
	z-index: 1;
	font-weight: 500;
	letter-spacing: 0.5rpx;
}

.grid-row { 
	display: flex; 
	gap: 20rpx; 
	margin-bottom: 36rpx; 
}

.info-box { 
	flex: 1; 
	height: 180rpx; 
	border-radius: 36rpx; 
	position: relative; 
	overflow: hidden; 
	box-sizing: border-box; 
}

.box-bg-img { 
	position: absolute; 
	inset: 0; 
	width: 100%; 
	height: 100%; 
	z-index: 0; 
}

.box-mask { 
	position: absolute; 
	inset: 0; 
	background: rgba(255, 253, 245, 0.5); 
	z-index: 1; 
}

.dark { 
	background: rgba(92, 82, 55, 0.45); 
}

.box-content { 
	position: relative; 
	z-index: 2; 
	width: 100%; 
	height: 100%; 
	padding: 30rpx; 
	display: flex; 
	flex-direction: column; 
	justify-content: center; 
	box-sizing: border-box; 
}

.gonggao { 
	background: #F7F0D5; 
	border: 1rpx solid #E6D9B8; 
}

.box-tag { 
	font-size: 20rpx; 
	color: #5C5237; 
	font-weight: bold; 
	margin-bottom: 6rpx; 
}

.box-main-title { 
	font-size: 30rpx; 
	font-weight: bold; 
	color: #5C5237; 
}

.bus { 
	background: #5C5237; 
}

.bus-title { 
	font-size: 30rpx; 
	font-weight: bold; 
	text-align: center; 
	color: #FFF; 
}

.stats-container { 
	background: #FFF; 
	border-radius: 40rpx; 
	display: flex; 
	padding: 30rpx 0; 
	margin-bottom: 30rpx; 
	border: 1rpx solid #F0E6CC; 
}

.stat-item { 
	flex: 1; 
	display: flex; 
	flex-direction: column; 
	align-items: center; 
	border-right: 1rpx solid #F5F5F5; 
}

.stat-item:last-child { 
	border-right: none; 
}

.stat-val { 
	font-size: 36rpx; 
	font-weight: 900; 
	color: #E6C45E; 
}

.stat-name { 
	font-size: 20rpx; 
	color: #B3A47D; 
	margin-top: 4rpx; 
}

.action-group { 
	display: flex; 
	flex-direction: column; 
	gap: 32rpx;
	margin-top: 4rpx;
}

.list-btn { 
	height: 144rpx; 
	border-radius: 40rpx; 
	padding: 0 48rpx; 
	display: flex; 
	align-items: center; 
	justify-content: space-between;
	box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.08);
	transition: all 0.3s ease;
	position: relative;
	overflow: hidden;
}

.list-btn::after {
	content: '';
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: linear-gradient(135deg, rgba(255,255,255,0.45) 0%, transparent 50%);
	opacity: 0;
	transition: opacity 0.3s ease;
}

.list-btn:active {
	transform: translateY(4rpx) scale(0.99);
	box-shadow: 0 3rpx 12rpx rgba(0, 0, 0, 0.1);
}

.list-btn:active::after {
	opacity: 1;
}

.list-btn-txt { 
	font-size: 32rpx; 
	font-weight: 700;
	letter-spacing: 0.5rpx;
}

.arrow-icon { 
	width: 18rpx; 
	height: 18rpx; 
	border-top: 6rpx solid rgba(0,0,0,0.2); 
	border-right: 6rpx solid rgba(0,0,0,0.2); 
	transform: rotate(45deg);
	margin-right: 10rpx;
	transition: transform 0.3s ease;
}

.list-btn:active .arrow-icon {
	transform: rotate(45deg) translateX(5rpx) translateY(5rpx);
}

.wenda { 
	background: linear-gradient(135deg, #EBF2E0 0%, #E4EDD5 100%);
	color: #6A7953; 
}

.walking { 
	background: linear-gradient(135deg, #EDE7F0 0%, #E5DCE8 100%);
	color: #6E5E79; 
}

.game { 
	background: linear-gradient(135deg, #FAE5E6 0%, #F5D8DA 100%);
	color: #9E5E60; 
}

.tag-card:active, .info-box:active, .list-btn:active, .stat-item:active { 
	transform: scale(0.96); 
	opacity: 0.9; 
}

@media screen and (min-width: 768px) {
	.page-container {
		padding: 0 10%;
		padding-bottom: 50rpx;
	}
	
	.search-section { 
		padding: 52rpx 40rpx 32rpx; 
	}
	
	.tag-row {
		gap: 36rpx;
		padding: 0 40rpx 42rpx;
	}
	
	.tag-card {
		padding: 32rpx 36rpx;
	}
	
	.weather-card {
		min-height: 380rpx;
		padding: 64rpx;
	}
	
	.temp-num {
		font-size: 112rpx;
	}
	
	.action-group {
		gap: 36rpx;
	}
	
	.list-btn {
		height: 156rpx;
	}
}

@media screen and (min-width: 1024px) {
	.page-container {
		padding: 0 20%;
		padding-bottom: 70rpx;
	}
	
	.search-section { 
		padding: 60rpx 40rpx 36rpx; 
	}
	
	.tag-row {
		gap: 44rpx;
		padding: 0 40rpx 48rpx;
	}
	
	.tag-card {
		padding: 36rpx 44rpx;
	}
	
	.weather-card {
		min-height: 420rpx;
		padding: 72rpx;
	}
	
	.temp-num {
		font-size: 120rpx;
	}
	
	.action-group {
		gap: 40rpx;
	}
	
	.list-btn {
		height: 168rpx;
	}
}
</style>