<template>
  <!-- 公告管理 -->
  <div class="manage-page">
    <div class="page-header">
      <h2>公告管理</h2>
      <el-button type="primary" @click="openDialog()">发布公告</el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="250" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
      <el-table-column label="状态" min-width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '显示' : '隐藏' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" min-width="160">
        <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'"
                     @click="toggleStatus(row)">{{ row.status === 1 ? '隐藏' : '显示' }}</el-button>
          <el-button link type="danger" @click="deleteItem(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-box">
      <el-pagination background layout="total, prev, pager, next"
                     :total="total" v-model:current-page="query.pageNum"
                     v-model:page-size="query.pageSize"
                     @current-change="loadData" />
    </div>

    <el-dialog v-model="dialogVisible" :title="editForm.id ? '编辑公告' : '发布公告'" width="550px">
      <el-form ref="formRef" :model="editForm" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="editForm.title" /></el-form-item>
        <el-form-item label="内容" prop="content"><el-input v-model="editForm.content" type="textarea" :rows="5" /></el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="editForm.status" :active-value="1" :inactive-value="0" active-text="显示" inactive-text="隐藏" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveItem">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const query = reactive({ pageNum: 1, pageSize: 10 })
const editForm = reactive({ id: null, title: '', content: '', status: 1 })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/announcement/list', { params: query })
    tableData.value = res.data?.list || res.data || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function openDialog(row) {
  if (row) Object.assign(editForm, { ...row })
  else Object.assign(editForm, { id: null, title: '', content: '', status: 1 })
  dialogVisible.value = true
}

async function saveItem() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (editForm.id) await request.put('/announcement/update', editForm)
  else await request.post('/announcement/add', editForm)
  ElMessage.success('保存成功'); dialogVisible.value = false; loadData()
}

async function toggleStatus(row) {
  const s = row.status === 1 ? 0 : 1
  await request.put('/announcement/update', { id: row.id, status: s })
  ElMessage.success('状态已更新'); loadData()
}

async function deleteItem(row) {
  await ElMessageBox.confirm('确定删除？', '警告', { type: 'warning' })
  await request.delete('/announcement/' + row.id)
  ElMessage.success('已删除'); loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.manage-page { background: #fff; border-radius: 12px; padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h2 { font-size: 18px; color: #1a365d; }
.pagination-box { display: flex; justify-content: center; padding: 20px 0 0; }
</style>
