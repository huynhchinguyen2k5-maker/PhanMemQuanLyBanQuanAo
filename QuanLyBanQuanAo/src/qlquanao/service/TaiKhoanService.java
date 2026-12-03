package qlquanao.service;

import java.sql.SQLException;
import java.util.List;
import qlquanao.dao.TaiKhoanDAO;
import qlquanao.model.TaiKhoan;
import qlquanao.util.DateUtil;
import qlquanao.util.PasswordUtil;
import qlquanao.util.ValidationUtil;

public class TaiKhoanService {
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public List<TaiKhoan> getAllAccounts() throws Exception {
        return taiKhoanDAO.getAll();
    }

    public List<TaiKhoan> searchAccounts(String keyword, String role, String status) throws Exception {
        return taiKhoanDAO.search(keyword, role, status);
    }

    public TaiKhoan getAccountById(int id) throws Exception {
        return taiKhoanDAO.getById(id);
    }

    public int createAccount(TaiKhoan tk, String plainPassword) throws Exception {
        validateAccountInput(tk, true, plainPassword);

        // Kiểm tra trùng tên đăng nhập
        TaiKhoan existingUser = taiKhoanDAO.getByUsername(tk.getTenDangNhap());
        if (existingUser != null) {
            throw new IllegalArgumentException("Tên đăng nhập '" + tk.getTenDangNhap() + "' đã tồn tại");
        }

        // Kiểm tra trùng số điện thoại
        TaiKhoan existingPhone = taiKhoanDAO.getByPhone(tk.getSoDienThoai());
        if (existingPhone != null) {
            throw new IllegalArgumentException("Số điện thoại '" + tk.getSoDienThoai() + "' đã được sử dụng");
        }

        tk.setMatKhauHash(PasswordUtil.hashPassword(plainPassword));
        tk.setNgayTao(DateUtil.nowDateTimeString());
        if (tk.getTrangThai() == null || tk.getTrangThai().isEmpty()) {
            tk.setTrangThai("HOAT_DONG");
        }

        return taiKhoanDAO.insert(tk);
    }

    public boolean updateAccount(TaiKhoan tk) throws Exception {
        validateAccountInput(tk, false, null);

        TaiKhoan currentInDb = taiKhoanDAO.getById(tk.getMaTaiKhoan());
        if (currentInDb == null) {
            throw new IllegalArgumentException("Tài khoản không tồn tại");
        }

        // Kiểm tra trùng số điện thoại với tài khoản khác
        TaiKhoan existingPhone = taiKhoanDAO.getByPhone(tk.getSoDienThoai());
        if (existingPhone != null && existingPhone.getMaTaiKhoan() != tk.getMaTaiKhoan()) {
            throw new IllegalArgumentException("Số điện thoại '" + tk.getSoDienThoai() + "' đã được sử dụng bởi tài khoản khác");
        }

        // Ngăn hạ quyền quản lý cuối cùng
        if ("QUANLY".equalsIgnoreCase(currentInDb.getVaiTro()) && !"QUANLY".equalsIgnoreCase(tk.getVaiTro())) {
            int activeManagers = taiKhoanDAO.countActiveManagers();
            if (activeManagers <= 1 && "HOAT_DONG".equalsIgnoreCase(currentInDb.getTrangThai())) {
                throw new IllegalStateException("Không thể hạ quyền quản lý cuối cùng đang hoạt động của hệ thống");
            }
        }

        return taiKhoanDAO.update(tk);
    }

    public boolean toggleLockAccount(int id) throws Exception {
        TaiKhoan tk = taiKhoanDAO.getById(id);
        if (tk == null) {
            throw new IllegalArgumentException("Tài khoản không tồn tại");
        }

        if ("HOAT_DONG".equalsIgnoreCase(tk.getTrangThai())) {
            // Chuẩn bị khóa: Kiểm tra không khóa quản lý cuối cùng
            if ("QUANLY".equalsIgnoreCase(tk.getVaiTro())) {
                int activeManagers = taiKhoanDAO.countActiveManagers();
                if (activeManagers <= 1) {
                    throw new IllegalStateException("Không thể khóa tài khoản quản lý cuối cùng đang hoạt động của hệ thống");
                }
            }
            return taiKhoanDAO.updateStatus(id, "KHOA");
        } else {
            return taiKhoanDAO.updateStatus(id, "HOAT_DONG");
        }
    }

    public boolean resetPassword(int id, String newPlainPassword) throws Exception {
        if (newPlainPassword == null || newPlainPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự");
        }
        String hash = PasswordUtil.hashPassword(newPlainPassword);
        return taiKhoanDAO.updatePassword(id, hash);
    }

    private void validateAccountInput(TaiKhoan tk, boolean isNew, String plainPassword) {
        if (tk == null) throw new IllegalArgumentException("Dữ liệu tài khoản không được để trống");

        if (isNew) {
            if (!ValidationUtil.isValidUsername(tk.getTenDangNhap())) {
                throw new IllegalArgumentException("Tên đăng nhập phải từ 4-30 ký tự, không dấu, chỉ gồm chữ, số hoặc dấu gạch dưới");
            }
            if (plainPassword == null || plainPassword.length() < 6) {
                throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự");
            }
        }

        if (!ValidationUtil.isValidName(tk.getHoTen())) {
            throw new IllegalArgumentException("Họ và tên không hợp lệ (phải từ 2-100 ký tự chữ tiếng Việt)");
        }

        if (!ValidationUtil.isValidPhone(tk.getSoDienThoai())) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (phải đúng 10 chữ số và bắt đầu bằng số 0)");
        }

        if (tk.getEmail() != null && !tk.getEmail().trim().isEmpty() && !ValidationUtil.isValidEmail(tk.getEmail())) {
            throw new IllegalArgumentException("Định dạng email không hợp lệ");
        }

        if (tk.getVaiTro() == null || (!tk.getVaiTro().equalsIgnoreCase("QUANLY") && !tk.getVaiTro().equalsIgnoreCase("NHANVIEN"))) {
            throw new IllegalArgumentException("Vai trò phải là QUANLY hoặc NHANVIEN");
        }

        tk.setHoTen(ValidationUtil.normalizeText(tk.getHoTen()));
        tk.setSoDienThoai(tk.getSoDienThoai().trim());
        if (tk.getEmail() != null) tk.setEmail(tk.getEmail().trim());
        if (tk.getDiaChi() != null) tk.setDiaChi(ValidationUtil.normalizeText(tk.getDiaChi()));
    }
}
