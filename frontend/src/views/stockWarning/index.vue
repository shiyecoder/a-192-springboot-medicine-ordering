<!-- 库存预警页面 -->
<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="预警状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 180px">
            <el-option label="预警中" :value="0" />
            <el-option label="已补货" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="primary" @click="handleAdd">新增预警</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" stripe border>
      <el-table-column prop="medicineName" label="药品名称" show-overflow-tooltip />
      <el-table-column prop="currentStock" label="当前库存" />
      <el-table-column prop="warningThreshold" label="预警阈值" />
      <el-table-column label="预警状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'danger' : 'success'">{{ row.status === 0 ? '预警中' : '已补货' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="120">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该预警？" @confirm="handleDelete(row.id)">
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="药品名称" prop="medicineName">
          <el-input v-model="form.medicineName" placeholder="请输入药品名称" />
        </el-form-item>
        <el-form-item label="当前库存" prop="currentStock">
          <el-input-number v-model="form.currentStock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预警阈值" prop="warningThreshold">
          <el-input-number v-model="form.warningThreshold" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预警状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="预警中" :value="0" />
            <el-option label="已补货" :value="1" />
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
import { ref, reactive, onMounted } from 'vue'
import { stockWarningApi } from '../../api'
import { formatDate } from '../../utils/time'
import { ElMessage } from 'element-plus'

/* 搜索相关 */
const searchForm = reactive({ status: null })
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

/* 弹窗相关 */
const dialogVisible = ref(false)
const dialogTitle = ref('新增预警')
const formRef = ref(null)
const form = reactive({
  id: null,
  medicineName: '',
  currentStock: 0,
  warningThreshold: 10,
  status: 0
})

const rules = {
  medicineName: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
  currentStock: [{ required: true, message: '请输入当前库存', trigger: 'blur' }],
  warningThreshold: [{ required: true, message: '请输入预警阈值', trigger: 'blur' }]
}

/** 加载预警列表 */
async function loadData() {
  try {
    const res = await stockWarningApi.getList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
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

/** 重置表单 */
function resetForm() {
  form.id = null
  form.medicineName = ''
  form.currentStock = 0
  form.warningThreshold = 10
  form.status = 0
}

/** 新增预警 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增预警'
  dialogVisible.value = true
}

/** 编辑预警 */
function handleEdit(row) {
  resetForm()
  Object.assign(form, {
    id: row.id,
    medicineName: row.medicineName,
    currentStock: row.currentStock,
    warningThreshold: row.warningThreshold,
    status: row.status
  })
  dialogTitle.value = '编辑预警'
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    if (form.id) {
      await stockWarningApi.update(form)
      ElMessage.success('修改成功')
    } else {
      await stockWarningApi.save(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) { /* 接口异常静默处理 */ }
}

/** 删除预警 */
async function handleDelete(id) {
  try {
    await stockWarningApi.delete(id)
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
