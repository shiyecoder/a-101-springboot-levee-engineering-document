/**
 * 堤防工程文档管理系统 - 前端主入口文件
 * 负责创建 Vue 应用实例，并注册全局插件和组件
 */

/* 导入 Vue 核心方法 */
import { createApp } from 'vue'

/* 导入根组件 */
import App from './App.vue'

/* 导入路由配置 */
import router from './router'

/* 导入 Pinia 状态管理 */
import { createPinia } from 'pinia'

/* 导入 Element Plus 组件库及其样式 */
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
/* 导入 Element Plus 中文语言包 */
import zhCn from 'element-plus/es/locale/lang/zh-cn'

/* 导入 Element Plus 所有图标组件 */
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

/* 导入 NProgress 页面加载进度条样式 */
import 'nprogress/nprogress.css'

/* 导入全局自定义样式 */
import './assets/global.scss'

/* 创建 Vue 应用实例 */
const app = createApp(App)

/* 创建 Pinia 状态管理实例 */
const pinia = createPinia()

/* 注册 Element Plus 组件库，并设置中文语言 */
app.use(ElementPlus, { locale: zhCn })

/* 注册路由插件 */
app.use(router)

/* 注册 Pinia 状态管理插件 */
app.use(pinia)

/**
 * 全局注册 Element Plus 所有图标组件
 * 注册后可在模板中直接使用 <el-icon><IconName /></el-icon>
 */
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

/* 将应用挂载到 index.html 中 id="app" 的 DOM 元素上 */
app.mount('#app')
