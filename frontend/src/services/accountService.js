import api from './api';
export const accountService={list:async()=>(await api.get('/accounts')).data,create:async type=>(await api.post('/accounts',{type})).data,get:async id=>(await api.get(`/accounts/${id}`)).data,updateStatus:async(id,status)=>(await api.put(`/accounts/${id}/status`,{status})).data};
