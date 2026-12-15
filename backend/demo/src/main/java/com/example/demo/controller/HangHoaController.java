package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.auth.RoleRules;
import com.example.demo.entity.HangHoa;
import com.example.demo.service.HangHoaService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/hangHoa")
public class HangHoaController extends ControllerSupport {
    private final HangHoaService service;

    public HangHoaController(HangHoaService service) {
        this.service = service;
    }

    @GetMapping
    public List<HangHoa> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<HangHoa> getById(@PathVariable String id) {
        HangHoa item = service.findById(id);
        return item == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(item);
    }

    // Nhân viên mua hàng được thêm hàng hóa mới; quản trị viên cũng có quyền này.
    @PostMapping
    public HangHoa create(@RequestBody HangHoa item, HttpServletRequest request) {
        RoleRules.requireCreateProduct(user(request));
        return service.save(item);
    }

    // Chỉ quản trị viên được sửa thông tin hàng hóa đã tồn tại.
    @PutMapping("/{id}")
    public HangHoa update(@PathVariable String id, @RequestBody HangHoa item, HttpServletRequest request) {
        RoleRules.requireManageProduct(user(request));
        item.setMaHang(id);
        return service.save(item);
    }

    // Chỉ quản trị viên được xóa hàng hóa.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id, HttpServletRequest request) {
        RoleRules.requireManageProduct(user(request));
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
