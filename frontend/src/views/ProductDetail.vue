<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProduct } from '@/api/product'
import { addToCart } from '@/api/cart'
import { getProductReviews, createReview } from '@/api/review'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const product = ref(null)
const loading = ref(false)
const quantity = ref(1)
const activeTab = ref('detail')

// 评价数据
const reviews = ref([])
const reviewTotal = ref(0)
const avgRating = ref('0.0')
const reviewPage = ref(1)
const reviewSize = ref(10)
const reviewLoading = ref(false)

// 评价表单
const reviewForm = ref({ rating: 5, content: '', orderId: 0 })
const reviewDialogVisible = ref(false)
const submittingReview = ref(false)

// ===== 商品 =====

async function loadProduct() {
  loading.value = true
  try {
    product.value = await getProduct(route.params.id)
  } catch {
    ElMessage.error('商品不存在或已下架')
    router.push('/')
  } finally {
    loading.value = false
  }
}

const canBuy = computed(() => product.value && product.value.stock > 0)

// ===== 评价 =====

async function loadReviews() {
  reviewLoading.value = true
  try {
    const data = await getProductReviews(route.params.id, {
      page: reviewPage.value,
      size: reviewSize.value
    })
    reviews.value = data.list
    reviewTotal.value = data.total
    avgRating.value = data.avgRating
  } finally {
    reviewLoading.value = false
  }
}

function handleReviewPage(val) {
  reviewPage.value = val
  loadReviews()
}

function openReviewDialog() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  reviewForm.value = { rating: 5, content: '', orderId: 0 }
  reviewDialogVisible.value = true
}

async function handleSubmitReview() {
  if (!reviewForm.value.content) {
    ElMessage.warning('请填写评价内容')
    return
  }
  submittingReview.value = true
  try {
    await createReview(route.params.id, {
      orderId: reviewForm.value.orderId || 0,
      rating: reviewForm.value.rating,
      content: reviewForm.value.content
    })
    ElMessage.success('评价成功')
    reviewDialogVisible.value = false
    loadReviews()
  } catch {
    // 拦截器已提示（如"已评价过"）
  } finally {
    submittingReview.value = false
  }
}

// ===== 购物车 =====

async function handleAddToCart() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    await addToCart({ productId: product.value.id, quantity: quantity.value })
    ElMessage.success('已加入购物车')
  } catch { /* 拦截器已提示 */ }
}

async function handleBuyNow() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    await addToCart({ productId: product.value.id, quantity: quantity.value })
    router.push('/cart')
  } catch { /* 拦截器已提示 */ }
}

onMounted(() => {
  loadProduct()
  loadReviews()
})
</script>

<template>
  <div v-loading="loading">
    <template v-if="product">
      <!-- 面包屑 -->
      <el-breadcrumb class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.categoryName }}</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.title }}</el-breadcrumb-item>
      </el-breadcrumb>

      <!-- 主体：左图右信息 -->
      <el-card class="product-main">
        <div class="product-layout">
          <!-- 左侧：商品图片 -->
          <div class="product-gallery">
            <img :src="product.mainImage" :alt="product.title" class="main-img">
            <div v-if="product.images && product.images.length > 0" class="img-list">
              <img
                v-for="(img, i) in product.images"
                :key="i"
                :src="img"
                class="thumb"
                :class="{ active: img === product.mainImage }"
                @click="product.mainImage = img"
              >
            </div>
          </div>

          <!-- 右侧：商品信息 -->
          <div class="product-info">
            <h1 class="title">{{ product.title }}</h1>
            <p class="subtitle">{{ product.subtitle }}</p>

            <!-- 价格区 -->
            <div class="price-box">
              <span class="label">价格</span>
              <span class="price">¥{{ product.price }}</span>
              <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
                ¥{{ product.originalPrice }}
              </span>
            </div>

            <!-- 评分/销量/库存 -->
            <div class="info-row">
              <span class="rating-badge">⭐ {{ avgRating }} 分</span>
              <span>销量：{{ product.sales }}</span>
              <span>库存：{{ product.stock }}</span>
            </div>

            <div class="info-row">
              <span>店铺：{{ product.shopName }}</span>
            </div>

            <!-- 数量选择 -->
            <div class="quantity-row">
              <span class="label">数量</span>
              <el-input-number
                v-model="quantity"
                :min="1"
                :max="product.stock"
                :disabled="!canBuy"
              />
            </div>

            <!-- 操作按钮 -->
            <div class="actions">
              <el-button type="primary" size="large" :disabled="!canBuy" @click="handleAddToCart">
                <el-icon><ShoppingCart /></el-icon> 加入购物车
              </el-button>
              <el-button type="danger" size="large" :disabled="!canBuy" @click="handleBuyNow">
                立即购买
              </el-button>
              <el-tag v-if="!canBuy" type="info" class="stock-tag">已售罄</el-tag>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 详情 / 评价 Tab -->
      <el-card class="product-tabs">
        <el-tabs v-model="activeTab">
          <!-- 商品详情 -->
          <el-tab-pane label="商品详情" name="detail">
            <div class="detail-content" v-if="product.detail" v-html="product.detail" />
            <div class="detail-content" v-else>
              <p>{{ product.subtitle }}</p>
              <img :src="product.mainImage" class="detail-img">
            </div>
          </el-tab-pane>

          <!-- 商品评价 -->
          <el-tab-pane :label="`商品评价（${reviewTotal}）`" name="reviews">
            <div v-loading="reviewLoading">
              <!-- 评价头部 -->
              <div class="review-header">
                <div class="avg-rating">
                  <span class="big-rating">{{ avgRating }}</span>
                  <span class="rating-label">综合评分</span>
                </div>
                <el-button type="primary" plain @click="openReviewDialog">
                  <el-icon><EditPen /></el-icon> 写评价
                </el-button>
              </div>

              <!-- 评价列表 -->
              <div v-for="review in reviews" :key="review.id" class="review-item">
                <div class="review-user">
                  <el-avatar size="small">{{ (review.nickname || 'U')[0] }}</el-avatar>
                  <span class="review-name">{{ review.nickname || review.username }}</span>
                  <el-rate :model-value="review.rating" disabled size="small" />
                </div>
                <p class="review-content">{{ review.content }}</p>
                <p class="review-time">{{ review.createdAt }}</p>
              </div>

              <!-- 空评价 -->
              <el-empty v-if="!reviewLoading && reviews.length === 0" description="暂无评价，快来第一个评价吧" />

              <!-- 评价分页 -->
              <div class="review-pagination">
                <el-pagination
                  v-if="reviewTotal > reviewSize"
                  :current-page="reviewPage"
                  :page-size="reviewSize"
                  :total="reviewTotal"
                  layout="prev, pager, next"
                  @current-change="handleReviewPage"
                />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>

      <!-- 写评价弹窗 -->
      <el-dialog v-model="reviewDialogVisible" title="写评价" width="500px">
        <el-form label-width="80px">
          <el-form-item label="评分">
            <el-rate v-model="reviewForm.rating" show-text :texts="['很差','较差','一般','较好','很好']" />
          </el-form-item>
          <el-form-item label="评价内容">
            <el-input
              v-model="reviewForm.content"
              type="textarea"
              :rows="4"
              placeholder="分享你的使用体验..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="reviewDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submittingReview" @click="handleSubmitReview">
            提交评价
          </el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<style scoped>
.breadcrumb { margin-bottom: 16px; }
.product-main { margin-bottom: 20px; }
.product-layout { display: flex; gap: 32px; }

.product-gallery { width: 420px; flex-shrink: 0; }
.main-img {
  width: 100%; height: 420px; object-fit: cover;
  border-radius: 8px; border: 1px solid #eee;
}
.img-list { display: flex; gap: 8px; margin-top: 8px; overflow-x: auto; }
.thumb {
  width: 64px; height: 64px; object-fit: cover;
  border-radius: 4px; cursor: pointer;
  border: 2px solid transparent;
}
.thumb.active { border-color: #ff5000; }

.product-info { flex: 1; }
.title { font-size: 22px; line-height: 1.4; color: #333; }
.subtitle { color: #999; margin: 8px 0 16px; font-size: 14px; }

.price-box {
  background: #fff3ee; padding: 16px; border-radius: 8px;
  display: flex; align-items: baseline; gap: 12px;
}
.price-box .label { color: #999; font-size: 14px; }
.price { font-size: 32px; color: #ff5000; font-weight: bold; }
.original-price { font-size: 14px; color: #999; text-decoration: line-through; }

.info-row { margin: 12px 0; color: #666; font-size: 14px; display: flex; gap: 24px; }
.rating-badge {
  background: #fff3ee; color: #ff5000; font-weight: bold;
  padding: 2px 10px; border-radius: 12px;
}

.quantity-row { margin: 16px 0; display: flex; align-items: center; gap: 12px; }
.quantity-row .label { color: #999; font-size: 14px; }

.actions { margin-top: 24px; display: flex; align-items: center; gap: 12px; }
.stock-tag { margin-left: 8px; }

.product-tabs { margin-bottom: 20px; }
.detail-content { line-height: 1.8; color: #555; }
.detail-img { max-width: 100%; margin-top: 12px; border-radius: 8px; }

/* 评价样式 */
.review-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 20px; padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}
.avg-rating { display: flex; align-items: baseline; gap: 8px; }
.big-rating { font-size: 36px; color: #ff5000; font-weight: bold; }
.rating-label { color: #999; font-size: 14px; }

.review-item {
  padding: 16px 0; border-bottom: 1px solid #f8f8f8;
}
.review-user {
  display: flex; align-items: center; gap: 8px; margin-bottom: 8px;
}
.review-name { font-size: 14px; color: #333; font-weight: 500; }
.review-content { color: #555; line-height: 1.6; font-size: 14px; }
.review-time { color: #bbb; font-size: 12px; margin-top: 8px; }

.review-pagination { display: flex; justify-content: center; margin-top: 16px; }

@media (max-width: 768px) {
  .product-layout { flex-direction: column; }
  .product-gallery { width: 100%; }
}
</style>