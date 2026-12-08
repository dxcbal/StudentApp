package com.studentapp.infrastructure.datasource;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

// Singleton: один объект с настройками подключения на всё приложение
public class DatabaseConfig {
    private static DatabaseConfig instance;

    private final String host;
    private final String dbName;
    private final String user;
    private final String password;

    private DatabaseConfig() {
        Properties props = loadProperties();
        host = props.getProperty("db.host", "jdbc:mysql://localhost:3306/");
        dbName = props.getProperty("db.name", "students_db");
        user = props.getProperty("db.user", "root");
        password = props.getProperty("db.password", "");
    }

    // Ищем db.properties: в корне проекта, в src/main/resources, затем в classpath
    private Properties loadProperties() {
        Properties props = new Properties();
        for (String path : new String[]{"db.properties", "src/main/resources/db.properties"}) {
            try (InputStream in = new FileInputStream(path)) {
                props.load(in);
                return props;
            } catch (IOException ignored) {
            }
        }
        try (InputStream in = DatabaseConfig.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                props.load(in);
                return props;
            }
        } catch (IOException ignored) {
        }
        System.out.println("db.properties не найден, используются настройки по умолчанию");
        return props;
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(host + dbName, user, password);
    }

    // Создаёт базу и таблицы, если их ещё нет.
    // ENGINE=InnoDB — движок MySQL с поддержкой транзакций (ACID) и внешних ключей.
    public void init() throws SQLException {
        try (Connection conn = DriverManager.getConnection(host, user, password);
             Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName
                    + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS students ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "group_name VARCHAR(20), "
                    + "course INT, "
                    + "email VARCHAR(100), "
                    + "paid_total DECIMAL(12,2) NOT NULL DEFAULT 0"
                    + ") ENGINE=InnoDB");

            // Для базы из прошлой версии проекта — добавляем недостающую колонку
            if (!columnExists(conn, "students", "paid_total")) {
                st.executeUpdate("ALTER TABLE students ADD COLUMN paid_total DECIMAL(12,2) NOT NULL DEFAULT 0");
            }

            // Consistency: CHECK не даст записать сумму <= 0,
            // FOREIGN KEY не даст создать платёж несуществующего студента
            st.executeUpdate("CREATE TABLE IF NOT EXISTS payments ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "student_id INT NOT NULL, "
                    + "purpose VARCHAR(100) NOT NULL, "
                    + "amount DECIMAL(12,2) NOT NULL CHECK (amount > 0), "
                    + "method VARCHAR(30) NOT NULL, "
                    + "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE"
                    + ") ENGINE=InnoDB");
        }
    }

    private boolean columnExists(Connection conn, String table, String column) throws SQLException {
        try (ResultSet rs = conn.getMetaData().getColumns(dbName, null, table, column)) {
            return rs.next();
        }
    }
}
