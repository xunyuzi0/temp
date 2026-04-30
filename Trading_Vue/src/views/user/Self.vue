<template>
  <div class="form-wrapper">
    <!-- 头像上传 -->
    <div class="avatar-section">
      <el-upload
        class="avatar-uploader"
        action="http://localhost:21090/api/trading-system/v1.0/file/upload"
        :show-file-list="false"
        :on-success="handleAvatarSuccess"
      >
        <div v-if="userAvatar" class="avatar-box">
          <img :src="userAvatar" class="avatar" />
          <div class="mask"><i class="el-icon-camera"></i></div>
        </div>
        <i v-else class="el-icon-plus avatar-uploader-icon"></i>
      </el-upload>
      <div class="avatar-tip">点击头像可更换</div>
    </div>

    <!-- 表单字段 -->
    <div class="form-group">
      <div class="label">昵称</div>
      <el-input
        v-model="userInfo.userName"
        placeholder="请输入昵称"
        class="custom-input"
      ></el-input>
    </div>

    <div class="form-group">
      <div class="label">邮箱</div>
      <el-input
        v-model="userInfo.userEmail"
        placeholder="请输入邮箱"
        class="custom-input"
      ></el-input>
    </div>

    <!-- 状态展示 -->
    <div class="status-row">
      <div class="status-item">
        <div class="label">
          账号状态
          <el-tooltip
            content="一经封号，不可登录，不可使用系统功能"
            placement="top"
          >
            <i class="el-icon-info info-icon"></i>
          </el-tooltip>
        </div>
        <div
          class="status-badge"
          :class="!userInfo.isLogin ? 'success' : 'error'"
        >
          <i
            :class="!userInfo.isLogin ? 'el-icon-success' : 'el-icon-error'"
          ></i>
          {{ !userInfo.isLogin ? '正常' : '已被封禁' }}
        </div>
      </div>

      <div class="status-item">
        <div class="label">
          留言状态
          <el-tooltip content="禁言后，互动功能受限" placement="top">
            <i class="el-icon-info info-icon"></i>
          </el-tooltip>
        </div>
        <div
          class="status-badge"
          :class="!userInfo.isWord ? 'success' : 'error'"
        >
          <i
            :class="!userInfo.isWord ? 'el-icon-success' : 'el-icon-error'"
          ></i>
          {{ !userInfo.isWord ? '正常' : '已被封禁' }}
        </div>
      </div>
    </div>

    <div class="form-footer">
      <button class="btn-save" @click="postInfo">保存修改</button>
    </div>
  </div>
</template>
<script>
export default {
  name: 'Self',
  data() {
    return {
      userInfo: {},
      userAvatar: '',
    }
  },
  created() {
    this.auth()
  },
  methods: {
    // 提交个人信息修改
    async postInfo() {
      const { userName, userEmail } = this.userInfo
      const userUpdateDTO = {
        userAvatar: this.userAvatar,
        userName,
        userEmail,
      }
      const { data } = await this.$axios.put('/user/update', userUpdateDTO)
      this.$notify({
        position: 'button-right',
        duration: 1000,
        title: '编辑个人信息',
        message: data.code === 200 ? '编辑成功' : '编辑失败',
        type: data.code === 200 ? 'success' : 'error',
      })
      // 返回首页
      if (data.code === 200) {
        this.auth()
      }
    },
    // 头像上传
    async handleAvatarSuccess(res, file) {
      this.$notify({
        duration: 1500,
        title: '头像上传',
        message: res.code === 200 ? '上传成功' : '上传失败',
        type: res.code === 200 ? 'success' : 'error',
      })
      // 上传成功则更新用户头像
      if (res.code === 200) {
        this.userAvatar = res.data

        // ✅ 新增：立即调用更新用户信息接口
        try {
          const userUpdateDTO = {
            userAvatar: res.data, // 使用返回的完整URL
            userName: this.userInfo.userName,
            userEmail: this.userInfo.userEmail,
          }

          const { data } = await this.$axios.put('/user/update', userUpdateDTO)

          this.$notify({
            position: 'bottom-right',
            duration: 1000,
            title: '头像更新',
            message: data.code === 200 ? '头像更新成功' : '头像更新失败',
            type: data.code === 200 ? 'success' : 'error',
          })

          // 更新成功后重新获取用户信息
          if (data.code === 200) {
            await this.auth()
          }
        } catch (error) {
          console.error('更新用户头像失败:', error)
          this.$notify({
            position: 'bottom-right',
            duration: 1000,
            title: '头像更新',
            message: '更新失败，请重试',
            type: 'error',
          })
        }
      }
    },
    // Token 检验 ,取得用户信息
    async auth() {
      const { data } = await this.$axios.get('/user/auth')
      if (data.code !== 200) {
        // Token校验异常
        this.$router.push('/')
      } else {
        this.userInfo = data.data
        this.userAvatar = data.data.userAvatar
      }
    },
  },
}
</script>
<style scoped lang="scss">
.form-wrapper {
  max-width: 480px;
  margin: 0 auto;
  padding-top: 10px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30px;

  .avatar-uploader {
    width: 100px;
    height: 100px;
    border-radius: 50%;
    overflow: hidden;
    border: 2px solid #f0f0f0;
    cursor: pointer;
    position: relative;
    transition: all 0.3s;

    &:hover {
      border-color: #ffda44;
      .mask {
        opacity: 1;
      }
    }
  }

  .avatar-box {
    width: 100%;
    height: 100%;
    position: relative;
  }

  .avatar {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .mask {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 24px;
    opacity: 0;
    transition: opacity 0.3s;
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 100px;
    height: 100px;
    line-height: 100px;
    text-align: center;
    background: #f9f9f9;
  }

  .avatar-tip {
    margin-top: 10px;
    font-size: 12px;
    color: #999;
  }
}

.form-group {
  margin-bottom: 20px;
  .label {
    font-size: 14px;
    color: #333;
    margin-bottom: 8px;
    font-weight: 600;
  }
}

/* 状态栏 */
.status-row {
  display: flex;
  gap: 30px;
  margin-top: 10px;
  margin-bottom: 30px;
  background: #f9f9f9;
  padding: 15px 20px;
  border-radius: 12px;

  .status-item {
    .label {
      font-size: 13px;
      color: #666;
      margin-bottom: 6px;
      display: flex;
      align-items: center;
      gap: 4px;
      .info-icon {
        color: #bbb;
        cursor: help;
      }
    }
    .status-badge {
      font-size: 14px;
      font-weight: 600;
      display: flex;
      align-items: center;
      gap: 6px;

      &.success {
        color: #67c23a;
      }
      &.error {
        color: #f56c6c;
      }
    }
  }
}

/* 按钮样式 */
.form-footer {
  text-align: center;
  margin-top: 20px;
}

.btn-save {
  background: #ffda44;
  color: #333;
  border: none;
  border-radius: 100px;
  padding: 12px 50px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(255, 218, 68, 0.4);
  transition: all 0.3s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(255, 218, 68, 0.5);
  }
  &:active {
    transform: translateY(0);
  }
}

/* 深度定制输入框 */
::v-deep .custom-input .el-input__inner {
  background-color: #f7f8fa;
  border: 1px solid transparent;
  border-radius: 12px;
  height: 46px;
  line-height: 46px;
  font-size: 15px;
  color: #333;
  transition: all 0.3s;

  &:hover {
    background-color: #fff;
    box-shadow: 0 0 0 1px #e0e0e0 inset;
  }

  &:focus {
    background-color: #fff;
    box-shadow: 0 0 0 2px #ffda44 inset;
  }
}
</style>
