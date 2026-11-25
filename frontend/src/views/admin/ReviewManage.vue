<template>
  <!-- 评价管理 -->
  <div class="manage-page">
    <div class="page-header"><h2>评价管理</h2></div>
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索商品名/用户名" clearable style="width: 220px"
                @keyup.enter="search" @clear="search" />
      <el-select v-model="query.rating" placeholder="评分" clearable style="width: 120px" @change="search">
        <el-option v-for="r in [5,4,3,2,1]" :key="r" :label="r + '星'" :value="r" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="productName" label="商品" min-width="180" show-overflow-tooltip />
      <el-table-column prop="merchantName" label="所属商家" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          <span>{{ row.merchantName || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="评价用户" min-width="100" />
      <el-table-column label="评分" min-width="130">
        <template #default="{ row }">
          <el-rate v-model="row.rating" disabled />
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" min-width="250" show-overflow-tooltip />
      <el-table-column label="图片" min-width="120">
        <template #default="{ row }">
          <div v-if="row.images" style="display: flex; gap: 4px;">
            <el-image v-for="(img, i) in row.images.split(',').slice(0, 3)" :key="i"
                      :src="img" style="width: 32px; height: 32px; border-radius: 4px;" fit="cover"
                      :preview-src-list="row.images.split(',')" />
          </div>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="时间" min-width="160">
        <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', rating: '' })

function search() { query.pageNum = 1; loadData() }
function resetQuery() { query.keyword = ''; query.rating = ''; search() }

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/review/list', { params: query })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

async function deleteItem(row) {
  await ElMessageBox.confirm('确定删除该评价？', '警告', { type: 'warning' })
  await request.delete('/review/' + row.id)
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
