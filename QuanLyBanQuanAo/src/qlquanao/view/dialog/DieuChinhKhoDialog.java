package qlquanao.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import qlquanao.model.BienTheSanPham;
import qlquanao.model.TaiKhoan;
import qlquanao.service.DangNhapService;
import qlquanao.service.TonKhoService;
import qlquanao.util.MessageUtil;

public class DieuChinhKhoDialog extends JDialog {
    private final BienTheSanPham variant;
    private final TonKhoService tonKhoService = new TonKhoService();

    private final JComboBox<String> cboType = new JComboBox<>(new String[]{
        "Nhập thêm hàng", "Điều chỉnh tăng (Kiểm kê)", "Điều chỉnh giảm (Kiểm kê)", "Nhập tồn ban đầu"
    });
    private final JTextField txtQuantity = new JTextField("1", 15);
    private final JLabel lblTonHienTai = new JLabel();
    private final JLabel lblTonDuKien = new JLabel();
    private final JTextArea txtReason = new JTextArea(3, 15);

    private boolean success = false;

    public DieuChinhKhoDialog(Frame parent, BienTheSanPham variant) {
        super(parent, "Nhập Hàng & Điều Chỉnh Kho - " + variant.getFormattedId(), true);
        this.variant = variant;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setSize(500, 420);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font fontBold = new Font("Segoe UI", Font.BOLD, 13);
        Font fontRegular = new Font("Segoe UI", Font.PLAIN, 13);

        int row = 0;

        // Info
        addFormRow(pnlForm, gbc, row++, "Sản phẩm:", new JLabel(variant.getTenSanPham()), fontBold);
        addFormRow(pnlForm, gbc, row++, "Size / Màu sắc:", new JLabel(variant.getKichCo() + " / " + variant.getMauSac()), fontBold);

        lblTonHienTai.setText(String.valueOf(variant.getSoLuongTon()));
        lblTonHienTai.setFont(fontBold);
        lblTonHienTai.setForeground(new Color(37, 99, 235));
        addFormRow(pnlForm, gbc, row++, "Tồn kho hiện tại:", lblTonHienTai, fontBold);

        addFormRow(pnlForm, gbc, row++, "Loại thao tác (*):", cboType, fontBold);
        addFormRow(pnlForm, gbc, row++, "Số lượng (*):", txtQuantity, fontBold);

        lblTonDuKien.setFont(new Font("Segoe UI", Font.BOLD, 15));
        addFormRow(pnlForm, gbc, row++, "Tồn kho dự kiến:", lblTonDuKien, fontBold);

        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        addFormRow(pnlForm, gbc, row++, "Lý do / Ghi chú (*):", new JScrollPane(txtReason), fontBold);

        add(pnlForm, BorderLayout.CENTER);

        // Buttons
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        JButton btnConfirm = new JButton("Xác nhận cập nhật");
        btnConfirm.setBackground(new Color(16, 185, 129));
        btnConfirm.setForeground(Color.WHITE);
        btnConfirm.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnConfirm.setFocusPainted(false);

        JButton btnCancel = new JButton("Hủy bỏ");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        btnConfirm.addActionListener(e -> confirmUpdate());
        btnCancel.addActionListener(e -> dispose());

        pnlButtons.add(btnCancel);
        pnlButtons.add(btnConfirm);
        add(pnlButtons, BorderLayout.SOUTH);

        // Calculate expected stock on changes
        cboType.addActionListener(e -> updateExpectedStock());
        txtQuantity.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updateExpectedStock();
            }
        });

        updateExpectedStock();
    }

    private void addFormRow(JPanel pnl, GridBagConstraints gbc, int row, String label, java.awt.Component comp, Font font) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(font);
        pnl.add(lbl, gbc);

        gbc.gridx = 1;
        pnl.add(comp, gbc);
    }

    private void updateExpectedStock() {
        int current = variant.getSoLuongTon();
        int qty = 0;
        try {
            qty = Integer.parseInt(txtQuantity.getText().trim());
        } catch (NumberFormatException ignored) {}

        int sel = cboType.getSelectedIndex();
        int expected = current;

        if (sel == 0) { // Nhập thêm
            expected = current + qty;
        } else if (sel == 1) { // Điều chỉnh tăng
            expected = current + qty;
        } else if (sel == 2) { // Điều chỉnh giảm
            expected = current - qty;
        } else if (sel == 3) { // Nhập tồn ban đầu
            expected = current + qty;
        }

        if (expected < 0) {
            lblTonDuKien.setText(expected + " (LỖI: Tồn không được âm)");
            lblTonDuKien.setForeground(new Color(220, 38, 38));
        } else {
            lblTonDuKien.setText(String.valueOf(expected));
            lblTonDuKien.setForeground(new Color(16, 185, 129));
        }
    }

    private void confirmUpdate() {
        TaiKhoan user = DangNhapService.getCurrentUser();
        if (user == null) {
            MessageUtil.showError(this, "Phiên đăng nhập không hợp lệ");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(txtQuantity.getText().trim());
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            MessageUtil.showError(this, "Số lượng phải là số nguyên dương lớn hơn 0");
            return;
        }

        String reason = txtReason.getText().trim();
        int sel = cboType.getSelectedIndex();

        try {
            if (sel == 0) {
                tonKhoService.importAdditionalStock(variant.getMaBienThe(), qty, user.getMaTaiKhoan(), reason.isEmpty() ? null : reason);
            } else if (sel == 1) {
                tonKhoService.adjustStock(variant.getMaBienThe(), qty, true, user.getMaTaiKhoan(), reason);
            } else if (sel == 2) {
                tonKhoService.adjustStock(variant.getMaBienThe(), qty, false, user.getMaTaiKhoan(), reason);
            } else if (sel == 3) {
                tonKhoService.importInitialStock(variant.getMaBienThe(), qty, user.getMaTaiKhoan(), reason.isEmpty() ? null : reason);
            }

            MessageUtil.showInfo(this, "Cập nhật tồn kho thành công!");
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
