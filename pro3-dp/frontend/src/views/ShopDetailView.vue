<template>
  <div class="page page-shop-detail">
    <div class="header">
      <div class="header-back-btn" @click="$router.back()"><i class="el-icon-arrow-left"></i></div>
      <div class="header-title"></div>
      <div class="header-share">...</div>
    </div>
    <div class="top-bar"></div>
    <div class="shop-info-box">
      <div class="shop-title">{{ shop.name }}</div>
      <div class="shop-rate">
        <el-rate disabled :value="shop.score / 10" text-color="#F63" show-score></el-rate>
        <span>{{ shop.comments }}条</span>
      </div>
      <div class="shop-rate-info">口味:4.9 环境:4.8 服务:4.7</div>
      <div class="shop-rank">
        <img src="/imgs/bd.png" width="63" height="20" alt="" />
        <span>拱墅区好评榜第3名</span>
        <div><i class="el-icon-arrow-right"></i></div>
      </div>
      <div class="shop-images">
        <div v-for="(s, i) in shop.images" :key="i">
          <img :src="s" alt="" />
        </div>
      </div>
      <div class="shop-address">
        <div><i class="el-icon-map-location"></i></div>
        <span>{{ shop.address }}</span>
      </div>
    </div>
    <div class="shop-divider"></div>
    <div class="shop-open-time">
      <span><i class="el-icon-watch"></i></span>
      <div>营业时间</div>
      <div>{{ shop.openHours }}</div>
      <span class="line-right">查看详情 <i class="el-icon-arrow-right"></i></span>
    </div>
    <div class="shop-divider"></div>
    <div class="shop-voucher">
      <div>
        <span class="voucher-icon">券</span>
        <span style="font-weight: bold">代金券</span>
      </div>
      <div class="voucher-box" v-for="v in vouchers" :key="v.id" v-if="!isEnd(v)">
        <div class="voucher-circle">
          <div class="voucher-b"></div>
          <div class="voucher-b"></div>
          <div class="voucher-b"></div>
        </div>
        <div class="voucher-left">
          <div class="voucher-title">{{ v.title }}</div>
          <div class="voucher-subtitle">{{ v.subTitle }}</div>
          <div class="voucher-price">
            <div>￥ {{ formatPrice(v.payValue) }}</div>
            <span>{{ (v.payValue * 10) / v.actualValue }}折</span>
          </div>
        </div>
        <div class="voucher-right">
          <div v-if="v.type" class="seckill-box">
            <div class="voucher-btn" :class="{ 'disable-btn': isNotBegin(v) || v.stock < 1 }" @click="seckill(v)">限时抢购</div>
            <div class="seckill-stock">剩余 <span>{{ v.stock }}</span> 张</div>
            <div class="seckill-time">{{ formatTime(v) }}</div>
          </div>
          <div class="voucher-btn" v-else>抢购</div>
        </div>
      </div>
    </div>
    <div class="shop-divider"></div>
    <div class="copyright">copyright ©2021 dianping</div>
  </div>
</template>

<script>
import http from '../api/http'
import { formatPrice } from '../utils/format'

export default {
  data() {
    return {
      shop: {},
      vouchers: []
    }
  },
  created() {
    const shopId = this.$route.query.id
    this.queryShopById(shopId)
    this.queryVoucher(shopId)
  },
  methods: {
    formatPrice,
    queryShopById(shopId) {
      http.get('/shop/' + shopId)
        .then(({ data }) => {
          data.images = data.images.split(',')
          this.shop = data
        })
        .catch((err) => this.$message.error(err))
    },
    queryVoucher(shopId) {
      http.get('/voucher/list/' + shopId)
        .then(({ data }) => {
          this.vouchers = data
        })
        .catch((err) => this.$message.error(err))
    },
    formatTime(v) {
      const b = new Date(v.beginTime)
      const e = new Date(v.endTime)
      return b.getMonth() + 1 + '月' + b.getDate() + '日 ' + b.getHours() + ':' + this.formatMinutes(b.getMinutes()) + ' ~ ' + e.getHours() + ':' + this.formatMinutes(e.getMinutes())
    },
    formatMinutes(m) {
      if (m < 10) m = '0' + m
      return m
    },
    isNotBegin(v) {
      return new Date(v.beginTime).getTime() > Date.now()
    },
    isEnd(v) {
      return new Date(v.endTime).getTime() < Date.now()
    },
    seckill(v) {
      if (!sessionStorage.getItem('token')) {
        this.$message.error('请先登录')
        setTimeout(() => this.$router.push('/login'), 200)
        return
      }
      if (this.isNotBegin(v)) {
        this.$message.error('优惠券抢购尚未开始！')
        return
      }
      if (this.isEnd(v)) {
        this.$message.error('优惠券抢购已经结束！')
        return
      }
      if (v.stock < 1) {
        this.$message.error('库存不足，请刷新再试试！')
        return
      }
      http.post('/voucher-order/seckill/' + v.id)
        .then(({ data }) => {
          this.$message.success('抢购成功，订单id：' + data)
        })
        .catch((err) => this.$message.error(err))
    }
  }
}
</script>

<style scoped>
.page {
  height: 100%;
  overflow-y: auto;
}
</style>
