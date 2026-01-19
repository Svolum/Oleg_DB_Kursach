package com.filmrental.controller;

import com.filmrental.model.database.DatabaseManager;
import java.sql.*;

public class AuthController {

    // Метод возвращает роль пользователя: "admin" или "manager"
    public String authenticate(String login, String password) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            String sql = "SELECT * FROM admin WHERE login = ? AND password = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, login);
            stmt.setString(2, password);
            rs = stmt.executeQuery();

            if (rs.next()) {
                // Определяем роль по логину
                String userLogin = rs.getString("login");
                if ("admin".equals(userLogin)) {
                    return "admin";
                } else if ("manager".equals(userLogin)) {
                    return "manager";
                } else {
                    // Если логин не admin и не manager, по умолчанию manager
                    return "manager";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "error";
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return null; // Не авторизован
    }

    // Метод для проверки доступности логина (можно использовать при добавлении новых пользователей)
    public boolean isLoginAvailable(String login) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getInstance().getConnection();
            String sql = "SELECT COUNT(*) FROM admin WHERE login = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, login);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) == 0; // Логин свободен если count = 0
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
        return false;
    }
}