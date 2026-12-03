package qlquanao.view.frame;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import qlquanao.config.AppConfig;
import qlquanao.config.DatabaseConnection;
import qlquanao.model.TaiKhoan;
import qlquanao.service.DangNhapService;
import qlquanao.util.MessageUtil;
import qlquanao.view.component.HeaderPanel;
import qlquanao.view.component.SidebarMenu;
import qlquanao.view.dialog.DoiMatKhauDialog;
import qlquanao.view.panel.BanHangPanel;
import qlquanao.view.panel.DanhMucPanel;
import qlquanao.view.panel.HoaDonPanel;
import qlquanao.view.panel.KhachHangPanel;
import qlquanao.view.panel.LichSuTonKhoPanel;
import qlquanao.view.panel.SanPhamPanel;
import qlquanao.view.panel.TaiKhoanPanel;
import qlquanao.view.panel.ThongKePanel;
import qlquanao.view.panel.TonKhoPanel;
import qlquanao.view.panel.TongQuanPanel;

public class MainFrame extends JFrame {
    private HeaderPanel headerPanel;
    private SidebarMenu sidebarMenu;
    private final JPanel pnlCardContent = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    // Panels
    private TongQuanPanel tongQuanPanel;
    private BanHangPanel banHangPanel;
    private HoaDonPanel hoaDonPanel;
    private SanPhamPanel sanPhamPanel;
    private DanhMucPanel danhMucPanel;
    private KhachHangPanel khachHangPanel;
    private TonKhoPanel tonKhoPanel;
    private LichSuTonKhoPanel lichSuTonKhoPanel;
    private TaiKhoanPanel taiKhoanPanel;
    private ThongKePanel thongKePanel;

    public MainFrame() {
        setTitle(AppConfig.APP_NAME + " - Phiên bản " + AppConfig.APP_VERSION);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 700));
        setLocationRelativeTo(null);

        initUI();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 1. Header Top
        headerPanel = new HeaderPanel(new HeaderPanel.HeaderActionListener() {
            @Override
            public void onChangePassword() {
                DoiMatKhauDialog dlg = new DoiMatKhauDialog(MainFrame.this);
                dlg.setVisible(true);
            }

            @Override
            public void onLogout() {
                logout();
            }
        });
        add(headerPanel, BorderLayout.NORTH);

        // 2. Sidebar Left
        sidebarMenu = new SidebarMenu(this::switchPanel);
        add(sidebarMenu, BorderLayout.WEST);

        // 3. Center Content (CardLayout)
        pnlCardContent.setLayout(cardLayout);

        TaiKhoan user = DangNhapService.getCurrentUser();
        boolean isManager = user != null && user.isQuanLy();

        // Khởi tạo các panels
        if (isManager) {
            tongQuanPanel = new TongQuanPanel();
            pnlCardContent.add(tongQuanPanel, "TONG_QUAN");
        }

        banHangPanel = new BanHangPanel();
        pnlCardContent.add(banHangPanel, "BAN_HANG");

        hoaDonPanel = new HoaDonPanel();
        pnlCardContent.add(hoaDonPanel, "HOA_DON");

        sanPhamPanel = new SanPhamPanel();
        pnlCardContent.add(sanPhamPanel, "SAN_PHAM");

        danhMucPanel = new DanhMucPanel();
        pnlCardContent.add(danhMucPanel, "DANH_MUC");

        khachHangPanel = new KhachHangPanel();
        pnlCardContent.add(khachHangPanel, "KHACH_HANG");

        if (isManager) {
            tonKhoPanel = new TonKhoPanel();
            pnlCardContent.add(tonKhoPanel, "TON_KHO");

            lichSuTonKhoPanel = new LichSuTonKhoPanel();
            pnlCardContent.add(lichSuTonKhoPanel, "LICHSU_KHO");

            taiKhoanPanel = new TaiKhoanPanel();
            pnlCardContent.add(taiKhoanPanel, "TAI_KHOAN");

            thongKePanel = new ThongKePanel();
            pnlCardContent.add(thongKePanel, "THONG_KE");
        }

        add(pnlCardContent, BorderLayout.CENTER);

        // Mặc định chọn màn hình đầu tiên
        if (isManager) {
            switchPanel("TONG_QUAN");
        } else {
            switchPanel("BAN_HANG");
        }
    }

    public void switchPanel(String key) {
        cardLayout.show(pnlCardContent, key);

        // Tải lại dữ liệu mới nhất cho từng màn hình khi chuyển
        switch (key) {
            case "TONG_QUAN":
                if (tongQuanPanel != null) tongQuanPanel.loadData();
                break;
            case "BAN_HANG":
                if (banHangPanel != null) {
                    banHangPanel.loadCategories();
                    banHangPanel.loadCustomers();
                    banHangPanel.loadProducts();
                }
                break;
            case "HOA_DON":
                if (hoaDonPanel != null) hoaDonPanel.loadData();
                break;
            case "SAN_PHAM":
                if (sanPhamPanel != null) {
                    sanPhamPanel.loadCategories();
                    sanPhamPanel.loadProducts();
                }
                break;
            case "DANH_MUC":
                if (danhMucPanel != null) danhMucPanel.loadData();
                break;
            case "KHACH_HANG":
                if (khachHangPanel != null) khachHangPanel.loadData();
                break;
            case "TON_KHO":
                if (tonKhoPanel != null) {
                    tonKhoPanel.loadCategories();
                    tonKhoPanel.loadData();
                }
                break;
            case "LICHSU_KHO":
                if (lichSuTonKhoPanel != null) lichSuTonKhoPanel.loadData();
                break;
            case "TAI_KHOAN":
                if (taiKhoanPanel != null) taiKhoanPanel.loadData();
                break;
            case "THONG_KE":
                // Handled by DateRangePicker trigger
                break;
        }
    }

    private void logout() {
        if (MessageUtil.showConfirm(this, "Bạn có chắc chắn muốn đăng xuất khỏi hệ thống?")) {
            DangNhapService.logout();
            this.dispose();

            DangNhapFrame loginFrame = new DangNhapFrame();
            loginFrame.setVisible(true);
        }
    }

    private void confirmExit() {
        if (MessageUtil.showConfirm(this, "Bạn có muốn thoát chương trình quản lý cửa hàng quần áo?")) {
            DatabaseConnection.closeConnection();
            System.exit(0);
        }
    }
}
