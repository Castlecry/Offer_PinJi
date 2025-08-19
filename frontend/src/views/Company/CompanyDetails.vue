<template>
  <div>
    <h2>企业详情</h2>
    <el-form :model="form" label-width="120px" :rules="rules" ref="formRef">
      <el-form-item label="企业名称" prop="name">
        <el-input v-model="form.name"></el-input>
      </el-form-item>
      <el-form-item label="企业地址" prop="location">
        <el-input v-model="form.location"></el-input>
      </el-form-item>
      <el-form-item label="联系电话" prop="phone">
        <el-input v-model="form.phone"></el-input>
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveCompanyDetails">保存</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCompanyAllInfo, updateCompanyAllInfo } from '../../api/company'
import { getToken } from '../../utils/auth'

const formRef = ref()
const form = ref({
  name: '',
  location: '',
  phone: '',
  email: ''
  // 你可以根据需要添加更多字段
})

const rules = {
  name: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入企业地址', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }]
}

const fetchCompany = async () => {
  const token = getToken()
  const res = await getCompanyAllInfo(token)
  const { company, companyInfo } = res.data.data
  form.value.name = company.name
  form.value.location = companyInfo.location
  form.value.phone = companyInfo.phone
  form.value.email = companyInfo.email
  // 你可以根据返回结构补充更多字段
}

onMounted(() => {
  fetchCompany()
})

const saveCompanyDetails = async () => {
  await formRef.value.validate()
  const token = getToken()
  // 组装要提交的数据结构
  const data = {
    location: form.value.location,
    email: form.value.email,
    phone: form.value.phone
  }
  console.log(data)
  const res = await updateCompanyAllInfo(data, token)
  console.log(res.data)
  if (res.data.code === 200) {
    ElMessage.success('企业信息已保存')
  } else {
    ElMessage.error(res.data.msg || '保存失败')
  }
}
</script>

<style scoped>
/* 样式 */
</style>