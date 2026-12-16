import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentGUI extends JFrame {

    private static final Color BLUE = new Color(0x0F, 0x6A, 0xA8);
    private static final Color ORANGE = new Color(0xD2, 0x86, 0x2A);

    private final StudentDAO dao = new StudentDAO();

    private final JTextField nameF = new JTextField(16);
    private final JTextField emailF = new JTextField(16);
    private final JTextField courseF = new JTextField(16);
    private final JTextField marksF = new JTextField(16);
    private final JTextField searchF = new JTextField(14);
    private final JLabel status = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Course", "Marks"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;

    public StudentGUI() {
        super("Student Record System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        loadAll();
    }

    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BLUE);
        p.setBorder(new EmptyBorder(12, 18, 12, 18));
        JLabel t = new JLabel("Student Record System");
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Serif", Font.BOLD, 26));
        JLabel s = new JLabel("Java + JDBC + SQLite");
        s.setForeground(new Color(0xDC, 0xEB, 0xF7));
        s.setFont(new Font("Serif", Font.ITALIC, 14));
        p.add(t, BorderLayout.WEST);
        p.add(s, BorderLayout.EAST);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(p, BorderLayout.CENTER);
        JPanel stripe = new JPanel();
        stripe.setBackground(ORANGE);
        stripe.setPreferredSize(new Dimension(1, 4));
        wrap.add(stripe, BorderLayout.SOUTH);
        return wrap;
    }

    private JComponent buildForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(14, 14, 14, 6),
                BorderFactory.createTitledBorder("Student Details")));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        String[] labels = {"Name", "Email", "Course", "Marks"};
        JTextField[] fields = {nameF, emailF, courseF, marksF};
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0;
            p.add(new JLabel(labels[i] + " :"), g);
            g.gridx = 1; g.weightx = 1;
            p.add(fields[i], g);
        }

        JPanel btns = new JPanel(new GridLayout(2, 2, 8, 8));
        btns.add(makeButton("Add", e -> addStudent()));
        btns.add(makeButton("Update", e -> updateStudent()));
        btns.add(makeButton("Delete", e -> deleteStudent()));
        btns.add(makeButton("Clear", e -> clearForm()));
        g.gridx = 0; g.gridy = labels.length; g.gridwidth = 2; g.insets = new Insets(18, 8, 6, 8);
        p.add(btns, g);

        JLabel hint = new JLabel("<html><i>Select a row in the table to update or delete.<br>Update changes Name, Email, Course and Marks.</i></html>");
        hint.setForeground(Color.DARK_GRAY);
        g.gridy = labels.length + 1; g.insets = new Insets(10, 8, 6, 8);
        p.add(hint, g);

        g.gridy = labels.length + 2; g.weighty = 1; g.fill = GridBagConstraints.BOTH;
        p.add(new JPanel(), g);
        return p;
    }

    private JComponent buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(14, 6, 6, 14));

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        search.add(new JLabel("Search by name :"));
        search.add(searchF);
        search.add(makeButton("Search", e -> search()));
        search.add(makeButton("Show All", e -> { searchF.setText(""); loadAll(); }));
        searchF.addActionListener(e -> search());
        p.add(search, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        headerRenderer.setBackground(new Color(0xDC, 0xEB, 0xF7));
        headerRenderer.setForeground(new Color(0x1F, 0x38, 0x64));
        headerRenderer.setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD, 14f));
        headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        headerRenderer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 1, BLUE), new EmptyBorder(0, 6, 0, 0)));
        table.getTableHeader().setDefaultRenderer(headerRenderer);
        table.getTableHeader().setPreferredSize(new Dimension(100, 30));
        table.setForeground(Color.BLACK);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelection();
        });
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JComponent buildStatusBar() {
        status.setBorder(new EmptyBorder(6, 16, 6, 16));
        return status;
    }

    private JButton makeButton(String text, java.awt.event.ActionListener a) {
        JButton b = new JButton(text);
        b.addActionListener(a);
        return b;
    }

    // ---------- actions ----------
    private void addStudent() {
        String name = nameF.getText().trim(), email = emailF.getText().trim(), course = courseF.getText().trim();
        Double marks = parseMarks();
        if (name.isEmpty() || email.isEmpty() || course.isEmpty()) {
            warn("Please fill in Name, Email and Course."); return;
        }
        if (!email.contains("@") || !email.contains(".")) { warn("Please enter a valid email."); return; }
        if (marks == null) return;
        if (dao.addStudent(new Student(0, name, email, course, marks))) {
            setStatus("Student added successfully.");
            clearForm(); loadAll();
        } else {
            error("Could not add the student.\n" + friendly(dao.getLastError()));
        }
    }

    private void updateStudent() {
        if (selectedId < 0) { warn("Select a student from the table first."); return; }
        String name = nameF.getText().trim(), email = emailF.getText().trim(), course = courseF.getText().trim();
        Double marks = parseMarks();
        if (name.isEmpty() || email.isEmpty() || course.isEmpty()) {
            warn("Please fill in Name, Email and Course."); return;
        }
        if (!email.contains("@") || !email.contains(".")) { warn("Please enter a valid email."); return; }
        if (marks == null) return;
        if (dao.updateStudent(selectedId, name, email, course, marks)) {
            setStatus("Student updated.");
            clearForm(); loadAll();
        } else {
            error("Could not update the student.\n" + friendly(dao.getLastError()));
        }
    }

    private void deleteStudent() {
        if (selectedId < 0) { warn("Select a student from the table first."); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete " + nameF.getText() + " permanently?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        if (dao.deleteStudent(selectedId)) {
            setStatus("Student deleted.");
            clearForm(); loadAll();
        } else {
            error("Could not delete the student.\n" + friendly(dao.getLastError()));
        }
    }

    private void search() {
        String key = searchF.getText().trim();
        List<Student> list = key.isEmpty() ? dao.getAllStudents() : dao.searchByName(key);
        fillTable(list);
        setStatus(list.size() + " record(s) found.");
    }

    private void loadAll() {
        List<Student> list = dao.getAllStudents();
        fillTable(list);
        setStatus(list.size() + " student(s) in the database.");
    }

    // ---------- helpers ----------
    private void fillTable(List<Student> list) {
        model.setRowCount(0);
        for (Student s : list) {
            model.addRow(new Object[]{s.getId(), s.getName(), s.getEmail(), s.getCourse(), String.format("%.2f", s.getMarks())});
        }
    }

    private void fillFormFromSelection() {
        int r = table.getSelectedRow();
        if (r < 0) { selectedId = -1; return; }
        selectedId = (Integer) model.getValueAt(r, 0);
        nameF.setText(String.valueOf(model.getValueAt(r, 1)));
        emailF.setText(String.valueOf(model.getValueAt(r, 2)));
        courseF.setText(String.valueOf(model.getValueAt(r, 3)));
        marksF.setText(String.valueOf(model.getValueAt(r, 4)));
    }

    private void clearForm() {
        nameF.setText(""); emailF.setText(""); courseF.setText(""); marksF.setText("");
        table.clearSelection();
        selectedId = -1;
    }

    private Double parseMarks() {
        try {
            double m = Double.parseDouble(marksF.getText().trim());
            if (m < 0 || m > 100) { warn("Marks must be between 0 and 100."); return null; }
            return m;
        } catch (NumberFormatException e) {
            warn("Marks must be a number."); return null;
        }
    }

    private String friendly(String msg) {
        if (msg != null && msg.contains("UNIQUE")) return "This email already exists in the database.";
        return msg == null ? "" : msg;
    }

    private void setStatus(String s) { status.setText(s); }
    private void warn(String m) { JOptionPane.showMessageDialog(this, m, "Check input", JOptionPane.WARNING_MESSAGE); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new StudentGUI().setVisible(true));
    }
}