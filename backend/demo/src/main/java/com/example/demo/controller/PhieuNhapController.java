package com.example.demo.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.ApiRequests.PhieuNhapRequest;
import com.example.demo.auth.RoleRules;
import com.example.demo.entity.*;
import com.example.demo.service.PhieuNhapService;
import jakarta.servlet.http.HttpServletRequest;

@RestController @RequestMapping("/api/phieu-nhap")
public class PhieuNhapController extends ControllerSupport {
    private final PhieuNhapService service;
    public PhieuNhapController(PhieuNhapService service) { this.service = service; }
    @GetMapping public List<PhieuNhap> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public PhieuNhap getById(@PathVariable String id) { return service.findById(id); }
    @GetMapping("/{id}/chi-tiet") public List<ChiTietPhieuNhap> getDetails(@PathVariable String id) { return service.getChiTiet(id); }
    @PostMapping public PhieuNhap create(@RequestBody PhieuNhapRequest body, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); return service.add(body.phieuNhap(), body.chiTiet(), user(request).maNguoiDung()); }
    @PutMapping("/{id}") public PhieuNhap update(@PathVariable String id, @RequestBody PhieuNhapRequest body, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); return service.update(id, body.chiTiet()); }
    @PostMapping("/{id}/duyet") public PhieuNhap approve(@PathVariable String id, HttpServletRequest request) { RoleRules.requireManager(user(request)); return service.approve(id, user(request).maNguoiDung()); }
    @PostMapping("/{id}/tu-choi") public PhieuNhap reject(@PathVariable String id, HttpServletRequest request) { RoleRules.requireManager(user(request)); return service.reject(id, user(request).maNguoiDung()); }
    @DeleteMapping("/{id}") public void delete(@PathVariable String id, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); service.delete(id); }
}
