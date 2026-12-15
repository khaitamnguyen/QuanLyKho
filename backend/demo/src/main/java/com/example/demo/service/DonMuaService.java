package com.example.demo.service;

import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.ChiTietDonMua;
import com.example.demo.entity.DonMua;
import com.example.demo.entity.NguoiDung;
import com.example.demo.entity.NhaCungCap;
import com.example.demo.entity.Kho;
import com.example.demo.entity.TrangThai;

import com.example.demo.repository.ChiTietDonMuaRepository;
import com.example.demo.repository.DonMuaRepository;
import com.example.demo.repository.NguoiDungRepository;
import com.example.demo.repository.NhaCungCapRepository;
import com.example.demo.repository.KhoRepository;
import com.example.demo.repository.HangHoaRepository;

@Service
@Transactional
public class DonMuaService {

    private final DonMuaRepository donMuaRepository;
    private final ChiTietDonMuaRepository chiTietDonMuaRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final KhoRepository khoRepository;
    private final HangHoaRepository hangHoaRepository;

    public DonMuaService(
            DonMuaRepository donMuaRepository, ChiTietDonMuaRepository chiTietDonMuaRepository,
            NguoiDungRepository nguoiDungRepository, NhaCungCapRepository nhaCungCapRepository,
            KhoRepository khoRepository, HangHoaRepository hangHoaRepository) {
        this.donMuaRepository = donMuaRepository;
        this.chiTietDonMuaRepository = chiTietDonMuaRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.nhaCungCapRepository = nhaCungCapRepository;
        this.khoRepository = khoRepository;
        this.hangHoaRepository = hangHoaRepository;
    }

    public List<DonMua> getAll() {
        return donMuaRepository.findAll();
    }

    public DonMua findById(String maDonMua) {
        Optional<DonMua> ketQua = donMuaRepository.findById(maDonMua);
        if (!ketQua.isPresent()) {
            throw new RuntimeException("Không tìm thấy đơn mua");
        }
        return ketQua.get();
    }


    public List<ChiTietDonMua> getChiTiet(String maDonMua) {
        findById(maDonMua);
        return chiTietDonMuaRepository.findByDonMua_MaDonMua(maDonMua);
    }

    @Transactional
    public DonMua addWithDetails(DonMua donMua, List<ChiTietDonMua> chiTiet, String maNguoiLap) {
        if (chiTiet == null || chiTiet.isEmpty()) {
            throw new RuntimeException("Đơn mua phải có ít nhất một hàng hóa!");
        }
        DonMua daLuu = add(donMua, maNguoiLap);
        Set<String> maHangDaChon = new HashSet<>();
        for (int i = 0; i < chiTiet.size(); i++) {
            ChiTietDonMua dong = chiTiet.get(i);
            if (dong.getHangHoa() == null || dong.getHangHoa().getMaHang() == null) {
                throw new RuntimeException("Vui lòng chọn hàng hóa trong đơn mua!");
            }
            if (!maHangDaChon.add(dong.getHangHoa().getMaHang())) {
                throw new RuntimeException("Không được chọn trùng hàng hóa trong đơn mua!");
            }
            if (dong.getSoLuongDat() == null || dong.getSoLuongDat() <= 0) {
                throw new RuntimeException("Số lượng đặt phải lớn hơn 0!");
            }
            if (dong.getDonGia() == null || dong.getDonGia().signum() <= 0) {
                throw new RuntimeException("Đơn giá phải lớn hơn 0!");
            }
            dong.setHangHoa(hangHoaRepository.findById(dong.getHangHoa().getMaHang()).orElseThrow(() -> new RuntimeException("Không tìm thấy hàng hóa!")));
            if (!Boolean.TRUE.equals(dong.getHangHoa().getTinhTrang())) {
                throw new RuntimeException("Hàng hóa đang ngừng hoạt động!");
            }
            dong.setMaCTDonMua(null);
            dong.setDonMua(daLuu);
            dong.setSoLuongDaNhan(0);
            chiTietDonMuaRepository.save(dong);
        }
        return daLuu;
    }

    @Transactional
    public DonMua updateWithDetails(String maDonMua, DonMua thongTinMoi, List<ChiTietDonMua> chiTietMoi) {
        if (chiTietMoi == null || chiTietMoi.isEmpty()) {
            throw new RuntimeException("Đơn mua phải có ít nhất một hàng hóa!");
        }
        DonMua daCapNhat = update(maDonMua, thongTinMoi);
        List<ChiTietDonMua> chiTietCu = chiTietDonMuaRepository.findByDonMua_MaDonMua(maDonMua);
        for (int i = 0; i < chiTietCu.size(); i++) {
            if (chiTietCu.get(i).getSoLuongDaNhan() != null && chiTietCu.get(i).getSoLuongDaNhan() > 0) {
                throw new RuntimeException("Không thể sửa đơn mua đã có hàng được nhận!");
            }
        }
        chiTietDonMuaRepository.deleteAll(chiTietCu);
        Set<String> maHangDaChon = new HashSet<>();
        for (int i = 0; i < chiTietMoi.size(); i++) {
            ChiTietDonMua dong = chiTietMoi.get(i);
            if (dong.getHangHoa() == null || dong.getHangHoa().getMaHang() == null || dong.getSoLuongDat() == null || dong.getSoLuongDat() <= 0 || dong.getDonGia() == null || dong.getDonGia().signum() <= 0) {
                throw new RuntimeException("Chi tiết đơn mua không hợp lệ!");
            }
            if (!maHangDaChon.add(dong.getHangHoa().getMaHang())) {
                throw new RuntimeException("Không được chọn trùng hàng hóa trong đơn mua!");
            }
            dong.setHangHoa(hangHoaRepository.findById(dong.getHangHoa().getMaHang()).orElseThrow(() -> new RuntimeException("Không tìm thấy hàng hóa!")));
            if (!Boolean.TRUE.equals(dong.getHangHoa().getTinhTrang())) {
                throw new RuntimeException("Hàng hóa đang ngừng hoạt động!");
            }
            dong.setMaCTDonMua(null);
            dong.setDonMua(daCapNhat);
            dong.setSoLuongDaNhan(0);
            chiTietDonMuaRepository.save(dong);
        }
        return daCapNhat;
    }

    private void kiemTraDonMuaChoDuyet(DonMua donMua) {
        if (!TrangThai.CHO_DUYET.equals(donMua.getTrangThai())) {
            throw new RuntimeException("Chỉ được thao tác với đơn mua đang chờ duyệt");
        }
    }

    public DonMua add(DonMua donMua, String maNguoiLap) {
        if (donMua.getMaDonMua() == null || donMua.getMaDonMua().trim().isEmpty()) {
            throw new RuntimeException("Mã đơn mua không được để trống");
        }
        if (donMuaRepository.existsById(donMua.getMaDonMua())) {
            throw new RuntimeException("Mã đơn mua đã tồn tại");
        }
        if (donMua.getNhaCungCap() == null || donMua.getNhaCungCap().getMaNCC() == null) {
            throw new RuntimeException("Vui lòng chọn nhà cung cấp");
        }
        if (donMua.getKho() == null || donMua.getKho().getMaKho() == null) {
            throw new RuntimeException("Vui lòng chọn kho");
        }
        Optional<NhaCungCap> ketQuaNCC = nhaCungCapRepository.findById(donMua.getNhaCungCap().getMaNCC());
        if (!ketQuaNCC.isPresent()) {
            throw new RuntimeException("Không tìm thấy nhà cung cấp");
        }
        NhaCungCap nhaCungCap = ketQuaNCC.get();
        if (!Boolean.TRUE.equals(nhaCungCap.getTinhTrang())) {
            throw new RuntimeException("Nhà cung cấp đã ngừng hoạt động");
        }
        Optional<Kho> ketQuaKho = khoRepository.findById(donMua.getKho().getMaKho());
        if (!ketQuaKho.isPresent()) {
            throw new RuntimeException("Không tìm thấy kho");
        }
        Kho kho = ketQuaKho.get();
        if (!Boolean.TRUE.equals(kho.getTinhTrang())) {
            throw new RuntimeException("Kho đã ngừng hoạt động");
        }
        NguoiDung nguoiLap = nguoiDungRepository.getReferenceById(maNguoiLap);
        donMua.setNhaCungCap(nhaCungCap);
        donMua.setKho(kho);
        donMua.setNguoiLap(nguoiLap);
        donMua.setTrangThai(TrangThai.CHO_DUYET);
        donMua.setNguoiDuyet(null);
        if (donMua.getLyDo() != null && donMua.getLyDo().trim().isEmpty()) donMua.setLyDo(null);
        return donMuaRepository.save(donMua);
    }

    public DonMua update(String maDonMua, DonMua thongTinMoi) {
        DonMua donMua = findById(maDonMua);
        kiemTraDonMuaChoDuyet(donMua);
        if (thongTinMoi.getNhaCungCap() == null || thongTinMoi.getNhaCungCap().getMaNCC() == null) {
            throw new RuntimeException("Vui lòng chọn nhà cung cấp");
        }
        if (thongTinMoi.getKho() == null || thongTinMoi.getKho().getMaKho() == null) {
            throw new RuntimeException("Vui lòng chọn kho");
        }
        Optional<NhaCungCap> ketQuaNCC = nhaCungCapRepository.findById(thongTinMoi.getNhaCungCap().getMaNCC());
        if (!ketQuaNCC.isPresent()) {
            throw new RuntimeException("Không tìm thấy nhà cung cấp");
        }
        NhaCungCap nhaCungCap = ketQuaNCC.get();
        if (!Boolean.TRUE.equals(nhaCungCap.getTinhTrang())) {
            throw new RuntimeException("Nhà cung cấp đã ngừng hoạt động");
        }
        Optional<Kho> ketQuaKho = khoRepository.findById(thongTinMoi.getKho().getMaKho());
        if (!ketQuaKho.isPresent()) {
            throw new RuntimeException("Không tìm thấy kho");
        }
        Kho kho = ketQuaKho.get();
        if (!Boolean.TRUE.equals(kho.getTinhTrang())) {
            throw new RuntimeException("Kho đã ngừng hoạt động");
        }
        donMua.setNhaCungCap(nhaCungCap);
        donMua.setKho(kho);
        donMua.setLyDo(thongTinMoi.getLyDo() == null || thongTinMoi.getLyDo().trim().isEmpty() ? null : thongTinMoi.getLyDo().trim());
        return donMuaRepository.save(donMua);
    }

    public DonMua approve(String maDonMua, String maNguoiDuyet) {
        DonMua donMua = findById(maDonMua);
        kiemTraDonMuaChoDuyet(donMua);
        if (donMua.getNguoiLap().getMaNguoiDung().equals(maNguoiDuyet)) {
            throw new RuntimeException("Người lập không được tự duyệt đơn mua");
        }
        List<ChiTietDonMua> danhSachChiTiet = chiTietDonMuaRepository.findByDonMua_MaDonMua(maDonMua);
        if (danhSachChiTiet == null || danhSachChiTiet.isEmpty()) {
            throw new RuntimeException("Đơn mua phải có ít nhất một chi tiết mới được duyệt");
        }
        for (ChiTietDonMua chiTiet : danhSachChiTiet) {
            if (chiTiet.getHangHoa() == null) {
                throw new RuntimeException("Chi tiết đơn mua chưa có hàng hóa");
            }
            if (chiTiet.getSoLuongDat() == null || chiTiet.getSoLuongDat() <= 0) {
                throw new RuntimeException("Số lượng đặt phải lớn hơn 0");
            }
            if (chiTiet.getDonGia() == null || chiTiet.getDonGia().signum() <= 0) {
                throw new RuntimeException("Đơn giá phải lớn hơn 0");
            }
            if (!Boolean.TRUE.equals(chiTiet.getHangHoa().getTinhTrang())) {
                throw new RuntimeException("Hàng hóa đã ngừng hoạt động");
            }
        }
        NguoiDung nguoiDuyet = nguoiDungRepository.getReferenceById(maNguoiDuyet);
        donMua.setNguoiDuyet(nguoiDuyet);
        donMua.setTrangThai(TrangThai.DA_DUYET);
        donMua.setLyDo(null);
        return donMuaRepository.save(donMua);
    }

    public DonMua reject(String maDonMua, String maNguoiDuyet, String lyDo) {
        DonMua donMua = findById(maDonMua);
        kiemTraDonMuaChoDuyet(donMua);
        if (donMua.getNguoiLap().getMaNguoiDung().equals(maNguoiDuyet)) {
            throw new RuntimeException("Người lập không được tự từ chối đơn mua");
        }
        if (lyDo == null || lyDo.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập lý do từ chối");
        }
        NguoiDung nguoiDuyet = nguoiDungRepository.getReferenceById(maNguoiDuyet);
        donMua.setNguoiDuyet(nguoiDuyet);
        donMua.setTrangThai(TrangThai.TU_CHOI);
        donMua.setLyDo(lyDo);
        return donMuaRepository.save(donMua);
    }

    public void delete(String maDonMua) {
        DonMua donMua = findById(maDonMua);
        kiemTraDonMuaChoDuyet(donMua);
        List<ChiTietDonMua> danhSachChiTiet = chiTietDonMuaRepository.findByDonMua_MaDonMua(maDonMua);
        if (danhSachChiTiet != null && !danhSachChiTiet.isEmpty()) {
            chiTietDonMuaRepository.deleteAll(danhSachChiTiet);
        }
        donMuaRepository.delete(donMua);
    }
}