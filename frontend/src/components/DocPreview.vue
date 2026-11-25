<!--
  通用文档预览组件
  支持类型：
    - 图片：jpg/jpeg/png/gif/bmp/webp/svg
    - PDF：在 iframe 中预览
    - 纯文本：txt/md/csv/json/xml/log/html/sql （小于2MB）
    - Office文档（doc/docx/xls/xlsx/ppt/pptx/dwg）暂不支持在线预览，提示下载
-->
<template>
  <div class="doc-preview" v-loading="loading">
    <!-- 文档基本信息条 -->
    <div class="preview-meta">
      <el-icon :size="16"><Document /></el-icon>
      <span class="meta-name">{{ fileName || '未知文件' }}</span>
      <el-tag size="small" type="info">{{ ext.toUpperCase() || 'UNKNOWN' }}</el-tag>
      <el-tag v-if="fileSize" size="small">{{ formatSize(fileSize) }}</el-tag>
      <span class="flex-spacer"></span>
      <el-button size="small" type="success" :icon="Download" @click="$emit('download')">
        下载文件
      </el-button>
    </div>

    <!-- 预览区域 -->
    <div class="preview-body">
      <!-- 1. 图片 -->
      <div v-if="kind === 'image'" class="preview-image-wrap">
        <el-image
          :src="previewUrl"
          fit="contain"
          :preview-src-list="[previewUrl]"
          class="preview-image"
        >
          <template #error>
            <div class="placeholder">
              <el-icon :size="48" color="#c0c4cc"><Picture /></el-icon>
              <p>图片加载失败</p>
              <p class="placeholder-sub">文件路径: {{ filePath }}</p>
            </div>
          </template>
        </el-image>
      </div>

      <!-- 2. PDF -->
      <div v-else-if="kind === 'pdf'" class="preview-iframe-wrap">
        <iframe
          :src="previewUrl"
          class="preview-iframe"
          frameborder="0"
          @load="onIframeLoad"
        ></iframe>
        <div v-if="iframeError" class="placeholder">
          <el-icon :size="48" color="#c0c4cc"><DocumentRemove /></el-icon>
          <p>PDF 文件加载失败</p>
          <p class="placeholder-sub">该文件可能不存在或暂不支持在线预览，请下载查看</p>
        </div>
      </div>

      <!-- 3. 纯文本 -->
      <div v-else-if="kind === 'text'" class="preview-text-wrap">
        <pre v-if="textContent" class="preview-text">{{ textContent }}</pre>
        <div v-else class="placeholder">
          <el-icon :size="48" color="#c0c4cc"><DocumentRemove /></el-icon>
          <p>文本内容加载失败</p>
        </div>
      </div>

      <!-- 4. 不支持的类型（Office、CAD 等） -->
      <div v-else class="placeholder placeholder--center">
        <el-icon :size="64" color="#3498DB"><Document /></el-icon>
        <p class="placeholder-title">{{ unsupportedTitle }}</p>
        <p class="placeholder-sub">浏览器无法直接在线预览此类文件，请下载后查看</p>
        <el-descriptions :column="1" class="meta-desc" border size="small" v-if="metadata">
          <el-descriptions-item label="文档标题">{{ metadata.docTitle || '--' }}</el-descriptions-item>
          <el-descriptions-item label="所属工程">{{ metadata.projectName || '--' }}</el-descriptions-item>
          <el-descriptions-item label="所在流域">{{ metadata.riverBasin || '--' }}</el-descriptions-item>
          <el-descriptions-item label="文档分类">{{ metadata.categoryName || '--' }}</el-descriptions-item>
          <el-descriptions-item label="关键词">{{ metadata.keywords || '无' }}</el-descriptions-item>
          <el-descriptions-item label="描述">{{ metadata.description || '无' }}</el-descriptions-item>
          <el-descriptions-item label="上传人">{{ metadata.uploadByName || '--' }}</el-descriptions-item>
        </el-descriptions>
        <el-button class="dl-btn" type="primary" :icon="Download" @click="$emit('download')">
          下载该文件
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { Document, Download, Picture, DocumentRemove } from '@element-plus/icons-vue'

const props = defineProps({
  // 文件相对路径（如 /upload/2025/02/design_001.pdf）
  filePath: { type: String, default: '' },
  // 原始文件名
  fileName: { type: String, default: '' },
  // 文件大小（字节）
  fileSize: { type: [Number, String], default: 0 },
  // 文档ID，用于通过后端预览接口获取文件
  docId: { type: [Number, String], default: '' },
  // 文档元数据，用于不支持类型时展示
  metadata: { type: Object, default: () => null }
})

defineEmits(['download'])

const loading = ref(false)
const iframeError = ref(false)
const textContent = ref('')
const blobUrl = ref('')

const ext = computed(() => {
  const name = props.fileName || props.filePath || ''
  const idx = name.lastIndexOf('.')
  return idx >= 0 ? name.slice(idx + 1).toLowerCase() : ''
})

const kind = computed(() => {
  const e = ext.value
  if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg'].includes(e)) return 'image'
  if (e === 'pdf') return 'pdf'
  if (['txt', 'md', 'csv', 'json', 'xml', 'log', 'html', 'sql', 'yml', 'yaml'].includes(e)) return 'text'
  return 'unsupported'
})

const previewUrl = computed(() => {
  if (blobUrl.value) return blobUrl.value
  if (!props.filePath) return ''
  return props.filePath
})

const unsupportedTitle = computed(() => {
  const e = ext.value
  if (['doc', 'docx'].includes(e)) return 'Word 文档'
  if (['xls', 'xlsx'].includes(e)) return 'Excel 表格'
  if (['ppt', 'pptx'].includes(e)) return 'PowerPoint 演示文稿'
  if (e === 'dwg') return 'AutoCAD 图纸'
  if (['zip', 'rar', '7z'].includes(e)) return '压缩包'
  return e ? `${e.toUpperCase()} 文件` : '文件'
})

function formatSize(bytes) {
  const n = Number(bytes) || 0
  if (n === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  const i = Math.min(units.length - 1, Math.floor(Math.log(n) / Math.log(1024)))
  return `${(n / Math.pow(1024, i)).toFixed(2)} ${units[i]}`
}

function onIframeLoad() {
  // 同源/可访问时不触发 error 事件，简单处理：默认认为加载成功
  iframeError.value = false
}

function getAuthHeaders() {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
}

function fetchPreviewUrl() {
  return props.docId ? `/api/document/preview/${props.docId}` : props.filePath
}

async function loadPreviewBlob() {
  if (!props.docId) return
  const k = kind.value
  if (k === 'unsupported') return
  loading.value = true
  try {
    const url = fetchPreviewUrl()
    const r = await fetch(url, { headers: getAuthHeaders() })
    if (!r.ok) { loading.value = false; return }

    if (k === 'text') {
      const buf = await r.arrayBuffer()
      if (buf.byteLength > 2 * 1024 * 1024) {
        textContent.value = '【文件过大，预览已截断】\n' +
          new TextDecoder().decode(buf.slice(0, 2 * 1024 * 1024))
      } else {
        textContent.value = new TextDecoder().decode(buf)
      }
    } else {
      const blob = await r.blob()
      if (blobUrl.value) window.URL.revokeObjectURL(blobUrl.value)
      blobUrl.value = window.URL.createObjectURL(blob)
    }
  } catch (e) {
    console.warn('preview fetch error', e)
  } finally {
    loading.value = false
  }
}

async function loadText() {
  if (kind.value !== 'text') { textContent.value = ''; return }
  if (props.docId) { await loadPreviewBlob(); return }
  if (!props.filePath) { textContent.value = ''; return }
  loading.value = true
  try {
    const r = await fetch(props.filePath)
    if (!r.ok) { textContent.value = ''; return }
    const buf = await r.arrayBuffer()
    if (buf.byteLength > 2 * 1024 * 1024) {
      textContent.value = '【文件过大，预览已截断】\n' +
        new TextDecoder().decode(buf.slice(0, 2 * 1024 * 1024))
    } else {
      textContent.value = new TextDecoder().decode(buf)
    }
  } catch (e) { textContent.value = '' }
  finally { loading.value = false }
}

watch([() => props.filePath, () => props.docId], () => {
  iframeError.value = false
  textContent.value = ''
  if (blobUrl.value) { window.URL.revokeObjectURL(blobUrl.value); blobUrl.value = '' }
  if (props.docId) { loadPreviewBlob() }
  else if (kind.value === 'text') { loadText() }
}, { immediate: true })
</script>

<style lang="scss" scoped>
.doc-preview {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 380px;
}

.preview-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #f6f8fa;
  border-radius: 6px;
  margin-bottom: 10px;
  flex-shrink: 0;

  .meta-name {
    font-size: 13px;
    color: #1B3A5C;
    font-weight: 500;
    max-width: 360px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  .flex-spacer { flex: 1; }
}

.preview-body {
  flex: 1;
  min-height: 0;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  overflow: hidden;
  background: #fafbfc;
  display: flex;
  align-items: stretch;
  justify-content: stretch;
}

.preview-image-wrap {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 12px;
}

.preview-image {
  max-width: 100%;
  max-height: 100%;
}

.preview-iframe-wrap {
  flex: 1;
  position: relative;
}

.preview-iframe {
  width: 100%;
  height: 100%;
  min-height: 380px;
  background: #fff;
}

.preview-text-wrap {
  flex: 1;
  overflow: auto;
  padding: 12px;
}

.preview-text {
  margin: 0;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  color: #2c3e50;
}

.placeholder {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  padding: 24px;
  text-align: center;

  &--center {
    width: 100%;
  }

  p { margin: 6px 0; font-size: 13px; }
  .placeholder-title { font-size: 15px; font-weight: 600; color: #1B3A5C; margin-top: 8px; }
  .placeholder-sub { font-size: 12px; color: #c0c4cc; }

  .meta-desc { width: 80%; max-width: 480px; margin: 16px 0; }
  .dl-btn { margin-top: 8px; }
}
</style>
