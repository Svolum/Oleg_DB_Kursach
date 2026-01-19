package com.filmrental.view;

import com.filmrental.controller.CRUDController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GroupOfFilmStudiosCRUDView extends CRUDView {

    public GroupOfFilmStudiosCRUDView() {
        super("group_of_film_studios");
    }

    @Override
    protected void openAddForm() {
        new GroupOfFilmStudiosForm(this, null).setVisible(true);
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
            new GroupOfFilmStudiosForm(this, record).setVisible(true);
        }
    }
}

class GroupOfFilmStudiosForm extends JDialog {
    private GroupOfFilmStudiosCRUDView parentView;
    private Object[] record;
    private JComboBox<String> filmCombo, studioCombo;

    public GroupOfFilmStudiosForm(GroupOfFilmStudiosCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить студию к фильму" : "Редактировать связь фильм-студия", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 200);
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

        // Студия
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Студия:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        studioCombo = new JComboBox<>();
        loadStudios();
        formPanel.add(studioCombo, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveGroup());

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

    private void loadStudios() {
        studioCombo.removeAllItems();
        CRUDController controller = new CRUDController();
        List<Object[]> studios = controller.getLookupValues("studio", "studio_id", "name", "country");

        for (Object[] studio : studios) {
            studioCombo.addItem(studio[0] + " - " + studio[1] + " (" + studio[2] + ")");
        }
    }

    private void saveGroup() {
        if (filmCombo.getSelectedItem() == null || studioCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Выберите фильм и студию",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Извлекаем ID из выпадающих списков
        String filmStr = filmCombo.getSelectedItem().toString();
        int filmId = Integer.parseInt(filmStr.split(" - ")[0]);

        String studioStr = studioCombo.getSelectedItem().toString();
        int studioId = Integer.parseInt(studioStr.split(" - ")[0]);

        Object[] values = {
                filmId,
                studioId
        };

        boolean success;

        if (record == null) {
            success = parentView.controller.addRecord("group_of_film_studios", values);
        } else {
            Object idValue = record[0];
            success = parentView.controller.updateRecord("group_of_film_studios", values, "group_of_film_studios_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Связь фильм-студия успешно сохранена",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении. Возможно, эта студия уже связана с этим фильмом.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}