package qlquanao.view.component;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.labels.StandardPieToolTipGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.title.TextTitle;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class ChartPanelFactory {
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Color BG_COLOR = Color.WHITE;
    private static final Color GRID_COLOR = new Color(230, 235, 240);

    public static ChartPanel createBarChart(String title, String categoryAxisLabel, String valueAxisLabel,
                                            Map<String, ? extends Number> data, Color barColor) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (data != null) {
            for (Map.Entry<String, ? extends Number> entry : data.entrySet()) {
                dataset.addValue(entry.getValue(), "Giá trị", entry.getKey());
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(
            title, categoryAxisLabel, valueAxisLabel, dataset,
            PlotOrientation.VERTICAL, false, true, false
        );

        formatChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(BG_COLOR);
        plot.setRangeGridlinePaint(GRID_COLOR);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, barColor != null ? barColor : new Color(59, 130, 246));
        renderer.setMaximumBarWidth(0.08);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(500, 300));
        chartPanel.setBackground(BG_COLOR);
        return chartPanel;
    }

    public static ChartPanel createHorizontalBarChart(String title, String categoryAxisLabel, String valueAxisLabel,
                                                      Map<String, ? extends Number> data, Color barColor) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (data != null) {
            for (Map.Entry<String, ? extends Number> entry : data.entrySet()) {
                dataset.addValue(entry.getValue(), "Giá trị", entry.getKey());
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(
            title, categoryAxisLabel, valueAxisLabel, dataset,
            PlotOrientation.HORIZONTAL, false, true, false
        );

        formatChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(BG_COLOR);
        plot.setRangeGridlinePaint(GRID_COLOR);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, barColor != null ? barColor : new Color(16, 185, 129));
        renderer.setMaximumBarWidth(0.08);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(500, 300));
        chartPanel.setBackground(BG_COLOR);
        return chartPanel;
    }

    public static ChartPanel createLineChart(String title, String timeAxisLabel, String valueAxisLabel,
                                             Map<String, ? extends Number> data, Color lineColor) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (data != null) {
            for (Map.Entry<String, ? extends Number> entry : data.entrySet()) {
                dataset.addValue(entry.getValue(), "Doanh thu", entry.getKey());
            }
        }

        JFreeChart chart = ChartFactory.createLineChart(
            title, timeAxisLabel, valueAxisLabel, dataset,
            PlotOrientation.VERTICAL, false, true, false
        );

        formatChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(BG_COLOR);
        plot.setRangeGridlinePaint(GRID_COLOR);

        LineAndShapeRenderer renderer = new LineAndShapeRenderer();
        renderer.setSeriesPaint(0, lineColor != null ? lineColor : new Color(37, 99, 235));
        renderer.setSeriesShapesVisible(0, true);
        plot.setRenderer(renderer);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(500, 300));
        chartPanel.setBackground(BG_COLOR);
        return chartPanel;
    }

    public static ChartPanel createPieChart(String title, Map<String, ? extends Number> data) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        if (data != null) {
            for (Map.Entry<String, ? extends Number> entry : data.entrySet()) {
                dataset.setValue(entry.getKey(), entry.getValue());
            }
        }

        JFreeChart chart = ChartFactory.createPieChart(
            title, dataset, true, true, false
        );

        formatChart(chart);
        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();
        plot.setBackgroundPaint(BG_COLOR);
        plot.setOutlineVisible(false);
        plot.setLabelFont(LABEL_FONT);
        plot.setIgnoreZeroValues(true);
        plot.setNoDataMessage("Không có dữ liệu");

        Locale locale = Locale.forLanguageTag("vi-VN");
        NumberFormat numberFormat = NumberFormat.getNumberInstance(locale);
        NumberFormat percentFormat = NumberFormat.getPercentInstance(locale);
        percentFormat.setMaximumFractionDigits(2);
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0} ({2})", numberFormat, percentFormat));
        plot.setToolTipGenerator(new StandardPieToolTipGenerator("{0}: {1} ({2})", numberFormat, percentFormat));

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(450, 300));
        chartPanel.setBackground(BG_COLOR);
        return chartPanel;
    }

    private static void formatChart(JFreeChart chart) {
        chart.setBackgroundPaint(BG_COLOR);
        TextTitle title = chart.getTitle();
        if (title != null) {
            title.setFont(TITLE_FONT);
            title.setPaint(new Color(30, 41, 59));
        }
    }
}
