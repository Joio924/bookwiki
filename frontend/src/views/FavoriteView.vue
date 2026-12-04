<template>
  <div class="fav-page">
    <div class="container">
      <header class="page-head">
        <div>
          <p class="kicker">MY SHELF</p>
          <h1 class="page-title">我的收藏</h1>
          <p class="page-sub">
            把想反复翻的图鉴收在这里，共 {{ ebooks.length }} 本。
          </p>
        </div>
        <router-link to="/" class="back-link">
          <svg viewBox="0 0 24 24" width="15" height="15" fill="none">
            <path d="M15 5l-7 7 7 7" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          回到知识库
        </router-link>
      </header>

      <div v-if="loading" class="fav-grid">
        <div v-for="i in 4" :key="i" class="fav-card skeleton">
          <div class="skeleton-cover"></div>
          <div class="skeleton-line w70"></div>
          <div class="skeleton-line w40"></div>
        </div>
      </div>

      <div v-else-if="ebooks.length" class="fav-grid">
        <article v-for="(ebook, idx) in ebooks" :key="ebook.id" class="fav-card" :style="{ animationDelay: (idx % 8) * 45 + 'ms' }">
          <router-link :to="'/doc?ebookId=' + ebook.id" class="cover-wrap">
            <img v-if="ebook.cover" :src="getImageUrl(ebook.cover)" :alt="ebook.name" class="cover" loading="lazy" />
            <div v-else class="cover cover-fallback">
              <svg viewBox="0 0 24 24" width="32" height="32" fill="none">
                <path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H11v16H5.5A1.5 1.5 0 0 1 4 18.5v-13Z" stroke="currentColor" stroke-width="1.6" />
                <path d="M20 5.5A1.5 1.5 0 0 0 18.5 4H13v16h5.5a1.5 1.5 0 0 0 1.5-1.5v-13Z" stroke="currentColor" stroke-width="1.6" />
              </svg>
            </div>
            <span class="badge">{{ getCategoryName(ebook.category2Id) }}</span>
          </router-link>
          <div class="card-body">
            <h3 class="card-name">
              <router-link :to="'/doc?ebookId=' + ebook.id">{{ ebook.name }}</router-link>
            </h3>
            <p class="card-desc">{{ ebook.description || '暂无简介' }}</p>
            <div class="card-foot">
              <span class="meta">
                <svg viewBox="0 0 24 24" width="14" height="14" fill="none">
                  <path d="M7 3h7l4 4v13a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z" stroke="currentColor" stroke-width="1.7" />
                </svg>
                {{ ebook.docCount }} 篇
              </span>
              <button type="button" class="remove-btn" @click="remove(ebook)">
                <svg viewBox="0 0 24 24" width="14" height="14" fill="none">
                  <path d="M5 7h14M9 7V5h6v2M8 7l.8 12h6.4L16 7" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
                </svg>
                取消收藏
              </button>
            </div>
          </div>
        </article>
      </div>

      <div v-else class="empty-card">
        <svg viewBox="0 0 24 24" width="44" height="44" fill="none">
          <path d="M12 20s-7-4.5-7-9.2A4.1 4.1 0 0 1 12 8a4.1 4.1 0 0 1 7 2.8C19 15.5 12 20 12 20Z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round" />
        </svg>
        <h3>书架还是空的</h3>
        <p>在首页点卡片右下角的小心心，就能把图鉴收进来。</p>
        <router-link to="/" class="go-btn">去首页逛逛</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import axios from 'axios';
import { message } from 'ant-design-vue';
import { Tool } from '@/utils/tool';

const ebooks = ref<any[]>([]);
const loading = ref(true);
const categorys = ref<any[]>([]);

const getImageUrl = (cover: string) => {
  if (Tool.isEmpty(cover)) return '';
  if (cover.startsWith('http')) return cover;
  return process.env.VUE_APP_SERVER + cover;
};

const getCategoryName = (id: any) => {
  const c = categorys.value.find((item: any) => String(item.id) === String(id));
  return c ? c.name : '未分类';
};

const loadFavorites = () => {
  loading.value = true;
  axios.get('/favorite/list').then((resp) => {
    if (resp.data.success) {
      ebooks.value = resp.data.content || [];
    } else {
      message.error('获取收藏失败：' + resp.data.message);
    }
  }).catch(() => {
    message.error('获取收藏失败，请检查后端服务');
  }).finally(() => {
    loading.value = false;
  });
};

const remove = (ebook: any) => {
  axios.post('/favorite/toggle', { ebookId: ebook.id }).then((resp) => {
    if (resp.data.success) {
      ebooks.value = ebooks.value.filter((item: any) => String(item.id) !== String(ebook.id));
      message.info(`已取消收藏《${ebook.name}》`);
    } else {
      message.warning(resp.data.message || '操作失败');
    }
  }).catch(() => {
    message.error('操作失败，请稍后重试');
  });
};

onMounted(() => {
  loadFavorites();
  axios.get('/category/all').then((resp) => {
    if (resp.data.success) {
      categorys.value = resp.data.content || [];
    }
  }).catch(() => undefined);
});
</script>

<style scoped>
.fav-page {
  min-height: calc(100vh - 260px);
  padding: 30px 0 56px;
  background: #f7fcfd;
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  flex-wrap: wrap;
  margin-bottom: 22px;
}

.page-title {
  margin: 6px 0 6px;
  font-size: 28px;
  letter-spacing: -0.5px;
  color: #10384c;
}

.page-sub {
  margin: 0;
  color: #6b8b9b;
  font-size: 14px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 999px;
  font-size: 13px;
  color: #247d93;
  background: #fff;
  border: 1px solid #e3f1f7;
}

.back-link:hover {
  border-color: #bfeaf1;
  color: #0f7f96;
}

.fav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(232px, 1fr));
  gap: 18px;
}

.fav-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-radius: 16px;
  background: #fff;
  border: 1px solid #e8f3f8;
  box-shadow: 0 12px 26px -24px rgba(9, 63, 84, 0.75);
  animation: rise 0.4s ease both;
  transition: transform 0.24s ease, box-shadow 0.24s ease;
}

.fav-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 20px 34px -24px rgba(9, 63, 84, 0.6);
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
  background: rgba(255, 255, 255, 0.9);
}

.card-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 13px 14px 12px;
  flex: 1;
}

.card-name {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: #113c50;
}

.card-desc {
  margin: 0;
  font-size: 12.5px;
  line-height: 1.6;
  color: #7b9aa9;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
  padding-top: 10px;
  border-top: 1px dashed #e5f1f7;
}

.meta {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #8aa8b6;
}

.remove-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border: none;
  border-radius: 8px;
  font-size: 12px;
  color: #a47b86;
  background: #fdf3f5;
  cursor: pointer;
}

.remove-btn:hover {
  color: #d8455f;
  background: #fde8ec;
}

.empty-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 56px 24px;
  border-radius: 18px;
  background: #fff;
  border: 1px solid #e8f3f8;
  color: #a3c4d2;
  text-align: center;
}

.empty-card h3 {
  margin: 0;
  font-size: 17px;
  color: #2c586c;
}

.empty-card p {
  margin: 0;
  font-size: 13.5px;
  color: #7b9aa9;
}

.go-btn {
  margin-top: 6px;
  padding: 9px 20px;
  border-radius: 999px;
  font-size: 13px;
  color: #fff;
  background: linear-gradient(120deg, #2bb4d4, #2fc6a8);
}

.skeleton-cover {
  aspect-ratio: 16 / 10;
  background: linear-gradient(90deg, #eef7fb 25%, #f7fcfe 37%, #eef7fb 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;
}

.skeleton-line {
  height: 10px;
  margin: 12px 14px 0;
  border-radius: 6px;
  background: #eef7fb;
}

.skeleton-line.w70 { width: 70%; }
.skeleton-line.w40 { width: 40%; margin-bottom: 14px; }

@keyframes shimmer {
  0% { background-position: 100% 50%; }
  100% { background-position: 0 50%; }
}

@keyframes rise {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 720px) {
  .fav-grid { grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 12px; }
  .page-title { font-size: 23px; }
}
</style>
