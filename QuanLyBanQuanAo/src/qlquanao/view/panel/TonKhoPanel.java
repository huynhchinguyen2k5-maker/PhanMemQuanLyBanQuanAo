package qlquanao.view.panel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import qlquanao.export.ExcelExporter;
import qlquanao.model.BienTheSanPham;
import qlquanao.model.DanhMucSanPham;
import qlquanao.service.DanhMucService;
import qlquanao.service.TonKhoService;
import qlquanao.util.FileUtil;
import qlquanao.util.MessageUtil;
import qlquanao.util.MoneyUtil;
import qlquanao.view.dialog.DieuChinhKhoDialog;

public class TonKhoPanel extends JPanel {
    private final TonKhoService tonKhoService = new TonKhoService();
    private final DanhMucService danhMucService = new DanhMucService();

    private final JTextField txtSearch = new JTextField(12);
    private final JComboBox<Object> cboCategory = new JComboBox<>();
    private final JComboBox<String> cboSize = new JComboBox<>(new String[]{"Tất cả", "XS", "S", "M", "L", "XL", "XXL", "28", "29", "30", "31", "32", "33", "34", "FREE"});
    private final JComboBox<String> cboStockStatus = new JComboBox<>(new String[]{"Tất cả", "Hết hàng", "Sắp hết", "Còn hàng"});

    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable table = new JTable(tableModel);
    private List<BienTheSanPham> inventoryList;

    public TonKhoPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        loadCategories();
        initUI();
        loadData();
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
            List<DanhMucSanPham> list = danhMucService.getAllCategories();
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

    private void initUI() {
        Font fontBold = new Font("Segoe UI", Font.BOLD, 12);
        Font fontReg = new Font("Segoe UI", Font.PLAIN, 12);

        // 1. Top Panel: Search & Filters
        JPanel pnlTop = new JPanel(new BorderLayout(8, 8));
        pnlTop.setOpaque(false);

        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        pnlFilters.setOpaque(false);

        pnlFilters.add(new JLabel("Tìm kiếm:"));
        pnlFilters.add(txtSearch);
        pnlFilters.add(new JLabel("Danh mục:"));
        pnlFilters.add(cboCategory);
        pnlFilters.add(new JLabel("Size:"));
        pnlFilters.add(cboSize);
        pnlFilters.add(new JLabel("Tình trạng:"));
        pnlFilters.add(cboStockStatus);

        JButton btnSearch = new JButton("Tìm");
        btnSearch.setFont(fontBold);
        btnSearch.setBackground(new Color(37, 99, 235));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.addActionListener(e -> loadData());
        pnlFilters.add(btnSearch);

        JButton btnReset = new JButton("Làm mới");
        btnReset.setFont(fontReg);
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            loadCategories();
            cboCategory.setSelectedIndex(0);
            cboSize.setSelectedIndex(0);
            cboStockStatus.setSelectedIndex(0);
            loadData();
        });
        pnlFilters.add(btnReset);

        cboCategory.addActionListener(e -> {
            if (cboCategory.getItemCount() > 0) {
                loadData();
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

        // 2. Center Table
        String[] columns = {"Mã biến thể", "Tên sản phẩm", "Danh mục", "Size", "Màu sắc", "Giá nhập", "Giá bán", "Tồn kho", "Mức tối thiểu", "Tình trạng", "Mã vạch"};
        tableModel.setColumnIdentifiers(columns);
        table.setRowHeight(26);
        table.setFont(fontReg);
        table.getTableHeader().setFont(fontBold);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getColumnModel().getColumn(4).setCellRenderer(center);
        table.getColumnModel().getColumn(7).setCellRenderer(center);
        table.getColumnModel().getColumn(8).setCellRenderer(center);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(5).setCellRenderer(right);
        table.getColumnModel().getColumn(6).setCellRenderer(right);

        // Custom renderer for Stock Status column
        table.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(JLabel.CENTER);
                String st = value != null ? value.toString() : "";
                if ("Hết hàng".equals(st)) {
                    setForeground(new Color(220, 38, 38));
                    setFont(fontBold);
                } else if ("Sắp hết".equals(st)) {
                    setForeground(new Color(217, 119, 6));
                    setFont(fontBold);
                } else {
                    setForeground(new Color(16, 185, 129));
                    setFont(fontReg);
                }
                return c;
            }
        });

        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. Bottom Actions
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlBottom.setOpaque(false);

        JButton btnAdjust = new JButton("Nhập hàng / Điều chỉnh kho");
        btnAdjust.setFont(fontBold);
        btnAdjust.setBackground(new Color(37, 99, 235));
        btnAdjust.setForeground(Color.WHITE);
        btnAdjust.addActionListener(e -> showAdjustDialog());
        pnlBottom.add(btnAdjust);

        add(pnlBottom, BorderLayout.SOUTH);
    }

    public void loadData() {
        try {
            String kw = txtSearch.getText().trim();
            Integer catId = null;
            Object selCat = cboCategory.getSelectedItem();
            if (selCat instanceof DanhMucSanPham) {
                catId = ((DanhMucSanPham) selCat).getMaDanhMuc();
            }
            String sz = (String) cboSize.getSelectedItem();
            String st = (String) cboStockStatus.getSelectedItem();

            inventoryList = tonKhoService.searchInventory(kw, catId, sz, null, st);
            tableModel.setRowCount(0);

            for (BienTheSanPham bt : inventoryList) {
                tableModel.addRow(new Object[]{
                    bt.getFormattedId(),
                    bt.getTenSanPham(),
                    bt.getTenDanhMuc(),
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
            MessageUtil.showError(this, "Lỗi nạp tồn kho: " + e.getMessage());
        }
    }

    private void showAdjustDialog() {
        int row = table.getSelectedRow();
        if (row < 0 || inventoryList == null || row >= inventoryList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một biến thể sản phẩm từ bảng để nhập hoặc điều chỉnh kho");
            return;
        }
        BienTheSanPham selected = inventoryList.get(row);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        DieuChinhKhoDialog dialog = new DieuChinhKhoDialog(parent, selected);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadData();
        }
    }

    private void exportExcel() {
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất bảng tồn kho hiện tại ra file Excel?")) {
            return;
        }
        try {
            File file = ExcelExporter.exportJTable(table, "BÁO CÁO TỒN KHO SẢN PHẨM", "ton_kho", "TonKho");
            MessageUtil.showInfo(this, "Xuất file Excel thành công:\n" + file.getAbsolutePath());
            FileUtil.openFile(file);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất file Excel: " + e.getMessage());
        }
    }
}
