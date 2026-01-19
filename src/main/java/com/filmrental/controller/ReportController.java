package com.filmrental.controller;

import com.filmrental.model.database.DatabaseManager;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportController {

    // ... остальные методы остаются без изменений ...

    public DefaultTableModel getFilmsByGenre() {
        String query = "SELECT genre AS жанр, " +
                "title AS название, " +
                "year AS год, " +
                "rental_price AS цена_проката, " +
                "annotation AS аннотация " +
                "FROM film " +
                "ORDER BY genre, title";
        return executeQuery(query);
    }

    public List<String> getAllDirectorsList() {
        List<String> directors = new ArrayList<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            String query = "SELECT DISTINCT " +
                    "CONCAT(d.director_name, ' ', d.director_middlename, ' ', d.director_lastname) AS director_name " +
                    "FROM director d " +
                    "JOIN directing_staff ds ON d.director_id = ds.director_id " +
                    "ORDER BY director_name";

            stmt = conn.createStatement();
            rs = stmt.executeQuery(query);

            while (rs.next()) {
                directors.add(rs.getString("director_name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return directors;
    }

    public DefaultTableModel getFilmsByDirector(String directorName) {
        if (directorName == null || directorName.trim().isEmpty()) {
            // Возвращаем пустую таблицу для начального состояния
            return new DefaultTableModel();
        } else {
            String query = "SELECT f.title AS название, " +
                    "f.genre AS жанр, " +
                    "f.year AS год, " +
                    "f.rental_price AS цена_проката, " +
                    "f.annotation AS аннотация " +
                    "FROM film f " +
                    "JOIN directing_staff ds ON f.film_id = ds.film_id " +
                    "JOIN director d ON ds.director_id = d.director_id " +
                    "WHERE CONCAT(d.director_name, ' ', d.director_middlename, ' ', d.director_lastname) = '" +
                    directorName.replace("'", "''") + "' " +
                    "ORDER BY f.title";
            return executeQuery(query);
        }
    }

    public DefaultTableModel getFilmsCurrentlyRented() {
        String query = "SELECT f.title AS фильм, " +
                "CONCAT(c.customer_name, ' ', c.customer_middlename, ' ', c.customer_lastname) AS клиент, " +
                "r.date_of_issue AS дата_выдачи, " +
                "r.return_date AS планируемая_дата_возврата, " +
                "(CURRENT_DATE - r.date_of_issue) AS дней_на_руках, " +
                "CASE " +
                "    WHEN CURRENT_DATE > r.return_date THEN 'ПРОСРОЧЕНО' " +
                "    WHEN CURRENT_DATE BETWEEN r.date_of_issue AND r.return_date THEN 'В ПРОКАТЕ' " +
                "    ELSE 'ЗАВЕРШЕН' " +
                "END AS статус " +
                "FROM rent r " +
                "JOIN film f ON r.film_id = f.film_id " +
                "JOIN customer c ON r.customer_id = c.customer_id " +
                "ORDER BY r.date_of_issue DESC";
        return executeQuery(query);
    }

    public DefaultTableModel getCustomersWithOverdueRentals() {
        String query = "SELECT CONCAT(c.customer_name, ' ', c.customer_middlename, ' ', c.customer_lastname) AS клиент, " +
                "f.title AS фильм, " +
                "r.date_of_issue AS дата_выдачи, " +
                "r.return_date AS планируемая_дата_возврата, " +
                "(CURRENT_DATE - r.date_of_issue) AS дней_на_руках, " +
                "(CURRENT_DATE - r.return_date) AS дней_просрочки, " +
                "c.phone_number AS телефон " +
                "FROM rent r " +
                "JOIN film f ON r.film_id = f.film_id " +
                "JOIN customer c ON r.customer_id = c.customer_id " +
                "WHERE CURRENT_DATE > r.return_date " +
                "AND (CURRENT_DATE - r.date_of_issue) > 10 " +
                "ORDER BY дней_просрочки DESC";
        return executeQuery(query);
    }

    private DefaultTableModel executeQuery(String query) {
        DefaultTableModel model = new DefaultTableModel();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(query);
            ResultSetMetaData metaData = rs.getMetaData();

            // Добавляем названия столбцов
            int columnCount = metaData.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(metaData.getColumnName(i));
            }

            // Добавляем данные
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i-1] = rs.getObject(i);
                }
                model.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            model.addColumn("Ошибка");
            model.addRow(new Object[]{"Ошибка при выполнении запроса: " + e.getMessage()});
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return model;
    }
}