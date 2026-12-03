package qlquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import qlquanao.config.DatabaseConnection;
import qlquanao.model.DanhMucSanPham;

public class DanhMucSanPhamDAO {

    public List<DanhMucSanPham> getAll() throws SQLException {
        List<DanhMucSanPham> list = new ArrayList<>();
        String sql = "SELECT * FROM DanhMucSanPham ORDER BY MaDanhMuc ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public List<DanhMucSanPham> getActiveOnly() throws SQLException {
        List<DanhMucSanPham> list = new ArrayList<>();
        String sql = "SELECT * FROM DanhMucSanPham WHERE TrangThai = 'DANG_SU_DUNG' ORDER BY TenDanhMuc ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public DanhMucSanPham getById(int id) throws SQLException {
        String sql = "SELECT * FROM DanhMucSanPham WHERE MaDanhMuc = ?";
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

    public DanhMucSanPham getByName(String name) throws SQLException {
        String sql = "SELECT * FROM DanhMucSanPham WHERE TenDanhMuc = ? COLLATE NOCASE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public int insert(DanhMucSanPham dm) throws SQLException {
        String sql = "INSERT INTO DanhMucSanPham (TenDanhMuc, MoTa, TrangThai) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dm.getTenDanhMuc());
            ps.setString(2, dm.getMoTa());
            ps.setString(3, dm.getTrangThai());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    dm.setMaDanhMuc(rs.getInt(1));
                    return dm.getMaDanhMuc();
                }
            }
        }
        return 0;
    }

    public boolean update(DanhMucSanPham dm) throws SQLException {
        String sql = "UPDATE DanhMucSanPham SET TenDanhMuc = ?, MoTa = ?, TrangThai = ? WHERE MaDanhMuc = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dm.getTenDanhMuc());
            ps.setString(2, dm.getMoTa());
            ps.setString(3, dm.getTrangThai());
            ps.setInt(4, dm.getMaDanhMuc());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE DanhMucSanPham SET TrangThai = ? WHERE MaDanhMuc = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countProducts(int categoryId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM SanPham WHERE MaDanhMuc = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<DanhMucSanPham> search(String keyword, String status) throws SQLException {
        List<DanhMucSanPham> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM DanhMucSanPham WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (TenDanhMuc LIKE ? OR MoTa LIKE ? OR printf('DM%05d', MaDanhMuc) LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (status != null && !status.trim().isEmpty() && !status.equals("TẤT CẢ") && !status.equals("Tất cả")) {
            sql.append("AND TrangThai = ? ");
            params.add(status.trim());
        }
        sql.append("ORDER BY MaDanhMuc ASC");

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

    private DanhMucSanPham mapResultSet(ResultSet rs) throws SQLException {
        return new DanhMucSanPham(
            rs.getInt("MaDanhMuc"),
            rs.getString("TenDanhMuc"),
            rs.getString("MoTa"),
            rs.getString("TrangThai")
        );
    }
}
