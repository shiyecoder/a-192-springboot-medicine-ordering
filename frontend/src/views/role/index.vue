<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="角色名称">
          <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable />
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
      <el-table-column prop="roleName" label="角色名称" />
      <el-table-column prop="roleKey" label="角色标识" />
      <el-table-column prop="description" label="描述" />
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
      <el-table-column label="操作" min-width="200">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="warning" link @click="handleAssignMenu(row)">分配菜单</el-button>
          <el-popconfirm title="确定删除该角色吗？" @confirm="handleDelete(row.id)">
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="form.roleKey" placeholder="请输入角色标识" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入描述" :rows="3" />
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
    <!-- 分配菜单弹窗 -->
    <el-dialog v-model="menuDialogVisible" title="分配菜单" width="500px" destroy-on-close>
      <el-tree
        ref="menuTreeRef"
        :data="menuTreeData"
        show-checkbox
        node-key="id"
        default-expand-all
        :default-checked-keys="checkedMenuIds"
        :props="{ label: 'menuName', children: 'children' }"
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitMenus">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { roleApi, menuApi } from '../../api/index'
import { formatDate } from '../../utils/time'

// 搜索表单
const searchForm = reactive({
  roleName: ''
})

// 表格数据
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 角色弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const formRef = ref(null)
const form = reactive({
  id: null,
  roleName: '',
  roleKey: '',
  description: '',
  status: 1
})

const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

// 菜单分配弹窗
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const menuTreeData = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

const roleNameMap = {
  1: '管理员菜单',
  2: '商家菜单',
  3: '采购商菜单',
  4: '消费者菜单'
}

/** 将平铺菜单按角色分组为树形结构 */
async function buildGroupedMenuTree(allMenus) {
  const filtered = allMenus.filter(item => item.menuName !== '菜单管理')
  // 加载所有角色
  const roleRes = await roleApi.getAll()
  const roles = roleRes.data || []

  const tree = []
  const assignedMenuIds = new Set()

  for (const role of roles) {
    const idsRes = await roleApi.getMenuIds(role.id)
    const menuIds = new Set(idsRes.data || [])
    const roleMenus = filtered.filter(m => menuIds.has(m.id))
    if (roleMenus.length === 0) continue

    roleMenus.forEach(m => assignedMenuIds.add(m.id))
    tree.push({
      id: `role_${role.id}`,
      menuName: roleNameMap[role.id] || `${role.roleName}菜单`,
      children: roleMenus.map(m => ({ ...m, children: [] }))
    })
  }

  // 未分配给任何角色的菜单
  const unassigned = filtered.filter(m => !assignedMenuIds.has(m.id))
  if (unassigned.length > 0) {
    tree.push({
      id: 'role_unassigned',
      menuName: '未分配菜单',
      children: unassigned.map(m => ({ ...m, children: [] }))
    })
  }

  return tree
}

/** 加载角色列表 */
async function loadData() {
  const res = await roleApi.getList({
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
  searchForm.roleName = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单 */
function resetForm() {
  form.id = null
  form.roleName = ''
  form.roleKey = ''
  form.description = ''
  form.status = 1
}

/** 新增角色 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
}

/** 编辑角色 */
function handleEdit(row) {
  resetForm()
  Object.assign(form, {
    id: row.id,
    roleName: row.roleName,
    roleKey: row.roleKey,
    description: row.description,
    status: row.status
  })
  dialogTitle.value = '编辑角色'
  dialogVisible.value = true
}

/** 提交角色表单 */
async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) {
    await roleApi.update(form)
    ElMessage.success('修改成功')
  } else {
    await roleApi.save(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

/** 删除角色 */
async function handleDelete(id) {
  await roleApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
}

/** 打开分配菜单弹窗 */
async function handleAssignMenu(row) {
  currentRoleId.value = row.id
  // 加载全部菜单并按角色分组为树
  const menuRes = await menuApi.getAll()
  if (menuRes.data) {
    menuTreeData.value = await buildGroupedMenuTree(menuRes.data)
  }
  // 加载当前角色已分配的菜单ID
  const idsRes = await roleApi.getMenuIds(row.id)
  if (idsRes.data) {
    checkedMenuIds.value = idsRes.data
  }
  menuDialogVisible.value = true
}

/** 提交菜单分配 */
async function handleSubmitMenus() {
  const checkedKeys = menuTreeRef.value.getCheckedKeys()
  const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
  // 过滤掉虚拟的角色分组节点ID（以 role_ 开头的字符串）
  const menuIds = [...checkedKeys, ...halfCheckedKeys].filter(id => typeof id === 'number' || !String(id).startsWith('role_'))
  await roleApi.assignMenus({
    roleId: currentRoleId.value,
    menuIds
  })
  ElMessage.success('分配成功')
  menuDialogVisible.value = false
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
