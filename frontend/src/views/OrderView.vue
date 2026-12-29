<script setup>
import { ref, onMounted } from 'vue'
import { getOrders, payOrder, receiveOrder, cancelOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const loading = ref(false)
const statusFilter = ref('')

// 状态映射
const statusMap = {
  PENDING_PAYMENT: { label: '待付款', type: 'warning' },
  PENDING_SHIPMENT: { label: '待发货', type: 'primary' },
  PENDING_RECEIPT: { label: '待收货', type: '' },
  COMPLETED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'info' }
}

// 加载订单
async function loadOrders() {
  loading.value = true
  try {
    const params = {}
    if (statusFilter.value) params.status = statusFilter.value
    orders.value = await getOrders(params)
  } finally {
    loading.value = false
  }
}

// 支付
async function handlePay(order) {
  await ElMessageBox.confirm(`确认支付订单 ${order.orderNo} 吗？`, '模拟支付', { type: 'info' })
  await payOrder(order.id)
  ElMessage.success('支付成功')
  loadOrders()
}

// 确认收货
async function handleReceive(order) {
  await ElMessageBox.confirm('确认已收到商品？', '确认收货', { type: 'info' })
  await receiveOrder(order.id)
  ElMessage.success('已确认收货')
  loadOrders()
}

// 取消订单
async function handleCancel(order) {
  await ElMessageBox.confirm('确定取消此订单吗？库存将恢复。', '取消订单', { type: 'warning' })
  await cancelOrder(order.id)
  ElMessage.success('订单已取消')
  loadOrders()
}

// 切换状态筛选
function handleFilter(status) {
  statusFilter.value = statusFilter.value === status ? '' : status
  loadOrders()
}

onMounted(() => {
  loadOrders()
})
</script>

<template>
  <div>
    <h2 class="page-title">📋 我的订单</h2>

    <!-- 状态筛选 -->
    <div class="filter-bar">
      <el-tag
        v-for="(info, key) in statusMap"
        :key="key"
        :type="statusFilter === key ? 'danger' : 'info'"
        effect="plain"
        class="filter-tag"
        @click="handleFilter(key)"
      >
        {{ info.label }}
      </el-tag>
    </div>

    <!-- 订单列表 -->
    <div v-loading="loading">
      <el-card v-for="order in orders" :key="order.id" class="order-card">
        <!-- 订单头 -->
        <div class="order-header">
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <el-tag :type="statusMap[order.status]?.type || ''">
            {{ statusMap[order.status]?.label || order.status }}
          </el-tag>
        </div>

        <!-- 订单项 -->
        <div
          v-for="item in order.items"
          :key="item.id"
          class="order-item"
        >
          <img :src="item.productImage" class="item-img">
          <div class="item-info">
            <p class="item-title">{{ item.productTitle }}</p>
            <p class="item-price">¥{{ item.productPrice }} × {{ item.quantity }}</p>
          </div>
          <span class="item-subtotal">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</span>
        </div>

        <!-- 订单尾 -->
        <div class="order-footer">
          <div class="order-total">
            共 {{ order.items.length }} 件商品，
            合计：<span class="total-price">¥{{ order.totalAmount }}</span>
          </div>
          <div class="order-actions">
            <!-- 待付款 → 支付 / 取消 -->
            <template v-if="order.status === 'PENDING_PAYMENT'">
              <el-button size="small" @click="handleCancel(order)">取消订单</el-button>
              <el-button type="danger" size="small" @click="handlePay(order)">立即支付</el-button>
            </template>

            <!-- 待收货 → 确认收货 -->
            <template v-if="order.status === 'PENDING_RECEIPT'">
              <el-button type="success" size="small" @click="handleReceive(order)">确认收货</el-button>
            </template>

            <!-- 待发货 → 提示 -->
            <template v-if="order.status === 'PENDING_SHIPMENT'">
              <el-button size="small" disabled>等待卖家发货</el-button>
            </template>
          </div>
        </div>
      </el-card>

      <!-- 空状态 -->
      <el-empty
        v-if="!loading && orders.length === 0"
        description="暂无订单"
      />
    </div>
  </div>
</template>

<style scoped>
.page-title { margin-bottom: 16px; }

.filter-bar {
  margin-bottom: 16px;
  display: flex; gap: 8px; flex-wrap: wrap;
}
.filter-tag { cursor: pointer; }

.order-card { margin-bottom: 16px; }
.order-header {
  display: flex; justify-content: space-between; align-items: center;
  padding-bottom: 12px; margin-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}
.order-no { color: #666; font-size: 13px; }

.order-item {
  display: flex; align-items: center; gap: 12px;
  padding: 8px 0;
}
.item-img {
  width: 60px; height: 60px; object-fit: cover;
  border-radius: 4px;
}
.item-info { flex: 1; }
.item-title { font-size: 14px; color: #333; }
.item-price { font-size: 12px; color: #999; margin-top: 4px; }
.item-subtotal { color: #333; font-size: 14px; }

.order-footer {
  display: flex; justify-content: space-between; align-items: center;
  padding-top: 12px; margin-top: 12px;
  border-top: 1px solid #f0f0f0;
}
.order-total { color: #666; font-size: 14px; }
.total-price { color: #ff5000; font-size: 18px; font-weight: bold; }
.order-actions { display: flex; gap: 8px; }
</style>
