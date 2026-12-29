<script setup>
import { ref, onMounted } from 'vue'
import { getSellerProducts, createProduct, updateProduct, toggleProductStatus } from '@/api/seller'
import { getCategories } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const products = ref([])
const categories = ref([])
const loading = ref(false)

// 弹窗状态
const dialogVisible = ref(false)
const dialogTitle = ref('新增商品')
const isEdit = ref(false)
const submitting = ref(false)

// 商品表单
const form = ref({
  id: null,
  title: '',
  subtitle: '',
  categoryId: null,
  price: 0,
  originalPrice: 0,
  stock: 0,
  mainImage: '',
  detail: ''
})

// 加载商品列表
async function loadProducts() {
  loading.value = true
  try {
    products.value = await getSellerProducts()
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

// 加载分类
async function loadCategories() {
  categories.value = await getCategories()
}

// 打开新增弹窗
function openCreate() {
  dialogTitle.value = '新增商品'
  isEdit.value = false
  form.value = {
    id: null, title: '', subtitle: '', categoryId: null,
    price: 0, originalPrice: 0, stock: 0, mainImage: '', detail: ''
  }
  dialogVisible.value = true
}

// 打开编辑弹窗
function openEdit(row) {
  dialogTitle.value = '编辑商品'
  isEdit.value = true
  form.value = {
    id: row.id,
    title: row.title,
    subtitle: row.subtitle || '',
    categoryId: row.categoryId,
    price: row.price,
    originalPrice: row.originalPrice || 0,
    stock: row.stock,
    mainImage: row.mainImage || '',
    detail: row.detail || ''
  }
  dialogVisible.value = true
}

// 提交表单
async function handleSubmit() {
  if (!form.value.title || !form.value.categoryId || form.value.price <= 0) {
    ElMessage.warning('请填写完整（标题/分类/价格必填）')
    return
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateProduct(form.value.id, form.value)
      ElMessage.success('已更新')
    } else {
      await createProduct(form.value)
      ElMessage.success('已上架')
    }
    dialogVisible.value = false
    loadProducts()
  } finally {
    submitting.value = false
  }
}

// 上架/下架
async function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '上架' : '下架'
  await ElMessageBox.confirm(`确定${action}「${row.title}」吗？`, '提示', { type: 'warning' })
  await toggleProductStatus(row.id, newStatus)
  ElMessage.success(`已${action}`)
  loadProducts()
}

onMounted(() => {
  loadProducts()
  loadCategories()
})
</script>

<template>
  <div>
    <div class="page-header">
      <h2>📦 我的商品管理</h2>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon> 新增商品
      </el-button>
    </div>

    <el-card v-loading="loading">
      <el-table :data="products" style="width: 100%">
        <el-table-column label="商品" min-width="280">
          <template #default="{ row }">
            <div class="product-cell">
              <img :src="row.mainImage" class="product-img">
              <div>
                <p class="product-title">{{ row.title }}</p>
                <p class="product-subtitle">{{ row.subtitle }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="分类" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.categoryName }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="价格" width="100" align="center">
          <template #default="{ row }">
            <span class="price">¥{{ row.price }}</span>
          </template>
        </el-table-column>

        <el-table-column label="库存" width="80" align="center" prop="stock" />
        <el-table-column label="销量" width="80" align="center" prop="sales" />

        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="商品标题" maxlength="200" />
        </el-form-item>

        <el-form-item label="副标题">
          <el-input v-model="form.subtitle" placeholder="商品卖点" maxlength="300" />
        </el-form-item>

        <el-form-item label="分类" required>
          <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>

        <div class="form-row">
          <el-form-item label="售价" required>
            <el-input-number v-model="form.price" :min="0.01" :precision="2" style="width: 160px" />
          </el-form-item>

          <el-form-item label="原价">
            <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 160px" />
          </el-form-item>
        </div>

        <el-form-item label="库存" required>
          <el-input-number v-model="form.stock" :min="0" style="width: 160px" />
        </el-form-item>

        <el-form-item label="图片URL">
          <el-input v-model="form.mainImage" placeholder="https://..." />
        </el-form-item>

        <el-form-item label="商品描述">
          <el-input v-model="form.detail" type="textarea" :rows="4" placeholder="商品详情描述" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ isEdit ? '保存修改' : '上架商品' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px;
}

.product-cell {
  display: flex; align-items: center; gap: 12px;
}
.product-img {
  width: 56px; height: 56px; object-fit: cover;
  border-radius: 4px; flex-shrink: 0;
}
.product-title { font-size: 14px; color: #333; }
.product-subtitle { font-size: 12px; color: #999; margin-top: 2px; }

.price { color: #ff5000; font-weight: bold; }

.form-row { display: flex; gap: 16px; }
</style>
