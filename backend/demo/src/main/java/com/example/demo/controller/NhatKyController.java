package com.example.demo.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.NhatKy;
import com.example.demo.repository.NhatKyRepository;

@RestController @RequestMapping("/api/nhat-ky")
public class NhatKyController {
    private final NhatKyRepository repository;
    public NhatKyController(NhatKyRepository repository) { this.repository = repository; }
    @GetMapping public List<NhatKy> getAll() { return repository.findAll(); }
}
