package com.filmrental.view;

import com.filmrental.controller.CRUDController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CastCRUDView extends CRUDView {

    public CastCRUDView() {
        super("cast");
    }

    @Override
    protected void openAddForm() {
        new CastForm(this, null).setVisible(true);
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
            new CastForm(this, record).setVisible(true);
        }
    }
}

class CastForm extends JDialog {
    private CastCRUDView parentView;
    private Object[] record;
    private JComboBox<String> filmCombo, actorCombo;
    private JCheckBox mainRoleCheckBox;

    public CastForm(CastCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить актерский состав" : "Редактировать актерский состав", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 250);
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

        // Актер
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Актер:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        actorCombo = new JComboBox<>();
        loadActors();
        formPanel.add(actorCombo, gbc);

        // Главная роль
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Главная роль:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainRoleCheckBox = new JCheckBox("Да");
        formPanel.add(mainRoleCheckBox, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveCast());

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        if (record != null) {
            // Для редактирования нужно установить выбранные значения
            // (в реальном приложении нужно маппинг по ID)
        }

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

    private void loadActors() {
        actorCombo.removeAllItems();
        CRUDController controller = new CRUDController();
        List<Object[]> actors = controller.getLookupValues("actor", "actor_id",
                "actor_name", "actor_lastname");

        for (Object[] actor : actors) {
            actorCombo.addItem(actor[0] + " - " + actor[1] + " " + actor[2]);
        }
    }

    private void saveCast() {
        if (filmCombo.getSelectedItem() == null || actorCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Выберите фильм и актера",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Извлекаем ID из выпадающих списков
        String filmStr = filmCombo.getSelectedItem().toString();
        int filmId = Integer.parseInt(filmStr.split(" - ")[0]);

        String actorStr = actorCombo.getSelectedItem().toString();
        int actorId = Integer.parseInt(actorStr.split(" - ")[0]);

        Object[] values = {
                filmId,
                actorId,
                mainRoleCheckBox.isSelected()
        };

        boolean success;

        if (record == null) {
            success = parentView.controller.addRecord("cast", values);
        } else {
            Object idValue = record[0];
            success = parentView.controller.updateRecord("cast", values, "cast_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Актерский состав успешно сохранен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении. Возможно, этот актер уже в составе этого фильма.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}