<template>
  <!-- 公告列表（消费者） -->
  <div class="ann-list-page">
    <div class="container">
      <h2 class="page-title">平台公告</h2>
      <el-empty v-if="!loading && !list.length" description="暂无公告" />
      <div v-else class="ann-list" v-loading="loading">
        <div class="ann-card" v-for="a in list" :key="a.id" @click="open(a)">
          <div class="ann-icon"><el-icon :size="22"><BellFilled /></el-icon></div>
          <div class="ann-body">
            <h3>{{ a.title }}</h3>
            <p class="ann-summary">{{ (a.content || '').slice(0, 120) }}{{ (a.content || '').length > 120 ? '...' : '' }}</p>
            <span class="ann-time">{{ $formatDate(a.createTime) }}</span>
          </div>
        </div>
      </div>
      <div class="pagination-box" v-if="total > pageSize">
        <el-pagination background layout="prev, pager, next"
                       :total="total" :page-size="pageSize"
                       v-model:current-page="pageNum" @current-change="load" />
      </div>
    </div>
    <el-dialog v-model="dialogVisible" :title="current?.title" width="640px">
      <div v-if="current">
        <div class="meta">发布时间：{{ $formatDate(current.createTime) }}</div>
        <div class="content">{{ current.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const loading = ref(false)
const dialogVisible = ref(false)
const current = ref(null)

async function load() {
  loading.value = true
  try {
    const res = await request.get('/announcement/list', { params: { pageNum: pageNum.value, pageSize } })
    list.value = res.data?.list || res.data || []
    total.value = res.data?.total || list.value.length
  } finally {
    loading.value = false
  }
}

function open(ann) {
  current.value = ann
  dialogVisible.value = true
}

onMounted(load)
</script>

<style scoped>
.container { max-width: 900px; margin: 0 auto; padding: 20px; }
.page-title { font-size: 22px; color: #1a365d; margin-bottom: 20px; }
.ann-list { display: flex; flex-direction: column; gap: 12px; }
.ann-card {
  display: flex; gap: 16px; background: #fff; border-radius: 12px; padding: 18px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); cursor: pointer; transition: all 0.2s;
}
.ann-card:hover { transform: translateY(-2px); box-shadow: 0 6px 16px rgba(0,0,0,0.1); }
.ann-icon {
  width: 44px; height: 44px; border-radius: 10px; flex-shrink: 0;
  background: #fffbeb; color: #d4a853; display: flex; align-items: center; justify-content: center;
}
.ann-body { flex: 1; }
.ann-body h3 { font-size: 16px; color: #1a365d; margin-bottom: 6px; }
.ann-summary { font-size: 13px; color: #64748b; line-height: 1.6; margin-bottom: 6px; }
.ann-time { font-size: 12px; color: #94a3b8; }
.pagination-box { display: flex; justify-content: center; padding-top: 24px; }
.meta { color: #94a3b8; font-size: 13px; margin-bottom: 14px; }
.content { color: #334155; font-size: 14px; line-height: 1.85; white-space: pre-wrap; }
</style>
