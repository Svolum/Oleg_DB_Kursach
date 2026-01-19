package com.filmrental.controller;

import com.filmrental.model.database.DatabaseManager;
import java.sql.*;

public class AuthController {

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
                return "admin"; // Все пользователи получают роль admin
                // Позже можно добавить проверку роли, если в таблице есть поле role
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
}