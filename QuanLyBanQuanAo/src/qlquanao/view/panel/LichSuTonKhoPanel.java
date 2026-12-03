package qlquanao.view.panel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import qlquanao.dao.LichSuTonKhoDAO;
import qlquanao.export.ExcelExporter;
import qlquanao.model.LichSuTonKho;
import qlquanao.util.DateUtil;
import qlquanao.util.FileUtil;
import qlquanao.util.MessageUtil;

public class LichSuTonKhoPanel extends JPanel {
    private final LichSuTonKhoDAO lichSuDAO = new LichSuTonKhoDAO();

    private final JTextField txtSearch = new JTextField(12);
    private final JComboBox<String> cboType = new JComboBox<>(new String[]{
        "Tất cả", "NHAP_BAN_DAU", "NHAP_THEM", "BAN_HANG", "DIEU_CHINH_TANG", "DIEU_CHINH_GIAM", "HOAN_KHO"
    });
    private final JTextField txtFromDate = new JTextField(8);
    private final JTextField txtToDate = new JTextField(8);

    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable table = new JTable(tableModel);

    public LichSuTonKhoPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initUI();
        loadData();
    }

    private void initUI() {
        Font fontBold = new Font("Segoe UI", Font.BOLD, 12);
        Font fontReg = new Font("Segoe UI", Font.PLAIN, 12);

        // 1. Top Panel: Search & Filters
        JPanel pnlTop = new JPanel(new BorderLayout(8, 8));
        pnlTop.setOpaque(false);

        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        pnlFilters.setOpaque(false);

        pnlFilters.add(new JLabel("Tìm:"));
        pnlFilters.add(txtSearch);
        pnlFilters.add(new JLabel("Loại GD:"));
        pnlFilters.add(cboType);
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
            cboType.setSelectedIndex(0);
            txtFromDate.setText("");
            txtToDate.setText("");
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
        String[] columns = {"Mã LS", "Thời gian", "Nhân viên", "Sản phẩm", "Size", "Màu", "Loại giao dịch", "Thay đổi", "Tồn trước", "Tồn sau", "Mã HĐ", "Ghi chú"};
        tableModel.setColumnIdentifiers(columns);
        table.setRowHeight(24);
        table.setFont(fontReg);
        table.getTableHeader().setFont(fontBold);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(1).setCellRenderer(center);
        table.getColumnModel().getColumn(4).setCellRenderer(center);
        table.getColumnModel().getColumn(5).setCellRenderer(center);
        table.getColumnModel().getColumn(6).setCellRenderer(center);
        table.getColumnModel().getColumn(7).setCellRenderer(center);
        table.getColumnModel().getColumn(8).setCellRenderer(center);
        table.getColumnModel().getColumn(9).setCellRenderer(center);
        table.getColumnModel().getColumn(10).setCellRenderer(center);

        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(125);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(11).setPreferredWidth(180);

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadData() {
        try {
            String kw = txtSearch.getText().trim();
            String tp = (String) cboType.getSelectedItem();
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

            List<LichSuTonKho> list = lichSuDAO.search(kw, tp, fDate, tDate);
            tableModel.setRowCount(0);

            for (LichSuTonKho ls : list) {
                String changeSign = (ls.getSoLuongThayDoi() > 0 ? "+" : "") + ls.getSoLuongThayDoi();
                tableModel.addRow(new Object[]{
                    ls.getFormattedId(),
                    DateUtil.formatDisplayDateTime(ls.getThoiGian()),
                    ls.getTenNhanVien(),
                    ls.getTenSanPham(),
                    ls.getKichCo(),
                    ls.getMauSac(),
                    ls.getTenLoaiGiaoDichVN(),
                    changeSign,
                    ls.getTonTruoc(),
                    ls.getTonSau(),
                    ls.getMaHoaDon() != null ? String.format("HD%05d", ls.getMaHoaDon()) : "-",
                    ls.getGhiChu() != null ? ls.getGhiChu() : ""
                });
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi nạp lịch sử kho: " + e.getMessage());
        }
    }

    private void exportExcel() {
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất nhật ký lịch sử tồn kho ra file Excel?")) {
            return;
        }
        try {
            File file = ExcelExporter.exportJTable(table, "NHẬT KÝ LỊCH SỬ BIẾN ĐỘNG TỒN KHO", "lich_su_ton_kho", "LichSuTonKho");
            MessageUtil.showInfo(this, "Xuất file Excel thành công:\n" + file.getAbsolutePath());
            FileUtil.openFile(file);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất file Excel: " + e.getMessage());
        }
    }
}
