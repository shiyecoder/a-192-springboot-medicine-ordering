<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="菜单名称">
          <el-input v-model="searchForm.menuName" placeholder="请输入菜单名称" clearable />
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
      <el-table-column prop="menuName" label="菜单名称" />
      <el-table-column prop="path" label="路由路径" />
      <el-table-column prop="component" label="组件路径" />
      <el-table-column prop="icon" label="图标" />
      <el-table-column prop="sortOrder" label="排序" />
      <el-table-column label="菜单类型">
        <template #default="{ row }">
          <el-tag v-if="row.menuType === 1">目录</el-tag>
          <el-tag v-else-if="row.menuType === 2" type="success">菜单</el-tag>
          <el-tag v-else-if="row.menuType === 3" type="info">按钮</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="是否可见">
        <template #default="{ row }">
          <el-tag :type="row.visible === 1 ? 'success' : 'info'">
            {{ row.visible === 1 ? '显示' : '隐藏' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该菜单吗？" @confirm="handleDelete(row.id)">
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="父级菜单" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择父级菜单（无则留空）" clearable style="width: 100%">
            <el-option label="顶级菜单" :value="0" />
            <el-option v-for="item in allMenus" :key="item.id" :label="item.menuName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio :value="1">目录</el-radio>
            <el-radio :value="2">菜单</el-radio>
            <el-radio :value="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="form.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="form.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="是否可见" prop="visible">
          <el-radio-group v-model="form.visible">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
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
import { menuApi } from '../../api/index'
import { formatDate } from '../../utils/time'

// 搜索表单
const searchForm = reactive({
  menuName: ''
})

// 表格数据
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 全部菜单（用于父级选择）
const allMenus = ref([])

// 弹窗相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const formRef = ref(null)
const form = reactive({
  id: null,
  menuName: '',
  parentId: 0,
  menuType: 2,
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  visible: 1,
  status: 1
})

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

/** 加载菜单列表（隐藏"菜单管理"行） */
async function loadData() {
  const res = await menuApi.getList({
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    ...searchForm
  })
  if (res.data) {
    const records = res.data.records || res.data.list || []
    tableData.value = records.filter(item => item.menuName !== '菜单管理')
    total.value = res.data.total || 0
  }
}

/** 加载全部菜单（用于父级下拉） */
async function loadAllMenus() {
  const res = await menuApi.getAll()
  if (res.data) {
    const flatMenus = flattenMenus(res.data)
    allMenus.value = flatMenus.filter(item => item.menuName !== '菜单管理')
  }
}

/** 将树形菜单扁平化 */
function flattenMenus(menus) {
  const result = []
  menus.forEach(item => {
    result.push(item)
    if (item.children && item.children.length > 0) {
      result.push(...flattenMenus(item.children))
    }
  })
  return result
}

/** 重置搜索 */
function resetSearch() {
  searchForm.menuName = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单 */
function resetForm() {
  form.id = null
  form.menuName = ''
  form.parentId = 0
  form.menuType = 2
  form.path = ''
  form.component = ''
  form.icon = ''
  form.sortOrder = 0
  form.visible = 1
  form.status = 1
}

/** 新增菜单 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增菜单'
  dialogVisible.value = true
}

/** 编辑菜单 */
function handleEdit(row) {
  resetForm()
  Object.assign(form, {
    id: row.id,
    menuName: row.menuName,
    parentId: row.parentId || 0,
    menuType: row.menuType,
    path: row.path,
    component: row.component,
    icon: row.icon,
    sortOrder: row.sortOrder,
    visible: row.visible,
    status: row.status
  })
  dialogTitle.value = '编辑菜单'
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) {
    await menuApi.update(form)
    ElMessage.success('修改成功')
  } else {
    await menuApi.save(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
  loadAllMenus()
}

/** 删除菜单 */
async function handleDelete(id) {
  await menuApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
  loadAllMenus()
}

onMounted(() => {
  loadData()
  loadAllMenus()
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
