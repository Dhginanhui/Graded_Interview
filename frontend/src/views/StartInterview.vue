<template>
  <div class="page-container">
    <div class="tech-panel form-card">
      <div class="card-header">
        <h2 class="section-title">
          <span class="neon-text">开始面试</span>
        </h2>
      </div>

      <el-form :model="form" ref="formRef" :rules="rules" label-width="100px" label-position="top">
        <el-form-item label="候选人姓名" prop="name">
          <el-autocomplete
            v-model="form.name"
            :fetch-suggestions="querySearchName"
            placeholder="请输入或选择候选人姓名"
            @select="handleSelect"
            @input="handleInput"
            class="full-width"
            :trigger-on-focus="false"
          >
            <template #default="{ item }">
              <div class="suggestion-item">
                <span class="suggestion-name">{{ item.name }}</span>
                <span class="suggestion-info">{{ item.companyName }} - {{ item.position }}</span>
              </div>
            </template>
          </el-autocomplete>
        </el-form-item>

        <div class="form-row">
          <el-form-item label="公司名称" prop="companyName" class="half-width">
            <el-select 
              v-model="form.companyName" 
              placeholder="请选择或输入公司" 
              filterable 
              allow-create 
              default-first-option
              @change="handleInput"
              class="full-width"
            >
              <el-option
                v-for="item in companies"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="负责系统" prop="responsibleSystem" class="half-width">
            <el-select 
              v-model="form.responsibleSystem" 
              placeholder="请选择或输入系统" 
              filterable 
              allow-create 
              default-first-option
              @change="handleInput"
              class="full-width"
            >
              <el-option
                v-for="item in systems"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item label="面试级别" prop="level" class="half-width">
            <el-select v-model="form.level" placeholder="请选择级别" @change="handleInput" class="full-width">
              <el-option label="初级" value="初级" />
              <el-option label="中级" value="中级" />
              <el-option label="高级" value="高级" />
            </el-select>
          </el-form-item>

          <el-form-item label="面试岗位" prop="position" class="half-width">
            <el-select v-model="form.position" placeholder="请选择岗位" @change="handleInput" class="full-width">
              <el-option label="项目管理" value="项目管理" />
              <el-option label="后端开发" value="后端开发" />
              <el-option label="测试工程师" value="测试工程师" />
              <el-option label="前端开发" value="前端开发" />
              <el-option label="需求分析师" value="需求分析师" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item class="action-item">
          <el-button type="primary" @click="submitForm" :loading="loading" class="neon-button-lg">
            开始面试
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  id: null,
  name: '',
  companyName: '',
  responsibleSystem: '',
  level: '',
  position: ''
})

const originalCandidate = ref(null) 
const candidates = ref([]) 
const systemInfos = ref([]) 

const companies = computed(() => {
    if (!systemInfos.value) return []
    return [...new Set(systemInfos.value.map(item => item.companyName).filter(Boolean))]
})
const systems = computed(() => {
    if (!systemInfos.value) return []
    return [...new Set(systemInfos.value.map(item => item.systemName).filter(Boolean))]
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  companyName: [{ required: true, message: '请选择公司', trigger: 'change' }],
  responsibleSystem: [{ required: true, message: '请选择系统', trigger: 'change' }],
  level: [{ required: true, message: '请选择级别', trigger: 'change' }],
  position: [{ required: true, message: '请选择岗位', trigger: 'change' }]
}

const fetchData = async () => {
  try {
    const [candRes, sysRes] = await Promise.all([
      api.get('/candidates'),
      api.get('/system-infos')
    ])
    candidates.value = candRes.data || []
    systemInfos.value = sysRes.data || []
  } catch (error) {
    console.error(error)
    ElMessage.error('加载数据失败')
  }
}

const createFilter = (queryString) => {
  return (candidate) => {
    return (candidate.name.toLowerCase().indexOf(queryString.toLowerCase()) === 0)
  }
}

const querySearchName = (queryString, cb) => {
  const results = queryString
    ? candidates.value.filter(createFilter(queryString))
    : candidates.value
  
  const suggestions = results.map(item => ({ value: item.name, ...item }))
  
  const uniqueSuggestions = []
  const map = new Map()
  for (const item of suggestions) {
      if(!map.has(item.id)){
          map.set(item.id, true);
          uniqueSuggestions.push(item);
      }
  }
  cb(uniqueSuggestions)
}

const handleSelect = (item) => {
  form.value = { ...item } 
  originalCandidate.value = { ...item }
}

const handleInput = () => {
  tryAutoFill()
}

const tryAutoFill = () => {
  const filledFields = Object.keys(form.value).filter(key => 
    key !== 'id' && form.value[key] && String(form.value[key]).trim() !== ''
  )
  
  if (filledFields.length === 0) {
      return;
  }

  const matches = candidates.value.filter(c => {
    return filledFields.every(key => c[key] === form.value[key])
  })

  if (matches.length === 1) {
    const match = matches[0]
    const fields = ['name', 'companyName', 'responsibleSystem', 'level', 'position']
    
    fields.forEach(field => {
      if (!form.value[field]) {
        form.value[field] = match[field]
      }
    })
    
    if (!form.value.id || form.value.id !== match.id) {
        form.value.id = match.id
        originalCandidate.value = { ...match }
    }
  }
}

const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      // 检查信息是否变更
      let needsConfirmation = false;
      const existingCandidate = candidates.value.find(c => c.name === form.value.name)
      
      if (existingCandidate) {
          const isModified = 
            existingCandidate.companyName !== form.value.companyName ||
            existingCandidate.responsibleSystem !== form.value.responsibleSystem ||
            existingCandidate.level !== form.value.level ||
            existingCandidate.position !== form.value.position;
            
          if (isModified) {
              needsConfirmation = true;
              form.value.id = existingCandidate.id; 
          } else {
              form.value.id = existingCandidate.id;
          }
      } else {
          form.value.id = null;
      }

      if (needsConfirmation) {
          try {
            await ElMessageBox.confirm('信息与维护信息不一致，确认使用修改后的信息开始面试吗？', '系统提示', {
              confirmButtonText: '确认',
              cancelButtonText: '取消',
              type: 'warning'
            })
            startInterview()
          } catch (e) {
            // Cancelled
          }
      } else {
          startInterview()
      }
    }
  })
}

const startInterview = async () => {
  loading.value = true
  try {
    const payload = {
      id: form.value.id,
      name: form.value.name,
      companyName: form.value.companyName,
      responsibleSystem: form.value.responsibleSystem,
      level: form.value.level,
      position: form.value.position
    }
    
    const res = await api.post('/interview/start', payload)
    // The backend returns a Map<String, Object>, where "interviewId" is one of the keys.
    // We need to extract the ID correctly. It might be an integer or string.
    const responseData = res.data
    let interviewId = null
    
    if (typeof responseData === 'object' && responseData !== null) {
        interviewId = responseData.interviewId || responseData.id
    } else {
        // Fallback if backend returns primitive directly (unlikely based on Controller code)
        interviewId = responseData
    }
    
    if (!interviewId) {
        throw new Error('无法获取面试ID')
    }
    
    ElMessage.success('面试开始')
    router.push(`/interview/${interviewId}`)
  } catch (error) {
    console.error(error)
    ElMessage.error('开始面试失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
}

.form-card {
  width: 100%;
  max-width: 700px;
  padding: 50px;
  border: 1px solid var(--border-soft);
  background: var(--bg-surface);
  box-shadow: var(--shadow-soft);
  transition: all 0.3s ease;
  border-radius: 20px;
}

.form-card:hover {
  box-shadow: var(--shadow-hover);
  border-color: var(--morandi-pink);
}

.section-title .neon-text {
  font-size: 2rem;
  font-weight: 700;
  margin-bottom: 5px;
  letter-spacing: 1px;
  background: none;
  color: var(--text-primary);
  border-bottom: 3px solid var(--morandi-pink);
  display: inline-block;
  padding-bottom: 5px;
}

.form-row {
  display: flex;
  gap: 30px;
}

.half-width {
  flex: 1;
}

.full-width {
  width: 100%;
}

.neon-button-lg {
  width: 100%;
  height: 55px;
  font-size: 1.1rem;
  font-weight: 600;
  margin-top: 30px;
  background: linear-gradient(135deg, var(--morandi-pink), var(--morandi-purple));
  border: none;
  color: #fff;
  transition: all 0.3s ease;
  border-radius: 12px;
  letter-spacing: 2px;
}

.neon-button-lg:hover {
  background: linear-gradient(135deg, #E6B0B0, #C4B4EB);
  box-shadow: 0 8px 20px rgba(212, 196, 251, 0.4);
  transform: translateY(-2px);
}

.suggestion-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px dashed var(--border-soft);
}

.suggestion-item:last-child {
  border-bottom: none;
}

.suggestion-name {
  color: var(--text-primary);
  font-weight: 600;
}

.suggestion-info {
  color: var(--text-secondary);
  font-size: 0.8rem;
}

/* Custom Input Styles */
:deep(.el-input__wrapper) {
  padding: 5px 15px;
  background-color: #FAFAFA;
}

:deep(.el-form-item__label) {
  color: var(--text-secondary);
  font-weight: 600;
  padding-bottom: 8px;
}
</style>
