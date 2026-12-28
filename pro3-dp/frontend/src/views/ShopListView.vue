<template>
  <div class="page page-shop-list">
    <div class="header">
      <div class="header-back-btn" @click="$router.back()"><i class="el-icon-arrow-left"></i></div>
      <div class="header-title">{{ typeName }}</div>
      <div class="header-search"><i class="el-icon-search"></i></div>
    </div>
    <div class="sort-bar">
      <div class="sort-item">
        <el-dropdown trigger="click" @command="handleCommand">
          <span class="el-dropdown-link">
            {{ typeName }}<i class="el-icon-arrow-down el-icon--right"></i>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item v-for="t in types" :key="t.id" :command="t">{{ t.name }}</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
      <div class="sort-item" @click="sortAndQuery('')">距离 <i class="el-icon-arrow-down el-icon--right"></i></div>
      <div class="sort-item" @click="sortAndQuery('comments')">人气 <i class="el-icon-arrow-down el-icon--right"></i></div>
      <div class="sort-item" @click="sortAndQuery('score')">评分 <i class="el-icon-arrow-down el-icon--right"></i></div>
    </div>
    <div class="shop-list" @scroll="onScroll">
      <div class="shop-box" v-for="s in shops" :key="s.id" @click="toDetail(s.id)">
        <div class="shop-img"><img :src="s.images" alt="" /></div>
        <div class="shop-info">
          <div class="shop-title shop-item">{{ s.name }}</div>
          <div class="shop-rate shop-item">
            <el-rate disabled :value="s.score / 10" text-color="#F63" show-score></el-rate>
            <span>{{ s.comments }}条</span>
          </div>
          <div class="shop-area shop-item">
            <span>{{ s.area }}</span>
            <span v-if="s.distance">{{ s.distance < 1000 ? s.distance.toFixed(1) + 'm' : (s.distance / 1000).toFixed(1) + 'km' }}</span>
          </div>
          <div class="shop-avg shop-item">￥{{ s.avgPrice }}/人</div>
          <div class="shop-address shop-item">
            <i class="el-icon-map-location"></i>
            <span>{{ s.address }}</span>
          </div>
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
      isReachBottom: false,
      types: [],
      shops: [],
      typeName: '',
      params: {
        typeId: 0,
        current: 1,
        sortBy: '',
        x: 120.149993,
        y: 30.334229
      }
    }
  },
  created() {
    this.loadFromRoute()
  },
  watch: {
    '$route.query': {
      handler() {
        this.loadFromRoute()
      }
    }
  },
  methods: {
    loadFromRoute() {
      this.params.typeId = this.$route.query.type
      this.typeName = this.$route.query.name
      this.params.current = 1
      this.shops = []
      this.queryTypes()
      this.queryShops()
    },
    queryTypes() {
      http.get('/shop-type/list')
        .then(({ data }) => {
          this.types = data
        })
        .catch((err) => this.$message.error(err))
    },
    queryShops() {
      http.get('/shop/of/type', { params: this.params })
        .then(({ data }) => {
          if (!data) {
            return
          }
          data.forEach((s) => {
            s.images = s.images.split(',')[0]
          })
          this.shops = this.shops.concat(data)
        })
        .catch((err) => this.$message.error(err))
    },
    handleCommand(t) {
      this.$router.push({ path: '/shop-list', query: { type: t.id, name: t.name } })
    },
    sortAndQuery(sortBy) {
      this.params.sortBy = sortBy
      this.params.current = 1
      this.shops = []
      this.queryShops()
    },
    toDetail(id) {
      this.$router.push({ path: '/shop-detail', query: { id } })
    },
    onScroll(e) {
      const el = e.target
      if (el.scrollTop + el.offsetHeight + 1 > el.scrollHeight && !this.isReachBottom) {
        this.isReachBottom = true
        this.params.current++
        this.queryShops()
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
