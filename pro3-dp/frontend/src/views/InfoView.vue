<template>
  <div class="page page-info">
    <div class="header">
      <div class="header-back-btn" @click="$router.back()"><i class="el-icon-arrow-left"></i></div>
      <div class="header-title">个人主页&nbsp;&nbsp;&nbsp;</div>
    </div>
    <div class="basic">
      <div class="basic-icon">
        <img :src="user.icon || '/imgs/icons/default-icon.png'" alt="" />
      </div>
      <div class="basic-info">
        <div class="name">{{ user.nickName }}</div>
        <span>杭州</span>
        <div class="edit-btn" @click="$router.push('/info-edit')">编辑资料</div>
      </div>
      <div class="logout-btn" @click="logout">退出登录</div>
    </div>
    <div class="introduce">
      <span v-if="info.introduce">{{ info.introduce }}</span>
      <span v-else>添加个人简介，让大家更好的认识你 <i class="el-icon-edit"></i></span>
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
        <el-tab-pane label="评价" name="2">评价</el-tab-pane>
        <el-tab-pane label="粉丝(0)" name="3">粉丝(0)</el-tab-pane>
        <el-tab-pane label="关注(0)" name="4">
          <div class="blog-list" @scroll="onScroll">
            <div class="blog-box" v-for="b in blogs2" :key="b.id">
              <div class="blog-img2" @click="$router.push({ path: '/blog-detail', query: { id: b.id } })">
                <img :src="b.img" alt="" />
              </div>
              <div class="blog-title">{{ b.title }}</div>
              <div class="blog-foot">
                <div class="blog-user-icon"><img :src="b.icon || '/imgs/icons/default-icon.png'" alt="" /></div>
                <div class="blog-user-name">{{ b.name }}</div>
                <div class="blog-liked" @click="addLike(b)">
                  <like-icon :liked="b.isLike" />
                  {{ b.liked }}
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    <foot-bar :active-btn="4" />
  </div>
</template>

<script>
import http from '../api/http'
import FootBar from '../components/FootBar.vue'
import LikeIcon from '../components/LikeIcon.vue'

export default {
  components: { FootBar, LikeIcon },
  data() {
    return {
      user: {},
      activeName: '1',
      info: {},
      blogs: [],
      blogs2: [],
      params: { minTime: 0, offset: 0 },
      isReachBottom: false
    }
  },
  created() {
    this.queryUser()
  },
  methods: {
    queryBlogs() {
      http.get('/blog/of/me')
        .then(({ data }) => {
          this.blogs = data
        })
        .catch((err) => this.$message.error(err))
    },
    queryBlogsOfFollow(clear) {
      if (clear) {
        this.params.offset = 0
        this.params.minTime = Date.now() + 1
      }
      const { minTime, offset } = this.params
      http.get('/blog/of/follow', {
        params: { offset, lastId: minTime || Date.now() + 1 }
      })
        .then(({ data }) => {
          if (!data) return
          const { list, ...params } = data
          list.forEach((b) => {
            b.img = b.images.split(',')[0]
          })
          this.blogs2 = clear ? list : this.blogs2.concat(list)
          this.params = params
        })
        .catch((e) => console.log(e))
    },
    queryUser() {
      http.get('/user/me')
        .then(({ data }) => {
          this.user = data
          this.queryUserInfo()
          this.queryBlogs()
        })
        .catch(() => this.$router.push('/login'))
    },
    queryUserInfo() {
      http.get('/user/info/' + this.user.id)
        .then(({ data }) => {
          if (!data) return
          this.info = data
          sessionStorage.setItem('userInfo', JSON.stringify(data))
        })
        .catch((err) => this.$message.error(err))
    },
    logout() {
      http.post('/user/logout')
        .then(() => {
          sessionStorage.removeItem('token')
          this.$router.push('/')
        })
        .catch((err) => this.$message.error(err))
    },
    handleClick(r) {
      if (r.name === '4') {
        this.queryBlogsOfFollow(true)
      }
    },
    addLike(b) {
      http.put('/blog/like/' + b.id)
        .then(() => {
          http.get('/blog/' + b.id).then(({ data }) => {
            b.liked = data.liked
            b.isLike = data.isLike
          })
        })
        .catch((err) => this.$message.error(err))
    },
    onScroll(e) {
      const el = e.target
      if (el.scrollTop === 0) {
        this.queryBlogsOfFollow(true)
      } else if (el.scrollTop + el.offsetHeight + 1 > el.scrollHeight && !this.isReachBottom) {
        this.isReachBottom = true
        this.queryBlogsOfFollow()
      } else {
        this.isReachBottom = false
      }
    }
  }
}
</script>

<style scoped>
.page {
  height: 100%;
}
</style>
<style>
.page-info .el-tabs--bottom .el-tabs__item.is-bottom:nth-child(2),
.page-info .el-tabs--bottom .el-tabs__item.is-top:nth-child(2),
.page-info .el-tabs--top .el-tabs__item.is-bottom:nth-child(2),
.page-info .el-tabs--top .el-tabs__item.is-top:nth-child(2) {
  padding-left: 15px;
}
.page-info .el-tabs,
.page-info .el-tab-pane {
  height: 100%;
}
.page-info .el-tabs__header {
  height: 10%;
}
.page-info .el-tabs__content {
  height: 90%;
}
</style>
