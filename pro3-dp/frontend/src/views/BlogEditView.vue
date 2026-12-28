<template>
  <div class="page page-blog-edit">
    <div class="header">
      <div class="header-cancel-btn" @click="$router.back()">取消</div>
      <div class="header-title">&nbsp;&nbsp;发笔记<i class="el-icon-info"></i></div>
      <div class="header-commit">
        <div class="header-commit-btn" @click="submitBlog">发布</div>
      </div>
    </div>
    <div class="upload-box">
      <input type="file" @change="fileSelected" name="file" ref="fileInput" style="display: none" />
      <div class="upload-btn" @click="$refs.fileInput.click()">
        <i class="el-icon-camera"></i>
        <div style="font-size: 12px; line-height: 12px">上传照片</div>
      </div>
      <div class="pic-list">
        <div class="pic-box" v-for="(f, i) in fileList" :key="i">
          <img :src="f" alt="" />
          <i class="el-icon-close" @click="deletePic(i)"></i>
        </div>
      </div>
    </div>
    <div class="blog-title">
      <input v-model="params.title" type="text" placeholder="填写标题更容易上首页哦~" />
    </div>
    <div class="blog-content">
      <textarea v-model="params.content" placeholder="最近打卡了什么地方，有什么新奇体验呢？"></textarea>
    </div>
    <div class="divider"></div>
    <div class="blog-shop" @click="showDialog = true">
      <div class="shop-left">关联商户</div>
      <div v-if="selectedShop.name">{{ selectedShop.name }}</div>
      <div v-else>去选择&nbsp;<i class="el-icon-arrow-right"></i></div>
    </div>
    <div class="mask" v-show="showDialog" @click="showDialog = false"></div>
    <transition name="el-zoom-in-bottom">
      <div class="shop-dialog" v-show="showDialog">
        <div class="blog-shop">
          <div class="shop-left">关联商户</div>
        </div>
        <div class="search-bar">
          <div class="city-select">杭州 <i class="el-icon-arrow-down"></i></div>
          <div class="search-input">
            <i class="el-icon-search" @click="queryShops"></i>
            <input v-model="shopName" type="text" placeholder="搜索商户名称" />
          </div>
        </div>
        <div class="shop-list">
          <div v-for="s in shops" :key="s.id" class="shop-item" @click="selectShop(s)">
            <div class="shop-name">{{ s.name }}</div>
            <div>{{ s.area }}</div>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script>
import http from '../api/http'

export default {
  data() {
    return {
      fileList: [],
      params: {},
      showDialog: false,
      shops: [],
      shopName: '',
      selectedShop: {}
    }
  },
  created() {
    this.checkLogin()
    this.queryShops()
  },
  methods: {
    queryShops() {
      http.get('/shop/of/name?name=' + this.shopName)
        .then(({ data }) => {
          this.shops = data
        })
        .catch((err) => this.$message.error(err))
    },
    selectShop(s) {
      this.selectedShop = s
      this.showDialog = false
    },
    submitBlog() {
      const data = { ...this.params }
      data.images = this.fileList.join(',')
      data.shopId = this.selectedShop.id
      http.post('/blog', data)
        .then(() => this.$router.push('/info'))
        .catch((err) => this.$message.error(err))
    },
    fileSelected() {
      const file = this.$refs.fileInput.files[0]
      const formData = new FormData()
      formData.append('file', file)
      http.post('/upload/blog', formData)
        .then(({ data }) => this.fileList.push('/imgs' + data))
        .catch((err) => this.$message.error(err))
    },
    deletePic(i) {
      http.get('/upload/blog/delete?name=' + this.fileList[i])
        .then(() => this.fileList.splice(i, 1))
        .catch((err) => this.$message.error(err))
    },
    checkLogin() {
      if (!sessionStorage.getItem('token')) {
        this.$router.push('/login')
        return
      }
      http.get('/user/me').catch((err) => {
        this.$message.error(err)
        setTimeout(() => this.$router.push('/login'), 200)
      })
    }
  }
}
</script>

<style scoped>
.page {
  height: 100%;
}
</style>
