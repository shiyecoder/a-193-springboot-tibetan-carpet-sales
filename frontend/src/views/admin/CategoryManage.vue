<template>
  <!-- 分类管理 -->
  <div class="manage-page">
    <div class="page-header">
      <h2>分类管理</h2>
      <el-button type="primary" @click="openDialog()">添加分类</el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="图标" width="80">
        <template #default="{ row }">
          <el-image v-if="row.image" :src="row.image" style="width: 40px; height: 40px; border-radius: 6px;" fit="cover" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="分类名称" min-width="180" />
      <el-table-column prop="description" label="描述" min-width="250" show-overflow-tooltip />
      <el-table-column prop="sort" label="排序" min-width="80" />
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="deleteItem(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editForm.id ? '编辑分类' : '添加分类'" width="500px">
      <el-form ref="formRef" :model="editForm" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name"><el-input v-model="editForm.name" /></el-form-item>
        <el-form-item label="图标"><ImageUpload v-model="editForm.image" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="editForm.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="editForm.sort" :min="0" /></el-form-item>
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
import ImageUpload from '../../components/ImageUpload.vue'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const editForm = reactive({ id: null, name: '', image: '', description: '', sort: 0 })
const rules = { name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }] }

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/category/list')
    tableData.value = res.data || []
  } finally { loading.value = false }
}

function openDialog(row) {
  if (row) Object.assign(editForm, { ...row })
  else Object.assign(editForm, { id: null, name: '', image: '', description: '', sort: 0 })
  dialogVisible.value = true
}

async function saveItem() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (editForm.id) await request.put('/category/update', editForm)
  else await request.post('/category/add', editForm)
  ElMessage.success('保存成功'); dialogVisible.value = false; loadData()
}

async function deleteItem(row) {
  await ElMessageBox.confirm('确定删除该分类？', '警告', { type: 'warning' })
  await request.delete('/category/' + row.id)
  ElMessage.success('已删除'); loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.manage-page { background: #fff; border-radius: 12px; padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h2 { font-size: 18px; color: #1a365d; }
</style>
