package qlquanao.model;

public class KhachHang {
    private int maKhachHang;
    private String hoTen;
    private String soDienThoai;
    private String email;
    private String diaChi;
    private String ngayTao;
    private String trangThai; // HOAT_DONG, NGUNG_HOAT_DONG

    public KhachHang() {}

    public KhachHang(int maKhachHang, String hoTen, String soDienThoai, String email, String diaChi, String ngayTao, String trangThai) {
        this.maKhachHang = maKhachHang;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.diaChi = diaChi;
        this.ngayTao = ngayTao;
        this.trangThai = trangThai;
    }

    public int getMaKhachHang() { return maKhachHang; }
    public void setMaKhachHang(int maKhachHang) { this.maKhachHang = maKhachHang; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getNgayTao() { return ngayTao; }
    public void setNgayTao(String ngayTao) { this.ngayTao = ngayTao; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public boolean isHoatDong() {
        return "HOAT_DONG".equalsIgnoreCase(this.trangThai);
    }

    public String getFormattedId() {
        return String.format("KH%05d", maKhachHang);
    }

    @Override
    public String toString() {
        return hoTen + " - " + soDienThoai;
    }
}
