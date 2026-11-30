<template>
  <div class="container company-page">
    <div class="section-head" style="padding-top: 32px">
      <h2>公司实力</h2>
      <span class="en">COMPANY</span>
    </div>
    <p class="company-intro">
      从技术研发、智能制造到产业链协同，持续沉淀长期竞争力。
    </p>

    <div class="company-stats" v-if="!loading">
      <div class="stat">
        <strong>{{ data.achievements.length }}</strong>
        <span>项历年成就</span>
      </div>
      <div class="stat">
        <strong>{{ data.upstream.length + data.downstream.length }}</strong>
        <span>家产业链伙伴</span>
      </div>
      <div class="stat">
        <strong>{{ data.innovations.length }}</strong>
        <span>项产品创新</span>
      </div>
    </div>

    <div v-if="error" class="empty">{{ error }}</div>
    <div v-else-if="loading" class="empty">加载中…</div>

    <template v-else>
      <section class="company-section">
        <div class="company-section-head">
          <h3>历年成就</h3>
          <span>ACHIEVEMENTS</span>
        </div>
        <div v-if="data.achievements.length" class="timeline">
          <div v-for="(item, index) in data.achievements" :key="'a' + item.itemId" class="timeline-item">
            <div class="timeline-year">{{ item.year || '' }}</div>
            <div class="timeline-axis">
              <span class="timeline-dot" :class="{ first: index === 0 }"></span>
            </div>
            <div class="timeline-body">
              <h4>{{ item.title }}</h4>
              <p v-if="item.subtitle" class="timeline-sub">{{ item.subtitle }}</p>
              <p v-if="item.description" class="timeline-desc">{{ item.description }}</p>
              <img v-if="item.image" :src="resolveImageUrl(item.image)" :alt="item.title" @error="onImgError" />
            </div>
          </div>
        </div>
        <div v-else class="empty">暂无成就内容</div>
      </section>

      <section class="company-section">
        <div class="company-section-head">
          <h3>上下游供应商</h3>
          <span>SUPPLY CHAIN</span>
        </div>

        <div class="partner-group">
          <div class="partner-group-head"><h4>上游伙伴</h4><span>UPSTREAM</span></div>
          <div v-if="data.upstream.length" class="partner-grid">
            <a v-for="item in data.upstream" :key="'u' + item.itemId" class="partner-card"
               :href="item.linkUrl || 'javascript:void(0)'" :target="item.linkUrl ? '_blank' : null"
               :rel="item.linkUrl ? 'noopener' : null">
              <div class="partner-logo">
                <img v-if="item.image" :src="resolveImageUrl(item.image)" :alt="item.title" @error="onImgError" />
                <span v-else>{{ initial(item.title) }}</span>
              </div>
              <div class="partner-info">
                <h5>{{ item.title }}</h5>
                <p v-if="item.subtitle">{{ item.subtitle }}</p>
                <p v-if="item.description" class="partner-desc">{{ item.description }}</p>
              </div>
            </a>
          </div>
          <div v-else class="empty">暂无上游伙伴</div>
        </div>

        <div class="partner-group">
          <div class="partner-group-head"><h4>下游伙伴</h4><span>DOWNSTREAM</span></div>
          <div v-if="data.downstream.length" class="partner-grid">
            <a v-for="item in data.downstream" :key="'d' + item.itemId" class="partner-card"
               :href="item.linkUrl || 'javascript:void(0)'" :target="item.linkUrl ? '_blank' : null"
               :rel="item.linkUrl ? 'noopener' : null">
              <div class="partner-logo">
                <img v-if="item.image" :src="resolveImageUrl(item.image)" :alt="item.title" @error="onImgError" />
                <span v-else>{{ initial(item.title) }}</span>
              </div>
              <div class="partner-info">
                <h5>{{ item.title }}</h5>
                <p v-if="item.subtitle">{{ item.subtitle }}</p>
                <p v-if="item.description" class="partner-desc">{{ item.description }}</p>
              </div>
            </a>
          </div>
          <div v-else class="empty">暂无下游伙伴</div>
        </div>
      </section>

      <section class="company-section">
        <div class="company-section-head">
          <h3>产品创新</h3>
          <span>INNOVATION</span>
        </div>
        <div v-if="data.innovations.length" class="innovation-grid">
          <article v-for="item in data.innovations" :key="'i' + item.itemId" class="innovation-card">
            <div class="innovation-cover">
              <img v-if="item.image" :src="resolveImageUrl(item.image)" :alt="item.title" @error="onImgError" />
              <span v-else class="innovation-placeholder">{{ item.year || '创新' }}</span>
            </div>
            <div class="innovation-body">
              <div class="innovation-meta">
                <span v-if="item.year" class="innovation-year">{{ item.year }}</span>
                <span v-if="item.subtitle" class="innovation-sub">{{ item.subtitle }}</span>
              </div>
              <h4>{{ item.title }}</h4>
              <p v-if="item.description">{{ item.description }}</p>
            </div>
          </article>
        </div>
        <div v-else class="empty">暂无创新内容</div>
      </section>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getCompany } from '@/api/site'
import { onImgError, resolveImageUrl } from '@/utils/image'
import { setSeo } from '@/utils/seo'

const data = ref({
  achievements: [],
  upstream: [],
  downstream: [],
  innovations: []
})
const loading = ref(true)
const error = ref('')

function load() {
  loading.value = true
  error.value = ''
  getCompany().then(result => {
    data.value = {
      achievements: (result && result.achievements) || [],
      upstream: (result && result.upstream) || [],
      downstream: (result && result.downstream) || [],
      innovations: (result && result.innovations) || []
    }
  }).catch(err => {
    error.value = err.message || '公司展示加载失败'
  }).finally(() => {
    loading.value = false
  })
}

function initial(name) {
  return name ? String(name).slice(0, 1) : '企'
}

onMounted(() => {
  load()
  setSeo({
    title: '公司实力 - ' + (import.meta.env.VITE_SITE_NAME || 'site'),
    description: '历年成就、上下游供应商与产品创新，了解公司的长期竞争力。'
  })
})
</script>

