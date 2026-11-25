<!-- 优惠活动管理页面 -->
<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="活动标题">
          <el-input v-model="searchForm.title" placeholder="请输入活动标题" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 180px">
            <el-option label="禁用" :value="0" />
            <el-option label="正常" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="primary" v-if="isAdmin" @click="handleAdd">新增活动</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" stripe border>
      <el-table-column prop="title" label="活动标题" show-overflow-tooltip />
      <el-table-column prop="description" label="活动描述" show-overflow-tooltip />
      <el-table-column label="折扣率">
        <template #default="{ row }">{{ row.discountRate }}折</template>
      </el-table-column>
      <el-table-column label="关联药品">
        <template #default="{ row }">
          <el-tag v-if="row.medicineName" size="small">{{ row.medicineName }}</el-tag>
          <el-tag v-else type="warning" size="small">全场通用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="开始时间">
        <template #default="{ row }">{{ formatDate(row.startTime) }}</template>
      </el-table-column>
      <el-table-column label="结束时间">
        <template #default="{ row }">{{ formatDate(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="statusTagMap[row.status]">{{ statusTextMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column v-if="isAdmin" label="操作" min-width="120">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该活动？" @confirm="handleDelete(row.id)">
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-form-item label="活动描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入活动描述" />
        </el-form-item>
        <el-form-item label="折扣率" prop="discountRate">
          <el-input-number v-model="form.discountRate" :min="0.1" :max="9.9" :precision="1" :step="0.5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="关联药品">
          <el-select v-model="form.medicineId" placeholder="不选则为全场通用" clearable filterable style="width: 100%">
            <el-option v-for="m in medicineOptions" :key="m.id" :label="m.medicineName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动时间" prop="dateRange">
          <el-date-picker
            v-model="form.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="禁用" :value="0" />
            <el-option label="正常" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { promotionApi, medicineApi } from '../../api'
import { useUserStore } from '../../store'
import { formatTime, formatDate } from '../../utils/time'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.userInfo.roleKey === 'admin')

/* 状态映射 */
const statusTextMap = { 0: '禁用', 1: '正常' }
const statusTagMap = { 0: 'danger', 1: 'success' }

/* 搜索相关 */
const searchForm = reactive({ title: '', status: null })
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

/* 弹窗相关 */
const dialogVisible = ref(false)
const dialogTitle = ref('新增活动')
const formRef = ref(null)
const medicineOptions = ref([])

const form = reactive({
  id: null,
  title: '',
  description: '',
  discountRate: 8.0,
  medicineId: null,
  dateRange: [],
  startTime: '',
  endTime: '',
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入活动描述', trigger: 'blur' }],
  discountRate: [{ required: true, message: '请输入折扣率', trigger: 'blur' }],
  dateRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }]
}

/** 加载活动列表 */
async function loadData() {
  try {
    const res = await promotionApi.getList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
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

/** 重置表单 */
function resetForm() {
  form.id = null
  form.title = ''
  form.description = ''
  form.discountRate = 8.0
  form.medicineId = null
  form.dateRange = []
  form.startTime = ''
  form.endTime = ''
  form.status = 1
}

/** 新增活动 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增活动'
  dialogVisible.value = true
}

/** 编辑活动 */
function handleEdit(row) {
  resetForm()
  Object.assign(form, {
    id: row.id,
    title: row.title,
    description: row.description,
    discountRate: row.discountRate,
    medicineId: row.medicineId || null,
    dateRange: row.startTime && row.endTime ? [row.startTime, row.endTime] : [],
    startTime: row.startTime,
    endTime: row.endTime,
    status: row.status
  })
  dialogTitle.value = '编辑活动'
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const submitData = { ...form }
  if (form.dateRange && form.dateRange.length === 2) {
    submitData.startTime = form.dateRange[0]
    submitData.endTime = form.dateRange[1]
  }
  delete submitData.dateRange
  try {
    if (form.id) {
      await promotionApi.update(submitData)
      ElMessage.success('修改成功')
    } else {
      await promotionApi.save(submitData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) { /* 接口异常静默处理 */ }
}

/** 删除活动 */
async function handleDelete(id) {
  try {
    await promotionApi.delete(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) { /* 接口异常静默处理 */ }
}

async function loadMedicines() {
  try {
    const res = await medicineApi.getOnSale({ pageNum: 1, pageSize: 1000 })
    medicineOptions.value = res.data.list || []
  } catch (e) {}
}

onMounted(() => {
  loadData()
  loadMedicines()
})
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-area { margin-bottom: 16px; }
.pagination-area { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
