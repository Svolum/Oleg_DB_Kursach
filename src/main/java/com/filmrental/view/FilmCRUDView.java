package com.filmrental.view;

import com.filmrental.controller.CRUDController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FilmCRUDView extends CRUDView {

    public FilmCRUDView() {
        super("film");
    }

    @Override
    protected void openAddForm() {
        new FilmForm(this, null).setVisible(true);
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
            new FilmForm(this, record).setVisible(true);
        }
    }
}

class FilmForm extends JDialog {
    private FilmCRUDView parentView;
    private Object[] record;
    private JTextField titleField, genreField, yearField, priceField;
    private JTextArea annotationArea;

    public FilmForm(FilmCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить фильм" : "Редактировать фильм", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 400);
        setLocationRelativeTo(parentView);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Поля формы
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Название
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Название:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        titleField = new JTextField(20);
        formPanel.add(titleField, gbc);

        // Жанр
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Жанр:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        genreField = new JTextField(20);
        formPanel.add(genreField, gbc);

        // Год
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Год:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        yearField = new JTextField(20);
        formPanel.add(yearField, gbc);

        // Цена
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Цена проката:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        priceField = new JTextField(20);
        formPanel.add(priceField, gbc);

        // Аннотация
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(new JLabel("Аннотация:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        annotationArea = new JTextArea(5, 20);
        JScrollPane scrollPane = new JScrollPane(annotationArea);
        formPanel.add(scrollPane, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveFilm());

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Заполняем поля если редактирование
        if (record != null) {
            titleField.setText(record[1] != null ? record[1].toString() : "");
            genreField.setText(record[2] != null ? record[2].toString() : "");
            yearField.setText(record[3] != null ? record[3].toString() : "");
            priceField.setText(record[4] != null ? record[4].toString() : "");
            annotationArea.setText(record[5] != null ? record[5].toString() : "");
        }

        add(mainPanel);
    }

    private void saveFilm() {
        // Валидация
        if (titleField.getText().trim().isEmpty() ||
                genreField.getText().trim().isEmpty() ||
                yearField.getText().trim().isEmpty() ||
                priceField.getText().trim().isEmpty() ||
                annotationArea.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Заполните все обязательные поля (*)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Integer.parseInt(yearField.getText());
            Double.parseDouble(priceField.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Год должен быть числом, цена - десятичным числом",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Object[] values = {
                titleField.getText().trim(),
                genreField.getText().trim(),
                Integer.parseInt(yearField.getText().trim()),
                Double.parseDouble(priceField.getText().trim()),
                annotationArea.getText().trim()
        };

        CRUDController controller = parentView.controller;
        boolean success;

        if (record == null) {
            success = controller.addRecord("film", values);
        } else {
            Object idValue = record[0];
            success = controller.updateRecord("film", values, "film_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Фильм успешно сохранен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении фильма",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}