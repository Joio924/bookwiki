<template>
  <a-config-provider :theme="themeConfig">
    <div class="app-shell">
      <the-header/>
      <main class="app-main">
        <router-view/>
      </main>
      <the-footer/>
    </div>
  </a-config-provider>
</template>

<script lang="ts">
import { defineComponent } from 'vue';
import TheHeader from '@/components/the-header.vue'
import TheFooter from './components/the-footer.vue';

export default defineComponent({
  name: 'app',
  components: {
    TheHeader,
    TheFooter
  },
  setup() {
    // 全局主题：主色取自深海青蓝，统一圆角与字体，避免每个组件单独覆写样式
    const themeConfig = {
      token: {
        colorPrimary: '#0ea5e9',
        colorInfo: '#0ea5e9',
        colorSuccess: '#08746a',
        colorWarning: '#f59e0b',
        colorError: '#e11d48',
        borderRadius: 10,
        colorText: '#0f1f2e',
        colorTextSecondary: '#4f6b7e',
        fontFamily:
          '-apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif'
      }
    };
    return { themeConfig };
  }
});
</script>

<style>
.app-shell {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.app-main {
  flex: 1 0 auto;
}
</style>

