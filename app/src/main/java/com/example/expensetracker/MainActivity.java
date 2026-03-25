package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import com.example.expensetracker.Feature.Activity.ChucNangActivity;

public class MainActivity extends AppCompatActivity {

    private LinearLayout btnTinhNang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = new Intent(this, TrangChuActivity.class);
        startActivity(intent);
        finish();
    }
}