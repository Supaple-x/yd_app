package com.torhristis.astacopter.settingsFC;

import static java.util.concurrent.Executors.newSingleThreadExecutor;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.torhristis.astacopter.ByteModel;
import com.torhristis.astacopter.R;
import com.torhristis.astacopter.SystemCommands;
import com.torhristis.astacopter.SystemCommandsUart;
import com.torhristis.astacopter.control.ControlFragmentViewModel;
import com.torhristis.astacopter.mission.MissionPointsViewModel;
import com.torhristis.astacopter.SettingsViewModel;

import java.util.concurrent.Executors;

public class SettingsFCFragment extends Fragment {

    View v;
    CheckBox checkGNSS, checkGPSUse;
    Button btnOK;
    ImageButton btbClosedSettingsFC;

    SystemCommands systemCommands;
    SystemCommandsUart systemCommandsUart;
    MissionPointsViewModel missionPointsViewModel;
    SettingsViewModel settingsViewModel;
    ControlFragmentViewModel controlFragmentViewModel;
    private String copterIp;
    private int copterPortOut; // Порт для отправки команд
    ByteModel byteModel;
    private boolean isIpSet = false;
    private boolean isPortSet = false;
    private boolean isCommandExecuted = false;
    private boolean isGpsOn = false;
    private boolean isUserInteracting = false; // Флаг взаимодействия пользователя
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_settingsfc, container, false);

        checkGNSS = v.findViewById(R.id.checkBoxGNSS);
        checkGPSUse = v.findViewById(R.id.checkBoxGPSUse);
        btnOK = v.findViewById(R.id.btnOK);
        btbClosedSettingsFC = v.findViewById(R.id.btbClosedSettingsFC);

        systemCommands = new SystemCommands();
        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);
        UsbSerialPort serialPort = missionPointsViewModel.getSerialPort();

        if (serialPort == null) {
            Log.e("MissionCreateFragment", "serialPort не установлен в ViewModel");
        } else {
            systemCommandsUart = new SystemCommandsUart(serialPort);
        }

        settingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);
        byteModel = new ViewModelProvider(requireActivity()).get(ByteModel.class);

        settingsViewModel.getCopterIp().observe(getViewLifecycleOwner(), ip -> {
            copterIp = ip;
            isIpSet = true;
            checkAndExecute();
        });

        settingsViewModel.getPortCopterOn().observe(getViewLifecycleOwner(), port -> {
            copterPortOut = port;
            isPortSet = true;
            checkAndExecute();
        });

        // Наблюдаем за изменениями массива байтов для обновления чекбоксов
        byteModel.getByteArrayLiveData().observe(getViewLifecycleOwner(), bytes -> {
            if (bytes != null && bytes[17] == 0x21 && bytes[18] == 0x01) {
                // Обновление первого чекбокса (GNSS статус)
                if (bytes[19] == -124 && bytes[20] == 5 && bytes[25] == -128 && bytes[26] == 63) {
                    checkGNSS.setChecked(true);
                    checkGNSS.setText("  GNSS включен");
                } else if (bytes[19] == -124 && bytes[20] == 5 && bytes[25] == 0 && bytes[26] == 0) {
                    checkGNSS.setChecked(false);
                    checkGNSS.setText("  GNSS отключен");
                }
            }
        });

        controlFragmentViewModel = new ViewModelProvider(requireActivity()).get(ControlFragmentViewModel.class);
        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);

        serialPort = missionPointsViewModel.getSerialPort();
        if (serialPort == null) {
            Log.e("MissionCreateFragment", "serialPort не установлен в ViewModel");
        } else {
            systemCommandsUart = new SystemCommandsUart(serialPort);
        }

        // Наблюдатели за LiveData для GPS USE
        setupObservers();

        // Обновляем состояние при открытии окна
        updateGPSUseState();

        return v;
    }

    private void setupObservers() {
        controlFragmentViewModel.getStrings().observe(getViewLifecycleOwner(), data -> {
            if (data == null || isUserInteracting) return; // Не обновляем, если пользователь взаимодействует

            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).contains("GPS_USE")) {
                    isGpsOn = true;
                    checkGPSUse.setChecked(true);
                    checkGPSUse.setText("  использовать");
                } else {
                    isGpsOn = false;
                    checkGPSUse.setChecked(false);
                    checkGPSUse.setText("  не использовать");
                }
            }
        });
    }

    private void updateGPSUseState() {
        // Принудительно обновляем состояние GPS USE при открытии окна
        isUserInteracting = false;
        // Данные обновятся автоматически через Observer
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        checkGNSS.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    checkGNSS.setText("  GNSS включен");
                } else {
                    checkGNSS.setText("  GNSS отключен");
                }
            }
        });

        checkGPSUse.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                // Блокируем обновление от Observer, пока пользователь меняет состояние
                isUserInteracting = true;

                if (isChecked) {
                    checkGPSUse.setText("  использовать");
                } else {
                    checkGPSUse.setText("  не использовать");
                }

                // Разблокируем через небольшой таймаут
                handler.removeCallbacksAndMessages(null);
                handler.postDelayed(() -> {
                    isUserInteracting = false;
                }, 3000);
            }
        });

        // Кнопка OK теперь выполняет весь функционал (обновление, сохранение и отправку команд)
        btnOK.setOnClickListener(btn -> {
            // Блокируем обновление от Observer на время выполнения команды
            isUserInteracting = true;

            Executors.newSingleThreadExecutor().execute(() -> {
                // Обработка GNSS чекбокса
                if (checkGNSS.isChecked()) {
                    if(copterIp.equals("000.000.000.000")){
                        systemCommandsUart.CMD_CONFIG_SET_PARAMS_VALUE((short)1412, (short)1, 1);
                    } else {
                        systemCommands.CMD_CONFIG_SET_PARAMS_VALUE(copterIp, copterPortOut, (short)1412, (short)1, 1);
                    }
                } else {
                    if(copterIp.equals("000.000.000.000")){
                        systemCommandsUart.CMD_CONFIG_SET_PARAMS_VALUE((short)1412, (short)1, 0);
                    } else {
                        systemCommands.CMD_CONFIG_SET_PARAMS_VALUE(copterIp, copterPortOut, (short)1412, (short)1, 0);
                    }
                }

                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

                // Сохранение и сброс после GNSS
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_CONFIG_SAVE_TO_EEPROM();
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    systemCommandsUart.CMD_SYSTEM_RESET();
                } else {
                    systemCommands.CMD_CONFIG_SAVE_TO_EEPROM(copterIp, copterPortOut);
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }

                // Обработка GPS USE чекбокса
                if (checkGPSUse.isChecked()) {
                    if (copterIp.equals("000.000.000.000")) {
                        systemCommandsUart.CMD_GNSS_USE(1);
                    } else {
                        systemCommands.CMD_GNSS_USE(copterIp, copterPortOut, 1);
                    }
                } else {
                    if (copterIp.equals("000.000.000.000")) {
                        systemCommandsUart.CMD_GNSS_USE(0);
                    } else {
                        systemCommands.CMD_GNSS_USE(copterIp, copterPortOut, 0);
                    }
                }

                // Ждем секунду и обновляем состояние чекбоксов
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

                // Разблокируем обновление и обновляем состояние
                handler.post(() -> {
                    isUserInteracting = false;
                    checkAndExecute(); // Обновляем состояние чекбоксов
                });
            });
        });

        btbClosedSettingsFC.setOnClickListener(btn -> {
            getParentFragmentManager().beginTransaction()
                    .remove(SettingsFCFragment.this)
                    .commit();
        });
    }

    private void checkAndExecute() {
        if (isIpSet && isPortSet && copterIp != null && copterPortOut != 0) {
            // Выполнить команду в отдельном потоке для обновления состояния
            Executors.newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_CONFIG_GET_PARAMS_VALUE((short)1412, (short)1);
                } else {
                    systemCommands.CMD_CONFIG_GET_PARAMS_VALUE(copterIp, copterPortOut, (short)1412, (short)1);
                }
            });
            isCommandExecuted = true;  // Флаг, чтобы не выполнять повторно
        }
    }

}