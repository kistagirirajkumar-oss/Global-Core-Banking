import axios from 'axios';
const api=axios.create({baseURL:'/api/v1',withCredentials:true,withXSRFToken:true,xsrfCookieName:'XSRF-TOKEN',xsrfHeaderName:'X-XSRF-TOKEN'});
api.interceptors.response.use(r=>r,e=>{const message=e.response?.data?.message||e.message||'Request failed';return Promise.reject(new Error(message));});
export default api;
