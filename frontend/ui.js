// Presentation helpers: escaping, toasts, tables, modal forms.
window.SC = window.SC || {};
SC.ui = (() => {
  const $ = id => document.getElementById(id);
  const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const label = s => s.replace(/([A-Z])/g, ' $1').replace(/^./, c => c.toUpperCase());
  const GOOD = /^(active|available|approved|completed|ongoing)$/i, BAD = /^(inactive|unavailable|rejected|cancelled)$/i, WARN = /^(pending|maintenance|in use|scheduled)$/i;

  function toast(msg, err) {
    const d = document.createElement('div'); d.className = 't' + (err ? ' e' : ''); d.textContent = msg;
    $('toast').append(d); setTimeout(() => d.remove(), err ? 6000 : 2500);
  }
  function banner(msg) { $('ban').className = msg ? 'on' : ''; $('ban').textContent = msg || ''; }

  function cell(res, col, row, idx) {
    const v = row[col];
    if (res.st && col === 'status')
      return `<select class="st" data-i="${idx}">${res.st.map(o => `<option ${o === v ? 'selected' : ''}>${o}</option>`).join('')}</select>`;
    if (/status$/i.test(col) && v) return `<span class="badge ${GOOD.test(v) ? 'g' : BAD.test(v) ? 'r' : WARN.test(v) ? 'y' : ''}">${esc(v)}</span>`;
    return esc(v);
  }
  function table(res, rows, filter) {
    const f = (filter || '').toLowerCase();
    const shown = rows.map((r, i) => [r, i]).filter(([r]) => !f || JSON.stringify(r).toLowerCase().includes(f));
    if (!shown.length) return '<div class="msg">No records found.</div>';
    const cols = res.f ? res.f.map(x => x.n) : [...new Set(rows.flatMap(Object.keys))];
    return '<div class="tw"><table><thead><tr>' + cols.map(c => `<th>${label(c)}</th>`).join('') + (res.view ? '' : '<th></th>') + '</tr></thead><tbody>' +
      shown.map(([r, i]) => '<tr>' + cols.map(c => `<td>${cell(res, c, r, i)}</td>`).join('') +
        (res.view ? '' : `<td class="act"><button class="btn sm" data-act="edit" data-i="${i}">Edit</button><button class="btn sm danger" data-act="del" data-i="${i}">Delete</button></td>`) + '</tr>').join('') +
      '</tbody></table></div>';
  }

  // ----- modal form -----
  let onSubmit = null;
  function form(title, fields, values, lock, submit) {
    $('dt').textContent = title; $('fe').textContent = ''; onSubmit = submit;
    $('ff').innerHTML = fields.map(f => {
      const v = values?.[f.n] ?? '', dis = lock && lock.includes(f.n) ? 'disabled' : '', req = f.r ? 'required' : '';
      const input = f.o
        ? `<select name="${f.n}" ${dis} ${req}><option value=""></option>${f.o.map(o => `<option ${o === v ? 'selected' : ''}>${o}</option>`).join('')}</select>`
        : `<input name="${f.n}" ${dis} ${req} value="${esc(v)}" type="${{ n:'number', d:'date', t:'time' }[f.t] || 'text'}" ${f.t === 't' ? 'step="1"' : ''}>`;
      return `<div><label>${label(f.n)}${f.r ? ' *' : ''}</label>${input}</div>`;
    }).join('');
    $('dlg').showModal();
  }
  function read(fields) {
    const out = {};
    fields.forEach(f => {
      const el = $('frm').elements[f.n]; if (!el) return;
      let v = el.value.trim(); if (v === '') return;
      if (f.t === 'n') { v = Number(v); if (Number.isNaN(v)) throw new Error(label(f.n) + ' must be a number.'); }
      if (f.t === 't' && v.length === 5) v += ':00';
      out[f.n] = v;
    });
    return out;
  }
  $('frm').onsubmit = async e => {
    e.preventDefault(); $('ok').disabled = true;
    try { await onSubmit(); } catch (x) { $('fe').textContent = x.message; } finally { $('ok').disabled = false; }
  };
  $('cx').onclick = () => $('dlg').close();

  return { $, esc, label, toast, banner, table, form, read, close: () => $('dlg').close(), setFeedback: (t, ok) => { $('fe').style.color = ok ? 'var(--ok)' : ''; $('fe').textContent = t; } };
})();
