// ../api/config/employer.js

// 导入axios（如果项目中已全局配置axios，可直接使用全局实例）
import request from '../../utils/request'; // 假设项目中封装了全局axios实例
import {getToken} from '../../utils/auth';
import axios from 'axios';


// 其他与雇主/投递相关的API方法也可在此添加
// 例如：获取公司详情、投递简历等
export const deliverResume = (data) => {
    return request({
        url: '/api/resumes/deliver',
        method: 'post',
        data
    });
};

/**
 * 提交简历数据到后端
 * @param {Object} data - 简历数据
 * @returns {Promise}
 */
export const submitResume = (data) => {
    return request({
        url: '/api/resume/submit', // 后端实际接口地址
        method: 'post',
        data: {
            // 这里的结构要和后端控制器接收的参数匹配
            name: data.basicInfo.name,
            gender: data.basicInfo.gender,
            phone: data.basicInfo.phone,
            email: data.basicInfo.email,
            intention: data.basicInfo.intention,
            education: data.education,
            workExperience: data.work,
            skills: data.skills
        }
    });
};

/**
 * 提交用户信息修改（个人信息 + 密码）
 * @param {Object} data - 请求体
 * @param {string} data.realName - 真实姓名
 * @param {string} data.gender - 性别
 * @param {string} data.birthday - 生日
 * @param {string} data.phone - 手机号
 * @param {string} data.email - 邮箱
 * @param {string} data.oldPassword - 原密码（可选，修改密码时必填）
 * @param {string} data.newPassword - 新密码（可选，不填则密码不变）
 * @returns {Promise}
 */
export const updateUserProfile = (data, token) => {
    return axios.put('http://localhost:8080/NewPinJi_war_exploded/api/user/modify',
        data, // 请求体数据
        {
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + token
            }
        }
    )
};



export const getUserProfile = (token) => {
    if (!token) {
        console.error('Error: Token is missing for getUserProfile request.');
        throw new Error('Token is required');
    }

    return axios.get('http://localhost:8080/NewPinJi_war_exploded/api/user', {
        headers: {
            Authorization: 'Bearer ' + token
        }
    });
};


// 获取简历投递记录的方法，参数为 token
export const getDeliverRecords = (token) => {
    return axios.get('http://localhost:8080/NewPinJi_war_exploded/api/job_applications/user', {
        headers: {
            Authorization: 'Bearer ' + token
        }
    });
};

// 删除简历投递记录的方法，参数为 jobId
export const deleteDeliverRecord = (id,token) => {
    return axios.delete(`http://localhost:8080/NewPinJi_war_exploded/api/job_applications/${id}`, {
        headers: {
            Authorization: 'Bearer ' + token
        }
    });
};