package com.example.demo.auth;

import com.example.demo.dto.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class RoleRules {
    private RoleRules() {}

    public static boolean isAdmin(CurrentUser user) {
        if (user == null) return false;
        String code = user.maVaiTro() == null ? "" : user.maVaiTro().trim().toLowerCase();
        String name = user.tenVaiTro() == null ? "" : user.tenVaiTro().toLowerCase();
        return code.equals("admin") || code.equals("a") || name.contains("admin") || name.contains("quản trị");
    }

    public static boolean isManager(CurrentUser user) {
        if (user == null) return false;
        String code = user.maVaiTro() == null ? "" : user.maVaiTro().trim().toLowerCase();
        String name = user.tenVaiTro() == null ? "" : user.tenVaiTro().toLowerCase();
        return code.equals("m") || code.equals("manager") || name.contains("quản lý");
    }

    public static void requireManager(CurrentUser user) {
        if (!isManager(user) && !isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Chỉ quản lý hoặc quản trị viên mới được duyệt chứng từ.");
        }
    }


    public static boolean isPurchaseStaff(CurrentUser user) {
        if (user == null) return false;
        String code = user.maVaiTro() == null ? "" : user.maVaiTro().trim().toUpperCase();
        String name = user.tenVaiTro() == null ? "" : user.tenVaiTro().toLowerCase();
        return code.equals("NV_MUA_HANG") || code.equals("PURCHASING")
                || name.contains("mua hàng") || name.contains("thu mua");
    }

    public static void requireCreateProduct(CurrentUser user) {
        if (!isAdmin(user) && !isPurchaseStaff(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Chỉ nhân viên mua hàng hoặc quản trị viên mới được thêm hàng hóa mới.");
        }
    }

    public static void requireManageProduct(CurrentUser user) {
        if (!isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Chỉ quản trị viên mới được sửa hoặc xóa hàng hóa.");
        }
    }

    // Nhân viên mua hàng được tạo loại hàng mới; chỉ quản trị viên được sửa/xóa loại hàng.
    public static void requireCreateCategory(CurrentUser user) {
        if (!isAdmin(user) && !isPurchaseStaff(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Chỉ nhân viên mua hàng hoặc quản trị viên mới được thêm loại hàng mới.");
        }
    }

    public static void requireManageCategory(CurrentUser user) {
        if (!isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Chỉ quản trị viên mới được sửa hoặc xóa loại hàng.");
        }
    }

    public static void requireNonManager(CurrentUser user) {
        if (isManager(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Quản lý chỉ được duyệt hoặc từ chối chứng từ, không được lập, sửa hoặc xóa chứng từ.");
        }
    }

    public static void requireWarehouseOperator(CurrentUser user) {
        String code = user == null || user.maVaiTro() == null ? "" : user.maVaiTro().trim().toLowerCase();
        String name = user == null || user.tenVaiTro() == null ? "" : user.tenVaiTro().toLowerCase();
        if (!isAdmin(user) && !(code.equals("k") || name.contains("thủ kho") || name.contains("nhân viên kho") || name.contains("kho hàng"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Chỉ thủ kho hoặc quản trị viên mới được lập và xử lý phiếu kho/kiểm kê.");
        }
    }
}
