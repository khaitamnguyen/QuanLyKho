package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.ChiTietPhieuNhap;

public interface ChiTietPhieuNhapRepository extends JpaRepository<ChiTietPhieuNhap, Integer> {
    List<ChiTietPhieuNhap> findByPhieuNhap_MaPhieuNhap(String maPhieuNhap);

    List<ChiTietPhieuNhap> findByChiTietDonMua_MaCTDonMua(int maCTDonMua);
}
