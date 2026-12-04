import axios from 'axios';
import { demoAdapter } from './demoAdapter';
const api=axios.create({baseURL:'/api/v1',withCredentials:true,withXSRFToken:true,xsrfCookieName:'XSRF-TOKEN',xsrfHeaderName:'X-XSRF-TOKEN',...(import.meta.env.VITE_DEMO_MODE==='true'?{adapter:demoAdapter}:{})});
api.interceptors.response.use(r=>r,e=>{const message=e.response?.data?.message||e.message||'Request failed';return Promise.reject(new Error(message));});
export default api;
