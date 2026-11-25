<template>
  <!-- 用户管理 -->
  <div class="manage-page">
    <div class="page-header">
      <h2>用户管理</h2>
    </div>
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索用户名/昵称" clearable style="width: 220px"
                @keyup.enter="search" @clear="search" />
      <el-select v-model="query.role" placeholder="角色" clearable style="width: 130px" @change="search">
        <el-option label="管理员" :value="0" />
        <el-option label="商家" :value="1" />
        <el-option label="消费者" :value="2" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
      <el-table-column label="头像" width="70">
        <template #default="{ row }">
          <el-avatar :size="32" :src="row.avatar">{{ row.username?.charAt(0) }}</el-avatar>
        </template>
      </el-table-column>
      <el-table-column label="角色" min-width="90">
        <template #default="{ row }">
          <el-tag :type="row.role === 0 ? 'danger' : row.role === 1 ? 'warning' : 'success'" size="small">
            {{ ['管理员', '商家', '消费者'][row.role] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" min-width="120" show-overflow-tooltip />
      <el-table-column prop="email" label="邮箱" min-width="150" show-overflow-tooltip />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="toggleStatus(row)" />
        </template>
      </el-table-column>
      <el-table-column label="注册时间" min-width="160">
        <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="deleteUser(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <div class="pagination-box">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
                     :total="total" v-model:current-page="query.pageNum"
                     v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
                     @current-change="loadData" @size-change="search" />
    </div>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" title="编辑用户" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="editForm.username" disabled /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="editForm.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="editForm.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="editForm.email" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editForm.role" style="width: 100%;">
            <el-option label="管理员" :value="0" />
            <el-option label="商家" :value="1" />
            <el-option label="消费者" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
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
const editForm = reactive({})

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', role: '' })

function search() { query.pageNum = 1; loadData() }
function resetQuery() { query.keyword = ''; query.role = ''; search() }

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/user/list', { params: query })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function openEdit(row) { Object.assign(editForm, { ...row }); dialogVisible.value = true }

async function saveEdit() {
  await request.put('/user/update', editForm)
  ElMessage.success('保存成功'); dialogVisible.value = false; loadData()
}

async function toggleStatus(row) {
  await request.put('/user/update', { id: row.id, status: row.status })
  ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
}

async function deleteUser(row) {
  await ElMessageBox.confirm('确定删除该用户？', '警告', { type: 'warning' })
  await request.delete('/user/' + row.id)
  ElMessage.success('已删除'); loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.manage-page { background: #fff; border-radius: 12px; padding: 24px; }
.page-header { margin-bottom: 16px; }
.page-header h2 { font-size: 18px; color: #1a365d; }
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-box { display: flex; justify-content: center; padding: 20px 0 0; }
</style>
