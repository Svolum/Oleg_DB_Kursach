package com.filmrental.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenuView extends JFrame {
    private String userRole;
    private String username;

    public MainMenuView(String userRole, String username) {
        this.userRole = userRole;
        this.username = username;
        initializeUI();
    }

    private void initializeUI() {
        String title = "Главное меню - Прокат фильмов";
        if ("admin".equals(userRole)) {
            title += " (Администратор)";
        } else {
            title += " (Менеджер)";
        }

        setTitle(title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Верхняя панель с информацией о пользователе
        JPanel topPanel = new JPanel(new BorderLayout());

        // Заголовок
        JLabel titleLabel = new JLabel("Система управления прокатом фильмов", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 100, 200));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        // Информация о пользователе
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        String roleText = "admin".equals(userRole) ? "Администратор" : "Менеджер";
        JLabel userLabel = new JLabel("Пользователь: " + username + " (" + roleText + ")");
        userLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        userLabel.setForeground(Color.DARK_GRAY);
        userInfoPanel.add(userLabel);

        // Кнопка выхода
        JButton logoutButton = new JButton("Выйти");
        logoutButton.setFont(new Font("Arial", Font.PLAIN, 11));
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Вы уверены, что хотите выйти?",
                    "Подтверждение выхода",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginView().setVisible(true);
            }
        });
        userInfoPanel.add(logoutButton);

        topPanel.add(userInfoPanel, BorderLayout.SOUTH);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Центральная панель с кнопками
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));

        if ("admin".equals(userRole)) {
            // Панель для админа - таблицы и отчеты

            // Панель таблиц
            JPanel tablesPanel = createSectionPanel("Управление таблицами",
                    new String[]{
                            "Фильмы",
                            "Клиенты",
                            "Прокаты",
                            "Актеры",
                            "Актёрские составы",
                            "Режиссеры",
                            "Режиссёрские составы",
                            "Группы студий",
                            "Студии"
                    },
                    new Color(70, 130, 180), // SteelBlue
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            String tableName = e.getActionCommand();
                            openTableView(tableName);
                        }
                    });

            // Панель отчетов
            JPanel reportsPanel = createSectionPanel("Выходные отчеты",
                    new String[]{
                            "Список фильмов по жанрам",
                            "Фильмы режиссера",
                            "Фильмы на руках",
                            "Клиенты с просрочкой >10 дней"
                    },
                    new Color(60, 179, 113), // MediumSeaGreen
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            String reportName = e.getActionCommand();
                            openReportView(reportName);
                        }
                    });

            centerPanel.add(tablesPanel);
            centerPanel.add(reportsPanel);

        } else {
            // Панель для менеджера - только отчеты
            JPanel reportsPanel = createSectionPanel("Выходные отчеты",
                    new String[]{
                            "Список фильмов по жанрам",
                            "Фильмы режиссера",
                            "Фильмы на руках",
                            "Клиенты с просрочкой >10 дней"
                    },
                    new Color(60, 179, 113), // MediumSeaGreen
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            String reportName = e.getActionCommand();
                            openReportView(reportName);
                        }
                    });

            centerPanel.add(reportsPanel);

            // Добавляем сообщение для менеджера
            JPanel messagePanel = new JPanel(new BorderLayout());
            JLabel messageLabel = new JLabel(
                    "<html><div style='text-align: center; padding: 20px;'>" +
                            "<h3>Доступ ограничен</h3>" +
                            "<p>Вам доступен только просмотр отчетов.<br>" +
                            "Для управления данными обратитесь к администратору.</p>" +
                            "</div></html>",
                    SwingConstants.CENTER
            );
            messageLabel.setForeground(new Color(128, 0, 0));
            messagePanel.add(messageLabel, BorderLayout.CENTER);
            centerPanel.add(messagePanel);
        }

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Нижняя панель с информацией о системе
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JLabel infoLabel = new JLabel(
                "Система проката фильмов v1.0 | " +
                        (isAdmin() ? "Полный доступ" : "Ограниченный доступ"),
                SwingConstants.CENTER
        );
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        infoLabel.setForeground(Color.GRAY);
        bottomPanel.add(infoLabel, BorderLayout.CENTER);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createSectionPanel(String title, String[] buttonLabels, Color titleColor, ActionListener listener) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Заголовок секции
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(titleColor);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Панель с кнопками
        JPanel buttonsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        for (String label : buttonLabels) {
            JButton button = new JButton(label);
            button.setFont(new Font("Arial", Font.PLAIN, 12));
            button.setBackground(new Color(240, 240, 240));
            button.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
            button.setFocusPainted(false);
            button.addActionListener(listener);
            buttonsPanel.add(button);
        }

        panel.add(buttonsPanel, BorderLayout.CENTER);

        // Рамка вокруг панели
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        return panel;
    }

    private void openTableView(String tableName) {
        String tableDbName = getTableDbName(tableName);
        if (tableDbName != null) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    switch (tableDbName) {
                        case "film":
                            new FilmCRUDView().setVisible(true);
                            break;
                        case "customer":
                            new CustomerCRUDView().setVisible(true);
                            break;
                        case "rent":
                            new RentCRUDView().setVisible(true);
                            break;
                        case "actor":
                            new ActorCRUDView().setVisible(true);
                            break;
                        case "cast":
                            new CastCRUDView().setVisible(true);
                            break;
                        case "director":
                            new DirectorCRUDView().setVisible(true);
                            break;
                        case "directing_staff":
                            new DirectingStaffCRUDView().setVisible(true);
                            break;
                        case "group_of_film_studios":
                            new GroupOfFilmStudiosCRUDView().setVisible(true);
                            break;
                        case "studio":
                            new StudioCRUDView().setVisible(true);
                            break;
                        default:
                            new CRUDView(tableDbName).setVisible(true);
                            break;
                    }
                }
            });
        }
    }

    private void openReportView(String reportName) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new ReportView(reportName).setVisible(true);
            }
        });
    }

    private String getTableDbName(String russianName) {
        switch (russianName) {
            case "Фильмы": return "film";
            case "Клиенты": return "customer";
            case "Прокаты": return "rent";
            case "Актеры": return "actor";
            case "Актёрские составы": return "cast";
            case "Режиссеры": return "director";
            case "Режиссёрские составы": return "directing_staff";
            case "Группы студий": return "group_of_film_studios";
            case "Студии": return "studio";
            default: return null;
        }
    }

    private boolean isAdmin() {
        return "admin".equals(userRole);
    }
}