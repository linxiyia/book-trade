<template>
  <div class="home-page">
    <div class="container">
      <!-- Category Tabs -->
      <el-tabs v-model="activeCategory" @tab-change="onCategoryChange" class="category-tabs">
        <el-tab-pane label="全部" name="0" />
        <el-tab-pane
          v-for="cat in categories"
          :key="cat.id"
          :label="cat.name"
          :name="String(cat.id)"
        />
      </el-tabs>

      <!-- Book Grid -->
      <div v-if="bookList.length > 0 && !loading" class="book-grid">
        <BookCard v-for="book in bookList" :key="book.id" :book="book" />
      </div>

      <!-- Empty state -->
      <el-empty
        v-if="bookList.length === 0 && !loading"
        description="暂无书籍"
        :image-size="160"
      />

      <!-- Loading skeleton -->
      <div v-if="loading" class="book-grid">
        <div v-for="i in 10" :key="i" class="skeleton-card">
          <el-skeleton animated>
            <template #template>
              <el-skeleton-item variant="image" style="width: 100%; height: 200px" />
              <div style="padding: 12px">
                <el-skeleton-item variant="text" style="width: 80%" />
                <el-skeleton-item variant="text" style="width: 40%" />
                <el-skeleton-item variant="text" style="width: 60%" />
              </div>
            </template>
          </el-skeleton>
        </div>
      </div>

      <!-- Pagination -->
      <div v-if="total > 0" class="pagination-wrap">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[12, 24, 36]"
          layout="total, sizes, prev, pager, next"
          background
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getBooks } from '@/api/book'
import { getCategories } from '@/api/category'
import BookCard from '@/components/book/BookCard.vue'

const route = useRoute()
const router = useRouter()

// Categories
const categories = ref([])
const activeCategory = ref('0')

// Books
const bookList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

// Keyword from query
const keyword = ref('')

// Fetch categories
async function fetchCategories() {
  try {
    categories.value = await getCategories()
  } catch {
    categories.value = []
  }
}

// Fetch books
async function fetchBooks() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      status: 1 // only published
    }
    const categoryId = activeCategory.value
    if (categoryId && categoryId !== '0') {
      params.categoryId = Number(categoryId)
    }
    if (keyword.value) {
      params.keyword = keyword.value
    }
    const data = await getBooks(params)
    bookList.value = data.records || []
    total.value = data.total || 0
  } catch {
    bookList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// Watch route query changes (for keyword from Navbar)
watch(
  () => route.query.keyword,
  (val) => {
    keyword.value = val || ''
    currentPage.value = 1
    fetchBooks()
  }
)

watch(
  () => route.query.categoryId,
  (val) => {
    if (val) {
      activeCategory.value = String(val)
    }
  }
)

function onCategoryChange(name) {
  activeCategory.value = name
  currentPage.value = 1
  router.replace({ query: { ...route.query, categoryId: name === '0' ? undefined : name } })
  fetchBooks()
}

function onPageChange(page) {
  currentPage.value = page
  fetchBooks()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function onSizeChange(size) {
  pageSize.value = size
  currentPage.value = 1
  fetchBooks()
}

onMounted(async () => {
  // Sync with URL query
  if (route.query.keyword) {
    keyword.value = route.query.keyword
  }
  if (route.query.categoryId) {
    activeCategory.value = String(route.query.categoryId)
  }
  await fetchCategories()
  fetchBooks()
})
</script>

<style scoped>
.home-page {
  padding: 0 0 40px;
}

.category-tabs {
  margin-bottom: 20px;
}

.category-tabs :deep(.el-tabs__header) {
  margin: 0;
}

.book-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.skeleton-card {
  background: #fff;
  border-radius: var(--radius-base);
  overflow: hidden;
}

/* Responsive */
@media (max-width: 1200px) {
  .book-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}
@media (max-width: 900px) {
  .book-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
@media (max-width: 600px) {
  .book-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
}
</style>
