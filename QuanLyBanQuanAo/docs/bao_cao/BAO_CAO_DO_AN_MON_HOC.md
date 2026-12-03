# BÁO CÁO ĐỒ ÁN MÔN HỌC
## ĐỀ TÀI: XÂY DỰNG PHẦN MỀM QUẢN LÝ CỬA HÀNG QUẦN ÁO BẰNG JAVA VÀ SQLITE

---

### THÔNG TIN CHUNG
- **Tên đồ án:** Xây dựng phần mềm quản lý cửa hàng thời trang & quần áo
- **Công nghệ nền tảng:** Java 17 • Eclipse IDE • Java Swing • SQLite JDBC
- **Thư viện tích hợp:** JFreeChart (Biểu đồ) • Apache POI (Excel) • OpenPDF (PDF Tiếng Việt)
- **Kiến trúc:** Model – DAO – Service – View (Phân lớp độc lập theo chuẩn công nghệ phần mềm)
- **Phạm vi triển khai:** 8 bảng SQLite quan hệ chuẩn, 10 nhóm chức năng, 8 danh mục báo cáo thống kê, 6 giai đoạn kiểm thử nghiệm thu.

---

### CHƯƠNG 1: TỔNG QUAN VÀ PHÂN TÍCH YÊU CẦU

#### 1.1. Đặt vấn đề và mục tiêu
Ngành bán lẻ thời trang có tính chất đặc thù: mỗi mẫu trang phục (áo, quần, váy) thường có nhiều kích cỡ (Size: S, M, L, XL, 29, 30...) và màu sắc khác nhau. Quản lý kho hàng đơn thuần theo mã sản phẩm chung sẽ dẫn đến tình trạng sai lệch tồn kho giữa các size, khách hàng muốn mua size M màu trắng nhưng chỉ còn size L màu đen.

Mục tiêu của đề tài là xây dựng một ứng dụng desktop hoàn chỉnh, trực quan, bảo mật và toàn vẹn dữ liệu nhằm:
1. Quản lý mẫu sản phẩm và các biến thể độc lập về Size, Màu sắc, Giá nhập, Giá bán, Tồn kho.
2. Bán hàng và quản lý giao dịch nhanh chóng với giỏ hàng đa biến thể, kiểm tra tồn kho tại chỗ.
3. Xuất hóa đơn bán lẻ PDF ngay sau thanh toán với font chữ tiếng Việt có dấu chuẩn đẹp mắt.
4. Quản lý nhập hàng, kiểm kê và điều chỉnh kho với nhật ký truy vết đầy đủ người thực hiện và lý do.
5. Tổng hợp báo cáo kinh doanh 8 danh mục qua 7 chế độ thời gian linh hoạt kèm biểu đồ.

#### 1.2. Phân tích người dùng và phân quyền (Role-Based Access Control)
Hệ thống thiết kế 2 nhóm người dùng chính:
- **Quản lý (`QUANLY`):** Toàn quyền kiểm soát hệ thống, quản trị nhân viên, thiết lập giá bán, nhập hàng, điều chỉnh kho, hủy hóa đơn hoàn trả hàng, xem báo cáo doanh thu và xuất báo cáo.
- **Nhân viên bán hàng (`NHANVIEN`):** Bán hàng, tạo hóa đơn, xuất hóa đơn tại chỗ, tra cứu sản phẩm và thông tin khách hàng, đổi mật khẩu cá nhân; bị chặn quyền vào các màn hình quản trị và báo cáo doanh thu.

---

### CHƯƠNG 2: THIẾT KẾ CƠ SỞ DỮ LIỆU (8 BẢNG SQLITE)

Cơ sở dữ liệu được đặt tại `data/quanlyquanao.db`. Mọi kết nối đều tự động kích hoạt `PRAGMA foreign_keys = ON;` và `PRAGMA busy_timeout = 5000;`.

1. **`TaiKhoan`**: Quản lý tài khoản đăng nhập và hồ sơ nhân viên. Mật khẩu được mã hóa băm bằng thuật toán SHA-256 kết hợp chuỗi muối (Salt) 16 byte ngẫu nhiên.
2. **`KhachHang`**: Quản lý thông tin khách hàng. Trường số điện thoại được lưu kiểu `TEXT` nhằm bảo toàn số 0 đầu và ràng buộc `UNIQUE`.
3. **`DanhMucSanPham`**: Phân loại mặt hàng thời trang (Áo thun, Sơ mi, Quần jean, Quần tây, Váy, Áo khoác). Ràng buộc không xóa vật lý khi đã có sản phẩm thuộc danh mục.
4. **`SanPham`**: Mẫu quần áo cha, lưu trữ tên sản phẩm, thương hiệu, chất liệu, đường dẫn ảnh tương đối trong thư mục `data/product_images/` và trạng thái `DANG_BAN` / `NGUNG_BAN`.
5. **`BienTheSanPham`**: Thực thể cốt lõi lưu trữ từng biến thể cụ thể theo tổ hợp `(MaSanPham, KichCo, MauSac)` duy nhất, giá nhập, giá bán, tồn kho và mức tồn tối thiểu.
6. **`HoaDon`**: Lưu trữ giao dịch bán lẻ, tổng tiền hàng, chiết khấu giảm giá, tổng thanh toán, tiền khách đưa, tiền thối lại và trạng thái `HOAN_THANH` / `DA_HUY`.
7. **`ChiTietHoaDon`**: Từng dòng hàng trong hóa đơn, lưu trữ số lượng, đơn giá, thành tiền và bản chụp lịch sử tên sản phẩm, size, màu tại thời điểm bán để bảo toàn dữ liệu đối soát.
8. **`LichSuTonKho`**: Nhật ký lưu trữ bất biến (Append-only log) ghi nhận mọi giao dịch làm biến động số lượng tồn kho: `NHAP_BAN_DAU`, `NHAP_THEM`, `BAN_HANG`, `DIEU_CHINH_TANG`, `DIEU_CHINH_GIAM`, `HOAN_KHO`.

---

### CHƯƠNG 3: KIẾN TRÚC VÀ CÁC GIẢI PHÁP KỸ THUẬT NỔI BẬT

#### 3.1. Kiến trúc phân lớp chuẩn Model – DAO – Service – View
- **Model:** 8 lớp đối tượng thuần túy biểu diễn dữ liệu thực thể.
- **DAO (Data Access Object):** 8 lớp thực hiện các câu lệnh SQL với `PreparedStatement` chống SQL Injection 100%. Hỗ trợ phương thức nhận `Connection` dùng chung để thực hiện Transaction.
- **Service:** 9 lớp thực thi toàn bộ logic nghiệp vụ, kiểm tra ràng buộc, mã hóa mật khẩu, kiểm tra phân quyền và điều phối luồng dữ liệu.
- **View:** Giao diện Swing hiện đại với `JFrame`, `JPanel`, `JTable`, `JDialog` và `Nimbus Look & Feel` tinh chỉnh font Segoe UI đồng bộ.

#### 3.2. Quản lý giao dịch an toàn (Database Transactions)
Thao tác bán hàng yêu cầu ghi đồng thời vào bảng `HoaDon`, từng dòng `ChiTietHoaDon`, trừ kho trong `BienTheSanPham` và ghi log vào `LichSuTonKho`.
Ứng dụng sử dụng cơ chế:
```java
conn.setAutoCommit(false);
try {
    // 1. Lưu hóa đơn
    // 2. Duyệt từng mặt hàng: kiểm tra tồn thực tế, lưu chi tiết, trừ kho, ghi log
    conn.commit();
} catch (Exception e) {
    conn.rollback();
    throw e;
}
```
Giải pháp này đảm bảo tính toán vẹn ACID: không bao giờ phát sinh hóa đơn mồ côi hoặc trừ kho mà không có hóa đơn.

#### 3.3. Giải pháp in ấn và xuất tài liệu UTF-8
- **Xuất Excel:** Tích hợp Apache POI tạo file `.xlsx` với định dạng màu sắc tiêu đề, căn lề tự động, định dạng số tiền VNĐ.
- **Xuất PDF:** Sử dụng thư viện OpenPDF nhúng font chữ TrueType `arial.ttf` với bảng mã `IDENTITY_H`, đảm bảo 100% hiển thị hoàn hảo dấu tiếng Việt, không bị lỗi ô vuông ký tự.

---

### CHƯƠNG 4: KẾT QUẢ KIỂM THỬ VÀ NGHIỆM THU

Hệ thống đã được kiểm thử tự động thông qua lớp `qlquanao.test.AppTestSuite` với 35 test cases độc lập:

| Nhóm kiểm thử | Số test case | Kết quả | Ghi chú |
| :--- | :---: | :---: | :--- |
| **Cơ sở dữ liệu & Ràng buộc (T01 - T15)** | 11 | **ĐẠT 100%** | Kiểm tra toàn vẹn 8 bảng, trùng SĐT, trùng username, trùng size-màu, giá bán âm. |
| **Bán hàng, Kho & Giao dịch (T16 - T30)** | 12 | **ĐẠT 100%** | Giỏ hàng rỗng, bán quá tồn, trừ kho đa biến thể, tiền thối lại, hủy hóa đơn & hoàn kho 1 lần. |
| **Báo cáo & Xuất file (T31 - T45)** | 12 | **ĐẠT 100%** | Bộ lọc 7 chế độ, loại trừ đơn hủy khỏi doanh thu, tạo file Excel .xlsx và PDF hóa đơn. |
| **TỔNG CỘNG** | **35 / 35** | **ĐẠT 100%** | **Hệ thống hoạt động ổn định, không có lỗi P0/P1.** |

---

### CHƯƠNG 5: KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

#### 5.1. Kết quả đạt được
- Đã hoàn thành 100% các yêu cầu nghiệp vụ trong tài liệu đặc tả đồ án môn học.
- Ứng dụng chạy mượt mà, giao diện thân thiện, chuẩn phân quyền Quản lý - Nhân viên.
- Toàn bộ dữ liệu được quản lý tập trung và an toàn trong SQLite cục bộ, không phát sinh lỗi khi khởi động lại ứng dụng.

#### 5.2. Hướng phát triển trong tương lai
- Kết nối máy quét mã vạch Barcode/QR Code phần cứng qua cổng USB/COM.
- Bổ sung phân hệ tích điểm thành viên khách hàng và voucher giảm giá theo chiến dịch.
- Mở rộng sang kiến trúc Client - Server đa điểm bán kết nối cơ sở dữ liệu mạng.
