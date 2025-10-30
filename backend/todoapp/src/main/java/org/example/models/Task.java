package org.example.models;

public class Task {
    private int id;
    private int userId;
    private String text;
    private boolean done;

    public Task() {}

    public Task(int id, int userId, String text, boolean done) {
        this.id = id;
        this.userId = userId;
        this.text = text;
        this.done = done;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}