package com.filmrental.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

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
        if (selectedRow == -1) return;

        int modelRow = table.convertRowIndexToModel(selectedRow);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        Object idValue = model.getValueAt(modelRow, 0);

        Object[] record = controller.getRecordById(tableName, getIDColumnName(), idValue);
        if (record != null) {
            new CustomerForm(this, record).setVisible(true);
        }
    }
}

class CustomerForm extends JDialog {
    private CustomerCRUDView parentView;
    private Object[] record;
    private JTextField nameField, middlenameField, lastnameField, passportField, addressField, phoneField;

    public CustomerForm(CustomerCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить клиента" : "Редактировать клиента", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 400);
        setLocationRelativeTo(parentView);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Имя
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Имя:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);

        // Отчество
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Отчество:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        middlenameField = new JTextField(20);
        formPanel.add(middlenameField, gbc);

        // Фамилия
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Фамилия:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        lastnameField = new JTextField(20);
        formPanel.add(lastnameField, gbc);

        // Паспорт
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Паспорт:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        passportField = new JTextField(20);
        formPanel.add(passportField, gbc);

        // Адрес
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(new JLabel("Адрес:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        addressField = new JTextField(20);
        formPanel.add(addressField, gbc);

        // Телефон
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        formPanel.add(new JLabel("Телефон:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        phoneField = new JTextField(20);
        formPanel.add(phoneField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveCustomer());

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        if (record != null) {
            nameField.setText(record[1] != null ? record[1].toString() : "");
            middlenameField.setText(record[2] != null ? record[2].toString() : "");
            lastnameField.setText(record[3] != null ? record[3].toString() : "");
            passportField.setText(record[4] != null ? record[4].toString() : "");
            addressField.setText(record[5] != null ? record[5].toString() : "");
            phoneField.setText(record[6] != null ? record[6].toString() : "");
        }

        add(mainPanel);
    }

    private void saveCustomer() {
        // Валидация
        if (nameField.getText().trim().isEmpty() ||
                middlenameField.getText().trim().isEmpty() ||
                lastnameField.getText().trim().isEmpty() ||
                passportField.getText().trim().isEmpty() ||
                addressField.getText().trim().isEmpty() ||
                phoneField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Заполните все обязательные поля (*)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Object[] values = {
                nameField.getText().trim(),
                middlenameField.getText().trim(),
                lastnameField.getText().trim(),
                passportField.getText().trim(),
                addressField.getText().trim(),
                phoneField.getText().trim()
        };

        boolean success;

        if (record == null) {
            success = parentView.controller.addRecord("customer", values);
        } else {
            Object idValue = record[0];
            success = parentView.controller.updateRecord("customer", values, "customer_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Клиент успешно сохранен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении клиента. Возможно, паспорт или телефон уже существуют.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}