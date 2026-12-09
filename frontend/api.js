// Single gateway to the backend. Everything else calls SC.api.* only.
window.SC = window.SC || {};
SC.api = (() => {
  const enc = encodeURIComponent;
  const api = { demo: false };

  async function http(method, path, body) {
    const ctl = new AbortController(), timer = setTimeout(() => ctl.abort(), REQUEST_TIMEOUT_MS);
    try {
      const res = await fetch(API_URL.replace(/\/+$/, '') + path, {
        method, signal: ctl.signal,
        headers: body ? { 'Content-Type': 'application/json' } : {},
        body: body ? JSON.stringify(body) : undefined
      });
      if (res.status === 204) return null;
      const text = await res.text(); let json = null;
      try { json = JSON.parse(text); } catch {}
      if (!res.ok) {
        const e = json && json.error;
        throw new Error(e ? `${e.code}: ${e.message}${e.details && e.details.length ? ' — ' + e.details.map(d => typeof d === 'string' ? d : JSON.stringify(d)).join('; ') : ''}` : `HTTP ${res.status}`);
      }
      return json;
    } catch (e) {
      if (e.name === 'AbortError') throw Object.assign(new Error('Request timed out.'), { net: 1 });
      if (e instanceof TypeError) throw Object.assign(new Error(`Cannot reach ${API_URL}. Is the backend running, and does it allow CORS?`), { net: 1 });
      throw e;
    } finally { clearTimeout(timer); }
  }

  const itemUrl = (r, row) => r.item ? r.item(row) : r.path + '/' + r.keys.map(k => enc(row[k])).join('/');

  api.list   = r => api.demo ? SC.mock.run('list', r) : http('GET', r.path);
  api.create = (r, o) => {
    if (api.demo) return SC.mock.run('create', r, o);
    const b = { ...o }; (r.omitOnCreate || []).forEach(k => delete b[k]); if (r.auto) delete b[r.keys[0]];
    return http('POST', r.create ? r.create(o) : r.path, b);
  };
  api.update = (r, o) => {
    if (api.demo) return SC.mock.run('update', r, o);
    const b = { ...o }; delete b.bookingStatus;
    return http('PUT', itemUrl(r, o), b);
  };
  api.status = (r, row, s) => api.demo ? SC.mock.run('status', r, row, s) : http('PATCH', itemUrl(r, row) + '/status', { status: s });
  api.remove = (r, row) => api.demo ? SC.mock.run('delete', r, row) : http('DELETE', itemUrl(r, row));
  api.availability = q => api.demo ? SC.mock.avail(q) : http('GET', '/bookings/availability?' + new URLSearchParams(q));
  return api;
})();
