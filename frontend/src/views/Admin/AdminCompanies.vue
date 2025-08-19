<template>
  <div>
    <h2>企业管理</h2>
    <el-table :data="companies" style="margin-top: 20px;">
      <el-table-column prop="companyID" label="企业ID" width="80" />
      <el-table-column prop="name" label="企业名称" />
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button size="small" type="danger" @click="deleteCompanyHandler(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllCompanies, deleteCompany } from '../../api/admin'
import {getToken} from '../../utils/auth';

const companies = ref([])

const fetchCompanies = async () => {
  const token = getToken()
  const res = await getAllCompanies(token)
  companies.value = res.data.data
}

onMounted(() => {
  fetchCompanies()
})

const deleteCompanyHandler = async (row) => {
  try {
    // 1. 显示确认对话框
    // 使用原生 confirm 测试
    const confirmed = window.confirm('确定删除该申请吗？')
    if (!confirmed) {
      console.log('用户取消删除')
      return
    }

    console.log('用户确认删除')

    // 2. 调用删除接口
    const token = getToken()
    console.log(row)
    const res = await deleteCompany(row.companyID, token)


    // 3. 处理结果
    if (res.data.code === 200) {
      ElMessage.success('删除成功')

      await fetchCompanies()    // 重新加载企业数据
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    // 4. 错误处理
      console.error('删除出错:', error)
      ElMessage.error('删除失败')
  }
}
</script>
