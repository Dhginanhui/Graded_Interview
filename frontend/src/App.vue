<template>
  <el-container class="layout-container">
    <el-aside width="240px" class="app-aside">
      <div class="logo-area">
        <span class="logo-text">面试系统</span>
      </div>
      <el-menu
        :default-active="activeIndex"
        class="el-menu-vertical"
        router
        text-color="var(--text-secondary)"
        active-text-color="var(--morandi-pink)"
        background-color="var(--bg-surface)"
      >
        <el-menu-item index="/">
          <span class="menu-item-text">开始面试</span>
        </el-menu-item>
        <el-menu-item index="/candidates">
          <span class="menu-item-text">人员信息维护</span>
        </el-menu-item>
        <el-menu-item index="/systems">
          <span class="menu-item-text">系统维护</span>
        </el-menu-item>
        <el-menu-item index="/results">
          <span class="menu-item-text">面试结果</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-main class="app-main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeIndex = ref('/')

watch(route, (newRoute) => {
  activeIndex.value = newRoute.path
})
</script>

<style>
/* Global Styles - Gentle Healing Morandi Theme */
:root {
  /* Morandi Palette - Soft & Low Saturation */
  --bg-deep: #FDFBF7; /* 米白/奶油色背景 */
  --bg-surface: #FFFFFF; /* 纯白表面 */
  --bg-elevated: #F9F5EF; /* 浅米色悬浮 */
  
  /* Morandi Accents */
  --morandi-pink: #EEC4C4; /* 浅粉 */
  --morandi-blue: #A8D8EA; /* 浅蓝 */
  --morandi-green: #CCD5AE; /* 浅绿 */
  --morandi-yellow: #E9EDC9; /* 浅黄 */
  --morandi-purple: #D4C4FB; /* 浅紫 */
  --morandi-gray: #D3D3D3; /* 浅灰 */
  
  /* Text */
  --text-primary: #5C5C5C; /* 深灰主字，不刺眼 */
  --text-secondary: #8C8C8C; /* 浅灰次字 */
  --text-dim: #B0B0B0; /* 淡灰 */
  
  /* UI Elements */
  --border-soft: #EFEFEF; /* 极淡边框 */
  --border-active: #EEC4C4; /* 激活粉色 */
  --shadow-soft: 0 4px 20px rgba(0, 0, 0, 0.05); /* 柔和阴影 */
  --shadow-hover: 0 8px 30px rgba(0, 0, 0, 0.08); /* 悬浮阴影 */
  
  /* Element Plus Overrides */
  --el-color-primary: var(--morandi-pink);
  --el-color-success: var(--morandi-green);
  --el-color-warning: #FAE588;
  --el-color-danger: #F4A6A6;
  --el-color-info: var(--text-secondary);
  --el-bg-color: var(--bg-surface);
  --el-bg-color-page: var(--bg-deep);
  --el-bg-color-overlay: var(--bg-surface);
  --el-text-color-primary: var(--text-primary);
  --el-text-color-regular: var(--text-secondary);
  --el-text-color-secondary: var(--text-dim);
  --el-border-color: var(--border-soft);
  --el-border-color-light: #F5F5F5;
  --el-border-color-lighter: #FAFAFA;
  --el-fill-color-blank: var(--bg-surface);
  
  /* Component Specifics */
  --el-menu-bg-color: var(--bg-surface);
  --el-menu-text-color: var(--text-secondary);
  --el-menu-active-color: var(--morandi-pink);
  --el-menu-hover-bg-color: var(--bg-elevated);
}

html, body {
  margin: 0;
  padding: 0;
  background-color: var(--bg-deep);
  color: var(--text-primary);
  font-family: 'Microsoft YaHei', 'PingFang SC', sans-serif;
  -webkit-font-smoothing: antialiased;
  overflow-x: hidden;
}

#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* Scrollbar */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}
::-webkit-scrollbar-track {
  background: var(--bg-deep);
}
::-webkit-scrollbar-thumb {
  background: #E0E0E0;
  border-radius: 4px;
}
::-webkit-scrollbar-thumb:hover {
  background: #D0D0D0;
}

/* Typography */
h1, h2, h3, h4, h5, h6 {
  font-weight: 600;
  margin-top: 0;
  color: var(--text-primary);
  letter-spacing: 0.5px;
}

/* Soft Panel */
.tech-panel {
  background: var(--bg-surface);
  border: 1px solid var(--border-soft);
  border-radius: 16px; /* 圆角增加 */
  position: relative;
  padding: 30px;
  box-shadow: var(--shadow-soft);
  transition: all 0.3s ease;
}

.tech-panel:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
}

/* Helper Text */
.neon-text {
  color: var(--text-primary);
  font-weight: 600;
  /* 移除霓虹发光，改为柔和强调 */
  background: linear-gradient(120deg, transparent 0%, transparent 60%, var(--morandi-yellow) 60%, var(--morandi-yellow) 100%);
  background-size: 100% 40%;
  background-repeat: no-repeat;
  background-position: 0 90%;
}

/* Table Overrides */
.el-table {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: var(--bg-elevated);
  --el-table-row-hover-bg-color: var(--bg-elevated);
  --el-table-border-color: var(--border-soft);
  color: var(--text-primary);
  border-radius: 12px;
  overflow: hidden;
}

.el-table th.el-table__cell {
  background-color: var(--bg-elevated);
  color: var(--text-secondary);
  font-weight: 600;
  border-bottom: 1px solid var(--border-soft);
}

.el-table td.el-table__cell {
  border-bottom: 1px solid var(--border-soft);
}

.el-table--enable-row-hover .el-table__body tr:hover > td.el-table__cell {
  background-color: #FAF8F5 !important;
}

/* Form & Input Overrides */
.el-input__wrapper {
  background-color: #F7F7F7;
  box-shadow: none !important;
  border: 1px solid transparent;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.el-input__wrapper:hover {
  background-color: #FFFFFF;
  border-color: var(--morandi-blue);
}

.el-input__wrapper.is-focus {
  background-color: #FFFFFF;
  border-color: var(--morandi-pink);
  box-shadow: 0 0 0 2px rgba(238, 196, 196, 0.2) !important;
}

.el-input__inner {
  color: var(--text-primary);
}

/* Select Dropdown */
.el-select__popper.el-popper {
  background: var(--bg-surface);
  border: 1px solid var(--border-soft);
  border-radius: 12px;
  box-shadow: var(--shadow-hover);
}

.el-select-dropdown__item.selected {
  color: var(--morandi-pink);
  font-weight: 600;
}

/* Dialog Overrides */
.el-dialog {
  background-color: var(--bg-surface);
  border-radius: 20px;
  box-shadow: var(--shadow-hover);
  border: none;
}

.el-dialog__header {
  border-bottom: 1px solid var(--border-soft);
  margin-right: 0;
  padding: 20px;
}

.el-dialog__title {
  color: var(--text-primary);
  font-weight: 600;
}

.el-dialog__footer {
  border-top: 1px solid var(--border-soft);
}

/* Button Overrides */
.el-button {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.el-button--primary {
  background-color: var(--morandi-pink);
  border-color: var(--morandi-pink);
  color: #FFF;
}

.el-button--primary:hover,
.el-button--primary:focus {
  background-color: #E6B0B0;
  border-color: #E6B0B0;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(238, 196, 196, 0.4);
}

.el-button--danger.is-plain {
  color: #F4A6A6;
  background: #FFF0F0;
  border-color: #FADCDC;
}

.el-button--danger.is-plain:hover {
  background: #F4A6A6;
  color: #FFF;
}

/* Card Header Common */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  border-bottom: 1px dashed var(--border-soft); /* 虚线更柔和 */
  padding-bottom: 15px;
}

.section-title {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.subtitle {
  font-size: 0.9rem;
  color: var(--text-dim);
  font-weight: normal;
}
</style>

<style scoped>
.layout-container {
  min-height: 100vh;
  background-color: var(--bg-deep);
  display: flex;
}

.app-aside {
  background-color: var(--bg-surface);
  border-right: 1px solid var(--border-soft);
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  flex-shrink: 0; 
  box-shadow: 2px 0 15px rgba(0, 0, 0, 0.03);
}

.logo-area {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid var(--border-soft);
  background-color: var(--bg-surface);
}

.logo-text {
  font-family: 'Microsoft YaHei', sans-serif;
  font-weight: 600;
  font-size: 1.2rem;
  color: var(--text-primary);
  letter-spacing: 1px;
  background: linear-gradient(120deg, transparent 0%, transparent 60%, var(--morandi-yellow) 60%, var(--morandi-yellow) 100%);
  background-size: 100% 40%;
  background-repeat: no-repeat;
  background-position: 0 90%;
  -webkit-text-fill-color: initial;
}

.el-menu-vertical {
  border-right: none;
  flex: 1;
  padding-top: 20px;
}

.menu-item-text {
  font-weight: 500;
  letter-spacing: 1px;
}

:deep(.el-menu-item) {
  margin: 8px 16px;
  border-radius: 12px;
  height: 48px;
  transition: all 0.3s ease;
  border: none;
}

:deep(.el-menu-item:hover) {
  background-color: var(--bg-elevated) !important;
  color: var(--morandi-pink) !important;
  transform: translateX(3px);
}

:deep(.el-menu-item.is-active) {
  background-color: #FFF5F5 !important; /* 极淡粉背景 */
  color: var(--morandi-pink) !important;
  font-weight: 600;
}

.app-main {
  margin-left: 240px; 
  padding: 40px;
  width: calc(100% - 240px);
  box-sizing: border-box;
  background-color: var(--bg-deep);
  min-height: 100vh;
  /* 柔和的纸纹理或纯色 */
  background-image: none; 
}

/* Transitions - Gentle Fade */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.4s ease, transform 0.4s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
