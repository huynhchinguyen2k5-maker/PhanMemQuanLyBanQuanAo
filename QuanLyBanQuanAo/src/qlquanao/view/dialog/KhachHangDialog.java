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
import qlquanao.model.KhachHang;
import qlquanao.service.KhachHangService;
import qlquanao.util.MessageUtil;

public class KhachHangDialog extends JDialog {
    private final JTextField txtFullName = new JTextField(18);
    private final JTextField txtPhone = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtAddress = new JTextField(18);
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[]{"HOAT_DONG", "NGUNG_HOAT_DONG"});

    private final KhachHangService khachHangService = new KhachHangService();
    private KhachHang customer;
    private boolean success = false;

    public KhachHangDialog(Frame parent, KhachHang customer) {
        super(parent, customer == null ? "Thêm Khách Hàng Mới" : "Cập Nhật Thông Tin Khách Hàng", true);
        this.customer = customer;
        initUI();
        if (customer != null) {
            populateData();
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setSize(480, 360);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);

        int row = 0;
        addFormRow(pnlForm, gbc, row++, "Họ và tên (*):", txtFullName, labelFont);
        addFormRow(pnlForm, gbc, row++, "Số điện thoại (*):", txtPhone, labelFont);
        addFormRow(pnlForm, gbc, row++, "Email:", txtEmail, labelFont);
        addFormRow(pnlForm, gbc, row++, "Địa chỉ:", txtAddress, labelFont);
        addFormRow(pnlForm, gbc, row++, "Trạng thái (*):", cboStatus, labelFont);

        add(pnlForm, BorderLayout.CENTER);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        JButton btnSave = new JButton("Lưu khách hàng");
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
        txtFullName.setText(customer.getHoTen());
        txtPhone.setText(customer.getSoDienThoai());
        if (customer.getEmail() != null) txtEmail.setText(customer.getEmail());
        if (customer.getDiaChi() != null) txtAddress.setText(customer.getDiaChi());
        cboStatus.setSelectedItem(customer.getTrangThai());
    }

    private void save() {
        try {
            boolean isNew = (customer == null);
            if (isNew) {
                customer = new KhachHang();
            }

            customer.setHoTen(txtFullName.getText());
            customer.setSoDienThoai(txtPhone.getText());
            customer.setEmail(txtEmail.getText().trim().isEmpty() ? null : txtEmail.getText().trim());
            customer.setDiaChi(txtAddress.getText().trim().isEmpty() ? null : txtAddress.getText().trim());
            customer.setTrangThai((String) cboStatus.getSelectedItem());

            if (isNew) {
                khachHangService.createCustomer(customer);
                MessageUtil.showInfo(this, "Thêm khách hàng mới thành công!");
            } else {
                khachHangService.updateCustomer(customer);
                MessageUtil.showInfo(this, "Cập nhật khách hàng thành công!");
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

    public KhachHang getCustomer() {
        return customer;
    }
}
