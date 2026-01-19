package com.filmrental;

import com.filmrental.view.LoginView;
import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        // Устанавливаем Look and Feel системы
        LoginView loginView = new LoginView();
        loginView.setVisible(true);
//        try {
//            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        // Запускаем окно входа
//        SwingUtilities.invokeLater(new Runnable() {
//            @Override
//            public void run() {
//                LoginView loginView = new LoginView();
//                loginView.setVisible(true);
//            }
//        });
    }
}