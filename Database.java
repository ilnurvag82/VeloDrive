package com.velodrive;

import java.sql.*;

public class Database {

    private static final String URL =
            "jdbc:sqlite:velodrive.db";

    // Подключение к базе данных
    public static Connection getConnection()
            throws SQLException {

        Connection connection =
                DriverManager.getConnection(URL);

        try (Statement statement =
                     connection.createStatement()) {

            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    // Создание таблиц
    public static void initialize() throws SQLException {

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS categories (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL UNIQUE
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS brands (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL UNIQUE,
                        country TEXT
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS products (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        category_id INTEGER NOT NULL,
                        brand_id INTEGER,
                        price REAL NOT NULL,
                        quantity INTEGER NOT NULL DEFAULT 0,
                        description TEXT,

                        FOREIGN KEY(category_id)
                        REFERENCES categories(id),

                        FOREIGN KEY(brand_id)
                        REFERENCES brands(id)
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS customers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        full_name TEXT NOT NULL,
                        phone TEXT,
                        email TEXT
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS sales (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        customer_id INTEGER,
                        sale_date TEXT NOT NULL,
                        total REAL NOT NULL,

                        FOREIGN KEY(customer_id)
                        REFERENCES customers(id)
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS sale_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        sale_id INTEGER NOT NULL,
                        product_id INTEGER NOT NULL,
                        quantity INTEGER NOT NULL,
                        price REAL NOT NULL,

                        FOREIGN KEY(sale_id)
                        REFERENCES sales(id),

                        FOREIGN KEY(product_id)
                        REFERENCES products(id)
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS repairs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        customer_id INTEGER,
                        bicycle_name TEXT NOT NULL,
                        problem TEXT NOT NULL,
                        repair_date TEXT NOT NULL,
                        cost REAL NOT NULL,
                        status TEXT NOT NULL,

                        FOREIGN KEY(customer_id)
                        REFERENCES customers(id)
                    )
                    """);
        }

        insertInitialData();
    }

    // Добавление демонстрационных данных
    private static void insertInitialData()
            throws SQLException {

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            if (count(connection, "categories") == 0) {

                statement.executeUpdate("""
                        INSERT INTO categories(name) VALUES
                        ('Горные велосипеды'),
                        ('Городские велосипеды'),
                        ('Детские велосипеды'),
                        ('Шлемы'),
                        ('Аксессуары'),
                        ('Запчасти')
                        """);
            }

            if (count(connection, "brands") == 0) {

                statement.executeUpdate("""
                        INSERT INTO brands(name, country) VALUES
                        ('Stels', 'Россия'),
                        ('Merida', 'Тайвань'),
                        ('Giant', 'Тайвань'),
                        ('Forward', 'Россия'),
                        ('Author', 'Чехия')
                        """);
            }

            if (count(connection, "products") == 0) {

                statement.executeUpdate("""
                        INSERT INTO products
                        (name, category_id, brand_id, price,
                         quantity, description)
                        VALUES
                        ('Stels Navigator 500', 1, 1, 18500, 8,
                         'Горный велосипед'),

                        ('Merida Crossway', 2, 2, 32000, 5,
                         'Городской велосипед'),

                        ('Giant Talon', 1, 3, 45000, 4,
                         'Горный велосипед'),

                        ('Forward Kids', 3, 4, 12000, 10,
                         'Детский велосипед'),

                        ('Велосипедный шлем', 4, 1, 2500, 15,
                         'Защитный шлем'),

                        ('Велосипедный замок', 5, 2, 900, 20,
                         'Замок для велосипеда'),

                        ('Тормозные колодки', 6, 3, 650, 30,
                         'Комплект колодок')
                        """);
            }

            if (count(connection, "customers") == 0) {

                statement.executeUpdate("""
                        INSERT INTO customers
                        (full_name, phone, email)
                        VALUES
                        ('Иванов Иван', '+79990000001',
                         'ivan@mail.ru'),

                        ('Петров Алексей', '+79990000002',
                         'alex@mail.ru')
                        """);
            }
        }
    }

    // Подсчёт записей
    private static int count(
            Connection connection,
            String table
    ) throws SQLException {

        String sql = "SELECT COUNT(*) FROM " + table;

        try (Statement statement =
                     connection.createStatement();

             ResultSet result =
                     statement.executeQuery(sql)) {

            return result.getInt(1);
        }
    }
}