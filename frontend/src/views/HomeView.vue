<script setup>
import { ref, onMounted, watch } from 'vue'
import { getProducts, getCategories } from '@/api/product'

// 筛选条件
const keyword = ref('')
const categoryId = ref(null)
const sort = ref('new')
const page = ref(1)
const size = ref(12)

// 数据
const categories = ref([])
const products = ref([])
const total = ref(0)
const totalPages = ref(0)
const loading = ref(false)

// 加载分类
async function loadCategories() {
  categories.value = await getCategories()
}

// 加载商品
async function loadProducts() {
  loading.value = true
  try {
    const data = await getProducts({
      keyword: keyword.value || undefined,
      categoryId: categoryId.value || undefined,
      sort: sort.value,
      page: page.value,
      size: size.value
    })
    products.value = data.list
    total.value = data.total
    totalPages.value = data.totalPages
  } finally {
    loading.value = false
  }
}

// 搜索
function handleSearch() {
  page.value = 1
  loadProducts()
}

// 切换分类
function handleCategory(id) {
  categoryId.value = categoryId.value === id ? null : id
  page.value = 1
  loadProducts()
}

// 切换排序
function handleSort(val) {
  sort.value = val
  page.value = 1
  loadProducts()
}

// 翻页
function handlePage(val) {
  page.value = val
  loadProducts()
}

onMounted(() => {
  loadCategories()
  loadProducts()
})
</script>

<template>
  <div>
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <div class="search-row">
        <el-input
          v-model="keyword"
          placeholder="搜索商品..."
          class="search-input"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>

        <el-radio-group v-model="sort" @change="handleSort">
          <el-radio-button value="new">新品</el-radio-button>
          <el-radio-button value="sales">销量</el-radio-button>
          <el-radio-button value="price_asc">价格↑</el-radio-button>
          <el-radio-button value="price_desc">价格↓</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 分类标签 -->
      <div class="category-tags">
        <el-tag
          v-for="cat in categories"
          :key="cat.id"
          :type="categoryId === cat.id ? 'danger' : 'info'"
          class="cat-tag"
          effect="plain"
          @click="handleCategory(cat.id)"
        >
          {{ cat.name }}
        </el-tag>
      </div>
    </el-card>

    <!-- 商品网格 -->
    <div v-loading="loading" class="product-grid">
      <el-card
        v-for="p in products"
        :key="p.id"
        class="product-card"
        shadow="hover"
        @click="$router.push(`/product/${p.id}`)"
      >
        <img :src="p.mainImage" :alt="p.title" class="product-img">
        <div class="product-info">
          <h3 class="product-title">{{ p.title }}</h3>
          <p class="product-subtitle">{{ p.subtitle }}</p>
          <div class="product-bottom">
            <span class="price">¥{{ p.price }}</span>
            <span v-if="p.originalPrice && p.originalPrice > p.price" class="original-price">
              ¥{{ p.originalPrice }}
            </span>
            <span class="sales">已售 {{ p.sales }}</span>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!loading && products.length === 0" description="没有找到商品" />

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-if="total > 0"
        :current-page="page"
        :page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="handlePage"
      />
    </div>
  </div>
</template>

<style scoped>
.search-bar { margin-bottom: 20px; }
.search-row { display: flex; gap: 16px; align-items: center; }
.search-input { flex: 1; }
.category-tags { margin-top: 12px; display: flex; flex-wrap: wrap; gap: 8px; }
.cat-tag { cursor: pointer; }

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  min-height: 300px;
}
.product-card { cursor: pointer; transition: transform 0.2s; }
.product-card:hover { transform: translateY(-4px); }
.product-img { width: 100%; height: 220px; object-fit: cover; border-radius: 4px; }
.product-info { padding: 8px 0; }
.product-title {
  font-size: 14px; line-height: 1.4; height: 2.8em;
  overflow: hidden; display: -webkit-box;
  -webkit-line-clamp: 2; -webkit-box-orient: vertical;
}
.product-subtitle { font-size: 12px; color: #999; margin: 4px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-bottom { display: flex; align-items: baseline; gap: 8px; }
.price { font-size: 18px; color: #ff5000; font-weight: bold; }
.original-price { font-size: 12px; color: #999; text-decoration: line-through; }
.sales { font-size: 12px; color: #999; margin-left: auto; }

.pagination { display: flex; justify-content: center; margin: 24px 0; }

@media (max-width: 768px) {
  .product-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
