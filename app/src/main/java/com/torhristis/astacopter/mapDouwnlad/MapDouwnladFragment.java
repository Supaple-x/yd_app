package com.torhristis.astacopter.mapDouwnlad;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.mapbox.common.Cancelable;
import com.mapbox.bindgen.Value;
import com.mapbox.common.NetworkRestriction;
import com.mapbox.common.TileDataDomain;
import com.mapbox.common.TileRegion;
import com.mapbox.common.TileRegionLoadOptions;
import com.mapbox.common.TileStore;
import com.mapbox.common.TilesetDescriptor;
import com.mapbox.geojson.BoundingBox;
import com.mapbox.geojson.Point;
import com.mapbox.geojson.Polygon;
import com.mapbox.maps.OfflineManager;
import com.mapbox.maps.Style;
import com.mapbox.maps.TilesetDescriptorOptions;
import com.torhristis.astacopter.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MapDouwnladFragment extends Fragment {

    private View view;
    private TileStore tileStore;
    private Cancelable currentDownload;
    // UI элементы
    private TextView statusText;
    private ProgressBar progressBar;
    private TextView progressText;
    private Button downloadButton;
    private Button cancelButton;
    private Button deleteButton;
    private EditText regionNameInput;
    private EditText centerCoordinatesInput;
    private EditText minZoomInput;
    private EditText maxZoomInput;
    private TextView selectedRegionNameText;
    private TextView selectedMinZoomText;
    private TextView selectedMaxZoomText;
    private RecyclerView regionsRecyclerView;

    // Адаптер для RecyclerView
    private RegionsAdapter regionsAdapter;

    // Данные для RecyclerView
    private List<TileRegion> offlineRegions = new ArrayList<>();
    private int selectedRegionPosition = -1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_map_douwnlad, container, false);

        initializeUI();
        initializeTileStore();
        loadRegionsList();

        return view;
    }

    private void initializeUI() {
        statusText = view.findViewById(R.id.statusText);
        progressBar = view.findViewById(R.id.progressBar);
        progressText = view.findViewById(R.id.progressText);
        downloadButton = view.findViewById(R.id.downloadButton);
        cancelButton = view.findViewById(R.id.cancelButton);
        deleteButton = view.findViewById(R.id.deleteButton);
        regionNameInput = view.findViewById(R.id.regionNameInput);
        centerCoordinatesInput = view.findViewById(R.id.centerCoordinatesInput);
        minZoomInput = view.findViewById(R.id.minZoomInput);
        maxZoomInput = view.findViewById(R.id.maxZoomInput);
        selectedRegionNameText = view.findViewById(R.id.selectedRegionNameText);
        selectedMinZoomText = view.findViewById(R.id.selectedMinZoomText);
        selectedMaxZoomText = view.findViewById(R.id.selectedMaxZoomText);
        regionsRecyclerView = view.findViewById(R.id.regionsRecyclerView);

        // Установка значений по умолчанию
      //  regionNameInput.setText("map_" + System.currentTimeMillis());
      //  centerCoordinatesInput.setText("54.25,32.25"); // Центр Смоленска по умолчанию
        minZoomInput.setText("0");
        maxZoomInput.setText("18");

        // Настройка RecyclerView
        regionsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        regionsAdapter = new RegionsAdapter(region -> {
            selectedRegionPosition = offlineRegions.indexOf(region);
            if (selectedRegionPosition >= 0) {
                updateRegionInfo(region);
                deleteButton.setEnabled(true);
            }
        });
        regionsRecyclerView.setAdapter(regionsAdapter);

        // Обработчики кнопок
        downloadButton.setOnClickListener(v -> {
            String regionName = regionNameInput.getText().toString().trim();
            String coordinatesStr = centerCoordinatesInput.getText().toString().trim();
            String minZoomStr = minZoomInput.getText().toString().trim();
            String maxZoomStr = maxZoomInput.getText().toString().trim();

            if (validateInput(regionName, coordinatesStr, minZoomStr, maxZoomStr)) {
                try {
                    String[] coordinates = coordinatesStr.split(",");
                    double latitude = Double.parseDouble(coordinates[0].trim());
                    double longitude = Double.parseDouble(coordinates[1].trim());
                    byte minZoom = Byte.parseByte(minZoomStr);
                    byte maxZoom = Byte.parseByte(maxZoomStr);

                    downloadOfflineRegion(regionName, latitude, longitude, minZoom, maxZoom);
                } catch (Exception e) {
                    Toast.makeText(requireContext(), "Ошибка в формате координат", Toast.LENGTH_SHORT).show();
                }
            }
        });

        cancelButton.setOnClickListener(v -> cancelDownload());
        deleteButton.setOnClickListener(v -> deleteSelectedRegion());
    }

    private boolean validateInput(String regionName, String coordinatesStr, String minZoomStr, String maxZoomStr) {
        if (TextUtils.isEmpty(regionName)) {
            Toast.makeText(requireContext(), "Введите имя региона", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(coordinatesStr)) {
            Toast.makeText(requireContext(), "Введите координаты центра", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Проверка формата координат
        String[] coordinates = coordinatesStr.split(",");
        if (coordinates.length != 2) {
            Toast.makeText(requireContext(), "Координаты должны быть в формате: широта,долгота", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            double latitude = Double.parseDouble(coordinates[0].trim());
            double longitude = Double.parseDouble(coordinates[1].trim());

            if (latitude < -90 || latitude > 90) {
                Toast.makeText(requireContext(), "Широта должна быть от -90 до 90", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (longitude < -180 || longitude > 180) {
                Toast.makeText(requireContext(), "Долгота должна быть от -180 до 180", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Координаты должны быть числами", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(minZoomStr)) {
            Toast.makeText(requireContext(), "Введите минимальный зум", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(maxZoomStr)) {
            Toast.makeText(requireContext(), "Введите максимальный зум", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            byte minZoom = Byte.parseByte(minZoomStr);
            byte maxZoom = Byte.parseByte(maxZoomStr);

            if (minZoom < 0 || minZoom > 22) {
                Toast.makeText(requireContext(), "Минимальный зум должен быть от 0 до 22", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (maxZoom < 0 || maxZoom > 22) {
                Toast.makeText(requireContext(), "Максимальный зум должен быть от 0 до 22", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (minZoom > maxZoom) {
                Toast.makeText(requireContext(), "Минимальный зум не может быть больше максимального", Toast.LENGTH_SHORT).show();
                return false;
            }

            return true;

        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Введите корректные числовые значения зумов", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private void initializeTileStore() {
        tileStore = TileStore.create();
        if (tileStore != null) {
            tileStore.setOption(
                    "mapboxAccessToken",
                    TileDataDomain.MAPS,
                    new Value("sk.your-mapbox-secret-token")
            );
            tileStore.setOption(
                    "maximumDirectorySize",
                    TileDataDomain.MAPS,
                    new Value(5L * 1024 * 1024 * 1024)
            );
        } else {
            Log.e("Offline", "Не удалось создать TileStore instance.");
        }
    }
    private void downloadOfflineRegion(String regionName, double centerLat, double centerLon, byte minZoom, byte maxZoom) {
        if (tileStore == null) {
            Toast.makeText(requireContext(), "Ошибка инициализации TileStore", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем квадрат 0.5x0.5 градусов вокруг центра
        double halfSize = 0.25; // 0.25 градуса в каждую сторону

        double west = centerLon - halfSize;
        double south = centerLat - halfSize;
        double east = centerLon + halfSize;
        double north = centerLat + halfSize;

        // Создаем BoundingBox
        BoundingBox bbox = BoundingBox.fromLngLats(west, south, east, north);

        // Создаем полигон для области скачивания
        Point southwest = Point.fromLngLat(bbox.west(), bbox.south());
        Point northwest = Point.fromLngLat(bbox.west(), bbox.north());
        Point northeast = Point.fromLngLat(bbox.east(), bbox.north());
        Point southeast = Point.fromLngLat(bbox.east(), bbox.south());

        Polygon polygon = Polygon.fromLngLats(Collections.singletonList(Arrays.asList(
                southwest,
                northwest,
                northeast,
                southeast,
                southwest  // Замыкаем полигон
        )));

        OfflineManager offlineManager = new OfflineManager();
        TilesetDescriptor tilesetDescriptor = offlineManager.createTilesetDescriptor(
                new TilesetDescriptorOptions.Builder()
                        .styleURI(Style.STANDARD_SATELLITE)
                        .minZoom(minZoom)
                        .maxZoom(maxZoom)
                        .pixelRatio(getResources().getDisplayMetrics().density)
                        .build()
        );

        TileRegionLoadOptions options = new TileRegionLoadOptions.Builder()
                .geometry(polygon)
                .descriptors(Collections.singletonList(tilesetDescriptor))
                .networkRestriction(NetworkRestriction.NONE)
                .acceptExpired(true)
                .build();

        statusText.setText("Загрузка начата...");
        downloadButton.setEnabled(false);
        regionNameInput.setEnabled(false);
        centerCoordinatesInput.setEnabled(false);
        minZoomInput.setEnabled(false);
        maxZoomInput.setEnabled(false);
        cancelButton.setEnabled(true);
        progressBar.setVisibility(View.VISIBLE);

        Log.d("Offline", "Начинаем загрузку региона: " + regionName);
        Log.d("Offline", "Координаты центра: " + centerLat + ", " + centerLon);
        Log.d("Offline", "Область: " + south + " - " + north + ", " + west + " - " + east);

        // Сохраняем загрузку для возможности отмены
        currentDownload = tileStore.loadTileRegion(
                regionName,
                options,
                progress -> {
                    double progressPercent = (100.0 * progress.getCompletedResourceCount()) / progress.getRequiredResourceCount();

                    new Handler(Looper.getMainLooper()).post(() -> {
                        int percent = (int) progressPercent;
                        progressBar.setProgress(percent);
                        progressText.setText(percent + "%");
                        statusText.setText("Загрузка: " + percent + "%");
                    });
                },
                result -> {
                    // Сбрасываем текущую загрузку при завершении
                    currentDownload = null;

                    if (isAdded() && getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            downloadButton.setEnabled(true);
                            regionNameInput.setEnabled(true);
                            centerCoordinatesInput.setEnabled(true);
                            minZoomInput.setEnabled(true);
                            maxZoomInput.setEnabled(true);
                            cancelButton.setEnabled(false);
                            progressBar.setVisibility(View.GONE);

                            if (result.isValue()) {
                                Log.d("Offline", "Загрузка завершена успешно!");
                                statusText.setText("Загрузка завершена");

                                String successMessage = String.format(
                                        "Регион '%s' загружен!\nЦентр: %.4f, %.4f\nОбласть: %.4f-%.4f, %.4f-%.4f",
                                        regionName, centerLat, centerLon,
                                        south, north, west, east
                                );

                                Toast.makeText(requireContext(), successMessage, Toast.LENGTH_LONG).show();
                                loadRegionsList();
                            } else {
                                String errorMessage = result.getError() != null ?
                                        result.getError().getMessage() : "Неизвестная ошибка";
                                Log.e("Offline", "Ошибка загрузки: " + errorMessage);
                                statusText.setText("Ошибка загрузки");
                                Toast.makeText(requireContext(), "Ошибка: " + errorMessage, Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                }
        );
    }


    private void cancelDownload() {
        if (currentDownload != null) {
            // Отменяем текущую загрузку
            currentDownload.cancel();
            currentDownload = null;

            statusText.setText("Загрузка отменена");
            downloadButton.setEnabled(true);
            regionNameInput.setEnabled(true);
            centerCoordinatesInput.setEnabled(true);
            minZoomInput.setEnabled(true);
            maxZoomInput.setEnabled(true);
            cancelButton.setEnabled(false);
            progressBar.setVisibility(View.GONE);
            progressText.setText("0%");

            Toast.makeText(requireContext(), "Загрузка отменена", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadRegionsList() {
        if (tileStore == null) return;

        tileStore.getAllTileRegions(result -> {
            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (result.isValue()) {
                        offlineRegions = result.getValue();
                        regionsAdapter.setRegions(offlineRegions);

                        if (offlineRegions != null && !offlineRegions.isEmpty()) {
                            // Автоматически выбираем первый элемент
                            if (selectedRegionPosition < 0 || selectedRegionPosition >= offlineRegions.size()) {
                                selectedRegionPosition = 0;
                            }
                            regionsAdapter.setSelectedPosition(selectedRegionPosition);
                            updateRegionInfo(offlineRegions.get(selectedRegionPosition));
                            deleteButton.setEnabled(true);
                        } else {
                            clearRegionInfo();
                            deleteButton.setEnabled(false);
                        }
                    } else {
                        Log.e("MapboxOffline", "Ошибка при получении списка: " + result.getError());
                        Toast.makeText(requireContext(), "Ошибка загрузки списка регионов", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void updateRegionInfo(TileRegion region) {
        if (region != null) {
            selectedRegionNameText.setText("Имя: " + region.getId());

            // Получаем информацию о зумах (если доступна)
            selectedMinZoomText.setText("Мин зум: 0"); // Заглушка
            selectedMaxZoomText.setText("Макс зум: 18"); // Заглушка

            // Показываем информацию о размере
            String sizeInfo = formatFileSize(region.getCompletedResourceSize());
            statusText.setText("Размер: " + sizeInfo);
        }
    }

    private void clearRegionInfo() {
        selectedRegionNameText.setText("Имя: -");
        selectedMinZoomText.setText("Мин зум: -");
        selectedMaxZoomText.setText("Макс зум: -");
        statusText.setText("Нет выбранного региона");
    }

    private void deleteSelectedRegion() {
        if (selectedRegionPosition >= 0 && selectedRegionPosition < offlineRegions.size()) {
            TileRegion region = offlineRegions.get(selectedRegionPosition);
            String regionId = region.getId();

            tileStore.removeTileRegion(regionId);
            Toast.makeText(requireContext(), "Регион '" + regionId + "' удален", Toast.LENGTH_SHORT).show();
            loadRegionsList();
        }
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        else if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        else if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024.0));
        else return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tileStore != null) {
            // Очистка ресурсов при необходимости
        }
    }
}