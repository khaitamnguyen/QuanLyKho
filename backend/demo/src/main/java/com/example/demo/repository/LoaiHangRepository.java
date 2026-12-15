package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.LoaiHang;

public interface LoaiHangRepository extends JpaRepository<LoaiHang, String> {

}
