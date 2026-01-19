package com.filmrental.view;

import com.filmrental.controller.CRUDController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class RentCRUDView extends CRUDView {

    public RentCRUDView() {
        super("rent");
    }

    @Override
    protected void openAddForm() {
        new RentForm(this, null).setVisible(true);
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
            new RentForm(this, record).setVisible(true);
        }
    }
}

class RentForm extends JDialog {
    private RentCRUDView parentView;
    private Object[] record;
    private JComboBox<String> filmCombo, customerCombo;
    private JTextField dateIssueField, returnDateField;

    public RentForm(RentCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить прокат" : "Редактировать прокат", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 300);
        setLocationRelativeTo(parentView);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Фильм
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Фильм:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        filmCombo = new JComboBox<>();
        loadFilms();
        formPanel.add(filmCombo, gbc);

        // Клиент
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Клиент:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        customerCombo = new JComboBox<>();
        loadCustomers();
        formPanel.add(customerCombo, gbc);

        // Дата выдачи
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Дата выдачи:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        dateIssueField = new JTextField(LocalDate.now().toString());
        formPanel.add(dateIssueField, gbc);

        // Дата возврата
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Дата возврата:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        returnDateField = new JTextField(LocalDate.now().plusDays(7).toString());
        formPanel.add(returnDateField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveRent());

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadFilms() {
        filmCombo.removeAllItems();
        CRUDController controller = new CRUDController();
        List<Object[]> films = controller.getLookupValues("film", "film_id", "title");

        for (Object[] film : films) {
            filmCombo.addItem(film[0] + " - " + film[1]);
        }
    }

    private void loadCustomers() {
        customerCombo.removeAllItems();
        CRUDController controller = new CRUDController();
        List<Object[]> customers = controller.getLookupValues("customer", "customer_id",
                "customer_name", "customer_lastname");

        for (Object[] customer : customers) {
            customerCombo.addItem(customer[0] + " - " + customer[1] + " " + customer[2]);
        }
    }

    private void saveRent() {
        if (filmCombo.getSelectedItem() == null || customerCombo.getSelectedItem() == null ||
                dateIssueField.getText().trim().isEmpty() || returnDateField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Заполните все обязательные поля (*)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            LocalDate.parse(dateIssueField.getText());
            LocalDate.parse(returnDateField.getText());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Некорректный формат даты. Используйте YYYY-MM-DD",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Извлекаем ID из выпадающих списков
        String filmStr = filmCombo.getSelectedItem().toString();
        int filmId = Integer.parseInt(filmStr.split(" - ")[0]);

        String customerStr = customerCombo.getSelectedItem().toString();
        int customerId = Integer.parseInt(customerStr.split(" - ")[0]);

        Object[] values = {
                filmId,
                customerId,
                dateIssueField.getText().trim(),
                returnDateField.getText().trim()
        };

        boolean success;

        if (record == null) {
            success = parentView.controller.addRecord("rent", values);
        } else {
            Object idValue = record[0];
            success = parentView.controller.updateRecord("rent", values, "rent_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Прокат успешно сохранен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении проката",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}