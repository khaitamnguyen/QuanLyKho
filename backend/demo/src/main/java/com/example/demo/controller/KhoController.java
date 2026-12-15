package com.example.demo.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.Kho;
import com.example.demo.service.KhoService;

@RestController
@RequestMapping("/api/kho")
public class KhoController extends ControllerSupport {
    private final KhoService service;
    public KhoController(KhoService service) { this.service = service; }
    @GetMapping public List<Kho> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public ResponseEntity<Kho> getById(@PathVariable String id) {
        Kho item = service.findById(id);
        return item == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(item);
    }
    @PostMapping public Kho create(@RequestBody Kho item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); return service.save(item); }
    @PutMapping("/{id}") public Kho update(@PathVariable String id, @RequestBody Kho item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); item.setMaKho(id); return service.save(item); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); service.delete(id); return ResponseEntity.noContent().build(); }
}
