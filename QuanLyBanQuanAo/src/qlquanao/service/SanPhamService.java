package qlquanao.service;

import java.util.List;
import qlquanao.dao.BienTheSanPhamDAO;
import qlquanao.dao.DanhMucSanPhamDAO;
import qlquanao.dao.SanPhamDAO;
import qlquanao.model.BienTheSanPham;
import qlquanao.model.DanhMucSanPham;
import qlquanao.model.SanPham;
import qlquanao.util.ValidationUtil;

public class SanPhamService {
    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private final BienTheSanPhamDAO bienTheDAO = new BienTheSanPhamDAO();
    private final DanhMucSanPhamDAO danhMucDAO = new DanhMucSanPhamDAO();

    // === XỬ LÝ SẢN PHẨM ===

    public List<SanPham> getAllProducts() throws Exception {
        return sanPhamDAO.getAll();
    }

    public List<SanPham> getActiveProducts() throws Exception {
        return sanPhamDAO.getActiveOnly();
    }

    public List<SanPham> searchProducts(String keyword, Integer categoryId, String status) throws Exception {
        return sanPhamDAO.search(keyword, categoryId, status);
    }

    public SanPham getProductById(int id) throws Exception {
        return sanPhamDAO.getById(id);
    }

    public int createProduct(SanPham sp) throws Exception {
        validateProduct(sp, true);
        if (sp.getTrangThai() == null || sp.getTrangThai().isEmpty()) {
            sp.setTrangThai("DANG_BAN");
        }
        return sanPhamDAO.insert(sp);
    }

    public boolean updateProduct(SanPham sp) throws Exception {
        validateProduct(sp, false);
        return sanPhamDAO.update(sp);
    }

    public boolean toggleProductStatus(int id) throws Exception {
        SanPham sp = sanPhamDAO.getById(id);
        if (sp == null) {
            throw new IllegalArgumentException("Sản phẩm không tồn tại");
        }
        String newStatus = "DANG_BAN".equalsIgnoreCase(sp.getTrangThai()) ? "NGUNG_BAN" : "DANG_BAN";
        return sanPhamDAO.updateStatus(id, newStatus);
    }

    // === XỬ LÝ BIẾN THỂ (SIZE, MÀU, GIÁ) ===

    public List<BienTheSanPham> getVariantsByProductId(int productId) throws Exception {
        return bienTheDAO.getByProductId(productId);
    }

    public List<BienTheSanPham> searchVariants(String keyword, Integer categoryId, String size, String color, String stockStatus) throws Exception {
        return bienTheDAO.search(keyword, categoryId, size, color, stockStatus);
    }

    public BienTheSanPham getVariantById(int id) throws Exception {
        return bienTheDAO.getById(id);
    }

    public BienTheSanPham getVariantByBarcode(String barcode) throws Exception {
        return bienTheDAO.getByBarcode(barcode);
    }

    public int createVariant(BienTheSanPham bt) throws Exception {
        validateVariant(bt, true);

        // Kiểm tra trùng tổ hợp (Sản phẩm, Size, Màu)
        BienTheSanPham existing = bienTheDAO.findByProductSizeColor(bt.getMaSanPham(), bt.getKichCo(), bt.getMauSac());
        if (existing != null) {
            throw new IllegalArgumentException("Biến thể với Size '" + bt.getKichCo() + "' và Màu '" + bt.getMauSac() + "' của sản phẩm này đã tồn tại");
        }

        // Kiểm tra trùng mã vạch nếu có
        if (bt.getMaVach() != null && !bt.getMaVach().trim().isEmpty()) {
            BienTheSanPham existingBc = bienTheDAO.getByBarcode(bt.getMaVach().trim());
            if (existingBc != null) {
                throw new IllegalArgumentException("Mã vạch '" + bt.getMaVach() + "' đã được sử dụng");
            }
        }

        // Tồn kho ban đầu luôn là 0; tăng tồn qua nghiệp vụ nhập kho
        bt.setSoLuongTon(0);
        return bienTheDAO.insert(bt);
    }

    public boolean updateVariant(BienTheSanPham bt) throws Exception {
        validateVariant(bt, false);

        BienTheSanPham current = bienTheDAO.getById(bt.getMaBienThe());
        if (current == null) {
            throw new IllegalArgumentException("Biến thể không tồn tại");
        }

        // Kiểm tra xem size/màu có thay đổi không
        boolean sizeChanged = !current.getKichCo().equalsIgnoreCase(bt.getKichCo().trim());
        boolean colorChanged = !current.getMauSac().equalsIgnoreCase(bt.getMauSac().trim());

        if (sizeChanged || colorChanged) {
            if (bienTheDAO.hasTransactions(bt.getMaBienThe())) {
                throw new IllegalStateException("Biến thể này đã có giao dịch bán hàng hoặc lịch sử kho, không được thay đổi Size hoặc Màu");
            }
            BienTheSanPham duplicate = bienTheDAO.findByProductSizeColor(bt.getMaSanPham(), bt.getKichCo(), bt.getMauSac());
            if (duplicate != null && duplicate.getMaBienThe() != bt.getMaBienThe()) {
                throw new IllegalArgumentException("Đã tồn tại biến thể khác cùng Size và Màu cho sản phẩm này");
            }
        }

        // Kiểm tra mã vạch
        if (bt.getMaVach() != null && !bt.getMaVach().trim().isEmpty()) {
            BienTheSanPham existingBc = bienTheDAO.getByBarcode(bt.getMaVach().trim());
            if (existingBc != null && existingBc.getMaBienThe() != bt.getMaBienThe()) {
                throw new IllegalArgumentException("Mã vạch '" + bt.getMaVach() + "' đã được sử dụng bởi biến thể khác");
            }
        }

        return bienTheDAO.update(bt);
    }

    private void validateProduct(SanPham sp, boolean isNew) throws Exception {
        if (sp == null) throw new IllegalArgumentException("Dữ liệu sản phẩm không được để trống");

        if (sp.getTenSanPham() == null || sp.getTenSanPham().trim().length() < 3 || sp.getTenSanPham().trim().length() > 150) {
            throw new IllegalArgumentException("Tên sản phẩm phải từ 3-150 ký tự");
        }

        if (sp.getMaDanhMuc() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục hợp lệ");
        }

        DanhMucSanPham dm = danhMucDAO.getById(sp.getMaDanhMuc());
        if (dm == null) {
            throw new IllegalArgumentException("Danh mục không tồn tại");
        }
        if (isNew && !dm.isDangSuDung()) {
            throw new IllegalArgumentException("Không thể chọn danh mục đã ngừng sử dụng");
        }

        sp.setTenSanPham(ValidationUtil.normalizeText(sp.getTenSanPham()));
        if (sp.getThuongHieu() != null) sp.setThuongHieu(ValidationUtil.normalizeText(sp.getThuongHieu()));
        if (sp.getChatLieu() != null) sp.setChatLieu(ValidationUtil.normalizeText(sp.getChatLieu()));
        if (sp.getMoTa() != null) sp.setMoTa(ValidationUtil.normalizeText(sp.getMoTa()));
    }

    private void validateVariant(BienTheSanPham bt, boolean isNew) {
        if (bt == null) throw new IllegalArgumentException("Dữ liệu biến thể không được để trống");

        if (bt.getMaSanPham() <= 0) {
            throw new IllegalArgumentException("Mã sản phẩm không hợp lệ");
        }

        if (bt.getKichCo() == null || bt.getKichCo().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn hoặc nhập kích cỡ (Size)");
        }

        if (bt.getMauSac() == null || bt.getMauSac().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn hoặc nhập màu sắc");
        }

        if (bt.getGiaNhap() < 0) {
            throw new IllegalArgumentException("Giá nhập phải >= 0 đ");
        }

        if (bt.getGiaBan() <= 0) {
            throw new IllegalArgumentException("Giá bán phải lớn hơn 0 đ");
        }

        if (bt.getMucTonToiThieu() < 0) {
            throw new IllegalArgumentException("Mức tồn tối thiểu phải >= 0");
        }

        bt.setKichCo(bt.getKichCo().trim().toUpperCase());
        bt.setMauSac(ValidationUtil.normalizeText(bt.getMauSac()));
        if (bt.getMaVach() != null && bt.getMaVach().trim().isEmpty()) {
            bt.setMaVach(null);
        } else if (bt.getMaVach() != null) {
            bt.setMaVach(bt.getMaVach().trim());
        }
    }
}
