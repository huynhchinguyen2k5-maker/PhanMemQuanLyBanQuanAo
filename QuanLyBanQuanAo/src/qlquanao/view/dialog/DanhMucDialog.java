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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import qlquanao.model.DanhMucSanPham;
import qlquanao.service.DanhMucService;
import qlquanao.util.MessageUtil;

public class DanhMucDialog extends JDialog {
    private final JTextField txtCategoryName = new JTextField(18);
    private final JTextArea txtDescription = new JTextArea(4, 18);
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[]{"DANG_SU_DUNG", "NGUNG_SU_DUNG"});

    private final DanhMucService danhMucService = new DanhMucService();
    private DanhMucSanPham category;
    private boolean success = false;

    public DanhMucDialog(Frame parent, DanhMucSanPham category) {
        super(parent, category == null ? "Thêm Danh Mục Quần Áo" : "Cập Nhật Danh Mục", true);
        this.category = category;
        initUI();
        if (category != null) {
            populateData();
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setSize(480, 320);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        int row = 0;
        addFormRow(pnlForm, gbc, row++, "Tên danh mục (*):", txtCategoryName, labelFont);

        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        addFormRow(pnlForm, gbc, row++, "Mô tả phân loại:", new JScrollPane(txtDescription), labelFont);

        addFormRow(pnlForm, gbc, row++, "Trạng thái (*):", cboStatus, labelFont);

        add(pnlForm, BorderLayout.CENTER);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        JButton btnSave = new JButton("Lưu danh mục");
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
        txtCategoryName.setText(category.getTenDanhMuc());
        if (category.getMoTa() != null) txtDescription.setText(category.getMoTa());
        cboStatus.setSelectedItem(category.getTrangThai());
    }

    private void save() {
        try {
            boolean isNew = (category == null);
            if (isNew) {
                category = new DanhMucSanPham();
            }

            category.setTenDanhMuc(txtCategoryName.getText());
            category.setMoTa(txtDescription.getText().trim().isEmpty() ? null : txtDescription.getText().trim());
            category.setTrangThai((String) cboStatus.getSelectedItem());

            if (isNew) {
                danhMucService.createCategory(category);
                MessageUtil.showInfo(this, "Thêm danh mục mới thành công!");
            } else {
                danhMucService.updateCategory(category);
                MessageUtil.showInfo(this, "Cập nhật danh mục thành công!");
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
