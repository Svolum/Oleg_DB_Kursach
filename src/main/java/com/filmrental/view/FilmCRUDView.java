package com.filmrental.view;

import com.filmrental.controller.CRUDController;
import com.toedter.calendar.JYearChooser;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.Year;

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
    @Override
    protected void deleteSelectedRecord() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите фильм для удаления",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        Object idValue = model.getValueAt(modelRow, 0);
        String filmTitle = model.getValueAt(modelRow, 1).toString(); // Название фильма

        // Преобразуем ID в Integer
        Integer filmId;
        try {
            filmId = Integer.parseInt(idValue.toString());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: некорректный ID фильма",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Вы уверены, что хотите удалить фильм \"" + filmTitle + "\"?\n" +
                        "Это также удалит все связанные записи (актерские составы, прокаты и т.д.).",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String idColumn = getIDColumnName();
            String result = controller.deleteRecord(tableName, idColumn, filmId);

            switch (result) {
                case "SUCCESS":
                    JOptionPane.showMessageDialog(this,
                            "Фильм успешно удален",
                            "Успех",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadTableData();
                    break;

                case "NOT_FOUND":
                    JOptionPane.showMessageDialog(this,
                            "Фильм не найден в базе данных",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    loadTableData();
                    break;

                default:
                    if (result.startsWith("RESTRICT_")) {
                        // Показываем подробную информацию о связанных записях
                        showRestrictErrorDetails(result, tableName, idColumn, filmId, "фильм \"" + filmTitle + "\"");
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Ошибка при удалении фильма: " + result,
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                    }
                    break;
            }
        }
    }

    private void showRestrictErrorDetails(String errorCode, String tableName,
                                          String idColumn, Object idValue, String recordName) {
        // Получаем информацию о связанных записях
        java.util.List<String> relatedInfo = controller.getRelatedRecordsInfo(tableName, idColumn, idValue);

        // Создаем подробное сообщение
        StringBuilder message = new StringBuilder();
        message.append("Невозможно удалить ").append(recordName).append(".\n\n");
        message.append("Причина: фильм связан с другими записями в базе данных.\n\n");

        if (!relatedInfo.isEmpty()) {
            message.append("Связанные записи:\n");
            for (String info : relatedInfo) {
                message.append(info).append("\n");
            }
            message.append("\n");
        }

        message.append("Для удаления фильма сначала необходимо:\n");
        message.append("1. Удалить все прокаты этого фильма\n");
        message.append("2. Удалить актерские составы с этим фильмом\n");
        message.append("3. Удалить режиссерские составы с этим фильмом\n");
        message.append("4. Удалить связи фильма со студиями\n");
        message.append("\n");
        message.append("После этого можно будет удалить фильм.");

        JOptionPane.showMessageDialog(this,
                message.toString(),
                "Невозможно удалить фильм",
                JOptionPane.WARNING_MESSAGE);
    }
}



class FilmForm extends JDialog {
    private FilmCRUDView parentView;
    private Object[] record;
    private JTextField titleField, genreField, priceField;
    private JTextArea annotationArea;
    private JYearChooser yearChooser;

    public FilmForm(FilmCRUDView parent, Object[] record) {
        super(parent, record == null ? "Добавить фильм" : "Редактировать фильм", true);
        this.parentView = parent;
        this.record = record;
        initializeUI();
    }

    private void initializeUI() {
        setSize(550, 500);
        setLocationRelativeTo(parentView);
        setResizable(false);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Панель формы
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Информация о фильме"
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Название
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel titleLabel = new JLabel("Название:*");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(titleLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        titleField = new JTextField(25);
        titleField.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(titleField, gbc);

        // Жанр
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Жанр:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        genreField = new JTextField(25);
        genreField.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(genreField, gbc);

        // Год (JYearChooser)
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel yearLabel = new JLabel("Год:*");
        yearLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(yearLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;

        // Создаем JYearChooser для выбора года
        yearChooser = new JYearChooser();
        yearChooser.setFont(new Font("Arial", Font.PLAIN, 12));
        yearChooser.setMinimum(1888); // Первый фильм в истории
        yearChooser.setMaximum(Year.now().getValue()); // Текущий год

        // Настраиваем размер и внешний вид
        yearChooser.setPreferredSize(new Dimension(120, 25));

        // Добавляем кнопку для открытия полного календаря
        JPanel yearPanel = new JPanel(new BorderLayout(5, 0));
        yearPanel.add(yearChooser, BorderLayout.CENTER);

        JButton calendarButton = new JButton("📅");
        calendarButton.setFont(new Font("Arial", Font.PLAIN, 14));
        calendarButton.setToolTipText("Выбрать год из календаря");
        calendarButton.setPreferredSize(new Dimension(35, 25));
        calendarButton.addActionListener(e -> showFullCalendar());
        yearPanel.add(calendarButton, BorderLayout.EAST);

        formPanel.add(yearPanel, gbc);

        // Цена проката (только цифки)
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        JLabel priceLabel = new JLabel("Цена проката:*");
        priceLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(priceLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        priceField = new JTextField(25);
        priceField.setFont(new Font("Arial", Font.PLAIN, 12));
        // Валидация: только цифки и точка для десятичных
        priceField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                String text = priceField.getText();

                // Разрешаем цифки, точку, Backspace, Delete
                if (!Character.isDigit(c) && c != '.' && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep();
                    return;
                }

                // Проверяем, что точка только одна
                if (c == '.' && text.contains(".")) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep();
                    return;
                }

                // Проверяем, что после точки не больше 2 цифк
                if (c != '.' && text.contains(".")) {
                    int dotIndex = text.indexOf('.');
                    if (text.substring(dotIndex + 1).length() >= 2) {
                        e.consume();
                        Toolkit.getDefaultToolkit().beep();
                    }
                }
            }
        });
        formPanel.add(priceField, gbc);

        // Подсказка для цены
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel priceHint = new JLabel("Формат: 150.00 (руб/сутки)");
        priceHint.setFont(new Font("Arial", Font.ITALIC, 10));
        priceHint.setForeground(Color.GRAY);
        formPanel.add(priceHint, gbc);

        // Аннотация
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        JLabel annotationLabel = new JLabel("Аннотация:*");
        annotationLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(annotationLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        annotationArea = new JTextArea(5, 25);
        annotationArea.setFont(new Font("Arial", Font.PLAIN, 12));
        annotationArea.setLineWrap(true);
        annotationArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(annotationArea);
        formPanel.add(scrollPane, gbc);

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
        saveButton.addActionListener(e -> saveFilm());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Заполняем поля если редактирование
        if (record != null) {
            titleField.setText(record[1] != null ? record[1].toString() : "");
            genreField.setText(record[2] != null ? record[2].toString() : "");

            // Год
            if (record[3] != null) {
                try {
                    int year = Integer.parseInt(record[3].toString());
                    yearChooser.setYear(year);
                } catch (NumberFormatException e) {
                    yearChooser.setYear(Year.now().getValue());
                }
            }

            // Цена
            if (record[4] != null) {
                priceField.setText(record[4].toString());
            }

            annotationArea.setText(record[5] != null ? record[5].toString() : "");

            // Фокусируемся на первом поле
            titleField.selectAll();
            titleField.requestFocus();
        } else {
            // При добавлении устанавливаем текущий год и фокус на название
            yearChooser.setYear(Year.now().getValue());
            titleField.requestFocus();
        }

        // Добавляем обработчик нажатия Enter для сохранения
        titleField.addActionListener(e -> saveFilm());
        genreField.addActionListener(e -> saveFilm());
        priceField.addActionListener(e -> saveFilm());
        annotationArea.addCaretListener(e -> saveFilm());

        add(mainPanel);
    }

    private void showFullCalendar() {
        // Создаем диалог с полным календарем
        JDialog calendarDialog = new JDialog(this, "Выбор года", true);
        calendarDialog.setSize(400, 300);
        calendarDialog.setLocationRelativeTo(this);

        // Используем JYearChooser в отдельном окне для выбора года
        JPanel calendarPanel = new JPanel(new BorderLayout(10, 10));
        calendarPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Заголовок
        JLabel titleLabel = new JLabel("Выберите год выпуска фильма:", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        calendarPanel.add(titleLabel, BorderLayout.NORTH);

        // Большой JYearChooser для удобного выбора
        JYearChooser bigYearChooser = new JYearChooser();
        bigYearChooser.setFont(new Font("Arial", Font.BOLD, 16));
        bigYearChooser.setMinimum(1888);
        bigYearChooser.setMaximum(Year.now().getValue());
        bigYearChooser.setYear(yearChooser.getYear());
        bigYearChooser.setPreferredSize(new Dimension(150, 40));

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.add(bigYearChooser);
        calendarPanel.add(centerPanel, BorderLayout.CENTER);

        // Панель с быстрым выбором
        JPanel quickPanel = new JPanel(new GridLayout(1, 5, 10, 0));
        quickPanel.setBorder(BorderFactory.createTitledBorder("Быстрый выбор"));

        // Кнопки для быстрого выбора популярных годов
        int[] popularYears = {
                Year.now().getValue(), // Текущий год
                Year.now().getValue() - 1, // Прошлый год
                2020,
                2010,
                2000
        };

        String[] yearLabels = {
                "Текущий",
                "Прошлый",
                "2020-е",
                "2010-е",
                "2000-е"
        };

        for (int i = 0; i < popularYears.length; i++) {
            JButton yearButton = new JButton(yearLabels[i] + "\n(" + popularYears[i] + ")");
            yearButton.setFont(new Font("Arial", Font.PLAIN, 11));
            yearButton.setPreferredSize(new Dimension(70, 50));
            final int selectedYear = popularYears[i];
            yearButton.addActionListener(e -> {
                bigYearChooser.setYear(selectedYear);
            });
            quickPanel.add(yearButton);
        }

        calendarPanel.add(quickPanel, BorderLayout.SOUTH);

        // Кнопки диалога
        JPanel dialogButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton selectButton = new JButton("Выбрать");
        selectButton.setFont(new Font("Arial", Font.BOLD, 12));
        selectButton.setBackground(new Color(0, 120, 200));
        selectButton.setForeground(Color.WHITE);
        selectButton.addActionListener(e -> {
            yearChooser.setYear(bigYearChooser.getYear());
            calendarDialog.dispose();
        });

        JButton dialogCancelButton = new JButton("Отмена");
        dialogCancelButton.setFont(new Font("Arial", Font.PLAIN, 12));
        dialogCancelButton.addActionListener(e -> calendarDialog.dispose());

        dialogButtons.add(dialogCancelButton);
        dialogButtons.add(selectButton);

        // Основная панель календаря
        JPanel mainCalendarPanel = new JPanel(new BorderLayout());
        mainCalendarPanel.add(calendarPanel, BorderLayout.CENTER);
        mainCalendarPanel.add(dialogButtons, BorderLayout.SOUTH);

        calendarDialog.add(mainCalendarPanel);
        calendarDialog.setVisible(true);
    }

    private void saveFilm() {
        // Валидация
        String title = titleField.getText().trim();
        String genre = genreField.getText().trim();
        String priceText = priceField.getText().trim();
        String annotation = annotationArea.getText().trim();
        int year = yearChooser.getYear();

        if (title.isEmpty() || genre.isEmpty() || priceText.isEmpty() || annotation.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все обязательные поля (*)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);

            // Подсветка пустых полей
            highlightEmptyFields(title, genre, priceText, annotation);
            return;
        }

        // Проверка года
        if (year < 1888 || year > Year.now().getValue()) {
            JOptionPane.showMessageDialog(this,
                    "Год должен быть между 1888 и " + Year.now().getValue(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            yearChooser.setBackground(new Color(255, 230, 230));
            yearChooser.requestFocus();
            return;
        }

        // Проверка цены
        double price;
        try {
            price = Double.parseDouble(priceText);
            if (price <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Цена должна быть положительным числом",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                priceField.setBackground(new Color(255, 230, 230));
                priceField.requestFocus();
                return;
            }

            // Округляем до 2 знаков после запятой
            price = Math.round(price * 100.0) / 100.0;

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Цена должна быть числом (например: 150.00)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            priceField.setBackground(new Color(255, 230, 230));
            priceField.requestFocus();
            return;
        }

        // Сброс подсветки
        resetFieldBackgrounds();

        // Подготовка данных
        Object[] values = {
                title,
                genre,
                year,
                price,
                annotation
        };

        boolean success;

        if (record == null) {
            // Добавление нового фильма
            success = parentView.controller.addRecord("film", values);
        } else {
            // Редактирование существующего
            Object idValue = record[0];
            success = parentView.controller.updateRecord("film", values, "film_id", idValue);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    record == null ? "Фильм успешно добавлен" : "Фильм успешно обновлен",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            parentView.loadTableData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении фильма. Возможно, фильм с таким названием уже существует.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void highlightEmptyFields(String title, String genre, String priceText, String annotation) {
        resetFieldBackgrounds();

        if (title.isEmpty()) {
            titleField.setBackground(new Color(255, 230, 230));
            titleField.requestFocus();
        } else if (genre.isEmpty()) {
            genreField.setBackground(new Color(255, 230, 230));
            genreField.requestFocus();
        } else if (priceText.isEmpty()) {
            priceField.setBackground(new Color(255, 230, 230));
            priceField.requestFocus();
        } else if (annotation.isEmpty()) {
            annotationArea.setBackground(new Color(255, 230, 230));
            annotationArea.requestFocus();
        }
    }

    private void resetFieldBackgrounds() {
        titleField.setBackground(Color.WHITE);
        genreField.setBackground(Color.WHITE);
        priceField.setBackground(Color.WHITE);
        annotationArea.setBackground(Color.WHITE);
        yearChooser.setBackground(Color.WHITE);
    }
}