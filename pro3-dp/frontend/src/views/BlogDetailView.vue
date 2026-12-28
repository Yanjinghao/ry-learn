<template>
  <div class="page page-blog-detail">
    <div class="header">
      <div class="header-back-btn" @click="$router.back()"><i class="el-icon-arrow-left"></i></div>
      <div class="header-title"></div>
      <div class="header-share">...</div>
    </div>
    <div style="height: 85%; overflow-y: scroll; overflow-x: hidden">
      <div class="blog-info-box" ref="swiper" @touchstart="moveStart" @touchmove="moving" @touchend="moveEnd">
        <div class="swiper-item" v-for="(img, i) in blog.images" :key="i">
          <img :src="img" alt="" style="width: 100%" height="100%" />
        </div>
      </div>
      <div class="basic">
        <div class="basic-icon" @click="toOtherInfo">
          <img :src="blog.icon || '/imgs/icons/default-icon.png'" alt="" />
        </div>
        <div class="basic-info">
          <div class="name">{{ blog.name }}</div>
          <span class="time">{{ formatTime(blog.createTime) }}</span>
        </div>
        <div style="width: 20%">
          <div class="logout-btn" @click="follow" v-show="!user || user.id !== blog.userId">
            {{ followed ? '取消关注' : '关注' }}
          </div>
        </div>
      </div>
      <div class="blog-text" v-html="blog.content"></div>
      <div class="shop-basic">
        <div class="shop-icon"><img :src="shop.image" alt="" /></div>
        <div style="width: 80%">
          <div class="name">{{ shop.name }}</div>
          <div><el-rate disabled :value="shop.score / 10"></el-rate></div>
          <div class="shop-avg">￥{{ shop.avgPrice }}/人</div>
        </div>
      </div>
      <div class="zan-box">
        <div><like-icon :liked="blog.isLike" :size="20" /></div>
        <div class="zan-list">
          <div class="user-icon-mini" v-for="u in likes" :key="u.id">
            <img :src="u.icon || '/imgs/icons/default-icon.png'" alt="" />
          </div>
          <div style="margin-left: 10px; text-align: center; line-height: 24px">{{ blog.liked }}人点赞</div>
        </div>
      </div>
    </div>
    <div class="foot">
      <div class="foot-box">
        <div class="foot-view" @click="addLike">
          <like-icon :liked="blog.isLike" :size="26" />
          <span :class="{ liked: blog.isLike }">{{ blog.liked }}</span>
        </div>
      </div>
      <div style="width: 40%"></div>
      <div class="foot-box">
        <div class="foot-view"><i class="el-icon-chat-square"></i></div>
      </div>
    </div>
  </div>
</template>

<script>
import http from '../api/http'
import LikeIcon from '../components/LikeIcon.vue'

export default {
  components: { LikeIcon },
  data() {
    return {
      blog: { images: [] },
      shop: {},
      likes: [],
      user: {},
      followed: false,
      _width: 0,
      duration: 300,
      container: null,
      items: [],
      active: 0,
      start: { x: 0, y: 0 },
      move: { x: 0, y: 0 },
      sensitivity: 60,
      resistance: 0.3,
      isMoving: false
    }
  },
  created() {
    this.queryBlogById(this.$route.query.id)
  },
  methods: {
    init() {
      this.container = this.$refs.swiper
      if (!this.container) return
      this.items = this.container.querySelectorAll('.swiper-item')
      this.updateItemWidth()
      this.setTransform()
      this.setTransition('none')
    },
    toOtherInfo() {
      if (this.blog.userId === this.user.id) {
        this.$router.push('/info')
      } else {
        this.$router.push({ path: '/other-info', query: { id: this.blog.userId } })
      }
    },
    queryBlogById(id) {
      http.get('/blog/' + id)
        .then(({ data }) => {
          data.images = data.images.split(',')
          this.blog = data
          this.$nextTick(this.init)
          this.queryShopById(data.shopId)
          this.queryLikeList(id)
          this.queryLoginUser()
        })
        .catch((err) => this.$message.error(err))
    },
    queryShopById(shopId) {
      http.get('/shop/' + shopId)
        .then(({ data }) => {
          data.image = data.images.split(',')[0]
          this.shop = data
        })
        .catch((err) => this.$message.error(err))
    },
    queryLikeList(id) {
      http.get('/blog/likes/' + id)
        .then(({ data }) => {
          this.likes = data
        })
        .catch((err) => this.$message.error(err))
    },
    addLike() {
      http.put('/blog/like/' + this.blog.id)
        .then(() => this.queryBlogById(this.blog.id))
        .catch((err) => this.$message.error(err))
    },
    isFollowed() {
      http.get('/follow/or/not/' + this.blog.userId)
        .then(({ data }) => {
          this.followed = data
        })
        .catch((err) => this.$message.error(err))
    },
    follow() {
      http.put('/follow/' + this.blog.userId + '/' + !this.followed)
        .then(() => {
          this.$message.success(this.followed ? '已取消关注' : '已关注')
          this.followed = !this.followed
        })
        .catch((err) => this.$message.error(err))
    },
    formatTime(value) {
      if (!value) return ''
      const b = new Date(value)
      return b.getFullYear() + '年' + (b.getMonth() + 1) + '月' + b.getDate() + '日 '
    },
    queryLoginUser() {
      http.get('/user/me')
        .then(({ data }) => {
          this.user = data
          if (this.user.id !== this.blog.userId) {
            this.isFollowed()
          }
        })
        .catch(() => {})
    },
    updateItemWidth() {
      this._width = this.container.offsetWidth || document.documentElement.offsetWidth
    },
    setTransform(offset) {
      offset = offset || 0
      Array.from(this.items).forEach((item, i) => {
        const distance = (i - this.active) * this._width + offset
        const transform = `translate3d(${distance}px, 0, 0)`
        item.style.webkitTransform = transform
        item.style.transform = transform
      })
    },
    setTransition(duration) {
      duration = duration || this.duration
      duration = typeof duration === 'number' ? duration + 'ms' : duration
      Array.from(this.items).forEach((item) => {
        item.style.webkitTransition = duration
        item.style.transition = duration
      })
    },
    moveStart(e) {
      this.start.x = e.changedTouches[0].pageX
      this.start.y = e.changedTouches[0].pageY
      this.setTransition('none')
    },
    moving(e) {
      e.preventDefault()
      e.stopPropagation()
      let distanceX = e.changedTouches[0].pageX - this.start.x
      const distanceY = e.changedTouches[0].pageY - this.start.y
      if (Math.abs(distanceX) > Math.abs(distanceY)) {
        this.isMoving = true
        this.move.x = this.start.x + distanceX
        this.move.y = this.start.y + distanceY
        if ((this.active === 0 && distanceX > 0) || (this.active === this.items.length - 1 && distanceX < 0)) {
          distanceX = distanceX * this.resistance
        }
        this.setTransform(distanceX)
      }
    },
    moveEnd(e) {
      if (this.isMoving) {
        e.preventDefault()
        e.stopPropagation()
        const distance = this.move.x - this.start.x
        if (Math.abs(distance) > this.sensitivity) {
          this.go(distance < 0 ? this.active + 1 : this.active - 1)
        } else {
          this.setTransition()
          this.setTransform()
        }
        this.start = { x: 0, y: 0 }
        this.move = { x: 0, y: 0 }
        this.isMoving = false
      }
    },
    go(index) {
      this.active = Math.max(0, Math.min(index, this.items.length - 1))
      this.setTransition()
      this.setTransform()
    }
  }
}
</script>

<style scoped>
.page {
  height: 100%;
}
.header {
  position: relative;
}
</style>
