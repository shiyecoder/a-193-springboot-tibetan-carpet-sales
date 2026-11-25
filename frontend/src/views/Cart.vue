<template>
  <!-- 购物车页面 -->
  <div class="cart-page">
    <div class="container">
      <h2 class="page-title">我的购物车</h2>
      <div v-if="cartList.length" class="cart-content">
        <div class="cart-list">
          <div class="cart-header">
            <el-checkbox v-model="isAllChecked" @change="toggleAll">全选</el-checkbox>
            <span class="col-product">商品信息</span>
            <span class="col-price">单价</span>
            <span class="col-quantity">数量</span>
            <span class="col-total">小计</span>
            <span class="col-action">操作</span>
          </div>
          <div class="cart-item" v-for="item in cartList" :key="item.id">
            <el-checkbox v-model="item.checked" @change="calcTotal" />
            <div class="col-product" @click="$router.push('/product/' + item.productId)">
              <img :src="item.productImage || '/placeholder.png'" class="cart-img" />
              <div class="product-text">
                <h4>{{ item.productName }}</h4>
              </div>
            </div>
            <span class="col-price">¥{{ item.productPrice?.toFixed(2) }}</span>
            <div class="col-quantity">
              <el-input-number v-model="item.quantity" :min="1" :max="99" size="small"
                               @change="updateQuantity(item)" />
            </div>
            <span class="col-total price-text">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</span>
            <span class="col-action">
              <el-button type="danger" link @click="removeItem(item.id)">删除</el-button>
            </span>
          </div>
        </div>
        <!-- 结算栏 -->
        <div class="cart-footer">
          <div class="footer-left">
            <el-checkbox v-model="isAllChecked" @change="toggleAll">全选</el-checkbox>
            <el-button link type="danger" @click="clearCart">清空购物车</el-button>
          </div>
          <div class="footer-right">
            <span>已选 <strong>{{ checkedCount }}</strong> 件商品</span>
            <span class="total-price">合计：<strong>¥{{ totalPrice.toFixed(2) }}</strong></span>
            <el-button type="danger" size="large" :disabled="checkedCount === 0"
                       @click="checkout">去结算</el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="购物车是空的" :image-size="160">
        <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const cartList = ref([])

const isAllChecked = computed({
  get: () => cartList.value.length > 0 && cartList.value.every(i => i.checked),
  set: () => {}
})
const checkedCount = computed(() => cartList.value.filter(i => i.checked).reduce((s, i) => s + i.quantity, 0))
const totalPrice = computed(() => cartList.value.filter(i => i.checked).reduce((s, i) => s + i.productPrice * i.quantity, 0))

function toggleAll(val) {
  cartList.value.forEach(i => i.checked = val)
}
function calcTotal() { /* computed 自动计算 */ }

async function loadCart() {
  const res = await request.get('/cart/list')
  cartList.value = (res.data || []).map(i => ({ ...i, checked: true }))
}

async function updateQuantity(item) {
  await request.put('/cart/update', { id: item.id, quantity: item.quantity })
}

async function removeItem(id) {
  await ElMessageBox.confirm('确定删除该商品？', '提示', { type: 'warning' })
  await request.delete('/cart/' + id)
  ElMessage.success('已删除')
  loadCart()
}

async function clearCart() {
  await ElMessageBox.confirm('确定清空购物车？', '提示', { type: 'warning' })
  await request.delete('/cart/clear')
  ElMessage.success('已清空')
  cartList.value = []
}

async function checkout() {
  const items = cartList.value.filter(i => i.checked)
  if (!items.length) return ElMessage.warning('请选择商品')
  // 存储选中的商品id到sessionStorage，跳转到订单确认
  sessionStorage.setItem('checkoutItems', JSON.stringify(items.map(i => i.id)))
  router.push('/order/confirm')
}

onMounted(() => loadCart())
</script>

<style scoped>
.container { max-width: 1200px; margin: 0 auto; padding: 20px; }
.page-title { font-size: 22px; color: #1a365d; margin-bottom: 20px; }
.cart-content { background: #fff; border-radius: 12px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.cart-header {
  display: flex; align-items: center; padding: 14px 20px; background: #f8fafc;
  font-size: 13px; color: #64748b; gap: 12px;
}
.cart-item {
  display: flex; align-items: center; padding: 16px 20px; border-bottom: 1px solid #f1f5f9; gap: 12px;
}
.col-product { flex: 1; display: flex; align-items: center; gap: 12px; cursor: pointer; }
.cart-img { width: 80px; height: 80px; border-radius: 8px; object-fit: cover; background: #f1f5f9; }
.product-text h4 { font-size: 14px; color: #1e293b; margin-bottom: 4px; }
.product-text p { font-size: 12px; color: #94a3b8; }
.col-price { width: 100px; text-align: center; font-size: 14px; color: #334155; }
.col-quantity { width: 130px; text-align: center; }
.col-total { width: 100px; text-align: center; }
.price-text { font-size: 16px; color: #dc2626; font-weight: 600; }
.col-action { width: 80px; text-align: center; }
.cart-footer {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16px 20px; background: #f8fafc;
}
.footer-left { display: flex; align-items: center; gap: 16px; }
.footer-right { display: flex; align-items: center; gap: 20px; }
.total-price strong { font-size: 20px; color: #dc2626; }
</style>
