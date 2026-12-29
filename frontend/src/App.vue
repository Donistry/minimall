<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)
const isSeller = computed(() => {
  const role = userStore.userInfo?.role
  return role === 'SELLER' || role === 'ADMIN'
})

function logout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<template>
  <div id="app">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-inner">
        <router-link to="/" class="logo">🛒 MiniMall</router-link>

        <div class="nav-right">
          <router-link to="/cart">
            <el-icon><ShoppingCart /></el-icon> 购物车
          </router-link>

          <template v-if="isLoggedIn">
            <router-link to="/orders">
              <el-icon><List /></el-icon> 我的订单
            </router-link>

            <!-- 卖家专属入口 -->
            <router-link v-if="isSeller" to="/seller">
              <el-icon><Shop /></el-icon> 商品管理
            </router-link>

            <el-dropdown>
              <span class="nav-item">
                <el-icon><User /></el-icon> {{ userStore.username }}
                <el-tag v-if="isSeller" size="small" type="warning" class="role-tag">卖家</el-tag>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/orders')">我的订单</el-dropdown-item>
                  <el-dropdown-item v-if="isSeller" @click="router.push('/seller')">商品管理</el-dropdown-item>
                  <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>

          <template v-else>
            <router-link to="/login">
              <el-icon><User /></el-icon> 登录
            </router-link>
            <router-link to="/register">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      <p>MiniMall · 学习项目 · Vue3 + Spring Boot + MySQL</p>
    </footer>
  </div>
</template>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; background: #f5f5f5; }
a { text-decoration: none; color: inherit; }
</style>

<style scoped>
.header {
  background: #fff; border-bottom: 2px solid #ff5000;
  position: sticky; top: 0; z-index: 100;
}
.header-inner {
  max-width: 1200px; margin: 0 auto; padding: 12px 20px;
  display: flex; justify-content: space-between; align-items: center;
}
.logo { font-size: 24px; font-weight: bold; color: #ff5000; }
.nav-right { display: flex; align-items: center; gap: 20px; }
.nav-right a, .nav-item {
  color: #333; font-size: 14px;
  display: flex; align-items: center; gap: 4px; cursor: pointer;
}
.nav-right a:hover { color: #ff5000; }
.role-tag { margin-left: 4px; }
.main { max-width: 1200px; margin: 20px auto; padding: 0 20px; min-height: 70vh; }
.footer { text-align: center; padding: 20px; color: #999; font-size: 13px; }
</style>