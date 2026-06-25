<template>
  <div class="publish-page">
    <div class="container">
      <div class="publish-card">
        <h2 class="publish-title">{{ isEdit ? '编辑书籍' : '发布书籍' }}</h2>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          label-position="right"
          size="large"
        >
          <el-form-item label="书名" prop="title">
            <el-input v-model="form.title" placeholder="请输入书名" maxlength="100" show-word-limit />
          </el-form-item>

          <el-form-item label="作者" prop="author">
            <el-input v-model="form.author" placeholder="请输入作者" maxlength="50" />
          </el-form-item>

          <el-form-item label="ISBN" prop="isbn">
            <el-input v-model="form.isbn" placeholder="请输入ISBN号" maxlength="20" />
          </el-form-item>

          <el-form-item label="分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
              <el-option
                v-for="cat in categories"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="封面图片">
            <el-upload
              class="cover-upload"
              :auto-upload="false"
              :limit="1"
              accept="image/*"
              :file-list="fileList"
              :on-change="handleFileChange"
              :on-remove="handleFileRemove"
              list-type="picture-card"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
            <div class="upload-tip">支持 jpg/png/gif/webp 格式，建议尺寸 400x500</div>
          </el-form-item>

          <el-form-item label="售价" prop="sellingPrice">
            <el-input
              v-model.number="form.sellingPrice"
              placeholder="请输入售价"
              type="number"
            >
              <template #prefix>¥</template>
            </el-input>
          </el-form-item>

          <el-form-item label="原价">
            <el-input
              v-model.number="form.originalPrice"
              placeholder="请输入原价（选填）"
              type="number"
            >
              <template #prefix>¥</template>
            </el-input>
          </el-form-item>

          <el-form-item label="地点" prop="location">
            <el-input v-model="form.location" placeholder="例如：北区3号楼" maxlength="50" />
          </el-form-item>

          <el-form-item label="描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              placeholder="请描述书籍的成色、使用情况等..."
              :rows="5"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
              {{ isEdit ? '保存修改' : '发布' }}
            </el-button>
            <el-button size="large" @click="router.push('/profile/my-listings')">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { getCategories } from '@/api/category'
import { getBookDetail, createBook, updateBook } from '@/api/book'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])

const form = reactive({
  title: '',
  author: '',
  isbn: '',
  categoryId: '',
  sellingPrice: null,
  originalPrice: null,
  location: '',
  description: ''
})

const fileList = ref([])
const selectedFile = ref(null)

const rules = {
  title: [
    { required: true, message: '请输入书名', trigger: 'blur' },
    { min: 1, max: 100, message: '书名长度在 1 到 100 个字符', trigger: 'blur' }
  ],
  sellingPrice: [
    { required: true, message: '请输入售价', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
}

// Handle file selection
function handleFileChange(uploadFile) {
  selectedFile.value = uploadFile.raw
  fileList.value = [uploadFile]
}

function handleFileRemove() {
  selectedFile.value = null
  fileList.value = []
}

async function fetchCategories() {
  try {
    categories.value = await getCategories()
  } catch {
    categories.value = []
  }
}

async function fetchBookData() {
  const id = route.params.id
  if (!id) return
  try {
    const book = await getBookDetail(id)
    form.title = book.title || ''
    form.author = book.author || ''
    form.isbn = book.isbn || ''
    form.categoryId = book.categoryId || ''
    form.sellingPrice = book.sellingPrice || null
    form.originalPrice = book.originalPrice || null
    form.location = book.location || ''
    form.description = book.description || ''
    // Set existing cover image
    if (book.coverImage) {
      fileList.value = [{ name: 'current-cover', url: book.coverImage, uid: Date.now() }]
    }
  } catch {
    ElMessage.error('获取书籍信息失败')
    router.push('/profile/my-listings')
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const formData = new FormData()
    formData.append('title', form.title)
    formData.append('author', form.author || '')
    formData.append('isbn', form.isbn || '')
    formData.append('categoryId', form.categoryId)
    formData.append('sellingPrice', form.sellingPrice)
    if (form.originalPrice) {
      formData.append('originalPrice', form.originalPrice)
    }
    formData.append('location', form.location || '')
    formData.append('description', form.description || '')
    if (selectedFile.value) {
      formData.append('cover', selectedFile.value)
    }

    if (isEdit.value) {
      await updateBook(route.params.id, formData)
      ElMessage.success('修改成功')
    } else {
      await createBook(formData)
      ElMessage.success('发布成功')
    }
    router.push('/profile/my-listings')
  } catch {
    // error handled by interceptor
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchCategories()
  if (isEdit.value) {
    fetchBookData()
  }
})
</script>

<style scoped>
.publish-page {
  padding: 20px 0 40px;
}

.publish-card {
  max-width: 720px;
  margin: 0 auto;
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  padding: 32px 40px;
  box-shadow: var(--shadow-base);
}

.publish-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 28px;
  text-align: center;
  color: var(--color-text-primary);
}

.cover-upload :deep(.el-upload--picture-card) {
  width: 120px;
  height: 160px;
}

.upload-tip {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 6px;
}

@media (max-width: 768px) {
  .publish-card {
    padding: 20px 16px;
  }
}
</style>
