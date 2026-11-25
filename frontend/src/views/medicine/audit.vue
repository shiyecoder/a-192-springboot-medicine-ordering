<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="药品名称">
          <el-input v-model="searchForm.medicineName" placeholder="请输入药品名称" clearable />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已下架" :value="2" />
            <el-option label="审核不通过" :value="3" />
          </el-select>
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
      <el-table-column prop="merchantName" label="商家" />
      <el-table-column label="零售价">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0">待审核</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">已通过</el-tag>
          <el-tag v-else-if="row.status === 2" type="info">已下架</el-tag>
          <el-tag v-else-if="row.status === 3" type="danger">审核不通过</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="150">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-popconfirm title="确定通过该药品审核吗？" @confirm="handleAudit(row.id, 1)">
              <template #reference>
                <el-button type="success" link>通过</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm title="确定驳回该药品吗？" @confirm="handleAudit(row.id, 3)">
              <template #reference>
                <el-button type="danger" link>驳回</el-button>
              </template>
            </el-popconfirm>
          </template>
          <span v-else class="text-muted">已处理</span>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { medicineApi } from '../../api/index'
import { formatDate } from '../../utils/time'

// 搜索表单
const searchForm = reactive({
  medicineName: '',
  status: ''
})

// 表格数据
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

/** 加载药品审核列表 */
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
  searchForm.status = ''
  pageNum.value = 1
  loadData()
}

/** 审核操作 */
async function handleAudit(id, status) {
  await medicineApi.audit({ id, status })
  ElMessage.success(status === 1 ? '审核通过' : '已驳回')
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
.text-muted {
  color: #999;
  font-size: 13px;
}
</style>
