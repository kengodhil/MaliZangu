/* Mali Zangu API client — JWT on every request */
const API = {
  base: '',
  tokenKey: 'mz_token',
  userKey: 'mz_user',

  getToken() { return localStorage.getItem(this.tokenKey); },
  setAuth(token, user) {
    if (!token) throw new Error('No access token received');
    localStorage.setItem(this.tokenKey, token);
    if (user) localStorage.setItem(this.userKey, JSON.stringify(user));
  },
  clearAuth() {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.userKey);
  },
  getUser() {
    try { return JSON.parse(localStorage.getItem(this.userKey) || 'null'); } catch { return null; }
  },
  isLoggedIn() { return !!this.getToken(); },

  extractAuth(res) {
    const payload = res && (res.data != null ? res.data : res);
    const token =
      (payload && (payload.accessToken || payload.access_token || payload.token)) ||
      (res && (res.accessToken || res.token));
    if (!token) {
      throw new Error((res && res.message) || 'Sign-in failed. Please try again.');
    }
    const user = {
      userId: payload.userId,
      email: payload.email,
      fullName: payload.fullName,
      roles: payload.roles || []
    };
    return { token, user };
  },

  async request(path, options = {}) {
    const headers = Object.assign({}, options.headers || {});
    if (!(options.body instanceof FormData)) {
      headers['Content-Type'] = headers['Content-Type'] || 'application/json';
    }
    const token = this.getToken();
    if (token) headers['Authorization'] = 'Bearer ' + token;

    const res = await fetch(this.base + path, { ...options, headers, cache: options.cache || 'no-store' });
    const text = await res.text();
    let data = null;
    try { data = text ? JSON.parse(text) : null; } catch { data = { message: text }; }

    if (res.status === 401 || res.status === 403) {
      this.clearAuth();
      if (!location.pathname.endsWith('/login.html') && !location.pathname.endsWith('/register.html')) {
        location.replace('/login.html');
      }
      throw new Error((data && data.message) || 'Session expired. Please sign in again.');
    }

    if (!res.ok) {
      const msg = (data && (data.message || data.error)) || ('Request failed (' + res.status + ')');
      throw new Error(typeof msg === 'string' ? msg : JSON.stringify(msg));
    }
    return data;
  },

  async validateSession() {
    if (!this.getToken()) return false;
    try {
      const res = await this.request('/api/v1/auth/me');
      const profile = res.data || res;
      if (profile && (profile.email || profile.fullName)) {
        this.setAuth(this.getToken(), {
          userId: profile.id || profile.userId,
          email: profile.email,
          fullName: profile.fullName,
          roles: profile.roles || []
        });
      }
      return true;
    } catch {
      this.clearAuth();
      return false;
    }
  },

  register(body) {
    return this.request('/api/v1/auth/register', { method: 'POST', body: JSON.stringify(body) });
  },
  login(body) {
    return this.request('/api/v1/auth/login', { method: 'POST', body: JSON.stringify(body) });
  },
  me() { return this.request('/api/v1/auth/me'); },
  updateProfile(body) {
    return this.request('/api/v1/auth/me', { method: 'PUT', body: JSON.stringify(body) });
  },

  listProperties(region) {
    const q = region ? ('?region=' + encodeURIComponent(region)) : '';
    return this.request('/api/v1/properties' + q);
  },
  createProperty(body) {
    return this.request('/api/v1/properties', { method: 'POST', body: JSON.stringify(body) });
  },
  uploadPropertyMedia(propertyId, file, kind) {
    const fd = new FormData();
    fd.append('file', file);
    fd.append('kind', kind || 'image');
    return this.request('/api/v1/properties/' + propertyId + '/media', { method: 'POST', body: fd });
  },
  mapConfig() { return this.request('/api/v1/system/map-config'); },
  geojson() {
    return this.request('/api/v1/properties/geojson').then(data => {
      if (typeof data === 'string') {
        try { return JSON.parse(data); } catch { return { type: 'FeatureCollection', features: [] }; }
      }
      if (data && data.data && data.data.features) return data.data;
      if (data && data.features) return data;
      return data || { type: 'FeatureCollection', features: [] };
    });
  },

  listTenants() { return this.request('/api/v1/tenants'); },
  createTenant(body) {
    return this.request('/api/v1/tenants', { method: 'POST', body: JSON.stringify(body) });
  },

  listContracts() { return this.request('/api/v1/contracts'); },
  createContract(body) {
    return this.request('/api/v1/contracts', { method: 'POST', body: JSON.stringify(body) });
  },
  uploadContractDoc(contractId, file) {
    const fd = new FormData();
    fd.append('file', file);
    return this.request('/api/v1/contracts/' + contractId + '/document', { method: 'POST', body: fd });
  }
};

function showAlert(el, message, type) {
  if (!el) return;
  el.textContent = message;
  el.className = 'alert show ' + (type === 'error' || type === 'err' ? 'error' : 'ok');
}

function requireAuth() {
  if (!API.isLoggedIn()) {
    location.replace('/login.html');
    return false;
  }
  return true;
}
