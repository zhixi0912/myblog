import axios from "axios";
// import storage from '@/utils/storage'
import router from '@/router';
// import { ElNotification } from 'element-plus'

const service = axios.create({
    baseURL: import.meta.env.VITE_APP_BASE_API,
    // baseURL: 'http://43.139.138.4:9500',
    timeout: 5000,
    headers: { 'Content-Type': 'application/json;charset=utf-8' }
})

service.interceptors.request.use(config => {
    // const token = storage.ss.get("token")
    // if (token) {
    //     config.headers.Authorization = "Bearer " +token
    // }
    return config
},error => {
    console.log(error)
    return Promise.reject(error)
})

service.interceptors.response.use(response => {
    // console.log('response-->', response)
    return response.data
},error =>{
    console.log('403', error)
    // return Promise.reject(error)
    // 令失败的响应为error
    let {
        response
    } = error;
    // 如果存在服务器响应
    if (response) {
        // =>服务器最起码返回结果了
        switch(response.status){
            case 401: // =>权限 未登录状态
            	// 这里可以做一些401的操作
                // break;
                router.push('/login')
                errMsg(response.data)
            case 403: // => 服务器拒绝执行（token过期）
            	// 这里可以做一些状态码为403的操作
                errMsg(response.data)
                break;
            case 404: // => 找不到页面
            	// 这里可以做一些状态码为404的操作
                errMsg(response.data)
                break;
        }
    } else {
        // =>服务器连结果都没返回
        if (window.navigator.onLine) {
            // 断网处理：可以跳转到断网页面，（可以多创建一个断网的页面）
            router.push('/login')
            // return;
        }
        return Promise.reject(error);
    }
})

const errMsg = (data) => {
    console.log(data)
//     ElNotification({
//         title: '错误' + data.code,
//         message: data.message + '，请重新登录！',
//         type: 'error'
//     })
}
export default service