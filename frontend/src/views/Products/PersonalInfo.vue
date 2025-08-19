<template>
  <div class="profile-container">
    <!-- 加载状态提示（数据未获取时显示） -->
    <div class="loading-container" v-if="isLoading">
      <div class="spinner"></div>
      <p>加载个人信息中...</p>
    </div>

    <!-- 错误提示（获取数据失败时显示） -->
    <div class="error-container" v-if="hasError">
      <p class="error-message">{{ errorMessage }}</p>
      <button class="retry-btn" @click="fetchUserProfile()">重试</button>
    </div>

    <!-- 个人信息内容（数据加载成功后显示） -->
    <div v-else>
      <!-- 顶部个人信息卡片 -->
      <div class="profile-header" :style="gradientStyle">
        <div class="avatar-container">
          <div class="avatar">
            <img src="https://picsum.photos/120/120" alt="个人头像"/>
          </div>
        </div>
        <div class="profile-info">
          <h1>{{ userInfo.realName || '未设置姓名' }}</h1>
          <p class="title">{{ userInfo.position || '求职者' }}</p>
          <div class="contact-info">
            <span>{{ userInfo.phone || '未设置电话' }}</span>
            <span>{{ userInfo.email || '未设置邮箱' }}</span>
          </div>
        </div>
        <div class="edit-btn-container">
          <button class="edit-btn" @click="navigateToSettings">
            <i class="fa fa-edit"></i> 编辑信息
          </button>
        </div>
      </div>

      <!-- 个人信息详情 -->
      <div class="profile-details">
        <!-- 基本信息卡片 -->
        <div class="info-card">
          <h2 class="card-title">基本信息</h2>
          <div class="info-items">
            <div class="info-item">
              <span class="item-label">性别</span>
              <span class="item-value">{{ getGenderText(userInfo.gender) }}</span>
            </div>
            <div class="info-item">
              <span class="item-label">年龄</span>
              <span class="item-value">{{ calculateAge(userInfo.birthday) || '未设置' }}</span>
            </div>
            <div class="info-item">
              <span class="item-label">生日</span>
              <span class="item-value">{{ formatDate(userInfo.birthday) || '未设置' }}</span>
            </div>
            <div class="info-item">
              <span class="item-label">注册时间</span>
              <span class="item-value">{{ formatDate(userInfo.registerDate) }}</span>
            </div>
          </div>
        </div>

        <!-- 教育经历卡片 -->
        <div class="info-card">
          <h2 class="card-title">教育经历</h2>
          <div class="education-items">
            <div v-for="(edu, index) in educationList" :key="index" class="education-item">
              <div class="degree-badge">{{ getDegreeText(edu.degree) }}</div>
              <div class="edu-details">
                <h3>{{ edu.school }}</h3>
                <p class="time-period">{{ formatDateRange(edu.startDate, edu.endDate) }}</p>
                <p class="major">{{ edu.major || '未填写专业' }}</p>
              </div>
            </div>
            <div v-if="educationList.length === 0" class="empty-placeholder">
              暂无教育经历信息
            </div>
          </div>
        </div>

        <!-- 技能标签卡片 -->
        <div class="info-card">
          <h2 class="card-title">专业技能</h2>
          <div class="skills-container">
            <span v-for="(skill, index) in skillsList" :key="index" class="skill-tag">
              {{ skill }}
            </span>
            <div v-if="skillsList.length === 0" class="empty-placeholder">
              暂无技能信息
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref, computed, onMounted} from 'vue';
import {useRouter} from 'vue-router';
// 导入获取用户信息的API（假设从该路径导出）
import {getUserProfile} from '../../api/config/employer';
// 导入存储token的工具（假设用localStorage存储，也可替换为pinia/vuex）
import {getToken} from '../../utils/auth';

const router = useRouter();

// 状态管理
const isLoading = ref(true); // 加载状态
const hasError = ref(false); // 错误状态
const errorMessage = ref(''); // 错误信息

// 用户信息（初始为空，等待API返回后填充）
const userInfo = ref({
  realName: '',
  gender: '',
  birthday: '',
  phone: '',
  email: '',
  position: '',
  registerDate: ''
});

// 教育经历（初始为空）
const educationList = ref([]);

// 技能标签（初始为空）
const skillsList = ref([]);

// 渐变样式计算属性
const gradientStyle = computed(() => ({
  background: 'linear-gradient(135deg, #81d4fa, #9370db)',
  color: 'white'
}));

// 工具方法：格式化日期（显示年月日）
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleDateString('zh-CN', {year: 'numeric', month: 'long', day: 'numeric'});
};

// 工具方法：格式化日期范围（显示年月）
const formatDateRange = (startDate, endDate) => {
  if (!startDate && !endDate) return '';
  if (!endDate) return `${formatYearMonth(startDate)} - 至今`;
  return `${formatYearMonth(startDate)} - ${formatYearMonth(endDate)}`;
};

// 工具方法：只显示年月
const formatYearMonth = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleDateString('zh-CN', {year: 'numeric', month: 'long'});
};

// 工具方法：根据生日计算年龄
const calculateAge = (birthday) => {
  if (!birthday) return '';
  const birthDate = new Date(birthday);
  const ageDiff = Date.now() - birthDate.getTime();
  const ageDate = new Date(ageDiff);
  return Math.abs(ageDate.getUTCFullYear() - 1970);
};

// 工具方法：转换性别文本
const getGenderText = (gender) => {
  const map = {
    'male': '男',
    'female': '女',
    'other': '保密'
  };
  return map[gender] || '未设置';
};

// 工具方法：转换学历文本
const getDegreeText = (degree) => {
  const map = {
    'high': '高中',
    'college': '专科',
    'bachelor': '本科',
    'master': '硕士',
    'phd': '博士'
  };
  return map[degree] || '未知';
};

// 导航到设置页面
const navigateToSettings = () => {
  router.push('/products/settings').catch(err => {
    console.error('跳转设置页失败：', err);
  });
};

// 核心：调用API获取用户信息（携带token）
const fetchUserProfile = async () => {
  // 重置状态
  isLoading.value = true;
  hasError.value = false;
  errorMessage.value = '';

  try {
    // 1. 获取本地存储的token（登录时已保存）
    const token = getToken();
    console.log('当前token:', token);
    if (!token) {
      // 无token：可能登录过期，跳转到登录页
      router.push('/login');
      return;
    }
    // 2. 调用API，携带token请求头
    const response = await getUserProfile(token);
    console.log(response)
    // 3. 处理后端返回的用户数据（假设结构如下）
    // 后端返回示例：{ code: 200, data: { userInfo, educationList, skillsList } }
    if (response.data.code === 200) {
      const {userInfo: info, educationList: eduList, skillsList: skillList} = response.data.data;
      // 更新用户基本信息
      userInfo.value = {
        realName: info.realName || '',
        gender: info.gender || '',
        birthday: info.birthday || '',
        phone: info.phone || '',
        email: info.email || '',
        position: info.position || '求职者',
        registerDate: info.registerDate || ''
      };

      // 更新教育经历
      educationList.value = eduList || [];

      // 更新技能标签
      skillsList.value = skillList || [];
    } else {
      // 后端返回错误（如：用户不存在）
      throw new Error(response.message || '获取个人信息失败');
    }
  } catch (err) {
    // 捕获所有错误（网络异常、token无效等）
    hasError.value = true;
    errorMessage.value = err.message || '加载失败，请重试';
    console.error('获取用户信息出错：', err);
  } finally {
    // 结束加载状态
    isLoading.value = false;
  }
};

// 页面加载时自动获取用户信息
onMounted(() => {
  fetchUserProfile();
});
</script>

<style scoped lang="less">
/* 基础样式保持不变，新增加载和错误状态样式 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: 16px;

  .spinner {
    width: 40px;
    height: 40px;
    border: 4px solid #f3f3f3;
    border-top: 4px solid #9370db;
    border-radius: 50%;
    animation: spin 1s linear infinite;
  }
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: 16px;
  padding: 20px;

  .error-message {
    color: #ff4d4f;
    font-size: 16px;
  }

  .retry-btn {
    padding: 8px 16px;
    background: #9370db;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;
  }
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}
</style>