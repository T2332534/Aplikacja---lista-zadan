package com.example.todoapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.todoapp.R;
import com.example.todoapp.api.ApiClient;
import com.example.todoapp.api.ApiService;
import com.example.todoapp.models.User;
import com.example.todoapp.utils.SharedPrefManager;
import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (SharedPrefManager.getInstance(this).isLoggedIn()) {
            startActivity(new Intent(this, TasksActivity.class));
            finish();
        }

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> loginUser());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(email, password);
        ApiService apiService = ApiClient.getApiService();

        Call<com.example.todoapp.api.responses.ApiResponse> call = apiService.login(user);
        call.enqueue(new Callback<com.example.todoapp.api.responses.ApiResponse>() {
            @Override
            public void onResponse(Call<com.example.todoapp.api.responses.ApiResponse> call, Response<com.example.todoapp.api.responses.ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        if (response.body().getData() != null &&
                                response.body().getData().has("emailVerified") &&
                                !response.body().getData().get("emailVerified").getAsBoolean()) {
                            showEmailNotVerifiedDialog(email);
                            return;
                        }

                        SharedPrefManager.getInstance(LoginActivity.this).userLogin(email);
                        Toast.makeText(LoginActivity.this, "Zalogowano pomyślnie", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, TasksActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, R.string.error_server, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.todoapp.api.responses.ApiResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, R.string.error_connection + ": " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEmailNotVerifiedDialog(String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Email niezweryfikowany")
                .setMessage("Twój email nie jest zweryfikowany. Czy chcesz wysłać ponownie email weryfikacyjny?")
                .setPositiveButton("Wyślij ponownie", (dialog, which) -> {
                    resendVerificationEmail(email);
                })
                .setNegativeButton("Anuluj", null)
                .show();
    }

    private void resendVerificationEmail(String email) {
        ApiService apiService = ApiClient.getApiService();
        ApiService.ResendVerificationRequest request = new ApiService.ResendVerificationRequest(email);

        Call<com.example.todoapp.api.responses.ApiResponse> call = apiService.resendVerification(request);
        call.enqueue(new Callback<com.example.todoapp.api.responses.ApiResponse>() {
            @Override
            public void onResponse(Call<com.example.todoapp.api.responses.ApiResponse> call, Response<com.example.todoapp.api.responses.ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(LoginActivity.this, "Wysłano email weryfikacyjny", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Błąd wysyłania emaila", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.todoapp.api.responses.ApiResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, R.string.error_connection, Toast.LENGTH_SHORT).show();
            }
        });
    }
}