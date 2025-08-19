<template>
  <div class="products-container">
    <!-- 侧边栏 -->
    <aside 
      class="sidebar" 
      :class="{ 'sidebar-collapsed': isCollapsed }"
    >
      <!-- 收缩/展开按钮 -->
      <div class="toggle-btn" @click="toggleCollapse">
        {{ isCollapsed ? '▶' : '◀' }}
      </div>

      <!-- 导航内容容器（下移避免遮挡） -->
      <div class="sidebar-content">
        <ul class="nav-list">
          <li 
            v-for="(item, index) in navItems" 
            :key="index" 
            :class="{ active: isActive(item.path) }"
            @click="handleNavClick(item.path)"
          >
            <!-- 可选：添加图标 -->
            <span class="nav-icon" v-if="!isCollapsed">{{ item.icon }}</span>
            <span class="nav-label">{{ item.label }}</span>
          </li>
        </ul>
      </div>
    </aside>

    <!-- 主内容区 -->
    <div class="main-content" :style="{ marginLeft: isCollapsed ? '60px' : '200px' }">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';
import { ref, computed } from 'vue';

const router = useRouter();
const isCollapsed = ref(false); // 控制收缩状态

// 导航数据（可自定义图标）
const navItems = ref([
  { label: '个人信息', path: '/products', icon: '👤' },
  { label: '我的简历', path: '/products/myResume', icon: '📄' },
  { label: '投递记录', path: '/products/deliveryRecords', icon: '📊' },
  { label: '设置', path: '/products/settings', icon: '⚙️' }
]);

// 切换收缩状态
const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value;
};

// 导航点击
const handleNavClick = (path) => {
  router.push(path);
};

// 激活状态判断
const isActive = (path) => {
  return router.currentRoute.value.path === path;
};
</script>

<style scoped lang="less">
.products-container {
  display: flex;
  height: 100vh;
  position: relative;
  overflow: hidden;
}

/* 侧边栏基础样式 */
.sidebar {
  width: 200px;
  min-height: 100vh;
  background: linear-gradient(135deg, #81d4fa 0%, #9370db 100%); /* 蓝紫渐变 */
  transition: all 0.3s ease;
  box-shadow: 2px 0 8px rgba(0,0,0,0.1);
  position: fixed;
  left: 0;
  top: 80px; /* 下移避开Logo，可根据实际调整 */
  z-index: 100;
}

/* 收缩状态 */
.sidebar-collapsed {
  width: 60px;
}

/* 收缩/展开按钮 */
.toggle-btn {
  cursor: pointer;
  font-size: 16px;
  background: rgba(255,255,255,0.8);
  width: 32px;
  height: 32px;
  line-height: 32px;
  text-align: center;
  border-radius: 50%;
  margin: 10px auto;
  transition: all 0.2s;
  box-shadow: 0 0 4px rgba(0,0,0,0.1);
}

.toggle-btn:hover {
  background: white;
  transform: scale(1.1);
}

/* 导航内容容器 */
.sidebar-content {
  padding: 20px 0;
}

/* 导航列表 */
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
  background-color: rgba(255,255,255,0.2);
  transform: translateX(4px);
}

.nav-list li.active {
  background-color: rgba(255,255,255,0.3);
  border-right: 4px solid #42a5f5;
}

/* 图标和文字 */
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

/* 收缩时隐藏文字 */
.sidebar-collapsed .nav-label {
  opacity: 0;
  width: 0;
  overflow: hidden;
}

/* 主内容区 */
.main-content {
  flex: 1;
  transition: margin-left 0.3s ease;
  padding: 20px;
  margin-left: 200px;
  overflow-y: auto;
}
</style>