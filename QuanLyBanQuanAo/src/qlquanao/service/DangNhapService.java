package qlquanao.service;

import java.sql.SQLException;
import qlquanao.dao.TaiKhoanDAO;
import qlquanao.model.TaiKhoan;
import qlquanao.util.PasswordUtil;

public class DangNhapService {
    private static TaiKhoan currentUser = null;
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public static TaiKhoan getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(TaiKhoan user) {
        currentUser = user;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isManager() {
        return currentUser != null && currentUser.isQuanLy();
    }

    public static void logout() {
        currentUser = null;
    }

    public TaiKhoan login(String username, String password) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu");
        }

        TaiKhoan tk;
        try {
            tk = taiKhoanDAO.getByUsername(username.trim());
        } catch (SQLException e) {
            throw new Exception("Lỗi kết nối cơ sở dữ liệu khi đăng nhập: " + e.getMessage());
        }

        if (tk == null) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không chính xác");
        }

        if (!PasswordUtil.verifyPassword(password, tk.getMatKhauHash())) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không chính xác");
        }

        if (!"HOAT_DONG".equalsIgnoreCase(tk.getTrangThai())) {
            throw new IllegalStateException("Tài khoản này đã bị khóa. Vui lòng liên hệ quản lý");
        }

        currentUser = tk;
        return tk;
    }

    public void changePassword(int userId, String oldPassword, String newPassword, String confirmPassword) throws Exception {
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu hiện tại");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Xác nhận mật khẩu mới không khớp");
        }

        TaiKhoan tk = taiKhoanDAO.getById(userId);
        if (tk == null) {
            throw new IllegalArgumentException("Không tìm thấy thông tin tài khoản");
        }

        if (!PasswordUtil.verifyPassword(oldPassword, tk.getMatKhauHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng");
        }

        String newHash = PasswordUtil.hashPassword(newPassword);
        boolean ok = taiKhoanDAO.updatePassword(userId, newHash);
        if (!ok) {
            throw new Exception("Không thể cập nhật mật khẩu");
        }
        tk.setMatKhauHash(newHash);
    }
}
