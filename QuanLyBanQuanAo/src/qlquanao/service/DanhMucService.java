package qlquanao.service;

import java.util.List;
import qlquanao.dao.DanhMucSanPhamDAO;
import qlquanao.model.DanhMucSanPham;
import qlquanao.util.ValidationUtil;

public class DanhMucService {
    private final DanhMucSanPhamDAO danhMucDAO = new DanhMucSanPhamDAO();

    public List<DanhMucSanPham> getAllCategories() throws Exception {
        return danhMucDAO.getAll();
    }

    public List<DanhMucSanPham> getActiveCategories() throws Exception {
        return danhMucDAO.getActiveOnly();
    }

    public List<DanhMucSanPham> searchCategories(String keyword, String status) throws Exception {
        return danhMucDAO.search(keyword, status);
    }

    public DanhMucSanPham getCategoryById(int id) throws Exception {
        return danhMucDAO.getById(id);
    }

    public int createCategory(DanhMucSanPham dm) throws Exception {
        validateCategory(dm);

        DanhMucSanPham existing = danhMucDAO.getByName(dm.getTenDanhMuc());
        if (existing != null) {
            throw new IllegalArgumentException("Tên danh mục '" + dm.getTenDanhMuc() + "' đã tồn tại");
        }

        if (dm.getTrangThai() == null || dm.getTrangThai().isEmpty()) {
            dm.setTrangThai("DANG_SU_DUNG");
        }

        return danhMucDAO.insert(dm);
    }

    public boolean updateCategory(DanhMucSanPham dm) throws Exception {
        validateCategory(dm);

        DanhMucSanPham existing = danhMucDAO.getByName(dm.getTenDanhMuc());
        if (existing != null && existing.getMaDanhMuc() != dm.getMaDanhMuc()) {
            throw new IllegalArgumentException("Tên danh mục '" + dm.getTenDanhMuc() + "' đã được sử dụng");
        }

        return danhMucDAO.update(dm);
    }

    public boolean toggleCategoryStatus(int id) throws Exception {
        DanhMucSanPham dm = danhMucDAO.getById(id);
        if (dm == null) {
            throw new IllegalArgumentException("Danh mục không tồn tại");
        }

        String newStatus = "DANG_SU_DUNG".equalsIgnoreCase(dm.getTrangThai()) ? "NGUNG_SU_DUNG" : "DANG_SU_DUNG";
        return danhMucDAO.updateStatus(id, newStatus);
    }

    public int countProductsInCategory(int categoryId) throws Exception {
        return danhMucDAO.countProducts(categoryId);
    }

    private void validateCategory(DanhMucSanPham dm) {
        if (dm == null) throw new IllegalArgumentException("Dữ liệu danh mục không được để trống");

        if (dm.getTenDanhMuc() == null || dm.getTenDanhMuc().trim().length() < 2 || dm.getTenDanhMuc().trim().length() > 100) {
            throw new IllegalArgumentException("Tên danh mục phải từ 2-100 ký tự");
        }

        dm.setTenDanhMuc(ValidationUtil.normalizeText(dm.getTenDanhMuc()));
        if (dm.getMoTa() != null) {
            dm.setMoTa(ValidationUtil.normalizeText(dm.getMoTa()));
        }
    }
}
