<!--
  根组件 App.vue
  作为整个应用的最外层容器，通过 <router-view> 渲染当前路由匹配的页面组件
-->
<template>
  <!-- 路由视图：根据当前 URL 自动渲染对应的页面组件 -->
  <router-view />
</template>

<script setup>
/**
 * 根组件无需额外逻辑
 * 所有页面内容通过 Vue Router 的 <router-view> 进行动态渲染
 */
</script>

<style>
/* 全局基础样式已在 main.js 中通过 global.scss 引入 */
</style>
