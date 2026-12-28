<template>
  <div class="page page-info">
    <div class="header">
      <div class="header-back-btn" @click="$router.back()"><i class="el-icon-arrow-left"></i></div>
      <div class="header-title">资料编辑&nbsp;&nbsp;&nbsp;</div>
    </div>
    <div class="edit-container">
      <div class="info-box">
        <div class="info-item">
          <div class="info-label">头像</div>
          <div class="info-btn">
            <img width="35" :src="user.icon || '/imgs/icons/default-icon.png'" alt="" />
            <div><i class="el-icon-arrow-right"></i></div>
          </div>
        </div>
        <div class="divider"></div>
        <div class="info-item">
          <div class="info-label">昵称</div>
          <div class="info-btn">
            <div>{{ user.nickName }}</div>
            <div><i class="el-icon-arrow-right"></i></div>
          </div>
        </div>
        <div class="divider"></div>
        <div class="info-item">
          <div class="info-label">个人介绍</div>
          <div class="info-btn">
            <div style="overflow: hidden; width: 150px; text-align: right">{{ info.introduce || '介绍一下自己' }}</div>
            <div><i class="el-icon-arrow-right"></i></div>
          </div>
        </div>
      </div>
      <div class="info-box">
        <div class="info-item">
          <div class="info-label">性别</div>
          <div class="info-btn">
            <div>{{ info.gender || '选择' }}</div>
            <div><i class="el-icon-arrow-right"></i></div>
          </div>
        </div>
        <div class="divider"></div>
        <div class="info-item">
          <div class="info-label">城市</div>
          <div class="info-btn">
            <div>{{ info.city || '选择' }}</div>
            <div><i class="el-icon-arrow-right"></i></div>
          </div>
        </div>
        <div class="divider"></div>
        <div class="info-item">
          <div class="info-label">生日</div>
          <div class="info-btn">
            <div>{{ info.birthday || '添加' }}</div>
            <div><i class="el-icon-arrow-right"></i></div>
          </div>
        </div>
      </div>
    </div>
    <foot-bar :active-btn="4" />
  </div>
</template>

<script>
import http from '../api/http'
import FootBar from '../components/FootBar.vue'

export default {
  components: { FootBar },
  data() {
    return {
      user: {},
      info: {}
    }
  },
  created() {
    http.get('/user/me')
      .then(({ data }) => {
        this.user = data
        this.info = JSON.parse(sessionStorage.getItem('userInfo')) || {}
      })
      .catch((err) => {
        this.$message.error(err)
        setTimeout(() => this.$router.push('/login'), 1000)
      })
  }
}
</script>

<style scoped>
.page {
  height: 100%;
}
</style>
