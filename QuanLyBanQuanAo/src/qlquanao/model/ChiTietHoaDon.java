package qlquanao.model;

public class ChiTietHoaDon {
    private int maChiTiet;
    private int maHoaDon;
    private int maBienThe;
    private int soLuong;
    private long donGiaBan;
    private long giamGiaDong;
    private long thanhTien;
    private String tenSanPhamLucBan;
    private String kichCoLucBan;
    private String mauSacLucBan;

    public ChiTietHoaDon() {}

    public ChiTietHoaDon(int maChiTiet, int maHoaDon, int maBienThe, int soLuong,
                         long donGiaBan, long giamGiaDong, long thanhTien,
                         String tenSanPhamLucBan, String kichCoLucBan, String mauSacLucBan) {
        this.maChiTiet = maChiTiet;
        this.maHoaDon = maHoaDon;
        this.maBienThe = maBienThe;
        this.soLuong = soLuong;
        this.donGiaBan = donGiaBan;
        this.giamGiaDong = giamGiaDong;
        this.thanhTien = thanhTien;
        this.tenSanPhamLucBan = tenSanPhamLucBan;
        this.kichCoLucBan = kichCoLucBan;
        this.mauSacLucBan = mauSacLucBan;
    }

    public int getMaChiTiet() { return maChiTiet; }
    public void setMaChiTiet(int maChiTiet) { this.maChiTiet = maChiTiet; }

    public int getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(int maHoaDon) { this.maHoaDon = maHoaDon; }

    public int getMaBienThe() { return maBienThe; }
    public void setMaBienThe(int maBienThe) { this.maBienThe = maBienThe; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public long getDonGiaBan() { return donGiaBan; }
    public void setDonGiaBan(long donGiaBan) { this.donGiaBan = donGiaBan; }

    public long getGiamGiaDong() { return giamGiaDong; }
    public void setGiamGiaDong(long giamGiaDong) { this.giamGiaDong = giamGiaDong; }

    public long getThanhTien() { return thanhTien; }
    public void setThanhTien(long thanhTien) { this.thanhTien = thanhTien; }

    public String getTenSanPhamLucBan() { return tenSanPhamLucBan; }
    public void setTenSanPhamLucBan(String tenSanPhamLucBan) { this.tenSanPhamLucBan = tenSanPhamLucBan; }

    public String getKichCoLucBan() { return kichCoLucBan; }
    public void setKichCoLucBan(String kichCoLucBan) { this.kichCoLucBan = kichCoLucBan; }

    public String getMauSacLucBan() { return mauSacLucBan; }
    public void setMauSacLucBan(String mauSacLucBan) { this.mauSacLucBan = mauSacLucBan; }

    public void calculateThanhTien() {
        this.thanhTien = (long) soLuong * donGiaBan - giamGiaDong;
        if (this.thanhTien < 0) this.thanhTien = 0;
    }

    public String getFormattedId() {
        return String.format("CT%05d", maChiTiet);
    }
}
