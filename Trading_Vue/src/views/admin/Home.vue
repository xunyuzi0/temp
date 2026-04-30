<template>
  <div class="menu-container">
    <div class="menu-side" :class="{ 'menu-side-narrow': flag }">
      <div style="display: flex;align-items: center;">
        <Logo
          name="康养产品"
          style="padding: 0 40px;margin: 15px 0;"
          :flag="flag"
          :bag="colorLogo"
        />
      </div>
      <div style="margin-top: 12px;">
        <AdminMenu
          :flag="flag"
          :routes="adminRoutes"
          :bag="bagMenu"
          @select="handleRouteSelect"
        />
      </div>
    </div>
    <div class="main">
      <div class="header-section">
        <LevelHeader
          @eventListener="eventListener"
          @selectOperation="selectOperation"
          :tag="tag"
          :userInfo="userInfo"
        />
      </div>
      <div class="content-section">
        <router-view></router-view>
      </div>
    </div>
    <!-- 个人中心 -->
    <el-dialog
      :show-close="false"
      :visible.sync="dialogOperation"
      width="420px"
      custom-class="premium-dialog"
      append-to-body
    >
      <div class="dialog-content">
        <div class="dialog-header">
          <div class="title">个人中心</div>
          <div class="subtitle">查看或修改您的个人信息</div>
        </div>

        <div class="avatar-section">
          <el-upload
            class="avatar-uploader-custom"
            action="/api/trading-system/v1.0/file/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
          >
            <div v-if="userInfo.url" class="avatar-preview">
              <img :src="userInfo.url" />
              <div class="hover-mask">
                <i class="el-icon-camera-solid"></i>
              </div>
            </div>
            <div v-else class="avatar-placeholder">
              <i class="el-icon-plus"></i>
              <span>上传头像</span>
            </div>
          </el-upload>
        </div>

        <div class="form-section">
          <div class="input-group">
            <span class="label">用户名</span>
            <el-input
              v-model="userInfo.name"
              placeholder="请输入用户名"
              clearable
            ></el-input>
          </div>
          <div class="input-group">
            <span class="label">用户邮箱</span>
            <el-input
              v-model="userInfo.email"
              placeholder="请输入用户邮箱"
              clearable
            ></el-input>
          </div>
        </div>

        <div class="dialog-footer">
          <el-button class="btn-cancel" @click="dialogOperation = false"
            >取消</el-button
          >
          <el-button class="btn-confirm" type="primary" @click="updateUserInfo">
            保存修改
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import request from '@/utils/request.js'
import router from '@/router/index'
import { clearToken } from '@/utils/storage'
import AdminMenu from '@/components/VerticalMenu.vue'
import Logo from '@/components/Logo.vue'
import LevelHeader from '@/components/LevelHeader.vue'
export default {
  name: 'Admin',
  components: {
    Logo,
    LevelHeader,
    AdminMenu,
  },
  data() {
    return {
      adminRoutes: [],
      activeIndex: '',
      userInfo: {
        id: null,
        url: '',
        name: '',
        role: null,
        email: '',
      },
      flag: false,
      tag: '仪表盘',
      bag: 'rgb(248,248,248)',
      colorLogo: '#1c1c1c',
      bagMenu: 'rgb(248,248,248)',
      dialogOperation: false,
    }
  },
  created() {
    let menus = router.options.routes.filter(route => route.path == '/admin')[0]
    this.adminRoutes = menus.children
    this.tokenCheckLoad()
    this.menuOperationHistory()
  },

  methods: {
    async updateUserInfo() {
      try {
        const userUpdateDTO = {
          userAvatar: this.userInfo.url,
          userName: this.userInfo.name,
          userEmail: this.userInfo.email,
        }
        const resposne = await this.$axios.put(`/user/update`, userUpdateDTO)
        const { data } = resposne
        if (data.code === 200) {
          this.dialogOperation = false
          this.tokenCheckLoad()
          this.$swal.fire({
            title: '修改个人信息',
            text: data.msg,
            icon: 'success',
            showConfirmButton: false,
            timer: 1000,
          })
        }
      } catch (e) {
        this.dialogOperation = false
        this.$swal.fire({
          title: '修改个人信息异常',
          text: e,
          icon: 'error',
          showConfirmButton: false,
          timer: 2000,
        })
        console.error(`修改个人信息异常:${e}`)
      }
    },
    handleAvatarSuccess(res, file) {
      if (res.code !== 200) {
        this.$message.error(`头像上传异常`)
        return
      }
      this.$message.success(`头像上传成功`)
      this.userInfo.url = res.data
    },
    eventListener(event) {
      // 个人中心
      if (event === 'center') {
        this.dialogOperation = true
      }
      // 退出登录
      if (event === 'loginOut') {
        this.loginOut()
      }
    },
    async loginOut() {
      const confirmed = await this.$swalConfirm({
        title: '退出登录？',
        text: `推出后需重新登录？`,
        icon: 'warning',
      })
      if (confirmed) {
        this.$swal.fire({
          title: '退出登录成功',
          text: '1s 后返回登录页面',
          icon: 'success',
          showConfirmButton: false,
          timer: 1000,
        })
        setTimeout(() => {
          clearToken()
          this.$router.push('/login')
        }, 1000)
      }
    },
    menuOperationHistory() {
      this.flag = sessionStorage.getItem('flag') === 'true'
    },
    selectOperation(flag) {
      this.flag = flag
    },
    handleRouteSelect(index) {
      let ary = this.adminRoutes.filter(entity => entity.path == index)
      this.tag = ary[0].name
      if (this.$router.currentRoute.fullPath == index) {
        return
      }
      this.$router.push(index)
    },
    // Token检验
    async tokenCheckLoad() {
      try {
        const res = await request.get('user/auth')
        // 错误处理
        if (res.data.code === 400) {
          this.$message.error(res.data.msg)
          this.$router.push('/login')
          return
        }
        // 用户信息赋值
        const {
          id,
          userAvatar: url,
          userName: name,
          userRole: role,
          userEmail: email,
        } = res.data.data
        this.userInfo = { id, url, name, role, email }
        // 根据角色解析路由
        const rolePath = role === 1 ? '/admin' : '/user'
        const targetMenu = router.options.routes.find(
          route => route.path === rolePath,
        )
        if (targetMenu) {
          this.routers = targetMenu.children
        } else {
          console.warn(`未找到与角色对应的路由：${rolePath}`)
        }
      } catch (error) {
        console.error('获取用户认证信息时发生错误:', error)
        this.$message.error('认证信息加载失败，请重试！')
      }
    },
  },
}
</script>
<style scoped lang="scss">
.menu-container {
  display: flex;
  height: 100vh;
  width: 100%;

  /* 去除菜单右侧默认边框 */
  .el-menu {
    border-right: none !important;
  }

  /* 菜单项基础样式 */
  .el-menu-item {
    margin: 4px 0; /* 增加项之间的间距 */
    border-radius: 0 24px 24px 0; /* 右侧圆角 */
    transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
    color: #606266;
  }

  /* 悬停效果 */
  .el-menu-item:hover {
    background-color: #f5f7fa !important;
    color: #333 !important;
    transform: translateX(4px); /* 悬停时轻微右移 */
  }

  /* 选中高亮状态 - 核心优化 */
  .el-menu-item.is-active {
    background-color: #fff9c4 !important; /* 浅黄色背景 */
    color: #333 !important; /* 文字加深 */
    font-weight: 700; /* 文字加粗 */
    position: relative;
  }

  /* 选中时的图标颜色 */
  .el-menu-item.is-active i {
    color: #333 !important;
    font-weight: 700;
  }

  /* 左侧黄色指示条 */
  .el-menu-item.is-active::before {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    height: 20px;
    width: 4px;
    background-color: #ffda44; /* 主题黄色 */
    border-radius: 0 4px 4px 0;
    box-shadow: 2px 0 8px rgba(255, 218, 68, 0.4); /* 发光效果 */
  }

  /* 假设顶部也是 el-menu */
  .el-menu--horizontal {
    border-bottom: none !important;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03); /* 顶部阴影 */
  }

  .el-menu--horizontal > .el-menu-item {
    border-bottom: 3px solid transparent !important;
    transition: all 0.3s;
  }

  /* 顶部菜单选中状态 */
  .el-menu--horizontal > .el-menu-item.is-active {
    border-bottom: 3px solid #ffda44 !important; /* 底部黄色线条 */
    color: #333 !important;
    font-weight: 700;
    background-color: transparent !important; /* 保持背景透明或白色 */
  }

  .menu-side {
    width: 253px;
    min-width: 95px;
    height: 100vh;
    box-sizing: border-box;
    transition: width 0.3s ease;
    background-color: #ffffff; /* 侧边栏改为纯白 */
    box-shadow: 2px 0 20px rgba(0, 0, 0, 0.05); /* 增加侧边栏立体感 */
    z-index: 10;
  }

  .menu-side-narrow {
    width: 115px;
  }

  .main {
    flex-grow: 1;
    overflow-x: hidden;

    .header-section {
      max-width: 100%;
      padding: 0 15px 0 0;
      background-color: #ffffff; /* 顶部栏背景 */
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05); /* 加深阴影 */
    }

    .content-section {
      flex-grow: 1;
      padding: 20px; /* 增加内边距 */
      box-sizing: border-box;
      overflow-y: auto;
      background-color: #f7f8fa; /* 全局浅灰背景 */
    }
  }
}

/* Premium Dialog Styles */
::v-deep .premium-dialog {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 24px 48px rgba(0, 0, 0, 0.15);

  .el-dialog__header {
    display: none; /* Hide default header */
  }

  .el-dialog__body {
    padding: 0;
  }
}

.dialog-content {
  padding: 32px;
  background: #fff;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.dialog-header {
  text-align: center;
  margin-bottom: 8px;

  .title {
    font-size: 22px;
    font-weight: 700;
    color: #1a1a1a;
    margin-bottom: 8px;
    letter-spacing: -0.5px;
  }

  .subtitle {
    font-size: 14px;
    color: #999;
  }
}

.avatar-section {
  display: flex;
  justify-content: center;

  .avatar-uploader-custom {
    .el-upload {
      cursor: pointer;
      position: relative;
      overflow: hidden;
      border-radius: 50%;
      transition: transform 0.3s;

      &:hover {
        transform: scale(1.05);
      }
    }
  }

  .avatar-preview {
    width: 100px;
    height: 100px;
    border-radius: 50%;
    position: relative;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .hover-mask {
      position: absolute;
      inset: 0;
      background: rgba(0, 0, 0, 0.4);
      display: flex;
      align-items: center;
      justify-content: center;
      opacity: 0;
      transition: opacity 0.3s;
      color: #fff;
      font-size: 24px;
    }

    &:hover .hover-mask {
      opacity: 1;
    }
  }

  .avatar-placeholder {
    width: 100px;
    height: 100px;
    background: #f5f7fa;
    border: 2px dashed #e4e7ed;
    border-radius: 50%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #909399;
    transition: all 0.3s;

    i {
      font-size: 24px;
      margin-bottom: 4px;
    }

    span {
      font-size: 12px;
    }

    &:hover {
      border-color: #ffda44;
      color: #ffda44;
      background: #fff;
    }
  }
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 16px;

  .input-group {
    display: flex;
    flex-direction: column;
    gap: 8px;

    .label {
      font-size: 13px;
      font-weight: 600;
      color: #606266;
      margin-left: 4px;
    }

    ::v-deep .el-input__inner {
      background: #f5f7fa;
      border: 1px solid transparent;
      height: 44px;
      border-radius: 12px;
      padding: 0 16px;
      font-size: 14px;
      transition: all 0.3s;

      &:focus {
        background: #fff;
        border-color: #ffda44;
        box-shadow: 0 0 0 3px rgba(255, 218, 68, 0.15);
      }
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 12px;

  .el-button {
    border: none;
    width: 130px;
    height: 44px;
    padding: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 600;
    border-radius: 12px;
    font-size: 15px;

    &.btn-cancel {
      background: #f5f7fa;
      color: #606266;
      &:hover {
        background: #e4e7ed;
      }
    }

    &.btn-confirm {
      background: #ffda44;
      color: #333;
      box-shadow: 0 4px 12px rgba(255, 218, 68, 0.3);
      &:hover {
        background: #ffcd2e;
        transform: translateY(-1px);
        box-shadow: 0 6px 16px rgba(255, 218, 68, 0.4);
      }
      &:active {
        transform: translateY(0);
      }
    }
  }
}
</style>
