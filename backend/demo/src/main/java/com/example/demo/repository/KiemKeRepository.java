package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.KiemKe;

public interface KiemKeRepository extends JpaRepository<KiemKe, String> {
    boolean existsByKho_MaKhoAndTrangThaiIn(String maKho, List<String> danhSachTrangThai);
}
