<template>
  <div>
    <h2>职位申请管理</h2>
    <el-table :data="applications" style="margin-top: 20px;">
      <el-table-column prop="id" label="申请ID" width="80" />
      <el-table-column prop="jobId" label="职位ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="reviewNotes" label="审核备注" />
      <el-table-column prop="reviewAt" label="审核时间" :formatter="formatTime" />
      <el-table-column prop="createAt" label="申请时间" :formatter="formatTime" />
      <el-table-column prop="jobTitle" label="职位名称" />
      <el-table-column prop="companyName" label="公司名称" />
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button size="small" type="danger" @click="deleteApplicationHandler(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllJobApplications, deleteJobApplication } from '../../api/admin'
import {getToken} from '../../utils/auth';

const applications = ref([])

const fetchApplications = async () => {
  const token = getToken()
  const res = await getAllJobApplications(token)
  applications.value = res.data.data
}
const formatTime = (row, column, cellValue) => {
  if (!cellValue) return ''
  const date = new Date(cellValue)
  return date.toLocaleString()
}
onMounted(() => {
  fetchApplications()
})

const deleteApplicationHandler = async (row) => {
  try {
    console.log(row)
    // // 1. 显示确认对话框
    // await ElMessageBox.confirm('确定删除该申请吗？', '提示', {
    //   type: 'warning',
    //   confirmButtonText: '确定',
    //   cancelButtonText: '取消'
    // })
    const confirmed = window.confirm('确定删除该申请吗？')
    if (!confirmed) {
      console.log('用户取消删除')
      return
    }

    console.log('用户确认删除')

    // 2. 调用删除接口
    const res = await deleteJobApplication(row.id, getToken())
    console.log(res)
    // 3. 处理结果
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      await fetchApplications() // 重新加载数据
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    // 4. 错误处理（用户取消或接口错误）
    console.error('删除出错:', error)
    ElMessage.error('删除失败')
  }
}
</script>
