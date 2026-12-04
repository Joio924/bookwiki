<template>
  <footer class="site-footer">
    <div class="footer-inner">
      <div class="footer-brand">
        <div class="footer-logo">
          <svg viewBox="0 0 32 32" width="22" height="22" fill="none">
            <path d="M2 20c3.2 0 3.2-3 6.4-3s3.2 3 6.4 3 3.2-3 6.4-3 3.2 3 6.4 3"
                  stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/>
            <path d="M16 4c3.5 3.2 5.6 6 5.6 9.2A5.6 5.6 0 0 1 16 18.8a5.6 5.6 0 0 1-5.6-5.6C10.4 10 12.5 7.2 16 4Z"
                  stroke="currentColor" stroke-width="2" stroke-linejoin="round"/>
          </svg>
          <span>海洋生物知识库</span>
        </div>
        <p class="footer-desc">
          集中记录、组织与共享海洋生物知识，让每一次阅读都更接近深海。
        </p>
        <div class="ws-state" :class="{ online: wsConnected }">
          <span class="dot"></span>
          {{ wsConnected ? '实时通知已连接' : '实时通知连接中…' }}
        </div>
      </div>

      <div class="footer-col">
        <h4>快速导航</h4>
        <router-link to="/">知识首页</router-link>
        <router-link to="/about">关于我们</router-link>
        <router-link v-if="isAdmin" to="/admin/ebook">种类管理</router-link>
        <router-link v-if="isAdmin" to="/admin/doc">文档管理</router-link>
      </div>

      <div class="footer-col">
        <h4>技术栈</h4>
        <span>Spring Boot · MyBatis-Plus</span>
        <span>MySQL · Redis · RocketMQ</span>
        <span>Vue 3 · TypeScript · Ant Design</span>
        <span>WebSocket · ECharts</span>
      </div>

      <div class="footer-col">
        <h4>当前用户</h4>
        <span v-if="user.id">欢迎回来，{{ user.name }}</span>
        <span v-else>当前为游客访问</span>
        <span class="footer-copy">© {{ year }} Ocean Knowledge Base</span>
      </div>
    </div>
  </footer>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import { Tool } from "@/utils/tool";
import store from '@/store';
import { notification } from "ant-design-vue";

const user = computed(() => store.state.user);
const isAdmin = computed(() => store.state.user.role === 'admin');
const wsConnected = ref(false);
const year = new Date().getFullYear();

// WebSocket：网站启动即建立连接，后端推送的点赞通知通过该连接实时收到
let websocket: any;//声明
let token: any;
onMounted(() => {
  // 判断当前浏览器是否支持 websocket(H5自带)
  if ('WebSocket' in window) {
    token = Tool.uuid(10);//生成当前客户端token
    // 连接地址：ws://127.0.0.1:8088/ws/xxx
    websocket = new WebSocket(process.env.VUE_APP_WS_SERVER + '/ws/' + token);
    initWebSocket()//初始化
  } else {
    console.warn('当前浏览器不支持 WebSocket');
  }
});

const onOpen = () => {
  wsConnected.value = true;
};
const onMessage = (event: any) => {
  notification['info']({
    message: '收到消息',
    description: event.data,
    placement: 'bottomRight'
  });
};
const onError = () => {
  wsConnected.value = false;
};
const onClose = () => {
  wsConnected.value = false;
};
const initWebSocket = () => {
  // 连接成功
  websocket.onopen = onOpen;
  // 收到消息的回调
  websocket.onmessage = onMessage;
  // 连接错误
  websocket.onerror = onError;
  // 连接关闭的回调
  websocket.onclose = onClose;
};
</script>

<style scoped>
.site-footer {
  background: linear-gradient(180deg, #fbfeff 0%, #f1fafb 100%);
  color: #6b8b99;
  margin-top: 8px;
  position: relative;
  border-top: 1px solid #e7f2f7;
}

.site-footer::before {
  content: "";
  position: absolute;
  top: -1px;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(56, 189, 248, 0.4),
    rgba(47, 198, 168, 0.4),
    transparent
  );
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 44px 24px 32px;
  display: grid;
  grid-template-columns: 1.5fr 1fr 1.2fr 1fr;
  gap: 32px;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #103344;
  font-weight: 700;
  font-size: 15px;
}

.footer-desc {
  margin-top: 12px;
  font-size: 13px;
  line-height: 1.8;
  color: #54728a;
  max-width: 300px;
}

.ws-state {
  margin-top: 16px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 999px;
  background: #eef9fc;
  color: #587585;
}

.ws-state .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #f0b166;
}

.ws-state.online .dot {
  background: #2fc6a8;
  box-shadow: 0 0 0 3px rgba(47, 198, 168, 0.16);
}

.footer-col {
  display: flex;
  flex-direction: column;
  gap: 9px;
  font-size: 13px;
}

.footer-col h4 {
  color: #1b3f4f;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.04em;
  margin-bottom: 4px;
}

.footer-col a,
.footer-col span {
  color: #587585;
  font-size: 13px;
}

.footer-col a:hover {
  color: #12a3c4;
}

.footer-copy {
  margin-top: 6px;
  color: #587585 !important;
  font-size: 12px !important;
}
@media (max-width: 900px) {
  .footer-inner {
    grid-template-columns: 1fr 1fr;
    gap: 26px;
  }
}
@media (max-width: 560px) {
  .footer-inner {
    grid-template-columns: 1fr;
    gap: 22px;
    padding: 34px 18px 26px;
  }
}
</style>



