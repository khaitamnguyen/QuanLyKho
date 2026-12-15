import React, { useEffect, useMemo, useState } from 'react';
import Sidebar from './components/Sidebar';
import Header from './components/Header';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import NguoiDung from './pages/NguoiDung';
import HangHoa from './pages/HangHoa';
import KhoHang from './pages/KhoHang';
import NhaCungCap from './pages/NhaCungCap';
import KhachHang from './pages/KhachHang';
import DonMuaHang from './pages/DonMuaHang';
import PhieuNhapKho from './pages/PhieuNhapKho';
import DonBanHang from './pages/DonBanHang';
import PhieuXuatKho from './pages/PhieuXuatKho';
import TonKho from './pages/TonKho';
import KiemKe from './pages/KiemKe';
import NhatKyHoatDong from './pages/NhatKyHoatDong';
import BaoCao from './pages/BaoCao';
import { schemas, descriptions, menu as allMenu } from './data/warehouseData';
import { rolePermissions, canManagePage, canAddPage } from './data/rolePermissions';
import { api, endpoints } from './services/api';
import { apiUserToAppUser, loadWarehouseData } from './services/warehouseAdapter';

const pageComponents = {
  'Người dùng': NguoiDung, 'Hàng hóa': HangHoa, 'Kho hàng': KhoHang,
  'Nhà cung cấp': NhaCungCap, 'Khách hàng': KhachHang,
  'Đơn mua hàng': DonMuaHang, 'Phiếu nhập kho': PhieuNhapKho,
  'Đơn bán hàng': DonBanHang, 'Phiếu xuất kho': PhieuXuatKho,
  'Tồn kho': TonKho, 'Kiểm kê': KiemKe,
  'Nhật ký hoạt động': NhatKyHoatDong, 'Báo cáo, thống kê': BaoCao
};
const rowKeyIndex = { 'Hàng hóa': 2 };
const getRowId = (page, row) => row?.[rowKeyIndex[page] ?? 0];
const pageEndpoint = {
  'Người dùng': endpoints.nguoiDung, 'Hàng hóa': endpoints.hangHoa,
  'Kho hàng': endpoints.kho, 'Nhà cung cấp': endpoints.nhaCungCap,
  'Khách hàng': endpoints.khachHang, 'Đơn mua hàng': endpoints.donMua,
  'Phiếu nhập kho': endpoints.phieuNhap, 'Đơn bán hàng': endpoints.donBan,
  'Phiếu xuất kho': endpoints.phieuXuat, 'Kiểm kê': endpoints.kiemKe
};
const isActive = text => !String(text || '').toLowerCase().includes('ngừng');
const toBool = text => isActive(text);
const findIdByName = (rows, name) => (rows || []).find(row => row[1] === name)?.[0] || name;
const findNameById = (rows, id) => (rows || []).find(row => row[0] === id)?.[1] || id;
const toNumber = value => Number(value || 0);
const readStoredUser = () => { try { return apiUserToAppUser(JSON.parse(localStorage.getItem('warehouse_user') || 'null')); } catch (_) { localStorage.removeItem('warehouse_user'); return null; } };

function masterPayload(page, row, form, data) {
  if (page === 'Hàng hóa') return { maHang: row[2], tenHang: row[3], loaiHang: { maLoai: row[0] }, donViTinh: row[4], tinhTrang: toBool(row[5]) };
  if (page === 'Kho hàng') return { maKho: row[0], tenKho: row[1], diaChi: row[2], tinhTrang: toBool(row[3]) };
  if (page === 'Nhà cung cấp') return { maNCC: row[0], tenNCC: row[1], soDienThoai: row[2], tinhTrang: toBool(row[3]) };
  if (page === 'Khách hàng') return { maKhachHang: row[0], tenKhachHang: row[1], soDienThoai: row[2], tinhTrang: toBool(row[3]) };
  if (page === 'Người dùng') {
    const role = (data.__vaiTro || []).find(item => item.label === row[3] || item.value === row[3]);
    return { maNguoiDung: row[0], tenDangNhap: row[1], hoTen: row[2], vaiTro: { maVaiTro: role?.value || row[3] }, biKhoa: row[4] === 'Đã khóa', matKhauMaHoa: form[5] || '' };
  }
  return { maLoai: row[0], tenLoai: row[1] };
}

function orderPayload(page, row, lineItems, data) {
  if (page === 'Đơn mua hàng') {
    const supplierId = findIdByName(data['Nhà cung cấp'], row[2]);
    const warehouseId = findIdByName(data['Kho hàng'], row[3]);
    return { donMua: { maDonMua: row[0], nhaCungCap: { maNCC: supplierId }, kho: { maKho: warehouseId }, lyDo: row[7] || null },
      chiTiet: (lineItems || []).map(line => ({ hangHoa: { maHang: line.product }, soLuongDat: toNumber(line.qty), donGia: toNumber(line.price) })) };
  }
  if (page === 'Đơn bán hàng') {
    const customerId = findIdByName(data['Khách hàng'], row[2]);
    const warehouseId = findIdByName(data['Kho hàng'], row[3]);
    return { donBan: { maDonBan: row[0], khachHang: { maKhachHang: customerId }, kho: { maKho: warehouseId }, lyDo: row[7] || null },
      chiTiet: (lineItems || []).map(line => ({ hangHoa: { maHang: line.product }, soLuong: toNumber(line.qty), donGia: toNumber(line.price) })) };
  }
  if (page === 'Phiếu nhập kho') return { phieuNhap: { maPhieuNhap: row[0], donMua: { maDonMua: row[2] } }, chiTiet: (lineItems || []).map(line => ({ chiTietDonMua: { maCTDonMua: Number(line.lineId) }, soLuongThucNhan: toNumber(line.qty), ghiChuTinhTrang: line.note || null })) };
  if (page === 'Phiếu xuất kho') return { phieuXuat: { maPhieuXuat: row[0], donBan: { maDonBan: row[2] } }, chiTiet: (lineItems || []).map(line => ({ chiTietDonBan: { maCTDonBan: Number(line.lineId) }, soLuongThucXuat: toNumber(line.qty) })) };
  return null;
}

export default function App() {
  const [user, setUser] = useState(readStoredUser);
  const [loginError, setLoginError] = useState('');
  const [apiError, setApiError] = useState('');
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState('Tổng quan');
  const [data, setData] = useState({});
  const [query, setQuery] = useState('');
  const [adding, setAdding] = useState(false);
  const [form, setForm] = useState({});
  const [editingId, setEditingId] = useState(null);
  const [mobile, setMobile] = useState(false);

  const allowedPages = useMemo(() => {
    if (!user) return [];
    const role = user.role || '';
    if (rolePermissions[role]) return rolePermissions[role];
    if (String(user.roleCode).toLowerCase() === 'm') return rolePermissions['Quản lý kho'];
    if (String(user.roleCode).toLowerCase() === 'k') return rolePermissions['Thủ kho'];
    return rolePermissions['Nhân viên'] || ['Tổng quan', 'Hàng hóa', 'Kho hàng', 'Tồn kho'];
  }, [user]);
  const visibleMenu = useMemo(() => allMenu.filter(([name]) => allowedPages.includes(name)), [allowedPages]);

  const refreshData = async () => {
    const loaded = await loadWarehouseData();
    setData(loaded);
  };

  useEffect(() => {
    const token = localStorage.getItem('warehouse_token');
    if (!token) { setUser(null); return; }
    let active = true;
    setLoading(true);
    api.get('/auth/me')
      .then(async current => {
        if (!active) return;
        const appUser = apiUserToAppUser(current);
        localStorage.setItem('warehouse_user', JSON.stringify(current));
        setUser(appUser);
        try {
          const loaded = await loadWarehouseData();
          if (active) { setData(loaded); setApiError(''); }
        } catch (error) {
          if (active) {
            setData({});
            setApiError(`Đã đăng nhập nhưng không tải được dữ liệu: ${error.message}`);
          }
        }
      })
      .catch(error => {
        if (!active) return;
        localStorage.removeItem('warehouse_token');
        localStorage.removeItem('warehouse_user');
        setUser(null); setData({}); setApiError(error.message);
      })
      .finally(() => { if (active) setLoading(false); });
    const onUnauthorized = () => { if (active) { setUser(null); setData({}); } };
    window.addEventListener('warehouse:unauthorized', onUnauthorized);
    return () => { active = false; window.removeEventListener('warehouse:unauthorized', onUnauthorized); };
  }, []);

  const login = async (username, password) => {
    setLoading(true);
    setLoginError('');
    try {
      const result = await api.post('/auth/login', { tenDangNhap: username, matKhau: password });
      localStorage.setItem('warehouse_token', result.token);
      localStorage.setItem('warehouse_user', JSON.stringify(result.user));
      const appUser = apiUserToAppUser(result.user);
      setUser(appUser);
      setPage('Tổng quan');
      try {
        await refreshData();
        setApiError('');
      } catch (loadError) {
        setData({});
        setApiError(`Đăng nhập thành công nhưng không tải được dữ liệu: ${loadError.message}`);
      }
    } catch (error) {
      localStorage.removeItem('warehouse_token'); localStorage.removeItem('warehouse_user');
      setUser(null); setData({}); setLoginError(error.message || 'Không thể đăng nhập.');
    } finally { setLoading(false); }
  };

  const logout = () => {
    api.post('/auth/logout', {}).catch(() => {});
    localStorage.removeItem('warehouse_token');
    localStorage.removeItem('warehouse_user');
    setUser(null); setData({}); setPage('Tổng quan'); setQuery(''); setAdding(false); setForm({}); setEditingId(null); setMobile(false);
  };

  const go = next => {
    if (!allowedPages.includes(next)) return;
    setPage(next); setQuery(''); setAdding(false); setForm({}); setEditingId(null); setMobile(false); setApiError('');
  };

  const addRow = async (event, lineItems) => {
    event.preventDefault();
    const hasPermission = editingId
      ? canManagePage(user.role, page)
      : canAddPage(user.role, page, user.roleCode);
    if (!hasPermission) { window.alert('Bạn không có quyền thực hiện thao tác này ở chức năng này.'); return; }
    const columns = schemas[page] || [];
    const newRow = columns.map((_, index) => String(form[index] ?? '').trim());
    const optional = page === 'Người dùng' ? [4,5] : page === 'Nhà cung cấp' || page === 'Khách hàng' ? [2] : page === 'Kho hàng' ? [2] :
      ['Đơn mua hàng','Đơn bán hàng'].includes(page) ? [1,4,5,6,7] :
      ['Phiếu nhập kho','Phiếu xuất kho'].includes(page) ? [1,3,4,5] :
      page === 'Kiểm kê' ? [1,3,4,5,6] : [];
    if (newRow.some((value, index) => !value && !optional.includes(index))) { window.alert('Vui lòng nhập/chọn đầy đủ thông tin bắt buộc.'); return; }
    if (!editingId && pageEndpoint[page] && (data[page] || []).some(row => getRowId(page, row) === getRowId(page, newRow))) { window.alert('Mã đã tồn tại. Vui lòng nhập mã khác.'); return; }
    setLoading(true); setApiError('');
    try {
      const endpoint = pageEndpoint[page];
      let payload;
      if (['Đơn mua hàng','Đơn bán hàng','Phiếu nhập kho','Phiếu xuất kho'].includes(page)) {
        payload = orderPayload(page, newRow, lineItems, data);
        if (editingId) await api.put(`${endpoint}/${encodeURIComponent(editingId)}`, payload);
        else await api.post(endpoint, payload);
      } else if (page === 'Kiểm kê') {
        const warehouseId = findIdByName(data['Kho hàng'], newRow[2]);
        if (editingId) throw new Error('Phiếu kiểm kê không sửa thông tin đầu phiếu sau khi tạo.');
        await api.post(endpoint, { maKiemKe: newRow[0], maKho: warehouseId });
      } else {
        payload = masterPayload(page, newRow, form, data);
        if (editingId) await api.put(`${endpoint}/${encodeURIComponent(editingId)}`, payload);
        else await api.post(endpoint, payload);
      }
      await refreshData();
      setForm({}); setAdding(false); setEditingId(null);
    } catch (error) { setApiError(error.message); window.alert(error.message); }
    finally { setLoading(false); }
  };

  const editRow = row => {
    if (!canManagePage(user.role, page)) return;
    if (['Phiếu nhập kho','Phiếu xuất kho','Kiểm kê'].includes(page)) { window.alert('Chức năng này không sửa thông tin đầu phiếu theo quy trình nghiệp vụ.'); return; }
    const values = {}; row.forEach((value, index) => { values[index] = value; });
    if (page === 'Người dùng') {
      const role = (data.__vaiTro || []).find(item => item.label === row[3] || item.value === row[3]);
      if (role) values[3] = role.value;
    }
    if (page === 'Đơn mua hàng' || page === 'Đơn bán hàng') {
      try { JSON.parse(row[8] || '[]'); values[8] = row[8]; } catch { values[8] = '[]'; }
    }
    setForm(values); setEditingId(getRowId(page, row)); setAdding(true);
  };

  const removeRow = async id => {
    if (!canManagePage(user.role, page)) return;
    if (!pageEndpoint[page]) return;
    if (!window.confirm('Bạn có chắc muốn xóa bản ghi này?')) return;
    setLoading(true);
    try { await api.delete(`${pageEndpoint[page]}/${encodeURIComponent(id)}`); await refreshData(); }
    catch (error) { setApiError(error.message); window.alert(error.message); }
    finally { setLoading(false); }
  };

  const saveCategory = async (category, editing) => {
    setLoading(true); setApiError('');
    try {
      if (editing) await api.put(`${endpoints.loaiHang}/${encodeURIComponent(category.maLoai)}`, category);
      else await api.post(endpoints.loaiHang, category);
      await refreshData();
    } catch (error) { setApiError(error.message); throw error; }
    finally { setLoading(false); }
  };
  const deleteCategory = async id => {
    if (!window.confirm('Xóa loại hàng này? Chỉ xóa được loại hàng chưa có hàng hóa sử dụng.')) return;
    setLoading(true); setApiError('');
    try { await api.delete(`${endpoints.loaiHang}/${encodeURIComponent(id)}`); await refreshData(); }
    catch (error) { setApiError(error.message); window.alert(error.message); }
    finally { setLoading(false); }
  };

  const approveRecord = async (targetPage, id, decision) => {
    const roleCode = String(user.roleCode || '').toLowerCase();
    const isManager = roleCode === 'm' || roleCode === 'a' || roleCode === 'admin' || /quản lý|quản trị|admin/i.test(user.role);
    if (!isManager) { window.alert('Chỉ quản lý hoặc quản trị viên mới được duyệt chứng từ.'); return; }
    const routes = { 'Đơn mua hàng': endpoints.donMua, 'Đơn bán hàng': endpoints.donBan, 'Phiếu nhập kho': endpoints.phieuNhap, 'Phiếu xuất kho': endpoints.phieuXuat, 'Kiểm kê': endpoints.kiemKe };
    const base = routes[targetPage]; if (!base) return;
    let body = {};
    if (decision === 'reject' && ['Đơn mua hàng','Đơn bán hàng','Kiểm kê'].includes(targetPage)) {
      const reason = window.prompt('Nhập lý do từ chối:');
      if (reason === null) return;
      if (!reason.trim()) { window.alert('Lý do từ chối không được để trống.'); return; }
      body = { lyDo: reason.trim() };
    }
    setLoading(true);
    try {
      if (targetPage === 'Kiểm kê' && decision === 'reject') await api.post(`${base}/${encodeURIComponent(id)}/tu-choi`, body);
      else if (decision === 'approve') await api.post(`${base}/${encodeURIComponent(id)}/duyet`, {});
      else if (decision === 'reject' && ['Đơn mua hàng','Đơn bán hàng'].includes(targetPage)) await api.post(`${base}/${encodeURIComponent(id)}/tu-choi`, body);
      else if (decision === 'reject') await api.post(`${base}/${encodeURIComponent(id)}/tu-choi`, {});
      await refreshData();
    } catch (error) { setApiError(error.message); window.alert(error.message); }
    finally { setLoading(false); }
  };

  if (!user) return <Login onLogin={login} error={loginError} loading={loading} />;

  const PageComponent = pageComponents[page];
  const pageProps = {
    data, columns: schemas[page] || [], description: descriptions[page] || '', user,
    onApprove: approveRecord, query, setQuery, adding, setAdding, form, setForm,
    onAdd: addRow, onDelete: removeRow, onEdit: editRow, editing: Boolean(editingId),
    onSaveStocktake: async (lineId, qty) => { await api.patch(`${endpoints.kiemKe}/chi-tiet/${lineId}`, { soLuongThucTe: Number(qty) }); await refreshData(); },
    onSubmitStocktake: async id => { await api.post(`${endpoints.kiemKe}/${encodeURIComponent(id)}/gui-duyet`, {}); await refreshData(); },
    canAdd: canAddPage(user.role, page, user.roleCode) && !['Tồn kho', 'Nhật ký hoạt động'].includes(page),
    canEdit: canManagePage(user.role, page) && !['Tồn kho', 'Nhật ký hoạt động'].includes(page),
    onSaveCategory: saveCategory, onDeleteCategory: deleteCategory
  };

  return (
    <div>
      <Sidebar page={page} menu={visibleMenu} onNavigate={go} mobile={mobile} setMobile={setMobile} user={user} onLogout={logout} />
      {mobile && <button className="shade" onClick={() => setMobile(false)} />}
      <main>
        <Header page={page} user={user} onOpenMenu={() => setMobile(true)} onLogout={logout} />
        <div className="content">
          {apiError && <div className="api-error"><span>{apiError}</span><button className="light small" onClick={() => setApiError('')}>Đóng</button></div>}
          {loading && <p className="loading-note">Đang xử lý dữ liệu...</p>}
          {page === 'Tổng quan'
            ? <Dashboard data={data} onNavigate={go} menu={visibleMenu} />
            : PageComponent && allowedPages.includes(page)
              ? <PageComponent {...pageProps} />
              : <p>Bạn không có quyền truy cập chức năng này.</p>}
          <footer>KT WAREHOUSE SYSTEM</footer>
        </div>
      </main>
    </div>
  );
}
