package swimlog.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SessionView extends JFrame {
    public final JTextArea summary = new JTextArea();
    public final JTextField title = new JTextField(), description = new JTextField(),
            date = new JTextField(), distance = new JTextField(), query = new JTextField(12);
    public final JComboBox<String> searchBy = new JComboBox<>(new String[]{"Title", "Date"});
    public final JComboBox<String> sortBy = new JComboBox<>(new String[]{
            "Date ascending", "Date descending", "Distance ascending", "Distance descending"});
    public final JButton add = new JButton("Add"), update = new JButton("Update"),
            delete = new JButton("Delete"), undo = new JButton("Undo delete"),
            search = new JButton("Search"), sort = new JButton("Sort"), showAll = new JButton("Show all");
    public final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Description", "Date", "Distance (m)"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    public final JTable table = new JTable(tableModel);

    public SessionView() {
        super("SwimLog");
        summary.setEditable(false);
        summary.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JComponent c : new JComponent[]{query, searchBy, search, sortBy, sort, showAll}) top.add(c);

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 4));
        for (String s : new String[]{"Title", "Description", "Date (YYYY-MM-DD)", "Distance (m)"})
            form.add(new JLabel(s));
        for (JComponent c : new JComponent[]{title, description, date, distance}) form.add(c);

        JPanel buttons = new JPanel();
        for (JButton b : new JButton[]{add, update, delete, undo}) buttons.add(b);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel records = new JPanel(new BorderLayout(0, 8));
        records.add(top, BorderLayout.NORTH);
        records.add(new JScrollPane(table), BorderLayout.CENTER);
        records.add(bottom, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Home", new JScrollPane(summary));
        tabs.addTab("Sessions", records);
        add(tabs);

        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    public void showMessage(String text) { JOptionPane.showMessageDialog(this, text); }
}
