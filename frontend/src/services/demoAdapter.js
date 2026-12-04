import { AxiosError } from 'axios';

const STORAGE_KEY = 'gcb-wmp-pages-demo-v1';
const SESSION_KEY = 'gcb-wmp-pages-demo-session';

const initialState = () => {
  const createdAt = new Date().toISOString();
  return {
    users: [
      { id: 1, fullName: 'Demo Customer', email: 'demo.customer@gcb.local', mobileNumber: '+10000000001', address: 'Local demo address', dateOfBirth: '1995-01-01', active: true, roles: ['ROLE_CUSTOMER'] },
      { id: 2, fullName: 'Demo Receiver', email: 'demo.receiver@gcb.local', mobileNumber: '+10000000002', address: 'Local demo address', dateOfBirth: '1995-01-01', active: true, roles: ['ROLE_CUSTOMER'] },
      { id: 3, fullName: 'Demo Banker', email: 'banker@gcb.local', mobileNumber: '+10000000003', address: 'Local demo address', dateOfBirth: '1980-01-01', active: true, roles: ['ROLE_BANKER'] },
    ],
    accounts: [
      { id: 1, accountNumber: 'GCBDEMO00000000001', type: 'SAVINGS', balance: 12500, status: 'ACTIVE', createdAt, customerId: 1, customerName: 'Demo Customer' },
      { id: 2, accountNumber: 'GCBDEMO00000000002', type: 'SAVINGS', balance: 5000, status: 'ACTIVE', createdAt, customerId: 2, customerName: 'Demo Receiver' },
    ],
    transactions: [],
  };
};

function loadState() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    return saved ? JSON.parse(saved) : initialState();
  } catch {
    return initialState();
  }
}

function saveState(state) { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); }
function currentUser(state) {
  const email = localStorage.getItem(SESSION_KEY);
  return state.users.find(user => user.email === email) || null;
}
function fail(config, status, message) {
  const response = { data: { status, message }, status, statusText: message, headers: {}, config };
  throw new AxiosError(message, status >= 500 ? AxiosError.ERR_BAD_RESPONSE : AxiosError.ERR_BAD_REQUEST, config, null, response);
}
function visibleAccounts(state, user) {
  return user.roles.includes('ROLE_BANKER') ? state.accounts : state.accounts.filter(account => account.customerId === user.id);
}
function visibleTransactions(state, user) {
  if (user.roles.includes('ROLE_BANKER')) return state.transactions;
  const ids = visibleAccounts(state, user).map(account => account.id);
  return state.transactions.filter(tx => ids.includes(tx.sourceAccountId) || ids.includes(tx.destinationAccountId));
}
function dashboard(state, user) {
  if (user.roles.includes('ROLE_BANKER')) {
    return {
      totalCustomers: state.users.filter(x => x.roles.includes('ROLE_CUSTOMER')).length,
      totalAccounts: state.accounts.length,
      totalTransactions: state.transactions.length,
      totalTransactionVolume: state.transactions.reduce((sum, tx) => sum + tx.amount, 0),
      activeAccounts: state.accounts.filter(x => x.status === 'ACTIVE').length,
      inactiveAccounts: state.accounts.filter(x => x.status !== 'ACTIVE').length,
    };
  }
  const accounts = visibleAccounts(state, user);
  return {
    customer: user,
    totalAccounts: accounts.length,
    totalAvailableBalance: accounts.filter(x => x.status === 'ACTIVE').reduce((sum, x) => sum + x.balance, 0),
    accounts,
    recentTransactions: visibleTransactions(state, user).slice(0, 5),
  };
}

export async function demoAdapter(config) {
  await new Promise(resolve => setTimeout(resolve, 120));
  const method = (config.method || 'get').toUpperCase();
  const path = (new URL(config.url, 'https://gcb-demo.local').pathname.replace(/^\/api\/v1(?=\/|$)/, '').replace(/\/$/, '') || '/');
  const body = typeof config.data === 'string' ? JSON.parse(config.data || '{}') : (config.data || {});
  const state = loadState();
  const user = currentUser(state);
  let data;
  let status = 200;

  if (path === '/csrf' && method === 'GET') data = 'pages-demo-csrf-token';
  else if (path === '/auth/login' && method === 'POST') {
    const candidate = state.users.find(item => item.email.toLowerCase() === String(body.email || '').toLowerCase());
    const expected = candidate?.roles.includes('ROLE_BANKER') ? 'Banker123!Change' : 'Customer123!';
    if (!candidate || body.password !== expected) fail(config, 401, 'Check the demo email and password, then try again.');
    localStorage.setItem(SESSION_KEY, candidate.email);
    data = candidate;
  } else if (path === '/auth/register' && method === 'POST') {
    if (state.users.some(item => item.email.toLowerCase() === String(body.email || '').toLowerCase())) fail(config, 409, 'An account already uses that email address.');
    const { password: _ignoredPassword, ...profile } = body;
    data = { id: Math.max(0, ...state.users.map(x => x.id)) + 1, ...profile, active: true, roles: ['ROLE_CUSTOMER'] };
    state.users.push(data); saveState(state); status = 201;
  } else if (path === '/auth/me' && method === 'GET') {
    if (!user) fail(config, 401, 'Sign in to continue.');
    data = user;
  } else if (path === '/auth/logout' && method === 'POST') {
    localStorage.removeItem(SESSION_KEY); data = null; status = 204;
  } else {
    if (!user) fail(config, 401, 'Sign in to continue.');
    const accounts = visibleAccounts(state, user);
    if (path === '/dashboard/customer' && method === 'GET') data = dashboard(state, user);
    else if (path === '/dashboard/banker' && method === 'GET') {
      if (!user.roles.includes('ROLE_BANKER')) fail(config, 403, 'This page is for the demo banker account.');
      data = dashboard(state, user);
    } else if (path === '/accounts' && method === 'GET') data = accounts;
    else if (path === '/accounts' && method === 'POST') {
      const id = Math.max(0, ...state.accounts.map(x => x.id)) + 1;
      data = { id, accountNumber: `GCBDEMO${String(id).padStart(11, '0')}`, type: body.type || 'SAVINGS', balance: 0, status: 'ACTIVE', createdAt: new Date().toISOString(), customerId: user.id, customerName: user.fullName };
      state.accounts.push(data); saveState(state); status = 201;
    } else if (/^\/accounts\/\d+(\/balance)?$/.test(path) && method === 'GET') {
      const id = Number(path.split('/')[2]);
      data = accounts.find(x => x.id === id) || fail(config, 404, 'Account not found.');
    } else if (/^\/accounts\/\d+\/status$/.test(path) && method === 'PUT') {
      if (!user.roles.includes('ROLE_BANKER')) fail(config, 403, 'This action is for the demo banker account.');
      const account = state.accounts.find(x => x.id === Number(path.split('/')[2]));
      if (!account) fail(config, 404, 'Account not found.');
      account.status = body.status; data = account; saveState(state);
    } else if (path === '/customers/me' && method === 'GET') data = user;
    else if (path === '/customers/me' && method === 'PUT') {
      Object.assign(user, body); data = user; saveState(state);
    } else if (path === '/customers' && method === 'GET') {
      if (!user.roles.includes('ROLE_BANKER')) fail(config, 403, 'This page is for the demo banker account.');
      data = state.users.filter(x => x.roles.includes('ROLE_CUSTOMER'));
    } else if (path.startsWith('/customers/') && method === 'GET') {
      data = state.users.find(x => x.id === Number(path.split('/')[2])) || fail(config, 404, 'Customer not found.');
    } else if ((path === '/transactions' || path === '/transactions/recent') && method === 'GET') {
      data = visibleTransactions(state, user);
      if (path.endsWith('/recent')) data = data.slice(0, 5);
    } else if (/^\/transactions\/\d+$/.test(path) && method === 'GET') {
      data = visibleTransactions(state, user).find(x => x.id === Number(path.split('/')[2])) || fail(config, 404, 'Transaction not found.');
    } else if (path === '/transfers' && method === 'POST') {
      const source = accounts.find(x => x.id === Number(body.sourceAccountId));
      const destination = state.accounts.find(x => x.accountNumber === String(body.destinationAccountNumber || '').trim());
      const amount = Number(body.amount);
      if (!source || !destination) fail(config, 404, 'Choose valid source and destination accounts.');
      if (source.id === destination.id) fail(config, 400, 'Source and destination accounts must differ.');
      if (source.status !== 'ACTIVE' || destination.status !== 'ACTIVE') fail(config, 400, 'Both accounts must be active.');
      if (!Number.isFinite(amount) || amount <= 0 || Math.round(amount * 100) !== amount * 100) fail(config, 400, 'Enter a valid amount with up to two decimal places.');
      if (source.balance < amount) fail(config, 400, 'Insufficient demo balance.');
      source.balance = Number((source.balance - amount).toFixed(2));
      destination.balance = Number((destination.balance + amount).toFixed(2));
      data = { id: state.transactions.length + 1, referenceNumber: `GCB-${crypto.randomUUID()}`, sourceAccountId: source.id, sourceAccountNumber: source.accountNumber, destinationAccountId: destination.id, destinationAccountNumber: destination.accountNumber, amount, status: 'COMPLETED', description: body.description || '', createdAt: new Date().toISOString() };
      state.transactions.unshift(data); saveState(state); status = 201;
    } else if (path.startsWith('/transfers/') && method === 'GET') {
      data = visibleTransactions(state, user).find(x => x.referenceNumber === decodeURIComponent(path.slice('/transfers/'.length))) || fail(config, 404, 'Transfer not found.');
    } else fail(config, 404, 'That demo endpoint is not available.');
  }

  return { data, status, statusText: 'OK', headers: {}, config, request: null };
}
