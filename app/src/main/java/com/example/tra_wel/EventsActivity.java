package com.example.tra_wel;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EventsActivity extends AppCompatActivity {

    private MaterialButton btnEventsNext, btnEventsBack;
    private ArrayList<String> selectedCities;
    private DatabaseHelper databaseHelper;
    private int userId;
    private String username;

    // Массивы данных для событий
    private final String[] eventTypes = {"Выставка", "Концерт", "Спектакль", "Фестиваль", "Экскурсия"};
    private final String[] eventLocations = {"Музей изобразительных искусств", "Филармония",
            "Драматический театр", "Центральная площадь",
            "Галерея 'Арт-Сфера'", "Концертный зал", "Парк культуры"};
    private final String[] eventTitles = {"Русское искусство", "Симфонический оркестр", "Чайка",
            "Фестиваль уличной еды", "Современное искусство",
            "Джазовый вечер", "Балет 'Лебединое озеро'",
            "Кинофестиваль", "Фотография 'Город в объективе'",
            "Рок-концерт 'Легенды 90-х'"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        btnEventsNext = findViewById(R.id.btnEventsNext);
        btnEventsBack = findViewById(R.id.btnEventsBack);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        androidx.viewpager.widget.ViewPager viewPager = findViewById(R.id.viewPager);

        // Получаем данные из Intent
        selectedCities = getIntent().getStringArrayListExtra("selectedCities");
        userId = getIntent().getIntExtra("userId", -1);
        username = getIntent().getStringExtra("username");

        // Инициализация базы данных
        databaseHelper = new DatabaseHelper(this);

        // Настройка тулбара
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);

            String title = "События";
            if (username != null) {
                title += " для " + username;
            }
            if (selectedCities != null && !selectedCities.isEmpty()) {
                title += " (" + selectedCities.size() + " городов)";
            }
            getSupportActionBar().setTitle(title);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        // Настройка табов
        String[] tabTitles = {"Все события", "Выставки", "Концерты", "Спектакли", "Фестивали"};
        for (String title : tabTitles) {
            tabLayout.addTab(tabLayout.newTab().setText(title));
        }

        EventsPagerAdapter adapter = new EventsPagerAdapter(tabTitles);
        viewPager.setAdapter(adapter);
        tabLayout.setupWithViewPager(viewPager);

        btnEventsBack.setOnClickListener(v -> finish());

        btnEventsNext.setOnClickListener(v -> {
            Intent intent = new Intent(EventsActivity.this, MemoriesActivity.class);
            intent.putExtra("userId", userId);
            intent.putExtra("username", username);
            startActivity(intent);
        });
    }

    // Адаптер для ViewPager
    private class EventsPagerAdapter extends androidx.viewpager.widget.PagerAdapter {

        private final String[] tabTitles;

        public EventsPagerAdapter(String[] tabTitles) {
            this.tabTitles = tabTitles;
        }

        @Override
        public int getCount() {
            return tabTitles.length;
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            View view = LayoutInflater.from(EventsActivity.this)
                    .inflate(R.layout.activity_events_tab, container, false);

            RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
            recyclerView.setLayoutManager(new LinearLayoutManager(EventsActivity.this));
            recyclerView.setAdapter(new EventsAdapter(position));

            container.addView(view);
            return view;
        }

        @Override
        public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
            container.removeView((View) object);
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return tabTitles[position];
        }
    }

    // Адаптер для RecyclerView событий
    private class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.ViewHolder> {

        private final List<Event> events;
        private final int tabPosition;
        private final Random random = new Random();

        public EventsAdapter(int tabPosition) {
            this.tabPosition = tabPosition;
            this.events = generateEvents();
        }

        private List<Event> generateEvents() {
            List<Event> eventList = new ArrayList<>();

            // Определяем тип событий для текущего таба
            String currentType = tabPosition == 0 ? "Все" :
                    tabPosition == 1 ? "Выставка" :
                            tabPosition == 2 ? "Концерт" :
                                    tabPosition == 3 ? "Спектакль" : "Фестиваль";

            // Генерируем 15 событий
            for (int i = 1; i <= 15; i++) {
                String type = eventTypes[random.nextInt(eventTypes.length)];

                // Пропускаем если не подходит для текущего таба
                if (!currentType.equals("Все") && !type.equals(currentType)) {
                    continue;
                }

                Event event = new Event();
                event.id = i;
                event.type = type;
                event.title = eventTitles[random.nextInt(eventTitles.length)] + " " + i;
                event.location = eventLocations[random.nextInt(eventLocations.length)];
                event.city = selectedCities != null && !selectedCities.isEmpty() ?
                        selectedCities.get(random.nextInt(selectedCities.size())) : "Москва";
                event.date = (15 + i) + " января 2024";
                event.time = (18 + (i % 6)) + ":00";
                event.price = (500 + i * 100) + " ₽";
                event.description = "Интересное мероприятие для любителей " + type.toLowerCase() +
                        ". Уникальная возможность погрузиться в мир искусства и культуры.";

                eventList.add(event);
            }
            return eventList;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_event, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Event event = events.get(position);

            // Устанавливаем данные события
            holder.tvEventType.setText(getEmojiForType(event.type) + " " + event.type);
            holder.tvEventTitle.setText(event.title);
            holder.tvLocation.setText(event.location + ", " + event.city);
            holder.tvDate.setText(event.date);
            holder.tvTime.setText(event.time);
            holder.tvPrice.setText(event.price);

            // Проверяем, находится ли событие в избранном
            boolean isFavorite = false;
            if (userId != -1) {
                isFavorite = databaseHelper.isEventFavorite(userId, event.title);
            }

            if (isFavorite) {
                holder.ivFavorite.setImageResource(R.drawable.ic_favorite);
                holder.ivFavorite.setTag(true);
            } else {
                holder.ivFavorite.setImageResource(R.drawable.ic_favorite_border);
                holder.ivFavorite.setTag(false);
            }

            // Обработка клика по избранному
            holder.ivFavorite.setOnClickListener(v -> {
                boolean currentFavoriteStatus = holder.ivFavorite.getTag() != null &&
                        (boolean) holder.ivFavorite.getTag();

                if (currentFavoriteStatus) {
                    // Удаляем из избранного
                    if (userId != -1) {
                        if (databaseHelper.removeFavoriteEvent(userId, event.title)) {
                            holder.ivFavorite.setImageResource(R.drawable.ic_favorite_border);
                            holder.ivFavorite.setTag(false);
                            Toast.makeText(EventsActivity.this,
                                    "Удалено из избранного", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    // Добавляем в избранное
                    if (userId != -1) {
                        if (databaseHelper.addFavoriteEvent(userId, event.title, event.type,
                                event.location, event.date, event.time)) {
                            holder.ivFavorite.setImageResource(R.drawable.ic_favorite);
                            holder.ivFavorite.setTag(true);
                            Toast.makeText(EventsActivity.this,
                                    "Добавлено в избранное", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

            // Обработка клика по всей карточке
            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(EventsActivity.this,
                        event.description, Toast.LENGTH_LONG).show();
            });
        }

        private String getEmojiForType(String type) {
            switch (type) {
                case "Выставка": return "🎨";
                case "Концерт": return "🎭";
                case "Спектакль": return "🎪";
                case "Фестиваль": return "🎡";
                case "Экскурсия": return "🚶";
                default: return "📅";
            }
        }

        @Override
        public int getItemCount() {
            return events.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvEventType, tvEventTitle, tvLocation, tvDate, tvTime, tvPrice;
            ImageView ivFavorite;

            ViewHolder(View itemView) {
                super(itemView);
                tvEventType = itemView.findViewById(R.id.tvEventType);
                tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
                tvLocation = itemView.findViewById(R.id.tvLocation);
                tvDate = itemView.findViewById(R.id.tvDate);
                tvTime = itemView.findViewById(R.id.tvTime);
                tvPrice = itemView.findViewById(R.id.tvPrice);
                ivFavorite = itemView.findViewById(R.id.ivFavorite);
            }
        }

        class Event {
            int id;
            String type;
            String title;
            String location;
            String city;
            String date;
            String time;
            String price;
            String description;
        }
    }
}