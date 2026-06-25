<template>
  <div class="address-page">
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">地址管理</h3>
        <el-button type="primary" @click="openAddDialog" :icon="Plus">添加地址</el-button>
      </div>

      <!-- Loading -->
      <el-skeleton v-if="loading" :rows="4" animated />

      <!-- Empty -->
      <el-empty v-else-if="addresses.length === 0" description="暂无地址，点击上方按钮添加" :image-size="80" />

      <!-- Address Cards -->
      <div v-else class="address-list">
        <div
          v-for="addr in addresses"
          :key="addr.id"
          class="address-card"
          :class="{ 'is-default': addr.isDefault }"
        >
          <div class="addr-header">
            <div class="addr-contact">
              <span class="addr-name">{{ addr.contactName }}</span>
              <span class="addr-phone">{{ addr.contactPhone }}</span>
            </div>
            <el-tag v-if="addr.isDefault" type="danger" size="small">默认</el-tag>
          </div>
          <div class="addr-body">
            {{ addr.province }}{{ addr.city }}{{ addr.district }} {{ addr.detail }}
          </div>
          <div class="addr-actions">
            <el-button
              v-if="!addr.isDefault"
              type="primary"
              size="small"
              text
              @click="handleSetDefault(addr.id)"
            >
              设为默认
            </el-button>
            <el-button type="primary" size="small" text @click="openEditDialog(addr)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" size="small" text @click="handleDelete(addr.id)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- Add / Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑地址' : '添加地址'"
      width="520px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" placeholder="请输入联系人姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" maxlength="11" />
        </el-form-item>
        <el-form-item label="所在地区" prop="province">
          <el-row :gutter="12">
            <el-col :span="8">
              <el-input v-model="form.province" placeholder="省份" />
            </el-col>
            <el-col :span="8">
              <el-input v-model="form.city" placeholder="城市" />
            </el-col>
            <el-col :span="8">
              <el-input v-model="form.district" placeholder="区/县" />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input
            v-model="form.detail"
            type="textarea"
            :rows="3"
            placeholder="请输入详细地址，如街道、门牌号等"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ isEdit ? '保存修改' : '添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getAddresses, createAddress, updateAddress, deleteAddress, setDefaultAddress } from '@/api/address'
import { ElMessage, ElMessageBox } from 'element-plus'

const formRef = ref(null)
const loading = ref(true)
const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const addresses = ref([])

const form = reactive({
  contactName: '',
  contactPhone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
})

const rules = {
  contactName: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  province: [
    { required: true, message: '请输入省份', trigger: 'blur' }
  ],
  city: [
    { required: true, message: '请输入城市', trigger: 'blur' }
  ],
  district: [
    { required: true, message: '请输入区/县', trigger: 'blur' }
  ],
  detail: [
    { required: true, message: '请输入详细地址', trigger: 'blur' }
  ]
}

function resetForm() {
  form.contactName = ''
  form.contactPhone = ''
  form.province = ''
  form.city = ''
  form.district = ''
  form.detail = ''
  form.isDefault = false
  editingId.value = null
}

function openAddDialog() {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

function openEditDialog(addr) {
  isEdit.value = true
  editingId.value = addr.id
  form.contactName = addr.contactName || ''
  form.contactPhone = addr.contactPhone || ''
  form.province = addr.province || ''
  form.city = addr.city || ''
  form.district = addr.district || ''
  form.detail = addr.detail || ''
  form.isDefault = !!addr.isDefault
  dialogVisible.value = true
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
    if (isEdit.value && editingId.value) {
      await updateAddress(editingId.value, { ...form })
      ElMessage.success('地址修改成功')
    } else {
      await createAddress({ ...form })
      ElMessage.success('地址添加成功')
    }
    dialogVisible.value = false
    await fetchAddresses()
  } catch {
    // error handled by interceptor
  } finally {
    submitting.value = false
  }
}

async function handleSetDefault(id) {
  try {
    await setDefaultAddress(id)
    ElMessage.success('已设为默认地址')
    await fetchAddresses()
  } catch {
    // error handled by interceptor
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    await deleteAddress(id)
    ElMessage.success('地址已删除')
    await fetchAddresses()
  } catch {
    // error handled by interceptor
  }
}

async function fetchAddresses() {
  loading.value = true
  try {
    const data = await getAddresses()
    addresses.value = Array.isArray(data) ? data : (data.records || [])
  } catch {
    addresses.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAddresses()
})
</script>

<style scoped>
.address-page {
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

.address-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.address-card {
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-base);
  padding: 16px;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.address-card:hover {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-base);
}

.address-card.is-default {
  border-color: var(--color-primary-light);
  background: var(--color-primary-lighter);
}

.addr-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.addr-contact {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.addr-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.addr-phone {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.addr-body {
  font-size: 14px;
  color: var(--color-text-regular);
  line-height: 1.6;
  margin-bottom: 12px;
  word-break: break-all;
}

.addr-actions {
  display: flex;
  gap: 4px;
  padding-top: 10px;
  border-top: 1px solid var(--color-border-light);
}

@media (max-width: 768px) {
  .page-card {
    padding: 16px;
  }

  .address-list {
    grid-template-columns: 1fr;
  }
}
</style>
