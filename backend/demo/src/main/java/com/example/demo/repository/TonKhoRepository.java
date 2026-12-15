package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.TonKho;

public interface TonKhoRepository extends JpaRepository<TonKho, Integer> {
    Optional<TonKho> findByHangHoa_MaHangAndKho_MaKho(String maHang, String maKho);

    List<TonKho> findByKho_MaKho(String maKho);
}
