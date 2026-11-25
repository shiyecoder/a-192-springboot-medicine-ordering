<!-- 商家资质信息页面 -->
<template>
  <div class="page-container">
    <div class="audit-status" v-if="info.id">
      <el-alert
        :title="auditStatusText"
        :type="auditStatusType"
        :closable="false"
        show-icon
      />
      <p v-if="info.auditRemark" style="margin-top: 8px; color: #8c8c8c">审核备注：{{ info.auditRemark }}</p>
    </div>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width: 600px; margin-top: 20px">
      <el-form-item label="企业名称" prop="companyName">
        <el-input v-model="form.companyName" placeholder="请输入企业名称" />
      </el-form-item>
      <el-form-item label="营业执照号" prop="licenseNo">
        <el-input v-model="form.licenseNo" placeholder="请输入营业执照号" />
      </el-form-item>
      <el-form-item label="营业执照" prop="licenseImage">
        <ImageUpload v-model="form.licenseImage" />
      </el-form-item>
      <el-form-item label="法人代表" prop="legalPerson">
        <el-input v-model="form.legalPerson" placeholder="请输入法人代表" />
      </el-form-item>
      <el-form-item label="企业地址" prop="address">
        <el-input v-model="form.address" placeholder="请输入企业地址" />
      </el-form-item>
      <el-form-item label="联系电话" prop="contactPhone">
        <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSave">保存信息</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { merchantApi } from '../../api'
import { ElMessage } from 'element-plus'
import ImageUpload from '../../components/ImageUpload.vue'

const formRef = ref(null)
const info = ref({})

const form = reactive({
  companyName: '',
  licenseNo: '',
  licenseImage: '',
  legalPerson: '',
  address: '',
  contactPhone: ''
})

const rules = {
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  licenseNo: [{ required: true, message: '请输入营业执照号', trigger: 'blur' }],
  legalPerson: [{ required: true, message: '请输入法人代表', trigger: 'blur' }]
}

const auditStatusText = computed(() => {
  const map = { 0: '资质审核中，请耐心等待', 1: '资质审核已通过', 2: '资质审核未通过，请修改后重新提交' }
  return map[info.value.auditStatus] || '未提交资质信息'
})

const auditStatusType = computed(() => {
  const map = { 0: 'warning', 1: 'success', 2: 'error' }
  return map[info.value.auditStatus] || 'info'
})

/** 加载商家信息 */
async function loadInfo() {
  try {
    const res = await merchantApi.getInfo()
    if (res.data) {
      info.value = res.data
      Object.keys(form).forEach(key => {
        if (res.data[key] !== undefined) form[key] = res.data[key] || ''
      })
    }
  } catch (e) {}
}

/** 保存商家信息 */
async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await merchantApi.save({ ...form, id: info.value.id })
    ElMessage.success('保存成功')
    loadInfo()
  } catch (e) {}
}

onMounted(() => loadInfo())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.audit-status { margin-bottom: 16px; }
</style>
