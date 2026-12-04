import api from './api';
export const transactionService={list:async()=>(await api.get('/transactions')).data,recent:async()=>(await api.get('/transactions/recent')).data,get:async id=>(await api.get(`/transactions/${id}`)).data};
