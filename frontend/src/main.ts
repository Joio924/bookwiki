import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import Antd from 'ant-design-vue'
import 'ant-design-vue/dist/reset.css'
import * as Icons from '@ant-design/icons-vue'
import axios from 'axios'
import { Tool } from '@/utils/tool'
import './styles/theme.css'

// 获取环境配置的请求前缀，所有 axios 请求自动拼接该地址
axios.defaults.baseURL = process.env.VUE_APP_SERVER
// 统一超时时间，避免后端未启动时页面长时间无响应
axios.defaults.timeout = 15000

// 请求拦截器：登录后把 token 放进请求头，后端 LoginInterceptor 靠它校验登录态
axios.interceptors.request.use(function (config: any) {
  const token = store.state.user.token
  if (Tool.isNotEmpty(token)) {
    config.headers.token = token
  }
  return config
}, error => {
  return Promise.reject(error)
})

const app = createApp(App)
app.use(store).use(router).use(Antd)

// 全局注册所有图标组件，之后任意组件模板可直接使用 <user-outlined /> 等，无需逐个 import
const icons: any = Icons
for (const i in icons) {
  app.component(i, icons[i])
}

app.mount('#app')
