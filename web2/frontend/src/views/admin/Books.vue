<template>
  <div class="admin-books">
    <!-- Search & Filter Bar -->
    <el-card shadow="hover" class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="关键词">
          <el-input
            v-model="filterForm.keyword"
            placeholder="书名/卖家"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filterForm.categoryId" placeholder="全部分类" clearable>
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
            <el-option label="在售" :value="1" />
            <el-option label="已下架" :value="0" />
            <el-option label="已售出" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Table -->
    <el-card shadow="hover" class="table-card">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa', color: '#303133' }"
      >
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column label="封面" width="80" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.cover || row.coverImage"
              :src="row.cover || row.coverImage"
              fit="cover"
              class="cover-thumb"
              preview-teleported
              :preview-src-list="[row.cover || row.coverImage]"
            />
            <span v-else class="no-cover">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="书名" min-width="180" show-overflow-tooltip />
        <el-table-column prop="sellerName" label="卖家" width="120" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column label="售价" width="100" align="center">
          <template #default="{ row }">
            <span class="price-cell">{{ formatPrice(row.sellingPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getBookStatusType(row.status)" size="small">
              {{ getBookStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="160" align="center">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 1">
              <el-popconfirm
                title="确定要强制下架该书籍吗？"
                confirm-button-text="确定"
                cancel-button-text="取消"
                @confirm="handleForceOffline(row)"
              >
                <template #reference>
                  <el-button type="warning" size="small">强制下架</el-button>
                </template>
              </el-popconfirm>
            </template>
            <el-popconfirm
              title="确定要删除该书籍吗？此操作不可恢复。"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="暂无书籍数据" :image-size="120" />
        </template>
      </el-table>

      <!-- Pagination -->
      <div v-if="total > 0" class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @current-change="fetchData"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminBooks, adminChangeBookStatus, deleteAdminBook } from '@/api/book'
import { getCategories } from '@/api/category'
import { formatDate, formatPrice, getBookStatusText, getBookStatusType } from '@/utils/format'

// Filter
const filterForm = reactive({
  keyword: '',
  categoryId: null,
  status: null
})

// Categories for select
const categories = ref([])

// Table
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const pagination = reactive({
  page: 1,
  size: 10
})

async function fetchCategories() {
  try {
    categories.value = await getCategories()
  } catch {
    categories.value = []
  }
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    if (filterForm.keyword) params.keyword = filterForm.keyword
    if (filterForm.categoryId != null) params.categoryId = filterForm.categoryId
    if (filterForm.status != null) params.status = filterForm.status

    const data = await getAdminBooks(params)
    tableData.value = data.records || []
    total.value = data.total || 0
  } catch {
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  fetchData()
}

function handleReset() {
  filterForm.keyword = ''
  filterForm.categoryId = null
  filterForm.status = null
  pagination.page = 1
  fetchData()
}

function handleSizeChange() {
  pagination.page = 1
  fetchData()
}

async function handleForceOffline(row) {
  try {
    await adminChangeBookStatus(row.id, 0)
    ElMessage.success('书籍已强制下架')
    fetchData()
  } catch {
    // error handled by interceptor
  }
}

async function handleDelete(row) {
  try {
    await deleteAdminBook(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // error handled by interceptor
  }
}

onMounted(async () => {
  await fetchCategories()
  fetchData()
})
</script>

<style scoped>
.admin-books {
  max-width: 1400px;
}

.filter-card {
  margin-bottom: 20px;
  border-radius: var(--radius-base);
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.table-card {
  border-radius: var(--radius-base);
}

.cover-thumb {
  width: 50px;
  height: 65px;
  border-radius: 4px;
}

.no-cover {
  color: var(--color-text-placeholder);
  font-size: 12px;
}

.price-cell {
  color: var(--color-danger);
  font-weight: 500;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
