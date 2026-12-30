package swimlog.controller;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import swimlog.model.*;
import swimlog.view.SessionView;

public class SessionController {
    private final SessionModel model;
    private final SessionView view;

    public SessionController(SessionModel model, SessionView view) {
        this.model = model;
        this.view = view;
        view.add.addActionListener(e -> save(-1));
        view.update.addActionListener(e -> { int id = selectedId(); if (id != -1) save(id); });
        view.delete.addActionListener(e -> delete());
        view.undo.addActionListener(e -> {
            if (!model.undoDelete()) view.showMessage("Nothing to undo.");
            refresh();
        });
        view.search.addActionListener(e -> search());
        view.sort.addActionListener(e -> sort());
        view.showAll.addActionListener(e -> refresh());
        view.table.getSelectionModel().addListSelectionListener(e -> fillForm());
        refresh();
    }

    private void save(int id) {
        try {
            String title = view.title.getText().trim();
            String desc = view.description.getText().trim();
            LocalDate date = LocalDate.parse(view.date.getText().trim());
            int distance = Integer.parseInt(view.distance.getText().trim());
            if (title.isEmpty() || distance <= 0) {
                view.showMessage("Enter a title and a distance above 0.");
                return;
            }
            if (id == -1) model.add(title, desc, date, distance);
            else model.update(id, title, desc, date, distance);
            refresh();
        } catch (DateTimeParseException ex) {
            view.showMessage("Date must be YYYY-MM-DD.");
        } catch (NumberFormatException ex) {
            view.showMessage("Distance must be a whole number.");
        }
    }

    private void delete() {
        int id = selectedId();
        if (id == -1) return;
        model.delete(id);
        refresh();
    }

    private int selectedId() {
        int row = view.table.getSelectedRow();
        if (row == -1) {
            view.showMessage("Select a session first.");
            return -1;
        }
        return (int) view.tableModel.getValueAt(row, 0);
    }

    private void fillForm() {
        int row = view.table.getSelectedRow();
        if (row == -1) return;
        view.title.setText(view.tableModel.getValueAt(row, 1).toString());
        view.description.setText(view.tableModel.getValueAt(row, 2).toString());
        view.date.setText(view.tableModel.getValueAt(row, 3).toString());
        view.distance.setText(view.tableModel.getValueAt(row, 4).toString());
    }

    private void search() {
        List<TrainingSession> found = model.search(view.query.getText().trim(),
                view.searchBy.getSelectedIndex() == 1);
        if (found.isEmpty()) view.showMessage("No match. Enter the full title or date.");
        else showTable(found);
    }

    private void sort() {
        int choice = view.sortBy.getSelectedIndex();
        Comparator<TrainingSession> order = choice < 2
                ? Comparator.comparing((TrainingSession s) -> s.getDate().toString())
                : Comparator.comparingInt(TrainingSession::getDistance);
        if (choice % 2 == 1) order = order.reversed();
        showTable(model.sort(order));
    }

    private void showTable(List<TrainingSession> list) {
        view.tableModel.setRowCount(0);
        for (TrainingSession s : list)
            view.tableModel.addRow(new Object[]{s.getId(), s.getTitle(), s.getDescription(),
                    s.getDate(), s.getDistance()});
    }

    private void refresh() {
        List<TrainingSession> all = model.getAll();
        showTable(all);
        int total = 0;
        Map<YearMonth, Integer> monthly = new TreeMap<>();
        for (TrainingSession s : all) {
            total += s.getDistance();
            monthly.merge(YearMonth.from(s.getDate()), s.getDistance(), Integer::sum);
        }
        StringBuilder text = new StringBuilder("Welcome to SwimLog\n\nTotal sessions: " + all.size()
                + "\nTotal distance: " + total + " m\n\nDistance by month\n");
        monthly.forEach((month, m) -> text.append(month).append("  ").append(m).append(" m\n"));
        text.append("\nRecently added\n");
        for (TrainingSession s : model.getRecent())
            text.append(s.getDate()).append("  ").append(s.getTitle()).append("\n");
        view.summary.setText(text.toString());
    }
}
