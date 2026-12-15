package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.PhieuXuat;

public interface PhieuXuatRepository extends JpaRepository<PhieuXuat, String> {
    boolean existsByDonBan_MaDonBan(String maDonBan);
}
