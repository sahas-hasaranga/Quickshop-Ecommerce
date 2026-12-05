package com.quickshop.ecommerce.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.User;
import com.quickshop.ecommerce.utils.UserManager;

public class RegisterActivity extends AppCompatActivity {

    private EditText editRegName;
    private EditText editRegEmail;
    private EditText editRegPhone;
    private EditText editRegAddress;
    private EditText editRegCity;
    private EditText editRegPassword;
    private EditText editRegConfirmPassword;
    private Button btnRegister;
    private ProgressBar progressRegister;

    private UserManager userManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userManager = UserManager.getInstance(this);

        ImageView btnRegisterBack = findViewById(R.id.btnRegisterBack);
        editRegName = findViewById(R.id.editRegName);
        editRegEmail = findViewById(R.id.editRegEmail);
        editRegPhone = findViewById(R.id.editRegPhone);
        editRegAddress = findViewById(R.id.editRegAddress);
        editRegCity = findViewById(R.id.editRegCity);
        editRegPassword = findViewById(R.id.editRegPassword);
        editRegConfirmPassword = findViewById(R.id.editRegConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        progressRegister = findViewById(R.id.progressRegister);
        TextView txtGoToLogin = findViewById(R.id.txtGoToLogin);

        btnRegisterBack.setOnClickListener(v -> finish());
        txtGoToLogin.setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> handleRegister());
    }

    private void handleRegister() {
        String name = editRegName.getText().toString().trim();
        String email = editRegEmail.getText().toString().trim();
        String phone = editRegPhone.getText().toString().trim();
        String address = editRegAddress.getText().toString().trim();
        String city = editRegCity.getText().toString().trim();
        String password = editRegPassword.getText().toString();
        String confirmPassword = editRegConfirmPassword.getText().toString();

        if (name.isEmpty()) {
            editRegName.setError("Full name is required");
            editRegName.requestFocus();
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editRegEmail.setError("Valid email is required");
            editRegEmail.requestFocus();
            return;
        }
        if (phone.isEmpty()) {
            editRegPhone.setError("Phone number is required");
            editRegPhone.requestFocus();
            return;
        }
        if (password.length() < 6) {
            editRegPassword.setError("Password must be at least 6 characters");
            editRegPassword.requestFocus();
            return;
        }
        if (!password.equals(confirmPassword)) {
            editRegConfirmPassword.setError("Passwords do not match");
            editRegConfirmPassword.requestFocus();
            return;
        }

        setLoading(true);
        userManager.register(name, email, phone, address, city, password, new UserManager.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                setLoading(false);
                Toast.makeText(RegisterActivity.this, "Account created! Welcome, " + user.getName(), Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressRegister.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }
}
