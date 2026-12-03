package qlquanao.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import qlquanao.config.DatabaseConnection;
import qlquanao.dao.BienTheSanPhamDAO;
import qlquanao.dao.ChiTietHoaDonDAO;
import qlquanao.dao.HoaDonDAO;
import qlquanao.dao.LichSuTonKhoDAO;
import qlquanao.model.BienTheSanPham;
import qlquanao.model.ChiTietHoaDon;
import qlquanao.model.HoaDon;
import qlquanao.model.LichSuTonKho;
import qlquanao.util.DateUtil;

public class BanHangService {
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final ChiTietHoaDonDAO chiTietDAO = new ChiTietHoaDonDAO();
    private final BienTheSanPhamDAO bienTheDAO = new BienTheSanPhamDAO();
    private final LichSuTonKhoDAO lichSuDAO = new LichSuTonKhoDAO();

    public synchronized HoaDon checkout(HoaDon hoaDon, List<ChiTietHoaDon> cartItems) throws Exception {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng đang trống, không thể thanh toán");
        }

        if (hoaDon.getMaTaiKhoan() <= 0) {
            throw new IllegalArgumentException("Nhân viên bán hàng không hợp lệ");
        }

        // 1. Tính toán và kiểm tra tiền
        long calculatedTotal = 0;
        for (ChiTietHoaDon item : cartItems) {
            if (item.getSoLuong() <= 0) {
                throw new IllegalArgumentException("Số lượng sản phẩm trong giỏ phải lớn hơn 0");
            }
            item.calculateThanhTien();
            calculatedTotal += item.getThanhTien();
        }

        hoaDon.setTongTienHang(calculatedTotal);
        if (hoaDon.getGiamGia() < 0) {
            throw new IllegalArgumentException("Tiền giảm giá không được âm");
        }
        if (hoaDon.getGiamGia() > calculatedTotal) {
            throw new IllegalArgumentException("Tiền giảm giá không được vượt quá tổng tiền hàng");
        }

        long finalTotal = calculatedTotal - hoaDon.getGiamGia();
        hoaDon.setTongThanhToan(finalTotal);

        if ("TIEN_MAT".equalsIgnoreCase(hoaDon.getPhuongThucThanhToan())) {
            if (hoaDon.getTienKhachDua() == null || hoaDon.getTienKhachDua() < finalTotal) {
                throw new IllegalArgumentException("Tiền khách đưa không đủ (Cần thanh toán: " + finalTotal + " đ)");
            }
            hoaDon.setTienThoi(hoaDon.getTienKhachDua() - finalTotal);
        } else if ("CHUYEN_KHOAN".equalsIgnoreCase(hoaDon.getPhuongThucThanhToan())) {
            hoaDon.setTienKhachDua(null);
            hoaDon.setTienThoi(0);
        } else {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ (Phải là TIEN_MAT hoặc CHUYEN_KHOAN)");
        }

        hoaDon.setNgayLap(DateUtil.nowDateTimeString());
        hoaDon.setTrangThai("HOAN_THANH");

        // 2. Bắt đầu transaction giao dịch
        Connection conn = null;
        try {
            conn = DatabaseConnection.createNewConnection();
            conn.setAutoCommit(false);

            // A. Lưu Hóa Đơn
            int invoiceId = hoaDonDAO.insert(conn, hoaDon);
            if (invoiceId <= 0) {
                throw new Exception("Không thể khởi tạo hóa đơn");
            }
            hoaDon.setMaHoaDon(invoiceId);

            // B. Duyệt từng dòng chi tiết, kiểm tra tồn và trừ kho
            for (ChiTietHoaDon item : cartItems) {
                BienTheSanPham bt = bienTheDAO.getById(conn, item.getMaBienThe());
                if (bt == null) {
                    throw new IllegalStateException("Không tìm thấy biến thể sản phẩm #" + item.getMaBienThe());
                }
                if (bt.getSoLuongTon() < item.getSoLuong()) {
                    throw new IllegalStateException("Sản phẩm '" + item.getTenSanPhamLucBan() + " - " +
                            item.getKichCoLucBan() + "/" + item.getMauSacLucBan() + "' không đủ hàng trong kho (Còn: " +
                            bt.getSoLuongTon() + ", Yêu cầu: " + item.getSoLuong() + ")");
                }
                // Lưu dòng chi tiết
                item.setMaHoaDon(invoiceId);
                chiTietDAO.insert(conn, item);

                // Trừ tồn kho
                int tonTruoc = bt.getSoLuongTon();
                int tonSau = tonTruoc - item.getSoLuong();
                bienTheDAO.updateStock(conn, bt.getMaBienThe(), tonSau);

                // Ghi lịch sử kho
                LichSuTonKho ls = new LichSuTonKho();
                ls.setMaBienThe(bt.getMaBienThe());
                ls.setMaTaiKhoan(hoaDon.getMaTaiKhoan());
                ls.setThoiGian(hoaDon.getNgayLap());
                ls.setLoaiGiaoDich("BAN_HANG");
                ls.setSoLuongThayDoi(-item.getSoLuong());
                ls.setTonTruoc(tonTruoc);
                ls.setTonSau(tonSau);
                ls.setMaHoaDon(invoiceId);
                ls.setGhiChu("Bán hàng theo hóa đơn " + hoaDon.getFormattedId());

                lichSuDAO.insert(conn, ls);
            }

            conn.commit();
            return hoaDon;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }
}
