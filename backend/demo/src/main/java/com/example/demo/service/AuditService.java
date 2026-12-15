package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.entity.NhatKy;
import com.example.demo.repository.NhatKyRepository;
import com.example.demo.repository.NguoiDungRepository;

@Service
public class AuditService {
    private final NhatKyRepository nhatKyRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public AuditService(NhatKyRepository nhatKyRepository, NguoiDungRepository nguoiDungRepository) {
        this.nhatKyRepository = nhatKyRepository;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @Transactional
    public void ghiNhan(String maNguoiDung, String hanhDong, String loaiDoiTuong, String maDoiTuong) {
        if (maNguoiDung == null || maNguoiDung.isBlank()) return;
        NhatKy row = new NhatKy();
        row.setNguoiDung(nguoiDungRepository.getReferenceById(maNguoiDung));
        row.setHanhDong(hanhDong);
        row.setLoaiDoiTuong(loaiDoiTuong);
        row.setMaDoiTuong(maDoiTuong);
        nhatKyRepository.save(row);
    }
}
