<template>
  <!-- 首页 -->
  <div class="home-page">
    <!-- 轮播横幅 -->
    <section class="hero-section">
      <el-carousel height="420px" :interval="5000">
        <el-carousel-item v-for="item in banners" :key="item.id">
          <div class="banner-item" :style="{ backgroundImage: `url(${item.image})` }">
            <div class="banner-mask"></div>
            <div class="banner-content">
              <h2>{{ item.title }}</h2>
              <p>{{ item.desc }}</p>
              <el-button type="primary" size="large" @click="$router.push(item.link)">{{ item.btnText }}</el-button>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <!-- 公告栏 -->
    <section class="notice-section" v-if="announcements.length">
      <div class="container">
        <div class="notice-bar">
          <el-icon><BellFilled /></el-icon>
          <span class="notice-label">最新公告</span>
          <div class="notice-scroll">
            <span v-for="a in announcements" :key="a.id" class="notice-item" @click="viewAnnouncement(a)">{{ a.title }}</span>
          </div>
          <router-link to="/announcements" class="notice-more">更多 →</router-link>
        </div>
      </div>
    </section>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="annDialogVisible" :title="currentAnn?.title" width="600px">
      <div class="ann-detail" v-if="currentAnn">
        <div class="ann-meta">发布时间：{{ $formatDate(currentAnn.createTime) }}</div>
        <div class="ann-content">{{ currentAnn.content }}</div>
      </div>
    </el-dialog>

    <!-- 商品分类 -->
    <section class="category-section">
      <div class="container">
        <h3 class="section-title">商品分类</h3>
        <div class="category-grid">
          <div class="category-card" v-for="cat in categories" :key="cat.id"
               @click="$router.push('/products?categoryId=' + cat.id)">
            <div class="cat-icon">
              <img v-if="cat.image" :src="cat.image" alt="" />
              <span v-else class="cat-emoji">🏔</span>
            </div>
            <span class="cat-name">{{ cat.name }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 热门推荐 -->
    <section class="product-section">
      <div class="container">
        <h3 class="section-title">热门推荐</h3>
        <div class="product-grid">
          <div class="product-card" v-for="p in hotProducts" :key="p.id"
               @click="$router.push('/product/' + p.id)">
            <div class="product-img">
              <img :src="p.coverImage || '/placeholder.png'" :alt="p.name" />
              <span class="product-tag" v-if="p.sales > 5">热销</span>
            </div>
            <div class="product-info">
              <h4>{{ p.name }}</h4>
              <p class="product-origin">{{ p.origin }}</p>
              <div class="product-bottom">
                <span class="price">¥{{ p.price?.toFixed(2) }}</span>
                <span class="sales">已售 {{ p.sales || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 最新商品 -->
    <section class="product-section latest">
      <div class="container">
        <h3 class="section-title">最新上架</h3>
        <div class="product-grid">
          <div class="product-card" v-for="p in newProducts" :key="p.id"
               @click="$router.push('/product/' + p.id)">
            <div class="product-img">
              <img :src="p.coverImage || '/placeholder.png'" :alt="p.name" />
              <span class="product-tag new">新品</span>
            </div>
            <div class="product-info">
              <h4>{{ p.name }}</h4>
              <p class="product-origin">{{ p.origin }}</p>
              <div class="product-bottom">
                <span class="price">¥{{ p.price?.toFixed(2) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 藏毯文化 -->
    <section class="culture-section" v-if="cultures.length">
      <div class="container">
        <div class="section-header">
          <h3 class="section-title">藏毯文化</h3>
          <router-link to="/culture" class="more-link">查看更多 →</router-link>
        </div>
        <div class="culture-grid">
          <div class="culture-card" v-for="c in cultures" :key="c.id"
               @click="$router.push('/culture/' + c.id)">
            <div class="culture-img">
              <img :src="c.coverImage || '/placeholder.png'" :alt="c.title" />
            </div>
            <div class="culture-info">
              <h4>{{ c.title }}</h4>
              <p>{{ c.content?.replace(/<[^>]+>/g, '').slice(0, 60) }}...</p>
              <span class="culture-date">{{ $formatDate(c.createTime) }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'

const announcements = ref([])
const categories = ref([])
const hotProducts = ref([])
const newProducts = ref([])
const cultures = ref([])
const annDialogVisible = ref(false)
const currentAnn = ref(null)

function viewAnnouncement(ann) {
  currentAnn.value = ann
  annDialogVisible.value = true
}

const banners = [
  { id: 1, title: '传承千年 · 藏毯之美', desc: '手工编织的藏毯，承载着高原人民的智慧与情感', image: new URL('../assets/carousel-tibetan-1.png', import.meta.url).href, btnText: '立即选购', link: '/products' },
  { id: 2, title: '匠心工艺 · 品质保障', desc: '每一件藏毯都经过严格的质量检验', image: new URL('../assets/carousel-tibetan-2.png', import.meta.url).href, btnText: '了解更多', link: '/culture' },
  { id: 3, title: '产地直供 · 价格实惠', desc: '从产区到您手中，减少中间环节', image: new URL('../assets/carousel-tibetan-3.png', import.meta.url).href, btnText: '精品推荐', link: '/products' }
]

onMounted(async () => {
  // 并行加载首页数据
  const [annRes, catRes, hotRes, newRes, cultureRes] = await Promise.all([
    request.get('/announcement/list', { params: { pageNum: 1, pageSize: 5 } }),
    request.get('/category/list'),
    request.get('/product/public-list', { params: { pageNum: 1, pageSize: 8, sortField: 'sales_count', sortOrder: 'desc' } }),
    request.get('/product/public-list', { params: { pageNum: 1, pageSize: 8, sortField: 'create_time', sortOrder: 'desc' } }),
    request.get('/culture/list', { params: { pageNum: 1, pageSize: 3 } })
  ])
  announcements.value = annRes.data?.list || annRes.data || []
  categories.value = catRes.data || []
  hotProducts.value = hotRes.data?.list || hotRes.data || []
  newProducts.value = newRes.data?.list || newRes.data || []
  cultures.value = cultureRes.data?.list || cultureRes.data || []
})
</script>

<style scoped>
.container { max-width: 1200px; margin: 0 auto; padding: 0 20px; }
.section-title {
  font-size: 24px; color: #1a365d; font-weight: 600; margin-bottom: 24px;
  position: relative; padding-left: 16px;
}
.section-title::before {
  content: ''; position: absolute; left: 0; top: 4px; bottom: 4px;
  width: 4px; background: #1a56db; border-radius: 2px;
}
.section-header { display: flex; justify-content: space-between; align-items: center; }
.more-link { color: #1a56db; font-size: 14px; }

/* 轮播 */
.banner-item { height: 100%; display: flex; align-items: center; justify-content: center; position: relative; background-size: cover; background-position: center; background-repeat: no-repeat; }
.banner-mask { position: absolute; inset: 0; background: linear-gradient(135deg, rgba(15,23,42,0.55), rgba(26,54,93,0.35)); }
.banner-content { text-align: center; color: #fff; position: relative; z-index: 1; }
.banner-content h2 { font-size: 40px; margin-bottom: 12px; text-shadow: 0 2px 8px rgba(0,0,0,0.3); }
.banner-content p { font-size: 18px; margin-bottom: 24px; opacity: 0.9; }

/* 公告 */
.notice-section { padding: 16px 0; background: #fffbeb; }
.notice-bar { display: flex; align-items: center; gap: 12px; font-size: 14px; }
.notice-label { color: #d4a853; font-weight: 600; white-space: nowrap; }
.notice-scroll { overflow: hidden; white-space: nowrap; flex: 1; }
.notice-item { margin-right: 48px; color: #6b5c3b; cursor: pointer; transition: color 0.2s; }
.notice-item:hover { color: #1a56db; text-decoration: underline; }
.notice-more { color: #d4a853; font-weight: 500; white-space: nowrap; font-size: 13px; }
.notice-more:hover { color: #1a56db; }
.ann-detail { padding: 4px 0; }
.ann-meta { color: #94a3b8; font-size: 13px; margin-bottom: 12px; }
.ann-content { color: #334155; font-size: 14px; line-height: 1.8; white-space: pre-wrap; }

/* 分类 */
.category-section { padding: 48px 0 24px; }
.category-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(140px, 1fr)); gap: 16px;
}
.category-card {
  display: flex; flex-direction: column; align-items: center; gap: 8px;
  padding: 20px; border-radius: 12px; background: #f8fafc; cursor: pointer;
  transition: all 0.3s;
}
.category-card:hover { background: #e8f0fe; transform: translateY(-2px); }
.cat-icon { width: 48px; height: 48px; display: flex; align-items: center; justify-content: center; }
.cat-icon img { width: 100%; height: 100%; object-fit: cover; border-radius: 8px; }
.cat-emoji { font-size: 32px; }
.cat-name { font-size: 14px; color: #334155; font-weight: 500; }

/* 商品网格 */
.product-section { padding: 32px 0; }
.product-section.latest { background: #f8fafc; }
.product-grid {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px;
}
.product-card {
  background: #fff; border-radius: 12px; overflow: hidden; cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); transition: all 0.3s;
}
.product-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.product-img { position: relative; height: 200px; overflow: hidden; background: #f1f5f9; }
.product-img img { width: 100%; height: 100%; object-fit: cover; }
.product-tag {
  position: absolute; top: 10px; left: 10px; background: #ef4444; color: #fff;
  font-size: 12px; padding: 2px 8px; border-radius: 4px;
}
.product-tag.new { background: #1a56db; }
.product-info { padding: 14px; }
.product-info h4 {
  font-size: 14px; color: #1e293b; margin-bottom: 6px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.product-origin { font-size: 12px; color: #94a3b8; margin-bottom: 8px; }
.product-bottom { display: flex; justify-content: space-between; align-items: center; }
.price { font-size: 18px; color: #dc2626; font-weight: 700; }
.sales { font-size: 12px; color: #94a3b8; }

/* 文化 */
.culture-section { padding: 48px 0; }
.culture-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 24px; }
.culture-card {
  background: #fff; border-radius: 12px; overflow: hidden; cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); transition: all 0.3s;
}
.culture-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.culture-img { height: 180px; overflow: hidden; background: #f1f5f9; }
.culture-img img { width: 100%; height: 100%; object-fit: cover; }
.culture-info { padding: 16px; }
.culture-info h4 { font-size: 16px; color: #1e293b; margin-bottom: 8px; }
.culture-info p { font-size: 13px; color: #64748b; line-height: 1.6; margin-bottom: 8px; }
.culture-date { font-size: 12px; color: #94a3b8; }
</style>
