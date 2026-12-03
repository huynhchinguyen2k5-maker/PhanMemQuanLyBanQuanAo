package qlquanao.view.component;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import qlquanao.model.TaiKhoan;
import qlquanao.service.DangNhapService;

public class SidebarMenu extends JPanel {
    public interface MenuSelectionListener {
        void onMenuSelected(String menuKey);
    }

    private final MenuSelectionListener listener;
    private final List<JButton> menuButtons = new ArrayList<>();
    private JButton activeButton = null;

    private static final Color BG_SIDEBAR = new Color(30, 41, 59);
    private static final Color BTN_DEFAULT_BG = new Color(30, 41, 59);
    private static final Color BTN_ACTIVE_BG = new Color(37, 99, 235);
    private static final Color TEXT_COLOR = new Color(241, 245, 249);

    public SidebarMenu(MenuSelectionListener listener) {
        this.listener = listener;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BG_SIDEBAR);
        setPreferredSize(new Dimension(220, 0));
        setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        buildMenu();
    }

    public void rebuildMenu() {
        removeAll();
        menuButtons.clear();
        buildMenu();
        revalidate();
        repaint();
    }

    private void buildMenu() {
        TaiKhoan user = DangNhapService.getCurrentUser();
        boolean isManager = user != null && user.isQuanLy();

        if (isManager) {
            addMenuItem("Tổng quan", "TONG_QUAN");
        }
        addMenuItem("Bán hàng", "BAN_HANG");
        addMenuItem("Quản lý hóa đơn", "HOA_DON");
        addMenuItem("Sản phẩm & Biến thể", "SAN_PHAM");
        addMenuItem("Danh mục sản phẩm", "DANH_MUC");
        addMenuItem("Khách hàng", "KHACH_HANG");

        if (isManager) {
            addMenuItem("Nhập & Điều chỉnh kho", "TON_KHO");
            addMenuItem("Lịch sử tồn kho", "LICHSU_KHO");
            addMenuItem("Tài khoản & Nhân viên", "TAI_KHOAN");
            addMenuItem("Báo cáo & Thống kê", "THONG_KE");
        }

        add(Box.createVerticalGlue());

        if (!menuButtons.isEmpty()) {
            selectButton(menuButtons.get(0));
        }
    }

    private void addMenuItem(String label, String key) {
        JButton btn = new JButton(label);
        btn.setMaximumSize(new Dimension(200, 42));
        btn.setPreferredSize(new Dimension(200, 42));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(TEXT_COLOR);
        btn.setBackground(BTN_DEFAULT_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, BTN_DEFAULT_BG),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            selectButton(btn);
            if (listener != null) {
                listener.onMenuSelected(key);
            }
        });

        menuButtons.add(btn);
        add(btn);
        add(Box.createRigidArea(new Dimension(0, 4)));
    }

    public void selectMenuKey(String key) {
        // Can be used to programmatically trigger menu selection
    }

    private void selectButton(JButton btn) {
        if (activeButton != null) {
            activeButton.setBackground(BTN_DEFAULT_BG);
            activeButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, BTN_DEFAULT_BG),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
            ));
        }
        activeButton = btn;
        activeButton.setBackground(BTN_ACTIVE_BG);
        activeButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(96, 165, 250)),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
    }
}
