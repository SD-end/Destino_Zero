package com.sebastian.destinozero.ui.history;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.sebastian.destinozero.databinding.ActivityHistoryBinding;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityHistoryBinding binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnVoltar.setOnClickListener(v -> finish());
    }
}
