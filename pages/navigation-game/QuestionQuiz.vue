<template>
  <view class="question-modal">
    <view class="modal-content">
     <view class="modal-header">
       <text class="modal-title">❓ {{ period.name }}海丝知识问答</text>
       <text class="modal-location">{{ location.name }}</text>
       <text class="modal-close" @tap="handleClose">✕</text>
     </view>
      
      <view class="question-content">
        <view class="question-header">
          <text class="question-type">{{ currentQuestion.type === 'choice' ? '选择题' : '判断题' }}</text>
        </view>
        
        <text class="question-text">{{ currentQuestion.question }}</text>
        
        <!-- 选择题 -->
        <view class="choice-options" v-if="currentQuestion.type === 'choice'">
          <view class="option-item" 
                v-for="(option, index) in currentQuestion.options" 
                :key="index"
                @tap="selectAnswer(index)"
                :class="{ 
                  selected: selectedAnswer === index,
                  correct: showResult && index === currentQuestion.answer,
                  wrong: showResult && selectedAnswer === index && selectedAnswer !== currentQuestion.answer
                }">
            <text class="option-label">{{ String.fromCharCode(65 + index) }}.</text>
            <text class="option-text">{{ option }}</text>
            <view class="option-result" v-if="showResult">
              <text class="result-icon" v-if="index === currentQuestion.answer">✅</text>
              <text class="result-icon" v-if="selectedAnswer === index && selectedAnswer !== currentQuestion.answer">❌</text>
            </view>
          </view>
        </view>
        
        <!-- 判断题 -->
        <view class="judge-options" v-else>
          <view class="judge-item true" 
                @tap="selectAnswer(true)"
                :class="{ 
                  selected: selectedAnswer === true,
                  correct: showResult && currentQuestion.answer === true,
                  wrong: showResult && selectedAnswer === true && selectedAnswer !== currentQuestion.answer
                }">
            <text class="judge-text">✅ 正确</text>
            <text class="result-icon" v-if="showResult && currentQuestion.answer === true">✅</text>
          </view>
          <view class="judge-item false" 
                @tap="selectAnswer(false)"
                :class="{ 
                  selected: selectedAnswer === false,
                  correct: showResult && currentQuestion.answer === false,
                  wrong: showResult && selectedAnswer === false && selectedAnswer !== currentQuestion.answer
                }">
            <text class="judge-text">❌ 错误</text>
            <text class="result-icon" v-if="showResult && currentQuestion.answer === false">✅</text>
          </view>
        </view>
        
        <!-- 答案解析 -->
        <view class="answer-explanation" v-if="showResult">
          <text class="explanation-title">📚 知识解析：</text>
          <text class="explanation-text">{{ currentQuestion.explanation }}</text>
        </view>
      </view>
      
      <view class="modal-actions">
        <button class="modal-btn submit" 
                v-if="!showResult"
                @tap="submitAnswer"
                :disabled="selectedAnswer === null">
          提交答案
        </button>
        
        <button class="modal-btn continue" 
                v-else
                @tap="handleContinue">
          {{ isCorrect ? '继续航行' : '我知道了' }}
        </button>
        
        <button class="modal-btn skip" 
                v-if="!showResult"
                @tap="handleSkip">
          跳过
        </button>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: "QuestionQuiz",
  props: {
    period: {
      type: Object,
      required: true
    },
    location: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      showResult: false,
      selectedAnswer: null,
      isCorrect: false,
      currentQuestion: null,
      
      // 各朝代问题库
      questionBanks: {
        1: [ // 秦汉
          {
            type: 'choice',
            question: ' 秦汉时期越秀依托的核心港口是什么？',
            options: [' 番禺港 ', ' 广州港 ', ' 泉州港 ', ' 宁波港 '],
            answer: 0,
            reward: 40,
            explanation: ' 秦汉时期，越秀地区的核心港口为番禺港，是当时岭南地区对外贸易的重要枢纽，也是海上丝绸之路的起点之一。'
          },
          {
            type: 'judge',
            question: ' 秦汉时期通过海上丝绸之路输入越秀的商品包括象牙和珍珠。',
            answer: true,
            reward: 30,
            explanation: ' 秦汉时期，海外的象牙、珍珠、琉璃等奇珍异宝通过海上丝绸之路传入越秀，成为当时重要的进口商品。'
          },
          {
            type: 'choice',
            question: ' 以下哪条航线是秦汉时期越秀出发的主要海丝路线？',
            options: [' 珠江口→南海→中南半岛→印度东海岸 ', ' 珠江口→东海→朝鲜半岛→日本 ', ' 长江口→南海→东南亚→阿拉伯半岛 ', ' 黄河口→渤海→朝鲜半岛→日本 '],
            answer: 0,
            reward: 50,
            explanation: ' 秦汉时期海丝路线以南方航线为主，从越秀（番禺港）出发，经珠江口进入南海，途经中南半岛、马来半岛，最终抵达印度东海岸。'
          },
          {
            type: 'judge',
            question: ' 秦汉时期越秀是岭南地区的外贸和文化交流中心。',
            answer: true,
            reward: 35,
            explanation: ' 作为南海郡治所和番禺港所在地，越秀不仅是岭南的政治中心，更凭借便利的港口条件，成为当时岭南地区对外贸易与文化交流的核心区域。'
          },
          {
            type: 'choice',
            question: ' 秦朝设立的岭南三郡中，管辖越秀地区的是？',
            options: [' 南海郡 ', ' 桂林郡 ', ' 象郡 ', ' 苍梧郡 '],
            answer: 0,
            reward: 45,
            explanation: ' 秦朝统一岭南后设立南海、桂林、象郡三郡，其中南海郡治所位于番禺（今广州越秀一带），直接管辖该区域。'
          }
        ],
        2: [ // 宋代
          {
            type: 'choice',
            question: ' 宋代越秀港的两大贸易主线中，通往菲律宾群岛、印尼群岛的是？',
            options: [' 南洋线 ', ' 西洋线 ', ' 东洋线 ', ' 北洋线 '],
            answer: 2,
            reward: 50,
            explanation: ' 宋代越秀港（广州港）的贸易航线分两大主线，南洋线经珠江口→南海→菲律宾群岛→印尼群岛，是当时重要的东南亚贸易通道。'
          },
          {
            type: 'judge',
            question: ' 宋代从海外输入越秀的香料中，苏木是最主要的品类之一。',
            answer: true,
            reward: 35,
            explanation: ' 宋代海上丝绸之路进口商品以香料为核心，苏木作为常用香料和染料，大量从东南亚输入越秀，成为贸易量最大的商品之一。'
          },
          {
            type: 'choice',
            question: ' 宋代为保障越秀港贸易安全，设立的海防机构是？',
            options: [' 市舶司 ', ' 巡检司 ', ' 海防营 ', ' 水师府 '],
            answer: 1,
            reward: 65,
            explanation: ' 宋代在广州及周边设立巡检司，负责巡查海面、打击海盗，保障海上丝绸之路航线及越秀港的贸易安全。'
          },
          {
            type: 'judge',
            question: ' 宋代越秀港的贸易量在全国沿海港口中位居首位。',
            answer: true,
            reward: 45,
            explanation: ' 宋代广州港（越秀为核心区域）凭借优越的地理位置和成熟的贸易体系，对外贸易量远超泉州、明州等港口，居全国首位。'
          },
          {
            type: 'choice',
            question: ' 宋代通过越秀港出口的 "宋瓷" 中，最受海外欢迎的窑口产品是？',
            options: [' 汝窑 ', ' 官窑 ', ' 景德镇窑 ', ' 德化窑 '],
            answer: 3,
            reward: 75,
            explanation: ' 宋代德化窑生产的白瓷质地温润、造型精美，通过越秀港大量出口海外，成为 "宋瓷" 的代表性品类，深受东南亚、中东地区青睐。'
          }
        ],
        3: [ // 元代
          {
            type: 'choice',
            question: ' 元代市舶司为规范贸易，对进出口商品征收的税收称为？',
            options: [' 关税 ', ' 舶税 ', ' 市税 ', ' 商税 '],
            answer: 1,
            reward: 55,
            explanation: ' 元代市舶司对海上贸易的进出口商品征收专门税收，称为 "舶税"，分为进口税和出口税，是当时朝廷重要的财政收入来源。'
          },
          {
            type: 'judge',
            question: ' 元代越秀港进口的宝石主要来自印度、斯里兰卡等地。',
            answer: true,
            reward: 40,
            explanation: ' 元代海上丝绸之路贸易品类丰富，印度、斯里兰卡出产的红宝石、蓝宝石等宝石，通过越秀港（广州港）大量输入中国。'
          },
          {
            type: 'choice',
            question: ' 元代鼓励海外贸易，允许民间商人参与的贸易形式是？',
            options: [' 朝贡贸易 ', ' 官营贸易 ', ' 私商贸易 ', ' 垄断贸易 '],
            answer: 2,
            reward: 60,
            explanation: ' 元代打破了部分朝代对海外贸易的垄断，允许民间商人在市舶司备案后参与海外贸易，越秀港成为官私贸易的重要集散地。'
          },
          {
            type: 'judge',
            question: ' 元代越秀港的贸易航线已能直达波斯湾的霍尔木兹海峡。',
            answer: true,
            reward: 45,
            explanation: ' 元代海上丝绸之路航线进一步延伸，从越秀港出发经马六甲海峡→印度洋→南亚，可直达波斯湾的霍尔木兹海峡，实现与中东地区的直接贸易。'
          },
          {
            type: 'choice',
            question: ' 元代《岛夷志略》中记载的 "广州通海夷道"，核心起点是？',
            options: [' 番禺港 ', ' 广州扶胥港', ' 泉州港 ', ' 宁波港 '],
            answer: 1,
            reward: 70,
            explanation: ' 汪大渊在《岛夷志略》中记载的 "广州通海夷道"，以元代广州港（核心区域为今越秀）为起点，详细记录了沿线贸易港口和商品。'
          }
        ],
        4: [ // 明代
          {
            type: 'choice',
            question: ' 明代实行什么政策使越秀成为唯一外贸口岸？',
            options: [' 一口通商 ', ' 海禁政策 ', ' 自由贸易 ', ' 朝贡贸易 '],
            answer: 0,
            reward: 80,
            explanation: ' 明代实行"一口通商"政策，规定所有对外贸易必须通过广州进行，使广州成为全国唯一的外贸口岸。'
          },
          {
            type: 'judge',
            question: ' 明代海上丝绸之路的三角贸易主要以茶叶换取白银。',
            answer: true,
            reward: 60,
            explanation: ' 是的，明代的三角贸易中，中国出口茶叶、丝绸、瓷器到欧洲，再从欧洲进口白银，形成了大规模的白银流入。'
          },
          {
            type: 'choice',
            question: ' 明代广州的"十三行"主要经营什么业务？',
            options: [' 对外贸易 ', ' 内贸批发 ', ' 手工业生产 ', ' 钱庄票号 '],
            answer: 0,
            reward: 90,
            explanation: ' 广州"十三行"是清政府特许经营对外贸易的商行，垄断了中国的对外贸易，是当时最重要的贸易机构。'
          }
        ],
        5: [ // 现代
          {
            type: 'choice',
            question: ' 现代越秀作为海丝枢纽，核心联动的中国沿海港口不包括？',
            options: [' 泉州 ', ' 宁波 ', ' 天津 ', ' 厦门 '],
            answer: 2,
            reward: 55,
            explanation: ' 现代越秀以海丝底蕴为核心，联动的中国沿海港口主要为泉州、宁波、厦门等海丝历史港口，天津为北方港口，不在核心联动范围内。'
          },
          {
            type: 'judge',
            question: ' 现代越秀输出的 "广绣" 是海丝文化 IP 与特色商品结合的代表。',
            answer: true,
            reward: 45,
            explanation: ' 广绣作为广州非遗技艺，是现代越秀对外输出的核心文化 IP 之一，同时作为特色商品远销海外，实现了文化与贸易的融合。'
          },
          {
            type: 'choice',
            question: ' 现代海上丝绸之路中，越秀参与的 "文旅融合" 项目不包括？',
            options: [' 海丝遗址保护 ', ' 跨境旅游线路 ', ' 古籍修复展览 ', ' 大宗商品交易 '],
            answer: 3,
            reward: 65,
            explanation: ' 现代越秀的海丝文旅融合项目聚焦遗址保护、跨境旅游、文化展览等，大宗商品交易属于纯经贸合作，不属于文旅融合范畴。'
          },
          {
            type: 'judge',
            question: ' 现代 "一带一路" 倡议中，越秀通过举办学术研讨推动海丝文明互鉴。',
            answer: true,
            reward: 50,
            explanation: ' 越秀在海丝文旅周等活动中，同步举办海丝文化学术研讨会，邀请国内外专家交流，推动不同文明之间的互学互鉴。'
          },
          {
            type: 'choice',
            question: ' 现代越秀引入的海外文旅资源，主要来自海丝沿线的哪个区域？',
            options: [' 东南亚 ', ' 欧洲 ', ' 非洲 ', ' 美洲 '],
            answer: 0,
            explanation: ' 现代越秀依托历史海丝渊源，重点引入东南亚地区的文旅资源，包括民俗展览、旅游线路对接等，强化与东南亚的文旅联动。'
          }
        ]
      }
    };
  },
  computed: {
    // 获取当前朝代的问题库
    currentQuestionBank() {
      return this.questionBanks[this.period.id] || [];
    }
  },
  mounted() {
    this.loadRandomQuestion();
  },
  methods: {
    // 加载随机问题
    loadRandomQuestion() {
      const questions = this.currentQuestionBank;
      if (questions.length > 0) {
        const randomIndex = Math.floor(Math.random() * questions.length);
        this.currentQuestion = questions[randomIndex];
        console.log('加载问题:', this.currentQuestion);
      } else {
        console.error('没有找到问题');
      }
    },
    
    // 选择答案
    selectAnswer(answer) {
      if (!this.showResult) {
        this.selectedAnswer = answer;
      }
    },
    
    // 提交答案
    submitAnswer() {
      if (this.selectedAnswer === null || !this.currentQuestion) return;
      
      this.isCorrect = this.selectedAnswer === this.currentQuestion.answer;
      this.showResult = true;
      
      // 触发答题结果事件
      this.$emit('answer-submitted', {
        isCorrect: this.isCorrect,
        selectedAnswer: this.selectedAnswer,
        correctAnswer: this.currentQuestion.answer,
        reward: this.isCorrect ? this.currentQuestion.reward : 0
      });
    },
    
    // 处理继续
    handleContinue() {
      const result = {
        isCorrect: this.isCorrect,
        goldChange: this.isCorrect ? this.currentQuestion.reward : 0,
        periodId: this.period.id,
        location: this.location.name
      };
      
      if (this.isCorrect) {
        this.$emit('answer-correct', result);
      } else {
        uni.showToast({
          title: '回答错误，请重新答题',
          icon: 'error',
          duration: 2000
        });
        
        // 重新加载问题
        setTimeout(() => {
          this.resetQuiz();
          this.loadRandomQuestion();
        }, 2000);
      }
    },
    
    // 处理跳过
    handleSkip() {
      uni.showModal({
        title: '跳过提示',
        content: '跳过将无法继续航行，确定要跳过吗？',
        success: (res) => {
          if (res.confirm) {
            this.$emit('quiz-skipped', {
              periodId: this.period.id,
              location: this.location.name
            });
          }
        }
      });
    },
    
    // 处理关闭
    handleClose() {
      this.$emit('close');
    },
    
    // 重置答题状态
    resetQuiz() {
      this.showResult = false;
      this.selectedAnswer = null;
      this.isCorrect = false;
    }
  }
};
</script>

<style scoped>
.question-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  width: 90vw;
  background: linear-gradient(135deg, #1a2980, #26d0ce);
  border-radius: 25rpx;
  padding: 40rpx;
  animation: modalAppear 0.3s;
  border: 3rpx solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.5);
  max-height: 80vh;
  overflow-y: auto;
}

@keyframes modalAppear {
  from { opacity: 0; transform: scale(0.8); }
  to { opacity: 1; transform: scale(1); }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid rgba(255, 255, 255, 0.2);
  position: relative;
}

.modal-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #00a6ed;
  flex: 1;
  text-align: center;
}

.modal-location {
  position: absolute;
  left: 0;
  bottom: -25rpx;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  background: rgba(0, 0, 0, 0.3);
  padding: 5rpx 15rpx;
  border-radius: 10rpx;
}

.modal-close {
  font-size: 32rpx;
  color: #fff;
  padding: 10rpx;
  font-weight: bold;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  width: 50rpx;
  height: 50rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  cursor: pointer;
  position: absolute;
  right: 0;
  top: 0;
}

.modal-close:active {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(0.9);
}

.question-content {
  margin-bottom: 40rpx;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25rpx;
}

.question-type {
  font-size: 28rpx;
  font-weight: bold;
  color: #4CAF50;
  background: rgba(76, 175, 80, 0.2);
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
}

.question-reward {
  font-size: 28rpx;
  color: gold;
  font-weight: bold;
}

.question-text {
  font-size: 32rpx;
  line-height: 1.5;
  margin-bottom: 40rpx;
  display: block;
  font-weight: bold;
  color: white;
}

/* 选择题选项 */
.choice-options {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-bottom: 30rpx;
}

.option-item {
  background: rgba(255, 255, 255, 0.1);
  padding: 30rpx;
  border-radius: 15rpx;
  display: flex;
  align-items: center;
  border: 2rpx solid transparent;
  transition: all 0.3s;
  position: relative;
}

.option-item:active:not(.selected) {
  background: rgba(255, 255, 255, 0.2);
}

.option-item.selected {
  background: rgba(33, 150, 243, 0.3);
  border-color: #2196F3;
}

.option-item.correct {
  background: rgba(76, 175, 80, 0.3);
  border-color: #4CAF50;
  animation: pulse 1s;
}

.option-item.wrong {
  background: rgba(244, 67, 54, 0.3);
  border-color: #f44336;
}

@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.02); }
  100% { transform: scale(1); }
}

.option-label {
  font-size: 32rpx;
  font-weight: bold;
  margin-right: 25rpx;
  width: 50rpx;
  color: white;
}

.option-text {
  font-size: 30rpx;
  flex: 1;
  color: white;
}

.option-result {
  position: absolute;
  right: 20rpx;
}

.result-icon {
  font-size: 36rpx;
}

/* 判断题选项 */
.judge-options {
  display: flex;
  gap: 30rpx;
  margin-bottom: 30rpx;
}

.judge-item {
  flex: 1;
  padding: 40rpx 20rpx;
  border-radius: 20rpx;
  text-align: center;
  font-size: 36rpx;
  font-weight: bold;
  transition: all 0.3s;
  border: 3rpx solid transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15rpx;
}

.judge-item.true {
  background: rgba(76, 175, 80, 0.2);
}

.judge-item.false {
  background: rgba(244, 67, 54, 0.2);
}

.judge-item.selected.true {
  background: rgba(76, 175, 80, 0.4);
  border-color: #4CAF50;
}

.judge-item.selected.false {
  background: rgba(244, 67, 54, 0.4);
  border-color: #f44336;
}

.judge-item.correct {
  background: rgba(76, 175, 80, 0.5);
  border-color: #4CAF50;
  animation: pulse 1s;
}

.judge-item.wrong {
  background: rgba(244, 67, 54, 0.5);
  border-color: #f44336;
}

.judge-text {
  flex: 1;
  color: white;
}

/* 答案解析 */
.answer-explanation {
  background: rgba(255, 255, 255, 0.1);
  padding: 25rpx;
  border-radius: 15rpx;
  margin-top: 30rpx;
  animation: slideIn 0.5s;
  border: 1rpx solid rgba(255, 255, 255, 0.2);
}

@keyframes slideIn {
  from { opacity: 0; transform: translateY(20rpx); }
  to { opacity: 1; transform: translateY(0); }
}

.explanation-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #00a6ed;
  margin-bottom: 15rpx;
  display: block;
}

.explanation-text {
  font-size: 26rpx;
  line-height: 1.5;
  color: white;
  display: block;
}

/* 按钮 */
.modal-actions {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.modal-btn {
  color: white;
  border: none;
  padding: 25rpx;
  border-radius: 50rpx;
  font-size: 32rpx;
  font-weight: bold;
  transition: all 0.2s;
  border: 1rpx solid rgba(255, 255, 255, 0.2);
}

.modal-btn:active {
  transform: scale(0.95);
  filter: brightness(0.9);
}

.modal-btn:disabled {
  opacity: 0.5;
  transform: none;
}

.modal-btn.submit {
  background: linear-gradient(135deg, #2196F3, #1976D2);
}

.modal-btn.submit:active {
  background: linear-gradient(135deg, #1976D2, #1565C0);
}

.modal-btn.continue {
  background: linear-gradient(135deg, #4CAF50, #2E7D32);
}

.modal-btn.continue:active {
  background: linear-gradient(135deg, #2E7D32, #1B5E20);
}

.modal-btn.skip {
  background: linear-gradient(135deg, #757575, #424242);
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.9);
}

.modal-btn.skip:active {
  background: linear-gradient(135deg, #424242, #212121);
}
</style>