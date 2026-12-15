package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.ChiTietPhieuXuat;

public interface ChiTietPhieuXuatRepository extends JpaRepository<ChiTietPhieuXuat, Integer> {
    List<ChiTietPhieuXuat> findByPhieuXuat_MaPhieuXuat(String maPhieuXuat);
}
