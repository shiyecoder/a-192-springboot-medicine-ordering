<!-- 消费者前台布局 - 顶部导航栏 -->
<template>
  <div class="consumer-layout">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-inner">
        <div class="nav-left">
          <div class="nav-logo" @click="$router.push('/dashboard')">
            <svg viewBox="0 0 40 40" fill="none" class="logo-svg"><rect x="4" y="16" width="32" height="8" rx="2" fill="#2563eb"/><rect x="16" y="4" width="8" height="32" rx="2" fill="#2563eb"/></svg>
            <span class="logo-title">药品订购平台</span>
          </div>
          <nav class="nav-menus">
            <router-link
              v-for="menu in menus"
              :key="menu.id"
              :to="menu.path"
              class="nav-link"
              :class="{ active: $route.path === menu.path }"
              v-show="menu.visible !== 0"
            >
              <el-icon><component :is="menu.icon || 'Document'" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </router-link>
          </nav>
        </div>
        <div class="nav-right">
          <el-badge :value="cartCount" :hidden="cartCount === 0" :max="99" class="cart-badge">
            <router-link to="/cart" class="nav-icon-btn" title="购物车">
              <el-icon :size="20"><ShoppingCart /></el-icon>
            </router-link>
          </el-badge>
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-area">
              <el-avatar :size="32" :src="avatarUrl">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
              <el-icon :size="12"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile"><el-icon><User /></el-icon>个人信息</el-dropdown-item>
                <el-dropdown-item command="order"><el-icon><Document /></el-icon>我的订单</el-dropdown-item>
                <el-dropdown-item command="address"><el-icon><Location /></el-icon>收货地址</el-dropdown-item>
                <el-dropdown-item command="logout" divided><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 内容区域 -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- 底部 -->
    <footer class="site-footer">
      <p>&copy; 2026 药品订购平台 &mdash; 安全购药 · 便捷到家</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store'
import { cartApi } from '../../api'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const cartCount = ref(0)

const menus = computed(() => (userStore.menus || []).filter(m => m.visible !== 0))

const avatarUrl = computed(() => {
  const avatar = userStore.userInfo.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `/api/file/${avatar}`
})

async function loadCartCount() {
  try {
    const res = await cartApi.getList()
    cartCount.value = (res.data || []).length
  } catch (e) { cartCount.value = 0 }
}

function handleCommand(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  } else if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'order') {
    router.push('/order')
  } else if (cmd === 'address') {
    router.push('/address')
  }
}

onMounted(async () => {
  if (userStore.isLoggedIn && userStore.menus.length === 0) {
    await userStore.fetchMenus()
  }
  loadCartCount()
})
</script>

<style scoped>
.consumer-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

/* ---- 顶部导航 ---- */
.top-nav {
  background: #fff;
  box-shadow: 0 1px 6px rgba(0,0,0,.08);
  position: sticky;
  top: 0;
  z-index: 100;
}
.nav-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}
.nav-left {
  display: flex;
  align-items: center;
  gap: 36px;
}
.nav-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex-shrink: 0;
}
.logo-svg { width: 28px; height: 28px; }
.logo-title {
  font-size: 17px;
  font-weight: 700;
  color: #1a1a2e;
  letter-spacing: .5px;
}
.nav-menus {
  display: flex;
  align-items: center;
  gap: 4px;
}
.nav-link {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  border-radius: 6px;
  font-size: 14px;
  color: #4a5568;
  text-decoration: none;
  transition: all .2s;
  white-space: nowrap;
}
.nav-link:hover { color: #2563eb; background: #eff6ff; }
.nav-link.active { color: #2563eb; background: #eff6ff; font-weight: 600; }

/* ---- 右侧 ---- */
.nav-right {
  display: flex;
  align-items: center;
  gap: 20px;
}
.nav-icon-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  color: #4a5568;
  transition: all .2s;
}
.nav-icon-btn:hover { color: #2563eb; background: #eff6ff; }
.cart-badge :deep(.el-badge__content) { font-size: 10px; }
.user-area {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background .2s;
}
.user-area:hover { background: #f5f7fa; }
.user-name { font-size: 14px; color: #333; }

/* ---- 内容区 ---- */
.main-content {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 20px 24px;
}

/* ---- 底部 ---- */
.site-footer {
  text-align: center;
  padding: 20px;
  color: #a0aec0;
  font-size: 13px;
  border-top: 1px solid #e8ecf1;
  background: #fff;
}
</style>
