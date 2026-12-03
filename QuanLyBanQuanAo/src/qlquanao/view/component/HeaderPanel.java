package qlquanao.view.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import qlquanao.config.AppConfig;
import qlquanao.model.TaiKhoan;
import qlquanao.service.DangNhapService;
import qlquanao.util.DateUtil;

public class HeaderPanel extends JPanel {
    public interface HeaderActionListener {
        void onChangePassword();
        void onLogout();
    }

    private final JLabel lblUserInfo;
    private HeaderActionListener listener;

    public HeaderPanel(HeaderActionListener listener) {
        this.listener = listener;
        setLayout(new BorderLayout());
        setBackground(new Color(15, 23, 42)); // Modern slate dark
        setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        // Left: App brand
        JLabel lblBrand = new JLabel(AppConfig.APP_NAME);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrand.setForeground(Color.WHITE);
        add(lblBrand, BorderLayout.WEST);

        // Right: User info & Action buttons
        JPanel pnlRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlRight.setOpaque(false);

        lblUserInfo = new JLabel();
        lblUserInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUserInfo.setForeground(new Color(226, 232, 240));
        updateUserInfo();
        pnlRight.add(lblUserInfo);

        JButton btnChangePass = new JButton("Đổi mật khẩu");
        styleHeaderButton(btnChangePass, new Color(51, 65, 85));
        btnChangePass.addActionListener(e -> {
            if (this.listener != null) this.listener.onChangePassword();
        });
        pnlRight.add(btnChangePass);

        JButton btnLogout = new JButton("Đăng xuất");
        styleHeaderButton(btnLogout, new Color(220, 38, 38));
        btnLogout.addActionListener(e -> {
            if (this.listener != null) this.listener.onLogout();
        });
        pnlRight.add(btnLogout);

        add(pnlRight, BorderLayout.EAST);
    }

    public void updateUserInfo() {
        TaiKhoan user = DangNhapService.getCurrentUser();
        if (user != null) {
            String roleName = user.isQuanLy() ? "Quản lý" : "Nhân viên";
            lblUserInfo.setText("Xin chào: " + user.getHoTen() + " (" + roleName + ") | " + DateUtil.nowDateString());
        } else {
            lblUserInfo.setText("");
        }
    }

    private void styleHeaderButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
