package qlquanao.view.panel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import qlquanao.export.ExcelExporter;
import qlquanao.model.BienTheSanPham;
import qlquanao.model.DanhMucSanPham;
import qlquanao.model.SanPham;
import qlquanao.service.DangNhapService;
import qlquanao.service.DanhMucService;
import qlquanao.service.SanPhamService;
import qlquanao.util.FileUtil;
import qlquanao.util.ImageUtil;
import qlquanao.util.MessageUtil;
import qlquanao.util.MoneyUtil;
import qlquanao.view.dialog.BienTheDialog;
import qlquanao.view.dialog.SanPhamDialog;

public class SanPhamPanel extends JPanel {
    private final SanPhamService sanPhamService = new SanPhamService();
    private final DanhMucService danhMucService = new DanhMucService();

    private final JTextField txtSearch = new JTextField(15);
    private final JComboBox<Object> cboCategoryFilter = new JComboBox<>();
    private final JComboBox<String> cboStatusFilter = new JComboBox<>(new String[]{"Tất cả", "DANG_BAN", "NGUNG_BAN"});

    // Top Table: Products
    private final DefaultTableModel productModel = new DefaultTableModel();
    private final JTable tblProduct = new JTable(productModel);
    private List<SanPham> productList;

    // Bottom Table: Variants of selected product
    private final DefaultTableModel variantModel = new DefaultTableModel();
    private final JTable tblVariant = new JTable(variantModel);
    private List<BienTheSanPham> variantList;

    // Image preview & Details
    private final JLabel lblImagePreview = new JLabel();
    private final JLabel lblProductDetail = new JLabel("Chọn sản phẩm để xem biến thể");

    private JButton btnAddProduct;
    private JButton btnEditProduct;
    private JButton btnToggleProductStatus;
    private JButton btnAddVariant;
    private JButton btnEditVariant;

    public SanPhamPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        loadCategories();
        initUI();
        loadProducts();
    }

    public void loadCategories() {
        try {
            Object currentSel = cboCategoryFilter.getSelectedItem();
            Integer selectedId = null;
            if (currentSel instanceof DanhMucSanPham) {
                selectedId = ((DanhMucSanPham) currentSel).getMaDanhMuc();
            }

            cboCategoryFilter.removeAllItems();
            cboCategoryFilter.addItem("Tất cả danh mục");
            List<DanhMucSanPham> dms = danhMucService.getAllCategories();
            int selectIndex = 0;
            int idx = 1;
            for (DanhMucSanPham dm : dms) {
                cboCategoryFilter.addItem(dm);
                if (selectedId != null && dm.getMaDanhMuc() == selectedId) {
                    selectIndex = idx;
                }
                idx++;
            }
            if (cboCategoryFilter.getItemCount() > selectIndex) {
                cboCategoryFilter.setSelectedIndex(selectIndex);
            }
        } catch (Exception ignored) {}
    }

    private void initUI() {
        Font fontBold = new Font("Segoe UI", Font.BOLD, 12);
        Font fontReg = new Font("Segoe UI", Font.PLAIN, 12);

        // 1. Top Panel: Search & Filter
        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        pnlTop.setOpaque(false);

        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlFilters.setOpaque(false);

        pnlFilters.add(new JLabel("Tìm kiếm:"));
        pnlFilters.add(txtSearch);
        pnlFilters.add(new JLabel("Danh mục:"));
        pnlFilters.add(cboCategoryFilter);
        pnlFilters.add(new JLabel("Trạng thái:"));
        pnlFilters.add(cboStatusFilter);

        JButton btnSearch = new JButton("Tìm");
        btnSearch.setFont(fontBold);
        btnSearch.setBackground(new Color(37, 99, 235));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.addActionListener(e -> loadProducts());
        pnlFilters.add(btnSearch);

        JButton btnReset = new JButton("Làm mới");
        btnReset.setFont(fontReg);
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            loadCategories();
            cboCategoryFilter.setSelectedIndex(0);
            cboStatusFilter.setSelectedIndex(0);
            loadProducts();
        });
        pnlFilters.add(btnReset);

        cboCategoryFilter.addActionListener(e -> {
            if (cboCategoryFilter.getItemCount() > 0) {
                loadProducts();
            }
        });

        pnlTop.add(pnlFilters, BorderLayout.WEST);

        // Top Right: Export Excel
        JButton btnExportExcel = new JButton("Xuất Excel (.xlsx)");
        btnExportExcel.setFont(fontBold);
        btnExportExcel.setBackground(new Color(16, 185, 129));
        btnExportExcel.setForeground(Color.WHITE);
        btnExportExcel.setFocusPainted(false);
        btnExportExcel.addActionListener(e -> exportExcel());
        pnlTop.add(btnExportExcel, BorderLayout.EAST);

        add(pnlTop, BorderLayout.NORTH);

        // 2. Center: SplitPane (Top: Products, Bottom: Variants)
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        // --- TOP SECTION: PRODUCTS ---
        JPanel pnlTopSection = new JPanel(new BorderLayout(8, 8));
        pnlTopSection.setBorder(BorderFactory.createTitledBorder("Danh sách mẫu sản phẩm"));

        String[] pCols = {"Mã SP", "Tên sản phẩm", "Danh mục", "Thương hiệu", "Chất liệu", "Tổng tồn", "Trạng thái"};
        productModel.setColumnIdentifiers(pCols);
        tblProduct.setRowHeight(24);
        tblProduct.setFont(fontReg);
        tblProduct.getTableHeader().setFont(fontBold);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblProduct.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblProduct.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        tblProduct.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        tblProduct.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onProductSelected();
            }
        });

        pnlTopSection.add(new JScrollPane(tblProduct), BorderLayout.CENTER);

        // Product Buttons
        JPanel pnlProductButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnAddProduct = new JButton("Thêm mẫu sản phẩm");
        btnAddProduct.setFont(fontBold);
        btnAddProduct.setBackground(new Color(37, 99, 235));
        btnAddProduct.setForeground(Color.WHITE);
        btnAddProduct.addActionListener(e -> showAddProductDialog());

        btnEditProduct = new JButton("Sửa mẫu SP");
        btnEditProduct.setFont(fontReg);
        btnEditProduct.addActionListener(e -> showEditProductDialog());

        btnToggleProductStatus = new JButton("Ngừng bán / Mở bán");
        btnToggleProductStatus.setFont(fontReg);
        btnToggleProductStatus.addActionListener(e -> toggleProductStatus());

        pnlProductButtons.add(btnAddProduct);
        pnlProductButtons.add(btnEditProduct);
        pnlProductButtons.add(btnToggleProductStatus);
        pnlTopSection.add(pnlProductButtons, BorderLayout.SOUTH);

        splitPane.setTopComponent(pnlTopSection);

        // --- BOTTOM SECTION: VARIANTS & IMAGE PREVIEW ---
        JPanel pnlBottomSection = new JPanel(new BorderLayout(8, 8));
        pnlBottomSection.setBorder(BorderFactory.createTitledBorder("Danh sách biến thể (Size & Màu sắc của sản phẩm đang chọn)"));

        String[] vCols = {"Mã biến thể", "Size (Kích cỡ)", "Màu sắc", "Giá nhập", "Giá bán", "Số lượng tồn", "Mức tối thiểu", "Tình trạng", "Mã vạch"};
        variantModel.setColumnIdentifiers(vCols);
        tblVariant.setRowHeight(24);
        tblVariant.setFont(fontReg);
        tblVariant.getTableHeader().setFont(fontBold);

        tblVariant.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblVariant.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        tblVariant.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tblVariant.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        tblVariant.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        tblVariant.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tblVariant.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        tblVariant.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);

        pnlBottomSection.add(new JScrollPane(tblVariant), BorderLayout.CENTER);

        // Right side: Image preview
        JPanel pnlImageSide = new JPanel(new BorderLayout(5, 5));
        pnlImageSide.setPreferredSize(new Dimension(160, 0));
        pnlImageSide.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        lblImagePreview.setPreferredSize(new Dimension(140, 140));
        lblImagePreview.setHorizontalAlignment(JLabel.CENTER);
        lblImagePreview.setIcon(ImageUtil.createPlaceholder(140, 140));
        pnlImageSide.add(lblImagePreview, BorderLayout.CENTER);

        lblProductDetail.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblProductDetail.setHorizontalAlignment(JLabel.CENTER);
        pnlImageSide.add(lblProductDetail, BorderLayout.SOUTH);

        pnlBottomSection.add(pnlImageSide, BorderLayout.EAST);

        // Variant Buttons
        JPanel pnlVariantButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnAddVariant = new JButton("Thêm biến thể (Size/Màu)");
        btnAddVariant.setFont(fontBold);
        btnAddVariant.setBackground(new Color(16, 185, 129));
        btnAddVariant.setForeground(Color.WHITE);
        btnAddVariant.addActionListener(e -> showAddVariantDialog());

        btnEditVariant = new JButton("Sửa biến thể");
        btnEditVariant.setFont(fontReg);
        btnEditVariant.addActionListener(e -> showEditVariantDialog());

        pnlVariantButtons.add(btnAddVariant);
        pnlVariantButtons.add(btnEditVariant);
        pnlBottomSection.add(pnlVariantButtons, BorderLayout.SOUTH);

        splitPane.setBottomComponent(pnlBottomSection);
        add(splitPane, BorderLayout.CENTER);

        // Permission check
        boolean isManager = DangNhapService.isManager();
        btnAddProduct.setVisible(isManager);
        btnEditProduct.setVisible(isManager);
        btnToggleProductStatus.setVisible(isManager);
        btnAddVariant.setVisible(isManager);
        btnEditVariant.setVisible(isManager);
    }

    public void loadProducts() {
        try {
            String kw = txtSearch.getText().trim();
            Integer catId = null;
            Object selectedCat = cboCategoryFilter.getSelectedItem();
            if (selectedCat instanceof DanhMucSanPham) {
                catId = ((DanhMucSanPham) selectedCat).getMaDanhMuc();
            }
            String status = (String) cboStatusFilter.getSelectedItem();

            productList = sanPhamService.searchProducts(kw, catId, status);
            productModel.setRowCount(0);

            for (SanPham sp : productList) {
                productModel.addRow(new Object[]{
                    sp.getFormattedId(),
                    sp.getTenSanPham(),
                    sp.getTenDanhMuc(),
                    sp.getThuongHieu() != null ? sp.getThuongHieu() : "",
                    sp.getChatLieu() != null ? sp.getChatLieu() : "",
                    sp.getTongTonKho(),
                    sp.isDangBan() ? "Đang bán" : "Ngừng bán"
                });
            }

            variantModel.setRowCount(0);
            lblImagePreview.setIcon(ImageUtil.createPlaceholder(140, 140));
            lblProductDetail.setText("Chọn sản phẩm để xem biến thể");

            if (!productList.isEmpty()) {
                tblProduct.setRowSelectionInterval(0, 0);
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi nạp sản phẩm: " + e.getMessage());
        }
    }

    private void onProductSelected() {
        int row = tblProduct.getSelectedRow();
        if (row < 0 || productList == null || row >= productList.size()) return;

        SanPham selected = productList.get(row);
        lblProductDetail.setText("<html><center>" + selected.getTenSanPham() + "<br/>" + selected.getFormattedId() + "</center></html>");
        lblImagePreview.setIcon(ImageUtil.loadImage(selected.getHinhAnh(), 140, 140));

        try {
            variantList = sanPhamService.getVariantsByProductId(selected.getMaSanPham());
            variantModel.setRowCount(0);
            for (BienTheSanPham bt : variantList) {
                variantModel.addRow(new Object[]{
                    bt.getFormattedId(),
                    bt.getKichCo(),
                    bt.getMauSac(),
                    MoneyUtil.formatVN(bt.getGiaNhap()),
                    MoneyUtil.formatVN(bt.getGiaBan()),
                    bt.getSoLuongTon(),
                    bt.getMucTonToiThieu(),
                    bt.getTrangThaiTon(),
                    bt.getMaVach() != null ? bt.getMaVach() : ""
                });
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi nạp biến thể: " + e.getMessage());
        }
    }

    private void showAddProductDialog() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        SanPhamDialog dialog = new SanPhamDialog(parent, null);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadProducts();
        }
    }

    private void showEditProductDialog() {
        int row = tblProduct.getSelectedRow();
        if (row < 0 || productList == null || row >= productList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn mẫu sản phẩm để sửa");
            return;
        }
        SanPham selected = productList.get(row);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        SanPhamDialog dialog = new SanPhamDialog(parent, selected);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadProducts();
        }
    }

    private void toggleProductStatus() {
        int row = tblProduct.getSelectedRow();
        if (row < 0 || productList == null || row >= productList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn sản phẩm để đổi trạng thái bán");
            return;
        }
        SanPham selected = productList.get(row);
        boolean isStopping = selected.isDangBan();
        String act = isStopping ? "NGỪNG BÁN" : "MỞ BÁN LẠI";

        if (!MessageUtil.showConfirm(this, "Bạn có chắc chắn muốn " + act + " sản phẩm '" + selected.getTenSanPham() + "'?")) {
            return;
        }

        try {
            sanPhamService.toggleProductStatus(selected.getMaSanPham());
            MessageUtil.showInfo(this, "Đổi trạng thái sản phẩm thành công!");
            loadProducts();
        } catch (Exception e) {
            MessageUtil.showError(this, e.getMessage());
        }
    }

    private void showAddVariantDialog() {
        int row = tblProduct.getSelectedRow();
        if (row < 0 || productList == null || row >= productList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một mẫu sản phẩm trước khi thêm biến thể!");
            return;
        }
        SanPham selected = productList.get(row);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        BienTheDialog dialog = new BienTheDialog(parent, selected.getMaSanPham(), null);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            onProductSelected();
        }
    }

    private void showEditVariantDialog() {
        int row = tblVariant.getSelectedRow();
        if (row < 0 || variantList == null || row >= variantList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một biến thể để sửa!");
            return;
        }
        BienTheSanPham selected = variantList.get(row);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        BienTheDialog dialog = new BienTheDialog(parent, selected.getMaSanPham(), selected);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            onProductSelected();
        }
    }

    private void exportExcel() {
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất danh sách sản phẩm và các biến thể ra file Excel?")) {
            return;
        }
        try {
            File file = ExcelExporter.exportJTable(tblVariant.getRowCount() > 0 ? tblVariant : tblProduct,
                "DANH SÁCH SẢN PHẨM & BIẾN THỂ", "san_pham", "SanPham");
            MessageUtil.showInfo(this, "Xuất file Excel thành công:\n" + file.getAbsolutePath());
            FileUtil.openFile(file);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất file Excel: " + e.getMessage());
        }
    }
}
