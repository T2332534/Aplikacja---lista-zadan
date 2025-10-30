package com.example.todoapp.api.responses;

import com.google.gson.JsonObject;

public class ApiResponse {
    private boolean success;
    private String message;
    private JsonObject data;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public JsonObject getData() {
        return data;
    }
}