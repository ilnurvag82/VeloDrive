package com.velodrive;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class ReportsPanel extends JPanel {

    private JTextArea reportArea;

    public ReportsPanel() {

        setLayout(new BorderLayout(15, 15));

        setBackground(new Color(245, 247, 250));

        setBorder(
                new EmptyBorder(20, 20, 20, 20)
        );

        createInterface();

        loadReport();
    }

    // Создание интерфейса
    private void createInterface() {

        JLabel title = new JLabel("Отчёты");

        title.setFont(
                new Font("Arial", Font.BOLD, 24)
        );

        JButton refreshButton = new JButton(
                "Обновить отчёт"
        );

        JPanel top = new JPanel(new BorderLayout());

        top.setOpaque(false);

        top.add(title, BorderLayout.WEST);

        top.add(refreshButton, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        reportArea = new JTextArea();

        reportArea.setEditable(false);

        reportArea.setFont(
                new Font("Monospaced", Font.PLAIN, 14)
        );

        reportArea.setBackground(Color.WHITE);

        reportArea.setBorder(
                new EmptyBorder(20, 20, 20, 20)
        );

        add(
                new JScrollPane(reportArea),
                BorderLayout.CENTER
        );

        refreshButton.addActionListener(
                e -> loadReport()
        );
    }

    // Получение отчёта
    private void loadReport() {

        StringBuilder report = new StringBuilder();

        try (Connection connection =
                     Database.getConnection()) {

            report.append("========================================\n");

            report.append("           ОТЧЁТ VELODRIVE\n");

            report.append("========================================\n\n");

            // Выручка
            double revenue = getDouble(
                    connection,
                    "SELECT COALESCE(SUM(total), 0) FROM sales"
            );

            report.append("ФИНАНСОВЫЕ ПОКАЗАТЕЛИ\n");

            report.append("----------------------------------------\n");

            report.append("Общая выручка: ")
                    .append(String.format("%.2f ₽", revenue))
                    .append("\n");

            report.append("Количество продаж: ")
                    .append(getInt(
                            connection,
                            "SELECT COUNT(*) FROM sales"
                    ))
                    .append("\n\n");

            // Склад
            report.append("СОСТОЯНИЕ СКЛАДА\n");

            report.append("----------------------------------------\n");

            report.append("Всего единиц товара: ")
                    .append(getInt(
                            connection,
                            "SELECT COALESCE(SUM(quantity),0) FROM products"
                    ))
                    .append("\n");

            report.append("Количество видов товаров: ")
                    .append(getInt(
                            connection,
                            "SELECT COUNT(*) FROM products"
                    ))
                    .append("\n");

            report.append("Товаров с остатком менее 5: ")
                    .append(getInt(
                            connection,
                            "SELECT COUNT(*) FROM products WHERE quantity < 5"
                    ))
                    .append("\n\n");

            // Ремонты
            report.append("ВЕЛОМАСТЕРСКАЯ\n");

            report.append("----------------------------------------\n");

            report.append("Всего заказов: ")
                    .append(getInt(
                            connection,
                            "SELECT COUNT(*) FROM repairs"
                    ))
                    .append("\n");

            report.append("Заказов в работе: ")
                    .append(getInt(
                            connection,
                            "SELECT COUNT(*) FROM repairs WHERE status = 'В работе'"
                    ))
                    .append("\n");

            report.append("Готовых заказов: ")
                    .append(getInt(
                            connection,
                            "SELECT COUNT(*) FROM repairs WHERE status = 'Готов'"
                    ))
                    .append("\n");

            report.append("Выданных велосипедов: ")
                    .append(getInt(
                            connection,
                            "SELECT COUNT(*) FROM repairs WHERE status = 'Выдан'"
                    ))
                    .append("\n\n");

            // Список товаров с низким остатком
            report.append("ТОВАРЫ, КОТОРЫЕ НУЖНО ЗАКАЗАТЬ\n");

            report.append("----------------------------------------\n");

            String stockSql = """
                    SELECT name, quantity
                    FROM products
                    WHERE quantity < 5
                    ORDER BY quantity
                    """;

            try (Statement statement =
                         connection.createStatement();

                 ResultSet result =
                         statement.executeQuery(stockSql)) {

                boolean found = false;

                while (result.next()) {

                    found = true;

                    report.append(
                            result.getString("name")
                    );

                    report.append(" — ");

                    report.append(
                            result.getInt("quantity")
                    );

                    report.append(" шт.\n");
                }

                if (!found) {

                    report.append("Нет товаров с низким остатком.\n");
                }
            }

            report.append("\n");

            // Незавершённые ремонты
            report.append("НЕЗАВЕРШЁННЫЕ РЕМОНТЫ\n");

            report.append("----------------------------------------\n");

            String repairsSql = """
                    SELECT bicycle_name, problem, status
                    FROM repairs
                    WHERE status != 'Выдан'
                    ORDER BY id
                    """;

            try (Statement statement =
                         connection.createStatement();

                 ResultSet result =
                         statement.executeQuery(repairsSql)) {

                boolean found = false;

                while (result.next()) {

                    found = true;

                    report.append(
                            result.getString("bicycle_name")
                    );

                    report.append(" | ");

                    report.append(
                            result.getString("problem")
                    );

                    report.append(" | ");

                    report.append(
                            result.getString("status")
                    );

                    report.append("\n");
                }

                if (!found) {

                    report.append("Незавершённых ремонтов нет.\n");
                }
            }

            report.append("\n========================================\n");

            report.append("Отчёт успешно сформирован.");

        } catch (SQLException e) {

            report.append(
                    "Ошибка формирования отчёта:\n"
            );

            report.append(e.getMessage());
        }

        reportArea.setText(report.toString());

        reportArea.setCaretPosition(0);
    }

    // Получение целого числа
    private int getInt(
            Connection connection,
            String sql
    ) throws SQLException {

        try (Statement statement =
                     connection.createStatement();

             ResultSet result =
                     statement.executeQuery(sql)) {

            return result.getInt(1);
        }
    }

    // Получение денежного значения
    private double getDouble(
            Connection connection,
            String sql
    ) throws SQLException {

        try (Statement statement =
                     connection.createStatement();

             ResultSet result =
                     statement.executeQuery(sql)) {

            return result.getDouble(1);
        }
    }
}