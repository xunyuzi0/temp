<template>
  <div class="form-wrapper">
    <!-- 原始密码 -->
    <div class="form-group">
      <div class="label">原始密码</div>
      <el-input
        v-model="oldPwd"
        placeholder="请输入原始密码"
        show-password
        class="custom-input"
      ></el-input>
    </div>

    <!-- 新密码 -->
    <div class="form-group">
      <div class="label">新密码</div>
      <el-input
        v-model="newPwd"
        placeholder="请输入新密码"
        show-password
        class="custom-input"
      ></el-input>
    </div>

    <!-- 确认密码 -->
    <div class="form-group">
      <div class="label">确认密码</div>
      <el-input
        v-model="againPwd"
        placeholder="请再次输入新密码"
        show-password
        class="custom-input"
      ></el-input>
    </div>

    <div class="form-footer">
      <button class="btn-save" @click="postInfo">确认修改</button>
    </div>
  </div>
</template>
<script>
import { clearToken } from '@/utils/storage'
export default {
  name: 'ResetPwd',
  data() {
    return {
      oldPwd: '',
      newPwd: '',
      againPwd: '',
    }
  },
  methods: {
    // 提交密码信息
    async postInfo() {
      // 前端校验
      if (!this.oldPwd || !this.newPwd || !this.againPwd) {
        this.$notify({
          duration: 1000,
          title: '修改密码',
          message: '密码不能为空',
          type: 'error',
        })
        return
      }

      const userUpdatePwdDTO = {
        oldPwd: this.$md5(this.$md5(this.oldPwd)),
        newPwd: this.$md5(this.$md5(this.newPwd)),
        againPwd: this.$md5(this.$md5(this.againPwd)),
      }
      const { data } = await this.$axios.put(
        '/user/updatePwd',
        userUpdatePwdDTO,
      )
      this.$notify({
        duration: 1000,
        title: '修改密码',
        message: data.code === 200 ? '修改成功，请重新登录' : data.msg,
        type: data.code === 200 ? 'success' : 'error',
      })
      if (data.code === 200) {
        clearToken()
        this.$router.push('/')
      }
    },
  },
}
</script>
<style scoped lang="scss">
.form-wrapper {
  max-width: 400px;
  margin: 0 auto;
  padding-top: 20px;
}

.form-group {
  margin-bottom: 24px;
  .label {
    font-size: 14px;
    color: #333;
    margin-bottom: 8px;
    font-weight: 600;
  }
}

.form-footer {
  text-align: center;
  margin-top: 40px;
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
