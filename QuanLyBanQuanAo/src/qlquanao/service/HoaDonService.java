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
import qlquanao.util.ValidationUtil;

public class HoaDonService {
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final ChiTietHoaDonDAO chiTietDAO = new ChiTietHoaDonDAO();
    private final BienTheSanPhamDAO bienTheDAO = new BienTheSanPhamDAO();
    private final LichSuTonKhoDAO lichSuDAO = new LichSuTonKhoDAO();

    public List<HoaDon> getAllInvoices() throws Exception {
        return hoaDonDAO.getAll();
    }

    public List<HoaDon> searchInvoices(String keyword, String status, String paymentMethod, String fromDate, String toDate) throws Exception {
        return hoaDonDAO.search(keyword, status, paymentMethod, fromDate, toDate);
    }

    public HoaDon getInvoiceById(int id) throws Exception {
        return hoaDonDAO.getById(id);
    }

    public List<ChiTietHoaDon> getInvoiceDetails(int invoiceId) throws Exception {
        return chiTietDAO.getByInvoiceId(invoiceId);
    }

    public synchronized void cancelInvoice(int invoiceId, int managerId, String reason) throws Exception {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập lý do hủy hóa đơn");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.createNewConnection();
            conn.setAutoCommit(false);

            // 1. Kiểm tra trạng thái hóa đơn
            HoaDon hd = hoaDonDAO.getById(conn, invoiceId);
            if (hd == null) {
                throw new IllegalArgumentException("Hóa đơn không tồn tại");
            }

            if (!"HOAN_THANH".equalsIgnoreCase(hd.getTrangThai())) {
                throw new IllegalStateException("Hóa đơn này không ở trạng thái HOÀN THÀNH hoặc đã bị hủy trước đó");
            }

            // 2. Cập nhật trạng thái hóa đơn thành DA_HUY
            String normalizedReason = ValidationUtil.normalizeText(reason);
            boolean updated = hoaDonDAO.updateStatusCancel(conn, invoiceId, normalizedReason);
            if (!updated) {
                throw new IllegalStateException("Không thể cập nhật trạng thái hủy hóa đơn");
            }

            // 3. Hoàn kho từng biến thể trong chi tiết hóa đơn và ghi lịch sử HOAN_KHO
            List<ChiTietHoaDon> details = chiTietDAO.getByInvoiceId(conn, invoiceId);
            String now = DateUtil.nowDateTimeString();

            for (ChiTietHoaDon item : details) {
                BienTheSanPham bt = bienTheDAO.getById(conn, item.getMaBienThe());
                if (bt != null) {
                    int tonTruoc = bt.getSoLuongTon();
                    int tonSau = tonTruoc + item.getSoLuong();

                    // Cập nhật tồn kho
                    bienTheDAO.updateStock(conn, bt.getMaBienThe(), tonSau);

                    // Ghi lịch sử hoàn kho
                    LichSuTonKho ls = new LichSuTonKho();
                    ls.setMaBienThe(bt.getMaBienThe());
                    ls.setMaTaiKhoan(managerId);
                    ls.setThoiGian(now);
                    ls.setLoaiGiaoDich("HOAN_KHO");
                    ls.setSoLuongThayDoi(item.getSoLuong());
                    ls.setTonTruoc(tonTruoc);
                    ls.setTonSau(tonSau);
                    ls.setMaHoaDon(invoiceId);
                    ls.setGhiChu("Hoàn kho do hủy " + hd.getFormattedId() + ". Lý do: " + normalizedReason);

                    lichSuDAO.insert(conn, ls);
                }
            }

            conn.commit();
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
