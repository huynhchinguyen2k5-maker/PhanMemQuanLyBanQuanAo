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
import javax.swing.JTextField;
import qlquanao.model.BienTheSanPham;
import qlquanao.service.SanPhamService;
import qlquanao.util.MoneyUtil;
import qlquanao.util.MessageUtil;

public class BienTheDialog extends JDialog {
    private final JComboBox<String> cboSize = new JComboBox<>(new String[]{
        "XS", "S", "M", "L", "XL", "XXL", "28", "29", "30", "31", "32", "33", "34", "FREE"
    });
    private final JComboBox<String> cboColor = new JComboBox<>(new String[]{
        "Trắng", "Đen", "Xanh Navy", "Xanh nhạt", "Xám", "Đỏ", "Be", "Nâu", "Vàng", "Hồng", "Tím", "Cam"
    });
    private final JTextField txtImportPrice = new JTextField(18);
    private final JTextField txtSalePrice = new JTextField(18);
    private final JTextField txtMinStock = new JTextField("5", 18);
    private final JTextField txtBarcode = new JTextField(18);

    private final SanPhamService sanPhamService = new SanPhamService();
    private final int productId;
    private BienTheSanPham variant;
    private boolean success = false;

    public BienTheDialog(Frame parent, int productId, BienTheSanPham variant) {
        super(parent, variant == null ? "Thêm Biến Thể (Size / Màu)" : "Cập Nhật Biến Thể", true);
        this.productId = productId;
        this.variant = variant;
        cboSize.setEditable(true);
        cboColor.setEditable(true);
        initUI();
        if (variant != null) {
            populateData();
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setSize(480, 380);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);
        int row = 0;

        addFormRow(pnlForm, gbc, row++, "Kích cỡ / Size (*):", cboSize, labelFont);
        addFormRow(pnlForm, gbc, row++, "Màu sắc (*):", cboColor, labelFont);
        addFormRow(pnlForm, gbc, row++, "Giá nhập (VNĐ) (*):", txtImportPrice, labelFont);
        addFormRow(pnlForm, gbc, row++, "Giá bán (VNĐ) (*):", txtSalePrice, labelFont);
        addFormRow(pnlForm, gbc, row++, "Mức tồn tối thiểu (*):", txtMinStock, labelFont);
        addFormRow(pnlForm, gbc, row++, "Mã vạch (Barcode):", txtBarcode, labelFont);

        add(pnlForm, BorderLayout.CENTER);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        JButton btnSave = new JButton("Lưu biến thể");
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
        cboSize.setSelectedItem(variant.getKichCo());
        cboColor.setSelectedItem(variant.getMauSac());
        txtImportPrice.setText(String.valueOf(variant.getGiaNhap()));
        txtSalePrice.setText(String.valueOf(variant.getGiaBan()));
        txtMinStock.setText(String.valueOf(variant.getMucTonToiThieu()));
        if (variant.getMaVach() != null) txtBarcode.setText(variant.getMaVach());
    }

    private void save() {
        try {
            boolean isNew = (variant == null);
            if (isNew) {
                variant = new BienTheSanPham();
                variant.setMaSanPham(productId);
            }

            String size = (String) cboSize.getSelectedItem();
            String color = (String) cboColor.getSelectedItem();

            long giaNhap = MoneyUtil.parseMoney(txtImportPrice.getText());
            long giaBan = MoneyUtil.parseMoney(txtSalePrice.getText());
            int minStock = Integer.parseInt(txtMinStock.getText().trim());

            variant.setKichCo(size);
            variant.setMauSac(color);
            variant.setGiaNhap(giaNhap);
            variant.setGiaBan(giaBan);
            variant.setMucTonToiThieu(minStock);
            variant.setMaVach(txtBarcode.getText().trim().isEmpty() ? null : txtBarcode.getText().trim());

            if (isNew) {
                sanPhamService.createVariant(variant);
                MessageUtil.showInfo(this, "Thêm biến thể mới thành công!\nTồn ban đầu là 0. Bạn hãy vào 'Nhập & Điều chỉnh kho' để nhập hàng.");
            } else {
                sanPhamService.updateVariant(variant);
                MessageUtil.showInfo(this, "Cập nhật biến thể thành công!");
            }
            success = true;
            dispose();
        } catch (NumberFormatException nfe) {
            MessageUtil.showError(this, "Định dạng số không hợp lệ. Vui lòng kiểm tra giá và mức tồn tối thiểu");
        } catch (Exception ex) {
            MessageUtil.showError(this, ex.getMessage());
        }
    }

    public boolean isSuccess() {
        return success;
    }
}
