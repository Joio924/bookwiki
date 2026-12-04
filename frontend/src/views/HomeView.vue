<template>
  <div class="home">
    <!-- Hero -->
    <section class="hero">
      <div class="hero-bg" aria-hidden="true">
        <span class="blob blob-1"></span>
        <span class="blob blob-2"></span>
        <span class="blob blob-3"></span>
        <span class="bubble b1"></span>
        <span class="bubble b2"></span>
        <span class="bubble b3"></span>
        <span class="bubble b4"></span>
        <span class="bubble b5"></span>
      </div>

      <div class="container hero-inner">
        <div class="hero-copy">
          <p class="kicker">
            <span class="kicker-dot"></span>
            海洋生物知识库 · Ocean Knowledge Base
          </p>
          <h1>潜入海洋知识的世界<br />记录每一种<em>蓝色生命</em></h1>
          <p class="hero-sub">
            把物种资料、图文档案与阅读数据收拢在一个地方，
            像翻阅一本会呼吸的图鉴那样，慢慢认识海洋。
          </p>
          <div class="hero-search">
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none">
              <circle cx="11" cy="11" r="7" stroke="currentColor" stroke-width="2" />
              <path d="m16.5 16.5 4 4" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
            </svg>
            <input
              v-model="searchText"
              type="text"
              placeholder="搜索电子书名称，例如：鲨鱼、沙丁鱼…"
              @input="handleSearch"
            />
            <button v-if="searchText" class="clear" @click="clearSearch" title="清空">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="none">
                <path d="M6 6l12 12M18 6L6 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
              </svg>
            </button>
          </div>
        </div>

        <div class="hero-stats">
          <div class="stat-pill">
            <span class="stat-icon" style="--c1:#d9f4ff;--c2:#bfeaf8;color:#1189b0">
              <svg viewBox="0 0 24 24" width="17" height="17" fill="none">
                <path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H11v16H5.5A1.5 1.5 0 0 1 4 18.5v-13Z" stroke="currentColor" stroke-width="1.7" />
                <path d="M20 5.5A1.5 1.5 0 0 0 18.5 4H13v16h5.5a1.5 1.5 0 0 0 1.5-1.5v-13Z" stroke="currentColor" stroke-width="1.7" />
              </svg>
            </span>
            <span class="stat-text">
              <strong>{{ totals.books }}</strong>
              <em>本图鉴</em>
            </span>
          </div>

          <div class="stat-pill">
            <span class="stat-icon" style="--c1:#e2fbf2;--c2:#c6f5e5;color:#0f9c7e">
              <svg viewBox="0 0 24 24" width="17" height="17" fill="none">
                <path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12Z" stroke="currentColor" stroke-width="1.7" />
                <circle cx="12" cy="12" r="2.6" stroke="currentColor" stroke-width="1.7" />
              </svg>
            </span>
            <span class="stat-text">
              <strong>{{ formatNum(totals.views) }}</strong>
              <em>次阅读</em>
            </span>
          </div>

          <div class="stat-pill">
            <span class="stat-icon" style="--c1:#fff1e8;--c2:#ffe2cf;color:#e08a4b">
              <svg viewBox="0 0 24 24" width="17" height="17" fill="none">
                <path d="M7 11v9H4v-9h3Zm0 0 4.2-7.4a1.4 1.4 0 0 1 2.5 1.1L12.9 9h5a1.6 1.6 0 0 1 1.6 1.9l-1.2 7A2 2 0 0 1 16.3 20H7" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
              </svg>
            </span>
            <span class="stat-text">
              <strong>{{ formatNum(totals.votes) }}</strong>
              <em>个赞</em>
            </span>
          </div>

          <div class="stat-pill">
            <span class="stat-icon" style="--c1:#f0f0ff;--c2:#e2e2fd;color:#6a6ad6">
              <svg viewBox="0 0 24 24" width="17" height="17" fill="none">
                <rect x="4" y="4" width="7" height="7" rx="1.8" stroke="currentColor" stroke-width="1.7" />
                <rect x="13" y="4" width="7" height="7" rx="1.8" stroke="currentColor" stroke-width="1.7" />
                <rect x="4" y="13" width="7" height="7" rx="1.8" stroke="currentColor" stroke-width="1.7" />
                <rect x="13" y="13" width="7" height="7" rx="1.8" stroke="currentColor" stroke-width="1.7" />
              </svg>
            </span>
            <span class="stat-text">
              <strong>{{ level1.length }}</strong>
              <em>个类群</em>
            </span>
          </div>
        </div>
      </div>

      <!-- 波浪收口，让 hero 与内容自然衔接 -->
      <div class="hero-wave" aria-hidden="true">
        <svg viewBox="0 0 1440 110" preserveAspectRatio="none">
          <path d="M0,78 C180,112 330,44 540,58 C750,72 880,106 1100,90 C1250,79 1360,66 1440,74 L1440,110 L0,110 Z" fill="#f7fcfd" />
        </svg>
      </div>
    </section>

    <!-- Body -->
    <div class="container body-wrap">
      <aside class="side">
        <div class="side-card">
          <div class="side-head">
            <h3>分类导航</h3>
            <span class="side-count">{{ levelsCount }} 个分类</span>
          </div>

          <button class="nav-item" :class="{ active: isShowWelcome && !category2Id }" @click="handleClick('welcome')">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none">
              <path d="M4 11.5 12 5l8 6.5V20a1 1 0 0 1-1 1h-4.5v-6h-5v6H5a1 1 0 0 1-1-1v-8.5Z"
                    stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" />
            </svg>
            <span>首页概览</span>
          </button>

          <button class="nav-item" :class="{ active: !isShowWelcome && !category2Id }" @click="showAll">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none">
              <rect x="4" y="4" width="7" height="7" rx="1.6" stroke="currentColor" stroke-width="1.8" />
              <rect x="13" y="4" width="7" height="7" rx="1.6" stroke="currentColor" stroke-width="1.8" />
              <rect x="4" y="13" width="7" height="7" rx="1.6" stroke="currentColor" stroke-width="1.8" />
              <rect x="13" y="13" width="7" height="7" rx="1.6" stroke="currentColor" stroke-width="1.8" />
            </svg>
            <span>全部电子书</span>
          </button>

          <div v-for="l1 in level1" :key="l1.id" class="nav-group">
            <div class="nav-group-title">{{ l1.name }}</div>
            <div class="chips">
              <button
                v-for="l2 in l1.children"
                :key="l2.id"
                class="chip"
                :class="{ active: category2Id === l2.id }"
                @click="handleClick(l2.id)"
              >
                {{ l2.name }}
              </button>
              <span v-if="!l1.children || !l1.children.length" class="chip-empty">暂无子分类</span>
            </div>
          </div>
        </div>

        <div class="tip-card">
          <div class="tip-icon">
            <svg viewBox="0 0 24 24" width="17" height="17" fill="none">
              <path d="M12 3v2M12 19v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M3 12h2M19 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"
                    stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
              <circle cx="12" cy="12" r="3.4" stroke="currentColor" stroke-width="1.8" />
            </svg>
          </div>
          <div>
            <h4>每日同步</h4>
            <p>阅读数与点赞数由定时任务每分钟生成快照，首页趋势图取自快照表。</p>
          </div>
        </div>
      </aside>

      <main class="main">
        <the-welcome v-if="isShowWelcome" />

        <template v-else>
          <div class="list-head">
            <div>
              <p class="list-kicker">{{ filterLabel }}</p>
              <h2 class="list-title">{{ currentCategoryName }}</h2>
              <p class="list-sub">
                共 <b>{{ ebooks.length }}</b> 本
                <template v-if="searchText">· 关键词「{{ searchText }}」</template>
              </p>
            </div>
            <button v-if="searchText" class="ghost-btn" @click="clearSearch">清空搜索</button>
          </div>

          <div v-if="loading" class="book-grid">
            <div v-for="i in 6" :key="i" class="book-card skeleton">
              <div class="sk-cover"></div>
              <div class="sk-line w70"></div>
              <div class="sk-line w90"></div>
            </div>
          </div>

          <div v-else-if="ebooks.length" class="book-grid">
            <article
              v-for="(ebook, idx) in ebooks"
              :key="ebook.id"
              class="book-card"
              :style="{ animationDelay: (idx % 9) * 45 + 'ms' }"
            >
              <router-link :to="'/doc?ebookId=' + ebook.id" class="cover-wrap">
                <img v-if="ebook.cover" :src="getImageUrl(ebook.cover)" :alt="ebook.name" class="cover" loading="lazy" />
                <div v-else class="cover cover-fallback">
                  <svg viewBox="0 0 24 24" width="34" height="34" fill="none">
                    <path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H11v16H5.5A1.5 1.5 0 0 1 4 18.5v-13Z"
                          stroke="currentColor" stroke-width="1.6" />
                    <path d="M20 5.5A1.5 1.5 0 0 0 18.5 4H13v16h5.5a1.5 1.5 0 0 0 1.5-1.5v-13Z"
                          stroke="currentColor" stroke-width="1.6" />
                  </svg>
                </div>
                <span class="badge">{{ getCategoryName(ebook.category2Id) }}</span>
                <button
                  type="button"
                  class="fav-btn"
                  :class="{ on: isFavorited(ebook.id) }"
                  :title="isFavorited(ebook.id) ? '取消收藏' : '收藏'"
                  @click.prevent.stop="toggleFavorite(ebook)"
                >
                  <svg viewBox="0 0 24 24" width="16" height="16" :fill="isFavorited(ebook.id) ? 'currentColor' : 'none'">
                    <path
                      d="M12 20s-7-4.5-7-9.2A4.1 4.1 0 0 1 12 8a4.1 4.1 0 0 1 7 2.8C19 15.5 12 20 12 20Z"
                      stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"
                    />
                  </svg>
                </button>
              </router-link>
              <div class="book-body">
                <h3 class="book-name">
                  <router-link :to="'/doc?ebookId=' + ebook.id">{{ ebook.name }}</router-link>
                </h3>
                <p class="book-desc">{{ ebook.description || '暂无简介' }}</p>
                <div class="book-meta">
                  <span title="文档数">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none">
                      <path d="M7 3h7l4 4v13a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z"
                            stroke="currentColor" stroke-width="1.7" />
                    </svg>
                    {{ ebook.docCount }}
                  </span>
                  <span title="阅读数">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none">
                      <path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12Z"
                            stroke="currentColor" stroke-width="1.7" />
                      <circle cx="12" cy="12" r="2.6" stroke="currentColor" stroke-width="1.7" />
                    </svg>
                    {{ ebook.viewCount }}
                  </span>
                  <span title="点赞数">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none">
                      <path d="M7 11v9H4v-9h3Zm0 0 4.2-7.4a1.4 1.4 0 0 1 2.5 1.1L12.9 9h5a1.6 1.6 0 0 1 1.6 1.9l-1.2 7A2 2 0 0 1 16.3 20H7"
                            stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
                    </svg>
                    {{ ebook.voteCount }}
                  </span>
                </div>
              </div>
            </article>
          </div>

          <div v-else class="empty-card">
            <svg viewBox="0 0 24 24" width="40" height="40" fill="none">
              <circle cx="11" cy="11" r="7" stroke="currentColor" stroke-width="1.6" />
              <path d="m16.5 16.5 4 4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" />
            </svg>
            <h3>没有找到相关电子书</h3>
            <p>换个关键词，或者点左侧「全部电子书」看看别的内容。</p>
            <button class="ghost-btn" @click="clearSearch">清空搜索</button>
          </div>
        </template>
      </main>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import axios from 'axios';
import { Tool } from "@/utils/tool";
import TheWelcome from "@/components/the-welcome.vue";
import store from '@/store';
import { message } from 'ant-design-vue';

interface TreeNode {
  id: string;
  name: string;
  children?: TreeNode[];
}

const level1 = ref<TreeNode[]>([]);
const ebooks = ref<any[]>([]);
const isShowWelcome = ref(true);
const category2Id = ref<string | undefined>(undefined);
const currentCategoryName = ref('全部电子书');
const searchText = ref("");
const loading = ref(false);
let searchTimer: any = null;

// 顶部四个数字展示的是"全站总量"，不随左侧分类筛选变化
const totals = ref({ books: 0, views: 0, votes: 0 });

const calcTotals = (list: any[]) => ({
  books: list.length,
  views: list.reduce((s, e) => s + Number(e.viewCount || 0), 0),
  votes: list.reduce((s, e) => s + Number(e.voteCount || 0), 0)
});

const levelsCount = computed(() =>
  level1.value.reduce((s, l1) => s + 1 + (l1.children ? l1.children.length : 0), 0)
);

const filterLabel = computed(() => (searchText.value ? '搜索结果' : '分类筛选'));

const getImageUrl = (cover: string) => {
  if (Tool.isEmpty(cover)) return "";
  if (cover.startsWith('http')) return cover;
  return process.env.VUE_APP_SERVER + cover;
};

const getCategoryName = (id: any) => {
  for (const l1 of level1.value) {
    for (const l2 of l1.children || []) {
      if (String(l2.id) === String(id)) return l2.name;
    }
  }
  return '未分类';
};

const formatNum = (n: number) => (n >= 10000 ? (n / 10000).toFixed(1) + 'w' : String(n));

const handleQueryCategory = () => {
  loading.value = true;
  axios.get("/category/all").then((resp) => {
    const data = resp.data;
    if (data.success) {
      level1.value = Tool.array2Tree(data.content, 0);
    } else {
      console.error('获取分类列表失败', data.message);
    }
  }).catch((err) => {
    console.error('获取分类列表失败', err);
  }).finally(() => { loading.value = false; });
};

const handleQueryEbook = (name?: string) => {
  loading.value = true;
  axios.get("/ebook/list", {
    params: { page: 1, size: 1000, name: name ?? "", category2Id: category2Id.value }
  }).then((resp) => {
    const data = resp.data;
    if (data.success) {
      ebooks.value = data.content.list || [];
      // 只有"未筛选"的这次请求才代表全站总量
      if (!name && !category2Id.value) {
        totals.value = calcTotals(ebooks.value);
      }
    } else {
      console.error('获取电子书列表失败', data.message);
    }
  }).catch((err) => {
    console.error('获取电子书列表失败', err);
  }).finally(() => { loading.value = false; });
};

const handleClick = (value: any) => {
  searchText.value = "";
  if (value === 'welcome') {
    isShowWelcome.value = true;
    category2Id.value = undefined;
    return;
  }
  isShowWelcome.value = false;
  category2Id.value = String(value);
  currentCategoryName.value = findLevel2Name(category2Id.value) || '分类结果';
  handleQueryEbook();
};

const findLevel2Name = (id: string) => {
  for (const l1 of level1.value) {
    for (const l2 of l1.children || []) {
      if (String(l2.id) === String(id)) return l2.name;
    }
  }
  return '';
};

const showAll = () => {
  isShowWelcome.value = false;
  category2Id.value = undefined;
  searchText.value = "";
  currentCategoryName.value = '全部电子书';
  handleQueryEbook();
};

const handleSearch = () => {
  isShowWelcome.value = false;
  currentCategoryName.value = searchText.value ? '搜索结果' : '全部电子书';
  if (searchTimer) clearTimeout(searchTimer);
  searchTimer = setTimeout(() => handleQueryEbook(searchText.value), 300);
};

const clearSearch = () => {
  searchText.value = "";
  isShowWelcome.value = false;
  category2Id.value = undefined;
  currentCategoryName.value = '全部电子书';
  handleQueryEbook();
};

// ---------------- 收藏 ----------------
const favoriteIds = ref<string[]>([]);

const isFavorited = (id: any) => favoriteIds.value.some((fid) => String(fid) === String(id));

const loadFavorites = () => {
  if (Tool.isEmpty(store.state.user)) {
    favoriteIds.value = [];
    return;
  }
  axios.get('/favorite/ids').then((resp) => {
    if (resp.data.success) {
      favoriteIds.value = (resp.data.content || []).map((id: any) => String(id));
    }
  }).catch(() => {
    favoriteIds.value = [];
  });
};

const toggleFavorite = (ebook: any) => {
  if (Tool.isEmpty(store.state.user)) {
    message.warning('登录后才能收藏电子书');
    return;
  }
  axios.post('/favorite/toggle', { ebookId: ebook.id }).then((resp) => {
    const data = resp.data;
    if (!data.success) {
      message.warning(data.message || '操作失败');
      return;
    }
    if (data.content) {
      favoriteIds.value = [...favoriteIds.value, String(ebook.id)];
      message.success(`已收藏《${ebook.name}》`);
    } else {
      favoriteIds.value = favoriteIds.value.filter((id) => id !== String(ebook.id));
      message.info(`已取消收藏《${ebook.name}》`);
    }
  }).catch((err) => {
    if (err && err.response && err.response.status === 403) {
      message.warning('没有权限');
      return;
    }
    message.error('收藏失败，请稍后重试');
  });
};

onMounted(() => {
  handleQueryCategory();
  handleQueryEbook();
  loadFavorites();
});
</script>

<style scoped>
/* ---------------- 基础 ---------------- */
.home {
  padding-bottom: 24px;
  background: #f7fcfd;
}

/* ---------------- Hero ---------------- */
.hero {
  position: relative;
  overflow: hidden;
  padding: 58px 0 74px;
  background:
    radial-gradient(880px 340px at 82% 4%, #e6f8f4 0%, transparent 62%),
    radial-gradient(760px 320px at 6% 10%, #e7f6fe 0%, transparent 64%),
    linear-gradient(168deg, #fbfeff 0%, #f1fbfd 52%, #eefaf5 100%);
}

.hero-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(70px);
  opacity: 0.5;
}

.blob-1 {
  width: 420px;
  height: 420px;
  right: -60px;
  top: -140px;
  background: #c9efff;
}

.blob-2 {
  width: 340px;
  height: 340px;
  left: -80px;
  bottom: -160px;
  background: #cdf3e4;
}

.blob-3 {
  width: 260px;
  height: 260px;
  left: 46%;
  top: -120px;
  background: #e7f0ff;
  opacity: 0.55;
}

/* 上浮的小气泡，增加一点灵动感 */
.bubble {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle at 32% 28%, rgba(255, 255, 255, 0.95), rgba(174, 231, 246, 0.55) 62%, rgba(120, 205, 230, 0.28));
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.7);
  animation: float 11s ease-in-out infinite;
}

.b1 { width: 16px; height: 16px; left: 8%; bottom: 22%; animation-delay: 0s; }
.b2 { width: 9px; height: 9px; left: 16%; bottom: 40%; animation-delay: 1.4s; }
.b3 { width: 22px; height: 22px; right: 12%; top: 28%; animation-delay: 2.2s; }
.b4 { width: 12px; height: 12px; right: 26%; bottom: 18%; animation-delay: 0.8s; }
.b5 { width: 7px; height: 7px; left: 38%; top: 18%; animation-delay: 3.1s; }

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); opacity: 0.75; }
  50% { transform: translateY(-16px) scale(1.06); opacity: 1; }
}

.hero-inner {
  position: relative;
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 44px;
  align-items: center;
}

.kicker {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  font-size: 12px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #3f7f95;
  font-weight: 600;
  margin: 0 0 14px;
}

.kicker-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: linear-gradient(135deg, #37c9c0, #38bdf8);
  box-shadow: 0 0 0 4px rgba(56, 189, 248, 0.14);
}

.hero-copy h1 {
  font-size: 40px;
  line-height: 1.28;
  font-weight: 800;
  letter-spacing: -0.6px;
  color: #0f3346;
  margin: 0;
}

.hero-copy h1 em {
  font-style: normal;
  background: linear-gradient(120deg, #12a3c4, #2fc6a8 70%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.hero-sub {
  margin: 16px 0 0;
  max-width: 520px;
  font-size: 14px;
  line-height: 1.9;
  color: #527486;
}

.hero-search {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 26px;
  max-width: 460px;
  padding: 0 16px;
  height: 52px;
  border-radius: 16px;
  background: #fff;
  border: 1px solid #dceff6;
  box-shadow: 0 14px 30px -22px rgba(15, 68, 92, 0.5);
  transition: box-shadow 0.22s ease, border-color 0.22s ease, transform 0.22s ease;
}

.hero-search:focus-within {
  border-color: #9adcef;
  box-shadow: 0 18px 34px -22px rgba(17, 137, 176, 0.55);
  transform: translateY(-1px);
}

.hero-search svg {
  color: #7fb3c6;
  flex: none;
}

.hero-search input {
  flex: 1;
  min-width: 0;
  border: 0;
  outline: 0;
  background: transparent;
  font-size: 14px;
  color: #0f3346;
  height: 100%;
}

.hero-search input::placeholder {
  color: #9fbac7;
}

.hero-search .clear {
  flex: none;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #eef7fa;
  color: #6f98a8;
  border: 0;
  cursor: pointer;
}

.hero-search .clear:hover {
  background: #e0f2f8;
  color: #26768f;
}

/* 右侧数字：一块很薄的乳白玻璃板 + 发丝分隔线，不用四张小卡片 */
.hero-stats {
  display: grid;
  grid-template-columns: 1fr 1fr;
  padding: 4px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.58);
  border: 1px solid rgba(255, 255, 255, 0.92);
  box-shadow: 0 26px 50px -44px rgba(12, 62, 84, 0.7);
  backdrop-filter: blur(8px);
}

.stat-pill {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 18px 16px;
  border-radius: 16px;
  transition: background 0.22s ease;
}

.stat-pill:hover {
  background: rgba(255, 255, 255, 0.55);
}

.stat-pill:nth-child(even) {
  border-left: 1px solid rgba(214, 235, 243, 0.8);
}

.stat-pill:nth-child(n + 3) {
  border-top: 1px solid rgba(214, 235, 243, 0.8);
}

.stat-icon {
  width: 24px;
  height: 24px;
  display: grid;
  place-items: center;
  font-size: 0;
  flex: none;
}

.stat-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.stat-text strong {
  font-size: 22px;
  font-weight: 800;
  color: #0f3346;
  letter-spacing: -0.3px;
}

.stat-text em {
  font-style: normal;
  font-size: 11.5px;
  color: #587585;
  margin-top: 3px;
}

.hero-wave {
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  line-height: 0;
  pointer-events: none;
}

.hero-wave svg {
  width: 100%;
  height: 92px;
  display: block;
}

/* ---------------- Body ---------------- */
.body-wrap {
  display: grid;
  grid-template-columns: 256px minmax(0, 1fr);
  gap: 22px;
  align-items: start;
  padding-top: 6px;
  padding-bottom: 20px;
}

/* 左栏 */
.side {
  display: flex;
  flex-direction: column;
  gap: 14px;
  position: sticky;
  top: 88px;
}

.side-card {
  background: #fff;
  border: 1px solid #e9f3f8;
  border-radius: 18px;
  padding: 16px 14px 18px;
  box-shadow: 0 16px 36px -30px rgba(12, 62, 84, 0.6);
}

.side-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 2px 6px 12px;
  border-bottom: 1px dashed #eaf4f8;
  margin-bottom: 10px;
}

.side-head h3 {
  font-size: 14px;
  font-weight: 700;
  color: #123748;
  margin: 0;
}

.side-count {
  font-size: 11px;
  color: #54728a;
}

.nav-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 10px 12px;
  margin-bottom: 4px;
  border: 0;
  border-radius: 11px;
  background: transparent;
  color: #41606e;
  font-size: 13.5px;
  cursor: pointer;
  text-align: left;
  transition: background 0.18s ease, color 0.18s ease, transform 0.18s ease;
}

.nav-item svg {
  color: #8bb0bf;
  flex: none;
}

.nav-item:hover {
  background: #f2fbfd;
  color: #0f7f96;
  transform: translateX(2px);
}

.nav-item.active {
  background: linear-gradient(100deg, #e7f9f4, #e6f6fe);
  color: #0a7382;
  font-weight: 600;
}

.nav-item.active svg {
  color: #12a3c4;
}

.nav-group {
  margin-top: 12px;
}

.nav-group-title {
  font-size: 11.5px;
  letter-spacing: 0.08em;
  color: #54728a;
  padding: 0 8px 8px;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 0 6px;
}

.chip {
  padding: 5px 11px;
  border-radius: 999px;
  border: 1px solid #e3f0f5;
  background: #fbfeff;
  color: #4f7280;
  font-size: 12.5px;
  cursor: pointer;
  transition: all 0.18s ease;
}

.chip:hover {
  border-color: #a9e2ee;
  color: #0f7f96;
  background: #f0fbfe;
}

.chip.active {
  border-color: transparent;
  color: #fff;
  background: linear-gradient(120deg, #2bb4d4, #2fc6a8);
  box-shadow: 0 8px 16px -12px rgba(19, 168, 190, 0.9);
}

.chip-empty {
  font-size: 12px;
  color: #afc4ce;
  padding: 5px 6px;
}

.tip-card {
  display: flex;
  gap: 11px;
  padding: 14px 15px;
  border-radius: 16px;
  background: linear-gradient(140deg, #f3fcff, #eefbf6);
  border: 1px solid #e6f4f8;
}

.tip-icon {
  width: 30px;
  height: 30px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: #fff;
  color: #2bb4d4;
  flex: none;
  box-shadow: 0 8px 16px -14px rgba(19, 168, 190, 0.9);
}

.tip-card h4 {
  font-size: 12.5px;
  color: #1a4658;
  margin: 0 0 4px;
  font-weight: 700;
}

.tip-card p {
  font-size: 11.5px;
  line-height: 1.7;
  color: #54728a;
  margin: 0;
}

/* 主区域：白板包住所有内容 */
.main {
  min-width: 0;
  background: #fff;
  border: 1px solid #e9f3f8;
  border-radius: 20px;
  padding: 22px 24px 26px;
  box-shadow: 0 20px 44px -36px rgba(12, 62, 84, 0.55);
}

.list-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 16px;
  margin-bottom: 18px;
  border-bottom: 1px dashed #eaf4f8;
}

.list-kicker {
  margin: 0 0 4px;
  font-size: 11.5px;
  letter-spacing: 0.12em;
  color: #63a8bd;
  text-transform: uppercase;
}

.list-title {
  margin: 0;
  font-size: 22px;
  font-weight: 800;
  color: #103344;
  letter-spacing: -0.3px;
}

.list-sub {
  margin: 6px 0 0;
  font-size: 12.5px;
  color: #7d9aa8;
}

.list-sub b {
  color: #12a3c4;
  font-weight: 700;
}

.book-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(212px, 1fr));
  gap: 18px;
}

.book-card {
  display: flex;
  flex-direction: column;
  background: #fcfefe;
  border: 1px solid #edf5f9;
  border-radius: 16px;
  overflow: hidden;
  animation: rise 0.5s ease both;
  transition: transform 0.24s ease, box-shadow 0.24s ease, border-color 0.24s ease;
}

.book-card:hover {
  transform: translateY(-5px);
  border-color: #d8edf4;
  box-shadow: 0 22px 40px -30px rgba(12, 62, 84, 0.65);
}

@keyframes rise {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}

.cover-wrap {
  position: relative;
  display: block;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: #eff8fb;
}

.cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.5s ease;
}

.book-card:hover .cover {
  transform: scale(1.05);
}

.cover-fallback {
  display: grid;
  place-items: center;
  color: #a3c4d2;
  background: linear-gradient(140deg, #f1fbfe, #eefaf6);
}

.badge {
  position: absolute;
  left: 10px;
  bottom: 10px;
  padding: 3px 9px;
  border-radius: 999px;
  font-size: 11px;
  color: #0b6d7f;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(4px);
  box-shadow: 0 6px 14px -12px rgba(8, 54, 74, 0.8);
}

.fav-btn {
  position: absolute;
  right: 10px;
  bottom: 10px;
  display: grid;
  place-items: center;
  width: 30px;
  height: 30px;
  border: none;
  border-radius: 50%;
  color: #5c8397;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 6px 16px -10px rgba(8, 54, 74, 0.9);
  cursor: pointer;
  transition: transform 0.2s ease, color 0.2s ease, background 0.2s ease;
}

.fav-btn:hover {
  transform: translateY(-1px) scale(1.06);
  color: #ef7f92;
}

.fav-btn.on {
  color: #fff;
  background: linear-gradient(135deg, #ff9aa2, #f4667d);
}

.book-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 13px 14px 14px;
}.book-name {
  margin: 0;
  font-size: 14.5px;
  font-weight: 700;
  color: #123748;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.book-name a {
  color: inherit;
}

.book-name a:hover {
  color: #12a3c4;
}

.book-desc {
  margin: 0;
  font-size: 12px;
  line-height: 1.65;
  color: #829eab;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.book-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: auto;
  padding-top: 10px;
  border-top: 1px dashed #f0f7fa;
  font-size: 11.5px;
  color: #8fa9b5;
}

.book-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.book-meta svg {
  color: #a8c4d0;
}

/* 骨架屏 */
.skeleton {
  background: #fbfeff;
}

.sk-cover {
  aspect-ratio: 16 / 10;
  background: linear-gradient(90deg, #eff8fb 25%, #f7fdfe 37%, #eff8fb 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;
}

.sk-line {
  height: 11px;
  margin: 12px 14px 0;
  border-radius: 6px;
  background: linear-gradient(90deg, #eff8fb 25%, #f7fdfe 37%, #eff8fb 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;
}

.sk-line.w70 { width: 70%; }
.sk-line.w90 { width: 90%; margin-bottom: 16px; }

@keyframes shimmer {
  0% { background-position: 100% 0; }
  100% { background-position: 0 0; }
}

/* 空状态 */
.empty-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 56px 20px;
  border-radius: 16px;
  background: linear-gradient(160deg, #f8fdff, #f4fcfa);
  border: 1px dashed #dff0f6;
  color: #8fb3c2;
  text-align: center;
}

.empty-card h3 {
  margin: 6px 0 0;
  font-size: 15px;
  color: #2a5468;
}

.empty-card p {
  margin: 0;
  font-size: 12.5px;
  color: #54728a;
}

.ghost-btn {
  margin-top: 8px;
  padding: 8px 18px;
  border-radius: 999px;
  border: 1px solid #cfe9f1;
  background: #fff;
  color: #127f97;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.18s ease;
}

.ghost-btn:hover {
  border-color: #9adcef;
  background: #f2fbfd;
}

/* 响应式 */
@media (max-width: 1080px) {
  .hero-inner {
    grid-template-columns: 1fr;
    gap: 26px;
  }

  .hero-stats {
    grid-template-columns: repeat(4, 1fr);
  }

  .hero-copy h1 {
    font-size: 34px;
  }

  .side {
    position: static;
  }
}

@media (max-width: 900px) {
  .body-wrap {
    grid-template-columns: 1fr;
  }

  .hero-stats {
    grid-template-columns: 1fr 1fr;
  }

  .book-grid {
    grid-template-columns: repeat(auto-fill, minmax(190px, 1fr));
  }
}

@media (max-width: 560px) {
  .hero {
    padding: 40px 0 56px;
  }

  .hero-copy h1 {
    font-size: 27px;
  }

  .hero-sub {
    font-size: 13px;
  }

  .main {
    padding: 16px 14px 20px;
    border-radius: 16px;
  }

  .book-grid {
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }

  .book-desc {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .bubble,
  .book-card,
  .sk-cover,
  .sk-line {
    animation: none;
  }
}
</style>





