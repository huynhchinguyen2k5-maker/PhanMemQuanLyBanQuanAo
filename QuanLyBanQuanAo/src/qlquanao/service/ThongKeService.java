package qlquanao.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import qlquanao.config.DatabaseConnection;

public class ThongKeService {

    public static class DateRange {
        public String fromDateTime;
        public String toDateTime;
        public String description;

        public DateRange(String from, String to, String desc) {
            this.fromDateTime = from;
            this.toDateTime = to;
            this.description = desc;
        }
    }

    // 1. Chỉ số KPI tổng quan
    public Map<String, Object> getOverviewKpis(DateRange range) throws SQLException {
        Map<String, Object> kpis = new HashMap<>();
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(DISTINCT hd.MaHoaDon) AS SoHoaDon, " +
            "COALESCE(SUM(hd.TongThanhToan), 0) AS TongDoanhThu, " +
            "COALESCE(SUM(ct.SoLuong), 0) AS TongSoLuongBan " +
            "FROM HoaDon hd " +
            "LEFT JOIN ChiTietHoaDon ct ON hd.MaHoaDon = ct.MaHoaDon " +
            "WHERE hd.TrangThai = 'HOAN_THANH' "
        );
        List<Object> params = new ArrayList<>();
        applyDateFilter(sql, params, "hd.NgayLap", range);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long soHoaDon = rs.getLong("SoHoaDon");
                    long tongDoanhThu = rs.getLong("TongDoanhThu");
                    long tongSoLuongBan = rs.getLong("TongSoLuongBan");
                    long giaTriTB = soHoaDon > 0 ? (tongDoanhThu / soHoaDon) : 0;

                    kpis.put("soHoaDon", soHoaDon);
                    kpis.put("tongDoanhThu", tongDoanhThu);
                    kpis.put("tongSoLuongBan", tongSoLuongBan);
                    kpis.put("giaTriTrungBinh", giaTriTB);
                }
            }
        }
        return kpis;
    }

    // 2. Thống kê doanh thu theo mốc thời gian (nhóm theo ngày hoặc tháng)
    public Map<String, Long> getRevenueByTime(DateRange range) throws SQLException {
        Map<String, Long> result = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(
            "SELECT substr(NgayLap, 1, 10) AS Ngay, SUM(TongThanhToan) AS DoanhThu " +
            "FROM HoaDon " +
            "WHERE TrangThai = 'HOAN_THANH' "
        );
        List<Object> params = new ArrayList<>();
        applyDateFilter(sql, params, "NgayLap", range);
        sql.append("GROUP BY substr(NgayLap, 1, 10) ORDER BY Ngay ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("Ngay"), rs.getLong("DoanhThu"));
                }
            }
        }
        return result;
    }

    // 3. Thống kê tỷ trọng trạng thái hóa đơn & phương thức thanh toán
    public Map<String, Long> getInvoiceStatusStats(DateRange range) throws SQLException {
        Map<String, Long> stats = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(
            "SELECT TrangThai, COUNT(*) AS SoLuong FROM HoaDon WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        applyDateFilter(sql, params, "NgayLap", range);
        sql.append("GROUP BY TrangThai");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString("TrangThai");
                    stats.put("HOAN_THANH".equals(st) ? "Hoàn thành" : "Đã hủy", rs.getLong("SoLuong"));
                }
            }
        }
        return stats;
    }

    public Map<String, Long> getPaymentMethodStats(DateRange range) throws SQLException {
        Map<String, Long> stats = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(
            "SELECT PhuongThucThanhToan, COUNT(*) AS SoLuong FROM HoaDon WHERE TrangThai = 'HOAN_THANH' "
        );
        List<Object> params = new ArrayList<>();
        applyDateFilter(sql, params, "NgayLap", range);
        sql.append("GROUP BY PhuongThucThanhToan");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String pt = rs.getString("PhuongThucThanhToan");
                    stats.put("TIEN_MAT".equals(pt) ? "Tiền mặt" : "Chuyển khoản", rs.getLong("SoLuong"));
                }
            }
        }
        return stats;
    }

    // 4. Top sản phẩm bán chạy (theo số lượng)
    public List<Map<String, Object>> getTopProducts(DateRange range, int limit) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT sp.MaSanPham, sp.TenSanPham, dm.TenDanhMuc, " +
            "SUM(ct.SoLuong) AS SoLuongBan, SUM(ct.ThanhTien) AS DoanhThu " +
            "FROM ChiTietHoaDon ct " +
            "JOIN HoaDon hd ON ct.MaHoaDon = hd.MaHoaDon " +
            "JOIN BienTheSanPham bt ON ct.MaBienThe = bt.MaBienThe " +
            "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
            "JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
            "WHERE hd.TrangThai = 'HOAN_THANH' "
        );
        List<Object> params = new ArrayList<>();
        applyDateFilter(sql, params, "hd.NgayLap", range);
        sql.append("GROUP BY sp.MaSanPham ORDER BY SoLuongBan DESC LIMIT ?");
        params.add(limit);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("maSanPham", rs.getInt("MaSanPham"));
                    map.put("tenSanPham", rs.getString("TenSanPham"));
                    map.put("tenDanhMuc", rs.getString("TenDanhMuc"));
                    map.put("soLuongBan", rs.getInt("SoLuongBan"));
                    map.put("doanhThu", rs.getLong("DoanhThu"));
                    list.add(map);
                }
            }
        }
        return list;
    }

    // Doanh thu theo danh mục
    public Map<String, Long> getRevenueByCategory(DateRange range) throws SQLException {
        Map<String, Long> result = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(
            "SELECT dm.TenDanhMuc, SUM(ct.ThanhTien) AS DoanhThu " +
            "FROM ChiTietHoaDon ct " +
            "JOIN HoaDon hd ON ct.MaHoaDon = hd.MaHoaDon " +
            "JOIN BienTheSanPham bt ON ct.MaBienThe = bt.MaBienThe " +
            "JOIN SanPham sp ON bt.MaSanPham = sp.MaSanPham " +
            "JOIN DanhMucSanPham dm ON sp.MaDanhMuc = dm.MaDanhMuc " +
            "WHERE hd.TrangThai = 'HOAN_THANH' "
        );
        List<Object> params = new ArrayList<>();
        applyDateFilter(sql, params, "hd.NgayLap", range);
        sql.append("GROUP BY dm.MaDanhMuc ORDER BY DoanhThu DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("TenDanhMuc"), rs.getLong("DoanhThu"));
                }
            }
        }
        return result;
    }

    // 5. Thống kê theo Size và Màu sắc
    public Map<String, Integer> getSalesBySize(DateRange range) throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(
            "SELECT ct.KichCoLucBan, SUM(ct.SoLuong) AS TongBan " +
            "FROM ChiTietHoaDon ct " +
            "JOIN HoaDon hd ON ct.MaHoaDon = hd.MaHoaDon " +
            "WHERE hd.TrangThai = 'HOAN_THANH' "
        );
        List<Object> params = new ArrayList<>();
        applyDateFilter(sql, params, "hd.NgayLap", range);
        sql.append("GROUP BY ct.KichCoLucBan ORDER BY TongBan DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("KichCoLucBan"), rs.getInt("TongBan"));
                }
            }
        }
        return result;
    }

    public Map<String, Integer> getSalesByColor(DateRange range) throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(
            "SELECT ct.MauSacLucBan, SUM(ct.SoLuong) AS TongBan " +
            "FROM ChiTietHoaDon ct " +
            "JOIN HoaDon hd ON ct.MaHoaDon = hd.MaHoaDon " +
            "WHERE hd.TrangThai = 'HOAN_THANH' "
        );
        List<Object> params = new ArrayList<>();
        applyDateFilter(sql, params, "hd.NgayLap", range);
        sql.append("GROUP BY ct.MauSacLucBan ORDER BY TongBan DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("MauSacLucBan"), rs.getInt("TongBan"));
                }
            }
        }
        return result;
    }

    // 6. Thống kê tồn kho hiện tại và cảnh báo
    public Map<String, Integer> getStockStatusSummary() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT " +
            "COUNT(CASE WHEN SoLuongTon <= 0 THEN 1 END) AS HetHang, " +
            "COUNT(CASE WHEN SoLuongTon > 0 AND SoLuongTon <= MucTonToiThieu THEN 1 END) AS SapHet, " +
            "COUNT(CASE WHEN SoLuongTon > MucTonToiThieu THEN 1 END) AS ConHang, " +
            "COALESCE(SUM(SoLuongTon), 0) AS TongSoLuongTon " +
            "FROM BienTheSanPham";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                map.put("hetHang", rs.getInt("HetHang"));
                map.put("sapHet", rs.getInt("SapHet"));
                map.put("conHang", rs.getInt("ConHang"));
                map.put("tongTon", rs.getInt("TongSoLuongTon"));
            }
        }
        return map;
    }

    // 7. Thống kê theo nhân viên
    public List<Map<String, Object>> getStaffSalesStats(DateRange range) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT tk.MaTaiKhoan, tk.HoTen, tk.TenDangNhap, " +
            "COUNT(DISTINCT hd.MaHoaDon) AS SoHoaDon, " +
            "COALESCE(SUM(hd.TongThanhToan), 0) AS DoanhThu, " +
            "COALESCE(SUM(ct.SoLuong), 0) AS TongSanPhamBan " +
            "FROM TaiKhoan tk " +
            "LEFT JOIN HoaDon hd ON tk.MaTaiKhoan = hd.MaTaiKhoan AND hd.TrangThai = 'HOAN_THANH' "
        );
        List<Object> params = new ArrayList<>();
        if (range != null && range.fromDateTime != null && range.toDateTime != null) {
            sql.append("AND hd.NgayLap >= ? AND hd.NgayLap <= ? ");
            params.add(range.fromDateTime);
            params.add(range.toDateTime);
        }
        sql.append("LEFT JOIN ChiTietHoaDon ct ON hd.MaHoaDon = ct.MaHoaDon ");
        sql.append("GROUP BY tk.MaTaiKhoan ORDER BY DoanhThu DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("maTaiKhoan", rs.getInt("MaTaiKhoan"));
                    map.put("hoTen", rs.getString("HoTen"));
                    map.put("tenDangNhap", rs.getString("TenDangNhap"));
                    map.put("soHoaDon", rs.getInt("SoHoaDon"));
                    map.put("doanhThu", rs.getLong("DoanhThu"));
                    map.put("tongSanPhamBan", rs.getInt("TongSanPhamBan"));
                    list.add(map);
                }
            }
        }
        return list;
    }

    // 8. Thống kê theo khách hàng
    public List<Map<String, Object>> getTopCustomers(DateRange range, int limit) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT kh.MaKhachHang, kh.HoTen, kh.SoDienThoai, " +
            "COUNT(DISTINCT hd.MaHoaDon) AS SoLanMua, " +
            "SUM(hd.TongThanhToan) AS TongChiTieu " +
            "FROM KhachHang kh " +
            "JOIN HoaDon hd ON kh.MaKhachHang = hd.MaKhachHang " +
            "WHERE hd.TrangThai = 'HOAN_THANH' "
        );
        List<Object> params = new ArrayList<>();
        applyDateFilter(sql, params, "hd.NgayLap", range);
        sql.append("GROUP BY kh.MaKhachHang ORDER BY TongChiTieu DESC LIMIT ?");
        params.add(limit);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("maKhachHang", rs.getInt("MaKhachHang"));
                    map.put("hoTen", rs.getString("HoTen"));
                    map.put("soDienThoai", rs.getString("SoDienThoai"));
                    map.put("soLanMua", rs.getInt("SoLanMua"));
                    map.put("tongChiTieu", rs.getLong("TongChiTieu"));
                    list.add(map);
                }
            }
        }
        return list;
    }

    private void applyDateFilter(StringBuilder sql, List<Object> params, String column, DateRange range) {
        if (range != null && range.fromDateTime != null && range.toDateTime != null) {
            sql.append("AND ").append(column).append(" >= ? AND ").append(column).append(" <= ? ");
            params.add(range.fromDateTime);
            params.add(range.toDateTime);
        }
    }
}
