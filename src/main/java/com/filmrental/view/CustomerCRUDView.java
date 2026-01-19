package com.filmrental.view;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.ParseException;

public class CustomerCRUDView extends CRUDView {

    public CustomerCRUDView() {
        super("customer");
    }

    @Override
    protected void openAddForm() {
        new CustomerForm(this, null).setVisible(true);
    }

    @Override
    protected void openEditForm() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите клиента для редактирования",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        Object idValue = model.getValueAt(modelRow, 0);

        // Преобразуем ID в Integer
        Integer customerId;
        try {
            customerId = Integer.parseInt(idValue.toString());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: некорректный ID клиента",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Object[] record = controller.getRecordById(tableName, getIDColumnName(), customerId);
        if (record != null) {
            new CustomerForm(this, record).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Не удалось загрузить данные клиента",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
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
                "Вы уверены, что хотите удалить выбранную запись?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String idColumn = getIDColumnName();
            if (controller.deleteRecord(tableName, idColumn, recordId)) {
                JOptionPane.showMessageDialog(this,
                        "Запись успешно удалена",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
                loadTableData();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при удалении записи",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

class CustomerForm extends JDialog {
    private CustomerCRUDView parentView;
    private Object[] record;
    private JTextField nameField, middlenameField, lastnameField, passportField, addressField;
    private JTextField phoneField;
    private boolean isPhoneFormatting = false;

    public CustomerForm(CustomerCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить клиента" : "Редактировать клиента", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 450);
        setLocationRelativeTo(parentView);
        setResizable(false);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Панель формы
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Информация о клиенте"
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Имя (только буквы)
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel nameLabel = new JLabel("Имя:*");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(nameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        nameField = new JTextField(25);
        nameField.setFont(new Font("Arial", Font.PLAIN, 12));
        // Валидация: только буквы, пробелы и дефисы
        nameField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isLetter(c) && c != ' ' && c != '-' && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        formPanel.add(nameField, gbc);

        // Отчество (только буквы)
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel middlenameLabel = new JLabel("Отчество:*");
        middlenameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(middlenameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        middlenameField = new JTextField(25);
        middlenameField.setFont(new Font("Arial", Font.PLAIN, 12));
        middlenameField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isLetter(c) && c != ' ' && c != '-' && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        formPanel.add(middlenameField, gbc);

        // Фамилия (только буквы)
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel lastnameLabel = new JLabel("Фамилия:*");
        lastnameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(lastnameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        lastnameField = new JTextField(25);
        lastnameField.setFont(new Font("Arial", Font.PLAIN, 12));
        lastnameField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isLetter(c) && c != ' ' && c != '-' && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        formPanel.add(lastnameField, gbc);

        // Паспорт (только цифки)
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel passportLabel = new JLabel("Паспорт:*");
        passportLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(passportLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        passportField = new JTextField(25);
        passportField.setFont(new Font("Arial", Font.PLAIN, 12));
        // Валидация: только цифки
        passportField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        formPanel.add(passportField, gbc);

        // Адрес
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel addressLabel = new JLabel("Адрес:*");
        addressLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(addressLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        addressField = new JTextField(25);
        addressField.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(addressField, gbc);

        // Телефон (с автоматическим форматированием)
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel phoneLabel = new JLabel("Телефон:*");
        phoneLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(phoneLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        phoneField = new JTextField(25);
        phoneField.setFont(new Font("Arial", Font.PLAIN, 12));

        // Автоматическое форматирование телефона
        phoneField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                formatPhoneNumber();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                formatPhoneNumber();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                formatPhoneNumber();
            }

            private void formatPhoneNumber() {
                if (isPhoneFormatting) return;

                SwingUtilities.invokeLater(() -> {
                    isPhoneFormatting = true;
                    try {
                        String text = phoneField.getText().trim();
                        if (text.isEmpty()) return;

                        // Удаляем все не-цифки
                        String digits = text.replaceAll("\\D", "");

                        // Ограничиваем 11 цифками (7 + 10)
                        if (digits.length() > 11) {
                            digits = digits.substring(0, 11);
                        }

                        // Если номер начинается с 8, заменяем на 7
                        if (!digits.isEmpty() && digits.charAt(0) == '8') {
                            digits = "7" + digits.substring(1);
                        }

                        // Если номер не начинается с 7, добавляем
                        if (!digits.isEmpty() && digits.charAt(0) != '7') {
                            digits = "7" + digits;
                        }

                        // Форматируем
                        StringBuilder formatted = new StringBuilder();
                        if (!digits.isEmpty()) {
                            formatted.append("+");

                            for (int i = 0; i < digits.length(); i++) {
                                if (i == 1) formatted.append("(");
                                if (i == 4) formatted.append(")");
                                if (i == 7 || i == 9) formatted.append("-");
                                formatted.append(digits.charAt(i));
                            }
                        }

                        // Устанавливаем отформатированный текст
                        String newText = formatted.toString();
                        if (!newText.equals(text)) {
                            int caretPos = phoneField.getCaretPosition();
                            phoneField.setText(newText);

                            // Восстанавливаем позицию курсора
                            if (caretPos <= newText.length()) {
                                phoneField.setCaretPosition(caretPos);
                            } else {
                                phoneField.setCaretPosition(newText.length());
                            }
                        }

                    } finally {
                        isPhoneFormatting = false;
                    }
                });
            }
        });

        // Ограничение ввода: только цифки и стандартные символы управления
        phoneField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                // Разрешаем цифки, +, (, ), -, и управляющие клавиши
                if (!Character.isDigit(c) && c != '+' && c != '(' && c != ')' && c != '-'
                        && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });

        formPanel.add(phoneField, gbc);

        // Подсказка под телефоном
        gbc.gridx = 1; gbc.gridy = 6;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel phoneHint = new JLabel("Формат: +7(XXX)XXX-XX-XX - вводите цифки");
        phoneHint.setFont(new Font("Arial", Font.ITALIC, 10));
        phoneHint.setForeground(Color.GRAY);
        formPanel.add(phoneHint, gbc);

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
        saveButton.addActionListener(e -> saveCustomer());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Заполняем поля если редактирование
        if (record != null) {
            nameField.setText(record[1] != null ? record[1].toString() : "");
            middlenameField.setText(record[2] != null ? record[2].toString() : "");
            lastnameField.setText(record[3] != null ? record[3].toString() : "");
            passportField.setText(record[4] != null ? record[4].toString() : "");
            addressField.setText(record[5] != null ? record[5].toString() : "");

            // Телефон
            String phone = record[6] != null ? record[6].toString() : "";
            if (!phone.isEmpty()) {
                phoneField.setText(phone);
            }

            // Фокусируемся на первом поле
            nameField.selectAll();
            nameField.requestFocus();
        } else {
            // При добавлении фокус на поле имени
            nameField.requestFocus();
        }

        // Добавляем обработчик нажатия Enter для сохранения
        nameField.addActionListener(e -> saveCustomer());
        middlenameField.addActionListener(e -> saveCustomer());
        lastnameField.addActionListener(e -> saveCustomer());
        passportField.addActionListener(e -> saveCustomer());
        addressField.addActionListener(e -> saveCustomer());
        phoneField.addActionListener(e -> saveCustomer());

        add(mainPanel);
    }

    private void saveCustomer() {
        // Валидация полей
        String name = nameField.getText().trim();
        String middlename = middlenameField.getText().trim();
        String lastname = lastnameField.getText().trim();
        String passport = passportField.getText().trim();
        String address = addressField.getText().trim();
        String phone = phoneField.getText().trim();

        // Проверка на пустые поля
        if (name.isEmpty() || middlename.isEmpty() || lastname.isEmpty() ||
                passport.isEmpty() || address.isEmpty() || phone.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Заполните все обязательные поля (*)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);

            // Подсветка пустых полей
            highlightEmptyFields(name, middlename, lastname, passport, address, phone);
            return;
        }

        // Проверка ФИО на наличие только букв
        if (!name.matches("[а-яА-Яa-zA-Z\\s\\-]+")) {
            JOptionPane.showMessageDialog(this,
                    "Имя может содержать только буквы, пробелы и дефисы",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            nameField.setBackground(new Color(255, 230, 230));
            nameField.requestFocus();
            return;
        }

        if (!middlename.matches("[а-яА-Яa-zA-Z\\s\\-]+")) {
            JOptionPane.showMessageDialog(this,
                    "Отчество может содержать только буквы, пробелы и дефисы",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            middlenameField.setBackground(new Color(255, 230, 230));
            middlenameField.requestFocus();
            return;
        }

        if (!lastname.matches("[а-яА-Яa-zA-Z\\s\\-]+")) {
            JOptionPane.showMessageDialog(this,
                    "Фамилия может содержать только буквы, пробелы и дефисы",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            lastnameField.setBackground(new Color(255, 230, 230));
            lastnameField.requestFocus();
            return;
        }

        // Проверка паспорта на наличие только цифок
        if (!passport.matches("\\d+")) {
            JOptionPane.showMessageDialog(this,
                    "Паспорт может содержать только цифки",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            passportField.setBackground(new Color(255, 230, 230));
            passportField.requestFocus();
            return;
        }

        // Проверка телефона
        String cleanPhone = phone.replaceAll("\\D", "");
        if (cleanPhone.length() != 11 || !cleanPhone.startsWith("7")) {
            JOptionPane.showMessageDialog(this,
                    "Телефон должен быть в формате: +7(XXX)XXX-XX-XX\n" +
                            "Должно быть 11 цифк, начинаться с 7",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            phoneField.setBackground(new Color(255, 230, 230));
            phoneField.requestFocus();
            return;
        }

        // Форматируем телефон для сохранения
        String formattedPhone = "+" + cleanPhone.charAt(0) + "(" + cleanPhone.substring(1, 4) + ")"
                + cleanPhone.substring(4, 7) + "-" + cleanPhone.substring(7, 9)
                + "-" + cleanPhone.substring(9);

        // Сброс подсветки
        resetFieldBackgrounds();

        // Подготовка данных
        // Подготовка данных - ВАЖНО: порядок должен соответствовать колонкам в БД
        Object[] values = {
                name,
                middlename,
                lastname,
                passport,
                address,
                formattedPhone
        };

        boolean success;

        if (record == null) {
            success = parentView.controller.addRecord("customer", values);
        } else {
            Object idValue = record[0];
            // Преобразуем ID в правильный тип
            int customerId;
            try {
                customerId = Integer.parseInt(idValue.toString());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка: некорректный ID клиента",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            success = parentView.controller.updateRecord("customer", values, "customer_id", customerId);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    record == null ? "Клиент успешно добавлен" : "Клиент успешно обновлен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении клиента.\n" +
                            "Возможные причины:\n" +
                            "1. Паспорт с таким номером уже существует\n" +
                            "2. Телефон с таким номером уже существует\n" +
                            "3. Ошибка базы данных",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void highlightEmptyFields(String name, String middlename, String lastname,
                                      String passport, String address, String phone) {
        resetFieldBackgrounds();

        if (name.isEmpty()) {
            nameField.setBackground(new Color(255, 230, 230));
            nameField.requestFocus();
        } else if (middlename.isEmpty()) {
            middlenameField.setBackground(new Color(255, 230, 230));
            middlenameField.requestFocus();
        } else if (lastname.isEmpty()) {
            lastnameField.setBackground(new Color(255, 230, 230));
            lastnameField.requestFocus();
        } else if (passport.isEmpty()) {
            passportField.setBackground(new Color(255, 230, 230));
            passportField.requestFocus();
        } else if (address.isEmpty()) {
            addressField.setBackground(new Color(255, 230, 230));
            addressField.requestFocus();
        } else if (phone.isEmpty()) {
            phoneField.setBackground(new Color(255, 230, 230));
            phoneField.requestFocus();
        }
    }

    private void resetFieldBackgrounds() {
        nameField.setBackground(Color.WHITE);
        middlenameField.setBackground(Color.WHITE);
        lastnameField.setBackground(Color.WHITE);
        passportField.setBackground(Color.WHITE);
        addressField.setBackground(Color.WHITE);
        phoneField.setBackground(Color.WHITE);
    }
}