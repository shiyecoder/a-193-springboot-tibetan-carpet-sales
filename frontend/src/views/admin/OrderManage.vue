<template>
  <!-- 订单管理 -->
  <div class="manage-page">
    <div class="page-header"><h2>订单管理</h2></div>
    <div class="search-bar">
      <el-input v-model="query.orderNo" placeholder="订单号" clearable style="width: 200px"
                @keyup.enter="search" @clear="search" />
      <el-select v-model="query.status" placeholder="订单状态" clearable style="width: 130px" @change="search">
        <el-option label="待付款" :value="0" />
        <el-option label="待发货" :value="1" />
        <el-option label="待收货" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip />
      <el-table-column prop="username" label="下单用户" min-width="100" />
      <el-table-column prop="merchantName" label="所属商家" min-width="100" />
      <el-table-column label="金额" min-width="100">
        <template #default="{ row }">¥{{ row.totalAmount?.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="状态" min-width="90">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" min-width="160">
        <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="viewDetail(row)">详情</el-button>
          <el-button v-if="row.status === 1" link type="success" @click="shipOrder(row)">发货</el-button>
          <el-button link type="danger" @click="deleteOrder(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-box">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
                     :total="total" v-model:current-page="query.pageNum"
                     v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
                     @current-change="loadData" @size-change="search" />
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="650px">
      <div v-if="currentOrder">
        <p><strong>订单号：</strong>{{ currentOrder.orderNo }}</p>
        <p><strong>用户：</strong>{{ currentOrder.username }}</p>
        <p><strong>状态：</strong>{{ statusText(currentOrder.status) }}</p>
        <p><strong>下单时间：</strong>{{ $formatDate(currentOrder.createTime) }}</p>
        <p v-if="currentOrder.trackingNo"><strong>快递公司：</strong>{{ currentOrder.shippingCompany || '-' }}</p>
        <p v-if="currentOrder.trackingNo"><strong>快递单号：</strong>{{ currentOrder.trackingNo }}</p>
        <p v-if="currentOrder.shipTime"><strong>发货时间：</strong>{{ $formatDate(currentOrder.shipTime) }}</p>
        <p><strong>备注：</strong>{{ currentOrder.remark || '无' }}</p>
        <el-divider />
        <h4 style="margin-bottom: 8px;">商品列表</h4>
        <el-table :data="currentOrder.items || []" size="small">
          <el-table-column prop="productName" label="商品" min-width="180" />
          <el-table-column label="单价" min-width="100">
            <template #default="{ row }">¥{{ row.price?.toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" min-width="80" />
          <el-table-column label="小计" min-width="100">
            <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
          </el-table-column>
        </el-table>
        <p style="text-align: right; margin-top: 12px; font-size: 16px;">
          合计：<strong style="color: #dc2626;">¥{{ currentOrder.totalAmount?.toFixed(2) }}</strong>
        </p>
      </div>
    </el-dialog>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipVisible" title="订单发货" width="460px">
      <el-form :model="shipForm" label-width="90px">
        <el-form-item label="订单号">
          <span>{{ shipForm.orderNo }}</span>
        </el-form-item>
        <el-form-item label="快递公司">
          <el-select v-model="shipForm.shippingCompany" placeholder="请选择" style="width: 100%;">
            <el-option label="顺丰速运" value="顺丰速运" />
            <el-option label="中通快递" value="中通快递" />
            <el-option label="圆通速递" value="圆通速递" />
            <el-option label="韵达快递" value="韵达快递" />
            <el-option label="申通快递" value="申通快递" />
            <el-option label="京东物流" value="京东物流" />
            <el-option label="邮政EMS" value="邮政EMS" />
          </el-select>
        </el-form-item>
        <el-form-item label="快递单号" required>
          <el-input v-model="shipForm.trackingNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmShip">确认发货</el-button>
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
const detailVisible = ref(false)
const currentOrder = ref(null)
const shipVisible = ref(false)
const shipForm = reactive({ id: null, orderNo: '', shippingCompany: '顺丰速运', trackingNo: '' })
const query = reactive({ pageNum: 1, pageSize: 10, orderNo: '', status: '' })

function statusText(s) { return ['待付款','待发货','待收货','已完成','已取消'][s] || '未知' }
function statusType(s) { return ['warning','info','primary','success','danger'][s] || 'info' }

function search() { query.pageNum = 1; loadData() }
function resetQuery() { query.orderNo = ''; query.status = ''; search() }

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/order/list', { params: query })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

async function viewDetail(row) {
  const res = await request.get('/order/' + row.id)
  currentOrder.value = res.data
  detailVisible.value = true
}

async function shipOrder(row) {
  shipForm.id = row.id
  shipForm.orderNo = row.orderNo
  shipForm.shippingCompany = '顺丰速运'
  shipForm.trackingNo = ''
  shipVisible.value = true
}

async function confirmShip() {
  if (!shipForm.trackingNo?.trim()) {
    ElMessage.warning('请填写快递单号')
    return
  }
  await request.put('/order/ship/' + shipForm.id, {
    shippingCompany: shipForm.shippingCompany,
    trackingNo: shipForm.trackingNo.trim()
  })
  ElMessage.success('已发货')
  shipVisible.value = false
  loadData()
}

async function deleteOrder(row) {
  await ElMessageBox.confirm('确定删除该订单？', '警告', { type: 'warning' })
  await request.delete('/order/' + row.id)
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
