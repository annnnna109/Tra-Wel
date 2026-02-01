package com.example.tra_wel;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class SavedDataActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private int userId;
    private ListView lvSavedData;
    private MaterialButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_data);

        lvSavedData = findViewById(R.id.lvSavedData);
        btnBack = findViewById(R.id.btnBack);

        // Получаем userId из Intent
        userId = getIntent().getIntExtra("userId", -1);

        // Инициализация базы данных
        databaseHelper = new DatabaseHelper(this);

        // Загружаем сохраненные данные
        loadSavedData();

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadSavedData() {
        if (userId == -1) {
            Toast.makeText(this, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<String> allData = new ArrayList<>();

        // Добавляем избранные события
        ArrayList<String> favoriteEvents = databaseHelper.getFavoriteEvents(userId);
        if (!favoriteEvents.isEmpty()) {
            allData.add("=== ИЗБРАННЫЕ СОБЫТИЯ ===");
            allData.addAll(favoriteEvents);
        }

        // Добавляем воспоминания
        ArrayList<String> memories = databaseHelper.getMemories(userId);
        if (!memories.isEmpty()) {
            allData.add("=== ВОСПОМИНАНИЯ ===");
            allData.addAll(memories);
        }

        // Добавляем выбранные города
        ArrayList<String> cities = new ArrayList<>(databaseHelper.getUserCities(userId));
        if (!cities.isEmpty()) {
            allData.add("=== ВЫБРАННЫЕ ГОРОДА ===");
            allData.addAll(cities);
        }

        if (allData.isEmpty()) {
            allData.add("Нет сохраненных данных");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, allData);
        lvSavedData.setAdapter(adapter);
    }
}
