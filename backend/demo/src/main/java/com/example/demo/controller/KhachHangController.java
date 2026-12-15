package com.example.demo.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.KhachHang;
import com.example.demo.service.KhachHangService;

@RestController
@RequestMapping("/api/khachHang")
public class KhachHangController extends ControllerSupport {
    private final KhachHangService service;
    public KhachHangController(KhachHangService service) { this.service = service; }
    @GetMapping public List<KhachHang> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public ResponseEntity<KhachHang> getById(@PathVariable String id) {
        KhachHang item = service.findById(id);
        return item == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(item);
    }
    @PostMapping public KhachHang create(@RequestBody KhachHang item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); return service.save(item); }
    @PutMapping("/{id}") public KhachHang update(@PathVariable String id, @RequestBody KhachHang item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); item.setMaKhachHang(id); return service.save(item); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); service.delete(id); return ResponseEntity.noContent().build(); }
}
