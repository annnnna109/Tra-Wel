package com.example.tra_wel;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MemoriesActivity extends AppCompatActivity {

    private static final int PICK_IMAGES_REQUEST = 1;
    private static final int MAX_PHOTOS = 10;

    private MaterialButton btnAddPhoto, btnSaveMemory, btnFinish;
    private TextInputEditText etMemoryNote;
    private TextView tvPhotoCount;
    private RecyclerView rvPhotos;
    private PhotoAdapter photoAdapter;
    private DatabaseHelper databaseHelper;
    private int userId;
    private String username;

    private List<Uri> photoUris = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memories);

        // Получаем данные из Intent
        userId = getIntent().getIntExtra("userId", -1);
        username = getIntent().getStringExtra("username");

        // Инициализация базы данных
        databaseHelper = new DatabaseHelper(this);

        // Инициализация элементов
        btnAddPhoto = findViewById(R.id.btnAddPhoto);
        btnSaveMemory = findViewById(R.id.btnSaveMemory);
        btnFinish = findViewById(R.id.btnFinish);
        etMemoryNote = findViewById(R.id.etMemoryNote);
        tvPhotoCount = findViewById(R.id.tvPhotoCount);
        rvPhotos = findViewById(R.id.rvPhotos);

        // Настройка тулбара
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);

            String title = "Воспоминания";
            if (username != null) {
                title += " " + username;
            }
            getSupportActionBar().setTitle(title);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        // Настройка RecyclerView для фотографий
        rvPhotos.setLayoutManager(new GridLayoutManager(this, 3));
        photoAdapter = new PhotoAdapter();
        rvPhotos.setAdapter(photoAdapter);

        updatePhotoCount();

        // Обработка добавления фотографий
        btnAddPhoto.setOnClickListener(v -> {
            if (photoUris.size() >= MAX_PHOTOS) {
                Toast.makeText(this,
                        String.format("Можно загрузить не более %d фотографий", MAX_PHOTOS),
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(Intent.createChooser(intent, "Выберите фото"), PICK_IMAGES_REQUEST);
        });

        // Обработка сохранения воспоминаний
        btnSaveMemory.setOnClickListener(v -> {
            String note = etMemoryNote.getText().toString().trim();

            if (note.isEmpty() && photoUris.isEmpty()) {
                Toast.makeText(this, "Добавьте хотя бы фото или заметку", Toast.LENGTH_SHORT).show();
                return;
            }

            // Сохраняем в базу данных
            if (userId != -1) {
                // Преобразуем список URI в строку
                StringBuilder photoPaths = new StringBuilder();
                for (Uri uri : photoUris) {
                    photoPaths.append(uri.toString()).append(",");
                }
                String paths = photoPaths.length() > 0 ?
                        photoPaths.substring(0, photoPaths.length() - 1) : "";

                // Добавляем текущую дату
                String currentDate = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                        .format(new Date());

                if (databaseHelper.saveMemory(userId, note, paths)) {
                    Toast.makeText(this, "Воспоминания сохранены!", Toast.LENGTH_SHORT).show();

                    // Очищаем форму после сохранения
                    etMemoryNote.setText("");
                    photoUris.clear();
                    photoAdapter.notifyDataSetChanged();
                    updatePhotoCount();

                    // Показываем сохраненные воспоминания
                    showSavedMemories();
                } else {
                    Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
            }
        });

        // Обработка завершения
        btnFinish.setOnClickListener(v -> {
            showCompletionDialog();
        });

        // Загружаем сохраненные воспоминания при открытии
        if (userId != -1) {
            loadExistingMemories();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGES_REQUEST && resultCode == RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                // Выбрано несколько фото
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    if (photoUris.size() >= MAX_PHOTOS) {
                        Toast.makeText(this,
                                String.format("Добавлено максимальное количество фото (%d)", MAX_PHOTOS),
                                Toast.LENGTH_SHORT).show();
                        break;
                    }

                    Uri imageUri = data.getClipData().getItemAt(i).getUri();
                    photoUris.add(imageUri);
                }
            } else if (data.getData() != null) {
                // Выбрано одно фото
                if (photoUris.size() < MAX_PHOTOS) {
                    Uri imageUri = data.getData();
                    photoUris.add(imageUri);
                } else {
                    Toast.makeText(this,
                            String.format("Достигнут лимит в %d фотографий", MAX_PHOTOS),
                            Toast.LENGTH_SHORT).show();
                }
            }

            photoAdapter.notifyDataSetChanged();
            updatePhotoCount();

            if (!photoUris.isEmpty()) {
                Toast.makeText(this,
                        String.format("Добавлено %d фото", photoUris.size()),
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updatePhotoCount() {
        tvPhotoCount.setText(String.format("Фотографий: %d/%d", photoUris.size(), MAX_PHOTOS));
    }

    private void loadExistingMemories() {
        ArrayList<String> memories = databaseHelper.getMemories(userId);
        if (!memories.isEmpty()) {
            Toast.makeText(this,
                    String.format("У вас %d сохраненных воспоминаний", memories.size()),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void showSavedMemories() {
        // Переход на экран просмотра сохраненных данных
        Intent intent = new Intent(this, SavedDataActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("username", username);
        startActivity(intent);
    }

    private void showCompletionDialog() {
        // Создаем кастомный диалог завершения
        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(this);

        builder.setTitle("Завершение путешествия")
                .setMessage("Вы уверены, что хотите завершить создание воспоминаний?")
                .setPositiveButton("ДА, ЗАВЕРШИТЬ", (dialog, which) -> {
                    completeJourney();
                })
                .setNegativeButton("ЕЩЁ ОСТАТЬСЯ", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setNeutralButton("ПРОСМОТРЕТЬ СОХРАНЕННОЕ", (dialog, which) -> {
                    showSavedMemories();
                })
                .show();
    }

    private void completeJourney() {
        Toast.makeText(this,
                "Путешествие завершено! Спасибо за использование Tra-Wel!",
                Toast.LENGTH_LONG).show();

        // Возвращаемся на главный экран
        Intent intent = new Intent(MemoriesActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    // Адаптер для отображения фотографий
    private class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_photo, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

            holder.tvPhotoNumber.setText(String.valueOf(position + 1));


            // Обработка удаления фотографии
            holder.ivRemove.setOnClickListener(v -> {
                if (position < photoUris.size()) {
                    photoUris.remove(position);
                    notifyDataSetChanged();
                    updatePhotoCount();
                    Toast.makeText(MemoriesActivity.this, "Фото удалено", Toast.LENGTH_SHORT).show();
                }
            });

            // Обработка клика по фотографии
            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(MemoriesActivity.this,
                        String.format("Фото %d", position + 1),
                        Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() {
            return photoUris.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivPhoto, ivRemove;
            TextView tvPhotoNumber;

            ViewHolder(View itemView) {
                super(itemView);
                ivPhoto = itemView.findViewById(R.id.ivPhoto);
                ivRemove = itemView.findViewById(R.id.ivRemove);
                tvPhotoNumber = itemView.findViewById(R.id.tvPhotoNumber);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Закрываем соединение с базой данных
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}