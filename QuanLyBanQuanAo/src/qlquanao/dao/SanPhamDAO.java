package qlquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import qlquanao.config.DatabaseConnection;
import qlquanao.model.SanPham;

public class SanPhamDAO {

    public List<SanPham> getAll() throws SQLException {
        List<SanPham> list = new ArrayList<>();
        String sql = "SELECT sp.*, dm.TenDanhMuc, COALESCE(SUM(bt.SoLuongTon), 0) AS TongTonKho " +
                     "FROM SanPham sp " +
                     "LEFT JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
                     "LEFT JOIN BienTheSanPham bt ON sp.MaSanPham = bt.MaSanPham " +
                     "GROUP BY sp.MaSanPham " +
                     "ORDER BY sp.MaSanPham DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public List<SanPham> getActiveOnly() throws SQLException {
        List<SanPham> list = new ArrayList<>();
        String sql = "SELECT sp.*, dm.TenDanhMuc, COALESCE(SUM(bt.SoLuongTon), 0) AS TongTonKho " +
                     "FROM SanPham sp " +
                     "LEFT JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
                     "LEFT JOIN BienTheSanPham bt ON sp.MaSanPham = bt.MaSanPham " +
                     "WHERE sp.TrangThai = 'DANG_BAN' AND dm.TrangThai = 'DANG_SU_DUNG' " +
                     "GROUP BY sp.MaSanPham " +
                     "ORDER BY sp.TenSanPham ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public SanPham getById(int id) throws SQLException {
        String sql = "SELECT sp.*, dm.TenDanhMuc, COALESCE(SUM(bt.SoLuongTon), 0) AS TongTonKho " +
                     "FROM SanPham sp " +
                     "LEFT JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
                     "LEFT JOIN BienTheSanPham bt ON sp.MaSanPham = bt.MaSanPham " +
                     "WHERE sp.MaSanPham = ? " +
                     "GROUP BY sp.MaSanPham";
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

    public int insert(SanPham sp) throws SQLException {
        String sql = "INSERT INTO SanPham (MaDanhMuc, TenSanPham, ThuongHieu, ChatLieu, HinhAnh, MoTa, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sp.getMaDanhMuc());
            ps.setString(2, sp.getTenSanPham());
            ps.setString(3, sp.getThuongHieu());
            ps.setString(4, sp.getChatLieu());
            ps.setString(5, sp.getHinhAnh());
            ps.setString(6, sp.getMoTa());
            ps.setString(7, sp.getTrangThai());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    sp.setMaSanPham(rs.getInt(1));
                    return sp.getMaSanPham();
                }
            }
        }
        return 0;
    }

    public boolean update(SanPham sp) throws SQLException {
        String sql = "UPDATE SanPham SET MaDanhMuc = ?, TenSanPham = ?, ThuongHieu = ?, ChatLieu = ?, HinhAnh = ?, MoTa = ?, TrangThai = ? " +
                     "WHERE MaSanPham = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sp.getMaDanhMuc());
            ps.setString(2, sp.getTenSanPham());
            ps.setString(3, sp.getThuongHieu());
            ps.setString(4, sp.getChatLieu());
            ps.setString(5, sp.getHinhAnh());
            ps.setString(6, sp.getMoTa());
            ps.setString(7, sp.getTrangThai());
            ps.setInt(8, sp.getMaSanPham());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE SanPham SET TrangThai = ? WHERE MaSanPham = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasVariants(int productId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM BienTheSanPham WHERE MaSanPham = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<SanPham> search(String keyword, Integer categoryId, String status) throws SQLException {
        List<SanPham> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT sp.*, dm.TenDanhMuc, COALESCE(SUM(bt.SoLuongTon), 0) AS TongTonKho " +
            "FROM SanPham sp " +
            "LEFT JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
            "LEFT JOIN BienTheSanPham bt ON sp.MaSanPham = bt.MaSanPham " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (sp.TenSanPham LIKE ? OR sp.ThuongHieu LIKE ? OR sp.ChatLieu LIKE ? OR printf('SP%05d', sp.MaSanPham) LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND sp.MaDanhMuc = ? ");
            params.add(categoryId);
        }
        if (status != null && !status.trim().isEmpty() && !status.equals("TẤT CẢ") && !status.equals("Tất cả")) {
            sql.append("AND sp.TrangThai = ? ");
            params.add(status.trim());
        }
        sql.append("GROUP BY sp.MaSanPham ORDER BY sp.MaSanPham DESC");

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

    private SanPham mapResultSet(ResultSet rs) throws SQLException {
        SanPham sp = new SanPham(
            rs.getInt("MaSanPham"),
            rs.getInt("MaDanhMuc"),
            rs.getString("TenSanPham"),
            rs.getString("ThuongHieu"),
            rs.getString("ChatLieu"),
            rs.getString("HinhAnh"),
            rs.getString("MoTa"),
            rs.getString("TrangThai")
        );
        sp.setTenDanhMuc(rs.getString("TenDanhMuc"));
        try {
            sp.setTongTonKho(rs.getInt("TongTonKho"));
        } catch (SQLException ignored) {}
        return sp;
    }
}
