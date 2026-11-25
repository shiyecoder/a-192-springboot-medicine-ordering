<!-- 订单管理页面 - 支持多角色查看和操作 -->
<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单编号" clearable />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 180px">
            <el-option label="待付款" :value="0" />
            <el-option label="已付款" :value="1" />
            <el-option label="已发货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
            <el-option label="退货中" :value="5" />
            <el-option label="已退货" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单类型">
          <el-select v-model="searchForm.orderType" placeholder="全部类型" clearable style="width: 180px">
            <el-option label="个人订单" :value="1" />
            <el-option label="采购订单" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 订单表格 -->
    <el-table :data="tableData" stripe border>
      <el-table-column prop="orderNo" label="订单编号" />
      <el-table-column prop="username" label="买家" />
      <el-table-column prop="merchantName" label="商家" />
      <el-table-column label="订单金额">
        <template #default="{ row }">
          <div>¥{{ row.payAmount }}</div>
          <div v-if="row.discountAmount > 0" style="font-size: 12px; color: #52c41a">优惠 -¥{{ row.discountAmount }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="订单状态">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="orderType" label="订单类型">
        <template #default="{ row }">
          <el-tag :type="row.orderType === 1 ? '' : 'success'">{{ row.orderType === 1 ? '个人订单' : '采购订单' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="payMethod" label="支付方式" />
      <el-table-column prop="createTime" label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <!-- 消费者/采购商：付款 -->
          <el-button link type="primary" v-if="canPay(row)" @click="handlePay(row)">付款</el-button>
          <!-- 消费者/采购商：确认收货 -->
          <el-button link type="primary" v-if="canFinish(row)" @click="handleFinish(row)">确认收货</el-button>
          <!-- 消费者/采购商：取消 -->
          <el-button link type="danger" v-if="canCancel(row)" @click="handleCancel(row)">取消</el-button>
          <!-- 商家：发货 -->
          <el-button link type="primary" v-if="canDeliver(row)" @click="handleDeliver(row)">发货</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-area">
      <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">{{ statusText(currentOrder.status) }}</el-descriptions-item>
        <el-descriptions-item label="买家">{{ currentOrder.username }}</el-descriptions-item>
        <el-descriptions-item label="商家">{{ currentOrder.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="商品总额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">
          <span v-if="currentOrder.discountAmount > 0" style="color: #52c41a; font-weight: 600">-¥{{ currentOrder.discountAmount }}</span>
          <span v-else>无优惠</span>
        </el-descriptions-item>
        <el-descriptions-item label="实付金额"><span style="color: #f5222d; font-weight: 600">¥{{ currentOrder.payAmount }}</span></el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ currentOrder.payMethod || '未支付' }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentOrder.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="收货电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.receiverAddress }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '无' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(currentOrder.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatTime(currentOrder.payTime) }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin: 16px 0 8px">订单明细</h4>
      <el-table :data="currentOrder.items || []" stripe border>
        <el-table-column prop="medicineName" label="药品名称" />
        <el-table-column prop="price" label="单价">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" />
        <el-table-column prop="totalPrice" label="小计">
          <template #default="{ row }">¥{{ row.totalPrice }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 付款弹窗 -->
    <el-dialog v-model="payVisible" title="订单付款" width="400px">
      <el-form label-width="80px">
        <el-form-item label="支付方式">
          <el-select v-model="payMethod" style="width: 100%">
            <el-option label="微信支付" value="微信支付" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="银行转账" value="银行转账" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPay">确认付款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { orderApi } from '../../api'
import { useUserStore } from '../../store'
import { formatTime, formatDate } from '../../utils/time'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const roleKey = userStore.userInfo.roleKey

const searchForm = reactive({ orderNo: '', status: null, orderType: null })
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const currentOrder = ref({})
const payVisible = ref(false)
const payMethod = ref('微信支付')
const payOrderId = ref(null)

const statusMap = { 0: '待付款', 1: '已付款', 2: '已发货', 3: '已完成', 4: '已取消', 5: '退货中', 6: '已退货' }
const statusTagMap = { 0: 'warning', 1: 'primary', 2: '', 3: 'success', 4: 'info', 5: 'danger', 6: 'info' }

function statusText(s) { return statusMap[s] || '未知' }
function statusTagType(s) { return statusTagMap[s] || '' }

/** 判断当前用户是否可以执行操作 */
function canPay(row) { return (roleKey === 'consumer' || roleKey === 'purchaser') && row.status === 0 }
function canFinish(row) { return (roleKey === 'consumer' || roleKey === 'purchaser') && row.status === 2 }
function canCancel(row) { return (roleKey === 'consumer' || roleKey === 'purchaser') && row.status === 0 }
function canDeliver(row) { return roleKey === 'merchant' && row.status === 1 }

/** 加载订单列表 */
async function loadData() {
  try {
    const res = await orderApi.getList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {}
}

function resetSearch() {
  searchForm.orderNo = ''
  searchForm.status = null
  searchForm.orderType = null
  pageNum.value = 1
  loadData()
}

/** 查看订单详情 */
async function handleDetail(row) {
  try {
    const res = await orderApi.getById(row.id)
    currentOrder.value = res.data || {}
    detailVisible.value = true
  } catch (e) {}
}

/** 打开付款弹窗 */
function handlePay(row) {
  payOrderId.value = row.id
  payMethod.value = '微信支付'
  payVisible.value = true
}

/** 确认付款 */
async function confirmPay() {
  try {
    await orderApi.pay({ id: payOrderId.value, payMethod: payMethod.value })
    ElMessage.success('付款成功')
    payVisible.value = false
    loadData()
  } catch (e) {}
}

/** 发货 */
async function handleDeliver(row) {
  await ElMessageBox.confirm('确认发货？', '提示', { type: 'warning' })
  try {
    await orderApi.deliver(row.id)
    ElMessage.success('发货成功')
    loadData()
  } catch (e) {}
}

/** 确认收货 */
async function handleFinish(row) {
  await ElMessageBox.confirm('确认收货？', '提示', { type: 'warning' })
  try {
    await orderApi.finish(row.id)
    ElMessage.success('已确认收货')
    loadData()
  } catch (e) {}
}

/** 取消订单 */
async function handleCancel(row) {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  try {
    await orderApi.cancel(row.id)
    ElMessage.success('订单已取消')
    loadData()
  } catch (e) {}
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-area { margin-bottom: 16px; }
.pagination-area { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
