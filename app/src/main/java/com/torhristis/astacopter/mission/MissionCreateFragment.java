package com.torhristis.astacopter.mission;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.torhristis.astacopter.MainActivity;
import com.torhristis.astacopter.R;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MissionCreateFragment extends Fragment {

    private View view;
    RecyclerView recyclerView;
    Spinner spinnerCreate;
    EditText editTextFileName, editTextHfly, editTextHorSpeed, editTextVertSpeed, editTextRadius, editTextTimout,
            editTextCorse, editTextLat, editTextLon;
    Switch switchCorse;

    private MissionPointsViewModel missionPointsViewModel;
    private Button btnOk, btnOut, btnDelet, btnLatLon;

    // Новый список для точек с полными данными
    private List<MissionPoint> points = new ArrayList<>();
    // Новый адаптер для номеров точек
    private NumberAdapter numberAdapter;
    // Индекс выбранной точки (-1, если ничего не выбрано)
    private int selectedIndex = -1;

    // Имя текущей миссии
    private String missionName = "";
    // Флаг для предотвращения рекурсии
    private boolean isUpdatingFromViewModel = false;
    private boolean isUserTyping = false;

    // Новый launcher для SAF
    private ActivityResultLauncher<Intent> createDocumentLauncher;

    // Массив названий типов точек для spinnerCreate (переведён на русский)
    private final String[] pointTypes = {
            "Точка не определена", "Дом", "Взлёт", "Точка", "По окружности", "Посадка", "Панорама", "Установить базу",
            "Без остановки", "Ожидание свободного падения", "Точка привязки", "Точка паузы", "Установить параметр", "Полет по линии"
    };

    // Внутренний класс для данных точки (расширенный)
    public static class MissionPoint {
        public int index;
        public double targetLat;
        public double targetLon;
        public float targetAlt;
        public float targetRadius;
        public int loiterTime;
        public float maxHorizSpeed;
        public float maxVertSpeed;
        public double poiLat;
        public double poiLon;
        public float poiHeading;
        public float poiAltitude;
        public int flags;
        public int photo;
        public int panoSectorsCount;
        public float panoDeltaAngle;
        public float poiPitch;
        public float poiRoll;
        public byte type;

        public MissionPoint(int index, double targetLat, double targetLon, float targetAlt, float targetRadius,
                            int loiterTime, float maxHorizSpeed, float maxVertSpeed, double poiLat, double poiLon,
                            float poiHeading, float poiAltitude, int flags, int photo, int panoSectorsCount,
                            float panoDeltaAngle, float poiPitch, float poiRoll, byte type) {
            this.index = index;
            this.targetLat = targetLat;
            this.targetLon = targetLon;
            this.targetAlt = targetAlt;
            this.targetRadius = targetRadius;
            this.loiterTime = loiterTime;
            this.maxHorizSpeed = maxHorizSpeed;
            this.maxVertSpeed = maxVertSpeed;
            this.poiLat = poiLat;
            this.poiLon = poiLon;
            this.poiHeading = poiHeading;
            this.poiAltitude = poiAltitude;
            this.flags = flags;
            this.photo = photo;
            this.panoSectorsCount = panoSectorsCount;
            this.panoDeltaAngle = panoDeltaAngle;
            this.poiPitch = poiPitch;
            this.poiRoll = poiRoll;
            this.type = type;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_mission_create, container, false);
        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);
        // Находим все View
        editTextFileName = view.findViewById(R.id.editTextFileName);
        editTextHfly = view.findViewById(R.id.editTextHfly);
        editTextHorSpeed = view.findViewById(R.id.editTextHorSpeed);
        editTextVertSpeed = view.findViewById(R.id.editTextVertSpeed);
        editTextRadius = view.findViewById(R.id.editTextRadius);
        editTextTimout = view.findViewById(R.id.editTextTimout);
        editTextCorse = view.findViewById(R.id.editTextCorse);
        editTextLat = view.findViewById(R.id.editTextLat);
       editTextLon = view.findViewById(R.id.editTextLon);
        switchCorse = view.findViewById(R.id.switchCorse);
        recyclerView = view.findViewById(R.id.recyclerView);
        spinnerCreate = view.findViewById(R.id.spinnerCreateM);
        btnOk = view.findViewById(R.id.btnOk);
        btnOut = view.findViewById(R.id.btnOut);
        btnDelet = view.findViewById(R.id.btnDelet);
        btnLatLon = view.findViewById(R.id.btnLatLon);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        // Инициализируем spinnerCreate с названиями типов
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, pointTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCreate.setAdapter(adapter);
/*
        // Слушатель для изменения имени миссии - ИСПРАВЛЕННЫЙ
        editTextFileName.addTextChangedListener(new TextWatcher() {
            private String previousName = "";
            private boolean isUserInput = true;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if (isUserInput && !isUpdatingFromViewModel) {
                    previousName = s.toString();
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Не нужно здесь ничего делать
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!isUpdatingFromViewModel && isUserInput) {
                    String newName = s.toString().trim();
                    if (!previousName.equals(newName) && !newName.isEmpty()) {
                        onMissionNameChanged(previousName, newName);
                    }
                }
            }
        });
*/
        // Обработчик фокуса для поля имени файла
        editTextFileName.setOnFocusChangeListener((v, hasFocus) -> {
            isUserTyping = hasFocus;
        });

        // Короткий клик — добавляет точку
      /*  btnDelet.setOnClickListener(v -> {
            try {
                double targetLat = Double.parseDouble(editTextLat.getText().toString());
                double targetLon = Double.parseDouble(editTextLon.getText().toString());
                float targetAlt = Float.parseFloat(editTextHfly.getText().toString());
                float targetRadius = Float.parseFloat(editTextRadius.getText().toString());
                int loiterTime = Integer.parseInt(editTextTimout.getText().toString())*1000;
                float maxHorizSpeed = Float.parseFloat(editTextHorSpeed.getText().toString());
                float maxVertSpeed = Float.parseFloat(editTextVertSpeed.getText().toString());

                // Рассчитываем курс если переключатель включен
                float poiHeading;
                if (switchCorse.isChecked() && !points.isEmpty() && selectedIndex != -1) {
                    // Получаем предыдущую точку
                    MissionPoint prevPoint;
                    if (selectedIndex < points.size()) {
                        prevPoint = points.get(selectedIndex);
                    } else {
                        prevPoint = points.get(points.size() - 1);
                    }
                    // Рассчитываем курс от предыдущей точки к новой
                    poiHeading = (float) calculateBearing(prevPoint.targetLat, prevPoint.targetLon, targetLat, targetLon);
                } else {
                    poiHeading = Float.parseFloat(editTextCorse.getText().toString());
                }

                byte type = (byte) spinnerCreate.getSelectedItemPosition();

                MissionPoint newPoint = new MissionPoint(0, targetLat, targetLon, targetAlt, targetRadius,
                        loiterTime, maxHorizSpeed, maxVertSpeed, 0.0, 0.0, poiHeading, 0.0f, 0, 0, 0, 0.0f, 0.0f, 0.0f, type);

                int newIndex;
                if (selectedIndex != -1) {
                    points.add(selectedIndex + 1, newPoint);
                    newIndex = selectedIndex + 1;
                } else {
                    points.add(newPoint);
                    newIndex = points.size() - 1;
                }

                updateIndices(); // Обновляем индексы
                if (numberAdapter != null) {
                    numberAdapter.notifyDataSetChanged();
                }

                MissionPoint addedPoint = points.get(newIndex);
                editTextHfly.setText(String.valueOf(addedPoint.targetAlt));
                editTextHorSpeed.setText(String.valueOf(addedPoint.maxHorizSpeed));
                editTextVertSpeed.setText(String.valueOf(addedPoint.maxVertSpeed));
                editTextRadius.setText(String.valueOf(addedPoint.targetRadius));
                editTextTimout.setText(String.valueOf(addedPoint.loiterTime/1000));
                editTextCorse.setText(String.valueOf(addedPoint.poiHeading));
                editTextLat.setText(String.format(Locale.US, "%.6f", addedPoint.targetLat));
                editTextLon.setText(String.format(Locale.US, "%.6f", addedPoint.targetLon));
                spinnerCreate.setSelection(addedPoint.type);

                this.selectedIndex = newIndex;
                if (numberAdapter != null) {
                    numberAdapter.setSelectedIndex(newIndex);
                }

                Toast.makeText(requireContext(), "Точка добавлена", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Заполните все поля корректно", Toast.LENGTH_SHORT).show();
            }
        });*/

        // Долгое удержание — удаляет точку
        btnDelet.setOnLongClickListener(v -> {
            if (selectedIndex != -1 && selectedIndex < points.size()) {
                points.remove(selectedIndex);
                updateIndices();
                if (numberAdapter != null) {
                    numberAdapter.notifyDataSetChanged();
                }
                clearEditTextFields();
                selectedIndex = -1;
                if (numberAdapter != null) {
                    numberAdapter.setSelectedIndex(-1);
                }
                Toast.makeText(requireContext(), "Точка удалена", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "Выберите точку для удаления", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);




        // Инициализация launcher для SAF
        createDocumentLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    Uri uri = data.getData();
                    if (uri != null) {
                        saveFileToUri(uri);
                    }
                }
            }
        });

        // Слушатель для переключателя расчета курса
        switchCorse.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && selectedIndex > 0 && selectedIndex < points.size()) {
                // Пересчитываем курс для текущей точки относительно предыдущей
                recalculateCurrentCourse();
            }
        });

        // Слушатели для полей координат для автоматического пересчета курса
        TextWatcher coordinateWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // Если переключатель курса включен и есть выбранная точка (не первая)
                if (switchCorse.isChecked() && selectedIndex > 0 && selectedIndex < points.size()) {
                    // Ждем небольшое время для завершения ввода
                    editTextLat.postDelayed(() -> recalculateCurrentCourse(), 300);
                }
            }
        };

//        editTextLat.addTextChangedListener(coordinateWatcher);
 //       editTextLon.addTextChangedListener(coordinateWatcher);

// Наблюдаем за данными задания - ИСПРАВЛЕННЫЙ
        missionPointsViewModel.getFileDataCreateLiveData().observe(getViewLifecycleOwner(), fileData -> {
            if (fileData == null) {
                Log.d("TAG", "Нет данных для обработки");
                return;
            }

            // Проверяем, изменилось ли имя (есть старое имя)
            String oldName = fileData.getOldMissionName();
            String newName = fileData.getFileName();

            if (oldName != null && !oldName.isEmpty() && !oldName.equals(newName)) {
                Log.d("MissionCreateFragment", "Миссия переименована: " + oldName + " -> " + newName);
                missionName = newName;

                if (fileData.getData() != null) {
                    parseData(fileData.getData(), newName);

                    // ДОБАВЬТЕ ЭТУ СТРОКУ - после парсинга устанавливаем индекс из ViewModel
                    Integer savedIndex = missionPointsViewModel.getSelectedPointIndexLiveData().getValue();
                    if (savedIndex != null && savedIndex >= 0 && savedIndex < points.size()) {
                        if (numberAdapter != null) {
                            numberAdapter.setSelectedIndex(savedIndex);
                        }
                        selectedIndex = savedIndex;
                        loadPointDataToUI(points.get(savedIndex));
                        recyclerView.post(() -> recyclerView.smoothScrollToPosition(savedIndex));
                    }
                }
            } else {
                missionName = fileData.getFileName();

                isUpdatingFromViewModel = true;
                editTextFileName.setText(missionName);
                isUpdatingFromViewModel = false;

                parseData(fileData.getData(), fileData.getFileName());
            }

            Log.d("TAG", "LiveData обновлена " + fileData.getFileName());
        });

        btnOk.setOnClickListener(v -> {
            // 1. Сохраняем последние изменения из полей в текущую точку
            saveCurrentPointDataFromUI();

            // 2. Сериализуем ВЕСЬ список 'points' в итоговый массив байтов
            byte[] summDataByte = serializePoints(points);

            // 3. Получаем новое имя миссии
            String newName = editTextFileName.getText().toString().trim();
            if (newName.isEmpty()) {
                newName = "Безымянное задание";
            }

            // ДОБАВИТЬ: Сохраняем текущий выбранный индекс перед закрытием
            missionPointsViewModel.setSelectedMarkerNumber(selectedIndex);

            // 4. Если имя изменилось и есть старая миссия - переименовываем
            if (!newName.equals(missionName) && !missionName.isEmpty()) {
                missionPointsViewModel.renameMission(missionName, newName, summDataByte);
                Toast.makeText(requireContext(),
                        "Задание переименовано: " + missionName + " → " + newName,
                        Toast.LENGTH_SHORT).show();
            }
            // 5. Если это новая миссия (без старого имени)
            else if (missionName.isEmpty()) {
                missionPointsViewModel.setFileDataCreate(newName, summDataByte);
                Toast.makeText(requireContext(), "Новое задание сохранено: " + newName, Toast.LENGTH_SHORT).show();
            }
            // 6. Если имя не изменилось - просто обновляем данные
            else {
                missionPointsViewModel.updateMissionData(missionName, summDataByte);
                Toast.makeText(requireContext(), "Задание обновлено: " + missionName, Toast.LENGTH_SHORT).show();
            }

            // 7. Обновляем текущее имя
            missionName = newName;

            // 8. Закрываем фрагмент
            FragmentManager fragmentManager = getParentFragmentManager();
            fragmentManager.popBackStack();
        });


        // Кнопка выхода
        btnOut.setOnClickListener(v -> {
            saveCurrentPointDataFromUI();

            // Получаем текущие данные из ViewModel
            String currentName = editTextFileName.getText().toString().trim();
            MissionPointsViewModel.FileData fileData = missionPointsViewModel.getFileDataCreateLiveData().getValue();


            Log.d("MissionCreateFragment", "Миссия выделена: " + missionName);
            missionPointsViewModel.getIsMissionSelectedLiveData().observe(getViewLifecycleOwner(), isSelected -> {
                if (isSelected != null) {
                    if (isSelected) {

                        Log.d("MissionCreateFragment", "Миссия выделена: " + missionName);
                    } else {
                        // Миссия не выделена
                        if (fileData != null && fileData.getData() != null && fileData.getData().length >= 79) {
                            // Удаляем последние 79 байт из массива
                            int newLength = fileData.getData().length - 79;
                            byte[] newData = new byte[newLength];
                            System.arraycopy(fileData.getData(), 0, newData, 0, newLength);

                            // Обновляем ViewModel
                            missionPointsViewModel.setFileDataCreate(currentName, newData);

                            Log.d("MissionCreateFragment", "Удалены последние 79 байт");
                        }
                        Log.d("MissionCreateFragment", "Миссия не выделена");
                    }
                }
            });

            FragmentManager fragmentManager = getParentFragmentManager();
            fragmentManager.popBackStack();
        });
        // Слушатель для spinnerCreate — обновляет тип точки при выборе
        spinnerCreate.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (selectedIndex != -1 && selectedIndex < points.size()) {
                    points.get(selectedIndex).type = (byte) position;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * Рассчитывает общую дальность полета в метрах
     */
    private double calculateTotalDistance() {
        double totalDistance = 0;
        for (int i = 1; i < points.size(); i++) {
            MissionPoint prev = points.get(i - 1);
            MissionPoint current = points.get(i);
            totalDistance += calculateDistance(
                    prev.targetLat, prev.targetLon,
                    current.targetLat, current.targetLon
            );
        }
        return totalDistance;
    }

    /**
     * Рассчитывает дистанцию между двумя точками в метрах (формула гаверсинуса)
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000; // Радиус Земли в метрах

        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    /**
     * Рассчитывает общее время полета с учетом задержек
     * @return время в секундах
     */
    private int calculateTotalTimeWithDelays() {
        int totalTimeSeconds = 0;

        for (int i = 0; i < points.size(); i++) {
            MissionPoint point = points.get(i);

            // Добавляем задержку в точке (loiterTime в секундах)
            totalTimeSeconds += point.loiterTime / 1000;

            // Добавляем время перелета между точками
            if (i > 0) {
                MissionPoint prev = points.get(i - 1);
                MissionPoint current = points.get(i);

                double distance = calculateDistance(
                        prev.targetLat, prev.targetLon,
                        current.targetLat, current.targetLon
                );

                // Время перелета = расстояние / горизонтальная скорость
                // Скорость в м/с (если введена в м/с)
                if (current.maxHorizSpeed > 0) {
                    double flightTimeSeconds = distance / current.maxHorizSpeed;
                    totalTimeSeconds += flightTimeSeconds;
                }
            }
        }

        return totalTimeSeconds;
    }

    /**
     * Форматирует время в формат "MM:SS" или "HH:MM:SS" если нужно
     */
    private String formatTime(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format(Locale.US, "%d:%02d", minutes, seconds);
        }
    }

    /**
     * Обновляет отображение информации о миссии (дальность и время)
     */
    private void updateMissionInfo() {
        if (getView() == null) return;

        TextView textViewDistance = getView().findViewById(R.id.textViewDistance);
        TextView textViewTime = getView().findViewById(R.id.textViewTime);

        if (textViewDistance != null && textViewTime != null) {
            double distance = calculateTotalDistance();
            int totalTime = calculateTotalTimeWithDelays();

            // Форматируем расстояние
            String distanceText;
            if (distance >= 1000) {
                distanceText = String.format(Locale.US, "%.2f км", distance / 1000);
            } else {
                distanceText = String.format(Locale.US, "%.0f м", distance);
            }

            textViewDistance.setText(distanceText);
            textViewTime.setText(formatTime(totalTime));
        }
    }

    /**
     * Сохраняет данные из полей EditText и Spinner в объект MissionPoint для текущего selectedIndex.
     */
    private void saveCurrentPointDataFromUI() {
        if (selectedIndex < 0 || selectedIndex >= points.size()) {
            return; // Нечего сохранять, если точка не выбрана
        }

        MissionPoint point = points.get(selectedIndex);

        try {
            point.targetAlt = Float.parseFloat(editTextHfly.getText().toString());
        } catch (NumberFormatException e) {
            Log.w("SaveData", "Не удалось прочитать высоту полета (targetAlt)");
        }

        try {
            point.maxHorizSpeed = Float.parseFloat(editTextHorSpeed.getText().toString());
        } catch (NumberFormatException e) {
            Log.w("SaveData", "Не удалось прочитать горизонтальную скорость (maxHorizSpeed)");
        }

        try {
            point.maxVertSpeed = Float.parseFloat(editTextVertSpeed.getText().toString());
        } catch (NumberFormatException e) {
            Log.w("SaveData", "Не удалось прочитать вертикальную скорость (maxVertSpeed)");
        }

        try {
            point.targetRadius = Float.parseFloat(editTextRadius.getText().toString());
        } catch (NumberFormatException e) {
            Log.w("SaveData", "Не удалось прочитать радиус (targetRadius)");
        }

        try {
            point.loiterTime = Integer.parseInt(editTextTimout.getText().toString())*1000;
        } catch (NumberFormatException e) {
            Log.w("SaveData", "Не удалось прочитать таймаут (loiterTime)");
        }

        // Сохраняем курс только если переключатель выключен
        // Если переключатель включен, курс будет пересчитан автоматически при сохранении
        if (!switchCorse.isChecked()) {
            try {
                point.poiHeading = Float.parseFloat(editTextCorse.getText().toString());
            } catch (NumberFormatException e) {
                Log.w("SaveData", "Не удалось прочитать курс (poiHeading)");
            }
        }

 /*       try {
            point.targetLat = Double.parseDouble(editTextLat.getText().toString());
        } catch (NumberFormatException e) {
            Log.w("SaveData", "Не удалось прочитать широту (targetLat)");
        }

        try {
            point.targetLon = Double.parseDouble(editTextLon.getText().toString());
        } catch (NumberFormatException e) {
            Log.w("SaveData", "Не удалось прочитать долготу (targetLon)");
        }
*/
        point.type = (byte) spinnerCreate.getSelectedItemPosition();
        updateMissionInfo();
    }

    /**
     * Загружает данные из объекта MissionPoint в поля EditText и Spinner.
     * @param point Точка, данные которой нужно отобразить.
     */
    private void loadPointDataToUI(MissionPoint point) {
        editTextHfly.setText(String.valueOf(point.targetAlt));
        editTextHorSpeed.setText(String.valueOf(point.maxHorizSpeed));
        editTextVertSpeed.setText(String.valueOf(point.maxVertSpeed));
        editTextRadius.setText(String.valueOf(point.targetRadius));
        editTextTimout.setText(String.valueOf(point.loiterTime/1000));

        // Если переключатель включен и это не первая точка, показываем расчетный курс
        if (switchCorse.isChecked() && point.index > 0) {
            MissionPoint previousPoint = points.get(point.index - 1);
            double bearing = calculateBearing(
                    previousPoint.targetLat, previousPoint.targetLon,
                    point.targetLat, point.targetLon
            );
            editTextCorse.setText(String.format(Locale.US, "%.1f", bearing));
        } else {
            editTextCorse.setText(String.valueOf(point.poiHeading));
        }

//        editTextLat.setText(String.format(Locale.US, "%.6f", point.targetLat));
 //       editTextLon.setText(String.format(Locale.US, "%.6f", point.targetLon));
        spinnerCreate.setSelection(point.type);
        updateMissionInfo();
    }

    /**
     * Пересчитывает курс для текущей выбранной точки относительно предыдущей точки.
     */
    private void recalculateCurrentCourse() {
        if (selectedIndex <= 0 || selectedIndex >= points.size()) {
            return; // Нельзя рассчитать для первой точки или если нет выбранной точки
        }

        try {
            double currentLat = Double.parseDouble(editTextLat.getText().toString());
            double currentLon = Double.parseDouble(editTextLon.getText().toString());

            MissionPoint currentPoint = points.get(selectedIndex);
            MissionPoint previousPoint = points.get(selectedIndex - 1);

            // Обновляем координаты в точке
            currentPoint.targetLat = currentLat;
            currentPoint.targetLon = currentLon;

            // Вычисляем азимут от предыдущей точки к текущей
            double bearing = calculateBearing(
                    previousPoint.targetLat, previousPoint.targetLon,
                    currentLat, currentLon
            );

            // Обновляем курс текущей точки
            currentPoint.poiHeading = (float) bearing;

            // Обновляем поле в UI
            editTextCorse.setText(String.format(Locale.US, "%.1f", bearing));

        } catch (NumberFormatException e) {
            // Игнорируем некорректный ввод
        }
    }

    /**
     * Вычисляет азимут (bearing) между двумя точками
     */
    private double calculateBearing(double lat1, double lon1, double lat2, double lon2) {
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double lonDiffRad = Math.toRadians(lon2 - lon1);

        double y = Math.sin(lonDiffRad) * Math.cos(lat2Rad);
        double x = Math.cos(lat1Rad) * Math.sin(lat2Rad) -
                Math.sin(lat1Rad) * Math.cos(lat2Rad) * Math.cos(lonDiffRad);

        double bearing = Math.toDegrees(Math.atan2(y, x));

        // Нормализуем результат от 0 до 360 (0 - север)
        return (bearing + 360) % 360;
    }

    // Метод для очистки EditText полей
    private void clearEditTextFields() {
        editTextHfly.setText("");
        editTextHorSpeed.setText("");
        editTextVertSpeed.setText("");
        editTextRadius.setText("");
        editTextTimout.setText("");
        editTextCorse.setText("");
        editTextLat.setText("");
        editTextLon.setText("");
        spinnerCreate.setSelection(0);
    }

    // Метод для обновления индексов всех точек
    private void updateIndices() {
        for (int i = 0; i < points.size(); i++) {
            points.get(i).index = i;
        }
    }

    // Метод для сохранения файла через SAF
    private void saveFileToUri(Uri uri) {
        saveCurrentPointDataFromUI();
        updateIndices();
        byte[] bytes = serializePoints(points);

        try (FileOutputStream fos = (FileOutputStream) requireContext().getContentResolver().openOutputStream(uri)) {
            if (fos != null) {
                fos.write(bytes);
                Log.d("TAG", "Файл сохранён через SAF: " + uri.toString());
                Toast.makeText(requireContext(), "Файл сохранён", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Log.e("TAG", "Ошибка сохранения файла через SAF", e);
            Toast.makeText(requireContext(), "Ошибка сохранения файла", Toast.LENGTH_SHORT).show();
        }
    }

    // Метод для сериализации списка точек в byte[]
    private byte[] serializePoints(List<MissionPoint> points) {
        final int BLOCK_SIZE = 79;
        ByteBuffer buffer = ByteBuffer.allocate(points.size() * BLOCK_SIZE);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        for (MissionPoint point : points) {
            buffer.putDouble(point.targetLat);
            buffer.putDouble(point.targetLon);
            buffer.putFloat(point.targetAlt);
            buffer.putFloat(point.targetRadius);
            buffer.putInt(point.loiterTime);
            buffer.putFloat(point.maxHorizSpeed);
            buffer.putFloat(point.maxVertSpeed);
            buffer.putDouble(point.poiLat);
            buffer.putDouble(point.poiLon);
            buffer.putFloat(point.poiHeading);
            buffer.putFloat(point.poiAltitude);
            buffer.putInt(point.flags);
            buffer.put((byte) point.photo);
            buffer.put((byte) point.panoSectorsCount);
            buffer.putFloat(point.panoDeltaAngle);
            buffer.putFloat(point.poiPitch);
            buffer.putFloat(point.poiRoll);
            buffer.put(point.type);
        }
        return buffer.array();
    }

    public void parseData(byte[] data, String fileName) {
        if (data == null) {
            Log.e("MissionCreateFragment", "Данные равны null, парсинг невозможен");
            return;
        }

        final int BLOCK_SIZE = 79;
        if (data.length % BLOCK_SIZE != 0 && data != null && data.length != 0) {
            throw new IllegalArgumentException("Длина массива должна быть кратна 79");
        }

        ByteBuffer buffer = ByteBuffer.wrap(data);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        int blocksCount = data.length / BLOCK_SIZE;
        points.clear();

        for (int i = 0; i < blocksCount; i++) {
            double targetLat = buffer.getDouble();
            double targetLon = buffer.getDouble();
            float targetAlt = buffer.getFloat();
            float targetRadius = buffer.getFloat();
            int loiterTime = (int) Integer.toUnsignedLong(buffer.getInt());
            float maxHorizSpeed = buffer.getFloat();
            float maxVertSpeed = buffer.getFloat();
            double poiLat = buffer.getDouble();
            double poiLon = buffer.getDouble();
            float poiHeading = buffer.getFloat();
            float poiAltitude = buffer.getFloat();
            int flags = (int) Integer.toUnsignedLong(buffer.getInt());
            int photo = Byte.toUnsignedInt(buffer.get());
            int panoSectorsCount = Byte.toUnsignedInt(buffer.get());
            float panoDeltaAngle = buffer.getFloat();
            float poiPitch = buffer.getFloat();
            float poiRoll = buffer.getFloat();
            byte type = (byte) Byte.toUnsignedInt(buffer.get());

            MissionPoint point = new MissionPoint(i, targetLat, targetLon, targetAlt, targetRadius, loiterTime,
                    maxHorizSpeed, maxVertSpeed, poiLat, poiLon, poiHeading, poiAltitude, flags, photo,
                    panoSectorsCount, panoDeltaAngle, poiPitch, poiRoll, type);
            points.add(point);
        }

        // Создаём адаптер
        numberAdapter = new NumberAdapter(points, position -> {
            saveCurrentPointDataFromUI();
            this.selectedIndex = position;
            loadPointDataToUI(points.get(position));

            if (switchCorse.isChecked() && position > 0) {
                recalculateCurrentCourse();
            }

            numberAdapter.setSelectedIndex(position);
            missionPointsViewModel.setSelectedPointIndex(position);
        });
        recyclerView.setAdapter(numberAdapter);

        Integer selectedPointIndex = missionPointsViewModel.getSelectedPointIndexLiveData().getValue();
        int indexToSelect;

        if (selectedPointIndex != null && selectedPointIndex >= 0 && selectedPointIndex < points.size()) {
            indexToSelect = selectedPointIndex;
        } else if (!points.isEmpty()) {
            indexToSelect = points.size() - 1;
        } else {
            indexToSelect = -1;
        }

        if (indexToSelect >= 0 && indexToSelect < points.size()) {
            this.selectedIndex = indexToSelect;
            numberAdapter.setSelectedIndex(indexToSelect);
            loadPointDataToUI(points.get(indexToSelect));

            // ДОБАВЬТЕ ЭТУ СТРОКУ - сохраняем выбранный индекс в ViewModel
            missionPointsViewModel.setSelectedPointIndex(indexToSelect);

            recyclerView.post(() -> recyclerView.smoothScrollToPosition(indexToSelect));
        } else {
            this.selectedIndex = -1;
            clearEditTextFields();
        }

        updateMissionInfo();


    }

    // Метод вызывается при изменении имени задания - ИСПРАВЛЕННЫЙ
    private void onMissionNameChanged(String oldName, String newName) {
        if (!oldName.equals(newName) && !newName.trim().isEmpty()) {
            Log.d("MissionCreateFragment", "Имя задания изменилось: " + oldName + " -> " + newName);

            // Сохраняем текущее имя
            missionName = newName;

            // Сохраняем данные текущей точки
            saveCurrentPointDataFromUI();

            // Если есть точки, обновляем данные в ViewModel
            if (!points.isEmpty()) {
                byte[] summDataByte = serializePoints(points);

                missionPointsViewModel.setFileDataCreate(newName, summDataByte);
            }
        }
    }

}

class NumberAdapter extends RecyclerView.Adapter<NumberAdapter.NumberViewHolder> {
    private List<MissionCreateFragment.MissionPoint> points;
    private OnItemClickListener listener;
    private int selectedIndex = -1;

    // Array of point type names for display
    private final String[] pointTypes = {
            "Не определена", "Дом", "Взлёт", "Точка", "По окружности",
            "Посадка", "Панорама", "Установить базу", "Без остановки",
            "Ожидание падения", "Точка привязки", "Точка паузы",
            "Установить параметр", "Полет по линии"
    };

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public NumberAdapter(List<MissionCreateFragment.MissionPoint> points, OnItemClickListener listener) {
        this.points = points;
        this.listener = listener;
    }

    public void setSelectedIndex(int selectedIndex) {
        int oldSelected = this.selectedIndex;
        this.selectedIndex = selectedIndex;
        if (oldSelected != -1) {
            notifyItemChanged(oldSelected);
        }
        if (selectedIndex != -1) {
            notifyItemChanged(selectedIndex);
        }
    }

    @NonNull
    @Override
    public NumberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.mission_point_item, parent, false);
        return new NumberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NumberViewHolder holder, int position) {
        MissionCreateFragment.MissionPoint point = points.get(position);

        // 1. Point number (index + 1 for display)
        holder.textViewIndex.setText(String.valueOf(point.index + 1));

        // 2. Point type (convert type byte to readable string)
        int typeIndex = point.type & 0xFF; // Convert to unsigned int
        String pointType = (typeIndex >= 0 && typeIndex < pointTypes.length)
                ? pointTypes[typeIndex]
                : "Неизвестно";
        holder.textViewType.setText(pointType);

        // 3. Altitude (targetAlt)
        String altitude = String.format(Locale.US, "%.1f", point.targetAlt);
        holder.textViewAltitude.setText(altitude);

        // 4. Speed (maxHorizSpeed)
        String speedH = String.format(Locale.US, "%.1f", point.maxHorizSpeed);
        holder.textViewSpeedH.setText(speedH);
        String speedV = String.format(Locale.US, "%.1f", point.maxVertSpeed);
        holder.textViewSpeedV.setText(speedV);

        // 5. Loiter time/delay (loiterTime in seconds)
        int loiterTimeSec = point.loiterTime / 1000; // Convert from milliseconds to seconds
        String delay = String.format(Locale.US, "%d", loiterTimeSec);
        holder.textViewDelay.setText(delay);

        // 6. Photo indicator (if photo > 0)
        String photoStatus = (point.photo > 0) ? "📷 Фото" : "";
        holder.textViewPhoto.setText(photoStatus);

        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });

        // Highlight selected item
        if (position == selectedIndex) {
            holder.itemView.setBackgroundColor(Color.parseColor("#FFFF00")); // Light blue
            holder.textViewIndex.setTextColor(Color.BLACK);
            holder.textViewType.setTextColor(Color.BLACK);
            holder.textViewAltitude.setTextColor(Color.BLACK);
            holder.textViewSpeedH.setTextColor(Color.BLACK);
            holder.textViewSpeedV.setTextColor(Color.BLACK);
            holder.textViewDelay.setTextColor(Color.BLACK);
            holder.textViewPhoto.setTextColor(Color.BLACK);
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
            holder.textViewIndex.setTextColor(Color.BLACK);
            holder.textViewType.setTextColor(Color.BLACK);
            holder.textViewAltitude.setTextColor(Color.BLACK);
            holder.textViewSpeedH.setTextColor(Color.BLACK);
            holder.textViewSpeedV.setTextColor(Color.BLACK);
            holder.textViewDelay.setTextColor(Color.BLACK);
            holder.textViewPhoto.setTextColor(Color.BLACK);
        }
    }

    @Override
    public int getItemCount() {
        return points.size();
    }

    public static class NumberViewHolder extends RecyclerView.ViewHolder {
        TextView textViewIndex;
        TextView textViewType;
        TextView textViewAltitude;
        TextView textViewSpeedH;
        TextView textViewSpeedV;
        TextView textViewDelay;
        TextView textViewPhoto;

        public NumberViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewIndex = itemView.findViewById(R.id.textViewIndex);
            textViewType = itemView.findViewById(R.id.textViewType);
            textViewAltitude = itemView.findViewById(R.id.textViewAltitude);
            textViewSpeedH = itemView.findViewById(R.id.textViewSpeedH);
            textViewSpeedV = itemView.findViewById(R.id.textViewSpeedV);
            textViewDelay = itemView.findViewById(R.id.textViewDelay);
            textViewPhoto = itemView.findViewById(R.id.textViewPhoto);
        }
    }
}