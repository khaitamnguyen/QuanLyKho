package com.example.demo.controller;

import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/health")
public class HealthController {
    private final DataSource dataSource;
    public HealthController(DataSource dataSource) { this.dataSource = dataSource; }
    @GetMapping public Map<String,Object> health() {
        Map<String,Object> result = new LinkedHashMap<>(); result.put("application", "QuanLyKho API"); result.put("status", "UP");
        try (Connection connection = dataSource.getConnection()) { result.put("database", "CONNECTED"); result.put("databaseName", connection.getCatalog()); }
        catch (Exception ex) { result.put("database", "DISCONNECTED"); result.put("message", ex.getMessage()); }
        return result;
    }
}
