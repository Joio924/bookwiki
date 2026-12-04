<template>
  <div class="about">
    <section class="about-hero">
      <div class="container">
        <p class="kicker">ABOUT THE PROJECT</p>
        <h1>把海洋生物知识<br />整理成一本随时能翻的图鉴</h1>
        <p class="lead">
          海洋生物图鉴与知识库是一个面向海洋科普场景的内容管理与阅读系统：
          后台按「电子书 → 文档目录 → 富文本正文」三层组织资料，
          前台以分类导航、卡片陈列和阅读页的形式呈现给读者，
          阅读量、点赞量与每日趋势都会沉淀为可回溯的数据。
        </p>
      </div>
    </section>

    <div class="container">
      <div class="stats-strip">
        <div><b>3</b><span>内容层级</span></div>
        <div><b>6</b><span>业务表</span></div>
        <div><b>30+</b><span>REST 接口</span></div>
        <div><b>30</b><span>天趋势留存</span></div>
      </div>

      <section class="block">
        <div class="block-head">
          <h2>系统做了什么</h2>
          <p>四个能力，覆盖从内容生产到数据回看的完整闭环。</p>
        </div>
        <div class="feature-grid">
          <article v-for="f in features" :key="f.title" class="card feature">
            <div class="feature-icon" v-html="f.icon"></div>
            <h3>{{ f.title }}</h3>
            <p>{{ f.desc }}</p>
          </article>
        </div>
      </section>

      <section class="block">
        <div class="block-head">
          <h2>技术实现</h2>
          <p>前后端分离，缓存、消息队列与实时推送各司其职。</p>
        </div>
        <div class="stack-grid">
          <div class="card stack-card">
            <h4>后端</h4>
            <ul>
              <li><span>框架</span>Spring Boot 2.6.8</li>
              <li><span>持久层</span>MyBatis-Plus</li>
              <li><span>缓存</span>Redis（Token / 点赞去重）</li>
              <li><span>消息</span>RocketMQ（点赞通知）</li>
              <li><span>实时</span>WebSocket 推送</li>
            </ul>
          </div>
          <div class="card stack-card">
            <h4>前端</h4>
            <ul>
              <li><span>框架</span>Vue 3 + TypeScript</li>
              <li><span>UI</span>Ant Design Vue</li>
              <li><span>图表</span>ECharts</li>
              <li><span>编辑器</span>wangEditor 5</li>
              <li><span>状态</span>Vuex + Axios 拦截器</li>
            </ul>
          </div>
          <div class="card stack-card">
            <h4>数据</h4>
            <ul>
              <li><span>主库</span>MySQL 8.0</li>
              <li><span>快照</span>每日汇总表</li>
              <li><span>存储</span>本地静态资源映射</li>
              <li><span>检索</span>按名称 / 分类筛选</li>
              <li><span>统计</span>增量与环比计算</li>
            </ul>
          </div>
        </div>
      </section>

      <section class="block">
        <div class="block-head">
          <h2>一次阅读经历了什么</h2>
          <p>从点击到收到点赞通知，链路与踩过的坑都在这里。</p>
        </div>
        <ol class="timeline">
          <li v-for="(step, index) in steps" :key="index">
            <span class="step-no">{{ String(index + 1).padStart(2, '0') }}</span>
            <div class="step-body">
              <h4>{{ step.title }}</h4>
              <p>{{ step.desc }}</p>
            </div>
          </li>
        </ol>
      </section>

      <section class="block closing">
        <div class="card closing-card">
          <div>
            <h2>把资料读薄，也把系统做厚</h2>
            <p>
              这个项目最初来自一次实习实训：先跑通功能，再补齐缓存、消息与推送，
              最后回头处理统计口径与资源映射这些「看起来不像功能」的问题。
              现在它被重新做了一遍界面，希望打开它的第一眼就能感受到海的那一层蓝。
            </p>
          </div>
          <router-link to="/" class="closing-btn">回到知识首页</router-link>
        </div>
      </section>
    </div>
  </div>
</template>

<script lang="ts" setup>
const features = [
  {
    title: '分类导航',
    desc: '两级分类描述海洋生物的类群，父节点存 parent 字段，前端递归组装成树，左侧导航与筛选共用同一份数据。',
    icon: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none"><path d="M4 6h6v6H4zM14 6h6v6h-6zM4 16h6v4H4zM14 16h6v4h-6z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round"/></svg>`
  },
  {
    title: '图鉴卡片',
    desc: '每本电子书有封面、简介与文档数量，卡片按分类聚合，支持按名称搜索与点击进入阅读页。',
    icon: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none"><path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H11v16H5.5A1.5 1.5 0 0 1 4 18.5v-13Z" stroke="currentColor" stroke-width="1.7"/><path d="M20 5.5A1.5 1.5 0 0 0 18.5 4H13v16h5.5a1.5 1.5 0 0 0 1.5-1.5v-13Z" stroke="currentColor" stroke-width="1.7"/></svg>`
  },
  {
    title: '富文本文档',
    desc: '文档目录同样是一棵树，正文由 wangEditor 编辑，图片经后端上传后落成本地静态资源路径。',
    icon: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none"><path d="M7 3h7l4 4v13a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z" stroke="currentColor" stroke-width="1.7"/><path d="M8.5 13h7M8.5 16.5h4" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/></svg>`
  },
  {
    title: '数据看板',
    desc: '定时任务每分钟生成当日快照，首页据此计算阅读增量、点赞率与环比，并绘制近 30 天趋势。',
    icon: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none"><path d="M4 19V5m0 14h16" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/><path d="m7 15 3.5-4 3 2.5L18 8" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>`
  }
];

const steps = [
  { title: '打开首页，加载分类树', desc: 'GET /category/all 返回扁平分类，前端用 array2Tree 组装两级菜单。' },
  { title: '点击分类，查询电子书', desc: 'GET /ebook/list 带上 category2Id 与分页参数，服务端按名称与分类组合筛选。' },
  { title: '进入阅读页，目录与正文分开加载', desc: '先取 /doc/all/{ebookId} 构建目录树，再按选中节点取 /content/findContent/{id} 渲染 HTML。' },
  { title: '点赞，Redis 去重 + MQ 解耦', desc: '同 IP 24 小时内只能赞一次，成功后再发一条 VOTE_TOPIC 消息，由消费者推给 WebSocket。' },
  { title: '回到首页，看到新的趋势', desc: '定时任务把 ebook 表累计值写入快照表，前端用相邻两天的差值算增量与环比。' }
];
</script>

<style scoped>
.about { padding-bottom: 50px; }

.about-hero {
  padding: 58px 0 92px;
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(760px 300px at 88% 0%, #e6f8f4 0%, transparent 62%),
    radial-gradient(680px 280px at 0% 20%, #e8f6fe 0%, transparent 64%),
    linear-gradient(168deg, #fbfeff 0%, #f2fbfd 55%, #effaf6 100%);
  border-bottom: 1px solid rgba(226, 240, 246, 0.9);
}

.about-hero::after {
  content: "";
  position: absolute;
  width: 460px;
  height: 460px;
  right: -120px;
  top: -220px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(47, 198, 168, 0.16), transparent 66%);
}

.about-hero h1 {
  font-size: 38px;
  line-height: 1.3;
  font-weight: 800;
  letter-spacing: -0.6px;
  margin: 14px 0 18px;
  color: #0f3346;
}

.lead {
  max-width: 700px;
  font-size: 15px;
  line-height: 1.95;
  color: #61808f;
}

.stats-strip {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  margin-top: -46px;
  position: relative;
  z-index: 2;
  overflow: hidden;
}

.stats-strip > div {
  padding: 20px 18px;
  text-align: center;
  border-right: 1px solid var(--line);
}

.stats-strip > div:last-child { border-right: none; }

.stats-strip b {
  display: block;
  font-size: 24px;
  font-weight: 800;
  color: var(--ocean-600);
  letter-spacing: -0.5px;
}

.stats-strip span { font-size: 12px; color: var(--ink-400); }

.block { margin-top: 52px; }

.block-head { margin-bottom: 20px; }

.block-head h2 { font-size: 22px; font-weight: 800; color: var(--ink-900); margin: 0 0 6px; letter-spacing: -0.3px; }

.block-head p { margin: 0; font-size: 13.5px; color: var(--ink-500); }

.feature-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.feature { padding: 20px 18px; }

.feature-icon {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  background: linear-gradient(140deg, #e8f6ff, #e9fbf6);
  color: var(--ocean-600);
  margin-bottom: 14px;
}

.feature h3 { margin: 0 0 8px; font-size: 14.5px; font-weight: 700; color: var(--ink-900); }

.feature p { margin: 0; font-size: 12.5px; line-height: 1.85; color: var(--ink-500); }

.stack-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }

.stack-card { padding: 20px; }

.stack-card h4 {
  margin: 0 0 14px;
  font-size: 13px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: var(--ink-400);
}

.stack-card ul { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: 11px; }

.stack-card li {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: var(--ink-700);
  padding-bottom: 11px;
  border-bottom: 1px dashed #edf4f9;
}

.stack-card li:last-child { border-bottom: none; padding-bottom: 0; }

.stack-card li span {
  width: 46px;
  flex: none;
  font-size: 11.5px;
  color: var(--ink-400);
  padding-top: 1px;
}

.timeline { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; }

.timeline li {
  display: flex;
  gap: 18px;
  padding: 16px 0;
  border-bottom: 1px dashed #e8f1f8;
}

.timeline li:last-child { border-bottom: none; }

.step-no {
  font-size: 12px;
  font-weight: 800;
  /* 小号数字压在浅底上，用深一档的青蓝保证对比度 */
  color: #0a6f8b;
  background: #eaf6fd;
  border-radius: 8px;
  width: 32px;
  height: 26px;
  display: grid;
  place-items: center;
  flex: none;
  font-variant-numeric: tabular-nums;
}

.step-body h4 { margin: 0 0 4px; font-size: 14px; color: var(--ink-900); font-weight: 600; }

.step-body p { margin: 0; font-size: 13px; line-height: 1.8; color: var(--ink-500); }

.closing {
  padding-top: 4px;
  padding-bottom: 8px;
}

/* 整页是浅色，结尾用一块深色卡片收口：对比强、像一个"句号"。
   深底上的文字统一用浅色，避免出现"深底 + 深字"看不清的组合。 */
.closing-card {
  position: relative;
  overflow: hidden;
  padding: 34px 36px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
  border: 0;
  border-radius: 22px;
  background: linear-gradient(120deg, #0a3244 0%, #0f4c5f 55%, #126a6d 100%);
  box-shadow: 0 30px 60px -34px rgba(6, 49, 66, 0.65);
  color: #eaf7fb;
}

/* 右上角两团光，呼应首页的气泡 */
.closing-card::before,
.closing-card::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.closing-card::before {
  width: 260px;
  height: 260px;
  right: -60px;
  top: -120px;
  background: radial-gradient(circle at 50% 50%, rgba(84, 214, 214, 0.34), transparent 70%);
}

.closing-card::after {
  width: 180px;
  height: 180px;
  left: -50px;
  bottom: -90px;
  background: radial-gradient(circle at 50% 50%, rgba(94, 173, 255, 0.28), transparent 70%);
}

.closing-card > div {
  position: relative;
  z-index: 1;
}

.closing-card h2 {
  margin: 0 0 8px;
  font-size: 19px;
  font-weight: 800;
  color: #ffffff;
  letter-spacing: -0.2px;
}

.closing-card p {
  margin: 0;
  font-size: 13px;
  line-height: 1.9;
  color: rgba(233, 247, 251, 0.82);
  max-width: 680px;
}

.closing-btn {
  position: relative;
  z-index: 1;
  flex: none;
  padding: 11px 20px;
  border-radius: 12px;
  background: #ffffff;
  color: #0b4d63;
  font-size: 13px;
  font-weight: 700;
  box-shadow: 0 14px 28px -16px rgba(0, 0, 0, 0.55);
  transition: transform 0.18s ease, background 0.18s ease;
}

.closing-btn:hover {
  color: #0b4d63;
  background: #eafaff;
  transform: translateY(-1px);
}

@media (max-width: 1000px) {
  .feature-grid { grid-template-columns: 1fr 1fr; }
  .stack-grid { grid-template-columns: 1fr; }
  .about-hero h1 { font-size: 28px; }
}

@media (max-width: 720px) {
  .stats-strip { grid-template-columns: 1fr 1fr; }
  .stats-strip > div:nth-child(2) { border-right: none; }
  .feature-grid { grid-template-columns: 1fr; }
  .closing-card { flex-direction: column; align-items: flex-start; }
}
</style>

