<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="药品名称">
          <el-input v-model="searchForm.medicineName" placeholder="请输入药品名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <!-- 表格 -->
    <el-table :data="tableData" stripe border>
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="medicineName" label="药品名称" />
      <el-table-column prop="stock" label="当前库存" />
      <el-table-column prop="stockWarning" label="库存预警值" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag v-if="row.stock <= (row.stockWarning || 0)" type="danger">库存不足</el-tag>
          <el-tag v-else type="success">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="120">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEditStock(row)">编辑库存</el-button>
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
    <!-- 编辑库存弹窗 -->
    <el-dialog v-model="dialogVisible" title="编辑库存" width="450px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="药品名称">
          <el-input :model-value="form.medicineName" disabled />
        </el-form-item>
        <el-form-item label="当前库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存预警值" prop="stockWarning">
          <el-input-number v-model="form.stockWarning" :min="0" style="width: 100%" />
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
import { ElMessage } from 'element-plus'
import { medicineApi } from '../../api/index'
import { formatDate } from '../../utils/time'

// 搜索表单
const searchForm = reactive({
  medicineName: ''
})

// 表格数据
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 弹窗相关
const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null,
  medicineName: '',
  stock: 0,
  stockWarning: 10
})

const rules = {
  stock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }],
  stockWarning: [{ required: true, message: '请输入库存预警值', trigger: 'blur' }]
}

/** 加载药品库存列表 */
async function loadData() {
  const res = await medicineApi.getList({
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    ...searchForm
  })
  if (res.data) {
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  }
}

/** 重置搜索 */
function resetSearch() {
  searchForm.medicineName = ''
  pageNum.value = 1
  loadData()
}

/** 打开编辑库存弹窗 */
function handleEditStock(row) {
  form.id = row.id
  form.medicineName = row.medicineName
  form.stock = row.stock
  form.stockWarning = row.stockWarning || 10
  dialogVisible.value = true
}

/** 提交库存修改 */
async function handleSubmit() {
  await formRef.value.validate()
  await medicineApi.update({
    id: form.id,
    stock: form.stock,
    stockWarning: form.stockWarning
  })
  ElMessage.success('库存修改成功')
  dialogVisible.value = false
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}
.search-area {
  margin-bottom: 16px;
}
.pagination-area {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
