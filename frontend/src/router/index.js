import {createRouter, createWebHashHistory} from "vue-router";

const routes = [
    {
        path: '/',
        name: 'home',
        component: () => import('../views/Home/Home.vue')
    },
    {
        path: '/jobs',
        name: 'jobs',
        component: () => import('../views/Jobs/Jobs.vue')
    },
    {
      path: '/jobs/:id',
      name: 'jobDetail',
      component: () => import('../views/JobDetail/JobDetail.vue')
    },
     {
      path: '/products',
      name: 'products',
      component: () => import('../views/Products/Products.vue'),
      // 配置子路由
      children: [
        {
          path: '', // 空路径，作为默认子路由
          name: 'PersonalInfo',
          component: () => import('../views/Products/PersonalInfo.vue') // 假设个人信息组件路径
        },
        {
          path: 'myResume',
          name: 'MyResume',
          component: () => import('../views/Products/MyResume.vue') // 假设我的简历组件路径
        },
        {
          path: 'deliveryRecords',
          name: 'DeliveryRecords',
          component: () => import('../views/Products/DeliveryRecords.vue') // 假设投递记录组件路径
        },
        {
          path: 'settings',
          name: 'Settings',
          component: () => import('../views/Products/Settings.vue') // 假设设置组件路径
        }
      ]
    },
    {
        path: '/user',
        name: 'user',
        component: () => import('../views/User/User.vue')
    },
    {
        path: '/login',
        name: 'login',
        component: () => import('../views/Login/Login.vue')
    },
    {
        path: '/test',
        name: 'test',
        component: () => import('../views/Test/index.vue')
    },
    {
        path: '/company',
        name: 'company',
        component: () => import('../views/Company/CompanyDashboard.vue')
    },
    {
        path: '/admin',
        name: 'admin',
        component: () => import('../views/Admin/AdminDashboard.vue')
    },
    {
        path: '/enterprise/1',
        component: () => import('../views/Enterprise/Xiaomi.vue')
    },
    {
        path: '/enterprise/2',
        component: () => import('../views/Enterprise/Douyin.vue')
    },
    {
        path: '/enterprise/3',
        component: () => import('../views/Enterprise/Huawei.vue')
    }

]

const router = createRouter({
    history: createWebHashHistory(),
    routes
})

export default router

