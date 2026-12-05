package com.quickshop.ecommerce.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.User;
import com.quickshop.ecommerce.utils.FirebaseHelper;
import com.quickshop.ecommerce.utils.UserManager;

public class LoginActivity extends AppCompatActivity {

    private EditText editLoginEmail;
    private EditText editLoginPassword;
    private Button btnLogin;
    private ProgressBar progressLogin;
    private TextView txtForgotPassword;
    private TextView txtGoToRegister;
    private TextView txtFirebaseModeHint;

    private UserManager userManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userManager = UserManager.getInstance(this);
        userManager.applyTheme();
        setContentView(R.layout.activity_login);

        editLoginEmail = findViewById(R.id.editLoginEmail);
        editLoginPassword = findViewById(R.id.editLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressLogin = findViewById(R.id.progressLogin);
        txtForgotPassword = findViewById(R.id.txtForgotPassword);
        txtGoToRegister = findViewById(R.id.txtGoToRegister);
        txtFirebaseModeHint = findViewById(R.id.txtFirebaseModeHint);

        txtFirebaseModeHint.setText("Powered by QuickShop Fastify + SQLite Backend");

        btnLogin.setOnClickListener(v -> handleLogin());

        txtForgotPassword.setOnClickListener(v -> {
            String email = editLoginEmail.getText().toString().trim();
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                editLoginEmail.setError("Enter a valid email first");
                editLoginEmail.requestFocus();
                return;
            }
            userManager.sendPasswordReset(email, new UserManager.SimpleCallback() {
                @Override
                public void onSuccess(String message) {
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        });

        txtGoToRegister.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void handleLogin() {
        String email = editLoginEmail.getText().toString().trim();
        String password = editLoginPassword.getText().toString();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editLoginEmail.setError("Enter a valid email address");
            editLoginEmail.requestFocus();
            return;
        }
        if (password.length() < 6) {
            editLoginPassword.setError("Password must be at least 6 characters");
            editLoginPassword.requestFocus();
            return;
        }

        setLoading(true);
        userManager.login(email, password, new UserManager.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, "Welcome back, " + user.getName() + "!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }
}
