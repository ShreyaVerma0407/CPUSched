import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Dark-mode desktop GUI for the CPU Scheduling Simulator.
 * Supports FCFS, SJF, SRTF, Priority (both variants) and Round Robin.
 * Lets the user add processes, pick an algorithm, run it, and see
 * results as a styled table plus a color-coded Gantt chart.
 */
public class SchedulerGUI extends JFrame {

    private static final String[] ALGORITHMS = {
        "First Come First Serve (FCFS)",
        "Shortest Job First (SJF - Non-Preemptive)",
        "Shortest Remaining Time First (SRTF - Preemptive)",
        "Priority Scheduling (Non-Preemptive)",
        "Priority Scheduling (Preemptive)",
        "Round Robin"
    };

    private final DefaultTableModel inputModel =
        new DefaultTableModel(new Object[]{"PID", "Arrival", "Burst", "Priority"}, 0);
    private final DefaultTableModel resultModel =
        new DefaultTableModel(new Object[]{"PID", "Arrival", "Burst", "Priority", "Start", "Completion", "Waiting", "Turnaround"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

    private final JTable inputTable = new JTable(inputModel);
    private final JTable resultTable = new JTable(resultModel);
    private final GanttChartPanel ganttChartPanel = new GanttChartPanel();
    private final JLabel avgWaitingLabel = new JLabel("Avg Waiting Time: --");
    private final JLabel avgTurnaroundLabel = new JLabel("Avg Turnaround Time: --");
    private final JLabel algoNameLabel = new JLabel(" ");

    private final JTextField pidField = Theme.textField(5);
    private final JTextField arrivalField = Theme.textField(5);
    private final JTextField burstField = Theme.textField(5);
    private final JTextField priorityField = Theme.textField(4);
    private final JTextField quantumField = Theme.textField(4);
    private final JComboBox<String> algorithmBox = Theme.comboBox(ALGORITHMS);
    private final JLabel quantumLabel = Theme.mutedLabel("Quantum");

    private List<Process> lastResults = null;
    private int processCounter = 1;

    public SchedulerGUI() {
        super("CPU Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 820);
        setMinimumSize(new Dimension(800, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Theme.BG);
        centerPanel.setBorder(new EmptyBorder(16, 22, 22, 22));

        centerPanel.add(buildInputCard());
        centerPanel.add(Box.createVerticalStrut(16));
        centerPanel.add(buildResultsCard());
        centerPanel.add(Box.createVerticalStrut(16));
        centerPanel.add(buildGanttCard());

        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        algorithmBox.addActionListener(e -> updateQuantumVisibility());
        updateQuantumVisibility();
        loadSampleData();
    }

    // ---------------------------------------------------------------- Header
    private JComponent buildHeader() {
        RoundedPanel outer = new RoundedPanel(0, Theme.HEADER_BG, Theme.HEADER_BG);
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setBorder(new EmptyBorder(20, 26, 18, 26));

        JLabel title = new JLabel("CPU Scheduling Simulator");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("FCFS · SJF · SRTF · Priority · Round Robin — Java · OOP · Operating Systems");
        subtitle.setFont(Theme.FONT_SUBTLE);
        subtitle.setForeground(Theme.ACCENT_CYAN);

        outer.add(title);
        outer.add(Box.createVerticalStrut(4));
        outer.add(subtitle);
        return outer;
    }

    // ---------------------------------------------------------------- Input card
    private JComponent buildInputCard() {
        RoundedPanel card = Theme.card("1 · Choose Algorithm & Add Processes");

        JPanel algoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        algoRow.setOpaque(false);
        algoRow.add(labeled("Algorithm", algorithmBox));
        algoRow.add(labeled("Quantum", quantumField, quantumLabel));
        card.add(algoRow);
        card.add(Box.createVerticalStrut(6));

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.CARD_BORDER);
        sep.setMaximumSize(new Dimension(4000, 1));
        card.add(sep);
        card.add(Box.createVerticalStrut(10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setOpaque(false);
        form.add(labeled("PID", pidField));
        form.add(labeled("Arrival", arrivalField));
        form.add(labeled("Burst", burstField));
        form.add(labeled("Priority", priorityField));

        RoundedButton addBtn = Theme.button("+ Add Process", Theme.ACCENT_INDIGO, Color.WHITE);
        addBtn.addActionListener(e -> addProcess());

        RoundedButton sampleBtn = Theme.button("Load Sample", new Color(0x2A2E38), Theme.TEXT_PRIMARY);
        sampleBtn.addActionListener(e -> loadSampleData());

        RoundedButton clearBtn = Theme.button("Clear All", new Color(0x3A1E26), Theme.ACCENT_RED);
        clearBtn.addActionListener(e -> clearAll());

        form.add(addBtn);
        form.add(sampleBtn);
        form.add(clearBtn);
        card.add(form);
        card.add(Box.createVerticalStrut(10));

        styleTable(inputTable);
        JScrollPane sp = new JScrollPane(inputTable);
        sp.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER));
        sp.getViewport().setBackground(Theme.CARD_BG);
        sp.setPreferredSize(new Dimension(100, 130));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sp);

        card.add(Box.createVerticalStrut(14));
        RoundedButton runBtn = Theme.button("▶  RUN SCHEDULER", Theme.ACCENT_GREEN, Color.BLACK);
        runBtn.setFont(runBtn.getFont().deriveFont(Font.BOLD, 14f));
        runBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        runBtn.addActionListener(e -> runScheduler());
        card.add(runBtn);

        return card;
    }

    // ---------------------------------------------------------------- Results card
    private JComponent buildResultsCard() {
        RoundedPanel card = Theme.card("2 · Results");

        algoNameLabel.setFont(Theme.FONT_BODY.deriveFont(Font.ITALIC));
        algoNameLabel.setForeground(Theme.TEXT_SECONDARY);
        algoNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(algoNameLabel);
        card.add(Box.createVerticalStrut(8));

        styleTable(resultTable);
        JScrollPane sp = new JScrollPane(resultTable);
        sp.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER));
        sp.getViewport().setBackground(Theme.CARD_BG);
        sp.setPreferredSize(new Dimension(100, 160));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sp);

        card.add(Box.createVerticalStrut(10));
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 0));
        statsRow.setOpaque(false);
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        avgWaitingLabel.setFont(Theme.FONT_HEADING);
        avgTurnaroundLabel.setFont(Theme.FONT_HEADING);
        avgWaitingLabel.setForeground(Theme.ACCENT_AMBER);
        avgTurnaroundLabel.setForeground(Theme.ACCENT_CYAN);
        statsRow.add(avgWaitingLabel);
        statsRow.add(avgTurnaroundLabel);

        RoundedButton exportBtn = Theme.button("Export Report (.txt)", new Color(0x2A2E38), Theme.TEXT_PRIMARY);
        exportBtn.addActionListener(e -> exportReport());
        statsRow.add(exportBtn);

        card.add(statsRow);
        return card;
    }

    // ---------------------------------------------------------------- Gantt card
    private JComponent buildGanttCard() {
        RoundedPanel card = Theme.card("3 · Gantt Chart");
        ganttChartPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(ganttChartPanel);
        return card;
    }

    // ---------------------------------------------------------------- Actions
    private void updateQuantumVisibility() {
        boolean isRR = algorithmBox.getSelectedItem() != null
            && algorithmBox.getSelectedItem().toString().startsWith("Round Robin");
        quantumField.setEnabled(isRR);
        quantumField.setVisible(isRR);
        quantumLabel.setVisible(isRR);
        if (isRR && quantumField.getText().trim().isEmpty()) {
            quantumField.setText("2");
        }
    }

    private void addProcess() {
        String pid = pidField.getText().trim();
        if (pid.isEmpty()) pid = "P" + processCounter;

        try {
            int arrival = Integer.parseInt(arrivalField.getText().trim());
            int burst = Integer.parseInt(burstField.getText().trim());
            int priority = priorityField.getText().trim().isEmpty() ? 0 : Integer.parseInt(priorityField.getText().trim());
            if (arrival < 0 || burst <= 0) throw new NumberFormatException();

            inputModel.addRow(new Object[]{pid, arrival, burst, priority});
            processCounter++;
            pidField.setText("");
            arrivalField.setText("");
            burstField.setText("");
            priorityField.setText("");
            pidField.requestFocus();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Please enter valid numbers:\nArrival Time (>= 0), Burst Time (> 0), Priority (integer).",
                "Invalid Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearAll() {
        inputModel.setRowCount(0);
        resultModel.setRowCount(0);
        ganttChartPanel.setSegments(null);
        avgWaitingLabel.setText("Avg Waiting Time: --");
        avgTurnaroundLabel.setText("Avg Turnaround Time: --");
        algoNameLabel.setText(" ");
        lastResults = null;
        processCounter = 1;
    }

    private void loadSampleData() {
        clearAll();
        // arrival, burst, priority (lower priority number = higher priority)
        int[][] sample = {{0, 5, 3}, {1, 3, 1}, {2, 8, 4}, {3, 6, 2}};
        for (int i = 0; i < sample.length; i++) {
            inputModel.addRow(new Object[]{"P" + (i + 1), sample[i][0], sample[i][1], sample[i][2]});
        }
        processCounter = sample.length + 1;
    }

    private void runScheduler() {
        if (inputModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Add at least one process first.",
                "Nothing to schedule", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        List<Process> processes = new ArrayList<>();
        for (int i = 0; i < inputModel.getRowCount(); i++) {
            String pid = String.valueOf(inputModel.getValueAt(i, 0));
            int arrival = Integer.parseInt(String.valueOf(inputModel.getValueAt(i, 1)));
            int burst = Integer.parseInt(String.valueOf(inputModel.getValueAt(i, 2)));
            int priority = Integer.parseInt(String.valueOf(inputModel.getValueAt(i, 3)));
            processes.add(new Process(pid, arrival, burst, priority));
        }

        Scheduler scheduler;
        String selected = String.valueOf(algorithmBox.getSelectedItem());
        try {
            if (selected.startsWith("First Come")) {
                scheduler = new FCFSScheduler(processes);
            } else if (selected.startsWith("Shortest Job")) {
                scheduler = new SJFScheduler(processes);
            } else if (selected.startsWith("Shortest Remaining")) {
                scheduler = new SRTFScheduler(processes);
            } else if (selected.startsWith("Priority Scheduling (Non")) {
                scheduler = new PriorityScheduler(processes);
            } else if (selected.startsWith("Priority Scheduling (Pre")) {
                scheduler = new PriorityPreemptiveScheduler(processes);
            } else { // Round Robin
                int quantum = Integer.parseInt(quantumField.getText().trim());
                scheduler = new RoundRobinScheduler(processes, quantum);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive integer time quantum.",
                "Invalid Quantum", JOptionPane.WARNING_MESSAGE);
            return;
        }

        scheduler.schedule();
        lastResults = scheduler.getProcesses();

        resultModel.setRowCount(0);
        for (Process p : lastResults) {
            resultModel.addRow(new Object[]{
                p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getPriority(),
                p.getStartTime(), p.getCompletionTime(),
                p.getWaitingTime(), p.getTurnaroundTime()
            });
        }

        algoNameLabel.setText("Algorithm: " + scheduler.getAlgorithmName());
        avgWaitingLabel.setText(String.format("Avg Waiting Time: %.2f", scheduler.getAverageWaitingTime()));
        avgTurnaroundLabel.setText(String.format("Avg Turnaround Time: %.2f", scheduler.getAverageTurnaroundTime()));

        ganttChartPanel.setSegments(scheduler.getGanttSegments());
    }

    private void exportReport() {
        if (lastResults == null) {
            JOptionPane.showMessageDialog(this, "Run the scheduler before exporting.",
                "No results yet", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("scheduling_report.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try (FileWriter writer = new FileWriter(chooser.getSelectedFile())) {
            writer.write("CPU Scheduling Report\n");
            writer.write(algoNameLabel.getText() + "\n\n");
            writer.write(String.format("%-6s %-8s %-6s %-9s %-6s %-11s %-8s %-11s%n",
                "PID", "Arrival", "Burst", "Priority", "Start", "Completion", "Waiting", "Turnaround"));
            for (Process p : lastResults) {
                writer.write(String.format("%-6s %-8d %-6d %-9d %-6d %-11d %-8d %-11d%n",
                    p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getPriority(), p.getStartTime(),
                    p.getCompletionTime(), p.getWaitingTime(), p.getTurnaroundTime()));
            }
            writer.write("\n" + avgWaitingLabel.getText() + "\n" + avgTurnaroundLabel.getText() + "\n");
            JOptionPane.showMessageDialog(this, "Report exported successfully.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save file: " + ex.getMessage(),
                "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------------------------------------------------------- UI helpers
    private JPanel labeled(String label, JComponent field) {
        return labeled(label, field, Theme.mutedLabel(label));
    }

    private JPanel labeled(String label, JComponent field, JLabel labelComponent) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        labelComponent.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(labelComponent);
        p.add(field);
        return p;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setBackground(Theme.CARD_BG);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setGridColor(Theme.TABLE_GRID);
        table.setFont(Theme.FONT_MONO);
        table.setSelectionBackground(Theme.ACCENT_INDIGO.darker());
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(Theme.HEADER_BG);
        header.setForeground(Theme.ACCENT_CYAN);
        header.setFont(Theme.FONT_BODY.deriveFont(Font.BOLD, 12f));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 30));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                             boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Theme.CARD_BG : Theme.ROW_ALT);
                    c.setForeground(Theme.TEXT_PRIMARY);
                }
                setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIManager.put("OptionPane.background", Theme.CARD_BG);
            UIManager.put("Panel.background", Theme.CARD_BG);
            UIManager.put("OptionPane.messageForeground", Theme.TEXT_PRIMARY);
            new SchedulerGUI().setVisible(true);
        });
    }
}
