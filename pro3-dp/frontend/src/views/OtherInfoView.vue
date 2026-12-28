<template>
  <div class="page page-info">
    <div class="header">
      <div class="header-back-btn" @click="$router.back()"><i class="el-icon-arrow-left"></i></div>
      <div class="header-title">&nbsp;&nbsp;&nbsp;</div>
    </div>
    <div class="basic">
      <div class="basic-icon">
        <img :src="user.icon || '/imgs/icons/default-icon.png'" alt="" />
      </div>
      <div class="basic-info">
        <div class="name">{{ user.nickName }}</div>
        <span>杭州</span>
      </div>
      <div class="logout-btn" @click="follow" style="text-align: center">
        {{ followed ? '取消关注' : '关注' }}
      </div>
    </div>
    <div class="introduce">
      <span v-if="info.introduce">{{ info.introduce }}</span>
      <span v-else>这个人很懒，什么都没有留下</span>
    </div>
    <div class="content">
      <el-tabs v-model="activeName" @tab-click="handleClick">
        <el-tab-pane label="笔记" name="1">
          <div v-for="b in blogs" :key="b.id" class="blog-item" @click="$router.push({ path: '/blog-detail', query: { id: b.id } })">
            <div class="blog-img"><img :src="(b.images || '').split(',')[0]" alt="" /></div>
            <div class="blog-info">
              <div class="blog-title">{{ b.title }}</div>
              <div class="blog-liked"><img src="/imgs/thumbup.png" alt="" /> {{ b.liked }}</div>
              <div class="blog-comments"><i class="el-icon-chat-dot-round"></i> {{ b.comments }}</div>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="共同关注" name="2">
          <div>你们都关注了：</div>
          <div class="follow-info" v-for="u in commonFollows" :key="u.id">
            <div class="follow-info-icon" @click="toOtherInfo(u.id)">
              <img :src="u.icon || '/imgs/icons/default-icon.png'" alt="" />
            </div>
            <div class="follow-info-name">
              <div class="name">{{ u.nickName }}</div>
            </div>
            <div class="follow-info-btn" @click="toOtherInfo(u.id)">去主页看看</div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    <foot-bar :active-btn="0" />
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
      loginUser: {},
      activeName: '1',
      info: {},
      blogs: [],
      followed: false,
      commonFollows: []
    }
  },
  created() {
    this.queryUser()
    this.queryLoginUser()
  },
  watch: {
    '$route.query.id'() {
      this.queryUser()
    }
  },
  methods: {
    queryBlogs() {
      http.get('/blog/of/user', { params: { id: this.user.id, current: 1 } })
        .then(({ data }) => {
          this.blogs = data
        })
        .catch((err) => this.$message.error(err))
    },
    queryLoginUser() {
      http.get('/user/me')
        .then(({ data }) => {
          this.loginUser = data
        })
        .catch(() => {})
    },
    queryUser() {
      const id = this.$route.query.id
      http.get('/user/' + id)
        .then(({ data }) => {
          this.user = data
          this.queryUserInfo()
          this.queryBlogs()
          this.isFollowed()
        })
        .catch((err) => this.$message.error(err))
    },
    queryUserInfo() {
      http.get('/user/info/' + this.user.id)
        .then(({ data }) => {
          if (!data) return
          this.info = data
        })
        .catch((err) => this.$message.error(err))
    },
    isFollowed() {
      http.get('/follow/or/not/' + this.user.id)
        .then(({ data }) => {
          this.followed = data
        })
        .catch((err) => this.$message.error(err))
    },
    queryCommonFollow() {
      http.get('/follow/common/' + this.user.id)
        .then(({ data }) => {
          this.commonFollows = data
        })
        .catch((err) => this.$message.error(err))
    },
    follow() {
      http.put('/follow/' + this.user.id + '/' + !this.followed)
        .then(() => {
          this.$message.success(this.followed ? '已取消关注' : '已关注')
          this.followed = !this.followed
        })
        .catch((err) => this.$message.error(err))
    },
    handleClick(t) {
      if (t.name === '2') {
        this.queryCommonFollow()
      }
    },
    toOtherInfo(id) {
      this.$router.push({ path: '/other-info', query: { id } })
    }
  }
}
</script>

<style scoped>
.page {
  height: 100%;
}
</style>
