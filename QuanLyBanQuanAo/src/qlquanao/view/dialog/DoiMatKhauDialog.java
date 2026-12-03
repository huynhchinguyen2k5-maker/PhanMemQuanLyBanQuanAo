package qlquanao.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import qlquanao.model.TaiKhoan;
import qlquanao.service.DangNhapService;
import qlquanao.util.MessageUtil;

public class DoiMatKhauDialog extends JDialog {
    private final JPasswordField txtOldPassword = new JPasswordField(20);
    private final JPasswordField txtNewPassword = new JPasswordField(20);
    private final JPasswordField txtConfirmPassword = new JPasswordField(20);
    private final DangNhapService dangNhapService = new DangNhapService();

    public DoiMatKhauDialog(Frame parent) {
        super(parent, "Đổi Mật Khẩu", true);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setSize(420, 260);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblOld = new JLabel("Mật khẩu hiện tại:");
        lblOld.setFont(labelFont);
        pnlForm.add(lblOld, gbc);

        gbc.gridx = 1;
        pnlForm.add(txtOldPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblNew = new JLabel("Mật khẩu mới:");
        lblNew.setFont(labelFont);
        pnlForm.add(lblNew, gbc);

        gbc.gridx = 1;
        pnlForm.add(txtNewPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblConfirm = new JLabel("Xác nhận mật khẩu:");
        lblConfirm.setFont(labelFont);
        pnlForm.add(lblConfirm, gbc);

        gbc.gridx = 1;
        pnlForm.add(txtConfirmPassword, gbc);

        add(pnlForm, BorderLayout.CENTER);

        // Buttons
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        JButton btnSave = new JButton("Lưu thay đổi");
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

    private void save() {
        TaiKhoan current = DangNhapService.getCurrentUser();
        if (current == null) {
            MessageUtil.showError(this, "Phiên đăng nhập đã hết hạn");
            dispose();
            return;
        }

        String oldPass = new String(txtOldPassword.getPassword());
        String newPass = new String(txtNewPassword.getPassword());
        String confirmPass = new String(txtConfirmPassword.getPassword());

        try {
            dangNhapService.changePassword(current.getMaTaiKhoan(), oldPass, newPass, confirmPass);
            MessageUtil.showInfo(this, "Đổi mật khẩu thành công!");
            dispose();
        } catch (Exception ex) {
            MessageUtil.showError(this, ex.getMessage());
        }
    }
}
