<template>
  <div class="jobs">
    <div class="banner">和优秀的人，做有挑战的事</div>

    <!-- 搜索 -->
    <div ref="searchBar" :class="{ fixedTop: searchBarFixedTop }" class="search-wrapper">
      <input-search
          :size="searchBarFixedTop ? 'small' : 'medium'"
          placeholder="搜索职位"
          v-model="searchKeyword"
          @search="filterJobs"
      ></input-search>
    </div>

    <div class="main clearfix">
      <!-- 侧边栏过滤选择 -->
      <div class="clearfix aside-filter">
        <div class="header">
          <span>选择</span>
          <span :class="{ clearable }" class="clear" @click="clearFilter">清空</span>
        </div>
        <div class="job-category job-filter-block">
          <div class="title"></div>
          <checkbox-transfer
              title="职位"
              ref="jobCategory"
              v-model="job_category_id_list"
              :props="{ key: 'nid', label: 'name' }"
              :data="jobCategories"
          ></checkbox-transfer>
        </div>
        <div class="job-city job-filter-block">
          <div class="title"></div>
          <checkbox-transfer
              title="城市"
              ref="location"
              v-model="location_code_list"
              :props="{ key: 'code', label: 'name' }"
              :data="jobCities"
          ></checkbox-transfer>
        </div>
      </div>
      <!-- 主体内容 -->
      <div class="content" v-loading:#ffffff7d.scrollFixed="loading">
        <h2 class="content-title">开启新的职位 ({{ filteredJobs.length }})</h2>
        <ul class="content-list">
          <li
              class="content-item"
              v-for="item in pagedJobs"
              :key="item.nid"
              @click="goToJobDetail(item.nid)"
              style="cursor:pointer"
          >
            <h3 class="title">{{ item.title }}</h3>
            <div class="subTitle">
              <span class="city">{{ cityMap[item.cityCode] || item.cityCode }}</span>&nbsp;|
              <span class="job_category">{{ jobCategoryMap[item.jobCategoryId] || item.jobCategoryId }}</span>
            </div>
            <p class="desc">{{ item.description }}</p>
          </li>
        </ul>
        <el-pagination
            class="pager"
            v-model:current-page="pageOperation.page"
            v-model:page-size="pageOperation.limit"
            :background="false"
            layout="prev, pager, next, jumper"
            :total="filteredJobs.length"
            @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch,getCurrentInstance} from "vue";
import { useRoute, useRouter } from "vue-router";
import { getOffsetTop } from "../../helper/utilities.js";
import EventBus from "../../helper/EventBus/index.js";
import InputSearch from '../../components/Input-Search.vue'
import CheckboxTransfer from "../../components/Checkbox-Transfer.vue";
import Loading from "../../components/Loading/index.js";
import {getActiveJobs} from "../../api/employment.js";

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

const router = useRouter();
const route = useRoute();
const { proxy } = getCurrentInstance?.() || {};
let positionY = 0;
let searchBarClientHeight = 0;
const searchBarFixedTop = ref(false);

// 筛选条件
const job_category_id_list = ref([]);
const location_code_list = ref([]);
const searchKeyword = ref("");

// 全部岗位数据
const allJobs = ref([]);
// 前端筛选后的岗位
const filteredJobs = ref([]);
// 岗位种类和城市列表（由 allJobs 自动生成）
const jobCategories = ref([]);
const jobCities = ref([]);
// 加载状态
const loading = ref(false);

// 分页
const pageOperation = ref({
  limit: 5,
  page: 1
});

// 计算属性：当前页岗位
const pagedJobs = computed(() => {
  const start = (pageOperation.value.page - 1) * pageOperation.value.limit;
  const end = start + pageOperation.value.limit;
  return filteredJobs.value.slice(start, end);
});

// 计算属性：是否可清空筛选
const clearable = computed(() => {
  return (
      job_category_id_list.value.length !== 0 || location_code_list.value.length !== 0
  );
});

const searchBar = ref("");

// 获取全部岗位数据
const fetchAllJobs = async () => {
  loading.value = true;
  let res = await getActiveJobs();

  allJobs.value = res.data.data || [];
  // 生成分类和城市列表
  jobCategories.value = Array.from(
      new Map(
          allJobs.value.map(j => [
            j.jobCategoryId,
            { nid: j.jobCategoryId, name: jobCategoryMap[j.jobCategoryId] || `类别${j.jobCategoryId}` }
          ])
      ).values()
  );
  jobCities.value = Array.from(
      new Map(
          allJobs.value.map(j => [
            j.cityCode,
            { code: j.cityCode, name: cityMap[j.cityCode] || j.cityCode }
          ])
      ).values()
  );
  filterJobs();
  loading.value = false;
};

// 前端筛选逻辑
const filterJobs = () => {
  let jobs = allJobs.value;
  if (job_category_id_list.value.length) {
    jobs = jobs.filter(j => job_category_id_list.value.includes(j.jobCategoryId));
  }
  if (location_code_list.value.length) {
    jobs = jobs.filter(j => location_code_list.value.includes(j.cityCode));
  }
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.trim().toLowerCase();
    jobs = jobs.filter(j =>
        j.title.toLowerCase().includes(keyword) ||
        (j.description && j.description.toLowerCase().includes(keyword))
    );
  }
  filteredJobs.value = jobs;
  // 重置分页
  pageOperation.value.page = 1;
};

// 监听筛选条件变化
watch([job_category_id_list, location_code_list, searchKeyword], filterJobs);

// 分页切换
const handleCurrentChange = (page) => {
  pageOperation.value.page = page;
};

// 清空筛选
const clearFilter = () => {
  job_category_id_list.value = [];
  location_code_list.value = [];
};

// 跳转到岗位详情页
const goToJobDetail = async (nid) => {
  router.push({ name: 'jobDetail', params: { id: nid } });
};

// mounted
onMounted(() => {
  proxy?.$nextTick(() => {
    positionY = getOffsetTop(document.body, searchBar.value);
    searchBarClientHeight = searchBar.value?.clientHeight || 0;
  });

  const onPageScroll = () => {
    searchBarFixedTop.value =
        window.scrollY > positionY - searchBarClientHeight / 2;
  };

  window.addEventListener("scroll", onPageScroll);
  EventBus.on("hook:destroyed", () => {
    window.removeEventListener("scroll", onPageScroll);
  });

  fetchAllJobs();
  Loading.show();
  Promise.resolve().then(() => {
    Loading.close();
  });
});
</script>


<style scoped lang="less">
.banner {
  height: 400px;
  line-height: 400px;
  color: #fff;
  width: 100%;
  min-width: @main-width;
  background-image: url("//sf1-ttcdn-tos.pstatp.com/obj/ttfe/ATSX/mainland/joblistbanner2x.jpg");
  background-size: cover;
  background-repeat: no-repeat;
  background-position: center;
  text-align: center;
  font-size: @font-size-larger;
}

.search-wrapper {
  position: absolute;
  width: 100%;
  padding: 0 200px;
  transform: translateY(-50%);
  z-index: 100;

  &.fixedTop {
    position: fixed;
    box-shadow: 0 5px 4px rgba(0, 0, 0, 0.1);
    top: 0;
    padding: 20px 130px;
    z-index: 1000;
    background-color: #fff;
    transform: translateY(0);
  }
}

.main {
  width: @main-width;
  margin: 0 auto;
  margin-top: 100px;
  padding: 0 100px 0 200px;

  .aside-filter {
    float: left;
    width: 300px;
    padding-right: 20px;

    .header {
      font-size: 14px;
      display: flex;
      justify-content: space-between;
      margin-bottom: 20px;
      border-bottom: 1px solid @border-lighter-color;
      padding-bottom: 10px;
      width: 100%;

      .clear {
        &.clearable {
          color: @main-color;
          cursor: pointer;
        }
      }
    }

    .job-filter-block {
      margin-bottom: 40px;
    }
  }

  .content {
    min-height: 500px;
    padding-left: 20px;
    border-left: 1px solid @border-lighter-color;
    margin-left: 300px;
    position: relative;

    &-title {
      margin-bottom: 30px;
      margin-left: 20px;
    }

    &-item {
      margin-bottom: 10px;
      padding: 10px 20px;
      cursor: pointer;

      .title {
        margin: 12px 0;
      }

      .subTitle {
        color: @regular-text-color;
      }

      .desc {
        white-space: pre-line;
        font-size: 14px;
        color: @secondary-text-color;
        text-overflow: clip;
      }

      &:hover {
        border-radius: 3px;
        background: #fff;
        box-shadow: 0 10px 30px 0 rgba(136, 150, 171, 0.15);
      }
    }

    .pagination-wrapper {
      margin-top: 50px;
      text-align: right;
    }
  }
}

.pager {
  margin-bottom: 10px;
  float: right;
}
</style>