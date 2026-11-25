<template>
  <!-- 文化资讯管理 -->
  <div class="manage-page">
    <div class="page-header">
      <h2>文化资讯管理</h2>
      <el-button type="primary" @click="openDialog()">发布文章</el-button>
    </div>
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索标题" clearable style="width: 220px"
                @keyup.enter="search" @clear="search" />
      <el-button type="primary" @click="search">搜索</el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="封面" width="90">
        <template #default="{ row }">
          <el-image v-if="row.coverImage" :src="row.coverImage" style="width: 60px; height: 40px; border-radius: 4px;" fit="cover" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
      <el-table-column prop="author" label="作者" min-width="100" />
      <el-table-column prop="viewCount" label="阅读量" min-width="80" />
      <el-table-column label="发布时间" min-width="160">
        <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="deleteItem(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-box">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
                     :total="total" v-model:current-page="query.pageNum"
                     v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
                     @current-change="loadData" @size-change="search" />
    </div>

    <el-dialog v-model="dialogVisible" :title="editForm.id ? '编辑文章' : '发布文章'" width="750px" top="5vh">
      <el-form ref="formRef" :model="editForm" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="editForm.title" /></el-form-item>
        <el-form-item label="作者"><el-input v-model="editForm.author" placeholder="默认：平台编辑" /></el-form-item>
        <el-form-item label="封面"><ImageUpload v-model="editForm.coverImage" /></el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="editForm.content" type="textarea" :rows="10" placeholder="支持HTML格式" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveItem">发布</el-button>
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
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const editForm = reactive({ id: null, title: '', author: '', coverImage: '', content: '' })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

function search() { query.pageNum = 1; loadData() }

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/culture/list', { params: query })
    tableData.value = res.data?.list || res.data || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function openDialog(row) {
  if (row) Object.assign(editForm, { ...row })
  else Object.assign(editForm, { id: null, title: '', author: '', coverImage: '', content: '' })
  dialogVisible.value = true
}

async function saveItem() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (editForm.id) await request.put('/culture/update', editForm)
  else await request.post('/culture/add', editForm)
  ElMessage.success('保存成功'); dialogVisible.value = false; loadData()
}

async function deleteItem(row) {
  await ElMessageBox.confirm('确定删除？', '警告', { type: 'warning' })
  await request.delete('/culture/' + row.id)
  ElMessage.success('已删除'); loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.manage-page { background: #fff; border-radius: 12px; padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h2 { font-size: 18px; color: #1a365d; }
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-box { display: flex; justify-content: center; padding: 20px 0 0; }
</style>
