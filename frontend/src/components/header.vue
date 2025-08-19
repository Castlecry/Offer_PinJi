<template>
  <div class="header" :class="[{ fixedToTop }, themeColor]" ref="header">
    <div class="logo">
      <a href="/">
        <logo :is-transparent="themeColor === 'is-transparent'"></logo>
      </a>
    </div>
    <ul class="navbar">
      <router-link to="/" exact v-slot="{ href, navigate, isActive }">
        <li class="navbar-item" :class="{ active: isActive }">
          <a :href="href" @click="navigate">主页</a>
        </li>
      </router-link>
      <router-link exact to="/jobs" v-slot="{ href, navigate, isActive }">
        <li class="navbar-item" :class="{ active: isActive }">
          <a :href="href" @click="navigate">职位</a>
        </li>
      </router-link>
      <router-link :to="productLink" v-slot="{ href, navigate, isActive }">
        <li class="navbar-item" :class="{ active: isActive }">
          <a :href="href" @click="navigate">个人主页</a>
        </li>
      </router-link>
      <!--删掉校园招聘-->
    </ul>
    <div class="user">
      <div class="login">
        <!-- 未登录状态 -->
        <router-link v-if="!username" to="/login">
          <li class="navbar-item">
            登录
          </li>
        </router-link>

        <!-- 已登录状态 -->
        <li v-else class="navbar-item">
          <el-dropdown>
            <span class="el-dropdown-link">
              {{ username }}
              <el-icon class="el-icon--right">
                <arrow-down/>
              </el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">退出</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </li>
      </div>
    </div>
  </div>
</template>
<script setup>
import {useStore} from 'vuex'
import {toRefs, getCurrentInstance, computed, ref} from "vue";
import {useRouter} from "vue-router";
import {getRole,removeToken,removeRole,getusrname,removeUsername} from "../utils/auth.js"
const store = useStore()
const router = useRouter()
const {proxy} = getCurrentInstance()


// // 你可以直接用 localStorage.getItem('userRole')，也可以引入 getRole 方法
// const getRole = () => localStorage.getItem('userRole') || ''

const productLink = computed(() => {
  const role = getRole()
  console.log(role)
  if (role === 'admin') return '/admin'
  if (role === 'user') return '/products'
  if (role === 'company')return '/company'
  // 没有role时默认跳转到/products
  return '/login'
})

const props = defineProps({
  themeColor: {
    type: String,
    default: 'main-color'
  },
  fixedToTop: {
    type: Boolean,
    default: false
  }
})

const logout = () => {
  removeRole()
  removeUsername()
  removeToken()
  ElNotification({
    title: 'Success',
    message: '退出成功',
    type: 'success',
    offset: 100,
  })
  store.commit('LOGOUT')
  location.reload()
}

const username = getusrname()

const {themeColor, fixedToTop} = toRefs(props)

</script>
<style lang="less" scoped>
.header {
  color: #aaa;
  display: flex;
  height: 64px;
  align-items: center;
  padding: 10px 100px;
  min-width: 900px;

  &.fixedToTop {
    position: fixed;
    width: 100%;
  }

  &.main-color {
    background-color: rgba(255, 255, 255, 0.8);
    border-bottom: 1px solid #eff0f1;

    a {
      color: #333;
    }

    .navbar-item {

      &:hover {
        a {
          color: @main-color;
        }
      }

      &.active {
        a {
          color: @main-color;
        }
      }
    }

    .login {
      .navbar-item {

        a {
          font-size: 20px; // 可根据需求调整字体大小
        }

        .el-dropdown span {
          color: #333;
          font-size: 20px; // 可根据需求调整字体大小
        }

        &:hover {
          a {
            color: @main-color;
          }
        }

        &.active {
          a {
            color: @main-color;
          }
        }
      }
    }
  }

    &.is-transparent {
      a {
        color: #fff;
      }

      .navbar-item {

        .el-dropdown span {
          color: #fff;
          font-size: 20px; // 可根据需求调整字体大小
        }

        &:hover {
          color: #ccc;
        }

      }

      .active {
        color: #fff;
      }
    }

  }

  .logo {
    width: 200px;
    height: 100%;

    a {
      height: 100%;
      display: block;
    }
  }

  .navbar {
    margin: 0 auto;
    display: flex;

    &-item {
      padding: 4px 0;
      margin: 0 20px;

      &.active {
        border-bottom: 2px solid;
        color: @main-color;
      }
    }

    a {
      outline: none;
      cursor: pointer;
      transition: color 0.3s;
      line-height: 30px;
    }
  }

  .user {
    margin-left: 40px;
    position: relative;

    .el-dropdown {

      span {
        font-size: 20px;
        transition: color 0.3s;
        line-height: 30px;
      }

    }

    .arrow {
      display: inline-block;
      border: 1px solid;
      border-width: 1px 1px 0 0;
      transform: rotate(135deg);
      transform-origin: center;
      vertical-align: 5px;
      margin-left: 5px;
      transition: all 0.3s;
      width: 10px;
      height: 10px;
    }

    &:hover {
      .arrow {
        transform: rotate(-45deg);
        vertical-align: -3px;
      }

      .dropdown-menu__wrapper {
        display: block;
      }
    }

    .dropdown-menu {
      position: relative;
      z-index: 1000;

      &__email {
        line-height: 2;
        cursor: pointer;
      }

      &__wrapper {
        position: absolute;
        display: none;
        right: 0;
        color: @regular-text-color;
        padding: 9px 0;
        width: 200px;
        border-radius: 5px;
        box-shadow: 0 0px 2px 1px #eee;
        background: #fff;
      }

      &__item {
        padding: 9px 12px;
        cursor: pointer;

        &:hover {
          background: #efefef58;
        }
      }
    }
  }

  .github-project {
    position: absolute;
    right: 0;
    top: 0;
  }

  .example-showcase .el-dropdown-link {
    cursor: pointer;
    color: #333;
    display: flex;
    align-items: center;
  }


</style>
