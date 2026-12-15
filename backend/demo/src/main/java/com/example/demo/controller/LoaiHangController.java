package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.auth.RoleRules;
import com.example.demo.entity.LoaiHang;
import com.example.demo.service.LoaiHangService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/loaiHang")
public class LoaiHangController extends ControllerSupport {
    private final LoaiHangService service;

    public LoaiHangController(LoaiHangService service) {
        this.service = service;
    }

    @GetMapping
    public List<LoaiHang> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoaiHang> getById(@PathVariable String id) {
        LoaiHang item = service.findById(id);
        return item == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(item);
    }

    // Nhân viên mua hàng được thêm loại hàng mới; quản trị viên cũng có quyền này.
    @PostMapping
    public LoaiHang create(@RequestBody LoaiHang item, HttpServletRequest request) {
        RoleRules.requireCreateCategory(user(request));
        return service.save(item);
    }

    // Chỉ quản trị viên được sửa loại hàng đã tồn tại.
    @PutMapping("/{id}")
    public LoaiHang update(@PathVariable String id, @RequestBody LoaiHang item, HttpServletRequest request) {
        RoleRules.requireManageCategory(user(request));
        item.setMaLoai(id);
        return service.save(item);
    }

    // Chỉ quản trị viên được xóa loại hàng.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id, HttpServletRequest request) {
        RoleRules.requireManageCategory(user(request));
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
