package com.torhristis.astacopter;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class ByteModel extends ViewModel {
    private MutableLiveData<byte[]> byteArrayLiveData = new MutableLiveData<>();

    public void setByteArray(byte[] bytes) {
        byteArrayLiveData.setValue(bytes);
    }
    public MutableLiveData<byte[]> getByteArrayLiveData() {
        return byteArrayLiveData;
    }
    public void postByteArray(byte[] bytes) {
        byteArrayLiveData.postValue(bytes);
    }

    // Метод для получения текущего значения массива байтов (если нужно)
    public byte[] getCurrentByteArray() {
        return byteArrayLiveData.getValue();
    }
}
