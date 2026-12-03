package qlquanao.config;

import java.io.File;

public class AppConfig {
    public static final String APP_NAME = "CN Shop - Quản Lý Cửa Hàng Quần Áo";
    public static final String APP_VERSION = "1.0";
    
    // Thông tin cửa hàng
    public static final String STORE_NAME = "CN SHOP";
    public static final String STORE_ADDRESS = "Đường 3/2, Quận Ninh Kiều, Thành phố Cần Thơ";
    public static final String STORE_HOTLINE = "0123456789";
    public static final String STORE_EMAIL = "huynhchinguyen@gmail.com";
    
    // Đường dẫn thư mục gốc và dữ liệu
    public static final String DATA_DIR = "data";
    public static final String DB_PATH = "data/quanlyquanao.db";
    public static final String DB_URL = "jdbc:sqlite:" + DB_PATH;
    
    public static final String PRODUCT_IMAGES_DIR = "data/product_images";
    public static final String EXPORT_EXCEL_DIR = "exports/excel";
    public static final String EXPORT_PDF_DIR = "exports/pdf";
    public static final String BACKUP_DIR = "backup/database";
    public static final String FONTS_DIR = "resources/fonts";
    
    public static void initDirectories() {
        String[] dirs = {
            DATA_DIR,
            PRODUCT_IMAGES_DIR,
            "exports/excel/nhan_vien",
            "exports/excel/khach_hang",
            "exports/excel/danh_muc",
            "exports/excel/san_pham",
            "exports/excel/hoa_don",
            "exports/excel/ton_kho",
            "exports/excel/lich_su_ton_kho",
            "exports/excel/thong_ke",
            "exports/pdf/hoa_don",
            "exports/pdf/bao_cao",
            BACKUP_DIR,
            "resources/icons",
            "resources/images",
            "resources/fonts"
        };
        for (String d : dirs) {
            File dir = new File(d);
            if (!dir.exists()) {
                dir.mkdirs();
            }
        }
    }
}
