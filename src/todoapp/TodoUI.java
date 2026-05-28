package todoapp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class TodoUI extends JFrame {

    private final TaskDAO taskDAO = new TaskDAO();
    private final DefaultListModel<Task> listModel = new DefaultListModel<>();

    private JList<Task> taskList;
    private JTextField inputField;
    private JTextArea descriptionArea;
    private JComboBox<String> sortBox;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton completeButton;
    private JButton filterAll;
    private JButton filterActive;
    private JButton filterDone;
    private JLabel statusLabel;
    private String currentFilter = "ALL";

    public TodoUI() {
        setTitle("To-Do List");
        setSize(550, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        init();
        layoutUI();
        events();

        refresh();
    }

    private void init() {
        inputField = new JTextField();
        descriptionArea = new JTextArea(3, 20);
        sortBox = new JComboBox<>(new String[]{"Newest", "Oldest"});
        addButton = new JButton("Add");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        completeButton = new JButton("Toggle");
        filterAll = new JButton("All");
        filterActive = new JButton("Active");
        filterDone = new JButton("Done");
        
        taskList = new JList<>(listModel);
        
        taskList.setCellRenderer(new TaskCellRenderer());
        
        statusLabel = new JLabel(" ");
    }

        private class TaskCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list, 
                Object value, 
                int index, 
                boolean isSelected, 
                boolean cellHasFocus) {
            
            // Get the default component from parent class
            JLabel label = (JLabel) super.getListCellRendererComponent(
                list, value, index, isSelected, cellHasFocus);
            
            // Cast the value to Task object
            Task task = (Task) value;
            
            // === COLOR LOGIC ===
            if (task.isCompleted()) {
                // Completed tasks: GREEN text
                label.setForeground(new Color(0, 150, 0)); // Dark green
                // Make completed tasks italic
                label.setFont(label.getFont().deriveFont(Font.ITALIC));
            } else {
                // Incomplete tasks: RED text
                label.setForeground(new Color(200, 0, 0)); // Dark red
                // Make incomplete tasks bold
                label.setFont(label.getFont().deriveFont(Font.BOLD));
            }
            
            return label;
        }
    }

    private void layoutUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        // HEADER
        JPanel top = new JPanel(new BorderLayout());
        top.add(sortBox, BorderLayout.CENTER);

        JPanel filters = new JPanel(new GridLayout(1, 3, 5, 5));
        filters.add(filterAll);
        filters.add(filterActive);
        filters.add(filterDone);

        JPanel header = new JPanel(new BorderLayout(5, 5));
        header.add(top, BorderLayout.NORTH);
        header.add(filters, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);

        // LIST
        root.add(new JScrollPane(taskList), BorderLayout.CENTER);

        // INPUT
        JPanel input = new JPanel(new BorderLayout(5, 5));
        input.add(inputField, BorderLayout.NORTH);
        input.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);

        // BUTTONS
        JPanel actions = new JPanel(new GridLayout(1, 4, 5, 5));
        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(completeButton);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(input, BorderLayout.CENTER);
        bottom.add(actions, BorderLayout.SOUTH);

        // WRAP (status)
        JPanel southWrapper = new JPanel(new BorderLayout(5, 5));
        southWrapper.add(bottom, BorderLayout.CENTER);
        southWrapper.add(statusLabel, BorderLayout.SOUTH);

        root.add(southWrapper, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void events() {
        // Add button
        addButton.addActionListener(e -> {
            String title = inputField.getText().trim();
            String desc = descriptionArea.getText().trim();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Title can't be empty",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            boolean exists = taskDAO.getAllTasks().stream()
                .anyMatch(t -> t.getTitle().equalsIgnoreCase(title));

            if (exists) {
                JOptionPane.showMessageDialog(
                    this,
                    "Task already exists",
                    "Duplicate task",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            taskDAO.addTask(title, desc);
            clear();
            refresh();
        });

        // Edit button
        editButton.addActionListener(e -> {
            Task t = taskList.getSelectedValue();
            if (t == null) return;

            taskDAO.updateTask(t.getId(), inputField.getText(), descriptionArea.getText());
            clear();
            taskList.clearSelection();
            refresh();
        });

        // Delete button
        deleteButton.addActionListener(e -> {
            Task t = taskList.getSelectedValue();
            if (t == null) return;

            taskDAO.deleteTask(t.getId());
            clear();
            refresh();
        });

        // Toggle button
        completeButton.addActionListener(e -> {
            Task t = taskList.getSelectedValue();
            if (t == null) return;

            taskDAO.toggleTaskStatus(t.getId(), !t.isCompleted());
            clear();
            taskList.clearSelection();
            refresh();
        });

        // List selection listener
        taskList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Task t = taskList.getSelectedValue();
                if (t != null) {
                    inputField.setText(t.getTitle());
                    descriptionArea.setText(t.getDescription());
                }
            }
        });

        // Double click toggle
        taskList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Task t = taskList.getSelectedValue();
                    if (t != null) {
                        taskDAO.toggleTaskStatus(t.getId(), !t.isCompleted());
                        clear();
                        refresh();
                    }
                }
            }
        });

        // Filter buttons
        filterAll.addActionListener(e -> { 
            currentFilter = "ALL"; 
            refresh(); 
        });
        
        filterActive.addActionListener(e -> { 
            currentFilter = "ACTIVE"; 
            refresh(); 
        });
        
        filterDone.addActionListener(e -> { 
            currentFilter = "DONE"; 
            refresh(); 
        });

        // Sort box
        sortBox.addActionListener(e -> refresh());
    }

    private void refresh() {
        listModel.clear();

        List<Task> tasks = taskDAO.getAllTasks();

        tasks.stream()
            .filter(t -> {
                if (currentFilter.equals("ACTIVE")) return !t.isCompleted();
                if (currentFilter.equals("DONE")) return t.isCompleted();
                return true;
            })
            .sorted((a, b) -> {
                // Unfinished first
                if (a.isCompleted() != b.isCompleted()) {
                    return Boolean.compare(a.isCompleted(), b.isCompleted());
                }
                // Then sort by id
                if (sortBox.getSelectedItem().equals("Newest")) {
                    return b.getId() - a.getId();
                } else {
                    return a.getId() - b.getId();
                }
            })
            .forEach(listModel::addElement);

        long total = tasks.size();
        long done = tasks.stream().filter(Task::isCompleted).count();
        long active = total - done;

        statusLabel.setText("Active: " + active + " | Done: " + done + " | Total: " + total);
    }

    private void clear() {
        inputField.setText("");
        descriptionArea.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TodoUI().setVisible(true));
    }
}