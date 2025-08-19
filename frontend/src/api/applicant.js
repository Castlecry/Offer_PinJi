// src/api/applicant.js
import axios from 'axios';

// 获取某职位的所有申请
export function getJobApplicationsByJobId(jobId, token) {
  return axios.get(`http://localhost:8080/NewPinJi_war_exploded/api/job_applications/job/${jobId}`, {
    headers: {
      Authorization: 'Bearer ' + token,
      'Content-Type': 'application/json'
    }
  });
}
// 审核职位申请
export const reviewJobApplication = (jobApplicationId, status, reviewNotes, token) => {
    return axios.patch(
        `http://localhost:8080/NewPinJi_war_exploded/api/job_applications/${jobApplicationId}/status`,
        {
            status: status,
            reviewNotes: reviewNotes
        },
        {
            headers: {
                'Authorization': 'Bearer ' + token,
            }
        }
    );
}


// 获取简历URL（根据userId）
// 获取用户简历（后端返回 PDF 二进制数据）
// 获取用户简历（后端返回 PDF 二进制数据）
export const getResumeUrlByUserId = (userId) => {
    return axios.post(
        'http://localhost:8080/NewPinJi_war_exploded/api/getresume', // 你的后端接口地址
        { userId: userId }, // 请求参数（保持不变）
        {
            responseType: 'blob' // 关键：指定响应类型为二进制 Blob
        }
    );
};