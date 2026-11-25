<!-- 评价审核页面 -->
<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 180px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="未通过" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" stripe border>
      <el-table-column prop="username" label="评价人" />
      <el-table-column prop="medicineName" label="药品名称" show-overflow-tooltip />
      <el-table-column label="评分">
        <template #default="{ row }">
          <el-rate v-model="row.rating" disabled />
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
      <el-table-column label="图片">
        <template #default="{ row }">
          <el-image
            v-if="row.image"
            :src="row.image.startsWith('http') ? row.image : `/api/file/${row.image}`"
            style="width: 50px; height: 50px"
            fit="cover"
            :preview-src-list="[row.image.startsWith('http') ? row.image : `/api/file/${row.image}`]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="审核状态">
        <template #default="{ row }">
          <el-tag :type="statusTagMap[row.status]">{{ statusTextMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="评价时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="150">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <template v-if="isAdmin && row.status === 0">
            <el-popconfirm title="确定通过该评价？" @confirm="handleAudit(row.id, 1)">
              <template #reference>
                <el-button link type="primary">通过</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm title="确定驳回该评价？" @confirm="handleAudit(row.id, 2)">
              <template #reference>
                <el-button link type="danger">驳回</el-button>
              </template>
            </el-popconfirm>
          </template>
          <el-popconfirm title="确定删除该评价？" @confirm="handleDelete(row.id)" v-if="isAdmin">
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-area">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="评价详情" width="550px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="评价人">{{ currentItem.username }}</el-descriptions-item>
        <el-descriptions-item label="药品名称">{{ currentItem.medicineName }}</el-descriptions-item>
        <el-descriptions-item label="评分">
          <el-rate v-model="currentItem.rating" disabled />
        </el-descriptions-item>
        <el-descriptions-item label="评价内容">{{ currentItem.content }}</el-descriptions-item>
        <el-descriptions-item label="图片">
          <el-image
            v-if="currentItem.image"
            :src="currentItem.image.startsWith('http') ? currentItem.image : `/api/file/${currentItem.image}`"
            style="width: 120px; height: 120px"
            fit="cover"
            :preview-src-list="[currentItem.image.startsWith('http') ? currentItem.image : `/api/file/${currentItem.image}`]"
            preview-teleported
          />
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="statusTagMap[currentItem.status]">{{ statusTextMap[currentItem.status] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="评价时间">{{ formatTime(currentItem.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { reviewApi } from '../../api'
import { useUserStore } from '../../store'
import { formatTime, formatDate } from '../../utils/time'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const roleKey = userStore.userInfo.roleKey

/* 角色判断 */
const isAdmin = computed(() => roleKey === 'admin')

/* 状态映射 */
const statusTextMap = { 0: '待审核', 1: '已通过', 2: '未通过' }
const statusTagMap = { 0: 'warning', 1: 'success', 2: 'danger' }

/* 搜索相关 */
const searchForm = reactive({ status: null })
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

/* 详情弹窗 */
const detailVisible = ref(false)
const currentItem = ref({})

/** 加载评价列表 */
async function loadData() {
  try {
    const res = await reviewApi.getList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { /* 接口异常静默处理 */ }
}

/** 重置搜索条件 */
function resetSearch() {
  searchForm.status = null
  pageNum.value = 1
  loadData()
}

/** 查看详情 */
function handleDetail(row) {
  currentItem.value = { ...row }
  detailVisible.value = true
}

/** 审核评价 */
async function handleAudit(id, status) {
  try {
    await reviewApi.audit({ id, status })
    ElMessage.success(status === 1 ? '审核通过' : '已驳回')
    loadData()
  } catch (e) { /* 接口异常静默处理 */ }
}

/** 删除评价 */
async function handleDelete(id) {
  try {
    await reviewApi.delete(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) { /* 接口异常静默处理 */ }
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-area { margin-bottom: 16px; }
.pagination-area { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
