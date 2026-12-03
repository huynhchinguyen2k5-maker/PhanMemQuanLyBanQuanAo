package qlquanao.model;

public class BienTheSanPham {
    private int maBienThe;
    private int maSanPham;
    private String kichCo;
    private String mauSac;
    private long giaNhap;
    private long giaBan;
    private int soLuongTon;
    private int mucTonToiThieu;
    private String maVach;

    // Thuộc tính phụ trợ hiển thị
    private String tenSanPham;
    private String tenDanhMuc;

    public BienTheSanPham() {}

    public BienTheSanPham(int maBienThe, int maSanPham, String kichCo, String mauSac,
                          long giaNhap, long giaBan, int soLuongTon, int mucTonToiThieu, String maVach) {
        this.maBienThe = maBienThe;
        this.maSanPham = maSanPham;
        this.kichCo = kichCo;
        this.mauSac = mauSac;
        this.giaNhap = giaNhap;
        this.giaBan = giaBan;
        this.soLuongTon = soLuongTon;
        this.mucTonToiThieu = mucTonToiThieu;
        this.maVach = maVach;
    }

    public int getMaBienThe() { return maBienThe; }
    public void setMaBienThe(int maBienThe) { this.maBienThe = maBienThe; }

    public int getMaSanPham() { return maSanPham; }
    public void setMaSanPham(int maSanPham) { this.maSanPham = maSanPham; }

    public String getKichCo() { return kichCo; }
    public void setKichCo(String kichCo) { this.kichCo = kichCo; }

    public String getMauSac() { return mauSac; }
    public void setMauSac(String mauSac) { this.mauSac = mauSac; }

    public long getGiaNhap() { return giaNhap; }
    public void setGiaNhap(long giaNhap) { this.giaNhap = giaNhap; }

    public long getGiaBan() { return giaBan; }
    public void setGiaBan(long giaBan) { this.giaBan = giaBan; }

    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) { this.soLuongTon = soLuongTon; }

    public int getMucTonToiThieu() { return mucTonToiThieu; }
    public void setMucTonToiThieu(int mucTonToiThieu) { this.mucTonToiThieu = mucTonToiThieu; }

    public String getMaVach() { return maVach; }
    public void setMaVach(String maVach) { this.maVach = maVach; }

    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }

    public String getTenDanhMuc() { return tenDanhMuc; }
    public void setTenDanhMuc(String tenDanhMuc) { this.tenDanhMuc = tenDanhMuc; }

    public String getTrangThaiTon() {
        if (soLuongTon <= 0) return "Hết hàng";
        if (soLuongTon <= mucTonToiThieu) return "Sắp hết";
        return "Còn hàng";
    }

    public String getFormattedId() {
        return String.format("BT%05d", maBienThe);
    }

    public String getDisplayVariantOnly() {
        return "Size " + kichCo + " - Màu " + mauSac + " (Tồn: " + soLuongTon + ")";
    }

    @Override
    public String toString() {
        return "Size " + kichCo + " - Màu " + mauSac + " (Tồn: " + soLuongTon + ")";
    }
}
