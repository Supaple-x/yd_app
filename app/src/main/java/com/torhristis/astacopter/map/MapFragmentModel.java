package com.torhristis.astacopter.map;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;


public class MapFragmentModel extends ViewModel {
    private MutableLiveData<Integer> btnNumber = new MutableLiveData<>();
    public LiveData<Integer> getBtnNumber() {
        return btnNumber;
    }
    public void setBtnNumber(Integer newBtnNumber) {
        btnNumber.setValue(newBtnNumber); // Обновление LiveData
    }
}
