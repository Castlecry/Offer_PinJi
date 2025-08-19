<template>
  <div>
    <h2>职位申请管理</h2>
    <el-select v-model="selectedJobId" placeholder="请选择职位" @change="fetchApplications">
      <el-option
          v-for="job in jobList"
          :key="job.nid"
          :label="job.title"
          :value="job.nid"
      />
    </el-select>

    <el-table :data="applicationList" style="margin-top: 20px;">
      <el-table-column prop="id" label="申请ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="reviewNotes" label="审核备注" />
      <el-table-column prop="createdAt" label="申请时间" :formatter="formatTime" />
      <el-table-column label="操作" width="300">
        <template #default="scope">
          <el-button
              size="small"
              type="primary"
              @click="viewResume(scope.row.userId)"
          >查看简历</el-button>
          <el-button
              v-if="scope.row.status === 'pending'"
              size="small"
              type="success"
              @click="openReviewDialog(scope.row, 'accepted')"
          >通过</el-button>
          <el-button
              v-if="scope.row.status === 'pending'"
              size="small"
              type="danger"
              @click="openReviewDialog(scope.row, 'rejected')"
          >拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 审核弹窗 -->
    <el-dialog :title="reviewStatus === 'accepted' ? '通过申请' : '拒绝申请'" v-model="reviewDialogVisible">
      <el-form>
        <el-form-item label="审核备注">
          <el-input v-model="reviewNotes" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">确定</el-button>
      </template>
    </el-dialog>

    <!-- 简历弹窗（增加下载按钮和加载状态） -->
    <el-dialog
        title="简历预览"
        v-model="resumeDialogVisible"
        width="800px"
        :before-close="handleCloseResume"
    >
      <!-- 加载状态 -->
      <div v-if="loading">
        <el-loading v-model="loading" text="加载中..."></el-loading>
      </div>

      <!-- PDF预览区域 -->
      <div v-else>
        <div v-if="resumeUrl">
          <iframe
              :src="resumeUrl"
              width="100%"
              height="600px"
              frameborder="0"
              @load="loading = false"
              @error="handlePdfError"
          ></iframe>
        </div>
        <div v-else>暂无简历信息</div>
      </div>

      <!-- 底部按钮（增加下载功能） -->
      <template #footer>
        <el-button @click="handleCloseResume">关闭</el-button>
        <el-button
            type="primary"
            v-if="resumeUrl"
            @click="downloadResume"
        >
          下载简历
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElLoading } from 'element-plus'
import { getCompanyJobList } from '../../api/job'
import { getJobApplicationsByJobId, reviewJobApplication, getResumeUrlByUserId } from '../../api/applicant'
import { getToken } from "../../utils/auth.js";

// 职位相关变量
const jobList = ref([])
const selectedJobId = ref(null)
const applicationList = ref([])

// 审核相关变量
const reviewDialogVisible = ref(false)
const reviewNotes = ref('')
const reviewStatus = ref('accepted')
const currentApplicationId = ref(null)

// 简历预览相关变量
const resumeDialogVisible = ref(false)
const resumeUrl = ref('') // 存储二进制转换后的临时URL
const pdfBlob = ref(null) // 存储原始二进制Blob（用于下载）
const loading = ref(false) // 加载状态

const token = getToken()

// 获取公司职位列表
const fetchJobs = async () => {
  const res = await getCompanyJobList(token)
  jobList.value = res.data.data
  if (jobList.value.length > 0) {
    selectedJobId.value = jobList.value[0].nid
    fetchApplications(selectedJobId.value)
  }
}

// 获取某职位的所有申请
const fetchApplications = async (jobId) => {
  if (!jobId) return
  const res = await getJobApplicationsByJobId(jobId, token)
  applicationList.value = res.data.data
}

// 打开审核弹窗
const openReviewDialog = (row, status) => {
  currentApplicationId.value = row.id
  reviewStatus.value = status
  reviewNotes.value = ''
  reviewDialogVisible.value = true
}

// 提交审核
const submitReview = async () => {
  await reviewJobApplication(currentApplicationId.value, reviewStatus.value, reviewNotes.value, token)
  ElMessage.success('审核成功')
  reviewDialogVisible.value = false
  fetchApplications(selectedJobId.value)
}

// 查看简历（核心：处理二进制数据）
const viewResume = async (userId) => {
  if (!userId) return
  loading.value = true
  resumeUrl.value = ''
  pdfBlob.value = null

  try {
    // 调用接口获取二进制数据（已配置responseType: 'blob'）
    const res = await getResumeUrlByUserId(userId)

    // 验证是否为PDF文件
    if (res.data.type !== 'application/pdf') {
      ElMessage.error('获取的不是有效的PDF文件')
      loading.value = false
      return
    }

    // 存储原始Blob对象（用于下载）
    pdfBlob.value = res.data

    // 将二进制数据转换为浏览器可识别的临时URL
    resumeUrl.value = URL.createObjectURL(res.data)

    // 打开预览弹窗
    resumeDialogVisible.value = true
  } catch (e) {
    console.error('获取简历失败:', e)
    ElMessage.error('获取简历失败')
  } finally {
    loading.value = false
  }
}

// 下载简历
const downloadResume = () => {
  if (!pdfBlob.value) return
  // 创建下载链接
  const a = document.createElement('a')
  a.href = resumeUrl.value // 使用临时URL
  a.download = `简历_${new Date().getTime()}.pdf` // 文件名（可自定义）
  document.body.appendChild(a)
  a.click() // 触发下载
  document.body.removeChild(a) // 清理DOM
}

// 处理PDF加载错误
const handlePdfError = () => {
  ElMessage.error('PDF预览失败，请尝试下载')
}

// 关闭弹窗时释放资源（避免内存泄漏）
const handleCloseResume = () => {
  if (resumeUrl.value) {
    URL.revokeObjectURL(resumeUrl.value) // 释放临时URL
  }
  resumeUrl.value = ''
  pdfBlob.value = null
  loading.value = false
  resumeDialogVisible.value = false
}

// 时间格式化
const formatTime = (row, column, cellValue) => {
  if (!cellValue) return ''
  const date = new Date(cellValue)
  return date.toLocaleString()
}

onMounted(() => {
  fetchJobs()
})
</script>

<style scoped>
/* 加载状态样式 */
.el-loading {
  position: relative;
  height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>