package com.example.demo.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.ApiRequests.DonBanRequest;
import com.example.demo.dto.ApiRequests.RejectRequest;
import com.example.demo.auth.RoleRules;
import com.example.demo.entity.*;
import com.example.demo.service.DonBanService;
import jakarta.servlet.http.HttpServletRequest;

@RestController @RequestMapping("/api/don-ban")
public class DonBanController extends ControllerSupport {
    private final DonBanService service;
    public DonBanController(DonBanService service) { this.service = service; }
    @GetMapping public List<DonBan> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public DonBan getById(@PathVariable String id) { return service.findById(id); }
    @GetMapping("/{id}/chi-tiet") public List<ChiTietDonBan> getDetails(@PathVariable String id) { return service.getChiTiet(id); }
    @PostMapping public DonBan create(@RequestBody DonBanRequest body, HttpServletRequest request) { RoleRules.requireNonManager(user(request)); return service.add(body.donBan(), body.chiTiet(), user(request).maNguoiDung()); }
    @PutMapping("/{id}") public DonBan update(@PathVariable String id, @RequestBody DonBanRequest body, HttpServletRequest request) { RoleRules.requireNonManager(user(request)); return service.update(id, body.donBan(), body.chiTiet()); }
    @PostMapping("/{id}/duyet") public DonBan approve(@PathVariable String id, HttpServletRequest request) { RoleRules.requireManager(user(request)); return service.approve(id, user(request).maNguoiDung()); }
    @PostMapping("/{id}/tu-choi") public DonBan reject(@PathVariable String id, @RequestBody RejectRequest body, HttpServletRequest request) { RoleRules.requireManager(user(request)); return service.reject(id, user(request).maNguoiDung(), body.lyDo()); }
    @DeleteMapping("/{id}") public void delete(@PathVariable String id, HttpServletRequest request) { RoleRules.requireNonManager(user(request)); service.delete(id); }
}
