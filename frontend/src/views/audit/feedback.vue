<!-- 售后反馈审核页面（管理员） -->
<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 180px">
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="处理中" :value="2" />
            <el-option label="已处理" :value="3" />
            <el-option label="审核驳回" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="反馈类型">
          <el-select v-model="searchForm.type" placeholder="全部类型" clearable style="width: 180px">
            <el-option label="退换货" :value="1" />
            <el-option label="投诉" :value="2" />
            <el-option label="建议" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="tableData" stripe border>
      <el-table-column prop="title" label="反馈标题" show-overflow-tooltip />
      <el-table-column label="反馈类型">
        <template #default="{ row }">
          <el-tag :type="typeTagMap[row.type]">{{ typeTextMap[row.type] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="反馈内容" show-overflow-tooltip />
      <el-table-column prop="orderNo" label="关联订单号" show-overflow-tooltip />
      <el-table-column prop="username" label="反馈人" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="statusTagMap[row.status]">{{ statusTextMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="提交时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <template v-if="row.status === 0">
            <el-popconfirm title="确定审核通过该反馈？" @confirm="handleAudit(row.id, 1)">
              <template #reference>
                <el-button link type="primary">通过</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm title="确定驳回该反馈？" @confirm="handleAudit(row.id, 4)">
              <template #reference>
                <el-button link type="danger">驳回</el-button>
              </template>
            </el-popconfirm>
          </template>
        </template>
      </el-table-column>
    </el-table>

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

    <el-dialog v-model="detailVisible" title="反馈详情" width="550px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="反馈标题">{{ currentItem.title }}</el-descriptions-item>
        <el-descriptions-item label="反馈类型">{{ typeTextMap[currentItem.type] }}</el-descriptions-item>
        <el-descriptions-item label="反馈内容">{{ currentItem.content }}</el-descriptions-item>
        <el-descriptions-item label="关联订单号">{{ currentItem.orderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="反馈人">{{ currentItem.username }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatTime(currentItem.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="图片凭证">
          <el-image
            v-if="currentItem.image"
            :src="currentItem.image.startsWith('http') ? currentItem.image : `/api/file/${currentItem.image}`"
            style="width: 80px; height: 80px"
            fit="cover"
            :preview-src-list="[currentItem.image.startsWith('http') ? currentItem.image : `/api/file/${currentItem.image}`]"
            preview-teleported
          />
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="statusTagMap[currentItem.status]">{{ statusTextMap[currentItem.status] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="回复内容">{{ currentItem.replyContent || '暂无回复' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { feedbackApi } from '../../api'
import { formatTime, formatDate } from '../../utils/time'
import { ElMessage } from 'element-plus'

const typeTextMap = { 1: '退换货', 2: '投诉', 3: '建议' }
const typeTagMap = { 1: 'danger', 2: 'warning', 3: '' }
const statusTextMap = { 0: '待审核', 1: '审核通过', 2: '处理中', 3: '已处理', 4: '审核驳回' }
const statusTagMap = { 0: 'warning', 1: 'primary', 2: '', 3: 'success', 4: 'danger' }

const searchForm = reactive({ status: null, type: null })
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const currentItem = ref({})

async function loadData() {
  try {
    const res = await feedbackApi.getList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {}
}

function resetSearch() {
  searchForm.status = null
  searchForm.type = null
  pageNum.value = 1
  loadData()
}

function handleDetail(row) {
  currentItem.value = row
  detailVisible.value = true
}

async function handleAudit(id, status) {
  try {
    await feedbackApi.audit({ id, status })
    ElMessage.success(status === 1 ? '审核通过' : '已驳回')
    loadData()
  } catch (e) {}
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-area { margin-bottom: 16px; }
.pagination-area { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
