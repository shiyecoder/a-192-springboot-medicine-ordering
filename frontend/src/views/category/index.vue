<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="分类名称">
          <el-input v-model="searchForm.categoryName" placeholder="请输入分类名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="primary" @click="handleAdd">新增</el-button>
        </el-form-item>
      </el-form>
    </div>
    <!-- 表格 -->
    <el-table :data="tableData" stripe border>
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="categoryName" label="分类名称" />
      <el-table-column label="父级分类">
        <template #default="{ row }">
          {{ getParentName(row.parentId) }}
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="150">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该分类吗？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link>删除</el-button>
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
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="父级分类" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择父级分类（无则留空）" clearable style="width: 100%">
            <el-option label="顶级分类" :value="0" />
            <el-option v-for="item in allCategories" :key="item.id" :label="item.categoryName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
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
import { categoryApi } from '../../api/index'
import { formatDate } from '../../utils/time'

// 搜索表单
const searchForm = reactive({
  categoryName: ''
})

// 表格数据
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 全部分类（用于父级选择和名称映射）
const allCategories = ref([])
const categoryMap = ref({})

// 弹窗相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const formRef = ref(null)
const form = reactive({
  id: null,
  categoryName: '',
  parentId: 0,
  sortOrder: 0,
  status: 1
})

const rules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

/** 获取父级分类名称 */
function getParentName(parentId) {
  if (!parentId || parentId === 0) return '无'
  return categoryMap.value[parentId] || '-'
}

/** 将树形分类扁平化 */
function flattenCategories(categories) {
  const result = []
  categories.forEach(item => {
    result.push(item)
    if (item.children && item.children.length > 0) {
      result.push(...flattenCategories(item.children))
    }
  })
  return result
}

/** 加载分类列表 */
async function loadData() {
  const res = await categoryApi.getList({
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    ...searchForm
  })
  if (res.data) {
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  }
}

/** 加载全部分类 */
async function loadAllCategories() {
  const res = await categoryApi.getAll()
  if (res.data) {
    const flat = flattenCategories(res.data)
    allCategories.value = flat
    const map = {}
    flat.forEach(item => { map[item.id] = item.categoryName })
    categoryMap.value = map
  }
}

/** 重置搜索 */
function resetSearch() {
  searchForm.categoryName = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单 */
function resetForm() {
  form.id = null
  form.categoryName = ''
  form.parentId = 0
  form.sortOrder = 0
  form.status = 1
}

/** 新增分类 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增分类'
  dialogVisible.value = true
}

/** 编辑分类 */
function handleEdit(row) {
  resetForm()
  Object.assign(form, {
    id: row.id,
    categoryName: row.categoryName,
    parentId: row.parentId || 0,
    sortOrder: row.sortOrder,
    status: row.status
  })
  dialogTitle.value = '编辑分类'
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) {
    await categoryApi.update(form)
    ElMessage.success('修改成功')
  } else {
    await categoryApi.save(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
  loadAllCategories()
}

/** 删除分类 */
async function handleDelete(id) {
  await categoryApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
  loadAllCategories()
}

onMounted(() => {
  loadData()
  loadAllCategories()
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
