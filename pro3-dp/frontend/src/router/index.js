import Vue from 'vue'
import VueRouter from 'vue-router'
import IndexView from '../views/IndexView.vue'
import LoginView from '../views/LoginView.vue'
import LoginPasswordView from '../views/LoginPasswordView.vue'
import ShopListView from '../views/ShopListView.vue'
import ShopDetailView from '../views/ShopDetailView.vue'
import BlogDetailView from '../views/BlogDetailView.vue'
import BlogEditView from '../views/BlogEditView.vue'
import InfoView from '../views/InfoView.vue'
import InfoEditView from '../views/InfoEditView.vue'
import OtherInfoView from '../views/OtherInfoView.vue'

Vue.use(VueRouter)

const router = new VueRouter({
  mode: 'history',
  routes: [
    { path: '/', component: IndexView },
    { path: '/login', component: LoginView },
    { path: '/login-password', component: LoginPasswordView },
    { path: '/shop-list', component: ShopListView },
    { path: '/shop-detail', component: ShopDetailView },
    { path: '/blog-detail', component: BlogDetailView },
    { path: '/blog-edit', component: BlogEditView },
    { path: '/info', component: InfoView },
    { path: '/info-edit', component: InfoEditView },
    { path: '/other-info', component: OtherInfoView }
  ]
})

export default router
