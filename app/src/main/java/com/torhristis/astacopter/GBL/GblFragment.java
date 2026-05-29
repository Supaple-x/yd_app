package com.torhristis.astacopter.GBL;

import static java.util.concurrent.Executors.newSingleThreadExecutor;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.torhristis.astacopter.R;
import com.torhristis.astacopter.SystemCommands;
import com.torhristis.astacopter.SystemCommandsUart;
import com.torhristis.astacopter.mission.MissionPointsViewModel;

import com.torhristis.astacopter.SettingsViewModel;

public class GblFragment extends Fragment {
    View view;
    ImageButton btnClozedGBL, btnNullPitchYaw, btnPitchUp, btnPitchDown, btnYawL, btnYawR, btnZoomUp, btnZoomDown;
    Button btnZoom;
    TextView txtCamPitch, txtCamYaw, txtZoom;
    SystemCommands systemCommands;
    SystemCommandsUart systemCommandsUart;
    private GblFragmentViewModel gblFragmentViewModel;
    SettingsViewModel settingsViewModel;
    private String copterIp;
    private int copterPortOut; // Порт для отправки команд
    EditText txtAngleInput, txtInputZoom;
    int pitchAngle = 0;
    int yawAngle = 0;
    private MissionPointsViewModel missionPointsViewModel;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_gbl, container, false);

        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);
        UsbSerialPort serialPort = missionPointsViewModel.getSerialPort(); // замените Object на ваш тип serialPort
        if (serialPort == null) {
            Log.e("MissionCreateFragment", "serialPort не установлен в ViewModel");
            // Можно показать ошибку или попытаться получить serialPort другим способом
        } else {
            systemCommandsUart = new SystemCommandsUart(serialPort);
        }
        systemCommands = new SystemCommands();
       // settingsViewModel = new SettingsViewModel();
// В onViewCreated() или init методах SettingsFragment
        settingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);

        settingsViewModel.getCopterIp().observe(getViewLifecycleOwner(), ip -> {
            // Обновите UI
            copterIp = ip;
        });
        settingsViewModel.getPortCopterOn().observe(getViewLifecycleOwner(), port -> {
            // Обновите UI
            copterPortOut = port;
        });

        SharedPreferences prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE);
        copterIp = prefs.getString("copterIp", "");
        copterPortOut = prefs.getInt("portCopterOn", 0);
        txtCamPitch = view.findViewById(R.id.txtCamPitch);
        txtCamYaw = view.findViewById(R.id.txtCamYaw);
        txtAngleInput = view.findViewById(R.id.txtAngleInput);
        txtZoom = view.findViewById(R.id.txtZoom);
        txtInputZoom= view.findViewById(R.id.txtInputZoom);
        btnZoom = view.findViewById(R.id.btnZoom);
        btnNullPitchYaw = view.findViewById(R.id.btnNullPitchYaw);
        btnPitchUp = view.findViewById(R.id.btnPitchUp);
        btnPitchDown = view.findViewById(R.id.btnPitchDown);
        btnYawL = view.findViewById(R.id.btnYawL);
        btnYawR = view.findViewById(R.id.btnYawR);
        btnClozedGBL = view.findViewById(R.id.btnClozedGBL);
        btnZoomUp = view.findViewById(R.id.btnZoomUp);
        btnZoomDown = view.findViewById(R.id.btnZoomDown);

        btnZoom.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    systemCommandsUart.CMD_PHOTO_SET_ABS_ZOOM(createBytesFromFloat(txtInputZoom), requireContext());
                }
            });
        });
        btnClozedGBL.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
        getParentFragmentManager().beginTransaction()
                .remove(GblFragment.this)
                .commit();
    }
        });
        btnNullPitchYaw.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    pitchAngle += parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(0, 0, requireContext());
                    pitchAngle = 0;
                    yawAngle = 0;
                }
            });
        });

        yawAngle = parseFloatFromEditText(txtAngleInput);
        btnPitchUp.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    pitchAngle += parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(yawAngle, pitchAngle, requireContext());
                }
            });
        });
        btnPitchDown.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    pitchAngle -= parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(yawAngle, pitchAngle, requireContext());
                }
            });
        });
        btnYawL.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    yawAngle -= parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(yawAngle, pitchAngle, requireContext());
                }
            });
        });
        btnYawR.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    yawAngle += parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(yawAngle, pitchAngle, requireContext());
                }
            });
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Получаем ViewModel
        gblFragmentViewModel = new ViewModelProvider(requireActivity()).get(GblFragmentViewModel.class);

        // Подписываемся на изменения углов
        gblFragmentViewModel.getAngles().observe(getViewLifecycleOwner(), angles -> {
                txtCamPitch.setText(String.format("%.1f", angles[1]));
                txtCamYaw.setText(String.format("%.1f", angles[2]));
                txtZoom.setText(String.format("%.1f", angles[3]));
        });


        // Здесь можно ставить слушатель касаний
        view.setOnTouchListener(new View.OnTouchListener() {
            private float dX, dY;
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dX = v.getX() - event.getRawX();
                        dY = v.getY() - event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        v.animate()
                                .x(event.getRawX() + dX)
                                .y(event.getRawY() + dY)
                                .setDuration(0)
                                .start();
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    // Вспомогательный метод для парсинга с фильтром
    private int parseFloatFromEditText(EditText editText) {
        String input = editText.getText().toString().trim();
        if (input.isEmpty()) {
            return (int) (10 * 1.0f);
        }
        try {
            float value = Float.parseFloat(input);
            if (value == 0.0f || value < 0.0f) {
                return (int) (10 * 1.0f);
            }
            return (int) (10 * value);
        } catch (NumberFormatException e) {
            // Если ввод не число, возвращаем 1.0
            return (int) (10 * 1.0f);
        }
    }

    public byte[] createBytesFromFloat(EditText editText) {
        try {
            // Извлекаем текст и преобразуем в float
            String text = editText.getText().toString().trim();
            if (text.isEmpty()) {
                return null; // Пустое поле
            }
            float value = Float.parseFloat(text);

            // Проверка диапазона (изменено на 0.0 - 40.0)
            if (value < 0.0f || value > 40.0f) {
                return null; // Некорректное значение
            }

            // Получаем целую часть
            int intPart = (int) Math.floor(value);

            // Получаем дробную часть и округляем до ближайшего (0-9)
            float frac = value - intPart;
            int floatPart = Math.round(frac * 10);

            // Если округление дало 10 (например, 1.95 -> 10), увеличиваем целую часть и сбрасываем дробную
            if (floatPart == 10) {
                intPart++;
                floatPart = 0;
            }

            // Дополнительная проверка (на случай, если intPart вышел за 40)
            if (intPart > 40) {
                return null;
            }

            // Формируем массив байтов
            byte[] data = new byte[2];
            data[0] = (byte) intPart;   // Absolute_movement_int
            data[1] = (byte) floatPart; // Absolute_movement_float
            return data;

        } catch (NumberFormatException e) {
            // Если текст не является числом
            return null;
        }
    }
}