package com.filmrental.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenuView extends JFrame {
    private String userRole;

    public MainMenuView(String userRole) {
        this.userRole = userRole;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Главное меню - Прокат фильмов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Заголовок
        JLabel titleLabel = new JLabel("Система управления прокатом фильмов", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 100, 200));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Центральная панель с кнопками
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));

        if ("admin".equals(userRole)) {
            // Панель для админа - таблицы и отчеты

            // Панель таблиц
            // В методе initializeUI() в секции для admin:
            JPanel tablesPanel = createSectionPanel("Таблицы Базы Данных",
                    new String[]{
                            "Фильмы",
                            "Клиенты",
                            "Прокаты",
                            "Актеры",
                            "Актёрские составы",
                            "Режиссеры",
                            "Режиссёрские составы",
                            "Группы студий",
                            "Студии"  // Добавил студии
                    },
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            String tableName = e.getActionCommand();
                            openTableView(tableName);
                        }
                    });

            // Панель отчетов
            JPanel reportsPanel = createSectionPanel("Выходные Отчеты",
                    new String[]{
                            "Список фильмов по жанрам",
                            "Фильмы режиссера",
                            "Фильмы на руках",
                            "Клиенты с просрочкой >10 дней"
                    },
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
            JPanel reportsPanel = createSectionPanel("Выходные Отчеты",
                    new String[]{
                            "Список фильмов по жанрам",
                            "Фильмы режиссера",
                            "Фильмы на руках",
                            "Клиенты с просрочкой >10 дней"
                    },
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            String reportName = e.getActionCommand();
                            openReportView(reportName);
                        }
                    });

            centerPanel.add(reportsPanel);
            centerPanel.add(new JPanel()); // Пустая панель для баланса
        }

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Нижняя панель с информацией
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel roleLabel = new JLabel("Роль: " + ("admin".equals(userRole) ? "Администратор" : "Менеджер"));
        roleLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        bottomPanel.add(roleLabel);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createSectionPanel(String title, String[] buttonLabels, ActionListener listener) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY, 2),
                title,
                0, 0,
                new Font("Arial", Font.BOLD, 14),
                Color.DARK_GRAY
        ));

        JPanel buttonsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (String label : buttonLabels) {
            JButton button = new JButton(label);
            button.setFont(new Font("Arial", Font.PLAIN, 12));
            button.setBackground(new Color(240, 240, 240));
            button.setFocusPainted(false);
            button.addActionListener(listener);
            buttonsPanel.add(button);
        }

        panel.add(buttonsPanel, BorderLayout.CENTER);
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
            case "Студии": return "studio";  // Добавил
            default: return null;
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
}