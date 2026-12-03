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
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import qlquanao.model.DanhMucSanPham;
import qlquanao.model.SanPham;
import qlquanao.service.DanhMucService;
import qlquanao.service.SanPhamService;
import qlquanao.util.FileUtil;
import qlquanao.util.ImageUtil;
import qlquanao.util.MessageUtil;

public class SanPhamDialog extends JDialog {
    private final JComboBox<DanhMucSanPham> cboCategory = new JComboBox<>();
    private final JTextField txtProductName = new JTextField(18);
    private final JTextField txtBrand = new JTextField(18);
    private final JComboBox<String> cboMaterial = new JComboBox<>(new String[]{
        "Cotton 100%", "Cotton pha Linen", "Jean Denim", "Kaki cao cấp", "Polyester", "Lụa / Voan", "Nỉ / Len", "Khác"
    });
    private final JTextArea txtDescription = new JTextArea(3, 18);
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[]{"DANG_BAN", "NGUNG_BAN"});

    private final JLabel lblImagePreview = new JLabel();
    private String selectedImagePath = null;
    private File chosenImageFile = null;

    private final SanPhamService sanPhamService = new SanPhamService();
    private final DanhMucService danhMucService = new DanhMucService();
    private SanPham product;
    private boolean success = false;

    public SanPhamDialog(Frame parent, SanPham product) {
        super(parent, product == null ? "Thêm Mẫu Quần Áo Mới" : "Cập Nhật Thông Tin Sản Phẩm", true);
        this.product = product;
        loadCategories();
        initUI();
        if (product != null) {
            populateData();
        }
    }

    private void loadCategories() {
        try {
            List<DanhMucSanPham> list = danhMucService.getActiveCategories();
            cboCategory.removeAllItems();
            for (DanhMucSanPham dm : list) {
                cboCategory.addItem(dm);
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tải danh mục: " + e.getMessage());
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setSize(650, 480);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel pnlCenter = new JPanel(new BorderLayout(15, 15));
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        // Left: Form Inputs
        JPanel pnlForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);
        int row = 0;

        addFormRow(pnlForm, gbc, row++, "Danh mục (*):", cboCategory, labelFont);
        addFormRow(pnlForm, gbc, row++, "Tên mẫu quần áo (*):", txtProductName, labelFont);
        addFormRow(pnlForm, gbc, row++, "Thương hiệu:", txtBrand, labelFont);
        addFormRow(pnlForm, gbc, row++, "Chất liệu:", cboMaterial, labelFont);

        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        addFormRow(pnlForm, gbc, row++, "Mô tả chi tiết:", new JScrollPane(txtDescription), labelFont);
        addFormRow(pnlForm, gbc, row++, "Trạng thái (*):", cboStatus, labelFont);

        pnlCenter.add(pnlForm, BorderLayout.CENTER);

        // Right: Image selector & preview
        JPanel pnlImage = new JPanel(new BorderLayout(8, 8));
        pnlImage.setPreferredSize(new Dimension(170, 0));
        pnlImage.setBorder(BorderFactory.createTitledBorder("Hình ảnh"));

        lblImagePreview.setPreferredSize(new Dimension(150, 150));
        lblImagePreview.setHorizontalAlignment(JLabel.CENTER);
        lblImagePreview.setIcon(ImageUtil.createPlaceholder(150, 150));
        pnlImage.add(lblImagePreview, BorderLayout.CENTER);

        JButton btnChooseImage = new JButton("Chọn hình...");
        btnChooseImage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnChooseImage.addActionListener(e -> chooseImage());
        pnlImage.add(btnChooseImage, BorderLayout.SOUTH);

        pnlCenter.add(pnlImage, BorderLayout.EAST);
        add(pnlCenter, BorderLayout.CENTER);

        // Bottom: Action Buttons
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        JButton btnSave = new JButton("Lưu mẫu sản phẩm");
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

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn hình ảnh sản phẩm");
        chooser.setFileFilter(new FileNameExtensionFilter("Hình ảnh (JPG, PNG, JPEG, WEBP)", "jpg", "jpeg", "png", "webp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            chosenImageFile = chooser.getSelectedFile();
            lblImagePreview.setIcon(ImageUtil.loadImage(chosenImageFile.getAbsolutePath(), 150, 150));
        }
    }

    private void populateData() {
        txtProductName.setText(product.getTenSanPham());
        if (product.getThuongHieu() != null) txtBrand.setText(product.getThuongHieu());
        if (product.getChatLieu() != null) cboMaterial.setSelectedItem(product.getChatLieu());
        if (product.getMoTa() != null) txtDescription.setText(product.getMoTa());
        cboStatus.setSelectedItem(product.getTrangThai());

        for (int i = 0; i < cboCategory.getItemCount(); i++) {
            DanhMucSanPham dm = cboCategory.getItemAt(i);
            if (dm.getMaDanhMuc() == product.getMaDanhMuc()) {
                cboCategory.setSelectedIndex(i);
                break;
            }
        }

        if (product.getHinhAnh() != null) {
            selectedImagePath = product.getHinhAnh();
            lblImagePreview.setIcon(ImageUtil.loadImage(selectedImagePath, 150, 150));
        }
    }

    private void save() {
        try {
            boolean isNew = (product == null);
            if (isNew) {
                product = new SanPham();
            }

            DanhMucSanPham selectedCat = (DanhMucSanPham) cboCategory.getSelectedItem();
            if (selectedCat == null) {
                throw new IllegalArgumentException("Vui lòng chọn danh mục");
            }

            product.setMaDanhMuc(selectedCat.getMaDanhMuc());
            product.setTenSanPham(txtProductName.getText());
            product.setThuongHieu(txtBrand.getText().trim().isEmpty() ? null : txtBrand.getText().trim());
            product.setChatLieu((String) cboMaterial.getSelectedItem());
            product.setMoTa(txtDescription.getText().trim().isEmpty() ? null : txtDescription.getText().trim());
            product.setTrangThai((String) cboStatus.getSelectedItem());

            int createdId = 0;
            if (isNew) {
                createdId = sanPhamService.createProduct(product);
                product.setMaSanPham(createdId);
            }

            if (chosenImageFile != null) {
                String savedRelativePath = FileUtil.copyProductImage(chosenImageFile, product.getMaSanPham());
                product.setHinhAnh(savedRelativePath);
                sanPhamService.updateProduct(product);
            }

            if (!isNew) {
                sanPhamService.updateProduct(product);
                MessageUtil.showInfo(this, "Cập nhật mẫu sản phẩm thành công!");
            } else {
                MessageUtil.showInfo(this, "Tạo mẫu sản phẩm thành công!\nVui lòng thêm các biến thể kích cỡ (Size) và màu sắc.");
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

    public SanPham getProduct() {
        return product;
    }
}
