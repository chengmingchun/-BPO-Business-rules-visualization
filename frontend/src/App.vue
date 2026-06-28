<script setup>
import { computed, onMounted, ref } from 'vue'

const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080/api'

const activeTab = ref('visualization')
const loading = ref(false)
const importResult = ref(null)
const summaries = ref([])
const trend = ref([])
const issues = ref([])
const preview = ref([])
const error = ref('')

const tabs = [
  { key: 'visualization', label: '指标可视化' },
  { key: 'checks', label: '配置检查项' }
]

const issueStats = computed(() => {
  const grouped = { ERROR: 0, WARN: 0 }
  for (const issue of issues.value) {
    grouped[issue.severity] = (grouped[issue.severity] || 0) + 1
  }
  return grouped
})

const maxSummary = computed(() => {
  return Math.max(1, ...summaries.value.map((item) => Number(item.avgValue || 0)))
})

const groupedTrend = computed(() => {
  const buckets = new Map()
  for (const row of trend.value) {
    const key = `${row.neId}-${row.counterName}`
    if (!buckets.has(key)) {
      buckets.set(key, { key, neId: row.neId, counterName: row.counterName, points: [] })
    }
    buckets.get(key).points.push(row)
  }
  return [...buckets.values()]
})

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, options)
  if (!response.ok) {
    throw new Error(`${response.status} ${response.statusText}`)
  }
  return response.json()
}

async function refreshAll() {
  loading.value = true
  error.value = ''
  try {
    const [nextSummaries, nextTrend, nextIssues, nextPreview] = await Promise.all([
      request('/metrics/summary'),
      request('/metrics/trend'),
      request('/checks'),
      request('/config/preview')
    ])
    summaries.value = nextSummaries
    trend.value = nextTrend
    issues.value = nextIssues
    preview.value = nextPreview
  } catch (err) {
    error.value = `加载失败: ${err.message}`
  } finally {
    loading.value = false
  }
}

async function importDemo() {
  loading.value = true
  error.value = ''
  try {
    importResult.value = await request('/demo/import', { method: 'POST' })
    await refreshAll()
  } catch (err) {
    error.value = `导入失败: ${err.message}`
    loading.value = false
  }
}

function formatNumber(value) {
  return Number(value || 0).toLocaleString('zh-CN', { maximumFractionDigits: 2 })
}

function shortTime(value) {
  if (!value) return '-'
  return value.replace('T', ' ').slice(5, 16)
}

onMounted(async () => {
  await importDemo()
})
</script>

<template>
  <main class="shell">
    <header class="topbar">
      <div>
        <p class="eyebrow">BPO Business Rules Visualization</p>
        <h1>网元规则解析与指标可视化技术穿刺</h1>
      </div>
      <button class="primary-action" :disabled="loading" @click="importDemo">
        {{ loading ? '处理中...' : '重新导入样例' }}
      </button>
    </header>

    <section class="status-grid">
      <article class="stat">
        <span>解析网元</span>
        <strong>{{ importResult?.parsedElements ?? preview.length }}</strong>
      </article>
      <article class="stat">
        <span>入库指标</span>
        <strong>{{ importResult?.persistedMetrics ?? trend.length }}</strong>
      </article>
      <article class="stat danger">
        <span>错误</span>
        <strong>{{ issueStats.ERROR }}</strong>
      </article>
      <article class="stat warn">
        <span>警告</span>
        <strong>{{ issueStats.WARN }}</strong>
      </article>
    </section>

    <p v-if="error" class="error-line">{{ error }}</p>

    <nav class="tabs" aria-label="页面切换">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        :class="{ active: activeTab === tab.key }"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </nav>

    <section v-if="activeTab === 'visualization'" class="content-grid visualization">
      <div class="panel wide">
        <div class="panel-title">
          <h2>分类指标均值</h2>
          <span>{{ summaries.length }} 组</span>
        </div>
        <div class="bars">
          <div v-for="item in summaries" :key="`${item.counterName}-${item.category}`" class="bar-row">
            <div class="bar-label">
              <strong>{{ item.counterName }}</strong>
              <span>{{ item.category }}</span>
            </div>
            <div class="bar-track">
              <div class="bar-fill" :style="{ width: `${(Number(item.avgValue) / maxSummary) * 100}%` }"></div>
            </div>
            <div class="bar-value">{{ formatNumber(item.avgValue) }}</div>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-title">
          <h2>话单趋势</h2>
          <span>{{ trend.length }} 条</span>
        </div>
        <div class="trend-list">
          <div v-for="series in groupedTrend" :key="series.key" class="trend-row">
            <div class="trend-meta">
              <strong>{{ series.neId }}</strong>
              <span>{{ series.counterName }}</span>
            </div>
            <div class="sparkline">
              <span
                v-for="point in series.points"
                :key="`${point.cdrTime}-${point.counterValue}`"
                :style="{ height: `${18 + Math.min(52, Number(point.counterValue) / maxSummary * 60)}px` }"
                :title="`${shortTime(point.cdrTime)} ${formatNumber(point.counterValue)}`"
              ></span>
            </div>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-title">
          <h2>解析预览</h2>
          <span>{{ preview.length }} 个网元</span>
        </div>
        <div class="preview-list">
          <div v-for="item in preview" :key="`${item.neId}-${item.lineNumber}`" class="preview-item">
            <strong>{{ item.neId || '未命名网元' }}</strong>
            <span>{{ item.vendor }} / {{ item.elementType }} / {{ item.category }}</span>
            <small>{{ item.counters.join(', ') }}</small>
          </div>
        </div>
      </div>
    </section>

    <section v-else class="panel checks-panel">
      <div class="panel-title">
        <h2>五项规则检查结果</h2>
        <span>{{ issues.length }} 条问题</span>
      </div>
      <table>
        <thead>
          <tr>
            <th>级别</th>
            <th>检查项</th>
            <th>网元</th>
            <th>行号</th>
            <th>字段</th>
            <th>问题描述</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="issue in issues" :key="`${issue.checkCode}-${issue.neId}-${issue.lineNumber}-${issue.fieldName}`">
            <td><span class="badge" :class="issue.severity.toLowerCase()">{{ issue.severity }}</span></td>
            <td>{{ issue.checkCode }}</td>
            <td>{{ issue.neId || '-' }}</td>
            <td>{{ issue.lineNumber }}</td>
            <td>{{ issue.fieldName }}</td>
            <td>{{ issue.message }}</td>
          </tr>
        </tbody>
      </table>
    </section>
  </main>
</template>
