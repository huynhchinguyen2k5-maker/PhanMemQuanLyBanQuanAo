package qlquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import qlquanao.config.DatabaseConnection;
import qlquanao.model.ChiTietHoaDon;

public class ChiTietHoaDonDAO {

    public List<ChiTietHoaDon> getByInvoiceId(int invoiceId) throws SQLException {
        List<ChiTietHoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietHoaDon WHERE MaHoaDon = ? ORDER BY MaChiTiet ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    public List<ChiTietHoaDon> getByInvoiceId(Connection conn, int invoiceId) throws SQLException {
        List<ChiTietHoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietHoaDon WHERE MaHoaDon = ? ORDER BY MaChiTiet ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    public int insert(Connection conn, ChiTietHoaDon ct) throws SQLException {
        String sql = "INSERT INTO ChiTietHoaDon (MaHoaDon, MaBienThe, SoLuong, DonGiaBan, GiamGiaDong, ThanhTien, " +
                     "TenSanPhamLucBan, KichCoLucBan, MauSacLucBan) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ct.getMaHoaDon());
            ps.setInt(2, ct.getMaBienThe());
            ps.setInt(3, ct.getSoLuong());
            ps.setLong(4, ct.getDonGiaBan());
            ps.setLong(5, ct.getGiamGiaDong());
            ps.setLong(6, ct.getThanhTien());
            ps.setString(7, ct.getTenSanPhamLucBan());
            ps.setString(8, ct.getKichCoLucBan());
            ps.setString(9, ct.getMauSacLucBan());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    ct.setMaChiTiet(rs.getInt(1));
                    return ct.getMaChiTiet();
                }
            }
        }
        return 0;
    }

    private ChiTietHoaDon mapResultSet(ResultSet rs) throws SQLException {
        return new ChiTietHoaDon(
            rs.getInt("MaChiTiet"),
            rs.getInt("MaHoaDon"),
            rs.getInt("MaBienThe"),
            rs.getInt("SoLuong"),
            rs.getLong("DonGiaBan"),
            rs.getLong("GiamGiaDong"),
            rs.getLong("ThanhTien"),
            rs.getString("TenSanPhamLucBan"),
            rs.getString("KichCoLucBan"),
            rs.getString("MauSacLucBan")
        );
    }
}
