package qlquanao.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import qlquanao.config.DatabaseConnection;
import qlquanao.dao.BienTheSanPhamDAO;
import qlquanao.dao.LichSuTonKhoDAO;
import qlquanao.model.BienTheSanPham;
import qlquanao.model.LichSuTonKho;
import qlquanao.util.DateUtil;
import qlquanao.util.ValidationUtil;

public class TonKhoService {
    private final BienTheSanPhamDAO bienTheDAO = new BienTheSanPhamDAO();
    private final LichSuTonKhoDAO lichSuDAO = new LichSuTonKhoDAO();

    public List<BienTheSanPham> getCurrentInventory() throws Exception {
        return bienTheDAO.getAll();
    }

    public List<BienTheSanPham> searchInventory(String keyword, Integer categoryId, String size, String color, String stockStatus) throws Exception {
        return bienTheDAO.search(keyword, categoryId, size, color, stockStatus);
    }

    public synchronized void importInitialStock(int variantId, int quantity, int staffId, String note) throws Exception {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng nhập ban đầu phải lớn hơn 0");
        }
        executeStockChange(variantId, quantity, "NHAP_BAN_DAU", staffId, null, note != null ? note : "Nhập tồn kho ban đầu");
    }

    public synchronized void importAdditionalStock(int variantId, int quantity, int staffId, String note) throws Exception {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng nhập thêm phải lớn hơn 0");
        }
        executeStockChange(variantId, quantity, "NHAP_THEM", staffId, null, note != null ? note : "Nhập hàng bổ sung");
    }

    public synchronized void adjustStock(int variantId, int changeAmount, boolean isIncrease, int staffId, String reason) throws Exception {
        if (changeAmount <= 0) {
            throw new IllegalArgumentException("Số lượng điều chỉnh phải lớn hơn 0");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập lý do điều chỉnh kho");
        }

        String transactionType = isIncrease ? "DIEU_CHINH_TANG" : "DIEU_CHINH_GIAM";
        int signedChange = isIncrease ? changeAmount : -changeAmount;

        executeStockChange(variantId, signedChange, transactionType, staffId, null, ValidationUtil.normalizeText(reason));
    }

    private void executeStockChange(int variantId, int signedChange, String transactionType, int staffId, Integer invoiceId, String note) throws Exception {
        Connection conn = null;
        try {
            conn = DatabaseConnection.createNewConnection();
            conn.setAutoCommit(false);

            BienTheSanPham bt = bienTheDAO.getById(conn, variantId);
            if (bt == null) {
                throw new IllegalArgumentException("Không tìm thấy biến thể sản phẩm");
            }

            int tonTruoc = bt.getSoLuongTon();
            int tonSau = tonTruoc + signedChange;

            if (tonSau < 0) {
                throw new IllegalStateException("Số lượng tồn sau điều chỉnh không được nhỏ hơn 0 (Tồn hiện tại: " + tonTruoc + ", cần giảm: " + Math.abs(signedChange) + ")");
            }

            // 1. Cập nhật tồn kho
            bienTheDAO.updateStock(conn, variantId, tonSau);

            // 2. Ghi lịch sử tồn kho
            LichSuTonKho ls = new LichSuTonKho();
            ls.setMaBienThe(variantId);
            ls.setMaTaiKhoan(staffId);
            ls.setThoiGian(DateUtil.nowDateTimeString());
            ls.setLoaiGiaoDich(transactionType);
            ls.setSoLuongThayDoi(signedChange);
            ls.setTonTruoc(tonTruoc);
            ls.setTonSau(tonSau);
            ls.setMaHoaDon(invoiceId);
            ls.setGhiChu(note);

            lichSuDAO.insert(conn, ls);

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
