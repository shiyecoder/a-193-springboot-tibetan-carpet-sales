<template>
  <!-- 商品列表页 -->
  <div class="product-list-page">
    <div class="container">
      <div class="page-header">
        <h2>全部商品</h2>
      </div>
      <!-- 筛选栏 -->
      <div class="filter-bar">
        <div class="filter-row">
          <span class="filter-label">分类：</span>
          <el-radio-group v-model="query.categoryId" @change="search" size="default">
            <el-radio-button :label="''">全部</el-radio-button>
            <el-radio-button v-for="c in categories" :key="c.id" :label="c.id">{{ c.name }}</el-radio-button>
          </el-radio-group>
        </div>
        <div class="filter-row">
          <el-input v-model="query.keyword" placeholder="搜索商品名称" clearable style="width: 260px"
                    @keyup.enter="search" @clear="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="query.origin" placeholder="产地" clearable style="width: 140px" @change="search">
            <el-option label="西藏" value="西藏" />
            <el-option label="青海" value="青海" />
            <el-option label="甘肃" value="甘肃" />
            <el-option label="四川" value="四川" />
            <el-option label="新疆" value="新疆" />
          </el-select>
          <el-select v-model="sortKey" placeholder="排序" style="width: 140px" @change="search">
            <el-option label="默认排序" value="" />
            <el-option label="价格从低到高" value="price_asc" />
            <el-option label="价格从高到低" value="price_desc" />
            <el-option label="销量优先" value="sales" />
            <el-option label="最新上架" value="newest" />
          </el-select>
        </div>
      </div>
      <!-- 商品网格 -->
      <div class="product-grid" v-loading="loading">
        <div class="product-card" v-for="p in productList" :key="p.id"
             @click="$router.push('/product/' + p.id)">
          <div class="product-img">
            <img :src="p.coverImage || '/placeholder.png'" :alt="p.name" />
          </div>
          <div class="product-info">
            <h4 :title="p.name">{{ p.name }}</h4>
            <p class="desc">{{ p.origin }} | {{ p.material }}</p>
            <div class="product-bottom">
              <span class="price">¥{{ p.price?.toFixed(2) }}</span>
              <span class="sales">已售{{ p.sales || 0 }}</span>
            </div>
          </div>
        </div>
        <el-empty v-if="!loading && productList.length === 0" description="暂无商品" />
      </div>
      <!-- 分页 -->
      <div class="pagination-box">
        <el-pagination background layout="total, prev, pager, next, jumper"
                       :total="total" :page-size="query.pageSize"
                       v-model:current-page="query.pageNum" @current-change="loadProducts" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '../utils/request'

const route = useRoute()
const loading = ref(false)
const categories = ref([])
const productList = ref([])
const total = ref(0)
const sortKey = ref('')

const query = reactive({
  pageNum: 1, pageSize: 12,
  categoryId: '', keyword: '', origin: '',
  sortField: '', sortOrder: ''
})

function search() {
  query.pageNum = 1
  loadProducts()
}

function parseSortKey() {
  if (sortKey.value === 'price_asc') { query.sortField = 'price'; query.sortOrder = 'asc' }
  else if (sortKey.value === 'price_desc') { query.sortField = 'price'; query.sortOrder = 'desc' }
  else if (sortKey.value === 'sales') { query.sortField = 'sales_count'; query.sortOrder = 'desc' }
  else if (sortKey.value === 'newest') { query.sortField = 'create_time'; query.sortOrder = 'desc' }
  else { query.sortField = ''; query.sortOrder = '' }
}

async function loadProducts() {
  loading.value = true
  parseSortKey()
  try {
    const res = await request.get('/product/public-list', { params: query })
    productList.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  // 从URL获取分类参数
  if (route.query.categoryId) query.categoryId = Number(route.query.categoryId)
  if (route.query.keyword) query.keyword = route.query.keyword
  const catRes = await request.get('/category/list')
  categories.value = catRes.data || []
  loadProducts()
})
</script>

<style scoped>
.container { max-width: 1200px; margin: 0 auto; padding: 0 20px; }
.page-header { padding: 24px 0 16px; }
.page-header h2 { font-size: 24px; color: #1a365d; }
.filter-bar {
  background: #fff; border-radius: 12px; padding: 20px; margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}
.filter-row { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; flex-wrap: wrap; }
.filter-row:last-child { margin-bottom: 0; }
.filter-label { font-size: 14px; color: #64748b; white-space: nowrap; }
.product-grid {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; min-height: 200px;
}
.product-card {
  background: #fff; border-radius: 12px; overflow: hidden; cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); transition: all 0.3s;
}
.product-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.product-img { height: 200px; overflow: hidden; background: #f1f5f9; }
.product-img img { width: 100%; height: 100%; object-fit: cover; }
.product-info { padding: 14px; }
.product-info h4 {
  font-size: 14px; color: #1e293b; margin-bottom: 6px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.desc { font-size: 12px; color: #94a3b8; margin-bottom: 8px; }
.product-bottom { display: flex; justify-content: space-between; align-items: center; }
.price { font-size: 18px; color: #dc2626; font-weight: 700; }
.sales { font-size: 12px; color: #94a3b8; }
.pagination-box { display: flex; justify-content: center; padding: 32px 0; }
</style>
