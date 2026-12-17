<template>
	<view class="diary-page">
		<view class="header">
			<view class="title-row">
				<text class="title">{{ isHistory ? '往日足迹' : '新的篇章' }}</text>
				<view class="mode-switch" @tap="toggleMode">
					<text class="switch-text">{{ isHistory ? '返回编辑' : '历史档案' }}</text>
				</view>
			</view>
		</view>

		<view v-if="!isHistory" class="diary-container">
			<view class="calendar-box">
				<view class="calendar-header">
					<text class="arrow" @tap="changeMonth(-1)">上月</text>
					<text class="cur-month">{{ curYear }}年 {{ curMonth + 1 }}月</text>
					<text class="arrow" @tap="changeMonth(1)">下月</text>
				</view>
				<view class="weeks">
					<text v-for="w in weekDays" :key="w" class="week-item">{{ w }}</text>
				</view>
				<view class="days-grid">
					<view v-for="empty in firstDayWeek" :key="'e'+empty" class="day-item empty"></view>
					<view 
						v-for="d in daysInMonth" :key="d" 
						class="day-item" :class="{ 'active': isSelected(d) }" 
						@tap="selectDay(d)"
					>
						<text class="day-num">{{ d }}</text>
						<view v-if="hasRecord(d)" class="record-dot"></view>
					</view>
				</view>
			</view>

			<view class="paper-bg">
				<textarea 
					class="diary-input" 
					v-model="content" 
					placeholder="写下此时的心情鸭..." 
					placeholder-style="color: #D6C8A1" 
				/>
				<view v-if="tempImageBase64" class="photo-frame">
					<image :src="tempImageBase64" mode="aspectFill" class="photo"></image>
					<view class="remove-photo" @tap="tempImageBase64 = ''">移除照片</view>
				</view>
			</view>

			<view class="floating-btn-group">
				<view class="float-btn circle-btn" @tap="handleTakeCamera">
					<text class="float-icon">＋</text>
					<text class="float-text">图片</text>
				</view>
				<view class="float-btn main-save-btn" @tap="handleSaveDiary">
					<text class="float-save-text">存档</text>
					<view class="duck-icon">鸭</view>
				</view>
			</view>
		</view>

		<view v-else class="history-container">
			<scroll-view scroll-y class="history-list" style="height: calc(100vh - 200rpx);">
				<view v-for="item in historyList" :key="item.id" class="history-card">
					<view class="card-head">
						<view class="left-info">
							<view class="emotion-dot" :style="{ backgroundColor: getEmotionColor(item.emotion) }"></view>
							<text class="card-date">{{ item.date }}</text>
						</view>
						<view class="card-actions">
							<text class="action-btn edit-btn" @tap="handleEdit(item)">编辑</text>
							<text class="action-btn delete-btn" @tap="handleDelete(item)">删除</text>
						</view>
					</view>
					<text class="card-body">{{ item.content }}</text>
					<image v-if="item.imageBase64" :src="item.imageBase64" mode="aspectFill" class="card-img"></image>
				</view>
				<view v-if="historyList.length === 0" class="empty-tip">
					还没有记录鸭，去写一篇吧！
				</view>
			</scroll-view>
		</view>

		<view class="result-mask" v-if="showResult" @tap="showResult = false">
			<view class="result-card" @tap.stop="">
				<view class="result-title">小鸭说</view>
				<view class="result-body">{{ analysisText }}</view>
				<view class="confirm-btn" @tap="showResult = false">确认收到</view>
			</view>
		</view>

		<view v-if="isRequesting" class="loading-overlay">
			<text>正在保存中鸭...</text>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { treeholeApi } from '@/utils/api';

const API_KEY = 'sk-REDACTED';
const BASE_URL = 'https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions';

const isHistory = ref(false);
const content = ref('');
const tempImageBase64 = ref('');
const historyList = ref([]);
const isRequesting = ref(false);
const showResult = ref(false);
const analysisText = ref('');

const getEmotionColor = (emotion) => {
	if (!emotion) return '#E6C45E';
	const e = emotion.toLowerCase();
	if (e.includes('开') || e.includes('喜') || e.includes('乐')) return '#FFD700';
	if (e.includes('难') || e.includes('哀') || e.includes('emo') || e.includes('累')) return '#A5B4C4';
	if (e.includes('气') || e.includes('怒') || e.includes('压')) return '#FF8C8C';
	return '#E6C45E';
};

const now = new Date();
const curYear = ref(now.getFullYear());
const curMonth = ref(now.getMonth());
const selectedDayNum = ref(now.getDate());
const weekDays = ['日', '一', '二', '三', '四', '五', '六'];

const selectedDate = computed(() => {
	const m = String(curMonth.value + 1).padStart(2, '0');
	const d = String(selectedDayNum.value).padStart(2, '0');
	return `${curYear.value}-${m}-${d}`;
});

const daysInMonth = computed(() => new Date(curYear.value, curMonth.value + 1, 0).getDate());
const firstDayWeek = computed(() => new Date(curYear.value, curMonth.value, 1).getDay());

const changeMonth = (step) => {
	curMonth.value += step;
	if (curMonth.value < 0) { curYear.value--; curMonth.value = 11; }
	else if (curMonth.value > 11) { curYear.value++; curMonth.value = 0; }
	selectedDayNum.value = 1;
};

const selectDay = (d) => { 
	selectedDayNum.value = d;
	const entry = historyList.value.find(i => i.date === selectedDate.value);
	if (entry) {
		content.value = entry.content;
		tempImageBase64.value = entry.imageBase64 || '';
	} else {
		content.value = '';
		tempImageBase64.value = '';
	}
};

// 编辑记录
const handleEdit = (item) => {
	content.value = item.content;
	tempImageBase64.value = item.imageBase64 || '';
	currentEditId.value = item.id;
	isHistory.value = false;
	uni.showToast({ title: '可以修改内容啦', icon: 'none' });
};

// 删除记录
const handleDelete = async (item) => {
	try {
		const res = await uni.showModal({
			title: '确认删除',
			content: '确定要删除这篇日记吗？',
			confirmText: '删除',
			confirmColor: '#E6C45E'
		});
		
		if (res.confirm) {
			const token = uni.getStorageSync('token');
			if (token) {
				// 调用后端删除 API
				await treeholeApi.deleteRecord(item.id);
				uni.showToast({ title: '删除成功', icon: 'success' });
				loadHistory();
			} else {
				// 本地删除
				historyList.value = historyList.value.filter(i => i.id !== item.id);
				uni.setStorageSync('json_diaries', historyList.value);
				uni.showToast({ title: '删除成功', icon: 'success' });
			}
		}
	} catch (error) {
		console.error('删除失败:', error);
		uni.showToast({ title: '删除失败', icon: 'none' });
	}
};

// 当前编辑的记录 ID
const currentEditId = ref(null);

const isSelected = (d) => selectedDayNum.value === d;
const hasRecord = (d) => {
	const m = String(curMonth.value + 1).padStart(2, '0');
	const dStr = String(d).padStart(2, '0');
	return historyList.value.some(i => i.date === `${curYear.value}-${m}-${dStr}`);
};

onMounted(() => { loadHistory(); });

const loadHistory = async () => {
	try {
		const token = uni.getStorageSync('token');
		if (token) {
			const response = await treeholeApi.getHistoryRecords();
			let records = Array.isArray(response) ? response : (response.data || []);
			historyList.value = records.map(record => ({
				id: record.id,
				date: record.createTime ? new Date(record.createTime).toISOString().split('T')[0] : '',
				content: record.content,
				emotion: record.emotionType || '平静鸭',
				imageBase64: record.imageBase64 || '',
				isNegative: record.isNegative
			}));
		} else {
			historyList.value = uni.getStorageSync('json_diaries') || [];
		}
	} catch (error) {
		historyList.value = uni.getStorageSync('json_diaries') || [];
	}
};

const toggleMode = () => { 
	isHistory.value = !isHistory.value; 
	if(isHistory.value) loadHistory();
};

const handleTakeCamera = async () => {
	try {
		const res = await uni.chooseImage({ count: 1, sizeType: ['compressed'] });
		const tempFilePath = res.tempFilePaths[0];
		// #ifdef MP-WEIXIN
		const fs = uni.getFileSystemManager();
		const base64Data = await new Promise((res, rej) => {
			fs.readFile({ filePath: tempFilePath, encoding: 'base64', success: (r) => res(r.data), fail: rej });
		});
		tempImageBase64.value = `data:image/jpeg;base64,${base64Data}`;
		console.log('✓ 小程序读取图片成功');
		// #endif
		// #ifdef H5
		const reader = new FileReader();
		reader.onload = (e) => { tempImageBase64.value = e.target.result; };
		reader.readAsDataURL(res.tempFiles[0]);
		console.log('✓ H5 读取图片成功');
		// #endif
		// #ifdef APP-PLUS
		// APP（安卓/iOS）：使用 plus.io 读取为 Base64
		const base64Data = await new Promise((resolve, reject) => {
			plus.io.resolveLocalFileSystemURL(tempFilePath, (entry) => {
				entry.file((file) => {
					const reader = new plus.io.FileReader();
					reader.onload = (e) => {
						resolve(e.target.result);
					};
					reader.onerror = reject;
					reader.readAsDataURL(file);
				}, reject);
			}, reject);
		});
		tempImageBase64.value = base64Data;
		console.log('✓ APP 读取图片成功');
		// #endif
	} catch (e) { 
		console.error('图片处理失败:', e);
		uni.showToast({ title: '图片处理失败', icon: 'none' }); 
	}
};

const handleSaveDiary = async () => {
	if (!content.value?.trim()) {
		uni.showToast({ title: '请先写点什么', icon: 'none' });
		return;
	}
	isRequesting.value = true;
	const messageContent = [{ type: "text", text: content.value }];
	if (tempImageBase64.value) messageContent.push({ type: "image_url", image_url: { url: tempImageBase64.value } });

	try {
		const res = await uni.request({
			url: BASE_URL, method: 'POST',
			header: { 'Authorization': `Bearer ${API_KEY}`, 'Content-Type': 'application/json' },
			data: {
				model: "qwen-plus",
				messages: [
					{ role: "system", content: "分析情绪。第一行心情词从【开心；伤心；愤怒；害怕；惊讶；平静；温暖；内疚；孤单；疲惫】选，第二行寄语，寄语俏皮可爱，但是不要诙谐，温柔一点不用太长。" },
					{ role: "user", content: messageContent }
				]
			}
		});

		if (res.statusCode === 200) {
			const fullResponse = res.data.choices[0].message.content;
			const msgArr = fullResponse.split('\n').filter(s => s.trim());
			const emotionText = msgArr[0] || '平静鸭';
			const token = uni.getStorageSync('token');
			
			// 判断是新增还是更新
			if (currentEditId.value) {
				// 更新操作
				console.log('===== 准备更新日记 =====');
				console.log('content.value:', content.value);
				console.log('emotionText:', emotionText);
				console.log('tempImageBase64.value:', tempImageBase64.value);
				console.log('isNegative:', emotionText.includes('伤心') || emotionText.includes('愤怒')|| emotionText.includes('害怕')|| emotionText.includes('内疚')|| emotionText.includes('孤单')|| emotionText.includes('疲惫'));
				
				await treeholeApi.updateRecord(currentEditId.value, {
					content: content.value,
					emotionType: emotionText,
					imageBase64: tempImageBase64.value,
					isNegative: emotionText.includes('伤心') || emotionText.includes('愤怒')|| emotionText.includes('害怕')|| emotionText.includes('内疚')|| emotionText.includes('孤单')|| emotionText.includes('疲惫')
				});
				loadHistory();
				analysisText.value = msgArr[1] || '更新好啦。';
				showResult.value = true;
				currentEditId.value = null;
			} else {
				// 新增操作
				console.log('===== 准备保存日记 =====');
				console.log('content.value:', content.value);
				console.log('emotionText:', emotionText);
				console.log('tempImageBase64.value:', tempImageBase64.value);
				console.log('isNegative:', emotionText.includes('伤心') || emotionText.includes('愤怒')|| emotionText.includes('害怕')|| emotionText.includes('内疚')|| emotionText.includes('孤单')|| emotionText.includes('疲惫'));
				
				await treeholeApi.saveRecord({
					content: content.value,
					emotionType: emotionText,
					imageBase64: tempImageBase64.value,
					isNegative: emotionText.includes('伤心') || emotionText.includes('愤怒')|| emotionText.includes('害怕')|| emotionText.includes('内疚')|| emotionText.includes('孤单')|| emotionText.includes('疲惫')
				});
				loadHistory();
				analysisText.value = msgArr[1] || '存档好啦。';
				showResult.value = true;
			}
		}
	} catch (e) { uni.showToast({ title: '保存失败', icon: 'none' }); }
	finally { isRequesting.value = false; }
};
</script>

<style lang="scss" scoped>
.diary-page { min-height: 100vh; background-color: #FFFDF0; padding: 40rpx; color: #706342; position: relative; }

.header { 
	margin-bottom: 30rpx; 
	.title-row { 
		display: flex; justify-content: space-between; align-items: center; 
		.title { font-size: 48rpx; font-weight: bold; color: #5C5237; } 
		.switch-text { font-size: 24rpx; color: #8F815E; background: #F7F0D5; padding: 12rpx 28rpx; border-radius: 40rpx; }
	} 
}

.calendar-box {
	background: #FFFFFF; border-radius: 36rpx; padding: 30rpx; margin-bottom: 40rpx;
	box-shadow: 0 8rpx 30rpx rgba(220, 210, 170, 0.2);
	.calendar-header { display: flex; justify-content: space-between; font-weight: bold; }
	.weeks { display: flex; margin-top: 30rpx; .week-item { flex: 1; text-align: center; font-size: 24rpx; color: #D1C49D; } }
	.days-grid { 
		display: flex; flex-wrap: wrap; margin-top: 20rpx;
		.day-item { 
			width: 14.28%; height: 84rpx; display: flex; align-items: center; justify-content: center; position: relative;
			&.active { background: #FFEFB3; color: #5C5237; border-radius: 24rpx; font-weight: 900; }
			.record-dot { position: absolute; bottom: 8rpx; width: 8rpx; height: 8rpx; background: #E6CC7A; border-radius: 50%; }
		}
	}
}

.paper-bg {
	background: #FFFFFF; border-radius: 36rpx; padding: 40rpx; min-height: 320rpx;
	box-shadow: 0 8rpx 30rpx rgba(220, 210, 170, 0.2);
	.diary-input { width: 100%; height: 220rpx; font-size: 30rpx; line-height: 1.7; color: #706342; }
	.photo-frame { 
		margin-top: 24rpx; padding-top: 24rpx;
		.photo { width: 100%; height: 400rpx; border-radius: 20rpx; }
		.remove-photo { font-size: 24rpx; color: #B3A47D; text-align: center; margin-top: 16rpx; }
	}
}

/* --- 右下角固定悬浮按钮组 --- */
.floating-btn-group {
	position: fixed;
	right: 40rpx;
	bottom: 60rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 24rpx;
	z-index: 999;
}

.float-btn {
	box-shadow: 0 10rpx 30rpx rgba(92, 82, 55, 0.15);
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	transition: all 0.2s active;
	&:active { transform: scale(0.9); }
}

.circle-btn {
	width: 110rpx;
	height: 110rpx;
	background: #F7F0D5;
	border: 4rpx solid #FFFFFF;
	border-radius: 50%;
	.float-icon { font-size: 40rpx; color: #5C5237; font-weight: bold; margin-bottom: -4rpx; }
	.float-text { font-size: 20rpx; color: #8F815E; font-weight: bold; }
}

.main-save-btn {
	width: 130rpx;
	height: 130rpx;
	background: linear-gradient(135deg, #FFD966 0%, #E6C45E 100%);
	border: 4rpx solid #FFFFFF;
	border-radius: 40rpx;
	.float-save-text { color: #FFFFFF; font-size: 28rpx; font-weight: 900; margin-bottom: 8rpx; }
	.duck-icon {
		width: 44rpx; height: 44rpx; background: rgba(255, 255, 255, 0.9);
		border-radius: 50%; display: flex; align-items: center; justify-content: center;
		font-size: 20rpx; color: #E6C45E; font-weight: bold;
	}
}

.history-card { 
	background: #FFFFFF; border-radius: 30rpx; padding: 30rpx; margin-bottom: 24rpx;
	.card-head { 
		display: flex; justify-content: space-between; align-items: center;
		.left-info { display: flex; align-items: center; }
		.emotion-dot { width: 16rpx; height: 16rpx; border-radius: 50%; margin-right: 16rpx; }
		.card-date { font-weight: bold; color: #5C5237; font-size: 28rpx; }
		.card-actions { display: flex; gap: 12rpx; }
		.action-btn { 
			font-size: 22rpx; padding: 6rpx 16rpx; border-radius: 16rpx; 
			transition: all 0.2s;
			&.edit-btn { 
				background: linear-gradient(135deg, #FFF9E6 0%, #FFE8B8 100%);
				color: #B8960C;
				border: 1rpx solid #E6D49A;
				&:active { transform: scale(0.95); background: #FFE8B8; }
			}
			&.delete-btn { 
				background: linear-gradient(135deg, #FFF0F0 0%, #FFD9D9 100%);
				color: #C45C5C;
				border: 1rpx solid #FFC9C9;
				&:active { transform: scale(0.95); background: #FFD9D9; }
			}
		}
	}
	.card-body { font-size: 28rpx; margin-top: 18rpx; color: #706342; line-height: 1.6; }
	.card-img { width: 100%; height: 340rpx; border-radius: 16rpx; margin-top: 20rpx; }
}

.empty-tip { text-align: center; color: #B3A47D; margin-top: 100rpx; }
.result-mask { position: fixed; inset: 0; background: rgba(92, 82, 55, 0.4); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.result-card { background: #FFFFFF; width: 75%; border-radius: 48rpx; padding: 56rpx; text-align: center; .result-title { color: #D9B341; font-weight: 900; margin-bottom: 28rpx; } .confirm-btn { background: #E6C45E; color: #FFFFFF; height: 96rpx; line-height: 96rpx; border-radius: 24rpx; } }
.loading-overlay { position: fixed; inset: 0; background: rgba(255, 253, 240, 0.85); display: flex; align-items: center; justify-content: center; z-index: 2000; color: #D9B341; }
</style>