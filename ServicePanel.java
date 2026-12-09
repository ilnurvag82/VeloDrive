package com.velodrive;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ServicePanel extends JPanel {

    private JTable table;

    private DefaultTableModel model;

    public ServicePanel() {

        setLayout(new BorderLayout(12, 12));

        setBackground(new Color(245, 247, 250));

        setBorder(
                new EmptyBorder(20, 20, 20, 20)
        );

        createInterface();

        loadData();
    }

    // Интерфейс
    private void createInterface() {

        JLabel title = new JLabel("Веломастерская");

        title.setFont(
                new Font("Arial", Font.BOLD, 24)
        );

        add(title, BorderLayout.NORTH);

        String[] columns = {
                "ID",
                "Клиент",
                "Велосипед",
                "Проблема",
                "Дата",
                "Стоимость",
                "Статус"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(29);

        add(
                new JScrollPane(table),
                BorderLayout.CENTER
        );

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        buttons.setOpaque(false);

        JButton addButton = new JButton("Принять велосипед");

        JButton statusButton = new JButton("Изменить статус");

        JButton deleteButton = new JButton("Удалить заказ");

        JButton refreshButton = new JButton("Обновить");

        buttons.add(addButton);

        buttons.add(statusButton);

        buttons.add(deleteButton);

        buttons.add(refreshButton);

        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(
                e -> addRepair()
        );

        statusButton.addActionListener(
                e -> changeStatus()
        );

        deleteButton.addActionListener(
                e -> deleteRepair()
        );

        refreshButton.addActionListener(
                e -> loadData()
        );
    }

    // Загрузка заказов
    private void loadData() {

        model.setRowCount(0);

        String sql = """
                SELECT
                    r.id,
                    COALESCE(c.full_name, 'Без клиента') AS customer,
                    r.bicycle_name,
                    r.problem,
                    r.repair_date,
                    r.cost,
                    r.status
                FROM repairs r
                LEFT JOIN customers c
                ON r.customer_id = c.id
                ORDER BY r.id DESC
                """;

        try (Connection connection =
                     Database.getConnection();

             Statement statement =
                     connection.createStatement();

             ResultSet result =
                     statement.executeQuery(sql)) {

            while (result.next()) {

                model.addRow(new Object[]{
                        result.getInt("id"),
                        result.getString("customer"),
                        result.getString("bicycle_name"),
                        result.getString("problem"),
                        result.getString("repair_date"),
                        String.format(
                                "%.2f ₽",
                                result.getDouble("cost")
                        ),
                        result.getString("status")
                });
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Добавление заказа
    private void addRepair() {

        JTextField bicycleField = new JTextField();

        JTextField problemField = new JTextField();

        JTextField costField = new JTextField("0");

        JComboBox<CustomerItem> customerBox =
                new JComboBox<>();

        customerBox.addItem(
                new CustomerItem(0, "Без указания клиента")
        );

        try (Connection connection =
                     Database.getConnection();

             Statement statement =
                     connection.createStatement();

             ResultSet result =
                     statement.executeQuery(
                             "SELECT id, full_name FROM customers"
                     )) {

            while (result.next()) {

                customerBox.addItem(
                        new CustomerItem(
                                result.getInt("id"),
                                result.getString("full_name")
                        )
                );
            }

        } catch (SQLException e) {

            showError(e.getMessage());

            return;
        }

        JPanel form = new JPanel(
                new GridLayout(4, 2, 8, 10)
        );

        form.add(new JLabel("Клиент:"));

        form.add(customerBox);

        form.add(new JLabel("Велосипед:"));

        form.add(bicycleField);

        form.add(new JLabel("Описание неисправности:"));

        form.add(problemField);

        form.add(new JLabel("Стоимость ремонта:"));

        form.add(costField);

        int answer = JOptionPane.showConfirmDialog(
                this,
                form,
                "Приём велосипеда",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String bicycle = bicycleField.getText().trim();

            String problem = problemField.getText().trim();

            double cost = Double.parseDouble(
                    costField.getText().trim().replace(',', '.')
            );

            if (bicycle.isEmpty() || problem.isEmpty()) {

                throw new IllegalArgumentException(
                        "Заполните название велосипеда и неисправность."
                );
            }

            if (cost < 0) {

                throw new IllegalArgumentException(
                        "Стоимость не может быть отрицательной."
                );
            }

            CustomerItem customer =
                    (CustomerItem) customerBox.getSelectedItem();

            String sql = """
                    INSERT INTO repairs
                    (customer_id, bicycle_name, problem,
                     repair_date, cost, status)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """;

            try (Connection connection =
                         Database.getConnection();

                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                if (customer == null || customer.id == 0) {

                    statement.setNull(1, Types.INTEGER);

                } else {

                    statement.setInt(1, customer.id);
                }

                statement.setString(2, bicycle);

                statement.setString(3, problem);

                statement.setString(
                        4,
                        LocalDate.now().toString()
                );

                statement.setDouble(5, cost);

                statement.setString(6, "Принят");

                statement.executeUpdate();
            }

            loadData();

            JOptionPane.showMessageDialog(
                    this,
                    "Заказ на ремонт успешно создан!"
            );

        } catch (Exception e) {

            showError(e.getMessage());
        }
    }

    // Изменение статуса
    private void changeStatus() {

        int row = table.getSelectedRow();

        if (row == -1) {

            showError("Выберите заказ.");

            return;
        }

        String[] statuses = {
                "Принят",
                "В работе",
                "Готов",
                "Выдан"
        };

        JComboBox<String> statusBox =
                new JComboBox<>(statuses);

        statusBox.setSelectedItem(
                model.getValueAt(row, 6).toString()
        );

        int answer = JOptionPane.showConfirmDialog(
                this,
                statusBox,
                "Изменение статуса",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        int id = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        String sql = """
                UPDATE repairs
                SET status = ?
                WHERE id = ?
                """;

        try (Connection connection =
                     Database.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1,
                    statusBox.getSelectedItem().toString()
            );

            statement.setInt(2, id);

            statement.executeUpdate();

            loadData();

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Удаление заказа
    private void deleteRepair() {

        int row = table.getSelectedRow();

        if (row == -1) {

            showError("Выберите заказ для удаления.");

            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Удалить выбранный заказ?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        try (Connection connection =
                     Database.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             "DELETE FROM repairs WHERE id = ?"
                     )) {

            statement.setInt(1, id);

            statement.executeUpdate();

            loadData();

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Клиент для выпадающего списка
    private static class CustomerItem {

        int id;

        String name;

        CustomerItem(int id, String name) {

            this.id = id;

            this.name = name;
        }

        @Override
        public String toString() {

            return name;
        }
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Ошибка",
                JOptionPane.ERROR_MESSAGE
        );
    }
}