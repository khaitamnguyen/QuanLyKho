package com.example.demo.controller;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.example.demo.auth.JwtService;
import com.example.demo.dto.ApiRequests.LoginRequest;
import com.example.demo.dto.CurrentUser;
import com.example.demo.entity.NguoiDung;
import com.example.demo.repository.NguoiDungRepository;
import com.example.demo.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController extends ControllerSupport {
    private final NguoiDungRepository repository;
    private final JwtService jwtService;
    private final AuditService auditService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(NguoiDungRepository repository, JwtService jwtService, AuditService auditService) {
        this.repository = repository;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        if (request == null || request.tenDangNhap() == null || request.matKhau() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tên đăng nhập và mật khẩu.");
        NguoiDung user = repository.findByTenDangNhap(request.tenDangNhap().trim()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Tên đăng nhập hoặc mật khẩu không đúng."));
        if (Boolean.TRUE.equals(user.getBiKhoa()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tài khoản đã bị khóa.");
        String saved = user.getMatKhauMaHoa() == null ? "" : user.getMatKhauMaHoa();
        boolean valid;
        if (saved.startsWith("$2a$") || saved.startsWith("$2b$") || saved.startsWith("$2y$"))
            valid = encoder.matches(request.matKhau(), saved);
        else if (saved.startsWith("{bcrypt}"))
            valid = encoder.matches(request.matKhau(), saved.substring(8));
        else if (saved.startsWith("{noop}"))
            valid = request.matKhau().equals(saved.substring(6));
        else
            valid = request.matKhau().equals(saved); // tương thích dữ liệu cũ; mật khẩu mới luôn được lưu BCrypt
        if (!valid)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Tên đăng nhập hoặc mật khẩu không đúng.");
        if (!saved.startsWith("$2a$") && !saved.startsWith("$2b$") && !saved.startsWith("$2y$")) {
            user.setMatKhauMaHoa(encoder.encode(request.matKhau()));
            repository.save(user);
        }
        String roleCode = user.getVaiTro().getMaVaiTro();
        String roleName = user.getVaiTro().getTenVaiTro();
        CurrentUser publicUser = new CurrentUser(user.getMaNguoiDung(), user.getTenDangNhap(), user.getHoTen(),
                roleCode, roleName);
        auditService.ghiNhan(publicUser.maNguoiDung(), "Đăng nhập", "NguoiDung", publicUser.maNguoiDung());
        return Map.of("token", jwtService.create(publicUser), "user", publicUser);
    }

    @GetMapping("/me")
    public CurrentUser me(HttpServletRequest request) {
        return user(request);
    }

    @PostMapping("/logout")
    public Map<String, String> logout() {
        return Map.of("message", "Đã đăng xuất trên thiết bị hiện tại.");
    }
}
