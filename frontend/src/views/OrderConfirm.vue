<template>
  <!-- 订单确认页 -->
  <div class="order-confirm-page">
    <div class="container">
      <h2 class="page-title">确认订单</h2>
      <!-- 收货地址 -->
      <div class="section">
        <h3>收货地址</h3>
        <div class="address-list" v-if="addressList.length">
          <div class="address-item" v-for="a in addressList" :key="a.id"
               :class="{ selected: selectedAddressId === a.id }" @click="selectedAddressId = a.id">
            <div class="address-info">
              <span class="name">{{ a.name }}</span>
              <span class="phone">{{ a.phone }}</span>
              <el-tag size="small" v-if="a.isDefault === 1">默认</el-tag>
            </div>
            <p>{{ a.province }}{{ a.city }}{{ a.district }}{{ a.detail }}</p>
          </div>
        </div>
        <el-button type="primary" link @click="showAddressDialog = true">+ 添加新地址</el-button>
      </div>
      <!-- 商品清单 -->
      <div class="section">
        <h3>商品清单</h3>
        <div class="order-items">
          <div class="order-item" v-for="item in checkoutItems" :key="item.id">
            <img :src="item.productImage || '/placeholder.png'" class="item-img" />
            <div class="item-info">
              <h4>{{ item.productName }}</h4>
            </div>
            <span class="item-price">¥{{ item.productPrice?.toFixed(2) }}</span>
            <span class="item-qty">x{{ item.quantity }}</span>
            <span class="item-total">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</span>
          </div>
        </div>
      </div>
      <!-- 备注 -->
      <div class="section">
        <h3>订单备注</h3>
        <el-input v-model="remark" type="textarea" :rows="2" placeholder="选填：填写备注信息" maxlength="200" />
      </div>
      <!-- 结算 -->
      <div class="checkout-bar">
        <div class="checkout-info">
          共 <strong>{{ totalQuantity }}</strong> 件商品，
          合计：<strong class="total-price">¥{{ totalAmount.toFixed(2) }}</strong>
        </div>
        <el-button type="danger" size="large" :loading="submitting" @click="submitOrder">提交订单</el-button>
      </div>
    </div>

    <!-- 添加地址对话框 -->
    <el-dialog v-model="showAddressDialog" title="添加收货地址" width="500px">
      <el-form ref="addrFormRef" :model="addrForm" :rules="addrRules" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="addrForm.name" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="addrForm.phone" />
        </el-form-item>
        <el-form-item label="省份" prop="province">
          <el-input v-model="addrForm.province" />
        </el-form-item>
        <el-form-item label="城市" prop="city">
          <el-input v-model="addrForm.city" />
        </el-form-item>
        <el-form-item label="区县" prop="district">
          <el-input v-model="addrForm.district" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="addrForm.detail" type="textarea" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addrForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddressDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const checkoutItems = ref([])
const addressList = ref([])
const selectedAddressId = ref(null)
const remark = ref('')
const submitting = ref(false)
const showAddressDialog = ref(false)
const addrFormRef = ref(null)

const addrForm = reactive({
  name: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0
})
const addrRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const totalQuantity = computed(() => checkoutItems.value.reduce((s, i) => s + i.quantity, 0))
const totalAmount = computed(() => checkoutItems.value.reduce((s, i) => s + i.productPrice * i.quantity, 0))

async function loadAddresses() {
  const res = await request.get('/address/list')
  addressList.value = res.data || []
  const def = addressList.value.find(a => a.isDefault === 1)
  if (def) selectedAddressId.value = def.id
  else if (addressList.value.length) selectedAddressId.value = addressList.value[0].id
}

async function saveAddress() {
  const valid = await addrFormRef.value.validate().catch(() => false)
  if (!valid) return
  await request.post('/address/add', addrForm)
  ElMessage.success('地址已保存')
  showAddressDialog.value = false
  loadAddresses()
}

async function submitOrder() {
  if (!selectedAddressId.value) return ElMessage.warning('请选择收货地址')
  submitting.value = true
  try {
    const productIds = checkoutItems.value.map(i => i.productId)
    const quantities = checkoutItems.value.map(i => i.quantity)
    const res = await request.post('/order/create', {
      addressId: selectedAddressId.value,
      remark: remark.value,
      productIds, quantities,
      cartItemIds: checkoutItems.value.map(i => i.id)
    })
    ElMessage.success('下单成功！')
    router.push('/orders')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  // 从sessionStorage获取选中的购物车项
  const ids = JSON.parse(sessionStorage.getItem('checkoutItems') || '[]')
  if (!ids.length) { router.push('/cart'); return }
  const res = await request.get('/cart/list')
  checkoutItems.value = (res.data || []).filter(i => ids.includes(i.id))
  if (!checkoutItems.value.length) { router.push('/cart'); return }
  loadAddresses()
})
</script>

<style scoped>
.container { max-width: 1000px; margin: 0 auto; padding: 20px; }
.page-title { font-size: 22px; color: #1a365d; margin-bottom: 24px; }
.section { background: #fff; border-radius: 12px; padding: 24px; margin-bottom: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.section h3 { font-size: 16px; color: #1a365d; margin-bottom: 16px; }
.address-list { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; margin-bottom: 12px; }
.address-item { padding: 12px 16px; border: 2px solid #e2e8f0; border-radius: 8px; cursor: pointer; }
.address-item.selected { border-color: #1a56db; background: #eff6ff; }
.address-info { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.address-info .name { font-weight: 600; color: #1e293b; }
.address-info .phone { color: #64748b; font-size: 13px; }
.address-item p { font-size: 13px; color: #64748b; }
.order-items { border: 1px solid #f1f5f9; border-radius: 8px; overflow: hidden; }
.order-item { display: flex; align-items: center; gap: 16px; padding: 12px 16px; border-bottom: 1px solid #f1f5f9; }
.order-item:last-child { border-bottom: none; }
.item-img { width: 60px; height: 60px; border-radius: 6px; object-fit: cover; background: #f1f5f9; }
.item-info { flex: 1; }
.item-info h4 { font-size: 14px; color: #1e293b; }
.item-info p { font-size: 12px; color: #94a3b8; }
.item-price { color: #334155; font-size: 14px; }
.item-qty { color: #94a3b8; font-size: 14px; }
.item-total { font-size: 16px; color: #dc2626; font-weight: 600; width: 100px; text-align: right; }
.checkout-bar {
  display: flex; justify-content: flex-end; align-items: center; gap: 24px;
  background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.total-price { font-size: 24px; color: #dc2626; }
</style>
