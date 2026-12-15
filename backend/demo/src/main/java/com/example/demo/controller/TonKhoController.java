package com.example.demo.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.TonKho;
import com.example.demo.repository.TonKhoRepository;

@RestController @RequestMapping("/api/ton-kho")
public class TonKhoController {
    private final TonKhoRepository repository;
    public TonKhoController(TonKhoRepository repository) { this.repository = repository; }
    @GetMapping public List<TonKho> getAll() { return repository.findAll(); }
    @GetMapping("/kho/{maKho}") public List<TonKho> getByWarehouse(@PathVariable String maKho) { return repository.findByKho_MaKho(maKho); }
    @GetMapping("/{id}") public TonKho getById(@PathVariable Integer id) { return repository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy tồn kho!")); }
}
