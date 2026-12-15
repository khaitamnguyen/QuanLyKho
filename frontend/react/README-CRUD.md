# Cập nhật CRUD theo nghiệp vụ quản lý kho

## Đã cập nhật
- Form thêm mới dùng combobox cho các trường tham chiếu: loại hàng, đơn vị tính, nhà cung cấp, khách hàng, kho, người dùng, đơn mua, đơn bán và trạng thái chứng từ.
- Bổ sung chức năng sửa bản ghi; mã khóa chính không cho sửa khi cập nhật.
- Kiểm tra mã trùng và các trường bắt buộc trước khi lưu.
- Chặn xóa một số dữ liệu danh mục/chứng từ khi đang được dữ liệu khác tham chiếu.
- Tồn kho và nhật ký hoạt động không hiển thị thao tác CRUD thông thường.

## Lưu ý quan trọng
Đây vẫn là frontend demo dùng dữ liệu mẫu trong React state, chưa gọi API Spring Boot và chưa ghi SQL Server. Combobox hiện lấy lựa chọn từ dữ liệu mẫu đang có. Khi tích hợp backend, cần đổi các giá trị hiển thị thành mã khóa ngoại (MaNCC, MaKho, MaKhachHang, MaNguoiDung, MaDonMua, MaDonBan...) và kiểm tra quyền/trạng thái ở backend. Việc duyệt phiếu và cập nhật tồn kho phải được xử lý bằng transaction ở backend, không được tin vào trạng thái do trình duyệt gửi lên.
