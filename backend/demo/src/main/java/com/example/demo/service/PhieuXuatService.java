
package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.ChiTietDonBan;
import com.example.demo.entity.ChiTietPhieuXuat;
import com.example.demo.entity.DonBan;
import com.example.demo.entity.NguoiDung;
import com.example.demo.entity.PhieuXuat;
import com.example.demo.entity.TrangThai;

import com.example.demo.repository.ChiTietDonBanRepository;
import com.example.demo.repository.ChiTietPhieuXuatRepository;
import com.example.demo.repository.DonBanRepository;
import com.example.demo.repository.NguoiDungRepository;
import com.example.demo.repository.PhieuXuatRepository;

@Service
public class PhieuXuatService {

    private final PhieuXuatRepository phieuXuatRepository;
    private final ChiTietPhieuXuatRepository chiTietPhieuXuatRepository;
    private final DonBanRepository donBanRepository;
    private final ChiTietDonBanRepository chiTietDonBanRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final TonKhoService tonKhoService;
    private final KiemKeService kiemKeService;

    public PhieuXuatService(PhieuXuatRepository phieuXuatRepository,
            ChiTietPhieuXuatRepository chiTietPhieuXuatRepository, DonBanRepository donBanRepository,
            ChiTietDonBanRepository chiTietDonBanRepository, NguoiDungRepository nguoiDungRepository,
            TonKhoService tonKhoService, KiemKeService kiemKeService) {
        this.phieuXuatRepository = phieuXuatRepository;
        this.chiTietPhieuXuatRepository = chiTietPhieuXuatRepository;
        this.donBanRepository = donBanRepository;
        this.chiTietDonBanRepository = chiTietDonBanRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.tonKhoService = tonKhoService;
        this.kiemKeService = kiemKeService;
    }

    public List<PhieuXuat> getAll() {
        return phieuXuatRepository.findAll();
    }

    public PhieuXuat findById(String maPhieuXuat) {
        return phieuXuatRepository.findById(maPhieuXuat)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu xuất!"));
    }

    public List<ChiTietPhieuXuat> getChiTiet(String maPhieuXuat) {
        findById(maPhieuXuat);
        return chiTietPhieuXuatRepository.findByPhieuXuat_MaPhieuXuat(maPhieuXuat);
    }

    private void kiemTraPhieuXuatChoDuyet(PhieuXuat phieuXuat) {
        if (!TrangThai.CHO_DUYET.equals(phieuXuat.getTrangThai())) {
            throw new RuntimeException("Phiếu xuất không ở trạng thái chờ duyệt!");
        }
    }

    private List<ChiTietPhieuXuat> kiemTraChiTiet(String maDonBan, List<ChiTietPhieuXuat> danhSachChiTiet) {
        if (danhSachChiTiet == null || danhSachChiTiet.isEmpty()) {
            throw new RuntimeException("Phiếu xuất phải có ít nhất một chi tiết!");
        }
        donBanRepository.findById(maDonBan).orElseThrow(() -> new RuntimeException("Không tìm thấy đơn bán!"));
        List<ChiTietDonBan> danhSachChiTietDonBan = chiTietDonBanRepository.findByDonBan_MaDonBan(maDonBan);
        if (danhSachChiTietDonBan.isEmpty()) {
            throw new RuntimeException("Đơn bán chưa có chi tiết!");
        }
        if (danhSachChiTiet.size() != danhSachChiTietDonBan.size()) {
            throw new RuntimeException("Phiếu xuất phải có đầy đủ hàng hóa trong đơn bán!");
        }
        List<ChiTietPhieuXuat> chiTietHopLe = new ArrayList<>();
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietPhieuXuat chiTiet = danhSachChiTiet.get(i);
            if (chiTiet == null || chiTiet.getChiTietDonBan() == null
                    || chiTiet.getChiTietDonBan().getMaCTDonBan() == null) {
                throw new RuntimeException("Vui lòng chọn chi tiết đơn bán!");
            }
            if (chiTiet.getSoLuongThucXuat() == null || chiTiet.getSoLuongThucXuat() <= 0) {
                throw new RuntimeException("Số lượng thực xuất phải lớn hơn 0!");
            }
            Integer maCTDonBan = chiTiet.getChiTietDonBan().getMaCTDonBan();
            Optional<ChiTietDonBan> ketQua = chiTietDonBanRepository.findById(maCTDonBan);
            if (!ketQua.isPresent()) {
                throw new RuntimeException("Không tìm thấy chi tiết đơn bán!");
            }
            ChiTietDonBan chiTietDonBan = ketQua.get();
            if (chiTietDonBan.getDonBan() == null || !maDonBan.equals(chiTietDonBan.getDonBan().getMaDonBan())) {
                throw new RuntimeException("Chi tiết không thuộc đơn bán đã chọn!");
            }
            if (!chiTiet.getSoLuongThucXuat().equals(chiTietDonBan.getSoLuong())) {
                throw new RuntimeException("Số lượng thực xuất phải bằng số lượng trong đơn bán!");
            }
            for (int j = 0; j < chiTietHopLe.size(); j++) {
                Integer maCTCu = chiTietHopLe.get(j).getChiTietDonBan().getMaCTDonBan();
                if (maCTCu.equals(maCTDonBan)) {
                    throw new RuntimeException("Không được chọn trùng chi tiết đơn bán!");
                }
            }
            chiTiet.setChiTietDonBan(chiTietDonBan);
            chiTietHopLe.add(chiTiet);
        }
        for (int i = 0; i < danhSachChiTietDonBan.size(); i++) {
            Integer maCTDonBan = danhSachChiTietDonBan.get(i).getMaCTDonBan();
            boolean timThay = false;
            for (int j = 0; j < chiTietHopLe.size(); j++) {
                if (maCTDonBan.equals(chiTietHopLe.get(j).getChiTietDonBan().getMaCTDonBan())) {
                    timThay = true;
                    break;
                }
            }
            if (!timThay) {
                throw new RuntimeException("Phiếu xuất còn thiếu hàng hóa trong đơn bán!");
            }
        }
        return chiTietHopLe;
    }

    @Transactional
    public PhieuXuat add(PhieuXuat phieuXuat, List<ChiTietPhieuXuat> danhSachChiTiet, String maNguoiLap) {
        if (phieuXuat.getMaPhieuXuat() == null || phieuXuat.getMaPhieuXuat().trim().isEmpty()) {
            throw new RuntimeException("Mã phiếu xuất không được để trống!");
        }
        if (phieuXuatRepository.existsById(phieuXuat.getMaPhieuXuat())) {
            throw new RuntimeException("Mã phiếu xuất đã tồn tại!");
        }
        if (phieuXuat.getDonBan() == null || phieuXuat.getDonBan().getMaDonBan() == null) {
            throw new RuntimeException("Vui lòng chọn đơn bán!");
        }
        String maDonBan = phieuXuat.getDonBan().getMaDonBan();
        DonBan donBan = donBanRepository.findById(maDonBan)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn bán!"));
        if (donBan.getKho() == null) {
            throw new RuntimeException("Đơn bán chưa có kho!");
        }
        String maKho = donBan.getKho().getMaKho();
        kiemKeService.kiemTraKhoDangKiemKe(maKho);
        if (!TrangThai.DA_DUYET.equals(donBan.getTrangThai())) {
            throw new RuntimeException("Đơn bán chưa được duyệt hoặc đã lập phiếu xuất!");
        }
        if (phieuXuatRepository.existsByDonBan_MaDonBan(maDonBan)) {
            throw new RuntimeException("Đơn bán này đã có phiếu xuất!");
        }
        List<ChiTietPhieuXuat> chiTietHopLe = kiemTraChiTiet(maDonBan, danhSachChiTiet);
        NguoiDung nguoiLap = nguoiDungRepository.getReferenceById(maNguoiLap);
        phieuXuat.setDonBan(donBan);
        phieuXuat.setNguoiLap(nguoiLap);
        phieuXuat.setNguoiDuyet(null);
        phieuXuat.setTrangThai(TrangThai.CHO_DUYET);
        PhieuXuat phieuXuatDaLuu = phieuXuatRepository.save(phieuXuat);
        for (int i = 0; i < chiTietHopLe.size(); i++) {
            ChiTietPhieuXuat chiTiet = chiTietHopLe.get(i);
            chiTiet.setMaCTPhieuXuat(null);
            chiTiet.setPhieuXuat(phieuXuatDaLuu);
            chiTietPhieuXuatRepository.save(chiTiet);
        }
        donBan.setTrangThai(TrangThai.DA_LAP_PHIEU_XUAT);
        donBanRepository.save(donBan);
        return phieuXuatDaLuu;
    }

    @Transactional
    public PhieuXuat update(String maPhieuXuat, List<ChiTietPhieuXuat> danhSachChiTietMoi) {
        PhieuXuat phieuXuat = findById(maPhieuXuat);
        kiemTraPhieuXuatChoDuyet(phieuXuat);
        DonBan donBan = phieuXuat.getDonBan();
        if (donBan == null || donBan.getKho() == null) {
            throw new RuntimeException("Phiếu xuất chưa có đơn bán hoặc đơn bán chưa có kho!");
        }
        String maDonBan = donBan.getMaDonBan();
        String maKho = donBan.getKho().getMaKho();
        kiemKeService.kiemTraKhoDangKiemKe(maKho);
        List<ChiTietPhieuXuat> chiTietHopLe = kiemTraChiTiet(maDonBan, danhSachChiTietMoi);
        List<ChiTietPhieuXuat> danhSachChiTietCu = chiTietPhieuXuatRepository.findByPhieuXuat_MaPhieuXuat(maPhieuXuat);
        if (!danhSachChiTietCu.isEmpty()) {
            chiTietPhieuXuatRepository.deleteAll(danhSachChiTietCu);
        }
        for (int i = 0; i < chiTietHopLe.size(); i++) {
            ChiTietPhieuXuat chiTiet = chiTietHopLe.get(i);
            chiTiet.setMaCTPhieuXuat(null);
            chiTiet.setPhieuXuat(phieuXuat);
            chiTietPhieuXuatRepository.save(chiTiet);
        }
        return phieuXuat;
    }

    @Transactional
    public PhieuXuat approve(String maPhieuXuat, String maNguoiDuyet) {
        PhieuXuat phieuXuat = findById(maPhieuXuat);
        kiemTraPhieuXuatChoDuyet(phieuXuat);
        DonBan donBan = phieuXuat.getDonBan();
        if (donBan == null || donBan.getKho() == null) {
            throw new RuntimeException("Phiếu xuất chưa có đơn bán hoặc đơn bán chưa có kho!");
        }
        if (phieuXuat.getNguoiLap() != null && maNguoiDuyet.equals(phieuXuat.getNguoiLap().getMaNguoiDung())) {
            throw new RuntimeException("Người lập không được tự duyệt phiếu xuất!");
        }
        String maKhoKT = donBan.getKho().getMaKho();
        kiemKeService.kiemTraKhoDangKiemKe(maKhoKT);
        List<ChiTietPhieuXuat> danhSachChiTiet = chiTietPhieuXuatRepository.findByPhieuXuat_MaPhieuXuat(maPhieuXuat);
        if (danhSachChiTiet.isEmpty()) {
            throw new RuntimeException("Phiếu xuất chưa có chi tiết!");
        }
        if (!TrangThai.DA_LAP_PHIEU_XUAT.equals(donBan.getTrangThai())) {
            throw new RuntimeException("Đơn bán không ở trạng thái đã lập phiếu xuất!");
        }
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietPhieuXuat chiTiet = danhSachChiTiet.get(i);
            ChiTietDonBan chiTietDonBan = chiTiet.getChiTietDonBan();
            String maHang = chiTietDonBan.getHangHoa().getMaHang();
            String maKho = donBan.getKho().getMaKho();
            int soLuong = chiTiet.getSoLuongThucXuat();
            tonKhoService.xuatKho(maHang, maKho, soLuong);
        }
        NguoiDung nguoiDuyet = nguoiDungRepository.getReferenceById(maNguoiDuyet);
        phieuXuat.setNguoiDuyet(nguoiDuyet);
        phieuXuat.setTrangThai(TrangThai.DA_DUYET);
        donBan.setTrangThai(TrangThai.DA_XUAT_KHO);
        donBanRepository.save(donBan);
        return phieuXuatRepository.save(phieuXuat);
    }

    @Transactional
    public PhieuXuat reject(String maPhieuXuat, String maNguoiDuyet) {
        PhieuXuat phieuXuat = findById(maPhieuXuat);
        kiemTraPhieuXuatChoDuyet(phieuXuat);
        if (phieuXuat.getNguoiLap() != null && maNguoiDuyet.equals(phieuXuat.getNguoiLap().getMaNguoiDung())) {
            throw new RuntimeException("Người lập không được tự từ chối phiếu xuất!");
        }
        NguoiDung nguoiDuyet = nguoiDungRepository.findById(maNguoiDuyet)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người duyệt!"));
        phieuXuat.setNguoiDuyet(nguoiDuyet);
        phieuXuat.setTrangThai(TrangThai.TU_CHOI);
        return phieuXuatRepository.save(phieuXuat);
    }

    @Transactional
    public void delete(String maPhieuXuat) {
        PhieuXuat phieuXuat = findById(maPhieuXuat);
        if (!TrangThai.CHO_DUYET.equals(phieuXuat.getTrangThai())
                && !TrangThai.TU_CHOI.equals(phieuXuat.getTrangThai())) {
            throw new RuntimeException("Chỉ được xóa phiếu xuất đang chờ duyệt hoặc đã bị từ chối!");
        }
        List<ChiTietPhieuXuat> danhSachChiTiet = chiTietPhieuXuatRepository.findByPhieuXuat_MaPhieuXuat(maPhieuXuat);
        if (!danhSachChiTiet.isEmpty()) {
            chiTietPhieuXuatRepository.deleteAll(danhSachChiTiet);
        }
        DonBan donBan = phieuXuat.getDonBan();
        if (donBan != null && TrangThai.DA_LAP_PHIEU_XUAT.equals(donBan.getTrangThai())) {
            donBan.setTrangThai(TrangThai.DA_DUYET);
            donBanRepository.save(donBan);
        }
        phieuXuatRepository.delete(phieuXuat);
    }
}
