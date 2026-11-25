<!-- 售后反馈页面 -->
<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="反馈类型">
          <el-select v-model="searchForm.type" placeholder="全部类型" clearable style="width: 180px">
            <el-option label="退换货" :value="1" />
            <el-option label="投诉" :value="2" />
            <el-option label="建议" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 180px">
            <el-option label="待审核" :value="0" />
            <el-option label="待处理" :value="1" />
            <el-option label="处理中" :value="2" />
            <el-option label="已处理" :value="3" />
            <el-option label="审核驳回" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="primary" v-if="isConsumer" @click="handleAdd">提交反馈</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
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
      <el-table-column prop="replyContent" label="回复内容" show-overflow-tooltip />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="statusTagMap[row.status]">{{ statusTextMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="提交时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="120">
        <template #default="{ row }">
          <el-button link type="primary" v-if="canReply && (row.status === 1 || row.status === 2)" @click="handleReply(row)">回复</el-button>
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)" v-if="isConsumer">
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

    <!-- 提交反馈弹窗 -->
    <el-dialog v-model="addVisible" title="提交反馈" width="550px" destroy-on-close>
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="90px">
        <el-form-item label="反馈标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入反馈标题" />
        </el-form-item>
        <el-form-item label="反馈类型" prop="type">
          <el-select v-model="addForm.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="退换货" :value="1" />
            <el-option label="投诉" :value="2" />
            <el-option label="建议" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联订单" prop="orderId">
          <el-select v-model="addForm.orderId" placeholder="请选择关联订单（选填）" clearable filterable style="width: 100%">
            <el-option v-for="o in myOrders" :key="o.id" :label="o.orderNo" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="反馈内容" prop="content">
          <el-input v-model="addForm.content" type="textarea" :rows="4" placeholder="请输入反馈内容" />
        </el-form-item>
        <el-form-item label="图片凭证">
          <ImageUpload v-model="addForm.image" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAdd">提交</el-button>
      </template>
    </el-dialog>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyVisible" title="回复反馈" width="500px">
      <div style="margin-bottom: 16px; padding: 12px; background: #f5f5f5; border-radius: 6px">
        <h4>{{ currentItem.title }}</h4>
        <p style="margin-top: 8px; color: #595959">{{ currentItem.content }}</p>
        <el-image
          v-if="currentItem.image"
          :src="currentItem.image.startsWith('http') ? currentItem.image : `/api/file/${currentItem.image}`"
          style="width: 80px; height: 80px; margin-top: 8px"
          fit="cover"
          :preview-src-list="[currentItem.image.startsWith('http') ? currentItem.image : `/api/file/${currentItem.image}`]"
          preview-teleported
        />
      </div>
      <el-form label-width="80px">
        <el-form-item label="处理状态">
          <el-select v-model="replyStatus" style="width: 100%">
            <el-option label="处理中" :value="2" />
            <el-option label="已处理" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="回复内容">
          <el-input v-model="replyContentText" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReply">提交回复</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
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
        <el-descriptions-item label="处理状态">{{ statusTextMap[currentItem.status] }}</el-descriptions-item>
        <el-descriptions-item label="回复内容">{{ currentItem.replyContent || '暂无回复' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { feedbackApi, orderApi } from '../../api'
import { useUserStore } from '../../store'
import { formatTime, formatDate } from '../../utils/time'
import { ElMessage } from 'element-plus'
import ImageUpload from '../../components/ImageUpload.vue'

const userStore = useUserStore()
const roleKey = userStore.userInfo.roleKey

/* 角色判断 */
const isConsumer = computed(() => roleKey === 'consumer')
const isAdmin = computed(() => roleKey === 'admin')
const canReply = computed(() => roleKey === 'admin' || roleKey === 'merchant')

/* 类型/状态映射 */
const typeTextMap = { 1: '退换货', 2: '投诉', 3: '建议' }
const typeTagMap = { 1: 'danger', 2: 'warning', 3: '' }
const statusTextMap = { 0: '待审核', 1: '待处理', 2: '处理中', 3: '已处理', 4: '审核驳回' }
const statusTagMap = { 0: 'warning', 1: 'primary', 2: '', 3: 'success', 4: 'danger' }

/* 搜索相关 */
const searchForm = reactive({ type: null, status: null })
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

/* 提交反馈弹窗 */
const addVisible = ref(false)
const addFormRef = ref(null)
const addForm = reactive({ title: '', type: null, orderId: null, content: '', image: '' })
const myOrders = ref([])
const addRules = {
  title: [{ required: true, message: '请输入反馈标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择反馈类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入反馈内容', trigger: 'blur' }]
}

/* 回复弹窗 */
const replyVisible = ref(false)
const replyContentText = ref('')
const replyStatus = ref(3)
const currentItem = ref({})

/* 详情弹窗 */
const detailVisible = ref(false)

/** 加载反馈列表 */
async function loadData() {
  try {
    const res = await feedbackApi.getList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { /* 接口异常静默处理 */ }
}

/** 重置搜索条件 */
function resetSearch() {
  searchForm.type = null
  searchForm.status = null
  pageNum.value = 1
  loadData()
}

/** 加载当前用户的订单列表 */
async function loadMyOrders() {
  try {
    const res = await orderApi.getList({ pageNum: 1, pageSize: 200 })
    myOrders.value = res.data.list || []
  } catch (e) {}
}

/** 打开提交反馈弹窗 */
function handleAdd() {
  addForm.title = ''
  addForm.type = null
  addForm.orderId = null
  addForm.content = ''
  addForm.image = ''
  loadMyOrders()
  addVisible.value = true
}

/** 提交反馈 */
async function confirmAdd() {
  const valid = await addFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await feedbackApi.save(addForm)
    ElMessage.success('提交成功')
    addVisible.value = false
    loadData()
  } catch (e) { /* 接口异常静默处理 */ }
}

/** 打开回复弹窗 */
function handleReply(row) {
  currentItem.value = row
  replyContentText.value = ''
  replyStatus.value = 3
  replyVisible.value = true
}

/** 提交回复 */
async function confirmReply() {
  if (!replyContentText.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    await feedbackApi.reply({ id: currentItem.value.id, replyContent: replyContentText.value, status: replyStatus.value })
    ElMessage.success('回复成功')
    replyVisible.value = false
    loadData()
  } catch (e) { /* 接口异常静默处理 */ }
}

/** 查看详情 */
function handleDetail(row) {
  currentItem.value = row
  detailVisible.value = true
}

/** 删除反馈 */
async function handleDelete(id) {
  try {
    await feedbackApi.delete(id)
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
