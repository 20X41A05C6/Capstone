// ─── State ────────────────────────────────────────────────────────────────────
let allQuestions = [];
let currentTab   = 'approved';
let searchTimer  = null;

// ─── Init ─────────────────────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  updateNavUI();
  const tagFromUrl = getTagFromUrl();
  if (tagFromUrl) {
    filterByTag(tagFromUrl);
  } else {
    loadQuestions();
  }
  loadStats();
  loadTagFilter();

  document.querySelectorAll('.modal-overlay').forEach(overlay => {
    overlay.addEventListener('click', e => {
      if (e.target === overlay) closeModal(overlay.id);
    });
  });

  handleQuestionHash();
  window.addEventListener('hashchange', handleQuestionHash);
});

function handleQuestionHash() {
  const m = (location.hash || '').match(/question=([^&]+)/);
  if (m) openQuestion(decodeURIComponent(m[1]));
}

// ─── Nav UI ───────────────────────────────────────────────────────────────────
function updateNavUI() {
  const loggedIn  = Auth.isLoggedIn();
  const isAdmin   = Auth.isAdmin();
  const authBtns  = document.getElementById('authButtons');
  const userMenu  = document.getElementById('userMenu');
  const adminMenu = document.getElementById('adminMenuNav');
  const tabMy     = document.getElementById('tabMy');

  if (loggedIn) {
    authBtns.style.display  = 'none';
    userMenu.style.display  = 'flex';
    document.getElementById('navUsername').textContent = '@' + Auth.getUsername();
    if (tabMy) tabMy.style.display = '';
  } else {
    authBtns.style.display = '';
    userMenu.style.display = 'none';
    if (tabMy) tabMy.style.display = 'none';
  }
  if (adminMenu) adminMenu.style.display = isAdmin ? '' : 'none';
}

// ─── Modal helpers ────────────────────────────────────────────────────────────
function openModal(id)  { document.getElementById(id).classList.add('open');    }
function closeModal(id) { document.getElementById(id).classList.remove('open'); }
function switchModal(from, to) { closeModal(from); openModal(to); }

// ─── Toast ────────────────────────────────────────────────────────────────────
function toast(msg, type = 'info') {
  const icons = { success:'✅', error:'❌', info:'💬' };
  const el = document.createElement('div');
  el.className = `toast toast-${type}`;
  el.innerHTML = `<span>${icons[type]||'ℹ️'}</span><span>${msg}</span>`;
  document.getElementById('toastContainer').appendChild(el);
  setTimeout(() => el.remove(), 4000);
}

// ─── Auth ─────────────────────────────────────────────────────────────────────
async function doLogin() {
  const username = document.getElementById('loginUsername').value.trim();
  const password = document.getElementById('loginPassword').value;
  const errEl    = document.getElementById('loginError');
  errEl.textContent = '';
  try {
    const data = await UserAPI.login({ username, password });
    Auth.save(data, false);
    closeModal('loginModal');
    toast(`Welcome back, ${data.username}! 🎉`, 'success');
    updateNavUI();
    loadQuestions();
  } catch(e) {
    errEl.textContent = e.message;
  }
}

async function doRegister() {
  const fullName = document.getElementById('regFullName').value.trim();
  const username = document.getElementById('regUsername').value.trim();
  const email    = document.getElementById('regEmail').value.trim();
  const password = document.getElementById('regPassword').value;
  const errEl    = document.getElementById('regError');
  errEl.textContent = '';
  try {
    const data = await UserAPI.register({ fullName, username, email, password });
    Auth.save(data, false);
    closeModal('registerModal');
    toast(`Account created! Welcome, ${data.username} 🚀`, 'success');
    updateNavUI();
    loadQuestions();
  } catch(e) {
    errEl.textContent = e.message;
  }
}

async function doAdminLogin() {
  const username = document.getElementById('adminLoginUsername').value.trim();
  const password = document.getElementById('adminLoginPassword').value;
  const errEl    = document.getElementById('adminLoginError');
  errEl.textContent = '';
  try {
    const data = await AdminAPI.login({ username, password });
    Auth.save(data, true);
    closeModal('adminLoginModal');
    toast(`Admin logged in: ${data.username}`, 'success');
    updateNavUI();
    window.location.href = 'pages/admin.html';
  } catch(e) {
    errEl.textContent = e.message;
  }
}

function logout() {
  Auth.clear();
  toast('Logged out', 'info');
  updateNavUI();
  loadQuestions();
}

// ─── Questions ────────────────────────────────────────────────────────────────
async function loadQuestions() {
  const list = document.getElementById('questionsList');
  list.innerHTML = '<div class="loading-center"><div class="loader"></div></div>';
  try {
    if (currentTab === 'my' && Auth.isLoggedIn()) {
      allQuestions = await UserAPI.getMyQuestions();
    } else {
      allQuestions = await UserAPI.getApprovedQuestions();
    }
    allQuestions = (allQuestions || []).slice().sort((a, b) =>
      new Date(b.createdAt || 0) - new Date(a.createdAt || 0)
    );
    renderQuestions(allQuestions);
  } catch(e) {
    list.innerHTML = `<div class="empty"><div class="empty-icon">⚠️</div><p>Could not load questions: ${e.message}</p></div>`;
  }
}

function renderQuestions(qs) {
  const list = document.getElementById('questionsList');
  if (!qs || qs.length === 0) {
    list.innerHTML = `<div class="empty"><div class="empty-icon">🤔</div><p>No questions found. Be the first to ask!</p></div>`;
    return;
  }
  const isMine = currentTab === 'my';
  list.innerHTML = qs.map(q => {
    const canEdit   = isMine && !q.approved && !q.closed;
    const canDelete = isMine;
    const actionsHtml = (canEdit || canDelete) ? `
      <div class="q-actions" onclick="event.stopPropagation()">
        ${canEdit ? `
          <button class="q-action-btn q-edit-btn" onclick="openEditModal(${q.id},decodeURIComponent('${encodeURIComponent(q.title||'')}'),decodeURIComponent('${encodeURIComponent(q.description||'')}'),decodeURIComponent('${encodeURIComponent(q.tags||'')}'))">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>
            Edit
          </button>` : ''}
        ${canDelete ? `
          <button class="q-action-btn q-delete-btn" onclick="confirmDeleteQuestion(${q.id})">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>
            Delete
          </button>` : ''}
      </div>` : '';

    return `
    <div class="q-card" onclick="openQuestion(${q.id})">
      <div class="q-card-body">
        <div class="q-card-top">
          <div class="q-title">${escHtml(q.title)}</div>
          ${actionsHtml}
        </div>
        <div class="q-desc">${escHtml(q.description)}</div>
        <div class="q-meta">
          <div class="q-tags">${renderTags(q.tags)}</div>
          <span class="q-author">by <span>${escHtml(q.username||'unknown')}</span></span>
          <span class="q-time">${timeAgo(q.createdAt)}</span>
          ${renderStatusBadge(q)}
        </div>
      </div>
      <div class="q-stats">
        <div class="q-stat"><div class="q-stat-num">${q.answerCount||0}</div><div class="q-stat-label">answers</div></div>
      </div>
    </div>`;
  }).join('');
}

function renderTags(tagStr) {
  if (!tagStr) return '';
  return tagStr.split(',').map(t => t.trim()).filter(Boolean)
    .map(t => `<span class="tag" onclick="event.stopPropagation();filterByTag('${escHtml(t)}')">${escHtml(t)}</span>`).join('');
}

function renderStatusBadge(q) {
  if (q.closed || q.status === 'RESOLVED') return '<span class="badge badge-resolved">✓ Resolved</span>';
  if (!q.approved) return '<span class="badge badge-pending">⏳ Pending</span>';
  return '<span class="badge badge-approved">✓ Approved</span>';
}

async function openQuestion(id) {
  openModal('questionModal');
  const detail = document.getElementById('questionDetail');
  detail.innerHTML = '<div class="loading-center"><div class="loader"></div></div>';
  try {
    const q = await UserAPI.getQuestionById(id);
    detail.innerHTML = renderQuestionDetail(q);
  } catch(e) {
    detail.innerHTML = `<p style="color:var(--accent2)">Error: ${e.message}</p>`;
  }
}

function renderQuestionDetail(q) {
  const canAnswer = Auth.isLoggedIn() && q.approved && !q.closed;
  const answers   = (q.answers || []).map(a => renderAnswer(a)).join('');
  return `
    <div style="margin-bottom:8px">${renderStatusBadge(q)}</div>
    <h2 style="font-size:22px;margin-bottom:12px">${escHtml(q.title)}</h2>
    <div style="color:var(--text2);line-height:1.7;margin-bottom:16px">${escHtml(q.description)}</div>
    <div style="display:flex;gap:12px;align-items:center;font-size:13px;color:var(--text3);margin-bottom:24px;flex-wrap:wrap">
      <span>by <strong style="color:var(--accent)">${escHtml(q.username||'?')}</strong></span>
      <span>${timeAgo(q.createdAt)}</span>
      <div class="q-tags">${renderTags(q.tags)}</div>
    </div>
    <hr style="border-color:var(--border);margin-bottom:24px"/>

    <div style="margin-bottom:16px">
      <strong style="font-size:16px">${q.answerCount||0} Answer${q.answerCount!==1?'s':''}</strong>
    </div>
    <div id="answerList-${q.id}">${answers || '<p style="color:var(--text3);font-size:14px">No approved answers yet.</p>'}</div>

    ${canAnswer ? `
    <div style="margin-top:28px;padding-top:24px;border-top:1px solid var(--border)">
      <strong style="font-size:15px;display:block;margin-bottom:12px">Your Answer</strong>
      <textarea id="answerInput-${q.id}" placeholder="Write a detailed answer…" style="min-height:120px"></textarea>
      <button class="btn btn-primary" style="margin-top:10px" onclick="submitAnswer(${q.id})">Post Answer</button>
    </div>` : (!Auth.isLoggedIn() ? `
    <div style="margin-top:24px;text-align:center;padding:20px;background:var(--surface2);border-radius:10px;border:1px dashed var(--border)">
      <p style="color:var(--text2);margin-bottom:12px">Login to post an answer</p>
      <button class="btn btn-primary btn-sm" onclick="closeModal('questionModal');openModal('loginModal')">Login</button>
    </div>` : `<p style="color:var(--text3);font-size:13px;margin-top:16px;font-style:italic">This thread is ${q.closed?'closed':'pending approval'}.</p>`)}
  `;
}

function renderAnswer(a) {
  const canLike = Auth.isLoggedIn();
  const comments = (a.comments || []).map(c => `
    <div style="padding:8px 0;border-bottom:1px solid var(--border);font-size:13px">
      <strong style="color:var(--accent)">${escHtml(c.username)}</strong>
      <span style="color:var(--text2);margin-left:8px">${escHtml(c.content)}</span>
      <span style="color:var(--text3);margin-left:8px;font-size:11px">${timeAgo(c.createdAt)}</span>
    </div>`).join('');

  return `
    <div style="background:var(--surface2);border:1px solid var(--border);border-radius:10px;padding:20px;margin-bottom:16px">
      <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:12px">
        <div style="color:var(--text);line-height:1.7;font-size:15px">${escHtml(a.content)}</div>
      </div>
      <div style="display:flex;align-items:center;gap:16px;margin-top:14px;flex-wrap:wrap">
        <span style="font-size:12px;color:var(--text3)">by <strong style="color:var(--accent)">${escHtml(a.username||'?')}</strong></span>
        <span style="font-size:12px;color:var(--text3)">${timeAgo(a.createdAt)}</span>
        ${a.approved ? '<span class="badge badge-approved" style="font-size:11px">✓ Approved</span>' : '<span class="badge badge-pending" style="font-size:11px">Pending</span>'}
        ${canLike ? `
        <button class="btn btn-outline btn-sm" onclick="doLike(${a.id}, this)">
          ♥ <span class="like-count">${a.likeCount||0}</span>
        </button>` : `<span style="font-size:13px;color:var(--text3)">♥ ${a.likeCount||0}</span>`}
      </div>

      ${comments ? `<div style="margin-top:16px;padding-top:12px;border-top:1px solid var(--border)">${comments}</div>` : ''}

      ${Auth.isLoggedIn() ? `
      <div style="margin-top:12px;display:flex;gap:8px">
        <input type="text" id="commentInput-${a.id}" placeholder="Add a comment…" style="flex:1;padding:8px 12px;font-size:13px"/>
        <button class="btn btn-outline btn-sm" onclick="submitComment(${a.id})">Comment</button>
      </div>` : ''}
    </div>`;
}

async function submitAnswer(qId) {
  const input   = document.getElementById(`answerInput-${qId}`);
  const content = input.value.trim();
  if (!content) return toast('Answer cannot be empty', 'error');
  try {
    await UserAPI.addAnswer(qId, { content });
    input.value = '';
    toast('Answer posted! It will appear after admin approval.', 'success');
    openQuestion(qId);
  } catch(e) {
    toast(e.message, 'error');
  }
}

async function submitComment(aId) {
  const input   = document.getElementById(`commentInput-${aId}`);
  const content = input.value.trim();
  if (!content) return;
  try {
    await UserAPI.addComment(aId, { content });
    input.value = '';
    toast('Comment added!', 'success');
  } catch(e) {
    toast(e.message, 'error');
  }
}

async function doLike(aId, btn) {
  try {
    const result = await UserAPI.toggleLike(aId);
    btn.querySelector('.like-count').textContent = result.likeCount;
    btn.style.color = result.liked ? 'var(--accent2)' : '';
  } catch(e) {
    toast(e.message, 'error');
  }
}

// ─── Ask Question ─────────────────────────────────────────────────────────────
async function doAskQuestion() {
  if (!Auth.isLoggedIn()) {
    closeModal('askModal');
    openModal('loginModal');
    return;
  }
  const title       = document.getElementById('askTitle').value.trim();
  const description = document.getElementById('askDesc').value.trim();
  const tags        = document.getElementById('askTags').value.trim();
  const errEl       = document.getElementById('askError');
  errEl.textContent = '';
  if (!title || !description) { errEl.textContent = 'Title and description are required.'; return; }
  try {
    await UserAPI.createQuestion({ title, description, tags });
    closeModal('askModal');
    document.getElementById('askTitle').value = '';
    document.getElementById('askDesc').value  = '';
    document.getElementById('askTags').value  = '';
    toast('Question submitted! Awaiting admin approval.', 'success');
    loadQuestions();
  } catch(e) {
    errEl.textContent = e.message;
  }
}

// ─── Edit Question ────────────────────────────────────────────────────────────
function openEditModal(id, title, description, tags) {
  document.getElementById('editQId').value          = id;
  document.getElementById('editQTitle').value       = title;
  document.getElementById('editQDesc').value        = description;
  document.getElementById('editQTags').value        = tags;
  document.getElementById('editQError').textContent = '';
  openModal('editQuestionModal');
}

async function doEditQuestion() {
  const id          = document.getElementById('editQId').value;
  const title       = document.getElementById('editQTitle').value.trim();
  const description = document.getElementById('editQDesc').value.trim();
  const tags        = document.getElementById('editQTags').value.trim();
  const errEl       = document.getElementById('editQError');
  errEl.textContent = '';
  if (!title || !description) { errEl.textContent = 'Title and description are required.'; return; }
  try {
    await UserAPI.updateQuestion(id, { title, description, tags });
    closeModal('editQuestionModal');
    toast('Question updated successfully!', 'success');
    loadQuestions();
  } catch(e) {
    errEl.textContent = e.message;
  }
}

// ─── Delete Question ──────────────────────────────────────────────────────────
function confirmDeleteQuestion(id) {
  document.getElementById('deleteQId').value = id;
  openModal('deleteConfirmModal');
}

async function doDeleteQuestion() {
  const id = document.getElementById('deleteQId').value;
  const btn = document.getElementById('confirmDeleteBtn');
  btn.disabled = true;
  btn.textContent = 'Deleting…';
  try {
    await UserAPI.deleteQuestion(id);
    closeModal('deleteConfirmModal');
    toast('Question deleted.', 'success');
    loadQuestions();
  } catch(e) {
    toast(e.message, 'error');
  } finally {
    btn.disabled = false;
    btn.textContent = 'Yes, delete it';
  }
}

// ─── Search ───────────────────────────────────────────────────────────────────
function handleSearch(val) {
  clearTimeout(searchTimer);
  searchTimer = setTimeout(() => doSearch(val), 400);
}

async function doSearch(val) {
  const q = val !== undefined ? val : document.getElementById('searchInput').value.trim();
  if (!q) { loadQuestions(); return; }
  const list = document.getElementById('questionsList');
  list.innerHTML = '<div class="loading-center"><div class="loader"></div></div>';
  try {
    const results = await UserAPI.searchQuestions(q);
    renderQuestions(results);
  } catch(e) {
    list.innerHTML = `<div class="empty"><div class="empty-icon">😕</div><p>Search failed: ${e.message}</p></div>`;
  }
}

async function filterByTag(tag) {
  document.getElementById('searchInput').value = tag;
  const list = document.getElementById('questionsList');
  list.innerHTML = '<div class="loading-center"><div class="loader"></div></div>';
  try {
    const qs = await UserAPI.getApprovedQuestions();
    const t  = String(tag).toLowerCase();
    const filtered = (qs || []).filter(q =>
      (q.tags || '').split(',').map(s => s.trim().toLowerCase()).includes(t)
    );
    const titleEl = document.querySelector('.section-title');
    if (titleEl) titleEl.textContent = `Questions tagged \u201C${tag}\u201D`;
    if (!filtered.length) {
      list.innerHTML = `<div class="empty"><div class="empty-icon">🔍</div><p>No questions tagged \u201C${escHtml(tag)}\u201D yet.</p></div>`;
      return;
    }
    renderQuestions(filtered);
  } catch (e) {
    list.innerHTML = `<div class="empty"><div class="empty-icon">⚠️</div><p>Could not load: ${e.message}</p></div>`;
  }
}

function getTagFromUrl() {
  const h = (location.hash || '').replace(/^#/, '');
  const hp = new URLSearchParams(h);
  if (hp.get('tag')) return hp.get('tag');
  const qp = new URLSearchParams(location.search);
  if (qp.get('tag')) return qp.get('tag');
  return null;
}

// ─── Stats ────────────────────────────────────────────────────────────────────
async function loadStats() {
  try {
    const qs = await UserAPI.getApprovedQuestions();
    document.getElementById('statQ').textContent = qs.length;
    const totalA = qs.reduce((s,q) => s + (q.answerCount||0), 0);
    document.getElementById('statA').textContent = totalA;
  } catch(_) {}
  try {
    const users = await UserAPI.getAllUsers();
    document.getElementById('statU').textContent = users.length;
  } catch(_) {}
}

// ─── Tag Filter ───────────────────────────────────────────────────────────────
async function loadTagFilter() {
  const popularTags = ['javascript','java','python','spring','react','database','api','css','node','docker'];
  const tagFilter = document.getElementById('tagFilter');
  if (!tagFilter) return;
  tagFilter.innerHTML = popularTags.map(t =>
    `<span class="tag" onclick="filterByTag('${t}')">${t}</span>`).join('');
}

// ─── Tab Switch ───────────────────────────────────────────────────────────────
function switchTab(btn, tab) {
  if (tab === 'my' && !Auth.isLoggedIn()) { openModal('loginModal'); return; }
  currentTab = tab;
  document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
  btn.classList.add('active');
  loadQuestions();
}

// ─── Utils ────────────────────────────────────────────────────────────────────
function escHtml(str) {
  if (!str) return '';
  return String(str).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}

function timeAgo(dateStr) {
  if (!dateStr) return '';
  const diff = Date.now() - new Date(dateStr).getTime();
  const s = Math.floor(diff/1000);
  if (s < 60)    return `${s}s ago`;
  if (s < 3600)  return `${Math.floor(s/60)}m ago`;
  if (s < 86400) return `${Math.floor(s/3600)}h ago`;
  return `${Math.floor(s/86400)}d ago`;
}