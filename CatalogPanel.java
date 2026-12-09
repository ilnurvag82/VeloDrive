package com.velodrive;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class CatalogPanel extends JPanel {

    private String tableName;
    private String title;

    private String[] columns;
    private String[] fields;
    private String[] labels;
    private String[] types;

    private JTable table;
    private DefaultTableModel model;

    private JTextField searchField;

    public CatalogPanel(String type) {

        setLayout(new BorderLayout(12, 12));

        setBackground(new Color(245, 247, 250));

        setBorder(
                new EmptyBorder(20, 20, 20, 20)
        );

        configure(type);

        createInterface();

        loadData("");
    }

    // Настройка разделов
    private void configure(String type) {

        switch (type) {

            case "products":

                tableName = "products";

                title = "Товары";

                columns = new String[]{
                        "ID", "Название", "Категория ID",
                        "Производитель ID", "Цена",
                        "Количество", "Описание"
                };

                fields = new String[]{
                        "name", "category_id", "brand_id",
                        "price", "quantity", "description"
                };

                labels = new String[]{
                        "Название товара",
                        "ID категории",
                        "ID производителя",
                        "Цена",
                        "Количество",
                        "Описание"
                };

                types = new String[]{
                        "text", "int", "int",
                        "double", "int", "text"
                };

                break;

            case "categories":

                tableName = "categories";

                title = "Категории товаров";

                columns = new String[]{
                        "ID", "Название категории"
                };

                fields = new String[]{
                        "name"
                };

                labels = new String[]{
                        "Название категории"
                };

                types = new String[]{
                        "text"
                };

                break;

            case "brands":

                tableName = "brands";

                title = "Производители";

                columns = new String[]{
                        "ID", "Название", "Страна"
                };

                fields = new String[]{
                        "name", "country"
                };

                labels = new String[]{
                        "Название производителя",
                        "Страна"
                };

                types = new String[]{
                        "text", "text"
                };

                break;

            case "customers":

                tableName = "customers";

                title = "Клиенты";

                columns = new String[]{
                        "ID", "ФИО", "Телефон", "Электронная почта"
                };

                fields = new String[]{
                        "full_name", "phone", "email"
                };

                labels = new String[]{
                        "ФИО",
                        "Телефон",
                        "Электронная почта"
                };

                types = new String[]{
                        "text", "text", "text"
                };

                break;
        }
    }

    // Интерфейс
    private void createInterface() {

        JLabel heading = new JLabel(title);

        heading.setFont(
                new Font("Arial", Font.BOLD, 23)
        );

        JPanel top = new JPanel(new BorderLayout());

        top.setOpaque(false);

        top.add(heading, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 12)
        );

        searchPanel.setOpaque(false);

        searchField = new JTextField(22);

        JButton searchButton = new JButton("Поиск");

        JButton refreshButton = new JButton("Обновить");

        searchPanel.add(new JLabel("Поиск:"));

        searchPanel.add(searchField);

        searchPanel.add(searchButton);

        searchPanel.add(refreshButton);

        top.add(searchPanel, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        // Таблица
        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(29);

        table.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        add(
                new JScrollPane(table),
                BorderLayout.CENTER
        );

        // Нижняя панель
        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        buttons.setOpaque(false);

        JButton addButton = new JButton("Добавить");

        JButton editButton = new JButton("Изменить");

        JButton deleteButton = new JButton("Удалить");

        buttons.add(addButton);

        buttons.add(editButton);

        buttons.add(deleteButton);

        add(buttons, BorderLayout.SOUTH);

        // Обработчики
        searchButton.addActionListener(
                e -> loadData(searchField.getText())
        );

        searchField.addActionListener(
                e -> loadData(searchField.getText())
        );

        refreshButton.addActionListener(
                e -> {
                    searchField.setText("");
                    loadData("");
                }
        );

        addButton.addActionListener(
                e -> addRecord()
        );

        editButton.addActionListener(
                e -> editRecord()
        );

        deleteButton.addActionListener(
                e -> deleteRecord()
        );
    }

    // Загрузка данных
    private void loadData(String search) {

        model.setRowCount(0);

        StringBuilder sql = new StringBuilder(
                "SELECT id"
        );

        for (String field : fields) {

            sql.append(", ").append(field);
        }

        sql.append(" FROM ").append(tableName);

        if (!search.trim().isEmpty()) {

            sql.append(" WHERE ");

            for (int i = 0; i < fields.length; i++) {

                if (i > 0) {
                    sql.append(" OR ");
                }

                sql.append(fields[i]).append(" LIKE ?");
            }
        }

        sql.append(" ORDER BY id DESC");

        try (Connection connection =
                     Database.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            if (!search.trim().isEmpty()) {

                for (int i = 0; i < fields.length; i++) {

                    statement.setString(
                            i + 1,
                            "%" + search.trim() + "%"
                    );
                }
            }

            try (ResultSet result =
                         statement.executeQuery()) {

                while (result.next()) {

                    Object[] row = new Object[fields.length + 1];

                    row[0] = result.getInt("id");

                    for (int i = 0; i < fields.length; i++) {

                        row[i + 1] = result.getObject(fields[i]);
                    }

                    model.addRow(row);
                }
            }

        } catch (SQLException e) {

            showError("Ошибка загрузки:\n" + e.getMessage());
        }
    }

    // Создание формы
    private JPanel createForm(JTextField[] inputs) {

        JPanel panel = new JPanel(
                new GridLayout(fields.length, 2, 10, 10)
        );

        for (int i = 0; i < fields.length; i++) {

            panel.add(new JLabel(labels[i] + ":"));

            panel.add(inputs[i]);
        }

        return panel;
    }

    // Добавление
    private void addRecord() {

        JTextField[] inputs = new JTextField[fields.length];

        for (int i = 0; i < inputs.length; i++) {

            inputs[i] = new JTextField(18);
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                createForm(inputs),
                "Добавление записи",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        saveRecord(inputs, -1);
    }

    // Изменение
    private void editRecord() {

        int row = table.getSelectedRow();

        if (row == -1) {

            showError("Выберите запись в таблице.");

            return;
        }

        JTextField[] inputs = new JTextField[fields.length];

        for (int i = 0; i < fields.length; i++) {

            inputs[i] = new JTextField(
                    String.valueOf(model.getValueAt(row, i + 1))
            );
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                createForm(inputs),
                "Изменение записи",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        int id = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        saveRecord(inputs, id);
    }

    // Сохранение записи
    private void saveRecord(
            JTextField[] inputs,
            int id
    ) {

        try (Connection connection =
                     Database.getConnection()) {

            StringBuilder sql = new StringBuilder();

            if (id == -1) {

                sql.append(
                        "INSERT INTO " + tableName + " ("
                );

                for (int i = 0; i < fields.length; i++) {

                    if (i > 0) sql.append(", ");

                    sql.append(fields[i]);
                }

                sql.append(") VALUES (");

                for (int i = 0; i < fields.length; i++) {

                    if (i > 0) sql.append(", ");

                    sql.append("?");
                }

                sql.append(")");

            } else {

                sql.append(
                        "UPDATE " + tableName + " SET "
                );

                for (int i = 0; i < fields.length; i++) {

                    if (i > 0) sql.append(", ");

                    sql.append(fields[i]).append(" = ?");
                }

                sql.append(" WHERE id = ?");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql.toString())) {

                for (int i = 0; i < fields.length; i++) {

                    String value = inputs[i].getText().trim();

                    if (value.isEmpty()
                            && (fields[i].equals("brand_id")
                            || fields[i].equals("phone")
                            || fields[i].equals("email")
                            || fields[i].equals("description")
                            || fields[i].equals("country"))) {

                        statement.setNull(i + 1, Types.NULL);

                    } else if (value.isEmpty()) {

                        throw new IllegalArgumentException(
                                "Заполните обязательные поля."
                        );

                    } else if (types[i].equals("int")) {

                        statement.setInt(
                                i + 1,
                                Integer.parseInt(value)
                        );

                    } else if (types[i].equals("double")) {

                        statement.setDouble(
                                i + 1,
                                Double.parseDouble(
                                        value.replace(',', '.')
                                )
                        );

                    } else {

                        statement.setString(i + 1, value);
                    }
                }

                if (id != -1) {

                    statement.setInt(fields.length + 1, id);
                }

                statement.executeUpdate();
            }

            loadData(searchField.getText());

            JOptionPane.showMessageDialog(
                    this,
                    "Данные успешно сохранены!"
            );

        } catch (Exception e) {

            showError(
                    "Ошибка сохранения:\n" + e.getMessage()
            );
        }
    }

    // Удаление
    private void deleteRecord() {

        int row = table.getSelectedRow();

        if (row == -1) {

            showError("Выберите запись для удаления.");

            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Удалить выбранную запись?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        String sql =
                "DELETE FROM " + tableName + " WHERE id = ?";

        try (Connection connection =
                     Database.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            statement.executeUpdate();

            loadData(searchField.getText());

        } catch (SQLException e) {

            showError(
                    "Не удалось удалить запись.\n" +
                            "Возможно, она используется в других разделах.\n\n" +
                            e.getMessage()
            );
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