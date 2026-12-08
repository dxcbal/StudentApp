package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

// Singleton: один объект с настройками подключения на всё приложение
public class DBConnection {
    private static DBConnection instance;

    private final String host;
    private final String dbName;
    private final String user;
    private final String password;

    private DBConnection() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            props.load(in);
        } catch (IOException e) {
            System.out.println("db.properties не найден, используются настройки по умолчанию");
        }
        host = props.getProperty("db.host", "jdbc:mysql://localhost:3306/");
        dbName = props.getProperty("db.name", "students_db");
        user = props.getProperty("db.user", "root");
        password = props.getProperty("db.password", "");
    }

    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(host + dbName, user, password);
    }

    // Создаёт базу и таблицу, если их ещё нет
    public void init() throws SQLException {
        try (Connection conn = DriverManager.getConnection(host, user, password);
             Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
        }
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS students ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "group_name VARCHAR(20), "
                    + "course INT, "
                    + "email VARCHAR(100))");
        }
    }
}
