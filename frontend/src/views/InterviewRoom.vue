<template>
  <div class="page-container">
    <div v-if="loading" class="loading-state">
      <div class="loader"></div>
      <p class="neon-text loading-text">正在加载面试数据...</p>
    </div>

    <div v-else class="tech-panel interview-card">
      <div class="card-header">
        <div class="header-info">
          <div class="status-indicator">
            <span class="status-dot"></span>
            <span class="status-ripple"></span>
          </div>
          <div class="title-wrapper">
            <h2 class="candidate-name">{{ candidateName }}</h2>
            <span class="subtitle">面试进行中</span>
            <span v-if="currentQuestion" class="question-type-badge">{{ getQuestionTypeLabel(currentQuestion.questionType) }}</span>
          </div>
        </div>
        <div class="progress-wrapper">
          <div class="progress-label">进度</div>
          <el-progress 
            :percentage="progressPercentage" 
            :format="progressFormat" 
            :stroke-width="12"
            color="#CCD5AE"
            class="neon-progress"
          />
        </div>
      </div>
      
      <transition name="slide-fade" mode="out-in">
        <div v-if="!isFinished && currentQuestion" :key="currentQuestion ? currentQuestion.id : 'loading'" class="question-container">
          
          <div class="controls-header">
            <div class="scoring-wrapper">
              <span class="scoring-label">评分</span>
              <el-slider 
                v-model="currentScore" 
                :min="0" 
                :max="10" 
                show-input 
                :marks="{0:'0', 5:'5', 10:'10'}"
                class="compact-slider"
              />
            </div>
            <div class="button-group">
              <el-button 
                class="neon-button" 
                @click="handlePrevious" 
                :disabled="currentIndex === 0 || submitting"
              >
                上一题
              </el-button>
              <el-button 
                type="warning" 
                class="neon-button" 
                @click="handleReplace" 
                :loading="replacing"
                :disabled="submitting"
              >
                换一题
              </el-button>
              <el-button 
                type="primary" 
                class="next-btn neon-button" 
                @click="handleNext" 
                :loading="submitting"
              >
                {{ isLastQuestion ? '完成面试' : '下一题' }}
              </el-button>
            </div>
          </div>

          <div class="content-wrapper">
            <div class="content-box question-box">
              <h4 class="box-title">题目内容</h4>
              <p class="box-text">{{ currentQuestion ? currentQuestion.questionContent : '' }}</p>
            </div>

            <div class="content-box answer-box">
              <h4 class="box-title">参考答案</h4>
              <div class="answer-content">
                <p class="box-text">{{ (currentQuestion && currentQuestion.referenceAnswer) ? currentQuestion.referenceAnswer : '暂无参考答案' }}</p>
              </div>
            </div>
          </div>
        </div>
      
        <div v-else-if="isFinished" class="result-area">
          <div class="completion-card">
            <div class="success-icon-wrapper">
              <div class="success-icon">✓</div>
              <div class="success-ring"></div>
            </div>
            <h2 class="success-title">面试结束</h2>
            <div class="score-display">
              <span class="score-label">总得分</span>
              <span class="score-value neon-text">{{ totalScore }}</span>
            </div>
            <el-button type="primary" class="neon-button" @click="goToResults">
              查看结果列表
            </el-button>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

// Ensure we get the ID correctly, handling potential reactivity or type issues
const interviewId = route.params.id ? String(route.params.id) : (route.query.id ? String(route.query.id) : null)

const loading = ref(true)
const submitting = ref(false)
const replacing = ref(false)
const questions = ref([])
const currentIndex = ref(0)
const currentScore = ref(5) 
const candidateName = ref('')
const totalScore = ref(0)
const isFinished = ref(false)
const interviewLevel = ref('')
const interviewPosition = ref('')

const currentQuestion = computed(() => questions.value[currentIndex.value])
const isLastQuestion = computed(() => questions.value && currentIndex.value === questions.value.length - 1)
const progressPercentage = computed(() => {
  if (!questions.value || questions.value.length === 0) return 0
  return Math.round(((currentIndex.value) / questions.value.length) * 100)
})

const progressFormat = () => {
  if (!questions.value) return ''
  return `${currentIndex.value + 1} / ${questions.value.length}`
}

const getQuestionTypeLabel = (type) => {
  const map = {
    'TECHNICAL': '技术',
    'BUSINESS': '业务'
  }
  return map[type] || type
}

const fetchData = async () => {
  try {
    console.log('Fetching interview data for ID:', interviewId)
    const res = await api.get(`/interview/${interviewId}`)
    console.log('API Response:', res.data)
    
    // Backend returns Map<String, Object>: { candidateName: "...", questions: [...] }
    const data = res.data
    candidateName.value = data.candidateName
    interviewLevel.value = data.interviewLevel || ''
    interviewPosition.value = data.interviewPosition || ''
    console.log('Candidate Name:', candidateName.value)
    
    questions.value = data.questions || []
    console.log('Questions Array:', questions.value)
    console.log('Current Index:', currentIndex.value)
    
    // Check if finished? Currently assuming fresh start or stateless for simplicity unless API supports resume
  } catch (error) {
    console.error('Fetch Error:', error)
    ElMessage.error('加载面试数据失败: ' + (error.message || 'Unknown error'))
  } finally {
    loading.value = false
  }
}

const handleNext = async () => {
  if (submitting.value) return
  submitting.value = true
  
  try {
    // 先保存当前题目的分数到本地数组和后端
    questions.value[currentIndex.value].score = currentScore.value
    
    await api.post('/interview/submit-score', {
      detailId: currentQuestion.value.id,
      score: currentScore.value
    })
    
    if (isLastQuestion.value) {
      // Finish interview
      const res = await api.post(`/interview/finish/${interviewId}`)
      totalScore.value = res.data.totalScore
      isFinished.value = true
    } else {
      currentIndex.value++
      // 恢复下一题的分数（如果已评过分）
      const nextQuestion = questions.value[currentIndex.value]
      if (nextQuestion && nextQuestion.score !== undefined && nextQuestion.score !== null && nextQuestion.score > 0) {
        currentScore.value = nextQuestion.score
      } else {
        currentScore.value = 5
      }
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('提交失败，请重试')
  } finally {
    submitting.value = false
  }
}

const handlePrevious = () => {
  if (currentIndex.value > 0) {
    // 先保存当前题目的分数到本地数组
    questions.value[currentIndex.value].score = currentScore.value
    
    currentIndex.value--
    // 恢复上一题的分数（如果已评过分）
    setTimeout(() => {
      const prevQuestion = questions.value[currentIndex.value]
      if (prevQuestion && prevQuestion.score !== undefined && prevQuestion.score !== null && prevQuestion.score > 0) {
        currentScore.value = prevQuestion.score
      } else {
        currentScore.value = 5
      }
    }, 0)
  }
}

const handleReplace = async () => {
  if (replacing.value || submitting.value) return
  
  replacing.value = true
  
  try {
    const res = await api.post('/interview/replace-question', {
      detailId: currentQuestion.value.id,
      interviewLevel: interviewLevel.value,
      interviewPosition: interviewPosition.value
    })
    
    if (res.data.success) {
      // Update the current question in the questions array
      const updatedDetail = res.data.updatedDetail
      // 换题后重置分数为 5 分
      updatedDetail.score = 0 // 后端返回的可能是旧分数，先设为 0
      questions.value[currentIndex.value] = updatedDetail
      
      // 重置当前评分为 5 分
      currentScore.value = 5
      
      ElMessage.success('题目已更换，评分已重置')
    } else {
      ElMessage.warning('没有可替换的题目了')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('换题失败：' + (error.response?.data?.message || error.message || '请重试'))
  } finally {
    replacing.value = false
  }
}

const goToResults = () => {
  router.push('/results')
}

onMounted(() => {
  if (!interviewId) {
    ElMessage.error('无效的面试ID')
    router.push('/')
    return
  }
  fetchData()
})
</script>

<style scoped>
.page-container {
  width: 100%;
  max-width: 1000px;
  margin: 0 auto;
}

.loading-state {
  text-align: center;
  padding: 100px 0;
}

.loader {
  width: 50px;
  height: 50px;
  border: 3px solid var(--bg-elevated);
  border-top-color: var(--morandi-pink);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  letter-spacing: 2px;
  animation: pulse 2s infinite;
  background: none;
  color: var(--text-secondary);
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.interview-card {
  min-height: 500px;
  display: flex;
  flex-direction: column;
  border: 1px solid var(--border-soft);
  background: var(--bg-surface);
  box-shadow: var(--shadow-soft);
  border-radius: 20px;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-soft);
}

.header-info {
  display: flex;
  align-items: center;
  gap: 15px;
  flex: 1; /* Allow header info to take available space */
}

.title-wrapper {
  display: flex;
  align-items: baseline;
  gap: 10px;
  flex-wrap: wrap;
}

.subtitle {
  font-size: 0.9rem;
  color: var(--text-secondary);
  font-weight: normal;
}

.question-type-badge {
  font-size: 0.8rem;
  padding: 2px 8px;
  border-radius: 4px;
  background-color: var(--bg-elevated);
  color: var(--morandi-blue);
  font-weight: 600;
  border: 1px solid var(--border-soft);
}

.status-indicator {
  position: relative;
  width: 12px;
  height: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-dot {
  width: 8px;
  height: 8px;
  background-color: var(--morandi-green);
  border-radius: 50%;
  z-index: 2;
}

.status-ripple {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background-color: var(--morandi-green);
  opacity: 0.6;
  animation: ripple 1.5s infinite ease-in-out;
}

@keyframes ripple {
  0% { transform: scale(0.8); opacity: 0.8; }
  100% { transform: scale(2.5); opacity: 0; }
}

.candidate-name {
  margin: 0;
  font-size: 1.5rem;
  color: var(--text-primary);
  font-weight: 600;
}

.progress-wrapper {
  width: auto; /* Allow flexible width */
  min-width: 250px; /* Minimum width to prevent wrapping */
  display: flex;
  align-items: center;
  gap: 15px;
}

.progress-label {
  color: var(--text-secondary);
  font-size: 0.9rem;
  font-weight: bold;
  white-space: nowrap; /* Prevent label wrapping */
}

.neon-progress {
  width: 150px; /* Fixed width for the bar itself */
}

.neon-progress :deep(.el-progress-bar__inner) {
  background: linear-gradient(90deg, var(--morandi-green), var(--morandi-blue));
  box-shadow: 0 0 10px rgba(168, 216, 234, 0.6);
}

.controls-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  background: #FFF;
  padding: 10px 20px;
  border-radius: 12px;
  border: 1px solid var(--border-soft);
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}

.scoring-wrapper {
  display: flex;
  align-items: center;
  gap: 15px;
  flex: 1;
}

.scoring-label {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 0.9rem;
}

.compact-slider {
  width: 350px;
}

.button-group {
  display: flex;
  gap: 10px;
  align-items: center;
}

.next-btn {
  height: 36px;
  font-size: 0.9rem;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  border-bottom: 1px dashed var(--border-soft);
  padding-bottom: 10px;
}

.content-wrapper {
  display: block; /* Changed from flex back to block */
  margin-bottom: 20px;
}

.content-box {
  /* flex: 1; removed flex */
  background: #FDFBF7;
  padding: 15px;
  margin-bottom: 15px; /* Added margin bottom for spacing between boxes */
  border-radius: 12px;
  border-left: 4px solid var(--morandi-blue);
  box-shadow: 0 2px 10px rgba(0,0,0,0.02);
}

.content-box:last-child {
  margin-bottom: 0;
}

.box-title {
  color: var(--text-secondary);
  font-size: 0.8rem;
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 1px;
  display: flex;
  align-items: center;
}

.box-text {
  font-size: 1rem;
  line-height: 1.5;
  white-space: pre-wrap;
  color: var(--text-primary);
  margin: 0;
}

/* Removed scoring-area styles as they are moved to top */

.neon-button {
  height: 40px;
  padding: 0 30px;
  font-size: 1rem;
  letter-spacing: 1px;
  text-transform: uppercase;
  background: linear-gradient(135deg, var(--morandi-green), var(--morandi-blue));
  border: none;
  color: #fff;
  font-weight: 600;
  transition: all 0.3s ease;
  border-radius: 25px;
}

.neon-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(168, 216, 234, 0.5);
}

.result-area {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 50px 0;
}

.completion-card {
  text-align: center;
  padding: 60px;
  background: var(--bg-surface);
  border: 1px solid var(--border-soft);
  border-radius: 20px;
  box-shadow: var(--shadow-hover);
  max-width: 500px;
  width: 100%;
}

.success-icon-wrapper {
  position: relative;
  width: 100px;
  height: 100px;
  margin: 0 auto 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.success-icon {
  font-size: 4rem;
  color: var(--morandi-green);
  z-index: 2;
}

.success-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border: 2px solid var(--morandi-green);
  border-radius: 50%;
  opacity: 0.3;
}

.success-title {
  font-size: 2.2rem;
  margin-bottom: 40px;
  letter-spacing: 2px;
  color: var(--text-primary);
}

.score-display {
  margin-bottom: 50px;
  background: #FDFBF7;
  padding: 20px;
  border-radius: 12px;
  border: 1px solid var(--border-soft);
}

.score-label {
  color: var(--text-secondary);
  font-size: 1rem;
  text-transform: uppercase;
  letter-spacing: 2px;
  display: block;
  margin-bottom: 10px;
}

.score-value {
  font-size: 4rem;
  display: block;
  line-height: 1;
  color: var(--morandi-pink);
  background: none;
  font-weight: 700;
}

/* Slide Fade Transition */
.slide-fade-enter-active {
  transition: all 0.4s cubic-bezier(0.2, 0.8, 0.2, 1);
}

.slide-fade-leave-active {
  transition: all 0.3s cubic-bezier(0.5, 0, 0.8, 0.5);
}

.slide-fade-enter-from {
  transform: translateX(30px);
  opacity: 0;
}

.slide-fade-leave-to {
  transform: translateX(-30px);
  opacity: 0;
}
</style>
