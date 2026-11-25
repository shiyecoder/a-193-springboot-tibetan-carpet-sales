<template>
  <router-view />
</template>

<script setup>
// 根组件 - 由路由控制页面显示
</script>

<style>
/* 全局基础样式 */
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
  color: #2c3e50;
  background: #f0f2f5;
}
a { text-decoration: none; color: inherit; }

/* Element Plus 自定义主题色覆盖 - 深蓝商务风 */
:root {
  --el-color-primary: #1a56db;
  --el-color-primary-light-3: #4a7ee6;
  --el-color-primary-light-5: #7aa3ef;
  --el-color-primary-light-7: #a9c5f5;
  --el-color-primary-light-8: #c0d6f8;
  --el-color-primary-light-9: #dce8fb;
  --el-color-primary-dark-2: #1348b8;
  --el-color-success: #0d9488;
  --el-color-warning: #d4a853;
}
</style>
