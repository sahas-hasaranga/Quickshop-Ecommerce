package com.quickshop.ecommerce.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.utils.ProductRepository;
import com.quickshop.ecommerce.utils.UserManager;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UserManager userManager = UserManager.getInstance(this);
        userManager.applyTheme();
        setContentView(R.layout.activity_splash);

        // Initialize ProductRepository with application context so local + cloud sync works early
        ProductRepository.getInstance().init(this);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent;
            if (userManager.isLoggedIn()) {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, 1200);
    }
}
