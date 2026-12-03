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
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import qlquanao.export.ExcelExporter;
import qlquanao.model.HoaDon;
import qlquanao.model.KhachHang;
import qlquanao.service.KhachHangService;
import qlquanao.util.DateUtil;
import qlquanao.util.FileUtil;
import qlquanao.util.MessageUtil;
import qlquanao.util.MoneyUtil;
import qlquanao.view.dialog.KhachHangDialog;

public class KhachHangPanel extends JPanel {
    private final KhachHangService khachHangService = new KhachHangService();

    private final JTextField txtSearch = new JTextField(15);
    private final JComboBox<String> cboStatusFilter = new JComboBox<>(new String[]{"Tất cả", "HOAT_DONG", "NGUNG_HOAT_DONG"});

    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable table = new JTable(tableModel);
    private List<KhachHang> customerList;

    public KhachHangPanel() {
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
        String[] columns = {"Mã KH", "Họ và tên", "Số điện thoại", "Email", "Địa chỉ", "Ngày tạo", "Trạng thái"};
        tableModel.setColumnIdentifiers(columns);
        table.setRowHeight(26);
        table.setFont(fontReg);
        table.getTableHeader().setFont(fontBold);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(2).setCellRenderer(center);
        table.getColumnModel().getColumn(5).setCellRenderer(center);
        table.getColumnModel().getColumn(6).setCellRenderer(center);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. Bottom Actions
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlBottom.setOpaque(false);

        JButton btnAdd = new JButton("Thêm khách hàng");
        btnAdd.setFont(fontBold);
        btnAdd.setBackground(new Color(37, 99, 235));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> showAddDialog());

        JButton btnEdit = new JButton("Sửa thông tin");
        btnEdit.setFont(fontReg);
        btnEdit.addActionListener(e -> showEditDialog());

        JButton btnToggleStatus = new JButton("Ngừng / Kích hoạt");
        btnToggleStatus.setFont(fontReg);
        btnToggleStatus.addActionListener(e -> toggleStatus());

        JButton btnHistory = new JButton("Lịch sử mua hàng");
        btnHistory.setFont(fontReg);
        btnHistory.addActionListener(e -> showPurchaseHistory());

        pnlBottom.add(btnAdd);
        pnlBottom.add(btnEdit);
        pnlBottom.add(btnToggleStatus);
        pnlBottom.add(btnHistory);

        add(pnlBottom, BorderLayout.SOUTH);
    }

    public void loadData() {
        try {
            String kw = txtSearch.getText().trim();
            String status = (String) cboStatusFilter.getSelectedItem();

            customerList = khachHangService.searchCustomers(kw, status);
            tableModel.setRowCount(0);

            for (KhachHang kh : customerList) {
                tableModel.addRow(new Object[]{
                    kh.getFormattedId(),
                    kh.getHoTen(),
                    kh.getSoDienThoai(),
                    kh.getEmail() != null ? kh.getEmail() : "",
                    kh.getDiaChi() != null ? kh.getDiaChi() : "",
                    DateUtil.formatDisplayDateTime(kh.getNgayTao()),
                    "HOAT_DONG".equals(kh.getTrangThai()) ? "Hoạt động" : "Ngừng HĐ"
                });
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi nạp danh sách khách hàng: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        KhachHangDialog dialog = new KhachHangDialog(parent, null);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadData();
        }
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0 || customerList == null || row >= customerList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn khách hàng cần sửa");
            return;
        }
        KhachHang selected = customerList.get(row);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        KhachHangDialog dialog = new KhachHangDialog(parent, selected);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadData();
        }
    }

    private void toggleStatus() {
        int row = table.getSelectedRow();
        if (row < 0 || customerList == null || row >= customerList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn khách hàng để đổi trạng thái");
            return;
        }
        KhachHang selected = customerList.get(row);
        boolean isDeactivating = "HOAT_DONG".equalsIgnoreCase(selected.getTrangThai());
        String act = isDeactivating ? "NGỪNG HOẠT ĐỘNG" : "KÍCH HOẠT LẠI";

        if (!MessageUtil.showConfirm(this, "Bạn có chắc chắn muốn chuyển khách hàng '" + selected.getHoTen() + "' sang trạng thái " + act + "?")) {
            return;
        }

        try {
            khachHangService.toggleCustomerStatus(selected.getMaKhachHang());
            MessageUtil.showInfo(this, "Đổi trạng thái khách hàng thành công!");
            loadData();
        } catch (Exception e) {
            MessageUtil.showError(this, e.getMessage());
        }
    }

    private void showPurchaseHistory() {
        int row = table.getSelectedRow();
        if (row < 0 || customerList == null || row >= customerList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn khách hàng để xem lịch sử mua hàng");
            return;
        }
        KhachHang selected = customerList.get(row);
        try {
            List<HoaDon> invoices = khachHangService.getCustomerPurchaseHistory(selected.getMaKhachHang());
            Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
            JDialog dlg = new JDialog(parent, "Lịch Sử Mua Hàng - " + selected.getHoTen() + " (" + selected.getSoDienThoai() + ")", true);
            dlg.setSize(650, 400);
            dlg.setLocationRelativeTo(parent);

            String[] hCols = {"Mã HĐ", "Ngày mua", "Nhân viên", "Tổng thanh toán", "Phương thức", "Trạng thái"};
            DefaultTableModel hModel = new DefaultTableModel(hCols, 0);
            JTable hTable = new JTable(hModel);
            hTable.setRowHeight(24);

            for (HoaDon hd : invoices) {
                hModel.addRow(new Object[]{
                    hd.getFormattedId(),
                    DateUtil.formatDisplayDateTime(hd.getNgayLap()),
                    hd.getTenNhanVien(),
                    MoneyUtil.formatVN(hd.getTongThanhToan()),
                    "TIEN_MAT".equals(hd.getPhuongThucThanhToan()) ? "Tiền mặt" : "Chuyển khoản",
                    hd.isHoanThanh() ? "Hoàn thành" : "Đã hủy"
                });
            }

            dlg.add(new JScrollPane(hTable), BorderLayout.CENTER);
            dlg.setVisible(true);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi nạp lịch sử mua: " + e.getMessage());
        }
    }

    private void exportExcel() {
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất danh sách khách hàng đang hiển thị ra file Excel?")) {
            return;
        }
        try {
            File file = ExcelExporter.exportJTable(table, "DANH SÁCH KHÁCH HÀNG", "khach_hang", "KhachHang");
            MessageUtil.showInfo(this, "Xuất file Excel thành công:\n" + file.getAbsolutePath());
            FileUtil.openFile(file);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất file Excel: " + e.getMessage());
        }
    }
}
