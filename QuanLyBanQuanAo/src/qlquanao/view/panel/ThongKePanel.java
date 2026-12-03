package qlquanao.view.panel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartPanel;
import qlquanao.export.ExcelExporter;
import qlquanao.export.PdfExporter;
import qlquanao.service.ThongKeService;
import qlquanao.service.ThongKeService.DateRange;
import qlquanao.util.FileUtil;
import qlquanao.util.MessageUtil;
import qlquanao.util.MoneyUtil;
import qlquanao.view.component.ChartPanelFactory;
import qlquanao.view.component.DateRangePicker;
import qlquanao.view.component.ThongKeCard;

public class ThongKePanel extends JPanel {
    private final ThongKeService thongKeService = new ThongKeService();
    private final DateRangePicker datePicker = new DateRangePicker();
    private DateRange currentRange;

    private final JTabbedPane tabbedPane = new JTabbedPane();

    // Tab 1: Tổng quan
    private final ThongKeCard cardRev = new ThongKeCard("Tổng doanh thu", "0 đ", "Hóa đơn hoàn thành", new Color(37, 99, 235));
    private final ThongKeCard cardOrders = new ThongKeCard("Hóa đơn thành công", "0", "Đơn đã thanh toán", new Color(16, 185, 129));
    private final ThongKeCard cardItems = new ThongKeCard("Số lượng sản phẩm bán", "0", "Tổng áo/quần đã bán", new Color(245, 158, 11));
    private final ThongKeCard cardAvg = new ThongKeCard("Giá trị trung bình/đơn", "0 đ", "Hiệu quả trung bình", new Color(139, 92, 246));
    private final JPanel pnlTab1Chart = new JPanel(new BorderLayout());

    // Tab 2: Doanh thu
    private final DefaultTableModel modelRev = new DefaultTableModel();
    private final JTable tblRev = new JTable(modelRev);
    private final JPanel pnlTab2Chart = new JPanel(new BorderLayout());

    // Tab 3: Hóa đơn
    private final JPanel pnlTab3Charts = new JPanel(new GridLayout(1, 2, 10, 0));

    // Tab 4: Sản phẩm & Danh mục
    private final DefaultTableModel modelProd = new DefaultTableModel();
    private final JTable tblProd = new JTable(modelProd);
    private final JPanel pnlTab4Chart = new JPanel(new BorderLayout());

    // Tab 5: Size & Màu sắc
    private final DefaultTableModel modelSize = new DefaultTableModel();
    private final JTable tblSize = new JTable(modelSize);
    private final JPanel pnlTab5Charts = new JPanel(new GridLayout(1, 2, 10, 0));

    // Tab 6: Tồn kho
    private final DefaultTableModel modelStock = new DefaultTableModel();
    private final JTable tblStock = new JTable(modelStock);
    private final JPanel pnlTab6Chart = new JPanel(new BorderLayout());

    // Tab 7: Nhân viên
    private final DefaultTableModel modelStaff = new DefaultTableModel();
    private final JTable tblStaff = new JTable(modelStaff);
    private final JPanel pnlTab7Chart = new JPanel(new BorderLayout());

    // Tab 8: Khách hàng
    private final DefaultTableModel modelCust = new DefaultTableModel();
    private final JTable tblCust = new JTable(modelCust);
    private final JPanel pnlTab8Chart = new JPanel(new BorderLayout());

    public ThongKePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        initUI();
    }

    private void initUI() {
        Font fontBold = new Font("Segoe UI", Font.BOLD, 12);
        Font fontReg = new Font("Segoe UI", Font.PLAIN, 12);

        // Top: Date Range Picker & Export
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setOpaque(false);
        pnlTop.add(datePicker, BorderLayout.WEST);

        JPanel pnlExport = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        pnlExport.setOpaque(false);

        JButton btnExportExcel = new JButton("Xuất Báo Cáo Excel");
        btnExportExcel.setFont(fontBold);
        btnExportExcel.setBackground(new Color(16, 185, 129));
        btnExportExcel.setForeground(Color.WHITE);
        btnExportExcel.addActionListener(e -> exportActiveTabExcel());
        pnlExport.add(btnExportExcel);

        JButton btnExportPdf = new JButton("Xuất Báo Cáo PDF");
        btnExportPdf.setFont(fontBold);
        btnExportPdf.setBackground(new Color(220, 38, 38));
        btnExportPdf.setForeground(Color.WHITE);
        btnExportPdf.addActionListener(e -> exportActiveTabPdf());
        pnlExport.add(btnExportPdf);

        pnlTop.add(pnlExport, BorderLayout.EAST);
        add(pnlTop, BorderLayout.NORTH);

        // 8 Tabs
        tabbedPane.setFont(fontBold);
        tabbedPane.addTab("1. Tổng quan", buildTab1());
        tabbedPane.addTab("2. Doanh thu", buildTab2());
        tabbedPane.addTab("3. Hóa đơn", buildTab3());
        tabbedPane.addTab("4. Sản phẩm & DM", buildTab4());
        tabbedPane.addTab("5. Size & Màu", buildTab5());
        tabbedPane.addTab("6. Tồn kho", buildTab6());
        tabbedPane.addTab("7. Nhân viên", buildTab7());
        tabbedPane.addTab("8. Khách hàng", buildTab8());

        add(tabbedPane, BorderLayout.CENTER);

        datePicker.setListener(range -> {
            this.currentRange = range;
            loadAllReports();
        });
    }

    // --- Tab 1 ---
    private JPanel buildTab1() {
        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setOpaque(false);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlCards = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlCards.setOpaque(false);
        pnlCards.add(cardRev);
        pnlCards.add(cardOrders);
        pnlCards.add(cardItems);
        pnlCards.add(cardAvg);
        pnl.add(pnlCards, BorderLayout.NORTH);

        pnlTab1Chart.setBackground(Color.WHITE);
        pnlTab1Chart.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        pnl.add(pnlTab1Chart, BorderLayout.CENTER);
        return pnl;
    }

    // --- Tab 2 ---
    private JPanel buildTab2() {
        JPanel pnl = new JPanel(new GridLayout(1, 2, 10, 0));
        pnl.setOpaque(false);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelRev.setColumnIdentifiers(new String[]{"Mốc thời gian", "Doanh thu (VNĐ)"});
        tblRev.setRowHeight(24);
        pnl.add(new JScrollPane(tblRev));

        pnlTab2Chart.setBackground(Color.WHITE);
        pnlTab2Chart.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        pnl.add(pnlTab2Chart);
        return pnl;
    }

    // --- Tab 3 ---
    private JPanel buildTab3() {
        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setOpaque(false);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnl.add(pnlTab3Charts, BorderLayout.CENTER);
        return pnl;
    }

    // --- Tab 4 ---
    private JPanel buildTab4() {
        JPanel pnl = new JPanel(new GridLayout(1, 2, 10, 0));
        pnl.setOpaque(false);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelProd.setColumnIdentifiers(new String[]{"Mã SP", "Tên sản phẩm", "Danh mục", "Đã bán", "Doanh thu"});
        tblProd.setRowHeight(24);
        pnl.add(new JScrollPane(tblProd));

        pnlTab4Chart.setBackground(Color.WHITE);
        pnlTab4Chart.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        pnl.add(pnlTab4Chart);
        return pnl;
    }

    // --- Tab 5 ---
    private JPanel buildTab5() {
        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setOpaque(false);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelSize.setColumnIdentifiers(new String[]{"Phân loại (Size / Màu)", "Số lượng đã bán"});
        tblSize.setRowHeight(24);

        JPanel pnlSplit = new JPanel(new GridLayout(1, 2, 10, 0));
        pnlSplit.setOpaque(false);
        pnlSplit.add(new JScrollPane(tblSize));
        pnlSplit.add(pnlTab5Charts);

        pnl.add(pnlSplit, BorderLayout.CENTER);
        return pnl;
    }

    // --- Tab 6 ---
    private JPanel buildTab6() {
        JPanel pnl = new JPanel(new GridLayout(1, 2, 10, 0));
        pnl.setOpaque(false);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelStock.setColumnIdentifiers(new String[]{"Chỉ số tồn kho", "Số lượng"});
        tblStock.setRowHeight(26);
        pnl.add(new JScrollPane(tblStock));

        pnlTab6Chart.setBackground(Color.WHITE);
        pnlTab6Chart.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        pnl.add(pnlTab6Chart);
        return pnl;
    }

    // --- Tab 7 ---
    private JPanel buildTab7() {
        JPanel pnl = new JPanel(new GridLayout(1, 2, 10, 0));
        pnl.setOpaque(false);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelStaff.setColumnIdentifiers(new String[]{"Mã NV", "Họ tên", "Số đơn", "Doanh thu (VNĐ)"});
        tblStaff.setRowHeight(24);
        pnl.add(new JScrollPane(tblStaff));

        pnlTab7Chart.setBackground(Color.WHITE);
        pnlTab7Chart.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        pnl.add(pnlTab7Chart);
        return pnl;
    }

    // --- Tab 8 ---
    private JPanel buildTab8() {
        JPanel pnl = new JPanel(new GridLayout(1, 2, 10, 0));
        pnl.setOpaque(false);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelCust.setColumnIdentifiers(new String[]{"Mã KH", "Họ tên", "Điện thoại", "Lượt mua", "Chi tiêu (VNĐ)"});
        tblCust.setRowHeight(24);
        pnl.add(new JScrollPane(tblCust));

        pnlTab8Chart.setBackground(Color.WHITE);
        pnlTab8Chart.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        pnl.add(pnlTab8Chart);
        return pnl;
    }

    private void loadAllReports() {
        if (currentRange == null) return;
        try {
            // Tab 1: Tổng quan
            Map<String, Object> kpi = thongKeService.getOverviewKpis(currentRange);
            long rev = (Long) kpi.getOrDefault("tongDoanhThu", 0L);
            long orders = (Long) kpi.getOrDefault("soHoaDon", 0L);
            long items = (Long) kpi.getOrDefault("tongSoLuongBan", 0L);
            long avg = (Long) kpi.getOrDefault("giaTriTrungBinh", 0L);

            cardRev.setValue(MoneyUtil.formatVN(rev));
            cardOrders.setValue(String.valueOf(orders));
            cardItems.setValue(String.valueOf(items));
            cardAvg.setValue(MoneyUtil.formatVN(avg));

            Map<String, Long> revByTime = thongKeService.getRevenueByTime(currentRange);
            pnlTab1Chart.removeAll();
            pnlTab1Chart.add(ChartPanelFactory.createLineChart("Doanh thu trong kỳ (" + currentRange.description + ")", "Thời gian", "VNĐ", revByTime, new Color(37, 99, 235)), BorderLayout.CENTER);
            pnlTab1Chart.revalidate();
            pnlTab1Chart.repaint();

            // Tab 2: Doanh thu chi tiết
            modelRev.setRowCount(0);
            for (Map.Entry<String, Long> e : revByTime.entrySet()) {
                modelRev.addRow(new Object[]{e.getKey(), MoneyUtil.formatVN(e.getValue())});
            }
            pnlTab2Chart.removeAll();
            pnlTab2Chart.add(ChartPanelFactory.createBarChart("Doanh thu theo mốc thời gian", "Mốc", "VNĐ", revByTime, new Color(16, 185, 129)), BorderLayout.CENTER);
            pnlTab2Chart.revalidate();
            pnlTab2Chart.repaint();

            // Tab 3: Hóa đơn
            Map<String, Long> statusStats = thongKeService.getInvoiceStatusStats(currentRange);
            Map<String, Long> payStats = thongKeService.getPaymentMethodStats(currentRange);
            pnlTab3Charts.removeAll();
            pnlTab3Charts.add(ChartPanelFactory.createPieChart("Tỷ trọng trạng thái hóa đơn", statusStats));
            pnlTab3Charts.add(ChartPanelFactory.createPieChart("Tỷ trọng hình thức thanh toán", payStats));
            pnlTab3Charts.revalidate();
            pnlTab3Charts.repaint();

            // Tab 4: Sản phẩm & Danh mục
            List<Map<String, Object>> topList = thongKeService.getTopProducts(currentRange, 10);
            modelProd.setRowCount(0);
            for (Map<String, Object> m : topList) {
                modelProd.addRow(new Object[]{
                    String.format("SP%05d", m.get("maSanPham")),
                    m.get("tenSanPham"),
                    m.get("tenDanhMuc"),
                    m.get("soLuongBan"),
                    MoneyUtil.formatVN((Long) m.get("doanhThu"))
                });
            }
            Map<String, Long> catRev = thongKeService.getRevenueByCategory(currentRange);
            pnlTab4Chart.removeAll();
            pnlTab4Chart.add(ChartPanelFactory.createPieChart("Doanh thu theo danh mục sản phẩm", catRev), BorderLayout.CENTER);
            pnlTab4Chart.revalidate();
            pnlTab4Chart.repaint();

            // Tab 5: Size & Màu
            Map<String, Integer> sizeStats = thongKeService.getSalesBySize(currentRange);
            Map<String, Integer> colorStats = thongKeService.getSalesByColor(currentRange);
            modelSize.setRowCount(0);
            for (Map.Entry<String, Integer> e : sizeStats.entrySet()) {
                modelSize.addRow(new Object[]{"Size: " + e.getKey(), e.getValue()});
            }
            for (Map.Entry<String, Integer> e : colorStats.entrySet()) {
                modelSize.addRow(new Object[]{"Màu: " + e.getKey(), e.getValue()});
            }
            pnlTab5Charts.removeAll();
            pnlTab5Charts.add(ChartPanelFactory.createBarChart("Sản lượng theo Size", "Size", "Số lượng", sizeStats, new Color(59, 130, 246)));
            pnlTab5Charts.add(ChartPanelFactory.createBarChart("Sản lượng theo Màu", "Màu sắc", "Số lượng", colorStats, new Color(245, 158, 11)));
            pnlTab5Charts.revalidate();
            pnlTab5Charts.repaint();

            // Tab 6: Tồn kho
            Map<String, Integer> stockSummary = thongKeService.getStockStatusSummary();
            int inStock = stockSummary.getOrDefault("conHang", 0);
            int lowStock = stockSummary.getOrDefault("sapHet", 0);
            int outOfStock = stockSummary.getOrDefault("hetHang", 0);
            modelStock.setRowCount(0);
            modelStock.addRow(new Object[]{"Tổng tồn kho toàn hệ thống", stockSummary.getOrDefault("tongTon", 0)});
            modelStock.addRow(new Object[]{"Số biến thể còn hàng", inStock});
            modelStock.addRow(new Object[]{"Số biến thể sắp hết hàng", lowStock});
            modelStock.addRow(new Object[]{"Số biến thể đã hết hàng", outOfStock});

            Map<String, Integer> stockByStatus = new LinkedHashMap<>();
            stockByStatus.put("Còn hàng", inStock);
            stockByStatus.put("Sắp hết hàng", lowStock);
            stockByStatus.put("Hết hàng", outOfStock);
            pnlTab6Chart.removeAll();
            pnlTab6Chart.add(ChartPanelFactory.createPieChart("Cơ cấu tình trạng tồn kho hiện tại", stockByStatus), BorderLayout.CENTER);
            pnlTab6Chart.revalidate();
            pnlTab6Chart.repaint();

            // Tab 7: Nhân viên
            List<Map<String, Object>> staffStats = thongKeService.getStaffSalesStats(currentRange);
            modelStaff.setRowCount(0);
            for (Map<String, Object> m : staffStats) {
                modelStaff.addRow(new Object[]{
                    String.format("TK%05d", m.get("maTaiKhoan")),
                    m.get("hoTen"),
                    m.get("soHoaDon"),
                    MoneyUtil.formatVN((Long) m.get("doanhThu"))
                });
            }
            pnlTab7Chart.removeAll();
            pnlTab7Chart.add(ChartPanelFactory.createHorizontalBarChart("Doanh thu theo nhân viên", "Nhân viên", "VNĐ", extractStaffMap(staffStats), new Color(16, 185, 129)), BorderLayout.CENTER);
            pnlTab7Chart.revalidate();
            pnlTab7Chart.repaint();

            // Tab 8: Khách hàng
            List<Map<String, Object>> custStats = thongKeService.getTopCustomers(currentRange, 10);
            modelCust.setRowCount(0);
            for (Map<String, Object> m : custStats) {
                modelCust.addRow(new Object[]{
                    String.format("KH%05d", m.get("maKhachHang")),
                    m.get("hoTen"),
                    m.get("soDienThoai"),
                    m.get("soLanMua"),
                    MoneyUtil.formatVN((Long) m.get("tongChiTieu"))
                });
            }
            pnlTab8Chart.removeAll();
            pnlTab8Chart.add(ChartPanelFactory.createHorizontalBarChart("Top khách hàng chi tiêu", "Khách hàng", "VNĐ", extractCustMap(custStats), new Color(139, 92, 246)), BorderLayout.CENTER);
            pnlTab8Chart.revalidate();
            pnlTab8Chart.repaint();

        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi cập nhật báo cáo: " + e.getMessage());
        }
    }

    private Map<String, Long> extractStaffMap(List<Map<String, Object>> list) {
        Map<String, Long> map = new java.util.LinkedHashMap<>();
        for (Map<String, Object> m : list) {
            map.put((String) m.get("hoTen"), (Long) m.get("doanhThu"));
        }
        return map;
    }

    private Map<String, Long> extractCustMap(List<Map<String, Object>> list) {
        Map<String, Long> map = new java.util.LinkedHashMap<>();
        for (Map<String, Object> m : list) {
            map.put((String) m.get("hoTen"), (Long) m.get("tongChiTieu"));
        }
        return map;
    }

    private JTable getActiveTable() {
        int idx = tabbedPane.getSelectedIndex();
        switch (idx) {
            case 1: return tblRev;
            case 3: return tblProd;
            case 4: return tblSize;
            case 5: return tblStock;
            case 6: return tblStaff;
            case 7: return tblCust;
            default: return tblProd;
        }
    }

    private void exportActiveTabExcel() {
        JTable activeTable = getActiveTable();
        String title = "BÁO CÁO " + tabbedPane.getTitleAt(tabbedPane.getSelectedIndex()).toUpperCase();
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất nội dung tab '" + tabbedPane.getTitleAt(tabbedPane.getSelectedIndex()) + "' ra file Excel không?")) {
            return;
        }
        try {
            File file = ExcelExporter.exportJTable(activeTable, title, "thong_ke", "BaoCaoThongKe");
            MessageUtil.showInfo(this, "Xuất báo cáo Excel thành công:\n" + file.getAbsolutePath());
            FileUtil.openFile(file);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất báo cáo Excel: " + e.getMessage());
        }
    }

    private void exportActiveTabPdf() {
        JTable activeTable = getActiveTable();
        String title = "BÁO CÁO " + tabbedPane.getTitleAt(tabbedPane.getSelectedIndex()).toUpperCase();
        if (!MessageUtil.showConfirm(this, "Bạn có muốn xuất nội dung tab '" + tabbedPane.getTitleAt(tabbedPane.getSelectedIndex()) + "' ra file PDF không?")) {
            return;
        }
        try {
            File file = PdfExporter.exportTablePdf(activeTable, title, "bao_cao", "BaoCaoThongKe");
            MessageUtil.showInfo(this, "Xuất báo cáo PDF thành công:\n" + file.getAbsolutePath());
            FileUtil.openFile(file);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi xuất báo cáo PDF: " + e.getMessage());
        }
    }
}
