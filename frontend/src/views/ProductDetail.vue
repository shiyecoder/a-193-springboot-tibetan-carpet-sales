<template>
  <!-- 商品详情页 -->
  <div class="product-detail-page" v-loading="loading">
    <div class="container" v-if="product">
      <!-- 面包屑 -->
      <el-breadcrumb separator="/" style="margin-bottom: 20px;">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/products' }">全部商品</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
      </el-breadcrumb>

      <!-- 商品主体 -->
      <div class="product-main">
        <div class="product-gallery">
          <div class="main-image">
            <img :src="currentImage || product.coverImage || '/placeholder.png'" alt="" />
          </div>
          <div class="thumb-list" v-if="imageList.length > 1">
            <div class="thumb-item" v-for="(img, i) in imageList" :key="i"
                 :class="{ active: currentImage === img }" @click="currentImage = img">
              <img :src="img" alt="" />
            </div>
          </div>
        </div>
        <div class="product-info">
          <h1>{{ product.name }}</h1>
          <p class="subtitle">{{ product.description }}</p>
          <div class="price-box">
            <span class="label">价格</span>
            <span class="price">¥{{ product.price?.toFixed(2) }}</span>
          </div>
          <div class="info-grid">
            <div class="info-item"><span class="label">产地</span><span>{{ product.origin }}</span></div>
            <div class="info-item"><span class="label">材质</span><span>{{ product.material }}</span></div>
            <div class="info-item"><span class="label">尺寸/图案</span><span>{{ product.pattern }}</span></div>
            <div class="info-item"><span class="label">销量</span><span>{{ product.sales || 0 }}件</span></div>
            <div class="info-item"><span class="label">库存</span><span>{{ product.stock }}件</span></div>
          </div>
          <div class="quantity-box">
            <span class="label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="product.stock || 99" />
          </div>
          <div class="action-box">
            <el-button type="primary" size="large" @click="addToCart" :disabled="product.stock <= 0">
              <el-icon><ShoppingCart /></el-icon> 加入购物车
            </el-button>
            <el-button type="danger" size="large" @click="buyNow" :disabled="product.stock <= 0">
              立即购买
            </el-button>
            <el-button size="large" @click="contactMerchant" v-if="product.merchantId">
              <el-icon><ChatDotRound /></el-icon> 联系商家
            </el-button>
          </div>
        </div>
      </div>

      <!-- 评价区域 -->
      <div class="review-section">
        <h3>商品评价 ({{ reviews.length }})</h3>
        <div class="review-list" v-if="reviews.length">
          <div class="review-item" v-for="r in reviews" :key="r.id">
            <div class="review-header">
              <div class="reviewer">
                <el-avatar :size="36">{{ r.username?.charAt(0) }}</el-avatar>
                <span>{{ r.username }}</span>
              </div>
              <el-rate v-model="r.rating" disabled />
              <span class="review-date">{{ $formatDate(r.createTime) }}</span>
            </div>
            <p class="review-content">{{ r.content }}</p>
            <div class="review-images" v-if="r.images">
              <img v-for="(img, i) in r.images.split(',')" :key="i" :src="img"
                   @click="previewImage(img)" />
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无评价" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage, ElImageViewer } from 'element-plus'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const product = ref(null)
const reviews = ref([])
const quantity = ref(1)
const currentImage = ref('')

const imageList = computed(() => {
  if (!product.value) return []
  const imgs = []
  if (product.value.coverImage) imgs.push(product.value.coverImage)
  if (product.value.images) {
    product.value.images.split(',').forEach(i => { if (i.trim()) imgs.push(i.trim()) })
  }
  return imgs
})

async function loadProduct() {
  loading.value = true
  try {
    const res = await request.get('/product/' + route.params.id)
    product.value = res.data
    currentImage.value = res.data?.coverImage || ''
  } finally {
    loading.value = false
  }
}

async function loadReviews() {
  const res = await request.get('/review/product/' + route.params.id)
  reviews.value = res.data?.list || []
}

async function addToCart() {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); router.push('/login'); return }
  await request.post('/cart/add', { productId: product.value.id, quantity: quantity.value })
  ElMessage.success('已加入购物车')
}

async function buyNow() {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); router.push('/login'); return }
  await request.post('/cart/add', { productId: product.value.id, quantity: quantity.value })
  router.push('/cart')
}

function contactMerchant() {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); router.push('/login'); return }
  router.push({ path: '/messages', query: { to: product.value.merchantId, productId: product.value.id } })
}

function previewImage(url) {
  window.open(url, '_blank')
}

onMounted(() => { loadProduct(); loadReviews() })
</script>

<style scoped>
.container { max-width: 1200px; margin: 0 auto; padding: 20px; }
.product-main { display: flex; gap: 40px; background: #fff; border-radius: 12px; padding: 32px; margin-bottom: 32px; }
.product-gallery { width: 460px; flex-shrink: 0; }
.main-image { width: 460px; height: 460px; border-radius: 8px; overflow: hidden; background: #f1f5f9; margin-bottom: 12px; }
.main-image img { width: 100%; height: 100%; object-fit: cover; }
.thumb-list { display: flex; gap: 8px; }
.thumb-item { width: 64px; height: 64px; border-radius: 6px; overflow: hidden; cursor: pointer; border: 2px solid transparent; }
.thumb-item.active { border-color: #1a56db; }
.thumb-item img { width: 100%; height: 100%; object-fit: cover; }
.product-info { flex: 1; }
.product-info h1 { font-size: 22px; color: #1e293b; margin-bottom: 8px; }
.subtitle { color: #64748b; font-size: 14px; margin-bottom: 20px; line-height: 1.6; }
.price-box { background: #fef2f2; padding: 16px 20px; border-radius: 8px; margin-bottom: 20px; display: flex; align-items: center; gap: 12px; }
.price-box .price { font-size: 28px; color: #dc2626; font-weight: 700; }
.label { font-size: 14px; color: #94a3b8; min-width: 50px; }
.info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-bottom: 20px; }
.info-item { display: flex; gap: 8px; font-size: 14px; color: #334155; }
.quantity-box { display: flex; align-items: center; gap: 12px; margin-bottom: 24px; }
.action-box { display: flex; gap: 16px; }
.action-box .el-button { padding: 12px 32px; font-size: 16px; }

.review-section { background: #fff; border-radius: 12px; padding: 32px; }
.review-section h3 { font-size: 18px; color: #1a365d; margin-bottom: 20px; }
.review-item { border-bottom: 1px solid #f1f5f9; padding: 16px 0; }
.review-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.reviewer { display: flex; align-items: center; gap: 8px; font-size: 14px; color: #334155; }
.review-date { font-size: 12px; color: #94a3b8; margin-left: auto; }
.review-content { font-size: 14px; color: #475569; line-height: 1.6; }
.review-images { display: flex; gap: 8px; margin-top: 8px; }
.review-images img { width: 80px; height: 80px; border-radius: 6px; object-fit: cover; cursor: pointer; }
</style>
