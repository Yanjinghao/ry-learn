<template>
  <div class="login-container page-login">
    <div class="header">
      <div class="header-back-btn" @click="$router.back()"><i class="el-icon-arrow-left"></i></div>
      <div class="header-title">密码登录&nbsp;&nbsp;&nbsp;</div>
    </div>
    <div class="content">
      <div class="login-form">
        <el-input placeholder="请输入手机号" v-model="form.phone"></el-input>
        <div style="height: 5px"></div>
        <el-input placeholder="请输入密码" v-model="form.password"></el-input>
        <div style="text-align: center; color: #8c939d; margin: 5px 0">
          <a href="javascript:void(0)">忘记密码</a>
        </div>
        <el-button @click="login" style="width: 100%; background-color: #f63; color: #fff">登录</el-button>
        <div style="text-align: right; color: #333333; margin: 5px 0">
          <a href="javascript:void(0)" @click="$router.push('/login')">验证码登录</a>
        </div>
      </div>
      <div class="login-radio">
        <div>
          <input type="radio" name="readed" v-model="radio" value="1" />
          <label for="readed"></label>
        </div>
        <div>
          我已阅读并同意
          <a href="javascript:void(0)">《点评用户服务协议》</a>、
          <a href="javascript:void(0)">《隐私政策》</a>
          等，接受免除或者限制责任、诉讼管辖约定等粗体标示条款
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import http from '../api/http'

export default {
  data() {
    return {
      radio: '',
      form: {}
    }
  },
  methods: {
    login() {
      if (!this.radio) {
        this.$message.error('请先确认阅读用户协议！')
        return
      }
      http.post('/user/login', this.form)
        .then(({ data }) => {
          if (data) {
            sessionStorage.setItem('token', data)
          }
          this.$router.push('/info')
        })
        .catch((err) => this.$message.error(err))
    }
  }
}
</script>
