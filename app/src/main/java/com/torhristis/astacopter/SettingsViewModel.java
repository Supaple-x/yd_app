package com.torhristis.astacopter;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

public class SettingsViewModel extends AndroidViewModel {
    // LiveData для каждого параметра
    private MutableLiveData<String> copterIpLiveData = new MutableLiveData<>();
    private MutableLiveData<String> kbkIpLiveData = new MutableLiveData<>();
    private MutableLiveData<String> lebIpLiveData = new MutableLiveData<>();
    private MutableLiveData<Integer> portKBKinLiveData = new MutableLiveData<>();
    private MutableLiveData<Integer> portKBKonLiveData = new MutableLiveData<>();
    private MutableLiveData<Integer> portCopterInLiveData = new MutableLiveData<>();
    private MutableLiveData<Integer> portCopterOnLiveData = new MutableLiveData<>();
    private MutableLiveData<Integer> portLebInLiveData = new MutableLiveData<>();
    private MutableLiveData<Integer> portLebOnLiveData = new MutableLiveData<>();

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        // Инициализация LiveData начальными значениями (можно установить свои)
        copterIpLiveData.setValue("");
        kbkIpLiveData.setValue("");
        lebIpLiveData.setValue("");
        portKBKinLiveData.setValue(0);
        portKBKonLiveData.setValue(0);
        portCopterInLiveData.setValue(0);
        portCopterOnLiveData.setValue(0);
        portLebInLiveData.setValue(0);
        portLebOnLiveData.setValue(0);
    }

    // ГЕТТЕРЫ
    public MutableLiveData<String> getCopterIp() { return copterIpLiveData; }
    public MutableLiveData<String> getKbkIp() { return kbkIpLiveData; }
    public MutableLiveData<String> getLebIp() { return lebIpLiveData; }
    public MutableLiveData<Integer> getPortKBKin() { return portKBKinLiveData; }
    public MutableLiveData<Integer> getPortKBKon() { return portKBKonLiveData; }
    public MutableLiveData<Integer> getPortCopterIn() { return portCopterInLiveData; }
    public MutableLiveData<Integer> getPortCopterOn() { return portCopterOnLiveData; }
    public MutableLiveData<Integer> getPortLebIn() { return portLebInLiveData; }
    public MutableLiveData<Integer> getPortLebOn() { return portLebOnLiveData; }

    // Сеттеры - без сохранения
    public void setCopterIp(String ip) {
        copterIpLiveData.setValue(ip);
    }

    public void setKbkIp(String ip) {
        kbkIpLiveData.setValue(ip);
    }

    public void setLebIp(String ip) {
        lebIpLiveData.setValue(ip);
    }

    public void setPortKBKin(int port) {
        portKBKinLiveData.setValue(port);
    }

    public void setPortKBKon(int port) {
        portKBKonLiveData.setValue(port);
    }

    public void setPortCopterIn(int port) {
        portCopterInLiveData.setValue(port);
    }

    public void setPortCopterOn(int port) {
        portCopterOnLiveData.setValue(port);
    }

    public void setPortLebIn(int port) {
        portLebInLiveData.setValue(port);
    }

    public void setPortLebOn(int port) {
        portLebOnLiveData.setValue(port);
    }
}