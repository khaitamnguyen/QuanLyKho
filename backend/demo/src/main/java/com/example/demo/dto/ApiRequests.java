package com.example.demo.dto;

import java.util.List;
import com.example.demo.entity.*;

public final class ApiRequests {
    private ApiRequests() {}
    public record LoginRequest(String tenDangNhap, String matKhau) {}
    public record DonMuaRequest(DonMua donMua, List<ChiTietDonMua> chiTiet) {}
    public record DonBanRequest(DonBan donBan, List<ChiTietDonBan> chiTiet) {}
    public record PhieuNhapRequest(PhieuNhap phieuNhap, List<ChiTietPhieuNhap> chiTiet) {}
    public record PhieuXuatRequest(PhieuXuat phieuXuat, List<ChiTietPhieuXuat> chiTiet) {}
    public record KiemKeCreateRequest(String maKiemKe, String maKho) {}
    public record KiemKeLineRequest(Integer soLuongThucTe) {}
    public record RejectRequest(String lyDo) {}
}
