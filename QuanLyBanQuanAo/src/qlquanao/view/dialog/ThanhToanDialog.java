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
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import qlquanao.util.MessageUtil;
import qlquanao.util.MoneyUtil;

public class ThanhToanDialog extends JDialog {
    private final long tongTienHang;
    private final long giamGia;
    private final long tongThanhToan;

    private final JRadioButton radTienMat = new JRadioButton("Tiền mặt", true);
    private final JRadioButton radChuyenKhoan = new JRadioButton("Chuyển khoản ngân hàng");
    private final JTextField txtTienKhachDua = new JTextField(15);
    private final JLabel lblTienThoi = new JLabel("0 đ");
    private final JCheckBox chkConfirmedTransfer = new JCheckBox("Xác nhận đã nhận đủ tiền chuyển khoản vào tài khoản");

    private final JButton btnConfirm = new JButton("Xác nhận thanh toán");
    private boolean confirmed = false;
    private String paymentMethod = "TIEN_MAT";
    private Long tienKhachDua = null;
    private long tienThoi = 0;

    public ThanhToanDialog(Frame parent, long tongTienHang, long giamGia, long tongThanhToan) {
        super(parent, "Xác Nhận Thanh Toán Đơn Hàng", true);
        this.tongTienHang = tongTienHang;
        this.giamGia = giamGia;
        this.tongThanhToan = tongThanhToan;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setSize(520, 440);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel pnlCenter = new JPanel(new GridBagLayout());
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font fontBold = new Font("Segoe UI", Font.BOLD, 14);
        Font fontRegular = new Font("Segoe UI", Font.PLAIN, 13);

        int row = 0;

        // Tổng tiền hàng
        gbc.gridx = 0; gbc.gridy = row;
        pnlCenter.add(new JLabel("Tổng tiền hàng:"), gbc);
        gbc.gridx = 1;
        JLabel lblHang = new JLabel(MoneyUtil.formatVN(tongTienHang));
        lblHang.setFont(fontRegular);
        pnlCenter.add(lblHang, gbc);
        row++;

        // Giảm giá
        gbc.gridx = 0; gbc.gridy = row;
        pnlCenter.add(new JLabel("Giảm giá hóa đơn:"), gbc);
        gbc.gridx = 1;
        JLabel lblGiam = new JLabel("-" + MoneyUtil.formatVN(giamGia));
        lblGiam.setFont(fontRegular);
        lblGiam.setForeground(new Color(220, 38, 38));
        pnlCenter.add(lblGiam, gbc);
        row++;

        // CẦN THANH TOÁN
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lblCanThu = new JLabel("CẦN THANH TOÁN:");
        lblCanThu.setFont(fontBold);
        pnlCenter.add(lblCanThu, gbc);
        gbc.gridx = 1;
        JLabel lblThanhToan = new JLabel(MoneyUtil.formatVN(tongThanhToan));
        lblThanhToan.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblThanhToan.setForeground(new Color(37, 99, 235));
        pnlCenter.add(lblThanhToan, gbc);
        row++;

        // Phương thức thanh toán
        gbc.gridx = 0; gbc.gridy = row;
        pnlCenter.add(new JLabel("Phương thức:"), gbc);
        gbc.gridx = 1;
        JPanel pnlRad = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ButtonGroup bg = new ButtonGroup();
        bg.add(radTienMat);
        bg.add(radChuyenKhoan);
        pnlRad.add(radTienMat);
        pnlRad.add(radChuyenKhoan);
        pnlCenter.add(pnlRad, gbc);
        row++;

        // Tiền khách đưa
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lblDua = new JLabel("Tiền khách đưa (VNĐ):");
        lblDua.setFont(fontBold);
        pnlCenter.add(lblDua, gbc);
        gbc.gridx = 1;
        txtTienKhachDua.setText(String.valueOf(tongThanhToan));
        txtTienKhachDua.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pnlCenter.add(txtTienKhachDua, gbc);
        row++;

        // Tiền thối lại
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lblThoiTitle = new JLabel("Tiền thối lại cho khách:");
        lblThoiTitle.setFont(fontBold);
        pnlCenter.add(lblThoiTitle, gbc);
        gbc.gridx = 1;
        lblTienThoi.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTienThoi.setForeground(new Color(16, 185, 129));
        pnlCenter.add(lblTienThoi, gbc);
        row++;

        // Checkbox xác nhận chuyển khoản
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        chkConfirmedTransfer.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        chkConfirmedTransfer.setForeground(new Color(37, 99, 235));
        chkConfirmedTransfer.setVisible(false);
        pnlCenter.add(chkConfirmedTransfer, gbc);

        add(pnlCenter, BorderLayout.CENTER);

        // Buttons
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        btnConfirm.setBackground(new Color(16, 185, 129));
        btnConfirm.setForeground(Color.WHITE);
        btnConfirm.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnConfirm.setFocusPainted(false);

        JButton btnCancel = new JButton("Hủy");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        pnlButtons.add(btnCancel);
        pnlButtons.add(btnConfirm);
        add(pnlButtons, BorderLayout.SOUTH);

        // Events
        radTienMat.addActionListener(e -> updateMode(true));
        radChuyenKhoan.addActionListener(e -> updateMode(false));

        txtTienKhachDua.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                calculateChange();
            }
        });

        btnConfirm.addActionListener(e -> confirmCheckout());
        btnCancel.addActionListener(e -> dispose());

        calculateChange();
    }

    private void updateMode(boolean isCash) {
        txtTienKhachDua.setEnabled(isCash);
        chkConfirmedTransfer.setVisible(!isCash);
        if (!isCash) {
            lblTienThoi.setText("0 đ");
        } else {
            calculateChange();
        }
    }

    private void calculateChange() {
        if (!radTienMat.isSelected()) return;
        long dua = MoneyUtil.parseMoney(txtTienKhachDua.getText());
        long diff = dua - tongThanhToan;
        if (diff >= 0) {
            lblTienThoi.setText(MoneyUtil.formatVN(diff));
            lblTienThoi.setForeground(new Color(16, 185, 129));
        } else {
            lblTienThoi.setText("Còn thiếu: " + MoneyUtil.formatVN(Math.abs(diff)));
            lblTienThoi.setForeground(new Color(220, 38, 38));
        }
    }

    private void confirmCheckout() {
        if (radTienMat.isSelected()) {
            paymentMethod = "TIEN_MAT";
            long dua = MoneyUtil.parseMoney(txtTienKhachDua.getText());
            if (dua < tongThanhToan) {
                MessageUtil.showError(this, "Tiền khách đưa chưa đủ (Còn thiếu " + MoneyUtil.formatVN(tongThanhToan - dua) + ")");
                return;
            }
            tienKhachDua = dua;
            tienThoi = dua - tongThanhToan;
        } else {
            paymentMethod = "CHUYEN_KHOAN";
            if (!chkConfirmedTransfer.isSelected()) {
                MessageUtil.showWarning(this, "Vui lòng xác nhận đã nhận được tiền chuyển khoản trước khi hoàn tất!");
                return;
            }
            tienKhachDua = null;
            tienThoi = 0;
        }

        // Chặn bấm hai lần (E07 / T23)
        btnConfirm.setEnabled(false);
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public Long getTienKhachDua() {
        return tienKhachDua;
    }

    public long getTienThoi() {
        return tienThoi;
    }
}
