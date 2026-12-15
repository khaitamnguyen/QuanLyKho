package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.entity.ChiTietDonMua;
import com.example.demo.entity.ChiTietPhieuNhap;
import com.example.demo.entity.DonMua;
import com.example.demo.entity.NguoiDung;
import com.example.demo.entity.PhieuNhap;
import com.example.demo.entity.TrangThai;

import com.example.demo.repository.ChiTietDonMuaRepository;
import com.example.demo.repository.ChiTietPhieuNhapRepository;
import com.example.demo.repository.DonMuaRepository;
import com.example.demo.repository.NguoiDungRepository;
import com.example.demo.repository.PhieuNhapRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class PhieuNhapService {

    private final PhieuNhapRepository phieuNhapRepository;
    private final ChiTietPhieuNhapRepository chiTietPhieuNhapRepository;
    private final ChiTietDonMuaRepository chiTietDonMuaRepository;
    private final DonMuaRepository donMuaRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final TonKhoService tonKhoService;
    private final KiemKeService kiemKeService;

    public PhieuNhapService(PhieuNhapRepository phieuNhapRepository,
            ChiTietPhieuNhapRepository chiTietPhieuNhapRepository, ChiTietDonMuaRepository chiTietDonMuaRepository,
            DonMuaRepository donMuaRepository, NguoiDungRepository nguoiDungRepository, TonKhoService tonKhoService,
            KiemKeService kiemKeService) {
        this.phieuNhapRepository = phieuNhapRepository;
        this.chiTietPhieuNhapRepository = chiTietPhieuNhapRepository;
        this.chiTietDonMuaRepository = chiTietDonMuaRepository;
        this.donMuaRepository = donMuaRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.tonKhoService = tonKhoService;
        this.kiemKeService = kiemKeService;
    }

    public List<PhieuNhap> getAll() {
        return phieuNhapRepository.findAll();
    }

    public PhieuNhap findById(String maPhieuNhap) {
        Optional<PhieuNhap> ketQua = phieuNhapRepository.findById(maPhieuNhap);
        if (!ketQua.isPresent()) {
            throw new RuntimeException("Không tìm thấy phiếu nhập!");
        }
        return ketQua.get();
    }

    public List<ChiTietPhieuNhap> getChiTiet(String maPhieuNhap) {
        findById(maPhieuNhap);
        return chiTietPhieuNhapRepository.findByPhieuNhap_MaPhieuNhap(maPhieuNhap);
    }

    private void kiemTraPhieuNhapChoDuyet(PhieuNhap phieuNhap) {
        if (!TrangThai.CHO_DUYET.equals(phieuNhap.getTrangThai())) {
            throw new RuntimeException("Chỉ được thao tác với phiếu nhập đang chờ duyệt!");
        }
    }

    @Transactional
    public PhieuNhap add(PhieuNhap phieuNhap, List<ChiTietPhieuNhap> danhSachChiTiet, String maNguoiLap) {
        if (phieuNhap.getMaPhieuNhap() == null || phieuNhap.getMaPhieuNhap().trim().isEmpty()) {
            throw new RuntimeException("Mã phiếu nhập không được để trống!");
        }
        if (phieuNhapRepository.existsById(phieuNhap.getMaPhieuNhap())) {
            throw new RuntimeException("Mã phiếu nhập đã tồn tại!");
        }
        if (phieuNhap.getDonMua() == null || phieuNhap.getDonMua().getMaDonMua() == null) {
            throw new RuntimeException("Vui lòng chọn đơn mua!");
        }
        Optional<DonMua> ketQuaDonMua = donMuaRepository.findById(phieuNhap.getDonMua().getMaDonMua());
        if (!ketQuaDonMua.isPresent()) {
            throw new RuntimeException("Không tìm thấy đơn mua!");
        }
        DonMua donMua = ketQuaDonMua.get();
        if (donMua.getKho() == null) {
            throw new RuntimeException("Đơn mua chưa có kho!");
        }
        String maKho = donMua.getKho().getMaKho();
        kiemKeService.kiemTraKhoDangKiemKe(maKho);
        if (!TrangThai.DA_DUYET.equals(donMua.getTrangThai()) && !TrangThai.DANG_NHAP.equals(donMua.getTrangThai())) {
            throw new RuntimeException("Đơn mua chưa được duyệt hoặc đã nhập đủ hàng!");
        }
        if (danhSachChiTiet == null || danhSachChiTiet.isEmpty()) {
            throw new RuntimeException("Phiếu nhập phải có ít nhất một chi tiết!");
        }
        List<ChiTietPhieuNhap> chiTietHopLe = new ArrayList<>();
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietPhieuNhap chiTiet = danhSachChiTiet.get(i);
            if (chiTiet == null || chiTiet.getChiTietDonMua() == null
                    || chiTiet.getChiTietDonMua().getMaCTDonMua() == null) {
                throw new RuntimeException("Vui lòng chọn chi tiết đơn mua!");
            }
            if (chiTiet.getSoLuongThucNhan() == null || chiTiet.getSoLuongThucNhan() <= 0) {
                throw new RuntimeException("Số lượng thực nhận phải lớn hơn 0!");
            }
            Optional<ChiTietDonMua> ketQuaChiTietDonMua = chiTietDonMuaRepository
                    .findById(chiTiet.getChiTietDonMua().getMaCTDonMua());
            if (!ketQuaChiTietDonMua.isPresent()) {
                throw new RuntimeException("Không tìm thấy chi tiết đơn mua!");
            }
            ChiTietDonMua chiTietDonMua = ketQuaChiTietDonMua.get();
            if (chiTietDonMua.getDonMua() == null
                    || !donMua.getMaDonMua().equals(chiTietDonMua.getDonMua().getMaDonMua())) {
                throw new RuntimeException("Chi tiết không thuộc đơn mua đã chọn!");
            }
            if (chiTietDonMua.getHangHoa() == null) {
                throw new RuntimeException("Chi tiết đơn mua chưa có hàng hóa!");
            }
            if (!Boolean.TRUE.equals(chiTietDonMua.getHangHoa().getTinhTrang())) {
                throw new RuntimeException("Hàng hóa đã ngừng hoạt động!");
            }
            Integer soLuongDat = chiTietDonMua.getSoLuongDat();
            Integer soLuongDaNhan = chiTietDonMua.getSoLuongDaNhan();
            if (soLuongDat == null || soLuongDaNhan == null) {
                throw new RuntimeException(
                        "Thông tin số lượng đơn mua không hợp lệ!");
            }
            for (int j = 0; j < chiTietHopLe.size(); j++) {
                Integer maCTCu = chiTietHopLe.get(j).getChiTietDonMua().getMaCTDonMua();
                if (maCTCu.equals(chiTietDonMua.getMaCTDonMua())) {
                    throw new RuntimeException("Không được chọn trùng chi tiết đơn mua!");
                }
            }
            int soLuongChoDuyet = 0;
            List<ChiTietPhieuNhap> danhSachPhieuNhap = chiTietPhieuNhapRepository
                    .findByChiTietDonMua_MaCTDonMua(chiTietDonMua.getMaCTDonMua());
            for (int j = 0; j < danhSachPhieuNhap.size(); j++) {
                ChiTietPhieuNhap chiTietCu = danhSachPhieuNhap.get(j);
                if (TrangThai.CHO_DUYET.equals(
                        chiTietCu.getPhieuNhap().getTrangThai())) {
                    soLuongChoDuyet += chiTietCu.getSoLuongThucNhan();
                }
            }
            int soLuongConLai = soLuongDat - soLuongDaNhan - soLuongChoDuyet;
            if (chiTiet.getSoLuongThucNhan() > soLuongConLai) {
                throw new RuntimeException("Số lượng thực nhận vượt quá số lượng còn phải nhận!");
            }
            chiTiet.setChiTietDonMua(chiTietDonMua);
            chiTietHopLe.add(chiTiet);
        }
        NguoiDung nguoiLap = nguoiDungRepository.getReferenceById(maNguoiLap);
        phieuNhap.setDonMua(donMua);
        phieuNhap.setNguoiLap(nguoiLap);
        phieuNhap.setNguoiDuyet(null);
        phieuNhap.setTrangThai(TrangThai.CHO_DUYET);
        PhieuNhap phieuNhapDaLuu = phieuNhapRepository.save(phieuNhap);
        for (int i = 0; i < chiTietHopLe.size(); i++) {
            ChiTietPhieuNhap chiTiet = chiTietHopLe.get(i);
            chiTiet.setPhieuNhap(phieuNhapDaLuu);
            chiTietPhieuNhapRepository.save(chiTiet);
        }
        return phieuNhapDaLuu;
    }

    @Transactional
    public PhieuNhap update(String maPhieuNhap, List<ChiTietPhieuNhap> danhSachChiTietMoi) {
        PhieuNhap phieuNhap = findById(maPhieuNhap);
        kiemTraPhieuNhapChoDuyet(phieuNhap);
        DonMua donMua = phieuNhap.getDonMua();
        if (donMua == null || donMua.getKho() == null) {
            throw new RuntimeException("Phiếu nhập chưa có đơn mua hoặc đơn mua chưa có kho!");
        }
        String maKho = donMua.getKho().getMaKho();
        kiemKeService.kiemTraKhoDangKiemKe(maKho);
        if (!TrangThai.DA_DUYET.equals(donMua.getTrangThai()) && !TrangThai.DANG_NHAP.equals(donMua.getTrangThai())) {
            throw new RuntimeException("Đơn mua không còn ở trạng thái được nhập hàng!");
        }
        if (danhSachChiTietMoi == null || danhSachChiTietMoi.isEmpty()) {
            throw new RuntimeException("Phiếu nhập phải có ít nhất một chi tiết!");
        }
        List<ChiTietPhieuNhap> danhSachChiTietCu = chiTietPhieuNhapRepository.findByPhieuNhap_MaPhieuNhap(maPhieuNhap);
        List<ChiTietPhieuNhap> chiTietHopLe = new ArrayList<>();
        for (int i = 0; i < danhSachChiTietMoi.size(); i++) {
            ChiTietPhieuNhap chiTiet = danhSachChiTietMoi.get(i);
            if (chiTiet == null || chiTiet.getChiTietDonMua() == null
                    || chiTiet.getChiTietDonMua().getMaCTDonMua() == null) {
                throw new RuntimeException("Vui lòng chọn chi tiết đơn mua!");
            }
            if (chiTiet.getSoLuongThucNhan() == null || chiTiet.getSoLuongThucNhan() <= 0) {
                throw new RuntimeException("Số lượng thực nhận phải lớn hơn 0!");
            }
            Optional<ChiTietDonMua> ketQua = chiTietDonMuaRepository
                    .findById(chiTiet.getChiTietDonMua().getMaCTDonMua());
            if (!ketQua.isPresent()) {
                throw new RuntimeException("Không tìm thấy chi tiết đơn mua!");
            }
            ChiTietDonMua chiTietDonMua = ketQua.get();
            if (chiTietDonMua.getDonMua() == null
                    || !donMua.getMaDonMua().equals(chiTietDonMua.getDonMua().getMaDonMua())) {
                throw new RuntimeException("Chi tiết không thuộc đơn mua của phiếu nhập!");
            }
            if (chiTietDonMua.getHangHoa() == null) {
                throw new RuntimeException("Chi tiết đơn mua chưa có hàng hóa!");
            }
            if (!Boolean.TRUE.equals(chiTietDonMua.getHangHoa().getTinhTrang())) {
                throw new RuntimeException("Hàng hóa đã ngừng hoạt động!");
            }
            int soLuongDat = chiTietDonMua.getSoLuongDat();
            int soLuongDaNhan = chiTietDonMua.getSoLuongDaNhan();
            for (int j = 0; j < chiTietHopLe.size(); j++) {
                Integer maCTCu = chiTietHopLe.get(j).getChiTietDonMua().getMaCTDonMua();
                if (maCTCu.equals(chiTietDonMua.getMaCTDonMua())) {
                    throw new RuntimeException("Không được chọn trùng chi tiết đơn mua!");
                }
            }
            int soLuongChoDuyet = 0;
            List<ChiTietPhieuNhap> danhSachLienQuan = chiTietPhieuNhapRepository
                    .findByChiTietDonMua_MaCTDonMua(chiTietDonMua.getMaCTDonMua());
            for (int j = 0; j < danhSachLienQuan.size(); j++) {
                ChiTietPhieuNhap chiTietKhac = danhSachLienQuan.get(j);
                String maPhieuNhapKhac = chiTietKhac.getPhieuNhap().getMaPhieuNhap();
                if (!maPhieuNhap.equals(maPhieuNhapKhac)
                        && TrangThai.CHO_DUYET.equals(chiTietKhac.getPhieuNhap().getTrangThai())) {
                    soLuongChoDuyet += chiTietKhac.getSoLuongThucNhan();
                }
            }
            int soLuongConLai = soLuongDat - soLuongDaNhan - soLuongChoDuyet;
            if (chiTiet.getSoLuongThucNhan() > soLuongConLai) {
                throw new RuntimeException("Số lượng thực nhận vượt quá số lượng còn phải nhận!");
            }
            chiTiet.setChiTietDonMua(chiTietDonMua);
            chiTiet.setPhieuNhap(phieuNhap);
            chiTietHopLe.add(chiTiet);
        }
        if (!danhSachChiTietCu.isEmpty()) {
            chiTietPhieuNhapRepository.deleteAll(danhSachChiTietCu);
        }
        for (int i = 0; i < chiTietHopLe.size(); i++) {
            chiTietPhieuNhapRepository.save(chiTietHopLe.get(i));
        }
        return phieuNhap;
    }

    @Transactional
    public PhieuNhap approve(String maPhieuNhap, String maNguoiDuyet) {
        PhieuNhap phieuNhap = findById(maPhieuNhap);
        kiemTraPhieuNhapChoDuyet(phieuNhap);
        if (phieuNhap.getNguoiLap() != null && maNguoiDuyet.equals(phieuNhap.getNguoiLap().getMaNguoiDung())) {
            throw new RuntimeException("Người lập không được duyệt phiếu nhập của chính mình!");
        }
        DonMua donMua = phieuNhap.getDonMua();
        if (donMua == null) {
            throw new RuntimeException("Phiếu nhập chưa có đơn mua!");
        }
        if (donMua.getKho() == null) {
            throw new RuntimeException("Đơn mua chưa có kho!");
        }
        String maKhoKT = donMua.getKho().getMaKho();
        kiemKeService.kiemTraKhoDangKiemKe(maKhoKT);
        List<ChiTietPhieuNhap> danhSachChiTietPhieuNhap = chiTietPhieuNhapRepository
                .findByPhieuNhap_MaPhieuNhap(maPhieuNhap);
        if (danhSachChiTietPhieuNhap.isEmpty()) {
            throw new RuntimeException("Phiếu nhập chưa có chi tiết!");
        }
        List<ChiTietDonMua> danhSachChiTietDonMua = chiTietDonMuaRepository.findByDonMua_MaDonMua(donMua.getMaDonMua());
        for (int i = 0; i < danhSachChiTietPhieuNhap.size(); i++) {
            ChiTietPhieuNhap chiTiet = danhSachChiTietPhieuNhap.get(i);
            ChiTietDonMua chiTietDonMua = chiTiet.getChiTietDonMua();
            int soLuongThucNhan = chiTiet.getSoLuongThucNhan();
            String maHang = chiTietDonMua.getHangHoa().getMaHang();
            String maKho = donMua.getKho().getMaKho();
            tonKhoService.nhapKho(maHang, maKho, soLuongThucNhan);
            int soLuongDaNhan = chiTietDonMua.getSoLuongDaNhan();
            chiTietDonMua.setSoLuongDaNhan(soLuongDaNhan + soLuongThucNhan);
            chiTietDonMuaRepository.save(chiTietDonMua);
        }
        boolean daNhanDu = true;
        for (int i = 0; i < danhSachChiTietDonMua.size(); i++) {
            ChiTietDonMua chiTietDonMua = danhSachChiTietDonMua.get(i);
            if (chiTietDonMua.getSoLuongDaNhan() < chiTietDonMua.getSoLuongDat()) {
                daNhanDu = false;
                break;
            }
        }
        if (daNhanDu) {
            donMua.setTrangThai(TrangThai.DA_NHAP_DU);
        } else {
            donMua.setTrangThai(TrangThai.DANG_NHAP);
        }
        NguoiDung nguoiDuyet = nguoiDungRepository.getReferenceById(maNguoiDuyet);
        phieuNhap.setNguoiDuyet(nguoiDuyet);
        phieuNhap.setTrangThai(TrangThai.DA_DUYET);
        return phieuNhapRepository.save(phieuNhap);
    }

    @Transactional
    public PhieuNhap reject(String maPhieuNhap, String maNguoiDuyet) {
        PhieuNhap phieuNhap = findById(maPhieuNhap);
        kiemTraPhieuNhapChoDuyet(phieuNhap);
        if (phieuNhap.getNguoiLap() != null && maNguoiDuyet.equals(phieuNhap.getNguoiLap().getMaNguoiDung())) {
            throw new RuntimeException("Người lập không được từ chối phiếu nhập của chính mình!");
        }
        NguoiDung nguoiDuyet = nguoiDungRepository.getReferenceById(maNguoiDuyet);
        phieuNhap.setNguoiDuyet(nguoiDuyet);
        phieuNhap.setTrangThai(TrangThai.TU_CHOI);
        return phieuNhapRepository.save(phieuNhap);
    }

    @Transactional
    public void delete(String maPhieuNhap) {
        PhieuNhap phieuNhap = findById(maPhieuNhap);
        if (!TrangThai.CHO_DUYET.equals(phieuNhap.getTrangThai())
                && !TrangThai.TU_CHOI.equals(phieuNhap.getTrangThai())) {
            throw new RuntimeException("Chỉ được xóa phiếu nhập đang chờ duyệt hoặc đã bị từ chối!");
        }
        List<ChiTietPhieuNhap> danhSachChiTiet = chiTietPhieuNhapRepository.findByPhieuNhap_MaPhieuNhap(maPhieuNhap);
        if (!danhSachChiTiet.isEmpty()) {
            chiTietPhieuNhapRepository.deleteAll(danhSachChiTiet);
        }
        phieuNhapRepository.delete(phieuNhap);
    }
}