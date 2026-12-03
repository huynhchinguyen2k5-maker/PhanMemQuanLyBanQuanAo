package qlquanao.main;

import java.awt.Font;
import java.util.Enumeration;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import qlquanao.config.AppConfig;
import qlquanao.config.DatabaseInitializer;
import qlquanao.view.frame.DangNhapFrame;

public class Main {
    public static void main(String[] args) {
        // 1. Khởi tạo cấu hình và thư mục
        AppConfig.initDirectories();

        // 2. Khởi tạo và kiểm tra CSDL SQLite 8 bảng
        try {
            DatabaseInitializer.initialize();
            System.out.println("Khởi tạo cơ sở dữ liệu SQLite thành công.");
        } catch (Exception e) {
            System.err.println("Lỗi khởi tạo hệ thống: " + e.getMessage());
            e.printStackTrace();
        }

        // 3. Thiết lập Look & Feel hiện đại cho Java Swing
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            // Set font mặc định Segoe UI hỗ trợ tiếng Việt đẹp
            Font defaultFont = new Font("Segoe UI", Font.PLAIN, 12);
            Enumeration<Object> keys = UIManager.getDefaults().keys();
            while (keys.hasMoreElements()) {
                Object key = keys.nextElement();
                Object value = UIManager.get(key);
                if (value instanceof javax.swing.plaf.FontUIResource) {
                    UIManager.put(key, defaultFont);
                }
            }
        } catch (Exception ignored) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored2) {}
        }

        // 4. Khởi chạy giao diện đăng nhập trên Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            DangNhapFrame loginFrame = new DangNhapFrame();
            loginFrame.setVisible(true);
        });
    }
}
