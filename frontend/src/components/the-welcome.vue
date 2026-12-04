<template>
  <section class="welcome fade-up">
    <header class="welcome-head">
      <div>
        <p class="kicker">DASHBOARD</p>
        <h2>数据概览</h2>
        <p class="welcome-sub">阅读与点赞数据来自每日快照，最近一次同步 {{ updatedAt || '--' }}</p>
      </div>
      <div class="live">
        <span class="live-dot"></span> 数据已同步
      </div>
    </header>

    <!-- KPI -->
    <div class="kpi-grid">
      <article class="kpi">
        <div class="kpi-top">
          <span class="kpi-label">总阅读量</span>
          <span class="kpi-icon sky">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none">
              <path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12Z" stroke="currentColor" stroke-width="1.8" />
              <circle cx="12" cy="12" r="2.6" stroke="currentColor" stroke-width="1.8" />
            </svg>
          </span>
        </div>
        <div class="kpi-num">{{ formatNum(todayData.viewCount) }}</div>
        <div class="kpi-foot">
          <span class="delta" :class="viewDeltaClass">
            {{ viewDelta >= 0 ? '▲' : '▼' }} {{ Math.abs(viewDelta) }}
          </span>
          <span class="kpi-hint">较前一日阅读增量</span>
        </div>
      </article>

      <article class="kpi">
        <div class="kpi-top">
          <span class="kpi-label">总点赞量</span>
          <span class="kpi-icon teal">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none">
              <path d="M7 11v9H4v-9h3Zm0 0 4.2-7.4a1.4 1.4 0 0 1 2.5 1.1L12.9 9h5a1.6 1.6 0 0 1 1.6 1.9l-1.2 7A2 2 0 0 1 16.3 20H7" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" />
            </svg>
          </span>
        </div>
        <div class="kpi-num">{{ formatNum(todayData.voteCount) }}</div>
        <div class="kpi-foot">
          <span class="delta" :class="voteDeltaClass">
            {{ voteDelta >= 0 ? '▲' : '▼' }} {{ Math.abs(voteDelta) }}
          </span>
          <span class="kpi-hint">较前一日点赞增量</span>
        </div>
      </article>

      <article class="kpi">
        <div class="kpi-top">
          <span class="kpi-label">今日阅读</span>
          <span class="kpi-icon amber">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none">
              <path d="M12 3v3M12 18v3M3 12h3M18 12h3M5.6 5.6l2.1 2.1M16.3 16.3l2.1 2.1M18.4 5.6l-2.1 2.1M7.7 16.3l-2.1 2.1" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" />
              <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="1.8" />
            </svg>
          </span>
        </div>
        <div class="kpi-num">{{ formatNum(todayData.viewIncrease) }}</div>
        <div class="kpi-foot">
          <span class="kpi-hint">今日截至当前的阅读增长</span>
        </div>
      </article>

      <article class="kpi">
        <div class="kpi-top">
          <span class="kpi-label">点赞率</span>
          <span class="kpi-icon rose">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none">
              <path d="M12 20s-7-4.3-7-9.2A3.8 3.8 0 0 1 12 8a3.8 3.8 0 0 1 7 2.8C19 15.7 12 20 12 20Z" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" />
            </svg>
          </span>
        </div>
        <div class="kpi-num">{{ rateText }}</div>
        <div class="kpi-foot">
          <span class="kpi-hint">点赞数 / 阅读数</span>
        </div>
      </article>
    </div>

    <!-- 预计今日 -->
    <div class="forecast card">
      <div class="forecast-left">
        <div class="forecast-label">预计今日阅读数</div>
        <div class="forecast-num">{{ formatNum(todayViewIncrease) }}</div>
      </div>
      <div class="forecast-bar">
        <div class="bar-track">
          <div class="bar-fill" :style="{ width: progressWidth }"></div>
        </div>
        <div class="bar-meta">
          <span>今日已完成 {{ progressPercent }}%</span>
          <span :class="['rate-pill', rate >= 0 ? 'up' : 'down']">
            {{ rate >= 0 ? '+' : '-' }}{{ todayViewIncreaseRateAbs }}% 环比昨日
          </span>
        </div>
      </div>
      <div class="forecast-note">
        按一天 {{ 24 }} 小时推进比例估算，仅供参考。
      </div>
    </div>

    <!-- 趋势 -->
    <div class="card chart-card">
      <div class="chart-head">
        <div>
          <h3>近 30 天阅读与点赞趋势</h3>
          <p>每日增量，数据取自 ebook_snapshot</p>
        </div>
        <div class="legend">
          <span><i class="dot sky"></i>阅读增量</span>
          <span><i class="dot teal"></i>点赞增量</span>
        </div>
      </div>
      <div v-show="hasTrend" ref="chartRef" class="chart"></div>
      <div v-if="!hasTrend" class="chart-empty">
        <svg viewBox="0 0 24 24" width="38" height="38" fill="none">
          <path d="M4 19V5m0 14h16" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" />
          <path d="m7 15 3.5-4 3 2.5L18 8" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <p>暂无趋势数据，快照任务运行后自动生成</p>
      </div>
    </div>
  </section>
</template>

<script lang="ts" setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue';
import axios from 'axios';
import * as echarts from 'echarts';

const chartRef = ref<HTMLDivElement | null>(null);
let chart: echarts.ECharts | null = null;

const emptyRow = () => ({
  date: '', viewCount: 0, voteCount: 0, viewIncrease: 0, voteIncrease: 0
});

const todayData = ref<any>(emptyRow());
const yesterdayData = ref<any>(emptyRow());
const trendData = ref<any[]>([]);
const updatedAt = ref('');

const hasTrend = computed(() => trendData.value.length > 0);

const viewDelta = computed(() => Number(todayData.value.viewIncrease || 0));
const voteDelta = computed(() => Number(todayData.value.voteIncrease || 0));
const viewDeltaClass = computed(() => (viewDelta.value >= 0 ? 'up' : 'down'));
const voteDeltaClass = computed(() => (voteDelta.value >= 0 ? 'up' : 'down'));

// 点赞率：分母为 0 时兜底，避免出现 NaN
const rateText = computed(() => {
  const views = Number(todayData.value.viewCount || 0);
  const votes = Number(todayData.value.voteCount || 0);
  if (!views) return '0%';
  return ((votes / views) * 100).toFixed(1) + '%';
});

const rate = computed(() => {
  const y = Number(yesterdayData.value.viewIncrease || 0);
  const t = Number(todayViewIncrease.value || 0);
  if (y === 0) return t > 0 ? 100 : 0;
  return Number((((t - y) / y) * 100).toFixed(1));
});

const todayViewIncreaseRateAbs = computed(() => Math.abs(rate.value).toFixed(1));

const nowRatio = () => {
  const d = new Date();
  return (d.getHours() * 60 + d.getMinutes()) / 1440;
};

const todayViewIncrease = computed(() => {
  const y = Number(yesterdayData.value.viewIncrease || 0);
  const r = nowRatio();
  if (r <= 0) return 0;
  return Math.round(y / r);
});

const progressPercent = computed(() => {
  const estimate = Number(todayViewIncrease.value || 0);
  if (!estimate) return 0;
  return Math.min(100, Math.round((viewDelta.value / estimate) * 100));
});

const progressWidth = computed(() => progressPercent.value + '%');

const formatNum = (n: any) => {
  const v = Number(n || 0);
  return v >= 10000 ? (v / 10000).toFixed(1) + 'w' : String(v);
};

const getStatistic = () => {
  axios.get('/ebookSnapshot/getStatistic').then((resp) => {
    const list = resp.data?.content || [];
    if (list.length === 1) {
      todayData.value = list[0];
      yesterdayData.value = emptyRow();
    } else if (list.length >= 2) {
      yesterdayData.value = list[list.length - 2];
      todayData.value = list[list.length - 1];
    } else {
      todayData.value = emptyRow();
      yesterdayData.value = emptyRow();
    }
    updatedAt.value = todayData.value.date ? todayData.value.date + ' ' + nowTime() : '';
  }).catch((err) => {
    console.error('获取统计数据失败', err);
  });
};

const nowTime = () => {
  const d = new Date();
  const p = (n: number) => String(n).padStart(2, '0');
  return `${p(d.getHours())}:${p(d.getMinutes())}`;
};

const get30DayStatistic = () => {
  axios.get('/ebookSnapshot/get30Statistic').then((resp) => {
    trendData.value = resp.data?.content || [];
    nextTick(() => initTrendChart());
  }).catch((err) => {
    console.error('获取30天趋势数据失败', err);
  });
};

const initTrendChart = () => {
  if (!chartRef.value || trendData.value.length === 0) return;
  if (chart) {
    chart.dispose();
    chart = null;
  }
  chart = echarts.init(chartRef.value);

  const dates = trendData.value.map((r: any) => String(r.date).slice(5));
  const views = trendData.value.map((r: any) => Number(r.viewIncrease || 0));
  const votes = trendData.value.map((r: any) => Number(r.voteIncrease || 0));

  chart.setOption({
    grid: { left: 10, right: 16, top: 18, bottom: 6, containLabel: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(4, 18, 31, 0.9)',
      borderWidth: 0,
      textStyle: { color: '#eaf9ff', fontSize: 12 },
      axisPointer: { type: 'line', lineStyle: { color: 'rgba(14,165,233,0.35)' } }
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLine: { lineStyle: { color: '#e3edf6' } },
      axisTick: { show: false },
      axisLabel: { color: '#7c93a6', fontSize: 11, interval: Math.max(0, Math.floor(dates.length / 8)) }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#eef4f9', type: 'dashed' } },
      axisLabel: { color: '#7c93a6', fontSize: 11 }
    },
    series: [
      {
        name: '阅读增量',
        type: 'line',
        smooth: 0.35,
        symbol: 'circle',
        symbolSize: 5,
        showSymbol: false,
        data: views,
        lineStyle: { width: 2.6, color: '#0ea5e9' },
        itemStyle: { color: '#0ea5e9' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(14,165,233,0.26)' },
            { offset: 1, color: 'rgba(14,165,233,0.02)' }
          ])
        }
      },
      {
        name: '点赞增量',
        type: 'line',
        smooth: 0.35,
        symbol: 'circle',
        symbolSize: 5,
        showSymbol: false,
        data: votes,
        lineStyle: { width: 2.4, color: '#14b8a6' },
        itemStyle: { color: '#14b8a6' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(20,184,166,0.18)' },
            { offset: 1, color: 'rgba(20,184,166,0.01)' }
          ])
        }
      }
    ]
  });
};

const handleResize = () => chart && chart.resize();

onMounted(() => {
  getStatistic();
  get30DayStatistic();
  window.addEventListener('resize', handleResize);
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize);
  if (chart) {
    chart.dispose();
    chart = null;
  }
});
</script>

<style scoped>
.welcome { display: flex; flex-direction: column; gap: 18px; }

.welcome-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  padding: 6px 4px 0;
}

.welcome-head h2 {
  font-size: 20px;
  font-weight: 700;
  color: var(--ink-900);
  margin: 6px 0 4px;
}

.welcome-sub { margin: 0; font-size: 12.5px; color: var(--ink-500); }

.live {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 12px;
  color: #08746a;
  background: #eefdf9;
  border: 1px solid #c8f2e8;
  padding: 5px 12px;
  border-radius: 999px;
  white-space: nowrap;
}

.live-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #14b8a6;
  box-shadow: 0 0 0 3px rgba(20, 184, 166, 0.16);
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.kpi {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  padding: 16px 17px;
  box-shadow: var(--shadow-sm);
  transition: 0.25s;
}

.kpi:hover { box-shadow: var(--shadow-md); transform: translateY(-2px); }

.kpi-top { display: flex; align-items: center; justify-content: space-between; }

.kpi-label { font-size: 12.5px; color: var(--ink-500); }

.kpi-icon {
  width: 28px;
  height: 28px;
  border-radius: 9px;
  display: grid;
  place-items: center;
}

.kpi-icon.sky { background: #e8f6ff; color: #0284c7; }
.kpi-icon.teal { background: #e6fbf7; color: #08746a; }
.kpi-icon.amber { background: #fff6e6; color: #d97706; }
.kpi-icon.rose { background: #ffeeee; color: #e11d48; }

.kpi-num {
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -0.6px;
  color: var(--ink-900);
  margin: 10px 0 8px;
  font-variant-numeric: tabular-nums;
}

.kpi-foot { display: flex; align-items: center; gap: 8px; }

.delta { font-size: 12px; font-weight: 700; }
.delta.up { color: #08746a; }
.delta.down { color: #e11d48; }

.kpi-hint { font-size: 11.5px; color: var(--ink-400); }

.forecast {
  padding: 16px 18px;
  display: grid;
  grid-template-columns: 150px 1fr;
  grid-template-areas: "left bar" "left note";
  column-gap: 26px;
  row-gap: 6px;
  align-items: center;
}

.forecast-left { grid-area: left; }

.forecast-label { font-size: 12px; color: var(--ink-500); }

.forecast-num {
  font-size: 22px;
  font-weight: 800;
  color: var(--ink-900);
  margin-top: 2px;
  font-variant-numeric: tabular-nums;
}

.forecast-bar { grid-area: bar; }

.bar-track {
  height: 8px;
  border-radius: 999px;
  background: #eef4f9;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 999px;
  background: var(--grad-ocean);
  transition: width 0.8s cubic-bezier(0.2, 0.7, 0.3, 1);
}

.bar-meta {
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: var(--ink-500);
}

.rate-pill { padding: 2px 9px; border-radius: 999px; font-weight: 600; font-size: 11.5px; }
.rate-pill.up { background: #e9fbf5; color: #08746a; }
.rate-pill.down { background: #ffeef0; color: #e11d48; }

.forecast-note { grid-area: note; font-size: 11.5px; color: var(--ink-400); }

.chart-card { padding: 18px 18px 10px; }

.chart-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.chart-head h3 { margin: 0; font-size: 15px; font-weight: 700; color: var(--ink-900); }

.chart-head p { margin: 4px 0 0; font-size: 12px; color: var(--ink-400); }

.legend { display: flex; gap: 16px; font-size: 12px; color: var(--ink-500); }

.legend span { display: inline-flex; align-items: center; gap: 6px; }

.dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; }
.dot.sky { background: #0ea5e9; }
.dot.teal { background: #14b8a6; }

.chart { width: 100%; height: 300px; }

.chart-empty {
  height: 220px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #a9c1d3;
}

.chart-empty p { margin: 0; font-size: 13px; }

@media (max-width: 1080px) {
  .kpi-grid { grid-template-columns: 1fr 1fr; }
}

@media (max-width: 720px) {
  .forecast { grid-template-columns: 1fr; grid-template-areas: "left" "bar" "note"; row-gap: 12px; }
  .welcome-head { flex-direction: column; align-items: flex-start; }
}
</style>

