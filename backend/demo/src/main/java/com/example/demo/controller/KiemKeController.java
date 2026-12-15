package com.example.demo.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.ApiRequests.KiemKeCreateRequest;
import com.example.demo.dto.ApiRequests.KiemKeLineRequest;
import com.example.demo.dto.ApiRequests.RejectRequest;
import com.example.demo.auth.RoleRules;
import com.example.demo.entity.*;
import com.example.demo.service.KiemKeService;
import jakarta.servlet.http.HttpServletRequest;

@RestController @RequestMapping("/api/kiem-ke")
public class KiemKeController extends ControllerSupport {
    private final KiemKeService service;
    public KiemKeController(KiemKeService service) { this.service = service; }
    @GetMapping public List<KiemKe> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public KiemKe getById(@PathVariable String id) { return service.findById(id); }
    @GetMapping("/{id}/chi-tiet") public List<ChiTietKiemKe> getDetails(@PathVariable String id) { return service.getChiTiet(id); }
    @PostMapping public KiemKe create(@RequestBody KiemKeCreateRequest body, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); return service.add(body.maKiemKe(), body.maKho(), user(request).maNguoiDung()); }
    @PatchMapping("/chi-tiet/{id}") public ChiTietKiemKe updateLine(@PathVariable Integer id, @RequestBody KiemKeLineRequest body, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); return service.capNhatChiTiet(id, body.soLuongThucTe()); }
    @PostMapping("/{id}/gui-duyet") public KiemKe submit(@PathVariable String id, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); return service.guiDuyet(id); }
    @PostMapping("/{id}/duyet") public KiemKe approve(@PathVariable String id, HttpServletRequest request) { RoleRules.requireManager(user(request)); return service.approve(id, user(request).maNguoiDung()); }
    @PostMapping("/{id}/tu-choi") public KiemKe reject(@PathVariable String id, @RequestBody RejectRequest body, HttpServletRequest request) { RoleRules.requireManager(user(request)); return service.reject(id, user(request).maNguoiDung(), body.lyDo()); }
    @DeleteMapping("/{id}") public void delete(@PathVariable String id, HttpServletRequest request) { RoleRules.requireWarehouseOperator(user(request)); service.delete(id); }
}
