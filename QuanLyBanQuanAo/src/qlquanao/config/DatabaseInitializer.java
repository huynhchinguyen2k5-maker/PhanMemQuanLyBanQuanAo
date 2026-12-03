package qlquanao.config;

import java.io.File;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import qlquanao.util.DateUtil;
import qlquanao.util.PasswordUtil;

public class DatabaseInitializer {

    public static void initialize() {
        AppConfig.initDirectories();
        File dbFile = new File(AppConfig.DB_PATH);
        boolean isNewDb = !dbFile.exists() || dbFile.length() == 0;

        try (Connection conn = DatabaseConnection.getConnection()) {
            createTablesIfNotExist(conn);
            if (isNewDb || isTableEmpty(conn, "TaiKhoan")) {
                seedInitialData(conn);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khởi tạo CSDL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createTablesIfNotExist(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // 1. TaiKhoan
            stmt.execute("CREATE TABLE IF NOT EXISTS TaiKhoan (" +
                    "MaTaiKhoan INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "TenDangNhap TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                    "MatKhauHash TEXT NOT NULL, " +
                    "HoTen TEXT NOT NULL, " +
                    "GioiTinh TEXT CHECK(GioiTinh IN ('Nam', 'Nữ', 'Khác') OR GioiTinh IS NULL), " +
                    "NgaySinh TEXT, " +
                    "SoDienThoai TEXT NOT NULL UNIQUE, " +
                    "Email TEXT, " +
                    "DiaChi TEXT, " +
                    "VaiTro TEXT NOT NULL CHECK(VaiTro IN ('QUANLY', 'NHANVIEN')), " +
                    "TrangThai TEXT NOT NULL DEFAULT 'HOAT_DONG' CHECK(TrangThai IN ('HOAT_DONG', 'KHOA')), " +
                    "NgayTao TEXT NOT NULL);");

            // 2. KhachHang
            stmt.execute("CREATE TABLE IF NOT EXISTS KhachHang (" +
                    "MaKhachHang INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "HoTen TEXT NOT NULL, " +
                    "SoDienThoai TEXT NOT NULL UNIQUE, " +
                    "Email TEXT, " +
                    "DiaChi TEXT, " +
                    "NgayTao TEXT NOT NULL, " +
                    "TrangThai TEXT NOT NULL DEFAULT 'HOAT_DONG' CHECK(TrangThai IN ('HOAT_DONG', 'NGUNG_HOAT_DONG')));");

            // 3. DanhMucSanPham
            stmt.execute("CREATE TABLE IF NOT EXISTS DanhMucSanPham (" +
                    "MaDanhMuc INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "TenDanhMuc TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                    "MoTa TEXT, " +
                    "TrangThai TEXT NOT NULL DEFAULT 'DANG_SU_DUNG' CHECK(TrangThai IN ('DANG_SU_DUNG', 'NGUNG_SU_DUNG')));");

            // 4. SanPham
            stmt.execute("CREATE TABLE IF NOT EXISTS SanPham (" +
                    "MaSanPham INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "MaDanhMuc INTEGER NOT NULL REFERENCES DanhMucSanPham(MaDanhMuc), " +
                    "TenSanPham TEXT NOT NULL, " +
                    "ThuongHieu TEXT, " +
                    "ChatLieu TEXT, " +
                    "HinhAnh TEXT, " +
                    "MoTa TEXT, " +
                    "TrangThai TEXT NOT NULL DEFAULT 'DANG_BAN' CHECK(TrangThai IN ('DANG_BAN', 'NGUNG_BAN')));");

            // 5. BienTheSanPham
            stmt.execute("CREATE TABLE IF NOT EXISTS BienTheSanPham (" +
                    "MaBienThe INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "MaSanPham INTEGER NOT NULL REFERENCES SanPham(MaSanPham), " +
                    "KichCo TEXT NOT NULL, " +
                    "MauSac TEXT NOT NULL, " +
                    "GiaNhap INTEGER NOT NULL CHECK(GiaNhap >= 0), " +
                    "GiaBan INTEGER NOT NULL CHECK(GiaBan > 0), " +
                    "SoLuongTon INTEGER NOT NULL DEFAULT 0 CHECK(SoLuongTon >= 0), " +
                    "MucTonToiThieu INTEGER NOT NULL DEFAULT 5 CHECK(MucTonToiThieu >= 0), " +
                    "MaVach TEXT UNIQUE, " +
                    "CONSTRAINT uq_sanpham_size_mau UNIQUE (MaSanPham, KichCo, MauSac));");

            // 6. HoaDon
            stmt.execute("CREATE TABLE IF NOT EXISTS HoaDon (" +
                    "MaHoaDon INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "MaTaiKhoan INTEGER NOT NULL REFERENCES TaiKhoan(MaTaiKhoan), " +
                    "MaKhachHang INTEGER REFERENCES KhachHang(MaKhachHang), " +
                    "NgayLap TEXT NOT NULL, " +
                    "TongTienHang INTEGER NOT NULL CHECK(TongTienHang >= 0), " +
                    "GiamGia INTEGER NOT NULL DEFAULT 0 CHECK(GiamGia >= 0), " +
                    "TongThanhToan INTEGER NOT NULL CHECK(TongThanhToan >= 0), " +
                    "PhuongThucThanhToan TEXT NOT NULL CHECK(PhuongThucThanhToan IN ('TIEN_MAT', 'CHUYEN_KHOAN')), " +
                    "TienKhachDua INTEGER, " +
                    "TienThoi INTEGER NOT NULL DEFAULT 0 CHECK(TienThoi >= 0), " +
                    "TrangThai TEXT NOT NULL DEFAULT 'HOAN_THANH' CHECK(TrangThai IN ('HOAN_THANH', 'DA_HUY')), " +
                    "LyDoHuy TEXT);");

            // 7. ChiTietHoaDon
            stmt.execute("CREATE TABLE IF NOT EXISTS ChiTietHoaDon (" +
                    "MaChiTiet INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "MaHoaDon INTEGER NOT NULL REFERENCES HoaDon(MaHoaDon), " +
                    "MaBienThe INTEGER NOT NULL REFERENCES BienTheSanPham(MaBienThe), " +
                    "SoLuong INTEGER NOT NULL CHECK(SoLuong > 0), " +
                    "DonGiaBan INTEGER NOT NULL CHECK(DonGiaBan > 0), " +
                    "GiamGiaDong INTEGER NOT NULL DEFAULT 0 CHECK(GiamGiaDong >= 0), " +
                    "ThanhTien INTEGER NOT NULL CHECK(ThanhTien >= 0), " +
                    "TenSanPhamLucBan TEXT NOT NULL, " +
                    "KichCoLucBan TEXT NOT NULL, " +
                    "MauSacLucBan TEXT NOT NULL, " +
                    "CONSTRAINT uq_hoadon_bienthe UNIQUE (MaHoaDon, MaBienThe));");

            // 8. LichSuTonKho
            stmt.execute("CREATE TABLE IF NOT EXISTS LichSuTonKho (" +
                    "MaLichSu INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "MaBienThe INTEGER NOT NULL REFERENCES BienTheSanPham(MaBienThe), " +
                    "MaTaiKhoan INTEGER NOT NULL REFERENCES TaiKhoan(MaTaiKhoan), " +
                    "ThoiGian TEXT NOT NULL, " +
                    "LoaiGiaoDich TEXT NOT NULL CHECK(LoaiGiaoDich IN ('NHAP_BAN_DAU', 'NHAP_THEM', 'BAN_HANG', 'DIEU_CHINH_TANG', 'DIEU_CHINH_GIAM', 'HOAN_KHO')), " +
                    "SoLuongThayDoi INTEGER NOT NULL CHECK(SoLuongThayDoi != 0), " +
                    "TonTruoc INTEGER NOT NULL CHECK(TonTruoc >= 0), " +
                    "TonSau INTEGER NOT NULL CHECK(TonSau >= 0), " +
                    "MaHoaDon INTEGER REFERENCES HoaDon(MaHoaDon), " +
                    "GhiChu TEXT);");

            // Indexes
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_bienthe_sanpham ON BienTheSanPham(MaSanPham);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_hoadon_ngay ON HoaDon(NgayLap);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_hoadon_taikhoan ON HoaDon(MaTaiKhoan);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_hoadon_khachhang ON HoaDon(MaKhachHang);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_chitiethoadon_hoadon ON ChiTietHoaDon(MaHoaDon);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_lichsutonkho_bienthe ON LichSuTonKho(MaBienThe);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_lichsutonkho_thoigian ON LichSuTonKho(ThoiGian);");
        }
    }

    private static boolean isTableEmpty(Connection conn, String tableName) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            return true;
        }
        return true;
    }

    private static void seedInitialData(Connection conn) throws SQLException {
        String now = DateUtil.nowDateTimeString();
        String hashAdmin = PasswordUtil.hashPassword("Admin@123");
        String hashNhanVien = PasswordUtil.hashPassword("123456");

        // 1. Tài khoản mặc định
        String insertTaiKhoan = "INSERT INTO TaiKhoan (TenDangNhap, MatKhauHash, HoTen, GioiTinh, NgaySinh, SoDienThoai, Email, DiaChi, VaiTro, TrangThai, NgayTao) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertTaiKhoan)) {
            // Quản lý
            ps.setString(1, "admin");
            ps.setString(2, hashAdmin);
            ps.setString(3, "Nguyễn Quản Trị");
            ps.setString(4, "Nam");
            ps.setString(5, "1990-01-15");
            ps.setString(6, "0901234567");
            ps.setString(7, "admin@cuahang.vn");
            ps.setString(8, "123 Hai Bà Trưng, Quận 1, TP.HCM");
            ps.setString(9, "QUANLY");
            ps.setString(10, "HOAT_DONG");
            ps.setString(11, now);
            ps.executeUpdate();

            // Nhân viên
            ps.setString(1, "nhanvien1");
            ps.setString(2, hashNhanVien);
            ps.setString(3, "Trần Thị Thu Hà");
            ps.setString(4, "Nữ");
            ps.setString(5, "1998-05-20");
            ps.setString(6, "0912345678");
            ps.setString(7, "thuha@cuahang.vn");
            ps.setString(8, "456 Lê Lợi, Quận 1, TP.HCM");
            ps.setString(9, "NHANVIEN");
            ps.setString(10, "HOAT_DONG");
            ps.setString(11, now);
            ps.executeUpdate();
        }

        // 2. Khách hàng mẫu
        String insertKhach = "INSERT INTO KhachHang (HoTen, SoDienThoai, Email, DiaChi, NgayTao, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertKhach)) {
            ps.setString(1, "Phạm Hoàng Nam");
            ps.setString(2, "0987654321");
            ps.setString(3, "hoangnam@gmail.com");
            ps.setString(4, "78 Nguyễn Huệ, Quận 1, TP.HCM");
            ps.setString(5, now);
            ps.setString(6, "HOAT_DONG");
            ps.executeUpdate();

            ps.setString(1, "Lê Mai Anh");
            ps.setString(2, "0978123456");
            ps.setString(3, "maianh@gmail.com");
            ps.setString(4, "89 Pasteur, Quận 3, TP.HCM");
            ps.setString(5, now);
            ps.setString(6, "HOAT_DONG");
            ps.executeUpdate();
        }

        // 3. Danh mục mẫu
        String insertDM = "INSERT INTO DanhMucSanPham (TenDanhMuc, MoTa, TrangThai) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertDM)) {
            String[][] categories = {
                {"Áo thun", "Các mẫu áo thun nam nữ cotton, phông basic", "DANG_SU_DUNG"},
                {"Áo sơ mi", "Sơ mi công sở, sơ mi họa tiết cao cấp", "DANG_SU_DUNG"},
                {"Quần jean", "Quần jean ống suông, skinny, denim", "DANG_SU_DUNG"},
                {"Quần tây", "Quần tây âu công sở nam nữ", "DANG_SU_DUNG"},
                {"Váy & Đầm", "Váy dạ hội, chân váy, đầm maxi", "DANG_SU_DUNG"},
                {"Áo khoác", "Áo khoác dù, hoodie, jacket, blazer", "DANG_SU_DUNG"}
            };
            for (String[] cat : categories) {
                ps.setString(1, cat[0]);
                ps.setString(2, cat[1]);
                ps.setString(3, cat[2]);
                ps.executeUpdate();
            }
        }

        // 4. Sản phẩm mẫu
        String insertSP = "INSERT INTO SanPham (MaDanhMuc, TenSanPham, ThuongHieu, ChatLieu, HinhAnh, MoTa, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSP, Statement.RETURN_GENERATED_KEYS)) {
            // SP 1: Áo thun Polo Classic
            ps.setInt(1, 1);
            ps.setString(2, "Áo thun Polo Classic");
            ps.setString(3, "CoolMate");
            ps.setString(4, "Cotton 100%");
            ps.setString(5, null);
            ps.setString(6, "Áo polo phom regular fit thoáng mát");
            ps.setString(7, "DANG_BAN");
            ps.executeUpdate();
            int sp1Id = 1;
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) sp1Id = rs.getInt(1); }

            // SP 2: Áo sơ mi Oxford dài tay
            ps.setInt(1, 2);
            ps.setString(2, "Áo sơ mi Oxford dài tay");
            ps.setString(3, "An Phước");
            ps.setString(4, "Cotton pha Linen");
            ps.setString(5, null);
            ps.setString(6, "Sơ mi trắng thanh lịch chuẩn công sở");
            ps.setString(7, "DANG_BAN");
            ps.executeUpdate();
            int sp2Id = 2;
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) sp2Id = rs.getInt(1); }

            // SP 3: Quần jean Slimfit Co giãn
            ps.setInt(1, 3);
            ps.setString(2, "Quần jean Slimfit Co giãn");
            ps.setString(3, "Levis");
            ps.setString(4, "Jean Denim");
            ps.setString(5, null);
            ps.setString(6, "Quần jean xanh đậm co giãn 4 chiều");
            ps.setString(7, "DANG_BAN");
            ps.executeUpdate();
            int sp3Id = 3;
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) sp3Id = rs.getInt(1); }

            // 5. Biến thể mẫu (size, màu, giá nhập, giá bán, tồn kho)
            String insertBT = "INSERT INTO BienTheSanPham (MaSanPham, KichCo, MauSac, GiaNhap, GiaBan, SoLuongTon, MucTonToiThieu, MaVach) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            String insertLS = "INSERT INTO LichSuTonKho (MaBienThe, MaTaiKhoan, ThoiGian, LoaiGiaoDich, SoLuongThayDoi, TonTruoc, TonSau, GhiChu) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            
            try (PreparedStatement psBT = conn.prepareStatement(insertBT, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psLS = conn.prepareStatement(insertLS)) {

                Object[][] variants = {
                    // SP1: Áo Polo Classic
                    {sp1Id, "M", "Trắng", 120000L, 220000L, 35, 5, "89300000101"},
                    {sp1Id, "L", "Trắng", 120000L, 220000L, 20, 5, "89300000102"},
                    {sp1Id, "M", "Đen", 120000L, 220000L, 15, 5, "89300000103"},
                    {sp1Id, "L", "Đen", 120000L, 220000L, 8, 5, "89300000104"},
                    {sp1Id, "XL", "Xanh Navy", 125000L, 230000L, 12, 5, "89300000105"},

                    // SP2: Áo sơ mi Oxford
                    {sp2Id, "39", "Trắng", 250000L, 450000L, 18, 5, "89300000201"},
                    {sp2Id, "40", "Trắng", 250000L, 450000L, 25, 5, "89300000202"},
                    {sp2Id, "41", "Xanh nhạt", 260000L, 460000L, 10, 5, "89300000203"},

                    // SP3: Quần jean Slimfit
                    {sp3Id, "29", "Xanh đậm", 280000L, 490000L, 14, 5, "89300000301"},
                    {sp3Id, "30", "Xanh đậm", 280000L, 490000L, 22, 5, "89300000302"},
                    {sp3Id, "31", "Đen", 280000L, 490000L, 3, 5, "89300000303"} // Sắp hết
                };

                for (Object[] v : variants) {
                    psBT.setInt(1, (Integer) v[0]);
                    psBT.setString(2, (String) v[1]);
                    psBT.setString(3, (String) v[2]);
                    psBT.setLong(4, (Long) v[3]);
                    psBT.setLong(5, (Long) v[4]);
                    psBT.setInt(6, (Integer) v[5]);
                    psBT.setInt(7, (Integer) v[6]);
                    psBT.setString(8, (String) v[7]);
                    psBT.executeUpdate();

                    int btId = 0;
                    try (ResultSet rsBT = psBT.getGeneratedKeys()) {
                        if (rsBT.next()) btId = rsBT.getInt(1);
                    }

                    // Ghi lịch sử nhập tồn ban đầu
                    int ton = (Integer) v[5];
                    if (ton > 0 && btId > 0) {
                        psLS.setInt(1, btId);
                        psLS.setInt(2, 1); // Admin
                        psLS.setString(3, now);
                        psLS.setString(4, "NHAP_BAN_DAU");
                        psLS.setInt(5, ton);
                        psLS.setInt(6, 0);
                        psLS.setInt(7, ton);
                        psLS.setString(8, "Khởi tạo tồn kho ban đầu hệ thống");
                        psLS.executeUpdate();
                    }
                }
            }
        }
    }
}
