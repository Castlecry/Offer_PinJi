<template>
  <div class="home">
    <div ref="banner" class="banner content-item-block">
      <h1 class="banner-title">
        致力打造最具影响力的招聘平台
        <div class="subTitle">欢迎进入聘极招聘网</div>
      </h1>
      <div class="search">
        <input-search placeholder="输入城市或职位进行搜索"></input-search>
      </div>
      <div class="bottom-tips">
        <span class="arrow-down" @click="scrollDown">
          <i>⤓</i>
        </span>
        <span class="vertical-dashed"></span>
      </div>
    </div>

    <!-- 城市 -->
    <div class="main">
      <div ref="city" class="city content-item-block">
        <h1 class="title">PinJi 登峰造极境</h1>
        <div class="desc">截至目前，聘极已录入超过 150 个企业，75000 名求职者</div>
        <ul class="city-list">
          <li
              class="city-item"
              v-for="(item, key) in cities"
              :key="key"
              @click="jumpToCity(item)"
          >
            <img :src="item.logo" alt/>
            <div>{{ item.title }}</div>
          </li>
        </ul>
        <router-link to="/jobs">
          <div class="more">
            <!-- <span class="more-button">了解更多</span> -->
            <bytedance-button size="large">了解更多</bytedance-button>
          </div>
        </router-link>
      </div>

      <!-- 职位 -->
      <div ref="job" class="job-category content-item-block">
        <h2 class="job-category-title title">探索你感兴趣的职位</h2>
        <ul class="job-category-list clearfix">
          <li v-for="item in jobCategories" :key="item.nid" class="job-category-item">
            <router-link :to="{ name: 'jobs', query: { job_category_id: item.nid } }">
              <div class="image" :style="`background-image:url(${item.image})`">
                <span class="overlay" v-if="!item.nid">{{ item.name }}</span>
              </div>
              <div v-if="item.nid" class="name">{{ item.name }}</div>
            </router-link>
          </li>
        </ul>
      </div>

      <!-- 热门招聘信息 -->
      <div class="hotJob">
        <div class="carousel">
          <span class="arrow left" @click="prevJob">
            <span class="arrow-circle"><i>←</i></span>
          </span>
          <div class="carousel-images">
            <div
                v-for="(item, idx) in hotJobs"
                :key="idx"
                :class="['carousel-img', getImgClass(idx)]"
                @click="idx === hotJobActiveIndex ? goToJobs() : null"
            >
              <img :src="item.image" :alt="item.title" />
              <div v-if="idx === hotJobActiveIndex" class="carousel-title">{{ item.title }}</div>
            </div>
          </div>
          <span class="arrow right" @click="nextJob">
            <span class="arrow-circle"><i>→</i></span>
          </span>
        </div>
      </div>

      <!-- 字节生活 -->
      <div class="byteLife content-item-block">
        <h1 class="byteLife-title">PinJi生活</h1>
        <div class="block-item block-item-one">
          <div class="block-item-column block-item-column-text">
            <h2 class="block-item-column-title">在开放的氛围中爽快求职</h2>
            <div class="content">
              <div class="content-item">
                <h2 class="content-item-title">直击求职者痛点</h2>
                <p class="content-item-desc">我们筛掉头衔泡沫，敢推新人闪光点，专注真实能力匹配，没有信息黑箱——
                  好工作，不玩虚的，PinJi见！</p>
              </div>
              <div class="content-item">
                <h2 class="content-item-title">破除招聘方困局</h2>
                <p class="content-item-desc">我们过滤资历水分，敢让潜力股冒头，专注业务目标达成，没有流程内耗——
                  招对人，快准稳，PinJi来！</p>
              </div>
              <div class="content-item">
                <h2 class="content-item-title">定义新时代雇佣关系</h2>
                <p class="content-item-desc">我们撕掉层级标签，敢为实干者代言，专注问题解决效率，没有甩锅文化——
                  靠谱团队，只PinJi配！</p>
              </div>
            </div>
          </div>
          <div class="block-item-column block-item-column-image">
            <img src="https://sf3-ttcdn-tos.pstatp.com/obj/ttfe/ATSX/mainland/life_1.png" alt/>
          </div>
        </div>
      </div>

      <!-- 优秀企业Enterprise -->
      <div class="Enterprise content-item-block">
        <h2 class="title">企业典范</h2>
        <ul class="Enterprise-list clearfix">
          <router-link
              tag="li"
              :to="`/enterprise/${item.id}`"
              v-for="item in enterprises"
              :key="item.id"
              class="Enterprise-item"
          >
            <div class="avatar">
              <img style="width: 100%" :src="item.logo" alt srcset/>
            </div>
            <div class="text">
              <h2 class="title">{{ item.name }}</h2>
              <div class="desc">{{ item.industry }}&nbsp;|&nbsp;{{ item.location }}</div>
              <p class="remark">{{ item.remark }}</p>
            </div>
            <div class="circular-button">→</div>
          </router-link>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref, reactive, getCurrentInstance, onMounted, onUnmounted} from "vue";
import {watchScrollDirection} from "../../helper/utilities.js";
import EventBus from '../../helper/EventBus'
import InputSearch from '../../components/Input-Search.vue'
import BytedanceButton from '../../components/Bytedance-Button.vue'
import {useRouter} from 'vue-router'

const {proxy} = getCurrentInstance()
const router = useRouter()
const productLayerVisible = ref(false)

// 产品列表->城市列表
//const products = ref([])
const cities = ref([])
// 获取城市列表
const getCityList = async () => {
  let res = await proxy.$api.getCity()
  cities.value = res.data
}
// 热门招聘
const getImgClass = (idx) => {
  if (idx === hotJobActiveIndex.value) return 'center';
  if (
      idx === (hotJobActiveIndex.value - 1 + hotJobs.value.length) % hotJobs.value.length
  )
    return 'left';
  if (
      idx === (hotJobActiveIndex.value + 1) % hotJobs.value.length
  )
    return 'right';
  return 'hidden';
};
// 岗位列表
const jobCategories = ref([])

// 获取岗位列表
const getJobCategory = async () => {
  let res = await proxy.$api.getCategory()
  jobCategories.value = res.data
}
// 热门招聘列表
const hotJobs = ref([
  {
    image: '/ad1.png'
  },
  {
    image: '/ad2.png'
  },
  {
    image: '/ad3.png'
  }
])
const hotJobActiveIndex = ref(0)

const prevJob = () => {
  hotJobActiveIndex.value =
      (hotJobActiveIndex.value - 1 + hotJobs.value.length) % hotJobs.value.length
}

const nextJob = () => {
  hotJobActiveIndex.value =
      (hotJobActiveIndex.value + 1) % hotJobs.value.length
}

const goToJobs = () => {
  router.push({ name: 'jobs' })
}
// 企业典范
const enterprises = ref([
  {
    "id": 1,
    "name": "小米",
    "logo": "/xiaomi.png",
    "industry": "科技",
    "location": "北京",
    "remark": "与用户做朋友，做用户心中最酷的公司。"
  },
  {
    "id": 2,
    "name": "抖音",
    "logo": "/douyin.png",
    "industry": "服务",
    "location": "北京",
    "remark": "激发创造 丰富生活。"
  },
  {
    "id": 3,
    "name": "华为",
    "logo": "/huawei.png",
    "industry": "科技",
    "location": "深圳",
    "remark": "构建万物互联的智能世界。"
  }
])

const onScrollRightAnimationEnd = () => {
  productLayerVisible.value = false
}

onMounted(() => {
  EventBus.emit("home-scrolling",
      {x: document.body.scrollLeft, y: document.body.scrollTop}
  )
  // getProductList()
  getCityList()
  getJobCategory()
})

// 位置跳转
const scrollDown = () => {
  proxy.$refs.city.scrollIntoView({
    behavior: "smooth",
    block: "start"
  });
}

// 城市跳转
const jumpToCity = (item) => {
  router.push({
    name: "cities",
    query: {
      id: item.nid
    }
  });
}

// 获取产品列表
/*const getProductList = async () => {
  let res = await proxy.$api.getProductList({})
  products.value = res.data
}*/
</script>

<style scoped lang="less">
@keyframes verticalMotion {
  0% {
    transform: translateY(6px);
  }
  50% {
    transform: translateY(-6px);
  }
  100% {
    transform: translateY(6px);
  }
}

@keyframes scrollToRight {
  0% {
    left: -100%;
  }

  100% {
    left: 100%;
  }
}

.home {
  .main {
    width: @main-width;
    margin: auto;
  }

  .content-item-block {
    .title {
      font-size: @font-size-larger;
    }
  }
}

.banner {
  height: 100vh;
  min-height: 400px;
  min-width: @main-width;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: rgba(0, 0, 128, 0.8);
  position: relative;

  .video-wrapper {
    font-size: 0;
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    z-index: -1;
    overflow: hidden;

    .video {
      object-fit: cover;
      width: 100%;
      height: 100%;
    }
  }

  &-title {
    color: #fff;
    font-size: 60px;
    text-align: center;

    .subTitle {
      &::after,
      &::before {
        content: "";
        position: absolute;
        background-image: linear-gradient(270deg,
        hsla(0, 0%, 100%, 0),
        #fff 47%,
        hsla(0, 0%, 100%, 0));
        height: 2px;
        width: 89px;
        top: 50%;
        transform: translateY(-50%);
      }

      &:before {
        right: 10px;
      }

      &:after {
        left: 10px;
      }

      position: relative;
      margin-top: 10px;
      font-size: @font-size-base;
      letter-spacing: 20px;
    }
  }

  .search {
    width: 100%;
    margin-top: 100px;
    margin-bottom: 40px;
  }

  .bottom-tips {
    position: absolute;
    bottom: 30px;
    width: 50px;
    height: 50px;
    flex-shrink: 0;

    text-align: center;

    .arrow-down {
      display: block;
      margin-bottom: 4px;
      width: 100%;
      height: 100%;
      border-radius: 50%;
      border: 1px solid #fff;
      text-align: center;
      line-height: 40px;
      color: #fff;
      cursor: pointer;
      font-size: 21px;

      i {
        animation: verticalMotion 1.3s infinite linear;
        display: inline-block;
        font-style: normal;
      }
    }

    // 分割竖线
    .vertical-dashed {
      border-left: 1px dashed #fff;
      height: 30px;

      display: inline-block;
    }
  }
}

// 产品
.city {
  margin-top: 40px;
  text-align: center;
  padding: 40px 40px;
  background-size: 100%;
  background: url(//sf1-ttcdn-tos.pstatp.com/obj/ttfe/ATSX/mainland/global.png);
  background-size: 100%;
  background-repeat: no-repeat;
  background-position: 0 370px;

  .desc {
    margin: 40px 0;
  }

  &-list {
    display: flex;
    justify-content: space-between;
    width: 100%;
  }

  &-item {
    width: 90px;
    // height: 90px;
    cursor: pointer;

    &:nth-child(1),
    &:nth-child(9) {
      margin-top: 116px;
    }

    &:nth-child(2),
    &:nth-child(8) {
      margin-top: 80px;
    }

    &:nth-child(3),
    &:nth-child(7) {
      margin-top: 55px;
    }

    &:nth-child(4),
    &:nth-child(6) {
      margin-top: 30px;
    }

    &:hover {
      color: @main-color;

      img {
        border-radius: 19px;

        transform: scale(1.2);
        transform-origin: bottom;
        box-shadow: 0 0 10px rgba(0, 0, 0, 0.3);
      }
    }

    img {
      width: 90px;
      height: 90px;
      border-radius: 19px;

      margin-bottom: 10px;
      transition: transform 0.3s;
    }
  }

  .more {
    margin: auto;
    margin-top: 170px;

    width: 149px;
  }
}

// 职位

.job-category {
  text-align: center;
  margin-top: 90px;

  &-list {
    margin-top: 70px;
  }

  &-item {
    float: left;
    margin-bottom: 16px;

    .image {
      width: 250px;
      height: 250px;
      line-height: 250px;
      background-repeat: no-repeat;
      background-size: 100%;
      border-radius: 50%;
      margin: 0 auto;

      transition: all 0.3s;
      background-position: center;
      overflow: hidden;

      &:hover {
        box-shadow: 0 0 8px 1px #ccc;
        background-size: 110%;

        & + .name {
          color: @main-color;
        }
      }

      .overlay {
        display: inline-block;
        width: 100%;
        height: 100%;
        background-color: rgba(0, 0, 0, 0.5);
        color: #fff;

        font-size: 40px;
      }
    }

    .name {
      margin-top: 23px;
      font-size: @font-size-large;
    }

    margin: 0 2.5%;
    margin-bottom: 30px;
    width: 20%;
  }
}

// 热门招聘

.hotJob {
  padding: 40px 40px;
  overflow: hidden;

  .carousel {
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    width: 900px;
    margin: auto;

    .arrow {
      z-index: 10;
    }

    .arrow-circle {
      display: inline-block;
      width: 50px;
      height: 50px;
      border-radius: 50%;
      border: 1px solid #fff;
      text-align: center;
      line-height: 50px;
      background: rgba(255,255,255,0.15);
      color: #3960ac;
      font-size: 28px;
      cursor: pointer;
      transition: background 0.2s, color 0.2s;
      i {
        font-style: normal;
      }
      &:hover {
        background: #fff;
        color: #1a3a6b;
      }
    }

    .carousel-images {
      position: relative;
      width: 800px;
      height: 370px;
      display: block;
    }

    .carousel-img {
      position: absolute;
      top: 0;
      transition: all 0.4s;
      cursor: pointer;
      img {
        width: 400px;
        height: 350px;
        object-fit: cover;
        border-radius: 8px;
        box-shadow: 0 4px 24px rgba(0,0,0,0.08);
        transition: all 0.4s;
      }
      &.center {
        left: 200px;
        z-index: 2;
        opacity: 1;
        transform: rotate(0deg) scale(1);
      }
      &.left {
        left: 0;
        z-index: 1;
        opacity: 0.5;
        transform: rotate(-15deg) scale(0.8);
      }
      &.right {
        left: 400px;
        z-index: 1;
        opacity: 0.5;
        transform: rotate(15deg) scale(0.8);
      }
      &.hidden {
        opacity: 0;
        pointer-events: none;
      }
    }
  }
}

// 字节生活
.byteLife {
  // width:1200px;
  // overflow: hidden;
  &-title {
    margin-bottom: 70px;
  }

  padding-left: 10%;

  .block-item {
    overflow: hidden;
    margin-bottom: 100px;

    &:nth-child(odd) {
      .block-item-column {
        &-text {
          margin-right: 9%;
        }

        float: left;
      }
    }

    &:nth-child(even) {
      .block-item-column {
        &-image {
          margin-right: 9%;
        }

        float: right;
      }
    }

    &-column {
      &-title {
        margin-bottom: 40px;
        padding-bottom: 40px;
        border-bottom: 1px solid #ccc;
      }

      &-text {
        width: 30%;
      }

      &-image {
        height: 400px;
        width: 59%;
        border-radius: 8px;
        overflow: hidden;

        img {
          height: 100%;
          object-fit: cover;
        }
      }
    }
  }
}

// 员工故事
.Enterprise {
  padding: 40px 90px;

  .title {
    text-align: center;
    margin-bottom: 10px;
  }

  &-list {
    text-align: center;
    display: flex;
    justify-content: space-between;
    margin-top: 50px;
  }

  &-item {
    // height: 450px;
    overflow: hidden;
    padding: 50px;
    width: 30%;
    cursor: pointer;

    &:hover {
      box-shadow: 0 10px 30px 0 @box-shadow-hover-color;

      .circular-button {
        color: @main-color;
      }
    }

    .avatar {
      width: 70%;
      margin: auto;
    }

    .text {
      .title {
        color: @primary-text-color;
        font-weight: @font-weight-regular;
        font-size: @font-size-large;
        margin: 10px 0;
        white-space: nowrap;
      }

      .desc {
        color: @primary-text-color;
        margin: 12px 0;
        font-size: @font-size-base;
      }

      .remark {
        font-size: @font-size-base;

        color: @regular-text-color;
        -webkit-box-orient: vertical;
        display: -webkit-box;
        -webkit-line-clamp: 3;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }

    .circular-button {
      border-radius: 50%;
      width: 30px;
      height: 30px;
      border: 1px solid;
      line-height: 30px;

      margin: auto;
      margin-top: 20px;
      color: #ccc;
    }
  }
}
</style>