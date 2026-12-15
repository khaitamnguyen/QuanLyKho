package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.NguoiDung;

public interface NguoiDungRepository extends JpaRepository<NguoiDung, String> {
    @EntityGraph(attributePaths = { "vaiTro" })
    Optional<NguoiDung> findByTenDangNhap(String tenDangNhap);

    @EntityGraph(attributePaths = { "vaiTro" })
    Optional<NguoiDung> findWithVaiTroByMaNguoiDung(String maNguoiDung);
}
