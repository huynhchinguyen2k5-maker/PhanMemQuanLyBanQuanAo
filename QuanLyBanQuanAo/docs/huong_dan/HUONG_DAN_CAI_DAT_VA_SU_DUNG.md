# HƯỚNG DẪN CÀI ĐẶT VÀ VẬN HÀNH PHẦN MỀM
## QUẢN LÝ CỬA HÀNG QUẦN ÁO

---

### PHẦN I: YÊU CẦU HỆ THỐNG VÀ CHUẨN BỊ
1. **JDK 17 trở lên:** Kiểm tra bằng lệnh `java -version`.
2. **Eclipse IDE for Java Developers:** Khuyên dùng bản từ 2022 trở lên.
3. **Thư mục dự án:** Thư mục `QuanLyBanQuanAo` chứa đầy đủ mã nguồn trong `src/`, các thư viện `.jar` trong `lib/`, cơ sở dữ liệu trong `data/`, và font chữ tiếng Việt trong `resources/fonts/`.

---

### PHẦN II: CÁC BƯỚC MỞ VÀ CHẠY TRÊN ECLIPSE
1. Khởi động **Eclipse IDE**, chọn workspace tùy ý.
2. Trên thanh menu chính, chọn **File** > **Open Projects from File System...**
3. Tại ô **Import source**, nhấn **Directory...** và điều hướng đến thư mục `QuanLyBanQuanAo`.
4. Đảm bảo ô kiểm bên cạnh dự án đã được chọn và nhấn **Finish**.
5. Kiểm tra mục **Referenced Libraries** hoặc **Java Build Path** trong Eclipse: tất cả các file jar trong thư mục `lib/` đã được liên kết thông qua cấu hình `.classpath`.
6. Mở gói `qlquanao.main`, tìm file `Main.java`.
7. Nhấn chuột phải vào `Main.java` > chọn **Run As** > **Java Application**.

---

### PHẦN III: HƯỚNG DẪN SỬ DỤNG THEO QUY TRÌNH NGHIỆP VỤ

#### 1. Đăng nhập hệ thống
- Màn hình đăng nhập xuất hiện.
- Nhập tài khoản:
  - Tài khoản Quản lý: `admin` / Mật khẩu: `Admin@123`
  - Tài khoản Nhân viên: `nhanvien1` / Mật khẩu: `123456`
- Có thể tích chọn "Hiện mật khẩu" để kiểm tra.
- Nhấn **ĐĂNG NHẬP** hoặc bấm phím **Enter**.

#### 2. Quy trình thêm mẫu quần áo và tạo biến thể Size - Màu
- Chọn menu **Sản phẩm & Biến thể** bên tay trái.
- Tại bảng trên, nhấn nút **Thêm mẫu sản phẩm**:
  - Chọn Danh mục phân loại (Áo thun, Sơ mi, Quần jean,...).
  - Điền Tên mẫu sản phẩm (Ví dụ: "Áo sơ mi lụa công sở").
  - Điền Thương hiệu, Chất liệu, Mô tả (nếu có).
  - Nhấn nút "Chọn hình..." để chọn ảnh đại diện từ máy tính (ảnh sẽ tự động sao chép an toàn vào thư mục `data/product_images/`).
  - Nhấn **Lưu mẫu sản phẩm**.
- Mẫu sản phẩm vừa tạo xuất hiện trên bảng trên; chọn dòng sản phẩm đó.
- Nhấn nút **Thêm biến thể (Size/Màu)** ở bảng dưới:
  - Chọn Size: S, M, L, XL, XXL, 28, 29, 30... hoặc gõ size mới.
  - Chọn Màu sắc: Trắng, Đen, Xanh, Đỏ...
  - Điền Giá nhập (VNĐ) và Giá bán (VNĐ).
  - Điền Mức tồn tối thiểu để hệ thống cảnh báo (mặc định 5).
  - Nhấn **Lưu biến thể**. Biến thể được tạo với số tồn kho ban đầu là 0.

#### 3. Quy trình Nhập tồn kho ban đầu và Điều chỉnh kho
- Chuyển sang menu **Nhập & Điều chỉnh kho** (dành cho Quản lý).
- Chọn biến thể sản phẩm cần nhập trong bảng.
- Nhấn nút **Nhập hàng / Điều chỉnh kho**:
  - Chọn loại thao tác: "Nhập tồn ban đầu" hoặc "Nhập thêm hàng".
  - Điền số lượng muốn nhập (Ví dụ: 30).
  - Xem số tồn kho dự kiến hiển thị tự động.
  - Điền lý do/ghi chú và nhấn **Xác nhận cập nhật**.
- Số lượng tồn được cập nhật tức thì, đồng thời hệ thống tự động lưu vào **Lịch sử tồn kho**.

#### 4. Quy trình Bán hàng và Xuất hóa đơn tại chỗ
- Chọn menu **Bán hàng**:
  - Bên trái: Lọc theo danh mục hoặc gõ tên tìm sản phẩm.
  - Nhấp chọn sản phẩm; hình ảnh và các biến thể Size/Màu sẽ hiển thị bên dưới.
  - Chọn đúng Size và Màu khách muốn mua, hệ thống hiển thị số lượng tồn thực tế.
  - Nhập số lượng và nhấn **Thêm vào giỏ hàng**. Có thể thêm nhiều sản phẩm khác nhau vào giỏ.
  - Bên phải (Giỏ hàng): Chọn Khách hàng (khách có sẵn, bấm "+ Khách mới" để lưu nhanh số điện thoại, hoặc để mặc định "Khách mua lẻ").
  - Có thể tăng giảm số lượng (+1, -1) hoặc xóa dòng trong giỏ hàng.
  - Nhập Giảm giá nếu có khuyến mãi.
  - Nhấn nút **THANH TOÁN (F9)**.
- Hộp thoại thanh toán xuất hiện:
  - Chọn hình thức: **Tiền mặt** hoặc **Chuyển khoản**.
  - Nếu Tiền mặt: Điền số tiền khách đưa, hệ thống tự tính tiền thối lại chính xác.
  - Nhấn **Xác nhận thanh toán**.
- Sau khi thanh toán thành công:
  - Hóa đơn được lưu, số lượng hàng được trừ trong kho ngay lập tức.
  - Nút **Xuất Hóa Đơn (PDF)** ngay trên màn hình Bán hàng được kích hoạt.
  - Hệ thống hiển thị hộp thoại hỏi "Bạn có muốn xuất hóa đơn ra file PDF ngay bây giờ?".
  - Nếu chọn **Có**: File hóa đơn PDF đẹp mắt, tiếng Việt có dấu chuẩn UTF-8 được tạo tại `exports/pdf/hoa_don/` và tự động mở lên.
  - Nếu chọn **Không**: Giao dịch vẫn hoàn tất, có thể xuất lại bất cứ lúc nào tại Quản lý hóa đơn.
  - Nhấn **Bán Hàng Mới** để xóa giỏ hàng và tiếp tục lượt bán tiếp theo.

#### 5. Quy trình Hủy hóa đơn (Hoàn trả kho an toàn)
- Chọn menu **Quản lý hóa đơn**.
- Tìm kiếm hoặc lọc hóa đơn theo ngày, trạng thái, hình thức thanh toán.
- Chọn một hóa đơn đang ở trạng thái `Hoàn thành`.
- Nhấn **Hủy hóa đơn (Quản lý)**:
  - Nhập bắt buộc lý do hủy (Ví dụ: "Khách trả lại toàn bộ hàng vì đổi size").
  - Nhấn OK xác nhận.
- Hệ thống đổi trạng thái hóa đơn thành `ĐÃ HỦY`, tự động cộng hoàn trả toàn bộ số lượng các mặt hàng trong hóa đơn về kho và ghi lịch sử `HOAN_KHO`.

#### 6. Quy trình Xem Báo cáo & Xuất file
- Chọn menu **Báo cáo & Thống kê**:
  - Thanh chọn thời gian trên cùng cho phép chọn linh hoạt 7 chế độ: Ngày (chọn từ ngày đến ngày), Tuần, Tháng, Quý, Năm, Tất cả, Tùy chọn.
  - Chuyển giữa 8 tab báo cáo chuyên sâu:
    1. Tổng quan kinh doanh
    2. Thống kê doanh thu
    3. Thống kê hóa đơn
    4. Sản phẩm & danh mục bán chạy
    5. Size & màu sắc ưa chuộng
    6. Tồn kho và cảnh báo
    7. Doanh thu theo nhân viên
    8. Phân tích khách hàng
  - Nhấn **Xuất Báo Cáo Excel** để lấy file `.xlsx` định dạng chuẩn.
  - Nhấn **Xuất Báo Cáo PDF** để tạo báo cáo in ấn.
