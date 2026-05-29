package com.torhristis.astacopter.mission;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class MapNumberModel extends AndroidViewModel {

    private static final String PREFS_NAME = "MapNumberPrefs";
    private static final String KEY_NUMBER = "saved_number";

    // Поле для хранения одного числа
    private MutableLiveData<Integer> number = new MutableLiveData<>();

    public MapNumberModel(Application application) {
        super(application);
        // Загружаем сохранённое число при инициализации ViewModel
        SharedPreferences prefs = getApplication().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int savedNumber = prefs.getInt(KEY_NUMBER, 0); // По умолчанию 0, если ничего не сохранено
        number.setValue(savedNumber);
    }

    // Геттер для LiveData (чтобы UI мог наблюдать за изменениями)
    public LiveData<Integer> getNumber() {
        return number;
    }

    // Сеттер для установки нового числа с сохранением
    public void setNumber(int newNumber) {
        number.setValue(newNumber); // Синхронное обновление (для главного потока)
        // Сохраняем в SharedPreferences
        SharedPreferences prefs = getApplication().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_NUMBER, newNumber);
        editor.apply(); // Асинхронное сохранение
    }

    // Дополнительный метод: получить текущее значение числа (если нужно в коде)
    public Integer getCurrentNumber() {
        return number.getValue();
    }

}
