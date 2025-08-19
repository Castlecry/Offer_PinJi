// /**
//  * 项目总api管理
//  */
// import request from "./request.js";
//
//
// export default {
//     // 登录
//
//     login: (data) => request({
//         url: '/auth/login',
//         method: 'post',
//         data: data
//     }),
//
//
//     // 注册
//     sign: (data) => request({
//       url: '/auth/signup',
//       method: 'post',
//       data: data
//     }),
//
//     // 获取产品列表
//     getProductList: (data) => request({
//         url: '/product/',
//         method: 'get',
//         data: data
//     }),
//
//     // 获取岗位种类
//     getCategory: () => request({
//         url: '/category/',
//         method: 'get',
//     }),
//
//     // 获取城市列表
//     getCity: () => request({
//         url: '/city/',
//         method: 'get',
//     }),
//
//     // 获取岗位信息
//     getJobList: (data) => request({
//         url: '/jobs/list',
//         method: 'post',
//         data: data,
//     }),
//
//
//
//     testAPI: (data) => {
//         console.log(data, typeof data)
//         return request({
//             url: '/test/',
//             method: 'post',
//             data
//         })
//     },
//     // 获取某个岗位详情
//     getJobDetail: (id) => request({
//         url: `/jobs/${id}`,
//         method: 'get',
//     }),
//
//     // 获取活跃职位列表
//     getActiveJobs: () => request({
//         url: '/jobs/list',
//         method: 'get',
//         data: data
//     }),
//     // 获取本公司职位列表
//     getCompanyJobs: (data) => request({
//         url: '/jobs/company',
//         method: 'get',
//         data: data
//     }),
//     // 更新申请状态
//     // updateApplicationStatus: (applicationId, status) => request({
//     //     url: `/api/applications/${applicationId}/status`,
//     //     method: 'put',
//     //     data: { status }
//     // }),
//     // 用户投递职位申请
//     applyJob: (jobId, token) => request({
//         url: '/job_applications',
//         method: 'post',
//         headers: {
//             'Authorization': `Bearer ${token}`,
//             'Content-Type': 'application/json'
//         },
//         data: { jobId }
//     }),
// }

/**
 * 项目总api管理
 */
import request from "./request.js";


export default {
    // 登录

    login: (data) => request({
        url: '/auth/login',
        method: 'post',
        data: data
    }),


    // 注册
    sign: (data) => request({
        url: '/auth/signup',
        method: 'post',
        data: data
    }),

    // 获取产品列表
    getProductList: (data) => request({
        url: '/product/',
        method: 'get',
        data: data
    }),

    // 获取岗位种类
    getCategory: () => request({
        url: '/category/',
        method: 'get',
    }),

    // 获取城市列表
    getCity: () => request({
        url: '/city/',
        method: 'get',
    }),

    // 获取岗位信息
    getJobList: (data) => request({
        url: '/jobs/list',
        method: 'post',
        data: data,
    }),



    testAPI: (data) => {
        console.log(data, typeof data)
        return request({
            url: '/test/',
            method: 'post',
            data
        })
    },



}