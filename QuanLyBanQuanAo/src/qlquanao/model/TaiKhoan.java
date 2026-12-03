package qlquanao.model;

public class TaiKhoan {
    private int maTaiKhoan;
    private String tenDangNhap;
    private String matKhauHash;
    private String hoTen;
    private String gioiTinh;
    private String ngaySinh;
    private String soDienThoai;
    private String email;
    private String diaChi;
    private String vaiTro; // QUANLY, NHANVIEN
    private String trangThai; // HOAT_DONG, KHOA
    private String ngayTao;

    public TaiKhoan() {}

    public TaiKhoan(int maTaiKhoan, String tenDangNhap, String matKhauHash, String hoTen, String gioiTinh,
                    String ngaySinh, String soDienThoai, String email, String diaChi,
                    String vaiTro, String trangThai, String ngayTao) {
        this.maTaiKhoan = maTaiKhoan;
        this.tenDangNhap = tenDangNhap;
        this.matKhauHash = matKhauHash;
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.diaChi = diaChi;
        this.vaiTro = vaiTro;
        this.trangThai = trangThai;
        this.ngayTao = ngayTao;
    }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(int maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getMatKhauHash() { return matKhauHash; }
    public void setMatKhauHash(String matKhauHash) { this.matKhauHash = matKhauHash; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public String getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(String ngaySinh) { this.ngaySinh = ngaySinh; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getNgayTao() { return ngayTao; }
    public void setNgayTao(String ngayTao) { this.ngayTao = ngayTao; }

    public boolean isQuanLy() {
        return "QUANLY".equalsIgnoreCase(this.vaiTro);
    }

    public boolean isHoatDong() {
        return "HOAT_DONG".equalsIgnoreCase(this.trangThai);
    }

    public String getFormattedId() {
        return String.format("TK%05d", maTaiKhoan);
    }

    @Override
    public String toString() {
        return hoTen + " (" + tenDangNhap + ")";
    }
}
