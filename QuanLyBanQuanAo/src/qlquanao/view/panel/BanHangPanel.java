package qlquanao.view.panel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import qlquanao.export.PdfExporter;
import qlquanao.model.BienTheSanPham;
import qlquanao.model.ChiTietHoaDon;
import qlquanao.model.DanhMucSanPham;
import qlquanao.model.HoaDon;
import qlquanao.model.KhachHang;
import qlquanao.model.SanPham;
import qlquanao.model.TaiKhoan;
import qlquanao.service.BanHangService;
import qlquanao.service.DangNhapService;
import qlquanao.service.DanhMucService;
import qlquanao.service.KhachHangService;
import qlquanao.service.SanPhamService;
import qlquanao.util.FileUtil;
import qlquanao.util.ImageUtil;
import qlquanao.util.MessageUtil;
import qlquanao.util.MoneyUtil;
import qlquanao.view.dialog.ChiTietHoaDonDialog;
import qlquanao.view.dialog.KhachHangDialog;
import qlquanao.view.dialog.ThanhToanDialog;

public class BanHangPanel extends JPanel {
    private final SanPhamService sanPhamService = new SanPhamService();
    private final DanhMucService danhMucService = new DanhMucService();
    private final KhachHangService khachHangService = new KhachHangService();
    private final BanHangService banHangService = new BanHangService();

    // Left Column: Catalog & Selection
    private final JComboBox<Object> cboCategory = new JComboBox<>();
    private final JTextField txtSearchProduct = new JTextField(12);
    private final DefaultTableModel productModel = new DefaultTableModel();
    private final JTable tblProducts = new JTable(productModel);
    private List<SanPham> productList = new ArrayList<>();

    private final JLabel lblProductImage = new JLabel();
    private final JLabel lblSelectedProductName = new JLabel("Chưa chọn sản phẩm");
    private final JComboBox<BienTheSanPham> cboVariants = new JComboBox<>();
    private final JLabel lblVariantStock = new JLabel("Tồn: -");
    private final JLabel lblVariantPrice = new JLabel("Giá: -");
    private final JSpinner spnQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JButton btnAddToCart = new JButton("Thêm vào giỏ hàng");

    // Right Column: Cart & Checkout
    private final JComboBox<Object> cboCustomer = new JComboBox<>();
    private final JButton btnQuickAddCustomer = new JButton("+ Khách mới");

    private final DefaultTableModel cartModel = new DefaultTableModel();
    private final JTable tblCart = new JTable(cartModel);
    private final List<ChiTietHoaDon> cartItems = new ArrayList<>();

    private final JLabel lblTotalHang = new JLabel("0 đ");
    private final JTextField txtDiscount = new JTextField("0", 10);
    private final JLabel lblTotalPay = new JLabel("0 đ");

    private final JButton btnPay = new JButton("THANH TOÁN (F9)");
    private final JButton btnExportPdf = new JButton("Xuất Hóa Đơn (PDF)");
    private final JButton btnNewSale = new JButton("Bán Hàng Mới");
    private final JLabel lblSaleStatus = new JLabel("Đang bán");

    private HoaDon lastCompletedInvoice = null;

    public BanHangPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        loadCategories();
        loadCustomers();
        initUI();
        loadProducts();
    }

    public void loadCategories() {
        try {
            Object currentSel = cboCategory.getSelectedItem();
            Integer selectedId = null;
            if (currentSel instanceof DanhMucSanPham) {
                selectedId = ((DanhMucSanPham) currentSel).getMaDanhMuc();
            }

            cboCategory.removeAllItems();
            cboCategory.addItem("Tất cả danh mục");
            List<DanhMucSanPham> list = danhMucService.getActiveCategories();
            int selectIndex = 0;
            int idx = 1;
            for (DanhMucSanPham dm : list) {
                cboCategory.addItem(dm);
                if (selectedId != null && dm.getMaDanhMuc() == selectedId) {
                    selectIndex = idx;
                }
                idx++;
            }
            if (cboCategory.getItemCount() > selectIndex) {
                cboCategory.setSelectedIndex(selectIndex);
            }
        } catch (Exception ignored) {}
    }

    public void loadCustomers() {
        try {
            cboCustomer.removeAllItems();
            cboCustomer.addItem("Khách mua lẻ");
            List<KhachHang> list = khachHangService.getAllCustomers();
            for (KhachHang kh : list) {
                if (kh.isHoatDong()) {
                    cboCustomer.addItem(kh);
                }
            }
        } catch (Exception ignored) {}
    }

    private void initUI() {
        Font fontBold = new Font("Segoe UI", Font.BOLD, 12);
        Font fontReg = new Font("Segoe UI", Font.PLAIN, 12);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.48);

        // ========================================================
        // 1. LEFT COLUMN: SẢN PHẨM & BIẾN THỂ
        // ========================================================
        JPanel pnlLeft = new JPanel(new BorderLayout(8, 8));
        pnlLeft.setBorder(BorderFactory.createTitledBorder("Chọn sản phẩm & biến thể"));

        // Left Top: Search
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        pnlSearch.add(new JLabel("DM:"));
        pnlSearch.add(cboCategory);
        pnlSearch.add(new JLabel("Tìm:"));
        pnlSearch.add(txtSearchProduct);

        JButton btnSearch = new JButton("Lọc");
        btnSearch.setFont(fontBold);
        btnSearch.setBackground(new Color(37, 99, 235));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.addActionListener(e -> loadProducts());
        pnlSearch.add(btnSearch);

        JButton btnReset = new JButton("Làm mới");
        btnReset.setFont(fontReg);
        btnReset.addActionListener(e -> {
            txtSearchProduct.setText("");
            loadCategories();
            cboCategory.setSelectedIndex(0);
            loadProducts();
        });
        pnlSearch.add(btnReset);

        cboCategory.addActionListener(e -> {
            if (cboCategory.getItemCount() > 0) {
                loadProducts();
            }
        });
        pnlLeft.add(pnlSearch, BorderLayout.NORTH);

        // Left Center: Product Table
        productModel.setColumnIdentifiers(new String[]{"Mã SP", "Tên sản phẩm", "Danh mục", "Tổng tồn"});
        tblProducts.setRowHeight(24);
        tblProducts.setFont(fontReg);
        tblProducts.getTableHeader().setFont(fontBold);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblProducts.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblProducts.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tblProducts.getColumnModel().getColumn(0).setPreferredWidth(55);
        tblProducts.getColumnModel().getColumn(1).setPreferredWidth(170);

        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onProductSelected();
            }
        });

        pnlLeft.add(new JScrollPane(tblProducts), BorderLayout.CENTER);

        // Left Bottom: Variant Picker & Add to Cart
        JPanel pnlVariantSelection = new JPanel(new BorderLayout(8, 8));
        pnlVariantSelection.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        // Image & Name
        JPanel pnlImageName = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        lblProductImage.setPreferredSize(new Dimension(64, 64));
        lblProductImage.setIcon(ImageUtil.createPlaceholder(64, 64));
        pnlImageName.add(lblProductImage);

        JPanel pnlLabels = new JPanel(new GridLayout(3, 1, 2, 2));
        lblSelectedProductName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblVariantPrice.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblVariantPrice.setForeground(new Color(220, 38, 38));
        lblVariantStock.setFont(fontReg);
        pnlLabels.add(lblSelectedProductName);
        pnlLabels.add(lblVariantPrice);
        pnlLabels.add(lblVariantStock);
        pnlImageName.add(pnlLabels);

        pnlVariantSelection.add(pnlImageName, BorderLayout.NORTH);

        JPanel pnlVariantPicker = new JPanel(new BorderLayout(8, 0));
        JLabel lblVariant = new JLabel("Biến thể (Size/Màu):");
        lblVariant.setFont(fontBold);
        lblVariant.setLabelFor(cboVariants);
        pnlVariantPicker.add(lblVariant, BorderLayout.WEST);
        cboVariants.setFont(fontReg);
        cboVariants.setPreferredSize(new Dimension(280, 28));
        cboVariants.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Object label = value;
                if (value instanceof BienTheSanPham) {
                    BienTheSanPham variant = (BienTheSanPham) value;
                    label = "Size: " + variant.getKichCo() + " | Màu: " + variant.getMauSac() + " (Còn: " + variant.getSoLuongTon() + ")";
                }
                return super.getListCellRendererComponent(list, label, index, isSelected, cellHasFocus);
            }
        });
        cboVariants.addActionListener(e -> onVariantSelected());
        pnlVariantPicker.add(cboVariants, BorderLayout.CENTER);

        JPanel pnlControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));

        pnlControls.add(new JLabel("SL:"));
        spnQuantity.setPreferredSize(new Dimension(60, 26));
        pnlControls.add(spnQuantity);

        btnAddToCart.setFont(fontBold);
        btnAddToCart.setBackground(new Color(16, 185, 129));
        btnAddToCart.setForeground(Color.WHITE);
        btnAddToCart.setFocusPainted(false);
        btnAddToCart.addActionListener(e -> addToCart());
        pnlControls.add(btnAddToCart);

        JPanel pnlSaleControls = new JPanel(new BorderLayout());
        pnlSaleControls.add(pnlVariantPicker, BorderLayout.NORTH);
        pnlSaleControls.add(pnlControls, BorderLayout.SOUTH);
        pnlVariantSelection.add(pnlSaleControls, BorderLayout.SOUTH);
        pnlLeft.add(pnlVariantSelection, BorderLayout.SOUTH);

        splitPane.setLeftComponent(pnlLeft);

        // ========================================================
        // 2. RIGHT COLUMN: GIỎ HÀNG & THANH TOÁN
        // ========================================================
        JPanel pnlRight = new JPanel(new BorderLayout(8, 8));
        pnlRight.setBorder(BorderFactory.createTitledBorder("Giỏ hàng & Thanh toán"));

        // Right Top: Customer selector
        JPanel pnlCust = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnlCust.add(new JLabel("Khách hàng:"));
        cboCustomer.setPreferredSize(new Dimension(200, 26));
        pnlCust.add(cboCustomer);

        btnQuickAddCustomer.setFont(fontReg);
        btnQuickAddCustomer.addActionListener(e -> showQuickAddCustomer());
        pnlCust.add(btnQuickAddCustomer);

        pnlRight.add(pnlCust, BorderLayout.NORTH);

        // Right Center: Cart Table
        cartModel.setColumnIdentifiers(new String[]{"STT", "Tên sản phẩm", "Size", "Màu", "Đơn giá", "SL", "Thành tiền"});
        tblCart.setRowHeight(24);
        tblCart.setFont(fontReg);
        tblCart.getTableHeader().setFont(fontBold);

        tblCart.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblCart.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tblCart.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tblCart.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tblCart.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        tblCart.getColumnModel().getColumn(6).setCellRenderer(rightRenderer);

        tblCart.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblCart.getColumnModel().getColumn(1).setPreferredWidth(160);

        JPanel pnlCartCenter = new JPanel(new BorderLayout(4, 4));
        pnlCartCenter.add(new JScrollPane(tblCart), BorderLayout.CENTER);

        // Buttons for cart edit: +1, -1, Remove row, Clear all
        JPanel pnlCartButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        JButton btnInc = new JButton("+1");
        btnInc.addActionListener(e -> changeCartQuantity(1));
        JButton btnDec = new JButton("-1");
        btnDec.addActionListener(e -> changeCartQuantity(-1));
        JButton btnRemove = new JButton("Xóa món");
        btnRemove.addActionListener(e -> removeSelectedCartItem());
        JButton btnClear = new JButton("Xóa hết");
        btnClear.addActionListener(e -> clearCart());

        pnlCartButtons.add(btnInc);
        pnlCartButtons.add(btnDec);
        pnlCartButtons.add(btnRemove);
        pnlCartButtons.add(btnClear);
        pnlCartCenter.add(pnlCartButtons, BorderLayout.SOUTH);

        pnlRight.add(pnlCartCenter, BorderLayout.CENTER);

        // Right Bottom: Totals & Checkout
        JPanel pnlCheckout = new JPanel(new BorderLayout(8, 8));
        pnlCheckout.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JPanel pnlTotals = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        pnlTotals.add(new JLabel("Tiền hàng:"), gbc);
        gbc.gridx = 1;
        lblTotalHang.setFont(fontBold);
        pnlTotals.add(lblTotalHang, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        pnlTotals.add(new JLabel("Giảm giá (VNĐ):"), gbc);
        gbc.gridx = 1;
        txtDiscount.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updateTotals();
            }
        });
        pnlTotals.add(txtDiscount, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        JLabel lblPayTitle = new JLabel("CẦN THANH TOÁN:");
        lblPayTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pnlTotals.add(lblPayTitle, gbc);
        gbc.gridx = 1;
        lblTotalPay.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotalPay.setForeground(new Color(37, 99, 235));
        pnlTotals.add(lblTotalPay, gbc);

        pnlCheckout.add(pnlTotals, BorderLayout.NORTH);

        // Action Buttons Row
        JPanel pnlActionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));

        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPay.setBackground(new Color(37, 99, 235));
        btnPay.setForeground(Color.WHITE);
        btnPay.setFocusPainted(false);
        btnPay.setPreferredSize(new Dimension(160, 38));
        btnPay.addActionListener(e -> processCheckout());

        btnExportPdf.setFont(fontBold);
        btnExportPdf.setBackground(new Color(220, 38, 38));
        btnExportPdf.setForeground(Color.WHITE);
        btnExportPdf.setFocusPainted(false);
        btnExportPdf.setEnabled(false); // Only enabled after checkout success!
        btnExportPdf.setPreferredSize(new Dimension(160, 38));
        btnExportPdf.addActionListener(e -> exportLastInvoicePdf());

        btnNewSale.setFont(fontBold);
        btnNewSale.setPreferredSize(new Dimension(130, 38));
        btnNewSale.addActionListener(e -> resetForNewSale());

        pnlActionRow.add(btnPay);
        pnlActionRow.add(btnExportPdf);
        pnlActionRow.add(btnNewSale);

        pnlCheckout.add(pnlActionRow, BorderLayout.SOUTH);
        pnlRight.add(pnlCheckout, BorderLayout.SOUTH);

        splitPane.setRightComponent(pnlRight);
        add(splitPane, BorderLayout.CENTER);
    }

    public void loadProducts() {
        try {
            String kw = txtSearchProduct.getText().trim();
            Integer catId = null;
            Object selectedCat = cboCategory.getSelectedItem();
            if (selectedCat instanceof DanhMucSanPham) {
                catId = ((DanhMucSanPham) selectedCat).getMaDanhMuc();
            }

            productList = sanPhamService.searchProducts(kw, catId, "DANG_BAN");
            productModel.setRowCount(0);

            for (SanPham sp : productList) {
                productModel.addRow(new Object[]{
                    sp.getFormattedId(),
                    sp.getTenSanPham(),
                    sp.getTenDanhMuc(),
                    sp.getTongTonKho()
                });
            }

            if (!productList.isEmpty()) {
                tblProducts.setRowSelectionInterval(0, 0);
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi nạp sản phẩm bán hàng: " + e.getMessage());
        }
    }

    private void onProductSelected() {
        int row = tblProducts.getSelectedRow();
        if (row < 0 || productList == null || row >= productList.size()) return;

        SanPham selected = productList.get(row);
        lblSelectedProductName.setText(selected.getTenSanPham());
        lblProductImage.setIcon(ImageUtil.loadImage(selected.getHinhAnh(), 64, 64));

        try {
            List<BienTheSanPham> variants = sanPhamService.getVariantsByProductId(selected.getMaSanPham());
            cboVariants.removeAllItems();
            for (BienTheSanPham bt : variants) {
                cboVariants.addItem(bt);
            }
            onVariantSelected();
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tải biến thể: " + e.getMessage());
        }
    }

    private void onVariantSelected() {
        BienTheSanPham bt = (BienTheSanPham) cboVariants.getSelectedItem();
        cboVariants.setToolTipText(bt == null ? null : bt.toString());
        if (bt != null) {
            lblVariantPrice.setText("Giá: " + MoneyUtil.formatVN(bt.getGiaBan()));
            lblVariantStock.setText("Tồn kho: " + bt.getSoLuongTon() + " (" + bt.getTrangThaiTon() + ")");
            if (bt.getSoLuongTon() <= 0) {
                lblVariantStock.setForeground(new Color(220, 38, 38));
            } else {
                lblVariantStock.setForeground(new Color(16, 185, 129));
            }
        } else {
            lblVariantPrice.setText("Giá: -");
            lblVariantStock.setText("Tồn: -");
        }
    }

    private void addToCart() {
        BienTheSanPham bt = (BienTheSanPham) cboVariants.getSelectedItem();
        if (bt == null) {
            MessageUtil.showWarning(this, "Vui lòng chọn sản phẩm và biến thể!");
            return;
        }

        int qty = (Integer) spnQuantity.getValue();
        if (qty <= 0) {
            MessageUtil.showWarning(this, "Số lượng phải lớn hơn 0!");
            return;
        }

        // Kiểm tra xem biến thể đã có trong giỏ chưa
        ChiTietHoaDon existingItem = null;
        for (ChiTietHoaDon item : cartItems) {
            if (item.getMaBienThe() == bt.getMaBienThe()) {
                existingItem = item;
                break;
            }
        }

        int currentCartQty = existingItem != null ? existingItem.getSoLuong() : 0;
        int requestedTotal = currentCartQty + qty;

        if (requestedTotal > bt.getSoLuongTon()) {
            MessageUtil.showError(this, "Không đủ hàng trong kho!\nTồn hiện có: " + bt.getSoLuongTon() +
                    (currentCartQty > 0 ? " (Đã có trong giỏ: " + currentCartQty + ")" : ""));
            return;
        }

        if (existingItem != null) {
            existingItem.setSoLuong(requestedTotal);
            existingItem.calculateThanhTien();
        } else {
            ChiTietHoaDon item = new ChiTietHoaDon();
            item.setMaBienThe(bt.getMaBienThe());
            item.setTenSanPhamLucBan(lblSelectedProductName.getText());
            item.setKichCoLucBan(bt.getKichCo());
            item.setMauSacLucBan(bt.getMauSac());
            item.setDonGiaBan(bt.getGiaBan());
            item.setSoLuong(qty);
            item.setGiamGiaDong(0);
            item.calculateThanhTien();
            cartItems.add(item);
        }

        refreshCartTable();
    }

    private void changeCartQuantity(int delta) {
        int row = tblCart.getSelectedRow();
        if (row < 0 || row >= cartItems.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một dòng trong giỏ hàng");
            return;
        }

        ChiTietHoaDon item = cartItems.get(row);
        int newQty = item.getSoLuong() + delta;

        if (newQty <= 0) {
            cartItems.remove(row);
        } else {
            try {
                BienTheSanPham bt = sanPhamService.getVariantById(item.getMaBienThe());
                if (bt != null && newQty > bt.getSoLuongTon()) {
                    MessageUtil.showError(this, "Tồn kho không đủ! Chỉ còn " + bt.getSoLuongTon() + " sản phẩm.");
                    return;
                }
            } catch (Exception ignored) {}
            item.setSoLuong(newQty);
            item.calculateThanhTien();
        }

        refreshCartTable();
    }

    private void removeSelectedCartItem() {
        int row = tblCart.getSelectedRow();
        if (row < 0 || row >= cartItems.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một dòng để xóa");
            return;
        }
        cartItems.remove(row);
        refreshCartTable();
    }

    private void clearCart() {
        if (!cartItems.isEmpty() && MessageUtil.showConfirm(this, "Bạn có muốn xóa toàn bộ giỏ hàng?")) {
            cartItems.clear();
            refreshCartTable();
        }
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        int stt = 1;
        for (ChiTietHoaDon item : cartItems) {
            cartModel.addRow(new Object[]{
                stt++,
                item.getTenSanPhamLucBan(),
                item.getKichCoLucBan(),
                item.getMauSacLucBan(),
                MoneyUtil.formatNumber(item.getDonGiaBan()),
                item.getSoLuong(),
                MoneyUtil.formatVN(item.getThanhTien())
            });
        }
        updateTotals();
    }

    private void updateTotals() {
        long totalHang = 0;
        for (ChiTietHoaDon item : cartItems) {
            totalHang += item.getThanhTien();
        }
        lblTotalHang.setText(MoneyUtil.formatVN(totalHang));

        long discount = MoneyUtil.parseMoney(txtDiscount.getText());
        if (discount > totalHang) {
            discount = totalHang;
            txtDiscount.setText(String.valueOf(discount));
        }

        long totalPay = totalHang - discount;
        lblTotalPay.setText(MoneyUtil.formatVN(totalPay));
    }

    private void showQuickAddCustomer() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        KhachHangDialog dialog = new KhachHangDialog(parent, null);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadCustomers();
            if (dialog.getCustomer() != null) {
                for (int i = 0; i < cboCustomer.getItemCount(); i++) {
                    Object item = cboCustomer.getItemAt(i);
                    if (item instanceof KhachHang && ((KhachHang) item).getMaKhachHang() == dialog.getCustomer().getMaKhachHang()) {
                        cboCustomer.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
    }

    private void processCheckout() {
        if (cartItems.isEmpty()) {
            MessageUtil.showWarning(this, "Giỏ hàng đang trống! Vui lòng chọn sản phẩm vào giỏ.");
            return;
        }

        TaiKhoan currentStaff = DangNhapService.getCurrentUser();
        if (currentStaff == null) {
            MessageUtil.showError(this, "Phiên đăng nhập đã hết hạn");
            return;
        }

        long totalHang = 0;
        for (ChiTietHoaDon item : cartItems) {
            totalHang += item.getThanhTien();
        }
        long discount = MoneyUtil.parseMoney(txtDiscount.getText());
        long finalPay = totalHang - discount;

        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        ThanhToanDialog dialog = new ThanhToanDialog(parent, totalHang, discount, finalPay);
        dialog.setVisible(true);

        if (!dialog.isConfirmed()) {
            return;
        }

        // Tạo đối tượng HoaDon
        HoaDon hd = new HoaDon();
        hd.setMaTaiKhoan(currentStaff.getMaTaiKhoan());

        Object selectedCust = cboCustomer.getSelectedItem();
        if (selectedCust instanceof KhachHang) {
            hd.setMaKhachHang(((KhachHang) selectedCust).getMaKhachHang());
            hd.setTenKhachHang(((KhachHang) selectedCust).getHoTen());
            hd.setSdtKhachHang(((KhachHang) selectedCust).getSoDienThoai());
        } else {
            hd.setMaKhachHang(null);
            hd.setTenKhachHang("Khách mua lẻ");
        }

        hd.setGiamGia(discount);
        hd.setPhuongThucThanhToan(dialog.getPaymentMethod());
        hd.setTienKhachDua(dialog.getTienKhachDua());
        hd.setTienThoi(dialog.getTienThoi());
        hd.setTenNhanVien(currentStaff.getHoTen());

        try {
            // Thanh toán đồng bộ, atomic transaction
            HoaDon savedInvoice = banHangService.checkout(hd, new ArrayList<>(cartItems));
            lastCompletedInvoice = savedInvoice;

            // Bật nút Xuất Hóa Đơn PDF ngay sau khi giao dịch thành công (Quy tắc 6.6.6)
            btnExportPdf.setEnabled(true);
            btnPay.setEnabled(false);

            String changeMsg = savedInvoice.getTienThoi() > 0 ? ("\nTiền thối lại cho khách: " + MoneyUtil.formatVN(savedInvoice.getTienThoi())) : "";
            MessageUtil.showInfo(this, "THANH TOÁN THÀNH CÔNG HÓA ĐƠN: " + savedInvoice.getFormattedId() +
                    "\nTổng thanh toán: " + MoneyUtil.formatVN(savedInvoice.getTongThanhToan()) + changeMsg +
                    "\n\nBạn có thể nhấn nút 'Xuất Hóa Đơn (PDF)' để in hóa đơn.");

            // Reload sản phẩm & tồn kho
            loadProducts();
            onProductSelected();

            // Tùy chọn hỏi xuất hóa đơn ngay
            if (MessageUtil.showConfirm(this, "Bạn có muốn xuất hóa đơn " + savedInvoice.getFormattedId() + " ra file PDF ngay bây giờ?")) {
                exportLastInvoicePdf();
            }
        } catch (Exception ex) {
            MessageUtil.showError(this, "LỖI THANH TOÁN (Giao dịch đã được hoàn tác an toàn):\n" + ex.getMessage());
        }
    }

    private void exportLastInvoicePdf() {
        if (lastCompletedInvoice == null) {
            MessageUtil.showWarning(this, "Chưa có hóa đơn nào vừa thanh toán để xuất PDF");
            return;
        }

        try {
            File pdf = PdfExporter.exportInvoicePdf(lastCompletedInvoice, cartItems);
            MessageUtil.showInfo(this, "Xuất hóa đơn PDF thành công:\n" + pdf.getAbsolutePath());
            FileUtil.openFile(pdf);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất hóa đơn PDF: " + e.getMessage());
        }
    }

    private void resetForNewSale() {
        cartItems.clear();
        refreshCartTable();
        txtDiscount.setText("0");
        cboCustomer.setSelectedIndex(0);
        btnPay.setEnabled(true);
        btnExportPdf.setEnabled(false);
        lastCompletedInvoice = null;
        loadProducts();
    }
}
