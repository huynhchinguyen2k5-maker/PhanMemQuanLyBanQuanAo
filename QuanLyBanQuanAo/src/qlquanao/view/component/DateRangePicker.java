package qlquanao.view.component;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import qlquanao.service.ThongKeService.DateRange;
import qlquanao.util.DateUtil;

public class DateRangePicker extends JPanel {
    public interface DateRangeListener {
        void onDateRangeChanged(DateRange range);
    }

    private final JComboBox<String> cboMode;
    private final JPanel pnlInputs;
    private final JButton btnFilter;

    // Mode-specific inputs
    private final JTextField txtFromDate;
    private final JTextField txtToDate;
    private final JComboBox<Integer> cboMonth;
    private final JComboBox<Integer> cboYear;
    private final JComboBox<String> cboQuarter;
    private final JComboBox<Integer> cboWeek;

    private DateRangeListener listener;

    public DateRangePicker() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        setOpaque(false);

        JLabel lblMode = new JLabel("Chế độ lọc:");
        lblMode.setFont(new Font("Segoe UI", Font.BOLD, 12));
        add(lblMode);

        String[] modes = {"Ngày", "Tuần", "Tháng", "Quý", "Năm", "Tất cả", "Tùy chọn"};
        cboMode = new JComboBox<>(modes);
        cboMode.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        add(cboMode);

        pnlInputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlInputs.setOpaque(false);
        add(pnlInputs);

        // Inputs initialization
        LocalDate today = LocalDate.now();
        txtFromDate = new JTextField(today.withDayOfMonth(1).format(DateUtil.DISPLAY_DATE_FORMAT), 8);
        txtToDate = new JTextField(today.format(DateUtil.DISPLAY_DATE_FORMAT), 8);

        cboMonth = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});
        cboMonth.setSelectedItem(today.getMonthValue());

        Integer[] years = new Integer[10];
        int currentYear = today.getYear();
        for (int i = 0; i < 10; i++) {
            years[i] = currentYear - i;
        }
        cboYear = new JComboBox<>(years);
        cboYear.setSelectedItem(currentYear);

        cboQuarter = new JComboBox<>(new String[]{"Quý I (Tháng 1-3)", "Quý II (Tháng 4-6)", "Quý III (Tháng 7-9)", "Quý IV (Tháng 10-12)"});
        int currentQuarter = (today.getMonthValue() - 1) / 3;
        cboQuarter.setSelectedIndex(currentQuarter);

        Integer[] weeks = new Integer[53];
        for (int i = 1; i <= 53; i++) weeks[i - 1] = i;
        cboWeek = new JComboBox<>(weeks);
        int currentWeek = today.get(WeekFields.of(Locale.getDefault()).weekOfYear());
        cboWeek.setSelectedItem(currentWeek);

        btnFilter = new JButton("Áp dụng lọc");
        btnFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnFilter.setBackground(new Color(37, 99, 235));
        btnFilter.setForeground(Color.WHITE);
        btnFilter.setFocusPainted(false);
        add(btnFilter);

        cboMode.addActionListener(e -> updateInputsPanel());
        btnFilter.addActionListener(e -> triggerFilter());

        updateInputsPanel();
    }

    public void setListener(DateRangeListener listener) {
        this.listener = listener;
        triggerFilter();
    }

    private void updateInputsPanel() {
        pnlInputs.removeAll();
        String mode = (String) cboMode.getSelectedItem();
        Font font = new Font("Segoe UI", Font.PLAIN, 12);

        if ("Ngày".equals(mode) || "Tùy chọn".equals(mode)) {
            JLabel lblFrom = new JLabel("Từ ngày (dd/MM/yyyy):");
            lblFrom.setFont(font);
            JLabel lblTo = new JLabel("Đến ngày:");
            lblTo.setFont(font);
            pnlInputs.add(lblFrom);
            pnlInputs.add(txtFromDate);
            pnlInputs.add(lblTo);
            pnlInputs.add(txtToDate);
        } else if ("Tuần".equals(mode)) {
            JLabel lblW = new JLabel("Tuần số:");
            lblW.setFont(font);
            JLabel lblY = new JLabel("Năm:");
            lblY.setFont(font);
            pnlInputs.add(lblW);
            pnlInputs.add(cboWeek);
            pnlInputs.add(lblY);
            pnlInputs.add(cboYear);
        } else if ("Tháng".equals(mode)) {
            JLabel lblM = new JLabel("Tháng:");
            lblM.setFont(font);
            JLabel lblY = new JLabel("Năm:");
            lblY.setFont(font);
            pnlInputs.add(lblM);
            pnlInputs.add(cboMonth);
            pnlInputs.add(lblY);
            pnlInputs.add(cboYear);
        } else if ("Quý".equals(mode)) {
            JLabel lblQ = new JLabel("Chọn quý:");
            lblQ.setFont(font);
            JLabel lblY = new JLabel("Năm:");
            lblY.setFont(font);
            pnlInputs.add(lblQ);
            pnlInputs.add(cboQuarter);
            pnlInputs.add(lblY);
            pnlInputs.add(cboYear);
        } else if ("Năm".equals(mode)) {
            JLabel lblY = new JLabel("Chọn năm:");
            lblY.setFont(font);
            pnlInputs.add(lblY);
            pnlInputs.add(cboYear);
        } else if ("Tất cả".equals(mode)) {
            JLabel lblAll = new JLabel("(Toàn bộ dữ liệu lịch sử)");
            lblAll.setFont(font);
            pnlInputs.add(lblAll);
        }

        pnlInputs.revalidate();
        pnlInputs.repaint();
    }

    public DateRange calculateDateRange() {
        String mode = (String) cboMode.getSelectedItem();
        LocalDate now = LocalDate.now();

        if ("Tất cả".equals(mode)) {
            return new DateRange(null, null, "Toàn bộ thời gian");
        }

        if ("Ngày".equals(mode) || "Tùy chọn".equals(mode)) {
            LocalDate from = DateUtil.parseDate(txtFromDate.getText());
            LocalDate to = DateUtil.parseDate(txtToDate.getText());
            if (from == null || to == null) {
                JOptionPane.showMessageDialog(this, "Định dạng ngày không hợp lệ. Vui lòng nhập định dạng dd/MM/yyyy hoặc yyyy-MM-dd", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            if (from.isAfter(to)) {
                JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được lớn hơn ngày kết thúc!", "Lỗi khoảng ngày", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            String fromStr = from.format(DateUtil.DB_DATE_FORMAT) + " 00:00:00";
            String toStr = to.format(DateUtil.DB_DATE_FORMAT) + " 23:59:59";
            return new DateRange(fromStr, toStr, "Từ " + DateUtil.toDisplayDate(from) + " đến " + DateUtil.toDisplayDate(to));
        }

        int year = (Integer) cboYear.getSelectedItem();

        if ("Năm".equals(mode)) {
            String fromStr = year + "-01-01 00:00:00";
            String toStr = year + "-12-31 23:59:59";
            return new DateRange(fromStr, toStr, "Năm " + year);
        }

        if ("Tháng".equals(mode)) {
            int month = (Integer) cboMonth.getSelectedItem();
            LocalDate start = LocalDate.of(year, month, 1);
            LocalDate end = start.with(TemporalAdjusters.lastDayOfMonth());
            String fromStr = start.format(DateUtil.DB_DATE_FORMAT) + " 00:00:00";
            String toStr = end.format(DateUtil.DB_DATE_FORMAT) + " 23:59:59";
            return new DateRange(fromStr, toStr, "Tháng " + month + "/" + year);
        }

        if ("Quý".equals(mode)) {
            int qIndex = cboQuarter.getSelectedIndex(); // 0 -> Q1, 1 -> Q2, 2 -> Q3, 3 -> Q4
            int startMonth = qIndex * 3 + 1;
            int endMonth = startMonth + 2;
            LocalDate start = LocalDate.of(year, startMonth, 1);
            LocalDate end = LocalDate.of(year, endMonth, 1).with(TemporalAdjusters.lastDayOfMonth());
            String fromStr = start.format(DateUtil.DB_DATE_FORMAT) + " 00:00:00";
            String toStr = end.format(DateUtil.DB_DATE_FORMAT) + " 23:59:59";
            return new DateRange(fromStr, toStr, "Quý " + (qIndex + 1) + "/" + year);
        }

        if ("Tuần".equals(mode)) {
            int week = (Integer) cboWeek.getSelectedItem();
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            LocalDate start = LocalDate.now()
                .withYear(year)
                .with(weekFields.weekOfYear(), week)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate end = start.plusDays(6);
            String fromStr = start.format(DateUtil.DB_DATE_FORMAT) + " 00:00:00";
            String toStr = end.format(DateUtil.DB_DATE_FORMAT) + " 23:59:59";
            return new DateRange(fromStr, toStr, "Tuần " + week + " (" + DateUtil.toDisplayDate(start) + " - " + DateUtil.toDisplayDate(end) + ")");
        }

        return new DateRange(null, null, "Toàn bộ thời gian");
    }

    public void triggerFilter() {
        DateRange range = calculateDateRange();
        if (range != null && listener != null) {
            listener.onDateRangeChanged(range);
        }
    }
}
