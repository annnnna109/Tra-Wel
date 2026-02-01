package com.example.tra_wel;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class CitySelectionActivity extends AppCompatActivity {

    private GridView gvCities;
    private MaterialButton btnNext, btnBack;
    private Set<String> selectedCities = new HashSet<>();
    private DatabaseHelper databaseHelper;
    private int userId;

    private final String[] cities = {
            "Москва", "Санкт-Петербург", "Новосибирск", "Екатеринбург", "Казань",
            "Нижний Новгород", "Челябинск", "Самара", "Омск", "Ростов-на-Дону",
            "Уфа", "Красноярск", "Воронеж", "Пермь", "Волгоград",
            "Краснодар", "Саратов", "Тюмень", "Тольятти", "Ижевск",
            "Барнаул", "Ульяновск", "Иркутск", "Хабаровск", "Ярославль",
            "Владивосток", "Махачкала", "Томск", "Оренбург", "Кемерово"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_city_selection);

        gvCities = findViewById(R.id.gvCities);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);

        // Получаем userId из Intent
        userId = getIntent().getIntExtra("userId", -1);
        String username = getIntent().getStringExtra("username");

        // Инициализация базы данных
        databaseHelper = new DatabaseHelper(this);

        // Настройка тулбара
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(username != null ?
                    "Выбор городов для " + username : "Выбор городов");
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        // Загружаем ранее выбранные города из базы данных
        if (userId != -1) {
            selectedCities = databaseHelper.getUserCities(userId);
        }

        // Создаем адаптер
        CityAdapter adapter = new CityAdapter();
        gvCities.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        btnNext.setOnClickListener(v -> {
            if (selectedCities.isEmpty()) {
                Toast.makeText(this, "Выберите хотя бы один город", Toast.LENGTH_SHORT).show();
                return;
            }

            // Сохраняем выбранные города в базу данных
            if (userId != -1) {
                databaseHelper.saveUserCities(userId, selectedCities);
                Toast.makeText(this,
                        "Сохранено городов: " + selectedCities.size(),
                        Toast.LENGTH_SHORT).show();
            }

            Intent intent = new Intent(CitySelectionActivity.this, EventsActivity.class);
            intent.putStringArrayListExtra("selectedCities", new ArrayList<>(selectedCities));
            intent.putExtra("userId", userId);
            intent.putExtra("username", username);
            startActivity(intent);
        });
    }

    // Внутренний класс CityAdapter
    private class CityAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return cities.length;
        }

        @Override
        public Object getItem(int position) {
            return cities[position];
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;

            if (convertView == null) {
                convertView = LayoutInflater.from(CitySelectionActivity.this)
                        .inflate(R.layout.item_city, parent, false);
                holder = new ViewHolder();
                holder.tvCityName = convertView.findViewById(R.id.tvCityName);
                holder.ivCityIcon = convertView.findViewById(R.id.ivCityIcon);
                holder.ivCheck = convertView.findViewById(R.id.ivCheck);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            String city = cities[position];
            holder.tvCityName.setText(city);

            // Устанавливаем разный цвет иконки для разных городов
            int colorIndex = position % 5;
            int iconColor;
            switch (colorIndex) {
                case 0: iconColor = R.color.primary_color; break;
                case 1: iconColor = R.color.secondary_color; break;
                case 2: iconColor = R.color.success_green; break;
                case 3: iconColor = R.color.warning_yellow; break;
                default: iconColor = R.color.error_red; break;
            }
            holder.ivCityIcon.setColorFilter(ContextCompat.getColor(
                    CitySelectionActivity.this, iconColor));

            // Показываем/скрываем галочку в зависимости от выбора
            if (selectedCities.contains(city)) {
                holder.ivCheck.setVisibility(View.VISIBLE);
                convertView.setBackgroundColor(ContextCompat.getColor(
                        CitySelectionActivity.this, R.color.primary_light));
            } else {
                holder.ivCheck.setVisibility(View.GONE);
                convertView.setBackgroundColor(ContextCompat.getColor(
                        CitySelectionActivity.this, R.color.white));
            }

            // Обработка клика по городу
            convertView.setOnClickListener(v -> {
                if (selectedCities.contains(city)) {
                    selectedCities.remove(city);
                    holder.ivCheck.setVisibility(View.GONE);
                    v.setBackgroundColor(ContextCompat.getColor(
                            CitySelectionActivity.this, R.color.white));
                } else {
                    selectedCities.add(city);
                    holder.ivCheck.setVisibility(View.VISIBLE);
                    v.setBackgroundColor(ContextCompat.getColor(
                            CitySelectionActivity.this, R.color.primary_light));
                }

                // Обновляем счетчик выбранных городов в заголовке
                updateSelectedCount();
            });

            return convertView;
        }

        private void updateSelectedCount() {
            if (getSupportActionBar() != null) {
                String title = getSupportActionBar().getTitle().toString();
                // Убираем старый счетчик если есть
                if (title.contains("(")) {
                    title = title.substring(0, title.indexOf("(")).trim();
                }
                // Добавляем новый счетчик
                if (!selectedCities.isEmpty()) {
                    title += " (" + selectedCities.size() + " выбрано)";
                }
                getSupportActionBar().setTitle(title);
            }
        }

        class ViewHolder {
            TextView tvCityName;
            ImageView ivCityIcon;
            ImageView ivCheck;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Обновляем счетчик при возвращении на экран
        if (getSupportActionBar() != null && !selectedCities.isEmpty()) {
            String title = getSupportActionBar().getTitle().toString();
            if (!title.contains("(")) {
                title += " (" + selectedCities.size() + " выбрано)";
                getSupportActionBar().setTitle(title);
            }
        }
    }
}