/* 校园实验室预约管理系统 公共脚本 */
(function (global) {
  'use strict';

  const STATUS = {
    0: { text: '待审核', cls: 'bg-warning text-dark' },
    1: { text: '已通过', cls: 'bg-success' },
    2: { text: '已驳回', cls: 'bg-danger' },
    3: { text: '已取消', cls: 'bg-secondary' },
    4: { text: '已完成', cls: 'bg-primary' }
  };

  function qs(id) { return document.getElementById(id); }

  function escapeHtml(s) {
    if (s === null || s === undefined) return '';
    return String(s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  function fmtDateTime(v) {
    if (!v) return '';
    if (Array.isArray(v)) {
      const p = n => String(n).padStart(2, '0');
      return `${v[0]}-${p(v[1])}-${p(v[2])} ${p(v[3])}:${p(v[4])}`;
    }
    return String(v).replace('T', ' ').slice(0, 16);
  }

  function fmtDate(v) {
    return fmtDateTime(v).slice(0, 10);
  }

  function showAlert(msg, type) {
    const box = qs('globalAlert');
    if (!box) { alert(msg); return; }
    box.className = 'alert alert-' + (type || 'danger') + ' alert-dismissible fade show';
    box.innerHTML = escapeHtml(msg) + '<button type="button" class="btn-close" data-bs-dismiss="alert"></button>';
    box.classList.remove('d-none');
    box.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
  }

  function clearAlert() {
    const box = qs('globalAlert');
    if (box) { box.classList.add('d-none'); box.innerHTML = ''; }
  }

  async function api(url, options) {
    options = options || {};
    const method = options.method || 'GET';
    const headers = { 'X-Requested-With': 'XMLHttpRequest', 'Accept': 'application/json' };
    let body;
    if (options.body !== undefined) {
      headers['Content-Type'] = 'application/json';
      body = JSON.stringify(options.body);
    }
    let res;
    try {
      res = await fetch(url, { method, headers, body, credentials: 'same-origin' });
    } catch (e) {
      return { code: 3006, msg: '网络异常，请稍后重试' };
    }
    let data;
    try { data = await res.json(); } catch (e) { return { code: 3006, msg: '服务响应异常，请稍后重试' }; }
    if (data.code === 1002 || data.code === 2002) {
      location.href = '/login?error=' + data.code;
      return data;
    }
    if (data.code === 1003 && !options.skipForbiddenRedirect) {
      location.href = '/login?error=1003';
      return data;
    }
    return data;
  }

  function statusBadge(status, expired) {
    if (expired) return '<span class="badge bg-dark">已过期</span>';
    const s = STATUS[status] || { text: '未知', cls: 'bg-secondary' };
    return `<span class="badge ${s.cls}">${s.text}</span>`;
  }

  function statusText(status, expired) {
    if (expired) return '已过期';
    return (STATUS[status] || { text: '未知' }).text;
  }

  /** 渲染分页条 */
  function renderPager(containerId, pageObj, onPage) {
    const el = qs(containerId);
    if (!el) return;
    const current = Number(pageObj.current || 1);
    const pages = Math.max(1, Math.ceil(Number(pageObj.total || 0) / Number(pageObj.size || 10)));
    let html = `<div class="d-flex justify-content-between align-items-center">
      <span class="text-muted small">共 ${pageObj.total || 0} 条，第 ${current} / ${pages} 页</span>
      <ul class="pagination pagination-sm mb-0">`;
    html += `<li class="page-item ${current <= 1 ? 'disabled' : ''}"><button class="page-link" data-p="${current - 1}">上一页</button></li>`;
    const from = Math.max(1, current - 2), to = Math.min(pages, current + 2);
    for (let i = from; i <= to; i++) {
      html += `<li class="page-item ${i === current ? 'active' : ''}"><button class="page-link" data-p="${i}">${i}</button></li>`;
    }
    html += `<li class="page-item ${current >= pages ? 'disabled' : ''}"><button class="page-link" data-p="${current + 1}">下一页</button></li>`;
    html += '</ul></div>';
    el.innerHTML = html;
    el.querySelectorAll('button[data-p]').forEach(btn => {
      btn.addEventListener('click', () => {
        const p = Number(btn.dataset.p);
        if (p >= 1 && p <= pages && p !== current) onPage(p);
      });
    });
  }

  global.LabReserve = {
    qs, escapeHtml, fmtDateTime, fmtDate, showAlert, clearAlert, api,
    statusBadge, statusText, renderPager, STATUS
  };
})(window);
