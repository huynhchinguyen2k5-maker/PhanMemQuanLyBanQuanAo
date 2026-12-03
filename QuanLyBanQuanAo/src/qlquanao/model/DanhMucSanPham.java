package qlquanao.model;

public class DanhMucSanPham {
    private int maDanhMuc;
    private String tenDanhMuc;
    private String moTa;
    private String trangThai; // DANG_SU_DUNG, NGUNG_SU_DUNG

    public DanhMucSanPham() {}

    public DanhMucSanPham(int maDanhMuc, String tenDanhMuc, String moTa, String trangThai) {
        this.maDanhMuc = maDanhMuc;
        this.tenDanhMuc = tenDanhMuc;
        this.moTa = moTa;
        this.trangThai = trangThai;
    }

    public int getMaDanhMuc() { return maDanhMuc; }
    public void setMaDanhMuc(int maDanhMuc) { this.maDanhMuc = maDanhMuc; }

    public String getTenDanhMuc() { return tenDanhMuc; }
    public void setTenDanhMuc(String tenDanhMuc) { this.tenDanhMuc = tenDanhMuc; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public boolean isDangSuDung() {
        return "DANG_SU_DUNG".equalsIgnoreCase(this.trangThai);
    }

    public String getFormattedId() {
        return String.format("DM%05d", maDanhMuc);
    }

    @Override
    public String toString() {
        return tenDanhMuc;
    }
}
