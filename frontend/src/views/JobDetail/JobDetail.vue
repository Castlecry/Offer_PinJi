<template>
  <div class="job-detail">
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="job">
      <h1 class="job-detail-title">{{ job.title }}</h1>
      <div class="job-detail-subTitle">
        <span class="city_info">{{ cityMap[job.cityCode] || job.cityCode }}</span>&nbsp;|
        <span class="job_category">{{ jobCategoryMap[job.jobCategoryId] || job.jobCategoryId }}</span>
      </div>
      <div class="job-detail-description job-detail-block">
        <h2>职位描述</h2>
        <pre class="textContent">{{ job.description }}</pre>
      </div>
      <div class="job-detail-requirement job-detail-block">
        <h2>职位要求</h2>
        <pre class="textContent">{{ job.requirement }}</pre>
      </div>
      <div class="job-detail-info job-detail-block">
        <div>薪资范围：{{ job.salaryMin }} - {{ job.salaryMax }}</div>
        <div>经验要求：{{ job.experienceRequirement }}</div>
        <div>学历要求：{{ job.educationRequirement }}</div>
        <div>招聘人数：{{ job.headcount }}</div>
      </div>
      <div class="job-detail-button job-detail-block">
        <button class="delivery-btn" @click="delivery">投递</button>
      </div>
    </div>
    <div v-else class="error">岗位不存在或加载失败</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import {getJobDetail,applyJob} from "../../api/employment.js";
import {getToken} from "../../utils/auth.js";
import { ElMessage } from 'element-plus';
const jobCategoryMap = {
  1: "技术",
  2: "产品",
  3: "设计",
  4: "运营",
  5: "市场",
  6: "销售",
  7: "人力资源",
  8: "财务"
};
const cityMap = {
  beijing: "北京",
  chengdu: "成都",
  guangzhou: "广州",
  hangzhou: "杭州",
  nanjing: "南京",
  shanghai: "上海",
  shenzhen: "深圳",
  suzhou: "苏州",
  wuhan: "武汉",
  xian: "西安"
};

const route = useRoute();
const job = ref(null);
const loading = ref(true);
const error = ref(false);

const fetchJobDetail = async () => {
  loading.value = true;
  error.value = false;
  loading.value = true;
  try {

    const res = await getJobDetail(route.params.id || route.params.nid);
    job.value = res.data.data || res.data;
  } catch (e) {
    job.value = null;
  }
  loading.value = false;
};

onMounted(() => {
  fetchJobDetail();
});

const delivery = async () => {
  if (!job.value) return;
  const token = getToken();
  if (!token) {
    ElMessage.error('请先登录');
    return;
  }

  try {
    const response = await applyJob(job.value.nid || job.value.id, token);


    // 根据接口返回的code判断是否成功
    if (response.data.code === 200) {
      ElMessage.success(response.data.msg || '申请成功')
    } else {
      ElMessage.error(response.data.msg || '申请失败')
    }
  } catch (e) {
    console.error('投递请求出错:', e);
  }
};
</script>

<style scoped lang="less">
.job-detail {
  width: 800px;
  margin: auto;
  margin-top: 100px;
  line-height: 2em;

  &-title {
    font-size: 2em;
    font-weight: bold;
    margin-bottom: 20px;
  }
  &-subTitle {
    font-size: 1.1em;
    color: #666;
    margin: 20px 0;
  }
  &-description, &-requirement, &-info {
    .textContent {
      white-space: pre-line;
    }
    margin-bottom: 20px;
  }
  &-block {
    h2 {
      margin-bottom: 10px;
    }
    margin: 30px 0;
    .textContent {
      font-size: 1em;
      color: #333;
    }
  }
  &-button {
    width: 200px;
    .delivery-btn {
      width: 100%;
      padding: 10px 0;
      font-size: 1.1em;
      background: #409eff;
      color: #fff;
      border: none;
      border-radius: 4px;
      cursor: pointer;
      transition: background 0.2s;
      &:hover {
        background: #3076c9;
      }
    }
  }
  .loading, .error {
    text-align: center;
    color: #888;
    margin: 60px 0;
    font-size: 1.2em;
  }
}
</style>
