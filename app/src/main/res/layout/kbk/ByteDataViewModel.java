package com.torhristis.astacopter.kbk;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class ByteDataViewModel extends ViewModel {
    private final MutableLiveData<byte[]> receivedData = new MutableLiveData<>();

    public LiveData<byte[]> getReceivedData() {
        return receivedData;
    }

    public void setReceivedData(byte[] data) {
        receivedData.postValue(data);
    }
}
