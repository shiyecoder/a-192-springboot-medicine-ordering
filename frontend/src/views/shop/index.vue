<!-- 药品购买/采购页面 - 卡片式展示 -->
<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="药品名称">
          <el-input v-model="searchForm.medicineName" placeholder="搜索药品" clearable />
        </el-form-item>
        <el-form-item label="药品分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable style="width: 180px">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="功效">
          <el-input v-model="searchForm.efficacy" placeholder="搜索功效" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 药品卡片列表 -->
    <el-row :gutter="16">
      <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="item in medicineList" :key="item.id" style="margin-bottom: 16px">
        <el-card shadow="hover" class="medicine-card" @click="handleDetail(item)">
          <div class="card-image">
            <el-image :src="item.image ? `/api/file/${item.image}` : ''" fit="cover" style="width: 100%; height: 160px">
              <template #error><div class="image-placeholder"><el-icon :size="40"><FirstAidKit /></el-icon></div></template>
            </el-image>
          </div>
          <div class="card-info">
            <h4 class="card-name">{{ item.medicineName }}</h4>
            <p class="card-efficacy">{{ item.efficacy || '暂无功效说明' }}</p>
            <div class="card-price">
              <template v-if="getPromotion(item.id)">
                <el-tag type="danger" size="small" class="promo-tag">{{ getPromotion(item.id).discountRate }}折</el-tag>
                <span class="price">¥{{ getDiscountedPrice(item) }}</span>
                <span class="original-price">¥{{ getBasePrice(item) }}</span>
              </template>
              <template v-else>
                <span class="price">¥{{ getBasePrice(item) }}</span>
              </template>
              <span class="unit">/{{ item.unit }}</span>
            </div>
            <div class="card-footer">
              <span class="stock">库存: {{ item.stock }}</span>
              <el-button type="primary" size="small" @click.stop="handleAddCart(item)" :disabled="item.stock <= 0">
                <el-icon><ShoppingCart /></el-icon> 加入购物车
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 空状态 -->
    <el-empty v-if="medicineList.length === 0" description="暂无药品" />

    <!-- 分页 -->
    <div class="pagination-area">
      <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[12, 24, 48]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>

    <!-- 药品详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="currentMedicine.medicineName" :width="showBuyPanel ? '900px' : '600px'">
      <el-row :gutter="20">
        <el-col :span="showBuyPanel ? 14 : 24">
          <el-row :gutter="20">
            <el-col :span="showBuyPanel ? 12 : 10">
              <el-image :src="currentMedicine.image ? `/api/file/${currentMedicine.image}` : ''" fit="cover" style="width: 100%; height: 240px; border-radius: 8px">
                <template #error><div class="image-placeholder" style="height: 240px"><el-icon :size="60"><FirstAidKit /></el-icon></div></template>
              </el-image>
            </el-col>
            <el-col :span="showBuyPanel ? 12 : 14">
              <h3>{{ currentMedicine.medicineName }}</h3>
              <p style="color: #8c8c8c; margin: 8px 0">{{ currentMedicine.categoryName }}</p>
              <div style="margin: 12px 0">
                <template v-if="getPromotion(currentMedicine.id)">
                  <el-tag type="danger" size="small" style="margin-right: 6px">{{ getPromotion(currentMedicine.id).discountRate }}折</el-tag>
                  <span style="font-size: 24px; color: #f5222d; font-weight: 700">¥{{ getDiscountedPrice(currentMedicine) }}</span>
                  <span style="font-size: 14px; color: #bbb; text-decoration: line-through; margin-left: 8px">¥{{ getBasePrice(currentMedicine) }}</span>
                </template>
                <template v-else>
                  <span style="font-size: 24px; color: #f5222d; font-weight: 700">¥{{ getBasePrice(currentMedicine) }}</span>
                </template>
                <span style="font-size: 13px; color: #8c8c8c">/{{ currentMedicine.unit }}</span>
              </div>
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="功效">{{ currentMedicine.efficacy }}</el-descriptions-item>
                <el-descriptions-item label="规格">{{ currentMedicine.specification }}</el-descriptions-item>
                <el-descriptions-item label="生产厂家">{{ currentMedicine.manufacturer }}</el-descriptions-item>
                <el-descriptions-item label="批准文号">{{ currentMedicine.approvalNumber }}</el-descriptions-item>
                <el-descriptions-item label="库存">{{ currentMedicine.stock }} {{ currentMedicine.unit }}</el-descriptions-item>
              </el-descriptions>
              <div style="margin-top: 16px; display: flex; align-items: center; gap: 12px">
                <el-input-number v-model="buyQuantity" :min="1" :max="currentMedicine.stock" />
                <el-button type="primary" @click="handleAddCartFromDetail" :disabled="currentMedicine.stock <= 0">加入购物车</el-button>
                <el-button type="danger" @click="handleDirectBuyOpen" :disabled="currentMedicine.stock <= 0">立即购买</el-button>
              </div>
            </el-col>
          </el-row>
          <div style="margin-top: 16px">
            <h4>药品说明</h4>
            <p style="color: #595959; line-height: 1.8; margin-top: 8px">{{ currentMedicine.description || '暂无说明' }}</p>
          </div>
        </el-col>

        <!-- 购买面板 -->
        <el-col :span="10" v-if="showBuyPanel">
          <div class="buy-panel">
            <h4 style="margin-bottom: 16px; padding-bottom: 12px; border-bottom: 2px solid #f5222d; color: #1a1a2e">确认订单</h4>

            <!-- 商品信息摘要 -->
            <div class="buy-summary-item">
              <span class="buy-label">商品</span>
              <span>{{ currentMedicine.medicineName }} x {{ buyQuantity }}</span>
            </div>
            <div class="buy-summary-item">
              <span class="buy-label">单价</span>
              <span style="color: #f5222d; font-weight: 600">¥{{ getDiscountedPrice(currentMedicine) }}</span>
              <span v-if="getPromotion(currentMedicine.id)" style="font-size: 12px; color: #52c41a; margin-left: 6px">
                ({{ getPromotion(currentMedicine.id).discountRate }}折)
              </span>
            </div>

            <el-divider />

            <!-- 收货地址 -->
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px">
              <h5 style="margin: 0; font-size: 15px; color: #333">收货地址</h5>
            </div>
            <div v-if="buyAddressList.length === 0" class="empty-address">暂无收货地址，请先到收货地址页面添加</div>
            <div class="buy-address-list" v-else>
              <div 
                v-for="addr in buyAddressList" 
                :key="addr.id" 
                :class="['buy-address-item', { 'is-active': buyAddressId === addr.id }]"
                @click="buyAddressId = addr.id"
              >
                <div class="addr-header">
                  <div>
                    <span class="addr-name">{{ addr.receiverName }}</span>
                    <span class="addr-phone">{{ addr.receiverPhone }}</span>
                  </div>
                  <el-tag v-if="addr.isDefault" size="small" type="danger" effect="dark" round>默认</el-tag>
                </div>
                <div class="addr-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detailAddress }}</div>
                <div class="checked-corner" v-if="buyAddressId === addr.id"></div>
                <el-icon class="checked-icon" v-if="buyAddressId === addr.id"><Check /></el-icon>
              </div>
            </div>

            <el-divider style="margin: 20px 0" />

            <!-- 支付方式 -->
            <h5 style="margin: 0 0 12px 0; font-size: 15px; color: #333">支付方式</h5>
            <div class="pay-method-list">
              <div :class="['pay-method-item', { 'is-active': buyPayMethod === '微信支付' }]" @click="buyPayMethod = '微信支付'">
                <el-icon class="pay-icon wx-icon"><ChatDotRound /></el-icon>
                <span class="pay-name">微信支付</span>
                <div class="checked-corner" v-if="buyPayMethod === '微信支付'"></div>
                <el-icon class="checked-icon" v-if="buyPayMethod === '微信支付'"><Check /></el-icon>
              </div>
              <div :class="['pay-method-item', { 'is-active': buyPayMethod === '支付宝' }]" @click="buyPayMethod = '支付宝'">
                <el-icon class="pay-icon ali-icon"><Wallet /></el-icon>
                <span class="pay-name">支付宝</span>
                <div class="checked-corner" v-if="buyPayMethod === '支付宝'"></div>
                <el-icon class="checked-icon" v-if="buyPayMethod === '支付宝'"><Check /></el-icon>
              </div>
              <div :class="['pay-method-item', { 'is-active': buyPayMethod === '银行卡转账' }]" @click="buyPayMethod = '银行卡转账'">
                <el-icon class="pay-icon bank-icon"><CreditCard /></el-icon>
                <span class="pay-name">银行卡转账</span>
                <div class="checked-corner" v-if="buyPayMethod === '银行卡转账'"></div>
                <el-icon class="checked-icon" v-if="buyPayMethod === '银行卡转账'"><Check /></el-icon>
              </div>
            </div>

            <el-divider />

            <!-- 金额汇总 -->
            <div class="buy-total-area">
              <div class="buy-summary-item" v-if="getPromotion(currentMedicine.id)">
                <span class="buy-label">原价</span>
                <span style="text-decoration: line-through; color: #bbb">¥{{ buyOriginalTotal }}</span>
              </div>
              <div class="buy-summary-item" v-if="getPromotion(currentMedicine.id)">
                <span class="buy-label">优惠</span>
                <span style="color: #52c41a; font-weight: 600">-¥{{ buyDiscountTotal }}</span>
              </div>
              <div class="buy-summary-item buy-pay-total">
                <span class="buy-label">实付款</span>
                <span style="color: #f5222d; font-size: 22px; font-weight: 700">¥{{ buyPayTotal }}</span>
              </div>
            </div>

            <el-button type="danger" size="large" style="width: 100%; margin-top: 16px" @click="handleDirectBuyConfirm" :disabled="!buyAddressId" :loading="buyLoading">
              确认支付
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { medicineApi, categoryApi, cartApi, promotionApi, addressApi, orderApi } from '../../api'
import { useUserStore } from '../../store'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const isPurchaser = computed(() => userStore.userInfo.roleKey === 'purchaser')

const searchForm = reactive({ medicineName: '', categoryId: null, efficacy: '' })
const medicineList = ref([])
const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)

const detailVisible = ref(false)
const currentMedicine = ref({})
const buyQuantity = ref(1)

/** 药品优惠活动映射：medicineId -> promotion */
const promotionMap = ref({})

/** 获取某药品的优惠活动 */
function getPromotion(medicineId) {
  return promotionMap.value[medicineId] || promotionMap.value['global'] || null
}

/** 获取基础价格 */
function getBasePrice(item) {
  return isPurchaser.value ? (item.wholesalePrice || item.price) : item.price
}

/** 计算折扣价 */
function getDiscountedPrice(item) {
  const promo = getPromotion(item.id)
  if (!promo) return getBasePrice(item)
  const basePrice = Number(getBasePrice(item))
  return (basePrice * promo.discountRate / 10).toFixed(2)
}

/** 加载药品列表 */
async function loadData() {
  try {
    const res = await medicineApi.getOnSale({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    medicineList.value = res.data.list || []
    total.value = res.data.total || 0
    await loadPromotions()
  } catch (e) {}
}

/** 加载当前页药品的优惠活动 */
async function loadPromotions() {
  try {
    const ids = medicineList.value.map(m => m.id)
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

/** 加载分类 */
async function loadCategories() {
  try {
    const res = await categoryApi.getAll()
    categories.value = res.data || []
  } catch (e) {}
}

function resetSearch() {
  searchForm.medicineName = ''
  searchForm.categoryId = null
  searchForm.efficacy = ''
  pageNum.value = 1
  loadData()
}

/** 查看药品详情 */
function handleDetail(item) {
  currentMedicine.value = item
  buyQuantity.value = 1
  showBuyPanel.value = false
  buyPayMethod.value = '微信支付'
  detailVisible.value = true
}

/** 加入购物车 */
async function handleAddCart(item) {
  try {
    await cartApi.add({ medicineId: item.id, quantity: 1 })
    ElMessage.success('已加入购物车')
  } catch (e) {}
}

/** 从详情页加入购物车 */
async function handleAddCartFromDetail() {
  try {
    await cartApi.add({ medicineId: currentMedicine.value.id, quantity: buyQuantity.value })
    ElMessage.success('已加入购物车')
    detailVisible.value = false
  } catch (e) {}
}

/* ==================== 立即购买 ==================== */
const showBuyPanel = ref(false)
const buyAddressList = ref([])
const buyAddressId = ref(null)
const buyPayMethod = ref('微信支付')
const buyLoading = ref(false)

const buyOriginalTotal = computed(() => {
  const base = Number(getBasePrice(currentMedicine.value))
  return (base * buyQuantity.value).toFixed(2)
})

const buyPayTotal = computed(() => {
  const discounted = Number(getDiscountedPrice(currentMedicine.value))
  return (discounted * buyQuantity.value).toFixed(2)
})

const buyDiscountTotal = computed(() => {
  return (Number(buyOriginalTotal.value) - Number(buyPayTotal.value)).toFixed(2)
})

async function handleDirectBuyOpen() {
  showBuyPanel.value = true
  try {
    const res = await addressApi.getList()
    buyAddressList.value = res.data || []
    const defaultAddr = buyAddressList.value.find(a => a.isDefault === 1)
    buyAddressId.value = defaultAddr ? defaultAddr.id : (buyAddressList.value[0]?.id || null)
  } catch (e) {}
}

async function handleDirectBuyConfirm() {
  if (!buyAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  const addr = buyAddressList.value.find(a => a.id === buyAddressId.value)
  if (!addr) return

  buyLoading.value = true
  try {
    const med = currentMedicine.value
    const basePrice = Number(getBasePrice(med))
    const orderData = {
      order: {
        merchantId: med.merchantId || null,
        orderType: isPurchaser.value ? 2 : 1,
        addressId: buyAddressId.value,
        receiverName: addr.receiverName,
        receiverPhone: addr.receiverPhone,
        receiverAddress: `${addr.province}${addr.city}${addr.district}${addr.detailAddress}`
      },
      items: [{
        medicineId: med.id,
        medicineName: med.medicineName,
        medicineImage: med.image,
        price: basePrice,
        quantity: buyQuantity.value,
        totalPrice: (basePrice * buyQuantity.value).toFixed(2)
      }]
    }

    const createRes = await orderApi.create(orderData)

    const listRes = await orderApi.getList({ pageNum: 1, pageSize: 1 })
    const latestOrder = (listRes.data.list || [])[0]
    if (latestOrder) {
      await orderApi.pay({ id: latestOrder.id, payMethod: buyPayMethod.value })
    }

    ElMessage.success('支付成功')
    detailVisible.value = false
    showBuyPanel.value = false
    loadData()
  } catch (e) {
    ElMessage.error('下单失败，请重试')
  } finally {
    buyLoading.value = false
  }
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-area { margin-bottom: 16px; }
.pagination-area { margin-top: 16px; display: flex; justify-content: flex-end; }
.medicine-card { cursor: pointer; transition: transform 0.2s; }
.medicine-card:hover { transform: translateY(-4px); }
.card-image { margin: -20px -20px 0; overflow: hidden; }
.card-info { padding-top: 12px; }
.card-name { font-size: 14px; color: #001529; margin-bottom: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.card-efficacy { font-size: 12px; color: #8c8c8c; margin-bottom: 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.card-price { margin-bottom: 8px; }
.price { font-size: 18px; font-weight: 700; color: #f5222d; }
.original-price { font-size: 12px; color: #bbb; text-decoration: line-through; margin-left: 4px; }
.promo-tag { margin-right: 4px; vertical-align: middle; }
.unit { font-size: 12px; color: #8c8c8c; }
.card-footer { display: flex; align-items: center; justify-content: space-between; }
.stock { font-size: 12px; color: #8c8c8c; }
.image-placeholder { display: flex; align-items: center; justify-content: center; background: #f5f5f5; color: #d9d9d9; height: 160px; }
.buy-panel {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  padding: 24px;
  height: 100%;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}
.buy-summary-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 14px;
  color: #606266;
}
.buy-label { color: #909399; min-width: 50px; }
.buy-pay-total { padding-top: 16px; border-top: 1px dashed #ebeef5; margin-top: 8px; }
.buy-address-list { display: flex; flex-direction: column; gap: 12px; width: 100%; max-height: 200px; overflow-y: auto; padding-right: 4px; }
.buy-address-item {
  position: relative;
  padding: 12px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(.645,.045,.355,1);
  background: #fafafa;
  overflow: hidden;
}
.buy-address-item:hover { border-color: #c0c4cc; }
.buy-address-item.is-active {
  border-color: #f56c6c;
  background: #fff5f5;
  box-shadow: 0 0 0 1px #f56c6c inset;
}
.addr-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.addr-name { font-weight: 600; margin-right: 8px; color: #303133; font-size: 15px; }
.addr-phone { color: #606266; font-size: 14px; font-family: monospace; }
.addr-detail { font-size: 13px; color: #909399; line-height: 1.5; padding-right: 16px; }

.pay-method-list { display: flex; gap: 12px; flex-wrap: wrap; }
.pay-method-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafafa;
  flex: 1;
  min-width: 140px;
  overflow: hidden;
}
.pay-method-item:hover { border-color: #c0c4cc; }
.pay-method-item.is-active {
  border-color: #f56c6c;
  background: #fff5f5;
  box-shadow: 0 0 0 1px #f56c6c inset;
}
.pay-icon { font-size: 20px; }
.wx-icon { color: #07c160; }
.ali-icon { color: #1677ff; }
.bank-icon { color: #faad14; }
.pay-name { font-size: 14px; color: #303133; font-weight: 500; }

.checked-corner {
  position: absolute;
  right: -16px;
  bottom: -16px;
  width: 32px;
  height: 32px;
  background: #f56c6c;
  transform: rotate(45deg);
  z-index: 1;
}
.checked-icon {
  position: absolute;
  right: 2px;
  bottom: 2px;
  color: #fff;
  font-size: 12px;
  z-index: 2;
  font-weight: bold;
}
.buy-total-area { padding: 12px 0 0 0; }
.empty-address { color: #909399; font-size: 13px; margin-bottom: 12px; text-align: center; padding: 20px 0; background: #fafafa; border-radius: 8px; border: 1px dashed #dcdfe6; }
</style>
