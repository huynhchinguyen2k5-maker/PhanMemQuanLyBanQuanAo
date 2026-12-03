package qlquanao.view.frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import qlquanao.config.AppConfig;
import qlquanao.model.TaiKhoan;
import qlquanao.service.DangNhapService;
import qlquanao.util.MessageUtil;

public class DangNhapFrame extends JFrame {
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JCheckBox chkShowPassword = new JCheckBox("Hiện mật khẩu");
    private final JButton btnLogin = new JButton("ĐĂNG NHẬP");
    private final JButton btnExit = new JButton("Thoát");

    private final DangNhapService dangNhapService = new DangNhapService();

    public DangNhapFrame() {
        setTitle("Đăng Nhập - " + AppConfig.APP_NAME);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 380);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel pnlRoot = new JPanel(new BorderLayout(15, 15));
        pnlRoot.setBackground(Color.WHITE);
        pnlRoot.setBorder(BorderFactory.createEmptyBorder(25, 30, 20, 30));

        // Header Title
        JPanel pnlHeader = new JPanel(new GridLayout(2, 1, 4, 4));
        pnlHeader.setOpaque(false);

        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(30, 41, 59));

        JLabel lblSub = new JLabel("CN SHOP - THỜI TRANG & QUẦN ÁO", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSub.setForeground(new Color(37, 99, 235));

        pnlHeader.add(lblTitle);
        pnlHeader.add(lblSub);
        pnlRoot.add(pnlHeader, BorderLayout.NORTH);

        // Center: Form
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font fontBold = new Font("Segoe UI", Font.BOLD, 13);
        Font fontReg = new Font("Segoe UI", Font.PLAIN, 13);

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        JLabel lblUser = new JLabel("Tên đăng nhập:");
        lblUser.setFont(fontBold);
        pnlForm.add(lblUser, gbc);

        gbc.gridx = 1;
        txtUsername.setFont(fontReg);
        txtUsername.setPreferredSize(new Dimension(200, 30));
        pnlForm.add(txtUsername, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(fontBold);
        pnlForm.add(lblPass, gbc);

        gbc.gridx = 1;
        txtPassword.setFont(fontReg);
        txtPassword.setPreferredSize(new Dimension(200, 30));
        pnlForm.add(txtPassword, gbc);
        row++;

        gbc.gridx = 1; gbc.gridy = row;
        chkShowPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkShowPassword.setOpaque(false);
        chkShowPassword.addActionListener(e -> {
            if (chkShowPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
            }
        });
        pnlForm.add(chkShowPassword, gbc);

        pnlRoot.add(pnlForm, BorderLayout.CENTER);

        // Bottom: Action Buttons
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlButtons.setOpaque(false);

        btnLogin.setFont(fontBold);
        btnLogin.setBackground(new Color(37, 99, 235));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(140, 36));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnExit.setFont(fontReg);
        btnExit.setPreferredSize(new Dimension(90, 36));

        pnlButtons.add(btnExit);
        pnlButtons.add(btnLogin);
        pnlRoot.add(pnlButtons, BorderLayout.SOUTH);

        add(pnlRoot);

        // Key listeners for Enter key
        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    doLogin();
                }
            }
        };
        txtUsername.addKeyListener(enterListener);
        txtPassword.addKeyListener(enterListener);

        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        try {
            TaiKhoan user = dangNhapService.login(username, password);
            this.dispose();

            // Open MainFrame
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        } catch (Exception ex) {
            MessageUtil.showError(this, ex.getMessage());
        }
    }
}
