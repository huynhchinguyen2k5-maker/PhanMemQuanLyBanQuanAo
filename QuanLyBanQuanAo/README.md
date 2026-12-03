# PHẦN MỀM QUẢN LÝ CỬA HÀNG QUẦN ÁO

> **Đồ án môn học:** Xây dựng phần mềm quản lý cửa hàng thời trang & quần áo  
> **Công nghệ:** Java 17 • Eclipse IDE • Java Swing • SQLite JDBC • JFreeChart • Apache POI • OpenPDF  
> **Kiến trúc:** Model – DAO – Service – View (Chuẩn MVC phân lớp nghiệp vụ)  
> **Cơ sở dữ liệu:** SQLite (8 bảng quan hệ chuẩn) tại `data/quanlyquanao.db`

---

## 1. GIỚI THIỆU TỔNG QUAN

Ứng dụng desktop phục vụ quản lý cửa hàng bán lẻ quần áo, hỗ trợ hai vai trò **Quản lý** và **Nhân viên bán hàng**. Phần mềm xử lý giao dịch bán hàng nhanh chóng, hỗ trợ quản lý mẫu quần áo theo các biến thể độc lập (**Size, Màu sắc, Giá nhập, Giá bán, Tồn kho**), theo dõi lịch sử biến động kho, xuất hóa đơn PDF tại chỗ và báo cáo thống kê đa chiều với 7 chế độ thời gian kèm biểu đồ trực quan.

### Điểm nổi bật của dự án
- **Chuẩn 8 bảng SQLite:** Quan hệ toàn vẹn, bật `PRAGMA foreign_keys = ON;`, ràng buộc `CHECK`, `UNIQUE`, không xóa vật lý dữ liệu đã có lịch sử.
- **Quản lý biến thể Size - Màu:** Quản lý mẫu sản phẩm và các biến thể kích cỡ/màu sắc trên cùng một màn hình 2 tầng trực quan.
- **Bán hàng & Transaction an toàn:** Giao dịch bán hàng (tạo hóa đơn, lưu chi tiết kèm bản chụp giá/size/màu, trừ kho, ghi nhật ký biến động) được bọc trong một Database Transaction duy nhất, rollback tự động khi có sự cố.
- **Quy trình xuất hóa đơn:** Nút "Xuất hóa đơn (PDF)" kích hoạt ngay trên màn hình bán hàng sau khi thanh toán thành công; hỗ trợ in lại tại màn hình Quản lý hóa đơn.
- **Hủy hóa đơn hoàn kho:** Quản lý được phép hủy hóa đơn hoàn thành kèm lý do bắt buộc; tự động hoàn trả số lượng hàng về kho và ghi lịch sử `HOAN_KHO`.
- **Báo cáo 8 danh mục & 7 chế độ lọc:** Lọc theo Ngày (Từ ngày - Đến ngày), Tuần, Tháng, Quý, Năm, Tất cả, Tùy chọn; tích hợp biểu đồ JFreeChart và xuất file Excel (.xlsx), PDF tiếng Việt có dấu.

---

## 2. TÀI KHOẢN ĐĂNG NHẬP MẶC ĐỊNH

Hệ thống tự động khởi tạo 2 tài khoản mẫu khi chạy lần đầu:

| Vai trò | Tên đăng nhập | Mật khẩu | Họ và tên | Số điện thoại | Quyền hạn |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Quản lý** | `admin` | `Admin@123` | Nguyễn Quản Trị | `0901234567` | Toàn quyền hệ thống |
| **Nhân viên** | `nhanvien1` | `123456` | Trần Thị Thu Hà | `0912345678` | Bán hàng, hóa đơn, khách hàng, tra cứu sản phẩm |

*(Mật khẩu được mã hóa an toàn bằng SHA-256 kèm chuỗi Salt ngẫu nhiên, không lưu bản rõ).*

---

## 3. CẤU TRÚC THƯ MỤC DỰ ÁN

```text
QuanLyCuaHangQuanAo/
├── src/qlquanao/
│   ├── main/Main.java                           # Điểm khởi chạy chương trình (Main entry)
│   ├── config/
│   │   ├── AppConfig.java                       # Cấu hình đường dẫn, hằng số ứng dụng
│   │   ├── DatabaseConnection.java              # Quản lý kết nối JDBC SQLite & Foreign Keys
│   │   └── DatabaseInitializer.java             # Khởi tạo 8 bảng & dữ liệu mẫu tự động
│   ├── model/                                   # 8 Model tương ứng 8 bảng
│   │   ├── TaiKhoan.java, KhachHang.java, DanhMucSanPham.java, SanPham.java
│   │   ├── BienTheSanPham.java, HoaDon.java, ChiTietHoaDon.java, LichSuTonKho.java
│   ├── dao/                                     # 8 DAO truy vấn SQLite có tham số & Transaction
│   │   ├── TaiKhoanDAO.java, KhachHangDAO.java, DanhMucSanPhamDAO.java, SanPhamDAO.java
│   │   ├── BienTheSanPhamDAO.java, HoaDonDAO.java, ChiTietHoaDonDAO.java, LichSuTonKhoDAO.java
│   ├── service/                                 # 9 Service kiểm soát nghiệp vụ & phân quyền
│   │   ├── DangNhapService.java, TaiKhoanService.java, KhachHangService.java
│   │   ├── DanhMucService.java, SanPhamService.java, BanHangService.java
│   │   ├── HoaDonService.java, TonKhoService.java, ThongKeService.java
│   ├── view/
│   │   ├── frame/
│   │   │   ├── DangNhapFrame.java               # Cửa sổ đăng nhập
│   │   │   └── MainFrame.java                   # Cửa sổ chính tích hợp Header & Sidebar
│   │   ├── panel/                               # 10 Màn hình chức năng chính
│   │   │   ├── TongQuanPanel.java, BanHangPanel.java, HoaDonPanel.java, SanPhamPanel.java
│   │   │   ├── DanhMucPanel.java, KhachHangPanel.java, TonKhoPanel.java, LichSuTonKhoPanel.java
│   │   │   ├── TaiKhoanPanel.java, ThongKePanel.java
│   │   ├── dialog/                              # 9 Hộp thoại chức năng & xác nhận
│   │   │   ├── TaiKhoanDialog.java, KhachHangDialog.java, DanhMucDialog.java, SanPhamDialog.java
│   │   │   ├── BienTheDialog.java, ThanhToanDialog.java, ChiTietHoaDonDialog.java
│   │   │   ├── DieuChinhKhoDialog.java, DoiMatKhauDialog.java
│   │   └── component/                           # Giao diện dùng chung
│   │       ├── HeaderPanel.java, SidebarMenu.java, ThongKeCard.java, DateRangePicker.java, ChartPanelFactory.java
│   ├── util/                                    # Tiện ích chung
│   │   ├── ValidationUtil.java, DateUtil.java, MoneyUtil.java, PasswordUtil.java
│   │   ├── FileUtil.java, ImageUtil.java, MessageUtil.java
│   ├── export/                                  # Bộ xuất tài liệu định dạng
│   │   ├── ExcelExporter.java                   # Xuất file Excel .xlsx chuẩn Apache POI
│   │   └── PdfExporter.java                     # Xuất file Hóa đơn & Báo cáo PDF tiếng Việt UTF-8
│   └── test/
│       └── AppTestSuite.java                    # Bộ kiểm thử tự động toàn diện (35 test cases)
├── lib/                                         # Toàn bộ thư viện JAR phụ thuộc
│   ├── sqlite-jdbc-3.45.2.0.jar
│   ├── slf4j-api-2.0.12.jar & slf4j-simple-2.0.12.jar
│   ├── jfreechart-1.5.4.jar
│   ├── openpdf-1.3.39.jar
│   ├── poi-5.2.5.jar, poi-ooxml-5.2.5.jar, xmlbeans-5.2.0.jar
│   └── log4j-api-2.23.0.jar, log4j-core-2.23.0.jar, commons-compress-1.26.0.jar...
├── data/
│   ├── quanlyquanao.db                          # Cơ sở dữ liệu SQLite
│   └── product_images/                          # Thư mục lưu ảnh sản phẩm tải lên
├── exports/
│   ├── excel/                                   # File Excel theo từng chức năng (nhan_vien, khach_hang,...)
│   └── pdf/                                     # File PDF hóa đơn (hoa_don/) và báo cáo (bao_cao/)
├── database/                                    # Kịch bản SQL tham khảo
│   ├── schema.sql                               # Cấu trúc 8 bảng và chỉ mục
│   └── sample_data.sql                          # Dữ liệu mẫu ban đầu
├── resources/fonts/                             # Font chữ Arial hỗ trợ Unicode tiếng Việt cho PDF
├── docs/                                        # Báo cáo, sơ đồ và hướng dẫn sử dụng
└── README.md
```

---

## 4. HƯỚNG DẪN CÀI ĐẶT VÀ CHẠY DỰ ÁN

### Yêu cầu môi trường
- **Hệ điều hành:** Windows 10 / 11 (hoặc macOS, Linux).
- **Java Development Kit (JDK):** JDK 17 trở lên.
- **IDE:** Eclipse IDE for Java Developers (hoặc IntelliJ IDEA, VS Code).

### Cách 1: Chạy trực tiếp từ Eclipse IDE
1. Mở Eclipse IDE, chọn menu **File** -> **Open Projects from File System...**
2. Nhấn **Directory...**, duyệt đến thư mục `QuanLyBanQuanAo` và nhấn **Finish**.
3. Eclipse sẽ tự động nhận diện cấu trúc dự án từ file `.project` và cấu hình thư viện từ `.classpath`.
4. Mở file `src/qlquanao/main/Main.java`.
5. Nhấp chuột phải -> chọn **Run As** -> **Java Application**.

### Cách 2: Chạy kiểm thử tự động từ Command Line / PowerShell
Dự án đã tích hợp sẵn kịch bản chạy test suite và chạy ứng dụng:
```powershell
# Di chuyển vào thư mục dự án
cd e:\BaoCao_DoAn\QuanLyBanQuanAo

# Biên dịch toàn bộ mã nguồn
$jars = (Get-ChildItem lib\*.jar | ForEach-Object { $_.FullName }) -join ";"
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -cp "$jars" -d bin $sources

# Chạy bộ kiểm thử tự động (AppTestSuite)
$cp = "bin;$jars"
java -Dfile.encoding=UTF-8 -cp "$cp" qlquanao.test.AppTestSuite

# Chạy ứng dụng giao diện chính (Main)
java -Dfile.encoding=UTF-8 -cp "$cp" qlquanao.main.Main
```

---

## 5. MÔ TẢ 8 BẢNG DỮ LIỆU SQLITE

1. **`TaiKhoan`**: Quản lý tài khoản đăng nhập và thông tin nhân viên (`MaTaiKhoan`, `TenDangNhap`, `MatKhauHash`, `HoTen`, `GioiTinh`, `NgaySinh`, `SoDienThoai`, `Email`, `DiaChi`, `VaiTro`, `TrangThai`, `NgayTao`).
2. **`KhachHang`**: Quản lý khách hàng mua sắm (`MaKhachHang`, `HoTen`, `SoDienThoai`, `Email`, `DiaChi`, `NgayTao`, `TrangThai`). Hỗ trợ khách mua lẻ (không bắt buộc có mã).
3. **`DanhMucSanPham`**: Phân loại thời trang (`MaDanhMuc`, `TenDanhMuc`, `MoTa`, `TrangThai`).
4. **`SanPham`**: Mẫu quần áo cha (`MaSanPham`, `MaDanhMuc`, `TenSanPham`, `ThuongHieu`, `ChatLieu`, `HinhAnh`, `MoTa`, `TrangThai`).
5. **`BienTheSanPham`**: Biến thể chi tiết theo Size, Màu, Giá và Tồn kho (`MaBienThe`, `MaSanPham`, `KichCo`, `MauSac`, `GiaNhap`, `GiaBan`, `SoLuongTon`, `MucTonToiThieu`, `MaVach`).
6. **`HoaDon`**: Giao dịch bán lẻ (`MaHoaDon`, `MaTaiKhoan`, `MaKhachHang`, `NgayLap`, `TongTienHang`, `GiamGia`, `TongThanhToan`, `PhuongThucThanhToan`, `TienKhachDua`, `TienThoi`, `TrangThai`, `LyDoHuy`).
7. **`ChiTietHoaDon`**: Dòng hàng trong hóa đơn (`MaChiTiet`, `MaHoaDon`, `MaBienThe`, `SoLuong`, `DonGiaBan`, `GiamGiaDong`, `ThanhTien`, `TenSanPhamLucBan`, `KichCoLucBan`, `MauSacLucBan`).
8. **`LichSuTonKho`**: Nhật ký truy vết mọi biến động kho (`MaLichSu`, `MaBienThe`, `MaTaiKhoan`, `ThoiGian`, `LoaiGiaoDich`, `SoLuongThayDoi`, `TonTruoc`, `TonSau`, `MaHoaDon`, `GhiChu`).

---

## 6. DANH MỤC 10 CHỨC NĂNG VÀ PHÂN QUYỀN

| Nhóm chức năng | Mô tả chi tiết | Quản lý | Nhân viên |
| :--- | :--- | :---: | :---: |
| **1. Đăng nhập & Xác thực** | Xác thực tài khoản, kiểm tra trạng thái hoạt động, đổi mật khẩu cá nhân, đăng xuất an toàn. | Có | Có |
| **2. Quản lý Nhân viên** | Danh sách nhân viên, thêm, sửa thông tin, khóa/mở khóa (ngăn khóa quản lý cuối), đặt lại mật khẩu, xuất Excel. | Toàn quyền | Xem cá nhân |
| **3. Quản lý Khách hàng** | Danh sách khách hàng, thêm nhanh khách khi bán, xem lịch sử mua sắm từ hóa đơn, xuất Excel. | Có | Có |
| **4. Danh mục sản phẩm** | Phân loại Áo thun, Sơ mi, Quần jean... Thêm, sửa, ngừng sử dụng, xuất Excel. | Toàn quyền | Chỉ xem |
| **5. Sản phẩm & Biến thể** | Quản lý trên cùng 1 màn hình: Mẫu quần áo bên trên, Biến thể Size/Màu bên dưới; ảnh đại diện, xuất Excel. | Toàn quyền | Chỉ tra cứu |
| **6. Bán hàng & Xuất HĐ** | Chọn SP & Size/Màu, kiểm tra tồn, giỏ hàng, tính tiền, thanh toán tiền mặt/chuyển khoản, xuất PDF ngay sau thanh toán. | Có | Có |
| **7. Quản lý Hóa đơn** | Tra cứu hóa đơn theo ngày/trạng thái/hình thức; xem chi tiết; in lại PDF; Hủy hóa đơn hoàn kho (Quản lý). | Toàn quyền | Xem & Xuất |
| **8. Nhập & Điều chỉnh kho** | Nhập tồn ban đầu, nhập thêm hàng, điều chỉnh tăng/giảm kiểm kê kèm lý do bắt buộc; cập nhật tức thì. | Toàn quyền | Không |
| **9. Lịch sử tồn kho** | Nhật ký chỉ xem, lọc theo khoảng ngày, lọc loại giao dịch (Nhập, Bán, Hoàn kho,...), xuất Excel đối soát. | Toàn quyền | Không |
| **10. Báo cáo & Thống kê** | 8 danh mục báo cáo, 7 chế độ lọc thời gian, biểu đồ JFreeChart trực quan, xuất Excel và PDF. | Toàn quyền | Không |

---

## 7. BỘ KIỂM THỬ TỰ ĐỘNG (TEST SUITE)

Dự án đi kèm bộ test case toàn diện `qlquanao.test.AppTestSuite` kiểm tra tất cả 35 kịch bản quy chuẩn:
- **T01 - T15:** Ràng buộc dữ liệu, độ dài tên, định dạng số điện thoại, trùng tên đăng nhập, trùng biến thể size-màu, giá bán nguyên dương.
- **T16 - T30:** Bán hàng giỏ rỗng, bán vượt tồn kho, trừ kho biến thể độc lập, thanh toán tiền mặt/chuyển khoản, hủy hóa đơn hoàn kho đúng 1 lần, ngăn hủy lần 2.
- **T31 - T45:** Lọc khoảng thời gian, loại trừ hóa đơn hủy khỏi doanh thu, kiểm tra 8 danh mục báo cáo, xuất file Excel `.xlsx` và PDF hóa đơn tiếng Việt.
