// ─── API Configuration ────────────────────────────────────────────────────────
const API = {
  USER:  'http://localhost:8081',
  ADMIN: 'http://localhost:8082',
  NOTIF: 'http://localhost:8083',
};

// ─── Token Helpers ────────────────────────────────────────────────────────────
const Auth = {
  getToken:    () => localStorage.getItem('token'),
  getRole:     () => localStorage.getItem('role'),
  getUsername: () => localStorage.getItem('username'),
  getUserId:   () => localStorage.getItem('userId'),
  isLoggedIn:  () => !!localStorage.getItem('token'),
  isAdmin:     () => localStorage.getItem('role') === 'ADMIN',

  save(data, isAdmin = false) {
    localStorage.setItem('token',    data.token);
    localStorage.setItem('username', isAdmin ? data.username : data.username);
    localStorage.setItem('userId',   isAdmin ? data.adminId  : data.userId);
    localStorage.setItem('role',     isAdmin ? 'ADMIN' : (data.role || 'USER'));
  },

  clear() {
    ['token','username','userId','role'].forEach(k => localStorage.removeItem(k));
  },
};

// ─── Generic Fetch Wrapper ────────────────────────────────────────────────────
async function apiFetch(base, path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  const token = Auth.getToken();
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const res = await fetch(`${base}${path}`, {
    ...options,
    headers,
    body: options.body ? JSON.stringify(options.body) : undefined,
  });

  if (res.status === 204) return null;

  const text = await res.text();
  const data = text ? JSON.parse(text) : null;

  if (!res.ok) {
    // Spring Boot can return errors in several shapes — try all of them
    let msg =
      data?.message ||          // custom { message: "..." }
      data?.error_description || // OAuth style
      (data?.errors && Object.values(data.errors).join(', ')) || // @Valid field errors map
      (Array.isArray(data?.errors) && data.errors.map(e => e.defaultMessage || e.message).join(', ')); // @Valid list

    // If still nothing useful, map status to a human-friendly string
    if (!msg || msg === data?.error) {
      const friendly = {
        400: 'Invalid input. Please check the fields and try again.',
        401: 'Incorrect username or password.',
        403: 'You do not have permission to perform this action.',
        404: 'The requested resource was not found.',
        409: 'This username or email is already taken.',
        500: 'Server error. Please try again later.',
      };
      msg = friendly[res.status] || `Something went wrong (HTTP ${res.status}).`;
    }
    throw new Error(msg);
  }
  return data;
}

// ─── User Service API ─────────────────────────────────────────────────────────
const UserAPI = {
  register: (body)      => apiFetch(API.USER, '/api/auth/register',        { method:'POST', body }),
  login:    (body)      => apiFetch(API.USER, '/api/auth/login',           { method:'POST', body }),

  getMe:    ()          => apiFetch(API.USER, '/api/users/me'),
  updateMe: (body)      => apiFetch(API.USER, '/api/users/me',             { method:'PUT',  body }),
  getAllUsers: ()        => apiFetch(API.USER, '/api/users'),
  getUserById: (id)     => apiFetch(API.USER, `/api/users/${id}`),

  getApprovedQuestions: ()      => apiFetch(API.USER, '/api/questions/approved'),
  getMyQuestions:       ()      => apiFetch(API.USER, '/api/questions/my'),
  getQuestionById:      (id)    => apiFetch(API.USER, `/api/questions/${id}`),
  searchQuestions:      (q)     => apiFetch(API.USER, `/api/questions/search?q=${encodeURIComponent(q)}`),
  createQuestion:       (body)  => apiFetch(API.USER, '/api/questions',            { method:'POST', body }),
  updateQuestion:       (id,b)  => apiFetch(API.USER, `/api/questions/${id}`,      { method:'PUT',  body:b }),
  deleteQuestion:       (id)    => apiFetch(API.USER, `/api/questions/${id}`,      { method:'DELETE' }),

  addAnswer:    (qId,body)  => apiFetch(API.USER, `/api/questions/${qId}/answers`,          { method:'POST', body }),
  addComment:   (aId,body)  => apiFetch(API.USER, `/api/questions/answers/${aId}/comments`, { method:'POST', body }),
  toggleLike:   (aId)       => apiFetch(API.USER, `/api/questions/answers/${aId}/like`,     { method:'POST' }),

  sendMessage:     (body)         => apiFetch(API.USER, '/api/chat/send',                         { method:'POST', body }),
  getConversation: (otherId)      => apiFetch(API.USER, `/api/chat/conversation/${otherId}`),
  getChatPartners: ()             => apiFetch(API.USER, '/api/chat/partners'),
};

// ─── Admin Service API ────────────────────────────────────────────────────────
const AdminAPI = {
  register: (body) => apiFetch(API.ADMIN, '/api/admin/auth/register', { method:'POST', body }),
  login:    (body) => apiFetch(API.ADMIN, '/api/admin/auth/login',    { method:'POST', body }),

  getAllUsers:       ()     => apiFetch(API.ADMIN, '/api/admin/users'),
  getUserById:      (id)   => apiFetch(API.ADMIN, `/api/admin/users/${id}`),
  toggleUserStatus: (id)   => apiFetch(API.ADMIN, `/api/admin/users/${id}/toggle-status`, { method:'PATCH' }),

  getAllQuestions:  ()     => apiFetch(API.ADMIN, '/api/admin/questions'),
  getQuestion:     (id)   => apiFetch(API.ADMIN, `/api/admin/questions/${id}`),
  approveQuestion: (id)   => apiFetch(API.ADMIN, `/api/admin/questions/${id}/approve`, { method:'PATCH' }),
  closeQuestion:   (id)   => apiFetch(API.ADMIN, `/api/admin/questions/${id}/close`,   { method:'PATCH' }),
  deleteQuestion:  (id)   => apiFetch(API.ADMIN, `/api/admin/questions/${id}`,         { method:'DELETE' }),

  approveAnswer:   (id)   => apiFetch(API.ADMIN, `/api/admin/answers/${id}/approve`,   { method:'PATCH' }),
  deleteAnswer:    (id)   => apiFetch(API.ADMIN, `/api/admin/answers/${id}`,           { method:'DELETE' }),

  // pending lists come from user-service's /api/admin/* endpoints
  getPendingQuestions: () => apiFetch(API.USER, '/api/admin/questions/pending'),
  getPendingAnswers:   () => apiFetch(API.USER, '/api/admin/answers/pending'),
};