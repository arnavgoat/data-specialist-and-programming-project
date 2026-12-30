package swimlog.model;

import java.time.LocalDate;

public class TrainingSession {
    private final int id;
    private final String title, description;
    private final LocalDate date;
    private final int distance; // metres

    public TrainingSession(int id, String title, String description, LocalDate date, int distance) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.distance = distance;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }
    public int getDistance() { return distance; }
}
