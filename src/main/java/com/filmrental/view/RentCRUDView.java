package com.filmrental.view;

import com.filmrental.controller.CRUDController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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
    private JButton dateIssueButton, returnDateButton;

    public RentForm(RentCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить прокат" : "Редактировать прокат", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 350);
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
        JPanel dateIssuePanel = new JPanel(new BorderLayout(5, 0));
        dateIssueField = new JTextField(LocalDate.now().toString(), 15);
        dateIssueButton = new JButton("📅");
        dateIssueButton.setToolTipText("Выбрать дату");
        dateIssueButton.addActionListener(e -> showDatePicker(dateIssueField));
        dateIssuePanel.add(dateIssueField, BorderLayout.CENTER);
        dateIssuePanel.add(dateIssueButton, BorderLayout.EAST);
        formPanel.add(dateIssuePanel, gbc);

        // Дата возврата
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Дата возврата:*"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JPanel returnDatePanel = new JPanel(new BorderLayout(5, 0));
        returnDateField = new JTextField(LocalDate.now().plusDays(7).toString(), 15);
        returnDateButton = new JButton("📅");
        returnDateButton.setToolTipText("Выбрать дату");
        returnDateButton.addActionListener(e -> showDatePicker(returnDateField));
        returnDatePanel.add(returnDateField, BorderLayout.CENTER);
        returnDatePanel.add(returnDateButton, BorderLayout.EAST);
        formPanel.add(returnDatePanel, gbc);

        // Подсказка по формату даты
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel dateHint = new JLabel("Формат даты: YYYY-MM-DD (например: 2024-12-01)");
        dateHint.setFont(new Font("Arial", Font.ITALIC, 10));
        dateHint.setForeground(Color.GRAY);
        formPanel.add(dateHint, gbc);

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

        if (filmCombo.getItemCount() > 0) {
            filmCombo.setSelectedIndex(0);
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

        if (customerCombo.getItemCount() > 0) {
            customerCombo.setSelectedIndex(0);
        }
    }

    private void showDatePicker(JTextField targetField) {
        // Простой выбор даты через JOptionPane с JSpinner
        JPanel datePanel = new JPanel(new BorderLayout());

        // Создаем спиннеры для дня, месяца и года
        LocalDate currentDate;
        try {
            currentDate = LocalDate.parse(targetField.getText());
        } catch (DateTimeParseException e) {
            currentDate = LocalDate.now();
        }

        SpinnerNumberModel yearModel = new SpinnerNumberModel(
                currentDate.getYear(),
                2000,
                2100,
                1
        );
        JSpinner yearSpinner = new JSpinner(yearModel);

        SpinnerNumberModel monthModel = new SpinnerNumberModel(
                currentDate.getMonthValue(),
                1,
                12,
                1
        );
        JSpinner monthSpinner = new JSpinner(monthModel);

        SpinnerNumberModel dayModel = new SpinnerNumberModel(
                currentDate.getDayOfMonth(),
                1,
                31,
                1
        );
        JSpinner daySpinner = new JSpinner(dayModel);

        JPanel spinnersPanel = new JPanel(new GridLayout(1, 3, 5, 5));
        spinnersPanel.add(new JLabel("Год:"));
        spinnersPanel.add(yearSpinner);
        spinnersPanel.add(new JLabel("Месяц:"));
        spinnersPanel.add(monthSpinner);
        spinnersPanel.add(new JLabel("День:"));
        spinnersPanel.add(daySpinner);

        datePanel.add(spinnersPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this,
                datePanel,
                "Выберите дату",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            int year = (int) yearSpinner.getValue();
            int month = (int) monthSpinner.getValue();
            int day = (int) daySpinner.getValue();

            try {
                LocalDate selectedDate = LocalDate.of(year, month, day);
                targetField.setText(selectedDate.toString());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Некорректная дата",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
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

        // Извлекаем ID из выпадающих списков
        String filmStr = filmCombo.getSelectedItem().toString();
        int filmId;
        try {
            filmId = Integer.parseInt(filmStr.split(" - ")[0]);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: некорректный ID фильма",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String customerStr = customerCombo.getSelectedItem().toString();
        int customerId;
        try {
            customerId = Integer.parseInt(customerStr.split(" - ")[0]);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: некорректный ID клиента",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Парсим даты
        Date dateOfIssue;
        Date returnDate;
        try {
            dateOfIssue = Date.valueOf(dateIssueField.getText().trim());
            returnDate = Date.valueOf(returnDateField.getText().trim());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Некорректный формат даты. Используйте YYYY-MM-DD",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Проверяем, что дата возврата позже даты выдачи
        if (!returnDate.after(dateOfIssue)) {
            JOptionPane.showMessageDialog(this,
                    "Дата возврата должна быть позже даты выдачи",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Подготовка данных - ВАЖНО: преобразуем в java.sql.Date
        Object[] values = {
                filmId,
                customerId,
                dateOfIssue,  // java.sql.Date
                returnDate    // java.sql.Date
        };

        boolean success;

        if (record == null) {
            success = parentView.controller.addRecord("rent", values);
        } else {
            Object idValue = record[0];
            int rentId;
            try {
                rentId = Integer.parseInt(idValue.toString());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка: некорректный ID проката",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            success = parentView.controller.updateRecord("rent", values, "rent_id", rentId);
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
                    "Ошибка при сохранении проката. Возможно, этот фильм уже выдан этому клиенту.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}