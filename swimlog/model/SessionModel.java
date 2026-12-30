package swimlog.model;

import java.time.LocalDate;
import java.util.*;

public class SessionModel {
    private final LinkedList<TrainingSession> sessions = new LinkedList<>(); // main records
    private final Stack<TrainingSession> deleted = new Stack<>();            // undo delete
    private final Queue<TrainingSession> recent = new LinkedList<>();        // last 5 added
    private int nextId = 1;

    public SessionModel() {
        add("Morning sprint", "Freestyle 50s", LocalDate.of(2026, 12, 1), 1500);
        add("Endurance", "Long freestyle sets", LocalDate.of(2026, 12, 5), 3000);
        add("Technique", "Backstroke drills", LocalDate.of(2026, 12, 10), 1200);
        add("Kick set", "Breaststroke kick", LocalDate.of(2026, 12, 18), 1000);
        add("Race prep", "Butterfly and starts", LocalDate.of(2026, 12, 27), 1800);
    }

    public void add(String title, String desc, LocalDate date, int distance) {
        TrainingSession s = new TrainingSession(nextId++, title, desc, date, distance);
        sessions.add(s);
        recent.offer(s);
        if (recent.size() > 5) recent.poll();
    }

    public void update(int id, String title, String desc, LocalDate date, int distance) {
        TrainingSession s = new TrainingSession(id, title, desc, date, distance);
        sessions.replaceAll(old -> old.getId() == id ? s : old);
        List<TrainingSession> copy = new ArrayList<>(recent);
        recent.clear();
        for (TrainingSession old : copy) recent.offer(old.getId() == id ? s : old);
    }

    public void delete(int id) {
        for (TrainingSession s : sessions) {
            if (s.getId() == id) {
                deleted.push(s);
                sessions.remove(s);
                recent.remove(s);
                return;
            }
        }
    }

    public boolean undoDelete() {
        if (deleted.isEmpty()) return false;
        sessions.add(deleted.pop());
        return true;
    }

    public List<TrainingSession> getAll() { return new ArrayList<>(sessions); }
    public List<TrainingSession> getRecent() { return new ArrayList<>(recent); }

    // Insertion sort
    public List<TrainingSession> sort(Comparator<TrainingSession> order) {
        List<TrainingSession> list = getAll();
        for (int i = 1; i < list.size(); i++) {
            TrainingSession key = list.get(i);
            int j = i - 1;
            while (j >= 0 && order.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
        return list;
    }

    // Binary search on a sorted copy, then collect neighbouring matches
    public List<TrainingSession> search(String text, boolean byDate) {
        Comparator<TrainingSession> order = byDate
                ? Comparator.comparing((TrainingSession s) -> s.getDate().toString())
                : Comparator.comparing((TrainingSession s) -> s.getTitle().toLowerCase());
        List<TrainingSession> list = sort(order);
        String target = text.toLowerCase();
        int low = 0, high = list.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int result = key(list.get(mid), byDate).compareTo(target);
            if (result < 0) low = mid + 1;
            else if (result > 0) high = mid - 1;
            else {
                int first = mid, last = mid;
                while (first > 0 && key(list.get(first - 1), byDate).equals(target)) first--;
                while (last < list.size() - 1 && key(list.get(last + 1), byDate).equals(target)) last++;
                return new ArrayList<>(list.subList(first, last + 1));
            }
        }
        return new ArrayList<>();
    }

    private String key(TrainingSession s, boolean byDate) {
        return byDate ? s.getDate().toString() : s.getTitle().toLowerCase();
    }
}
