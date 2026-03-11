<template>
  <div class="page-container">
    <div class="tech-panel main-card">
      <div class="card-header">
        <h2 class="section-title">
          <span class="neon-text">面试结果列表</span>
        </h2>
      </div>

      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="candidateName" label="姓名">
          <template #default="scope">
            <span class="name-text">{{ scope.row.candidateName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="interviewTime" label="面试时间" width="200">
          <template #default="scope">
            <span class="time-text">{{ formatDate(scope.row.interviewTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="interviewLevel" label="面试级别">
          <template #default="scope">
             <span :class="getLevelClass(scope.row.interviewLevel)">{{ scope.row.interviewLevel }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="interviewPosition" label="面试岗位" />
        <el-table-column prop="totalScore" label="总得分" width="100">
          <template #default="scope">
            <span class="score-text">{{ scope.row.totalScore }}</span>
          </template>
        </el-table-column>
        <el-table-column label="定级结果" width="200">
          <template #default="scope">
            <el-select 
              v-model="scope.row.gradingResult" 
              @change="handleGradingChange(scope.row)"
              placeholder="请定级"
              class="grading-select"
            >
              <el-option label="初级" value="初级" :disabled="isGradeDisabled(scope.row.interviewLevel, '初级')" />
              <el-option label="中级" value="中级" :disabled="isGradeDisabled(scope.row.interviewLevel, '中级')" />
              <el-option label="高级" value="高级" :disabled="isGradeDisabled(scope.row.interviewLevel, '高级')" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button size="small" type="primary" plain @click="viewDetail(scope.row)" class="action-btn">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const tableData = ref([])

const fetchData = async () => {
  try {
    const res = await api.get('/interview/results')
    tableData.value = res.data || []
  } catch (error) {
    console.error(error)
    ElMessage.error('获取结果失败')
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString()
}

const viewDetail = (row) => {
  router.push(`/result/${row.id}`)
}

const handleGradingChange = async (row) => {
  try {
    await api.put(`/interview/grading/${row.id}`, { gradingResult: row.gradingResult })
    ElMessage.success('定级修改成功')
  } catch (error) {
    console.error(error)
    ElMessage.error('修改失败')
    fetchData() 
  }
}

const isGradeDisabled = (interviewLevel, targetLevel) => {
  return false // Simplified logic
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

.score-text {
  font-weight: 700;
  color: var(--morandi-pink);
  font-size: 1.2rem;
}

.name-text {
  font-weight: 600;
  color: var(--text-primary);
}

.time-text {
  color: var(--text-secondary);
  font-size: 0.9rem;
}

.level-tag {
  font-weight: 500;
  letter-spacing: 1px;
}

.level-text-blue {
  color: var(--morandi-blue);
  font-weight: 600;
}

.level-text-green {
  color: var(--morandi-green);
  font-weight: 600;
}

.level-text-purple {
  color: var(--morandi-purple);
  font-weight: 600;
}

.action-btn {
  letter-spacing: 1px;
  border-radius: 6px;
}

:deep(.grading-select .el-input__wrapper) {
  background-color: transparent;
  box-shadow: none !important;
  border-bottom: 1px solid var(--border-soft);
  border-radius: 0;
  padding: 0;
}

:deep(.grading-select .el-input__wrapper:hover) {
  border-bottom-color: var(--morandi-pink);
}
</style>
