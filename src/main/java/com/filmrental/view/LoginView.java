package com.filmrental.view;

import com.filmrental.controller.AuthController;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginView extends JFrame {
    private JTextField loginField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private AuthController authController;

    public LoginView() {
        authController = new AuthController();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Вход в систему - Прокат фильмов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Панель заголовка
        JLabel titleLabel = new JLabel("Авторизация в системе", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 100, 200));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Панель с полями ввода
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Логин
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel loginLabel = new JLabel("Логин:");
        loginLabel.setFont(new Font("Arial", Font.BOLD, 12));
        inputPanel.add(loginLabel, gbc);

        gbc.gridx = 1;
        loginField = new JTextField(20);
        loginField.setFont(new Font("Arial", Font.PLAIN, 12));
        inputPanel.add(loginField, gbc);

        // Пароль
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel passwordLabel = new JLabel("Пароль:");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 12));
        inputPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 12));
        inputPanel.add(passwordField, gbc);

        // Подсказка с логинами
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel hintLabel = new JLabel(
                "<html><div style='text-align: center;'>" +
                        "Доступные логины:<br>" +
                        "<b>admin</b> - полный доступ<br>" +
                        "<b>manager</b> - только просмотр отчетов" +
                        "</div></html>",
                SwingConstants.CENTER
        );
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        hintLabel.setForeground(Color.GRAY);
        inputPanel.add(hintLabel, gbc);

        mainPanel.add(inputPanel, BorderLayout.CENTER);

        // Панель с кнопкой
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginButton = new JButton("Войти");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(0, 150, 0));
        loginButton.setForeground(Color.WHITE);
        loginButton.setPreferredSize(new Dimension(100, 35));

        // Обработчик нажатия кнопки
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                attemptLogin();
            }
        });

        // Обработчик нажатия Enter в полях
        ActionListener enterListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                attemptLogin();
            }
        };

        loginField.addActionListener(enterListener);
        passwordField.addActionListener(enterListener);

        buttonPanel.add(loginButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Фокус на поле логина при открытии
        SwingUtilities.invokeLater(() -> loginField.requestFocus());
    }

    private void attemptLogin() {
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // Сброс красной подсветки
        loginField.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        passwordField.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        if (login.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все поля",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);

            if (login.isEmpty()) {
                loginField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                loginField.requestFocus();
            }
            if (password.isEmpty()) {
                passwordField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                passwordField.requestFocus();
            }
            return;
        }

        String role = authController.authenticate(login, password);

        if (role != null) {
            // Успешная авторизация
            logLoginAttempt(login, true);

            dispose(); // Закрываем окно входа

            // Открываем главное меню
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new MainMenuView(role, login).setVisible(true);
                }
            });
        } else {
            // Ошибка авторизации
            logLoginAttempt(login, false);

            JOptionPane.showMessageDialog(this,
                    "Неверный логин или пароль",
                    "Ошибка авторизации",
                    JOptionPane.ERROR_MESSAGE);

            // Красная подсветка полей
            loginField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
            passwordField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));

            // Очистка поля пароля
            passwordField.setText("");
            loginField.requestFocus();
            loginField.selectAll();
        }
    }

    private void logLoginAttempt(String login, boolean success) {
        String status = success ? "УСПЕШНО" : "НЕУДАЧНО";
        System.out.println("Попытка входа: " + login + " - " + status + " - " +
                new java.util.Date());
    }

    public static void main(String[] args) {
        // Запуск приложения
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginView loginView = new LoginView();
                loginView.setVisible(true);
            }
        });
    }
}