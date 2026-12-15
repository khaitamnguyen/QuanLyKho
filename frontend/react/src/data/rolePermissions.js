export const rolePermissions = {
  'Quản trị viên': [
    'Tổng quan', 'Người dùng', 'Hàng hóa', 'Kho hàng', 'Nhà cung cấp', 'Khách hàng',
    'Đơn mua hàng', 'Phiếu nhập kho', 'Đơn bán hàng', 'Phiếu xuất kho', 'Tồn kho',
    'Kiểm kê', 'Nhật ký hoạt động', 'Báo cáo, thống kê'
  ],
  'Quản lý kho': [
    'Tổng quan', 'Hàng hóa', 'Kho hàng', 'Nhà cung cấp', 'Khách hàng', 'Đơn mua hàng',
    'Phiếu nhập kho', 'Đơn bán hàng', 'Phiếu xuất kho', 'Tồn kho', 'Kiểm kê',
    'Nhật ký hoạt động', 'Báo cáo, thống kê'
  ],
  'Thủ kho': [
    'Tổng quan', 'Hàng hóa', 'Kho hàng', 'Đơn mua hàng', 'Đơn bán hàng',
    'Phiếu nhập kho', 'Phiếu xuất kho', 'Tồn kho', 'Kiểm kê'
  ],
  'Nhân viên mua hàng': ['Tổng quan', 'Hàng hóa', 'Nhà cung cấp', 'Đơn mua hàng', 'Phiếu nhập kho', 'Tồn kho'],
  'Nhân viên bán hàng': ['Tổng quan', 'Hàng hóa', 'Khách hàng', 'Đơn bán hàng', 'Phiếu xuất kho', 'Tồn kho'],
  'Nhân viên': ['Tổng quan', 'Hàng hóa', 'Kho hàng', 'Tồn kho']
};

export const canManagePage = (role, page) => {
  if (role === 'Quản trị viên') return true;
  if (role === 'Quản lý kho') return false;
  if (role === 'Thủ kho') return ['Phiếu nhập kho', 'Phiếu xuất kho', 'Kiểm kê'].includes(page);
  if (role === 'Nhân viên mua hàng') return ['Nhà cung cấp', 'Đơn mua hàng'].includes(page);
  if (role === 'Nhân viên bán hàng') return ['Khách hàng', 'Đơn bán hàng'].includes(page);
  return false;
};


export const canAddPage = (role, page, roleCode) => {
  if (page === 'Hàng hóa' && (role === 'Nhân viên mua hàng' || String(roleCode || '').toUpperCase() === 'NV_MUA_HANG')) {
    return true;
  }
  return canManagePage(role, page);
};
