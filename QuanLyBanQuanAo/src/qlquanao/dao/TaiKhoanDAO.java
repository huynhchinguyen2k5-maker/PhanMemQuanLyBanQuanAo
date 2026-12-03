package qlquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import qlquanao.config.DatabaseConnection;
import qlquanao.model.TaiKhoan;

public class TaiKhoanDAO {

    public List<TaiKhoan> getAll() throws SQLException {
        List<TaiKhoan> list = new ArrayList<>();
        String sql = "SELECT * FROM TaiKhoan ORDER BY MaTaiKhoan DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public TaiKhoan getById(int id) throws SQLException {
        String sql = "SELECT * FROM TaiKhoan WHERE MaTaiKhoan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public TaiKhoan getByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM TaiKhoan WHERE TenDangNhap = ? COLLATE NOCASE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public TaiKhoan getByPhone(String phone) throws SQLException {
        String sql = "SELECT * FROM TaiKhoan WHERE SoDienThoai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public int insert(TaiKhoan tk) throws SQLException {
        String sql = "INSERT INTO TaiKhoan (TenDangNhap, MatKhauHash, HoTen, GioiTinh, NgaySinh, SoDienThoai, Email, DiaChi, VaiTro, TrangThai, NgayTao) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tk.getTenDangNhap());
            ps.setString(2, tk.getMatKhauHash());
            ps.setString(3, tk.getHoTen());
            ps.setString(4, tk.getGioiTinh());
            ps.setString(5, tk.getNgaySinh());
            ps.setString(6, tk.getSoDienThoai());
            ps.setString(7, tk.getEmail());
            ps.setString(8, tk.getDiaChi());
            ps.setString(9, tk.getVaiTro());
            ps.setString(10, tk.getTrangThai());
            ps.setString(11, tk.getNgayTao());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    tk.setMaTaiKhoan(rs.getInt(1));
                    return tk.getMaTaiKhoan();
                }
            }
        }
        return 0;
    }

    public boolean update(TaiKhoan tk) throws SQLException {
        String sql = "UPDATE TaiKhoan SET HoTen = ?, GioiTinh = ?, NgaySinh = ?, SoDienThoai = ?, Email = ?, DiaChi = ?, VaiTro = ?, TrangThai = ? " +
                     "WHERE MaTaiKhoan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getHoTen());
            ps.setString(2, tk.getGioiTinh());
            ps.setString(3, tk.getNgaySinh());
            ps.setString(4, tk.getSoDienThoai());
            ps.setString(5, tk.getEmail());
            ps.setString(6, tk.getDiaChi());
            ps.setString(7, tk.getVaiTro());
            ps.setString(8, tk.getTrangThai());
            ps.setInt(9, tk.getMaTaiKhoan());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int id, String newHash) throws SQLException {
        String sql = "UPDATE TaiKhoan SET MatKhauHash = ? WHERE MaTaiKhoan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE TaiKhoan SET TrangThai = ? WHERE MaTaiKhoan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countActiveManagers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM TaiKhoan WHERE VaiTro = 'QUANLY' AND TrangThai = 'HOAT_DONG'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public List<TaiKhoan> search(String keyword, String role, String status) throws SQLException {
        List<TaiKhoan> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM TaiKhoan WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (HoTen LIKE ? OR TenDangNhap LIKE ? OR SoDienThoai LIKE ? OR printf('TK%05d', MaTaiKhoan) LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (role != null && !role.trim().isEmpty() && !role.equals("TẤT CẢ") && !role.equals("Tất cả")) {
            sql.append("AND VaiTro = ? ");
            params.add(role.trim());
        }
        if (status != null && !status.trim().isEmpty() && !status.equals("TẤT CẢ") && !status.equals("Tất cả")) {
            sql.append("AND TrangThai = ? ");
            params.add(status.trim());
        }
        sql.append("ORDER BY MaTaiKhoan DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    private TaiKhoan mapResultSet(ResultSet rs) throws SQLException {
        return new TaiKhoan(
            rs.getInt("MaTaiKhoan"),
            rs.getString("TenDangNhap"),
            rs.getString("MatKhauHash"),
            rs.getString("HoTen"),
            rs.getString("GioiTinh"),
            rs.getString("NgaySinh"),
            rs.getString("SoDienThoai"),
            rs.getString("Email"),
            rs.getString("DiaChi"),
            rs.getString("VaiTro"),
            rs.getString("TrangThai"),
            rs.getString("NgayTao")
        );
    }
}
