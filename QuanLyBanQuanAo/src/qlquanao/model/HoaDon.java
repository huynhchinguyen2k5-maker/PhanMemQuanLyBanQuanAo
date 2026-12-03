package qlquanao.model;

public class HoaDon {
    private int maHoaDon;
    private int maTaiKhoan;
    private Integer maKhachHang; // Có thể null với khách mua lẻ
    private String ngayLap;
    private long tongTienHang;
    private long giamGia;
    private long tongThanhToan;
    private String phuongThucThanhToan; // TIEN_MAT, CHUYEN_KHOAN
    private Long tienKhachDua; // Null với chuyển khoản
    private long tienThoi;
    private String trangThai; // HOAN_THANH, DA_HUY
    private String lyDoHuy;

    // Thuộc tính phụ trợ hiển thị
    private String tenNhanVien;
    private String tenKhachHang;
    private String sdtKhachHang;

    public HoaDon() {}

    public HoaDon(int maHoaDon, int maTaiKhoan, Integer maKhachHang, String ngayLap,
                  long tongTienHang, long giamGia, long tongThanhToan,
                  String phuongThucThanhToan, Long tienKhachDua, long tienThoi,
                  String trangThai, String lyDoHuy) {
        this.maHoaDon = maHoaDon;
        this.maTaiKhoan = maTaiKhoan;
        this.maKhachHang = maKhachHang;
        this.ngayLap = ngayLap;
        this.tongTienHang = tongTienHang;
        this.giamGia = giamGia;
        this.tongThanhToan = tongThanhToan;
        this.phuongThucThanhToan = phuongThucThanhToan;
        this.tienKhachDua = tienKhachDua;
        this.tienThoi = tienThoi;
        this.trangThai = trangThai;
        this.lyDoHuy = lyDoHuy;
    }

    public int getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(int maHoaDon) { this.maHoaDon = maHoaDon; }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(int maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public Integer getMaKhachHang() { return maKhachHang; }
    public void setMaKhachHang(Integer maKhachHang) { this.maKhachHang = maKhachHang; }

    public String getNgayLap() { return ngayLap; }
    public void setNgayLap(String ngayLap) { this.ngayLap = ngayLap; }

    public long getTongTienHang() { return tongTienHang; }
    public void setTongTienHang(long tongTienHang) { this.tongTienHang = tongTienHang; }

    public long getGiamGia() { return giamGia; }
    public void setGiamGia(long giamGia) { this.giamGia = giamGia; }

    public long getTongThanhToan() { return tongThanhToan; }
    public void setTongThanhToan(long tongThanhToan) { this.tongThanhToan = tongThanhToan; }

    public String getPhuongThucThanhToan() { return phuongThucThanhToan; }
    public void setPhuongThucThanhToan(String phuongThucThanhToan) { this.phuongThucThanhToan = phuongThucThanhToan; }

    public Long getTienKhachDua() { return tienKhachDua; }
    public void setTienKhachDua(Long tienKhachDua) { this.tienKhachDua = tienKhachDua; }

    public long getTienThoi() { return tienThoi; }
    public void setTienThoi(long tienThoi) { this.tienThoi = tienThoi; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getLyDoHuy() { return lyDoHuy; }
    public void setLyDoHuy(String lyDoHuy) { this.lyDoHuy = lyDoHuy; }

    public String getTenNhanVien() { return tenNhanVien; }
    public void setTenNhanVien(String tenNhanVien) { this.tenNhanVien = tenNhanVien; }

    public String getTenKhachHang() { return tenKhachHang; }
    public void setTenKhachHang(String tenKhachHang) { this.tenKhachHang = tenKhachHang; }

    public String getSdtKhachHang() { return sdtKhachHang; }
    public void setSdtKhachHang(String sdtKhachHang) { this.sdtKhachHang = sdtKhachHang; }

    public boolean isHoanThanh() {
        return "HOAN_THANH".equalsIgnoreCase(this.trangThai);
    }

    public boolean isDaHuy() {
        return "DA_HUY".equalsIgnoreCase(this.trangThai);
    }

    public String getFormattedId() {
        return String.format("HD%05d", maHoaDon);
    }

    @Override
    public String toString() {
        return getFormattedId() + " - " + ngayLap;
    }
}
