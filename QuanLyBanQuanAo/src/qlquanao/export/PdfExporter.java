package qlquanao.export;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.TableModel;
import qlquanao.config.AppConfig;
import qlquanao.model.ChiTietHoaDon;
import qlquanao.model.HoaDon;
import qlquanao.util.DateUtil;
import qlquanao.util.MoneyUtil;

public class PdfExporter {

    private static BaseFont getBaseFont() {
        try {
            File fontFile = new File("resources/fonts/arial.ttf");
            if (fontFile.exists()) {
                return BaseFont.createFont(fontFile.getAbsolutePath(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            }
            File winFont = new File("C:/Windows/Fonts/arial.ttf");
            if (winFont.exists()) {
                return BaseFont.createFont(winFont.getAbsolutePath(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            }
            return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        } catch (Exception e) {
            System.err.println("Lỗi load BaseFont: " + e.getMessage());
            return null;
        }
    }

    public static File exportInvoicePdf(HoaDon hd, List<ChiTietHoaDon> details) throws Exception {
        AppConfig.initDirectories();
        File targetDir = new File("exports/pdf/hoa_don");
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        String fileName = "HoaDon_" + hd.getFormattedId() + ".pdf";
        File file = new File(targetDir, fileName);

        BaseFont bf = getBaseFont();
        Font titleFont = new Font(bf, 16, Font.BOLD, Color.BLACK);
        Font subtitleFont = new Font(bf, 11, Font.NORMAL, Color.DARK_GRAY);
        Font boldFont = new Font(bf, 10, Font.BOLD, Color.BLACK);
        Font regularFont = new Font(bf, 10, Font.NORMAL, Color.BLACK);
        Font italicFont = new Font(bf, 9, Font.ITALIC, Color.GRAY);

        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // 1. Tiêu đề cửa hàng
        Paragraph pStore = new Paragraph(AppConfig.STORE_NAME, titleFont);
        pStore.setAlignment(Element.ALIGN_CENTER);
        document.add(pStore);

        Paragraph pAddress = new Paragraph("Địa chỉ: " + AppConfig.STORE_ADDRESS + "\nHotline: " + AppConfig.STORE_HOTLINE + " - Email: " + AppConfig.STORE_EMAIL, subtitleFont);
        pAddress.setAlignment(Element.ALIGN_CENTER);
        pAddress.setSpacingAfter(15);
        document.add(pAddress);

        // 2. Tên hóa đơn
        Paragraph pTitle = new Paragraph("HÓA ĐƠN BÁN HÀNG", new Font(bf, 14, Font.BOLD, new Color(20, 60, 120)));
        pTitle.setAlignment(Element.ALIGN_CENTER);
        document.add(pTitle);

        Paragraph pCode = new Paragraph("Mã hóa đơn: " + hd.getFormattedId() + "  |  Ngày lập: " + DateUtil.formatDisplayDateTime(hd.getNgayLap()), regularFont);
        pCode.setAlignment(Element.ALIGN_CENTER);
        pCode.setSpacingAfter(15);
        document.add(pCode);

        // 3. Thông tin người mua, người bán
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(15);

        String nv = hd.getTenNhanVien() != null ? hd.getTenNhanVien() : ("TK" + hd.getMaTaiKhoan());
        String kh = hd.getTenKhachHang() != null ? (hd.getTenKhachHang() + (hd.getSdtKhachHang() != null ? " (" + hd.getSdtKhachHang() + ")" : "")) : "Khách mua lẻ";

        PdfPCell c1 = new PdfPCell(new Phrase("Nhân viên bán hàng: " + nv, regularFont));
        c1.setBorder(0);
        PdfPCell c2 = new PdfPCell(new Phrase("Khách hàng: " + kh, regularFont));
        c2.setBorder(0);

        infoTable.addCell(c1);
        infoTable.addCell(c2);
        document.add(infoTable);

        // 4. Bảng chi tiết sản phẩm
        PdfPTable table = new PdfPTable(new float[]{1f, 4f, 1.2f, 1.5f, 1.5f, 1.5f, 2f});
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(15);

        // Header cells
        String[] headers = {"STT", "Tên sản phẩm", "Size", "Màu sắc", "Đơn giá", "SL", "Thành tiền"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, boldFont));
            cell.setBackgroundColor(new Color(240, 242, 245));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            table.addCell(cell);
        }

        // Data rows
        int stt = 1;
        for (ChiTietHoaDon ct : details) {
            PdfPCell cellStt = new PdfPCell(new Phrase(String.valueOf(stt++), regularFont));
            cellStt.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellStt.setPadding(5);
            table.addCell(cellStt);

            PdfPCell cellName = new PdfPCell(new Phrase(ct.getTenSanPhamLucBan(), regularFont));
            cellName.setPadding(5);
            table.addCell(cellName);

            PdfPCell cellSize = new PdfPCell(new Phrase(ct.getKichCoLucBan(), regularFont));
            cellSize.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellSize.setPadding(5);
            table.addCell(cellSize);

            PdfPCell cellColor = new PdfPCell(new Phrase(ct.getMauSacLucBan(), regularFont));
            cellColor.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellColor.setPadding(5);
            table.addCell(cellColor);

            PdfPCell cellPrice = new PdfPCell(new Phrase(MoneyUtil.formatNumber(ct.getDonGiaBan()), regularFont));
            cellPrice.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellPrice.setPadding(5);
            table.addCell(cellPrice);

            PdfPCell cellQty = new PdfPCell(new Phrase(String.valueOf(ct.getSoLuong()), regularFont));
            cellQty.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellQty.setPadding(5);
            table.addCell(cellQty);

            PdfPCell cellTotal = new PdfPCell(new Phrase(MoneyUtil.formatVN(ct.getThanhTien()), regularFont));
            cellTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellTotal.setPadding(5);
            table.addCell(cellTotal);
        }

        document.add(table);

        // 5. Tổng kết tiền thanh toán
        PdfPTable sumTable = new PdfPTable(new float[]{4f, 2f});
        sumTable.setWidthPercentage(50);
        sumTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
        sumTable.setSpacingAfter(20);

        addSummaryRow(sumTable, "Tổng tiền hàng:", MoneyUtil.formatVN(hd.getTongTienHang()), regularFont, regularFont);
        if (hd.getGiamGia() > 0) {
            addSummaryRow(sumTable, "Giảm giá:", "-" + MoneyUtil.formatVN(hd.getGiamGia()), regularFont, regularFont);
        }
        addSummaryRow(sumTable, "TỔNG THANH TOÁN:", MoneyUtil.formatVN(hd.getTongThanhToan()), boldFont, new Font(bf, 11, Font.BOLD, new Color(180, 0, 0)));
        addSummaryRow(sumTable, "Hình thức thanh toán:", "TIEN_MAT".equalsIgnoreCase(hd.getPhuongThucThanhToan()) ? "Tiền mặt" : "Chuyển khoản", regularFont, regularFont);

        if ("TIEN_MAT".equalsIgnoreCase(hd.getPhuongThucThanhToan())) {
            if (hd.getTienKhachDua() != null) {
                addSummaryRow(sumTable, "Tiền khách đưa:", MoneyUtil.formatVN(hd.getTienKhachDua()), regularFont, regularFont);
            }
            addSummaryRow(sumTable, "Tiền thối lại:", MoneyUtil.formatVN(hd.getTienThoi()), regularFont, regularFont);
        }

        document.add(sumTable);

        // 6. Lời cảm ơn
        Paragraph pFooter = new Paragraph("Cảm ơn quý khách đã mua sắm tại cửa hàng!\nQuý khách vui lòng kiểm tra hàng và giữ hóa đơn để được hỗ trợ tốt nhất.", italicFont);
        pFooter.setAlignment(Element.ALIGN_CENTER);
        document.add(pFooter);

        document.close();
        return file;
    }

    public static File exportTablePdf(JTable table, String title, String subDir, String filePrefix) throws Exception {
        AppConfig.initDirectories();
        File targetDir = new File("exports/pdf/" + subDir);
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = filePrefix + "_" + timestamp + ".pdf";
        File file = new File(targetDir, fileName);

        BaseFont bf = getBaseFont();
        Font titleFont = new Font(bf, 14, Font.BOLD, Color.BLACK);
        Font headerFont = new Font(bf, 9, Font.BOLD, Color.BLACK);
        Font dataFont = new Font(bf, 8, Font.NORMAL, Color.BLACK);
        Font infoFont = new Font(bf, 9, Font.ITALIC, Color.GRAY);

        Document document = new Document(PageSize.A4.rotate(), 20, 20, 20, 20);
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        Paragraph pTitle = new Paragraph(title.toUpperCase(), titleFont);
        pTitle.setAlignment(Element.ALIGN_CENTER);
        document.add(pTitle);

        Paragraph pTime = new Paragraph("Thời gian xuất: " + DateUtil.nowDateTimeString(), infoFont);
        pTime.setAlignment(Element.ALIGN_CENTER);
        pTime.setSpacingAfter(15);
        document.add(pTime);

        int colCount = table.getColumnCount();
        int rowCount = table.getRowCount();

        PdfPTable pdfTable = new PdfPTable(colCount);
        pdfTable.setWidthPercentage(100);

        for (int c = 0; c < colCount; c++) {
            PdfPCell cell = new PdfPCell(new Phrase(table.getColumnName(c), headerFont));
            cell.setBackgroundColor(new Color(230, 235, 245));
            cell.setPadding(5);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            pdfTable.addCell(cell);
        }

        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                Object val = table.getValueAt(r, c);
                PdfPCell cell = new PdfPCell(new Phrase(val != null ? val.toString() : "", dataFont));
                cell.setPadding(4);
                pdfTable.addCell(cell);
            }
        }

        document.add(pdfTable);
        document.close();
        return file;
    }

    private static void addSummaryRow(PdfPTable table, String label, String value, Font labelFont, Font valFont) {
        PdfPCell cLabel = new PdfPCell(new Phrase(label, labelFont));
        cLabel.setBorder(0);
        cLabel.setPadding(3);
        PdfPCell cVal = new PdfPCell(new Phrase(value, valFont));
        cVal.setBorder(0);
        cVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cVal.setPadding(3);
        table.addCell(cLabel);
        table.addCell(cVal);
    }
}
