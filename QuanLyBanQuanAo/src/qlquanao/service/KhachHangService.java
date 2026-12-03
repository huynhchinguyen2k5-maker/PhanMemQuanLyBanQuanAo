package qlquanao.service;

import java.util.List;
import qlquanao.dao.HoaDonDAO;
import qlquanao.dao.KhachHangDAO;
import qlquanao.model.HoaDon;
import qlquanao.model.KhachHang;
import qlquanao.util.DateUtil;
import qlquanao.util.ValidationUtil;

public class KhachHangService {
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

    public List<KhachHang> getAllCustomers() throws Exception {
        return khachHangDAO.getAll();
    }

    public List<KhachHang> searchCustomers(String keyword, String status) throws Exception {
        return khachHangDAO.search(keyword, status);
    }

    public KhachHang getCustomerById(int id) throws Exception {
        return khachHangDAO.getById(id);
    }

    public int createCustomer(KhachHang kh) throws Exception {
        validateCustomerInput(kh);

        KhachHang existing = khachHangDAO.getByPhone(kh.getSoDienThoai());
        if (existing != null) {
            throw new IllegalArgumentException("Số điện thoại '" + kh.getSoDienThoai() + "' đã được đăng ký bởi khách hàng khác");
        }

        kh.setNgayTao(DateUtil.nowDateTimeString());
        if (kh.getTrangThai() == null || kh.getTrangThai().isEmpty()) {
            kh.setTrangThai("HOAT_DONG");
        }

        return khachHangDAO.insert(kh);
    }

    public boolean updateCustomer(KhachHang kh) throws Exception {
        validateCustomerInput(kh);

        KhachHang existing = khachHangDAO.getByPhone(kh.getSoDienThoai());
        if (existing != null && existing.getMaKhachHang() != kh.getMaKhachHang()) {
            throw new IllegalArgumentException("Số điện thoại '" + kh.getSoDienThoai() + "' đã được sử dụng bởi khách hàng khác");
        }

        return khachHangDAO.update(kh);
    }

    public boolean toggleCustomerStatus(int id) throws Exception {
        KhachHang kh = khachHangDAO.getById(id);
        if (kh == null) {
            throw new IllegalArgumentException("Khách hàng không tồn tại");
        }
        String newStatus = "HOAT_DONG".equalsIgnoreCase(kh.getTrangThai()) ? "NGUNG_HOAT_DONG" : "HOAT_DONG";
        return khachHangDAO.updateStatus(id, newStatus);
    }

    public List<HoaDon> getCustomerPurchaseHistory(int customerId) throws Exception {
        return hoaDonDAO.getByCustomerId(customerId);
    }

    private void validateCustomerInput(KhachHang kh) {
        if (kh == null) throw new IllegalArgumentException("Dữ liệu khách hàng không được để trống");

        if (!ValidationUtil.isValidName(kh.getHoTen())) {
            throw new IllegalArgumentException("Họ tên khách hàng không hợp lệ (phải từ 2-100 ký tự chữ tiếng Việt)");
        }

        if (!ValidationUtil.isValidPhone(kh.getSoDienThoai())) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (phải đúng 10 chữ số và bắt đầu bằng số 0)");
        }

        if (kh.getEmail() != null && !kh.getEmail().trim().isEmpty() && !ValidationUtil.isValidEmail(kh.getEmail())) {
            throw new IllegalArgumentException("Định dạng email không hợp lệ");
        }

        kh.setHoTen(ValidationUtil.normalizeText(kh.getHoTen()));
        kh.setSoDienThoai(kh.getSoDienThoai().trim());
        if (kh.getEmail() != null) kh.setEmail(kh.getEmail().trim());
        if (kh.getDiaChi() != null) kh.setDiaChi(ValidationUtil.normalizeText(kh.getDiaChi()));
    }
}
