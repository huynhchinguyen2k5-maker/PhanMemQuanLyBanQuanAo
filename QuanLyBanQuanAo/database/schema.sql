-- ========================================================
-- PHẦN MỀM QUẢN LÝ CỬA HÀNG QUẦN ÁO
-- CƠ SỞ DỮ LIỆU SQLITE: 8 BẢNG QUAN HỆ CHUẨN
-- ========================================================

PRAGMA foreign_keys = ON;

-- 1. Bảng TaiKhoan (Tài khoản & Nhân viên)
CREATE TABLE IF NOT EXISTS TaiKhoan (
    MaTaiKhoan INTEGER PRIMARY KEY AUTOINCREMENT,
    TenDangNhap TEXT NOT NULL UNIQUE COLLATE NOCASE,
    MatKhauHash TEXT NOT NULL,
    HoTen TEXT NOT NULL,
    GioiTinh TEXT CHECK(GioiTinh IN ('Nam', 'Nữ', 'Khác') OR GioiTinh IS NULL),
    NgaySinh TEXT,
    SoDienThoai TEXT NOT NULL UNIQUE,
    Email TEXT,
    DiaChi TEXT,
    VaiTro TEXT NOT NULL CHECK(VaiTro IN ('QUANLY', 'NHANVIEN')),
    TrangThai TEXT NOT NULL DEFAULT 'HOAT_DONG' CHECK(TrangThai IN ('HOAT_DONG', 'KHOA')),
    NgayTao TEXT NOT NULL
);

-- 2. Bảng KhachHang
CREATE TABLE IF NOT EXISTS KhachHang (
    MaKhachHang INTEGER PRIMARY KEY AUTOINCREMENT,
    HoTen TEXT NOT NULL,
    SoDienThoai TEXT NOT NULL UNIQUE,
    Email TEXT,
    DiaChi TEXT,
    NgayTao TEXT NOT NULL,
    TrangThai TEXT NOT NULL DEFAULT 'HOAT_DONG' CHECK(TrangThai IN ('HOAT_DONG', 'NGUNG_HOAT_DONG'))
);

-- 3. Bảng DanhMucSanPham
CREATE TABLE IF NOT EXISTS DanhMucSanPham (
    MaDanhMuc INTEGER PRIMARY KEY AUTOINCREMENT,
    TenDanhMuc TEXT NOT NULL UNIQUE COLLATE NOCASE,
    MoTa TEXT,
    TrangThai TEXT NOT NULL DEFAULT 'DANG_SU_DUNG' CHECK(TrangThai IN ('DANG_SU_DUNG', 'NGUNG_SU_DUNG'))
);

-- 4. Bảng SanPham (Mẫu quần áo)
CREATE TABLE IF NOT EXISTS SanPham (
    MaSanPham INTEGER PRIMARY KEY AUTOINCREMENT,
    MaDanhMuc INTEGER NOT NULL REFERENCES DanhMucSanPham(MaDanhMuc),
    TenSanPham TEXT NOT NULL,
    ThuongHieu TEXT,
    ChatLieu TEXT,
    HinhAnh TEXT,
    MoTa TEXT,
    TrangThai TEXT NOT NULL DEFAULT 'DANG_BAN' CHECK(TrangThai IN ('DANG_BAN', 'NGUNG_BAN'))
);

-- 5. Bảng BienTheSanPham (Size, màu, giá, tồn)
CREATE TABLE IF NOT EXISTS BienTheSanPham (
    MaBienThe INTEGER PRIMARY KEY AUTOINCREMENT,
    MaSanPham INTEGER NOT NULL REFERENCES SanPham(MaSanPham),
    KichCo TEXT NOT NULL,
    MauSac TEXT NOT NULL,
    GiaNhap INTEGER NOT NULL CHECK(GiaNhap >= 0),
    GiaBan INTEGER NOT NULL CHECK(GiaBan > 0),
    SoLuongTon INTEGER NOT NULL DEFAULT 0 CHECK(SoLuongTon >= 0),
    MucTonToiThieu INTEGER NOT NULL DEFAULT 5 CHECK(MucTonToiThieu >= 0),
    MaVach TEXT UNIQUE,
    CONSTRAINT uq_sanpham_size_mau UNIQUE (MaSanPham, KichCo, MauSac)
);

-- 6. Bảng HoaDon
CREATE TABLE IF NOT EXISTS HoaDon (
    MaHoaDon INTEGER PRIMARY KEY AUTOINCREMENT,
    MaTaiKhoan INTEGER NOT NULL REFERENCES TaiKhoan(MaTaiKhoan),
    MaKhachHang INTEGER REFERENCES KhachHang(MaKhachHang),
    NgayLap TEXT NOT NULL,
    TongTienHang INTEGER NOT NULL CHECK(TongTienHang >= 0),
    GiamGia INTEGER NOT NULL DEFAULT 0 CHECK(GiamGia >= 0),
    TongThanhToan INTEGER NOT NULL CHECK(TongThanhToan >= 0),
    PhuongThucThanhToan TEXT NOT NULL CHECK(PhuongThucThanhToan IN ('TIEN_MAT', 'CHUYEN_KHOAN')),
    TienKhachDua INTEGER,
    TienThoi INTEGER NOT NULL DEFAULT 0 CHECK(TienThoi >= 0),
    TrangThai TEXT NOT NULL DEFAULT 'HOAN_THANH' CHECK(TrangThai IN ('HOAN_THANH', 'DA_HUY')),
    LyDoHuy TEXT
);

-- 7. Bảng ChiTietHoaDon
CREATE TABLE IF NOT EXISTS ChiTietHoaDon (
    MaChiTiet INTEGER PRIMARY KEY AUTOINCREMENT,
    MaHoaDon INTEGER NOT NULL REFERENCES HoaDon(MaHoaDon),
    MaBienThe INTEGER NOT NULL REFERENCES BienTheSanPham(MaBienThe),
    SoLuong INTEGER NOT NULL CHECK(SoLuong > 0),
    DonGiaBan INTEGER NOT NULL CHECK(DonGiaBan > 0),
    GiamGiaDong INTEGER NOT NULL DEFAULT 0 CHECK(GiamGiaDong >= 0),
    ThanhTien INTEGER NOT NULL CHECK(ThanhTien >= 0),
    TenSanPhamLucBan TEXT NOT NULL,
    KichCoLucBan TEXT NOT NULL,
    MauSacLucBan TEXT NOT NULL,
    CONSTRAINT uq_hoadon_bienthe UNIQUE (MaHoaDon, MaBienThe)
);

-- 8. Bảng LichSuTonKho
CREATE TABLE IF NOT EXISTS LichSuTonKho (
    MaLichSu INTEGER PRIMARY KEY AUTOINCREMENT,
    MaBienThe INTEGER NOT NULL REFERENCES BienTheSanPham(MaBienThe),
    MaTaiKhoan INTEGER NOT NULL REFERENCES TaiKhoan(MaTaiKhoan),
    ThoiGian TEXT NOT NULL,
    LoaiGiaoDich TEXT NOT NULL CHECK(LoaiGiaoDich IN ('NHAP_BAN_DAU', 'NHAP_THEM', 'BAN_HANG', 'DIEU_CHINH_TANG', 'DIEU_CHINH_GIAM', 'HOAN_KHO')),
    SoLuongThayDoi INTEGER NOT NULL CHECK(SoLuongThayDoi != 0),
    TonTruoc INTEGER NOT NULL CHECK(TonTruoc >= 0),
    TonSau INTEGER NOT NULL CHECK(TonSau >= 0),
    MaHoaDon INTEGER REFERENCES HoaDon(MaHoaDon),
    GhiChu TEXT
);

-- Chỉ mục hỗ trợ truy vấn tối ưu
CREATE INDEX IF NOT EXISTS idx_bienthe_sanpham ON BienTheSanPham(MaSanPham);
CREATE INDEX IF NOT EXISTS idx_hoadon_ngay ON HoaDon(NgayLap);
CREATE INDEX IF NOT EXISTS idx_hoadon_taikhoan ON HoaDon(MaTaiKhoan);
CREATE INDEX IF NOT EXISTS idx_hoadon_khachhang ON HoaDon(MaKhachHang);
CREATE INDEX IF NOT EXISTS idx_chitiethoadon_hoadon ON ChiTietHoaDon(MaHoaDon);
CREATE INDEX IF NOT EXISTS idx_lichsutonkho_bienthe ON LichSuTonKho(MaBienThe);
CREATE INDEX IF NOT EXISTS idx_lichsutonkho_thoigian ON LichSuTonKho(ThoiGian);
