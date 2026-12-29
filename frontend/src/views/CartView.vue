<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCart, updateQuantity, updateChecked, checkAll, deleteCartItem } from '@/api/cart'
import { createOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useCartStore } from '@/stores/cart'

const cartStore = useCartStore()
const router = useRouter()

const cartItems = ref([])
const loading = ref(false)
const submitting = ref(false)

// ===== 合计（computed 自动计算）=====

// 全选状态
const allChecked = computed(() => {
  return cartItems.value.length > 0 && cartItems.value.every(item => item.checked)
})

// 勾选项数
const checkedCount = computed(() => {
  return cartItems.value.filter(item => item.checked).length
})

// 合计金额（只算勾选的）
const totalAmount = computed(() => {
  return cartItems.value
    .filter(item => item.checked)
    .reduce((sum, item) => {
      return sum + item.productPrice * item.quantity
    }, 0)
    .toFixed(2)
})

// ===== 操作 =====

// 加载购物车
async function loadCart() {
  loading.value = true
  try {
    cartItems.value = await getCart()
    // 计算每个商品小计
    cartItems.value.forEach(item => {
      item.subtotal = (item.productPrice * item.quantity).toFixed(2)
    })
  } finally {
    loading.value = false
  }
}
cartStore.refreshCount()

// 修改数量
async function handleQuantityChange(item, val) {
  await updateQuantity(item.id, val)
  item.subtotal = (item.productPrice * val).toFixed(2)
}

// 勾选/取消
async function handleCheck(item) {
  await updateChecked(item.id, item.checked)
}

// 全选/取消全选
async function handleCheckAll(val) {
  await checkAll(val)
  cartItems.value.forEach(item => { item.checked = val })
}

// 删除
async function handleDelete(item) {
  await ElMessageBox.confirm(
    `确定删除「${item.productTitle}」吗？`,
    '提示',
    { type: 'warning' }
  )
  await deleteCartItem(item.id)
  ElMessage.success('已删除')
  loadCart()
}
cartStore.refreshCount()

// 结算（创建订单）
async function handleCheckout() {
  if (checkedCount.value === 0) {
    ElMessage.warning('请先勾选要购买的商品')
    return
  }

  submitting.value = true
  try {
    const order = await createOrder({
      address: '默认地址（可在订单管理中修改）',
      remark: ''
    })
    ElMessage.success('下单成功！')
    router.push('/orders')
  } finally {
    submitting.value = false
  }
}
cartStore.refreshCount()

onMounted(() => {
  loadCart()
})
</script>

<template>
  <div>
    <h2 class="page-title">🛒 我的购物车</h2>

    <el-card v-loading="loading">
      <!-- 购物车表格 -->
      <template v-if="cartItems.length > 0">
        <el-table :data="cartItems" style="width: 100%">
          <!-- 勾选列 -->
          <el-table-column width="50">
            <template #default="{ row }">
              <el-checkbox v-model="row.checked" @change="handleCheck(row)" />
            </template>
          </el-table-column>

          <!-- 商品信息 -->
          <el-table-column label="商品" min-width="300">
            <template #default="{ row }">
              <div class="product-cell">
                <img
                  :src="row.productImage"
                  :alt="row.productTitle"
                  class="cart-img"
                  @click="router.push(`/product/${row.productId}`)"
                >
                <div class="cart-product-info">
                  <p
                    class="cart-title"
                    @click="router.push(`/product/${row.productId}`)"
                  >
                    {{ row.productTitle }}
                  </p>
                  <p class="cart-stock">库存 {{ row.productStock }}</p>
                </div>
              </div>
            </template>
          </el-table-column>

          <!-- 单价 -->
          <el-table-column label="单价" width="120" align="center">
            <template #default="{ row }">
              <span class="price">¥{{ row.productPrice }}</span>
            </template>
          </el-table-column>

          <!-- 数量 -->
          <el-table-column label="数量" width="160" align="center">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                :max="row.productStock"
                size="small"
                @change="(val) => handleQuantityChange(row, val)"
              />
            </template>
          </el-table-column>

          <!-- 小计 -->
          <el-table-column label="小计" width="120" align="center">
            <template #default="{ row }">
              <span class="subtotal">¥{{ row.subtotal }}</span>
            </template>
          </el-table-column>

          <!-- 操作 -->
          <el-table-column label="操作" width="80" align="center">
            <template #default="{ row }">
              <el-button type="danger" text size="small" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 底部结算栏 -->
        <div class="checkout-bar">
          <div class="checkout-left">
            <el-checkbox
              :model-value="allChecked"
              @change="handleCheckAll"
            >
              全选
            </el-checkbox>
            <span class="info-text">
              已勾选 <strong>{{ checkedCount }}</strong> 件商品
            </span>
          </div>

          <div class="checkout-right">
            <span class="info-text">
              合计：<span class="total-price">¥{{ totalAmount }}</span>
            </span>
            <el-button
              type="danger"
              size="large"
              :disabled="checkedCount === 0"
              :loading="submitting"
              @click="handleCheckout"
            >
              结算（{{ checkedCount }} 件）
            </el-button>
          </div>
        </div>
      </template>

      <!-- 空状态 -->
      <el-empty v-else description="购物车空空如也，去逛逛吧">
        <el-button type="primary" @click="router.push('/')">去购物</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<style scoped>
.page-title { margin-bottom: 16px; color: #333; }

.product-cell {
  display: flex; align-items: center; gap: 12px;
}
.cart-img {
  width: 64px; height: 64px; object-fit: cover;
  border-radius: 4px; cursor: pointer;
}
.cart-title {
  font-size: 14px; color: #333; cursor: pointer;
  display: -webkit-box; -webkit-line-clamp: 2;
  -webkit-box-orient: vertical; overflow: hidden;
}
.cart-title:hover { color: #ff5000; }
.cart-stock { font-size: 12px; color: #999; margin-top: 4px; }

.price { color: #333; }
.subtotal { color: #ff5000; font-weight: bold; }

.checkout-bar {
  margin-top: 16px; padding: 16px;
  background: #f8f8f8; border-radius: 8px;
  display: flex; justify-content: space-between; align-items: center;
}
.checkout-left, .checkout-right {
  display: flex; align-items: center; gap: 16px;
}
.info-text { color: #666; font-size: 14px; }
.total-price {
  font-size: 22px; color: #ff5000; font-weight: bold;
}
</style>
