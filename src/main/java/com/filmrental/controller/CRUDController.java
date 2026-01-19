package com.filmrental.controller;

import com.filmrental.model.database.DatabaseManager;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CRUDController {

    // Получить все записи таблицы
    public DefaultTableModel getAllRecords(String tableName) {
        String query = getSelectQuery(tableName);
        return executeQuery(query);
    }

    // Добавить запись
    public boolean addRecord(String tableName, Object[] values) {
        String query = getInsertQuery(tableName, values);
        return executeUpdate(query) > 0;
    }

    // Обновить запись
    public boolean updateRecord(String tableName, Object[] values, String idColumn, Object idValue) {
        String query = getUpdateQuery(tableName, values, idColumn, idValue);
        return executeUpdate(query) > 0;
    }

    // Удалить запись
    public boolean deleteRecord(String tableName, String idColumn, Object idValue) {
        String query = getDeleteQuery(tableName, idColumn, idValue);
        return executeUpdate(query) > 0;
    }

    // Получить одну запись по ID
    public Object[] getRecordById(String tableName, String idColumn, Object idValue) {
        String query = "SELECT * FROM " + getTableNameWithQuotes(tableName) +
                " WHERE " + idColumn + " = " + formatValue(idValue);

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(query);

            if (rs.next()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                Object[] row = new Object[columnCount];

                for (int i = 1; i <= columnCount; i++) {
                    row[i-1] = rs.getObject(i);
                }
                return row;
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
        return null;
    }

    // Получить список значений для выпадающих списков
    public List<Object[]> getLookupValues(String tableName, String idColumn, String... displayColumns) {
        List<Object[]> result = new ArrayList<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            StringBuilder query = new StringBuilder("SELECT " + idColumn);

            for (String col : displayColumns) {
                query.append(", ").append(col);
            }
            query.append(" FROM ").append(getTableNameWithQuotes(tableName)).append(" ORDER BY 1");

            stmt = conn.createStatement();
            rs = stmt.executeQuery(query.toString());

            while (rs.next()) {
                Object[] row = new Object[1 + displayColumns.length];
                row[0] = rs.getObject(1); // ID

                for (int i = 0; i < displayColumns.length; i++) {
                    row[i+1] = rs.getObject(i+2);
                }
                result.add(row);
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
        return result;
    }

    // ========== Вспомогательные методы ==========

    private String getSelectQuery(String tableName) {
        switch (tableName) {
            case "cast":
                return "SELECT c.cast_id, " +
                        "f.title AS film_title, " +
                        "CONCAT(a.actor_name, ' ', a.actor_middlename, ' ', a.actor_lastname) AS actor_name, " +
                        "CASE WHEN c.main_role THEN 'Да' ELSE 'Нет' END AS главная_роль " +
                        "FROM \"cast\" c " +
                        "JOIN film f ON c.film_id = f.film_id " +
                        "JOIN actor a ON c.actor_id = a.actor_id " +
                        "ORDER BY c.cast_id";

            case "directing_staff":
                return "SELECT ds.directing_staff_id, " +
                        "f.title AS film_title, " +
                        "CONCAT(d.director_name, ' ', d.director_middlename, ' ', d.director_lastname) AS director_name " +
                        "FROM directing_staff ds " +
                        "JOIN film f ON ds.film_id = f.film_id " +
                        "JOIN director d ON ds.director_id = d.director_id " +
                        "ORDER BY ds.directing_staff_id";

            case "group_of_film_studios":
                return "SELECT g.group_of_film_studios_id, " +
                        "f.title AS film_title, " +
                        "s.name AS studio_name, " +
                        "s.country AS studio_country " +
                        "FROM group_of_film_studios g " +
                        "JOIN film f ON g.film_id = f.film_id " +
                        "JOIN studio s ON g.studio_id = s.studio_id " +
                        "ORDER BY g.group_of_film_studios_id";

            case "rent":
                return "SELECT r.rent_id, " +
                        "f.title AS film_title, " +
                        "CONCAT(c.customer_name, ' ', c.customer_middlename, ' ', c.customer_lastname) AS customer_name, " +
                        "r.date_of_issue, " +
                        "r.return_date " +
                        "FROM rent r " +
                        "JOIN film f ON r.film_id = f.film_id " +
                        "JOIN customer c ON r.customer_id = c.customer_id " +
                        "ORDER BY r.rent_id";

            default:
                return "SELECT * FROM " + getTableNameWithQuotes(tableName) + " ORDER BY 1";
        }
    }

    private String getInsertQuery(String tableName, Object[] values) {
        StringBuilder query = new StringBuilder("INSERT INTO " + getTableNameWithQuotes(tableName) + " (");
        StringBuilder placeholders = new StringBuilder(") VALUES (");

        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, tableName, null);

            List<String> columnNames = new ArrayList<>();
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                if (!columnName.toLowerCase().contains("id") ||
                        columnName.toLowerCase().equals(tableName.toLowerCase() + "_id")) {
                    columnNames.add(columnName);
                }
            }
            columns.close();

            for (int i = 0; i < columnNames.size(); i++) {
                if (i > 0) {
                    query.append(", ");
                    placeholders.append(", ");
                }
                query.append(columnNames.get(i));
                placeholders.append(formatValue(values[i]));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return query.toString() + placeholders.toString() + ")";
    }

    private String getUpdateQuery(String tableName, Object[] values, String idColumn, Object idValue) {
        StringBuilder query = new StringBuilder("UPDATE " + getTableNameWithQuotes(tableName) + " SET ");

        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, tableName, null);

            List<String> columnNames = new ArrayList<>();
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                if (!columnName.toLowerCase().contains("id") ||
                        columnName.toLowerCase().equals(tableName.toLowerCase() + "_id")) {
                    columnNames.add(columnName);
                }
            }
            columns.close();

            for (int i = 0; i < columnNames.size(); i++) {
                if (i > 0) query.append(", ");
                query.append(columnNames.get(i)).append(" = ").append(formatValue(values[i]));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        query.append(" WHERE ").append(idColumn).append(" = ").append(formatValue(idValue));
        return query.toString();
    }

    private String getDeleteQuery(String tableName, String idColumn, Object idValue) {
        return "DELETE FROM " + getTableNameWithQuotes(tableName) +
                " WHERE " + idColumn + " = " + formatValue(idValue);
    }

    private String getTableNameWithQuotes(String tableName) {
        if (tableName.equals("cast")) {
            return "\"cast\"";
        }
        return tableName;
    }

    private String formatValue(Object value) {
        if (value == null) {
            return "NULL";
        } else if (value instanceof String) {
            return "'" + value.toString().replace("'", "''") + "'";
        } else if (value instanceof Boolean) {
            return ((Boolean) value) ? "TRUE" : "FALSE";
        } else if (value instanceof java.util.Date) {
            return "'" + new java.sql.Date(((java.util.Date) value).getTime()) + "'";
        } else {
            return value.toString();
        }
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

            int columnCount = metaData.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(metaData.getColumnName(i));
            }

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

    private int executeUpdate(String query) {
        Connection conn = null;
        Statement stmt = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            stmt = conn.createStatement();
            return stmt.executeUpdate(query);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}