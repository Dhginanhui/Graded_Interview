<template>
  <div class="page-container">
    <div class="tech-panel main-card">
      <div class="card-header">
        <h2 class="section-title">
          <span class="neon-text">人员信息维护</span>
        </h2>
        <el-button type="primary" @click="handleAdd">
          <span class="icon" style="margin-right: 5px;">+</span> 新增人员
        </el-button>
      </div>

      <el-table :data="tableData" style="width: 100%" class="candidate-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名">
          <template #default="scope">
            <span class="name-text">{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="companyName" label="公司名称" />
        <el-table-column prop="responsibleSystem" label="负责系统" />
        <el-table-column prop="level" label="面试级别">
          <template #default="scope">
            <span :class="getLevelClass(scope.row.level)">{{ scope.row.level }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="position" label="面试岗位" />
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" type="primary" plain @click="handleEdit(scope.row)" class="action-btn">编辑</el-button>
            <el-button size="small" type="danger" plain @click="handleDelete(scope.row)" class="action-btn">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="姓名">
          <el-input v-model="form.name" placeholder="输入候选人姓名" />
        </el-form-item>
        <el-form-item label="公司名称">
          <el-select v-model="form.companyName" placeholder="请选择公司" style="width: 100%">
             <el-option
              v-for="item in companies"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="负责系统">
           <el-select v-model="form.responsibleSystem" placeholder="请选择系统" style="width: 100%">
             <el-option
              v-for="item in systems"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="面试级别">
          <el-select v-model="form.level" placeholder="请选择级别" style="width: 100%">
            <el-option label="初级" value="初级" />
            <el-option label="中级" value="中级" />
            <el-option label="高级" value="高级" />
          </el-select>
        </el-form-item>
        <el-form-item label="面试岗位">
          <el-select v-model="form.position" placeholder="请选择岗位" style="width: 100%">
            <el-option label="项目管理" value="项目管理" />
            <el-option label="后端开发" value="后端开发" />
            <el-option label="测试工程师" value="测试工程师" />
            <el-option label="前端开发" value="前端开发" />
            <el-option label="需求分析师" value="需求分析师" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import api from '../api' 
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const systemInfos = ref([]) 

const dialogVisible = ref(false)
const dialogTitle = ref('新增人员')
const form = ref({
  id: null,
  name: '',
  companyName: '',
  responsibleSystem: '',
  level: '',
  position: ''
})

const companies = computed(() => {
  return [...new Set(systemInfos.value.map(item => item.companyName))]
})

const systems = computed(() => {
  if (!form.value.companyName) return []
  return systemInfos.value
    .filter(item => item.companyName === form.value.companyName)
    .map(item => item.systemName)
})

const fetchData = async () => {
  try {
    const resCandidates = await api.get('/candidates')
    tableData.value = resCandidates.data || []
    
    const resSystems = await api.get('/system-infos')
    systemInfos.value = resSystems.data || []
  } catch (error) {
    console.error(error)
    ElMessage.error('获取数据失败')
  }
}

const getLevelClass = (level) => {
  const map = {
    '初级': 'level-text-blue',
    '中级': 'level-text-green',
    '高级': 'level-text-purple'
  }
  return map[level] || ''
}

const handleAdd = () => {
  dialogTitle.value = '新增人员'
  form.value = { id: null, name: '', companyName: '', responsibleSystem: '', level: '', position: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑人员'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该候选人吗？', '系统提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await api.delete(`/candidates/${row.id}`)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error(error)
      ElMessage.error('删除失败')
    }
  })
}

const submitForm = async () => {
  try {
    if (form.value.id) {
      await api.put(`/candidates/${form.value.id}`, form.value)
      ElMessage.success('更新成功')
    } else {
      await api.post('/candidates', form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container {
  width: 100%;
}

.name-text {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 1.05rem;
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
  margin: 0 5px;
  border-radius: 6px;
}
</style>
