package com.filmrental.controller;

import com.filmrental.model.database.DatabaseManager;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import java.sql.*;

public class CRUDController {

    // Получить все записи таблицы
    public DefaultTableModel getAllRecords(String tableName) {
        String query = getSelectQuery(tableName);
        return executeQuery(query);
    }

    // Добавить запись
    public boolean addRecord(String tableName, Object[] values) {
        return addRecordSafe(tableName, values);
    }

    // Обновить запись
    public boolean updateRecord(String tableName, Object[] values, String idColumn, Object idValue) {
        return updateRecordSafe(tableName, values, idColumn, idValue);
    }

    // Удалить запись


    // Получить одну запись по ID
    public Object[] getRecordById(String tableName, String idColumn, Object idValue) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            String query = "SELECT * FROM " + getTableNameWithQuotes(tableName) +
                    " WHERE " + idColumn + " = ?";

            stmt = conn.prepareStatement(query);

            // Устанавливаем параметр в зависимости от типа
            if (idValue instanceof Integer) {
                stmt.setInt(1, (Integer) idValue);
            } else if (idValue instanceof Long) {
                stmt.setLong(1, (Long) idValue);
            } else if (idValue instanceof String) {
                stmt.setString(1, (String) idValue);
            } else {
                stmt.setObject(1, idValue);
            }

            rs = stmt.executeQuery();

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
            System.err.println("Ошибка при получении записи из таблицы " + tableName +
                    " по ID " + idValue + ": " + e.getMessage());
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
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            StringBuilder query = new StringBuilder("SELECT " + idColumn);

            for (String col : displayColumns) {
                query.append(", ").append(col);
            }
            query.append(" FROM ").append(getTableNameWithQuotes(tableName)).append(" ORDER BY 1");

            stmt = conn.prepareStatement(query.toString());
            rs = stmt.executeQuery();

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

            case "studio":
                return "SELECT studio_id, name AS название, country AS страна FROM studio ORDER BY name";

            default:
                return "SELECT * FROM " + getTableNameWithQuotes(tableName) + " ORDER BY 1";
        }
    }

    // Метод для получения имени таблицы с кавычками (для зарезервированных слов)
    private String getTableNameWithQuotes(String tableName) {
        if (tableName.equalsIgnoreCase("cast")) {
            return "\"cast\"";
        }
        return tableName;
    }

    // Безопасный метод для добавления записи (использует PreparedStatement)
    private boolean addRecordSafe(String tableName, Object[] values) {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();

            // Получаем информацию о колонках
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, tableName, null);

            List<String> columnNames = new ArrayList<>();
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                // Пропускаем auto-increment колонки
                String isAutoincrement = columns.getString("IS_AUTOINCREMENT");
                if (!"YES".equals(isAutoincrement) &&
                        !columnName.toLowerCase().equals(tableName.toLowerCase() + "_id")) {
                    columnNames.add(columnName);
                }
            }
            columns.close();

            // Проверяем количество значений
            if (values.length != columnNames.size()) {
                System.err.println("Ошибка: количество значений (" + values.length +
                        ") не совпадает с количеством колонок (" + columnNames.size() +
                        ") для таблицы " + tableName);
                return false;
            }

            // Строим запрос с параметрами
            StringBuilder query = new StringBuilder("INSERT INTO " + getTableNameWithQuotes(tableName) + " (");
            StringBuilder placeholders = new StringBuilder(") VALUES (");

            for (int i = 0; i < columnNames.size(); i++) {
                if (i > 0) {
                    query.append(", ");
                    placeholders.append(", ");
                }
                query.append(columnNames.get(i));
                placeholders.append("?");
            }

            query.append(placeholders).append(")");

            System.out.println("SQL запрос: " + query.toString());

            stmt = conn.prepareStatement(query.toString());

            // Устанавливаем значения
            for (int i = 0; i < values.length; i++) {
                stmt.setObject(i + 1, values[i]);
            }

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Ошибка при добавлении записи в таблицу " + tableName +
                    ": " + e.getMessage());
            return false;
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Безопасный метод для обновления записи
    private boolean updateRecordSafe(String tableName, Object[] values, String idColumn, Object idValue) {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();

            // Получаем информацию о колонках (исключая ID колонку)
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, tableName, null);

            List<String> columnNames = new ArrayList<>();
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                // Пропускаем ID колонку
                if (!columnName.equalsIgnoreCase(idColumn) &&
                        !columnName.toLowerCase().equals(tableName.toLowerCase() + "_id")) {
                    columnNames.add(columnName);
                }
            }
            columns.close();

            // Проверяем количество значений
            if (values.length != columnNames.size()) {
                System.err.println("Ошибка: количество значений (" + values.length +
                        ") не совпадает с количеством колонок (" + columnNames.size() +
                        ") для таблицы " + tableName);
                return false;
            }

            // Строим запрос с параметрами
            StringBuilder query = new StringBuilder("UPDATE " + getTableNameWithQuotes(tableName) + " SET ");

            for (int i = 0; i < columnNames.size(); i++) {
                if (i > 0) query.append(", ");
                query.append(columnNames.get(i)).append(" = ?");
            }

            query.append(" WHERE ").append(idColumn).append(" = ?");

            System.out.println("SQL запрос: " + query.toString());

            stmt = conn.prepareStatement(query.toString());

            // Устанавливаем значения
            for (int i = 0; i < values.length; i++) {
                stmt.setObject(i + 1, values[i]);
            }

            // Устанавливаем ID значение
            stmt.setObject(values.length + 1, idValue);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Ошибка при обновлении записи в таблице " + tableName +
                    ": " + e.getMessage());
            return false;
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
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


    // ... остальные методы остаются без изменений ...

    // Безопасный метод для удаления записи
    public String deleteRecord(String tableName, String idColumn, Object idValue) {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            String query = "DELETE FROM " + getTableNameWithQuotes(tableName) +
                    " WHERE " + idColumn + " = ?";

            stmt = conn.prepareStatement(query);

            // Устанавливаем параметр в зависимости от типа
            if (idValue instanceof Integer) {
                stmt.setInt(1, (Integer) idValue);
            } else if (idValue instanceof Long) {
                stmt.setLong(1, (Long) idValue);
            } else if (idValue instanceof String) {
                stmt.setString(1, (String) idValue);
            } else {
                stmt.setObject(1, idValue);
            }

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                return "SUCCESS";
            } else {
                return "NOT_FOUND";
            }

        } catch (SQLException e) {
            // Анализируем ошибку
            return analyzeDeleteError(e, tableName);
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Анализ ошибок удаления
    private String analyzeDeleteError(SQLException e, String tableName) {
        String errorMessage = e.getMessage();

        // Проверяем, есть ли связанные записи (RESTRICT constraint)
        if (errorMessage.contains("violates foreign key constraint") &&
                errorMessage.contains("on table")) {

            // Извлекаем информацию о связанной таблице
            String relatedTable = extractRelatedTable(errorMessage);

            // Формируем понятное сообщение в зависимости от таблицы
            return getRestrictErrorMessage(tableName, relatedTable);
        }

        // Для других ошибок возвращаем общее сообщение
        return "DATABASE_ERROR: " + e.getMessage();
    }

    // Извлечение имени связанной таблицы из сообщения об ошибке
    private String extractRelatedTable(String errorMessage) {
        // Пример ошибки: "violates foreign key constraint "cast_film_id_fkey" on table "cast""
        try {
            // Ищем "on table"
            int startIndex = errorMessage.indexOf("on table \"") + 10;
            int endIndex = errorMessage.indexOf("\"", startIndex);
            if (startIndex > 10 && endIndex > startIndex) {
                return errorMessage.substring(startIndex, endIndex);
            }
        } catch (Exception e) {
            // Если не удалось извлечь, возвращаем общее сообщение
        }
        return "related table";
    }

    // Формирование понятных сообщений об ошибках RESTRICT
    private String getRestrictErrorMessage(String tableName, String relatedTable) {
        String russianTableName = getRussianTableName(tableName);
        String russianRelatedTable = getRussianTableName(relatedTable);

        switch (tableName) {
            case "film":
                return String.format(
                        "RESTRICT_FILM: Невозможно удалить фильм, так как он связан с таблицей \"%s\". " +
                                "Сначала удалите связанные записи.",
                        russianRelatedTable
                );

            case "customer":
                return String.format(
                        "RESTRICT_CUSTOMER: Невозможно удалить клиента, так как он связан с таблицей \"%s\". " +
                                "Сначала удалите связанные записи.",
                        russianRelatedTable
                );

            case "actor":
                return String.format(
                        "RESTRICT_ACTOR: Невозможно удалить актера, так как он связан с таблицей \"%s\". " +
                                "Сначала удалите связанные записи.",
                        russianRelatedTable
                );

            case "director":
                return String.format(
                        "RESTRICT_DIRECTOR: Невозможно удалить режиссера, так как он связан с таблицей \"%s\". " +
                                "Сначала удалите связанные записи.",
                        russianRelatedTable
                );

            case "studio":
                return String.format(
                        "RESTRICT_STUDIO: Невозможно удалить студию, так как она связана с таблицей \"%s\". " +
                                "Сначала удалите связанные записи.",
                        russianRelatedTable
                );

            default:
                return String.format(
                        "RESTRICT: Невозможно удалить запись из таблицы \"%s\", " +
                                "так как она связана с таблицей \"%s\". " +
                                "Сначала удалите связанные записи.",
                        russianTableName, russianRelatedTable
                );
        }
    }

    // Метод для получения русских названий таблиц
    public String getRussianTableName(String englishName) {
        switch (englishName) {
            case "film": return "Фильмы";
            case "customer": return "Клиенты";
            case "rent": return "Прокаты";
            case "actor": return "Актеры";
            case "cast": return "Актёрские составы";
            case "director": return "Режиссеры";
            case "directing_staff": return "Режиссёрские составы";
            case "group_of_film_studios": return "Группы студий";
            case "studio": return "Студии";
            default: return englishName;
        }
    }

    // Метод для проверки существования связанных записей перед удалением
    public boolean hasRelatedRecords(String tableName, String idColumn, Object idValue) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();

            // Определяем какие таблицы ссылаются на удаляемую запись
            String[] relatedTables = getRelatedTables(tableName);

            for (String relatedTable : relatedTables) {
                String foreignKeyColumn = getForeignKeyColumn(tableName, relatedTable);
                if (foreignKeyColumn != null) {
                    String query = String.format(
                            "SELECT COUNT(*) FROM %s WHERE %s = ?",
                            getTableNameWithQuotes(relatedTable),
                            foreignKeyColumn
                    );

                    stmt = conn.prepareStatement(query);
                    if (idValue instanceof Integer) {
                        stmt.setInt(1, (Integer) idValue);
                    } else if (idValue instanceof Long) {
                        stmt.setLong(1, (Long) idValue);
                    } else if (idValue instanceof String) {
                        stmt.setString(1, (String) idValue);
                    } else {
                        stmt.setObject(1, idValue);
                    }

                    rs = stmt.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true; // Найдены связанные записи
                    }

                    rs.close();
                    stmt.close();
                }
            }

            return false;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Получение списка таблиц, которые ссылаются на данную таблицу
    private String[] getRelatedTables(String tableName) {
        switch (tableName) {
            case "film":
                return new String[]{"cast", "directing_staff", "rent", "group_of_film_studios"};
            case "customer":
                return new String[]{"rent"};
            case "actor":
                return new String[]{"cast"};
            case "director":
                return new String[]{"directing_staff"};
            case "studio":
                return new String[]{"group_of_film_studios"};
            default:
                return new String[]{};
        }
    }

    // Получение имени foreign key колонки
    private String getForeignKeyColumn(String mainTable, String relatedTable) {
        switch (mainTable) {
            case "film":
                switch (relatedTable) {
                    case "cast": return "film_id";
                    case "directing_staff": return "film_id";
                    case "rent": return "film_id";
                    case "group_of_film_studios": return "film_id";
                }
                break;
            case "customer":
                if ("rent".equals(relatedTable)) return "customer_id";
                break;
            case "actor":
                if ("cast".equals(relatedTable)) return "actor_id";
                break;
            case "director":
                if ("directing_staff".equals(relatedTable)) return "director_id";
                break;
            case "studio":
                if ("group_of_film_studios".equals(relatedTable)) return "studio_id";
                break;
        }
        return null;
    }

    // Метод для получения списка связанных записей
    public List<String> getRelatedRecordsInfo(String tableName, String idColumn, Object idValue) {
        List<String> relatedInfo = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            String[] relatedTables = getRelatedTables(tableName);

            for (String relatedTable : relatedTables) {
                String foreignKeyColumn = getForeignKeyColumn(tableName, relatedTable);
                if (foreignKeyColumn != null) {
                    String query = getRelatedRecordsQuery(tableName, relatedTable, foreignKeyColumn);

                    stmt = conn.prepareStatement(query);
                    if (idValue instanceof Integer) {
                        stmt.setInt(1, (Integer) idValue);
                    } else if (idValue instanceof Long) {
                        stmt.setLong(1, (Long) idValue);
                    } else if (idValue instanceof String) {
                        stmt.setString(1, (String) idValue);
                    } else {
                        stmt.setObject(1, idValue);
                    }

                    rs = stmt.executeQuery();

                    int count = 0;
                    while (rs.next()) {
                        count++;
                        if (count <= 5) { // Показываем только первые 5 записей
                            String info = formatRelatedRecord(relatedTable, rs);
                            relatedInfo.add(info);
                        }
                    }

                    if (count > 0) {
                        relatedInfo.add(0, String.format(
                                "Найдено в таблице \"%s\": %d записей",
                                getRussianTableName(relatedTable), count
                        ));
                        if (count > 5) {
                            relatedInfo.add("... и ещё " + (count - 5) + " записей");
                        }
                        relatedInfo.add(""); // Пустая строка для разделения
                    }

                    rs.close();
                    stmt.close();
                }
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

        return relatedInfo;
    }

    private String getRelatedRecordsQuery(String mainTable, String relatedTable, String foreignKeyColumn) {
        switch (relatedTable) {
            case "cast":
                return "SELECT c.cast_id, f.title AS film_title, " +
                        "CONCAT(a.actor_name, ' ', a.actor_lastname) AS actor_name " +
                        "FROM cast c " +
                        "JOIN film f ON c.film_id = f.film_id " +
                        "JOIN actor a ON c.actor_id = a.actor_id " +
                        "WHERE c." + foreignKeyColumn + " = ? " +
                        "ORDER BY c.cast_id LIMIT 6";

            case "directing_staff":
                return "SELECT ds.directing_staff_id, f.title AS film_title, " +
                        "CONCAT(d.director_name, ' ', d.director_lastname) AS director_name " +
                        "FROM directing_staff ds " +
                        "JOIN film f ON ds.film_id = f.film_id " +
                        "JOIN director d ON ds.director_id = d.director_id " +
                        "WHERE ds." + foreignKeyColumn + " = ? " +
                        "ORDER BY ds.directing_staff_id LIMIT 6";

            case "rent":
                return "SELECT r.rent_id, f.title AS film_title, " +
                        "CONCAT(c.customer_name, ' ', c.customer_lastname) AS customer_name, " +
                        "r.date_of_issue, r.return_date " +
                        "FROM rent r " +
                        "JOIN film f ON r.film_id = f.film_id " +
                        "JOIN customer c ON r.customer_id = c.customer_id " +
                        "WHERE r." + foreignKeyColumn + " = ? " +
                        "ORDER BY r.rent_id LIMIT 6";

            case "group_of_film_studios":
                return "SELECT g.group_of_film_studios_id, f.title AS film_title, " +
                        "s.name AS studio_name " +
                        "FROM group_of_film_studios g " +
                        "JOIN film f ON g.film_id = f.film_id " +
                        "JOIN studio s ON g.studio_id = s.studio_id " +
                        "WHERE g." + foreignKeyColumn + " = ? " +
                        "ORDER BY g.group_of_film_studios_id LIMIT 6";

            default:
                return "SELECT * FROM " + getTableNameWithQuotes(relatedTable) +
                        " WHERE " + foreignKeyColumn + " = ? LIMIT 6";
        }
    }

    private String formatRelatedRecord(String tableName, ResultSet rs) throws SQLException {
        switch (tableName) {
            case "cast":
                return String.format("  • ID: %d, Фильм: %s, Актер: %s",
                        rs.getInt("cast_id"), rs.getString("film_title"), rs.getString("actor_name"));

            case "directing_staff":
                return String.format("  • ID: %d, Фильм: %s, Режиссер: %s",
                        rs.getInt("directing_staff_id"), rs.getString("film_title"), rs.getString("director_name"));

            case "rent":
                return String.format("  • ID: %d, Фильм: %s, Клиент: %s, Выдан: %s",
                        rs.getInt("rent_id"), rs.getString("film_title"),
                        rs.getString("customer_name"), rs.getDate("date_of_issue"));

            case "group_of_film_studios":
                return String.format("  • ID: %d, Фильм: %s, Студия: %s",
                        rs.getInt("group_of_film_studios_id"), rs.getString("film_title"), rs.getString("studio_name"));

            default:
                return "  • Связанная запись";
        }
    }
}