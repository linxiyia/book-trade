<template>
  <div class="my-books-page">
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">我的发布</h3>
      </div>

      <!-- Status Tabs -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="在售" name="1" />
        <el-tab-pane label="已下架" name="0" />
        <el-tab-pane label="已售出" name="2" />
      </el-tabs>

      <!-- Loading -->
      <el-skeleton v-if="loading" :rows="8" animated />

      <!-- Empty -->
      <el-empty v-else-if="list.length === 0" description="暂无发布的书籍" :image-size="80" />

      <!-- Table -->
      <template v-else>
        <el-table
          :data="list"
          stripe
          border
          style="width: 100%"
          v-loading="loading"
        >
          <el-table-column label="封面" width="80" align="center">
            <template #default="{ row }">
              <el-image
                v-if="row.coverImage"
                :src="row.coverImage"
                fit="cover"
                class="book-cover"
                :preview-src-list="[row.coverImage]"
                preview-teleported
              />
              <div v-else class="book-cover-placeholder">
                <el-icon :size="24"><Picture /></el-icon>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="书名" prop="title" min-width="160" show-overflow-tooltip />

          <el-table-column label="售价" width="100" align="center">
            <template #default="{ row }">
              <span class="price-text">{{ formatPrice(row.sellingPrice) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="分类" prop="categoryName" width="100" align="center" show-overflow-tooltip />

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

          <el-table-column label="操作" width="160" align="center" fixed="right">
            <template #default="{ row }">
              <template v-if="row.status === 1">
                <el-button type="warning" size="small" @click="handleChangeStatus(row.id, 0)">
                  下架
                </el-button>
              </template>
              <template v-else-if="row.status === 0">
                <el-button type="success" size="small" @click="handleChangeStatus(row.id, 1)">
                  上架
                </el-button>
                <router-link :to="`/publish/${row.id}`" class="edit-link">
                  <el-button type="primary" size="small" link>编辑</el-button>
                </router-link>
              </template>
              <template v-else>
                <span class="no-action">--</span>
              </template>
            </template>
          </el-table-column>
        </el-table>

        <!-- Pagination -->
        <div class="pagination-wrap">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            @current-change="fetchBooks"
            @size-change="fetchBooks"
          />
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Picture } from '@element-plus/icons-vue'
import { getMyBooks, changeBookStatus } from '@/api/book'
import { formatPrice, formatDate, getBookStatusText, getBookStatusType } from '@/utils/format'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeTab = ref('all')
const list = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

function handleTabChange() {
  currentPage.value = 1
  fetchBooks()
}

async function fetchBooks() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (activeTab.value !== 'all') {
      params.status = Number(activeTab.value)
    }
    const data = await getMyBooks(params)
    list.value = data.records || []
    total.value = data.total || 0
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function handleChangeStatus(id, newStatus) {
  const statusText = newStatus === 0 ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(`确定要${statusText}该书籍吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    await changeBookStatus(id, newStatus)
    ElMessage.success(`${statusText}成功`)
    await fetchBooks()
  } catch {
    // error handled by interceptor
  }
}

onMounted(() => {
  fetchBooks()
})
</script>

<style scoped>
.my-books-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-card {
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  padding: 24px;
  box-shadow: var(--shadow-base);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border-light);
  margin-bottom: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.book-cover {
  width: 52px;
  height: 68px;
  border-radius: var(--radius-small);
}

.book-cover-placeholder {
  width: 52px;
  height: 68px;
  background: var(--color-bg);
  border-radius: var(--radius-small);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-placeholder);
}

.price-text {
  color: #f56c6c;
  font-weight: 600;
}

.edit-link {
  margin-left: 4px;
}

.no-action {
  color: var(--color-text-placeholder);
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

@media (max-width: 768px) {
  .page-card {
    padding: 12px;
  }

  :deep(.el-table) {
    font-size: 12px;
  }
}
</style>
