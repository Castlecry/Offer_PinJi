import axios from 'axios';

// 管理员查看所有职位申请
export function getAllJobApplications(token) {
  return axios.get('http://localhost:8080/NewPinJi_war_exploded/api/job_applications/all', {
    headers: {
      Authorization: 'Bearer ' + token
    }
  });
}

// 管理员删除任意职位申请
export function deleteJobApplication(applicationId, token) {
  return axios.delete(`http://localhost:8080/NewPinJi_war_exploded/api/job_applications/${applicationId}`, {
    headers: {
      Authorization: 'Bearer ' + token
    }
  });
}

// 管理员查看所有用户
export function getAllUsers(token) {
  return axios.get('http://localhost:8080/NewPinJi_war_exploded/api/admin/users', {
    headers: {
      Authorization: 'Bearer ' + token
    }
  });
}

// 管理员查看所有公司
export function getAllCompanies(token) {
  return axios.get('http://localhost:8080/NewPinJi_war_exploded/api/admin/companies', {
    headers: {
      Authorization: 'Bearer ' + token
    }
  });
}

// 管理员删除用户
export function deleteUser(userId, token) {
  return axios.delete(`http://localhost:8080/NewPinJi_war_exploded/api/admin/user/${userId}`, {
    headers: {
      Authorization: 'Bearer ' + token
    }
  });
}

// 管理员删除公司
export function deleteCompany(companyId, token) {
  return axios.delete(`http://localhost:8080/NewPinJi_war_exploded/api/admin/company/${companyId}`, {
    headers: {
      Authorization: 'Bearer ' + token
    }
  });
}