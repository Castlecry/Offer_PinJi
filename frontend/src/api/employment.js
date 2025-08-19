import axios from 'axios';
// 获取活跃职位列表

export function getActiveJobs() {
    return axios.get('http://localhost:8080/NewPinJi_war_exploded/api/jobs/list');
}

// 获取某个岗位详情
export function getJobDetail(jobId) {
    return axios.get(`http://localhost:8080/NewPinJi_war_exploded/api/jobs/${jobId}`);
}

//用户新增申请
export function applyJob(jobId, token) {
    return axios.post(
        'http://localhost:8080/NewPinJi_war_exploded/api/job_applications',
        { jobId }, // 请求体参数
        {
            headers: {
                Authorization: 'Bearer ' + token, // 认证头
                'Content-Type': 'application/json' // 内容类型
            }
        }
    );
}