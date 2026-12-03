# SƠ ĐỒ KIẾN TRÚC VÀ CƠ SỞ DỮ LIỆU
## PHẦN MỀM QUẢN LÝ CỬA HÀNG QUẦN ÁO

---

### 1. SƠ ĐỒ THỰC THỂ MỐI QUAN HỆ (ERD - 8 BẢNG SQLITE)

```mermaid
erDiagram
    TaiKhoan ||--o{ HoaDon : "lập"
    TaiKhoan ||--o{ LichSuTonKho : "thực hiện"
    KhachHang ||--o{ HoaDon : "mua"
    DanhMucSanPham ||--o{ SanPham : "phân loại"
    SanPham ||--o{ BienTheSanPham : "có"
    HoaDon ||--|{ ChiTietHoaDon : "chứa"
    BienTheSanPham ||--o{ ChiTietHoaDon : "được bán trong"
    BienTheSanPham ||--o{ LichSuTonKho : "biến động trong"
    HoaDon ||--o{ LichSuTonKho : "phát sinh từ"

    TaiKhoan {
        int MaTaiKhoan PK
        string TenDangNhap UK
        string MatKhauHash
        string HoTen
        string GioiTinh
        string NgaySinh
        string SoDienThoai UK
        string Email
        string DiaChi
        string VaiTro
        string TrangThai
        string NgayTao
    }

    KhachHang {
        int MaKhachHang PK
        string HoTen
        string SoDienThoai UK
        string Email
        string DiaChi
        string NgayTao
        string TrangThai
    }

    DanhMucSanPham {
        int MaDanhMuc PK
        string TenDanhMuc UK
        string MoTa
        string TrangThai
    }

    SanPham {
        int MaSanPham PK
        int MaDanhMuc FK
        string TenSanPham
        string ThuongHieu
        string ChatLieu
        string HinhAnh
        string MoTa
        string TrangThai
    }

    BienTheSanPham {
        int MaBienThe PK
        int MaSanPham FK
        string KichCo
        string MauSac
        long GiaNhap
        long GiaBan
        int SoLuongTon
        int MucTonToiThieu
        string MaVach UK
    }

    HoaDon {
        int MaHoaDon PK
        int MaTaiKhoan FK
        int MaKhachHang FK
        string NgayLap
        long TongTienHang
        long GiamGia
        long TongThanhToan
        string PhuongThucThanhToan
        long TienKhachDua
        long TienThoi
        string TrangThai
        string LyDoHuy
    }

    ChiTietHoaDon {
        int MaChiTiet PK
        int MaHoaDon FK
        int MaBienThe FK
        int SoLuong
        long DonGiaBan
        long GiamGiaDong
        long ThanhTien
        string TenSanPhamLucBan
        string KichCoLucBan
        string MauSacLucBan
    }

    LichSuTonKho {
        int MaLichSu PK
        int MaBienThe FK
        int MaTaiKhoan FK
        string ThoiGian
        string LoaiGiaoDich
        int SoLuongThayDoi
        int TonTruoc
        int TonSau
        int MaHoaDon FK
        string GhiChu
    }
```

---

### 2. SƠ ĐỒ KIẾN TRÚC PHẦN MỀM (MODEL - DAO - SERVICE - VIEW)

```mermaid
flowchart TD
    subgraph UI ["Tầng Giao Diện (View & Controller)"]
        Frame["JFrame (DangNhapFrame, MainFrame)"]
        Panel["JPanels (10 Màn hình nghiệp vụ)"]
        Dialog["JDialogs (Thêm/Sửa/Thanh toán/Chi tiết)"]
        Comp["Components (DateRangePicker, SidebarMenu, Charts)"]
    end

    subgraph ServiceLayer ["Tầng Nghiệp Vụ (Service)"]
        AuthSvc["DangNhapService & TaiKhoanService"]
        SaleSvc["BanHangService & HoaDonService"]
        ProdSvc["SanPhamService & DanhMucService"]
        StockSvc["TonKhoService"]
        StatSvc["ThongKeService"]
    end

    subgraph DAOLayer ["Tầng Truy Xuất Dữ Liệu (DAO)"]
        DAOs["8 Lớp DAO (PreparedStatement, SQL Parameterized)"]
        Conn["DatabaseConnection (SQLite JDBC, Foreign Keys = ON)"]
    end

    subgraph Storage ["Tầng Lưu Trữ & Tệp"]
        DB[("data/quanlyquanao.db (SQLite)")]
        Imgs["data/product_images/ (Hình ảnh sản phẩm)"]
        Exports["exports/ (excel/ & pdf/)"]
    end

    UI --> ServiceLayer
    ServiceLayer --> DAOLayer
    DAOLayer --> Conn
    Conn --> DB
    ServiceLayer --> Storage
```

---

### 3. QUY TRÌNH GIAO DỊCH BÁN HÀNG VÀ TRỪ KHO (TRANSACTION ATOMIC)

```mermaid
sequenceDiagram
    autonumber
    actor NV as Nhân viên bán hàng
    participant UI as BanHangPanel
    participant Dlg as ThanhToanDialog
    participant Svc as BanHangService
    participant DB as SQLite Transaction

    NV->>UI: Thêm sản phẩm & biến thể vào giỏ hàng
    NV->>UI: Chọn khách hàng, nhập giảm giá
    NV->>UI: Nhấn THANH TOÁN (F9)
    UI->>Dlg: Hiển thị hộp thoại thanh toán (Tiền mặt / Chuyển khoản)
    NV->>Dlg: Nhập tiền khách đưa / Xác nhận chuyển khoản
    Dlg-->>UI: Xác nhận thanh toán
    UI->>Svc: checkout(HoaDon, List<ChiTietHoaDon>)
    
    activate Svc
    Svc->>DB: BEGIN TRANSACTION
    Svc->>DB: INSERT INTO HoaDon
    loop Mỗi mặt hàng trong giỏ
        Svc->>DB: Kiểm tra số lượng tồn hiện tại của biến thể
        alt Không đủ tồn
            Svc->>DB: ROLLBACK TRANSACTION
            Svc-->>UI: Báo lỗi hết hàng & hủy giao dịch
        else Đủ tồn
            Svc->>DB: INSERT INTO ChiTietHoaDon (kèm chụp giá/size/màu)
            Svc->>DB: UPDATE BienTheSanPham SET SoLuongTon = SoLuongTon - SL
            Svc->>DB: INSERT INTO LichSuTonKho (LoaiGiaoDich='BAN_HANG', SoLuongThayDoi = -SL)
        end
    end
    Svc->>DB: COMMIT TRANSACTION
    Svc-->>UI: Trả về HoaDon đã hoàn thành
    deactivate Svc

    UI->>UI: Kích hoạt nút "Xuất Hóa Đơn (PDF)"
    UI->>NV: Thông báo thành công & gợi ý in hóa đơn
```

---

### 4. QUY TRÌNH HỦY HÓA ĐƠN VÀ HOÀN TRẢ KHO AN TOÀN

```mermaid
stateDiagram-v2
    [*] --> HOAN_THANH : Bán hàng thành công
    HOAN_THANH --> DA_HUY : Quản lý xác nhận hủy & nhập lý do
    state DA_HUY {
        [*] --> CapNhatTrangThai
        CapNhatTrangThai --> CongLaiTonKho
        CongLaiTonKho --> GhiLichSuHoanKho
        GhiLichSuHoanKho --> [*]
    }
    DA_HUY --> DaKhoa : Không cho phép hủy lần 2 hoặc sửa đổi
```
