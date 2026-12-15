package com.example.demo.service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.DonBan;
import com.example.demo.entity.ChiTietDonBan;
import com.example.demo.entity.TonKho;
import com.example.demo.entity.TrangThai;
import com.example.demo.entity.KhachHang;
import com.example.demo.entity.Kho;
import com.example.demo.entity.HangHoa;
import com.example.demo.repository.DonBanRepository;
import com.example.demo.repository.ChiTietDonBanRepository;
import com.example.demo.repository.TonKhoRepository;
import com.example.demo.repository.KhachHangRepository;
import com.example.demo.repository.KhoRepository;
import com.example.demo.repository.HangHoaRepository;
import com.example.demo.repository.NguoiDungRepository;

@Service
public class DonBanService {

    private final DonBanRepository donBanRepository;
    private final ChiTietDonBanRepository chiTietDonBanRepository;
    private final TonKhoRepository tonKhoRepository;
    private final KhachHangRepository khachHangRepository;
    private final KhoRepository khoRepository;
    private final HangHoaRepository hangHoaRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final KiemKeService kiemKeService;

    public DonBanService(DonBanRepository donBanRepository, ChiTietDonBanRepository chiTietDonBanRepository,
            TonKhoRepository tonKhoRepository, KhachHangRepository khachHangRepository, KhoRepository khoRepository,
            HangHoaRepository hangHoaRepository, NguoiDungRepository nguoiDungRepository, KiemKeService kiemKeService) {
        this.donBanRepository = donBanRepository;
        this.chiTietDonBanRepository = chiTietDonBanRepository;
        this.tonKhoRepository = tonKhoRepository;
        this.khachHangRepository = khachHangRepository;
        this.khoRepository = khoRepository;
        this.hangHoaRepository = hangHoaRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.kiemKeService = kiemKeService;
    }

    public List<DonBan> getAll() {
        return donBanRepository.findAll();
    }

    public DonBan findById(String maDonBan) {
        return donBanRepository.findById(maDonBan)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn bán!"));
    }

    public List<ChiTietDonBan> getChiTiet(String maDonBan) {
        findById(maDonBan);
        return chiTietDonBanRepository
                .findByDonBan_MaDonBan(maDonBan);
    }

    private DonBan kiemTraDonChoDuyet(String maDonBan) {
        DonBan donBan = findById(maDonBan);
        if (!"Chờ duyệt".equals(donBan.getTrangThai())) {
            throw new RuntimeException("Đơn bán không ở trạng thái chờ duyệt!");
        }
        return donBan;
    }

    private void kiemTraChiTiet(List<ChiTietDonBan> danhSachChiTiet, String maKho) {
        if (danhSachChiTiet == null || danhSachChiTiet.isEmpty()) {
            throw new RuntimeException("Đơn bán phải có ít nhất một hàng hóa!");
        }
        Set<String> danhSachMaHang = new HashSet<>();
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietDonBan chiTiet = danhSachChiTiet.get(i);
            if (chiTiet.getHangHoa() == null || chiTiet.getHangHoa().getMaHang() == null) {
                throw new RuntimeException("Vui lòng chọn hàng hóa!");
            }
            String maHang = chiTiet.getHangHoa().getMaHang();
            if (!danhSachMaHang.add(maHang)) {
                throw new RuntimeException("Hàng hóa " + maHang + " đã có trong đơn bán!");
            }
            if (chiTiet.getSoLuong() == null || chiTiet.getSoLuong() <= 0) {
                throw new RuntimeException("Số lượng bán phải lớn hơn 0!");
            }
            if (chiTiet.getDonGia() == null || chiTiet.getDonGia().signum() <= 0) {
                throw new RuntimeException("Đơn giá bán phải lớn hơn 0!");
            }
            HangHoa hangHoa = hangHoaRepository.findById(maHang)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hàng hóa " + maHang));
            if (!Boolean.TRUE.equals(hangHoa.getTinhTrang())) {
                throw new RuntimeException("Hàng hóa " + maHang + " đang ngừng hoạt động!");
            }
            Optional<TonKho> ketQua = tonKhoRepository.findByHangHoa_MaHangAndKho_MaKho(maHang, maKho);
            if (!ketQua.isPresent()) {
                throw new RuntimeException("Hàng hóa " + maHang + " chưa có thông tin tồn kho!");
            }
            TonKho tonKho = ketQua.get();
            if (tonKho.getSoLuongKhaDung() < chiTiet.getSoLuong()) {
                throw new RuntimeException("Hàng hóa " + maHang + " không đủ số lượng khả dụng!");
            }
        }
    }

    @Transactional
    public DonBan add(DonBan donBan, List<ChiTietDonBan> danhSachChiTiet, String maNguoiLap) {
        if (donBan.getMaDonBan() == null || donBan.getMaDonBan().trim().isEmpty()) {
            throw new RuntimeException("Mã đơn bán không được để trống!");
        }
        if (donBanRepository.existsById(donBan.getMaDonBan())) {
            throw new RuntimeException("Mã đơn bán đã tồn tại!");
        }
        if (donBan.getKhachHang() == null || donBan.getKhachHang().getMaKhachHang() == null) {
            throw new RuntimeException("Vui lòng chọn khách hàng!");
        }
        if (donBan.getKho() == null || donBan.getKho().getMaKho() == null) {
            throw new RuntimeException("Vui lòng chọn kho!");
        }
        KhachHang khachHang = khachHangRepository.findById(donBan.getKhachHang().getMaKhachHang())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng!"));
        if (!Boolean.TRUE.equals(khachHang.getTinhTrang())) {
            throw new RuntimeException("Khách hàng đang ngừng hoạt động!");
        }
        Kho kho = khoRepository.findById(donBan.getKho().getMaKho())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy kho!"));
        if (!Boolean.TRUE.equals(kho.getTinhTrang())) {
            throw new RuntimeException("Kho đang ngừng hoạt động!");
        }
        kiemKeService.kiemTraKhoDangKiemKe(kho.getMaKho());
        kiemTraChiTiet(danhSachChiTiet, kho.getMaKho());
        donBan.setKhachHang(khachHang);
        donBan.setKho(kho);
        donBan.setNguoiLap(nguoiDungRepository.getReferenceById(maNguoiLap));
        donBan.setNguoiDuyet(null);
        donBan.setTrangThai(TrangThai.CHO_DUYET);
        if (donBan.getLyDo() != null && donBan.getLyDo().trim().isEmpty())
            donBan.setLyDo(null);
        DonBan donBanDaLuu = donBanRepository.save(donBan);
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietDonBan chiTiet = danhSachChiTiet.get(i);
            HangHoa hangHoa = hangHoaRepository.getReferenceById(chiTiet.getHangHoa().getMaHang());
            Optional<TonKho> ketQua = tonKhoRepository.findByHangHoa_MaHangAndKho_MaKho(hangHoa.getMaHang(),
                    kho.getMaKho());
            TonKho tonKho = ketQua.get();
            tonKho.setSoLuongGiuCho(tonKho.getSoLuongGiuCho() + chiTiet.getSoLuong());
            chiTiet.setDonBan(donBanDaLuu);
            chiTiet.setHangHoa(hangHoa);
            chiTietDonBanRepository.save(chiTiet);
            tonKhoRepository.save(tonKho);
        }
        return donBanDaLuu;
    }

    @Transactional
    public DonBan update(String maDonBan, DonBan thongTinMoi, List<ChiTietDonBan> danhSachChiTietMoi) {
        DonBan donBan = kiemTraDonChoDuyet(maDonBan);
        String maKhoCu = donBan.getKho().getMaKho();
        String maKhoMoi = thongTinMoi != null && thongTinMoi.getKho() != null
                && thongTinMoi.getKho().getMaKho() != null ? thongTinMoi.getKho().getMaKho() : maKhoCu;
        String maKhachHangMoi = thongTinMoi != null && thongTinMoi.getKhachHang() != null
                && thongTinMoi.getKhachHang().getMaKhachHang() != null
                        ? thongTinMoi.getKhachHang().getMaKhachHang()
                        : donBan.getKhachHang().getMaKhachHang();

        kiemKeService.kiemTraKhoDangKiemKe(maKhoCu);
        if (!maKhoMoi.equals(maKhoCu))
            kiemKeService.kiemTraKhoDangKiemKe(maKhoMoi);

        KhachHang khachHang = khachHangRepository.findById(maKhachHangMoi)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng!"));
        if (!Boolean.TRUE.equals(khachHang.getTinhTrang())) {
            throw new RuntimeException("Khách hàng đang ngừng hoạt động!");
        }
        Kho kho = khoRepository.findById(maKhoMoi)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy kho!"));
        if (!Boolean.TRUE.equals(kho.getTinhTrang())) {
            throw new RuntimeException("Kho đang ngừng hoạt động!");
        }

        List<ChiTietDonBan> chiTietCu = chiTietDonBanRepository.findByDonBan_MaDonBan(maDonBan);
        for (int i = 0; i < chiTietCu.size(); i++) {
            ChiTietDonBan dongCu = chiTietCu.get(i);
            Optional<TonKho> tonCu = tonKhoRepository.findByHangHoa_MaHangAndKho_MaKho(
                    dongCu.getHangHoa().getMaHang(), maKhoCu);
            if (!tonCu.isPresent())
                throw new RuntimeException("Không tìm thấy thông tin tồn kho!");
            TonKho row = tonCu.get();
            int conLai = row.getSoLuongGiuCho() - dongCu.getSoLuong();
            if (conLai < 0)
                throw new RuntimeException("Số lượng giữ chỗ không hợp lệ!");
            row.setSoLuongGiuCho(conLai);
            tonKhoRepository.save(row);
        }

        kiemTraChiTiet(danhSachChiTietMoi, maKhoMoi);
        chiTietDonBanRepository.deleteAll(chiTietCu);
        donBan.setKhachHang(khachHang);
        donBan.setKho(kho);
        donBan.setLyDo(thongTinMoi == null || thongTinMoi.getLyDo() == null || thongTinMoi.getLyDo().trim().isEmpty()
                ? null
                : thongTinMoi.getLyDo().trim());
        for (int i = 0; i < danhSachChiTietMoi.size(); i++) {
            ChiTietDonBan dongMoi = danhSachChiTietMoi.get(i);
            HangHoa hangHoa = hangHoaRepository.findById(dongMoi.getHangHoa().getMaHang())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hàng hóa!"));
            Optional<TonKho> tonMoi = tonKhoRepository.findByHangHoa_MaHangAndKho_MaKho(hangHoa.getMaHang(), maKhoMoi);
            if (!tonMoi.isPresent())
                throw new RuntimeException("Không tìm thấy thông tin tồn kho!");
            TonKho row = tonMoi.get();
            row.setSoLuongGiuCho(row.getSoLuongGiuCho() + dongMoi.getSoLuong());
            dongMoi.setMaCTDonBan(null);
            dongMoi.setDonBan(donBan);
            dongMoi.setHangHoa(hangHoa);
            chiTietDonBanRepository.save(dongMoi);
            tonKhoRepository.save(row);
        }
        return donBanRepository.save(donBan);
    }

    @Transactional
    public DonBan approve(String maDonBan, String maNguoiDuyet) {
        DonBan donBan = kiemTraDonChoDuyet(maDonBan);
        if (donBan.getNguoiLap().getMaNguoiDung().equals(maNguoiDuyet)) {
            throw new RuntimeException("Người lập không được duyệt đơn bán của chính mình!");
        }
        donBan.setNguoiDuyet(nguoiDungRepository.getReferenceById(maNguoiDuyet));
        donBan.setTrangThai(TrangThai.DA_DUYET);
        return donBanRepository.save(donBan);
    }

    @Transactional
    public DonBan reject(String maDonBan, String maNguoiDuyet, String lyDo) {
        DonBan donBan = kiemTraDonChoDuyet(maDonBan);
        if (donBan.getNguoiLap().getMaNguoiDung().equals(maNguoiDuyet)) {
            throw new RuntimeException("Người lập không được từ chối đơn bán của chính mình!");
        }
        if (lyDo == null || lyDo.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập lý do từ chối!");
        }
        kiemKeService.kiemTraKhoDangKiemKe(donBan.getKho().getMaKho());
        List<ChiTietDonBan> danhSachChiTiet = chiTietDonBanRepository.findByDonBan_MaDonBan(maDonBan);
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietDonBan chiTiet = danhSachChiTiet.get(i);
            Optional<TonKho> ketQua = tonKhoRepository
                    .findByHangHoa_MaHangAndKho_MaKho(chiTiet.getHangHoa().getMaHang(), donBan.getKho().getMaKho());
            if (!ketQua.isPresent()) {
                throw new RuntimeException("Không tìm thấy thông tin tồn kho!");
            }
            TonKho tonKho = ketQua.get();
            int soLuongMoi = tonKho.getSoLuongGiuCho() - chiTiet.getSoLuong();
            if (soLuongMoi < 0) {
                throw new RuntimeException("Số lượng giữ chỗ không hợp lệ!");
            }
            tonKho.setSoLuongGiuCho(soLuongMoi);
            tonKhoRepository.save(tonKho);
        }
        donBan.setNguoiDuyet(nguoiDungRepository.getReferenceById(maNguoiDuyet));
        donBan.setTrangThai(TrangThai.TU_CHOI);
        donBan.setLyDo(lyDo);
        return donBanRepository.save(donBan);
    }

    @Transactional
    public void delete(String maDonBan) {
        DonBan donBan = kiemTraDonChoDuyet(maDonBan);
        kiemKeService.kiemTraKhoDangKiemKe(donBan.getKho().getMaKho());
        List<ChiTietDonBan> danhSachChiTiet = chiTietDonBanRepository.findByDonBan_MaDonBan(maDonBan);
        for (int i = 0; i < danhSachChiTiet.size(); i++) {
            ChiTietDonBan chiTiet = danhSachChiTiet.get(i);
            Optional<TonKho> ketQua = tonKhoRepository
                    .findByHangHoa_MaHangAndKho_MaKho(chiTiet.getHangHoa().getMaHang(), donBan.getKho().getMaKho());
            if (!ketQua.isPresent()) {
                throw new RuntimeException("Không tìm thấy thông tin tồn kho!");
            }
            TonKho tonKho = ketQua.get();
            int soLuongMoi = tonKho.getSoLuongGiuCho() - chiTiet.getSoLuong();
            if (soLuongMoi < 0) {
                throw new RuntimeException("Số lượng giữ chỗ không hợp lệ!");
            }
            tonKho.setSoLuongGiuCho(soLuongMoi);
            tonKhoRepository.save(tonKho);
        }
        chiTietDonBanRepository.deleteAll(danhSachChiTiet);
        donBanRepository.delete(donBan);
    }
}