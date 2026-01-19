package com.filmrental.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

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
        setSize(400, 250);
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

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveDirector());

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        if (record != null) {
            nameField.setText(record[1] != null ? record[1].toString() : "");
            middlenameField.setText(record[2] != null ? record[2].toString() : "");
            lastnameField.setText(record[3] != null ? record[3].toString() : "");
        }

        add(mainPanel);
    }

    private void saveDirector() {
        if (nameField.getText().trim().isEmpty() ||
                middlenameField.getText().trim().isEmpty() ||
                lastnameField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Заполните все обязательные поля (*)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Object[] values = {
                nameField.getText().trim(),
                middlenameField.getText().trim(),
                lastnameField.getText().trim()
        };

        boolean success;

        if (record == null) {
            success = parentView.controller.addRecord("director", values);
        } else {
            Object idValue = record[0];
            success = parentView.controller.updateRecord("director", values, "director_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Режиссер успешно сохранен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении режиссера",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}