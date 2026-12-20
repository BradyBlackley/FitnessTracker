package org.fitness.view;

import org.fitness.models.Failure;
import org.fitness.models.SetEntry;
import org.fitness.models.exercise.Exercise;
import org.fitness.models.exercise.ExerciseType;
import org.fitness.service.FitnessService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class FitnessView extends JFrame {

    private final FitnessService fitnessService;

    // Entry form components
    private final JTextField dateField;
    private final JComboBox<ExerciseType> muscleGroupComboBox;
    private final JComboBox<Exercise> exerciseComboBox;

    private final JTextField setField;
    private final JTextField repetitionsField;
    private final JTextField weightField;

    private final JCheckBox failureCheckBox;
    private final JTextField failureSetField;
    private final JTextField failureRepetitionField;

    private final JButton saveButton;

    // Today's entries components
    private final DefaultTableModel entriesTableModel;
    private final JTable entriesTable;
    private final JButton refreshButton;

    public FitnessView(FitnessService fitnessService) {

        this.fitnessService = Objects.requireNonNull(fitnessService);

        setTitle("Fitness Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 750);
        setMinimumSize(new Dimension(650, 600));
        setLocationRelativeTo(null);

        // Initialize entry form components
        dateField = new JTextField(LocalDate.now().toString());

        muscleGroupComboBox = new JComboBox<>(ExerciseType.values());
        exerciseComboBox = new JComboBox<>();

        setField = new JTextField("1");
        repetitionsField = new JTextField();
        weightField = new JTextField();

        failureCheckBox = new JCheckBox("Failure occurred");

        failureSetField = new JTextField();
        failureRepetitionField = new JTextField();

        saveButton = new JButton("Save Entry");

        // Initialize today's entries table
        String[] columns = {
                "Exercise",
                "Set",
                "Reps",
                "Weight",
                "Failure"
        };

        entriesTableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        entriesTable = new JTable(entriesTableModel);
        entriesTable.setRowHeight(25);
        entriesTable.setFillsViewportHeight(true);

        refreshButton = new JButton("Refresh Entries");

        // Initialize UI
        initializeComponents();
        initializeListeners();

        updateExerciseOptions();
        updateFailureFields();

        // Load previously saved entries
        loadTodaysEntries();
    }

    private void initializeComponents() {

        // Main layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        // Entry form
        JPanel formPanel = new JPanel(new GridBagLayout());

        formPanel.setBorder(
                BorderFactory.createTitledBorder("New Workout Entry")
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Display friendly exercise names
        exerciseComboBox.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list,
                        value,
                        index,
                        isSelected,
                        cellHasFocus
                );

                if (value instanceof Exercise exercise) {
                    setText(exercise.getName());
                }

                return this;
            }
        });

        int row = 0;

        addRow(
                formPanel, gbc, row++,
                "Date (YYYY-MM-DD):", dateField
        );

        addRow(
                formPanel, gbc, row++,
                "Muscle Group:", muscleGroupComboBox
        );

        addRow(
                formPanel, gbc, row++,
                "Exercise:", exerciseComboBox
        );

        addRow(
                formPanel, gbc, row++,
                "Set Number:", setField
        );

        addRow(
                formPanel, gbc, row++,
                "Repetitions:", repetitionsField
        );

        addRow(
                formPanel, gbc, row++,
                "Weight (blank = bodyweight):", weightField
        );

        addRow(
                formPanel, gbc, row++,
                "Failure:", failureCheckBox
        );

        addRow(
                formPanel, gbc, row++,
                "Failure Set:", failureSetField
        );

        addRow(
                formPanel, gbc, row++,
                "Failure Repetition:", failureRepetitionField
        );

        // Save button
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1;

        formPanel.add(saveButton, gbc);

        // Add entry form to top
        mainPanel.add(formPanel, BorderLayout.NORTH);

        // Today's entries section
        JPanel entriesPanel = new JPanel(new BorderLayout(5, 5));

        entriesPanel.setBorder(
                BorderFactory.createTitledBorder("Today's Entries")
        );

        // Table
        JScrollPane scrollPane = new JScrollPane(entriesTable);

        entriesPanel.add(scrollPane, BorderLayout.CENTER);

        // Refresh button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttonPanel.add(refreshButton);

        entriesPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Add today's entries beneath the form
        mainPanel.add(entriesPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void addRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JComponent component) {

        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(component, gbc);
    }

    private void initializeListeners() {

        muscleGroupComboBox.addActionListener(
                e -> updateExerciseOptions()
        );

        failureCheckBox.addActionListener(
                e -> updateFailureFields()
        );

        saveButton.addActionListener(
                e -> saveEntry()
        );

        refreshButton.addActionListener(
                e -> loadTodaysEntries()
        );
    }

    private void updateExerciseOptions() {

        ExerciseType selectedType =
                (ExerciseType) muscleGroupComboBox.getSelectedItem();

        exerciseComboBox.removeAllItems();

        if (selectedType == null) {
            return;
        }

        for (Exercise exercise :
                selectedType.getExerciseClass().getEnumConstants()) {

            exerciseComboBox.addItem(exercise);
        }
    }

    private void updateFailureFields() {

        boolean enabled = failureCheckBox.isSelected();

        failureSetField.setEnabled(enabled);
        failureRepetitionField.setEnabled(enabled);

        if (!enabled) {
            failureSetField.setText("");
            failureRepetitionField.setText("");
        }
    }

    private void saveEntry() {

        try {

            // Parse workout date
            LocalDate localDate = LocalDate.parse(
                    dateField.getText().trim()
            );

            Date date = Date.from(
                    localDate.atStartOfDay(
                            ZoneId.systemDefault()
                    ).toInstant()
            );

            // Create workout entry
            SetEntry entry = new SetEntry();

            entry.setDate(date);

            entry.setExercise(
                    (Exercise) exerciseComboBox.getSelectedItem()
            );

            entry.setSet(
                    Integer.parseInt(setField.getText().trim())
            );

            entry.setRepetitions(
                    Integer.parseInt(repetitionsField.getText().trim())
            );

            // Weight is optional for bodyweight exercises
            String weightInput = weightField.getText().trim();

            Double weight = weightInput.isEmpty()
                    ? null
                    : Double.valueOf(weightInput);

            entry.setWeight(weight);

            // Optional failure information
            if (failureCheckBox.isSelected()) {

                Failure failure = new Failure();

                failure.setSet(
                        Integer.parseInt(
                                failureSetField.getText().trim()
                        )
                );

                failure.setRepetition(
                        Integer.parseInt(
                                failureRepetitionField.getText().trim()
                        )
                );

                entry.setFailure(failure);
            }

            // Service validates and saves the entry
            fitnessService.saveEntry(entry);

            // Prepare form for next entry
            resetFields();

            // Refresh today's entries
            loadTodaysEntries();

            // Success message
            JOptionPane.showMessageDialog(
                    this,
                    "Workout entry saved successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (DateTimeParseException e) {

            showError(
                    "Please enter a valid date in YYYY-MM-DD format."
            );

        } catch (NumberFormatException e) {

            showError(
                    "Please enter valid numbers for sets, repetitions, and weight."
            );

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (UncheckedIOException e) {

            showError(
                    "Unable to save workout: " + e.getMessage()
            );
        }
    }

    private void loadTodaysEntries() {

        try {

            List<SetEntry> entries = fitnessService.getEntries();

            LocalDate today = LocalDate.now();

            // Clear existing rows
            entriesTableModel.setRowCount(0);

            for (SetEntry entry : entries) {

                LocalDate entryDate = entry.getDate()
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                // Only include today's workouts
                if (!entryDate.equals(today)) {
                    continue;
                }

                // Friendly exercise name
                String exercise = entry.getExercise().getName();

                // Weight formatting
                String weight = entry.getWeight() == null
                        ? "Bodyweight"
                        : entry.getWeight() + " lbs";

                // Failure formatting
                String failure = entry.getFailure() == null
                        ? "No"
                        : "Yes (Rep " +
                        entry.getFailure().getRepetition() +
                          ")";

                // Add row to table
                entriesTableModel.addRow(new Object[]{
                        exercise,
                        entry.getSet(),
                        entry.getRepetitions(),
                        weight,
                        failure
                });
            }

        } catch (Exception e) {

            showError(
                    "Unable to load today's entries: " + e.getMessage()
            );
        }
    }

    private void resetFields() {

        // Keep date and exercise selected
        // so the next set can be entered quickly.

        int currentSet = Integer.parseInt(
                setField.getText().trim()
        );

        setField.setText(
                String.valueOf(currentSet + 1)
        );

        repetitionsField.setText("");
        weightField.setText("");

        failureCheckBox.setSelected(false);
        updateFailureFields();

        repetitionsField.requestFocusInWindow();
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Fitness Tracker Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}