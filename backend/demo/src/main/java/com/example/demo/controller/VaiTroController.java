package com.example.demo.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.VaiTro;
import com.example.demo.service.VaiTroService;

@RestController
@RequestMapping("/api/vaiTro")
public class VaiTroController extends ControllerSupport {
    private final VaiTroService service;
    public VaiTroController(VaiTroService service) { this.service = service; }
    @GetMapping public List<VaiTro> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public ResponseEntity<VaiTro> getById(@PathVariable String id) {
        VaiTro item = service.findById(id);
        return item == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(item);
    }
    @PostMapping public VaiTro create(@RequestBody VaiTro item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); return service.save(item); }
    @PutMapping("/{id}") public VaiTro update(@PathVariable String id, @RequestBody VaiTro item, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); item.setMaVaiTro(id); return service.save(item); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id, jakarta.servlet.http.HttpServletRequest request) { com.example.demo.auth.RoleRules.requireNonManager(user(request)); service.delete(id); return ResponseEntity.noContent().build(); }
}
