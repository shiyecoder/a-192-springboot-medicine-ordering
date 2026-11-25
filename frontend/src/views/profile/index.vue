<!-- 个人信息管理页面 - 修改信息、密码、上传头像 -->
<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 左侧：头像和基本信息 -->
      <el-col :span="8">
        <div class="profile-card">
          <div class="avatar-section">
            <el-upload
              class="avatar-uploader"
              :action="uploadUrl"
              :headers="headers"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              accept="image/*"
            >
              <el-avatar :size="100" :src="avatarUrl">
                <el-icon :size="40"><UserFilled /></el-icon>
              </el-avatar>
              <div class="avatar-overlay">
                <el-icon><Camera /></el-icon>
                <span>更换头像</span>
              </div>
            </el-upload>
          </div>
          <h3 class="profile-name">{{ userStore.userInfo.realName || userStore.userInfo.username }}</h3>
          <p class="profile-role">{{ userStore.userInfo.roleName }}</p>
        </div>
      </el-col>

      <!-- 右侧：信息编辑 -->
      <el-col :span="16">
        <el-tabs v-model="activeTab" class="profile-tabs">
          <!-- 基本信息 -->
          <el-tab-pane label="基本信息" name="info">
            <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="100px" style="max-width: 500px">
              <el-form-item label="用户名">
                <el-input :value="userStore.userInfo.username" disabled />
              </el-form-item>
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="infoForm.realName" placeholder="请输入真实姓名" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleUpdateInfo">保存修改</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <!-- 修改密码 -->
          <el-tab-pane label="修改密码" name="password">
            <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleUpdatePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '../../store'
import { userApi } from '../../api'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const activeTab = ref('info')
const infoFormRef = ref(null)
const pwdFormRef = ref(null)

const uploadUrl = '/api/file/upload'
const headers = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

const avatarUrl = computed(() => {
  const avatar = userStore.userInfo.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `/api/file/${avatar}`
})

// 基本信息表单
const infoForm = reactive({
  realName: '',
  phone: '',
  email: ''
})

const infoRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}

// 密码表单
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }]
}

/** 头像上传成功 */
async function handleAvatarSuccess(response) {
  if (response.code === 200) {
    await userApi.updateAvatar({ avatar: response.data })
    userStore.updateUserInfo({ avatar: response.data })
    ElMessage.success('头像更新成功')
  }
}

/** 保存个人信息 */
async function handleUpdateInfo() {
  const valid = await infoFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await userApi.update({ id: userStore.userInfo.id, ...infoForm })
    userStore.updateUserInfo(infoForm)
    ElMessage.success('信息更新成功')
  } catch (e) {}
}

/** 修改密码 */
async function handleUpdatePassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await userApi.updatePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  } catch (e) {}
}

onMounted(() => {
  infoForm.realName = userStore.userInfo.realName || ''
  infoForm.phone = userStore.userInfo.phone || ''
  infoForm.email = userStore.userInfo.email || ''
})
</script>

<style scoped>
.profile-page { padding: 0; }
.profile-card {
  background: #fff; border-radius: 8px; padding: 30px 20px;
  text-align: center; box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.avatar-section {
  position: relative; display: inline-block; cursor: pointer;
}
.avatar-uploader :deep(.el-upload) {
  position: relative; border-radius: 50%; overflow: hidden;
}
.avatar-overlay {
  position: absolute; top: 0; left: 0; width: 100px; height: 100px;
  background: rgba(0,0,0,0.5); border-radius: 50%;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  color: #fff; font-size: 12px; opacity: 0; transition: opacity 0.3s;
}
.avatar-section:hover .avatar-overlay { opacity: 1; }
.profile-name { margin-top: 16px; font-size: 18px; color: #001529; }
.profile-role { margin-top: 6px; font-size: 14px; color: #8c8c8c; }
.profile-tabs {
  background: #fff; border-radius: 8px; padding: 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
</style>
