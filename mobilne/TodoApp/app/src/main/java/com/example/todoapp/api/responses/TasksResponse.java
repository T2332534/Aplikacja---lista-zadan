package com.example.todoapp.api.responses;

import com.example.todoapp.models.Task;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TasksResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("tasks")
    private List<Task> tasks;

    public boolean isSuccess() {
        return success;
    }

    public List<Task> getTasks() {
        return tasks;
    }
}