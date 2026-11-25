<!-- 资质审核页面 - 管理员审核商家和采购商资质 -->
<template>
  <div class="page-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- 商家资质审核 -->
      <el-tab-pane label="商家资质审核" name="merchant">
        <div class="search-area">
          <el-form :inline="true">
            <el-form-item label="企业名称">
              <el-input v-model="merchantSearch.companyName" placeholder="请输入企业名称" clearable />
            </el-form-item>
            <el-form-item label="审核状态">
              <el-select v-model="merchantSearch.auditStatus" placeholder="全部" clearable style="width: 180px">
                <el-option label="待审核" :value="0" />
                <el-option label="已通过" :value="1" />
                <el-option label="未通过" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadMerchants">搜索</el-button>
              <el-button @click="merchantSearch.companyName = ''; merchantSearch.auditStatus = null; loadMerchants()">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
        <el-table :data="merchantList" stripe border>
          <el-table-column prop="companyName" label="企业名称" />
          <el-table-column prop="licenseNo" label="营业执照号" />
          <el-table-column prop="legalPerson" label="法人代表" />
          <el-table-column prop="address" label="企业地址" />
          <el-table-column prop="contactPhone" label="联系电话" />
          <el-table-column prop="username" label="关联账号" />
          <el-table-column label="审核状态">
            <template #default="{ row }">
              <el-tag :type="auditTagType(row.auditStatus)">{{ auditText(row.auditStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="提交时间">
            <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" min-width="150">
            <template #default="{ row }">
              <el-button link type="success" v-if="row.auditStatus !== 1" @click="handleAudit('merchant', row, 1)">通过</el-button>
              <el-button link type="danger" v-if="row.auditStatus !== 2" @click="handleAudit('merchant', row, 2)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-area">
          <el-pagination v-model:current-page="merchantPage.pageNum" v-model:page-size="merchantPage.pageSize" :page-sizes="[10, 20, 50]" :total="merchantPage.total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadMerchants" @current-change="loadMerchants" />
        </div>
      </el-tab-pane>

      <!-- 采购商资质审核 -->
      <el-tab-pane label="采购商资质审核" name="purchaser">
        <div class="search-area">
          <el-form :inline="true">
            <el-form-item label="企业名称">
              <el-input v-model="purchaserSearch.companyName" placeholder="请输入企业名称" clearable />
            </el-form-item>
            <el-form-item label="审核状态">
              <el-select v-model="purchaserSearch.auditStatus" placeholder="全部" clearable style="width: 180px">
                <el-option label="待审核" :value="0" />
                <el-option label="已通过" :value="1" />
                <el-option label="未通过" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadPurchasers">搜索</el-button>
              <el-button @click="purchaserSearch.companyName = ''; purchaserSearch.auditStatus = null; loadPurchasers()">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
        <el-table :data="purchaserList" stripe border>
          <el-table-column prop="companyName" label="企业名称" />
          <el-table-column prop="licenseNo" label="营业执照号" />
          <el-table-column prop="companyType" label="企业类型" />
          <el-table-column prop="legalPerson" label="法人代表" />
          <el-table-column prop="address" label="企业地址" />
          <el-table-column prop="contactPhone" label="联系电话" />
          <el-table-column prop="username" label="关联账号" />
          <el-table-column label="审核状态">
            <template #default="{ row }">
              <el-tag :type="auditTagType(row.auditStatus)">{{ auditText(row.auditStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="提交时间">
            <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" min-width="150">
            <template #default="{ row }">
              <el-button link type="success" v-if="row.auditStatus !== 1" @click="handleAudit('purchaser', row, 1)">通过</el-button>
              <el-button link type="danger" v-if="row.auditStatus !== 2" @click="handleAudit('purchaser', row, 2)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-area">
          <el-pagination v-model:current-page="purchaserPage.pageNum" v-model:page-size="purchaserPage.pageSize" :page-sizes="[10, 20, 50]" :total="purchaserPage.total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadPurchasers" @current-change="loadPurchasers" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" :title="auditForm.auditStatus === 1 ? '审核通过' : '审核驳回'" width="400px">
      <el-form label-width="80px">
        <el-form-item label="审核备注">
          <el-input v-model="auditForm.auditRemark" type="textarea" :rows="3" placeholder="请输入审核备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAudit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { merchantApi, purchaserApi } from '../../api'
import { formatDate } from '../../utils/time'
import { ElMessage } from 'element-plus'

const activeTab = ref('merchant')

// 商家相关
const merchantSearch = reactive({ companyName: '', auditStatus: null })
const merchantList = ref([])
const merchantPage = reactive({ pageNum: 1, pageSize: 10, total: 0 })

// 采购商相关
const purchaserSearch = reactive({ companyName: '', auditStatus: null })
const purchaserList = ref([])
const purchaserPage = reactive({ pageNum: 1, pageSize: 10, total: 0 })

// 审核弹窗
const auditVisible = ref(false)
const auditForm = reactive({ type: '', id: null, auditStatus: null, auditRemark: '' })

function auditText(s) { return { 0: '待审核', 1: '已通过', 2: '未通过' }[s] || '未知' }
function auditTagType(s) { return { 0: 'warning', 1: 'success', 2: 'danger' }[s] || '' }

async function loadMerchants() {
  try {
    const res = await merchantApi.getList({ ...merchantSearch, pageNum: merchantPage.pageNum, pageSize: merchantPage.pageSize })
    merchantList.value = res.data.list || []
    merchantPage.total = res.data.total || 0
  } catch (e) {}
}

async function loadPurchasers() {
  try {
    const res = await purchaserApi.getList({ ...purchaserSearch, pageNum: purchaserPage.pageNum, pageSize: purchaserPage.pageSize })
    purchaserList.value = res.data.list || []
    purchaserPage.total = res.data.total || 0
  } catch (e) {}
}

function handleTabChange() {
  if (activeTab.value === 'merchant') loadMerchants()
  else loadPurchasers()
}

function handleAudit(type, row, status) {
  auditForm.type = type
  auditForm.id = row.id
  auditForm.auditStatus = status
  auditForm.auditRemark = ''
  auditVisible.value = true
}

async function confirmAudit() {
  try {
    const api = auditForm.type === 'merchant' ? merchantApi : purchaserApi
    await api.audit({ id: auditForm.id, auditStatus: auditForm.auditStatus, auditRemark: auditForm.auditRemark })
    ElMessage.success('审核完成')
    auditVisible.value = false
    if (auditForm.type === 'merchant') loadMerchants()
    else loadPurchasers()
  } catch (e) {}
}

onMounted(() => {
  loadMerchants()
  loadPurchasers()
})
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-area { margin-bottom: 16px; }
.pagination-area { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
