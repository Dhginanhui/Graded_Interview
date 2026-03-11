<template>
  <div class="page-container">
    <div class="tech-panel main-card">
      <div class="card-header">
        <h2 class="section-title">
          <span class="neon-text">系统维护</span>
        </h2>
        <el-button type="primary" @click="handleAdd">
          <span class="icon" style="margin-right: 5px;">+</span> 新增系统
        </el-button>
      </div>
      
      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="companyName" label="公司名称">
          <template #default="scope">
            <span class="company-text">{{ scope.row.companyName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="systemName" label="系统名称">
          <template #default="scope">
            <span class="system-text">{{ scope.row.systemName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="right">
          <template #default="scope">
            <el-button size="small" type="primary" plain @click="handleEdit(scope.row)" class="action-btn">编辑</el-button>
            <el-button size="small" type="danger" plain @click="handleDelete(scope.row)" class="action-btn">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="400px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="公司名称">
          <el-input v-model="form.companyName" placeholder="输入公司名称" />
        </el-form-item>
        <el-form-item label="系统名称">
          <el-input v-model="form.systemName" placeholder="输入系统名称" />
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
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增系统')
const form = ref({
  id: null,
  companyName: '',
  systemName: ''
})

const fetchData = async () => {
  try {
    const res = await api.get('/system-infos')
    tableData.value = res.data || []
  } catch (error) {
    console.error(error)
    ElMessage.error('获取数据失败')
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增系统'
  form.value = { id: null, companyName: '', systemName: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑系统'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该系统信息吗？', '系统提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await api.delete(`/system-infos/${row.id}`)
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
      await api.put(`/system-infos/${form.value.id}`, form.value)
      ElMessage.success('更新成功')
    } else {
      await api.post('/system-infos', form.value)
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

.company-text {
  font-weight: 500;
  color: var(--text-primary);
}

.system-text {
  color: var(--text-primary);
  font-weight: 500;
}

.action-btn {
  letter-spacing: 1px;
  border-radius: 6px;
}
</style>
