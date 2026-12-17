<template>
  <view class="map-container">
    <map 
      v-if="!activePost"
      id="myMap"
      class="map" 
      :latitude="latitude" 
      :longitude="longitude" 
      :markers="markers"
      :show-location="true"
      @tap="onMapTap"
      @markertap="onMarkerTap"
    ></map>
    
    <view v-else class="map-placeholder"></view>

    <view class="bottom-area" v-if="!activePost">
      <view class="input-panel">
        <view class="panel-header">
          <text class="title">发布足迹</text>
          <text class="tips-active" v-if="selectedLat">位置已锁定</text>
          <text class="tips" v-else>点击地图选择位置</text>
        </view>

        <view class="upload-section">
          <view v-if="form.imageBase64" class="preview-wrap">
            <image :src="getImgUrl(form.imageBase64)" mode="aspectFill" class="preview-img"></image>
            <view class="close-icon" @tap="form.imageBase64 = ''">×</view>
          </view>
          <view v-else class="upload-trigger" @tap="chooseImage">
            <view class="plus-icon"></view>
            <text>添加照片</text>
          </view>
          <textarea 
            class="content-input" 
            v-model="form.content" 
            placeholder="这一刻的故事..." 
            maxlength="200"
            :cursor-spacing="30"
          />
        </view>
        <button class="submit-btn" @tap="submitMemory">保存这枚足迹</button>
      </view>
    </view>

    <view class="full-screen-detail" :class="{ 'active': activePost }" v-if="activePost">
      <view class="postcard-wrapper">
        <view class="postcard-main">
          <view class="stamp-mark">
            <view class="stamp-text">PASSED</view>
          </view>
          
          <view class="photo-section">
            <image 
              v-if="activePost.imageUrl" 
              :src="getImgUrl(activePost.imageUrl)" 
              mode="aspectFill" 
              class="main-photo"
              @error="onImgError"
            ></image>
            <view v-else class="photo-none">没有留下影像</view>
          </view>

          <view class="content-section">
            <view class="divider-line"></view>
            <scroll-view scroll-y class="memo-text-box">
              <text class="memo-text">{{ activePost.content || '未填写的记忆...' }}</text>
            </scroll-view>
            
            <view class="footer-info">
              <view class="date-big">{{ activePost.createTime?.split('T')[0] }}</view>
              <view class="loc-small">
                <text>{{ activePost.latitude?.toFixed(4) }}°N</text>
                <text>{{ activePost.longitude?.toFixed(4) }}°E</text>
              </view>
            </view>
          </view>
        </view>
        
        <view class="close-action" @tap="closeDetail">
          <view class="close-line rotate-45"></view>
          <view class="close-line rotate-135"></view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { baseUrl } from '../../utils/api';

// 基础变量与逻辑保持不变
const API_BASE = baseUrl; 
const latitude = ref(31.2304);
const longitude = ref(121.4737);
const selectedLat = ref(null);
const selectedLon = ref(null);
const posts = ref([]);
const activePost = ref(null);
const form = reactive({ content: '', imageBase64: '' });

const getImgUrl = (path) => {
  if (!path) return '';
  if (path.indexOf('http') === 0) return path;
  const base = API_BASE.endsWith('/') ? API_BASE.slice(0, -1) : API_BASE;
  const subPath = path.startsWith('/') ? path : '/' + path;
  return base + subPath;
};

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
      if (res.statusCode === 200) {
        posts.value = res.data.data || res.data;
      }
    }
  });
};

const submitMemory = () => {
  if (!selectedLat.value) return uni.showToast({ title: '请选择位置', icon: 'none' });
  uni.showLoading({ title: '存入记忆' });
  uni.request({
    url: `${API_BASE}/api/map-memory`,
    method: 'POST',
    header: getHeader(),
    data: {
      latitude: selectedLat.value,
      longitude: selectedLon.value,
      content: form.content,
      imageUrl: form.imageBase64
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
  return posts.value.map(item => ({
    id: Number(item.id),
    latitude: item.latitude,
    longitude: item.longitude,
    iconPath: '/static/location.png',
    width: 30, height: 30
  })).concat(selectedLat.value ? [{
    id: 99999, latitude: selectedLat.value, longitude: selectedLon.value,
    iconPath: '/static/location.png', width: 40, height: 40, alpha: 0.8
  }] : []);
});

const onMapTap = (e) => {
  selectedLat.value = e.detail.latitude;
  selectedLon.value = e.detail.longitude;
};

const onMarkerTap = (e) => {
  const markerId = Number(e.detail.markerId);
  if (markerId === 99999) return;
  const post = posts.value.find(p => Number(p.id) === markerId);
  if (post) activePost.value = post;
};

const closeDetail = () => { activePost.value = null; };
const onImgError = (e) => { console.error("图片加载失败", e); };

const chooseImage = async () => {
  try {
    const res = await uni.chooseImage({ count: 1, sizeType: ['compressed'] });
    uni.showLoading({ title: '上传中' });
    uni.uploadFile({
      url: `${API_BASE}/api/file/upload-image`,
      filePath: res.tempFilePaths[0],
      name: 'image',
      header: getHeader(),
      success: (uploadRes) => {
        const data = JSON.parse(uploadRes.data);
        if (data.code === 200) form.imageBase64 = data.data;
      },
      complete: () => uni.hideLoading()
    });
  } catch (e) {}
};

onMounted(() => {
  uni.getLocation({ type: 'gcj02', success: (res) => {
    latitude.value = res.latitude; longitude.value = res.longitude;
  }});
  loadData();
});
</script>

<style scoped>
.map-container { display: flex; flex-direction: column; height: 100vh; background-color: #F7F0D5; }
.map { width: 100%; flex: 1; }
.map-placeholder { width: 100%; flex: 1; background-color: #F7F0D5; }

/* 底部发布面板 */
.input-panel {
  padding: 30rpx 30rpx calc(40rpx + env(safe-area-inset-bottom));
  background: #fff; border-radius: 40rpx 40rpx 0 0;
}
.panel-header { display: flex; justify-content: space-between; margin-bottom: 20rpx; }
.title { font-size: 32rpx; font-weight: bold; color: #5C4B1A; }
.tips-active { font-size: 22rpx; color: #E6C45E; font-weight: bold; }
.tips { font-size: 22rpx; color: #999; }

.upload-section { display: flex; gap: 20rpx; margin-bottom: 30rpx; }
.upload-trigger {
  width: 140rpx; height: 140rpx; background: #fafafa; border: 2rpx dashed #ddd;
  border-radius: 12rpx; display: flex; flex-direction: column; align-items: center; justify-content: center;
}
.plus-icon { width: 30rpx; height: 2rpx; background: #999; position: relative; margin-bottom: 10rpx; }
.plus-icon::after { content: ''; position: absolute; width: 2rpx; height: 30rpx; background: #999; left: 14rpx; top: -14rpx; }

.preview-wrap { width: 140rpx; height: 140rpx; position: relative; }
.preview-img { width: 100%; height: 100%; border-radius: 12rpx; }
.close-icon {
  position: absolute; top: -10rpx; right: -10rpx; width: 34rpx; height: 34rpx;
  background: #ff4d4f; color: #fff; border-radius: 50%; text-align: center; line-height: 30rpx;
}
.content-input { flex: 1; height: 140rpx; background: #f5f5f5; border-radius: 12rpx; padding: 20rpx; font-size: 26rpx; }
.submit-btn { background: #E6C45E; color: #fff; border-radius: 50rpx; font-weight: bold; }

/* 全屏明信片层 */
.full-screen-detail {
  position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
  background-color: rgba(92, 75, 26, 0.95); z-index: 9999;
  display: flex; align-items: center; justify-content: center;
  opacity: 0; transition: opacity 0.3s;
}
.full-screen-detail.active { opacity: 1; }

.postcard-wrapper { width: 85%; position: relative; animation: slideIn 0.5s ease-out; }
@keyframes slideIn {
  from { transform: translateY(50rpx); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.postcard-main {
  background: #FDFBF0; padding: 30rpx; border-radius: 8rpx;
  box-shadow: 0 20rpx 60rpx rgba(0,0,0,0.5); position: relative;
}

.stamp-mark {
  position: absolute; top: 40rpx; right: 40rpx; width: 100rpx; height: 100rpx;
  border: 4rpx double rgba(230, 196, 94, 0.6); border-radius: 50%;
  display: flex; align-items: center; justify-content: center; z-index: 2;
  transform: rotate(15deg);
}
.stamp-text { font-size: 16rpx; color: #E6C45E; font-weight: bold; }

.photo-section { background: #fff; padding: 15rpx 15rpx 60rpx 15rpx; box-shadow: 0 4rpx 15rpx rgba(0,0,0,0.1); }
.main-photo { width: 100%; height: 550rpx; background: #eee; }
.photo-none { height: 300rpx; display: flex; align-items: center; justify-content: center; color: #ccc; font-style: italic; }

.content-section { margin-top: 40rpx; padding: 0 10rpx; }
.divider-line { width: 60rpx; height: 4rpx; background: #E6C45E; margin-bottom: 20rpx; }
.memo-text-box { max-height: 200rpx; }
.memo-text { font-size: 32rpx; color: #5C4B1A; line-height: 1.6; font-style: italic; }

.footer-info {
  margin-top: 40rpx; border-top: 1rpx solid #F7F0D5; padding-top: 20rpx;
  display: flex; justify-content: space-between; align-items: flex-end;
}
.date-big { font-size: 50rpx; font-weight: bold; color: #E6C45E; font-family: serif; }
.loc-small { text-align: right; font-size: 18rpx; color: #B2A67E; }
.loc-small text { display: block; }

.close-action {
  margin: 50rpx auto 0; width: 80rpx; height: 80rpx;
  border: 2rpx solid #fff; border-radius: 50%;
  position: relative; display: flex; align-items: center; justify-content: center;
}
.close-line { position: absolute; width: 40rpx; height: 2rpx; background: #fff; }
.rotate-45 { transform: rotate(45deg); }
.rotate-135 { transform: rotate(135deg); }
</style>