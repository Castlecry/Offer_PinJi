<template>
  <div class="resume-editor">
    <!-- 顶部标题区 -->
    <div class="editor-header">
      <h1>简历编辑</h1>
      <p>完善您的个人信息，生成专业简历</p>
    </div>

    <!-- 表单内容区 -->
    <div class="form-container">
      <!-- 基本信息 -->
      <section class="form-section">
        <h2 class="section-title">基本信息</h2>
        <div class="form-row">
          <div class="form-item">
            <label>姓名</label>
            <input v-model="resume.basicInfo.name" type="text" placeholder="请输入姓名">
          </div>
          <div class="form-item">
            <label>性别</label>
            <select v-model="resume.basicInfo.gender">
              <option value="">请选择</option>
              <option value="男">男</option>
              <option value="女">女</option>
            </select>
          </div>
          <div class="form-item">
            <label>年龄</label>
            <input v-model="resume.basicInfo.age" type="number" placeholder="请输入年龄">
          </div>
        </div>
        <div class="form-row">
          <div class="form-item">
            <label>联系电话</label>
            <input v-model="resume.basicInfo.phone" type="tel" placeholder="请输入电话">
          </div>
          <div class="form-item">
            <label>电子邮箱</label>
            <input v-model="resume.basicInfo.email" type="email" placeholder="请输入邮箱">
          </div>
        </div>
        <div class="form-row">
          <div class="form-item full-width">
            <label>求职意向</label>
            <input v-model="resume.basicInfo.jobIntention" type="text" placeholder="请输入求职意向">
          </div>
        </div>
      </section>

      <!-- 教育经历 -->
      <section class="form-section">
        <div class="section-header">
          <h2 class="section-title">教育经历</h2>
          <button class="add-btn" @click="addItem('education')">+ 添加经历</button>
        </div>
        <div v-for="(item, index) in resume.education" :key="index" class="experience-item">
          <div class="form-row">
            <div class="form-item">
              <label>学校名称</label>
              <input v-model="item.school" type="text" placeholder="请输入学校名称">
            </div>
            <div class="form-item">
              <label>学历</label>
              <select v-model="item.degree">
                <option value="">请选择</option>
                <option value="high">高中</option>
                <option value="college">专科</option>
                <option value="bachelor">本科</option>
                <option value="master">硕士</option>
                <option value="phd">博士</option>
              </select>
            </div>
            <div class="form-item">
              <label>专业</label>
              <input v-model="item.major" type="text" placeholder="请输入专业">
            </div>
          </div>
          <div class="form-row">
            <div class="form-item">
              <label>开始时间</label>
              <input v-model="item.startDate" type="date">
            </div>
            <div class="form-item">
              <label>结束时间</label>
              <input v-model="item.endDate" type="date">
            </div>
            <div class="form-item">
              <button class="delete-btn" @click="removeItem('education', index)">删除</button>
            </div>
          </div>
        </div>
      </section>

      <!-- 工作经历 -->
      <section class="form-section">
        <div class="section-header">
          <h2 class="section-title">工作经历</h2>
          <button class="add-btn" @click="addItem('work')">+ 添加经历</button>
        </div>
        <div v-for="(item, index) in resume.work" :key="index" class="experience-item">
          <div class="form-row">
            <div class="form-item">
              <label>公司名称</label>
              <input v-model="item.company" type="text" placeholder="请输入公司名称">
            </div>
            <div class="form-item">
              <label>职位</label>
              <input v-model="item.position" type="text" placeholder="请输入职位">
            </div>
          </div>
          <div class="form-row">
            <div class="form-item">
              <label>开始时间</label>
              <input v-model="item.startDate" type="date">
            </div>
            <div class="form-item">
              <label>结束时间</label>
              <input v-model="item.endDate" type="date">
            </div>
          </div>
          <div class="form-row">
            <div class="form-item full-width">
              <label>工作描述</label>
              <textarea v-model="item.description" rows="3" placeholder="请描述您的工作内容和成就"></textarea>
            </div>
          </div>
          <div class="form-row">
            <div class="form-item">
              <button class="delete-btn" @click="removeItem('work', index)">删除</button>
            </div>
          </div>
        </div>
      </section>

      <!-- 技能特长 -->
      <section class="form-section">
        <div class="section-header">
          <h2 class="section-title">技能特长</h2>
          <button class="add-btn" @click="addSkill">+ 添加技能</button>
        </div>
        <div class="skills-container">
          <div v-for="(skill, index) in resume.skills" :key="index" class="skill-item">
            <input v-model="resume.skills[index]" type="text" placeholder="请输入技能">
            <button class="delete-btn" @click="removeSkill(index)">删除</button>
          </div>
        </div>
      </section>

      <!-- 按钮容器 -->
      <div class="generate-btn-container">
        <button
            class="generate-btn save-btn"
            @click="handleSaveResume"
            :disabled="isSubmitting"
        >
          {{ isSubmitting ? '保存中...' : '保存简历信息' }}
        </button>
        <button
            class="generate-btn"
            @click="handleGeneratePdfResume"
            :disabled="isSubmitting"
        >
          {{ isSubmitting ? '生成中...' : '生成PDF简历' }}
        </button>
        <button
            class="generate-btn preview-btn"
            @click="showPreview = true"
            :disabled="isSubmitting"
        >
          预览简历
        </button>
      </div>
    </div>

    <!-- 简历预览模态框 -->
    <div class="modal-mask" v-if="showPreview">
      <div class="modal-container">
        <div class="modal-header">
          <h3>简历预览</h3>
          <button class="close-btn" @click="showPreview = false">×</button>
        </div>
        <div class="resume-preview">
          <!-- 预览内容 -->
          <div class="preview-header" :style="gradientStyle">
            <h2>{{ resume.basicInfo.name || '您的姓名' }}</h2>
            <p>{{ resume.basicInfo.jobIntention || '求职意向' }}</p>
            <div class="contact-info">
              <span>{{ resume.basicInfo.phone || '联系电话' }}</span>
              <span>{{ resume.basicInfo.email || '电子邮箱' }}</span>
              <span v-if="resume.basicInfo.gender">{{ resume.basicInfo.gender }}</span>
              <span v-if="resume.basicInfo.age">{{ resume.basicInfo.age }}岁</span>
            </div>
          </div>

          <div class="preview-section">
            <h3>教育经历</h3>
            <div class="preview-item">
              <p v-if="formatEducation()">{{ formatEducation() }}</p>
              <p v-else class="empty-placeholder">请添加教育经历</p>
            </div>
          </div>

          <div class="preview-section">
            <h3>工作经历</h3>
            <div class="preview-item">
              <p v-if="formatWork()">{{ formatWork() }}</p>
              <p v-else class="empty-placeholder">请添加工作经历</p>
            </div>
          </div>

          <div class="preview-section">
            <h3>技能特长</h3>
            <p v-if="resume.skills.filter(s => s.trim()).length > 0">{{
                resume.skills.filter(s => s.trim()).join(', ')
              }}</p>
            <p v-else class="empty-placeholder">暂无技能信息</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref, computed} from 'vue';
import axios from 'axios';
import {getToken} from '../../utils/auth';

// 简历数据初始化
const resume = ref({
  basicInfo: {
    name: '',
    gender: '',
    age: '',
    phone: '',
    email: '',
    jobIntention: ''
  },
  education: [
    {school: '', degree: '', major: '', startDate: '', endDate: ''}
  ],
  work: [
    {company: '', position: '', startDate: '', endDate: '', description: ''}
  ],
  skills: [''] // 改为数组形式
});

// 状态管理
const showPreview = ref(false);
const isSubmitting = ref(false);

// 渐变样式计算属性
const gradientStyle = computed(() => ({
  background: 'linear-gradient(135deg, #81d4fa, #9370db)',
  color: 'white'
}));

// 方法：添加经历
const addItem = (type) => {
  if (type === 'education') {
    resume.value.education.push({school: '', degree: '', major: '', startDate: '', endDate: ''});
  } else if (type === 'work') {
    resume.value.work.push({company: '', position: '', startDate: '', endDate: '', description: ''});
  }
};

// 方法：删除经历
const removeItem = (type, index) => {
  if (type === 'education' && resume.value.education.length > 1) {
    resume.value.education.splice(index, 1);
  } else if (type === 'work' && resume.value.work.length > 1) {
    resume.value.work.splice(index, 1);
  } else {
    // 只剩一项时清空内容
    if (type === 'education') {
      resume.value.education[index] = {school: '', degree: '', major: '', startDate: '', endDate: ''};
    } else if (type === 'work') {
      resume.value.work[index] = {company: '', position: '', startDate: '', endDate: '', description: ''};
    }
  }
};

// 方法：添加技能
const addSkill = () => {
  resume.value.skills.push('');
};

// 方法：删除技能
const removeSkill = (index) => {
  if (resume.value.skills.length > 1) {
    resume.value.skills.splice(index, 1);
  } else {
    resume.value.skills[index] = '';
  }
};

// 格式化教育经历（仅用于预览显示）
const formatEducation = () => {
  const filtered = resume.value.education.filter(item => item.school);
  if (filtered.length === 0) return '';

  return filtered.map(item => {
    const degree = getDegreeText(item.degree) || '未知学历';
    return `我在${item.startDate}到${item.endDate}就读于${item.school}${item.major ? '的' + item.major : ''}专业（${degree}）`;
  }).join('；\n');
};

// 格式化工作经历（仅用于预览显示）
const formatWork = () => {
  const filtered = resume.value.work.filter(item => item.company);
  if (filtered.length === 0) return '';

  return filtered.map(item => {
    return `我在${item.startDate}到${item.endDate}就职于${item.company}，担任${item.position}${item.description ? '，工作描述：' + item.description : ''}`;
  }).join('；\n');
};

// 辅助方法：学历文本转换
const getDegreeText = (degree) => {
  const map = {
    'high': '高中',
    'college': '专科',
    'bachelor': '本科',
    'master': '硕士',
    'phd': '博士'
  };
  return map[degree] || '';
};

// 构建后端所需的JSON格式
// 构建后端所需的JSON格式
const buildBackendData = () => {
  // 过滤有效的教育经历
  const validEducation = resume.value.education.filter(item => item.school.trim());

  // 过滤有效的工作经历
  const validWork = resume.value.work.filter(item => item.company.trim());

  // 过滤有效的技能
  const validSkills = resume.value.skills.filter(skill => skill.trim());

  return {
    name: resume.value.basicInfo.name,
    gender: resume.value.basicInfo.gender,
    age: parseInt(resume.value.basicInfo.age) || 0,
    phone: resume.value.basicInfo.phone,
    email: resume.value.basicInfo.email,
    jobIntention: resume.value.basicInfo.jobIntention,
    educationExperience: JSON.stringify(validEducation),
    workExperience: JSON.stringify(validWork),
    skills: JSON.stringify(validSkills) // 这里保持JSON.stringify，与您的需求格式一致
  };
};

// 处理保存简历信息
const handleSaveResume = async () => {
  isSubmitting.value = true;
  const token = getToken();
  if (!token) {
    alert('请先登录以保存简历信息！');
    isSubmitting.value = false;
    return;
  }

  try {
    const requestData = buildBackendData();
    console.log('发送的数据：', requestData);

    const response = await axios.post(
        'http://localhost:8080/NewPinJi_war_exploded/api/resume',
        requestData,
        {
          headers: {
            'Content-Type': 'application/json',
             Authorization: 'Bearer ' + token
          }
        }
    );

    if (response.status === 200) {
      alert('简历信息保存成功！');
    } else {
      alert('保存失败：' + (response.data.message || '后端处理异常'));
    }
  } catch (error) {
    console.error('保存简历请求失败：', error);
    if (error.response) {
      alert('保存失败：' + (error.response.data.message || '服务器错误'));
    } else if (error.request) {
      alert('网络错误，请检查网络连接');
    } else {
      alert('保存简历时发生错误，请稍后重试');
    }
  } finally {
    isSubmitting.value = false;
  }
};

// 处理生成PDF简历
const handleGeneratePdfResume = async () => {
  isSubmitting.value = true;
  const token = getToken();
  if (!token) {
    alert('请先登录以生成PDF简历！');
    isSubmitting.value = false;
    return;
  }

  try {
console.log(111111)
    const response = await axios.get(
        'http://localhost:8080/NewPinJi_war_exploded/api/generateResume',
        {
          headers: {
            'Content-Type': 'application/json',
             Authorization: 'Bearer ' + token
          },
          responseType: 'blob' // 接收二进制数据
        }
    );
    console.log(response);
    if (response.status === 200) {
      // 创建下载链接
      const blob = new Blob([response.data], {type: 'application/pdf'});
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `${resume.value.basicInfo.name || '简历'}.pdf`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
      alert('PDF简历已开始下载！');
    } else {
      alert('生成PDF失败');
    }
  } catch (error) {
    console.error('生成PDF简历请求失败：', error);
    if (error.response) {
      alert('生成PDF失败：' + (error.response.data.message || '服务器错误'));
    } else if (error.request) {
      alert('网络错误，请检查网络连接');
    } else {
      alert('生成PDF简历时发生错误，请稍后重试');
    }
  } finally {
    isSubmitting.value = false;
  }
};
</script>

<style scoped lang="less">
.resume-editor {
  padding: 20px 40px;
  max-width: 1200px;
  margin: 0 auto;
  font-family: 'Inter', sans-serif;
}

.editor-header {
  margin-bottom: 30px;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
  text-align: center;

  h1 {
    margin: 0;
    color: #333;
    font-size: 28px;
  }

  p {
    color: #666;
    margin: 8px 0 0;
    font-size: 16px;
  }
}

.form-container {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 30px;
}

.form-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px dashed #e0e0e0;

  &:last-of-type {
    border-bottom: none;
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.section-title {
  color: #333;
  font-size: 20px;
  margin: 0 0 15px 0;
  display: flex;
  align-items: center;
  font-weight: 600;

  &:before {
    content: '';
    display: inline-block;
    width: 5px;
    height: 22px;
    background: linear-gradient(to bottom, #81d4fa, #9370db);
    margin-right: 10px;
    border-radius: 3px;
  }
}

.form-row {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 15px;
  gap: 20px;
}

.form-item {
  flex: 1;
  min-width: 220px;

  label {
    display: block;
    margin-bottom: 8px;
    color: #555;
    font-size: 15px;
    font-weight: 500;
  }

  input, select, textarea {
    width: 100%;
    padding: 12px 15px;
    border: 1px solid #ccc;
    border-radius: 8px;
    font-size: 15px;
    transition: border-color 0.3s, box-shadow 0.3s;
    background-color: #fdfdfd;

    &:focus {
      border-color: #6a5acd;
      outline: none;
      box-shadow: 0 0 0 3px rgba(106, 90, 205, 0.2);
    }
  }

  textarea {
    resize: vertical;
    min-height: 80px;
  }
}

.full-width {
  flex: 100%;
  min-width: 100%;
}

.skills-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.skill-item {
  display: flex;
  gap: 10px;
  align-items: center;

  input {
    flex: 1;
    padding: 12px 15px;
    border: 1px solid #ccc;
    border-radius: 8px;
    font-size: 15px;
    transition: border-color 0.3s, box-shadow 0.3s;
    background-color: #fdfdfd;

    &:focus {
      border-color: #6a5acd;
      outline: none;
      box-shadow: 0 0 0 3px rgba(106, 90, 205, 0.2);
    }
  }
}

.add-btn, .delete-btn {
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: 500;
}

.add-btn {
  background: white;
  border: 1px dashed #6a5acd;
  color: #6a5acd;

  &:hover {
    background: rgba(106, 90, 205, 0.1);
    transform: translateY(-1px);
  }
}

.delete-btn {
  background: transparent;
  border: 1px solid #ff6b6b;
  color: #ff6b6b;
  margin-top: 10px;

  &:hover {
    background: rgba(255, 107, 107, 0.1);
    transform: translateY(-1px);
  }
}

.generate-btn-container {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 40px;
}

.generate-btn {
  padding: 14px 35px;
  font-size: 17px;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #81d4fa, #9370db);
  box-shadow: 0 4px 15px rgba(129, 212, 250, 0.4);
  font-weight: 600;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 6px 20px rgba(129, 212, 250, 0.5);
  }

  &:active {
    transform: translateY(0);
    box-shadow: 0 2px 8px rgba(129, 212, 250, 0.3);
  }

  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
    transform: none;
    box-shadow: none;
  }
}

.save-btn {
  background: linear-gradient(135deg, #6a5acd, #483d8b);
  box-shadow: 0 4px 15px rgba(106, 90, 205, 0.4);

  &:hover {
    box-shadow: 0 6px 20px rgba(106, 90, 205, 0.5);
  }
}

.preview-btn {
  background: linear-gradient(135deg, #ffd700, #ffa500);
  box-shadow: 0 4px 15px rgba(255, 215, 0, 0.4);

  &:hover {
    box-shadow: 0 6px 20px rgba(255, 215, 0, 0.5);
  }
}

/* 模态框样式 */
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-container {
  width: 90%;
  max-width: 900px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.2);
  max-height: 90vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.modal-header {
  padding: 18px 25px;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f8f8f8;

  h3 {
    margin: 0;
    color: #333;
    font-size: 22px;
    font-weight: 600;
  }
}

.close-btn {
  background: transparent;
  border: none;
  font-size: 28px;
  cursor: pointer;
  color: #888;
  transition: all 0.3s;

  &:hover {
    color: #333;
    transform: scale(1.2) rotate(90deg);
  }
}

.resume-preview {
  padding: 30px;
  overflow-y: auto;
  max-height: calc(90vh - 65px);
  background-color: #fafafa;
  line-height: 1.8;
  font-size: 15px;
  color: #444;
}

.preview-header {
  padding: 35px;
  color: white;
  border-radius: 8px;
  margin-bottom: 35px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  text-align: center;

  h2 {
    margin: 0 0 12px 0;
    font-size: 32px;
    letter-spacing: 1px;
    font-weight: 700;
  }

  p {
    margin: 0 0 20px 0;
    font-size: 18px;
    opacity: 0.95;
    font-weight: 500;
  }
}

.contact-info {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 20px;
  font-size: 15px;
  opacity: 0.9;

  span {
    display: flex;
    align-items: center;

    &:before {
      content: '•';
      margin-right: 8px;
      font-size: 18px;
      opacity: 0.8;
      color: rgba(255, 255, 255, 0.7);
    }
  }
}

.preview-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px dashed #e9e9e9;

  &:last-of-type {
    border-bottom: none;
  }

  h3 {
    margin: 0 0 18px 0;
    color: #333;
    font-size: 18px;
    padding-left: 10px;
    border-left: 4px solid #81d4fa;
    font-weight: 600;
  }
}

.preview-item {
  margin-bottom: 15px;
  color: #555;
  line-height: 1.7;
  white-space: pre-wrap;

  &:last-child {
    margin-bottom: 0;
  }
}

.empty-placeholder {
  color: #999;
  font-size: 14px;
  padding: 12px;
  background-color: #f0f0f0;
  border-radius: 6px;
  margin-top: 10px;
  text-align: center;
  font-style: italic;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .resume-editor {
    padding: 15px;
  }

  .form-row {
    flex-direction: column;
    gap: 15px;
  }

  .form-item {
    min-width: 100%;
  }

  .generate-btn-container {
    flex-direction: column;
    gap: 15px;
  }

  .generate-btn {
    width: 100%;
    padding: 12px 20px;
  }

  .modal-container {
    width: 95%;
    max-height: 95vh;
  }

  .modal-header h3 {
    font-size: 20px;
  }

  .close-btn {
    font-size: 24px;
  }

  .resume-preview {
    padding: 20px;
  }

  .preview-header h2 {
    font-size: 26px;
  }

  .preview-header p {
    font-size: 15px;
  }

  .contact-info {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }

  .skill-item {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>