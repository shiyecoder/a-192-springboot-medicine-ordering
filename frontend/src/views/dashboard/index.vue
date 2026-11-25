<!-- 首页仪表盘 - 根据角色动态展示不同首页 -->
<template>
  <component :is="dashboardComponent" />
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '../../store'
import AdminDashboard from './admin.vue'
import MerchantDashboard from './merchant.vue'
import PurchaserDashboard from './purchaser.vue'
import ConsumerDashboard from './consumer.vue'

const userStore = useUserStore()

const dashboardComponent = computed(() => {
  const roleKey = userStore.userInfo.roleKey
  switch (roleKey) {
    case 'admin': return AdminDashboard
    case 'merchant': return MerchantDashboard
    case 'purchaser': return PurchaserDashboard
    case 'consumer': return ConsumerDashboard
    default: return ConsumerDashboard
  }
})
</script>
