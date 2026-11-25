<!-- 布局包装器 - 根据角色自动选择布局 -->
<template>
  <component :is="layoutComponent" />
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '../../store'
import AdminLayout from './index.vue'
import ConsumerLayout from './consumer.vue'

const userStore = useUserStore()

const layoutComponent = computed(() => {
  return userStore.userInfo.roleKey === 'consumer' ? ConsumerLayout : AdminLayout
})
</script>
