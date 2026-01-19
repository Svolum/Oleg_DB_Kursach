package com.filmrental.view;

import javax.swing.*;
import java.awt.*;

public class ReportView extends JFrame {
    private String reportName;

    public ReportView(String reportName) {
        this.reportName = reportName;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Отчет: " + reportName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Заголовок
        JLabel titleLabel = new JLabel(reportName, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 100, 200));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Центральная панель с сообщением
        JPanel centerPanel = new JPanel(new GridBagLayout());
        JLabel messageLabel = new JLabel("Отчет находится в разработке");
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        centerPanel.add(messageLabel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Панель с кнопкой назад
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton backButton = new JButton("Назад");
        backButton.addActionListener(e -> dispose());
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }
}