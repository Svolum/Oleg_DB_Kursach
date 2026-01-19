package com.filmrental.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class DirectorCRUDView extends CRUDView {

    public DirectorCRUDView() {
        super("director");
    }

    @Override
    protected void openAddForm() {
        new DirectorForm(this, null).setVisible(true);
    }

    @Override
    protected void openEditForm() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int modelRow = table.convertRowIndexToModel(selectedRow);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        Object idValue = model.getValueAt(modelRow, 0);

        Object[] record = controller.getRecordById(tableName, getIDColumnName(), idValue);
        if (record != null) {
            new DirectorForm(this, record).setVisible(true);
        }
    }
}


class DirectorForm extends JDialog {
    private DirectorCRUDView parentView;
    private Object[] record;
    private JTextField nameField, middlenameField, lastnameField;

    public DirectorForm(DirectorCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить режиссера" : "Редактировать режиссера", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(400, 300);
        setLocationRelativeTo(parentView);
        setResizable(false);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Панель формы
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Информация о режиссере"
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
        saveButton.addActionListener(e -> saveDirector());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        if (record != null) {
            nameField.setText(record[1] != null ? record[1].toString() : "");
            middlenameField.setText(record[2] != null ? record[2].toString() : "");
            lastnameField.setText(record[3] != null ? record[3].toString() : "");

            // Фокусируемся на первом поле
            nameField.selectAll();
            nameField.requestFocus();
        } else {
            // При добавлении фокус на поле имени
            nameField.requestFocus();
        }

        // Добавляем обработчик нажатия Enter для сохранения
        nameField.addActionListener(e -> saveDirector());
        middlenameField.addActionListener(e -> saveDirector());
        lastnameField.addActionListener(e -> saveDirector());

        add(mainPanel);
    }

    private void saveDirector() {
        // Валидация
        String name = nameField.getText().trim();
        String middlename = middlenameField.getText().trim();
        String lastname = lastnameField.getText().trim();

        if (name.isEmpty() || middlename.isEmpty() || lastname.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все обязательные поля (*)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);

            // Подсветка пустых полей
            highlightEmptyFields(name, middlename, lastname);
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

        // Сброс подсветки
        resetFieldBackgrounds();

        // Подготовка данных
        Object[] values = {
                name,
                middlename,
                lastname
        };

        boolean success;

        if (record == null) {
            // Добавление нового режиссера
            success = parentView.controller.addRecord("director", values);
        } else {
            // Редактирование существующего
            Object idValue = record[0];
            success = parentView.controller.updateRecord("director", values, "director_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    record == null ? "Режиссер успешно добавлен" : "Режиссер успешно обновлен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении режиссера. Возможно, режиссер с таким ФИО уже существует.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void highlightEmptyFields(String name, String middlename, String lastname) {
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
        }
    }

    private void resetFieldBackgrounds() {
        nameField.setBackground(Color.WHITE);
        middlenameField.setBackground(Color.WHITE);
        lastnameField.setBackground(Color.WHITE);
    }
}