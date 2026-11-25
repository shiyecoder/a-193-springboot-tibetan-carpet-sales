<template>
  <!-- 藏毯文化列表 -->
  <div class="culture-page">
    <div class="container">
      <h2 class="page-title">藏毯文化</h2>
      <p class="page-desc">探索千年藏毯技艺，领略高原文化之美</p>
      <div class="culture-list" v-loading="loading">
        <div class="culture-card" v-for="c in cultureList" :key="c.id"
             @click="$router.push('/culture/' + c.id)">
          <div class="culture-img">
            <img :src="c.coverImage || '/placeholder.png'" :alt="c.title" />
          </div>
          <div class="culture-info">
            <h3>{{ c.title }}</h3>
            <p class="summary">{{ c.content?.replace(/<[^>]+>/g, '').slice(0, 120) }}...</p>
            <div class="culture-meta">
              <span>{{ c.author || '平台编辑' }}</span>
              <span>{{ $formatDate(c.createTime) }}</span>
              <span>阅读 {{ c.viewCount || 0 }}</span>
            </div>
          </div>
        </div>
        <el-empty v-if="!loading && cultureList.length === 0" description="暂无文化资讯" />
      </div>
      <div class="pagination-box">
        <el-pagination background layout="total, prev, pager, next"
                       :total="total" :page-size="pageSize"
                       v-model:current-page="pageNum" @current-change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'

const loading = ref(false)
const cultureList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/culture/list', { params: { pageNum: pageNum.value, pageSize: pageSize.value } })
    cultureList.value = res.data?.list || res.data || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(() => loadData())
</script>

<style scoped>
.container { max-width: 1000px; margin: 0 auto; padding: 20px; }
.page-title { font-size: 26px; color: #1a365d; margin-bottom: 4px; }
.page-desc { color: #64748b; font-size: 14px; margin-bottom: 32px; }
.culture-card {
  display: flex; gap: 24px; background: #fff; border-radius: 12px; overflow: hidden;
  margin-bottom: 20px; cursor: pointer; box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: all 0.3s;
}
.culture-card:hover { transform: translateY(-2px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); }
.culture-img { width: 280px; height: 180px; flex-shrink: 0; overflow: hidden; background: #f1f5f9; }
.culture-img img { width: 100%; height: 100%; object-fit: cover; }
.culture-info { flex: 1; padding: 20px 20px 20px 0; display: flex; flex-direction: column; }
.culture-info h3 { font-size: 18px; color: #1e293b; margin-bottom: 8px; }
.summary { font-size: 14px; color: #64748b; line-height: 1.6; flex: 1; }
.culture-meta { display: flex; gap: 16px; font-size: 12px; color: #94a3b8; margin-top: 12px; }
.pagination-box { display: flex; justify-content: center; padding: 24px 0; }
</style>
