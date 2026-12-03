package qlquanao.view.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class ThongKeCard extends JPanel {
    private final JLabel lblTitle;
    private final JLabel lblValue;
    private final JLabel lblSubtext;

    public ThongKeCard(String title, String value, String subtext, Color accentColor) {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 235, 240), 1),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)
            )
        ));

        JPanel pnlCenter = new JPanel(new GridLayout(3, 1, 4, 4));
        pnlCenter.setOpaque(false);

        lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(new Color(110, 120, 135));

        lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblValue.setForeground(new Color(30, 41, 59));

        lblSubtext = new JLabel(subtext != null ? subtext : "");
        lblSubtext.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblSubtext.setForeground(new Color(140, 150, 165));

        pnlCenter.add(lblTitle);
        pnlCenter.add(lblValue);
        pnlCenter.add(lblSubtext);

        add(pnlCenter, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        lblValue.setText(value);
    }

    public void setSubtext(String subtext) {
        lblSubtext.setText(subtext);
    }
}
