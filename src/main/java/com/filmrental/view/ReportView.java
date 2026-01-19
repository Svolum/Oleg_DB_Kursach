package com.filmrental.view;

import com.filmrental.controller.ExcelExporter;
import com.filmrental.controller.ReportController;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public class ReportView extends JFrame {
    private String reportName;
    private ReportController reportController;
    private ExcelExporter excelExporter;
    private JTable table;
    private JPanel filterPanel;
    private JComboBox<String> directorComboBox;
    private JLabel countLabel;
    private DefaultTableModel currentModel;

    public ReportView(String reportName) {
        this.reportName = reportName;
        this.reportController = new ReportController();
        this.excelExporter = new ExcelExporter();
        initializeUI();
        loadReportData();
    }

    private void initializeUI() {
        setTitle("Отчет: " + reportName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Заголовок
        JLabel titleLabel = new JLabel(reportName, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 100, 200));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Панель фильтров (для отчета "Фильмы режиссера")
        filterPanel = createFilterPanel();
        if (filterPanel != null) {
            mainPanel.add(filterPanel, BorderLayout.NORTH);
        }

        // Таблица с кастомным рендерером для подсветки
        table = new JTable() {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component component = super.prepareRenderer(renderer, row, column);

                if (!isRowSelected(row)) {
                    // Подсветка для отчета "Клиенты с просрочкой >10 дней"
                    if (reportName.equals("Клиенты с просрочкой >10 дней")) {
                        try {
                            // Ищем колонку "дней_просрочки" или "дней_на_руках"
                            for (int i = 0; i < getColumnCount(); i++) {
                                String colName = getColumnName(i);
                                if (colName.contains("просрочки") || colName.contains("дней")) {
                                    Object daysValue = getValueAt(row, i);
                                    if (daysValue != null) {
                                        try {
                                            int days = Integer.parseInt(daysValue.toString());
                                            if (days > 10) {
                                                component.setBackground(new Color(255, 200, 200)); // Светло-красный
                                            } else if (days > 0) {
                                                component.setBackground(new Color(255, 230, 200)); // Светло-оранжевый
                                            }
                                        } catch (NumberFormatException e) {
                                            // Игнорируем если не число
                                        }
                                    }
                                    break;
                                }
                            }
                        } catch (Exception e) {
                            // Игнорируем ошибки
                        }
                    }

                    // Подсветка для отчета "Фильмы на руках"
                    if (reportName.equals("Фильмы на руках")) {
                        try {
                            // Ищем колонку "статус"
                            for (int i = 0; i < getColumnCount(); i++) {
                                String colName = getColumnName(i);
                                if (colName.equals("статус")) {
                                    Object statusValue = getValueAt(row, i);
                                    if (statusValue != null) {
                                        String status = statusValue.toString();
                                        if (status.equals("ПРОСРОЧЕНО")) {
                                            component.setBackground(new Color(255, 230, 200)); // Светло-оранжевый
                                        } else if (status.equals("В ПРОКАТЕ")) {
                                            component.setBackground(new Color(200, 255, 200)); // Светло-зеленый
                                        }
                                    }
                                    break;
                                }
                            }
                        } catch (Exception e) {
                            // Игнорируем ошибки
                        }
                    }

                    // Подсветка четных строк для лучшей читаемости (кроме уже окрашенных)
                    Color currentBg = component.getBackground();
                    if (currentBg.equals(Color.WHITE) || currentBg.equals(table.getBackground())) {
                        if (row % 2 == 0) {
                            component.setBackground(new Color(240, 240, 240));
                        }
                    }
                }

                return component;
            }
        };

        table.setAutoCreateRowSorter(true);
        table.setRowHeight(25);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Нижняя панель с информацией и кнопками
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // Левая часть - информация о количестве записей
        countLabel = new JLabel("Записей: 0");
        countLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        bottomPanel.add(countLabel, BorderLayout.WEST);

        // Правая часть - кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        // Кнопка экспорта в Excel
        JButton exportButton = new JButton("Экспорт в Excel");
        exportButton.setIcon(new ImageIcon("excel.png")); // Можно добавить иконку
        exportButton.setBackground(new Color(0, 120, 0));
        exportButton.setForeground(Color.WHITE);
        exportButton.addActionListener(e -> exportToExcel());

        // Кнопка обновления
        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> {
            if (reportName.equals("Фильмы режиссера") && directorComboBox != null) {
                // Обновляем список режиссеров
                loadDirectorsToComboBox();
            }
            loadReportData();
        });

        // Кнопка назад
        JButton backButton = new JButton("Назад");
        backButton.addActionListener(e -> dispose());

        buttonPanel.add(exportButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        return bottomPanel;
    }

    private JPanel createFilterPanel() {
        // Создаем панель фильтров только для отчета "Фильмы режиссера"
        if (reportName.equals("Фильмы режиссера")) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            panel.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(Color.GRAY, 1),
                    "Выбор режиссера",
                    0, 0,
                    new Font("Arial", Font.BOLD, 12),
                    Color.DARK_GRAY
            ));

            JLabel label = new JLabel("Режиссер:");
            directorComboBox = new JComboBox<>();
            directorComboBox.setPreferredSize(new Dimension(250, 25));
            loadDirectorsToComboBox();

            // Автоматическая загрузка при выборе из списка
            directorComboBox.addActionListener(e -> {
                String selectedDirector = (String) directorComboBox.getSelectedItem();
                if (selectedDirector != null && !selectedDirector.equals("-- Выберите режиссера --")) {
                    loadFilmsByDirector(selectedDirector);
                }
            });

            JButton filterButton = new JButton("Показать фильмы");
            filterButton.addActionListener(e -> {
                String selectedDirector = (String) directorComboBox.getSelectedItem();
                if (selectedDirector != null && !selectedDirector.toString().isEmpty() &&
                        !selectedDirector.equals("-- Выберите режиссера --")) {
                    loadFilmsByDirector(selectedDirector.toString());
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Выберите режиссера из списка",
                            "Внимание",
                            JOptionPane.WARNING_MESSAGE);
                }
            });

            // Кнопка сброса
            JButton clearButton = new JButton("Сбросить");
            clearButton.addActionListener(e -> {
                directorComboBox.setSelectedIndex(0);
                DefaultTableModel emptyModel = new DefaultTableModel();
                emptyModel.addColumn("Информация");
                emptyModel.addRow(new Object[]{"Выберите режиссера из списка выше для просмотра его фильмов"});
                table.setModel(emptyModel);
                updateRecordCount(0);
            });

            panel.add(label);
            panel.add(Box.createHorizontalStrut(5));
            panel.add(directorComboBox);
            panel.add(Box.createHorizontalStrut(10));
            panel.add(filterButton);
            panel.add(Box.createHorizontalStrut(5));
            panel.add(clearButton);

            return panel;
        }
        return null;
    }

    private void loadDirectorsToComboBox() {
        java.util.List<String> directors = reportController.getAllDirectorsList();
        if (directorComboBox != null) {
            directorComboBox.removeAllItems();
            directorComboBox.addItem("-- Выберите режиссера --");

            for (String director : directors) {
                directorComboBox.addItem(director);
            }

            // Если режиссеров нет, показываем сообщение
            if (directors.isEmpty()) {
                directorComboBox.addItem("Нет режиссеров в базе");
                directorComboBox.setEnabled(false);
            }
        }
    }

    private void loadReportData() {
        DefaultTableModel model;

        switch (reportName) {
            case "Список фильмов по жанрам":
                model = reportController.getFilmsByGenre();
                break;

            case "Фильмы режиссера":
                // При открытии отчета показываем пустую таблицу
                model = new DefaultTableModel();
                model.addColumn("Информация");
                model.addRow(new Object[]{"Выберите режиссера из списка выше для просмотра его фильмов"});
                break;

            case "Фильмы на руках":
                model = reportController.getFilmsCurrentlyRented();
                break;

            case "Клиенты с просрочкой >10 дней":
                model = reportController.getCustomersWithOverdueRentals();
                break;

            default:
                model = new DefaultTableModel();
                model.addColumn("Информация");
                model.addRow(new Object[]{"Отчет не найден"});
                break;
        }

        table.setModel(model);
        currentModel = model;
        updateRecordCount(model.getRowCount());

        // Настраиваем ширину столбцов
        if (table.getColumnCount() > 0) {
            int colCount = table.getColumnCount();
            int tableWidth = table.getWidth();
            int colWidth = Math.max(150, tableWidth / colCount - 10);

            for (int i = 0; i < colCount; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(colWidth);
            }
        }
    }

    private void loadFilmsByDirector(String directorName) {
        if (directorName.equals("-- Выберите режиссера --") ||
                directorName.equals("Нет режиссеров в базе")) {
            JOptionPane.showMessageDialog(this,
                    "Выберите режиссера из списка",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel model = reportController.getFilmsByDirector(directorName);

        if (model.getRowCount() == 0) {
            // Если фильмов не найдено
            DefaultTableModel emptyModel = new DefaultTableModel();
            emptyModel.addColumn("Информация");
            emptyModel.addRow(new Object[]{"У режиссера \"" + directorName + "\" не найдено фильмов в базе данных"});
            table.setModel(emptyModel);
            currentModel = emptyModel;
            updateRecordCount(0);
        } else {
            table.setModel(model);
            currentModel = model;
            updateRecordCount(model.getRowCount());
        }

        // Настраиваем ширину столбцов
        if (table.getColumnCount() > 0) {
            int colCount = table.getColumnCount();
            int tableWidth = table.getWidth();
            int colWidth = Math.max(150, tableWidth / colCount - 10);

            for (int i = 0; i < colCount; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(colWidth);
            }
        }
    }

    private void exportToExcel() {
        if (currentModel == null || currentModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для экспорта",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Создаем диалог выбора файла
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Сохранить отчет в Excel");
        fileChooser.setSelectedFile(new File(reportName + ".xlsx"));

        // Фильтр для Excel файлов
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Excel files (*.xlsx)", "xlsx");
        fileChooser.setFileFilter(filter);

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();

            // Добавляем расширение .xlsx если не указано
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".xlsx")) {
                filePath += ".xlsx";
                fileToSave = new File(filePath);
            }

            // Проверяем, существует ли файл
            if (fileToSave.exists()) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Файл уже существует. Перезаписать?",
                        "Подтверждение",
                        JOptionPane.YES_NO_OPTION);

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // Показываем прогресс
            JDialog progressDialog = new JDialog(this, "Экспорт в Excel", true);
            progressDialog.setSize(300, 100);
            progressDialog.setLocationRelativeTo(this);
            progressDialog.setLayout(new BorderLayout());

            JLabel progressLabel = new JLabel("Экспорт данных...", SwingConstants.CENTER);
            progressDialog.add(progressLabel, BorderLayout.CENTER);

            // Запускаем экспорт в отдельном потоке
            String finalFilePath = filePath;
            new Thread(() -> {
                try {
                    boolean success = excelExporter.exportToExcel(currentModel, reportName, finalFilePath);

                    SwingUtilities.invokeLater(() -> {
                        progressDialog.dispose();

                        if (success) {
                            JOptionPane.showMessageDialog(this,
                                    "Отчет успешно экспортирован в:\n" + finalFilePath,
                                    "Успех",
                                    JOptionPane.INFORMATION_MESSAGE);

                            // Опционально: открыть файл после сохранения
                            int openFile = JOptionPane.showConfirmDialog(this,
                                    "Открыть файл?",
                                    "Файл сохранен",
                                    JOptionPane.YES_NO_OPTION);

                            if (openFile == JOptionPane.YES_OPTION) {
                                try {
                                    Desktop.getDesktop().open(new File(finalFilePath));
                                } catch (Exception e) {
                                    // Игнорируем ошибки открытия файла
                                }
                            }
                        } else {
                            JOptionPane.showMessageDialog(this,
                                    "Ошибка при экспорте отчета",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    });
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        progressDialog.dispose();
                        JOptionPane.showMessageDialog(this,
                                "Ошибка при экспорте: " + e.getMessage(),
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                    });
                }
            }).start();

            progressDialog.setVisible(true);
        }
    }

    private void updateRecordCount(int count) {
        if (countLabel != null) {
            countLabel.setText("Записей: " + count);
        }
    }
}