package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.ChiTietDonMua;

public interface ChiTietDonMuaRepository extends JpaRepository<ChiTietDonMua, Integer> {
    List<ChiTietDonMua> findByDonMua_MaDonMua(String maDonMua);
}
