<template>
  <!-- 商品管理 -->
  <div class="manage-page">
    <div class="page-header">
      <h2>商品管理</h2>
      <el-button type="primary" @click="openDialog()">添加商品</el-button>
    </div>
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="商品名称" clearable style="width: 200px"
                @keyup.enter="search" @clear="search" />
      <el-select v-model="query.categoryId" placeholder="分类" clearable style="width: 140px" @change="search">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="query.origin" placeholder="产地" clearable style="width: 120px" @change="search">
        <el-option v-for="o in ['西藏','青海','甘肃','四川','新疆']" :key="o" :label="o" :value="o" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="主图" width="80">
        <template #default="{ row }">
          <el-image :src="row.coverImage" style="width: 50px; height: 50px; border-radius: 6px;" fit="cover" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="分类" min-width="100" />
      <el-table-column label="价格" min-width="100">
        <template #default="{ row }">¥{{ row.price?.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" min-width="80" />
      <el-table-column prop="sales" label="销量" min-width="80" />
      <el-table-column prop="origin" label="产地" min-width="80" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'"
                     @click="toggleStatus(row)">{{ row.status === 1 ? '下架' : '上架' }}</el-button>
          <el-button link type="danger" @click="deleteProduct(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-box">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
                     :total="total" v-model:current-page="query.pageNum"
                     v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
                     @current-change="loadData" @size-change="search" />
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editForm.id ? '编辑商品' : '添加商品'" width="700px" top="5vh">
      <el-form ref="formRef" :model="editForm" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name"><el-input v-model="editForm.name" /></el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="editForm.categoryId" style="width: 100%;">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="价格" prop="price"><el-input-number v-model="editForm.price" :min="0" :precision="2" style="width: 100%;" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存" prop="stock"><el-input-number v-model="editForm.stock" :min="0" style="width: 100%;" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="产地"><el-input v-model="editForm.origin" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="材质"><el-input v-model="editForm.material" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="图案"><el-input v-model="editForm.pattern" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="主图">
          <ImageUpload v-model="editForm.coverImage" />
          <el-button type="warning" size="small" style="margin-top: 8px;" @click="openAiDialog">
            <el-icon><MagicStick /></el-icon> AI生成主图
          </el-button>
        </el-form-item>
        <el-form-item label="描述"><el-input v-model="editForm.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProduct">保存</el-button>
      </template>
    </el-dialog>

    <!-- AI 生成主图弹窗 -->
    <el-dialog v-model="aiVisible" title="AI生成藏毯主图" width="560px">
      <el-form :model="aiForm" label-width="80px">
        <el-form-item label="描述">
          <el-input v-model="aiForm.prompt" type="textarea" :rows="4"
                    placeholder="例如：藏式吉祥八宝纹样，红底金线，正方形高清主图" />
        </el-form-item>
        <el-form-item label="风格">
          <el-select v-model="aiForm.style" style="width: 100%;">
            <el-option label="藏式传统" value="藏式传统" />
            <el-option label="现代简约" value="现代简约" />
            <el-option label="复古经典" value="复古经典" />
            <el-option label="民族风" value="民族风" />
          </el-select>
        </el-form-item>
        <el-form-item label="尺寸">
          <el-select v-model="aiForm.size" style="width: 100%;">
            <el-option label="正方形 1024×1024" value="1024*1024" />
            <el-option label="横版 1280×720" value="1280*720" />
            <el-option label="竖版 720×1280" value="720*1280" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="aiResultUrl" label="效果">
          <el-image :src="aiResultUrl" style="width: 100%; max-height: 320px;" fit="contain" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="aiVisible = false">关闭</el-button>
        <el-button type="primary" :loading="aiLoading" @click="generateAi">
          {{ aiResultUrl ? '重新生成' : '开始生成' }}
        </el-button>
        <el-button v-if="aiResultUrl" type="success" @click="useAiImage">使用此图</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'
import request from '../../utils/request'
import ImageUpload from '../../components/ImageUpload.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categories = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', categoryId: '', origin: '' })
const editForm = reactive({ id: null, name: '', categoryId: '', price: 0, stock: 0, origin: '', material: '', pattern: '', coverImage: '', description: '', status: 1 })

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

function search() { query.pageNum = 1; loadData() }
function resetQuery() { query.keyword = ''; query.categoryId = ''; query.origin = ''; search() }

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/product/list', { params: query })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function openDialog(row) {
  if (row) { Object.assign(editForm, { ...row }) }
  else { Object.assign(editForm, { id: null, name: '', categoryId: '', price: 0, stock: 0, origin: '', material: '', pattern: '', coverImage: '', description: '', status: 1 }) }
  dialogVisible.value = true
}

async function saveProduct() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (editForm.id) { await request.put('/product/update', editForm) }
  else { await request.post('/product/add', editForm) }
  ElMessage.success('保存成功'); dialogVisible.value = false; loadData()
}

async function toggleStatus(row) {
  const s = row.status === 1 ? 0 : 1
  await request.put('/product/update', { id: row.id, status: s })
  ElMessage.success(s === 1 ? '已上架' : '已下架'); loadData()
}

async function deleteProduct(row) {
  await ElMessageBox.confirm('确定删除该商品？', '警告', { type: 'warning' })
  await request.delete('/product/' + row.id)
  ElMessage.success('已删除'); loadData()
}

// ===== AI 生成主图 =====
const aiVisible = ref(false)
const aiLoading = ref(false)
const aiResultUrl = ref('')
const aiForm = reactive({ prompt: '', style: '藏式传统', size: '1024*1024' })

async function openAiDialog() {
  try {
    const status = await request.get('/ai/status')
    if (!status.data?.enabled) {
      ElMessage.warning(status.data?.message || '未配置百炼 API Key')
      return
    }
  } catch (e) {
    ElMessage.warning('AI 服务暂不可用')
    return
  }
  aiResultUrl.value = ''
  aiVisible.value = true
}

async function generateAi() {
  if (!aiForm.prompt?.trim()) { ElMessage.warning('请输入描述'); return }
  aiLoading.value = true
  try {
    const res = await request.post('/ai/bailian/generate-carpet', {
      prompt: aiForm.prompt, style: aiForm.style, size: aiForm.size
    })
    if (res.data?.imageUrl) {
      aiResultUrl.value = res.data.imageUrl
      ElMessage.success('生成成功')
    } else {
      ElMessage.error('生成失败')
    }
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '生成失败')
  } finally { aiLoading.value = false }
}

function useAiImage() {
  if (aiResultUrl.value) {
    editForm.coverImage = aiResultUrl.value
    ElMessage.success('已应用为主图')
    aiVisible.value = false
  }
}

onMounted(async () => {
  const res = await request.get('/category/list')
  categories.value = res.data || []
  loadData()
})
</script>

<style scoped>
.manage-page { background: #fff; border-radius: 12px; padding: 24px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h2 { font-size: 18px; color: #1a365d; }
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-box { display: flex; justify-content: center; padding: 20px 0 0; }
</style>
