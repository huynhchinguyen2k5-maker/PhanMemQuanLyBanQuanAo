package qlquanao.model;

public class SanPham {
    private int maSanPham;
    private int maDanhMuc;
    private String tenSanPham;
    private String thuongHieu;
    private String chatLieu;
    private String hinhAnh;
    private String moTa;
    private String trangThai; // DANG_BAN, NGUNG_BAN

    // Thuộc tính phụ trợ hiển thị
    private String tenDanhMuc;
    private int tongTonKho;

    public SanPham() {}

    public SanPham(int maSanPham, int maDanhMuc, String tenSanPham, String thuongHieu,
                   String chatLieu, String hinhAnh, String moTa, String trangThai) {
        this.maSanPham = maSanPham;
        this.maDanhMuc = maDanhMuc;
        this.tenSanPham = tenSanPham;
        this.thuongHieu = thuongHieu;
        this.chatLieu = chatLieu;
        this.hinhAnh = hinhAnh;
        this.moTa = moTa;
        this.trangThai = trangThai;
    }

    public int getMaSanPham() { return maSanPham; }
    public void setMaSanPham(int maSanPham) { this.maSanPham = maSanPham; }

    public int getMaDanhMuc() { return maDanhMuc; }
    public void setMaDanhMuc(int maDanhMuc) { this.maDanhMuc = maDanhMuc; }

    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }

    public String getThuongHieu() { return thuongHieu; }
    public void setThuongHieu(String thuongHieu) { this.thuongHieu = thuongHieu; }

    public String getChatLieu() { return chatLieu; }
    public void setChatLieu(String chatLieu) { this.chatLieu = chatLieu; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getTenDanhMuc() { return tenDanhMuc; }
    public void setTenDanhMuc(String tenDanhMuc) { this.tenDanhMuc = tenDanhMuc; }

    public int getTongTonKho() { return tongTonKho; }
    public void setTongTonKho(int tongTonKho) { this.tongTonKho = tongTonKho; }

    public boolean isDangBan() {
        return "DANG_BAN".equalsIgnoreCase(this.trangThai);
    }

    public String getFormattedId() {
        return String.format("SP%05d", maSanPham);
    }

    @Override
    public String toString() {
        return tenSanPham;
    }
}
