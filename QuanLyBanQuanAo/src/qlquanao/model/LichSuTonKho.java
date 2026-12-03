package qlquanao.model;

public class LichSuTonKho {
    private int maLichSu;
    private int maBienThe;
    private int maTaiKhoan;
    private String thoiGian;
    private String loaiGiaoDich; // NHAP_BAN_DAU, NHAP_THEM, BAN_HANG, DIEU_CHINH_TANG, DIEU_CHINH_GIAM, HOAN_KHO
    private int soLuongThayDoi;
    private int tonTruoc;
    private int tonSau;
    private Integer maHoaDon;
    private String ghiChu;

    // Thuộc tính phụ trợ hiển thị
    private String tenSanPham;
    private String kichCo;
    private String mauSac;
    private String tenNhanVien;

    public LichSuTonKho() {}

    public LichSuTonKho(int maLichSu, int maBienThe, int maTaiKhoan, String thoiGian,
                        String loaiGiaoDich, int soLuongThayDoi, int tonTruoc, int tonSau,
                        Integer maHoaDon, String ghiChu) {
        this.maLichSu = maLichSu;
        this.maBienThe = maBienThe;
        this.maTaiKhoan = maTaiKhoan;
        this.thoiGian = thoiGian;
        this.loaiGiaoDich = loaiGiaoDich;
        this.soLuongThayDoi = soLuongThayDoi;
        this.tonTruoc = tonTruoc;
        this.tonSau = tonSau;
        this.maHoaDon = maHoaDon;
        this.ghiChu = ghiChu;
    }

    public int getMaLichSu() { return maLichSu; }
    public void setMaLichSu(int maLichSu) { this.maLichSu = maLichSu; }

    public int getMaBienThe() { return maBienThe; }
    public void setMaBienThe(int maBienThe) { this.maBienThe = maBienThe; }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(int maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public String getThoiGian() { return thoiGian; }
    public void setThoiGian(String thoiGian) { this.thoiGian = thoiGian; }

    public String getLoaiGiaoDich() { return loaiGiaoDich; }
    public void setLoaiGiaoDich(String loaiGiaoDich) { this.loaiGiaoDich = loaiGiaoDich; }

    public int getSoLuongThayDoi() { return soLuongThayDoi; }
    public void setSoLuongThayDoi(int soLuongThayDoi) { this.soLuongThayDoi = soLuongThayDoi; }

    public int getTonTruoc() { return tonTruoc; }
    public void setTonTruoc(int tonTruoc) { this.tonTruoc = tonTruoc; }

    public int getTonSau() { return tonSau; }
    public void setTonSau(int tonSau) { this.tonSau = tonSau; }

    public Integer getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Integer maHoaDon) { this.maHoaDon = maHoaDon; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }

    public String getKichCo() { return kichCo; }
    public void setKichCo(String kichCo) { this.kichCo = kichCo; }

    public String getMauSac() { return mauSac; }
    public void setMauSac(String mauSac) { this.mauSac = mauSac; }

    public String getTenNhanVien() { return tenNhanVien; }
    public void setTenNhanVien(String tenNhanVien) { this.tenNhanVien = tenNhanVien; }

    public String getTenLoaiGiaoDichVN() {
        switch (loaiGiaoDich) {
            case "NHAP_BAN_DAU": return "Nhập ban đầu";
            case "NHAP_THEM": return "Nhập thêm";
            case "BAN_HANG": return "Bán hàng";
            case "DIEU_CHINH_TANG": return "Điều chỉnh tăng";
            case "DIEU_CHINH_GIAM": return "Điều chỉnh giảm";
            case "HOAN_KHO": return "Hoàn kho";
            default: return loaiGiaoDich;
        }
    }

    public String getFormattedId() {
        return String.format("LS%05d", maLichSu);
    }
}
