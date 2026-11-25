<template>
  <!-- 图片上传组件 -->
  <div class="image-upload">
    <el-upload
      :action="uploadUrl"
      :show-file-list="false"
      :on-success="handleSuccess"
      :before-upload="beforeUpload"
      accept="image/*"
    >
      <div v-if="modelValue" class="image-preview">
        <img :src="previewSrc" alt="预览" />
        <div class="image-mask">
          <el-icon @click.stop="handleRemove"><Delete /></el-icon>
          <el-icon><Upload /></el-icon>
        </div>
      </div>
      <div v-else class="image-placeholder">
        <el-icon :size="28"><Plus /></el-icon>
        <span>上传图片</span>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

// 上传地址
const uploadUrl = '/api/file/upload'

// 图片预览地址
const previewSrc = computed(() => {
  if (!props.modelValue) return ''
  if (props.modelValue.startsWith('http')) return props.modelValue
  return props.modelValue
})

// 上传前校验
function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB!')
    return false
  }
  return true
}

// 上传成功回调
function handleSuccess(response) {
  if (response.code === 200) {
    emit('update:modelValue', response.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

// 删除图片
function handleRemove() {
  emit('update:modelValue', '')
}
</script>

<style scoped>
.image-upload { display: inline-block; }
.image-preview {
  width: 120px; height: 120px; border-radius: 8px; overflow: hidden;
  position: relative; border: 1px solid #ddd;
}
.image-preview img { width: 100%; height: 100%; object-fit: cover; }
.image-mask {
  position: absolute; inset: 0; background: rgba(0,0,0,0.5);
  display: flex; align-items: center; justify-content: center; gap: 12px;
  opacity: 0; transition: opacity 0.3s; cursor: pointer;
}
.image-mask .el-icon { color: #fff; font-size: 20px; }
.image-preview:hover .image-mask { opacity: 1; }
.image-placeholder {
  width: 120px; height: 120px; border: 2px dashed #ccc; border-radius: 8px;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  color: #999; cursor: pointer; transition: border-color 0.3s;
}
.image-placeholder:hover { border-color: #1a56db; color: #1a56db; }
.image-placeholder span { font-size: 12px; margin-top: 4px; }
</style>
