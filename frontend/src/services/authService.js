import api from './api';
export const authService={csrf:()=>api.get('/csrf'),login:async body=>(await api.post('/auth/login',body)).data,register:async body=>(await api.post('/auth/register',body)).data,logout:()=>api.post('/auth/logout'),me:async()=>(await api.get('/auth/me')).data};
