package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.VaiTro;
import com.example.demo.repository.VaiTroRepository;

@Service
public class VaiTroService {
    private final VaiTroRepository vaiTroRepository;

    public VaiTroService(VaiTroRepository vaiTroRepository) {
        this.vaiTroRepository = vaiTroRepository;
    }

    public List<VaiTro> getAll() {
        return vaiTroRepository.findAll();
    }

    public VaiTro findById(String maVaiTro) {
        return vaiTroRepository.findById(maVaiTro).orElse(null);
    }

    public VaiTro save(VaiTro vaiTro) {
        return vaiTroRepository.save(vaiTro);
    }

    public void delete(String maVaiTro) {
        vaiTroRepository.deleteById(maVaiTro);
    }
}
