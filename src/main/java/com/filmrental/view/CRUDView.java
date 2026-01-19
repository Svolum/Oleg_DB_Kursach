package com.filmrental.view;

import com.filmrental.controller.CRUDController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class CRUDView extends JFrame {
    protected String tableName;
    protected CRUDController controller;
    protected JTable table;
    protected JButton addButton, editButton, deleteButton, refreshButton, backButton;
    protected JLabel countLabel;

    public CRUDView(String tableName) {
        this.tableName = tableName;
        this.controller = new CRUDController();
        initializeUI();
        loadTableData();
    }

    protected void initializeUI() {
        setTitle("Управление таблицей: " + getRussianTableName(tableName));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Заголовок
        JLabel titleLabel = new JLabel("Таблица: " + getRussianTableName(tableName), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 100, 200));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Таблица
        table = new JTable() {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component component = super.prepareRenderer(renderer, row, column);

                if (!isRowSelected(row)) {
                    if (row % 2 == 0) {
                        component.setBackground(new Color(240, 240, 240));
                    } else {
                        component.setBackground(Color.WHITE);
                    }
                }
                return component;
            }
        };
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    protected JPanel createButtonPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Левая часть - информация
        countLabel = new JLabel("Записей: 0");
        countLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(countLabel, BorderLayout.WEST);

        // Центральная часть - кнопки CRUD
        JPanel crudPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        addButton = new JButton("Добавить");
        addButton.setBackground(new Color(0, 150, 0));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> openAddForm());

        editButton = new JButton("Редактировать");
        editButton.setBackground(new Color(0, 100, 200));
        editButton.setForeground(Color.WHITE);
        editButton.addActionListener(e -> openEditForm());

        deleteButton = new JButton("Удалить");
        deleteButton.setBackground(new Color(200, 0, 0));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> deleteSelectedRecord());

        refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadTableData());

        crudPanel.add(addButton);
        crudPanel.add(editButton);
        crudPanel.add(deleteButton);
        crudPanel.add(refreshButton);

        panel.add(crudPanel, BorderLayout.CENTER);

        // Правая часть - кнопка назад
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        backButton = new JButton("Назад");
        backButton.addActionListener(e -> dispose());
        rightPanel.add(backButton);
        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    protected void loadTableData() {
        DefaultTableModel model = controller.getAllRecords(tableName);
        table.setModel(model);
        updateRecordCount(model.getRowCount());

        // Настраиваем ширину столбцов
        if (table.getColumnCount() > 0) {
            for (int i = 0; i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(150);
            }
        }
    }

    protected void openAddForm() {
        // Будет переопределено в дочерних классах
        JOptionPane.showMessageDialog(this,
                "Форма добавления для таблицы " + tableName,
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    protected void openEditForm() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите запись для редактирования",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Будет переопределено в дочерних классах
        JOptionPane.showMessageDialog(this,
                "Форма редактирования для таблицы " + tableName,
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    protected void deleteSelectedRecord() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите запись для удаления",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        Object idValue = model.getValueAt(modelRow, 0);

        // Преобразуем ID в Integer
        Integer recordId;
        try {
            recordId = Integer.parseInt(idValue.toString());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: некорректный ID записи",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Получаем имя записи для сообщения
        String recordName = getRecordNameForMessage(model, modelRow);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Вы уверены, что хотите удалить " + recordName + "?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String idColumn = getIDColumnName();
            String result = controller.deleteRecord(tableName, idColumn, recordId);

            switch (result) {
                case "SUCCESS":
                    JOptionPane.showMessageDialog(this,
                            "Запись успешно удалена",
                            "Успех",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadTableData();
                    break;

                case "NOT_FOUND":
                    JOptionPane.showMessageDialog(this,
                            "Запись не найдена в базе данных",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    loadTableData(); // Обновляем таблицу
                    break;

                default:
                    if (result.startsWith("RESTRICT_")) {
                        // Показываем подробную информацию о связанных записях
                        showRestrictErrorDetails(result, tableName, idColumn, recordId, recordName);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Ошибка при удалении записи: " + result,
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                    }
                    break;
            }
        }
    }

    private String getRecordNameForMessage(DefaultTableModel model, int row) {
        // Пытаемся получить имя записи (обычно во второй колонке)
        if (model.getColumnCount() > 1) {
            Object nameValue = model.getValueAt(row, 1);
            if (nameValue != null) {
                return "запись \"" + nameValue.toString() + "\"";
            }
        }
        return "выбранную запись";
    }

    private void showRestrictErrorDetails(String errorCode, String tableName,
                                          String idColumn, Object idValue, String recordName) {
        // Извлекаем русское название таблицы
        String russianTableName = controller.getRussianTableName(tableName);

        // Получаем информацию о связанных записях
        List<String> relatedInfo = controller.getRelatedRecordsInfo(tableName, idColumn, idValue);

        // Создаем подробное сообщение
        StringBuilder message = new StringBuilder();
        message.append("Невозможно удалить ").append(recordName).append(".\n\n");
        message.append("Причина: существует связь с другими записями в базе данных.\n\n");

        if (!relatedInfo.isEmpty()) {
            message.append("Связанные записи:\n");
            for (String info : relatedInfo) {
                message.append(info).append("\n");
            }
            message.append("\n");
        }

        message.append("Для удаления этой записи сначала необходимо:\n");

        // Даем конкретные инструкции в зависимости от таблицы
        switch (tableName) {
            case "film":
                message.append("1. Удалить все прокаты этого фильма\n");
                message.append("2. Удалить актерские составы с этим фильмом\n");
                message.append("3. Удалить режиссерские составы с этим фильмом\n");
                message.append("4. Удалить связи фильма со студиями\n");
                break;

            case "customer":
                message.append("1. Удалить все прокаты этого клиента\n");
                break;

            case "actor":
                message.append("1. Удалить все актерские составы с этим актером\n");
                break;

            case "director":
                message.append("1. Удалить все режиссерские составы с этим режиссером\n");
                break;

            case "studio":
                message.append("1. Удалить все связи этой студии с фильмами\n");
                break;

            default:
                message.append("Удалить все связанные записи в других таблицах\n");
                break;
        }

        JOptionPane.showMessageDialog(this,
                message.toString(),
                "Невозможно удалить запись",
                JOptionPane.WARNING_MESSAGE);
    }

    protected String getIDColumnName() {
        return tableName.toLowerCase() + "_id";
    }

    protected void updateRecordCount(int count) {
        countLabel.setText("Записей: " + count);
    }

    protected String getRussianTableName(String tableName) {
        switch (tableName) {
            case "film": return "Фильмы";
            case "customer": return "Клиенты";
            case "rent": return "Прокаты";
            case "actor": return "Актеры";
            case "cast": return "Актёрские составы";
            case "director": return "Режиссеры";
            case "directing_staff": return "Режиссёрские составы";
            case "group_of_film_studios": return "Группы студий";
            case "studio": return "Студии";  // Добавил
            default: return tableName;
        }
    }
}