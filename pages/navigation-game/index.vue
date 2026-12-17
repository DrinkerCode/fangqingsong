<template>
  <view class="game-container">
    <view class="content">
      <view class="game-header">
        <view class="header-back" @tap="goBack">
          <view class="back-icon"></view>
          返回
        </view>
        <text class="header-title">海丝之旅</text>
        <view class="header-info">
          <view class="header-cabin" @tap="showCabin">
            船舱 {{ cabinGoods.length }}/{{ maxCabinCapacity }}
          </view>
        </view>
      </view>

      <PeriodSelection 
        v-if="gameState === 'period-selection'" 
        :periodList="periodList" 
        @select-period="startJourney" 
      />
      
      <JourneyGame 
        v-if="gameState === 'journey' && selectedPeriod" 
        :selectedPeriod="selectedPeriod"
        :isReturnJourney="isReturnJourney"
        :currentStep="currentStep"
        :cabinGoods="cabinGoods"
        :canSail="canSail"
        @new-journey="startNewJourney"
        @sail-forward="handleSailForward"
        @start-return="startReturnJourney"
        @start-new="startNewJourney"
        @open-cabin="showCabin"
        @go-back="goBack"  
      />

      <CabinModal 
        v-if="showCabinModal" 
        :cabinGoods="cabinGoods" 
        :maxCapacity="maxCabinCapacity" 
        @close="closeCabin" 
      />
      
      <QuestionModal 
        v-if="showQuestionModal" 
        :question="currentQuestion" 
        @answer="handleAnswer" 
        @close="closeQuestionModal" 
      />

      <view v-if="showErrorModal" class="modal-overlay" @tap="closeErrorModal">
        <view class="art-modal error-type" @tap.stop>
          <view class="art-modal-header">
            <view class="status-tag warn">答题解析</view>
            <view class="close-cross" @tap="closeErrorModal"></view>
          </view>
          
          <view class="art-modal-content">
            <view class="ans-box user">
              <text class="ans-label">你的回答</text>
              <text class="ans-val">{{ errorData.userAnswer }}</text>
            </view>
            
            <view class="ans-box right">
              <text class="ans-label">正确参考</text>
              <text class="ans-val">{{ errorData.correctAnswer }}</text>
            </view>
            
            <view class="explanation-card">
              <text class="exp-title">知识笔记</text>
              <text class="exp-text">{{ errorData.explanation }}</text>
            </view>
          </view>
          
          <button class="art-btn primary" @tap="closeErrorModal">继续航行</button>
        </view>
      </view>

      <view v-if="showRewardModal" class="modal-overlay" @tap="closeRewardModal">
        <view class="art-modal reward-type" @tap.stop>
          <view class="reward-decoration">
            <view class="star-item"></view>
          </view>
          
          <view class="reward-header">
            <text class="reward-title">航行达成</text>
            <text class="reward-subtitle">{{ selectedPeriod?.name }} 时期</text>
          </view>
          
          <view class="reward-scroll-area">
            <view v-for="(good, index) in rewardGoods" :key="index" class="good-card">
              <view class="good-icon-box">
                <view class="good-category-tag">{{ good.category }}</view>
              </view>
              <view class="good-detail">
                <text class="good-name">{{ good.name }}</text>
                <text class="good-desc">{{ good.desc }}</text>
              </view>
            </view>
          </view>
          
          <view class="storage-hint">已存入船舱 📦</view>
          <button class="art-btn success" @tap="closeRewardModal">确认</button>
        </view>
      </view>

    </view>
  </view>
</template>

<style scoped>
/* 基础容器 */
.game-container {
  width: 100vw;
  min-height: 100vh;
  background-color: #FFFDF5;
  color: #5C5237;
}

/* 顶部栏修复 */
.game-header {
  padding: 60rpx 30rpx 20rpx;
  background: #E6C45E;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-back {
  display: flex;
  align-items: center;
  font-size: 26rpx;
  color: #FFF;
  background: rgba(255,255,255,0.2);
  padding: 10rpx 24rpx;
  border-radius: 40rpx;
}

.back-icon {
  width: 14rpx; height: 14rpx;
  border-left: 3rpx solid #FFF;
  border-bottom: 3rpx solid #FFF;
  transform: rotate(45deg);
  margin-right: 10rpx;
}

.header-title {
  font-size: 34rpx;
  font-weight: 900;
  color: #FFF;
}

.header-cabin {
  font-size: 24rpx;
  background: #FFF;
  color: #E6C45E;
  padding: 10rpx 24rpx;
  border-radius: 40rpx;
  font-weight: bold;
}

/* 通用弹窗蒙层 */
.modal-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(92, 82, 55, 0.4);
  backdrop-filter: blur(8rpx);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

/* 艺术化弹窗主体 */
.art-modal {
  background: #FFFFFF;
  width: 85%;
  border-radius: 50rpx 15rpx 50rpx 15rpx;
  padding: 40rpx;
  border: 1rpx solid #F7F0D5;
  box-shadow: 0 20rpx 60rpx rgba(230, 196, 94, 0.15);
  animation: popUp 0.3s ease-out;
}

@keyframes popUp {
  from { opacity: 0; transform: scale(0.9) translateY(20rpx); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}

/* 解析弹窗细节 */
.art-modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.status-tag {
  padding: 8rpx 24rpx;
  border-radius: 40rpx;
  font-size: 24rpx;
  font-weight: bold;
}

.status-tag.warn { background: #FFFAEA; color: #D9B341; }

.ans-box {
  padding: 20rpx;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
}

.ans-box.user { background: #F9F9F9; border-left: 8rpx solid #D6C8A1; }
.ans-box.right { background: #F7FCEF; border-left: 8rpx solid #A8C97F; }

.ans-label { font-size: 22rpx; color: #B3A47D; display: block; }
.ans-val { font-size: 28rpx; color: #5C5237; font-weight: bold; }

.explanation-card {
  background: #FFFDF5;
  border: 1rpx dashed #E6C45E;
  padding: 25rpx;
  border-radius: 20rpx;
  margin-top: 30rpx;
}

.exp-title { font-size: 26rpx; font-weight: bold; color: #8C7E52; display: block; margin-bottom: 10rpx; }
.exp-text { font-size: 24rpx; color: #8C7E52; line-height: 1.6; }

/* 奖励弹窗细节 */
.reward-type { text-align: center; }

.reward-title { font-size: 40rpx; font-weight: 900; color: #E6C45E; display: block; }
.reward-subtitle { font-size: 24rpx; color: #B3A47D; margin-bottom: 40rpx; display: block; }

.good-card {
  display: flex;
  background: #FFFDF5;
  border: 1rpx solid #F0E6CC;
  border-radius: 30rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  align-items: center;
}

.good-icon-box {
  width: 100rpx; height: 100rpx;
  background: #E6C45E;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.good-category-tag {
  font-size: 18rpx; color: #FFF; font-weight: bold;
}

.good-detail {
  flex: 1; padding-left: 20rpx; text-align: left;
}

.good-name { font-size: 28rpx; font-weight: bold; color: #5C5237; display: block; }
.good-desc { font-size: 22rpx; color: #B3A47D; }

.storage-hint { font-size: 22rpx; color: #D6C8A1; margin: 30rpx 0; }

/* 通用按钮重塑 */
.art-btn {
  width: 100%;
  height: 90rpx;
  line-height: 90rpx;
  border-radius: 30rpx;
  font-size: 30rpx;
  font-weight: bold;
  border: none;
  transition: transform 0.1s;
}

.art-btn.primary { background: #E6C45E; color: #FFF; }
.art-btn.success { background: #A8C97F; color: #FFF; }

.art-btn:active { transform: scale(0.98); }

.close-cross {
  width: 40rpx; height: 40rpx;
  position: relative;
}

.close-cross::before, .close-cross::after {
  content: ''; position: absolute;
  top: 50%; left: 50%;
  width: 30rpx; height: 4rpx;
  background: #D6C8A1;
  border-radius: 4rpx;
}
.close-cross::before { transform: translate(-50%, -50%) rotate(45deg); }
.close-cross::after { transform: translate(-50%, -50%) rotate(-45deg); }
</style>
<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import PeriodSelection from '../../components/PeriodSelection.vue'
import JourneyGame from '../../components/JourneyGame.vue'
import CabinModal from '../../components/CabinModal.vue'
import QuestionModal from '../../components/QuestionModal.vue'



// 航海体验状态
const gameState = ref('period-selection')

// 航海体验数据
const currentStep = ref(0)
const isReturnJourney = ref(false)
const canSail = ref(true)
const totalGold = ref(0) // 金币总数

// 模态框控制
const showCabinModal = ref(false)
const showQuestionModal = ref(false)
const showRewardModal = ref(false)

// 航海体验数据
const selectedPeriod = ref(null)
const rewardGoods = ref([])
const currentQuestion = ref(null)
const questionList = ref([])
const usedQuestions = ref(new Set())

// 船舱设置
const maxCabinCapacity = 50
const cabinGoods = ref([])

// 问题库
const questionBanks = {
  1: [ // 秦汉
    {
      type: 'choice',
      question: '秦汉时期越秀依托的核心港口是什么？',
      options: ['番禺港', '广州港', '泉州港', '宁波港'],
      answer: 0,
      reward: 40,
      explanation: '秦汉时期，越秀地区的核心港口为番禺港，是当时岭南地区对外贸易的重要枢纽，也是海上丝绸之路的起点之一。'
    },
    {
      type: 'judge',
      question: '秦汉时期通过海上丝绸之路进口越秀的商品包括象牙和珍珠。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 30,
      explanation: '秦汉时期，海外的象牙、珍珠、琉璃等奇珍异宝通过海上丝绸之路传入越秀，成为当时重要的进口商品。'
    },
    {
      type: 'choice',
      question: '以下哪条航线是秦汉时期越秀出发的主要海丝路线？',
      options: ['珠江口→南海→中南半岛→印度东海岸', '珠江口→东海→朝鲜半岛→日本', '长江口→南海→东南亚→阿拉伯半岛', '黄河口→渤海→朝鲜半岛→日本'],
      answer: 0,
      reward: 50,
      explanation: '秦汉时期海丝路线以南方航线为主，从越秀（番禺港）出发，经珠江口进入南海，途经中南半岛、马来半岛，最终抵达印度东海岸。'
    },
    {
      type: 'judge',
      question: '秦汉时期越秀是岭南地区的外贸和文化交流中心。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 35,
      explanation: '作为南海郡治所和番禺港所在地，越秀不仅是岭南的政治中心，更凭借便利的港口条件，成为当时岭南地区对外贸易与文化交流的核心区域。'
    },
    {
      type: 'choice',
      question: '秦朝设立的岭南三郡中，管辖越秀地区的是？',
      options: ['南海郡', '桂林郡', '象郡', '苍梧郡'],
      answer: 0,
      reward: 45,
      explanation: '秦朝统一岭南后设立南海、桂林、象郡三郡，其中南海郡治所位于番禺（今广州越秀一带），直接管辖该区域。'
    },
	
	  {
	    type: 'choice',
	    question: '秦汉时期从番禺港出发的海船，最远可抵达下列哪一地区？',
	    options: ['马来半岛', '印度半岛', '阿拉伯半岛', '红海沿岸'],
	    answer: 1,
	    reward: 40,
	    explanation: '据《汉书·地理志》记载，汉代船队自番禺（今广州）出发，经东南亚抵达印度半岛南部的黄支国，已可换回“明珠、璧流离”等物，是当时官方记录的最远航点。'
	  },
	  {
	    type: 'choice',
	    question: '汉武帝在岭南设置的首个“海关于郡”机构，其治所位于今天的哪座城市？',
	    options: ['广州', '泉州', '宁波', '湛江'],
	    answer: 0,
	    reward: 40,
	    explanation: '元鼎六年（前111年）平南越后，汉廷在番禺设“番禺关”，为史载岭南最早具有海关职能的机构，标志着海上丝绸之路纳入国家直接管理。'
	  },
	  {
	    type: 'judge',
	    question: '秦汉时期番禺港出口的大宗商品中，铁器与青铜兵器占据最主要份额。',
	    options: ['正确', '错误'],
	    answer: 1,
	    reward: 30,
	    explanation: '考古与文献均显示，番禺港出口以丝绸、陶瓷、漆器为主，铁器受汉廷“兵器不得出关”禁令限制，仅少量农具可合法外销，远非大宗。'
	  },
	  {
	    type: 'choice',
	    question: '下列哪件汉代文物直接印证了番禺港与东南亚的海上贸易？',
	    options: ['南越王墓出土波斯银盒', '马王堆汉墓素纱单衣', '满城汉墓金缕玉衣', '海昏侯墓孔子屏风'],
	    answer: 0,
	    reward: 40,
	    explanation: '广州南越王墓出土的波斯风格银盒，经成分检测为西亚制品，是岭南通过海上丝绸之路与印度洋沿岸直接贸易的最早实物证据。'
	  },
	  {
	    type: 'judge',
	    question: '东汉时期，朝廷在越秀山下兴建“番禺学宫”，专为培养海上贸易译使人才。',
	    options: ['正确', '错误'],
	    answer: 1,
	    reward: 30,
	    explanation: '东汉岭南并无“番禺学宫”之设；译使培养由黄门属官在京师完成，地方仅设郡学，功能以儒家教育为主，不涉外贸译职。'
	  }
	
  ],
  2: [ // 宋代
    {
      type: 'choice',
      question: '宋代越秀港的两大贸易主线中，通往菲律宾群岛、印尼群岛的是？',
      options: ['南洋线', '西洋线', '东洋线', '北洋线'],
      answer: 0,
      reward: 50,
      explanation: '宋代越秀港（广州港）的贸易航线分两大主线，南洋线经珠江口→南海→菲律宾群岛→印尼群岛，是当时重要的东南亚贸易通道。'
    },
    {
      type: 'judge',
      question: '宋代从海外进口越秀的香料中，苏木是最主要的品类之一。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 35,
      explanation: '宋代海上丝绸之路进口商品以香料为核心，苏木作为常用香料和染料，大量从东南亚流入到越秀，成为贸易量最大的商品之一。'
    },
    {
      type: 'choice',
      question: '宋代为保障越秀港贸易安全，设立的海防机构是？',
      options: ['市舶司', '巡检司', '海防营', '水师府'],
      answer: 1,
      reward: 65,
      explanation: '宋代在广州及周边设立巡检司，负责巡查海面、打击海盗，保障海上丝绸之路航线及越秀港的贸易安全。'
    },
    {
      type: 'judge',
      question: '宋代越秀港的贸易量在全国沿海港口中位居首位。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 45,
      explanation: '宋代广州港（越秀为核心区域）凭借优越的地理位置和成熟的贸易体系，对外贸易量远超泉州、明州等港口，居全国首位。'
    },
    {
      type: 'choice',
      question: '宋代通过越秀港出口的 "宋瓷" 中，最受海外欢迎的窑口产品是？',
      options: ['汝窑', '官窑', '景德镇窑', '德化窑'],
      answer: 3,
      reward: 75,
      explanation: '宋代德化窑生产的白瓷质地温润、造型精美，通过越秀港大量出口海外，成为 "宋瓷" 的代表性品类，深受东南亚、中东地区青睐。'
    },
    {
      type: 'choice',
      question: '宋代越秀港对外贸易的主要管理机构是什么？',
      options: ['市舶司', '海关总署', '贸易司', '船政司'],
      answer: 0,
      reward: 60,
      explanation: '宋代在广州设立市舶司，专门管理海外贸易，这是中国历史上第一个正式的对外贸易管理机构。'
    },
    {
      type: 'judge',
      question: '宋代海上丝绸之路最远到达了非洲东海岸。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 40,
      explanation: '是的，宋代的海上丝绸之路航线已经延伸到非洲东海岸的桑给巴尔等地，贸易网络覆盖大半个印度洋。'
    },
    {
      type: 'choice',
      question: '宋代从广州出口量最大的商品是什么？',
      options: ['陶瓷', '茶叶', '丝绸', '香料'],
      answer: 0,
      reward: 70,
      explanation: '宋代是中国瓷器制造的鼎盛时期，陶瓷成为海上丝绸之路最重要的出口商品，远销世界各地。'
    }, {
    type: 'choice',
    question: '南宋时期被誉为“东方第一大港”、贸易额一度超过广州的城市是？',
    options: ['泉州', '明州', '杭州', '温州'],
    answer: 0,
    reward: 40,
    explanation: '泉州港在南宋后期跃居全国首位，年贸易额估算达数百万贯，被阿拉伯旅行家伊本·白图泰称为“世界最大之港” 。'
  },
  {
    type: 'judge',
    question: '宋代《元丰市舶条法》规定：凡前往日本、高丽的商船，必须由明州市舶司签发“公凭”方可出洋。',
    options: ['正确', '错误'],
    answer: 0,
    reward: 30,
    explanation: '元丰三年颁布的法令明确实行“航线分流”：赴东南亚、西亚者限广州，赴日、韩者限明州，违者以走私论处 。'
  },
  {
    type: 'choice',
    question: '下列哪一项是宋代海外贸易出口量最大、被周边国家广泛用作货币的商品？',
    options: ['铜钱', '瓷器', '茶叶', '丝绸'],
    answer: 0,
    reward: 40,
    explanation: '宋钱铸造精良，在日本、高丽、东南亚大量流通，形成“宋钱区”，年输出动辄数千万枚，成为事实上的国际通货 。'
  },
  {
    type: 'judge',
    question: '南宋初年，市舶司的年收入约占国家财政总收入的5%左右。',
    options: ['正确', '错误'],
    answer: 1,
    reward: 30,
    explanation: '据《建炎以来朝野杂记》统计，南宋初期市舶收入占比高达15%—20%，是朝廷最重要的财政支柱之一 。'
  }
  ],
  3: [ // 元代
    {
      type: 'choice',
      question: '元代市舶司为规范贸易，对进出口商品征收的税收称为？',
      options: ['关税', '舶税', '市税', '商税'],
      answer: 1,
      reward: 55,
      explanation: '元代市舶司对海上贸易的进出口商品征收专门税收，称为 "舶税"，分为进口税和出口税，是当时朝廷重要的财政收入来源。'
    },
    {
      type: 'judge',
      question: '元代越秀港进口的宝石主要来自印度、斯里兰卡等地。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 40,
      explanation: '元代海上丝绸之路贸易品类丰富，印度、斯里兰卡出产的红宝石、蓝宝石等宝石，通过越秀港（广州港）大量流入中国。'
    },
    {
      type: 'choice',
      question: '元代鼓励海外贸易，允许民间商人参与的贸易形式是？',
      options: ['朝贡贸易', '官营贸易', '私商贸易', '垄断贸易'],
      answer: 2,
      reward: 60,
      explanation: '元代打破了部分朝代对海外贸易的垄断，允许民间商人在市舶司备案后参与海外贸易，越秀港成为官私贸易的重要集散地。'
    },
    {
      type: 'judge',
      question: '元代越秀港的贸易航线已能直达波斯湾的霍尔木兹海峡。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 45,
      explanation: '元代海上丝绸之路航线进一步延伸，从越秀港出发经马六甲海峡→印度洋→南亚，可直达波斯湾的霍尔木兹海峡，实现与中东地区的直接贸易。'
    },
    {
      type: 'choice',
      question: '元代《岛夷志略》中记载的 "广州通海夷道"，核心起点是？',
      options: ['番禺港', '广州扶胥港', '泉州港', '宁波港'],
      answer: 1,
      reward: 70,
      explanation: '汪大渊在《岛夷志略》中记载的 "广州通海夷道"，以元代广州港（核心区域为今越秀）为起点，详细记录了沿线贸易港口和商品。'
    },
    {
      type: 'choice',
      question: '元代在越秀设立的贸易管理机构是什么？',
      options: ['市舶司', '商行', '海关', '贸易局'],
      answer: 0,
      reward: 70,
      explanation: '元代继承宋制，继续在广州设立市舶司管理海外贸易，并制定了更加完善的贸易法规。'
    },
    {
      type: 'judge',
      question: '元代海上丝绸之路的贸易范围比宋代有所缩小。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 50,
      explanation: '错误。元代的海上丝绸之路贸易范围比宋代更加扩大，航线延伸到了红海和东非地区。'
    },
    {
      type: 'choice',
      question: '元代著名的航海家汪大渊是从哪里出发进行远洋航行的？',
      options: ['广州', '泉州', '宁波', '扬州'],
      answer: 0,
      reward: 80,
      explanation: '汪大渊是从广州出发进行他的两次远洋航行，其著作《岛夷志略》记载了当时的海上贸易情况。'
    },
	
	  {
	    type: 'choice',
	    question: '元代市舶司对进口货物征收实物税的法定名称是？',
	    options: ['关税', '抽解', '舶税', '市税'],
	    answer: 1,
	    reward: 60,
	    explanation: '元代市舶条法规定，对到港舶货先按“粗色十五取二、细色十取二”比例征收实物，称为“抽解”，是市舶司最核心的财政收入环节。'
	  },
	  {
	    type: 'choice',
	    question: '元代舶商回帆时必须返回原发港接受抽解，这一制度称？',
	    options: ['回舶法', '原港抽解', '不许拗蕃', '回帆抽分'],
	    answer: 2,
	    reward: 55,
	    explanation: '《延祐市舶法》严禁“拗蕃”（私投别港），海船必须回原请市舶司接受“迎海检阅”与抽解，违者按漏舶罪究治。'
	  },
	  {
	    type: 'choice',
	    question: '至元三十年（1293年）元朝颁布的《市舶抽分杂禁》共多少条？',
	    options: ['十八条', '二十二条', '三十条', '四十条'],
	    answer: 1,
	    reward: 65,
	    explanation: '《元史·食货志》明确记载，至元三十年定《市舶抽分杂禁》凡二十二条，对抽解比例、违禁品、拗蕃处罚等作出系统规定。'
	  },
	  {
	    type: 'judge',
	    question: '元代广州港市舶司由中书省直管，而非行省管辖。',
	    options: ['正确', '错误'],
	    answer: 1,
	    reward: 45,
	    explanation: '错误。《元史·食货志》及考古文献均载，广州市舶司“由行省直接管辖”，中书省仅负责制定则法，日常抽解、博买、发卖悉委行省委官。'
	  },
	  {
	    type: 'judge',
	    question: '元代广州港出口的“官本船”货物，所有权归朝廷，利润按官七民三分成。',
	    options: ['正确', '错误'],
	    answer: 0,
	    reward: 50,
	    explanation: '正确。元廷推行“官本船”制度：政府给本造船、配货，私商经营，回程后利润官方七成、商人三成，广州亦执行此制。'
	  }
	
  ],
  4: [ // 明代
    {
      type: 'choice',
      question: '明代实行什么政策使越秀成为唯一外贸口岸？',
      options: ['一口通商', '海禁政策', '自由贸易', '朝贡贸易'],
      answer: 0,
      reward: 80,
      explanation: '明代实行"一口通商"政策，规定所有对外贸易必须通过广州进行，使广州成为全国唯一的外贸口岸。'
    },
    {
      type: 'judge',
      question: '明代海上丝绸之路的三角贸易主要以茶叶换取白银。',
	  options: ['正确', '错误'],
      answer:0,
      reward: 60,
      explanation: '是的，明代的三角贸易中，中国出口茶叶、丝绸、瓷器到欧洲，再从欧洲进口白银，形成了大规模的白银流入。'
    },
    {
      type: 'choice',
      question: '明代广州的"十三行"主要经营什么业务？',
      options: ['对外贸易', '内贸批发', '手工业生产', '钱庄票号'],
      answer: 0,
      reward: 90,
      explanation: '广州"十三行"是清政府特许经营对外贸易的商行，垄断了中国的对外贸易，是当时最重要的贸易机构。'
    },
	
	  {
	    type: 'choice',
	    question: '明代洪武十三年（1380年）在越秀山兴建的镇海楼，最初主要功能是什么？',
	    options: ['观景名楼', '军事瞭望与控御', '文人雅集', '宗教祭祀'],
	    answer: 1,
	    reward: 65,
	    explanation: '镇海楼为永嘉侯朱亮祖镇守广州时所建，位于城北制高点，兼具瞭望、控御与象征明王朝对岭南统治的政治意义。'
	  },
	  {
	    type: 'choice',
	    question: '明代“广州通海夷道”最西端的官方记录终点是哪里？',
	    options: ['波斯湾', '红海', '好望角', '东非沿岸'],
	    answer: 1,
	    reward: 70,
	    explanation: '《明实录》《郑和航海图》均记船队经印度洋入红海，至天方（麦加）一带，为明代官方航线最西端。'
	  },
	  {
	    type: 'choice',
	    question: '明代广州“十三行”获得对外贸易专营权始于哪一年？',
	    options: ['1524年', '1557年', '1685年', '1757年'],
	    answer: 2,
	    reward: 75,
	    explanation: '清康熙二十四年（1685年）设粤海关，随即“以商承课”，广州十三行取得外贸垄断权；乾隆二十二年（1757年）“一口通商”后地位进一步巩固。'
	  },
	  {
	    type: 'choice',
	    question: '明代越秀地区出口量最大的三类商品被西方商人统称为什么？',
	    options: ['广州三宝', '茶丝瓷', '东方三大件', '南海三珍'],
	    answer: 1,
	    reward: 60,
	    explanation: '茶叶、丝绸、瓷器占广州港出口总值80%以上，西文史料习称“the great three of Canton”。'
	  },
	  {
	    type: 'choice',
	    question: '明代“广彩”瓷器兴起的主要原因是？',
	    options: ['宫廷御用量增加', '欧洲来样加工需求', '内销市场扩大', '原料产地转移'],
	    answer: 1,
	    reward: 55,
	    explanation: '18世纪欧洲商人在广州设“彩炉厂”，提供纹章、族徽来样，本地窑口照样彩绘后焙烧，形成外销“广彩”。'
	  },
	  {
	    type: 'judge',
	    question: '明代越秀山古城墙是广州现存唯一一段明代城墙遗存。',
	    options: ['正确', '错误'],
	    answer: 0,
	    reward: 50,
	    explanation: '越秀山古城墙长约1000米，为1380年所建，是广州现存最完整、最长的明代城墙段落，被定为“明初广州三大地面古迹”之一。'
	  },
	  {
	    type: 'judge',
	    question: '明代实行“海禁”期间，越秀港的对外贸易被完全停止。',
	    options: ['正确', '错误'],
	    answer: 1,
	    reward: 45,
	    explanation: '错误。洪武至嘉靖“海禁”时期，广州仍通过“贡舶贸易”与“月港—澳门”走私网络保持对外流通，越秀港并未完全停摆。'
	  },
	  {
	    type: 'judge',
	    question: '明代广州出口的生丝占当时中国生丝出口总量的七成以上。',
	    options: ['正确', '错误'],
	    answer: 0,
	    reward: 50,
	    explanation: '官方档案统计，18世纪后期广州一口通商时期，生丝出口量占全国对外总量约70%-80%，主要经越秀十三行输出。'
	  },
	  {
	    type: 'choice',
	    question: '明代著名清官周新曾任广州哪一官职，负责纠察外贸与盐税？',
	    options: ['按察使', '布政使', '市舶提举', '两广总督'],
	    answer: 0,
	    reward: 60,
	    explanation: '周新于永乐年间任广东按察使，兼理盐课、外贸纠察，被称为“冷面寒铁公”。'
	  },
	  {
	    type: 'choice',
	    question: '明代“番禺学宫”位于今越秀区，其主要功能是什么？',
	    options: ['祭祀孔子与官办教育', '接待外国使节', '贮存市舶货物', '训练水师'],
	    answer: 0,
	    reward: 55,
	    explanation: '番禺学宫即今广州农民运动讲习所旧址，始建于明洪武年间，为祭孔与府学所在地，是越秀现存明代官办教育建筑代表。'
	  }
	
  ],
  5: [ // 现代
    {
      type: 'choice',
      question: '现代越秀作为海丝枢纽，核心联动的中国沿海港口不包括？',
      options: ['泉州', '宁波', '天津', '厦门'],
      answer: 2,
      reward: 55,
      explanation: '现代越秀以海丝底蕴为核心，联动的中国沿海港口主要为泉州、宁波、厦门等海丝历史港口，天津为北方港口，不在核心联动范围内。'
    },
    {
      type: 'judge',
      question: '现代越秀出口的 "广绣" 是海丝文化 IP 与特色商品结合的代表。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 45,
      explanation: '广绣作为广州非遗技艺，是现代越秀对外出口的核心文化 IP 之一，同时作为特色商品远销海外，实现了文化与贸易的融合。'
    },
    {
      type: 'choice',
      question: '现代海上丝绸之路中，越秀参与的 "文旅融合" 项目不包括？',
      options: ['海丝遗址保护', '跨境旅游线路', '古籍修复展览', '大宗商品交易'],
      answer: 3,
      reward: 65,
      explanation: '现代越秀的海丝文旅融合项目聚焦遗址保护、跨境旅游、文化展览等，大宗商品交易属于纯经贸合作，不属于文旅融合范畴。'
    },
    {
      type: 'judge',
      question: '现代 "一带一路" 倡议中，越秀通过举办学术研讨推动海丝文明互鉴。',
	  options: ['正确', '错误'],
      answer: 0,
      reward: 50,
      explanation: '越秀在海丝文旅周等活动中，同步举办海丝文化学术研讨会，邀请国内外专家交流，推动不同文明之间的互学互鉴。'
    },
    {
      type: 'choice',
      question: '现代越秀引入的海外文旅资源，主要来自海丝沿线的哪个区域？',
      options: ['东南亚', '欧洲', '非洲', '美洲'],
      answer: 0,
      reward: 60,
      explanation: '现代越秀依托历史海丝渊源，重点引入东南亚地区的文旅资源，包括民俗展览、旅游线路对接等，强化与东南亚的文旅联动。'
    },
    {
      type: 'choice',
      question: '现代越秀举办什么活动来传承海上丝绸之路文化？',
      options: ['海丝文旅周', '广交会', '文化节', '贸易展'],
      answer: 0,
      reward: 100,
      explanation: '越秀区举办"海上丝绸之路文化旅游周"活动，通过文化展览、学术研讨、旅游推广等形式传承海丝文化。'
    },
    {
      type: 'judge',
      question: '现代海上丝绸之路主要注重商品贸易，不注重文化交流。',
	  options: ['正确', '错误'],
      answer: 1,
      reward: 80,
      explanation: '错误。现代海上丝绸之路强调"共商、共建、共享"，既重视经贸合作，也重视人文交流和文明互鉴。'
    },
    {
      type: 'choice',
      question: '"一带一路"倡议中，海上丝绸之路的重点方向是什么？',
      options: ['从中国到欧洲', '从中国到东南亚', '从中国沿海经南海到印度洋、欧洲', '环太平洋贸易'],
      answer: 2,
      reward: 100,
      explanation: '海上丝绸之路重点方向是从中国沿海港口过南海到印度洋，延伸至欧洲；从中国沿海港口过南海到南太平洋。'
    },
	
	  {
	    type: 'choice',
	    question: '2024—2026年广州国际航运枢纽行动计划中，越秀区重点联动的国内海丝港口不包括？',
	    options: ['泉州', '宁波', '厦门', '青岛'],
	    answer: 3,
	    reward: 60,
	    explanation: '行动计划提出与大湾区港口群及泉州、宁波、厦门等海丝历史港口强化联动，青岛不在本轮“海丝”核心联动名单。'
	  },
	  {
	    type: 'judge',
	    question: '现代越秀推出的“海丝礼物”文创IP中包含以南宋兽面纹瓦当为原型的雪糕。',
	    options: ['正确', '错误'],
	    answer: 0,
	    reward: 50,
	    explanation: '2025海丝文旅周期间，越秀首发食品类“海丝礼物”——南宋兽面纹瓦当文创雪糕，实现海丝记忆的可品尝转化。'
	  },
	  {
	    type: 'choice',
	    question: '现代越秀在海丝文旅融合中重点引入的海外文旅资源主要来自哪个区域？',
	    options: ['东南亚', '欧洲', '非洲', '南美洲'],
	    answer: 0,
	    explanation: '越秀区官方文件明确把“东南亚沿线”列为首要合作圈层，重点引入其民俗、非遗、旅游线路等文旅资源。'
	  },
	  {
	    type: 'judge',
	    question: '现代越秀通过“湾区一港通”模式将海丝贸易服务拓展至广东省内外多个支线港。',
	    options: ['正确', '错误'],
	    answer: 0,
	    reward: 55,
	    explanation: '广州港务局计划2024—2026年把出口“湾区一港通”覆盖范围由珠三角延伸至粤东、粤西、粤北等支线码头，越秀作为枢纽提供配套服务。'
	  },
	  {
	    type: 'choice',
	    question: '现代越秀建设海丝文化体验街区时，提出的空间结构不包括以下哪项？',
	    options: ['三街一径', '4个社区营造', '1个智慧街区体系', '滨江金融带'],
	    answer: 3,
	    reward: 65,
	    explanation: '官方策划方案为“三街一径+4个社区营造+1个智慧街区体系”，未提及“滨江金融带”。'
	  }
	
  ]
}

// 朝代列表
const periodList = ref([
  { 
    id: 1,
    name: "秦汉", 
    chuImage: "http://photogzmaz.photo.store.qq.com/psc?/V53IrPMb1w7p9C0Obpgp3z60RA45sCdX/TmEUgtj9EK6.7V8ajmQrEPkiNfVefu.y4qLE9o4f2mzFwI1XBd5UwT6vclrXbM9s3Z6M*bxww8T*dkgliTdfQuXzbve6cFU2V7f2q5ylYoo!/b&bo=9AKpAfQCqQEDByI!&rf=viewer_4", 
    imgUrl: "/static/images/han.jpg", 
    desc: "秦以越秀为南海郡治，在此筑番禺港。\n路线：从越秀（番禺港）出发，经珠江口→南海→中南半岛（越南、柬埔寨）→马来半岛→巽他海峡→印度东海岸（黄支国）；\n\n文化交流：出口丝绸、漆器、铁器，进口象牙、珍珠、琉璃，促成秦汉南海航线形成，为岭南外贸奠定根基。",
    routePoints: [
      "越秀（番禺港）",
      "珠江口",
      "南海",
      "中南半岛",
      "马来半岛",
      "巽他海峡",
      "印度东海岸"
    ],
   exportGoods: [
        {
          name: "吴绫",
          category: "丝绸织物",
          imgUrl: "/static/images/sczw1.jpg",
          transfer: "中国（浙江湖州）->日本",
          period: "秦汉",
          location: "中国",
          desc: "来源浙江湖州。是唐代至宋代的名贵丝织品，以轻薄透气、纹理细密著称。常染成多彩色泽，经宁波港销往日本，日本正仓院至今保存有唐代吴绫残片。"
        },
        {
          name: "波斯-阿拉伯玻璃吹制与着色技术",
          category: "手工业技术",
          imgUrl: "/static/images/sy1.jpg",
          transfer: "波斯、阿拉伯->中国（合浦、长安、洛阳）",
          period: "秦汉",
          location: "中国",
          desc: "汉至唐代自波斯、阿拉伯传入，含吹制法、钴蓝着色等工艺。合浦汉墓出土波斯缠丝玻璃珠，法门寺有蓝色玻璃盘，推动中国玻璃业革新，制品向日用品转型。"
        },
        {
          name: "广南铁锅",
          category: "铁器农具",
          imgUrl: "/static/images/tq1.jpg",
          transfer: "中国（广东广南路）->东南亚",
          period: "秦汉",
          location: "中国",
          desc: "来源广东广南路。宋代锻造，采用高温冶炼技术，锅体厚实。防锈性强，被阿拉伯商人称为 '永不锈蚀的东方铁'，大量外销东南亚适配当地农耕与烹饪需求。"
        },
        {
          name: "大豆",
          category: "特色作物",
          imgUrl: "/static/images/ts1.png",
          transfer: "中国（东北 / 黄河流域）-> 世界（东南亚、欧洲）",
          period: "秦汉",
          location: "中国",
          desc: "原产中国东北及黄河流域，是中国古代特有作物，商周时期称 '菽'，已有 5000 年栽培史。汉代经海丝出口至东南亚，唐代成为海丝贸易的重要粮油作物，元代传至波斯，18 世纪经波斯传入欧洲，后成为全球性蛋白质作物，《齐民要术》记载其 '可作酱、豉，亦为粮'。"
        },
        {
          name: "蜀锦",
          category: "丝绸织物",
          imgUrl: "/static/images/sczw2.jpg",
          transfer: "中国（四川成都）->东南亚",
          period: "秦汉",
          location: "中国",
          desc: "来源四川成都。有两千多年织造史，以经线起花，图案繁复华丽。多用金线交织，汉代起便通过海路外销，南越王墓出土的蜀锦残片，印证其早期外销地位。"
        }
      ],
      importGoods: [
        {
          name: "璧琉璃",
          category: "珍宝类",
          imgUrl: "/static/images/zb2.jpg",
          transfer: "大秦（罗马）、波斯->中国（广州、合浦）",
          period: "秦汉",
          location: "罗马、波斯",
          desc: "来源大秦（罗马帝国）、波斯等地。属古代玻璃制品，色泽通透。汉代通过海丝引入，《汉书・地理志》记载其为海外贸易的奇石异物，南越王墓出土的琉璃器便是例证。"
        },
        {
          name: "玳瑁",
          category: "珍宝类",
          imgUrl: "/static/images/zb3.jpg",
          transfer: "东南亚海域->中国（广州）",
          period: "秦汉",
          location: "东南亚",
          desc: "来源东南亚海域。是玳瑁龟的背甲，经打磨加工成饰品或器具。纹理独特且坚硬耐磨，东晋时大量流入，广州晋代墓葬中多有玳瑁饰品出土。"
        },
        {
          name: "印度棉花",
          category: "作物类",
          imgUrl: "/static/images/zw2.jpg",
          transfer: "古印度->中国（长江流域）",
          period: "秦汉",
          location: "印度",
          desc: "来源古印度。纤维细长，适合纺织。汉代经海丝传入中国，推动长江流域棉纺织业兴起，改变了传统丝麻为主的纺织原料结构。"
        },
        {
          name: "印度棉织物",
          category: "织物类",
          imgUrl: "/static/images/zwz1.jpg",
          transfer: "古印度->中国（长江流域）",
          period: "秦汉",
          location: "印度",
          desc: "通过海丝从古印度传入。纤维细长、质地柔软，区别于中国传统丝麻织物，其织造原料与初步加工工艺随商船传入，推动长江流域棉纺织业兴起，改变了中国纺织原料结构。"
        },
        {
          name: "诃子诊疗方",
          category: "医学知识",
          imgUrl: "/static/images/yx1.png",
          transfer: "印度->中国（岭南/中原）",
          period: "秦汉",
          location: "印度",
          desc: "来源印度。诃子可治咽喉不适等症，被称为 '波斯舶上来者'。传入后收录于《传信方》，光孝寺僧人用其煎汤待客，后发展为现代 '上清饮'。"
        }
      ]
    },
  { 
    id: 2,
    name: "宋代", 
    chuImage:"http://photogzmaz.photo.store.qq.com/psc?/V53IrPMb1w7p9C0Obpgp3z60RA45sCdX/TmEUgtj9EK6.7V8ajmQrEGWc0veQ034RaP5bSwL3VysaftDOfHJlwbSWK8ESAo32Wa*GtHc8Gwaok8goWM1voSi84zCnh4hw2bUTPkfRTxc!/b&bo=9AKpAfQCqQEDByI!&rf=viewer_4",
    imgUrl: "/static/images/song.jpg", 
    desc: "宋代越秀港对外贸易规模扩大，成为海上丝绸之路的重要枢纽。\n路线：从越秀（广州港）出发，分两大主线：\n1. 南洋线：珠江口→南海→菲律宾群岛→印尼群岛（爪哇、苏门答腊）；\n2. 西洋线：珠江口→南海→马六甲海峡→印度洋→阿拉伯半岛（波斯湾）→东非沿岸（桑给巴尔）；\n\n文化交流：出口陶瓷、茶叶、丝绸，进口香料、犀角、珊瑚，贸易网络覆盖大半个印度洋。",
    routePoints: [
      "越秀（广州港）",
      "珠江口",
      "南海",
      "马六甲海峡",
      "印度洋",
      "阿拉伯半岛",
      "东非沿岸"
    ],
    exportGoods: [
          {
            name: "龙泉青瓷",
            category: "陶瓷类",
            imgUrl: "/static/images/tc1.jpg",
            transfer: "中国（浙江龙泉）->东南亚、欧洲、埃及",
            period: "宋代",
            location: "中国",
            desc: "来源浙江龙泉窑。是宋代海丝主流外销瓷，属青瓷体系。胎质坚致，釉色呈梅子青、粉青，釉面温润如玉，菲律宾、埃及遗址均有出土，是当时欧洲贵族追捧的珍品。"
          },
          {
            name: "建州龙凤团茶",
            category: "茶类",
            imgUrl: "/static/images/tea1.png",
            transfer: "中国（福建建州）->高丽、日本",
            period: "宋代",
            location: "中国",
            desc: "来源福建建州。宋代贡茶，将茶叶蒸压成龙凤纹饰的团饼状。制作工艺繁复，茶味醇厚，通过海路销往高丽、日本，常作为外交贡品，彰显茶文化高端价值。"
          },
          {
            name: "宋锦",
            category: "丝绸织物",
            imgUrl: "/static/images/sczw3.jpg",
            transfer: "中国（江苏苏州）->东南亚诸国",
            period: "宋代",
            location: "中国",
            desc: "来源江苏苏州。宋代发展成熟，采用重经重纬工艺，花纹规整。色彩典雅，耐磨易保存，《诸蕃志》记载其作为贸易品与东南亚国家交换珍宝，是高端丝绸代表。"
          },
          {
            name: "景德镇青白瓷",
            category: "陶瓷类",
            imgUrl: "/static/images/tc2.jpg",
            transfer: "中国（江西景德镇）->东南亚/海外诸国",
            period: "宋代",
            location: "中国",
            desc: "来源江西景德镇。宋代创烧，釉色介于青白间似玉般通透。多饰刻花、印花纹样，器型以碗、盘为主，'南海 Ⅰ 号' 沉船中大量出土，适配海外日常使用需求。"
          },
          {
            name: "荔枝",
            category: "特色作物",
            imgUrl: "/static/images/ts2.jpg",
            transfer: "中国（岭南）-> 东南亚、南亚",
            period: "宋代",
            location: "中国",
            desc: "原产中国岭南地区，是中国古代特有作物，汉代已为贡品，距今约 2300 年栽培史。唐代经海丝商船输出至东南亚，宋代成为岭南外销 '珍果'，泉州港常以荔枝干远销南亚，《诸蕃志》称其 '味甘美，蕃商甚爱之'，18 世纪后在东南亚广泛种植。"
          }
        ],
        importGoods: [
          {
            name: "丁香",
            category: "香料类",
            imgUrl: "/static/images/xl1.jpg",
            transfer: "东南亚（摩鹿加群岛）-> 中国（广州 / 江南）",
            period: "宋代",
            location: "东南亚",
            desc: "通过海丝从东南亚摩鹿加群岛（'香料群岛'）传入。花苞呈长钉状，气味浓郁辛香，是宋元时期的 '高价香料'，元代泉州港年进口量超万斤，既可作饮食调味（如丁香鸭），也可入药（《唐本草》记载其 '温脾胃'），江南宋代贵族墓葬中曾出土丁香香囊。"
          },
          {
            name: "胡椒",
            category: "香料类",
            imgUrl: "/static/images/xl3.jpg",
            transfer: "东南亚、印度->中国（泉州/全国）",
            period: "宋代",
            location: "东南亚、印度",
            desc: "通过海丝从东南亚（苏门答腊、爪哇）、印度传入。辛辣香料，是宋元时期海外贸易的'硬通货'，元代泉州港年进口数十万斤，经官方管控后流通全国，成为饮食、医药的重要原料。"
          },
          {
            name: "乳香",
            category: "香料类",
            imgUrl: "/static/images/xl2.jpg",
            transfer: "阿拉伯半岛、东非->中国（泉州/中原）",
            period: "宋代",
            location: "阿拉伯半岛、东非",
            desc: "通过海丝从阿拉伯半岛、东非摩加迪沙等地传入。树脂类香料，气味清新，宋代市舶司将其列为核心进口香料，经泉州港入关后，多用于医药、宗教祭祀，出土遗存印证其贸易规模。"
          },
          {
            name: "占城稻",
            category: "作物类",
            imgUrl: "/static/images/zw1.jpg",
            transfer: "越南占城->中国（江南地区）",
            period: "宋代",
            location: "越南",
            desc: "来源越南占城。是高产水稻品种，耐贫瘠、成熟快。北宋引入后在江南推广，使水稻亩产提升 20%，《宋史》记载其推动了宋代粮食产量大幅增长。"
          },
          {
            name: "犀角",
            category: "珍宝类",
            imgUrl: "/static/images/zb1.jpg",
            transfer: "南亚（印度）、非洲 -> 中国（广州、扬州）",
            period: "宋代",
            location: "印度、非洲",
            desc: "来源印度、非洲等地区。是犀牛的角，兼具药用与雕刻价值，纹理莹润、色泽沉稳。唐代通过海丝大量流入，广州蕃坊常以犀角雕杯作为贵族宴饮器具，西安唐代墓葬曾出土犀角雕件。"
          }
        ]
      },
  { 
    id: 3,
    name: "元代", 
    chuImage:"http://photogzmaz.photo.store.qq.com/psc?/V53IrPMb1w7p9C0Obpgp3z60RA45sCdX/TmEUgtj9EK6.7V8ajmQrEGWc0veQ034RaP5bSwL3Vysb*V9qg2yjMOiTzm5XBxLtTKlloapk1PgZxplVjdTfYeC402q7P8NxdKD*9kG7Zck!/b&bo=9AKpAfQCqQEDByI!&rf=viewer_4",
    imgUrl:"/static/images/songyuan.jpg", 
    desc: "元代朝廷重视越秀港的管理，设立市舶司规范贸易。\n路线：从越秀（广州港）出发，经珠江口→南海→马六甲海峡→印度洋→南亚（印度、斯里兰卡）→波斯湾（霍尔木兹）→红海→东非（索马里、肯尼亚）；\n\n文化交流：出口棉织品、瓷器、铜器，进口宝石、乳香、没药，贸易品类进一步丰富。",
    routePoints: [
      "越秀（广州港）",
      "珠江口",
      "南海",
      "马六甲海峡",
      "南亚",
      "波斯湾",
      "红海",
      "东非"
    ],
        location: "阿拉伯",
   exportGoods: [
         {
           name: "印度棉织物",
           category: "织物类",
           imgUrl: "/static/images/zwz1.jpg",
           transfer: "中国（长江流域）->东南亚",
           period: "元代",
           location: "中国",
           desc: "借鉴印度技术在中国生产的棉织物。纤维细长、质地柔软，大量外销东南亚，推动中国棉纺织业兴起。"
         },
         {
           name: "景德镇青白瓷",
           category: "陶瓷类",
           imgUrl: "/static/images/tc2.jpg",
           transfer: "中国（江西景德镇）->东南亚/海外诸国",
           period: "元代",
           location: "中国",
           desc: "宋代创烧，元代继续发展。釉色介于青白间似玉般通透，器型多样，大量出口海外，'南海 Ⅰ 号' 沉船中出土大量青白瓷。"
         },
         {
           name: "青铜礼器",
           category: "青铜器具",
           imgUrl: "/static/images/qt1.jpg",
           transfer: "中国（中原/江南）->东南亚",
           period: "元代",
           location: "中国",
           desc: "含鼎、尊等器型，纹饰多为饕餮、云雷纹。通过合浦、徐闻港外销东南亚，当地遗址出土的青铜鼎，形制与中原器物高度相似。"
         },
         {
           name: "径山茶",
           category: "茶类",
           imgUrl: "/static/images/tea3.png",
           transfer: "中国（浙江径山）->日本",
           period: "元代",
           location: "中国",
           desc: "来源浙江径山。为绿茶类，条索紧细、香气清高。元代继续外销日本，推动日本茶道发展。"
         },
         {
           name: "泉州窑 '珠光青瓷' 烧制技艺",
           category: "陶瓷烧制技艺",
           imgUrl: "/static/images/tsjs3.jpg",
           transfer: "中国（福建泉州窑）->菲律宾、越南",
           period: "元代",
           location: "中国",
           desc: "来源福建泉州窑，采用青釉施釉较薄、釉色偏黄的工艺，器身刻划简单的卷草、篦纹。大量出口东南亚，适配海外日常饮食需求。"
         }
       ],
       importGoods: [
         {
           name: "犀角",
           category: "珍宝类",
           imgUrl: "/static/images/zb1.jpg",
           transfer: "南亚（印度）、非洲 -> 中国（广州、扬州）",
           period: "元代",
           location: "印度、非洲",
           desc: "来源印度、非洲等地区。是犀牛的角，兼具药用与雕刻价值，纹理莹润、色泽沉稳。元代继续通过海丝大量进口。"
         },
         {
           name: "乳香",
           category: "香料类",
           imgUrl: "/static/images/xl2.jpg",
           transfer: "阿拉伯半岛、东非->中国（泉州/中原）",
           period: "元代",
           location: "阿拉伯半岛、东非",
           desc: "通过海丝从阿拉伯半岛、东非传入。树脂类香料，元代继续大量进口，用于医药、宗教祭祀。"
         },
         {
           name: "胡椒",
           category: "香料类",
           imgUrl: "/static/images/xl3.jpg",
           transfer: "东南亚、印度->中国（泉州/全国）",
           period: "元代",
           location: "东南亚、印度",
           desc: "元代泉州港年进口数十万斤，成为重要的贸易商品和税收来源。"
         },
         {
           name: "阿拉伯天文观测仪器制造技术",
           category: "天文与历法技术",
           imgUrl: "/static/images/tw1.jpg",
           transfer: "阿拉伯->中国（元大都、泉州）",
           period: "元代",
           location: "阿拉伯",
           desc: "宋元时期自阿拉伯传入，含象限仪、星盘等铸造校准技术。元代郭守敬编《授时历》借鉴其设计，提升中国天文观测精度。"
         },
         {
           name: "波斯织锦",
           category: "织物类",
           imgUrl: "/static/images/zwz2.jpg",
           transfer: "波斯（伊朗）->中国（唐代中原/岭南）",
           period: "元代",
           location: "波斯",
           desc: "通过海丝从波斯传入。以金线交织、几何纹样为特色，元代继续传入，丰富了中国织锦工艺体系。"
         }
       ]
     },
  { 
    id: 4,
    name: "明代",
    chuImage:"http://photogzmaz.photo.store.qq.com/psc?/V53IrPMb1w7p9C0Obpgp3z60RA45sCdX/TmEUgtj9EK6.7V8ajmQrEPkiNfVefu.y4qLE9o4f2mw*ulz8Bqy9PtUZGwGCbdYXRoTumlObGuP5Nd9stfdo0.eiwd9jud0S7MC4jfmHO3g!/b&bo=9AKpAfQCpQEDByI!&rf=viewer_4", 
    imgUrl: "/static/images/ming.jpg", 
    desc: "一口通商政策下，越秀成为全国唯一的外贸核心区域。\n路线：核心为三角航线，分三段：\n1. 中国段：越秀（广州港）→珠江口→南海→东南亚（马六甲、巴达维亚）；\n2. 中转段：东南亚→印度洋→非洲好望角→欧洲（葡萄牙、西班牙、荷兰）；\n3. 跨洋段：东南亚→太平洋→美洲（墨西哥、秘鲁）→欧洲；\n\n文化交流：出口茶叶、丝绸、瓷器，进口白银、棉花、西洋参，三角贸易带来大量白银流入，催生了中国第一条银行街。",
    routePoints: [
      "越秀（广州港）",
      "珠江口",
      "东南亚",
      "印度洋",
      "非洲好望角",
      "欧洲",
      "美洲"
    ],
    exportGoods: [
          {
            name: "武夷岩茶",
            category: "茶类",
            imgUrl: "/static/images/tea2.png",
            transfer: "中国（福建武夷山）->欧美",
            period: "明代",
            location: "中国",
            desc: "来源福建武夷山。属半发酵乌龙茶，茶树生长于岩缝间。兼具绿茶清香与红茶醇厚，明清时经泉州港外销欧美，独特的岩韵风味成为海外茶商的热门采购品。"
          },
          {
            name: "蜀锦",
            category: "丝绸织物",
            imgUrl: "/static/images/sczw2.jpg",
            transfer: "中国（四川成都）->东南亚",
            period: "明代",
            location: "中国",
            desc: "有两千多年织造史，明代继续大量出口东南亚，图案繁复华丽，多用金线交织。"
          },
          {
            name: "建窑黑釉盏",
            category: "陶瓷类",
            imgUrl: "/static/images/tc3.jpg",
            transfer: "中国（福建建窑）->日本、朝鲜",
            period: "明代",
            location: "中国",
            desc: "主打黑釉茶盏，釉面常现兔毫、油滴等窑变斑纹。明代继续出口日本、朝鲜等地，成为中外茶文化交流的重要物证。"
          },
          {
            name: "广绣制品",
            category: "广绣制品",
            imgUrl: "/static/images/gx1.jpg",
            transfer: "中国（广东广州）->欧洲",
            period: "明代",
            location: "中国",
            desc: "以百鸟为核心纹样，用孔雀毛、金线作绣线。色彩艳丽，针法细腻，曾外销欧洲获贵族喜爱。"
          },
          {
            name: "金银线绣片",
            category: "广绣制品",
            imgUrl: "/static/images/gx3.jpg",
            transfer: "中国（广东番禺）->欧洲（英国）",
            period: "明代",
            location: "中国",
            desc: "以金银线在绸缎上绣制纹样，光泽夺目。明代经葡萄牙商人带往欧洲，受英国女王青睐。"
          }
        ],
        importGoods: [
          {
            name: "犀角",
            category: "珍宝类",
            imgUrl: "/static/images/zb1.jpg",
            transfer: "南亚（印度）、非洲 -> 中国（广州、扬州）",
            period: "明代",
            location: "印度、非洲",
            desc: "明代继续通过海丝大量流入，用于雕刻艺术品和药用。"
          },
          {
            name: "占城稻",
            category: "作物类",
            imgUrl: "/static/images/zw1.jpg",
            transfer: "越南占城->中国（江南地区）",
            period: "明代",
            location: "越南",
            desc: "明代继续在江南地区推广种植，保持高产特性。"
          },
          {
            name: "印度棉花",
            category: "作物类",
            imgUrl: "/static/images/zw2.jpg",
            transfer: "古印度->中国（长江流域）",
            period: "明代",
            location: "印度",
            desc: "明代继续从印度进口棉花原料，满足棉纺织业需求。"
          },
          {
            name: "鸵鸟",
            category: "动物类",
            imgUrl: "/static/images/dw1.jpg",
            transfer: "东非（麻林国）-> 中国（明朝宫廷）",
            period: "明代",
            location: "东非",
            desc: "来源东非麻林国（今肯尼亚一带）。体型高大、双翼退化，郑和下西洋后期，麻林国通过海路向明廷进贡鸵鸟。"
          },
          {
            name: "长颈鹿",
            category: "动物类",
            imgUrl: "/static/images/dw2.jpg",
            transfer: "东非/榜葛剌->中国（明朝宫廷）",
            period: "明代",
            location: "东非",
            desc: "郑和下西洋期间，船队抵达东非地区，当时的榜葛剌国等曾通过海路向明廷进贡长颈鹿。由于外形与 '麒麟' 相似，被时人视作瑞兽。"
          }
        ]
      },
  { 
    id: 5,
    name: "现代", 
    chuImage:"http://photogzmaz.photo.store.qq.com/psc?/V53IrPMb1w7p9C0Obpgp3z60RA45sCdX/TmEUgtj9EK6.7V8ajmQrEGWc0veQ034RaP5bSwL3Vyug.HGADa8ITSav7xcFqlq4AaUmUDTHtPCZPgIvww*hg8j9I8uB.HJn8EtVzRkt4Ac!/b&bo=9AKpAfQCqQEDByI!&rf=viewer_4", 
    imgUrl: "/static/images/xiandai.jpg", 
    desc: "现代越秀依托千年海丝底蕴，举办海丝文旅周等活动。\n路线：以越秀为枢纽，构建全球化联动网络：\n1. 核心联动：越秀→中国沿海港口（泉州、宁波）→东南亚（新加坡、吉隆坡）→南亚（加尔各答、科伦坡）；\n2. 辐射延伸：中东（迪拜、德黑兰）→欧洲（威尼斯、鹿特丹）→非洲（内罗毕、开普敦）→美洲（巴拿马、纽约）；\n\n文化交流：传播文化IP，出口特色商品（广绣、粤茶），传入多元文旅资源，融合文化与贸易，为海上丝绸之路文化传承注入新活力。",
    routePoints: [
      "越秀",
      "中国沿海港口",
      "东南亚",
      "南亚",
      "中东",
      "欧洲",
      "非洲",
      "美洲"
    ],
exportGoods: [
      {
        name: "百鸟纹绣品",
        category: "广绣制品",
        imgUrl: "/static/images/gx1.jpg",
        transfer: "中国（广东广州）->欧洲",
        period: "现代",
        location: "中国",
        desc: "现代广绣精品，传承传统技艺的同时融入现代设计元素，继续出口欧洲，展示中国非遗文化魅力。"
      },
      {
        name: "福州脱胎漆器技艺",
        category: "非遗手工技艺",
        imgUrl: "/static/images/fy1.jpg",
        transfer: "中国（福建福州）->欧洲（法国）",
        period: "现代",
        location: "中国",
        desc: "现代福州脱胎漆器在传承基础上创新，质地轻巧、色泽光亮，继续外销欧洲，成为高端工艺品。"
      },
      {
        name: "径山茶",
        category: "茶类",
        imgUrl: "/static/images/tea3.png",
        transfer: "中国（浙江径山）->日本",
        period: "现代",
        location: "中国",
        desc: "现代径山茶在传统工艺基础上提升品质，继续出口日本，促进中日茶文化交流。"
      },
      {
        name: "广东榄雕技艺",
        category: "非遗手工技艺",
        imgUrl: "/static/images/fy3.jpg",
        transfer: "中国（广东增城/番禺）->东南亚、欧洲",
        period: "现代",
        location: "中国",
        desc: "现代榄雕技艺在传统基础上创新，工艺精巧、便携收藏，继续出口东南亚及欧洲，成为岭南特色微型手工艺品。"
      },
      {
        name: "磁州窑 '白地黑花' 装饰技艺",
        category: "陶瓷烧制技艺",
        imgUrl: "/static/images/tsjs2.jpg",
        transfer: "中国（河北磁州窑）->东南亚、中东",
        period: "现代",
        location: "中国",
        desc: "现代磁州窑传承 '白地黑花' 技艺，画风洒脱奔放、贴近生活，继续出口东南亚、中东地区。"
      }
    ],
    importGoods: [
      {
        name: "佛教经卷",
        category: "宗教与文化",
        imgUrl: "/static/images/zj1.jpg",
        transfer: "古印度、斯里兰卡->中国（泉州/中原）",
        period: "现代",
        location: "世界各地",
        desc: "现代通过文化交流项目引入世界各地宗教文化典籍，促进文明互鉴。"
      },
      {
        name: "阿拉伯纹饰图样",
        category: "宗教与文化",
        imgUrl: "/static/images/zj2.jpg",
        transfer: "阿拉伯帝国->中国（广州/泉州）",
        period: "现代",
        location: "阿拉伯地区",
        desc: "现代引入阿拉伯传统纹样，融入中国设计，促进文化交流。"
      },
      {
        name: "波斯-阿拉伯玻璃吹制与着色技术",
        category: "手工业技术",
        imgUrl: "/static/images/sy1.jpg",
        transfer: "波斯、阿拉伯->中国（合浦、长安、洛阳）",
        period: "现代",
        location: "世界各地",
        desc: "现代通过国际技术交流引入世界各地玻璃工艺技术，推动中国玻璃艺术创新。"
      },
      {
        name: "阿拉伯宝石多面切割技术",
        category: "手工业技术",
        imgUrl: "/static/images/sy3.png",
        transfer: "阿拉伯半岛 -> 中国（长安、苏州）",
        period: "现代",
        location: "世界各地",
        desc: "现代引入国际先进宝石切割技术，提升中国珠宝加工水平。"
      },
      {
        name: "芦荟药用方",
        category: "医学知识",
        imgUrl: "/static/images/yx3.jpg",
        transfer: "非洲、东南亚->中国（广州/岭南）",
        period: "现代",
        location: "世界各地",
        desc: "现代引入世界各地传统医药知识，促进中医药创新发展。"
      }
    ]
  }
])

// 计算路线长度
const getRouteLength = () => {
  if (!selectedPeriod.value) return 7
  
  const routeLengths = {
    1: 7, // 秦汉
    2: 7, // 宋代
    3: 8, // 元代
    4: 7, // 明代
    5: 8  // 现代
  }
  
  return routeLengths[selectedPeriod.value.id] || 7
}

// 获取随机问题
const getRandomQuestion = () => {
  if (!selectedPeriod.value) {
    console.log('没有选择朝代')
    return null
  }
  
  const periodId = selectedPeriod.value.id
  const questions = questionBanks[periodId]
  
  if (!questions || questions.length === 0) {
    console.log('该朝代没有问题库')
    return null
  }
  
  console.log('可用问题数量:', questions.length)
  
  // 找出未使用的问题
  const availableQuestions = questions.filter((q, index) => {
    const questionKey = `${periodId}-${index}`
    return !usedQuestions.value.has(questionKey)
  })
  
  console.log('未使用问题数量:', availableQuestions.length)
  
  if (availableQuestions.length === 0) {
    // 如果所有问题都用过了，重置使用记录
    usedQuestions.value.clear()
    const randomIndex = Math.floor(Math.random() * questions.length)
    const question = questions[randomIndex]
    usedQuestions.value.add(`${periodId}-${randomIndex}`)
    return question
  } else {
    const randomIndex = Math.floor(Math.random() * availableQuestions.length)
    const selectedQuestion = availableQuestions[randomIndex]
    
    // 找到原始索引并标记
    const originalIndex = questions.findIndex(q => q === selectedQuestion)
    if (originalIndex !== -1) {
      usedQuestions.value.add(`${periodId}-${originalIndex}`)
    }
    
    return selectedQuestion
  }
}

// 初始化问题库
const initQuestions = () => {
  console.log('初始化问题库')
}

// 显示随机问题
const showRandomQuestion = () => {
  console.log('显示随机问题，当前朝代:', selectedPeriod.value?.id)
  
  if (!selectedPeriod.value) {
    canSail.value = true
    return
  }
  
  const question = getRandomQuestion()
  
  if (question) {
    currentQuestion.value = question
    showQuestionModal.value = true
    console.log('显示问题:', question.question)
  } else {
    console.log('无法获取问题')
    canSail.value = true
  }
}

// 开始航行
const startJourney = (period) => {
  console.log('选择的朝代:', period)
  
  selectedPeriod.value = period
  gameState.value = 'journey'
  currentStep.value = 0
  isReturnJourney.value = false
  canSail.value = true
  
  // 重置已使用的问题
  usedQuestions.value.clear()
  
  uni.showToast({
    title: `开始${period.name}时期的海上丝绸之路之旅！`,
    icon: 'success'
  })
}

// 航行前进
const handleSailForward = () => {
  console.log('航行前进被触发', {
    currentStep: currentStep.value,
    routeLength: getRouteLength(),
    canSail: canSail.value
  })
  
  // 如果已经到达终点，不再前进
  if (currentStep.value >= getRouteLength() - 1) {
    console.log('已经到达终点')
    giveDestinationRewards()
    return
  }
  
  // 如果可以航行，显示答题弹窗
  if (canSail.value) {
    console.log('显示答题弹窗')
    canSail.value = false // 防止重复点击
    showRandomQuestion()
  } else {
    console.log('不能航行，状态:', canSail.value)
  }
}

// 处理答题结果

const showErrorModal = ref(false)
const errorData = ref({
  userAnswer: '',
  correctAnswer: '',
  explanation: ''
})

const handleAnswer = (selectedAnswer) => {
  console.log('答题结果:', {
    selectedAnswer,
    question: currentQuestion.value
  })
  
  const question = currentQuestion.value
  const isCorrect = selectedAnswer === question.answer
  
  showQuestionModal.value = false
  
  if (isCorrect) {
    console.log('回答正确')
    
    // 答对，前进到下一站
    currentStep.value++
    canSail.value = true
    
    uni.showToast({
      title: `回答正确！`,
      icon: 'success',
      duration: 1500
    })
    
    console.log('前进到第', currentStep.value, '站')
    
    // 如果到达目的地，给予奖励
    if (currentStep.value >= getRouteLength() - 1) {
      console.log('到达终点，给予奖励')
      setTimeout(() => {
        giveDestinationRewards()
      }, 1000)
    }
  } else {
    console.log('回答错误')
    
    // 显示错误解析弹窗
    showErrorExplanation(question, selectedAnswer)
  }
}

// 显示错误解析弹窗
const showErrorExplanation = (question, selectedAnswer) => {
  errorData.value = {
    userAnswer: question.options[selectedAnswer],
    correctAnswer: question.options[question.answer],
    explanation: question.explanation || '很遗憾，这次回答不正确。'
  }
  
  showErrorModal.value = true
}

// 关闭错误弹窗
const closeErrorModal = () => {
  showErrorModal.value = false
  canSail.value = true
  
  // 如果到达目的地，给予奖励
  if (currentStep.value >= getRouteLength() - 1) {
    setTimeout(() => {
      giveDestinationRewards()
    }, 500)
  }
}


// 到达目的地给予奖励
const giveDestinationRewards = () => {
  if (!selectedPeriod.value) return
  
  console.log('给予目的地奖励')
  
  // 检查船舱是否已满
  if (cabinGoods.value.length >= maxCabinCapacity) {
    uni.showToast({
      title: '船舱已满，无法获得更多商品',
      icon: 'none'
    })
    return
  }
  
  const period = selectedPeriod.value
  
  // 随机选择2-3个商品作为奖励
  const rewardCount = Math.floor(Math.random() * 2) + 2
  const allGoods = [...period.exportGoods, ...period.importGoods]
  const selectedRewards = []
  
  for (let i = 0; i < rewardCount && i < allGoods.length; i++) {
    const randomIndex = Math.floor(Math.random() * allGoods.length)
    const good = allGoods[randomIndex]
    
    if (!selectedRewards.some(r => r.name === good.name)) {
      selectedRewards.push({
        ...good,
        purchaseLocation: '完成航线奖励',
        purchaseTime: new Date().toLocaleString(),
        voyageType: '完成航线'
      })
    }
  }
  
  // 添加到船舱
  cabinGoods.value.push(...selectedRewards)
  rewardGoods.value = selectedRewards
  
  // 显示奖励弹窗
  showRewardModal.value = true
  
  // 重置航行状态
  canSail.value = false
  
  console.log('奖励物品:', selectedRewards)
}


// 关闭奖励弹窗
const closeRewardModal = () => {
  showRewardModal.value = false
  rewardGoods.value = []
}

// 关闭答题弹窗
const closeQuestionModal = () => {
  showQuestionModal.value = false
  canSail.value = true
}

// 开始返航
const startReturnJourney = () => {
  if (!isReturnJourney.value && currentStep.value >= getRouteLength() - 1) {
    isReturnJourney.value = true
    currentStep.value = 0
    usedQuestions.value.clear()
    
    uni.showToast({
      title: '开始返航！',
      icon: 'success'
    })
  }
}

// 开始新航行
const startNewJourney = () => {
  gameState.value = 'period-selection'
  selectedPeriod.value = null
  currentStep.value = 0
  isReturnJourney.value = false
  canSail.value = true
  usedQuestions.value.clear()
}

// 显示船舱
const showCabin = () => {
  showCabinModal.value = true
}

// 关闭船舱
const closeCabin = () => {
  showCabinModal.value = false
}

// 返回
const goBack = () => {
  if (gameState.value === 'journey') {
    uni.showModal({
      title: '返回确认',
      content: '确定要返回朝代选择页面吗？当前航行进度将保存。',
      success: (res) => {
        if (res.confirm) {
          gameState.value = 'period-selection'
        }
      }
    })
  } else {
    uni.navigateBack()
  }
}

// 获取商品表情
const getGoodEmoji = (category) => {
  const emojiMap = {
    '动物类': '🐂',
    '丝绸织物': '👘',
    '特色作物': '🍍',
    '手工业技术': '⚒️',
    '天文与历法技术': '🔭',
    '珍宝类': '💎',
    '广绣制品': '🖼️',
    '陶瓷类': '🏺',
    '非遗手工技术': '🎨',
    '作物类': '🌾️',
    '茶类': '🌿',
    '香料类': '🫚',
    '医学知识': '💊',
    '陶瓷烧制技术': '🔥',
    '青铜器具': '🏺',
    '宗教与文化': '📚',
    '织物类': '🧵',
    '铁器农具': '🔨️',
  }
  
  return emojiMap[category] || '📦'
}
onLoad(() => {
  console.log('航海贸易航海体验加载')
  initQuestions()
})
</script>

