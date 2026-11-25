<!-- 购物车页面 -->
<template>
  <div class="page-container">
    <h3 style="margin-bottom: 16px">我的购物车</h3>
    <el-table :data="cartList" stripe border @selection-change="handleSelectionChange" ref="tableRef">
      <el-table-column type="selection" width="50" />
      <el-table-column label="药品图片" min-width="80">
        <template #default="{ row }">
          <el-image :src="row.medicineImage ? `/api/file/${row.medicineImage}` : ''" style="width: 50px; height: 50px" fit="cover" />
        </template>
      </el-table-column>
      <el-table-column prop="medicineName" label="药品名称" />
      <el-table-column label="单价">
        <template #default="{ row }">
          <template v-if="getPromotion(row.medicineId)">
            <div>
              <el-tag type="danger" size="small">{{ getPromotion(row.medicineId).discountRate }}折</el-tag>
              <span style="color: #f5222d; font-weight: 600; margin-left: 4px">¥{{ getDiscountedUnitPrice(row) }}</span>
            </div>
            <div style="font-size: 12px; color: #bbb; text-decoration: line-through">¥{{ getPrice(row) }}</div>
          </template>
          <template v-else>¥{{ getPrice(row) }}</template>
        </template>
      </el-table-column>
      <el-table-column prop="unit" label="单位" />
      <el-table-column label="数量" min-width="150">
        <template #default="{ row }">
          <el-input-number v-model="row.quantity" :min="1" :max="row.stock" size="small" @change="handleQuantityChange(row)" />
        </template>
      </el-table-column>
      <el-table-column label="小计">
        <template #default="{ row }">
          <span style="color: #f5222d; font-weight: 600">¥{{ getItemTotal(row) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="80">
        <template #default="{ row }">
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 底部结算栏 -->
    <div class="cart-footer">
      <div class="cart-footer-left">
        <el-button @click="handleBatchDelete" :disabled="selectedItems.length === 0">删除选中</el-button>
        <el-button @click="handleClear">清空购物车</el-button>
      </div>
      <div class="cart-footer-right">
        <span>已选 <b>{{ selectedItems.length }}</b> 件商品</span>
        <span v-if="discountTotal > 0" class="discount-info">优惠：<b style="color: #52c41a">-¥{{ discountTotal }}</b></span>
        <span class="total-amount">实付：<b style="color: #f5222d; font-size: 20px">¥{{ payTotal }}</b></span>
        <el-button type="primary" size="large" :disabled="selectedItems.length === 0" @click="handleCheckout">去结算</el-button>
      </div>
    </div>

    <!-- 选择收货地址弹窗 -->
    <el-dialog v-model="addressVisible" title="选择收货地址" width="600px">
      <el-radio-group v-model="selectedAddressId" class="address-list">
        <div v-for="addr in addressList" :key="addr.id" class="address-item">
          <el-radio :label="addr.id">
            {{ addr.receiverName }} {{ addr.receiverPhone }} - {{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detailAddress }}
            <el-tag v-if="addr.isDefault" size="small" type="success" style="margin-left: 8px">默认</el-tag>
          </el-radio>
        </div>
      </el-radio-group>
      <template #footer>
        <el-button @click="addressVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmOrder">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { cartApi, addressApi, orderApi, promotionApi } from '../../api'
import { useUserStore } from '../../store'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const isPurchaser = computed(() => userStore.userInfo.roleKey === 'purchaser')

const cartList = ref([])
const selectedItems = ref([])
const tableRef = ref(null)

const addressVisible = ref(false)
const addressList = ref([])
const selectedAddressId = ref(null)

/** 药品优惠活动映射 */
const promotionMap = ref({})

function getPromotion(medicineId) {
  return promotionMap.value[medicineId] || promotionMap.value['global'] || null
}

/** 获取药品原价 */
function getPrice(row) {
  if (isPurchaser.value && row.wholesalePrice) {
    return Number(row.wholesalePrice)
  }
  return Number(row.price)
}

/** 获取折扣后单价 */
function getDiscountedUnitPrice(row) {
  const promo = getPromotion(row.medicineId)
  const base = getPrice(row)
  if (!promo) return base.toFixed(2)
  return (base * promo.discountRate / 10).toFixed(2)
}

/** 获取单项小计（含折扣） */
function getItemTotal(row) {
  return (Number(getDiscountedUnitPrice(row)) * row.quantity).toFixed(2)
}

/** 原价总计 */
const totalAmount = computed(() => {
  return selectedItems.value.reduce((sum, item) => {
    return sum + getPrice(item) * item.quantity
  }, 0).toFixed(2)
})

/** 优惠总额 */
const discountTotal = computed(() => {
  return selectedItems.value.reduce((sum, item) => {
    const original = getPrice(item) * item.quantity
    const discounted = Number(getDiscountedUnitPrice(item)) * item.quantity
    return sum + (original - discounted)
  }, 0).toFixed(2)
})

/** 实付总额 */
const payTotal = computed(() => {
  return (Number(totalAmount.value) - Number(discountTotal.value)).toFixed(2)
})

/** 加载购物车 */
async function loadCart() {
  try {
    const res = await cartApi.getList()
    cartList.value = res.data || []
    await loadPromotions()
  } catch (e) {}
}

/** 加载购物车药品的优惠活动 */
async function loadPromotions() {
  try {
    const ids = cartList.value.map(c => c.medicineId)
    if (ids.length === 0) return
    const res = await promotionApi.getActiveByMedicines(ids)
    const map = {}
    ;(res.data || []).forEach(p => {
      if (p.medicineId == null) {
        if (!map['global'] || p.discountRate < map['global'].discountRate) {
          map['global'] = p
        }
      } else {
        if (!map[p.medicineId] || p.discountRate < map[p.medicineId].discountRate) {
          map[p.medicineId] = p
        }
      }
    })
    promotionMap.value = map
  } catch (e) {}
}

/** 选择变化 */
function handleSelectionChange(selection) {
  selectedItems.value = selection
}

/** 修改数量 */
async function handleQuantityChange(row) {
  try {
    await cartApi.update({ id: row.id, quantity: row.quantity })
  } catch (e) {}
}

/** 删除单个 */
async function handleDelete(id) {
  try {
    await cartApi.delete(id)
    ElMessage.success('已删除')
    loadCart()
  } catch (e) {}
}

/** 批量删除 */
async function handleBatchDelete() {
  if (selectedItems.value.length === 0) return
  await ElMessageBox.confirm(`确定删除选中的${selectedItems.value.length}件商品？`, '提示', { type: 'warning' })
  try {
    await cartApi.batchDelete(selectedItems.value.map(i => i.id))
    ElMessage.success('已删除')
    loadCart()
  } catch (e) {}
}

/** 清空购物车 */
async function handleClear() {
  await ElMessageBox.confirm('确定清空购物车？', '提示', { type: 'warning' })
  try {
    await cartApi.clear()
    ElMessage.success('已清空')
    loadCart()
  } catch (e) {}
}

/** 去结算 - 打开地址选择 */
async function handleCheckout() {
  try {
    const res = await addressApi.getList()
    addressList.value = res.data || []
    const defaultAddr = addressList.value.find(a => a.isDefault === 1)
    selectedAddressId.value = defaultAddr ? defaultAddr.id : (addressList.value[0]?.id || null)
    addressVisible.value = true
  } catch (e) {}
}

/** 确认下单 */
async function confirmOrder() {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  const addr = addressList.value.find(a => a.id === selectedAddressId.value)
  // 按商家分组创建订单
  const merchantGroups = {}
  selectedItems.value.forEach(item => {
    const mid = item.merchantId || 'default'
    if (!merchantGroups[mid]) merchantGroups[mid] = []
    merchantGroups[mid].push(item)
  })

  try {
    for (const [merchantId, items] of Object.entries(merchantGroups)) {
      const orderItems = items.map(item => ({
        medicineId: item.medicineId,
        medicineName: item.medicineName,
        medicineImage: item.medicineImage,
        price: getPrice(item),
        quantity: item.quantity,
        totalPrice: (getPrice(item) * item.quantity).toFixed(2)
      }))
      await orderApi.create({
        order: {
          merchantId: merchantId === 'default' ? null : Number(merchantId),
          orderType: isPurchaser.value ? 2 : 1,
          addressId: selectedAddressId.value,
          receiverName: addr.receiverName,
          receiverPhone: addr.receiverPhone,
          receiverAddress: `${addr.province}${addr.city}${addr.district}${addr.detailAddress}`
        },
        items: orderItems
      })
    }
    // 删除已下单的购物车项
    await cartApi.batchDelete(selectedItems.value.map(i => i.id))
    ElMessage.success('下单成功')
    addressVisible.value = false
    loadCart()
  } catch (e) {}
}

onMounted(() => loadCart())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.cart-footer {
  margin-top: 20px; padding: 16px 0; border-top: 1px solid #eee;
  display: flex; align-items: center; justify-content: space-between;
}
.cart-footer-right { display: flex; align-items: center; gap: 20px; }
.total-amount { font-size: 14px; }
.discount-info { font-size: 14px; color: #52c41a; }
.address-list { display: flex; flex-direction: column; gap: 12px; width: 100%; }
.address-item { padding: 8px 0; border-bottom: 1px solid #f0f0f0; }
</style>
