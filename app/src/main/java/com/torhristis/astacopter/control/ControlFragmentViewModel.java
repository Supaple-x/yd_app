package com.torhristis.astacopter.control;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ControlFragmentViewModel extends ViewModel {

    private MutableLiveData<List<String>> strings = new MutableLiveData<>();

    public LiveData<List<String>> getStrings() {
        return strings;
    }

    public void setStrings(List<String> newStrings) {
        strings.setValue(newStrings); // Обновление LiveData
    }

    // Поле для хранения key-value данных
    private MutableLiveData<Map<String, String>> keyValueData = new MutableLiveData<>();

    // Геттер для LiveData (чтобы UI мог наблюдать за изменениями)
    public LiveData<Map<String, String>> getKeyValueData() {
        return keyValueData;
    }

    // Сеттер для полной замены данных
    public void setKeyValueData(Map<String, String> newData) {
        // keyValueData.setValue(newData);  // Синхронное обновление (для главного потока)
        keyValueData.postValue(newData);  // Для фонового потока, если данные приходят асинхронно (например, из UDP)
        // Log.d("ViewModel", "setKeyValueData called with: " + newData);
    }

    // Дополнительный метод: добавить одну пару (полезно для динамических обновлений)
    public void addKeyValuePair(String key, String value) {
        Map<String, String> currentData = keyValueData.getValue();
        if (currentData == null) {
            currentData = new HashMap<>();  // Или LinkedHashMap
        }
        currentData.put(key, value);
        setKeyValueData(currentData);  // Обновляем LiveData
    }

    // Дополнительный метод: получить значение по ключу (если нужно в коде)
    public String getValueByKey(String key) {
        Map<String, String> data = keyValueData.getValue();
        return (data != null) ? data.get(key) : null;
    }


    private Map<String, List<String>> droneTelemetryData = new HashMap<>();
    private MutableLiveData<Map<String, List<String>>> droneTelemetryLiveData = new MutableLiveData<>();

    public void setDroneTelemetry(String droneKey, List<String> telemetry) {
        droneTelemetryData.put(droneKey, telemetry);
        droneTelemetryLiveData.setValue(new HashMap<>(droneTelemetryData));
    }

    public LiveData<Map<String, List<String>>> getDroneTelemetryLiveData() {
        return droneTelemetryLiveData;
    }



    private MutableLiveData<String> selectedDroneNumCop = new MutableLiveData<>();
    public LiveData<String> getSelectedDroneNumCop() { return selectedDroneNumCop; }
    public void setSelectedDroneNumCop(String numCop) {
        selectedDroneNumCop.setValue(numCop); }

}
