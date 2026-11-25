<!-- 用户登录页面 -->
<template>
  <div class="pg">
    <div class="pg-left">
      <div class="brand">
        <div class="brand-icon">
          <svg viewBox="0 0 40 40" fill="none"><rect x="4" y="16" width="32" height="8" rx="2" fill="#fff"/><rect x="16" y="4" width="8" height="32" rx="2" fill="#fff"/></svg>
        </div>
        <h1>药品订购管理平台</h1>
        <p>面向药店、诊所及个人消费者的一站式药品采购与管理解决方案</p>
        <div class="features">
          <div class="feat"><span class="dot"></span>药品信息实时查询与在线订购</div>
          <div class="feat"><span class="dot"></span>多角色协同管理，流程高效透明</div>
          <div class="feat"><span class="dot"></span>库存预警与经营数据智能分析</div>
        </div>
      </div>
    </div>
    <div class="pg-right">
      <div class="form-wrap">
        <h2>账号登录</h2>
        <el-form ref="formRef" :model="form" :rules="rules" size="large" hide-required-asterisk>
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleLogin" class="submit-btn">登 录</el-button>
          </el-form-item>
        </el-form>
        <div class="extra">还没有账号？<router-link to="/register">立即注册</router-link></div>
      </div>
      <p class="copy">&copy; 2026 药品订购管理平台</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store'
import { userApi } from '../../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await userApi.login(form)
    const { token, user } = res.data
    userStore.setLoginInfo(token, user)
    await userStore.fetchMenus()
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) { /* 拦截器处理 */ } finally { loading.value = false }
}
</script>

<style scoped>
.pg { display: flex; height: 100vh; min-height: 560px; }

/* ---- 左侧品牌区 ---- */
.pg-left {
  flex: 1; position: relative; display: flex; align-items: center; justify-content: center;
  background: url('/login-bg.jpg') center/cover no-repeat;
  min-width: 0;
}
.pg-left::before {
  content: ''; position: absolute; inset: 0;
  background: linear-gradient(135deg, rgba(10,46,80,.82) 0%, rgba(20,78,130,.72) 100%);
}
.brand { position: relative; z-index: 1; color: #fff; padding: 0 60px; max-width: 520px; }
.brand-icon { width: 52px; height: 52px; background: rgba(255,255,255,.15); border-radius: 14px; display: flex; align-items: center; justify-content: center; margin-bottom: 28px; }
.brand-icon svg { width: 30px; height: 30px; }
.brand h1 { font-size: 30px; font-weight: 700; letter-spacing: 1px; margin-bottom: 14px; line-height: 1.3; }
.brand > p { font-size: 15px; line-height: 1.7; opacity: .78; margin-bottom: 36px; }
.features { display: flex; flex-direction: column; gap: 14px; }
.feat { font-size: 14px; opacity: .85; display: flex; align-items: center; gap: 10px; }
.dot { width: 6px; height: 6px; border-radius: 50%; background: #4fc08d; flex-shrink: 0; }

/* ---- 右侧表单区 ---- */
.pg-right {
  width: 440px; flex-shrink: 0; background: #fff;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 40px;
}
.form-wrap { width: 100%; max-width: 340px; }
.form-wrap h2 { font-size: 22px; font-weight: 600; color: #1a1a2e; margin-bottom: 32px; }
.form-wrap :deep(.el-input__wrapper) { border-radius: 6px; box-shadow: 0 0 0 1px #dcdfe6 inset; padding: 2px 12px; }
.form-wrap :deep(.el-input__wrapper:hover) { box-shadow: 0 0 0 1px #a0aec0 inset; }
.form-wrap :deep(.el-input__wrapper.is-focus) { box-shadow: 0 0 0 1px #3b82f6 inset; }
.form-wrap :deep(.el-form-item) { margin-bottom: 22px; }
.submit-btn {
  width: 100%; height: 44px; font-size: 15px; font-weight: 500; letter-spacing: 4px;
  border-radius: 6px; background: #2563eb; border-color: #2563eb;
}
.submit-btn:hover { background: #3b82f6; border-color: #3b82f6; }
.extra { text-align: center; font-size: 13px; color: #8c8c8c; margin-top: 8px; }
.extra a { color: #2563eb; text-decoration: none; font-weight: 500; }
.extra a:hover { text-decoration: underline; }
.copy { position: absolute; bottom: 24px; font-size: 12px; color: #b0b0b0; }

/* ---- 小屏适配 ---- */
@media (max-width: 860px) {
  .pg-left { display: none; }
  .pg-right { width: 100%; }
}
</style>
