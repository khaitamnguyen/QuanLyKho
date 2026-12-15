package com.example.demo.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.entity.HangHoa;
import com.example.demo.repository.HangHoaRepository;
import com.example.demo.repository.LoaiHangRepository;

@Service
public class HangHoaService {
    private final HangHoaRepository hangHoaRepository;
    private final LoaiHangRepository loaiHangRepository;
    public HangHoaService(HangHoaRepository hangHoaRepository, LoaiHangRepository loaiHangRepository) {
        this.hangHoaRepository = hangHoaRepository; this.loaiHangRepository = loaiHangRepository;
    }
    public List<HangHoa> getAll() { return hangHoaRepository.findAll(); }
    public HangHoa findById(String maHangHoa) { return hangHoaRepository.findById(maHangHoa).orElse(null); }
    @Transactional public HangHoa save(HangHoa hangHoa) {
        if (hangHoa.getLoaiHang() == null || hangHoa.getLoaiHang().getMaLoai() == null) throw new RuntimeException("Vui lòng chọn loại hàng!");
        hangHoa.setLoaiHang(loaiHangRepository.findById(hangHoa.getLoaiHang().getMaLoai()).orElseThrow(() -> new RuntimeException("Không tìm thấy loại hàng!")));
        if (hangHoa.getTinhTrang() == null) hangHoa.setTinhTrang(true);
        return hangHoaRepository.save(hangHoa);
    }
    public void delete(String maHangHoa) { hangHoaRepository.deleteById(maHangHoa); }
}
