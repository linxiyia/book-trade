<template>
  <div class="user-info-page">
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">个人信息</h3>
        <el-button v-if="!editing" type="primary" @click="startEdit" :icon="Edit">编辑</el-button>
        <template v-else>
          <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
          <el-button @click="cancelEdit">取消</el-button>
        </template>
      </div>

      <el-skeleton :loading="loading" animated :rows="6">
        <div class="info-body">
          <!-- Avatar -->
          <div class="info-avatar">
            <el-avatar :size="80" :icon="UserFilled" />
          </div>

          <!-- Info Form -->
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="80px"
            label-position="right"
            class="info-form"
          >
            <el-form-item label="用户名">
              <el-input v-model="form.username" disabled />
            </el-form-item>

            <el-form-item label="昵称" prop="nickname">
              <el-input
                v-model="form.nickname"
                :disabled="!editing"
                placeholder="请输入昵称"
                maxlength="20"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="手机号" prop="phone">
              <el-input
                v-model="form.phone"
                :disabled="!editing"
                placeholder="请输入手机号"
                maxlength="11"
              />
            </el-form-item>

            <el-form-item label="邮箱" prop="email">
              <el-input
                v-model="form.email"
                :disabled="!editing"
                placeholder="请输入邮箱"
                maxlength="50"
              />
            </el-form-item>
          </el-form>
        </div>
      </el-skeleton>
    </div>

    <!-- Change Password -->
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">修改密码</h3>
        <el-button type="warning" @click="passwordDialogVisible = true">修改密码</el-button>
      </div>
    </div>

    <!-- Password Dialog -->
    <el-dialog
      v-model="passwordDialogVisible"
      title="修改密码"
      width="440px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="90px"
      >
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            placeholder="请输入旧密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword" :loading="changingPassword">
          确认修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Edit, UserFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { updateProfile, changePassword } from '@/api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const formRef = ref(null)
const passwordFormRef = ref(null)
const loading = ref(true)
const editing = ref(false)
const saving = ref(false)
const changingPassword = ref(false)
const passwordDialogVisible = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: ''
})

const rules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 20, message: '昵称长度在 1 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

function initForm() {
  const user = userStore.userInfo
  if (user) {
    form.username = user.username || ''
    form.nickname = user.nickname || ''
    form.phone = user.phone || ''
    form.email = user.email || ''
  }
}

function startEdit() {
  editing.value = true
}

function cancelEdit() {
  editing.value = false
  initForm()
  formRef.value?.clearValidate()
}

async function handleSave() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  saving.value = true
  try {
    await updateProfile({
      nickname: form.nickname,
      phone: form.phone || undefined,
      email: form.email || undefined
    })
    // Refresh user info in store
    await userStore.fetchUserInfo()
    ElMessage.success('保存成功')
    editing.value = false
  } catch {
    // error handled by interceptor
  } finally {
    saving.value = false
  }
}

async function handleChangePassword() {
  if (!passwordFormRef.value) return
  try {
    await passwordFormRef.value.validate()
  } catch {
    return
  }

  changingPassword.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    passwordDialogVisible.value = false
    // Reset form
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    // Logout to force re-login
    userStore.logout()
  } catch {
    // error handled by interceptor
  } finally {
    changingPassword.value = false
  }
}

onMounted(async () => {
  // Ensure user info is loaded
  if (!userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  initForm()
  loading.value = false
})
</script>

<style scoped>
.user-info-page {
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

.info-body {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.info-avatar {
  margin-bottom: 24px;
}

.info-form {
  width: 100%;
  max-width: 480px;
}

@media (max-width: 768px) {
  .page-card {
    padding: 16px;
  }

  .info-form {
    max-width: 100%;
  }
}
</style>
