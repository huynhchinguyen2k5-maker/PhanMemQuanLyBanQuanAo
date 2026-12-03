-- ========================================================
-- PHẦN MỀM QUẢN LÝ CỬA HÀNG QUẦN ÁO
-- DỮ LIỆU MẪU BAN ĐẦU (SAMPLE DATA)
-- Mật khẩu mặc định của admin: Admin@123
-- Mật khẩu mặc định của nhanvien1: 123456
-- ========================================================

PRAGMA foreign_keys = ON;

-- 1. Tài khoản & Nhân viên
INSERT OR IGNORE INTO TaiKhoan (MaTaiKhoan, TenDangNhap, MatKhauHash, HoTen, GioiTinh, NgaySinh, SoDienThoai, Email, DiaChi, VaiTro, TrangThai, NgayTao)
VALUES 
(1, 'admin', 'E+Xk3lC4Z1y5A9oP+wD6qw==:9b6574f26b5e0a6d0b3014a682da08ec3b2cbdb879bf68fc5b16e86422f28122', 'Nguyễn Quản Trị', 'Nam', '1990-01-15', '0901234567', 'admin@cuahang.vn', '123 Hai Bà Trưng, Quận 1, TP.HCM', 'QUANLY', 'HOAT_DONG', '2026-11-20 08:00:00'),
(2, 'nhanvien1', 'P+Zl4mD5A2z6B0pQ+xE7rw==:413dc50e7b41e8f0003fb7b0efc35418b7fb184e9c704172f3d53ef008e312e0', 'Trần Thị Thu Hà', 'Nữ', '1998-05-20', '0912345678', 'thuha@cuahang.vn', '456 Lê Lợi, Quận 1, TP.HCM', 'NHANVIEN', 'HOAT_DONG', '2026-11-20 08:00:00');

-- 2. Khách hàng
INSERT OR IGNORE INTO KhachHang (MaKhachHang, HoTen, SoDienThoai, Email, DiaChi, NgayTao, TrangThai)
VALUES
(1, 'Phạm Hoàng Nam', '0987654321', 'hoangnam@gmail.com', '78 Nguyễn Huệ, Quận 1, TP.HCM', '2026-11-20 08:30:00', 'HOAT_DONG'),
(2, 'Lê Mai Anh', '0978123456', 'maianh@gmail.com', '89 Pasteur, Quận 3, TP.HCM', '2026-11-20 08:45:00', 'HOAT_DONG');

-- 3. Danh mục sản phẩm
INSERT OR IGNORE INTO DanhMucSanPham (MaDanhMuc, TenDanhMuc, MoTa, TrangThai)
VALUES
(1, 'Áo thun', 'Các mẫu áo thun nam nữ cotton, phông basic', 'DANG_SU_DUNG'),
(2, 'Áo sơ mi', 'Sơ mi công sở, sơ mi họa tiết cao cấp', 'DANG_SU_DUNG'),
(3, 'Quần jean', 'Quần jean ống suông, skinny, denim', 'DANG_SU_DUNG'),
(4, 'Quần tây', 'Quần tây âu công sở nam nữ', 'DANG_SU_DUNG'),
(5, 'Váy & Đầm', 'Váy dạ hội, chân váy, đầm maxi', 'DANG_SU_DUNG'),
(6, 'Áo khoác', 'Áo khoác dù, hoodie, jacket, blazer', 'DANG_SU_DUNG');

-- 4. Sản phẩm (Mẫu quần áo)
INSERT OR IGNORE INTO SanPham (MaSanPham, MaDanhMuc, TenSanPham, ThuongHieu, ChatLieu, HinhAnh, MoTa, TrangThai)
VALUES
(1, 1, 'Áo thun Polo Classic', 'CoolMate', 'Cotton 100%', NULL, 'Áo polo phom regular fit thoáng mát', 'DANG_BAN'),
(2, 2, 'Áo sơ mi Oxford dài tay', 'An Phước', 'Cotton pha Linen', NULL, 'Sơ mi trắng thanh lịch chuẩn công sở', 'DANG_BAN'),
(3, 3, 'Quần jean Slimfit Co giãn', 'Levis', 'Jean Denim', NULL, 'Quần jean xanh đậm co giãn 4 chiều', 'DANG_BAN');

-- 5. Biến thể sản phẩm (Size, Màu, Giá, Tồn)
INSERT OR IGNORE INTO BienTheSanPham (MaBienThe, MaSanPham, KichCo, MauSac, GiaNhap, GiaBan, SoLuongTon, MucTonToiThieu, MaVach)
VALUES
(1, 1, 'M', 'Trắng', 120000, 220000, 35, 5, '89300000101'),
(2, 1, 'L', 'Trắng', 120000, 220000, 20, 5, '89300000102'),
(3, 1, 'M', 'Đen', 120000, 220000, 15, 5, '89300000103'),
(4, 1, 'L', 'Đen', 120000, 220000, 8, 5, '89300000104'),
(5, 1, 'XL', 'Xanh Navy', 125000, 230000, 12, 5, '89300000105'),
(6, 2, '39', 'Trắng', 250000, 450000, 18, 5, '89300000201'),
(7, 2, '40', 'Trắng', 250000, 450000, 25, 5, '89300000202'),
(8, 2, '41', 'Xanh nhạt', 260000, 460000, 10, 5, '89300000203'),
(9, 3, '29', 'Xanh đậm', 280000, 490000, 14, 5, '89300000301'),
(10, 3, '30', 'Xanh đậm', 280000, 490000, 22, 5, '89300000302'),
(11, 3, '31', 'Đen', 280000, 490000, 3, 5, '89300000303');

-- 6. Lịch sử tồn kho ban đầu
INSERT OR IGNORE INTO LichSuTonKho (MaLichSu, MaBienThe, MaTaiKhoan, ThoiGian, LoaiGiaoDich, SoLuongThayDoi, TonTruoc, TonSau, MaHoaDon, GhiChu)
VALUES
(1, 1, 1, '2026-11-20 08:15:00', 'NHAP_BAN_DAU', 35, 0, 35, NULL, 'Khởi tạo tồn kho ban đầu hệ thống'),
(2, 2, 1, '2026-11-20 08:15:00', 'NHAP_BAN_DAU', 20, 0, 20, NULL, 'Khởi tạo tồn kho ban đầu hệ thống'),
(3, 3, 1, '2026-11-20 08:15:00', 'NHAP_BAN_DAU', 15, 0, 15, NULL, 'Khởi tạo tồn kho ban đầu hệ thống');
