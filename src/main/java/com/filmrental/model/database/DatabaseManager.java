package com.filmrental.model.database;

import java.io.IOException;
import java.io.InputStream;

import java.sql.*;
import java.util.Properties;

public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        connect();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void connect() {
        try {
            // Загружаем драйвер PostgreSQL
            Class.forName("org.postgresql.Driver");

            // Читаем настройки из properties файла
            Properties props = new Properties();
            try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
                if (input != null) {
                    props.load(input);
                } else {
                    // Если файл не найден, используем значения по умолчанию
                    props.setProperty("db.url", "jdbc:postgresql://localhost:5432/Oleg_DB_Kursach_2");
                    props.setProperty("db.username", "postgres");
                    props.setProperty("db.password", "root");
                }
            }

            String url = props.getProperty("db.url");
            String user = props.getProperty("db.username");
            String password = props.getProperty("db.password");

            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Подключение к БД установлено: " + url);
        } catch (ClassNotFoundException e) {
            System.err.println("Драйвер PostgreSQL не найден");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Ошибка подключения к БД");
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла конфигурации");
            e.printStackTrace();
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Подключение к БД закрыто");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Метод для выполнения SELECT запросов
    public ResultSet executeQuery(String query) throws SQLException {
        Statement statement = connection.createStatement();
        return statement.executeQuery(query);
    }

    // Метод для выполнения INSERT, UPDATE, DELETE запросов
    public int executeUpdate(String query) throws SQLException {
        Statement statement = connection.createStatement();
        return statement.executeUpdate(query);
    }
}