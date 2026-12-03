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
import qlquanao.model.HoaDon;

public class HoaDonDAO {

    public List<HoaDon> getAll() throws SQLException {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT hd.*, tk.HoTen AS TenNhanVien, kh.HoTen AS TenKhachHang, kh.SoDienThoai AS SdtKhachHang " +
                     "FROM HoaDon hd " +
                     "JOIN TaiKhoan tk ON hd.MaTaiKhoan = tk.MaTaiKhoan " +
                     "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " +
                     "ORDER BY hd.MaHoaDon DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public HoaDon getById(int id) throws SQLException {
        String sql = "SELECT hd.*, tk.HoTen AS TenNhanVien, kh.HoTen AS TenKhachHang, kh.SoDienThoai AS SdtKhachHang " +
                     "FROM HoaDon hd " +
                     "JOIN TaiKhoan tk ON hd.MaTaiKhoan = tk.MaTaiKhoan " +
                     "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " +
                     "WHERE hd.MaHoaDon = ?";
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

    public HoaDon getById(Connection conn, int id) throws SQLException {
        String sql = "SELECT hd.*, tk.HoTen AS TenNhanVien, kh.HoTen AS TenKhachHang, kh.SoDienThoai AS SdtKhachHang " +
                     "FROM HoaDon hd " +
                     "JOIN TaiKhoan tk ON hd.MaTaiKhoan = tk.MaTaiKhoan " +
                     "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " +
                     "WHERE hd.MaHoaDon = ?";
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

    public int insert(Connection conn, HoaDon hd) throws SQLException {
        String sql = "INSERT INTO HoaDon (MaTaiKhoan, MaKhachHang, NgayLap, TongTienHang, GiamGia, TongThanhToan, " +
                     "PhuongThucThanhToan, TienKhachDua, TienThoi, TrangThai, LyDoHuy) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, hd.getMaTaiKhoan());
            if (hd.getMaKhachHang() != null && hd.getMaKhachHang() > 0) {
                ps.setInt(2, hd.getMaKhachHang());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, hd.getNgayLap());
            ps.setLong(4, hd.getTongTienHang());
            ps.setLong(5, hd.getGiamGia());
            ps.setLong(6, hd.getTongThanhToan());
            ps.setString(7, hd.getPhuongThucThanhToan());
            if (hd.getTienKhachDua() != null) {
                ps.setLong(8, hd.getTienKhachDua());
            } else {
                ps.setNull(8, Types.BIGINT);
            }
            ps.setLong(9, hd.getTienThoi());
            ps.setString(10, hd.getTrangThai());
            ps.setString(11, hd.getLyDoHuy());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    hd.setMaHoaDon(rs.getInt(1));
                    return hd.getMaHoaDon();
                }
            }
        }
        return 0;
    }

    public boolean updateStatusCancel(Connection conn, int invoiceId, String reason) throws SQLException {
        String sql = "UPDATE HoaDon SET TrangThai = 'DA_HUY', LyDoHuy = ? WHERE MaHoaDon = ? AND TrangThai = 'HOAN_THANH'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reason);
            ps.setInt(2, invoiceId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<HoaDon> getByCustomerId(int customerId) throws SQLException {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT hd.*, tk.HoTen AS TenNhanVien, kh.HoTen AS TenKhachHang, kh.SoDienThoai AS SdtKhachHang " +
                     "FROM HoaDon hd " +
                     "JOIN TaiKhoan tk ON hd.MaTaiKhoan = tk.MaTaiKhoan " +
                     "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " +
                     "WHERE hd.MaKhachHang = ? " +
                     "ORDER BY hd.MaHoaDon DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    public List<HoaDon> search(String keyword, String status, String paymentMethod, String fromDate, String toDate) throws SQLException {
        List<HoaDon> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT hd.*, tk.HoTen AS TenNhanVien, kh.HoTen AS TenKhachHang, kh.SoDienThoai AS SdtKhachHang " +
            "FROM HoaDon hd " +
            "JOIN TaiKhoan tk ON hd.MaTaiKhoan = tk.MaTaiKhoan " +
            "LEFT JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (printf('HD%05d', hd.MaHoaDon) LIKE ? OR tk.HoTen LIKE ? OR kh.HoTen LIKE ? OR kh.SoDienThoai LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (status != null && !status.trim().isEmpty() && !status.equals("TẤT CẢ") && !status.equals("Tất cả")) {
            sql.append("AND hd.TrangThai = ? ");
            params.add(status.trim());
        }
        if (paymentMethod != null && !paymentMethod.trim().isEmpty() && !paymentMethod.equals("TẤT CẢ") && !paymentMethod.equals("Tất cả")) {
            sql.append("AND hd.PhuongThucThanhToan = ? ");
            params.add(paymentMethod.trim());
        }
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append("AND hd.NgayLap >= ? ");
            params.add(fromDate.trim() + " 00:00:00");
        }
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append("AND hd.NgayLap <= ? ");
            params.add(toDate.trim() + " 23:59:59");
        }
        sql.append("ORDER BY hd.MaHoaDon DESC");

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

    private HoaDon mapResultSet(ResultSet rs) throws SQLException {
        int khId = rs.getInt("MaKhachHang");
        Integer maKhachHang = rs.wasNull() ? null : khId;

        long tienDua = rs.getLong("TienKhachDua");
        Long tienKhachDua = rs.wasNull() ? null : tienDua;

        HoaDon hd = new HoaDon(
            rs.getInt("MaHoaDon"),
            rs.getInt("MaTaiKhoan"),
            maKhachHang,
            rs.getString("NgayLap"),
            rs.getLong("TongTienHang"),
            rs.getLong("GiamGia"),
            rs.getLong("TongThanhToan"),
            rs.getString("PhuongThucThanhToan"),
            tienKhachDua,
            rs.getLong("TienThoi"),
            rs.getString("TrangThai"),
            rs.getString("LyDoHuy")
        );
        hd.setTenNhanVien(rs.getString("TenNhanVien"));
        hd.setTenKhachHang(rs.getString("TenKhachHang"));
        hd.setSdtKhachHang(rs.getString("SdtKhachHang"));
        return hd;
    }
}
