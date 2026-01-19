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
        setLocationRelativeTo(null); // Центрируем окно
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
        inputPanel.add(new JLabel("Логин:"), gbc);

        gbc.gridx = 1;
        loginField = new JTextField(20);
        inputPanel.add(loginField, gbc);

        // Пароль
        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(new JLabel("Пароль:"), gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        inputPanel.add(passwordField, gbc);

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
            }
            if (password.isEmpty()) {
                passwordField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
            }
            return;
        }

        String role = authController.authenticate(login, password);

        if (role != null) {
            // Успешная авторизация
            dispose(); // Закрываем окно входа

            // Открываем главное меню
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new MainMenuView(role).setVisible(true);
                }
            });
        } else {
            // Ошибка авторизации
            JOptionPane.showMessageDialog(this,
                    "Неверный логин или пароль",
                    "Ошибка авторизации",
                    JOptionPane.ERROR_MESSAGE);

            // Красная подсветка полей
            loginField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
            passwordField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));

            // Очистка полей
            passwordField.setText("");
            loginField.requestFocus();
        }
    }

    public static void main(String[] args) {
        // Запуск приложения
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginView().setVisible(true);
            }
        });
    }
}