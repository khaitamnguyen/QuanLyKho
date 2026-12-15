package com.example.demo.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.NguoiDung;
import com.example.demo.service.NguoiDungService;

@RestController
@RequestMapping("/api/nguoiDung")
public class NguoiDungController extends ControllerSupport {
    private final NguoiDungService service;
    public NguoiDungController(NguoiDungService service) { this.service = service; }
    @GetMapping public List<NguoiDung> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public ResponseEntity<NguoiDung> getById(@PathVariable String id) {
        NguoiDung item = service.findById(id);
        return item == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(item);
    }
    @PostMapping public NguoiDung create(@RequestBody NguoiDung item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); return service.save(item); }
    @PutMapping("/{id}") public NguoiDung update(@PathVariable String id, @RequestBody NguoiDung item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); item.setMaNguoiDung(id); return service.save(item); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); service.delete(id); return ResponseEntity.noContent().build(); }
}
