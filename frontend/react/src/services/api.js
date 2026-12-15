const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

async function request(path, options = {}) {
  const token = localStorage.getItem('warehouse_token');
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (token && !path.endsWith('/auth/login')) headers.Authorization = `Bearer ${token}`;
  const response = await fetch(`${API_URL}${path}`, { ...options, headers });
  if (response.status === 204) return null;
  const raw = await response.text();
  let body = null;
  if (raw) {
    try { body = JSON.parse(raw); } catch { body = raw; }
  }
  if (!response.ok) {
    const message = body && typeof body === 'object'
      ? (body.message || body.error || `Lỗi máy chủ (${response.status})`)
      : (body || `Lỗi máy chủ (${response.status})`);
    if (response.status === 401) {
      localStorage.removeItem('warehouse_token');
      localStorage.removeItem('warehouse_user');
      window.dispatchEvent(new Event('warehouse:unauthorized'));
    }
    throw new Error(message);
  }
  return body;
}

export const api = {
  get: path => request(path),
  post: (path, data) => request(path, { method: 'POST', body: JSON.stringify(data) }),
  put: (path, data) => request(path, { method: 'PUT', body: JSON.stringify(data) }),
  patch: (path, data) => request(path, { method: 'PATCH', body: JSON.stringify(data) }),
  delete: path => request(path, { method: 'DELETE' }),
};

export const endpoints = {
  auth: '/auth', hangHoa: '/hangHoa', loaiHang: '/loaiHang', kho: '/kho',
  nhaCungCap: '/nhaCungCap', khachHang: '/khachHang', nguoiDung: '/nguoiDung', vaiTro: '/vaiTro',
  donMua: '/don-mua', donBan: '/don-ban', phieuNhap: '/phieu-nhap', phieuXuat: '/phieu-xuat',
  tonKho: '/ton-kho', kiemKe: '/kiem-ke', nhatKy: '/nhat-ky', baoCao: '/bao-cao'
};

export const apiUrl = API_URL;
