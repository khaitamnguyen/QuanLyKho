package com.example.demo.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.ApiRequests.PhieuXuatRequest;
import com.example.demo.auth.RoleRules;
import com.example.demo.entity.*;
import com.example.demo.service.PhieuXuatService;
import jakarta.servlet.http.HttpServletRequest;

@RestController @RequestMapping("/api/phieu-xuat")
public class PhieuXuatController extends ControllerSupport {
    private final PhieuXuatService service;
    public PhieuXuatController(PhieuXuatService service) { this.service = service; }
    @GetMapping public List<PhieuXuat> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public PhieuXuat getById(@PathVariable String id) { return service.findById(id); }
    @GetMapping("/{id}/chi-tiet") public List<ChiTietPhieuXuat> getDetails(@PathVariable String id) { return service.getChiTiet(id); }
    @PostMapping public PhieuXuat create(@RequestBody PhieuXuatRequest body, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); return service.add(body.phieuXuat(), body.chiTiet(), user(request).maNguoiDung()); }
    @PutMapping("/{id}") public PhieuXuat update(@PathVariable String id, @RequestBody PhieuXuatRequest body, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); return service.update(id, body.chiTiet()); }
    @PostMapping("/{id}/duyet") public PhieuXuat approve(@PathVariable String id, HttpServletRequest request) { RoleRules.requireManager(user(request)); return service.approve(id, user(request).maNguoiDung()); }
    @PostMapping("/{id}/tu-choi") public PhieuXuat reject(@PathVariable String id, HttpServletRequest request) { RoleRules.requireManager(user(request)); return service.reject(id, user(request).maNguoiDung()); }
    @DeleteMapping("/{id}") public void delete(@PathVariable String id, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); service.delete(id); }
}
