package com.velodrive;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private final Color DARK =
            new Color(35, 57, 78);

    private final Color BLUE =
            new Color(48, 112, 165);

    private final Color BACKGROUND =
            new Color(245, 247, 250);

    private JPanel contentPanel;

    private CardLayout cardLayout;

    public MainFrame() {

        setTitle("VeloDrive — Магазин и веломастерская");

        setSize(1200, 750);

        setMinimumSize(new Dimension(1000, 650));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        createSidebar();

        createContent();
    }

    // Левое меню
    private void createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(
                new Dimension(220, 0)
        );

        sidebar.setBackground(DARK);

        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBorder(
                new EmptyBorder(20, 12, 20, 12)
        );

        JLabel logo = new JLabel("VELODRIVE");

        logo.setFont(
                new Font("Arial", Font.BOLD, 23)
        );

        logo.setForeground(Color.WHITE);

        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);

        JLabel subtitle = new JLabel(
                "Веломагазин и мастерская"
        );

        subtitle.setForeground(
                new Color(190, 205, 220)
        );

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 11)
        );

        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(subtitle);

        sidebar.add(Box.createVerticalStrut(35));

        addMenuButton(sidebar, "Главная", "home");

        addMenuButton(sidebar, "Товары", "products");

        addMenuButton(sidebar, "Категории", "categories");

        addMenuButton(sidebar, "Производители", "brands");

        addMenuButton(sidebar, "Клиенты", "customers");

        addMenuButton(sidebar, "Продажи", "sales");

        addMenuButton(sidebar, "Веломастерская", "repairs");

        addMenuButton(sidebar, "Отчёты", "reports");

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("VeloDrive © 2026");

        footer.setForeground(
                new Color(170, 185, 200)
        );

        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(footer);

        add(sidebar, BorderLayout.WEST);
    }

    // Создание кнопки меню
    private void addMenuButton(
            JPanel sidebar,
            String text,
            String page
    ) {

        JButton button = new JButton(text);

        button.setMaximumSize(
                new Dimension(200, 43)
        );

        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        button.setForeground(Color.WHITE);

        button.setBackground(DARK);

        button.setBorder(
                new EmptyBorder(10, 15, 10, 10)
        );

        button.setFocusPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setOpaque(true);

        button.addActionListener(
                e -> cardLayout.show(contentPanel, page)
        );

        sidebar.add(button);

        sidebar.add(Box.createVerticalStrut(6));
    }

    // Центральная область
    private void createContent() {

        cardLayout = new CardLayout();

        contentPanel = new JPanel(cardLayout);

        contentPanel.setBackground(BACKGROUND);

        contentPanel.add(
                new DashboardPanel(),
                "home"
        );

        contentPanel.add(
                new CatalogPanel("products"),
                "products"
        );

        contentPanel.add(
                new CatalogPanel("categories"),
                "categories"
        );

        contentPanel.add(
                new CatalogPanel("brands"),
                "brands"
        );

        contentPanel.add(
                new CatalogPanel("customers"),
                "customers"
        );

        contentPanel.add(
                new SalesPanel(),
                "sales"
        );

        contentPanel.add(
                new ServicePanel(),
                "repairs"
        );

        contentPanel.add(
                new ReportsPanel(),
                "reports"
        );

        add(contentPanel, BorderLayout.CENTER);
    }
}