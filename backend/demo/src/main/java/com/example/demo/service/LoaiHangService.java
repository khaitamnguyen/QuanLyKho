package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.LoaiHang;
import com.example.demo.repository.LoaiHangRepository;

@Service
public class LoaiHangService {
    private final LoaiHangRepository loaiHangRepository;

    public LoaiHangService(LoaiHangRepository loaiHangRepository) {
        this.loaiHangRepository = loaiHangRepository;
    }

    public List<LoaiHang> getAll() {
        return loaiHangRepository.findAll();
    }

    public LoaiHang findById(String maLoaiHang) {
        return loaiHangRepository.findById(maLoaiHang).orElse(null);
    }

    public LoaiHang save(LoaiHang loaiHang) {
        return loaiHangRepository.save(loaiHang);
    }

    public void delete(String maLoaiHang) {
        loaiHangRepository.deleteById(maLoaiHang);
    }

}
