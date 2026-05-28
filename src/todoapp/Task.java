package todoapp;

public class Task {

    private final int id;
    private String title;
    private String description;
    private boolean isCompleted;

    public Task(int id, String title, String description, boolean isCompleted) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.isCompleted = isCompleted;
    }
    //getter
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return isCompleted; }
    
    //setter
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setCompleted(boolean isCompleted) { this.isCompleted = isCompleted; }

    @Override
    public String toString() {
        String status = isCompleted ? "[✔] " : "[!] ";
        return status + title + (description.isEmpty() ? "" : " - " + description);
    }
}