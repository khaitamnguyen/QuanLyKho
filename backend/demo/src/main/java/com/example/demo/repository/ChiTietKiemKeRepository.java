package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.ChiTietKiemKe;

public interface ChiTietKiemKeRepository extends JpaRepository<ChiTietKiemKe, Integer> {
    List<ChiTietKiemKe> findByKiemKe_MaKiemKe(String maKiemKe);

    void deleteByKiemKe_MaKiemKe(String maKiemKe);
}
