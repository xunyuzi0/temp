<template>
  <div class="app-wrapper">
    <!-- 顶部导航栏 -->
    <header class="top-header">
      <div class="header-inner">
        <!-- 左侧 Logo 与 导航 -->
        <div class="header-left">
          <div class="logo-wrapper">
            <Logo name="康养产品" />
          </div>
          <nav class="nav-menu">
            <div
              class="nav-item"
              :class="{ active: $route.path === '/product' }"
              @click="handleRouteSelect('/product')"
            >
              商品广场
            </div>
            <div
              v-if="loginStatus"
              class="nav-item"
              :class="{ active: $route.path === '/myProduct' }"
              @click="handleRouteSelect('/myProduct')"
            >
              我的发布
            </div>
            <div
              v-if="loginStatus"
              class="nav-item"
              :class="{ active: $route.path === '/mySave' }"
              @click="handleRouteSelect('/mySave')"
            >
              收藏夹
            </div>
            <div
              v-if="loginStatus"
              class="nav-item"
              :class="{ active: $route.path === '/myView' }"
              @click="handleRouteSelect('/myView')"
            >
              浏览足迹
            </div>
          </nav>
        </div>

        <!-- 右侧 功能区 -->
        <div class="header-right">
          <!-- 搜索框 -->
          <div class="search-container">
            <input
              type="text"
              v-model="key"
              placeholder="搜索感兴趣的商品..."
              @keyup.enter="fetch"
            />
            <button class="search-btn" @click="fetch">
              <i class="el-icon-search"></i>
            </button>
          </div>

          <!-- 功能图标 -->
          <div class="action-bar">
            <template v-if="loginStatus">
              <div
                class="action-item"
                @click="handleRouteSelect('/orders')"
                title="我的订单"
              >
                <i class="el-icon-document"></i>
                <span class="label">订单</span>
              </div>
              <div
                class="action-item"
                @click="handleRouteSelect('/message')"
                title="消息通知"
              >
                <i class="el-icon-bell"></i>
                <span class="label">通知</span>
              </div>
              <div
                class="action-item primary"
                @click="handleRouteSelect('/postProduct')"
              >
                <i class="el-icon-plus"></i>
                <span class="label">发布</span>
              </div>
            </template>

            <!-- 用户入口 -->
            <div class="user-entry">
              <template v-if="!loginStatus">
                <span class="auth-link" @click="handleRouteSelect('/login')"
                  >登录</span
                >
                <span class="divider">/</span>
                <span class="auth-link" @click="handleRouteSelect('/register')"
                  >注册</span
                >
              </template>
              <template v-else>
                <div class="avatar-box" @click="handleRouteSelect('/myself')">
                  <img
                    :src="userInfo.userAvatar"
                    class="user-avatar"
                    alt="用户头像"
                  />
                </div>
              </template>
            </div>
          </div>
        </div>
      </div>
    </header>

    <!-- 内容区域 -->
    <main class="main-content">
      <router-view></router-view>
    </main>
  </div>
</template>
<script>
import Logo from '@/components/Logo'
import { getToken, setUserInfo, setSearchKey } from '@/utils/storage'
export default {
  name: 'Home',
  components: {
    Logo,
  },
  data() {
    return {
      selfPath: { name: '个人中心', path: '/mySelf' },
      userRoutes: [],
      key: null,
      dialogOperation: false,
      loginStatus: false, // 默认未登录
      userInfo: {},
      searchPath: '/search',
    }
  },
  created() {
    this.loadLoginStatus()
    this.handleRouteSelect('/product')
  },
  methods: {
    // 搜索
    fetch() {
      setSearchKey(this.key)
      this.handleRouteSelect(this.searchPath)
    },
    // 路由切换
    handleRouteSelect(path) {
      if (this.$router.currentRoute.fullPath !== path) {
        this.$router.push(path)
      }
    },
    //判断用户是否已经登录
    loadLoginStatus() {
      const token = getToken()
      // 没登录
      if (token === null) {
        this.loginStatus = false
        return
      }
      this.auth()
    },
    // token检验
    auth() {
      this.$axios
        .get(`/user/auth`)
        .then(res => {
          const { data } = res
          if (data.code === 200) {
            // 存储用户信息
            setUserInfo(data.data)
            this.userInfo = data.data
          }
          this.loginStatus = data.code === 200
        })
        .catch(error => {
          console.log('token检验异常：', error)
        })
    },
  },
}
</script>
<style scoped lang="scss">
.app-wrapper {
  min-height: 100vh;
  background-color: #f7f8fa;
  display: flex;
  flex-direction: column;
}

/* 顶部导航栏 */
.top-header {
  background-color: rgba(255, 255, 255, 0.98); /* 改为纯白背景，更干净 */
  backdrop-filter: blur(20px); /* 增加磨砂感 */
  height: 105px;
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.07); /* 阴影更柔和 */
}

.header-inner {
  max-width: 1440px;
  margin: 0 auto;
  height: 100%;
  padding: 0 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 左侧区域 */
.header-left {
  display: flex;
  align-items: center;
  gap: 40px;

  .logo-wrapper {
    transform: scale(1.1);
  }

  .nav-menu {
    display: flex;
    gap: 30px;

    .nav-item {
      font-size: 16px;
      color: #333; /* 字体颜色加深 */
      cursor: pointer;
      transition: all 0.3s ease;
      font-weight: 500;
      position: relative;
      padding: 8px 20px;
      border-radius: 20px;

      &:hover {
        color: #000;
        background-color: #fff9c4; /* 悬停时显示极浅的黄色 */
      }

      &.active {
        color: #000;
        font-weight: 600;
        background-color: #ffda44; /* 闲鱼黄：活力醒目 */
        box-shadow: 0 4px 12px rgba(255, 218, 68, 0.3);
      }
    }
  }
}

/* 右侧区域 */
.header-right {
  display: flex;
  align-items: center;
  gap: 30px;
}

/* 搜索框 */
.search-container {
  display: flex;
  align-items: center;
  background: #f7f8fa;
  border-radius: 20px;
  padding: 0 4px;
  border: 1px solid transparent;
  transition: all 0.3s ease;

  &:focus-within {
    background: #fff;
    border-color: #ffda44; /* 聚焦时边框变黄 */
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  }

  input {
    background: transparent;
    border: none;
    outline: none;
    color: #333;
    font-size: 14px;
    padding: 8px 12px;
    width: 180px;
    transition: width 0.3s ease;

    &::placeholder {
      color: #999;
    }

    &:focus {
      width: 220px;
    }
  }

  .search-btn {
    background: transparent;
    border: none;
    color: #333;
    cursor: pointer;
    padding: 8px 12px;
    border-radius: 50%;
    transition: all 0.3s;

    &:hover {
      color: #333;
      background: #ffda44; /* 搜索按钮悬停变黄 */
    }
  }
}

/* 功能图标栏 */
.action-bar {
  display: flex;
  align-items: center;
  gap: 24px;

  .action-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    color: #333;
    cursor: pointer;
    transition: all 0.3s;

    i {
      font-size: 18px;
    }

    .label {
      font-size: 12px;
      transform: scale(0.9);
    }

    &:hover {
      color: #000;
      transform: translateY(-2px);
    }

    /* 发布按钮特殊样式 */
    &.primary {
      background: #ffda44; /* 闲鱼黄 */
      color: #333 !important; /* 黑色文字，对比度更高 */
      padding: 8px 20px;
      border-radius: 20px;
      flex-direction: row; /* 图标文字横排 */
      gap: 6px;
      box-shadow: 0 4px 10px rgba(255, 218, 68, 0.4);

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 15px rgba(255, 218, 68, 0.5);
      }
    }
  }
}

/* 用户入口 */
.user-entry {
  display: flex;
  align-items: center;
  margin-left: 10px;

  .auth-link {
    color: #333;
    font-size: 14px;
    cursor: pointer;
    transition: color 0.3s;

    &:hover {
      color: #000;
    }
  }

  .divider {
    margin: 0 8px;
    color: #666;
  }

  .avatar-box {
    cursor: pointer;
    border-radius: 50%;
    padding: 2px;
    border: 2px solid transparent;
    transition: all 0.3s;

    &:hover {
      border-color: rgba(0, 0, 0, 0.1);
    }

    .user-avatar {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      display: block;
      object-fit: cover;
    }
  }
}

/* 主内容区 */
.main-content {
  flex: 1;
  width: 100%;
  padding-top: 20px;
}
</style>

<!-- 修复页面切换时滚动条显隐导致的布局抖动 -->
<style>
html {
  overflow-y: scroll;
}
</style>
