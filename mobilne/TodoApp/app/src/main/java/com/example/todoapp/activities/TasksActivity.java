package com.example.todoapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.todoapp.R;
import com.example.todoapp.adapters.TasksAdapter;
import com.example.todoapp.api.ApiClient;
import com.example.todoapp.api.ApiService;
import com.example.todoapp.models.Task;
import com.example.todoapp.utils.SharedPrefManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class TasksActivity extends AppCompatActivity implements TasksAdapter.OnTaskListener {

    private RecyclerView recyclerViewTasks;
    private TasksAdapter tasksAdapter;
    private List<Task> taskList;
    private EditText etNewTask;
    private Button btnAddTask, btnLogout;
    private LinearLayout loadingLayout;
    private TextView tvEmptyTasks, tvWelcome;

    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        if (!SharedPrefManager.getInstance(this).isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        userEmail = SharedPrefManager.getInstance(this).getUserEmail();

        initViews();
        setupRecyclerView();
        loadTasks();
    }

    private void initViews() {
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        etNewTask = findViewById(R.id.etNewTask);
        btnAddTask = findViewById(R.id.btnAddTask);
        btnLogout = findViewById(R.id.btnLogout);
        loadingLayout = findViewById(R.id.loadingLayout);
        tvEmptyTasks = findViewById(R.id.tvEmptyTasks);
        tvWelcome = findViewById(R.id.tvWelcome);

        btnAddTask.setOnClickListener(v -> addTask());
        btnLogout.setOnClickListener(v -> logout());

        tvWelcome.setText(getString(R.string.welcome) + ", " + userEmail);
    }

    private void setupRecyclerView() {
        taskList = new ArrayList<>();
        tasksAdapter = new TasksAdapter(taskList, this);
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTasks.setAdapter(tasksAdapter);
    }

    private void loadTasks() {
        showLoading(true);

        ApiService apiService = ApiClient.getApiService();
        Call<com.example.todoapp.api.responses.TasksResponse> call = apiService.getTasks(userEmail);

        call.enqueue(new Callback<com.example.todoapp.api.responses.TasksResponse>() {
            @Override
            public void onResponse(Call<com.example.todoapp.api.responses.TasksResponse> call, Response<com.example.todoapp.api.responses.TasksResponse> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        taskList.clear();
                        if (response.body().getTasks() != null) {
                            taskList.addAll(response.body().getTasks());
                        }
                        tasksAdapter.notifyDataSetChanged();
                        checkEmptyState();
                    } else {
                        Toast.makeText(TasksActivity.this, R.string.error_loading_tasks, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(TasksActivity.this, R.string.error_server, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.todoapp.api.responses.TasksResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(TasksActivity.this, R.string.error_connection + ": " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addTask() {
        String taskText = etNewTask.getText().toString().trim();

        if (taskText.isEmpty()) {
            Toast.makeText(this, "Wprowadź treść zadania", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiClient.getApiService();
        ApiService.AddTaskRequest request = new ApiService.AddTaskRequest(userEmail, taskText);

        Call<com.example.todoapp.api.responses.ApiResponse> call = apiService.addTask(request);
        call.enqueue(new Callback<com.example.todoapp.api.responses.ApiResponse>() {
            @Override
            public void onResponse(Call<com.example.todoapp.api.responses.ApiResponse> call, Response<com.example.todoapp.api.responses.ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        etNewTask.setText("");
                        loadTasks(); // Odśwież listę
                        Toast.makeText(TasksActivity.this, R.string.task_added, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(TasksActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(TasksActivity.this, R.string.error_adding_task, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.todoapp.api.responses.ApiResponse> call, Throwable t) {
                Toast.makeText(TasksActivity.this, R.string.error_connection, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logout() {
        SharedPrefManager.getInstance(this).logout();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void showLoading(boolean show) {
        loadingLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerViewTasks.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void checkEmptyState() {
        if (taskList.isEmpty()) {
            tvEmptyTasks.setVisibility(View.VISIBLE);
            recyclerViewTasks.setVisibility(View.GONE);
        } else {
            tvEmptyTasks.setVisibility(View.GONE);
            recyclerViewTasks.setVisibility(View.VISIBLE);
        }
    }

    // Implementacja interfejsu z adaptera
    @Override
    public void onTaskChecked(int taskId, boolean isChecked) {
        ApiService apiService = ApiClient.getApiService();
        ApiService.UpdateTaskRequest request = new ApiService.UpdateTaskRequest(userEmail, taskId, isChecked);

        Call<com.example.todoapp.api.responses.ApiResponse> call = apiService.updateTask(request);
        call.enqueue(new Callback<com.example.todoapp.api.responses.ApiResponse>() {
            @Override
            public void onResponse(Call<com.example.todoapp.api.responses.ApiResponse> call, Response<com.example.todoapp.api.responses.ApiResponse> response) {
                if (!response.isSuccessful() || response.body() == null || !response.body().isSuccess()) {
                    // Jeśli aktualizacja nie powiodła się, odśwież listę
                    loadTasks();
                }
            }

            @Override
            public void onFailure(Call<com.example.todoapp.api.responses.ApiResponse> call, Throwable t) {
                loadTasks(); // Odśwież w przypadku błędu
            }
        });
    }

    @Override
    public void onTaskDeleted(int taskId) {
        ApiService apiService = ApiClient.getApiService();
        ApiService.DeleteTaskRequest request = new ApiService.DeleteTaskRequest(userEmail, taskId);

        Call<com.example.todoapp.api.responses.ApiResponse> call = apiService.deleteTask(request);
        call.enqueue(new Callback<com.example.todoapp.api.responses.ApiResponse>() {
            @Override
            public void onResponse(Call<com.example.todoapp.api.responses.ApiResponse> call, Response<com.example.todoapp.api.responses.ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    loadTasks(); // Odśwież listę po usunięciu
                    Toast.makeText(TasksActivity.this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(TasksActivity.this, R.string.error_deleting_task, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.todoapp.api.responses.ApiResponse> call, Throwable t) {
                Toast.makeText(TasksActivity.this, R.string.error_connection, Toast.LENGTH_SHORT).show();
            }
        });
    }
}