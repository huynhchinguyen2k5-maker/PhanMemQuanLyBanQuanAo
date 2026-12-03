package qlquanao.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import qlquanao.export.PdfExporter;
import qlquanao.model.ChiTietHoaDon;
import qlquanao.model.HoaDon;
import qlquanao.service.HoaDonService;
import qlquanao.util.DateUtil;
import qlquanao.util.FileUtil;
import qlquanao.util.MessageUtil;
import qlquanao.util.MoneyUtil;

public class ChiTietHoaDonDialog extends JDialog {
    private final HoaDon invoice;
    private final HoaDonService hoaDonService = new HoaDonService();
    private List<ChiTietHoaDon> details;

    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable table = new JTable(tableModel);

    public ChiTietHoaDonDialog(Frame parent, HoaDon invoice) {
        super(parent, "Chi Tiết Hóa Đơn - " + invoice.getFormattedId(), true);
        this.invoice = invoice;
        initUI();
        loadDetails();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setSize(780, 560);
        setLocationRelativeTo(getParent());

        // 1. Info Header
        JPanel pnlHeader = new JPanel(new GridLayout(3, 2, 8, 4));
        pnlHeader.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Thông tin chung"),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        Font boldFont = new Font("Segoe UI", Font.BOLD, 12);
        Font regFont = new Font("Segoe UI", Font.PLAIN, 12);

        String nv = invoice.getTenNhanVien() != null ? invoice.getTenNhanVien() : ("TK" + invoice.getMaTaiKhoan());
        String kh = invoice.getTenKhachHang() != null ? invoice.getTenKhachHang() : "Khách mua lẻ";
        String sdt = invoice.getSdtKhachHang() != null ? invoice.getSdtKhachHang() : "-";
        String pt = "TIEN_MAT".equalsIgnoreCase(invoice.getPhuongThucThanhToan()) ? "Tiền mặt" : "Chuyển khoản";

        pnlHeader.add(createLabelPair("Mã hóa đơn: ", invoice.getFormattedId(), boldFont, boldFont));
        pnlHeader.add(createLabelPair("Thời gian lập: ", DateUtil.formatDisplayDateTime(invoice.getNgayLap()), boldFont, regFont));
        pnlHeader.add(createLabelPair("Nhân viên bán: ", nv, boldFont, regFont));
        pnlHeader.add(createLabelPair("Khách hàng: ", kh + " (" + sdt + ")", boldFont, regFont));
        pnlHeader.add(createLabelPair("Hình thức: ", pt, boldFont, regFont));

        String stText = invoice.isHoanThanh() ? "Hoàn thành" : ("ĐÃ HỦY (" + (invoice.getLyDoHuy() != null ? invoice.getLyDoHuy() : "") + ")");
        Color stColor = invoice.isHoanThanh() ? new Color(16, 185, 129) : new Color(220, 38, 38);
        JLabel lblStatus = new JLabel(stText);
        lblStatus.setFont(boldFont);
        lblStatus.setForeground(stColor);
        JPanel pnlStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlStatus.add(new JLabel("Trạng thái: "));
        pnlStatus.add(lblStatus);
        pnlHeader.add(pnlStatus);

        add(pnlHeader, BorderLayout.NORTH);

        // 2. Center Table
        String[] cols = {"STT", "Tên sản phẩm", "Size", "Màu sắc", "Đơn giá", "Số lượng", "Giảm giá", "Thành tiền"};
        tableModel.setColumnIdentifiers(cols);
        table.setRowHeight(24);
        table.setFont(regFont);
        table.getTableHeader().setFont(boldFont);

        // Renderers
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(2).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getColumnModel().getColumn(5).setCellRenderer(center);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(right);
        table.getColumnModel().getColumn(6).setCellRenderer(right);
        table.getColumnModel().getColumn(7).setCellRenderer(right);

        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. Footer Summary & Actions
        JPanel pnlBottom = new JPanel(new BorderLayout(10, 10));
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(6, 12, 10, 12));

        JPanel pnlSummary = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 4));
        JLabel lblTotalHang = new JLabel("Tiền hàng: " + MoneyUtil.formatVN(invoice.getTongTienHang()));
        JLabel lblDiscount = new JLabel("Giảm giá: -" + MoneyUtil.formatVN(invoice.getGiamGia()));
        JLabel lblPay = new JLabel("Tổng thanh toán: " + MoneyUtil.formatVN(invoice.getTongThanhToan()));
        lblPay.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblPay.setForeground(new Color(37, 99, 235));

        pnlSummary.add(lblTotalHang);
        pnlSummary.add(lblDiscount);
        pnlSummary.add(lblPay);
        pnlBottom.add(pnlSummary, BorderLayout.NORTH);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        JButton btnExportPdf = new JButton("Xuất Hóa Đơn PDF");
        btnExportPdf.setBackground(new Color(220, 38, 38));
        btnExportPdf.setForeground(Color.WHITE);
        btnExportPdf.setFont(boldFont);
        btnExportPdf.setFocusPainted(false);
        btnExportPdf.addActionListener(e -> exportPdf());

        JButton btnClose = new JButton("Đóng");
        btnClose.setFont(regFont);
        btnClose.addActionListener(e -> dispose());

        pnlActions.add(btnExportPdf);
        pnlActions.add(btnClose);
        pnlBottom.add(pnlActions, BorderLayout.SOUTH);

        add(pnlBottom, BorderLayout.SOUTH);
    }

    private JPanel createLabelPair(String label, String value, Font fLabel, Font fValue) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        JLabel lbl = new JLabel(label);
        lbl.setFont(fLabel);
        JLabel val = new JLabel(value);
        val.setFont(fValue);
        p.add(lbl);
        p.add(val);
        return p;
    }

    private void loadDetails() {
        try {
            details = hoaDonService.getInvoiceDetails(invoice.getMaHoaDon());
            tableModel.setRowCount(0);
            int stt = 1;
            for (ChiTietHoaDon ct : details) {
                tableModel.addRow(new Object[]{
                    stt++,
                    ct.getTenSanPhamLucBan(),
                    ct.getKichCoLucBan(),
                    ct.getMauSacLucBan(),
                    MoneyUtil.formatNumber(ct.getDonGiaBan()),
                    ct.getSoLuong(),
                    MoneyUtil.formatNumber(ct.getGiamGiaDong()),
                    MoneyUtil.formatVN(ct.getThanhTien())
                });
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tải chi tiết: " + e.getMessage());
        }
    }

    private void exportPdf() {
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất hóa đơn " + invoice.getFormattedId() + " ra file PDF không?")) {
            return;
        }
        try {
            File pdfFile = PdfExporter.exportInvoicePdf(invoice, details);
            MessageUtil.showInfo(this, "Xuất hóa đơn PDF thành công:\n" + pdfFile.getAbsolutePath());
            FileUtil.openFile(pdfFile);
        } catch (Exception ex) {
            MessageUtil.showError(this, "Lỗi xuất PDF: " + ex.getMessage());
        }
    }
}
