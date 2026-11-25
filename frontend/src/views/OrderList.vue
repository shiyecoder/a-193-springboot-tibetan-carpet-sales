<template>
  <!-- 我的订单页面 -->
  <div class="order-list-page">
    <div class="container">
      <h2 class="page-title">我的订单</h2>
      <!-- 状态标签 -->
      <el-tabs v-model="activeStatus" @tab-change="loadOrders">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待付款" name="0" />
        <el-tab-pane label="待发货" name="1" />
        <el-tab-pane label="待收货" name="2" />
        <el-tab-pane label="已完成" name="3" />
      </el-tabs>
      <!-- 订单列表 -->
      <div class="order-list" v-loading="loading">
        <div class="order-card" v-for="order in orderList" :key="order.id">
          <div class="order-header">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-time">{{ $formatDate(order.createTime) }}</span>
            <el-tag :type="statusTagType(order.status)" size="small">{{ statusText(order.status) }}</el-tag>
          </div>
          <div class="order-body" @click="$router.push('/order/' + order.id)">
            <div class="order-item" v-for="item in order.items" :key="item.id">
              <img :src="item.productImage || '/placeholder.png'" class="item-img" />
              <div class="item-info">
                <h4>{{ item.productName }}</h4>
                <p>¥{{ item.price?.toFixed(2) }} x {{ item.quantity }}</p>
              </div>
            </div>
          </div>
          <div class="order-footer">
            <span class="order-total">共 {{ order.items?.length || 0 }} 件商品，
              合计：<strong>¥{{ order.totalAmount?.toFixed(2) }}</strong>
            </span>
            <div class="order-actions">
              <el-button v-if="order.status === 0" type="primary" size="small" @click="payOrder(order)">去付款</el-button>
              <el-button v-if="order.status === 2" type="success" size="small" @click="confirmReceive(order)">确认收货</el-button>
              <el-button v-if="order.status === 0" size="small" @click="cancelOrder(order)">取消订单</el-button>
              <el-button v-if="order.status === 3" size="small" @click="$router.push('/order/' + order.id)">去评价</el-button>
            </div>
          </div>
        </div>
        <el-empty v-if="!loading && orderList.length === 0" description="暂无订单" />
      </div>
      <!-- 分页 -->
      <div class="pagination-box">
        <el-pagination background layout="total, prev, pager, next"
                       :total="total" :page-size="pageSize"
                       v-model:current-page="pageNum" @current-change="loadOrders" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const activeStatus = ref('')

function statusText(s) {
  return ['待付款', '待发货', '待收货', '已完成', '已取消'][s] || '未知'
}
function statusTagType(s) {
  return ['warning', 'info', 'primary', 'success', 'danger'][s] || 'info'
}

async function loadOrders() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (activeStatus.value !== '') params.status = activeStatus.value
    const res = await request.get('/order/my', { params })
    orderList.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function payOrder(order) {
  await ElMessageBox.confirm('确认支付 ¥' + order.totalAmount?.toFixed(2) + ' ？', '模拟支付')
  await request.put('/order/pay/' + order.id)
  ElMessage.success('支付成功')
  loadOrders()
}

async function confirmReceive(order) {
  await ElMessageBox.confirm('确认已收到货物？', '确认收货')
  await request.put('/order/receive/' + order.id)
  ElMessage.success('已确认收货')
  loadOrders()
}

async function cancelOrder(order) {
  await ElMessageBox.confirm('确定取消该订单？', '警告', { type: 'warning' })
  await request.put('/order/cancel/' + order.id)
  ElMessage.success('已取消')
  loadOrders()
}

onMounted(() => loadOrders())
</script>

<style scoped>
.container { max-width: 1000px; margin: 0 auto; padding: 20px; }
.page-title { font-size: 22px; color: #1a365d; margin-bottom: 16px; }
.order-card { background: #fff; border-radius: 12px; overflow: hidden; margin-bottom: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.order-header { display: flex; align-items: center; gap: 16px; padding: 12px 20px; background: #f8fafc; font-size: 13px; color: #64748b; }
.order-no { font-weight: 500; color: #334155; }
.order-time { flex: 1; }
.order-body { padding: 16px 20px; cursor: pointer; }
.order-item { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.order-item:last-child { margin-bottom: 0; }
.item-img { width: 64px; height: 64px; border-radius: 6px; object-fit: cover; background: #f1f5f9; }
.item-info h4 { font-size: 14px; color: #1e293b; }
.item-info p { font-size: 13px; color: #64748b; }
.order-footer { display: flex; justify-content: space-between; align-items: center; padding: 12px 20px; border-top: 1px solid #f1f5f9; }
.order-total { font-size: 14px; color: #64748b; }
.order-total strong { font-size: 18px; color: #dc2626; }
.order-actions { display: flex; gap: 8px; }
.pagination-box { display: flex; justify-content: center; padding: 24px 0; }
</style>
