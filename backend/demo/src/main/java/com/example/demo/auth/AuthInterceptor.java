package com.example.demo.auth;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import com.example.demo.dto.CurrentUser;
import com.example.demo.service.AuditService;
import com.example.demo.repository.NguoiDungRepository;
import com.example.demo.entity.NguoiDung;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String USER_ATTRIBUTE = "currentUser";
    private final JwtService jwtService;
    private final AuditService auditService;
    private final NguoiDungRepository nguoiDungRepository;

    public AuthInterceptor(JwtService jwtService, AuditService auditService, NguoiDungRepository nguoiDungRepository) {
        this.jwtService = jwtService;
        this.auditService = auditService;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())
                || (request.getRequestURI().equals("/api/auth/login") || request.getRequestURI().equals("/api/health")))
            return true;
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            response.setStatus(401);
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"Vui lòng đăng nhập để tiếp tục.\"}");
            return false;
        }
        CurrentUser tokenUser = jwtService.parse(auth.substring(7));
        if (tokenUser == null) {
            response.setStatus(401);
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"Phiên đăng nhập không hợp lệ hoặc đã hết hạn.\"}");
            return false;
        }
        NguoiDung dbUser = nguoiDungRepository
                .findWithVaiTroByMaNguoiDung(tokenUser.maNguoiDung())
                .orElse(null);
        if (dbUser == null || Boolean.TRUE.equals(dbUser.getBiKhoa()) || dbUser.getVaiTro() == null) {
            response.setStatus(401);
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"Tài khoản không tồn tại hoặc đã bị khóa.\"}");
            return false;
        }
        CurrentUser user = new CurrentUser(dbUser.getMaNguoiDung(), dbUser.getTenDangNhap(), dbUser.getHoTen(),
                dbUser.getVaiTro().getMaVaiTro(), dbUser.getVaiTro().getTenVaiTro());
        request.setAttribute(USER_ATTRIBUTE, user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
            Exception ex) {
        try {
            if (ex != null || response.getStatus() >= 400)
                return;
            String method = request.getMethod();
            if (!("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method) || "DELETE".equals(method)))
                return;
            CurrentUser current = (CurrentUser) request.getAttribute(USER_ATTRIBUTE);
            if (current == null)
                return;
            String uri = request.getRequestURI();
            if (uri.startsWith("/api/auth/"))
                return;
            String[] parts = uri.split("/");
            if (parts.length < 3)
                return;
            String type = parts[2];
            if ("nguoiDung".equals(type) && "DELETE".equals(method))
                return;
            String id = parts.length >= 4 ? parts[3] : null;
            if (parts.length >= 5 && "chi-tiet".equals(parts[3]))
                id = parts[4];
            String action;
            if (parts.length >= 5 && "duyet".equals(parts[4]))
                action = "Duyệt";
            else if (parts.length >= 5 && "tu-choi".equals(parts[4]))
                action = "Từ chối";
            else if (parts.length >= 5 && "gui-duyet".equals(parts[4]))
                action = "Gửi duyệt";
            else if ("POST".equals(method))
                action = "Thêm mới";
            else if ("PUT".equals(method) || "PATCH".equals(method))
                action = "Cập nhật";
            else
                action = "Xóa";
            auditService.ghiNhan(current.maNguoiDung(), action, type, id);
        } catch (Exception ignored) {
        }
    }

}
