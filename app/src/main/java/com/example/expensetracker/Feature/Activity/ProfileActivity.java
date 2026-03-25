package com.example.expensetracker.Feature.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.Feature.Activity.LoaiChiTieu.LoadLoaiChitieuActivity;
import com.example.expensetracker.R;
import com.example.expensetracker.TrangChuActivity;
import com.example.expensetracker.Feature.Activity.ChucNangActivity;
import com.example.expensetracker.authen.LoginActivity;
import com.example.expensetracker.authen.QuenMKActivity;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    // Components trong App Bar và Profile Header
    private ImageView buttonSettings;
    private TextView profileUserName;
    private TextView profileUserEmail;
    private MaterialButton buttonEditProfile;

    // Quick Actions
    private LinearLayout actionSettings;
    private LinearLayout actionBackup;
    private LinearLayout actionSync;
    private LinearLayout actionLogout;

    // Menu Items
    private LinearLayout menuProfileSecurity;
    private LinearLayout menuManageCategories;
    private LinearLayout menuBackupSync;
    private LinearLayout menuAbout;

    // Bottom Navigation
    private LinearLayout navHome, navReport, navProfile, navSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        loadUserProfileData();
        setupClickListeners();
        setupBottomNavigation();
    }

    private void initViews() {
        buttonSettings = findViewById(R.id.button_settings);
        profileUserName = findViewById(R.id.profile_ten_nguoi_dung);
        profileUserEmail = findViewById(R.id.profile_email_nguoi_dung);
        buttonEditProfile = findViewById(R.id.button_edit_profile);

        actionSettings = findViewById(R.id.action_settings);
        actionBackup = findViewById(R.id.action_backup);
        actionSync = findViewById(R.id.action_sync);
        actionLogout = findViewById(R.id.action_logout);

        menuProfileSecurity = findViewById(R.id.menu_profile_security);
        menuManageCategories = findViewById(R.id.menu_manage_categories);
        menuBackupSync = findViewById(R.id.menu_backup_sync);
        menuAbout = findViewById(R.id.menu_about);

        navHome = findViewById(R.id.nav_home);
        navReport = findViewById(R.id.nav_report);
        navProfile = findViewById(R.id.nav_profile);
        navSettings = findViewById(R.id.nav_settings);
    }

    private void loadUserProfileData() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userName = sharedPreferences.getString("USER_NAME", "Người dùng");
        String userEmail = sharedPreferences.getString("EMAIL", "Email@example.com");

        profileUserName.setText(userName);
        profileUserEmail.setText(userEmail);
    }

    private void setupClickListeners() {
        buttonSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        buttonEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditProfileActivity.class);
            startActivity(intent);
        });

        actionSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        actionBackup.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng Sao lưu đang được phát triển", Toast.LENGTH_SHORT).show();
        });

        actionSync.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng Đồng bộ đang được phát triển", Toast.LENGTH_SHORT).show();
        });

        actionLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Đang đăng xuất", Toast.LENGTH_SHORT).show();
            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        menuProfileSecurity.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuenMKActivity.class);
            startActivity(intent);
        });

        menuManageCategories.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoadLoaiChitieuActivity.class);
            startActivity(intent);
        });

        menuBackupSync.setOnClickListener(v -> {
            Toast.makeText(this, "Chuyển đến màn hình Sao lưu & Đồng bộ", Toast.LENGTH_SHORT).show();
        });

        menuAbout.setOnClickListener(v -> {
            Toast.makeText(this, "Hiển thị thông tin Giới thiệu ứng dụng", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupBottomNavigation() {
        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                Intent intent = new Intent(this, TrangChuActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (navReport != null) {
            navReport.setOnClickListener(v -> {
                Intent intent = new Intent(this, ChucNangActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (navProfile != null) {
            navProfile.setOnClickListener(v -> {
                // Đã ở Profile, không làm gì
            });
        }

        if (navSettings != null) {
            navSettings.setOnClickListener(v -> {
                Intent intent = new Intent(this, SettingsActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}