// Application wiring: navigation, views, actions.
(() => {
  const { schema, api, ui } = SC, { $ } = ui;
  let current = 'overview', rows = [];
  const res = () => schema.find(r => r.n === current);

  function setConn(state) { const c = $('conn'); c.className = 'pill ' + (state === 'ok' ? 'ok' : state === 'bad' ? 'bad' : ''); c.textContent = api.demo ? 'Demo data' : state === 'ok' ? 'Live API' : state === 'bad' ? 'Offline' : 'Connecting…'; }
  function renderNav() {
    const groups = [...new Set(schema.map(r => r.g))];
    $('nav').innerHTML = `<button data-n="overview" class="${current === 'overview' ? 'on' : ''}">Overview</button>` +
      groups.map(g => `<h4>${g}</h4>` + schema.filter(r => r.g === g).map(r => `<button data-n="${r.n}" class="${current === r.n ? 'on' : ''}">${r.l}</button>`).join('')).join('');
  }
  function go(n) { current = n; renderNav(); load(); }
  $('nav').onclick = e => { const b = e.target.closest('button[data-n]'); if (b) go(b.dataset.n); };

  function errorPanel(e) {
    setConn('bad');
    $('view').innerHTML = `<div class="msg e">${ui.esc(e.message)}<br><br><button class="btn" id="retry">Retry</button> <button class="btn primary" id="useDemo">Use demo data</button></div>`;
    $('retry').onclick = load; $('useDemo').onclick = () => setDemo(true);
  }
  function setDemo(on) {
    api.demo = on; $('demoBtn').textContent = on ? 'Use live API' : 'Demo mode';
    ui.banner(on ? 'Demo mode: changes live only in this tab and are lost on refresh.' : ''); load();
  }
  $('demoBtn').onclick = () => setDemo(!api.demo);

  async function load() {
    setConn(); $('view').innerHTML = '<div class="msg">Loading…</div>';
    try { current === 'overview' ? await overview() : await resource(); }
    catch (e) { errorPanel(e); }
  }

  async function overview() {
    const list = schema.filter(r => !r.view);
    const results = await Promise.allSettled(list.map(r => api.list(r)));
    if (results.every(x => x.status === 'rejected')) throw results[0].reason;
    setConn('ok');
    $('view').innerHTML = '<div class="head"><h2>Overview</h2></div><div class="cards">' + list.map((r, i) =>
      `<button class="stat" data-go="${r.n}"><b>${results[i].status === 'fulfilled' ? results[i].value.length : '–'}</b><span>${r.l}</span></button>`).join('') + '</div>';
    $('view').querySelectorAll('[data-go]').forEach(b => b.onclick = () => go(b.dataset.go));
  }

  async function resource() {
    const r = res(); rows = await api.list(r);
    if (!Array.isArray(rows)) throw new Error('Unexpected response: expected a list.');
    setConn('ok');
    $('view').innerHTML = `<div class="head"><h2>${r.l}</h2><input id="q" placeholder="Filter…">
      <button class="btn" id="refresh">Refresh</button>${r.avail ? '<button class="btn" id="avail">Check availability</button>' : ''}${r.view ? '' : '<button class="btn primary" id="add">+ Add</button>'}</div><div id="tbl"></div>`;
    const draw = () => $('tbl').innerHTML = ui.table(r, rows, $('q').value);
    draw(); $('q').oninput = draw; $('refresh').onclick = load;
    if ($('add')) $('add').onclick = () => editForm();
    if ($('avail')) $('avail').onclick = availForm;
    $('tbl').onclick = e => {
      const b = e.target.closest('[data-act]'); if (!b) return; const row = rows[b.dataset.i];
      if (b.dataset.act === 'edit') editForm(row);
      else if (confirm('Delete this record?')) act(() => api.remove(r, row), 'Deleted');
    };
    $('tbl').onchange = e => { const s = e.target.closest('.st'); if (s) act(() => api.status(r, rows[s.dataset.i], s.value), 'Status updated'); };
  }

  async function act(fn, ok) {
    try { await fn(); ui.toast(ok); } catch (e) { ui.toast(e.message, true); }
    load();
  }

  function editForm(row) {
    const r = res(), editing = !!row;
    const fields = r.f.filter(f => !f.ro && !(r.auto && f.n === r.keys[0]));
    ui.form((editing ? 'Edit ' : 'Add ') + r.l, fields, row, editing ? r.keys : null, async () => {
      const o = ui.read(fields);
      if (editing) { r.keys.forEach(k => o[k] = row[k]); await api.update(r, o); } else await api.create(r, o);
      ui.close(); ui.toast(editing ? 'Updated' : 'Created'); load();
    });
  }
  function availForm() {
    ui.form('Check availability', SC.availFields, { resourceType: 'Classroom' }, null, async () => {
      const q = ui.read(SC.availFields);
      if (q.startTime >= q.endTime) throw new Error('End time must be later than start time.');
      const r = await api.availability(q);
      ui.setFeedback(r.available ? '✓ Available' : '✗ Not available', r.available);
    });
  }

  renderNav(); load();
})();
