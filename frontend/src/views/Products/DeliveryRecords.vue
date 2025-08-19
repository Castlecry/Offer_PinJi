<template>
  <div class="deliver-records-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>简历投递记录</h1>
      <p>查看您所有的简历投递历史和状态</p>
    </div>

    <!-- 筛选区域 -->
    <div class="filter-bar">
      <select v-model="statusFilter" @change="handleFilterChange">
        <option value="">全部状态</option>
        <option value="pending">投递中</option>
        <option value="accept">同意</option>
        <option value="reject">拒绝</option>
      </select>
      <div class="search-box">
        <input 
          v-model="searchKeyword" 
          type="text" 
          placeholder="搜索公司或职位..."
          @keyup.enter="handleFilterChange"
        >
        <button class="search-btn" @click="handleFilterChange">
          <i class="fa fa-search"></i> 搜索
        </button>
      </div>
    </div>

    <!-- 投递记录列表 -->
    <div class="records-list">
      <!-- 记录项 -->
      <div 
        class="record-item" 
        v-for="(record, index) in filteredRecords" 
        :key="index"
        :class="{ 'highlight-accepted': record.status === 'accept' }"
      >
        <!-- 公司与职位信息 -->
        <div class="record-info">
          <div class="company-info">
            <h3 class="company-name">{{ record.companyName }}</h3>
            <p class="position">{{ record.position }}</p>
          </div>
          
          <!-- 状态标签 -->
          <div class="status-tag" :class="getStatusClass(record.status)">
            {{ getStatusText(record.status) }}
          </div>
        </div>
        
        <!-- 投递详情 -->
        <div class="record-details">
          <div class="detail-item">
            <span class="detail-label">投递时间：</span>
            <span class="detail-value">{{ formatDate(record.deliverTime) }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">最后更新：</span>
            <span class="detail-value">{{ formatDate(record.updateTime) || '无更新' }}</span>
          </div>
          <div class="detail-item" v-if="record.feedback">
            <span class="detail-label">反馈：</span>
            <span class="detail-value">{{ record.feedback }}</span>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="record-actions">
          <button 
            class="delete-btn" 
            @click="handleDelete(record.id)" 
            :disabled="loading"
          >
            删除记录
          </button>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div class="empty-state" v-if="filteredRecords.length === 0 && !loading">
        <i class="fa fa-inbox"></i>
        <p>暂无投递记录</p>
        <button class="create-btn" @click="toJobList">
          去寻找职位
        </button>
      </div>
      
      <!-- 加载状态 -->
      <div class="loading-state" v-if="loading">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getDeliverRecords, deleteDeliverRecord } from '../../api/config/employer';
import { getToken } from '../../utils/auth';

const router = useRouter();

// 状态管理
const loading = ref(true);
const deliverRecords = ref([]); // 原始投递记录
const statusFilter = ref(''); // 状态筛选
const searchKeyword = ref(''); // 搜索关键词

// 页面加载时获取数据
onMounted(() => {
  fetchDeliverRecords();
});

// 调用后端接口获取投递记录（带token）
const fetchDeliverRecords = async () => {
  try {
    loading.value = true;
    const token = getToken();
    const response = await getDeliverRecords(token); // 传token给后端
    if (response.data.code === 200) {
      // 适配后端返回结构，提取需要的字段（根据实际接口返回调整）
      deliverRecords.value = response.data.data.map(item => ({
        id: item.id,
        jobId: item.jobId,
        companyName: item.companyName || '未知公司', // 假设接口返回包含companyName
        jobTitle: item.position || '未知职位',       // 假设接口返回包含position
        status: item.status,
        deliverTime: item.createdAt, // 映射投递时间
        updateTime: item.reviewedAt, // 映射最后更新时间
        feedback: item.reviewNotes,  // 映射反馈
      }));
    } else {
      console.error('获取投递记录失败：', response.msg);
    }
  } catch (err) {
    console.error('接口请求失败：', err);
  } finally {
    loading.value = false;
  }
};

// 删除投递记录（传jobId）
const handleDelete = async (jobId) => {
  try {
    const token=getToken()
    console.log(token,jobId)
    const response = await deleteDeliverRecord(jobId,token); // 传jobId给后端
    if (response.data.code === 200) {
      // 删除成功后重新拉取数据
      await fetchDeliverRecords();
    } else {
      console.error('删除记录失败：', response.msg);
    }
  } catch (err) {
    console.error('删除接口请求失败：', err);
  }
};

// 筛选后的记录
const filteredRecords = computed(() => {
  return deliverRecords.value.filter(record => {
    // 状态筛选（前端映射后的值）
    const statusMatch = !statusFilter.value || record.status === statusFilter.value;
    // 搜索筛选（公司或职位）
    const keywordMatch = !searchKeyword.value 
      || record.companyName.includes(searchKeyword.value)
      || record.position.includes(searchKeyword.value);
    return statusMatch && keywordMatch;
  });
});

// 处理筛选条件变化
const handleFilterChange = () => {
  // 筛选逻辑通过computed自动处理，可添加防抖优化（如需要）
};

// 格式化日期（兼容后端时间戳）
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(Number(dateStr)); // 转换为时间戳
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

// 状态文本映射（适配后端状态）
const getStatusText = (status) => {
  const statusMap = {
    'pending': '投递中',
    'accept': '同意',
    'reject': '拒绝'
  };
  return statusMap[status] || '未知状态';
};

// 状态样式映射（美化版）
const getStatusClass = (status) => {
  const classMap = {
    'pending': 'status-pending',   // 投递中
    'accept': 'status-accept',     // 同意
    'reject': 'status-reject'      // 拒绝
  };
  return classMap[status] || '';
};

// 查看简历
const viewResume = (resumeId) => {
  router.push(`/products/myResume?resumeId=${resumeId}`);
};

// 去职位列表
const toJobList = () => {
  router.push('/jobs');
};
</script>

<style scoped lang="less">
.deliver-records-container {
  padding: 20px 40px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 30px;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
  
  h1 {
    margin: 0;
    color: #333;
    font-size: 24px;
  }
  
  p {
    color: #666;
    margin: 5px 0 0;
  }
}

.filter-bar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  align-items: center;
  
  select {
    padding: 8px 12px;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 14px;
    color: #333;
    background: white;
    min-width: 150px;
    
    &:focus {
      border-color: #81d4fa;
      outline: none;
      box-shadow: 0 0 0 2px rgba(129, 212, 250, 0.2);
    }
  }
}

.search-box {
  display: flex;
  flex: 1;
  min-width: 250px;
  
  input {
    flex: 1;
    padding: 8px 12px;
    border: 1px solid #ddd;
    border-right: none;
    border-radius: 4px 0 0 4px;
    font-size: 14px;
    
    &:focus {
      border-color: #81d4fa;
      outline: none;
    }
  }
}

.search-btn {
  background: linear-gradient(135deg, #81d4fa, #9370db);
  color: white;
  border: none;
  padding: 0 15px;
  border-radius: 0 4px 4px 0;
  cursor: pointer;
  
  &:hover {
    opacity: 0.9;
  }
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.record-item {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  padding: 20px;
  display: flex;
  flex-direction: column;
  transition: transform 0.3s, box-shadow 0.3s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  }
}

/* 同意状态高亮 */
.highlight-accepted {
  border-left: 4px solid #52c41a; 
  box-shadow: 0 4px 12px rgba(82, 196, 26, 0.1);
}

.record-info {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
  gap: 15px;
}

.company-info {
  flex: 1;
  
  .company-name {
    margin: 0 0 5px 0;
    font-size: 18px;
    color: #333;
  }
  
  .position {
    margin: 0;
    font-size: 14px;
    color: #666;
  }
}

.status-tag {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  color: white;
  letter-spacing: 0.5px;
}

/* 状态标签样式（美化版） */
.status-pending {
  background: linear-gradient(90deg, #ffc837, #ffdb70);
}

.status-accept {
  background: linear-gradient(90deg, #52c41a, #a0e78c);
}

.status-reject {
  background: linear-gradient(90deg, #ff4d4f, #ff8686);
}

.record-details {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #eee;
  
  .detail-item {
    display: flex;
    align-items: center;
    font-size: 14px;
    
    .detail-label {
      color: #666;
      margin-right: 5px;
    }
    
    .detail-value {
      color: #333;
    }
  }
}

.record-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.view-btn,
.delete-btn {
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.view-btn {
  background: transparent;
  border: 1px solid #81d4fa;
  color: #81d4fa;
  
  &:hover {
    background: rgba(129, 212, 250, 0.1);
  }
}

.delete-btn {
  background: #ff4d4f;
  border: none;
  color: white;
  
  &:hover {
    background: #f5222d;
  }
  
  &:disabled {
    background: #dcdcdc;
    cursor: not-allowed;
    color: #999;
  }
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  
  i {
    font-size: 48px;
    margin-bottom: 15px;
    color: #ddd;
  }
  
  p {
    margin: 0 0 20px 0;
    font-size: 16px;
  }
}

.create-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #81d4fa, #9370db);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(129, 212, 250, 0.4);
  }
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.spinner {
  width: 40px;
  height: 40px;
  margin: 0 auto 15px;
  border: 4px solid rgba(129, 212, 250, 0.2);
  border-radius: 50%;
  border-top-color: #81d4fa;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>