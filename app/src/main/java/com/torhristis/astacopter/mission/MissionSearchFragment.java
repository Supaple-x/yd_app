package com.torhristis.astacopter.mission;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.torhristis.astacopter.MainActivity;
import com.torhristis.astacopter.R;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class PointDataAdapter extends RecyclerView.Adapter<PointDataAdapter.ViewHolder> {
    private List<MainActivity.PointData> pointDataList;
    private OnPointClickListener pointClickListener;
    private int selectedPosition = -1;

    // Поля для шрифта и размера
    private Typeface customTypeface = null;
    private float textSizeSp = 24f; // Размер шрифта 24sp

    public interface OnPointClickListener {
        void onPointClick(MainActivity.PointData pointData, int position);
        void onPointSelected(MainActivity.PointData pointData, int position);
    }

    public PointDataAdapter(List<MainActivity.PointData> pointDataList) {
        this.pointDataList = pointDataList;
    }

    // Метод для установки шрифта и размера
    public void setCustomTypeface(Typeface typeface, float sizeSp) {
        this.customTypeface = typeface;
        this.textSizeSp = sizeSp;
        notifyDataSetChanged();
    }

    // Метод для установки только размера
    public void setTextSize(float sizeSp) {
        this.textSizeSp = sizeSp;
        notifyDataSetChanged();
    }

    public void setPointClickListener(OnPointClickListener listener) {
        this.pointClickListener = listener;
    }

    public void setSelectedPosition(int position) {
        int previousPosition = selectedPosition;
        selectedPosition = position;

        if (previousPosition != -1 && previousPosition < pointDataList.size()) {
            notifyItemChanged(previousPosition);
        }
        if (selectedPosition != -1 && selectedPosition < pointDataList.size()) {
            notifyItemChanged(selectedPosition);
        }
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public MainActivity.PointData getSelectedItem() {
        if (selectedPosition >= 0 && selectedPosition < pointDataList.size()) {
            return pointDataList.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_point, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MainActivity.PointData pointData = pointDataList.get(position);

        // Устанавливаем имя
        holder.nameTextView.setText(pointData.getName());

        // Определяем тип объекта
        String typeText = getTypeText(pointData.getPointType());
        holder.typeTextView.setText(typeText);

        // СКРЫВАЕМ КООРДИНАТЫ - делаем TextView невидимым
        holder.coordinatesTextView.setVisibility(View.GONE);

        // Цвет в зависимости от типа
        int color = getColorForType(pointData.getPointType());
        holder.typeTextView.setTextColor(color);

        // Применяем настройки шрифта и размера
        if (customTypeface != null) {
            holder.nameTextView.setTypeface(customTypeface);
            holder.typeTextView.setTypeface(customTypeface);
        }

        // Устанавливаем размер шрифта
        holder.nameTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        holder.typeTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);

        // Жирный шрифт для типа
        holder.typeTextView.setTypeface(holder.typeTextView.getTypeface(), Typeface.BOLD);

        // Подсветка выбранного элемента
        if (position == selectedPosition) {
            holder.itemView.setBackgroundColor(Color.argb(100, 65, 105, 225));
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
        }

        // Обработка клика
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                setSelectedPosition(pos);

                if (pointClickListener != null) {
                    pointClickListener.onPointClick(pointData, pos);
                    pointClickListener.onPointSelected(pointData, pos);
                }

                // Показываем информацию в Toast
                String coordinates = getCoordinates(pointData);
                String info = String.format("%s (%s)\nКоординаты: %s",
                        pointData.getName(),
                        typeText,
                        coordinates);
                Toast.makeText(v.getContext(), info, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return pointDataList.size();
    }

    // Метод для обновления данных
    public void updateData(List<MainActivity.PointData> newData) {
        this.pointDataList = newData;
        notifyDataSetChanged();
    }

    private String getTypeText(int pointType) {
        switch (pointType) {
            case 1: return "P";
            case 2: return "L";
            case 3: return "A";
            case 4: return "Z";
            case 5: return "Временный полигон";
            default: return "Неизвестно";
        }
    }

    private String getCoordinates(MainActivity.PointData pointData) {
        byte[] data = pointData.getData();
        if (data == null || data.length < 16) {
            return "Нет координат";
        }
        try {
            ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            double lat = buffer.getDouble(0);
            double lon = buffer.getDouble(8);
            return String.format("%.6f, %.6f", lat, lon);
        } catch (Exception e) {
            e.printStackTrace();
            return "Ошибка чтения";
        }
    }

    private int getColorForType(int pointType) {
        switch (pointType) {
            case 1: return Color.BLACK;
            case 2: return Color.BLACK;
            case 3: return Color.BLACK;
            case 4: return Color.BLACK;
            case 5: return Color.BLACK;
            default: return Color.BLACK;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView typeTextView;
        TextView coordinatesTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            typeTextView = itemView.findViewById(R.id.typeTextView);
            coordinatesTextView = itemView.findViewById(R.id.coordinatesTextView);
        }
    }
}

public class MissionSearchFragment extends Fragment {
    private static final String PREF_NAME = "MissionSearchPrefs";
    private static final String KEY_SHOW_TYPE1 = "show_type1";
    private static final String KEY_SHOW_TYPE2 = "show_type2";
    private static final String KEY_SHOW_TYPE3 = "show_type3";
    private static final String KEY_SHOW_TYPE4 = "show_type4";
    private static final String KEY_TEXT_SIZE = "text_size";

    private View view;
    private ImageButton btnMissionSearchPoint, btnMissionSearchCurve,
            btnMissionSearchPoligon, btnMissionSearchControl, btnMissionSearchClosed, btnSearch;
    private EditText editTextSearch; // Поле поиска
    private RecyclerView recyclerSearch;
    private MissionPointsViewModel missionPointsViewModel;

    // Флаги для фильтрации по типам
    private boolean showType1 = true; // Точки
    private boolean showType2 = true; // Кривые
    private boolean showType3 = true; // Полигоны
    private boolean showType4 = true; // Полетные задания
    private boolean showType5 = false; // Временные полигоны (обычно скрыты)

    private PointDataAdapter adapter;
    private List<MainActivity.PointData> allPoints = new ArrayList<>();
    private List<MainActivity.PointData> filteredPoints = new ArrayList<>();
    private List<MainActivity.PointData> searchResults = new ArrayList<>(); // Результаты поиска

    private String currentSearchQuery = ""; // Текущий поисковый запрос

    private SharedPreferences sharedPreferences;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_mission_search, container, false);

        initPreferences();
        loadFilterStates();
        initViews();
        initRecyclerView();
        setupViewModel();
        setupButtonListeners();
        setupSearchListener();

        return view;
    }

    private void initPreferences() {
        sharedPreferences = requireActivity().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private void loadFilterStates() {
        // Загружаем сохраненные состояния фильтров
        showType1 = sharedPreferences.getBoolean(KEY_SHOW_TYPE1, true);
        showType2 = sharedPreferences.getBoolean(KEY_SHOW_TYPE2, true);
        showType3 = sharedPreferences.getBoolean(KEY_SHOW_TYPE3, true);
        showType4 = sharedPreferences.getBoolean(KEY_SHOW_TYPE4, true);

        System.out.println("=== Загружены состояния фильтров ===");
        System.out.println("showType1: " + showType1);
        System.out.println("showType2: " + showType2);
        System.out.println("showType3: " + showType3);
        System.out.println("showType4: " + showType4);
    }

    private void saveFilterStates() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_SHOW_TYPE1, showType1);
        editor.putBoolean(KEY_SHOW_TYPE2, showType2);
        editor.putBoolean(KEY_SHOW_TYPE3, showType3);
        editor.putBoolean(KEY_SHOW_TYPE4, showType4);
        editor.apply();

        System.out.println("=== Сохранены состояния фильтров ===");
    }

    private void saveTextSize(float sizeSp) {
        sharedPreferences.edit().putFloat(KEY_TEXT_SIZE, sizeSp).apply();
    }

    private float loadTextSize() {
        return sharedPreferences.getFloat(KEY_TEXT_SIZE, 24f); // 24 - значение по умолчанию
    }

    private void initViews() {
        btnSearch = view.findViewById(R.id.btnSearch);
        btnMissionSearchPoint = view.findViewById(R.id.btnMissionSearchPoint);
        btnMissionSearchCurve = view.findViewById(R.id.btnMissionSearchCurve);
        btnMissionSearchPoligon = view.findViewById(R.id.btnMissionSearchPoligon);
        btnMissionSearchControl = view.findViewById(R.id.btnMissionSearchControl);
        btnMissionSearchClosed = view.findViewById(R.id.btnMissionSearchClosed);
        editTextSearch = view.findViewById(R.id.editTextSearch); // Добавьте это поле в ваш layout
        recyclerSearch = view.findViewById(R.id.recyclerSearch);

        // Изначальная настройка кнопок на основе загруженных состояний
        updateButtonAppearance();
    }

    private void initRecyclerView() {
        recyclerSearch.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PointDataAdapter(searchResults); // Используем searchResults вместо filteredPoints

        // Загружаем сохраненный размер шрифта и применяем
        float savedTextSize = loadTextSize();
        adapter.setCustomTypeface(Typeface.DEFAULT, savedTextSize);

        adapter.setPointClickListener(new PointDataAdapter.OnPointClickListener() {
            @Override
            public void onPointClick(MainActivity.PointData pointData, int position) {
                logPointInfo(pointData);
            }

            @Override
            public void onPointSelected(MainActivity.PointData pointData, int position) {
                MainActivity.PointData selectedPoint = adapter.getSelectedItem();
                if (selectedPoint != null) {
                    missionPointsViewModel.setSelectedCoordinates(selectedPoint);
                    missionPointsViewModel.setlatLngSearch(selectedPoint);

                    // При выборе объекта: сбрасываем подсветку поиска и очищаем поисковый запрос
                    clearSearchAndReset();
                }
            }
        });

        recyclerSearch.setAdapter(adapter);
    }

    // Метод для сброса поиска при выборе объекта
    private void clearSearchAndReset() {
        // Очищаем поле поиска
        editTextSearch.setText("");
        // Сбрасываем поисковый запрос
        currentSearchQuery = "";
        // Убираем желтую подсветку поля
        editTextSearch.setBackgroundColor(Color.WHITE);
        // Обновляем отображение (показываем все отфильтрованные точки)
        performSearch();
    }

    // Метод для настройки поиска
    private void setupSearchListener() {
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Не используется
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // При каждом изменении текста обновляем поиск
                currentSearchQuery = s.toString();
                performSearch();

                // Подкрашиваем поле в желтый цвет, если есть текст для поиска
                if (currentSearchQuery.length() > 0) {
                    editTextSearch.setBackgroundColor(Color.parseColor("#FFFF00")); // Желтый
                } else {
                    editTextSearch.setBackgroundColor(Color.WHITE); // Белый
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Не используется
            }
        });
    }

    // Метод для выполнения поиска
    private void performSearch() {
        searchResults.clear();

        // Сначала применяем фильтр по типам
        List<MainActivity.PointData> typeFiltered = new ArrayList<>();
        for (MainActivity.PointData point : allPoints) {
            if (point.getName() == null || point.getName().trim().isEmpty()) {
                continue;
            }

            int type = point.getPointType();
            switch (type) {
                case 1:
                    if (showType1) typeFiltered.add(point);
                    break;
                case 2:
                    if (showType2) typeFiltered.add(point);
                    break;
                case 3:
                    if (showType3) typeFiltered.add(point);
                    break;
                case 4:
                    if (showType4) typeFiltered.add(point);
                    break;
            }
        }

        // Затем применяем поиск по имени (если есть запрос)
        if (currentSearchQuery == null || currentSearchQuery.trim().isEmpty()) {
            // Если поисковый запрос пуст, показываем все отфильтрованные точки
            searchResults.addAll(typeFiltered);
        } else {
            // Ищем совпадения в именах (без учета регистра)
            String query = currentSearchQuery.toLowerCase().trim();
            for (MainActivity.PointData point : typeFiltered) {
                if (point.getName() != null &&
                        point.getName().toLowerCase().contains(query)) {
                    searchResults.add(point);
                }
            }
        }

        // Обновляем адаптер
        adapter.updateData(searchResults);

        // Сбрасываем выбранную позицию при новом поиске
        adapter.setSelectedPosition(-1);

        System.out.println("=== Результаты поиска ===");
        System.out.println("Запрос: '" + currentSearchQuery + "'");
        System.out.println("Найдено точек: " + searchResults.size());
    }

    private void setupViewModel() {
        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);

        missionPointsViewModel.getAllPointsLiveData().observe(getViewLifecycleOwner(), pointsMap -> {
            allPoints.clear();

            int totalPoints = 0;
            int pointsWithEmptyNames = 0;
            int validPointsAdded = 0;

            if (pointsMap != null) {
                for (Map.Entry<Integer, List<MainActivity.PointData>> entry : pointsMap.entrySet()) {
                    if (entry.getValue() != null) {
                        for (MainActivity.PointData pointData : entry.getValue()) {
                            totalPoints++;

                            if (pointData != null &&
                                    pointData.getName() != null &&
                                    !pointData.getName().trim().isEmpty()) {

                                allPoints.add(pointData);
                                validPointsAdded++;
                            } else {
                                pointsWithEmptyNames++;
                            }
                        }
                    }
                }
            }

            System.out.println("=== Статистика фильтрации ===");
            System.out.println("Всего точек получено: " + totalPoints);
            System.out.println("Точек с валидными именами: " + validPointsAdded);
            System.out.println("Точек с пустыми именами (отфильтровано): " + pointsWithEmptyNames);

            // Применяем фильтр и поиск
            performSearch();
        });
    }

    private void setupButtonListeners() {
        btnSearch.setOnClickListener(v -> {
            editTextSearch.setText("");
        });

        btnMissionSearchPoint.setOnClickListener(v -> {
            showType1 = !showType1;
            saveFilterStates();
            updateButtonAppearance();
            // При изменении фильтра обновляем поиск
            performSearch();
        });

        btnMissionSearchCurve.setOnClickListener(v -> {
            showType2 = !showType2;
            saveFilterStates();
            updateButtonAppearance();
            performSearch();
        });

        btnMissionSearchPoligon.setOnClickListener(v -> {
            showType3 = !showType3;
            saveFilterStates();
            updateButtonAppearance();
            performSearch();
        });

        btnMissionSearchControl.setOnClickListener(v -> {
            showType4 = !showType4;
            saveFilterStates();
            updateButtonAppearance();
            performSearch();
        });

        btnMissionSearchClosed.setOnClickListener(v -> {
            ObjectAnimator animator = ObjectAnimator.ofInt(
                    btnMissionSearchClosed,
                    "backgroundColor",
                    Color.GREEN,
                    Color.WHITE
            );
            animator.setDuration(100);
            animator.start();

            closeFragment();
        });
    }

    private void updateButtonAppearance() {
        updateButtonState(btnMissionSearchPoint, showType1, R.drawable.button_border_yellow, R.drawable.button_border);
        updateButtonState(btnMissionSearchCurve, showType2, R.drawable.button_border_yellow, R.drawable.button_border);
        updateButtonState(btnMissionSearchPoligon, showType3, R.drawable.button_border_yellow, R.drawable.button_border);
        updateButtonState(btnMissionSearchControl, showType4, R.drawable.button_border_yellow, R.drawable.button_border);
    }

    private void updateButtonState(ImageButton button, boolean isActive, int activeResId, int inactiveResId) {
        if (isActive) {
            button.setBackgroundResource(activeResId);
        } else {
            button.setBackgroundResource(inactiveResId);
        }
    }

    private void closeFragment() {
        FragmentManager fragmentManager = getParentFragmentManager();
        fragmentManager.popBackStack();
    }

    private void logPointInfo(MainActivity.PointData pointData) {
        System.out.println("=== Информация о точке ===");
        System.out.println("Имя: " + pointData.getName());
        System.out.println("Тип: " + pointData.getPointType());
        System.out.println("Данных: " + (pointData.getData() != null ? pointData.getData().length + " байт" : "нет"));
        System.out.println("Замкнут: " + pointData.isClosed());
        System.out.println("Цвет: #" + Integer.toHexString(pointData.getColor()));
        System.out.println("Выполнено: " + pointData.isCompleted());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (adapter != null) {
            adapter.setSelectedPosition(-1);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        saveFilterStates();
    }
}