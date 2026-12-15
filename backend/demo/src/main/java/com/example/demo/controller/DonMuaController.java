package com.example.demo.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.ApiRequests.DonMuaRequest;
import com.example.demo.dto.ApiRequests.RejectRequest;
import com.example.demo.auth.RoleRules;
import com.example.demo.entity.*;
import com.example.demo.service.DonMuaService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/don-mua")
public class DonMuaController extends ControllerSupport {
    private final DonMuaService service;

    public DonMuaController(DonMuaService service) {
        this.service = service;
    }

    @GetMapping
    public List<DonMua> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public DonMua getById(@PathVariable String id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/chi-tiet")
    public List<ChiTietDonMua> getDetails(@PathVariable String id) {
        return service.getChiTiet(id);
    }

    @PostMapping
    public DonMua create(@RequestBody DonMuaRequest body, HttpServletRequest request) {
        RoleRules.requireNonManager(user(request));
        return service.addWithDetails(body.donMua(), body.chiTiet(), user(request).maNguoiDung());
    }

    @PutMapping("/{id}")
    public DonMua update(@PathVariable String id, @RequestBody DonMuaRequest body, HttpServletRequest request) {
        RoleRules.requireNonManager(user(request));
        return service.updateWithDetails(id, body.donMua(), body.chiTiet());
    }

    @PostMapping("/{id}/duyet")
    public DonMua approve(@PathVariable String id, HttpServletRequest request) {
        RoleRules.requireManager(user(request));
        return service.approve(id, user(request).maNguoiDung());
    }

    @PostMapping("/{id}/tu-choi")
    public DonMua reject(@PathVariable String id, @RequestBody RejectRequest body, HttpServletRequest request) {
        RoleRules.requireManager(user(request));
        return service.reject(id, user(request).maNguoiDung(), body.lyDo());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id, HttpServletRequest request) {
        RoleRules.requireNonManager(user(request));
        service.delete(id);
    }
}
