
<template>
  <div class="container">
    <div class="background-animate"></div>
    <div class="login-box" v-if="isLogin">
      <div class="title">用户名登录</div>

      <div class="role-select">
        <label class="role-item">
          <input type="radio" value="user" v-model="loginForm.role" />
          <span>个人</span>
        </label>
        <label class="role-item">
          <input type="radio" value="company" v-model="loginForm.role" />
          <span>企业</span>
        </label>
        <label class="role-item">
          <input type="radio" value="admin" v-model="loginForm.role" />
          <span>管理员</span>
        </label>
      </div>

      <template v-if="loginForm.role !== 'company'">
        <div class="input">
          <input placeholder="用户名" v-model="loginForm.username" />
        </div>
        <div class="input">
          <input type="password" placeholder="密码" v-model="loginForm.password" />
        </div>
      </template>

      <template v-if="loginForm.role === 'company'">
        <div class="input">
          <input placeholder="企业名称" v-model="loginForm.username" />
        </div>
        <div class="input">
          <input type="password" placeholder="密码" v-model="loginForm.password" />
        </div>
      </template>

      <div class="input captcha-box">
        <input
            type="text"
            placeholder="验证码"
            maxlength="4"
            v-model="currentForm().captchaCode"
        />
        <img
            :src="captchaUrl"
            class="captcha-img"
            @click="refreshCaptcha"
            alt="点击刷新"
        />
      </div>

      <div class="btn login-btn" @click="loginButton">
        <span>登录</span>
      </div>

      <div class="change-box">
        <div class="change-btn">
          <span>没有帐号？<a @click.prevent="switchToSignup">创建帐号</a></span>
        </div>
      </div>
    </div>

    <div class="login-box" v-if="!isLogin">
      <div class="title">用户名注册</div>

      <div class="role-select">
        <label class="role-item">
          <input type="radio" value="user" v-model="signForm.role" />
          <span>个人</span>
        </label>
        <label class="role-item">
          <input type="radio" value="company" v-model="signForm.role" />
          <span>企业</span>
        </label>
      </div>

      <template v-if="signForm.role !== 'company'">
        <div class="input"><input placeholder="用户名" v-model="signForm.username" /></div>
        <div class="input"><input type="password" placeholder="密码" v-model="signForm.password" /></div>
        <div class="input"><input type="password" placeholder="确认密码" v-model="signForm.rePassword" /></div>
      </template>

      <template v-if="signForm.role === 'company'">
        <div class="input"><input placeholder="企业名称" v-model="signForm.username" /></div>
        <div class="input"><input type="password" placeholder="密码" v-model="signForm.password" /></div>
        <div class="input"><input type="password" placeholder="确认密码" v-model="signForm.rePassword" /></div>
      </template>

      <div class="input captcha-box">
        <input
            type="text"
            placeholder="验证码"
            maxlength="4"
            v-model="currentForm().captchaCode"
        />
        <img
            :src="captchaUrl"
            class="captcha-img"
            @click="refreshCaptcha"
            alt="点击刷新"
        />
      </div>

      <div class="btn login-btn" @click="signButton">
        <span>注册</span>
      </div>

      <div class="change-box">
        <div class="change-btn">
          <span>已有帐号？<a @click.prevent="switchToLogin">去登录</a></span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref, computed} from 'vue'
import {ElMessage, ElNotification} from 'element-plus'
import {useStore} from 'vuex'
import {useRouter} from 'vue-router'
import {getCurrentInstance} from 'vue'
import {getToken, setToken,getRole,setRole,setUsername} from '../../utils/auth'; // <--- 确保导入 setToken 函数

const {proxy} = getCurrentInstance()
const store = useStore()
const router = useRouter()

/* 当前状态：登录 / 注册 */
const isLogin = ref(true)

/* 1. 四套表单 */
const loginForm = reactive({
  username: '',
  password: '',
  role: 'user',
  captchaKey: '',
  captchaCode: ''
})
const signForm = reactive({
  username: '',
  password: '',
  rePassword: '',
  role: 'user',
  captchaKey: '',
  captchaCode: ''
})

/* 2. 工具：随机 1-10 */
const makeCode = () => Math.floor(Math.random() * 10) + 1

/* 返回当前正在使用的表单对象（函数版） */
function currentForm() {
  return isLogin.value
      ? (loginForm)
      : (signForm)
}

/* 4. 验证码相关 */
const captchaUrl = ref('')

function refreshCaptcha() {
  const code = makeCode()
  const form = currentForm()
  const companyForm = form === loginForm ? loginForm : signForm;
  form.captchaKey = code
  form.captchaCode = ''
  companyForm.captchaKey = code; // 同步企业表单
  companyForm.captchaCode = '';
  captchaUrl.value = `/captcha/${code}.png`
}

// 首次验证码（立即执行）
refreshCaptcha()

/* 5. 登录按钮 */
const loginButton = async () => {
  const form = currentForm()
  if (!form.captchaCode?.trim()) {
    ElMessage.error('请输入验证码')
    return
  }

  try {
    if (form.role === 'company') {
      const apiFn = form === loginForm ? proxy.$api.login : proxy.$api.login
      const res = await apiFn(form)
      console.log(11111111111)
      console.log(res)
      // 检查后端返回的 code
      if (res.code === 200) {
        ElNotification({title: 'Success', message: res.msg, type: 'success', offset: 100})

        // *** 核心修改：保存 Token 和 Role ***
        if (res.data && res.data.token) {
          setUsername(res.data.companyInfo.companyName)
          // 保存 Token
          setToken(res.data.token);
          console.log('Token 已成功保存到 localStorage。');
          const token = getToken();
          console.log('当前token:', token);

          // 保存 Role（新增部分）
          if (res.data.companyInfo.role) {
            setRole(res.data.companyInfo.role); // <--- 在这里调用 setRole 保存角色
            console.log('Role 已成功保存到 localStorage。');
            const role = getRole();
            console.log('当前角色:', role);
          } else {
            console.warn('登录成功但未返回 Role，使用默认角色。');
            setRole('user'); // 设置默认角色
          }
        } else {
          console.warn('登录成功但未返回 Token。');
        }
      }
      setTimeout(() => {
        store.commit('LOGIN', res);
        router.push({name: 'home'}); // 或者你希望跳转的个人信息页面路由
      }, 500);

    }  else {
      const apiFn = form === loginForm ? proxy.$api.login : proxy.$api.login
      const res = await apiFn(form)
      console.log(11111111111)
      console.log(res)
      // 检查后端返回的 code
      if (res.code === 200) {
        ElNotification({title: 'Success', message: res.msg, type: 'success', offset: 100})

        // *** 核心修改：保存 Token 和 Role ***
        if (res.data && res.data.token) {
          setUsername(res.data.userInfo.username)
          // 保存 Token
          setToken(res.data.token);
          console.log('Token 已成功保存到 localStorage。');
          const token = getToken();
          console.log('当前token:', token);

          // 保存 Role（新增部分）
          if (res.data.userInfo.role) {
            setRole(res.data.userInfo.role); // <--- 在这里调用 setRole 保存角色
            console.log('Role 已成功保存到 localStorage。');
            const role = getRole();
            console.log('当前角色:', role);
          } else {
            console.warn('登录成功但未返回 Role，使用默认角色。');
            setRole('user'); // 设置默认角色
          }
        } else {
          console.warn('登录成功但未返回 Token。');
        }
      }
      setTimeout(() => {
        store.commit('LOGIN', res);
        router.push({name: 'home'}); // 或者你希望跳转的个人信息页面路由

      }, 500);

    }


  } catch (err) {
    // 捕获网络或请求异常
    let errorMessage = '登录请求失败，请重试';
    if (err.response && err.response.data && err.response.data.msg) {
      errorMessage = err.response.data.msg;
    } else if (err.message) {
      errorMessage = err.message;
    }
    ElNotification({
      title: '错误',
      message: errorMessage,
      type: 'error',
      offset: 100
    });
    console.error('登录错误详情:', err);
    refreshCaptcha(); // 登录失败时刷新验证码
  }

}


const signButton = async () => {


  try {
    // 应该使用深拷贝避免表单被修改
    const submitData = {
      ...currentForm(),
      captchaCode: currentForm().captchaCode, // 确保值被保留
    };

    console.log('提交数据:', submitData); // 调试用
    const res = await proxy.$api.sign(submitData); // 使用拷贝后的数据

    // 3. 检查后端返回的 code（假设成功时 code=200）
    if (res.code !== 200) {
      ElNotification({
        title: '注册失败',
        message: res.msg || '未知错误', // 显示后端返回的错误信息
        type: 'error',
        offset: 100
      });
      refreshCaptcha(); // 注册失败时刷新验证码
      return;
    }

    // 4. 注册成功逻辑
    ElNotification({
      title: '成功',
      message: res.msg || '注册成功',
      type: 'success',
      offset: 100
    });

    // 5. 注册成功后切换到登录页面
    // 注册成功后不自动登录，让用户手动登录
    isLogin.value = true; // 切换到登录页面
    refreshCaptcha(); // 切换后刷新验证码

  } catch (err) {
    // 6. 捕获网络或请求异常
    let errorMessage = '注册失败，请重试';

    // Axios 错误（网络问题/服务器 5xx 错误）
    if (err.response) { // 检查是否有 response 对象
      errorMessage = err.response.data?.msg || `HTTP 错误: ${err.response.status}`;
    } else if (err.message) {
      errorMessage = err.message;
    }

    ElNotification({
      title: '错误',
      message: errorMessage,
      type: 'error',
      offset: 100
    });

    console.error('注册错误详情:', err); // 打印完整错误日志
    refreshCaptcha(); // 注册失败时刷新验证码
  }
};

/* 7.1 切换登录/注册（新增方法） */
const switchForm = () => {
  isLogin.value = !isLogin.value
  refreshCaptcha() // 切换后刷新验证码
}

/* 7.2 具体切换方法 */
const switchToSignup = () => {
  signForm.role = 'user' // 重置为默认角色
  switchForm()
}

const switchToLogin = () => {
  loginForm.role = 'user' // 重置为默认角色
  switchForm()
}
</script>

<style scoped lang="less">

@keyframes verticalDance {
  0% {
    transform: translate3d(0, 10px, 0);
  }
  50% {
    transform: translate3d(0, -10px, 0);
  }
  100% {
    transform: translate3d(0, 10px, 0);
  }
}


.el-loading-spinner .circular {
  width: 9px;
  margin: 0 2px;
  animation-name: verticalDance;
  animation-duration: 400ms;
  animation-iteration-count: infinite;

  &:first-child {
    background-color: #2d5fb2;
    height: 29px;

    animation-delay: -300ms;
  }

  &:nth-child(2) {
    background-color: #3682c7;
    height: 14px;
    animation-delay: -400ms;
  }

  &:nth-child(3) {
    animation-delay: -600ms;
    background-color: #00bfc5;
    height: 14px;
  }

  &:last-child {
    animation-delay: -900ms;
    background-color: #5acec6;
    height: 29px;
  }
}

.container {
  position: relative;
  width: 100%;
  height: 100vh; // 让背景全屏
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none; // 移除原有背景色
}

.background-animate {
  position: absolute;
  z-index: 0;
  top: 0; left: 0; right: 0; bottom: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(120deg, #a1c4fd 0%, #c2e9fb 100%);
  animation: gradientMove 8s ease-in-out infinite alternate;
  overflow: hidden;
}

@keyframes gradientMove {
  0% { background-position: 0% 50%; }
  100% { background-position: 100% 50%; }
}

// 波浪SVG
.background-animate::after {
  content: '';
  position: absolute;
  left: 0; right: 0; bottom: 0;
  height: 180px;
  background: url('data:image/svg+xml;utf8,<svg width="100%" height="180" viewBox="0 0 1440 180" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M0 120L60 110C120 100 240 80 360 90C480 100 600 140 720 150C840 160 960 140 1080 120C1200 100 1320 80 1380 70L1440 60V180H1380C1320 180 1200 180 1080 180C960 180 840 180 720 180C600 180 480 180 360 180C240 180 120 180 60 180H0V120Z" fill="%23ffffff" fill-opacity="0.7"/></svg>');
  background-size: cover;
  animation: waveMove 6s linear infinite alternate;
}

@keyframes waveMove {
  0% { background-position-x: 0; }
  100% { background-position-x: 100px; }
}

// 保证表单内容在上面
.login-box {
  position: relative;
  z-index: 1;
}


.title {
  margin-top: 10px;
  position: relative;
  margin-right: 46px;
  line-height: 33px;
  font-size: 24px;
  font-weight: 600;
  cursor: pointer;
  height: 40px;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: .4s;
}

.login-box .title {
  color: #3370ff;
  text-shadow: 0 0 7px rgba(255, 255, 255, .9);

  &:after {
    content: ' ';
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 2px;
    border-radius: 3px;
    background-color: #3370ff;
    opacity: 0;
    transition: opacity 0.3s ease-in-out;
  }
}

.input {
  width: 480px;
  height: 40px;
  position: relative;
  margin: 40px auto;
  /* border-radius: 45px;
  overflow: hidden; */
}

input {
  position: relative;
  width: 100%;
  height: 100%;
  border: 1px solid #bbbfc4;
  outline: none;
  /* box-sizing: border-box; */
  font-size: 16px;
  background-color: white;
  border-radius: 20px;
  padding-left: 16px;
  transition: .4s;
}

.login-box input:focus {
  border-color: #3370ff;
  border-right-width: 1px !important;
}

.login-box input:hover {
  border-color: #3370ff;
  border-right-width: 1px !important;
}


.btn {
  height: 40px;
  width: 480px;
  position: relative;
  margin: 20px auto;
  background-color: #3370ff;
  border-radius: 20px;
  font-size: 16px;
  line-height: 1.5;
  color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  transition: .4s;
  border: 1px solid transparent;
}

.change-box {
  width: 480px;
  margin: 20px auto;
  height: 32px;
  transition: .4s;
  line-height: 22px;
}

.change-btn {
  width: 100%;
  height: 100%;
}

.change-btn span {
  text-align: left;
  font-size: 14px;
  color: #8f959e;
  font-weight: 500;
}

.change-btn span a {
  color: #3370ff;
}

.change-btn:hover {
  text-shadow: 0 0 3px rgba(200, 200, 200, .8);
  cursor: pointer;
}


.login-btn:hover {
  background: #82a7fc;
  border-color: #82a7fc;
}

.login-change {
  background-color: rgba(255, 255, 255, .8);
}

.login-box {
  height: 686px;
  width: 520px;
  margin-top: 120px;
  transition: .4s;
  z-index: 1;
  transform-origin: 0 100%;
}

/* 新增 / 修改样式 */
.captcha-box {
  display: flex;
  align-items: center;
  gap: 10px; /* 左右间距 */
}

.captcha-box input {
  flex: 7 1 0; /* 占 70% */
}

.captcha-img {
  flex: 3 1 0; /* 占 30% */
  height: 40px;
  border: 1px solid #ddd;
  cursor: pointer;
}

.role-select {
  display: flex;
  gap: 10px;
  width: 480px;
  margin: 0 auto 30px;
}

.role-item {
  flex: 1 1 0;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 40px;
  border: 1px solid #bbbfc4;
  border-radius: 20px;
  cursor: pointer;
  transition: all .3s;
  background: #fff;

  /* 隐藏原生圆点 */

  input[type="radio"] {
    display: none;
  }

  span {
    font-size: 14px;
    color: #666;
    transition: color .3s;
  }

  /* 整体高亮（现代浏览器可用 :has） */

  &:has(:checked) {
    background: #3370ff;
    border-color: #3370ff;

    span {
      color: #fff;
    }
  }

  /* 不支持 :has 的浏览器兜底 */

  &.active,
  input[type="radio"]:checked ~ span {
    background: #3370ff;
    border-color: #3370ff;
    color: #fff;
  }
}
</style>