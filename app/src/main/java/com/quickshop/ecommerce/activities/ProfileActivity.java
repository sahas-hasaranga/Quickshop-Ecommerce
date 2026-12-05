package com.quickshop.ecommerce.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.User;
import com.quickshop.ecommerce.utils.BottomNavHelper;
import com.quickshop.ecommerce.utils.UserManager;

public class ProfileActivity extends AppCompatActivity {

    private UserManager userManager;

    private TextView txtProfileName;
    private TextView txtProfileEmail;
    private TextView txtProfilePhone;
    private TextView txtProfileAddress;

    private EditText editProfileName;
    private EditText editProfilePhone;
    private EditText editProfileAddress;
    private EditText editProfileCity;
    private Button btnSaveProfile;
    private Button btnLogout;

    private SwitchCompat switchDarkMode;
    private CardView cardSellerHub;
    private RelativeLayout btnProfileOrders;
    private ImageView btnProfileBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userManager = UserManager.getInstance(this);

        initViews();
        BottomNavHelper.setup(this, BottomNavHelper.TAB_PROFILE);
        loadUserData();

        userManager.refreshCurrentUserFromCloud(new UserManager.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                loadUserData();
            }

            @Override
            public void onError(String message) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.updateCartBadge(this);
        loadUserData();
    }

    private void initViews() {
        btnProfileBack = findViewById(R.id.btnProfileBack);
        txtProfileName = findViewById(R.id.txtProfileName);
        txtProfileEmail = findViewById(R.id.txtProfileEmail);
        txtProfilePhone = findViewById(R.id.txtProfilePhone);
        txtProfileAddress = findViewById(R.id.txtProfileAddress);

        editProfileName = findViewById(R.id.editProfileName);
        editProfilePhone = findViewById(R.id.editProfilePhone);
        editProfileAddress = findViewById(R.id.editProfileAddress);
        editProfileCity = findViewById(R.id.editProfileCity);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);

        switchDarkMode = findViewById(R.id.switchDarkMode);
        cardSellerHub = findViewById(R.id.cardSellerHub);
        btnProfileOrders = findViewById(R.id.btnProfileOrders);

        btnProfileBack.setOnClickListener(v -> finish());

        // Dark Mode Toggle
        switchDarkMode.setChecked(userManager.isDarkMode());
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            userManager.setDarkMode(isChecked);
        });

        // Seller Hub
        cardSellerHub.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SellerDashboardActivity.class);
            startActivity(intent);
        });

        // Orders History
        btnProfileOrders.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, OrdersHistoryActivity.class);
            startActivity(intent);
        });

        // Save Profile
        btnSaveProfile.setOnClickListener(v -> {
            String name = editProfileName.getText().toString().trim();
            String phone = editProfilePhone.getText().toString().trim();
            String address = editProfileAddress.getText().toString().trim();
            String city = editProfileCity.getText().toString().trim();

            if (name.isEmpty()) {
                editProfileName.setError("Name is required");
                return;
            }

            userManager.updateProfile(name, phone, address, city);
            loadUserData();
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
        });

        // Sign Out
        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Sign Out")
                    .setMessage("Are you sure you want to sign out of QuickShop?")
                    .setPositiveButton("Sign Out", (dialog, which) -> {
                        userManager.logout();
                        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void loadUserData() {
        User user = userManager.getCurrentUser();
        if (user != null) {
            txtProfileName.setText(user.getName());
            txtProfileEmail.setText(user.getEmail());
            txtProfilePhone.setText(user.getPhone() != null && !user.getPhone().isEmpty() ? user.getPhone() : "Add phone number");

            String addr = user.getAddress() != null ? user.getAddress() : "";
            String city = user.getCity() != null ? user.getCity() : "";
            String combined = (!addr.isEmpty() && !city.isEmpty()) ? addr + ", " + city : (addr + city);
            txtProfileAddress.setText(combined.isEmpty() ? "Add delivery address" : combined);

            editProfileName.setText(user.getName());
            editProfilePhone.setText(user.getPhone());
            editProfileAddress.setText(user.getAddress());
            editProfileCity.setText(user.getCity());
        }
    }
}
