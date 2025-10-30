package com.example.todoapp.api;

import com.example.todoapp.api.responses.ApiResponse;
import com.example.todoapp.api.responses.TasksResponse;
import com.example.todoapp.models.User;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface ApiService {

    @POST("/register")
    Call<ApiResponse> register(@Body User user);

    @POST("/login")
    Call<ApiResponse> login(@Body User user);

    @GET("/tasks")
    Call<TasksResponse> getTasks(@Query("email") String email);

    @POST("/addTask")
    Call<ApiResponse> addTask(@Body AddTaskRequest request);

    @DELETE("/deleteTask")
    Call<ApiResponse> deleteTask(@Body DeleteTaskRequest request);

    @PUT("/updateTask")
    Call<ApiResponse> updateTask(@Body UpdateTaskRequest request);

    @POST("/resend-verification")
    Call<ApiResponse> resendVerification(@Body ResendVerificationRequest request);

    // Request classes
    class AddTaskRequest {
        private String email;
        private String text;

        public AddTaskRequest(String email, String text) {
            this.email = email;
            this.text = text;
        }
    }

    class DeleteTaskRequest {
        private String email;
        private int taskId;

        public DeleteTaskRequest(String email, int taskId) {
            this.email = email;
            this.taskId = taskId;
        }
    }

    class UpdateTaskRequest {
        private String email;
        private int taskId;
        private boolean done;

        public UpdateTaskRequest(String email, int taskId, boolean done) {
            this.email = email;
            this.taskId = taskId;
            this.done = done;
        }
    }

    class ResendVerificationRequest {
        private String email;

        public ResendVerificationRequest(String email) {
            this.email = email;
        }
    }
}