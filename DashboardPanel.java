package com.velodrive;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class DashboardPanel extends JPanel {

    private final Color BACKGROUND =
            new Color(245, 247, 250);

    public DashboardPanel() {

        setLayout(new BorderLayout(15, 15));

        setBackground(BACKGROUND);

        setBorder(
                new EmptyBorder(25, 25, 25, 25)
        );

        createInterface();
    }

    private void createInterface() {

        JLabel title = new JLabel("Главная");

        title.setFont(
                new Font("Arial", Font.BOLD, 26)
        );

        JLabel subtitle = new JLabel(
                "Общая информация о магазине и мастерской"
        );

        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel();

        heading.setOpaque(false);

        heading.setLayout(
                new BoxLayout(heading, BoxLayout.Y_AXIS)
        );

        heading.add(title);

        heading.add(Box.createVerticalStrut(7));

        heading.add(subtitle);

        add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(
                new GridLayout(2, 2, 18, 18)
        );

        cards.setOpaque(false);

        cards.add(createCard(
                "Товары на складе",
                getValue("SELECT COALESCE(SUM(quantity),0) FROM products"),
                "Единиц товара"
        ));

        cards.add(createCard(
                "Клиенты",
                getValue("SELECT COUNT(*) FROM customers"),
                "Зарегистрированных клиентов"
        ));

        cards.add(createCard(
                "Продажи",
                getValue("SELECT COUNT(*) FROM sales"),
                "Оформленных продаж"
        ));

        cards.add(createCard(
                "Ремонты",
                getValue("SELECT COUNT(*) FROM repairs"),
                "Зарегистрированных заказов"
        ));

        add(cards, BorderLayout.CENTER);

        JLabel footer = new JLabel(
                "Система управления VeloDrive"
        );

        footer.setForeground(Color.GRAY);

        footer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        add(footer, BorderLayout.SOUTH);
    }

    // Создание карточки
    private JPanel createCard(
            String title,
            String value,
            String description
    ) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 235)
                        ),
                        new EmptyBorder(22, 22, 22, 22)
                )
        );

        JLabel name = new JLabel(title);

        name.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        JLabel number = new JLabel(value);

        number.setFont(
                new Font("Arial", Font.BOLD, 31)
        );

        number.setForeground(
                new Color(48, 112, 165)
        );

        JLabel info = new JLabel(description);

        info.setForeground(Color.GRAY);

        card.add(name);

        card.add(Box.createVerticalStrut(18));

        card.add(number);

        card.add(Box.createVerticalStrut(8));

        card.add(info);

        return card;
    }

    // Получение данных из базы
    private String getValue(String sql) {

        try (Connection connection =
                     Database.getConnection();

             Statement statement =
                     connection.createStatement();

             ResultSet result =
                     statement.executeQuery(sql)) {

            if (result.next()) {

                return result.getString(1);
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return "0";
    }
}