<template>
  <div class="register-container">
    <div class="register-card">
      <!-- 左侧插画区 -->
      <div class="illustration-side">
        <div class="content-box">
          <img src="/bag.png" alt="Register Illustration" />
        </div>
      </div>

      <!-- 右侧表单区 -->
      <div class="form-side">
        <div class="header">
          <h3 class="title">注册新身份</h3>
          <p class="subtitle">加入我们，开启康养之旅</p>
        </div>

        <div class="form-group">
          <div class="input-wrapper">
            <input v-model="act" type="text" placeholder="设置账号" />
          </div>
          <div class="input-wrapper">
            <input v-model="name" type="text" placeholder="设置昵称" />
          </div>
          <div class="input-wrapper">
            <input v-model="pwd" type="password" placeholder="设置密码" />
          </div>
          <div class="input-wrapper">
            <input
              v-model="pwdConfirm"
              type="password"
              placeholder="确认密码"
            />
          </div>
        </div>

        <button class="register-btn" @click="registerFunc">立即注册</button>

        <div class="footer">
          <span>已有账户？</span>
          <span class="link" @click="toDoLogin">返回登录</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
const DELAY_TIME = 1300
import request from '@/utils/request.js'
import md5 from 'js-md5'
import Logo from '@/components/Logo.vue'
export default {
  name: 'Register',
  components: { Logo },
  data() {
    return {
      act: '', // 账号
      pwd: '', // 密码
      pwdConfirm: '', // 确认密码
      name: '', // 用户名
    }
  },
  methods: {
    // 返回登录页面
    toDoLogin() {
      this.$router.push('/login')
    },
    async registerFunc() {
      if (!this.act || !this.pwd || !this.pwdConfirm || !this.name) {
        this.$swal.fire({
          title: '填写校验',
          text: '账号或密码或用户名不能为空',
          icon: 'error',
          showConfirmButton: false,
          timer: DELAY_TIME,
        })
        return
      }
      if (this.pwd !== this.pwdConfirm) {
        this.$swal.fire({
          title: '填写校验',
          text: '前后密码输入不一致',
          icon: 'error',
          showConfirmButton: false,
          timer: DELAY_TIME,
        })
        return
      }
      const hashedPwd = md5(md5(this.pwd))
      const paramDTO = {
        userAccount: this.act,
        userPwd: hashedPwd,
        userName: this.name,
      }
      try {
        const { data } = await request.post(`user/register`, paramDTO)
        if (data.code !== 200) {
          this.$swal.fire({
            title: '注册失败',
            text: data.msg,
            icon: 'error',
            showConfirmButton: false,
            timer: DELAY_TIME,
          })
          return
        }
        // 使用Swal通知注册成功，延迟后跳转
        this.$swal.fire({
          title: '注册成功',
          text: '即将返回登录页...',
          icon: 'success',
          showConfirmButton: false,
          timer: DELAY_TIME,
        })
        // 根据角色延迟跳转
        setTimeout(() => {
          this.$router.push('/login')
        }, DELAY_TIME)
      } catch (error) {
        console.error('注册请求错误:', error)
      }
    },
  },
}
</script>

<style lang="scss" scoped>
* {
  user-select: none;
}

.register-container {
  width: 100%;
  min-height: 100vh;
  background-color: #eff2f7; /* 统一浅灰背景 */
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  box-sizing: border-box;
}

/* 注册大卡片 - 双栏布局 */
.register-card {
  display: flex;
  width: 900px;
  height: 600px; /* 比登录页稍高一点，因为输入框多 */
  background: #fff;
  border-radius: 24px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.08); /* 高端弥散阴影 */
  overflow: hidden;
}

/* 左侧插画区 */
.illustration-side {
  flex: 1;
  background: linear-gradient(
    135deg,
    #e0f7fa 0%,
    #e8f5e9 100%
  ); /* 清新绿/蓝渐变，区别于登录页 */
  display: flex;
  justify-content: center;
  align-items: center;

  .content-box {
    width: 80%;
    text-align: center;
    img {
      width: 100%;
      max-width: 320px;
      filter: drop-shadow(0 10px 20px rgba(0, 0, 0, 0.1));
      transition: transform 0.3s ease;
    }
    &:hover img {
      transform: scale(1.05);
    }
  }
}

/* 右侧表单区 */
.form-side {
  flex: 1;
  padding: 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;

  .header {
    margin-bottom: 30px;
    .title {
      font-size: 30px;
      font-weight: 700;
      color: #333;
      margin-bottom: 10px;
    }
    .subtitle {
      font-size: 14px;
      color: #999;
    }
  }

  .form-group {
    display: flex;
    flex-direction: column;
    gap: 18px;
    margin-bottom: 30px;
  }

  .input-wrapper {
    input {
      width: 100%;
      height: 46px; /* 稍微调小一点高度以适应更多输入框 */
      background: #f7f8fa;
      border: 1px solid transparent;
      border-radius: 12px;
      padding: 0 20px;
      font-size: 15px;
      color: #333;
      outline: none;
      transition: all 0.3s;

      &::placeholder {
        color: #bbb;
      }

      &:focus {
        background: #fff;
        border-color: #ffda44;
        box-shadow: 0 0 0 3px rgba(255, 218, 68, 0.1);
      }
    }
  }

  .register-btn {
    width: 100%;
    height: 50px;
    background: #ffda44;
    color: #333;
    font-size: 16px;
    font-weight: 600;
    border: none;
    border-radius: 100px;
    cursor: pointer;
    transition: all 0.3s;
    box-shadow: 0 4px 15px rgba(255, 218, 68, 0.3);

    &:hover {
      background: #ffcd2e;
      transform: translateY(-2px);
      box-shadow: 0 6px 20px rgba(255, 218, 68, 0.4);
    }
  }

  .footer {
    margin-top: 20px;
    text-align: center;
    font-size: 14px;
    color: #999;
    .link {
      color: #333;
      font-weight: 600;
      cursor: pointer;
      margin-left: 5px;
      &:hover {
        text-decoration: underline;
      }
    }
  }
}
</style>

<!-- 全局样式重置 -->
<style>
body {
  margin: 0;
  padding: 0;
  overflow-x: hidden;
}
</style>
