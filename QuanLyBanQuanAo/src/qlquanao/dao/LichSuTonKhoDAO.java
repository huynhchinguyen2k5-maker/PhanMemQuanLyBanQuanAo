package qlquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import qlquanao.config.DatabaseConnection;
import qlquanao.model.LichSuTonKho;

public class LichSuTonKhoDAO {

    public List<LichSuTonKho> getAll() throws SQLException {
        List<LichSuTonKho> list = new ArrayList<>();
        String sql = "SELECT ls.*, sp.TenSanPham, bt.KichCo, bt.MauSac, tk.HoTen AS TenNhanVien " +
                     "FROM LichSuTonKho ls " +
                     "JOIN BienTheSanPham bt ON ls.MaBienThe = bt.MaBienThe " +
                     "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
                     "JOIN TaiKhoan tk ON ls.MaTaiKhoan = tk.MaTaiKhoan " +
                     "ORDER BY ls.MaLichSu DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public int insert(Connection conn, LichSuTonKho ls) throws SQLException {
        String sql = "INSERT INTO LichSuTonKho (MaBienThe, MaTaiKhoan, ThoiGian, LoaiGiaoDich, " +
                     "SoLuongThayDoi, TonTruoc, TonSau, MaHoaDon, GhiChu) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ls.getMaBienThe());
            ps.setInt(2, ls.getMaTaiKhoan());
            ps.setString(3, ls.getThoiGian());
            ps.setString(4, ls.getLoaiGiaoDich());
            ps.setInt(5, ls.getSoLuongThayDoi());
            ps.setInt(6, ls.getTonTruoc());
            ps.setInt(7, ls.getTonSau());
            if (ls.getMaHoaDon() != null && ls.getMaHoaDon() > 0) {
                ps.setInt(8, ls.getMaHoaDon());
            } else {
                ps.setNull(8, Types.INTEGER);
            }
            ps.setString(9, ls.getGhiChu());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    ls.setMaLichSu(rs.getInt(1));
                    return ls.getMaLichSu();
                }
            }
        }
        return 0;
    }

    public List<LichSuTonKho> search(String keyword, String loaiGiaoDich, String fromDate, String toDate) throws SQLException {
        List<LichSuTonKho> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT ls.*, sp.TenSanPham, bt.KichCo, bt.MauSac, tk.HoTen AS TenNhanVien " +
            "FROM LichSuTonKho ls " +
            "JOIN BienTheSanPham bt ON ls.MaBienThe = bt.MaBienThe " +
            "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
            "JOIN TaiKhoan tk ON ls.MaTaiKhoan = tk.MaTaiKhoan " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (sp.TenSanPham LIKE ? OR tk.HoTen LIKE ? OR printf('LS%05d', ls.MaLichSu) LIKE ? OR printf('BT%05d', ls.MaBienThe) LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (loaiGiaoDich != null && !loaiGiaoDich.trim().isEmpty() && !loaiGiaoDich.equals("TẤT CẢ") && !loaiGiaoDich.equals("Tất cả")) {
            sql.append("AND ls.LoaiGiaoDich = ? ");
            params.add(loaiGiaoDich.trim());
        }
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append("AND ls.ThoiGian >= ? ");
            params.add(fromDate.trim() + " 00:00:00");
        }
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append("AND ls.ThoiGian <= ? ");
            params.add(toDate.trim() + " 23:59:59");
        }
        sql.append("ORDER BY ls.MaLichSu DESC");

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

    private LichSuTonKho mapResultSet(ResultSet rs) throws SQLException {
        int hdId = rs.getInt("MaHoaDon");
        Integer maHoaDon = rs.wasNull() ? null : hdId;

        LichSuTonKho ls = new LichSuTonKho(
            rs.getInt("MaLichSu"),
            rs.getInt("MaBienThe"),
            rs.getInt("MaTaiKhoan"),
            rs.getString("ThoiGian"),
            rs.getString("LoaiGiaoDich"),
            rs.getInt("SoLuongThayDoi"),
            rs.getInt("TonTruoc"),
            rs.getInt("TonSau"),
            maHoaDon,
            rs.getString("GhiChu")
        );
        ls.setTenSanPham(rs.getString("TenSanPham"));
        ls.setKichCo(rs.getString("KichCo"));
        ls.setMauSac(rs.getString("MauSac"));
        ls.setTenNhanVien(rs.getString("TenNhanVien"));
        return ls;
    }
}
