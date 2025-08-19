import axios from 'axios';
import { ElMessage } from 'element-plus'; 

// 创建 axios 实例
const service = axios.create({
    baseURL: 'http://localhost:8080/NewPinJi_war_exploded/api', // ✅ 添加引号// 从环境变量获取接口基础路径，Vite 项目这样写；Webpack 项目可用 process.env.VUE_APP_BASE_API
    timeout: 5000 // 请求超时时间
});

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 可在此处添加请求头，比如携带 token
    const token = localStorage.getItem('token'); // 假设从本地存储获取 token
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data;
    console.log(res);
    // 这里根据后端返回的状态码做逻辑处理，示例：
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败');
      return Promise.reject(new Error(res.message || '请求失败'));
    }
    return res;
  },
  error => {
    ElMessage.error('网络异常，请稍后重试');
    return Promise.reject(error);
  }
);

export default service;