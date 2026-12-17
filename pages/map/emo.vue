<template>
  <view class="map-container">
    <map 
      id="myMap"
      class="map" 
      :latitude="latitude" 
      :longitude="longitude" 
      :markers="markers"
      :show-location="true"
      @tap="onMapTap"
      @markertap="onMarkerTap"
    ></map>

    <view class="input-panel">
      <view class="panel-header">
        <text class="title">发布足迹</text>
        <text class="tips-active" v-if="selectedLat">📍 位置已锁定</text>
        <text class="tips" v-else>点击地图选择位置</text>
      </view>

      <view class="upload-section">
        <view v-if="form.imageBase64" class="preview-wrap">
          <image :src="API_BASE + form.imageBase64" mode="aspectFill" class="preview-img"></image>
          <view class="close-icon" @tap="form.imageBase64 = ''">×</view>
        </view>
        <view v-else class="upload-trigger" @tap="chooseImage">
          <text class="plus">+</text>
          <text>添加照片</text>
        </view>
        <textarea 
          class="content-input" 
          v-model="form.content" 
          placeholder="这一刻的故事..." 
          maxlength="200"
        />
      </view>
      <button class="submit-btn" @tap="submitMemory">保存这枚足迹</button>
    </view>

    <uni-popup ref="detailPopup" type="center" :mask-click="true">
      <view class="postcard-wrapper" v-if="activePost">
        <view class="postcard-card">
          <view class="postcard-mark">COLLECTED</view>
          <view class="polaroid-frame">
            <image v-if="activePost.imageUrl" :src="API_BASE + activePost.imageUrl" mode="aspectFill" class="polaroid-img"></image>
            <view v-else class="polaroid-placeholder">No Photo</view>
          </view>
          <view class="postcard-info">
            <view class="stamp-decoration"></view>
            <text class="text-content">{{ activePost.content || '一段无声的回忆...' }}</text>
            <view class="text-footer">
              <text class="text-date">{{ activePost.createTime?.split('T')[0] }}</text>
              <text class="text-location">{{ activePost.latitude?.toFixed(2) }}°N, {{ activePost.longitude?.toFixed(2) }}°E</text>
            </view>
          </view>
        </view>
        <view class="close-circle" @tap="closeDetail">×</view>
      </view>
    </uni-popup>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue';
import { baseUrl } from '../../utils/api';
const API_BASE = baseUrl;  // baseUrl 是字符串，不是 ref
const latitude = ref(31.2304);
const longitude = ref(121.4737);
const selectedLat = ref(null);
const selectedLon = ref(null);
const posts = ref([]);

// 核心引用
const detailPopup = ref(null); 
const activePost = ref(null);

const form = reactive({ content: '', imageBase64: '' });

const getHeader = () => {
  const token = uni.getStorageSync('token');
  return { 'Authorization': token ? `Bearer ${token}` : '', 'Content-Type': 'application/json' };
};

const loadData = () => {
  uni.request({
    url: `${API_BASE}/api/map-memory`,
    method: 'GET',
    header: getHeader(),
    success: (res) => {
      console.log('📥 加载足迹数据:', res.data);
      if (res.statusCode === 200) {
        posts.value = res.data.data || res.data;
        console.log('✅ 已加载', posts.value.length, '条足迹');
        if (posts.value.length > 0) {
          console.log('📍 第一条足迹数据:', posts.value[0]);
        }
      }
    }
  });
};

const submitMemory = () => {
  if (!selectedLat.value) return uni.showToast({ title: '点地图选个位置', icon: 'none' });
  
  console.log('📤 准备提交足迹数据:');
  console.log('  - latitude:', selectedLat.value);
  console.log('  - longitude:', selectedLon.value);
  console.log('  - content:', form.content);
  console.log('  - imageUrl:', form.imageBase64);
  
  uni.showLoading({ title: '存入记忆' });
  uni.request({
    url: `${API_BASE}/api/map-memory`,
    method: 'POST',
    header: getHeader(),
    data: {
      latitude: selectedLat.value,
      longitude: selectedLon.value,
      content: form.content,
      imageUrl: form.imageBase64  // 存储的是图片 URL，不是 Base64
    },
    success: (res) => {
      if (res.statusCode === 200) {
        uni.showToast({ title: '已记录' });
        form.content = ''; form.imageBase64 = '';
        selectedLat.value = null; selectedLon.value = null;
        loadData();
      }
    },
    complete: () => uni.hideLoading()
  });
};

const markers = computed(() => {
  const m = posts.value.map(item => ({
    id: Number(item.id),
    latitude: item.latitude,
    longitude: item.longitude,
    iconPath: '/static/location.png',
    label: { content: '📍', fontSize: 24, anchorX: -12, anchorY: -24 }
  }));
  if (selectedLat.value) {
    m.push({ id: 99999, latitude: selectedLat.value, longitude: selectedLon.value, label: { content: '🚩' } });
  }
  return m;
});

const onMapTap = (e) => {
  selectedLat.value = e.detail.latitude;
  selectedLon.value = e.detail.longitude;
};

// 稳健的打开逻辑
const onMarkerTap = (e) => {
  const markerId = Number(e.detail.markerId);
  if (markerId === 99999) return;
  
  const post = posts.value.find(p => Number(p.id) === markerId);
  if (post) {
    activePost.value = post;
    nextTick(() => {
      // 增加存在性校验
      if (detailPopup.value && typeof detailPopup.value.open === 'function') {
        detailPopup.value.open();
      } else {
        console.error("Popup instance not ready");
      }
    });
  }
};

// 修复后的关闭逻辑：增加防御性代码
const closeDetail = () => {
  if (detailPopup.value && typeof detailPopup.value.close === 'function') {
    detailPopup.value.close();
  } else {
    // 如果 Ref 真的失效了，尝试重置数据来强行关闭（如果是 v-if 绑定的话）
    activePost.value = null;
    console.warn("Popup ref is null, falling back to data reset.");
  }
};

const chooseImage = async () => {
  try {
    const res = await uni.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera']
    });
    
    const tempFilePath = res.tempFilePaths[0];
    console.log('📸 已选择图片:', tempFilePath);
    
    uni.showLoading({ title: '上传中...' });
    
    // 使用 uploadFile 上传图片到服务器
    uni.uploadFile({
      url: `${API_BASE}/api/file/upload-image`,
      filePath: tempFilePath,
      name: 'image',
      header: getHeader(),
      success: (uploadRes) => {
        console.log('✅ 图片上传成功:', uploadRes);
        try {
          const data = JSON.parse(uploadRes.data);
          if (data.code === 200 && data.data) {
            form.imageBase64 = data.data; // 存储图片 URL
            console.log('📷 图片 URL:', data.data);
            uni.showToast({ title: '上传成功', icon: 'success' });
          } else {
            console.error('上传失败:', data);
            uni.showToast({ title: data.msg || '上传失败', icon: 'none' });
          }
        } catch (e) {
          console.error('解析响应失败:', e);
          uni.showToast({ title: '解析响应失败', icon: 'none' });
        }
      },
      fail: (err) => {
        console.error('❌ 上传失败:', err);
        uni.showToast({ title: '上传失败：' + err.errMsg, icon: 'none' });
      },
      complete: () => {
        uni.hideLoading();
      }
    });
  } catch (e) {
    console.error('选择图片失败:', e);
    uni.showToast({ title: '选择图片失败', icon: 'none' });
  }
};

onMounted(() => {
  uni.getLocation({ type: 'gcj02', success: (res) => {
    latitude.value = res.latitude; longitude.value = res.longitude;
  }});
  loadData();
});
</script>

<style scoped>
/* 配色保持：奶油 F7F0D5, 金黄 E6C45E */
.map-container { display: flex; flex-direction: column; height: 100vh; background: #fff; }
.map { width: 100%; flex: 1; }

.input-panel { padding: 30rpx 30rpx 50rpx; background: #fff; border-radius: 40rpx 40rpx 0 0; box-shadow: 0 -10rpx 40rpx rgba(230, 196, 94, 0.15); }
.panel-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24rpx; }
.title { font-size: 32rpx; font-weight: bold; color: #5C4B1A; }
.tips { font-size: 24rpx; color: #B2A67E; }
.tips-active { font-size: 24rpx; color: #E6C45E; font-weight: bold; }
.upload-section { display: flex; gap: 20rpx; margin-bottom: 30rpx; }
.upload-trigger { width: 140rpx; height: 140rpx; background: #F7F0D5; border: 2rpx dashed #E6C45E; border-radius: 20rpx; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #8B732E; font-size: 20rpx; flex-shrink: 0; }
.preview-wrap { width: 140rpx; height: 140rpx; position: relative; flex-shrink: 0; }
.preview-img { width: 100%; height: 100%; border-radius: 20rpx; }
.close-icon { position: absolute; top: -10rpx; right: -10rpx; width: 36rpx; height: 36rpx; background: #E6C45E; color: #fff; border-radius: 50%; text-align: center; line-height: 32rpx; }
.content-input { flex: 1; height: 140rpx; background: #F7F0D5; opacity: 0.6; border-radius: 20rpx; padding: 20rpx; font-size: 26rpx; color: #5C4B1A; }
.submit-btn { background: #E6C45E; color: #fff; border-radius: 50rpx; font-weight: bold; height: 90rpx; line-height: 90rpx; box-shadow: 0 10rpx 20rpx rgba(230, 196, 94, 0.3); }

/* 明信片设计 */
.postcard-wrapper { display: flex; flex-direction: column; align-items: center; }
.postcard-card { width: 620rpx; background: #FDFBF0; padding: 24rpx; border-radius: 8rpx; box-shadow: 0 30rpx 80rpx rgba(0,0,0,0.3); position: relative; }
.postcard-mark { position: absolute; top: 30rpx; right: 30rpx; width: 110rpx; height: 110rpx; border: 4rpx double rgba(230, 196, 94, 0.4); border-radius: 50%; color: rgba(230, 196, 94, 0.4); font-size: 16rpx; font-weight: bold; display: flex; align-items: center; justify-content: center; transform: rotate(15deg); }
.polaroid-frame { background: #fff; padding: 16rpx 16rpx 80rpx 16rpx; box-shadow: 0 4rpx 15rpx rgba(0,0,0,0.1); transform: rotate(-1deg); }
.polaroid-img { width: 100%; height: 500rpx; background: #F7F0D5; }
.polaroid-placeholder { width: 100%; height: 300rpx; background: #eee; display: flex; align-items: center; justify-content: center; color: #bbb; }
.postcard-info { margin-top: 40rpx; padding: 10rpx; position: relative; }
.stamp-decoration { position: absolute; top: -30rpx; right: 0; width: 70rpx; height: 90rpx; background: #E6C45E; opacity: 0.15; border: 2rpx dashed #E6C45E; }
.text-content { font-size: 32rpx; color: #5C4B1A; line-height: 1.8; display: block; min-height: 120rpx; font-style: italic; }
.text-footer { margin-top: 30rpx; display: flex; justify-content: space-between; align-items: flex-end; border-top: 2rpx solid #F7F0D5; padding-top: 15rpx; }
.text-date { font-size: 44rpx; color: #E6C45E; font-weight: bold; font-family: 'Courier New', Courier, monospace; }
.text-location { font-size: 22rpx; color: #B2A67E; }
.close-circle { margin-top: 40rpx; width: 80rpx; height: 80rpx; border: 4rpx solid #fff; border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 50rpx; background: rgba(0,0,0,0.1); }
</style>