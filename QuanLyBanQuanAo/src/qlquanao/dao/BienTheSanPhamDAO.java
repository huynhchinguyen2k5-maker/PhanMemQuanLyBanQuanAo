package qlquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import qlquanao.config.DatabaseConnection;
import qlquanao.model.BienTheSanPham;

public class BienTheSanPhamDAO {

    public List<BienTheSanPham> getAll() throws SQLException {
        List<BienTheSanPham> list = new ArrayList<>();
        String sql = "SELECT bt.*, sp.TenSanPham, dm.TenDanhMuc " +
                     "FROM BienTheSanPham bt " +
                     "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
                     "JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
                     "ORDER BY bt.MaBienThe DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public List<BienTheSanPham> getByProductId(int productId) throws SQLException {
        List<BienTheSanPham> list = new ArrayList<>();
        String sql = "SELECT bt.*, sp.TenSanPham, dm.TenDanhMuc " +
                     "FROM BienTheSanPham bt " +
                     "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
                     "JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
                     "WHERE bt.MaSanPham = ? " +
                     "ORDER BY bt.MaBienThe ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    public BienTheSanPham getById(int id) throws SQLException {
        String sql = "SELECT bt.*, sp.TenSanPham, dm.TenDanhMuc " +
                     "FROM BienTheSanPham bt " +
                     "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
                     "JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
                     "WHERE bt.MaBienThe = ?";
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

    public BienTheSanPham getById(Connection conn, int id) throws SQLException {
        String sql = "SELECT bt.*, sp.TenSanPham, dm.TenDanhMuc " +
                     "FROM BienTheSanPham bt " +
                     "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
                     "JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
                     "WHERE bt.MaBienThe = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public BienTheSanPham getByBarcode(String barcode) throws SQLException {
        if (barcode == null || barcode.trim().isEmpty()) return null;
        String sql = "SELECT bt.*, sp.TenSanPham, dm.TenDanhMuc " +
                     "FROM BienTheSanPham bt " +
                     "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
                     "JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
                     "WHERE bt.MaVach = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barcode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public BienTheSanPham findByProductSizeColor(int productId, String size, String color) throws SQLException {
        String sql = "SELECT bt.*, sp.TenSanPham, dm.TenDanhMuc " +
                     "FROM BienTheSanPham bt " +
                     "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
                     "JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
                     "WHERE bt.MaSanPham = ? AND bt.KichCo = ? AND bt.MauSac = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setString(2, size.trim());
            ps.setString(3, color.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public int insert(BienTheSanPham bt) throws SQLException {
        String sql = "INSERT INTO BienTheSanPham (MaSanPham, KichCo, MauSac, GiaNhap, GiaBan, SoLuongTon, MucTonToiThieu, MaVach) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bt.getMaSanPham());
            ps.setString(2, bt.getKichCo());
            ps.setString(3, bt.getMauSac());
            ps.setLong(4, bt.getGiaNhap());
            ps.setLong(5, bt.getGiaBan());
            ps.setInt(6, bt.getSoLuongTon());
            ps.setInt(7, bt.getMucTonToiThieu());
            ps.setString(8, bt.getMaVach());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    bt.setMaBienThe(rs.getInt(1));
                    return bt.getMaBienThe();
                }
            }
        }
        return 0;
    }

    public boolean update(BienTheSanPham bt) throws SQLException {
        String sql = "UPDATE BienTheSanPham SET KichCo = ?, MauSac = ?, GiaNhap = ?, GiaBan = ?, MucTonToiThieu = ?, MaVach = ? " +
                     "WHERE MaBienThe = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bt.getKichCo());
            ps.setString(2, bt.getMauSac());
            ps.setLong(3, bt.getGiaNhap());
            ps.setLong(4, bt.getGiaBan());
            ps.setInt(5, bt.getMucTonToiThieu());
            ps.setString(6, bt.getMaVach());
            ps.setInt(7, bt.getMaBienThe());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStock(Connection conn, int variantId, int newStock) throws SQLException {
        String sql = "UPDATE BienTheSanPham SET SoLuongTon = ? WHERE MaBienThe = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, variantId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasTransactions(int variantId) throws SQLException {
        String sql1 = "SELECT COUNT(*) FROM ChiTietHoaDon WHERE MaBienThe = ?";
        String sql2 = "SELECT COUNT(*) FROM LichSuTonKho WHERE MaBienThe = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement(sql1)) {
                ps1.setInt(1, variantId);
                try (ResultSet rs1 = ps1.executeQuery()) {
                    if (rs1.next() && rs1.getInt(1) > 0) return true;
                }
            }
            try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                ps2.setInt(1, variantId);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    if (rs2.next() && rs2.getInt(1) > 0) return true;
                }
            }
        }
        return false;
    }

    public List<BienTheSanPham> search(String keyword, Integer categoryId, String size, String color, String stockStatus) throws SQLException {
        List<BienTheSanPham> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT bt.*, sp.TenSanPham, dm.TenDanhMuc " +
            "FROM BienTheSanPham bt " +
            "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
            "JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (sp.TenSanPham LIKE ? OR bt.MaVach LIKE ? OR printf('BT%05d', bt.MaBienThe) LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND sp.MaDanhMuc = ? ");
            params.add(categoryId);
        }
        if (size != null && !size.trim().isEmpty() && !size.equals("TẤT CẢ") && !size.equals("Tất cả")) {
            sql.append("AND bt.KichCo = ? ");
            params.add(size.trim());
        }
        if (color != null && !color.trim().isEmpty() && !color.equals("TẤT CẢ") && !color.equals("Tất cả")) {
            sql.append("AND bt.MauSac = ? ");
            params.add(color.trim());
        }
        if (stockStatus != null && !stockStatus.trim().isEmpty() && !stockStatus.equals("TẤT CẢ") && !stockStatus.equals("Tất cả")) {
            if ("Hết hàng".equalsIgnoreCase(stockStatus)) {
                sql.append("AND bt.SoLuongTon <= 0 ");
            } else if ("Sắp hết".equalsIgnoreCase(stockStatus)) {
                sql.append("AND bt.SoLuongTon > 0 AND bt.SoLuongTon <= bt.MucTonToiThieu ");
            } else if ("Còn hàng".equalsIgnoreCase(stockStatus)) {
                sql.append("AND bt.SoLuongTon > bt.MucTonToiThieu ");
            }
        }
        sql.append("ORDER BY bt.MaBienThe DESC");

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

    private BienTheSanPham mapResultSet(ResultSet rs) throws SQLException {
        BienTheSanPham bt = new BienTheSanPham(
            rs.getInt("MaBienThe"),
            rs.getInt("MaSanPham"),
            rs.getString("KichCo"),
            rs.getString("MauSac"),
            rs.getLong("GiaNhap"),
            rs.getLong("GiaBan"),
            rs.getInt("SoLuongTon"),
            rs.getInt("MucTonToiThieu"),
            rs.getString("MaVach")
        );
        bt.setTenSanPham(rs.getString("TenSanPham"));
        bt.setTenDanhMuc(rs.getString("TenDanhMuc"));
        return bt;
    }
}
