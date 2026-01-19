package com.filmrental.view;

import com.filmrental.controller.CRUDController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DirectingStaffCRUDView extends CRUDView {

    public DirectingStaffCRUDView() {
        super("directing_staff");
    }

    @Override
    protected void openAddForm() {
        new DirectingStaffForm(this, null).setVisible(true);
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
            new DirectingStaffForm(this, record).setVisible(true);
        }
    }
}

class DirectingStaffForm extends JDialog {
    private DirectingStaffCRUDView parentView;
    private Object[] record;
    private JComboBox<String> filmCombo, directorCombo;

    public DirectingStaffForm(DirectingStaffCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить режиссерский состав" : "Редактировать режиссерский состав", true);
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

        // Режиссер
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Режиссер:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        directorCombo = new JComboBox<>();
        loadDirectors();
        formPanel.add(directorCombo, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveDirectingStaff());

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

    private void loadDirectors() {
        directorCombo.removeAllItems();
        CRUDController controller = new CRUDController();
        List<Object[]> directors = controller.getLookupValues("director", "director_id",
                "director_name", "director_lastname");

        for (Object[] director : directors) {
            directorCombo.addItem(director[0] + " - " + director[1] + " " + director[2]);
        }
    }

    private void saveDirectingStaff() {
        if (filmCombo.getSelectedItem() == null || directorCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Выберите фильм и режиссера",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Извлекаем ID из выпадающих списков
        String filmStr = filmCombo.getSelectedItem().toString();
        int filmId = Integer.parseInt(filmStr.split(" - ")[0]);

        String directorStr = directorCombo.getSelectedItem().toString();
        int directorId = Integer.parseInt(directorStr.split(" - ")[0]);

        Object[] values = {
                filmId,
                directorId
        };

        boolean success;

        if (record == null) {
            success = parentView.controller.addRecord("directing_staff", values);
        } else {
            Object idValue = record[0];
            success = parentView.controller.updateRecord("directing_staff", values, "directing_staff_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Режиссерский состав успешно сохранен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении. Возможно, этот режиссер уже в составе этого фильма.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}