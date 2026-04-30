<template>
  <div class="login-container">
    <div class="login-card">
      <!-- 左侧插画区 -->
      <div class="illustration-side">
        <div class="content-box">
          <img src="/bag.png" alt="Login Illustration" />
        </div>
      </div>

      <!-- 右侧表单区 -->
      <div class="form-side">
        <div class="header">
          <h3 class="title">欢迎回来</h3>
          <p class="subtitle">登录康养产品交易平台</p>
        </div>

        <div class="form-group">
          <div class="input-wrapper">
            <input v-model="act" type="text" placeholder="请输入账号" />
          </div>
          <div class="input-wrapper">
            <input v-model="pwd" type="password" placeholder="请输入密码" />
          </div>
        </div>

        <button class="submit-btn" @click="login">立即登录</button>

        <div class="footer">
          <span>还没有账号？</span>
          <span class="link" @click="toDoRegister">立即注册</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
const DELAY_TIME = 1300
import request from '@/utils/request.js'
import { setToken } from '@/utils/storage.js'
import md5 from 'js-md5'
import Logo from '@/components/Logo.vue'
export default {
  name: 'Login',
  components: { Logo },
  data() {
    return {
      act: '',
      pwd: '',
      colorLogo: 'rgb(38,38,38)',
    }
  },
  methods: {
    // 跳转注册页面
    toDoRegister() {
      this.$router.push('/register')
    },
    async login() {
      if (!this.act || !this.pwd) {
        this.$swal.fire({
          title: '填写校验',
          text: '账号或密码不能为空',
          icon: 'error',
          showConfirmButton: false,
          timer: DELAY_TIME,
        })
        return
      }
      const hashedPwd = md5(md5(this.pwd))
      const paramDTO = { userAccount: this.act, userPwd: hashedPwd }
      try {
        const { data } = await request.post(`user/login`, paramDTO)
        if (data.code !== 200) {
          this.$swal.fire({
            title: '登录失败',
            text: data.msg,
            icon: 'error',
            showConfirmButton: false,
            timer: DELAY_TIME,
          })
          return
        }
        setToken(data.data.token)
        // 根据角色延迟跳转
        setTimeout(() => {
          const { role } = data.data
          sessionStorage.setItem('role', role)
          this.navigateToRole(role)
        }, DELAY_TIME)
      } catch (error) {
        console.error('登录请求错误:', error)
        this.$message.error('登录请求出错，请重试！')
      }
    },
    navigateToRole(role) {
      switch (role) {
        case 1:
          this.$router.push('/admin')
          break
        case 2:
          //   console.log('用户角色：', role)
          this.$router.push('/user')
          break
        default:
          console.warn('未知的角色类型:', role)
          break
      }
    },
  },
}
</script>

<style lang="scss" scoped>
* {
  user-select: none;
}

/* 全屏容器 */
.login-container {
  width: 100%;
  min-height: 100vh;
  background-color: #eff2f7; /* 浅灰背景，更护眼 */
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  box-sizing: border-box;
}

/* 登录大卡片 */
.login-card {
  display: flex;
  width: 900px;
  height: 550px;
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
    #fffbeb 0%,
    #fff3c4 100%
  ); /* 浅黄渐变背景 */
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;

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
  padding: 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;

  .header {
    margin-bottom: 40px;
    .title {
      font-size: 32px;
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
    gap: 20px;
    margin-bottom: 30px;
  }

  .input-wrapper {
    input {
      width: 100%;
      height: 50px;
      background: #f7f8fa; /* 浅灰输入框背景 */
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
        border-color: #ffda44; /* 聚焦变黄 */
        box-shadow: 0 0 0 3px rgba(255, 218, 68, 0.1);
      }
    }
  }

  .submit-btn {
    width: 100%;
    height: 50px;
    background: #ffda44; /* 闲鱼黄 */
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
