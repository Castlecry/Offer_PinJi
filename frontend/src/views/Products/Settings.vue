<template>
  <div class="settings-container">
    <div class="settings-header">
      <h1>账户设置</h1>
      <p>管理您的个人信息和账户安全</p>
    </div>

    <!-- 个人信息设置 -->
    <div class="settings-section">
      <h2 class="section-title">个人信息</h2>
      <div class="form-container">
        <div class="form-row">
          <div class="form-item">
            <label>姓名</label>
            <input v-model="userInfo.realName" type="text" placeholder="请输入姓名">
          </div>
          <div class="form-item">
            <label>性别</label>
            <select v-model="userInfo.gender">
              <option value="male">男</option>
              <option value="female">女</option>
              <option value="other">保密</option>
            </select>
          </div>
        </div>
        <div class="form-row">
          <div class="form-item">
            <label>生日</label>
            <input v-model="userInfo.birthday" type="date">
          </div>
          <div class="form-item">
            <label>手机号码</label>
            <input v-model="userInfo.phone" type="tel" placeholder="请输入手机号码">
          </div>
        </div>
        <div class="form-row">
          <div class="form-item">
            <label>电子邮箱</label>
            <input v-model="userInfo.email" type="email" placeholder="请输入电子邮箱">
          </div>
        </div>
      </div>
    </div>

    <!-- 密码设置 -->
    <div class="settings-section">
      <h2 class="section-title">密码修改</h2>
      <div class="form-container">
        <div class="form-row">
          <div class="form-item">
            <label>验证信息 <span class="required">*</span></label>
            <input 
              v-model="verifyText" 
              type="text" 
              placeholder="请输入'我需要修改'进行验证"
              @blur="verifyModifyPermission"
            >
            <p v-if="verifyError" class="error-hint">
              {{ verifyError }}
            </p>
          </div>
        </div>
        <div class="form-row">
          <div class="form-item">
            <label>新密码（可选）</label>
            <input 
              v-model="password.new" 
              type="password" 
              placeholder="不填写则保持原密码"
              @input="checkPasswordMatch"
            >
          </div>
        </div>
        <div class="form-row">
          <div class="form-item">
            <label>确认新密码</label>
            <input 
              v-model="password.confirm" 
              type="password" 
              placeholder="再次输入新密码"
              @input="checkPasswordMatch"
            >
            <p v-if="!isPasswordMatch && password.confirm" class="error-hint">
              两次输入的密码不一致
            </p>
          </div>
        </div>
      </div>
    </div>

    <!-- 确认修改按钮 -->
    <div class="btn-container">
      <button 
        class="save-btn" 
        :disabled="!isFormChanged || isLoading || !isVerifyPassed || (!isPasswordMatch && password.new)" 
        @click="showVerification = true"
      >
        {{ isLoading ? '提交中...' : '确认修改' }}
      </button>
    </div>

    <!-- 确认码验证模态框 -->
    <div class="modal-mask" v-if="showVerification">
      <div class="modal-container">
        <div class="modal-header">
          <h3>验证身份</h3>
          <button class="close-btn" @click="showVerification = false">×</button>
        </div>
        <div class="modal-content">
          <p class="verify-tip">请输入 "<span class="verify-code">{{ verificationCode }}</span>" 以确认修改</p>
          <div class="verify-input">
            <input 
              v-model="userInputCode" 
              type="text" 
              placeholder="请输入验证码"
              @keyup.enter="verifyCode"
            >
          </div>
          <div class="verify-actions">
            <button class="cancel-btn" @click="showVerification = false">取消</button>
            <button class="confirm-btn" @click="verifyCode" :disabled="isLoading">
              {{ isLoading ? '验证中...' : '确认' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 操作结果提示 -->
    <div class="toast" v-if="showToast" :class="{ success: toastType === 'success', error: toastType === 'error' }">
      {{ toastMessage }}
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import { updateUserProfile, getUserProfile } from '../../api/config/employer';
import { getToken } from '../../utils/auth';

// 用户信息（从后端获取）
const userInfo = ref({
  username: '',
  gender: '',
  birthday: '',
  phone: '',
  email: ''
});

// 初始用户信息（用于判断是否修改）
const initialUserInfo = ref({ ...userInfo.value });

// 密码信息
const password = ref({
  new: '',
  confirm: ''
});

// 验证文本（替换原密码验证）
const verifyText = ref('');
const isVerifyPassed = ref(false);
const verifyError = ref('');

// 状态管理
const showVerification = ref(false);
const showToast = ref(false);
const toastType = ref('');
const toastMessage = ref('');
const isLoading = ref(false);
const isPasswordMatch = ref(true); // 新密码是否一致

// 验证码相关
const verificationCode = ref('确认修改');
const userInputCode = ref('');

// 页面加载时获取用户信息
onMounted(async () => {
  try {
    isLoading.value = true;
    const token = getToken();
    if (!token) return;

    const response = await getUserProfile(token);
    if (response.data.code === 200) {
      const {userInfo: info, educationList: eduList, skillsList: skillList} = response.data.data;
      // 更新用户基本信息
      userInfo.value = {
        realName: info.realName || '',
        gender: info.gender || '',
        birthday: info.birthday || '',
        phone: info.phone || '',
        email: info.email || ''
      };
      // 保存初始值用于比较
      initialUserInfo.value = { ...userInfo.value };
    } else {
      showToast.value = true;
      toastType.value = 'error';
      toastMessage.value = response.message || '获取用户信息失败';
    }
  } catch (error) {
    console.error('获取用户信息出错:', error);
    showToast.value = true;
    toastType.value = 'error';
    toastMessage.value = '网络错误，请稍后重试';
  } finally {
    isLoading.value = false;
  }
});

// 验证修改权限（替换原密码验证）
const verifyModifyPermission = () => {
  if (!verifyText.value) {
    isVerifyPassed.value = false;
    verifyError.value = '请输入验证信息';
    return;
  }
  
  // 验证输入是否为"我需要修改"
  if (verifyText.value.trim() === '我需要修改') {
    isVerifyPassed.value = true;
    verifyError.value = '';
  } else {
    isVerifyPassed.value = false;
    verifyError.value = '验证信息不正确，请输入"我需要修改"';
  }
};

// 检查密码一致性
const checkPasswordMatch = () => {
  if (!password.value.new && !password.value.confirm) {
    isPasswordMatch.value = true;
    return;
  }
  
  isPasswordMatch.value = password.value.new === password.value.confirm;
};

// 判断表单是否有修改
const isFormChanged = computed(() => {
  // 个人信息是否修改
  const infoChanged = Object.keys(userInfo.value).some(key => 
    userInfo.value[key] !== initialUserInfo.value[key]
  );
  
  // 密码是否修改
  const passwordChanged = password.value.new !== '';
  
  return infoChanged || passwordChanged;
});

// 验证验证码并提交修改
const verifyCode = async () => {
  if (!userInputCode.value) {
    showToast.value = true;
    toastType.value = 'error';
    toastMessage.value = '请输入验证码';
    return;
  }
  
  if (userInputCode.value !== verificationCode.value) {
    showToast.value = true;
    toastType.value = 'error';
    toastMessage.value = '验证码错误，请重新输入';
    return;
  }
  
  try {
    isLoading.value = true;
    console.log(11111)
    console.log(userInfo.value)
    // 构造请求数据
    const requestData = {
      realName: userInfo.value.realName ? String(userInfo.value.realName).trim() : '',
      gender: userInfo.value.gender || '',
      birthday: userInfo.value.birthday || '',
      phone: userInfo.value.phone ? String(userInfo.value.phone).trim() : '',
      email: userInfo.value.email ? String(userInfo.value.email).trim() : '',
      newPassword: password.value.new ? String(password.value.new).trim() : null
    };
    console.log("ssidaoidh")
    console.log(requestData);
    const token = getToken();
    console.log(token)
    const response = await updateUserProfile(requestData, token);
    console.log('zs我的response:');
    console.log(response);
    if (response.data.code === 200) {
      showToast.value = true;
      toastType.value = 'success';
      toastMessage.value = '修改成功！';
      
      // 更新初始值
      initialUserInfo.value = { ...userInfo.value };
      
      // 重置表单
      password.value = { new: '', confirm: '' };
      verifyText.value = '';
      isVerifyPassed.value = false;
      showVerification.value = false;
    } else {
      throw new Error(response.message || '修改失败');
    }
  } catch (error) {
    console.error('提交修改出错:', error);
    showToast.value = true;
    toastType.value = 'error';
    toastMessage.value = error.message || '操作失败，请重试';
  } finally {
    isLoading.value = false;
    userInputCode.value = '';
  }
};

// 关闭提示框
const closeToast = () => {
  showToast.value = false;
};

// 自动关闭提示框
const autoCloseToast = () => {
  setTimeout(closeToast, 3000);
};

// 监听提示框显示状态
watch(showToast, (newVal) => {
  if (newVal) autoCloseToast();
});
</script>
<style scoped lang="less">
.settings-container {
  padding: 20px 40px;
  max-width: 1200px;
  margin: 0 auto;
}

.settings-header {
  margin-bottom: 30px;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
  
  h1 {
    margin: 0;
    color: #333;
    font-size: 24px;
  }
  
  p {
    color: #666;
    margin: 5px 0 0;
  }
}

.settings-section {
  margin-bottom: 30px;
}

.section-title {
  color: #333;
  font-size: 18px;
  margin: 0 0 15px 0;
  display: flex;
  align-items: center;
  
  &:before {
    content: '';
    display: inline-block;
    width: 4px;
    height: 18px;
    background: linear-gradient(to bottom, #81d4fa, #9370db);
    margin-right: 8px;
    border-radius: 2px;
  }
}

.form-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  padding: 25px;
}

.form-row {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 15px;
  gap: 15px;
}

.form-item {
  flex: 1;
  min-width: 280px;
  
  label {
    display: block;
    margin-bottom: 6px;
    color: #666;
    font-size: 14px;
  }
  
  input, select {
    width: 100%;
    padding: 10px 12px;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 14px;
    transition: border-color 0.3s, box-shadow 0.3s;
    
    &:focus {
      border-color: #81d4fa;
      outline: none;
      box-shadow: 0 0 0 2px rgba(129, 212, 250, 0.2);
    }
  }
}

.btn-container {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

.save-btn {
  padding: 12px 40px;
  font-size: 16px;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  background: linear-gradient(135deg, #81d4fa, #9370db);
  box-shadow: 0 2px 8px rgba(129, 212, 250, 0.3);
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(129, 212, 250, 0.4);
  }
  
  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
    transform: none;
    box-shadow: none;
  }
}

/* 模态框样式 */
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-container {
  width: 400px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.modal-header {
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  h3 {
    margin: 0;
    color: #333;
  }
}

.close-btn {
  background: transparent;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #666;
  
  &:hover {
    color: #333;
    transform: scale(1.1);
  }
}

.modal-content {
  padding: 25px;
}

.verify-tip {
  margin-bottom: 20px;
  text-align: center;
  color: #555;
  
  .verify-code {
    color: #81d4fa;
    font-weight: 500;
    padding: 0 5px;
  }
}

.verify-input {
  margin-bottom: 20px;
  
  input {
    width: 100%;
    padding: 10px 12px;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 14px;
    text-align: center;
    transition: border-color 0.3s, box-shadow 0.3s;
    
    &:focus {
      border-color: #81d4fa;
      outline: none;
      box-shadow: 0 0 0 2px rgba(129, 212, 250, 0.2);
    }
  }
}

.verify-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
}

.cancel-btn, .confirm-btn {
  padding: 8px 20px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
}

.cancel-btn {
  background: white;
  border: 1px solid #ddd;
  color: #666;
  
  &:hover {
    background: #f5f5f5;
  }
}

.confirm-btn {
  background: linear-gradient(135deg, #81d4fa, #9370db);
  border: none;
  color: white;
  
  &:hover {
    box-shadow: 0 2px 6px rgba(129, 212, 250, 0.4);
  }
}

/* 提示框样式 */
.toast {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 10px 20px;
  border-radius: 4px;
  color: white;
  font-size: 14px;
  z-index: 1001;
  opacity: 0;
  animation: fadeInOut 3s ease-in-out;
}

.success {
  background: #52c41a;
}

.error {
  background: #ff4d4f;
}

@keyframes fadeInOut {
  0% { opacity: 0; transform: translate(-50%, -20px); }
  10% { opacity: 1; transform: translate(-50%, 0); }
  90% { opacity: 1; transform: translate(-50%, 0); }
  100% { opacity: 0; transform: translate(-50%, -20px); }
}
</style>