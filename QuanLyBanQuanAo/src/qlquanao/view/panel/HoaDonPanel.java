package qlquanao.view.panel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.io.File;
import java.time.LocalDate;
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
import qlquanao.export.PdfExporter;
import qlquanao.model.ChiTietHoaDon;
import qlquanao.model.HoaDon;
import qlquanao.model.TaiKhoan;
import qlquanao.service.DangNhapService;
import qlquanao.service.HoaDonService;
import qlquanao.util.DateUtil;
import qlquanao.util.FileUtil;
import qlquanao.util.MessageUtil;
import qlquanao.util.MoneyUtil;
import qlquanao.view.dialog.ChiTietHoaDonDialog;

public class HoaDonPanel extends JPanel {
    private final HoaDonService hoaDonService = new HoaDonService();

    private final JTextField txtSearch = new JTextField(12);
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[]{"Tất cả", "HOAN_THANH", "DA_HUY"});
    private final JComboBox<String> cboPayment = new JComboBox<>(new String[]{"Tất cả", "TIEN_MAT", "CHUYEN_KHOAN"});
    private final JTextField txtFromDate = new JTextField(8);
    private final JTextField txtToDate = new JTextField(8);

    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable table = new JTable(tableModel);
    private List<HoaDon> invoiceList;

    private JButton btnCancelInvoice;

    public HoaDonPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initUI();
        loadData();
    }

    private void initUI() {
        Font fontBold = new Font("Segoe UI", Font.BOLD, 12);
        Font fontReg = new Font("Segoe UI", Font.PLAIN, 12);

        // 1. Top Panel: Search, Filters & Export Buttons
        JPanel pnlTop = new JPanel(new BorderLayout(8, 8));
        pnlTop.setOpaque(false);

        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        pnlFilters.setOpaque(false);

        pnlFilters.add(new JLabel("Tìm:"));
        pnlFilters.add(txtSearch);

        pnlFilters.add(new JLabel("Trạng thái:"));
        pnlFilters.add(cboStatus);

        pnlFilters.add(new JLabel("Hình thức:"));
        pnlFilters.add(cboPayment);

        pnlFilters.add(new JLabel("Từ:"));
        pnlFilters.add(txtFromDate);
        pnlFilters.add(new JLabel("Đến:"));
        pnlFilters.add(txtToDate);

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
            cboStatus.setSelectedIndex(0);
            cboPayment.setSelectedIndex(0);
            txtFromDate.setText("");
            txtToDate.setText("");
            loadData();
        });
        pnlFilters.add(btnReset);

        pnlTop.add(pnlFilters, BorderLayout.WEST);

        // Top Right: Export Excel
        JPanel pnlExport = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        pnlExport.setOpaque(false);

        JButton btnExportExcel = new JButton("Xuất Excel (.xlsx)");
        btnExportExcel.setFont(fontBold);
        btnExportExcel.setBackground(new Color(16, 185, 129));
        btnExportExcel.setForeground(Color.WHITE);
        btnExportExcel.setFocusPainted(false);
        btnExportExcel.addActionListener(e -> exportExcel());
        pnlExport.add(btnExportExcel);

        pnlTop.add(pnlExport, BorderLayout.EAST);
        add(pnlTop, BorderLayout.NORTH);

        // 2. Center Table
        String[] columns = {"Mã HĐ", "Thời gian lập", "Nhân viên", "Khách hàng", "Tiền hàng", "Giảm giá", "Tổng thanh toán", "Phương thức", "Trạng thái"};
        tableModel.setColumnIdentifiers(columns);
        table.setRowHeight(26);
        table.setFont(fontReg);
        table.getTableHeader().setFont(fontBold);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(1).setCellRenderer(center);
        table.getColumnModel().getColumn(7).setCellRenderer(center);
        table.getColumnModel().getColumn(8).setCellRenderer(center);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(right);
        table.getColumnModel().getColumn(5).setCellRenderer(right);
        table.getColumnModel().getColumn(6).setCellRenderer(right);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. Bottom Actions
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlBottom.setOpaque(false);

        JButton btnViewDetails = new JButton("Xem chi tiết hóa đơn");
        btnViewDetails.setFont(fontBold);
        btnViewDetails.setBackground(new Color(37, 99, 235));
        btnViewDetails.setForeground(Color.WHITE);
        btnViewDetails.addActionListener(e -> showDetails());

        JButton btnPrintPdf = new JButton("In lại / Xuất PDF");
        btnPrintPdf.setFont(fontBold);
        btnPrintPdf.setBackground(new Color(220, 38, 38));
        btnPrintPdf.setForeground(Color.WHITE);
        btnPrintPdf.addActionListener(e -> exportSinglePdf());

        btnCancelInvoice = new JButton("Hủy hóa đơn (Quản lý)");
        btnCancelInvoice.setFont(fontBold);
        btnCancelInvoice.setBackground(new Color(185, 28, 28));
        btnCancelInvoice.setForeground(Color.WHITE);
        btnCancelInvoice.addActionListener(e -> cancelInvoice());

        pnlBottom.add(btnViewDetails);
        pnlBottom.add(btnPrintPdf);
        pnlBottom.add(btnCancelInvoice);

        add(pnlBottom, BorderLayout.SOUTH);

        // Check manager role for invoice cancellation
        boolean isManager = DangNhapService.isManager();
        btnCancelInvoice.setVisible(isManager);
    }

    public void loadData() {
        try {
            String kw = txtSearch.getText().trim();
            String st = (String) cboStatus.getSelectedItem();
            String pt = (String) cboPayment.getSelectedItem();
            String fDate = txtFromDate.getText().trim();
            String tDate = txtToDate.getText().trim();

            if (!fDate.isEmpty()) {
                LocalDate d = DateUtil.parseDate(fDate);
                if (d != null) fDate = d.format(DateUtil.DB_DATE_FORMAT);
            }
            if (!tDate.isEmpty()) {
                LocalDate d = DateUtil.parseDate(tDate);
                if (d != null) tDate = d.format(DateUtil.DB_DATE_FORMAT);
            }

            invoiceList = hoaDonService.searchInvoices(kw, st, pt, fDate, tDate);
            tableModel.setRowCount(0);

            for (HoaDon hd : invoiceList) {
                tableModel.addRow(new Object[]{
                    hd.getFormattedId(),
                    DateUtil.formatDisplayDateTime(hd.getNgayLap()),
                    hd.getTenNhanVien(),
                    hd.getTenKhachHang() != null ? hd.getTenKhachHang() : "Khách mua lẻ",
                    MoneyUtil.formatVN(hd.getTongTienHang()),
                    MoneyUtil.formatVN(hd.getGiamGia()),
                    MoneyUtil.formatVN(hd.getTongThanhToan()),
                    "TIEN_MAT".equals(hd.getPhuongThucThanhToan()) ? "Tiền mặt" : "Chuyển khoản",
                    hd.isHoanThanh() ? "Hoàn thành" : "Đã hủy"
                });
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi nạp hóa đơn: " + e.getMessage());
        }
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || invoiceList == null || row >= invoiceList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một hóa đơn từ bảng để xem chi tiết");
            return;
        }
        HoaDon selected = invoiceList.get(row);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        ChiTietHoaDonDialog dialog = new ChiTietHoaDonDialog(parent, selected);
        dialog.setVisible(true);
    }

    private void exportSinglePdf() {
        int row = table.getSelectedRow();
        if (row < 0 || invoiceList == null || row >= invoiceList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn một hóa đơn để xuất PDF");
            return;
        }
        HoaDon selected = invoiceList.get(row);
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất hóa đơn " + selected.getFormattedId() + " ra file PDF không?")) {
            return;
        }

        try {
            List<ChiTietHoaDon> details = hoaDonService.getInvoiceDetails(selected.getMaHoaDon());
            File pdf = PdfExporter.exportInvoicePdf(selected, details);
            MessageUtil.showInfo(this, "Xuất hóa đơn PDF thành công:\n" + pdf.getAbsolutePath());
            FileUtil.openFile(pdf);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất hóa đơn PDF: " + e.getMessage());
        }
    }

    private void cancelInvoice() {
        int row = table.getSelectedRow();
        if (row < 0 || invoiceList == null || row >= invoiceList.size()) {
            MessageUtil.showWarning(this, "Vui lòng chọn hóa đơn cần hủy");
            return;
        }
        HoaDon selected = invoiceList.get(row);

        if (selected.isDaHuy()) {
            MessageUtil.showWarning(this, "Hóa đơn này đã ở trạng thái ĐÃ HỦY từ trước, không thể hủy lần nữa!");
            return;
        }

        TaiKhoan current = DangNhapService.getCurrentUser();
        if (current == null || !current.isQuanLy()) {
            MessageUtil.showError(this, "Chỉ tài khoản Quản lý mới có quyền hủy hóa đơn!");
            return;
        }

        String reason = JOptionPane.showInputDialog(this,
            "Nhập lý do hủy hóa đơn " + selected.getFormattedId() + " (Bắt buộc):\n" +
            "LƯU Ý: Hủy hóa đơn sẽ tự động hoàn trả số lượng toàn bộ sản phẩm về kho!",
            "Xác nhận hủy hóa đơn", JOptionPane.WARNING_MESSAGE);

        if (reason == null || reason.trim().isEmpty()) {
            return;
        }

        try {
            hoaDonService.cancelInvoice(selected.getMaHoaDon(), current.getMaTaiKhoan(), reason);
            MessageUtil.showInfo(this, "Hủy hóa đơn thành công! Hàng hóa đã được hoàn kho và ghi lịch sử HOAN_KHO.");
            loadData();
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi khi hủy hóa đơn: " + e.getMessage());
        }
    }

    private void exportExcel() {
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất danh sách hóa đơn đang lọc ra file Excel?")) {
            return;
        }
        try {
            File file = ExcelExporter.exportJTable(table, "DANH SÁCH HÓA ĐƠN BÁN HÀNG", "hoa_don", "HoaDon");
            MessageUtil.showInfo(this, "Xuất file Excel thành công:\n" + file.getAbsolutePath());
            FileUtil.openFile(file);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất file Excel: " + e.getMessage());
        }
    }
}
