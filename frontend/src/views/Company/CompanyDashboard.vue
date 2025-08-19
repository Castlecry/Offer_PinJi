<template>
  <div class="company-dashboard">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="company-info">
        <img :src="companyLogo" alt="企业logo" />
        <h2>{{ companyName }}</h2>
      </div>
      <ul class="nav-list">
        <li :class="{ active: currentTab === 'companyDetails' }" @click="currentTab = 'companyDetails'">
          <span class="nav-icon">📋</span>
          <span class="nav-label">企业详情</span>
        </li>
        <li :class="{ active: currentTab === 'jobManagement' }" @click="currentTab = 'jobManagement'">
          <span class="nav-icon">💼</span>
          <span class="nav-label">职位管理</span>
        </li>
        <li :class="{ active: currentTab === 'applicantManagement' }" @click="currentTab = 'applicantManagement'">
          <span class="nav-icon">👨‍💼</span>
          <span class="nav-label">应聘者管理</span>
        </li>
      </ul>
    </aside>
    <!-- 主内容区 -->
    <div class="main-content">
      <component
        :is="currentTabComponent"
        v-model:companyName="companyName"
        v-model:companyLogo="companyLogo"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import CompanyDetails from './CompanyDetails.vue'
import JobManagement from './JobManagement.vue'
import ApplicantManagement from './ApplicantManagement.vue'
import {getToken} from '../../utils/auth';
import { useRouter } from 'vue-router';

const companyLogo = ref('/default_logo.png')
const companyName = ref('企业名称')
const currentTab = ref('companyDetails')

const router = useRouter()
const currentTabComponent = computed(() => {
  // 1. 获取本地存储的token（登录时已保存）
  const token = getToken();
  console.log('当前token:', token);
  if (!token) {
    // 无token：可能登录过期，跳转到登录页
    router.push('/login');
    return;
  }
  switch (currentTab.value) {
    case 'companyDetails':
      return CompanyDetails
    case 'jobManagement':
      return JobManagement
    case 'applicantManagement':
      return ApplicantManagement
    default:
      return CompanyDetails
  }
})
</script>

<style scoped lang="less">
.company-dashboard {
  display: flex;
  height: 100vh;
  position: relative;
  overflow: hidden;
}
.sidebar {
  width: 200px;
  min-height: 100vh;
  background: linear-gradient(135deg, #81d4fa 0%, #9370db 100%);
  transition: all 0.3s ease;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  position: fixed;
  left: 0;
  top: 65px;
  z-index: 100;
  padding: 20px;
}
.company-info {
  text-align: center;
  margin-bottom: 20px;
  img {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    margin-bottom: 10px;
  }
  h2 {
    color: #fff;
    font-size: 18px;
  }
}
.nav-list {
  list-style: none;
  padding: 0;
  margin: 0;
  li {
    display: flex;
    align-items: center;
    padding: 12px 15px;
    cursor: pointer;
    margin: 5px 0;
    border-radius: 4px;
    transition: all 0.3s;
    &:hover {
      background-color: rgba(255, 255, 255, 0.2);
      transform: translateX(4px);
    }
    &.active {
      background-color: rgba(255, 255, 255, 0.3);
      border-right: 4px solid #42a5f5;
    }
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
}
.main-content {
  flex: 1;
  transition: margin-left 0.3s ease;
  padding: 20px;
  margin-left: 200px;
  margin-top: 20px;
  overflow-y: auto;
}
</style>