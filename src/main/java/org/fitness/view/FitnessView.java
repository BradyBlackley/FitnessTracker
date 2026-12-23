package org.fitness.view;

import org.fitness.config.ApplicationVersion;
import org.fitness.models.Failure;
import org.fitness.models.SetEntry;
import org.fitness.models.exercise.Exercise;
import org.fitness.models.exercise.ExerciseType;
import org.fitness.models.health.BodyCompositionEntry;
import org.fitness.service.FitnessService;
import org.fitness.view.components.WeightChartPanel;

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

    private final DefaultTableModel entriesTableModel;
    private final JTable entriesTable;
    private final JButton refreshButton;

    private final JTextField bodyDateField;
    private final JTextField bodyWeightField;
    private final JTextField bodyFatField;

    private final JButton saveBodyButton;
    private final JButton refreshBodyButton;

    private final DefaultTableModel bodyTableModel;
    private final JTable bodyTable;
    private final WeightChartPanel weightChartPanel;

    public FitnessView(FitnessService fitnessService) {

        this.fitnessService = Objects.requireNonNull(fitnessService);

        setTitle("Fitness Tracker v" + ApplicationVersion.getVersion());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 750);
        setMinimumSize(new Dimension(650, 600));
        setLocationRelativeTo(null);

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
        refreshButton = new JButton("Refresh");

        entriesTableModel = createTableModel(
                "Exercise",
                "Set",
                "Reps",
                "Weight",
                "Failure"
        );

        entriesTable = new JTable(entriesTableModel);
        configureTable(entriesTable);
        weightChartPanel = new WeightChartPanel();

        bodyDateField = new JTextField(LocalDate.now().toString());
        bodyWeightField = new JTextField();
        bodyFatField = new JTextField();

        saveBodyButton = new JButton("Save Body Composition");
        refreshBodyButton = new JButton("Refresh");

        bodyTableModel = createTableModel(
                "Date",
                "Weight (lbs)",
                "Body Fat (%)"
        );

        bodyTable = new JTable(bodyTableModel);
        configureTable(bodyTable);

        initializeComponents();
        initializeListeners();

        updateExerciseOptions();
        updateFailureFields();

        loadTodaysEntries();
        loadBodyCompositionEntries();
    }

    private DefaultTableModel createTableModel(String... columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void configureTable(JTable table) {

        table.setRowHeight(25);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
    }

    private void initializeComponents() {

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab(
                "Today's Workout Tracker",
                createWorkoutPanel()
        );

        tabbedPane.addTab(
                "Body Composition",
                createBodyCompositionPanel()
        );

        add(tabbedPane);
    }

    private JPanel createWorkoutPanel() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JPanel formPanel = new JPanel(new GridBagLayout());

        formPanel.setBorder(
                BorderFactory.createTitledBorder("New Workout Entry")
        );

        GridBagConstraints gbc = createGridConstraints();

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

        addRow(formPanel, gbc, row++,
                "Date (YYYY-MM-DD):", dateField);

        addRow(formPanel, gbc, row++,
                "Muscle Group:", muscleGroupComboBox);

        addRow(formPanel, gbc, row++,
                "Exercise:", exerciseComboBox);

        addRow(formPanel, gbc, row++,
                "Set Number:", setField);

        addRow(formPanel, gbc, row++,
                "Repetitions:", repetitionsField);

        addRow(formPanel, gbc, row++,
                "Weight (blank = bodyweight):", weightField);

        addRow(formPanel, gbc, row++,
                "Failure:", failureCheckBox);

        addRow(formPanel, gbc, row++,
                "Failure Set:", failureSetField);

        addRow(formPanel, gbc, row++,
                "Failure Repetition:", failureRepetitionField);

        addButtonRow(formPanel, gbc, row, saveButton);

        mainPanel.add(formPanel, BorderLayout.NORTH);

        JPanel entriesPanel = new JPanel(new BorderLayout(5, 5));

        entriesPanel.setBorder(
                BorderFactory.createTitledBorder("Today's Entries")
        );

        entriesPanel.add(
                new JScrollPane(entriesTable),
                BorderLayout.CENTER
        );

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.add(refreshButton);

        entriesPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(entriesPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createBodyCompositionPanel() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JPanel formPanel = new JPanel(new GridBagLayout());

        formPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "New Body Composition Entry"
                )
        );

        GridBagConstraints gbc = createGridConstraints();

        int row = 0;

        addRow(
                formPanel,
                gbc,
                row++,
                "Date (YYYY-MM-DD):",
                bodyDateField
        );

        addRow(
                formPanel,
                gbc,
                row++,
                "Body Weight (lbs):",
                bodyWeightField
        );

        addRow(
                formPanel,
                gbc,
                row++,
                "Body Fat (%):",
                bodyFatField
        );

        addButtonRow(
                formPanel,
                gbc,
                row,
                saveBodyButton
        );

        mainPanel.add(formPanel, BorderLayout.NORTH);

        JPanel historyPanel = new JPanel(
                new BorderLayout(5, 5)
        );

        historyPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Body Composition - Last 14 Days"
                )
        );

        historyPanel.add(
                new JScrollPane(bodyTable),
                BorderLayout.CENTER
        );

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.add(refreshBodyButton);

        historyPanel.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        JPanel chartPanel = new JPanel(new BorderLayout());

        chartPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Body Weight - Last 14 Days"
                )
        );

        chartPanel.add(
                weightChartPanel,
                BorderLayout.CENTER
        );

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                historyPanel,
                chartPanel
        );

        splitPane.setResizeWeight(0.5);
        splitPane.setDividerSize(8);

        historyPanel.setMinimumSize(new Dimension(300, 120));
        chartPanel.setMinimumSize(new Dimension(300, 160));

        mainPanel.add(
                splitPane,
                BorderLayout.CENTER
        );

        return mainPanel;
    }

    private GridBagConstraints createGridConstraints() {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        return gbc;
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

    private void addButtonRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            JButton button) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1;

        panel.add(button, gbc);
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

        saveBodyButton.addActionListener(
                e -> saveBodyCompositionEntry()
        );

        refreshBodyButton.addActionListener(
                e -> loadBodyCompositionEntries()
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

            LocalDate localDate = LocalDate.parse(
                    dateField.getText().trim()
            );

            SetEntry entry = new SetEntry();

            entry.setDate(toDate(localDate));

            entry.setExercise(
                    (Exercise) exerciseComboBox.getSelectedItem()
            );

            entry.setSet(
                    Integer.parseInt(setField.getText().trim())
            );

            entry.setRepetitions(
                    Integer.parseInt(repetitionsField.getText().trim())
            );

            String weightInput = weightField.getText().trim();

            entry.setWeight(
                    weightInput.isEmpty()
                            ? null
                            : Double.valueOf(weightInput)
            );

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

            fitnessService.saveSetEntry(entry);

            resetFields();

            loadTodaysEntries();

            showSuccess("Workout entry saved successfully!");

        } catch (DateTimeParseException e) {

            showError("Please enter a valid workout date.");

        } catch (NumberFormatException e) {

            showError("Please enter valid workout numbers.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (UncheckedIOException e) {

            showError("Unable to save workout: " + e.getMessage());
        }
    }

    private void saveBodyCompositionEntry() {

        try {

            LocalDate localDate = LocalDate.parse(
                    bodyDateField.getText().trim()
            );

            Double weight = Double.valueOf(
                    bodyWeightField.getText().trim()
            );

            Double bodyFat = Double.valueOf(
                    bodyFatField.getText().trim()
            );

            BodyCompositionEntry entry =
                    new BodyCompositionEntry();

            entry.setDate(toDate(localDate));
            entry.setWeightInLbs(weight);
            entry.setBodyFatPercentage(bodyFat);

            fitnessService.saveBodyCompositionEntry(entry);

            loadBodyCompositionEntries();

            bodyWeightField.setText("");
            bodyFatField.setText("");

            showSuccess(
                    "Body composition entry saved successfully!"
            );

        } catch (DateTimeParseException e) {

            showError(
                    "Please enter a valid date in YYYY-MM-DD format."
            );

        } catch (NumberFormatException e) {

            showError(
                    "Please enter valid numbers for weight and body fat."
            );

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (UncheckedIOException e) {

            showError(
                    "Unable to save body composition: " + e.getMessage()
            );
        }
    }

    private void loadTodaysEntries() {

        try {

            List<SetEntry> entries =
                    fitnessService.getSetEntries();

            LocalDate today = LocalDate.now();

            entriesTableModel.setRowCount(0);

            for (SetEntry entry : entries) {

                LocalDate entryDate = toLocalDate(
                        entry.getDate()
                );

                if (!entryDate.equals(today)) {
                    continue;
                }

                String exercise =
                        entry.getExercise().getName();

                String weight = entry.getWeight() == null
                        ? "Bodyweight"
                        : entry.getWeight() + " lbs";

                String failure = entry.getFailure() == null
                        ? "No"
                        : "Yes (Rep " +
                        entry.getFailure().getRepetition() +
                          ")";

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

    private void loadBodyCompositionEntries() {

        try {

            List<BodyCompositionEntry> entries =
                    fitnessService.getBodyCompositionEntries();

            LocalDate today = LocalDate.now();

            LocalDate startDate = today.minusDays(13);

            List<BodyCompositionEntry> recentEntries = entries.stream()
                    .filter(entry -> {

                        LocalDate date = toLocalDate(
                                entry.getDate()
                        );

                        return !date.isBefore(startDate)
                                && !date.isAfter(today);
                    })
                    .sorted(
                            (a, b) -> a.getDate().compareTo(b.getDate())
                    )
                    .toList();

            bodyTableModel.setRowCount(0);

            for (int i = recentEntries.size() - 1; i >= 0; i--) {

                BodyCompositionEntry entry = recentEntries.get(i);

                bodyTableModel.addRow(new Object[]{
                        toLocalDate(entry.getDate()),
                        entry.getWeightInLbs(),
                        entry.getBodyFatPercentage()
                });
            }
            
            weightChartPanel.setEntries(recentEntries);

        } catch (Exception e) {

            showError(
                    "Unable to load body composition entries: "
                            + e.getMessage()
            );
        }
    }

    private Date toDate(LocalDate date) {

        return Date.from(
                date.atStartOfDay(
                        ZoneId.systemDefault()
                ).toInstant()
        );
    }

    private LocalDate toLocalDate(Date date) {

        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private void resetFields() {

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

    private void showSuccess(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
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