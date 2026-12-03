package qlquanao.view.panel;

import java.awt.BorderLayout;
import java.awt.Color;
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
import qlquanao.model.DanhMucSanPham;
import qlquanao.service.DangNhapService;
import qlquanao.service.DanhMucService;
import qlquanao.util.FileUtil;
import qlquanao.util.MessageUtil;
import qlquanao.view.dialog.DanhMucDialog;

public class DanhMucPanel extends JPanel {
    private final DanhMucService danhMucService = new DanhMucService();

    private final JTextField txtSearch = new JTextField(15);
    private final JComboBox<String> cboStatusFilter = new JComboBox<>(new String[]{"Tất cả", "DANG_SU_DUNG", "NGUNG_SU_DUNG"});

    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable table = new JTable(tableModel);
    private List<DanhMucSanPham> categoryList;

    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnToggleStatus;

    public DanhMucPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initUI();
        loadData();
    }

    private void initUI() {
        Font fontBold = new Font("Segoe UI", Font.BOLD, 12);
        Font fontReg = new Font("Segoe UI", Font.PLAIN, 12);

        // 1. Top Panel
        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        pnlTop.setOpaque(false);

        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlFilters.setOpaque(false);

        pnlFilters.add(new JLabel("Tìm kiếm:"));
        pnlFilters.add(txtSearch);
        pnlFilters.add(new JLabel("Trạng thái:"));
        pnlFilters.add(cboStatusFilter);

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
            cboStatusFilter.setSelectedIndex(0);
            loadData();
        });
        pnlFilters.add(btnReset);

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
        String[] columns = {"Mã DM", "Tên danh mục", "Mô tả phân loại", "Số mẫu SP", "Trạng thái"};
        tableModel.setColumnIdentifiers(columns);
        table.setRowHeight(26);
        table.setFont(fontReg);
        table.getTableHeader().setFont(fontBold);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getColumnModel().getColumn(4).setCellRenderer(center);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. Bottom Actions
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlBottom.setOpaque(false);

        btnAdd = new JButton("Thêm danh mục");
        btnAdd.setFont(fontBold);
        btnAdd.setBackground(new Color(37, 99, 235));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> showAddDialog());

        btnEdit = new JButton("Sửa danh mục");
        btnEdit.setFont(fontReg);
        btnEdit.addActionListener(e -> showEditDialog());

        btnToggleStatus = new JButton("Ngừng / Kích hoạt");
        btnToggleStatus.setFont(fontReg);
        btnToggleStatus.addActionListener(e -> toggleStatus());

        pnlBottom.add(btnAdd);
        pnlBottom.add(btnEdit);
        pnlBottom.add(btnToggleStatus);

        add(pnlBottom, BorderLayout.SOUTH);

        // Role check
        boolean isManager = DangNhapService.isManager();
        btnAdd.setVisible(isManager);
        btnEdit.setVisible(isManager);
        btnToggleStatus.setVisible(isManager);
    }

    public void loadData() {
        try {
            String kw = txtSearch.getText().trim();
            String status = (String) cboStatusFilter.getSelectedItem();

            categoryList = danhMucService.searchCategories(kw, status);
            tableModel.setRowCount(0);

            for (DanhMucSanPham dm : categoryList) {
                int spCount = danhMucService.countProductsInCategory(dm.getMaDanhMuc());
                tableModel.addRow(new Object[]{
                    dm.getFormattedId(),
                    dm.getTenDanhMuc(),
                    dm.getMoTa() != null ? dm.getMoTa() : "",
                    spCount,
                    dm.isDangSuDung() ? "Đang sử dụng" : "Ngừng sử dụng"
                });
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi nạp danh mục: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        DanhMucDialog dialog = new DanhMucDialog(parent, null);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadData();
        }
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0 || categoryList == null || row >= categoryList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn danh mục để sửa");
            return;
        }
        DanhMucSanPham selected = categoryList.get(row);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        DanhMucDialog dialog = new DanhMucDialog(parent, selected);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadData();
        }
    }

    private void toggleStatus() {
        int row = table.getSelectedRow();
        if (row < 0 || categoryList == null || row >= categoryList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn danh mục để đổi trạng thái");
            return;
        }
        DanhMucSanPham selected = categoryList.get(row);
        boolean isDeactivating = selected.isDangSuDung();
        String act = isDeactivating ? "NGỪNG SỬ DỤNG" : "KÍCH HOẠT SỬ DỤNG";

        if (!MessageUtil.showConfirm(this, "Bạn có chắc chắn muốn " + act + " danh mục '" + selected.getTenDanhMuc() + "'?")) {
            return;
        }

        try {
            danhMucService.toggleCategoryStatus(selected.getMaDanhMuc());
            MessageUtil.showInfo(this, "Đổi trạng thái danh mục thành công!");
            loadData();
        } catch (Exception e) {
            MessageUtil.showError(this, e.getMessage());
        }
    }

    private void exportExcel() {
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất danh sách danh mục đang hiển thị ra file Excel?")) {
            return;
        }
        try {
            File file = ExcelExporter.exportJTable(table, "DANH MỤC SẢN PHẨM", "danh_muc", "DanhMuc");
            MessageUtil.showInfo(this, "Xuất file Excel thành công:\n" + file.getAbsolutePath());
            FileUtil.openFile(file);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất file Excel: " + e.getMessage());
        }
    }
}
