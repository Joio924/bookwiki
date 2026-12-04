<template>
  <div class="doc-page">
    <div class="doc-topbar">
      <div class="container topbar-inner">
        <nav class="crumb">
          <router-link to="/">首页</router-link>
          <span class="sep">/</span>
          <span>文档阅读</span>
          <template v-if="doc.name">
            <span class="sep">/</span>
            <span class="current">{{ doc.name }}</span>
          </template>
        </nav>
        <router-link to="/" class="back-link">
          <svg viewBox="0 0 24 24" width="15" height="15" fill="none">
            <path d="M10 6l-6 6 6 6M4 12h16" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          返回知识库
        </router-link>
      </div>
    </div>

    <div class="container doc-layout">
      <!-- 目录 -->
      <aside class="toc">
        <div class="card toc-card">
          <div class="toc-head">
            <h3>本篇目录</h3>
            <span class="toc-count">{{ docs.length }} 个条目</span>
          </div>
          <div v-if="docs.length" class="tree-wrap">
            <a-tree
              :tree-data="level1"
              :replaceFields="{ title: 'name', key: 'id', value: 'id' }"
              v-model:selectedKeys="defaultSelectedKeys"
              :autoExpandParent="true"
              :defaultExpandAll="true"
              @select="onSelect"
            />
          </div>
          <div v-else class="toc-empty">
            <svg viewBox="0 0 24 24" width="30" height="30" fill="none">
              <path d="M6 4h12v16l-6-3-6 3V4Z" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round" />
            </svg>
            <p>这本电子书还没有文档</p>
          </div>
        </div>

        <div class="card like-card">
          <div class="like-icon">
            <svg viewBox="0 0 24 24" width="20" height="20" fill="none">
              <path d="M7 11v9H4v-9h3Zm0 0 4.2-7.4a1.4 1.4 0 0 1 2.5 1.1L12.9 9h5a1.6 1.6 0 0 1 1.6 1.9l-1.2 7A2 2 0 0 1 16.3 20H7"
                    stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" />
            </svg>
          </div>
          <div class="like-body">
            <strong>觉得这篇有用？</strong>
            <p>点赞后可在网站顶部收到实时通知</p>
          </div>
          <a-button type="primary" class="like-btn" @click="vote">
            点赞 {{ doc.voteCount }}
          </a-button>
        </div>

        <div v-if="ebookId" class="card fav-card">
          <div class="fav-icon">
            <svg viewBox="0 0 24 24" width="20" height="20" :fill="favorited ? 'currentColor' : 'none'">
              <path d="M12 20s-7-4.5-7-9.2A4.1 4.1 0 0 1 12 8a4.1 4.1 0 0 1 7 2.8C19 15.5 12 20 12 20Z"
                    stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" />
            </svg>
          </div>
          <div class="fav-body">
            <strong>{{ favorited ? '已收藏这本图鉴' : '收藏这本图鉴' }}</strong>
            <p>{{ favorited ? '在「我的收藏」里可以随时翻到' : '收进书架，下次不用再找' }}</p>
          </div>
          <a-button class="fav-toggle" :class="{ on: favorited }" @click="toggleFav">
            {{ favorited ? '取消收藏' : '收藏' }}
          </a-button>
        </div>
      </aside>

      <!-- 正文 -->
      <main class="article-col">
        <article class="card article">
          <header class="article-head">
            <h1>{{ doc.name || '请选择文档' }}</h1>
            <div class="article-meta">
              <span>
                <svg viewBox="0 0 24 24" width="14" height="14" fill="none">
                  <path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12Z" stroke="currentColor" stroke-width="1.8" />
                  <circle cx="12" cy="12" r="2.6" stroke="currentColor" stroke-width="1.8" />
                </svg>
                {{ doc.viewCount || 0 }} 次阅读
              </span>
              <span>
                <svg viewBox="0 0 24 24" width="14" height="14" fill="none">
                  <path d="M7 11v9H4v-9h3Zm0 0 4.2-7.4a1.4 1.4 0 0 1 2.5 1.1L12.9 9h5a1.6 1.6 0 0 1 1.6 1.9l-1.2 7A2 2 0 0 1 16.3 20H7" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" />
                </svg>
                {{ doc.voteCount || 0 }} 次点赞
              </span>
              <span v-if="doc.id">
                <svg viewBox="0 0 24 24" width="14" height="14" fill="none">
                  <circle cx="12" cy="12" r="8.4" stroke="currentColor" stroke-width="1.8" />
                  <path d="M12 7.5V12l3 1.8" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
                </svg>
                文档编号 #{{ shortId(doc.id) }}
              </span>
            </div>
          </header>

          <div class="article-divider"></div>

          <div v-if="html" class="doc-content" v-html="html"></div>
          <div v-else class="article-empty">
            <svg viewBox="0 0 24 24" width="40" height="40" fill="none">
              <path d="M7 3h7l4 4v13a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z" stroke="currentColor" stroke-width="1.5" />
              <path d="M8.5 13h7M8.5 16.5h4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
            </svg>
            <h3>还没有内容</h3>
            <p>在左侧目录中选择一个文档条目开始阅读。</p>
          </div>
        </article>
      </main>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';
import { Tool } from '@/utils/tool';
import store from '@/store';
import { message } from 'ant-design-vue';

interface DocNode {
  id: string;
  name: string;
  children?: DocNode[];
}

const route = useRoute();
const docs = ref<any[]>([]);
const level1 = ref<DocNode[]>([]);
const html = ref('');
const defaultSelectedKeys = ref<string[]>([]);
const doc = ref<any>({});

/** 雪花 id 太长，阅读页只展示尾 6 位，例如 #000001 */
const shortId = (id: string | number) => {
  const s = String(id ?? '');
  return s.length > 6 ? s.slice(-6) : s;
};

const handleQueryContent = (id: string) => {
  axios.get('/content/findContent/' + id).then((resp) => {
    const data = resp.data;
    if (data.success) {
      html.value = data.content || '';
    } else {
      html.value = '';
      message.error('获取文档内容失败：' + data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('获取文档内容失败，请检查后端服务');
  });
};

const loadSelected = (node: any) => {
  doc.value = node;
  defaultSelectedKeys.value = [node.id];
  handleQueryContent(node.id);
};

const handleQuery = () => {
  const ebookId = route.query.ebookId;
  if (!ebookId) {
    docs.value = [];
    level1.value = [];
    return;
  }
  axios.get('/doc/all/' + ebookId).then((resp) => {
    const data = resp.data;
    if (data.success) {
      docs.value = data.content || [];
      level1.value = Tool.array2Tree(docs.value, 0);
      if (level1.value.length > 0) {
        loadSelected(level1.value[0]);
      }
    } else {
      message.error('获取文档列表失败：' + data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('获取文档列表失败');
  });
};

const onSelect = (keys: any, info: any) => {
  const node = info.selectedNodes && info.selectedNodes[0];
  if (!node) return;
  loadSelected({ ...node, id: node.id ?? keys[0] });
};

// ---------------- 收藏当前电子书 ----------------
const ebookId = computed(() => route.query.ebookId as string | undefined);
const favorited = ref(false);

const loadFavorite = () => {
  if (!ebookId.value || Tool.isEmpty(store.state.user)) {
    favorited.value = false;
    return;
  }
  axios.get('/favorite/ids').then((resp) => {
    if (resp.data.success) {
      favorited.value = (resp.data.content || []).some(
        (id: any) => String(id) === String(ebookId.value)
      );
    }
  }).catch(() => { favorited.value = false; });
};

const toggleFav = () => {
  if (Tool.isEmpty(store.state.user)) {
    message.warning('登录后才能收藏电子书');
    return;
  }
  axios.post('/favorite/toggle', { ebookId: ebookId.value }).then((resp) => {
    const data = resp.data;
    if (!data.success) {
      message.warning(data.message || '操作失败');
      return;
    }
    favorited.value = !!data.content;
    message.success(favorited.value ? '已收藏，可在「我的收藏」查看' : '已取消收藏');
  }).catch(() => {
    message.error('操作失败，请稍后重试');
  });
};

const vote = () => {
  if (!doc.value.id) {
    message.warning('请先选择文档');
    return;
  }
  axios.get('/doc/vote/' + doc.value.id).then((resp) => {
    const data = resp.data;
    if (data.success) {
      doc.value.voteCount = (Number(doc.value.voteCount) || 0) + 1;
      message.success('点赞成功');
    } else {
      message.warning(data.message);
    }
  }).catch((err) => {
    console.error(err);
    message.error('点赞失败，请稍后重试');
  });
};

onMounted(() => {
  handleQuery();
  loadFavorite();
});

watch(() => route.query.ebookId, () => handleQuery());
</script>

<style scoped>
.doc-page { padding-bottom: 40px; }

.doc-topbar {
  background: #fff;
  border-bottom: 1px solid var(--line);
}

.topbar-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  height: 54px;
}

.crumb { display: flex; align-items: center; gap: 8px; font-size: 13px; color: var(--ink-400); }
.crumb a { color: var(--ink-500); }
.crumb a:hover { color: var(--ocean-600); }
.crumb .sep { color: #c5d6e3; }
.crumb .current { color: var(--ink-700); font-weight: 600; max-width: 260px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--ink-500);
  padding: 6px 12px;
  border-radius: 9px;
  border: 1px solid var(--line);
}

.back-link:hover { color: var(--ocean-600); border-color: #bae6fd; background: #f4fbff; }

.doc-layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 24px;
  padding-top: 24px;
  align-items: start;
}

.toc { display: flex; flex-direction: column; gap: 16px; position: sticky; top: 86px; }

.toc-card { padding: 16px 12px 14px 16px; }

.toc-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 4px 12px 0;
  border-bottom: 1px solid var(--line);
  margin-bottom: 10px;
}

.toc-head h3 { margin: 0; font-size: 14px; font-weight: 700; color: var(--ink-900); }

.toc-count { font-size: 11px; color: var(--ink-400); }

.tree-wrap { max-height: 460px; overflow: auto; padding-right: 4px; }

.tree-wrap :deep(.ant-tree) { background: transparent; font-size: 13px; }

.tree-wrap :deep(.ant-tree-node-content-wrapper.ant-tree-node-selected) {
  background: linear-gradient(120deg, #e6f6ff, #e9fbf6);
  color: var(--ocean-600);
  font-weight: 600;
}

.tree-wrap :deep(.ant-tree-node-content-wrapper:hover) { background: #f2fbff; }

.toc-empty {
  padding: 30px 10px;
  text-align: center;
  color: #a9c1d3;
}

.toc-empty p { margin: 8px 0 0; font-size: 12.5px; }

.like-card {
  padding: 16px;
  display: grid;
  grid-template-columns: 38px 1fr;
  gap: 12px;
  align-items: center;
  background: linear-gradient(160deg, #f4fbff, #f2fdf9);
  border-color: #d9eefb;
}

.like-icon {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: #fff;
  color: var(--ocean-500);
  box-shadow: 0 6px 14px -8px rgba(14, 165, 233, 0.8);
}

.like-body strong { font-size: 13px; color: var(--ink-800); }

.like-body p { margin: 3px 0 0; font-size: 11.5px; color: var(--ink-400); line-height: 1.6; }

.like-btn { grid-column: 1 / -1; width: 100%; border-radius: 10px; }

/* ---------- 收藏卡片 ---------- */
.fav-card {
  margin-top: 14px;
  padding: 16px;
  display: grid;
  grid-template-columns: 34px 1fr;
  gap: 12px;
  align-items: center;
  background: #fdfaf7;
  border-color: #f6e7dc;
}

.fav-icon {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  background: #fff;
  color: #e98a63;
  box-shadow: 0 6px 14px -8px rgba(233, 138, 99, 0.9);
}

.fav-body strong { font-size: 13px; color: var(--ink-800); }

.fav-body p { margin: 3px 0 0; font-size: 11.5px; color: var(--ink-400); line-height: 1.6; }

.fav-toggle {
  grid-column: 1 / -1;
  width: 100%;
  border-radius: 10px;
  border-color: #f3d6c6;
  color: #a1502a;
  background: #fff;
}

.fav-toggle.on {
  background: #fdeee6;
  border-color: #f5c8b3;
  color: #b85f36;
}

.article { padding: 30px 34px 40px; }

.article-head h1 {
  margin: 0 0 12px;
  font-size: 27px;
  font-weight: 800;
  letter-spacing: -0.4px;
  color: var(--ink-900);
  line-height: 1.35;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  font-size: 12.5px;
  color: var(--ink-400);
}

.article-meta span { display: inline-flex; align-items: center; gap: 6px; }

.article-meta svg { color: #a9c1d3; }

.article-divider {
  height: 1px;
  background: linear-gradient(90deg, var(--line), transparent);
  margin: 22px 0 24px;
}

.article-empty {
  padding: 70px 0;
  text-align: center;
  color: #a9c1d3;
}

.article-empty h3 { margin: 12px 0 4px; font-size: 15px; color: var(--ink-600); }

.article-empty p { margin: 0; font-size: 13px; }

@media (max-width: 980px) {
  .doc-layout { grid-template-columns: 1fr; }
  .toc { position: static; }
  .article { padding: 22px 18px 30px; }
  .article-head h1 { font-size: 22px; }
}
</style>

