package qlquanao.view.panel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartPanel;
import qlquanao.service.ThongKeService;
import qlquanao.service.ThongKeService.DateRange;
import qlquanao.util.DateUtil;
import qlquanao.util.MoneyUtil;
import qlquanao.view.component.ChartPanelFactory;
import qlquanao.view.component.ThongKeCard;

public class TongQuanPanel extends JPanel {
    private final ThongKeService thongKeService = new ThongKeService();

    private final ThongKeCard cardDoanhThu = new ThongKeCard("Doanh thu tháng này", "0 đ", "Hóa đơn hoàn thành", new Color(37, 99, 235));
    private final ThongKeCard cardHoaDon = new ThongKeCard("Số hóa đơn thành công", "0", "Đơn hàng đã thanh toán", new Color(16, 185, 129));
    private final ThongKeCard cardSanPham = new ThongKeCard("Số sản phẩm đã bán", "0", "Tổng sản lượng xuất bán", new Color(245, 158, 11));
    private final ThongKeCard cardGiaTriTB = new ThongKeCard("Giá trị trung bình/đơn", "0 đ", "Hiệu quả doanh thu/hóa đơn", new Color(139, 92, 246));

    private final JPanel pnlChartContainer = new JPanel(new BorderLayout());
    private final DefaultTableModel topProductsModel = new DefaultTableModel();
    private final JTable tblTopProducts = new JTable(topProductsModel);

    public TongQuanPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initUI();
        loadData();
    }

    private void initUI() {
        // 1. KPI Cards Row
        JPanel pnlCards = new JPanel(new GridLayout(1, 4, 15, 0));
        pnlCards.setOpaque(false);
        pnlCards.add(cardDoanhThu);
        pnlCards.add(cardHoaDon);
        pnlCards.add(cardSanPham);
        pnlCards.add(cardGiaTriTB);
        add(pnlCards, BorderLayout.NORTH);

        // 2. Center: Chart & Top Products Table
        JPanel pnlCenter = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlCenter.setOpaque(false);

        // Left: Revenue chart
        pnlChartContainer.setBackground(Color.WHITE);
        pnlChartContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 235, 240)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        pnlCenter.add(pnlChartContainer);

        // Right: Top 5 products table
        JPanel pnlTable = new JPanel(new BorderLayout(6, 6));
        pnlTable.setBackground(Color.WHITE);
        pnlTable.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 235, 240)),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel lblTopTitle = new JLabel("TOP 5 SẢN PHẨM BÁN CHẠY NHẤT");
        lblTopTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTopTitle.setForeground(new Color(30, 41, 59));
        pnlTable.add(lblTopTitle, BorderLayout.NORTH);

        topProductsModel.setColumnIdentifiers(new String[]{"Mã SP", "Tên sản phẩm", "Danh mục", "Đã bán", "Doanh thu"});
        tblTopProducts.setRowHeight(26);
        tblTopProducts.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblTopProducts.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        tblTopProducts.getColumnModel().getColumn(0).setCellRenderer(center);
        tblTopProducts.getColumnModel().getColumn(3).setCellRenderer(center);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(JLabel.RIGHT);
        tblTopProducts.getColumnModel().getColumn(4).setCellRenderer(right);

        pnlTable.add(new JScrollPane(tblTopProducts), BorderLayout.CENTER);
        pnlCenter.add(pnlTable);

        add(pnlCenter, BorderLayout.CENTER);
    }

    public void loadData() {
        LocalDate now = LocalDate.now();
        String fromDate = now.withDayOfMonth(1).format(DateUtil.DB_DATE_FORMAT) + " 00:00:00";
        String toDate = now.format(DateUtil.DB_DATE_FORMAT) + " 23:59:59";
        DateRange range = new DateRange(fromDate, toDate, "Tháng hiện tại");

        try {
            // Load KPI
            Map<String, Object> kpi = thongKeService.getOverviewKpis(range);
            long rev = (Long) kpi.getOrDefault("tongDoanhThu", 0L);
            long orders = (Long) kpi.getOrDefault("soHoaDon", 0L);
            long items = (Long) kpi.getOrDefault("tongSoLuongBan", 0L);
            long avg = (Long) kpi.getOrDefault("giaTriTrungBinh", 0L);

            cardDoanhThu.setValue(MoneyUtil.formatVN(rev));
            cardHoaDon.setValue(String.valueOf(orders));
            cardSanPham.setValue(String.valueOf(items));
            cardGiaTriTB.setValue(MoneyUtil.formatVN(avg));

            // Load Chart
            Map<String, Long> revByTime = thongKeService.getRevenueByTime(range);
            pnlChartContainer.removeAll();
            ChartPanel chart = ChartPanelFactory.createLineChart("Xu hướng doanh thu tháng này", "Ngày", "Doanh thu (VNĐ)", revByTime, new Color(37, 99, 235));
            pnlChartContainer.add(chart, BorderLayout.CENTER);
            pnlChartContainer.revalidate();
            pnlChartContainer.repaint();

            // Load Top 5 Products
            List<Map<String, Object>> topList = thongKeService.getTopProducts(null, 5);
            topProductsModel.setRowCount(0);
            for (Map<String, Object> item : topList) {
                topProductsModel.addRow(new Object[]{
                    String.format("SP%05d", item.get("maSanPham")),
                    item.get("tenSanPham"),
                    item.get("tenDanhMuc"),
                    item.get("soLuongBan"),
                    MoneyUtil.formatVN((Long) item.get("doanhThu"))
                });
            }
        } catch (Exception e) {
            System.err.println("Lỗi nạp dữ liệu Tổng quan: " + e.getMessage());
        }
    }
}
