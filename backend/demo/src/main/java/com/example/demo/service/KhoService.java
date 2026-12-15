package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Kho;
import com.example.demo.repository.KhoRepository;

@Service
public class KhoService {
    private final KhoRepository khoRepository;

    public KhoService(KhoRepository khoRepository) {
        this.khoRepository = khoRepository;
    }

    public List<Kho> getAll() {
        return khoRepository.findAll();
    }

    public Kho findById(String maKho) {
        return khoRepository.findById(maKho).orElse(null);
    }

    public Kho save(Kho kho) {
        return khoRepository.save(kho);
    }

    public void delete(String maKho) {
        khoRepository.deleteById(maKho);
    }
}
