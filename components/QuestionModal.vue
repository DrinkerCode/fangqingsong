<!-- components/QuestionModal.vue -->
<template>
  <view class="question-modal-overlay" @tap="handleClose">
    <view class="question-modal" @tap.stop>
      <view class="modal-header">
        <text class="modal-title">❓ 海丝知识问答</text>
      </view>
      
      <view class="modal-content">
        <text class="question-text">{{ question.question }}</text>
        
        <view class="options-container">
          <view 
            v-for="(option, index) in question.options" 
            :key="index"
            class="option-item"
            :class="{ 'selected': selectedIndex === index }"
            @tap="selectOption(index)"
          >
            <text class="option-label">{{ String.fromCharCode(65 + index) }}.</text>
            <text class="option-text">{{ option }}</text>
          </view>
        </view>
      </view>
      
      <view class="modal-actions">
        <button 
          class="modal-btn submit" 
          :disabled="selectedIndex === null"
          @tap="submitAnswer"
        >
          提交答案
        </button>
        
        <button class="modal-btn close" @tap="handleClose">
          关闭
        </button>
      </view>
	  <!-- 在template中添加错误解析弹窗 -->
<view v-if="showErrorModal" class="error-modal-overlay" @tap="closeErrorModal">
  <view class="error-modal" @tap.stop>
    <view class="error-modal-header">
      <text class="error-modal-title">❌ 回答错误</text>
      <text class="error-modal-close" @tap="closeErrorModal">✕</text>
    </view>
    
    <view class="error-modal-content">
      <view class="error-info">
        <text class="error-label">你选择了：</text>
        <text class="user-answer">{{ errorData.userAnswer }}</text>
      </view>
      
      <view class="correct-info">
        <text class="correct-label">正确答案：</text>
        <text class="correct-answer">{{ errorData.correctAnswer }}</text>
      </view>
      
      <view class="explanation-section">
        <text class="explanation-label">📖 答案解析：</text>
        <text class="explanation-text">{{ errorData.explanation }}</text>
      </view>
    </view>
    
    <view class="error-modal-actions">
      <button class="close-btn" @tap="closeErrorModal">
        关闭
      </button>
    </view>
  </view>
</view>
    </view>
  </view>
</template>

<script>
export default {
  name: "QuestionModal",
  props: {
    question: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      selectedIndex: null
    }
  },
  methods: {
    selectOption(index) {
      this.selectedIndex = index
    },
    
    submitAnswer() {
      if (this.selectedIndex !== null) {
        this.$emit('answer', this.selectedIndex)
      }
    },
    
    handleClose() {
      this.$emit('close')
    }
  }
}
</script>
<style scoped>
.question-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6); /* 稍浅的遮罩 */
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2000;
}

.question-modal {
  width: 80%;
  max-width: 600rpx;
  background: linear-gradient(135deg, #f2e6d0, #f8e7b8); /* 淡金色渐变 */
  border-radius: 20rpx;
  padding: 40rpx 30rpx;
  border: 2rpx solid rgba(139, 107, 45, 0.4); /* 金色边框 */
  box-shadow: 0 20rpx 50rpx rgba(139, 107, 45, 0.3); /* 金色阴影 */
}

.modal-header {
  text-align: center;
  margin-bottom: 30rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid rgba(139, 107, 45, 0.2); /* 金色分隔线 */
}

.modal-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #8B4513; /* 深棕色标题 */
}

.modal-content {
  margin-bottom: 30rpx;
}

.question-text {
  font-size: 30rpx;
  line-height: 1.5;
  margin-bottom: 30rpx;
  display: block;
  font-weight: bold;
  color: #5D4A20; /* 中棕色文字 */
}

.options-container {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.option-item {
  background: rgba(139, 107, 45, 0.08); /* 极浅金色背景 */
  border-radius: 15rpx;
  padding: 25rpx;
  display: flex;
  align-items: center;
  gap: 20rpx;
  border: 2rpx solid rgba(139, 107, 45, 0.15); /* 金色边框 */
  transition: all 0.2s;
}

.option-item:active {
  background: rgba(139, 107, 45, 0.12); /* 点击效果 */
  transform: scale(0.98);
}

.option-item.selected {
  background: rgba(184, 134, 11, 0.15); /* 选中状态深金色背景 */
  border-color: #B8860B; /* 深金色边框 */
  box-shadow: 0 0 15rpx rgba(184, 134, 11, 0.2); /* 金色光晕 */
}

.option-label {
  font-size: 28rpx;
  font-weight: bold;
  color: #8B4513; /* 深棕色选项字母 */
  width: 40rpx;
  text-align: center;
}

.option-text {
  font-size: 28rpx;
  color: #5D4A20; /* 中棕色选项文字 */
  flex: 1;
}

.option-item.selected .option-text {
  color: #8B4513; /* 选中时使用深棕色 */
  font-weight: bold;
}

.modal-actions {
  display: flex;
  gap: 20rpx;
}

.modal-btn {
  flex: 1;
  border: none;
  border-radius: 15rpx;
  padding: 20rpx;
  font-size: 28rpx;
  font-weight: bold;
  color: white;
  transition: all 0.2s;
  border: 1rpx solid rgba(255, 255, 255, 0.2); /* 白色边框增强质感 */
}

.modal-btn:active {
  transform: scale(0.95);
  filter: brightness(0.9);
}

.modal-btn.submit {
  background: linear-gradient(135deg, #8B6B2D, #B8860B); /* 金色渐变 */
  box-shadow: 0 8rpx 20rpx rgba(139, 107, 45, 0.25);
}

.modal-btn.submit:active {
  background: linear-gradient(135deg, #7A5C26, #A6780A); /* 深金色渐变 */
}

.modal-btn.close {
  background: linear-gradient(135deg, #A69B80, #8B7D66); /* 灰金色渐变 */
  box-shadow: 0 8rpx 20rpx rgba(139, 125, 102, 0.25);
}

.modal-btn.close:active {
  background: linear-gradient(135deg, #958A72, #756A5A); /* 深灰金色渐变 */
}

.modal-btn:disabled {
  opacity: 0.5;
  transform: none;
  filter: none;
}
</style>