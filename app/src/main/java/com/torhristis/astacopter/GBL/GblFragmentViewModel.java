package com.torhristis.astacopter.GBL;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class GblFragmentViewModel extends ViewModel {
    // Массив из 3 углов: roll, pitch, yaw
    private final MutableLiveData<float[]> anglesLiveData = new MutableLiveData<>(new float[]{0f, 0f, 0f, 0f});

    // Метод для получения LiveData
    public LiveData<float[]> getAngles() {
        return anglesLiveData;
    }

    // Метод для обновления углов
    public void setAngles(float roll, float pitch, float yaw, float zoom) {
        anglesLiveData.setValue(new float[]{roll, pitch, yaw, zoom});
    }

}
