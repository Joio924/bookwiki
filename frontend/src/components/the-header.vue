<template>
  <header class="site-header">
    <div class="header-inner">
      <!-- 品牌区 -->
      <router-link to="/" class="brand">
        <span class="brand-mark">
          <svg viewBox="0 0 32 32" width="26" height="26" fill="none">
            <path d="M2 20c3.2 0 3.2-3 6.4-3s3.2 3 6.4 3 3.2-3 6.4-3 3.2 3 6.4 3"
                  stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/>
            <path d="M2 26c3.2 0 3.2-3 6.4-3s3.2 3 6.4 3 3.2-3 6.4-3 3.2 3 6.4 3"
                  stroke="currentColor" stroke-width="2.2" stroke-linecap="round" opacity=".55"/>
            <path d="M16 4c3.5 3.2 5.6 6 5.6 9.2A5.6 5.6 0 0 1 16 18.8a5.6 5.6 0 0 1-5.6-5.6C10.4 10 12.5 7.2 16 4Z"
                  stroke="currentColor" stroke-width="2" stroke-linejoin="round"/>
          </svg>
        </span>
        <span class="brand-text">
          <strong>海洋生物知识库</strong>
          <em>Ocean Knowledge Base</em>
        </span>
      </router-link>

      <!-- 主导航 -->
      <nav class="nav-links">
        <router-link
          v-for="item in navs"
          :key="item.path"
          :to="item.path"
          class="nav-link"
          :class="{ active: isActive(item.path) }"
        >
          <component :is="item.icon"/>
          <span class="nav-label">{{ item.label }}</span>
        </router-link>
      </nav>

      <!-- 用户区 -->
      <div class="user-area">
        <template v-if="user.id">
          <div class="user-chip">
            <span class="avatar">{{ avatarText }}</span>
            <span class="user-meta">
              <em>{{ isAdmin ? '管理员' : '普通用户' }}</em>
              <strong>{{ user.name }}</strong>
            </span>
          </div>

          <!--
            退出确认用自绘气泡，不用 a-popconfirm：
            顶栏是 position: sticky 的，antd 的浮层默认挂到 body 上并按"文档坐标"定位，
            滚动后气泡会停在原地、和按钮错位；挂进顶栏又会和 Vue 的 diff 打架。
            自己画一个放在 .logout-wrap（position: relative）里，天然跟着顶栏走。
          -->
          <div class="logout-wrap" ref="logoutWrapRef">
            <a-button type="text" class="logout-btn" title="退出登录" @click="toggleLogout">
              <logout-outlined/>
            </a-button>
            <transition name="logout-pop">
              <div v-if="logoutOpen" class="logout-pop" role="dialog">
                <p class="logout-pop-title">确认退出登录？</p>
                <p class="logout-pop-sub">退出后需要重新输入账号密码</p>
                <div class="logout-pop-actions">
                  <button type="button" class="logout-pop-btn" @click="logoutOpen = false">否</button>
                  <button type="button" class="logout-pop-btn primary" @click="confirmLogout">是</button>
                </div>
              </div>
            </transition>
          </div>
        </template>
        <template v-else>
          <a-button class="login-btn" size="middle" @click="showLoginModal">
            <user-outlined/>
            <span>登录</span>
          </a-button>
        </template>
      </div>
    </div>

    <!-- 登录弹窗 -->
    <a-modal
      v-model:open="loginModalVisible"
      :footer="null"
      :width="430"
      :confirm-loading="loginModalLoading"
      :maskClosable="false"
      class="login-modal"
    >
      <div class="login-head">
        <span class="login-mark">
          <svg viewBox="0 0 32 32" width="30" height="30" fill="none">
            <path d="M2 20c3.2 0 3.2-3 6.4-3s3.2 3 6.4 3 3.2-3 6.4-3 3.2 3 6.4 3"
                  stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/>
            <path d="M16 4c3.5 3.2 5.6 6 5.6 9.2A5.6 5.6 0 0 1 16 18.8a5.6 5.6 0 0 1-5.6-5.6C10.4 10 12.5 7.2 16 4Z"
                  stroke="currentColor" stroke-width="2" stroke-linejoin="round"/>
          </svg>
        </span>
        <h3>欢迎回来</h3>
        <p>登录后可管理电子书、分类、文档与用户数据</p>
      </div>

      <a-form layout="vertical" :model="loginUser">
        <a-form-item label="登录名">
          <a-input
            v-model:value="loginUser.loginName"
            size="large"
            placeholder="请输入登录名"
            allow-clear
            @pressEnter="login"
          >
            <template #prefix><user-outlined class="input-icon"/></template>
          </a-input>
        </a-form-item>
        <a-form-item label="密码">
          <a-input-password
            v-model:value="loginUser.password"
            size="large"
            placeholder="请输入密码"
            @pressEnter="login"
          >
            <template #prefix><lock-outlined class="input-icon"/></template>
          </a-input-password>
        </a-form-item>
      </a-form>

      <a-button
        type="primary"
        size="large"
        block
        class="login-submit"
        :loading="loginModalLoading"
        @click="login"
      >
        登 录
      </a-button>
      <p class="login-tip">
        <info-circle-outlined/>
        账号由管理员在「用户管理」中创建，忘记密码可联系管理员重置
      </p>
    </a-modal>
  </header>
</template>

<script lang="ts" setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from "vue";
import { useRouter, useRoute } from 'vue-router';
import { message } from 'ant-design-vue';
import axios from 'axios';
import store from '@/store';

const router = useRouter();
const route = useRoute();

// md5.js 提供的全局方法（在public/index.html中引入）
declare let hexMd5: any;
declare let KEY: any;

// 退出确认：自绘气泡，点外部或按 Esc 关闭
const logoutOpen = ref(false);
const logoutWrapRef = ref<HTMLElement | null>(null);

const toggleLogout = () => {
  logoutOpen.value = !logoutOpen.value;
};

const confirmLogout = () => {
  logoutOpen.value = false;
  logout();
};

const closeOnOutside = (e: MouseEvent) => {
  if (!logoutOpen.value) return;
  const wrap = logoutWrapRef.value;
  if (wrap && !wrap.contains(e.target as Node)) logoutOpen.value = false;
};

const closeOnEsc = (e: KeyboardEvent) => {
  if (e.key === 'Escape') logoutOpen.value = false;
};

onMounted(() => {
  document.addEventListener('click', closeOnOutside, true);
  document.addEventListener('keydown', closeOnEsc);
});

onBeforeUnmount(() => {
  document.removeEventListener('click', closeOnOutside, true);
  document.removeEventListener('keydown', closeOnEsc);
});

const user = computed(() => store.state.user);
// 管理员：管理入口只对管理员展示（后端还有一层 AdminInterceptor 兜底）
const isAdmin = computed(() => user.value.role === 'admin');

// 头像文字：取昵称首字
const avatarText = computed(() => {
  const name = user.value.name || user.value.loginName || 'U';
  return String(name).slice(0, 1).toUpperCase();
});

// 导航项：管理入口仅管理员可见；登录后普通用户多一个"我的收藏"
const navs = computed(() => {
  const list = [{ path: '/', label: '首页', icon: 'home-outlined' }];
  const admin: any[] = [
    { path: '/admin/ebook', label: '种类管理', icon: 'book-outlined' },
    { path: '/admin/category', label: '分类管理', icon: 'appstore-outlined' },
    { path: '/admin/doc', label: '文档管理', icon: 'file-text-outlined' },
    { path: '/admin/user', label: '用户管理', icon: 'team-outlined' }
  ];
  const tail = [{ path: '/about', label: '关于我们', icon: 'info-circle-outlined' }];
  if (!user.value.id) {
    return [...list, ...tail];
  }
  const mine = [{ path: '/favorite', label: '我的收藏', icon: 'heart-outlined' }];
  return isAdmin.value ? [...list, ...admin, ...mine, ...tail] : [...list, ...mine, ...tail];
});

const isActive = (path: string) => {
  if (path === '/') return route.path === '/';
  return route.path === path || route.path.startsWith(path + '/');
};

// 登录弹窗
const loginUser = ref({
  loginName: '',
  password: ''
});
const loginModalVisible = ref(false);
const loginModalLoading = ref(false);

const showLoginModal = () => {
  loginModalVisible.value = true;
};

/**
 * 登录
 */
const login = () => {
  if (!loginUser.value.loginName || !loginUser.value.password) {
    message.warning('请输入登录名和密码');
    return;
  }
  loginModalLoading.value = true;
  // 密码md5加密后传给后端（用临时变量，不污染输入框的值）
  const loginParam = {
    loginName: loginUser.value.loginName,
    password: hexMd5(loginUser.value.password + KEY)
  };
  axios.post('/user/login', loginParam).then((resp) => {
    const data = resp.data;
    if (data.success) {
      loginModalVisible.value = false;
      message.success("登录成功！");
      // 将用户信息保存到Vuex及SessionStorage中
      store.commit("setUser", data.content);
    } else {
      message.error(data.message);
    }
  }).catch(() => {
    message.error('登录失败，请确认后端服务已启动');
  }).finally(() => {
    loginModalLoading.value = false;
  });
};

/**
 * 退出登录
 */
const logout = () => {
  axios.get('/user/logout/' + user.value.token).then((resp) => {
    const data = resp.data;
    if (data.success) {
      // 清空用户信息
      store.commit("setUser", {});
      message.success("退出登录成功！");
      // 退出后跳转回首页
      router.push('/');
    } else {
      message.error(data.message);
    }
  }).catch(() => {
    message.error('退出失败，请稍后重试');
  })
};
</script>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: saturate(180%) blur(16px);
  -webkit-backdrop-filter: saturate(180%) blur(16px);
  border-bottom: 1px solid rgba(226, 240, 246, 0.9);
  box-shadow: 0 12px 30px -28px rgba(12, 62, 84, 0.55);
}

/* 顶部细线：薄荷到天青的渐变，代替原来的深色描边 */
.site-header::after {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 1px;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(56, 189, 248, 0.35),
    rgba(47, 198, 168, 0.35),
    transparent
  );
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 68px;
  display: flex;
  align-items: center;
  gap: 26px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #103344;
  flex-shrink: 0;
}

.brand:hover {
  color: #0b6d7f;
}

.brand-mark {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 13px;
  color: #0d7e73;
  background: linear-gradient(140deg, #e4f9ff, #d8f7ec);
  border: 1px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 10px 22px -14px rgba(19, 168, 190, 0.75);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.brand-text strong {
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.brand-text em {
  font-style: normal;
  font-size: 10px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: #4f7183;
  margin-top: 3px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  min-width: 0;
  overflow: hidden;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 11px;
  color: #4f7280;
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  transition: all 0.2s ease;
}

.nav-link .nav-label {
  white-space: nowrap;
}

.nav-link:hover {
  color: #0f7f96;
  background: #f0fafd;
}

.nav-link.active {
  color: #0b6d7f;
  background: linear-gradient(110deg, #e6f9f5, #e4f5fe);
  box-shadow: inset 0 0 0 1px rgba(186, 232, 240, 0.8);
  font-weight: 600;
}

.user-area {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 5px 12px 5px 5px;
  border-radius: 999px;
  background: #f7fcfe;
  border: 1px solid #e8f3f8;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 14px;
  color: #0b5f6b;
  background: linear-gradient(135deg, #d7f6ff, #cdf5e8);
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.user-meta em {
  font-style: normal;
  font-size: 10px;
  color: #4f7183;
  letter-spacing: 0.08em;
}

.user-meta strong {
  font-size: 13px;
  color: #123748;
  font-weight: 600;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.logout-wrap {
  position: relative;
  display: flex;
  align-items: center;
}

.logout-btn {
  color: #4f7183;
}

.logout-pop {
  position: absolute;
  top: calc(100% + 14px);
  right: -8px;
  width: 212px;
  padding: 14px 14px 12px;
  border-radius: 16px;
  background: #ffffff;
  border: 1px solid #e4f1f8;
  box-shadow: 0 20px 46px -22px rgba(9, 60, 84, 0.4), 0 2px 10px rgba(9, 60, 84, 0.06);
  z-index: 130;
}

/* 指向退出按钮的小三角 */
.logout-pop::before {
  content: '';
  position: absolute;
  top: -6px;
  right: 20px;
  width: 12px;
  height: 12px;
  background: #ffffff;
  border-left: 1px solid #e4f1f8;
  border-top: 1px solid #e4f1f8;
  border-radius: 3px 0 0 0;
  transform: rotate(45deg);
}

.logout-pop-title {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #0d3a4e;
}

.logout-pop-sub {
  margin: 4px 0 12px;
  font-size: 12px;
  line-height: 1.5;
  color: #7d9aa8;
}

.logout-pop-actions {
  display: flex;
  gap: 8px;
}

.logout-pop-btn {
  flex: 1;
  height: 32px;
  border: 1px solid #dceaf2;
  border-radius: 9px;
  background: #f6fbfd;
  color: #54717f;
  font-size: 13px;
  cursor: pointer;
  transition: background 0.18s ease, border-color 0.18s ease;
}

.logout-pop-btn:hover {
  background: #eef8fc;
  border-color: #c8e3ee;
}

.logout-pop-btn.primary {
  border: 0;
  color: #ffffff;
  background: linear-gradient(110deg, #1fa2c4, #33cfae);
  box-shadow: 0 8px 18px -10px rgba(31, 162, 196, 0.8);
}

.logout-pop-btn.primary:hover {
  filter: brightness(1.05);
}

.logout-pop-enter-active,
.logout-pop-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.logout-pop-enter-from,
.logout-pop-leave-to {
  opacity: 0;
  transform: translateY(-6px) scale(0.97);
}

.logout-btn:hover {
  color: #0f7f96 !important;
  background: #f0fafd !important;
}

.login-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border-radius: 999px;
  border: 1px solid #d7ecf4;
  background: #fff;
  color: #127f97;
  padding: 0 18px;
  height: 36px;
  box-shadow: 0 8px 18px -18px rgba(12, 62, 84, 0.7);
}

.login-btn:hover {
  color: #fff !important;
  background: linear-gradient(120deg, #2bb4d4, #2fc6a8) !important;
  border-color: transparent !important;
}

/* 登录弹窗 */
.login-head {
  text-align: center;
  margin-bottom: 22px;
}

.login-mark {
  width: 54px;
  height: 54px;
  margin: 0 auto 14px;
  display: grid;
  place-items: center;
  border-radius: 16px;
  color: #0d7e73;
  background: linear-gradient(140deg, #e4f9ff, #d8f7ec);
  box-shadow: 0 14px 28px -18px rgba(19, 168, 190, 0.8);
}

.login-head h3 {
  font-size: 20px;
  font-weight: 700;
}

.login-head p {
  margin-top: 6px;
  font-size: 13px;
  color: var(--ink-500);
}

.input-icon {
  color: var(--ink-400);
}

.login-submit {
  height: 46px;
  border-radius: 12px;
  font-size: 15px;
  letter-spacing: 0.1em;
}

.login-tip {
  margin-top: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12px;
  color: var(--ink-400);
}

@media (max-width: 1080px) {
  .brand-text em,
  .user-meta {
    display: none;
  }

  .nav-link {
    padding: 8px 10px;
  }

  .nav-link .nav-label {
    display: none;
  }
}

@media (max-width: 640px) {
  .header-inner {
    padding: 0 14px;
    gap: 12px;
  }

  .brand-text strong {
    font-size: 14px;
  }

  .user-chip {
    display: none;
  }
}
</style>


