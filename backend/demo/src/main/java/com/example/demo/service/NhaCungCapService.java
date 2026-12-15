package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.NhaCungCap;
import com.example.demo.repository.NhaCungCapRepository;

@Service
public class NhaCungCapService {
    private final NhaCungCapRepository nhaCungCapRepository;

    public NhaCungCapService(NhaCungCapRepository nhaCungCapRepository) {
        this.nhaCungCapRepository = nhaCungCapRepository;
    }

    public List<NhaCungCap> getAll() {
        return nhaCungCapRepository.findAll();
    }

    public NhaCungCap findById(String maNhaCungCap) {
        return nhaCungCapRepository.findById(maNhaCungCap).orElse(null);
    }

    public NhaCungCap save(NhaCungCap nhaCungCap) {
        return nhaCungCapRepository.save(nhaCungCap);
    }

    public void delete(String maNhaCungCap) {
        nhaCungCapRepository.deleteById(maNhaCungCap);
    }
}
