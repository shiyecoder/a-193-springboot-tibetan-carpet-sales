<template>
  <!-- 文化详情页 -->
  <div class="culture-detail-page" v-loading="loading">
    <div class="container" v-if="article">
      <el-page-header @back="$router.back()" style="margin-bottom: 24px;" />
      <article class="article-card">
        <div class="article-header">
          <h1>{{ article.title }}</h1>
          <div class="article-meta">
            <span>{{ article.author || '平台编辑' }}</span>
            <span>{{ $formatDate(article.createTime) }}</span>
            <span>阅读 {{ article.viewCount || 0 }}</span>
          </div>
        </div>
        <div class="cover-image" v-if="article.coverImage">
          <img :src="article.coverImage" :alt="article.title" />
        </div>
        <div class="article-content" v-html="article.content"></div>
      </article>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '../utils/request'

const route = useRoute()
const loading = ref(false)
const article = ref(null)

async function loadArticle() {
  loading.value = true
  try {
    const res = await request.get('/culture/' + route.params.id)
    article.value = res.data
  } finally {
    loading.value = false
  }
}

onMounted(() => loadArticle())
</script>

<style scoped>
.container { max-width: 800px; margin: 0 auto; padding: 20px; }
.article-card { background: #fff; border-radius: 12px; padding: 40px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.article-header { margin-bottom: 24px; text-align: center; }
.article-header h1 { font-size: 28px; color: #1e293b; margin-bottom: 12px; }
.article-meta { display: flex; justify-content: center; gap: 24px; font-size: 14px; color: #94a3b8; }
.cover-image { margin-bottom: 24px; border-radius: 8px; overflow: hidden; }
.cover-image img { width: 100%; max-height: 400px; object-fit: cover; }
.article-content { font-size: 16px; line-height: 1.8; color: #334155; }
.article-content :deep(img) { max-width: 100%; border-radius: 8px; margin: 16px 0; }
.article-content :deep(p) { margin-bottom: 16px; }
.article-content :deep(h2) { font-size: 22px; color: #1a365d; margin: 24px 0 12px; }
.article-content :deep(h3) { font-size: 18px; color: #1a365d; margin: 20px 0 10px; }
</style>
