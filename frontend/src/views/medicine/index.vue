<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="药品名称">
          <el-input v-model="searchForm.medicineName" placeholder="请输入药品名称" clearable />
        </el-form-item>
        <el-form-item label="药品分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable style="width: 180px">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.categoryName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="待审核" :value="0" />
            <el-option label="已上架" :value="1" />
            <el-option label="已下架" :value="2" />
            <el-option label="审核不通过" :value="3" />
          </el-select>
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
      <el-table-column prop="medicineName" label="药品名称" />
      <el-table-column prop="categoryName" label="分类" />
      <el-table-column label="零售价">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="批发价">
        <template #default="{ row }">¥{{ row.wholesalePrice }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0">待审核</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">已上架</el-tag>
          <el-tag v-else-if="row.status === 2" type="info">已下架</el-tag>
          <el-tag v-else-if="row.status === 3" type="danger">审核不通过</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sales" label="销量" />
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="150">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该药品吗？" @confirm="handleDelete(row.id)">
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="药品名称" prop="medicineName">
          <el-input v-model="form.medicineName" placeholder="请输入药品名称" />
        </el-form-item>
        <el-form-item label="药品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.categoryName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="药品图片" prop="image">
          <ImageUpload v-model="form.image" />
        </el-form-item>
        <el-form-item label="零售价" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" :step="0.1" />
        </el-form-item>
        <el-form-item label="批发价" prop="wholesalePrice">
          <el-input-number v-model="form.wholesalePrice" :min="0" :precision="2" :step="0.1" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="库存预警" prop="stockWarning">
          <el-input-number v-model="form.stockWarning" :min="0" />
        </el-form-item>
        <el-form-item label="规格" prop="specification">
          <el-input v-model="form.specification" placeholder="请输入规格" />
        </el-form-item>
        <el-form-item label="生产厂家" prop="manufacturer">
          <el-input v-model="form.manufacturer" placeholder="请输入生产厂家" />
        </el-form-item>
        <el-form-item label="功效" prop="efficacy">
          <el-input v-model="form.efficacy" placeholder="请输入功效" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" placeholder="请输入单位（如：盒、瓶、支）" />
        </el-form-item>
        <el-form-item label="批准文号" prop="approvalNumber">
          <el-input v-model="form.approvalNumber" placeholder="请输入批准文号" />
        </el-form-item>
        <el-form-item label="药品描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入药品描述" :rows="3" />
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
import { medicineApi, categoryApi } from '../../api/index'
import { formatDate } from '../../utils/time'
import ImageUpload from '../../components/ImageUpload.vue'

// 搜索表单
const searchForm = reactive({
  medicineName: '',
  categoryId: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 分类列表
const categoryList = ref([])

// 弹窗相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增药品')
const formRef = ref(null)
const form = reactive({
  id: null,
  medicineName: '',
  categoryId: '',
  image: '',
  price: 0,
  wholesalePrice: 0,
  stock: 0,
  stockWarning: 10,
  specification: '',
  manufacturer: '',
  description: '',
  efficacy: '',
  unit: '',
  approvalNumber: ''
})

const rules = {
  medicineName: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择药品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入零售价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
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

/** 加载药品列表 */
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

/** 加载分类列表 */
async function loadCategories() {
  const res = await categoryApi.getAll()
  if (res.data) {
    categoryList.value = flattenCategories(res.data)
  }
}

/** 重置搜索 */
function resetSearch() {
  searchForm.medicineName = ''
  searchForm.categoryId = ''
  searchForm.status = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单 */
function resetForm() {
  form.id = null
  form.medicineName = ''
  form.categoryId = ''
  form.image = ''
  form.price = 0
  form.wholesalePrice = 0
  form.stock = 0
  form.stockWarning = 10
  form.specification = ''
  form.manufacturer = ''
  form.description = ''
  form.efficacy = ''
  form.unit = ''
  form.approvalNumber = ''
}

/** 新增药品 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增药品'
  dialogVisible.value = true
}

/** 编辑药品 */
function handleEdit(row) {
  resetForm()
  Object.assign(form, {
    id: row.id,
    medicineName: row.medicineName,
    categoryId: row.categoryId,
    image: row.image,
    price: row.price,
    wholesalePrice: row.wholesalePrice,
    stock: row.stock,
    stockWarning: row.stockWarning,
    specification: row.specification,
    manufacturer: row.manufacturer,
    description: row.description,
    efficacy: row.efficacy,
    unit: row.unit,
    approvalNumber: row.approvalNumber
  })
  dialogTitle.value = '编辑药品'
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) {
    await medicineApi.update(form)
    ElMessage.success('修改成功')
  } else {
    await medicineApi.save(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

/** 删除药品 */
async function handleDelete(id) {
  await medicineApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => {
  loadData()
  loadCategories()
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
