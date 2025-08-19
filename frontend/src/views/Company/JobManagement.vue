<template>
  <div>
    <h2>职位管理</h2>
    <el-button type="primary" @click="openAddDialog">新增职位</el-button>

    <el-table :data="jobList" style="margin-top: 20px;">
      <el-table-column prop="title" label="职位名称"></el-table-column>
      <el-table-column prop="description" label="职位描述"></el-table-column>
      <el-table-column prop="requirement" label="职位要求"></el-table-column>
      <el-table-column label="城市">
        <template #default="scope">
          {{ getCityName(scope.row.cityCode) }}
        </template>
      </el-table-column>
      <el-table-column prop="salaryMin" label="最低薪资"></el-table-column>
      <el-table-column prop="salaryMax" label="最高薪资"></el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" type="warning" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteJobHandler(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogTitle" v-model="dialogVisible">
      <el-form :model="editForm" :rules="rules" ref="editFormRef" label-width="120px">
        <el-form-item label="职位名称" prop="title">
          <el-input v-model="editForm.title"></el-input>
        </el-form-item>
        <el-form-item label="职位描述" prop="description">
          <el-input v-model="editForm.description" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="职位要求" prop="requirement">
          <el-input v-model="editForm.requirement" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="职位类别" prop="jobCategoryId">
          <el-input v-model="editForm.jobCategoryId"></el-input>
        </el-form-item>
        <el-form-item label="城市" prop="cityCode">
          <el-select v-model="editForm.cityCode" style="width: 100%">
            <el-option
                v-for="(name, code) in cityMap"
                :key="code"
                :label="name"
                :value="code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="最低薪资" prop="salaryMin">
          <el-input v-model="editForm.salaryMin" type="number"></el-input>
        </el-form-item>
        <el-form-item label="最高薪资" prop="salaryMax">
          <el-input v-model="editForm.salaryMax" type="number"></el-input>
        </el-form-item>
        <el-form-item label="经验要求" prop="experienceRequirement">
          <el-input v-model="editForm.experienceRequirement"></el-input>
        </el-form-item>
        <el-form-item label="学历要求" prop="educationRequirement">
          <el-input v-model="editForm.educationRequirement"></el-input>
        </el-form-item>
        <el-form-item label="招聘人数" prop="headcount">
          <el-input v-model="editForm.headcount" type="number"></el-input>
        </el-form-item>
        <el-form-item label="是否热门" prop="isHot">
          <el-switch v-model="editForm.isHot" :active-value="1" :inactive-value="0"></el-switch>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveJob">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addJob, updateJob, deleteJob, getCompanyJobList} from '../../api/job'
import {getToken} from "../../utils/auth.js";

const jobList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增职位')
// 城市映射表（根据您提供的图片数据）
const cityMap = {
  beijing: '北京',
  chengdu: '成都',
  guangzhou: '广州',
  hangzhou: '杭州',
  nanjing: '南京',
  shanghai: '上海',
  shenzhen: '深圳',
  suzhou: '苏州',
  wuhan: '武汉',
  xian: '西安'
}

// 将 cityCode 转换为城市名称的方法
const getCityName = (cityCode) => {
  return cityMap[cityCode] || cityCode // 如果找不到映射则显示原始代码
}
const editForm = ref({

  title: '', // 职位名称
  description: '', // 职位描述
  requirement: '', // 职位要求
  jobCategoryId: null, // 职位类别ID
  cityCode: '', // 城市代码
  salaryMin: null, // 最低薪资
  salaryMax: null, // 最高薪资
  experienceRequirement: '', // 经验要求
  educationRequirement: '', // 学历要求
  headcount: null, // 招聘人数
  isHot: 0 // 是否热门
})
const editFormRef = ref()

const rules = {
  title: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入职位描述', trigger: 'blur' }],
  requirement: [{ required: true, message: '请输入职位要求', trigger: 'blur' }],
  jobCategoryId: [{ required: true, message: '请输入职位类别ID', trigger: 'blur' }],
  cityCode: [{ required: true, message: '请输入城市代码', trigger: 'blur' }],
  salaryMin: [{ required: true, message: '请输入最低薪资', trigger: 'blur' }],
  salaryMax: [{ required: true, message: '请输入最高薪资', trigger: 'blur' }],
  experienceRequirement: [{ required: true, message: '请输入经验要求', trigger: 'blur' }],
  educationRequirement: [{ required: true, message: '请输入学历要求', trigger: 'blur' }],
  headcount: [{ required: true, message: '请输入招聘人数', trigger: 'blur' }],
  isHot: [{ required: true, message: '请选择是否热门', trigger: 'change' }]
}

// 获取职位列表

const fetchJobs = async () => {
  const token = getToken()
  console.log(token)
  const res = await getCompanyJobList(token)
  console.log(res)
  jobList.value = res.data.data // 注意：接口返回的职位数组在 data.data
}

onMounted(() => {
  fetchJobs()
})

const openAddDialog = () => {
  dialogTitle.value = '新增职位'
  // 初始化表单时，只保留后端允许的字段（去掉id）
  editForm.value = {
    title: '',
    description: '',
    requirement: '',
    jobCategoryId: null,
    cityCode: '',
    salaryMin: null,
    salaryMax: null,
    experienceRequirement: '',
    educationRequirement: '',
    headcount: null,
    isHot: 0
  }
  dialogVisible.value = true
}

const openEditDialog = (job) => {
  dialogTitle.value = '编辑职位'
  // 复制job对象时，将nid重命名为id，其他字段保持不变
  editForm.value = {
    ...job,
    id: job.nid // 将接口返回的nid映射为表单的id
  }
  dialogVisible.value = true
}


const saveJob = async () => {
  await editFormRef.value.validate()
  const token = getToken()
  if (editForm.value.id) {
    // 编辑职位：构造数据并删除nid
    const updateData = {
      ...editForm.value,
      jobId: editForm.value.id // 后端需要的jobId
    };
    // 关键：删除nid字段，避免传给后端
    delete updateData.nid;
    delete updateData.views;
    delete updateData.createdBy ;
    delete updateData.createdAt ;
    delete updateData.updatedAt ;
    delete updateData.id ;// 不需要原始id字段
    await updateJob(updateData, token)
    ElMessage.success('职位已更新')
  } else {
    // 新增职位（保持不变）
    await addJob(editForm.value, token)
    ElMessage.success('职位已新增')
  }
  dialogVisible.value = false
  fetchJobs()
}
const deleteJobHandler = (job) => {
  ElMessageBox.confirm('确定要删除该职位吗？', '提示', { type: 'warning' })
      .then(async () => {
        const token = getToken()
        await deleteJob(job.nid, token) // 注意用接口返回的id字段名
        ElMessage.success('职位已删除')
        fetchJobs()
      })
      .catch(() => {})
}
</script>

<style scoped>
/* 样式 */
</style>