import { api, endpoints } from './api';

const list = value => Array.isArray(value) ? value : [];
const dateText = value => {
  if (!value) return '';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleDateString('vi-VN');
};
const activeText = value => value === false ? 'Ngừng hoạt động' : 'Còn hoạt động';
const personId = value => value?.maNguoiDung || '';
const personName = value => value?.hoTen || value?.tenDangNhap || '';
const warehouseName = value => value?.tenKho || '';
const customerName = value => value?.tenKhachHang || '';
const supplierName = value => value?.tenNCC || '';

async function loadDetails(path, id) {
  try { return list(await api.get(`${path}/${encodeURIComponent(id)}/chi-tiet`)); }
  catch (_) { return []; }
}

const productLineFromPurchase = line => ({
  lineId: line.maCTDonMua,
  product: line.hangHoa?.maHang || '',
  name: line.hangHoa?.tenHang || '',
  qty: Math.max(0, Number(line.soLuongDat || 0) - Number(line.soLuongDaNhan || 0)),
  orderedQty: Number(line.soLuongDat || 0),
  receivedQty: Number(line.soLuongDaNhan || 0),
  price: Number(line.donGia || 0),
  unit: line.hangHoa?.donViTinh || ''
});
const productLineFromSales = line => ({
  lineId: line.maCTDonBan,
  product: line.hangHoa?.maHang || '',
  name: line.hangHoa?.tenHang || '',
  qty: Number(line.soLuong || 0),
  price: Number(line.donGia || 0),
  unit: line.hangHoa?.donViTinh || ''
});

export async function loadWarehouseData() {
  const paths = [
    endpoints.hangHoa, endpoints.loaiHang, endpoints.kho, endpoints.nhaCungCap,
    endpoints.khachHang, endpoints.nguoiDung, endpoints.vaiTro, endpoints.donMua,
    endpoints.donBan, endpoints.phieuNhap, endpoints.phieuXuat, endpoints.tonKho,
    endpoints.kiemKe, endpoints.nhatKy
  ];
  const results = await Promise.all(paths.map(path => api.get(path)));
  const [items, categories, warehouses, suppliers, customers, users, roles,
    purchases, sales, receipts, issues, stocks, stocktakes, logs] = results.map(list);

  const purchaseLines = await Promise.all(purchases.map(row => loadDetails(endpoints.donMua, row.maDonMua)));
  const salesLines = await Promise.all(sales.map(row => loadDetails(endpoints.donBan, row.maDonBan)));
  const receiptLines = await Promise.all(receipts.map(row => loadDetails(endpoints.phieuNhap, row.maPhieuNhap)));
  const issueLines = await Promise.all(issues.map(row => loadDetails(endpoints.phieuXuat, row.maPhieuXuat)));

  const purchaseRows = purchases.map((row, index) => [
    row.maDonMua, dateText(row.ngayLap), supplierName(row.nhaCungCap), warehouseName(row.kho),
    personId(row.nguoiLap), personId(row.nguoiDuyet), row.trangThai || '', row.lyDo || '',
    JSON.stringify(purchaseLines[index].map(productLineFromPurchase))
  ]);
  const salesRows = sales.map((row, index) => [
    row.maDonBan, dateText(row.ngayLap), customerName(row.khachHang), warehouseName(row.kho),
    personId(row.nguoiLap), personId(row.nguoiDuyet), row.trangThai || '', row.lyDo || '',
    JSON.stringify(salesLines[index].map(productLineFromSales))
  ]);
  const receiptRows = receipts.map((row, index) => [
    row.maPhieuNhap, dateText(row.ngayLap), row.donMua?.maDonMua || '', personId(row.nguoiLap),
    personId(row.nguoiDuyet), row.trangThai || '', JSON.stringify(receiptLines[index].map(line => ({
      lineId: line.chiTietDonMua?.maCTDonMua,
      product: line.chiTietDonMua?.hangHoa?.maHang || '',
      name: line.chiTietDonMua?.hangHoa?.tenHang || '',
      qty: Number(line.soLuongThucNhan || 0),
      price: Number(line.chiTietDonMua?.donGia || 0),
      note: line.ghiChuTinhTrang || ''
    })))
  ]);
  const issueRows = issues.map((row, index) => [
    row.maPhieuXuat, dateText(row.ngayLap), row.donBan?.maDonBan || '', personId(row.nguoiLap),
    personId(row.nguoiDuyet), row.trangThai || '', JSON.stringify(issueLines[index].map(line => ({
      lineId: line.chiTietDonBan?.maCTDonBan,
      product: line.chiTietDonBan?.hangHoa?.maHang || '',
      name: line.chiTietDonBan?.hangHoa?.tenHang || '',
      qty: Number(line.soLuongThucXuat || 0),
      price: Number(line.chiTietDonBan?.donGia || 0)
    })))
  ]);

  const stocktakeDetails = await Promise.all(stocktakes.map(row => loadDetails(endpoints.kiemKe, row.maKiemKe)));
  const data = {
    'Người dùng': users.map(row => [row.maNguoiDung, row.tenDangNhap, row.hoTen, row.vaiTro?.tenVaiTro || row.vaiTro?.maVaiTro || '', row.biKhoa ? 'Đã khóa' : 'Hoạt động']),
    'Hàng hóa': items.map(row => [row.loaiHang?.maLoai || '', row.loaiHang?.tenLoai || '', row.maHang, row.tenHang, row.donViTinh || '', activeText(row.tinhTrang)]),
    'Kho hàng': warehouses.map(row => [row.maKho, row.tenKho, row.diaChi || '', activeText(row.tinhTrang)]),
    'Nhà cung cấp': suppliers.map(row => [row.maNCC, row.tenNCC, row.soDienThoai || '', activeText(row.tinhTrang)]),
    'Khách hàng': customers.map(row => [row.maKhachHang, row.tenKhachHang, row.soDienThoai || '', activeText(row.tinhTrang)]),
    'Đơn mua hàng': purchaseRows,
    'Phiếu nhập kho': receiptRows,
    'Đơn bán hàng': salesRows,
    'Phiếu xuất kho': issueRows,
    'Tồn kho': stocks.map(row => [row.hangHoa?.maHang || '', row.hangHoa?.tenHang || '', row.kho?.maKho || '', row.kho?.tenKho || '', String(row.soLuongTon ?? 0), String(row.soLuongGiuCho ?? 0), String(row.soLuongKhaDung ?? (Number(row.soLuongTon || 0) - Number(row.soLuongGiuCho || 0)))]),
    'Kiểm kê': stocktakes.map(row => [row.maKiemKe, dateText(row.ngayLap), row.kho?.maKho || '', personId(row.nguoiLap), personId(row.nguoiDuyet), row.trangThai || '', row.lyDo || '', JSON.stringify(stocktakeDetails[stocktakes.indexOf(row)].map(line => ({lineId:line.maCTKiemKe,product:line.hangHoa?.maHang || '',name:line.hangHoa?.tenHang || '',systemQty:line.soLuongHeThong,actualQty:line.soLuongThucTe,delta:line.chenhLech})))]),
    'Nhật ký hoạt động': logs.map(row => [String(row.maNhatKy), personId(row.nguoiDung), row.hanhDong || '', row.loaiDoiTuong || '', row.maDoiTuong || '', dateText(row.thoiDiem)]),
    '__vaiTro': roles.map(row => ({ value: row.maVaiTro, label: row.tenVaiTro })),
    '__loaiHang': categories
  };
  return data;
}

export function apiUserToAppUser(user) {
  if (!user) return null;
  let role = user.tenVaiTro || user.roleName || user.maVaiTro || user.roleCode || '';
  const code = String(user.maVaiTro || user.roleCode || '').toLowerCase();
  const roleText = String(role).toLowerCase();
  if (code === 'a' || code === 'admin' || roleText.includes('quản trị') || roleText.includes('admin')) role = 'Quản trị viên';
  else if (code === 'm' || roleText.includes('quản lý')) role = 'Quản lý kho';
  else if (code === 'k' || roleText.includes('thủ kho')) role = 'Thủ kho';
  else if (roleText.includes('mua hàng')) role = 'Nhân viên mua hàng';
  else if (roleText.includes('bán hàng')) role = 'Nhân viên bán hàng';
  else if (!user.tenVaiTro && !user.roleName) role = 'Nhân viên';
  return { userId: user.maNguoiDung || user.userId, username: user.tenDangNhap || user.username, name: user.hoTen || user.name, role, roleCode: user.maVaiTro || user.roleCode };
}
