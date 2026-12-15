package com.example.demo.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.NhaCungCap;
import com.example.demo.service.NhaCungCapService;

@RestController
@RequestMapping("/api/nhaCungCap")
public class NhaCungCapController extends ControllerSupport {
    private final NhaCungCapService service;
    public NhaCungCapController(NhaCungCapService service) { this.service = service; }
    @GetMapping public List<NhaCungCap> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public ResponseEntity<NhaCungCap> getById(@PathVariable String id) {
        NhaCungCap item = service.findById(id);
        return item == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(item);
    }
    @PostMapping public NhaCungCap create(@RequestBody NhaCungCap item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); return service.save(item); }
    @PutMapping("/{id}") public NhaCungCap update(@PathVariable String id, @RequestBody NhaCungCap item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); item.setMaNCC(id); return service.save(item); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); service.delete(id); return ResponseEntity.noContent().build(); }
}
