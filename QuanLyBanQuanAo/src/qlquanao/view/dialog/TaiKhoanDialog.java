package qlquanao.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import qlquanao.model.TaiKhoan;
import qlquanao.service.TaiKhoanService;
import qlquanao.util.DateUtil;
import qlquanao.util.MessageUtil;

public class TaiKhoanDialog extends JDialog {
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JTextField txtFullName = new JTextField(18);
    private final JComboBox<String> cboGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
    private final JTextField txtBirthday = new JTextField(18);
    private final JTextField txtPhone = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtAddress = new JTextField(18);
    private final JComboBox<String> cboRole = new JComboBox<>(new String[]{"QUANLY", "NHANVIEN"});
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[]{"HOAT_DONG", "KHOA"});

    private final TaiKhoanService taiKhoanService = new TaiKhoanService();
    private TaiKhoan account;
    private boolean success = false;

    public TaiKhoanDialog(Frame parent, TaiKhoan account) {
        super(parent, account == null ? "Thêm Nhân Viên / Tài Khoản" : "Cập Nhật Tài Khoản", true);
        this.account = account;
        initUI();
        if (account != null) {
            populateData();
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setSize(520, 500);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        int row = 0;
        addFormRow(pnlForm, gbc, row++, "Tên đăng nhập (*):", txtUsername, labelFont);
        if (account == null) {
            addFormRow(pnlForm, gbc, row++, "Mật khẩu ban đầu (*):", txtPassword, labelFont);
        }
        addFormRow(pnlForm, gbc, row++, "Họ và tên (*):", txtFullName, labelFont);
        addFormRow(pnlForm, gbc, row++, "Giới tính:", cboGender, labelFont);
        addFormRow(pnlForm, gbc, row++, "Ngày sinh (yyyy-MM-dd):", txtBirthday, labelFont);
        addFormRow(pnlForm, gbc, row++, "Số điện thoại (*):", txtPhone, labelFont);
        addFormRow(pnlForm, gbc, row++, "Email:", txtEmail, labelFont);
        addFormRow(pnlForm, gbc, row++, "Địa chỉ:", txtAddress, labelFont);
        addFormRow(pnlForm, gbc, row++, "Vai trò (*):", cboRole, labelFont);
        addFormRow(pnlForm, gbc, row++, "Trạng thái (*):", cboStatus, labelFont);

        add(pnlForm, BorderLayout.CENTER);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        JButton btnSave = new JButton("Lưu tài khoản");
        btnSave.setBackground(new Color(37, 99, 235));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSave.setFocusPainted(false);

        JButton btnCancel = new JButton("Hủy bỏ");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());

        pnlButtons.add(btnCancel);
        pnlButtons.add(btnSave);
        add(pnlButtons, BorderLayout.SOUTH);
    }

    private void addFormRow(JPanel pnl, GridBagConstraints gbc, int row, String label, java.awt.Component comp, Font font) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(font);
        pnl.add(lbl, gbc);

        gbc.gridx = 1;
        pnl.add(comp, gbc);
    }

    private void populateData() {
        txtUsername.setText(account.getTenDangNhap());
        txtUsername.setEnabled(false); // Không sửa username
        txtFullName.setText(account.getHoTen());
        if (account.getGioiTinh() != null) cboGender.setSelectedItem(account.getGioiTinh());
        if (account.getNgaySinh() != null) txtBirthday.setText(account.getNgaySinh());
        txtPhone.setText(account.getSoDienThoai());
        if (account.getEmail() != null) txtEmail.setText(account.getEmail());
        if (account.getDiaChi() != null) txtAddress.setText(account.getDiaChi());
        cboRole.setSelectedItem(account.getVaiTro());
        cboStatus.setSelectedItem(account.getTrangThai());
    }

    private void save() {
        try {
            boolean isNew = (account == null);
            if (isNew) {
                account = new TaiKhoan();
                account.setTenDangNhap(txtUsername.getText());
            }

            account.setHoTen(txtFullName.getText());
            account.setGioiTinh((String) cboGender.getSelectedItem());
            account.setNgaySinh(txtBirthday.getText().trim().isEmpty() ? null : txtBirthday.getText().trim());
            account.setSoDienThoai(txtPhone.getText());
            account.setEmail(txtEmail.getText().trim().isEmpty() ? null : txtEmail.getText().trim());
            account.setDiaChi(txtAddress.getText().trim().isEmpty() ? null : txtAddress.getText().trim());
            account.setVaiTro((String) cboRole.getSelectedItem());
            account.setTrangThai((String) cboStatus.getSelectedItem());

            if (isNew) {
                String plainPass = new String(txtPassword.getPassword());
                taiKhoanService.createAccount(account, plainPass);
                MessageUtil.showInfo(this, "Thêm mới tài khoản thành công!");
            } else {
                taiKhoanService.updateAccount(account);
                MessageUtil.showInfo(this, "Cập nhật tài khoản thành công!");
            }
            success = true;
            dispose();
        } catch (Exception ex) {
            MessageUtil.showError(this, ex.getMessage());
        }
    }

    public boolean isSuccess() {
        return success;
    }
}
