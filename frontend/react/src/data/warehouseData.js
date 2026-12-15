import {
  LayoutDashboard, Users, Package, Warehouse, Truck, UserRound,
  ShoppingCart, PackagePlus, PackageMinus, Boxes, ClipboardCheck,
  History, ChartColumn
} from 'lucide-react';

export const menu = [
  ['Tổng quan', LayoutDashboard],
  ['Người dùng', Users],
  ['Hàng hóa', Package],
  ['Kho hàng', Warehouse],
  ['Nhà cung cấp', Truck],
  ['Khách hàng', UserRound],
  ['Đơn mua hàng', ShoppingCart],
  ['Phiếu nhập kho', PackagePlus],
  ['Đơn bán hàng', ShoppingCart],
  ['Phiếu xuất kho', PackageMinus],
  ['Tồn kho', Boxes],
  ['Kiểm kê', ClipboardCheck],
  ['Nhật ký hoạt động', History],
  ['Báo cáo, thống kê', ChartColumn]
];

export const schemas = {
  'Người dùng': ['Mã người dùng', 'Tên đăng nhập', 'Họ tên', 'Vai trò', 'Trạng thái'],
  'Hàng hóa': ['Mã loại', 'Tên loại', 'Mã hàng', 'Tên hàng', 'Đơn vị tính', 'Tình trạng'],
  'Kho hàng': ['Mã kho', 'Tên kho', 'Địa chỉ', 'Tình trạng'],
  'Nhà cung cấp': ['Mã NCC', 'Tên NCC', 'Số điện thoại', 'Tình trạng'],
  'Khách hàng': ['Mã khách hàng', 'Tên khách hàng', 'Số điện thoại', 'Tình trạng'],
  'Đơn mua hàng': ['Mã đơn mua', 'Ngày lập', 'Nhà cung cấp', 'Kho nhận', 'Người lập', 'Người duyệt', 'Trạng thái', 'Lý do'],
  'Phiếu nhập kho': ['Mã phiếu nhập', 'Ngày lập', 'Mã đơn mua', 'Người lập', 'Người duyệt', 'Trạng thái'],
  'Đơn bán hàng': ['Mã đơn bán', 'Ngày lập', 'Khách hàng', 'Kho xuất', 'Người lập', 'Người duyệt', 'Trạng thái', 'Lý do'],
  'Phiếu xuất kho': ['Mã phiếu xuất', 'Ngày lập', 'Mã đơn bán', 'Người lập', 'Người duyệt', 'Trạng thái'],
  'Tồn kho': ['Mã hàng', 'Tên hàng', 'Mã kho', 'Tên kho', 'Số lượng tồn', 'Số lượng giữ chỗ', 'Số lượng khả dụng'],
  'Kiểm kê': ['Mã kiểm kê', 'Ngày lập', 'Mã kho', 'Người lập', 'Người duyệt', 'Trạng thái', 'Lý do'],
  'Nhật ký hoạt động': ['Mã nhật ký', 'Mã người dùng', 'Hành động', 'Loại đối tượng', 'Mã đối tượng', 'Thời điểm'],
  'Báo cáo, thống kê': ['Loại báo cáo', 'Phạm vi', 'Nguồn dữ liệu', 'Trạng thái']
};

export const descriptions = {
  'Người dùng':'Quản lý tài khoản, họ tên, vai trò và trạng thái khóa người dùng.',
  'Hàng hóa':'Danh sách hàng hóa kèm mã loại, tên loại và đơn vị tính.',
  'Kho hàng':'Thông tin kho gồm mã kho, tên kho, địa chỉ và tình trạng hoạt động.',
  'Nhà cung cấp':'Quản lý mã NCC, tên NCC, số điện thoại và tình trạng hoạt động.',
  'Khách hàng':'Quản lý mã khách hàng, tên khách hàng, số điện thoại và tình trạng hoạt động.',
  'Đơn mua hàng':'Theo dõi nhà cung cấp, kho nhận, người lập, người duyệt và trạng thái đơn mua.',
  'Phiếu nhập kho':'Ghi nhận phiếu nhập được lập từ đơn mua hàng.',
  'Đơn bán hàng':'Theo dõi khách hàng, kho xuất, người lập, người duyệt và trạng thái đơn bán.',
  'Phiếu xuất kho':'Ghi nhận phiếu xuất được lập từ đơn bán hàng.',
  'Tồn kho':'Số lượng tồn, giữ chỗ và khả dụng theo từng mặt hàng tại từng kho.',
  'Kiểm kê':'Đối chiếu số lượng hệ thống với số lượng thực tế theo kho.',
  'Nhật ký hoạt động':'Theo dõi hành động, đối tượng và thời điểm người dùng thao tác.',
  'Báo cáo, thống kê':'Tổng hợp tình hình nhập, xuất và tồn kho.'
};
