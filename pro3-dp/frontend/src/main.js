import Vue from 'vue'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import App from './App.vue'
import router from './router'
import './api/http'
import './assets/css/main.css'
import './assets/css/index.css'
import './assets/css/login.css'
import './assets/css/shop-list.css'
import './assets/css/shop-detail.css'
import './assets/css/blog-detail.css'
import './assets/css/blog-edit.css'
import './assets/css/info.css'

Vue.use(ElementUI)

new Vue({
  router,
  render: (h) => h(App)
}).$mount('#app')
