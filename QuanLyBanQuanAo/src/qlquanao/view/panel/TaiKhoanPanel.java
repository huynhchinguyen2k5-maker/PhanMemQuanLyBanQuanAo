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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import qlquanao.export.ExcelExporter;
import qlquanao.model.TaiKhoan;
import qlquanao.service.TaiKhoanService;
import qlquanao.util.DateUtil;
import qlquanao.util.FileUtil;
import qlquanao.util.MessageUtil;
import qlquanao.view.dialog.TaiKhoanDialog;

public class TaiKhoanPanel extends JPanel {
    private final TaiKhoanService taiKhoanService = new TaiKhoanService();

    private final JTextField txtSearch = new JTextField(15);
    private final JComboBox<String> cboRoleFilter = new JComboBox<>(new String[]{"Tất cả", "QUANLY", "NHANVIEN"});
    private final JComboBox<String> cboStatusFilter = new JComboBox<>(new String[]{"Tất cả", "HOAT_DONG", "KHOA"});

    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable table = new JTable(tableModel);
    private List<TaiKhoan> accountList;

    public TaiKhoanPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initUI();
        loadData();
    }

    private void initUI() {
        Font fontBold = new Font("Segoe UI", Font.BOLD, 12);
        Font fontReg = new Font("Segoe UI", Font.PLAIN, 12);

        // 1. Top Panel: Search, Filter & Excel Export
        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        pnlTop.setOpaque(false);

        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlFilters.setOpaque(false);

        pnlFilters.add(new JLabel("Tìm kiếm:"));
        pnlFilters.add(txtSearch);
        pnlFilters.add(new JLabel("Vai trò:"));
        pnlFilters.add(cboRoleFilter);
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
            cboRoleFilter.setSelectedIndex(0);
            cboStatusFilter.setSelectedIndex(0);
            loadData();
        });
        pnlFilters.add(btnReset);

        pnlTop.add(pnlFilters, BorderLayout.WEST);

        // Top Right: Export Excel Button
        JButton btnExportExcel = new JButton("Xuất Excel (.xlsx)");
        btnExportExcel.setFont(fontBold);
        btnExportExcel.setBackground(new Color(16, 185, 129));
        btnExportExcel.setForeground(Color.WHITE);
        btnExportExcel.setFocusPainted(false);
        btnExportExcel.addActionListener(e -> exportExcel());
        pnlTop.add(btnExportExcel, BorderLayout.EAST);

        add(pnlTop, BorderLayout.NORTH);

        // 2. Center: Table
        String[] columns = {"Mã TK", "Tên đăng nhập", "Họ và tên", "Giới tính", "Ngày sinh", "Số điện thoại", "Email", "Vai trò", "Trạng thái", "Ngày tạo"};
        tableModel.setColumnIdentifiers(columns);
        table.setRowHeight(26);
        table.setFont(fontReg);
        table.getTableHeader().setFont(fontBold);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getColumnModel().getColumn(4).setCellRenderer(center);
        table.getColumnModel().getColumn(5).setCellRenderer(center);
        table.getColumnModel().getColumn(7).setCellRenderer(center);
        table.getColumnModel().getColumn(8).setCellRenderer(center);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. Bottom: Action Buttons
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlBottom.setOpaque(false);

        JButton btnAdd = new JButton("Thêm tài khoản");
        btnAdd.setFont(fontBold);
        btnAdd.setBackground(new Color(37, 99, 235));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> showAddDialog());

        JButton btnEdit = new JButton("Sửa thông tin");
        btnEdit.setFont(fontReg);
        btnEdit.addActionListener(e -> showEditDialog());

        JButton btnToggleLock = new JButton("Khóa / Mở khóa");
        btnToggleLock.setFont(fontReg);
        btnToggleLock.addActionListener(e -> toggleLock());

        JButton btnResetPass = new JButton("Đặt lại mật khẩu");
        btnResetPass.setFont(fontReg);
        btnResetPass.addActionListener(e -> resetPassword());

        pnlBottom.add(btnAdd);
        pnlBottom.add(btnEdit);
        pnlBottom.add(btnToggleLock);
        pnlBottom.add(btnResetPass);

        add(pnlBottom, BorderLayout.SOUTH);
    }

    public void loadData() {
        try {
            String kw = txtSearch.getText().trim();
            String role = (String) cboRoleFilter.getSelectedItem();
            String status = (String) cboStatusFilter.getSelectedItem();

            accountList = taiKhoanService.searchAccounts(kw, role, status);
            tableModel.setRowCount(0);

            for (TaiKhoan tk : accountList) {
                tableModel.addRow(new Object[]{
                    tk.getFormattedId(),
                    tk.getTenDangNhap(),
                    tk.getHoTen(),
                    tk.getGioiTinh() != null ? tk.getGioiTinh() : "",
                    tk.getNgaySinh() != null ? DateUtil.formatDisplayDate(tk.getNgaySinh()) : "",
                    tk.getSoDienThoai(),
                    tk.getEmail() != null ? tk.getEmail() : "",
                    tk.getVaiTro(),
                    "HOAT_DONG".equals(tk.getTrangThai()) ? "Hoạt động" : "Đã khóa",
                    DateUtil.formatDisplayDateTime(tk.getNgayTao())
                });
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi nạp danh sách tài khoản: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        TaiKhoanDialog dialog = new TaiKhoanDialog(parent, null);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadData();
        }
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0 || accountList == null || row >= accountList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một tài khoản từ danh sách để sửa");
            return;
        }
        TaiKhoan selected = accountList.get(row);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        TaiKhoanDialog dialog = new TaiKhoanDialog(parent, selected);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadData();
        }
    }

    private void toggleLock() {
        int row = table.getSelectedRow();
        if (row < 0 || accountList == null || row >= accountList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một tài khoản để khóa hoặc mở khóa");
            return;
        }
        TaiKhoan selected = accountList.get(row);
        boolean isLocking = "HOAT_DONG".equalsIgnoreCase(selected.getTrangThai());
        String actionName = isLocking ? "KHÓA" : "MỞ KHÓA";

        if (!MessageUtil.showConfirm(this, "Bạn có chắc chắn muốn " + actionName + " tài khoản '" + selected.getTenDangNhap() + "'?")) {
            return;
        }

        try {
            taiKhoanService.toggleLockAccount(selected.getMaTaiKhoan());
            MessageUtil.showInfo(this, actionName + " tài khoản thành công!");
            loadData();
        } catch (Exception e) {
            MessageUtil.showError(this, e.getMessage());
        }
    }

    private void resetPassword() {
        int row = table.getSelectedRow();
        if (row < 0 || accountList == null || row >= accountList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một tài khoản để đặt lại mật khẩu");
            return;
        }
        TaiKhoan selected = accountList.get(row);
        String newPass = JOptionPane.showInputDialog(this, "Nhập mật khẩu mới cho tài khoản '" + selected.getTenDangNhap() + "' (tối thiểu 6 ký tự):", "Đặt lại mật khẩu", JOptionPane.QUESTION_MESSAGE);
        if (newPass == null || newPass.trim().isEmpty()) return;

        try {
            taiKhoanService.resetPassword(selected.getMaTaiKhoan(), newPass.trim());
            MessageUtil.showInfo(this, "Đặt lại mật khẩu thành công!");
        } catch (Exception e) {
            MessageUtil.showError(this, e.getMessage());
        }
    }

    private void exportExcel() {
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất danh sách nhân viên đang hiển thị ra file Excel?")) {
            return;
        }
        try {
            File file = ExcelExporter.exportJTable(table, "DANH SÁCH TÀI KHOẢN & NHÂN VIÊN", "nhan_vien", "NhanVien");
            MessageUtil.showInfo(this, "Xuất file Excel thành công:\n" + file.getAbsolutePath());
            FileUtil.openFile(file);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất file Excel: " + e.getMessage());
        }
    }
}
