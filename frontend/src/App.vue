<!-- 应用根组件 -->
<template>
  <router-view />
</template>

<script setup>
</script>

<style>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
html, body, #app {
  width: 100%;
  height: 100%;
  font-family: 'Microsoft YaHei', 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
}
/* Element Plus主题色覆盖 - 使用蓝色商业风格 */
:root {
  --el-color-primary: #1890ff;
  --el-color-primary-light-3: #4dabff;
  --el-color-primary-light-5: #7ec4ff;
  --el-color-primary-light-7: #b3dbff;
  --el-color-primary-light-8: #cce8ff;
  --el-color-primary-light-9: #e6f4ff;
  --el-color-primary-dark-2: #1272cc;
}
/* 搜索条件下拉框宽度 */
.el-select {
  width: 180px !important;
}
/* 表格表头不固定宽度 */
.el-table .el-table__header th {
  min-width: auto !important;
}
</style>
