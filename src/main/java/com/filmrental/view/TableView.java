package com.filmrental.view;

import com.filmrental.model.database.DatabaseManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TableView extends JFrame {
    private String tableName;
    private JTable table;

    public TableView(String tableName) {
        this.tableName = tableName;
        initializeUI();
        loadTableData();
    }

    private void initializeUI() {
        setTitle("Таблица: " + tableName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Заголовок
        JLabel titleLabel = new JLabel("Таблица: " + tableName, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Таблица
        table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Панель с кнопкой назад
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton backButton = new JButton("Назад");
        backButton.addActionListener(e -> dispose());
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadTableData() {
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();

            // Формируем SQL запрос в зависимости от таблицы
            String sqlQuery = getSqlQueryForTable();

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sqlQuery);
            ResultSetMetaData metaData = rs.getMetaData();

            // Создаем модель таблицы
            int columnCount = metaData.getColumnCount();
            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // Запрещаем редактирование
                }
            };

            // Добавляем названия столбцов
            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(metaData.getColumnName(i));
            }

            // Добавляем данные
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    Object value = rs.getObject(i);
                    // Преобразуем boolean в читаемый текст
                    if (value instanceof Boolean) {
                        row[i-1] = (Boolean) value ? "Да" : "Нет";
                    } else {
                        row[i-1] = value;
                    }
                }
                model.addRow(row);
            }

            table.setModel(model);

            // Настраиваем ширину столбцов
            for (int i = 0; i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(150);
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки данных: " + e.getMessage(),
                    "Ошибка БД",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String getSqlQueryForTable() {
        switch (tableName) {
            case "cast":
                // Для актерских составов показываем имена актеров и фильмов
                return "SELECT c.cast_id, " +
                        "f.title AS film_title, " +
                        "CONCAT(a.actor_name, ' ', a.actor_middlename, ' ', a.actor_lastname) AS actor_name, " +
                        "CASE WHEN c.main_role THEN 'Да' ELSE 'Нет' END AS главная_роль " +
                        "FROM \"cast\" c " +
                        "JOIN film f ON c.film_id = f.film_id " +
                        "JOIN actor a ON c.actor_id = a.actor_id " +
                        "ORDER BY c.cast_id";

            case "directing_staff":
                // Для режиссерских составов показываем имена режиссеров и фильмов
                return "SELECT ds.directing_staff_id, " +
                        "f.title AS film_title, " +
                        "CONCAT(d.director_name, ' ', d.director_middlename, ' ', d.director_lastname) AS director_name " +
                        "FROM directing_staff ds " +
                        "JOIN film f ON ds.film_id = f.film_id " +
                        "JOIN director d ON ds.director_id = d.director_id " +
                        "ORDER BY ds.directing_staff_id";

            case "group_of_film_studios":
                // Для групп студий показываем названия фильмов и студий
                return "SELECT g.group_of_film_studios_id, " +
                        "f.title AS film_title, " +
                        "s.name AS studio_name, " +
                        "s.country AS studio_country " +
                        "FROM group_of_film_studios g " +
                        "JOIN film f ON g.film_id = f.film_id " +
                        "JOIN studio s ON g.studio_id = s.studio_id " +
                        "ORDER BY g.group_of_film_studios_id";

            case "rent":
                // Для прокатов показываем имена клиентов и названия фильмов
                return "SELECT r.rent_id, " +
                        "f.title AS film_title, " +
                        "CONCAT(c.customer_name, ' ', c.customer_middlename, ' ', c.customer_lastname) AS customer_name, " +
                        "r.date_of_issue, " +
                        "r.return_date " +
                        "FROM rent r " +
                        "JOIN film f ON r.film_id = f.film_id " +
                        "JOIN customer c ON r.customer_id = c.customer_id " +
                        "ORDER BY r.rent_id";

            case "actor":
                // Для актеров показываем полное ФИО в одной колонке
                return "SELECT actor_id, " +
                        "CONCAT(actor_name, ' ', actor_middlename, ' ', actor_lastname) AS полное_имя " +
                        "FROM actor ORDER BY actor_id";

            case "director":
                // Для режиссеров показываем полное ФИО в одной колонке
                return "SELECT director_id, " +
                        "CONCAT(director_name, ' ', director_middlename, ' ', director_lastname) AS полное_имя " +
                        "FROM director ORDER BY director_id";

            case "customer":
                // Для клиентов показываем полное ФИО в одной колонке
                return "SELECT customer_id, " +
                        "CONCAT(customer_name, ' ', customer_middlename, ' ', customer_lastname) AS полное_имя, " +
                        "passport_series_and_number AS паспорт, " +
                        "address AS адрес, " +
                        "phone_number AS телефон " +
                        "FROM customer ORDER BY customer_id";

            default:
                // Для остальных таблиц просто SELECT *
                return "SELECT * FROM " + tableName;
        }
    }
}