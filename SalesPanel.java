package com.velodrive;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SalesPanel extends JPanel {

    private JComboBox<Item> productBox;

    private JComboBox<Item> customerBox;

    private JTextField quantityField;

    private JLabel priceLabel;

    private JLabel totalLabel;

    private JTable table;

    private DefaultTableModel model;

    private double currentPrice = 0;

    public SalesPanel() {

        setLayout(new BorderLayout(15, 15));

        setBackground(new Color(245, 247, 250));

        setBorder(
                new EmptyBorder(20, 20, 20, 20)
        );

        createInterface();

        loadProducts();

        loadCustomers();

        loadSales();
    }

    // Создание интерфейса
    private void createInterface() {

        JLabel title = new JLabel("Продажи");

        title.setFont(
                new Font("Arial", Font.BOLD, 24)
        );

        JPanel top = new JPanel(
                new BorderLayout(10, 10)
        );

        top.setOpaque(false);

        top.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(
                new GridLayout(5, 2, 10, 10)
        );

        form.setBackground(Color.WHITE);

        form.setBorder(
                new EmptyBorder(18, 18, 18, 18)
        );

        productBox = new JComboBox<>();

        customerBox = new JComboBox<>();

        quantityField = new JTextField("1");

        priceLabel = new JLabel("0 ₽");

        totalLabel = new JLabel("0 ₽");

        form.add(new JLabel("Товар:"));

        form.add(productBox);

        form.add(new JLabel("Клиент:"));

        form.add(customerBox);

        form.add(new JLabel("Количество:"));

        form.add(quantityField);

        form.add(new JLabel("Цена за единицу:"));

        form.add(priceLabel);

        form.add(new JLabel("Итоговая стоимость:"));

        form.add(totalLabel);

        top.add(form, BorderLayout.CENTER);

        JButton sellButton = new JButton("Оформить продажу");

        JButton refreshButton = new JButton("Обновить");

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        actions.setOpaque(false);

        actions.add(sellButton);

        actions.add(refreshButton);

        top.add(actions, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        // Таблица продаж
        String[] columns = {
                "ID", "Клиент", "Дата", "Сумма"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(28);

        add(
                new JScrollPane(table),
                BorderLayout.CENTER
        );

        // Обработчики
        productBox.addActionListener(
                e -> updateTotal()
        );

        quantityField.addActionListener(
                e -> updateTotal()
        );

        sellButton.addActionListener(
                e -> makeSale()
        );

        refreshButton.addActionListener(
                e -> {
                    loadProducts();
                    loadCustomers();
                    loadSales();
                }
        );
    }

    // Загрузка товаров
    private void loadProducts() {

        productBox.removeAllItems();

        String sql = """
                SELECT id, name, price, quantity
                FROM products
                ORDER BY name
                """;

        try (Connection connection =
                     Database.getConnection();

             Statement statement =
                     connection.createStatement();

             ResultSet result =
                     statement.executeQuery(sql)) {

            while (result.next()) {

                productBox.addItem(
                        new Item(
                                result.getInt("id"),
                                result.getString("name"),
                                result.getDouble("price"),
                                result.getInt("quantity")
                        )
                );
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }

        updateTotal();
    }

    // Загрузка клиентов
    private void loadCustomers() {

        customerBox.removeAllItems();

        customerBox.addItem(
                new Item(0, "Без указания клиента", 0, 0)
        );

        String sql = """
                SELECT id, full_name
                FROM customers
                ORDER BY full_name
                """;

        try (Connection connection =
                     Database.getConnection();

             Statement statement =
                     connection.createStatement();

             ResultSet result =
                     statement.executeQuery(sql)) {

            while (result.next()) {

                customerBox.addItem(
                        new Item(
                                result.getInt("id"),
                                result.getString("full_name"),
                                0,
                                0
                        )
                );
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Расчёт стоимости
    private void updateTotal() {

        Item item = (Item) productBox.getSelectedItem();

        if (item == null) {

            priceLabel.setText("0 ₽");

            totalLabel.setText("0 ₽");

            return;
        }

        currentPrice = item.price;

        priceLabel.setText(
                String.format("%.2f ₽", currentPrice)
        );

        try {

            int quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

            totalLabel.setText(
                    String.format(
                            "%.2f ₽",
                            currentPrice * quantity
                    )
            );

        } catch (NumberFormatException e) {

            totalLabel.setText("Некорректное количество");
        }
    }

    // Оформление продажи
    private void makeSale() {

        Item product = (Item) productBox.getSelectedItem();

        Item customer = (Item) customerBox.getSelectedItem();

        if (product == null || customer == null) {

            showError("Выберите товар и клиента.");

            return;
        }

        int quantity;

        try {

            quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

            if (quantity <= 0) {

                showError("Количество должно быть больше нуля.");

                return;
            }

        } catch (NumberFormatException e) {

            showError("Введите корректное количество.");

            return;
        }

        double total = product.price * quantity;

        try (Connection connection =
                     Database.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // Проверка остатков
                String stockSql = """
                        SELECT quantity
                        FROM products
                        WHERE id = ?
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(stockSql)) {

                    statement.setInt(1, product.id);

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        if (!result.next()
                                || result.getInt("quantity") < quantity) {

                            throw new SQLException(
                                    "Недостаточно товара на складе."
                            );
                        }
                    }
                }

                // Создание продажи
                String saleSql = """
                        INSERT INTO sales
                        (customer_id, sale_date, total)
                        VALUES (?, ?, ?)
                        """;

                int saleId;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     saleSql,
                                     Statement.RETURN_GENERATED_KEYS
                             )) {

                    if (customer.id == 0) {

                        statement.setNull(1, Types.INTEGER);

                    } else {

                        statement.setInt(1, customer.id);
                    }

                    String date = LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "dd.MM.yyyy HH:mm"
                            )
                    );

                    statement.setString(2, date);

                    statement.setDouble(3, total);

                    statement.executeUpdate();

                    try (ResultSet keys =
                                 statement.getGeneratedKeys()) {

                        if (!keys.next()) {

                            throw new SQLException(
                                    "Не удалось создать продажу."
                            );
                        }

                        saleId = keys.getInt(1);
                    }
                }

                // Добавление позиции продажи
                String itemSql = """
                        INSERT INTO sale_items
                        (sale_id, product_id, quantity, price)
                        VALUES (?, ?, ?, ?)
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(itemSql)) {

                    statement.setInt(1, saleId);

                    statement.setInt(2, product.id);

                    statement.setInt(3, quantity);

                    statement.setDouble(4, product.price);

                    statement.executeUpdate();
                }

                // Уменьшение остатков
                String updateSql = """
                        UPDATE products
                        SET quantity = quantity - ?
                        WHERE id = ?
                        AND quantity >= ?
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {

                    statement.setInt(1, quantity);

                    statement.setInt(2, product.id);

                    statement.setInt(3, quantity);

                    int updated = statement.executeUpdate();

                    if (updated == 0) {

                        throw new SQLException(
                                "Не удалось списать товар со склада."
                        );
                    }
                }

                connection.commit();

                JOptionPane.showMessageDialog(
                        this,
                        "Продажа успешно оформлена!\n" +
                                "Номер продажи: " + saleId +
                                "\nСумма: " + String.format("%.2f ₽", total)
                );

                loadProducts();

                loadSales();

                quantityField.setText("1");

                updateTotal();

            } catch (Exception e) {

                connection.rollback();

                throw e;
            }

        } catch (Exception e) {

            showError(
                    "Ошибка оформления продажи:\n" + e.getMessage()
            );
        }
    }

    // История продаж
    private void loadSales() {

        model.setRowCount(0);

        String sql = """
                SELECT
                    s.id,
                    COALESCE(c.full_name, 'Без клиента') AS customer,
                    s.sale_date,
                    s.total
                FROM sales s
                LEFT JOIN customers c
                ON s.customer_id = c.id
                ORDER BY s.id DESC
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
                        result.getString("sale_date"),
                        String.format(
                                "%.2f ₽",
                                result.getDouble("total")
                        )
                });
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Объект для выпадающих списков
    private static class Item {

        int id;

        String name;

        double price;

        int quantity;

        Item(
                int id,
                String name,
                double price,
                int quantity
        ) {

            this.id = id;

            this.name = name;

            this.price = price;

            this.quantity = quantity;
        }

        @Override
        public String toString() {

            if (id == 0) {

                return name;
            }

            if (price > 0) {

                return name + " — " +
                        String.format("%.2f ₽", price) +
                        " (остаток: " + quantity + ")";
            }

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