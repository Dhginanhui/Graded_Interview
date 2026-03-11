<template>
  <div class="page-container">
    <div class="tech-panel detail-card">
      <div class="card-header">
        <h2 class="section-title">
          <span class="neon-text">面试详情档案</span>
          <span class="subtitle">面试报告 // {{ result.id || '暂无' }}</span>
        </h2>
        <el-button @click="$router.back()">
          返回列表
        </el-button>
      </div>

      <div class="info-grid">
        <div class="info-item">
          <span class="label">姓名</span>
          <span class="value">{{ result.candidateName || '-' }}</span>
        </div>
        <div class="info-item">
          <span class="label">面试时间</span>
          <span class="value">{{ formatDate(result.interviewTime) }}</span>
        </div>
        <div class="info-item">
          <span class="label">级别</span>
          <span class="value" :class="getLevelClass(result.interviewLevel)">{{ result.interviewLevel || '-' }}</span>
        </div>
        <div class="info-item">
          <span class="label">岗位</span>
          <span class="value">{{ result.interviewPosition || '-' }}</span>
        </div>
        <div class="info-item">
          <span class="label">总分</span>
          <span class="value score">{{ result.totalScore || 0 }}</span>
        </div>
        <div class="info-item">
          <span class="label">定级</span>
          <span class="value grade">{{ result.gradingResult || '待定' }}</span>
        </div>
      </div>

      <div class="divider">
        <span class="divider-text">详细信息</span>
        <div class="divider-line"></div>
      </div>

      <el-table :data="details" style="width: 100%">
        <el-table-column type="index" label="序号" width="80" align="center" />
        <el-table-column prop="questionType" label="类型" width="120">
          <template #default="scope">
            <span class="type-tag">{{ scope.row.questionType }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="questionContent" label="题目内容" min-width="300">
           <template #default="scope">
             <div class="content-cell">{{ scope.row.questionContent }}</div>
           </template>
        </el-table-column>
        <el-table-column prop="referenceAnswer" label="参考答案" min-width="300">
           <template #default="scope">
             <div class="answer-cell">{{ scope.row.referenceAnswer || '暂无' }}</div>
           </template>
        </el-table-column>
        <el-table-column prop="score" label="得分" width="100" align="center">
          <template #default="scope">
            <span class="score-cell">{{ scope.row.score }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const result = ref({})
const details = ref([])

const fetchData = async () => {
  try {
    const resResult = await api.get(`/interview/result/${route.params.id}`)
    result.value = resResult.data || {}
    
    const resDetails = await api.get(`/interview/details/${route.params.id}`)
    details.value = resDetails.data || []
  } catch (error) {
    console.error(error)
    ElMessage.error('获取详情失败')
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString()
}

const getLevelClass = (level) => {
  const map = {
    '初级': 'level-text-blue',
    '中级': 'level-text-green',
    '高级': 'level-text-purple'
  }
  return map[level] || ''
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container {
  width: 100%;
}

.detail-card {
  min-height: 500px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 30px;
  margin-bottom: 40px;
}

.info-item {
  display: flex;
  flex-direction: column;
}

.label {
  font-size: 0.9rem;
  color: var(--text-secondary);
  margin-bottom: 5px;
}

.value {
  font-size: 1.2rem;
  color: var(--text-primary);
  font-weight: 600;
}

.highlight {
  color: var(--morandi-pink);
}

.level-text-blue {
  color: var(--morandi-blue);
}

.level-text-green {
  color: var(--morandi-green);
}

.level-text-purple {
  color: var(--morandi-purple);
}

.score {
  color: var(--morandi-pink);
  font-size: 1.5rem;
  font-weight: 700;
}

.grade {
  color: var(--morandi-green);
  font-weight: 700;
}

.divider {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  margin-top: 20px;
}

.divider-text {
  color: var(--morandi-pink);
  margin-right: 15px;
  font-weight: 600;
  white-space: nowrap;
}

.divider-line {
  height: 1px;
  background: var(--border-soft);
  flex: 1;
}

.type-tag {
  background: #FDFBF7;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 0.85rem;
  color: var(--text-secondary);
  border: 1px solid var(--border-soft);
}

.content-cell, .answer-cell {
  white-space: pre-wrap;
  line-height: 1.6;
  color: var(--text-primary);
}

.score-cell {
  font-weight: 700;
  color: var(--morandi-pink);
}
</style>
