<template>
  <view class="page-container">
    <view class="header">
      <text class="title">白音入眠</text>
      <text class="subtitle">Seamless Vinyl Player</text>
    </view>

    <view class="record-player">
      <view class="platter">
        <view :class="['record', isPlaying ? 'rotating' : '']">
          <view class="record-grooves">
            <view class="record-label">
              <view class="label-inner"></view>
            </view>
          </view>
        </view>
      </view>

      <view :class="['tonearm', isPlaying ? 'playing' : '']">
        <view class="arm-base"></view>
        <view class="arm-body"></view>
        <view class="arm-head"></view>
      </view>
    </view>

    <view class="wave-box">
      <canvas canvas-id="noiseCanvas" id="noiseCanvas" class="noise-canvas"></canvas>
    </view>

    <view class="bottom-panel">
      <view class="progress-section">
        <text class="time-txt">{{ statusText }}</text>
        <view class="slider-bg">
          <view class="slider-fill" :style="{ 
            width: isPlaying ? '100%' : '0%', 
            transition: isPlaying ? 'width 15s linear' : 'none' 
          }"></view>
        </view>
      </view>

      <button class="pub-btn" @tap="handleToggle" :disabled="isTransitioning">
        {{ isPlaying ? '渐渐隐去' : '白音入眠' }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, onUnmounted, onMounted, getCurrentInstance } from 'vue';
import { baseUrl } from '@/utils/api';

const instance = getCurrentInstance();
const isPlaying = ref(false);
const isTransitioning = ref(false);
const statusText = ref('加载中...');

let audioA = null;
let audioB = null;
let activeAudio = null;
let checkTimer = null;
let canvasCtx = null;
let drawTimer = null;

// --- 基础配置 ---
const getMusicUrl = () => {
  // 确保 baseUrl 是 https 或已开启 cleartextTraffic
  return `${baseUrl}/api/music/play/music.mp3`;
};

/**
 * 参考代码 1 的原生安卓逻辑进行封装
 */
const createAudioInstance = (label) => {
  // #ifdef APP-PLUS
  console.log(`[${label}] 正在初始化安卓原生播放器...`);
  const musicUrl = getMusicUrl();

  const player = {
    voicePlayer: null,
    _volume: 0.8,
    isPrepared: false,
    duration: 0,

    init: function() {
      try {
        // 导入代码 1 中的原生类
        const MediaPlayer = plus.android.importClass('android.media.MediaPlayer');
        const AudioAttributes = plus.android.importClass('android.media.AudioAttributes');
        
        this.voicePlayer = new MediaPlayer();

        // 配置音频属性 (ContentType: SPEECH 或 MUSIC)
        const attrBuilder = new AudioAttributes.Builder();
        attrBuilder.setUsage(AudioAttributes.USAGE_MEDIA);
        attrBuilder.setContentType(AudioAttributes.CONTENT_TYPE_MUSIC);
        this.voicePlayer.setAudioAttributes(attrBuilder.build());

        // 设置播放完毕监听 (参考代码 1)
        const completionCB = plus.android.implements('android.media.MediaPlayer$OnCompletionListener', {
          onCompletion: () => {
            console.log(`[${label}] 播放结束`);
          }
        });
        this.voicePlayer.setOnCompletionListener(completionCB);

        // 设置数据源
        this.voicePlayer.setDataSource(musicUrl);
        
        // 关键步骤：准备资源 (网络资源建议用 prepareAsync)
        const self = this;
        const preparedCB = plus.android.implements('android.media.MediaPlayer$OnPreparedListener', {
          onPrepared: (mp) => {
            console.log(`[${label}] 资源准备就绪`);
            self.isPrepared = true;
            self.duration = mp.getDuration();
            if (statusText.value === '加载中...') statusText.value = '静候开启';
          }
        });
        this.voicePlayer.setOnPreparedListener(preparedCB);
        this.voicePlayer.prepareAsync();

        return true;
      } catch (e) {
        console.error(`[${label}] 原生初始化失败:`, e);
        return false;
      }
    },

    play: function() {
      if (this.voicePlayer && this.isPrepared) {
        this.voicePlayer.start();
      }
    },

    pause: function() {
      if (this.voicePlayer && this.voicePlayer.isPlaying()) {
        this.voicePlayer.pause();
      }
    },

    seek: function(ms) {
      if (this.voicePlayer && this.isPrepared) {
        this.voicePlayer.seekTo(ms);
      }
    },

    stop: function() {
      if (this.voicePlayer) {
        this.voicePlayer.stop();
        this.voicePlayer.release(); // 释放原生资源
        this.voicePlayer = null;
      }
    }
  };

  // 通过 getter/setter 适配代码 2 的调用方式
  Object.defineProperty(player, 'volume', {
    get: function() { return this._volume; },
    set: function(v) {
      this._volume = v;
      if (this.voicePlayer) {
        // 安卓原生 setVolume(左声道, 右声道)
        this.voicePlayer.setVolume(v, v);
      }
    }
  });

  Object.defineProperty(player, 'currentTime', {
    get: function() {
      return (this.voicePlayer && this.isPrepared) ? (this.voicePlayer.getCurrentPosition() / 1000) : 0;
    }
  });

  player.init();
  return player;
  // #endif

  // #ifndef APP-PLUS
  // 非 App 环境降级处理
  const iac = uni.createInnerAudioContext();
  iac.src = getMusicUrl();
  return iac;
  // #endif
};

// --- 核心播放逻辑 ---
const crossfade = (outAudio, inAudio) => {
  console.log('🔄 开始淡入淡出轮转');
  inAudio.volume = 0;
  inAudio.play();
  
  let vol = 0.8;
  const fadeInterval = setInterval(() => {
    vol -= 0.08;
    if (vol <= 0) {
      clearInterval(fadeInterval);
      outAudio.pause();
      outAudio.seek(0);
      inAudio.volume = 0.8;
    } else {
      outAudio.volume = Math.max(0, vol);
      inAudio.volume = Math.min(0.8, 0.8 - vol);
    }
  }, 100);
};

const startMonitor = () => {
  if (checkTimer) clearInterval(checkTimer);
  checkTimer = setInterval(() => {
    if (!activeAudio || !isPlaying.value) return;
    
    const durSec = activeAudio.duration / 1000;
    const remaining = durSec - activeAudio.currentTime;
    
    // 剩余 3 秒时开始轮转下一路
    if (durSec > 0 && remaining <= 3) {
      const inAudio = (activeAudio === audioA) ? audioB : audioA;
      const outAudio = activeAudio;
      activeAudio = inAudio;
      crossfade(outAudio, inAudio);
    }
  }, 1000);
};

const handleToggle = () => {
  if (isTransitioning.value) return;

  if (isPlaying.value) {
    isTransitioning.value = true;
    statusText.value = '渐渐隐去...';
    let v = 0.8;
    const timer = setInterval(() => {
      v -= 0.1;
      if (v <= 0) {
        clearInterval(timer);
        if(audioA) audioA.pause();
        if(audioB) audioB.pause();
        isPlaying.value = false;
        isTransitioning.value = false;
        statusText.value = '静候开启';
      } else {
        if(audioA) audioA.volume = v;
        if(audioB) audioB.volume = v;
      }
    }, 100);
  } else {
    if (!audioA || !audioA.isPrepared) {
      uni.showToast({ title: '加载中，请稍候', icon: 'none' });
      return;
    }
    activeAudio = audioA;
    activeAudio.volume = 0.8;
    activeAudio.play();
    isPlaying.value = true;
    statusText.value = '白音入眠';
    startMonitor();
  }
};

// --- 波形动画 ---
const drawWave = () => {
  if (!canvasCtx) return;
  const w = 350, h = 80;

  if (isPlaying.value || isTransitioning.value) {
    const centerY = h / 2;
    canvasCtx.clearRect(0, 0, w, h);
    canvasCtx.setStrokeStyle('#E6C45E');
    canvasCtx.setLineWidth(2);

    for (let i = 0; i <= w; i += 10) {
      const baseAmp = isPlaying.value ? 25 : 10;
      const waveH = Math.sin(Date.now() * 0.005 + i * 0.06) * (baseAmp * 0.5) + (Math.random() - 0.5) * baseAmp;

      canvasCtx.beginPath();
      canvasCtx.moveTo(i, centerY - waveH / 2);
      canvasCtx.lineTo(i, centerY + waveH / 2);
      canvasCtx.stroke();
    }
    canvasCtx.draw();
  }
};

onMounted(() => {
  canvasCtx = uni.createCanvasContext('noiseCanvas', instance.proxy);
  audioA = createAudioInstance('AudioA');
  audioB = createAudioInstance('AudioB');
  drawTimer = setInterval(drawWave, 80);
});

onUnmounted(() => {
  clearInterval(drawTimer);
  clearInterval(checkTimer);
  if (audioA) audioA.stop();
  if (audioB) audioB.stop();
});
</script>

<style lang="scss" scoped>
/* 样式部分保持不变... */
.page-container {
  min-height: 100vh; background-color: #FFFDF5;
  padding: 40rpx; display: flex; flex-direction: column; align-items: center; box-sizing: border-box;
}

.header {
  align-self: flex-start; margin: 40rpx 0 60rpx;
  .title { font-size: 44rpx; color: #5C5237; font-weight: bold; }
  .subtitle { font-size: 22rpx; color: #D6C8A1; display: block; }
}

.record-player {
  position: relative; width: 580rpx; height: 580rpx;
  background-color: #ffffff; border-radius: 40rpx;
  border: 1rpx solid #F7F0D5; box-shadow: 0 20rpx 50rpx rgba(230, 196, 94, 0.1);
  display: flex; align-items: center; justify-content: center;
}

.platter {
  width: 480rpx; height: 480rpx; background-color: #F7F0D5;
  border-radius: 50%; display: flex; align-items: center; justify-content: center;
}

.record {
  width: 450rpx; height: 450rpx; background-color: #333; border-radius: 50%;
  position: relative; border: 8rpx solid #222;
  .record-grooves {
    width: 100%; height: 100%; border-radius: 50%;
    background: repeating-radial-gradient(rgba(255,255,255,0.05), rgba(255,255,255,0.05) 2rpx, transparent 5rpx, transparent 10rpx);
  }
  .record-label {
    position: absolute; width: 140rpx; height: 140rpx; top: 50%; left: 50%; transform: translate(-50%, -50%);
    background-color: #E6C45E; border-radius: 50%; display: flex; align-items: center; justify-content: center;
    .label-inner { width: 20rpx; height: 20rpx; background-color: #FFFDF5; border-radius: 50%; }
  }
}

@keyframes rotate { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
.rotating { animation: rotate 18s linear infinite; }

.tonearm {
  position: absolute; top: 40rpx; right: 60rpx; width: 100rpx; height: 350rpx;
  transition: transform 1.2s cubic-bezier(0.4, 0, 0.2, 1);
  transform-origin: 50rpx 50rpx; transform: rotate(-35deg); z-index: 10;
  &.playing { transform: rotate(8deg); }
  .arm-base { width: 80rpx; height: 80rpx; background: #F7F0D5; border-radius: 50%; border: 4rpx solid #E6C45E; }
  .arm-body { width: 12rpx; height: 280rpx; background: #D6C8A1; position: absolute; left: 34rpx; top: 60rpx; }
  .arm-head { width: 40rpx; height: 60rpx; background: #5C5237; position: absolute; bottom: -10rpx; left: 20rpx; transform: rotate(15deg); }
}

.wave-box { 
  width: 100%; height: 160rpx; margin: 40rpx 0;
  display: flex; justify-content: center; align-items: center; 
  .noise-canvas { width: 100%; height: 100%; } 
}

.bottom-panel {
  width: 100%; margin-top: auto; margin-bottom: 120rpx;
  .progress-section {
    margin-bottom: 50rpx;
    .time-txt { font-size: 24rpx; color: #B3A47D; display: block; margin-bottom: 15rpx; text-align: center;}
    .slider-bg { height: 4rpx; background: #F7F0D5; border-radius: 2rpx; overflow: hidden; .slider-fill { height: 100%; background: #E6C45E; } }
  }
  .pub-btn {
    background-color: #E6C45E; color: #ffffff; height: 100rpx; border-radius: 20rpx; font-weight: bold;
    box-shadow: 0 10rpx 30rpx rgba(230, 196, 94, 0.3); display: flex; align-items: center; justify-content: center;
    &[disabled] { opacity: 0.6; } &:active { transform: scale(0.98); }
  }
}
</style>