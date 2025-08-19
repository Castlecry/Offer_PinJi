import request from '../utils/request'
import axios from 'axios';


// 获取公司职位列表
export function getCompanyJobList(token) {
  return axios.get('http://localhost:8080/NewPinJi_war_exploded/api/jobs/company', {
    headers: {
      Authorization: 'Bearer ' + token
    }
  });
}



// 新增职位
export function addJob(data, token) {
  return axios.post('http://localhost:8080/NewPinJi_war_exploded/api/jobs/create', data, {
    headers: {
      Authorization: 'Bearer ' + token,
      'Content-Type': 'application/json'
    }
  });
}


// 编辑职位
export function updateJob(data, token) {
  return axios.post('http://localhost:8080/NewPinJi_war_exploded/api/jobs/update', data, {
    headers: {
      Authorization: 'Bearer ' + token,
      'Content-Type': 'application/json'
    }
  });
}

// 删除职位
export function deleteJob(id, token) {
  return axios.delete(`http://localhost:8080/NewPinJi_war_exploded/api/jobs/${id}`, {
    headers: {
      Authorization: 'Bearer ' + token,
      'Content-Type': 'application/json'
    }
  });
}