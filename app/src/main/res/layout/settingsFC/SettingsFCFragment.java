package com.torhristis.astacopter.settingsFC;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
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
import com.torhristis.astacopter.SettingsViewModel;
import com.torhristis.astacopter.SystemCommands;
import com.torhristis.astacopter.SystemCommandsUart;
import com.torhristis.astacopter.mission.MissionPointsViewModel;


import java.util.concurrent.Executors;

public class SettingsFCFragment extends Fragment {

    View v;
    CheckBox checkGNSS;
    Button btnGNSS, btnRemove;
    ImageButton btbClosedSettingsFC;
    SystemCommands systemCommands;
    SystemCommandsUart systemCommandsUart;
    MissionPointsViewModel missionPointsViewModel;
    SettingsViewModel settingsViewModel;
    private String copterIp;
    private int copterPortOut; // Порт для отправки команд
    ByteModel byteModel;
    private boolean isIpSet = false;
    private boolean isPortSet = false;
    private boolean isCommandExecuted = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_settingsfc, container, false);
        checkGNSS = v.findViewById(R.id.checkBoxGNSS);
        btnGNSS = v.findViewById(R.id.btnSaveGNSS);
        btnRemove = v.findViewById(R.id.btnRemove);
        btbClosedSettingsFC = v.findViewById(R.id.btbClosedSettingsFC);
        systemCommands = new SystemCommands();
        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);
        UsbSerialPort serialPort = missionPointsViewModel.getSerialPort(); // замените Object на ваш тип serialPort
        if (serialPort == null) {
            Log.e("MissionCreateFragment", "serialPort не установлен в ViewModel");
            // Можно показать ошибку или попытаться получить serialPort другим способом
        } else {
            systemCommandsUart = new SystemCommandsUart(serialPort);
        }
// Инициализация ViewModel (уже правильная)

        settingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);
        byteModel = new ViewModelProvider(requireActivity()).get(ByteModel.class);
        settingsViewModel.getCopterIp().observe(getViewLifecycleOwner(), ip -> {
            copterIp = ip;
            isIpSet = true;  // Флаг: IP загружен
            checkAndExecute();  // Проверить и выполнить, если готово
        });

        settingsViewModel.getPortCopterOn().observe(getViewLifecycleOwner(), port -> {
            copterPortOut = port;
            isPortSet = true;  // Флаг: порт загружен
            checkAndExecute();  // Проверить и выполнить, если готово
        });
        System.out.println(copterIp + " " + copterPortOut);
        /// ////////////////////////////////////////////////////
        byteModel = new ViewModelProvider(requireActivity()).get(ByteModel.class);
        // Наблюдаем за изменениями массива байтов
        byteModel.getByteArrayLiveData().observe(getViewLifecycleOwner(), bytes -> {
            // Обработка обновленного массива байтов
            if (bytes != null && bytes[17] == 0x21 && bytes[18] == 0x01) {

                if (bytes[19] == -124 && bytes[20] == 5 && bytes[25] == -128 && bytes[26] == 63) {
                    checkGNSS.setChecked(true);
                    checkGNSS.setText("  GNSS включен");
                } else if (bytes[19] == -124 && bytes[20] == 5 && bytes[25] == 0 && bytes[26] == 0) {
                    checkGNSS.setChecked(false);
                    checkGNSS.setText("  GNSS отключен");
                }
            }
        });


        return v;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        checkGNSS.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {

                } else {

                }
            }
        });
        btnGNSS.setOnClickListener(btn -> {
            Executors.newSingleThreadExecutor().execute(() -> {
                if (checkGNSS.isChecked() == true){
                    if(copterIp.equals("000.000.000.000")){
                        systemCommandsUart.CMD_CONFIG_SET_PARAMS_VALUE((short)1412, (short)1, 1);
                    }else
                        systemCommands.CMD_CONFIG_SET_PARAMS_VALUE(copterIp, copterPortOut, (short)1412, (short)1, 1);
                }
                if (checkGNSS.isChecked() == false){
                    if(copterIp.equals("000.000.000.000")){
                        systemCommandsUart.CMD_CONFIG_SET_PARAMS_VALUE((short)1412, (short)1, 0);
                    }else
                        systemCommands.CMD_CONFIG_SET_PARAMS_VALUE(copterIp, copterPortOut, (short)1412, (short)1, 0);
                }
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_CONFIG_SAVE_TO_EEPROM();
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    systemCommandsUart.CMD_SYSTEM_RESET();
                }else {
                    systemCommands.CMD_CONFIG_SAVE_TO_EEPROM(copterIp, copterPortOut);
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                //    systemCommands.CMD_TELEM_DISABLE(copterIp, copterPortOut);
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                 //   systemCommands.CMD_SYSTEM_RESET(copterIp, copterPortOut);
                }
/*
                // После паузы перезапускаем приложение
                getActivity().runOnUiThread(() -> {
                    new Handler().postDelayed(() -> {
                        Intent intent = getActivity().getPackageManager().getLaunchIntentForPackage(getActivity().getPackageName());
                        if (intent != null) {
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            try {
                                Thread.sleep(6000);
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                            getActivity().startActivity(intent);
                            getActivity().finishAffinity();
                        }
                    }, 1000);
                });*/
            });

        });

        btnRemove.setOnClickListener(btn -> {
            checkAndExecute();
        });

        btbClosedSettingsFC.setOnClickListener(btn -> {
            getParentFragmentManager().beginTransaction()
                    .remove(SettingsFCFragment.this)
                    .commit();
        });
    }

    private void checkAndExecute() {
        if (isIpSet && isPortSet && copterIp != null && copterPortOut != 0) {
            // Выполнить команду в отдельном потоке (как в klikOnClick для btnGNSS)
            Executors.newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_CONFIG_GET_PARAMS_VALUE((short)1412, (short)1);
                }else
                    systemCommands.CMD_CONFIG_GET_PARAMS_VALUE(copterIp, copterPortOut, (short)1412, (short)1);
            });
            isCommandExecuted = true;  // Флаг, чтобы не выполнять повторно
        }
    }

    // Метод для перезапуска приложения
    private void restartApp(Context context) {
        if (context == null) {
            Log.e("SettingsFCFragment", "Context is null, cannot restart app");
            return;
        }
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                // Устанавливаем задержку на 1 секунду, чтобы гарантировать завершение
                alarmManager.set(AlarmManager.RTC, System.currentTimeMillis() + 1000, pendingIntent);
            }
        }
        // Завершаем текущее приложение
        System.exit(0);
    }
}
