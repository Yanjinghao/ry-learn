<template>
  <div class="page page-index">
    <div class="search-bar">
      <div class="city-btn">杭州 <i class="el-icon-arrow-down"></i></div>
      <div class="search-input">
        <el-input size="mini" placeholder="请输入商户名、地点">
          <i slot="prefix" class="el-input__icon el-icon-search"></i>
        </el-input>
      </div>
      <div class="header-icon" @click="$router.push('/info')"><i class="el-icon-user"></i></div>
    </div>
    <div class="type-list">
      <div class="type-box" v-for="t in types" :key="t.id" @click="toShopList(t)">
        <div class="type-view"><img :src="shopIcon(t.icon)" alt="" /></div>
        <div class="type-text">{{ t.name }}</div>
      </div>
    </div>
    <div class="blog-list" @scroll="onScroll">
      <div class="blog-box" v-for="b in blogs" :key="b.id">
        <div class="blog-img" @click="toBlogDetail(b)"><img :src="b.img" alt="" /></div>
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
    <foot-bar :active-btn="1" />
  </div>
</template>

<script>
import http from '../api/http'
import FootBar from '../components/FootBar.vue'
import LikeIcon from '../components/LikeIcon.vue'
import { shopIcon } from '../utils/format'

export default {
  components: { FootBar, LikeIcon },
  data() {
    return {
      isReachBottom: false,
      types: [],
      blogs: [],
      current: 1
    }
  },
  created() {
    this.queryTypes()
    this.queryHotBlogsScroll()
  },
  methods: {
    shopIcon,
    queryTypes() {
      http.get('/shop-type/list')
        .then(({ data }) => {
          this.types = data
        })
        .catch((err) => this.$message.error(err))
    },
    queryHotBlogsScroll() {
      http.get('/blog/hot?current=' + this.current)
        .then(({ data }) => {
          data.forEach((b) => {
            b.img = b.images.split(',')[0]
          })
          this.blogs = this.blogs.concat(data)
        })
        .catch((err) => this.$message.error(err))
    },
    addLike(b) {
      http.put('/blog/like/' + b.id)
        .then(() => this.queryBlogById(b))
        .catch((err) => this.$message.error(err))
    },
    queryBlogById(b) {
      http.get('/blog/' + b.id)
        .then(({ data }) => {
          b.liked = data.liked
          b.isLike = data.isLike
        })
        .catch(() => {
          b.liked++
        })
    },
    onScroll(e) {
      const el = e.target
      if (el.scrollTop + el.offsetHeight > el.scrollHeight && !this.isReachBottom) {
        this.isReachBottom = true
        this.current++
        this.queryHotBlogsScroll()
      } else {
        this.isReachBottom = false
      }
    },
    toShopList(t) {
      this.$router.push({ path: '/shop-list', query: { type: t.id, name: t.name } })
    },
    toBlogDetail(b) {
      this.$router.push({ path: '/blog-detail', query: { id: b.id } })
    }
  }
}
</script>

<style scoped>
.page {
  height: 100%;
}
</style>
