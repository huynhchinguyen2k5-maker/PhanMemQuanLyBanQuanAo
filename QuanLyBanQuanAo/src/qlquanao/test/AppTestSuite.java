package qlquanao.test;

import java.io.File;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import qlquanao.config.AppConfig;
import qlquanao.config.DatabaseConnection;
import qlquanao.config.DatabaseInitializer;
import qlquanao.export.ExcelExporter;
import qlquanao.export.PdfExporter;
import qlquanao.model.BienTheSanPham;
import qlquanao.model.ChiTietHoaDon;
import qlquanao.model.DanhMucSanPham;
import qlquanao.model.HoaDon;
import qlquanao.model.KhachHang;
import qlquanao.model.SanPham;
import qlquanao.model.TaiKhoan;
import qlquanao.service.BanHangService;
import qlquanao.service.DangNhapService;
import qlquanao.service.DanhMucService;
import qlquanao.service.HoaDonService;
import qlquanao.service.KhachHangService;
import qlquanao.service.SanPhamService;
import qlquanao.service.TaiKhoanService;
import qlquanao.service.ThongKeService;
import qlquanao.service.ThongKeService.DateRange;
import qlquanao.service.TonKhoService;
import qlquanao.util.PasswordUtil;

public class AppTestSuite {
    private static int testsPassed = 0;
    private static int testsFailed = 0;

    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            System.out.println("  [PASS] " + testName);
            testsPassed++;
        } else {
            System.err.println("  [FAIL] " + testName);
            testsFailed++;
        }
    }

    private static void assertThrows(String testName, Class<? extends Throwable> expectedType, Runnable task) {
        try {
            task.run();
            System.err.println("  [FAIL] " + testName + " - Không ném ngoại lệ như mong đợi");
            testsFailed++;
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                System.out.println("  [PASS] " + testName + " (Ngoại lệ: " + t.getMessage() + ")");
                testsPassed++;
            } else {
                System.err.println("  [FAIL] " + testName + " - Sai kiểu ngoại lệ: " + t.getClass().getName());
                testsFailed++;
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println("BẮT ĐẦU CHẠY KIỂM THỬ TOÀN DIỆN HỆ THỐNG (TEST SUITE)");
        System.out.println("========================================================");

        AppConfig.initDirectories();
        DatabaseInitializer.initialize();

        testDatabaseTables();
        testAccountAndAuth();
        testCustomerModule();
        testCategoryAndProductModule();
        testInventoryModule();
        testSalesAndInvoiceTransaction();
        testInvoiceCancellation();
        testReportsAndAnalytics();
        testExportExcelAndPdf();

        System.out.println("\n========================================================");
        System.out.println("KẾT QUẢ KIỂM THỬ:");
        System.out.println("  Tổng số bài test đạt: " + testsPassed);
        System.out.println("  Tổng số bài test lỗi: " + testsFailed);
        System.out.println("========================================================");

        if (testsFailed > 0) {
            System.exit(1);
        } else {
            System.out.println("TẤT CẢ TEST CASES ĐÃ VƯỢT QUA XUẤT SẮC 100%!");
            System.exit(0);
        }
    }

    // 1. Kiểm tra 8 bảng CSDL
    private static void testDatabaseTables() {
        System.out.println("\n--- [GIAI ĐOẠN 2] KIỂM TRA 8 BẢNG SQLITE ---");
        List<String> requiredTables = Arrays.asList(
            "TaiKhoan", "KhachHang", "DanhMucSanPham", "SanPham",
            "BienTheSanPham", "HoaDon", "ChiTietHoaDon", "LichSuTonKho"
        );
        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            for (String tbl : requiredTables) {
                try (ResultSet rs = meta.getTables(null, null, tbl, new String[]{"TABLE"})) {
                    assertTrue("Bảng " + tbl + " tồn tại trong CSDL", rs.next());
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi kiểm tra bảng: " + e.getMessage());
            testsFailed++;
        }
    }

    // 2. Tài khoản và Xác thực
    private static void testAccountAndAuth() {
        System.out.println("\n--- [GIAI ĐOẠN 3] KIỂM THỬ TÀI KHOẢN VÀ XÁC THỰC ---");
        DangNhapService dangNhap = new DangNhapService();
        TaiKhoanService tkService = new TaiKhoanService();

        // T01: Bỏ trống họ tên
        assertThrows("T01: Họ tên rỗng bị từ chối", IllegalArgumentException.class, () -> {
            try {
                TaiKhoan tk = new TaiKhoan(0, "user_test1", "123", "", "Nam", "2000-01-01", "0900000001", null, null, "NHANVIEN", "HOAT_DONG", null);
                tkService.createAccount(tk, "123456");
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                throw new RuntimeException(e);
            }
        });

        // T03: Số điện thoại không đủ 10 chữ số
        assertThrows("T03: Số điện thoại sai định dạng bị từ chối", IllegalArgumentException.class, () -> {
            try {
                TaiKhoan tk = new TaiKhoan(0, "user_test2", "123", "Nguyễn Văn A", "Nam", "2000-01-01", "12345", null, null, "NHANVIEN", "HOAT_DONG", null);
                tkService.createAccount(tk, "123456");
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                throw new RuntimeException(e);
            }
        });

        // T04: Trùng tên đăng nhập
        assertThrows("T04: Trùng tên đăng nhập bị từ chối", IllegalArgumentException.class, () -> {
            try {
                TaiKhoan tk = new TaiKhoan(0, "admin", "123", "Người Quản Lý Mới", "Nam", "2000-01-01", "0933333333", null, null, "NHANVIEN", "HOAT_DONG", null);
                tkService.createAccount(tk, "123456");
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                throw new RuntimeException(e);
            }
        });

        // Đăng nhập hợp lệ và không hợp lệ
        try {
            TaiKhoan loggedIn = dangNhap.login("admin", "Admin@123");
            assertTrue("Đăng nhập tài khoản admin thành công", loggedIn != null && loggedIn.isQuanLy());
        } catch (Exception e) {
            assertTrue("Đăng nhập admin thất bại: " + e.getMessage(), false);
        }

        assertThrows("Đăng nhập sai mật khẩu bị từ chối", IllegalArgumentException.class, () -> {
            try {
                dangNhap.login("admin", "WrongPassword");
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                throw new RuntimeException(e);
            }
        });
    }

    // 3. Khách hàng
    private static void testCustomerModule() {
        System.out.println("\n--- [GIAI ĐOẠN 3] KIỂM THỬ KHÁCH HÀNG ---");
        KhachHangService khService = new KhachHangService();

        // T05: Trùng số điện thoại khách hàng
        assertThrows("T05: Trùng số điện thoại khách hàng bị từ chối", IllegalArgumentException.class, () -> {
            try {
                KhachHang kh = new KhachHang(0, "Khách Hàng Mới", "0987654321", null, null, null, "HOAT_DONG");
                khService.createCustomer(kh);
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                throw new RuntimeException(e);
            }
        });

        // Tạo khách hàng hợp lệ
        try {
            String testPhone = "094" + (int)(Math.random() * 8999999 + 1000000);
            KhachHang kh = new KhachHang(0, "Vũ Đức Đam", testPhone, "dam@gmail.com", "Hà Nội", null, "HOAT_DONG");
            int id = khService.createCustomer(kh);
            assertTrue("Tạo khách hàng mới thành công với ID=" + id, id > 0);
        } catch (Exception e) {
            assertTrue("Lỗi tạo khách hàng: " + e.getMessage(), false);
        }
    }

    // 4. Danh mục và Sản phẩm/Biến thể
    private static void testCategoryAndProductModule() {
        System.out.println("\n--- [GIAI ĐOẠN 3] KIỂM THỬ DANH MỤC VÀ SẢN PHẨM ---");
        DanhMucService dmService = new DanhMucService();
        SanPhamService spService = new SanPhamService();

        // T08: Trùng tổ hợp Size - Màu cho cùng sản phẩm
        assertThrows("T08: Trùng biến thể cùng sản phẩm - size - màu bị từ chối", IllegalArgumentException.class, () -> {
            try {
                // Áo Polo Classic (ID 1) đã có size M màu Trắng
                BienTheSanPham bt = new BienTheSanPham(0, 1, "M", "Trắng", 100000L, 200000L, 0, 5, null);
                spService.createVariant(bt);
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                throw new RuntimeException(e);
            }
        });

        // T06: Giá bán âm hoặc bằng 0
        assertThrows("T06: Giá bán bằng 0 hoặc âm bị từ chối", IllegalArgumentException.class, () -> {
            try {
                BienTheSanPham bt = new BienTheSanPham(0, 1, "XXXL", "Tím", 100000L, 0L, 0, 5, null);
                spService.createVariant(bt);
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                throw new RuntimeException(e);
            }
        });
    }

    // 5. Kho và Điều chỉnh tồn
    private static void testInventoryModule() {
        System.out.println("\n--- [GIAI ĐOẠN 3] KIỂM THỬ TỒN KHO & ĐIỀU CHỈNH ---");
        TonKhoService tonKhoService = new TonKhoService();
        SanPhamService spService = new SanPhamService();

        try {
            BienTheSanPham bt = spService.getVariantById(1);
            int tonBanDau = bt.getSoLuongTon();

            // T28: Nhập thêm kho thành công
            tonKhoService.importAdditionalStock(1, 10, 1, "Test nhập thêm hàng");
            BienTheSanPham btSauNhap = spService.getVariantById(1);
            assertTrue("T28: Tồn kho tăng chính xác sau nhập thêm", btSauNhap.getSoLuongTon() == tonBanDau + 10);

            // T27: Điều chỉnh giảm vượt tồn bị từ chối
            assertThrows("T27: Điều chỉnh giảm vượt quá số lượng tồn bị từ chối", IllegalStateException.class, () -> {
                try {
                    tonKhoService.adjustStock(1, btSauNhap.getSoLuongTon() + 100, false, 1, "Thử giảm quá tồn");
                } catch (Exception e) {
                    if (e instanceof RuntimeException) throw (RuntimeException) e;
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception e) {
            assertTrue("Lỗi kiểm thử kho: " + e.getMessage(), false);
        }
    }

    // 6. Bán hàng và Giao dịch thanh toán
    private static void testSalesAndInvoiceTransaction() {
        System.out.println("\n--- [GIAI ĐOẠN 4] KIỂM THỬ BÁN HÀNG & TRANSACTION ---");
        BanHangService banHang = new BanHangService();
        SanPhamService spService = new SanPhamService();

        // T16: Thanh toán với giỏ hàng rỗng bị từ chối
        assertThrows("T16: Thanh toán giỏ rỗng bị từ chối", IllegalArgumentException.class, () -> {
            try {
                HoaDon hd = new HoaDon();
                hd.setMaTaiKhoan(1);
                hd.setPhuongThucThanhToan("TIEN_MAT");
                banHang.checkout(hd, new ArrayList<>());
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                throw new RuntimeException(e);
            }
        });

        // T17: Bán vượt quá số lượng tồn bị từ chối
        assertThrows("T17: Bán vượt quá số lượng tồn bị từ chối", Exception.class, () -> {
            try {
                BienTheSanPham bt = spService.getVariantById(1);
                List<ChiTietHoaDon> cart = new ArrayList<>();
                ChiTietHoaDon ct = new ChiTietHoaDon(0, 0, bt.getMaBienThe(), bt.getSoLuongTon() + 500, bt.getGiaBan(), 0, 0, "Test SP", "M", "Trắng");
                cart.add(ct);

                HoaDon hd = new HoaDon();
                hd.setMaTaiKhoan(1);
                hd.setPhuongThucThanhToan("TIEN_MAT");
                hd.setTienKhachDua(200000000L);
                banHang.checkout(hd, cart);
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                throw new RuntimeException(e);
            }
        });

        // T18: Bán 2 chiếc áo hợp lệ (Atomic transaction: HoaDon + ChiTiet + Trừ kho + LichSu)
        try {
            BienTheSanPham bt1 = spService.getVariantById(1);
            BienTheSanPham bt2 = spService.getVariantById(2);
            int ton1Truoc = bt1.getSoLuongTon();
            int ton2Truoc = bt2.getSoLuongTon();

            List<ChiTietHoaDon> cart = new ArrayList<>();
            ChiTietHoaDon item1 = new ChiTietHoaDon(0, 0, bt1.getMaBienThe(), 2, bt1.getGiaBan(), 0, 0, "Áo Polo Classic", bt1.getKichCo(), bt1.getMauSac());
            ChiTietHoaDon item2 = new ChiTietHoaDon(0, 0, bt2.getMaBienThe(), 1, bt2.getGiaBan(), 0, 0, "Áo Polo Classic", bt2.getKichCo(), bt2.getMauSac());
            cart.add(item1);
            cart.add(item2);

            HoaDon hd = new HoaDon();
            hd.setMaTaiKhoan(1);
            hd.setMaKhachHang(1);
            hd.setPhuongThucThanhToan("TIEN_MAT");
            long total = 2 * bt1.getGiaBan() + 1 * bt2.getGiaBan();
            hd.setTienKhachDua(total + 50000); // Đưa thừa 50k

            HoaDon createdHd = banHang.checkout(hd, cart);

            assertTrue("T18: Tạo hóa đơn bán hàng thành công ID=" + createdHd.getMaHoaDon(), createdHd.getMaHoaDon() > 0);
            assertTrue("Tiền thối lại đúng 50.000 đ", createdHd.getTienThoi() == 50000);

            BienTheSanPham bt1Sau = spService.getVariantById(1);
            BienTheSanPham bt2Sau = spService.getVariantById(2);
            assertTrue("Trừ kho chính xác cho biến thể 1", bt1Sau.getSoLuongTon() == ton1Truoc - 2);
            assertTrue("Trừ kho chính xác cho biến thể 2", bt2Sau.getSoLuongTon() == ton2Truoc - 1);

        } catch (Exception e) {
            assertTrue("Lỗi bán hàng hợp lệ: " + e.getMessage(), false);
        }
    }

    // 7. Hủy hóa đơn & hoàn kho 1 lần
    private static void testInvoiceCancellation() {
        System.out.println("\n--- [GIAI ĐOẠN 4] KIỂM THỬ HỦY HÓA ĐƠN & HOÀN KHO ---");
        HoaDonService hdService = new HoaDonService();
        SanPhamService spService = new SanPhamService();

        try {
            List<HoaDon> invoices = hdService.getAllInvoices();
            HoaDon target = null;
            for (HoaDon h : invoices) {
                if (h.isHoanThanh()) {
                    target = h;
                    break;
                }
            }

            if (target != null) {
                final HoaDon finalTarget = target;
                List<ChiTietHoaDon> details = hdService.getInvoiceDetails(target.getMaHoaDon());
                int variantId = details.get(0).getMaBienThe();
                int qtySold = details.get(0).getSoLuong();
                int tonTruocHuy = spService.getVariantById(variantId).getSoLuongTon();

                // T25: Hủy hóa đơn hợp lệ
                hdService.cancelInvoice(target.getMaHoaDon(), 1, "Khách đổi ý trả hàng toàn bộ");
                HoaDon cancelled = hdService.getInvoiceById(target.getMaHoaDon());
                assertTrue("T25: Trạng thái hóa đơn chuyển thành DA_HUY", cancelled.isDaHuy());

                int tonSauHuy = spService.getVariantById(variantId).getSoLuongTon();
                assertTrue("T25: Tồn kho được hoàn trả chính xác", tonSauHuy == tonTruocHuy + qtySold);

                // T26: Hủy hóa đơn đã hủy bị từ chối
                assertThrows("T26: Hủy hóa đơn đã bị hủy bị từ chối", IllegalStateException.class, () -> {
                    try {
                        hdService.cancelInvoice(finalTarget.getMaHoaDon(), 1, "Cố gắng hủy lần 2");
                    } catch (Exception e) {
                        if (e instanceof RuntimeException) throw (RuntimeException) e;
                        throw new RuntimeException(e);
                    }
                });
            }
        } catch (Exception e) {
            assertTrue("Lỗi kiểm thử hủy hóa đơn: " + e.getMessage(), false);
        }
    }

    // 8. Báo cáo & Thống kê
    private static void testReportsAndAnalytics() {
        System.out.println("\n--- [GIAI ĐOẠN 5] KIỂM THỬ BÁO CÁO & THỐNG KÊ ---");
        ThongKeService tkService = new ThongKeService();

        try {
            DateRange range = new DateRange(null, null, "Toàn bộ");
            Map<String, Object> kpis = tkService.getOverviewKpis(range);
            assertTrue("KPI Doanh thu tồn tại và >= 0", ((Long) kpis.get("tongDoanhThu")) >= 0);
            assertTrue("KPI Số hóa đơn hoàn thành tồn tại và >= 0", ((Long) kpis.get("soHoaDon")) >= 0);

            Map<String, Integer> stockSummary = tkService.getStockStatusSummary();
            assertTrue("Thống kê tình trạng kho thành công", stockSummary.containsKey("conHang"));

            List<Map<String, Object>> topProd = tkService.getTopProducts(range, 5);
            assertTrue("Thống kê Top sản phẩm thành công", topProd != null);

            List<Map<String, Object>> staffSales = tkService.getStaffSalesStats(range);
            assertTrue("Thống kê doanh thu theo nhân viên thành công", staffSales != null);
        } catch (Exception e) {
            assertTrue("Lỗi báo cáo: " + e.getMessage(), false);
        }
    }

    // 9. Xuất Excel & PDF
    private static void testExportExcelAndPdf() {
        System.out.println("\n--- [GIAI ĐOẠN 5] KIỂM THỬ XUẤT EXCEL & PDF ---");
        try {
            // Excel
            DefaultTableModel model = new DefaultTableModel(new String[]{"Mã", "Tên", "Giá"}, 0);
            model.addRow(new Object[]{"SP001", "Áo thun", "200.000 đ"});
            JTable table = new JTable(model);
            File excelFile = ExcelExporter.exportJTable(table, "BÁO CÁO THỬ NGHIỆM", "thong_ke", "TestReport");
            assertTrue("T36: Xuất file Excel .xlsx thành công và file tồn tại", excelFile.exists() && excelFile.length() > 0);

            // PDF Invoice
            HoaDon hd = new HoaDon(1, 1, 1, "2026-11-20 12:00:00", 220000L, 0L, 220000L, "TIEN_MAT", 250000L, 30000L, "HOAN_THANH", null);
            hd.setTenNhanVien("Nguyễn Quản Trị");
            hd.setTenKhachHang("Phạm Hoàng Nam");
            hd.setSdtKhachHang("0987654321");

            List<ChiTietHoaDon> details = new ArrayList<>();
            details.add(new ChiTietHoaDon(1, 1, 1, 1, 220000L, 0L, 220000L, "Áo Polo Classic", "M", "Trắng"));

            File pdfFile = PdfExporter.exportInvoicePdf(hd, details);
            assertTrue("T38: Xuất file hóa đơn PDF thành công và file tồn tại", pdfFile.exists() && pdfFile.length() > 0);

        } catch (Exception e) {
            assertTrue("Lỗi xuất file: " + e.getMessage(), false);
        }
    }
}
