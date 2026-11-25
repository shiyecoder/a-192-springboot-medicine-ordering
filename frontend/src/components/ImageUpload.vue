<!-- 图片上传组件 - 用于所有需要图片上传的场景 -->
<template>
  <el-upload
    class="image-uploader"
    :action="uploadUrl"
    :headers="headers"
    :show-file-list="false"
    :on-success="handleSuccess"
    :before-upload="beforeUpload"
    accept="image/*"
  >
    <img v-if="imageUrl" :src="imageUrl" class="uploaded-image" />
    <el-icon v-else class="upload-icon"><Plus /></el-icon>
  </el-upload>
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
// 请求头携带Token
const headers = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))
// 图片预览地址
const imageUrl = computed(() => {
  if (!props.modelValue) return ''
  if (props.modelValue.startsWith('http')) return props.modelValue
  return `/api/file/${props.modelValue}`
})

/** 上传成功回调 */
function handleSuccess(response) {
  if (response.code === 200) {
    emit('update:modelValue', response.data)
  }
}

/** 上传前校验 */
function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB')
    return false
  }
  return true
}
</script>

<style scoped>
.image-uploader {
  width: 120px;
  height: 120px;
}
.image-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}
.image-uploader :deep(.el-upload):hover {
  border-color: #1890ff;
}
.uploaded-image {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
}
.upload-icon {
  font-size: 28px;
  color: #8c939d;
}
</style>
