package com.mycompany.open_ended_lab;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * TODO List App with Save/Load functionality, date picker, update, and clear-all.
 */
public class ToDoApp extends JFrame {

    private DefaultListModel<Task> listModel = new DefaultListModel<>();
    private JList<Task> taskList = new JList<>(listModel);
    private List<Task> tasks = new ArrayList<>();

    private JTextField titleField = new JTextField();
    private JTextField descField = new JTextField();
    private JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Work", "Study", "Personal"});
    private JComboBox<String> priorityBox = new JComboBox<>(new String[]{"HIGH", "MEDIUM", "LOW"});
    private JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());

    // Buttons
    private JButton addBtn = new JButton("➕ Add Task");
    private JButton updateBtn = new JButton("✏️ Update Task");
    private JButton delBtn = new JButton("🗑 Delete Task");
    private JButton markBtn = new JButton("✅ Mark Completed");
    private JButton clearBtn = new JButton("🧹 Clear All");
    private JButton saveBtn = new JButton("💾 Save Now");

    private static final String SAVE_FILE = "tasks.dat";

    public ToDoApp() {
        super("TODO List App - Persistent Swing Version");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 500);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 248, 255));

        // Format date spinner
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);

        // ----- Left Input Panel -----
        JPanel inputPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("➕ Add / Edit Task"));
        inputPanel.setBackground(new Color(224, 255, 255));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font btnFont = new Font("Segoe UI", Font.BOLD, 12);

        Color btnBlue = new Color(70, 130, 180);
        Color btnRed = new Color(220, 20, 60);
        Color btnGreen = new Color(60, 179, 113);
        Color btnOrange = new Color(255, 165, 0);
        Color btnGray = new Color(119, 136, 153);

        // Setup button styles
        JButton[] allBtns = {addBtn, updateBtn, delBtn, markBtn, clearBtn, saveBtn};
        Color[] colors = {btnBlue, btnOrange, btnRed, btnGreen, btnGray, btnBlue};
        for (int i = 0; i < allBtns.length; i++) {
            allBtns[i].setBackground(colors[i]);
            allBtns[i].setForeground(Color.WHITE);
            allBtns[i].setFont(btnFont);
        }

        inputPanel.add(new JLabel("Title:")).setFont(labelFont);
        inputPanel.add(titleField);
        inputPanel.add(new JLabel("Description:")).setFont(labelFont);
        inputPanel.add(descField);
        inputPanel.add(new JLabel("Category:")).setFont(labelFont);
        inputPanel.add(categoryBox);
        inputPanel.add(new JLabel("Priority:")).setFont(labelFont);
        inputPanel.add(priorityBox);
        inputPanel.add(new JLabel("Due Date (yyyy-MM-dd):")).setFont(labelFont);
        inputPanel.add(dateSpinner);

        inputPanel.add(addBtn);
        inputPanel.add(updateBtn);
        inputPanel.add(delBtn);
        inputPanel.add(markBtn);
        inputPanel.add(clearBtn);
        inputPanel.add(saveBtn);

        // ----- Right Panel (List) -----
        taskList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        taskList.setBackground(new Color(255, 250, 240));
        taskList.setSelectionBackground(new Color(173, 216, 230));

        // Custom cell renderer to show completed tasks in green
        taskList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Task t) {
                    if (t.isCompleted()) {
                        label.setForeground(new Color(0, 128, 0)); // green
                        label.setText(t.getTitle() + " - (Completed)");
                    } else {
                        label.setForeground(Color.BLACK);
                        label.setText(t.getTitle() + " (" + t.getCategory() + ", " + t.getPriority()
                                + ", Due: " + t.getDueDate() + ")");
                    }
                }
                return label;
            }
        });

        JScrollPane scroll = new JScrollPane(taskList);
        scroll.setBorder(BorderFactory.createTitledBorder("📋 Tasks"));

        add(inputPanel, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);

        // --- Button Listeners ---
        addBtn.addActionListener(e -> addTask());
        updateBtn.addActionListener(e -> updateTask());
        delBtn.addActionListener(e -> deleteTask());
        markBtn.addActionListener(e -> markCompleted());
        clearBtn.addActionListener(e -> clearAll());
        saveBtn.addActionListener(e -> saveTasksToFile());

        // Load saved tasks on startup
        loadTasksFromFile();
    }

    // --- Add Task ---
    private void addTask() {
        try {
            String title = titleField.getText().trim();
            String desc = descField.getText().trim();
            Date selectedDate = (Date) dateSpinner.getValue();
            LocalDate dueDate = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            String category = categoryBox.getSelectedItem().toString();
            String priority = priorityBox.getSelectedItem().toString();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Title cannot be empty.");
                return;
            }

            Task t = new Task(title, desc, category, priority, dueDate);
            tasks.add(t);
            listModel.addElement(t);
            clearFields();
            saveTasksToFile(); // auto-save
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid data: " + ex.getMessage());
        }
    }

    // --- Update Task ---
    private void updateTask() {
        Task selected = taskList.getSelectedValue();
        if (selected != null) {
            try {
                String title = titleField.getText().trim();
                String desc = descField.getText().trim();
                Date selectedDate = (Date) dateSpinner.getValue();
                LocalDate dueDate = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                String category = categoryBox.getSelectedItem().toString();
                String priority = priorityBox.getSelectedItem().toString();

                selected.setTitle(title);
                selected.setDescription(desc);
                selected.setCategory(category);
                selected.setPriority(priority);
                selected.setDueDate(dueDate);

                taskList.repaint();
                saveTasksToFile();
                JOptionPane.showMessageDialog(this, "✅ Task updated successfully!");
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error updating task: " + e.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a task to update.");
        }
    }

    // --- Delete Task ---
    private void deleteTask() {
        Task t = taskList.getSelectedValue();
        if (t != null) {
            tasks.remove(t);
            listModel.removeElement(t);
            saveTasksToFile();
        } else {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a task to delete.");
        }
    }

    // --- Mark Completed ---
    private void markCompleted() {
        Task t = taskList.getSelectedValue();
        if (t != null) {
            t.setCompleted(true);
            taskList.repaint();
            saveTasksToFile();
        } else {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a task to mark completed.");
        }
    }

    // --- Clear All ---
    private void clearAll() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to clear all tasks?",
                "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tasks.clear();
            listModel.clear();
            saveTasksToFile();
        }
    }

    // --- Save Tasks to File ---
    private void saveTasksToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(tasks);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving tasks: " + e.getMessage());
        }
    }

    // --- Load Tasks from File ---
    @SuppressWarnings("unchecked")
    private void loadTasksFromFile() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            tasks = (List<Task>) ois.readObject();
            listModel.clear();
            for (Task t : tasks) listModel.addElement(t);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading tasks: " + e.getMessage());
        }
    }

    private void clearFields() {
        titleField.setText("");
        descField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ToDoApp().setVisible(true));
    }

    // ---------- Inner Model Class ----------
    static class Task implements Serializable {
        private String title;
        private String description;
        private String category;
        private String priority;
        private LocalDate dueDate;
        private boolean completed;

        public Task(String title, String desc, String cat, String pri, LocalDate date) {
            this.title = title;
            this.description = desc;
            this.category = cat;
            this.priority = pri;
            this.dueDate = date;
            this.completed = false;
        }

        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }
        public String getPriority() { return priority; }
        public LocalDate getDueDate() { return dueDate; }
        public boolean isCompleted() { return completed; }

        public void setTitle(String title) { this.title = title; }
        public void setDescription(String description) { this.description = description; }
        public void setCategory(String category) { this.category = category; }
        public void setPriority(String priority) { this.priority = priority; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
        public void setCompleted(boolean completed) { this.completed = completed; }

        @Override
        public String toString() {
            return title;
        }
    }
}
