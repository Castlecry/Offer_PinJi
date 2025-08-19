
import axios from 'axios'

// 获取企业所有信息
export function getCompanyAllInfo(token) {
  return axios.get('http://localhost:8080/NewPinJi_war_exploded/api/company/info', {
    headers: {
      Authorization: 'Bearer ' + token
    }
  })
}

// 修改企业信息
export function updateCompanyAllInfo(data, token) {
  return axios.put('http://localhost:8080/NewPinJi_war_exploded/api/company/info', data, {
    headers: {
      Authorization: 'Bearer ' + token,
      'Content-Type': 'application/json'
    }
  })
}

