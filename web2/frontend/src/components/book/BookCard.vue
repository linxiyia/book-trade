<template>
  <div class="book-card" @click="goDetail">
    <!-- Cover Image -->
    <div class="card-cover">
      <img
        v-if="book.coverImage"
        :src="book.coverImage"
        :alt="book.title"
        class="cover-img"
      />
      <div v-else class="cover-placeholder">
        <el-icon :size="48"><Picture /></el-icon>
        <span>暂无图片</span>
      </div>
    </div>

    <!-- Info -->
    <div class="card-body">
      <h3 class="card-title" :title="book.title">{{ book.title }}</h3>
      <div class="card-price">
        <span class="price-current">{{ formatPrice(book.sellingPrice) }}</span>
        <span v-if="book.originalPrice" class="price-original">{{ formatPrice(book.originalPrice) }}</span>
      </div>
      <div class="card-meta">
        <span class="meta-seller">
          <el-icon :size="14"><User /></el-icon>
          {{ book.sellerName || '匿名' }}
        </span>
        <span class="meta-time">{{ formatTime(book.createTime) }}</span>
      </div>
      <div class="card-tags">
        <el-tag v-if="book.categoryName" size="small" type="primary" effect="plain">
          {{ book.categoryName }}
        </el-tag>
        <el-tag v-if="book.location" size="small" type="info" effect="plain">
          <el-icon :size="12"><Location /></el-icon>
          {{ book.location }}
        </el-tag>
      </div>
      <div v-if="book.viewCount != null" class="card-views">
        <el-icon :size="12"><View /></el-icon>
        <span>{{ book.viewCount }} 次浏览</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Picture, User, Location, View } from '@element-plus/icons-vue'
import { formatPrice, formatTime } from '@/utils/format'

const props = defineProps({
  book: {
    type: Object,
    required: true
  }
})

const router = useRouter()

function goDetail() {
  router.push(`/books/${props.book.id}`)
}
</script>

<style scoped>
.book-card {
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  overflow: hidden;
  cursor: pointer;
  box-shadow: var(--shadow-base);
  transition: transform 0.2s, box-shadow 0.2s;
  display: flex;
  flex-direction: column;
}

.book-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-card);
}

/* Cover */
.card-cover {
  width: 100%;
  height: 200px;
  overflow: hidden;
  background: var(--color-bg);
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: var(--color-text-placeholder);
  font-size: 13px;
}

/* Body */
.card-body {
  padding: 12px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.price-current {
  color: #f56c6c;
  font-size: 20px;
  font-weight: 700;
}

.price-original {
  color: var(--color-text-placeholder);
  font-size: 13px;
  text-decoration: line-through;
}

/* Meta */
.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: var(--color-text-secondary);
}

.meta-seller {
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-time {
  color: var(--color-text-placeholder);
}

/* Tags */
.card-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

/* Views */
.card-views {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--color-text-placeholder);
}
</style>
