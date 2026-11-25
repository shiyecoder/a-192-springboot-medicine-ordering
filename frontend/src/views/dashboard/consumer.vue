<!-- 消费者首页 - 药品商城风格 -->
<template>
  <div class="home">
    <!-- 顶部横幅 -->
    <div class="hero-banner">
      <div class="hero-text">
        <h1>安全购药 · 便捷到家</h1>
        <p>正品保障，品类齐全，为您的健康保驾护航</p>
        <div class="hero-search">
          <el-input v-model="keyword" placeholder="搜索药品名称、功效..." size="large" clearable @keyup.enter="goShop">
            <template #append>
              <el-button type="primary" @click="goShop"><el-icon><Search /></el-icon> 搜索</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="quick-entry">
      <div class="entry-item" v-for="e in entries" :key="e.path" @click="$router.push(e.path)">
        <div class="entry-icon" :style="{ background: e.bg }">
          <el-icon :size="24" color="#fff"><component :is="e.icon" /></el-icon>
        </div>
        <span>{{ e.label }}</span>
      </div>
    </div>

    <!-- 优惠活动 -->
    <section class="section" v-if="promotions.length > 0">
      <div class="section-head">
        <h2>优惠活动</h2>
      </div>
      <el-row :gutter="16">
        <el-col :span="8" v-for="p in promotions" :key="p.id">
          <div class="promo-card" @click="$router.push('/shop')">
            <div class="promo-badge">{{ p.discountRate }}折</div>
            <h4>{{ p.title }}</h4>
            <p>{{ p.description }}</p>
            <div class="promo-target">
              <el-tag v-if="p.medicineName" size="small" type="primary">{{ p.medicineName }}</el-tag>
              <el-tag v-else size="small" type="warning">全场通用</el-tag>
            </div>
          </div>
        </el-col>
      </el-row>
    </section>

    <!-- 热销药品 -->
    <section class="section">
      <div class="section-head">
        <h2>热销药品</h2>
        <el-button text type="primary" @click="$router.push('/shop')">查看更多 &rarr;</el-button>
      </div>
      <el-row :gutter="16">
        <el-col :xs="12" :sm="8" :md="6" v-for="item in hotMedicines" :key="item.id" style="margin-bottom:16px">
          <div class="med-card" @click="goDetail(item)">
            <div class="med-img">
              <el-image :src="item.image ? `/api/file/${item.image}` : ''" fit="cover" style="width:100%;height:160px">
                <template #error><div class="img-ph"><el-icon :size="36"><FirstAidKit /></el-icon></div></template>
              </el-image>
            </div>
            <div class="med-info">
              <div class="med-name">{{ item.medicineName }}</div>
              <div class="med-eff">{{ item.efficacy || '暂无功效说明' }}</div>
              <div class="med-bottom">
                <span class="med-price">¥{{ item.price }}</span>
                <span class="med-sales">已售 {{ item.sales || 0 }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </section>

    <!-- 药品分类 -->
    <section class="section">
      <div class="section-head">
        <h2>药品分类</h2>
      </div>
      <el-row :gutter="16">
        <el-col :span="4" v-for="cat in categories" :key="cat.id" style="margin-bottom:12px">
          <div class="cat-card" @click="goCategory(cat)">
            <el-icon :size="28" color="#2563eb"><Notebook /></el-icon>
            <span>{{ cat.categoryName }}</span>
          </div>
        </el-col>
      </el-row>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { medicineApi, categoryApi, promotionApi } from '../../api'

const router = useRouter()
const keyword = ref('')
const hotMedicines = ref([])
const categories = ref([])
const promotions = ref([])

const entries = [
  { label: '药品购买', path: '/shop', icon: 'ShoppingCart', bg: '#2563eb' },
  { label: '我的订单', path: '/order', icon: 'Document', bg: '#059669' },
  { label: '购物车', path: '/cart', icon: 'ShoppingCartFull', bg: '#d97706' },
  { label: '收货地址', path: '/address', icon: 'Location', bg: '#7c3aed' },
  { label: '用药咨询', path: '/consultation', icon: 'ChatDotRound', bg: '#0891b2' },
  { label: '售后反馈', path: '/feedback', icon: 'Service', bg: '#dc2626' }
]

function goShop() {
  router.push({ path: '/shop', query: keyword.value ? { keyword: keyword.value } : {} })
}
function goDetail(item) {
  router.push('/shop')
}
function goCategory(cat) {
  router.push({ path: '/shop', query: { categoryId: cat.id } })
}

onMounted(async () => {
  try {
    const [topRes, catRes, promoRes] = await Promise.all([
      medicineApi.getTopSales(),
      categoryApi.getAll(),
      promotionApi.getActive()
    ])
    hotMedicines.value = (topRes.data || []).slice(0, 8)
    categories.value = (catRes.data || []).slice(0, 12)
    promotions.value = (promoRes.data || []).slice(0, 3)
  } catch (e) { console.error(e) }
})
</script>

<style scoped>
.home { }

/* ---- 横幅 ---- */
.hero-banner {
  background: linear-gradient(135deg, #1e40af 0%, #2563eb 50%, #3b82f6 100%);
  border-radius: 12px;
  padding: 48px 40px;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
}
.hero-banner::after {
  content: '';
  position: absolute;
  right: -40px;
  top: -40px;
  width: 240px;
  height: 240px;
  background: rgba(255,255,255,.06);
  border-radius: 50%;
}
.hero-text { position: relative; z-index: 1; max-width: 560px; }
.hero-text h1 { font-size: 28px; font-weight: 700; color: #fff; margin-bottom: 8px; }
.hero-text > p { font-size: 15px; color: rgba(255,255,255,.75); margin-bottom: 24px; }
.hero-search { max-width: 480px; }
.hero-search :deep(.el-input__wrapper) { border-radius: 8px; padding: 4px 4px 4px 16px; box-shadow: none; }
.hero-search :deep(.el-input-group__append) { border-radius: 0 8px 8px 0; background: #1d4ed8; border: none; padding: 0 20px; }
.hero-search :deep(.el-input-group__append .el-button) { color: #fff; }

/* ---- 快捷入口 ---- */
.quick-entry {
  display: flex;
  gap: 16px;
  margin-bottom: 28px;
  flex-wrap: wrap;
}
.entry-item {
  flex: 1;
  min-width: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 18px 12px;
  background: #fff;
  border-radius: 10px;
  cursor: pointer;
  transition: all .2s;
  box-shadow: 0 1px 4px rgba(0,0,0,.05);
}
.entry-item:hover { transform: translateY(-3px); box-shadow: 0 4px 12px rgba(0,0,0,.1); }
.entry-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; }
.entry-item span { font-size: 13px; color: #333; font-weight: 500; }

/* ---- 通用区块 ---- */
.section { margin-bottom: 28px; }
.section-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.section-head h2 { font-size: 18px; font-weight: 600; color: #1a1a2e; }

/* ---- 优惠卡片 ---- */
.promo-card {
  background: linear-gradient(135deg, #eff6ff, #dbeafe);
  border-radius: 10px;
  padding: 20px;
  position: relative;
  overflow: hidden;
}
.promo-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: #dc2626;
  color: #fff;
  font-size: 11px;
  padding: 2px 12px;
  border-radius: 0 10px 0 10px;
}
.promo-card { cursor: pointer; transition: transform .2s; }
.promo-card:hover { transform: translateY(-2px); }
.promo-card h4 { font-size: 15px; color: #1e40af; margin-bottom: 6px; }
.promo-card p { font-size: 13px; color: #64748b; line-height: 1.5; }
.promo-target { margin-top: 8px; }

/* ---- 药品卡片 ---- */
.med-card {
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all .2s;
  box-shadow: 0 1px 4px rgba(0,0,0,.05);
}
.med-card:hover { transform: translateY(-3px); box-shadow: 0 6px 16px rgba(0,0,0,.1); }
.med-info { padding: 12px 14px 14px; }
.med-name { font-size: 14px; font-weight: 600; color: #1a1a2e; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.med-eff { font-size: 12px; color: #94a3b8; margin: 4px 0 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.med-bottom { display: flex; align-items: baseline; justify-content: space-between; }
.med-price { font-size: 18px; font-weight: 700; color: #dc2626; }
.med-sales { font-size: 11px; color: #b0b0b0; }
.img-ph { display: flex; align-items: center; justify-content: center; background: #f5f5f5; color: #d9d9d9; height: 160px; }

/* ---- 分类卡片 ---- */
.cat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 18px 8px;
  background: #fff;
  border-radius: 10px;
  cursor: pointer;
  transition: all .2s;
  box-shadow: 0 1px 4px rgba(0,0,0,.05);
}
.cat-card:hover { background: #eff6ff; }
.cat-card span { font-size: 13px; color: #333; }
</style>
