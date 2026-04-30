<template>
  <div class="page-wrapper">
    <div class="section-header">
      <div class="title">个人中心</div>
      <div class="subtitle">管理您的个人信息与安全设置</div>
    </div>

    <div class="center-layout">
      <div class="side-menu">
        <div
          class="menu-item"
          :class="{ active: tagSelected === '修改资料' }"
          @click="condition('修改资料')"
        >
          <i class="el-icon-user"></i>
          <span>修改资料</span>
        </div>

        <div
          class="menu-item"
          :class="{ active: tagSelected === '修改密码' }"
          @click="condition('修改密码')"
        >
          <i class="el-icon-lock"></i>
          <span>修改密码</span>
        </div>

        <div
          class="menu-item"
          :class="{ active: tagSelected === '收货地址' }"
          @click="condition('收货地址')"
        >
          <i class="el-icon-location-information"></i>
          <span>收货地址</span>
        </div>

        <div class="menu-divider"></div>

        <div
          class="menu-item logout"
          :class="{ active: tagSelected === '退出登录' }"
          @click="condition('退出登录')"
        >
          <i class="el-icon-switch-button"></i>
          <span>退出登录</span>
        </div>
      </div>

      <div class="content-card">
        <div v-if="tagSelected === '修改资料'">
          <div class="card-header-line">基本资料</div>
          <Self />
        </div>

        <div v-else-if="tagSelected === '修改密码'">
          <div class="card-header-line">安全设置</div>
          <ResetPwd />
        </div>

        <div v-else-if="tagSelected === '收货地址'">
          <div class="card-header-line">地址管理</div>
          <MyAddress />
        </div>

        <div v-else-if="tagSelected === '退出登录'" class="logout-wrapper">
          <el-result
            icon="warning"
            title="确认退出登录？"
            subTitle="退出后需要重新登录才能使用完整功能"
          >
            <template slot="extra">
              <button class="btn-logout-confirm" @click="loginout">
                确认退出
              </button>
            </template>
          </el-result>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import ResetPwd from '@/views/user/ResetPwd'
import Self from '@/views/user/Self'
// 3. 引入之前写好的独立组件页面
import MyAddress from '@/views/user/MyAddress'

export default {
  // 注册组件
  components: { ResetPwd, Self, MyAddress },
  data() {
    return {
      tags: ['修改资料', '修改密码', '收货地址', '退出登录'],
      tagSelected: '',
      defaultPath: '修改资料',
    }
  },
  created() {
    // 简单的路由参数判断，允许从其他页面直接跳转到地址栏
    // 例如：this.$router.push({ path: '/user/center', query: { tab: 'address' }})
    const tab = this.$route.query.tab
    if (tab === 'address') {
      this.condition('收货地址')
    } else {
      this.condition(this.defaultPath)
    }
  },
  methods: {
    loginout() {
      sessionStorage.setItem('token', null)
      sessionStorage.setItem('userInfo', null)
      this.$router.push('/login')
    },
    condition(tag) {
      this.tagSelected = tag
    },
    returnPage() {
      this.$router.go(-1)
    },
  },
}
</script>

<style scoped lang="scss">
.page-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
}

.section-header {
  margin-bottom: 30px;
  .title {
    font-size: 28px;
    font-weight: 700;
    color: #333;
    margin-bottom: 8px;
  }
  .subtitle {
    font-size: 14px;
    color: #999;
  }
}

.center-layout {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

/* 左侧菜单 */
.side-menu {
  width: 260px;
  background: #fff;
  border-radius: 20px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  flex-shrink: 0;

  .menu-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px 20px;
    border-radius: 12px;
    color: #666;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s;
    margin-bottom: 8px;

    i {
      font-size: 18px;
    }

    &:hover {
      background: #f9f9f9;
      color: #333;
    }

    &.active {
      background: #ffda44;
      color: #333;
      font-weight: 600;
      box-shadow: 0 4px 12px rgba(255, 218, 68, 0.3);
    }

    &.logout {
      color: #ff4d4f;
      &:hover {
        background: #fff1f0;
      }
      &.active {
        background: #ff4d4f;
        color: #fff;
        box-shadow: 0 4px 12px rgba(255, 77, 79, 0.3);
      }
    }
  }

  .menu-divider {
    height: 1px;
    background: #f0f0f0;
    margin: 12px 10px;
  }
}

/* 右侧内容 */
.content-card {
  flex: 1;
  background: #fff;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.02);
  min-height: 500px;

  .card-header-line {
    font-size: 20px;
    font-weight: 700;
    color: #333;
    margin-bottom: 30px;
    padding-bottom: 15px;
    border-bottom: 1px solid #f0f0f0;
  }
}

.logout-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 400px;

  .btn-logout-confirm {
    background: #333;
    color: #fff;
    border: none;
    padding: 10px 30px;
    border-radius: 100px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s;
    &:hover {
      background: #000;
    }
  }
}
</style>
