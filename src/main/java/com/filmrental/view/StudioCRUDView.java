package com.filmrental.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class StudioCRUDView extends CRUDView {

    public StudioCRUDView() {
        super("studio");
    }

    @Override
    protected void initializeUI() {
        setTitle("Управление таблицей: Студии");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Заголовок
        JLabel titleLabel = new JLabel("Таблица: Студии", SwingConstants.CENTER);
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

        // Загружаем данные
        loadTableData();
    }

    @Override
    protected void openAddForm() {
        new StudioForm(this, null).setVisible(true);
    }

    @Override
    protected void openEditForm() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите студию для редактирования",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        Object idValue = model.getValueAt(modelRow, 0);

        Object[] record = controller.getRecordById(tableName, getIDColumnName(), idValue);
        if (record != null) {
            new StudioForm(this, record).setVisible(true);
        }
    }

    @Override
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

        // Получаем имя записи (если есть)
        String recordName = "выбранную запись";
        if (model.getColumnCount() > 1 && model.getValueAt(modelRow, 1) != null) {
            recordName = "\"" + model.getValueAt(modelRow, 1).toString() + "\"";
        }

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
                            "Запись не найден в базе данных",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    loadTableData();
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

    private void showRestrictErrorDetails(String errorCode, String tableName,
                                          String idColumn, Object idValue, String recordName) {
        // Получаем информацию о связанных записях
        java.util.List<String> relatedInfo = controller.getRelatedRecordsInfo(tableName, idColumn, idValue);

        // Создаем подробное сообщение
        StringBuilder message = new StringBuilder();
        message.append("Невозможно удалить ").append(recordName).append(".\n\n");
        message.append("Причина: запись связана с другими записями в базе данных.\n\n");

        if (!relatedInfo.isEmpty()) {
            message.append("Связанные записи:\n");
            for (String info : relatedInfo) {
                message.append(info).append("\n");
            }
            message.append("\n");
        }

        message.append("Для удаления записи сначала необходимо удалить все связанные записи.");

        JOptionPane.showMessageDialog(this,
                message.toString(),
                "Невозможно удалить запись",
                JOptionPane.WARNING_MESSAGE);
    }
}

class StudioForm extends JDialog {
    private StudioCRUDView parentView;
    private Object[] record;
    private JTextField nameField, countryField;

    public StudioForm(StudioCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить студию" : "Редактировать студию", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(400, 250);
        setLocationRelativeTo(parentView);
        setResizable(false);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Панель формы
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Информация о студии"
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Название студии
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel nameLabel = new JLabel("Название:*");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(nameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        nameField = new JTextField(25);
        nameField.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(nameField, gbc);

        // Страна (только буквы)
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel countryLabel = new JLabel("Страна:*");
        countryLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(countryLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        countryField = new JTextField(25);
        countryField.setFont(new Font("Arial", Font.PLAIN, 12));
        // Валидация: только буквы, пробелы, дефисы и скобки (для случаев типа "Россия (Москва)")
        countryField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                // Разрешаем буквы, пробелы, дефисы, скобки
                if (!Character.isLetter(c) && c != ' ' && c != '-' && c != '(' && c != ')'
                        && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        formPanel.add(countryField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        JButton cancelButton = new JButton("Отмена");
        cancelButton.setFont(new Font("Arial", Font.PLAIN, 12));
        cancelButton.addActionListener(e -> dispose());

        JButton saveButton = new JButton(record == null ? "Добавить" : "Сохранить");
        saveButton.setFont(new Font("Arial", Font.BOLD, 12));
        saveButton.setBackground(new Color(0, 150, 0));
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(e -> saveStudio());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Заполняем поля если редактирование
        if (record != null) {
            nameField.setText(record[1] != null ? record[1].toString() : "");
            countryField.setText(record[2] != null ? record[2].toString() : "");

            // Фокусируемся на первом поле
            nameField.selectAll();
            nameField.requestFocus();
        } else {
            // При добавлении фокус на поле названия
            nameField.requestFocus();
        }

        // Добавляем обработчик нажатия Enter для сохранения
        nameField.addActionListener(e -> saveStudio());
        countryField.addActionListener(e -> saveStudio());

        add(mainPanel);
    }

    private void saveStudio() {
        // Валидация
        String name = nameField.getText().trim();
        String country = countryField.getText().trim();

        if (name.isEmpty() || country.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все обязательные поля (*)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);

            if (name.isEmpty()) {
                nameField.setBackground(new Color(255, 230, 230));
                nameField.requestFocus();
            } else {
                countryField.setBackground(new Color(255, 230, 230));
                countryField.requestFocus();
            }
            return;
        }

        // Проверка страны на наличие только букв и разрешенных символов
        if (!country.matches("[а-яА-Яa-zA-Z\\s\\-\\(\\)]+")) {
            JOptionPane.showMessageDialog(this,
                    "Страна может содержать только буквы, пробелы, дефисы и скобки",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            countryField.setBackground(new Color(255, 230, 230));
            countryField.requestFocus();
            return;
        }

        // Сброс подсветки
        nameField.setBackground(Color.WHITE);
        countryField.setBackground(Color.WHITE);

        // Подготовка данных
        Object[] values = { name, country };

        boolean success;

        if (record == null) {
            // Добавление новой студии
            success = parentView.controller.addRecord("studio", values);
        } else {
            // Редактирование существующей
            Object idValue = record[0];
            success = parentView.controller.updateRecord("studio", values, "studio_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    record == null ? "Студия успешно добавлена" : "Студия успешно обновлена",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении студии. Возможно, студия с таким названием уже существует.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}