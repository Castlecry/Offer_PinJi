<template>
  <div>
    <h2>用户管理</h2>
    <el-table :data="users" style="margin-top: 20px;">
      <el-table-column prop="id" label="用户ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="role" label="角色" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="createAt" label="注册时间" :formatter="formatTime" />
      <el-table-column prop="updateAt" label="更新时间" :formatter="formatTime" />
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button size="small" type="danger" @click="deleteUserHandler(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import {ref, onMounted} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import {getAllUsers, deleteUser} from '../../api/admin'
import {getToken} from '../../utils/auth';

const users = ref([])

const fetchUsers = async () => {
  const token = getToken()
  const res = await getAllUsers(token)
  users.value = res.data.data
}

onMounted(() => {
  fetchUsers()
})

const deleteUserHandler = async (row) => {
  try {
    // 1. 显示确认对话框
    const confirmed = window.confirm('确定删除该申请吗？')
    if (!confirmed) {
      console.log('用户取消删除')
      return
    }

    console.log('用户确认删除')

    // 2. 调用删除接口
    const token = getToken()
    console.log(row)
    const res = await deleteUser(row.id, token)
    console.log(res)

    // 3. 处理结果
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      await fetchUsers() // 重新加载用户数据
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {

      console.error('删除用户出错:', error)
      ElMessage.error('删除失败')

  }
}

const formatTime = (row, column, cellValue) => {
  if (!cellValue) return ''
  const date = new Date(cellValue)
  return date.toLocaleString()
}
</script>
