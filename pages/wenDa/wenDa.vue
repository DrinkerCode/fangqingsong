<template>
  <view class="page-container">
    <view class="header">
      <text class="header-title">心理小问答</text>
    </view>
    <view class="container">
      <view class="intro">
        <text class="intro-text">请根据过去一周的实际感受，选择最符合您情况的选项</text>
        <text class="progress-text">{{ currentQuestionIndex + 1 }} / {{ questions.length }}</text>
      </view>
      <view class="question-list">
        <view class="question-item" v-if="currentQuestion">
          <view class="question-content">
            <text class="question-number">{{ currentQuestion.question_number }}.</text>
            <text class="question-text">{{ currentQuestion.content }}</text>
          </view>
          <view class="options-container">
            <view 
              class="option-item" 
              v-for="(option, key) in currentQuestion.options_shuffled" 
              :key="key"
              :class="{ 'selected': selectedAnswers[currentQuestion.question_number] == key }"
              @click="selectOption(currentQuestion.question_number, key)"
            >
              <text class="option-text">{{ option }}</text>
            </view>
          </view>
        </view>
      </view>
      <view class="nav-buttons">
        <button 
          class="nav-btn prev-btn" 
          @click="prevQuestion" 
          :disabled="currentQuestionIndex === 0"
        >
          上一题
        </button>
        <button 
          class="nav-btn next-btn" 
          @click="nextQuestion" 
          :disabled="!selectedAnswers[currentQuestion?.question_number]"
        >
          {{ currentQuestionIndex === questions.length - 1 ? '提交问卷' : '下一题' }}
        </button>
      </view>
      
      <!-- 结果弹窗 -->
      <view v-if="showResult" class="result-modal">
        <view class="modal-mask" @click="closeResult"></view>
        <view class="modal-content">
          <view class="result-header">
            <text class="result-title">测评完成</text>
            <text class="close-btn" @click="closeResult">×</text>
          </view>
          <view class="result-body">
            <view class="result-item">
              <text class="result-text">问卷已提交成功，感谢您的参与！</text>
            </view>
          </view>
          <view class="modal-footer">
            <button class="result-btn" @click="closeResult">知道了</button>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      currentQuestionIndex: 0,
      questions: [
        {
          question_number: 1,
          options_shuffled: {
            "1": "经常",
            "2": "很少",
            "3": "持续",
            "4": "有时"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "我觉得闷闷不乐，情绪低沉",
          reverse_scoring: false
        },
        {
          question_number: 2,
          options_shuffled: {
            "1": "有时",
            "2": "持续",
            "3": "很少",
            "4": "经常"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "我觉得一天之中早晨最好",
          reverse_scoring: true
        },
        {
          question_number: 3,
          options_shuffled: {
            "1": "持续",
            "2": "有时",
            "3": "经常",
            "4": "很少"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "老是莫名地哭出来或觉得想哭",
          reverse_scoring: false
        },
        {
          question_number: 4,
          options_shuffled: {
            "1": "很少",
            "2": "经常",
            "3": "有时",
            "4": "持续"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "我晚上睡眠不好",
          reverse_scoring: false
        },
        {
          question_number: 5,
          options_shuffled: {
            "1": "有时",
            "2": "经常",
            "3": "持续",
            "4": "很少"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "我吃饭像平时一样多",
          reverse_scoring: true
        },
        {
          question_number: 6,
          options_shuffled: {
            "1": "持续",
            "2": "很少",
            "3": "经常",
            "4": "有时"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "我与异性密切接触时和以往一样感到愉快",
          reverse_scoring: true
        },
        {
          question_number: 7,
          options_shuffled: {
            "1": "经常",
            "2": "持续",
            "3": "很少",
            "4": "有时"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "我感觉自己的体重在下降",
          reverse_scoring: false
        },
        {
          question_number: 8,
          options_shuffled: {
            "1": "有时",
            "2": "很少",
            "3": "持续",
            "4": "经常"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "我有便秘的烦恼",
          reverse_scoring: false
        },
        {
          question_number: 9,
          options_shuffled: {
            "1": "很少",
            "2": "持续",
            "3": "有时",
            "4": "经常"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "我觉得心跳比平时快了",
          reverse_scoring: false
        },
        {
          question_number: 10,
          options_shuffled: {
            "1": "持续",
            "2": "经常",
            "3": "有时",
            "4": "很少"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "我无缘无故感到疲乏",
          reverse_scoring: false
        },
        {
          question_number: 11,
          options_shuffled: {
            "1": "经常",
            "2": "有时",
            "3": "很少",
            "4": "持续"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "我的头脑跟平时一样清楚",
          reverse_scoring: true
        },
        {
          question_number: 12,
          options_shuffled: {
            "1": "很少",
            "2": "有时",
            "3": "持续",
            "4": "经常"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "我做事情像平时一样不感到有什么困难",
          reverse_scoring: true
        },
        {
          question_number: 13,
          options_shuffled: {
            "1": "有时",
            "2": "持续",
            "3": "经常",
            "4": "很少"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "我坐卧不安, 难以保持平静",
          reverse_scoring: false
        },
        {
          question_number: 14,
          options_shuffled: {
            "1": "持续",
            "2": "很少",
            "3": "有时",
            "4": "经常"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "我对未来感到有希望",
          reverse_scoring: true
        },
        {
          question_number: 15,
          options_shuffled: {
            "1": "经常",
            "2": "很少",
            "3": "持续",
            "4": "有时"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "我比平时容易生气激动",
          reverse_scoring: false
        },
        {
          question_number: 16,
          options_shuffled: {
            "1": "有时",
            "2": "经常",
            "3": "很少",
            "4": "持续"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "我觉得做出决定是容易的事",
          reverse_scoring: true
        },
        {
          question_number: 17,
          options_shuffled: {
            "1": "很少",
            "2": "经常",
            "3": "持续",
            "4": "有时"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "我觉得自己是有用的人，别人需要我",
          reverse_scoring: true
        },
        {
          question_number: 18,
          options_shuffled: {
            "1": "持续",
            "2": "有时",
            "3": "很少",
            "4": "经常"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "我的生活过得很有意义",
          reverse_scoring: true
        },
        {
          question_number: 19,
          options_shuffled: {
            "1": "经常",
            "2": "持续",
            "3": "有时",
            "4": "很少"
          },
          original_score_map: {
            "很少": 1,
            "有时": 2,
            "经常": 3,
            "持续": 4
          },
          content: "我认为如果我死了别人会生活得更好",
          reverse_scoring: false
        },
        {
          question_number: 20,
          options_shuffled: {
            "1": "有时",
            "2": "很少",
            "3": "经常",
            "4": "持续"
          },
          original_score_map: {
            "很少": 4,
            "有时": 3,
            "经常": 2,
            "持续": 1
          },
          content: "对于平常感兴趣的事我仍旧感兴趣",
          reverse_scoring: true
        }
      ],
      severityLevelList: [
        {
          severity_level: "无抑郁",
          score_min: 0,
          score_max: 52
        },
        {
          severity_level: "轻度抑郁",
          score_min: 53,
          score_max: 62
        },
        {
          severity_level: "中度抑郁",
          score_min: 63,
          score_max: 72
        },
        {
          severity_level: "重度抑郁",
          score_min: 73,
          score_max: 100
        }
      ],
      scoringNote: {
        positive_scoring_rule: "正向计分题（reverse_scoring: false）：很少=1，有时=2，经常=3，持续=4",
        reverse_scoring_rule: "反向计分题（reverse_scoring: true）：很少=4，有时=3，经常=2，持续=1",
        total_score_calculation: "粗分=各题得分相加，标准分（T）=粗分×1.25（四舍五入取整数），评分依据为标准分",
        assessment_period: "评定时间范围：过去一周"
      },
      selectedAnswers: {},
      showResult: false,
      result: {}
    }
  },
  computed: {
    allAnswered() {
      return this.questions.length === Object.keys(this.selectedAnswers).length;
    },
    currentQuestion() {
      return this.questions[this.currentQuestionIndex];
    }
  },
  mounted() {
    // 初始化完成
  },
  methods: {
    // 随机打乱选项顺序
    shuffleOptions(options) {
      const entries = Object.entries(options);
      for (let i = entries.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [entries[i], entries[j]] = [entries[j], entries[i]];
      }
      return Object.fromEntries(entries);
    },
    // 选择选项
    selectOption(questionNumber, optionKey) {
      this.selectedAnswers[questionNumber] = optionKey;
      // 自动跳转到下一题
      if (this.currentQuestionIndex < this.questions.length - 1) {
        this.nextQuestion();
      }
    },
    // 上一题
    prevQuestion() {
      if (this.currentQuestionIndex > 0) {
        this.currentQuestionIndex--;
      }
    },
    // 下一题
    nextQuestion() {
      if (this.currentQuestionIndex < this.questions.length - 1) {
        this.currentQuestionIndex++;
      } else {
        // 最后一题，提交问卷
        this.submitQuiz();
      }
    },
    // 提交问卷并计算分数
    submitQuiz() {
      if (!this.allAnswered) {
        uni.showToast({ title: '请回答所有问题', icon: 'none' });
        return;
      }
      
      let rawScore = 0;
      
      this.questions.forEach(question => {
        const selectedKey = this.selectedAnswers[question.question_number];
        // 获取选中的选项文本
        const selectedOptionText = question.options_shuffled[selectedKey];
        // 根据 original_score_map 获取分数
        const score = question.original_score_map[selectedOptionText];
        rawScore += score;
      });
      
      // 计算标准分
      const standardScore = Math.round(rawScore * 1.25);
      
      // 确定严重程度
      let severityLevel = "";
      for (const level of this.severityLevelList) {
        if (standardScore >= level.score_min && standardScore <= level.score_max) {
          severityLevel = level.severity_level;
          break;
        }
      }
      
      this.result = {
        rawScore,
        standardScore,
        severityLevel
      };
      
      this.showResult = true;
    },
    // 关闭结果弹窗
    closeResult() {
      this.showResult = false;
    },

  }
};
</script>

<style scoped>
/* 主色调：暖黄 #E6C45E，大地色 #5C5237，奶油背景 #FFFDF5，边框 #F0E6CC，辅助文字 #B3A47D */
.page-container {
  min-height: 100vh;
  background-color: #FFFDF5;
}

.header {
  background-color: #E6C45E;
  color: #5C5237;
  padding: 20rpx;
  text-align: center;
  box-shadow: 0 2rpx 8rpx rgba(92, 82, 55, 0.1);
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #5C5237;
}

.container {
  padding: 20rpx;
}

.intro {
  background-color: #FFFFFF;
  border-radius: 10rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(92, 82, 55, 0.08);
  border: 1rpx solid #F0E6CC;
}

.intro-text {
  font-size: 26rpx;
  color: #5C5237;
  line-height: 1.5;
  margin-bottom: 10rpx;
}

.progress-text {
  font-size: 24rpx;
  color: #E6C45E;
  text-align: right;
  font-weight: bold;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.question-item {
  background-color: #FFFFFF;
  border-radius: 10rpx;
  padding: 25rpx;
  box-shadow: 0 2rpx 8rpx rgba(92, 82, 55, 0.08);
  border: 1rpx solid #F0E6CC;
}

.question-content {
  margin-bottom: 20rpx;
  display: flex;
  align-items: flex-start;
}

.question-number {
  font-size: 28rpx;
  font-weight: bold;
  color: #E6C45E;
  margin-right: 15rpx;
  min-width: 40rpx;
}

.question-text {
  font-size: 28rpx;
  color: #5C5237;
  flex: 1;
  line-height: 1.5;
}

.options-container {
  display: flex;
  flex-direction: column;
  gap: 15rpx;
}

.option-item {
  padding: 20rpx;
  border: 2rpx solid #F0E6CC;
  border-radius: 8rpx;
  font-size: 26rpx;
  color: #5C5237;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.option-item:active {
  background-color: #FFFDF5;
}

.option-item.selected {
  border-color: #E6C45E;
  background-color: rgba(230, 196, 94, 0.1);
  color: #E6C45E;
}

/* 导航按钮样式 */
.nav-buttons {
  display: flex;
  gap: 20rpx;
  margin-top: 30rpx;
  margin-bottom: 30rpx;
}

.nav-btn {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  font-size: 32rpx;
  border-radius: 10rpx;
  border: 1rpx solid #F0E6CC;
}

.prev-btn {
  background-color: #FFFFFF;
  color: #5C5237;
  border: 2rpx solid #F0E6CC;
}

.next-btn {
  background-color: #E6C45E;
  color: #5C5237;
  border: none;
}

.nav-btn:disabled {
  background-color: #F0E6CC;
  color: #B3A47D;
  border-color: #F0E6CC;
  opacity: 0.6;
}

/* 结果弹窗样式 */
.result-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 999;
}

.modal-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(92, 82, 55, 0.5);
}

.modal-content {
  position: absolute;
  top: 50%;
  left: 50rpx;
  right: 50rpx;
  background: #FFFFFF;
  border-radius: 20rpx;
  transform: translateY(-50%);
  max-height: 70vh;
  overflow: hidden;
  border: 1rpx solid #F0E6CC;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  border-bottom: 2rpx solid #F0E6CC;
}

.result-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #E6C45E;
}

.close-btn {
  font-size: 40rpx;
  color: #B3A47D;
  padding: 10rpx;
}

.result-body {
  padding: 30rpx;
}

.result-item {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 20rpx;
  padding: 15rpx;
  background-color: #FFFDF5;
  border-radius: 10rpx;
  border: 1rpx solid #F0E6CC;
}

.result-text {
  font-size: 28rpx;
  color: #5C5237;
  line-height: 1.5;
  text-align: center;
}

.modal-footer {
  padding: 0 30rpx 30rpx;
}

.result-btn {
  background: #E6C45E;
  color: #5C5237;
  border-radius: 10rpx;
  font-size: 28rpx;
  height: 80rpx;
  line-height: 80rpx;
  width: 100%;
  border: none;
}

.result-btn:active {
  background-color: #D9B341;
}
</style>