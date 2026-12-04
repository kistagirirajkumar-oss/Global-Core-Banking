import api from './api';
export const transferService={send:async(body,key=crypto.randomUUID())=>(await api.post('/transfers',body,{'headers':{'Idempotency-Key':key}})).data,get:async ref=>(await api.get(`/transfers/${ref}`)).data};
