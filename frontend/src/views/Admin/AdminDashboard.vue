<template>
  <div class="admin-dashboard">
    <aside class="admin-menu">
      <div class="admin-info">
        <img src="/default_logo.png" alt="管理员logo" />
        <h2>管理员后台</h2>
      </div>
      <ul class="nav-list">
        <li :class="{ active: activeMenu === 'applications' }" @click="onMenuSelect('applications')">
          <span class="nav-icon">📋</span>
          <span class="nav-label">职位申请管理</span>
        </li>
        <li :class="{ active: activeMenu === 'users' }" @click="onMenuSelect('users')">
          <span class="nav-icon">👤</span>
          <span class="nav-label">用户管理</span>
        </li>
        <li :class="{ active: activeMenu === 'companies' }" @click="onMenuSelect('companies')">
          <span class="nav-icon">🏢</span>
          <span class="nav-label">企业管理</span>
        </li>
        <li @click="onMenuSelect('logout')">
          <span class="nav-icon">🚪</span>
          <span class="nav-label">退出登录</span>
        </li>
      </ul>
    </aside>
    <div class="admin-content">
      <component :is="currentComponent" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import AdminApplications from './AdminApplications.vue'
import AdminUsers from './AdminUsers.vue'
import AdminCompanies from './AdminCompanies.vue'
// 导入存储token的工具（假设用localStorage存储，也可替换为pinia/vuex）
import {getToken,removeToken} from '../../utils/auth';

const router = useRouter()
const activeMenu = ref('applications')

const currentComponent = computed(() => {
  // 1. 获取本地存储的token（登录时已保存）
  const token = getToken();
  console.log('当前token:', token);
  if (!token) {
    // 无token：可能登录过期，跳转到登录页
    router.push('/login');
    return;
  }
  switch (activeMenu.value) {
    case 'applications': return AdminApplications
    case 'users': return AdminUsers
    case 'companies': return AdminCompanies
    default: return AdminApplications
  }
})

const onMenuSelect = (key) => {
  if (key === 'logout') {
    removeToken()
    router.push('login')
  } else {
    activeMenu.value = key
  }
}
</script>

<style scoped>
.admin-dashboard {
  display: flex;
  height: 100vh;
  position: relative;
  overflow: hidden;
}
.admin-menu {
  width: 200px;
  min-height: 100vh;
  background: linear-gradient(135deg, #81d4fa 0%, #9370db 100%);
  transition: all 0.3s ease;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  position: fixed;
  left: 0;
  top: 0;
  z-index: 100;
  padding: 20px;
  border-top-right-radius: 12px;
  border-bottom-right-radius: 12px;
}
.admin-info {
  text-align: center;
  margin-bottom: 20px;
}
.admin-info img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  margin-bottom: 10px;
}
.admin-info h2 {
  color: #fff;
  font-size: 18px;
}
.nav-list {
  list-style: none;
  padding: 0;
  margin: 0;
}
.nav-list li {
  display: flex;
  align-items: center;
  padding: 12px 15px;
  cursor: pointer;
  margin: 5px 0;
  border-radius: 4px;
  transition: all 0.3s;
}
.nav-list li:hover {
  background-color: rgba(255, 255, 255, 0.2);
  transform: translateX(4px);
}
.nav-list li.active {
  background-color: rgba(255, 255, 255, 0.3);
  border-right: 4px solid #42a5f5;
}
.nav-icon {
  font-size: 18px;
  width: 24px;
  text-align: center;
  color: #42a5f5;
  margin-right: 10px;
}
.nav-label {
  color: #fff;
  white-space: nowrap;
  transition: opacity 0.3s;
}
.admin-content {
  flex: 1;
  padding: 30px;
  background: #f5f6fa;
  overflow-y: auto;
  margin-left: 200px;
}
</style>