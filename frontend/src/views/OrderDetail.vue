<template>
  <!-- 订单详情页 -->
  <div class="order-detail-page" v-loading="loading">
    <div class="container" v-if="order">
      <el-page-header @back="$router.back()" content="订单详情" style="margin-bottom: 20px;" />
      <!-- 订单状态 -->
      <div class="status-card" :class="'status-' + order.status">
        <div class="status-info">
          <h3>{{ statusText(order.status) }}</h3>
          <p>订单号：{{ order.orderNo }}</p>
          <p>下单时间：{{ $formatDate(order.createTime) }}</p>
        </div>
        <div class="status-actions">
          <el-button v-if="order.status === 0" type="primary" @click="payOrder">立即支付</el-button>
          <el-button v-if="order.status === 2" type="success" @click="confirmReceive">确认收货</el-button>
          <el-button v-if="order.status === 0" @click="cancelOrder">取消订单</el-button>
        </div>
      </div>
      <!-- 收货信息 -->
      <div class="section" v-if="addressObj">
        <h3>收货信息</h3>
        <p><strong>{{ addressObj.name }}</strong> {{ addressObj.phone }}</p>
        <p>{{ addressObj.address }}</p>
      </div>
      <!-- 商品列表 -->
      <div class="section">
        <h3>商品明细</h3>
        <div class="order-items">
          <div class="order-item" v-for="item in order.items" :key="item.id">
            <img :src="item.productImage || '/placeholder.png'" class="item-img"
                 @click="$router.push('/product/' + item.productId)" />
            <div class="item-info">
              <h4>{{ item.productName }}</h4>
            </div>
            <span class="item-price">¥{{ item.price?.toFixed(2) }}</span>
            <span class="item-qty">x{{ item.quantity }}</span>
            <span class="item-total">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
          </div>
        </div>
        <div class="order-summary">
          <div class="summary-row"><span>商品总额</span><span>¥{{ order.totalAmount?.toFixed(2) }}</span></div>
          <div class="summary-row"><span>运费</span><span>免运费</span></div>
          <div class="summary-row total"><span>实付款</span><strong>¥{{ order.totalAmount?.toFixed(2) }}</strong></div>
        </div>
      </div>
      <!-- 评价(已完成订单) -->
      <div class="section" v-if="order.status === 3">
        <h3>评价商品</h3>
        <div v-for="item in order.items" :key="'review-' + item.id" class="review-form">
          <div class="review-product">
            <img :src="item.productImage || '/placeholder.png'" class="item-img-sm" />
            <span>{{ item.productName }}</span>
          </div>
          <div class="review-fields">
            <el-rate v-model="item.reviewRating" :texts="['很差','较差','一般','较好','很好']" show-text />
            <el-input v-model="item.reviewContent" type="textarea" :rows="2" placeholder="分享您的使用感受" />
            <el-button type="primary" size="small" @click="submitReview(item)"
                       :disabled="item.reviewed">{{ item.reviewed ? '已评价' : '提交评价' }}</el-button>
          </div>
        </div>
      </div>
      <!-- 备注 -->
      <div class="section" v-if="order.remark">
        <h3>订单备注</h3>
        <p>{{ order.remark }}</p>
      </div>
      <!-- 物流信息 -->
      <div class="section" v-if="order.trackingNo">
        <h3>物流信息</h3>
        <p><strong>快递公司：</strong>{{ order.shippingCompany || '-' }}</p>
        <p><strong>快递单号：</strong>{{ order.trackingNo }}</p>
        <p v-if="order.shipTime"><strong>发货时间：</strong>{{ $formatDate(order.shipTime) }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const order = ref(null)
const addressObj = ref(null)

function statusText(s) {
  return ['待付款', '待发货', '待收货', '已完成', '已取消'][s] || '未知'
}

async function loadOrder() {
  loading.value = true
  try {
    const res = await request.get('/order/' + route.params.id)
    const data = res.data
    if (data?.items) {
      data.items.forEach(i => { i.reviewRating = 5; i.reviewContent = ''; i.reviewed = false })
    }
    order.value = data
    // 解析地址快照JSON
    if (data?.addressInfo) {
      try { addressObj.value = JSON.parse(data.addressInfo) } catch (e) { addressObj.value = null }
    }
  } finally {
    loading.value = false
  }
}

async function payOrder() {
  await ElMessageBox.confirm('确认支付 ¥' + order.value.totalAmount?.toFixed(2) + ' ？', '模拟支付')
  await request.put('/order/pay/' + order.value.id)
  ElMessage.success('支付成功')
  loadOrder()
}
async function confirmReceive() {
  await ElMessageBox.confirm('确认已收到货物？', '确认收货')
  await request.put('/order/receive/' + order.value.id)
  ElMessage.success('已确认收货')
  loadOrder()
}
async function cancelOrder() {
  await ElMessageBox.confirm('确定取消该订单？', '警告', { type: 'warning' })
  await request.put('/order/cancel/' + order.value.id)
  ElMessage.success('已取消')
  loadOrder()
}

async function submitReview(item) {
  if (!item.reviewContent) return ElMessage.warning('请输入评价内容')
  await request.post('/review/add', {
    productId: item.productId,
    orderId: order.value.id,
    rating: item.reviewRating,
    content: item.reviewContent
  })
  ElMessage.success('评价成功')
  item.reviewed = true
}

onMounted(() => loadOrder())
</script>

<style scoped>
.container { max-width: 1000px; margin: 0 auto; padding: 20px; }
.status-card {
  display: flex; justify-content: space-between; align-items: center;
  padding: 24px 32px; border-radius: 12px; margin-bottom: 16px; color: #fff;
  background: linear-gradient(135deg, #1a56db, #2563eb);
}
.status-card.status-0 { background: linear-gradient(135deg, #d97706, #f59e0b); }
.status-card.status-3 { background: linear-gradient(135deg, #059669, #0d9488); }
.status-card.status-4 { background: linear-gradient(135deg, #64748b, #94a3b8); }
.status-info h3 { font-size: 22px; margin-bottom: 4px; }
.status-info p { font-size: 13px; opacity: 0.9; }
.section { background: #fff; border-radius: 12px; padding: 24px; margin-bottom: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.section h3 { font-size: 16px; color: #1a365d; margin-bottom: 12px; }
.order-items { border: 1px solid #f1f5f9; border-radius: 8px; overflow: hidden; }
.order-item { display: flex; align-items: center; gap: 16px; padding: 12px 16px; border-bottom: 1px solid #f1f5f9; }
.order-item:last-child { border-bottom: none; }
.item-img { width: 64px; height: 64px; border-radius: 6px; object-fit: cover; cursor: pointer; background: #f1f5f9; }
.item-info { flex: 1; }
.item-info h4 { font-size: 14px; color: #1e293b; }
.item-price, .item-qty { font-size: 14px; color: #64748b; }
.item-total { font-size: 16px; color: #dc2626; font-weight: 600; width: 100px; text-align: right; }
.order-summary { margin-top: 16px; padding-top: 16px; border-top: 1px solid #f1f5f9; }
.summary-row { display: flex; justify-content: flex-end; gap: 24px; font-size: 14px; color: #64748b; margin-bottom: 8px; }
.summary-row.total { font-size: 16px; color: #1e293b; }
.summary-row.total strong { font-size: 20px; color: #dc2626; }
.review-form { margin-bottom: 20px; padding: 16px; background: #f8fafc; border-radius: 8px; }
.review-product { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.item-img-sm { width: 40px; height: 40px; border-radius: 4px; object-fit: cover; }
.review-fields { display: flex; flex-direction: column; gap: 8px; }
</style>
