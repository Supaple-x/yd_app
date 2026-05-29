package com.torhristis.astacopter.mission;

import android.util.Log;

import androidx.core.util.Pair;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.torhristis.astacopter.MainActivity;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MissionPointsViewModel extends ViewModel {

    // Внутренний класс для хранения данных файла (байты + имя файла)
    public static class FileData {
        private int pointType;
        private byte[] data;
        private String fileName;
        private String oldMissionName; // ДОБАВЛЕНО: поле для старого имени миссии

        public FileData(byte[] data, String fileName) {
            this.data = data;
            this.fileName = fileName;
        }

        public FileData(byte[] data, int pointType, String fileName) {
            this.data = data;
            this.pointType = pointType;
            this.fileName = fileName;
        }

        // ДОБАВЛЕНО: конструктор со старым именем
        public FileData(byte[] data, String fileName, String oldMissionName) {
            this.data = data;
            this.fileName = fileName;
            this.oldMissionName = oldMissionName;
        }

        public byte[] getData() {
            return data;
        }

        public void setData(byte[] data) {
            this.data = data;
        }

        public int getPointType() {
            return pointType;
        }

        public void setPointType(int pointType) {
            this.pointType = pointType;
        }

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        // ДОБАВЛЕНО: геттер для старого имени
        public String getOldMissionName() {
            return oldMissionName;
        }

        // ДОБАВЛЕНО: сеттер для старого имени
        public void setOldMissionName(String oldMissionName) {
            this.oldMissionName = oldMissionName;
        }
    }

    // Простой класс для координат
    public static class PointCoordinates {
        private final double latitude;
        private final double longitude;
        private final String pointName;

        public PointCoordinates(double latitude, double longitude, String pointName) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.pointName = pointName;
        }

        public double getLatitude() {
            return latitude;
        }

        public double getLongitude() {
            return longitude;
        }

        public String getPointName() {
            return pointName;
        }

        public String getFormattedCoordinates() {
            return String.format("%.6f, %.6f", latitude, longitude);
        }

        @Override
        public String toString() {
            return String.format("%s: %.6f, %.6f", pointName, latitude, longitude);
        }
    }

    // MutableLiveData для хранения всех точек из MainActivity.pointsData
    private final MutableLiveData<Map<Integer, List<MainActivity.PointData>>> allPointsLiveData =
            new MutableLiveData<>(new HashMap<>());

    // MutableLiveData для отдельных списков точек по типам
    private final MutableLiveData<List<MainActivity.PointData>> pointsType1LiveData =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<MainActivity.PointData>> pointsType2LiveData =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<MainActivity.PointData>> pointsType3LiveData =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<MainActivity.PointData>> pointsType4LiveData =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<MainActivity.PointData>> pointsType5LiveData =
            new MutableLiveData<>(new ArrayList<>());

    // LiveData для координат выбранной точки
    private final MutableLiveData<PointCoordinates> selectedCoordinatesLiveData =
            new MutableLiveData<>();

    // Существующие поля
    private final MutableLiveData<List<MainActivity.PointData>> pointsLiveData =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<MainActivity.PointData>> pointsLiveDataMission =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<MainActivity.PointData> latLngSearch =
            new MutableLiveData<>();
    private final MutableLiveData<FileData> fileDataLiveData =
            new MutableLiveData<>();
    private final MutableLiveData<FileData> fileDataCreateLiveData =
            new MutableLiveData<>();

    // Методы для работы с координатами выбранной точки
    public LiveData<PointCoordinates> getSelectedCoordinatesLiveData() {
        return selectedCoordinatesLiveData;
    }

    public void setSelectedCoordinates(MainActivity.PointData pointData) {
        if (pointData == null || pointData.getData() == null) {
            selectedCoordinatesLiveData.setValue(null);
            return;
        }

        try {
            PointCoordinates coordinates = extractCoordinatesFromPoint(pointData);
            selectedCoordinatesLiveData.setValue(coordinates);
        } catch (Exception e) {
            e.printStackTrace();
            selectedCoordinatesLiveData.setValue(null);
        }
    }

    public void setSelectedCoordinates(double latitude, double longitude, String pointName) {
        PointCoordinates coordinates = new PointCoordinates(latitude, longitude, pointName);
        selectedCoordinatesLiveData.setValue(coordinates);
    }

    public void clearSelectedCoordinates() {
        selectedCoordinatesLiveData.setValue(null);
    }

    // Метод извлечения координат из PointData (аналогичный getCoordinates из адаптера)
    private PointCoordinates extractCoordinatesFromPoint(MainActivity.PointData pointData) {
        byte[] data = pointData.getData();
        if (data == null || data.length < 16) {
            return null;
        }

        try {
            double lat, lon;
            if (pointData.getPointType() == 1) {
                ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                lat = buffer.getDouble(0);
                lon = buffer.getDouble(8);
            } else {
                ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                lat = buffer.getDouble(0);
                lon = buffer.getDouble(8);
            }

            return new PointCoordinates(lat, lon, pointData.getName());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Методы для работы со всеми точками
    public LiveData<Map<Integer, List<MainActivity.PointData>>> getAllPointsLiveData() {
        return allPointsLiveData;
    }

    // Установить все точки (полная замена)
    public void setAllPointsData(Map<Integer, List<MainActivity.PointData>> pointsMap) {
        allPointsLiveData.setValue(pointsMap);
        updateTypeSpecificLiveData(pointsMap);
    }

    // Обновить все точки (частичное обновление)
    public void updateAllPointsData(Map<Integer, List<MainActivity.PointData>> pointsMap) {
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            currentMap = new HashMap<>();
        }
        currentMap.putAll(pointsMap);
        allPointsLiveData.setValue(currentMap);
        updateTypeSpecificLiveData(currentMap);
    }

    // Добавить точки определенного типа
    public void addPointsByType(Integer pointType, List<MainActivity.PointData> points) {
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            currentMap = new HashMap<>();
        }

        List<MainActivity.PointData> existingPoints = currentMap.get(pointType);
        if (existingPoints == null) {
            existingPoints = new ArrayList<>();
        }

        existingPoints.addAll(points);
        currentMap.put(pointType, existingPoints);

        allPointsLiveData.setValue(currentMap);
        updateTypeSpecificLiveData(currentMap);
    }

    // Получить точки определенного типа
    public LiveData<List<MainActivity.PointData>> getPointsByType(int pointType) {
        switch (pointType) {
            case 1: return pointsType1LiveData;
            case 2: return pointsType2LiveData;
            case 3: return pointsType3LiveData;
            case 4: return pointsType4LiveData;
            case 5: return pointsType5LiveData;
            default: return new MutableLiveData<>(new ArrayList<>());
        }
    }

    // Получить точки определенного типа синхронно (если нужно немедленное значение)
    public List<MainActivity.PointData> getPointsByTypeSync(int pointType) {
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            return new ArrayList<>();
        }
        List<MainActivity.PointData> points = currentMap.get(pointType);
        return points != null ? points : new ArrayList<>();
    }

    // Очистить точки определенного типа
    public void clearPointsByType(int pointType) {
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            return;
        }

        currentMap.remove(pointType);
        allPointsLiveData.setValue(currentMap);
        updateTypeSpecificLiveData(currentMap);
    }

    // Очистить все точки
    public void clearAllPoints() {
        Map<Integer, List<MainActivity.PointData>> emptyMap = new HashMap<>();
        allPointsLiveData.setValue(emptyMap);
        pointsType1LiveData.setValue(new ArrayList<>());
        pointsType2LiveData.setValue(new ArrayList<>());
        pointsType3LiveData.setValue(new ArrayList<>());
        pointsType4LiveData.setValue(new ArrayList<>());
        pointsType5LiveData.setValue(new ArrayList<>());
        selectedCoordinatesLiveData.setValue(null);
    }

    // Вспомогательный метод для обновления LiveData по типам
    private void updateTypeSpecificLiveData(Map<Integer, List<MainActivity.PointData>> pointsMap) {
        if (pointsMap == null) {
            pointsType1LiveData.setValue(new ArrayList<>());
            pointsType2LiveData.setValue(new ArrayList<>());
            pointsType3LiveData.setValue(new ArrayList<>());
            pointsType4LiveData.setValue(new ArrayList<>());
            pointsType5LiveData.setValue(new ArrayList<>());
            return;
        }

        pointsType1LiveData.setValue(pointsMap.getOrDefault(1, new ArrayList<>()));
        pointsType2LiveData.setValue(pointsMap.getOrDefault(2, new ArrayList<>()));
        pointsType3LiveData.setValue(pointsMap.getOrDefault(3, new ArrayList<>()));
        pointsType4LiveData.setValue(pointsMap.getOrDefault(4, new ArrayList<>()));
        pointsType5LiveData.setValue(pointsMap.getOrDefault(5, new ArrayList<>()));
    }




    // Существующие методы
    public LiveData<List<MainActivity.PointData>> getPointsLiveData() {
        return pointsLiveData;
    }

    public void setPointsData(List<MainActivity.PointData> points) {
        pointsLiveData.setValue(points);
    }

    // Методы для второго списка точек (миссия)
    public LiveData<List<MainActivity.PointData>> getPointsLiveDataMission() {
        return pointsLiveDataMission;
    }

    public void setPointsDataMission(List<MainActivity.PointData> points) {
        pointsLiveDataMission.setValue(points);
    }

    // Методы для поиска на карте объектов
    public LiveData<MainActivity.PointData> getlatLngSearch() {
        return latLngSearch;
    }

    public void setlatLngSearch(MainActivity.PointData latLng) {
        latLngSearch.setValue(latLng);
        setSelectedCoordinates(latLng); // Автоматически обновляем координаты при выборе точки
    }

    // Методы для данных файла
    public LiveData<FileData> getFileDataLiveData() {
        return fileDataLiveData;
    }

    public void setFileData(String fileName, byte[] data) {
        fileDataLiveData.postValue(new FileData(data, fileName));
    }

    public void setFileData(FileData fileData) {
        fileDataLiveData.postValue(fileData);
    }

    // Методы для данных файла создания
    public LiveData<FileData> getFileDataCreateLiveData() {
        return fileDataCreateLiveData;
    }




// В классе MissionPointsViewModel добавьте эти методы

    // Метод для переименования миссии (обновляет имя без создания дубликата)
    public void renameMission(String oldName, String newName, byte[] data) {
        if (oldName == null || newName == null || oldName.equals(newName)) {
            return;
        }

        // 1. Получаем текущий список миссий (тип 4)
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            currentMap = new HashMap<>();
        }

        List<MainActivity.PointData> missionList = currentMap.get(4);
        if (missionList == null) {
            missionList = new ArrayList<>();
            currentMap.put(4, missionList);
        }

        // 2. Ищем миссию со старым именем
        MainActivity.PointData missionToRename = null;
        int missionIndex = -1;
        for (int i = 0; i < missionList.size(); i++) {
            MainActivity.PointData mission = missionList.get(i);
            if (mission.getName().equals(oldName)) {
                missionToRename = mission;
                missionIndex = i;
                break;
            }
        }

        if (missionToRename != null) {
            // 3. Создаем новую миссию с новым именем (через конструктор)
            //    или обновляем имя существующей (если есть сеттер)
            //    Так как в PointData нет сеттера для имени, создаем новый объект
            MainActivity.PointData renamedMission = new MainActivity.PointData(
                    newName,                    // новое имя
                    missionToRename.getPointType(), // тип 4
                    data != null ? data : missionToRename.getData(), // данные
                    missionToRename.isClosed(),
                    missionToRename.getColor()
            );

            // Копируем остальные состояния
            renamedMission.setCompleted(missionToRename.isCompleted());
            renamedMission.setLineSelected(missionToRename.isLineSelected());
            renamedMission.setSelectedPointIndex(missionToRename.getSelectedPointIndex());
            renamedMission.setLineColor(missionToRename.getLineColor());
            renamedMission.setPointColor(missionToRename.getPointColor());

            // 4. Заменяем старую миссию новой
            missionList.set(missionIndex, renamedMission);
            currentMap.put(4, missionList);

            // 5. Обновляем LiveData
            allPointsLiveData.setValue(currentMap);
            updateTypeSpecificLiveData(currentMap);

            // 6. Обновляем fileDataCreateLiveData для сохранения в списке файлов
            FileData renamedFileData = new FileData(data != null ? data : missionToRename.getData(), newName);
            fileDataCreateLiveData.postValue(renamedFileData);

            Log.d("MissionPointsViewModel", "Миссия переименована: " + oldName + " -> " + newName);
        }
    }

    // Метод для удаления миссии
    public void deleteMission(String missionName) {
        if (missionName == null || missionName.isEmpty()) {
            return;
        }

        // 1. Получаем текущий список миссий
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            return;
        }

        List<MainActivity.PointData> missionList = currentMap.get(4);
        if (missionList == null || missionList.isEmpty()) {
            return;
        }

        // 2. Находим и удаляем миссию
        boolean removed = false;
        for (int i = 0; i < missionList.size(); i++) {
            if (missionList.get(i).getName().equals(missionName)) {
                missionList.remove(i);
                removed = true;
                break;
            }
        }

        if (removed) {
            // Если список стал пустым, удаляем ключ
            if (missionList.isEmpty()) {
                currentMap.remove(4);
            } else {
                currentMap.put(4, missionList);
            }

            // Обновляем LiveData
            allPointsLiveData.setValue(currentMap);
            updateTypeSpecificLiveData(currentMap);

            // Если удаляем текущее открытое задание, очищаем fileDataCreateLiveData
            FileData currentCreate = fileDataCreateLiveData.getValue();
            if (currentCreate != null && currentCreate.getFileName().equals(missionName)) {
                fileDataCreateLiveData.postValue(null);
            }

            // Сбрасываем флаг выделения
            setIsMissionSelected(false);

            Log.d("MissionPointsViewModel", "Миссия удалена: " + missionName);
        }
    }

    // Метод для обновления данных миссии (без изменения имени)
    public void updateMissionData(String missionName, byte[] newData) {
        if (missionName == null || newData == null) {
            return;
        }

        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            return;
        }

        List<MainActivity.PointData> missionList = currentMap.get(4);
        if (missionList == null) {
            return;
        }

        for (int i = 0; i < missionList.size(); i++) {
            MainActivity.PointData mission = missionList.get(i);
            if (mission.getName().equals(missionName)) {
                // Обновляем данные
                mission.setData(newData);
                missionList.set(i, mission);
                currentMap.put(4, missionList);

                allPointsLiveData.setValue(currentMap);
                updateTypeSpecificLiveData(currentMap);

                // Обновляем fileDataCreateLiveData
                fileDataCreateLiveData.postValue(new FileData(newData, missionName));

                Log.d("MissionPointsViewModel", "Данные миссии обновлены: " + missionName);
                break;
            }
        }
    }

    // В классе MissionPointsViewModel добавьте:

    private final MutableLiveData<Integer> selectedPointIndexLiveData = new MutableLiveData<>(-1);

    public LiveData<Integer> getSelectedPointIndexLiveData() {
        return selectedPointIndexLiveData;
    }

    public void setSelectedPointIndex(int index) {
        selectedPointIndexLiveData.setValue(index);
    }

    // Обновите метод setFileDataCreate для включения индекса
    public void setFileDataCreate(String fileName, byte[] data, int selectedPointIndex) {
        fileDataCreateLiveData.postValue(new FileData(data, fileName));
        setSelectedPointIndex(selectedPointIndex);
    }

    // Перегруженный метод для обратной совместимости
    public void setFileDataCreate(String fileName, byte[] data) {
        fileDataCreateLiveData.postValue(new FileData(data, fileName));
        setSelectedPointIndex(-1); // -1 означает "выбрать последнюю"
    }

    // Дополнительные вспомогательные методы
    public int getTotalPointsCount() {
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            return 0;
        }

        int total = 0;
        for (List<MainActivity.PointData> points : currentMap.values()) {
            if (points != null) {
                total += points.size();
            }
        }
        return total;
    }

    public int getPointsCountByType(int pointType) {
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            return 0;
        }

        List<MainActivity.PointData> points = currentMap.get(pointType);
        return points != null ? points.size() : 0;
    }

    // Поиск PointData по имени
    public MainActivity.PointData findPointByName(Integer name){
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            return null;
        }

        for (List<MainActivity.PointData> points : currentMap.values()) {
            if (points != null) {
                for (MainActivity.PointData point : points) {
                    if (point != null && name.equals(point.getName())) {
                        return point;
                    }
                }
            }
        }
        return null;
    }

    // Новый метод: получение координат точки по имени
    public PointCoordinates getCoordinatesByName(Integer name) {
        MainActivity.PointData point = findPointByName(name);
        if (point != null) {
            return extractCoordinatesFromPoint(point);
        }
        return null;
    }

    private UsbSerialPort serialPort;

    public void setSerialPort(UsbSerialPort serialPort) {
        this.serialPort = serialPort;
    }

    public UsbSerialPort getSerialPort() {
        return serialPort;
    }

    private MutableLiveData<Boolean> isMissionSelectedLiveData = new MutableLiveData<>(false);

    public MutableLiveData<Boolean> getIsMissionSelectedLiveData() {
        return isMissionSelectedLiveData;
    }

    public void setIsMissionSelected(boolean isSelected) {
        isMissionSelectedLiveData.postValue(isSelected);
    }
    // В классе MissionPointsViewModel добавьте этот метод
    private MutableLiveData<Pair<String, String>> missionNameChangedLiveData = new MutableLiveData<>();

    public void setMissionNameChanged(String oldName, String newName) {
        missionNameChangedLiveData.postValue(new Pair<>(oldName, newName));
    }

    public LiveData<Pair<String, String>> getMissionNameChangedLiveData() {
        return missionNameChangedLiveData;
    }

    // MutableLiveData для номера выделенного маркера
    private final MutableLiveData<Integer> selectedMarkerNumberLiveData = new MutableLiveData<>(-1);
    // Методы для работы с выделенным маркером
    public LiveData<Integer> getSelectedMarkerNumberLiveData() {
        return selectedMarkerNumberLiveData;
    }

    public void setSelectedMarkerNumber(int markerNumber) {
        selectedMarkerNumberLiveData.setValue(markerNumber);
    }

    public void clearSelectedMarker() {
        selectedMarkerNumberLiveData.setValue(-1);
    }

// Добавьте эти поля в секцию с другими MutableLiveData (примерно в районе строки 150-160)

    // ===== НОВЫЕ ПОЛЯ ДЛЯ РАБОТЫ С ВЫДЕЛЕННОЙ МИССИЕЙ =====
    private final MutableLiveData<MainActivity.PointData> selectedMissionLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> selectedMissionNameLiveData = new MutableLiveData<>();

// ===== НОВЫЕ МЕТОДЫ =====

    /**
     * Установить выделенную миссию
     * @param mission выделенная миссия (PointData типа 4)
     */
    public void setSelectedMission(MainActivity.PointData mission) {
        selectedMissionLiveData.setValue(mission);
        if (mission != null && mission.getPointType() == 4) {
            selectedMissionNameLiveData.setValue(mission.getName());
            setIsMissionSelected(true);
        } else {
            selectedMissionNameLiveData.setValue(null);
            setIsMissionSelected(false);
        }
    }

    /**
     * Получить LiveData выделенной миссии
     */
    public LiveData<MainActivity.PointData> getSelectedMissionLiveData() {
        return selectedMissionLiveData;
    }

    /**
     * Получить LiveData имени выделенной миссии
     */
    public LiveData<String> getSelectedMissionNameLiveData() {
        return selectedMissionNameLiveData;
    }

    /**
     * Получить выделенную миссию синхронно (текущее значение)
     */
    public MainActivity.PointData getSelectedMissionSync() {
        return selectedMissionLiveData.getValue();
    }

    /**
     * Очистить выделение миссии
     */
    public void clearSelectedMission() {
        selectedMissionLiveData.setValue(null);
        selectedMissionNameLiveData.setValue(null);
        setIsMissionSelected(false);
    }

    /**
     * Получить точки миссии (для типа 4) синхронно
     */
    public List<MainActivity.PointData> getMissionsSync() {
        Map<Integer, List<MainActivity.PointData>> currentMap = allPointsLiveData.getValue();
        if (currentMap == null) {
            return new ArrayList<>();
        }
        List<MainActivity.PointData> missions = currentMap.get(4);
        return missions != null ? missions : new ArrayList<>();
    }


}