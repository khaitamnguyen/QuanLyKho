package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.KiemKe;
import com.example.demo.entity.ChiTietKiemKe;
import com.example.demo.entity.Kho;
import com.example.demo.entity.NguoiDung;
import com.example.demo.entity.TonKho;
import com.example.demo.entity.TrangThai;

import com.example.demo.repository.KiemKeRepository;
import com.example.demo.repository.ChiTietKiemKeRepository;
import com.example.demo.repository.KhoRepository;
import com.example.demo.repository.NguoiDungRepository;
import com.example.demo.repository.TonKhoRepository;

@Service
public class KiemKeService {

    private final KiemKeRepository kiemKeRepository;
    private final ChiTietKiemKeRepository chiTietKiemKeRepository;
    private final KhoRepository khoRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final TonKhoRepository tonKhoRepository;

    public KiemKeService(KiemKeRepository kiemKeRepository, ChiTietKiemKeRepository chiTietKiemKeRepository,
            KhoRepository khoRepository, NguoiDungRepository nguoiDungRepository, TonKhoRepository tonKhoRepository) {
        this.kiemKeRepository = kiemKeRepository;
        this.chiTietKiemKeRepository = chiTietKiemKeRepository;
        this.khoRepository = khoRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.tonKhoRepository = tonKhoRepository;
    }

    public List<KiemKe> getAll() {
        return kiemKeRepository.findAll();
    }

    public KiemKe findById(String maKiemKe) {
        return kiemKeRepository.findById(maKiemKe)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu kiểm kê!"));
    }

    public List<ChiTietKiemKe> getChiTiet(String maKiemKe) {
        findById(maKiemKe);
        return chiTietKiemKeRepository.findByKiemKe_MaKiemKe(maKiemKe);
    }

    public void kiemTraKhoDangKiemKe(String maKho) {
        List<String> danhSachTrangThai = new ArrayList<>();
        danhSachTrangThai.add(TrangThai.DANG_KIEM);
        danhSachTrangThai.add(TrangThai.CHO_DUYET);
        boolean dangKiemKe = kiemKeRepository.existsByKho_MaKhoAndTrangThaiIn(maKho, danhSachTrangThai);
        if (dangKiemKe) {
            throw new RuntimeException("Kho đang trong quá trình kiểm kê, không thể thực hiện nhập hoặc xuất kho!");
        }
    }

    private KiemKe kiemTraPhieuDangKiem(String maKiemKe) {
        KiemKe kiemKe = findById(maKiemKe);
        if (!TrangThai.DANG_KIEM.equals(kiemKe.getTrangThai())) {
            throw new RuntimeException("Phiếu kiểm kê không ở trạng thái đang kiểm!");
        }
        return kiemKe;
    }

    @Transactional
    public KiemKe add(String maKiemKe, String maKho, String maNguoiLap) {
        if (maKiemKe == null || maKiemKe.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập mã kiểm kê!");
        }
        if (kiemKeRepository.existsById(maKiemKe)) {
            throw new RuntimeException("Mã kiểm kê đã tồn tại!");
        }
        Kho kho = khoRepository.findById(maKho).orElseThrow(() -> new RuntimeException("Không tìm thấy kho!"));
        if (!Boolean.TRUE.equals(kho.getTinhTrang())) {
            throw new RuntimeException("Kho đang ngừng hoạt động!");
        }
        NguoiDung nguoiLap = nguoiDungRepository.findById(maNguoiLap)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người lập!"));
        List<String> danhSachTrangThai = new ArrayList<>();
        danhSachTrangThai.add(TrangThai.DANG_KIEM);
        danhSachTrangThai.add(TrangThai.CHO_DUYET);
        boolean dangKiemKe = kiemKeRepository.existsByKho_MaKhoAndTrangThaiIn(maKho, danhSachTrangThai);
        if (dangKiemKe) {
            throw new RuntimeException("Kho đang có phiếu kiểm kê chưa hoàn thành!");
        }
        List<TonKho> danhSachTonKho = tonKhoRepository.findByKho_MaKho(maKho);
        if (danhSachTonKho.isEmpty()) {
            throw new RuntimeException("Kho chưa có hàng hóa để kiểm kê!");
        }
        KiemKe kiemKe = new KiemKe();
        kiemKe.setMaKiemKe(maKiemKe);
        kiemKe.setKho(kho);
        kiemKe.setNguoiLap(nguoiLap);
        kiemKe.setTrangThai(TrangThai.DANG_KIEM);
        kiemKe.setNguoiDuyet(null);
        kiemKe.setLyDo(null);
        kiemKeRepository.save(kiemKe);
        for (int i = 0; i < danhSachTonKho.size(); i++) {
            TonKho tonKho = danhSachTonKho.get(i);
            ChiTietKiemKe chiTiet = new ChiTietKiemKe();
            chiTiet.setKiemKe(kiemKe);
            chiTiet.setHangHoa(tonKho.getHangHoa());
            chiTiet.setSoLuongHeThong(tonKho.getSoLuongTon());
            chiTiet.setSoLuongThucTe(null);
            chiTietKiemKeRepository.save(chiTiet);
        }
        return kiemKe;
    }

    @Transactional
    public ChiTietKiemKe capNhatChiTiet(Integer maCTKiemKe, Integer soLuongThucTe) {
        if (soLuongThucTe == null || soLuongThucTe < 0) {
            throw new RuntimeException("Số lượng thực tế không được âm hoặc để trống!");
        }
        ChiTietKiemKe chiTiet = chiTietKiemKeRepository.findById(maCTKiemKe)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chi tiết kiểm kê!"));
        String maKiemKe = chiTiet.getKiemKe().getMaKiemKe();
        kiemTraPhieuDangKiem(maKiemKe);
        chiTiet.setSoLuongThucTe(soLuongThucTe);
        return chiTietKiemKeRepository.save(chiTiet);
    }

    @Transactional
    public KiemKe guiDuyet(String maKiemKe) {
        KiemKe kiemKe = kiemTraPhieuDangKiem(maKiemKe);
        List<ChiTietKiemKe> danhSachChiTiet = getChiTiet(maKiemKe);
        if (danhSachChiTiet.isEmpty()) {
            throw new RuntimeException("Phiếu kiểm kê chưa có hàng hóa!");
        }
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietKiemKe chiTiet = danhSachChiTiet.get(i);
            if (chiTiet.getSoLuongThucTe() == null) {
                throw new RuntimeException("Vui lòng kiểm kê đầy đủ tất cả hàng hóa!");
            }
        }
        kiemKe.setTrangThai(TrangThai.CHO_DUYET);
        return kiemKeRepository.save(kiemKe);
    }

    @Transactional
    public KiemKe approve(String maKiemKe, String maNguoiDuyet) {
        KiemKe kiemKe = findById(maKiemKe);
        if (!TrangThai.CHO_DUYET.equals(kiemKe.getTrangThai())) {
            throw new RuntimeException("Phiếu kiểm kê không ở trạng thái chờ duyệt!");
        }
        NguoiDung nguoiDuyet = nguoiDungRepository.findById(maNguoiDuyet)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người duyệt!"));
        if (maNguoiDuyet.equals(kiemKe.getNguoiLap().getMaNguoiDung())) {
            throw new RuntimeException("Người lập không được duyệt phiếu của chính mình!");
        }
        List<ChiTietKiemKe> danhSachChiTiet = getChiTiet(maKiemKe);
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietKiemKe chiTiet = danhSachChiTiet.get(i);
            String maHang = chiTiet.getHangHoa().getMaHang();
            String maKho = kiemKe.getKho().getMaKho();
            Optional<TonKho> ketQua = tonKhoRepository.findByHangHoa_MaHangAndKho_MaKho(maHang, maKho);
            if (!ketQua.isPresent()) {
                throw new RuntimeException("Không tìm thấy tồn kho của hàng hóa " + maHang);
            }
            TonKho tonKho = ketQua.get();
            if (chiTiet.getSoLuongThucTe() == null) {
                throw new RuntimeException("Có hàng hóa chưa được kiểm kê!");
            }
            if (chiTiet.getSoLuongThucTe() < tonKho.getSoLuongGiuCho()) {
                kiemKe.setNguoiDuyet(nguoiDuyet);
                kiemKe.setTrangThai(TrangThai.TU_CHOI);
                kiemKe.setLyDo("Số lượng thực tế của hàng hóa " + maHang + " thấp hơn số lượng giữ chỗ!");
                return kiemKeRepository.save(kiemKe);
            }
        }
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietKiemKe chiTiet = danhSachChiTiet.get(i);
            Optional<TonKho> ketQua = tonKhoRepository
                    .findByHangHoa_MaHangAndKho_MaKho(chiTiet.getHangHoa().getMaHang(), kiemKe.getKho().getMaKho());
            TonKho tonKho = ketQua.get();
            tonKho.setSoLuongTon(chiTiet.getSoLuongThucTe());
            tonKhoRepository.save(tonKho);
        }
        kiemKe.setNguoiDuyet(nguoiDuyet);
        kiemKe.setTrangThai(TrangThai.DA_DUYET);
        kiemKe.setLyDo(null);
        return kiemKeRepository.save(kiemKe);
    }

    @Transactional
    public KiemKe reject(String maKiemKe, String maNguoiDuyet, String lyDo) {
        KiemKe kiemKe = findById(maKiemKe);
        if (!TrangThai.CHO_DUYET.equals(kiemKe.getTrangThai())) {
            throw new RuntimeException("Phiếu kiểm kê không ở trạng thái chờ duyệt!");
        }
        if (lyDo == null || lyDo.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập lý do từ chối!");
        }
        if (kiemKe.getNguoiLap() != null && maNguoiDuyet.equals(kiemKe.getNguoiLap().getMaNguoiDung())) {
            throw new RuntimeException("Người lập không được tự từ chối phiếu kiểm kê!");
        }
        NguoiDung nguoiDuyet = nguoiDungRepository.findById(maNguoiDuyet)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người duyệt!"));
        kiemKe.setNguoiDuyet(nguoiDuyet);
        kiemKe.setTrangThai(TrangThai.TU_CHOI);
        kiemKe.setLyDo(lyDo);
        return kiemKeRepository.save(kiemKe);
    }

    @Transactional
    public void delete(String maKiemKe) {
        KiemKe kiemKe = findById(maKiemKe);
        if (!TrangThai.DANG_KIEM.equals(kiemKe.getTrangThai()) && !TrangThai.TU_CHOI.equals(kiemKe.getTrangThai())) {
            throw new RuntimeException("Chỉ được xóa phiếu đang kiểm hoặc phiếu bị từ chối!");
        }
        chiTietKiemKeRepository.deleteByKiemKe_MaKiemKe(maKiemKe);
        kiemKeRepository.delete(kiemKe);
    }
}