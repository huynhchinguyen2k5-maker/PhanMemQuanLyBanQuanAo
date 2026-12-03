package qlquanao.export;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.TableModel;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import qlquanao.config.AppConfig;
import qlquanao.util.DateUtil;

public class ExcelExporter {

    public static File exportJTable(JTable table, String title, String subDir, String filePrefix) throws IOException {
        AppConfig.initDirectories();
        File targetDir = new File("exports/excel/" + subDir);
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = filePrefix + "_" + timestamp + ".xlsx";
        File file = new File(targetDir, fileName);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Dữ liệu");

            // Fonts & Styles
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleFont.setFontName("Segoe UI");

            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontName("Segoe UI");

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorder(headerStyle);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorder(dataStyle);

            // Title Row
            Row rowTitle = sheet.createRow(0);
            Cell cellTitle = rowTitle.createCell(0);
            cellTitle.setCellValue(title.toUpperCase());
            cellTitle.setCellStyle(titleStyle);

            // Export Info
            Row rowInfo = sheet.createRow(1);
            Cell cellInfo = rowInfo.createCell(0);
            cellInfo.setCellValue("Thời gian xuất: " + DateUtil.nowDateTimeString());

            TableModel model = table.getModel();
            int colCount = table.getColumnCount();
            int rowCount = table.getRowCount();

            // Header Row (Table)
            Row rowHeader = sheet.createRow(3);
            rowHeader.setHeightInPoints(24);
            for (int c = 0; c < colCount; c++) {
                Cell cell = rowHeader.createCell(c);
                cell.setCellValue(table.getColumnName(c));
                cell.setCellStyle(headerStyle);
            }

            // Data Rows
            for (int r = 0; r < rowCount; r++) {
                Row row = sheet.createRow(r + 4);
                row.setHeightInPoints(20);
                for (int c = 0; c < colCount; c++) {
                    Cell cell = row.createCell(c);
                    Object val = table.getValueAt(r, c);
                    if (val != null) {
                        cell.setCellValue(val.toString());
                    } else {
                        cell.setCellValue("");
                    }
                    cell.setCellStyle(dataStyle);
                }
            }

            // Auto-size columns
            for (int c = 0; c < colCount; c++) {
                sheet.autoSizeColumn(c);
                sheet.setColumnWidth(c, Math.min(sheet.getColumnWidth(c) + 1200, 15000));
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
        }

        return file;
    }

    private static void setBorder(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}
