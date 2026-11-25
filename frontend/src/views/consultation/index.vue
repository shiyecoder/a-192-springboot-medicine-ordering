<!-- 用药咨询页面 -->
<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="咨询标题">
          <el-input v-model="searchForm.title" placeholder="请输入标题" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="待审核" :value="0" />
            <el-option label="待回复" :value="1" />
            <el-option label="已回复" :value="2" />
            <el-option label="审核驳回" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="primary" v-if="isConsumer" @click="handleAdd">发起咨询</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" stripe border>
      <el-table-column prop="title" label="咨询标题" show-overflow-tooltip />
      <el-table-column prop="content" label="咨询内容" show-overflow-tooltip />
      <el-table-column prop="username" label="咨询人" />
      <el-table-column prop="replyContent" label="回复内容" show-overflow-tooltip />
      <el-table-column prop="replyUsername" label="回复人" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="statusTagMap[row.status]">{{ statusTextMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="咨询时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="120">
        <template #default="{ row }">
          <el-button link type="primary" v-if="canReply && row.status === 1" @click="handleReply(row)">回复</el-button>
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

    <!-- 发起咨询弹窗 -->
    <el-dialog v-model="addVisible" title="发起咨询" width="500px">
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入咨询标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="addForm.content" type="textarea" :rows="4" placeholder="请输入咨询内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAdd">提交</el-button>
      </template>
    </el-dialog>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyVisible" title="回复咨询" width="500px">
      <div style="margin-bottom: 16px; padding: 12px; background: #f5f5f5; border-radius: 6px">
        <h4>{{ currentItem.title }}</h4>
        <p style="margin-top: 8px; color: #595959">{{ currentItem.content }}</p>
      </div>
      <el-form label-width="80px">
        <el-form-item label="回复内容">
          <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReply">提交回复</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="咨询详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="咨询标题">{{ currentItem.title }}</el-descriptions-item>
        <el-descriptions-item label="咨询内容">{{ currentItem.content }}</el-descriptions-item>
        <el-descriptions-item label="咨询人">{{ currentItem.username }}</el-descriptions-item>
        <el-descriptions-item label="咨询时间">{{ formatTime(currentItem.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="回复内容">{{ currentItem.replyContent || '暂无回复' }}</el-descriptions-item>
        <el-descriptions-item label="回复人">{{ currentItem.replyUsername || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { consultationApi } from '../../api'
import { useUserStore } from '../../store'
import { formatTime, formatDate } from '../../utils/time'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const roleKey = userStore.userInfo.roleKey

/* 角色判断 */
const isConsumer = computed(() => roleKey === 'consumer')
const canReply = computed(() => roleKey === 'merchant' || roleKey === 'admin')

/* 状态映射 */
const statusTextMap = { 0: '待审核', 1: '待回复', 2: '已回复', 3: '审核驳回' }
const statusTagMap = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }

/* 搜索相关 */
const searchForm = reactive({ title: '', status: null })
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

/* 发起咨询弹窗 */
const addVisible = ref(false)
const addFormRef = ref(null)
const addForm = reactive({ title: '', content: '' })
const addRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

/* 回复弹窗 */
const replyVisible = ref(false)
const replyContent = ref('')
const currentItem = ref({})

/* 详情弹窗 */
const detailVisible = ref(false)

/** 加载咨询列表 */
async function loadData() {
  try {
    const res = await consultationApi.getList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { /* 接口异常静默处理 */ }
}

/** 重置搜索条件 */
function resetSearch() {
  searchForm.title = ''
  searchForm.status = null
  pageNum.value = 1
  loadData()
}

/** 打开发起咨询弹窗 */
function handleAdd() {
  addForm.title = ''
  addForm.content = ''
  addVisible.value = true
}

/** 提交咨询 */
async function confirmAdd() {
  const valid = await addFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await consultationApi.save(addForm)
    ElMessage.success('提交成功')
    addVisible.value = false
    loadData()
  } catch (e) { /* 接口异常静默处理 */ }
}

/** 打开回复弹窗 */
function handleReply(row) {
  currentItem.value = row
  replyContent.value = ''
  replyVisible.value = true
}

/** 提交回复 */
async function confirmReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    await consultationApi.reply({ id: currentItem.value.id, replyContent: replyContent.value })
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

/** 删除咨询 */
async function handleDelete(id) {
  try {
    await consultationApi.delete(id)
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
