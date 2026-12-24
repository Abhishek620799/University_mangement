const UMS = (() => {
  const urlApi = new URLSearchParams(window.location.search).get('api');
  if (urlApi) {
    localStorage.setItem('ums_api_base', urlApi.replace(/\/+$/, ''));
  }
  const savedApi = (localStorage.getItem('ums_api_base') || '').replace(/\/+$/, '');
  const isGitHubPages = window.location.hostname.endsWith('.github.io');
  const BASE = savedApi
    || (!isGitHubPages && window.location.origin.startsWith('http')
      ? window.location.origin
      : 'http://localhost:8007');

  const getToken = () => localStorage.getItem('ums_token') || '';
  const getRefreshToken = () => localStorage.getItem('ums_refresh') || '';
  const getUser = () => {
    try { return JSON.parse(localStorage.getItem('ums_user') || 'null'); }
    catch { return null; }
  };

  const saveSession = (auth) => {
    if (!auth) return;
    localStorage.setItem('ums_token', auth.accessToken || '');
    localStorage.setItem('ums_refresh', auth.refreshToken || '');
    localStorage.setItem('ums_user', JSON.stringify(auth.user || null));
  };

  const clearSession = () => {
    localStorage.removeItem('ums_token');
    localStorage.removeItem('ums_refresh');
    localStorage.removeItem('ums_user');
  };

  const redirectByRole = (role) => {
    if (role === 'SUPER_ADMIN' || role === 'ADMIN') window.location.href = 'admin.html';
    else if (role === 'FACULTY') window.location.href = 'faculty.html';
    else if (role === 'STUDENT') window.location.href = 'student.html';
    else window.location.href = 'index.html';
  };

  const requireAuth = (allowedRoles) => {
    const token = getToken();
    const user = getUser();
    if (!token || !user) {
      window.location.href = 'index.html';
      return null;
    }
    if (allowedRoles && !allowedRoles.includes(user.role)) {
      toast('Access denied for role: ' + user.role, false);
      redirectByRole(user.role);
      return null;
    }
    return user;
  };

  const toast = (msg, ok = true) => {
    let el = document.getElementById('umsToast');
    if (!el) {
      el = document.createElement('div');
      el.id = 'umsToast';
      el.className = 'toast';
      document.body.appendChild(el);
    }
    el.textContent = msg;
    el.className = 'toast show ' + (ok ? 'ok' : 'err');
    clearTimeout(el._t);
    el._t = setTimeout(() => el.classList.remove('show'), 3200);
  };

  const logApi = (method, path, status, payload) => {
    const summary = document.getElementById('apiLogSummary');
    const pre = document.getElementById('apiLogBody');
    if (summary) summary.textContent = `Last API: ${method} ${path}  →  ${status}`;
    if (pre) pre.textContent = typeof payload === 'string' ? payload : JSON.stringify(payload, null, 2);
  };

  const api = async (method, path, body = null, opts = {}) => {
    const headers = {};
    const token = getToken();
    if (token && !opts.noAuth) headers['Authorization'] = 'Bearer ' + token;

    const init = { method, headers };
    if (body instanceof FormData) {
      init.body = body;
    } else if (body !== null && method !== 'GET' && method !== 'DELETE') {
      headers['Content-Type'] = 'application/json';
      init.body = JSON.stringify(body);
    }

    const res = await fetch(BASE + path, init);
    const text = await res.text();
    let json = null;
    try { json = text ? JSON.parse(text) : null; } catch { json = { message: text }; }
    logApi(method, path, res.status + ' ' + res.statusText, json || text);

    if (!res.ok) {
      const msg = (json && (json.message || json.error)) || `Request failed (${res.status})`;
      if (json && json.errors && typeof json.errors === 'object') {
        const firstErr = Object.entries(json.errors).map(([k, v]) => `${k}: ${v}`).join(', ');
        throw new Error(firstErr || msg);
      }
      throw new Error(msg);
    }
    return json;
  };

  const formObj = (form) => {
    const obj = {};
    new FormData(form).forEach((v, k) => {
      if (v === '') return;
      const el = form.querySelector(`[name="${k}"]`);
      if (el && el.type === 'number') obj[k] = Number(v);
      else if (el && el.type === 'checkbox') obj[k] = el.checked;
      else obj[k] = v;
    });
    return obj;
  };

  const esc = (v) => String(v ?? '')
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

  const badge = (status) => {
    const s = String(status || '').toUpperCase();
    const cls = s.toLowerCase();
    return `<span class="badge ${esc(cls)}">${esc(s || '-')}</span>`;
  };

  const fmtDate = (v) => {
    if (!v) return '-';
    return String(v).replace('T', ' ').slice(0, 16);
  };

  const listData = (resp) => {
    if (!resp) return [];
    const d = resp.data;
    if (Array.isArray(d)) return d;
    if (d && Array.isArray(d.content)) return d.content;
    return [];
  };

  const logout = async () => {
    try {
      const rt = getRefreshToken();
      if (rt) await api('POST', '/api/auth/logout', { refreshToken: rt }, { noAuth: true });
    } catch {}
    clearSession();
    window.location.href = 'index.html';
  };

  const initTabs = (onTab) => {
    document.querySelectorAll('.nav-btn[data-section]').forEach(btn => {
      btn.addEventListener('click', () => {
        document.querySelectorAll('.nav-btn[data-section]').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
        btn.classList.add('active');
        const id = btn.dataset.section;
        document.getElementById('sec-' + id)?.classList.add('active');
        const title = document.getElementById('pageTitle');
        if (title) title.textContent = btn.dataset.title || btn.textContent.trim();
        if (onTab) onTab(id);
      });
    });
  };

  const initUserChip = (user) => {
    const nameEl = document.getElementById('userName');
    const emailEl = document.getElementById('userEmail');
    const roleEl = document.getElementById('userRole');
    if (nameEl) nameEl.textContent = user.fullName || 'User';
    if (emailEl) emailEl.textContent = user.email || '';
    if (roleEl) roleEl.textContent = user.role || '';
  };

  const initApiDrawer = () => {
    const bar = document.getElementById('apiDrawerBar');
    const drawer = document.getElementById('apiDrawer');
    if (bar && drawer) bar.addEventListener('click', () => drawer.classList.toggle('open'));
  };

  const fillDepartmentSelect = async (selectId, includeEmpty = true) => {
    const sel = document.getElementById(selectId);
    if (!sel) return;
    try {
      const res = await api('GET', '/api/public/departments?size=100', null, { noAuth: true });
      const items = listData(res);
      sel.innerHTML = (includeEmpty ? '<option value="">-- Select Department --</option>' : '') +
        items.map(d => `<option value="${d.id}">${esc(d.name)} (${esc(d.code)})</option>`).join('');
    } catch {}
  };

  const downloadPdf = async (path, filename) => {
    const res = await fetch(BASE + path, {
      headers: { 'Authorization': 'Bearer ' + getToken() }
    });
    if (!res.ok) {
      const txt = await res.text();
      logApi('GET', path, res.status, txt);
      throw new Error('Could not download PDF (' + res.status + ')');
    }
    const blob = await res.blob();
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = filename;
    a.click();
    logApi('GET', path, '200 OK', 'PDF downloaded: ' + filename);
  };

  const refreshSession = async () => {
    const rt = getRefreshToken();
    if (!rt) throw new Error('No refresh token found. Please sign in again.');
    const res = await api('POST', '/api/auth/refresh', { refreshToken: rt }, { noAuth: true });
    saveSession(res.data);
    toast('Access token refreshed!');
    return res;
  };

  return {
    BASE, getToken, getRefreshToken, getUser, saveSession, clearSession,
    redirectByRole, requireAuth, toast, api, formObj, esc, badge, fmtDate,
    listData, logout, refreshSession, initTabs, initUserChip, initApiDrawer, fillDepartmentSelect, downloadPdf
  };
})();
