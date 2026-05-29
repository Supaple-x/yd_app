package com.torhristis.astacopter.control;

import static java.util.concurrent.Executors.newSingleThreadExecutor;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import com.google.type.LatLng;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.mapbox.geojson.Point;
import com.torhristis.astacopter.ByteModel;
import com.torhristis.astacopter.DroneTelemetryDecoder;
import com.torhristis.astacopter.MainActivity;
import com.torhristis.astacopter.R;
import com.torhristis.astacopter.SettingsViewModel;
import com.torhristis.astacopter.SystemCommands;
import com.torhristis.astacopter.SystemCommandsUart;
import com.torhristis.astacopter.mission.MissionCreateFragment;
import com.torhristis.astacopter.mission.MissionPointsViewModel;
import com.torhristis.astacopter.settingsFC.SettingsFCFragment;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;

public class ControlPanelFragment extends Fragment {
    View view;
    SystemCommands systemCommands;
    SystemCommandsUart systemCommandsUart;
    MissionPointsViewModel missionPointsViewModel;
    ControlFragmentViewModel controlFragmentViewModel;
    SettingsViewModel settingsViewModel;
    private String copterIp = "";
    private int copterPortOut;
    private ByteModel byteModel;
    ImageButton btnJoy, btnCopterSearch, btnFlyPoint, btnTakeOffOn, btnOperatorGoing,
            btnMissionFlyPause, btnGeneralSettings, btnColorSettings, btnMororOut, btnManualFly;
    UsbSerialPort serialPort;

    boolean flyStst = false;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_control_panel, container, false);
        systemCommands = new SystemCommands();
        byteModel = new ViewModelProvider(requireActivity()).get(ByteModel.class);

        controlFragmentViewModel = new ViewModelProvider(requireActivity()).get(ControlFragmentViewModel.class);
        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);
        settingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);
        settingsViewModel.getCopterIp().observe(getViewLifecycleOwner(), ip -> {
            copterIp = ip;
        });

        settingsViewModel.getPortCopterOn().observe(getViewLifecycleOwner(), port -> {
            // Обновите UI
            copterPortOut = port;
        });
        serialPort = missionPointsViewModel.getSerialPort(); // замените Object на ваш тип serialPort
        if (serialPort == null) {
            Log.e("MissionCreateFragment", "serialPort не установлен в ViewModel");
            // Можно показать ошибку или попытаться получить serialPort другим способом
        } else {
            systemCommandsUart = new SystemCommandsUart(serialPort);
        }
        // Наблюдаем за изменениями массива байтов
        byteModel.getByteArrayLiveData().observe(getViewLifecycleOwner(), bytes -> {
            // Обработка обновленного массива байтов
            if (bytes != null && bytes[17] == 0x00 && bytes[18] == 0x00) {
                if (bytes[23] == 13 && bytes[24] == 1) {
                    flyStst = true;
                    btnMissionFlyPause.setImageResource(R.mipmap.a64);
                } else if (bytes[23] == 12 && bytes[24] == (byte) 1) {
                    flyStst = false;
                    btnMissionFlyPause.setImageResource(R.mipmap.a65);

                }
            }
        });
        // Инициализация кнопок
        initializeButtons();

        return view;
    }

    @SuppressLint("SuspiciousIndentation")
    private void initializeButtons() {
        btnJoy = view.findViewById(R.id.btnJoy);
        btnCopterSearch = view.findViewById(R.id.btnCopterSearch);
        btnFlyPoint = view.findViewById(R.id.btnFlyPoint);
        btnTakeOffOn = view.findViewById(R.id.btnTakeOffOn);
        btnOperatorGoing = view.findViewById(R.id.btnOperatorGoing);

        btnMissionFlyPause = view.findViewById(R.id.btnMissionFlyPause);
        btnGeneralSettings = view.findViewById(R.id.btnGeneralSettings);
        btnColorSettings = view.findViewById(R.id.btnColorSettings);
        btnMororOut = view.findViewById(R.id.btnMororOut);
        btnManualFly = view.findViewById(R.id.btnManualFly);

        btnCopterSearch.setOnClickListener(v -> {
            ObjectAnimator animator = ObjectAnimator.ofInt(btnCopterSearch, "backgroundColor", Color.GREEN, Color.WHITE);
            animator.setDuration(100);  // Длительность в мс
            animator.start();
            LiveData<List<String>> newStrings = controlFragmentViewModel.getStrings();

        });

        btnFlyPoint.setOnClickListener(v -> {
            ObjectAnimator animator = ObjectAnimator.ofInt(btnFlyPoint, "backgroundColor", Color.GREEN, Color.WHITE);
            animator.setDuration(100);  // Длительность в мс
            animator.start();
            Integer selectedMarkerNumber = missionPointsViewModel.getSelectedMarkerNumberLiveData().getValue();
            if (selectedMarkerNumber != null && selectedMarkerNumber != -1) {
                showHeightInputDialogForMarker(selectedMarkerNumber);
            } else {
                showMarkerSelectionDialog();
            }
        });

        btnMissionFlyPause.setOnClickListener(v -> {
            ObjectAnimator animator = ObjectAnimator.ofInt(btnMissionFlyPause, "backgroundColor", Color.GREEN, Color.WHITE);
            animator.setDuration(100);  // Длительность в мс
            animator.start();
            newSingleThreadExecutor().execute(() -> {
                if (copterIp.equals("000.000.000.000")) {
                    if(!flyStst){
                        systemCommandsUart.CMD_NAV_CONTINUE_MOTION();
                    }else systemCommandsUart.CMD_NAV_STOP_MOTION();

                } else {
                    if (!flyStst){
                        systemCommands.CMD_NAV_CONTINUE_MOTION(copterIp, copterPortOut);
                    }else systemCommands.CMD_NAV_STOP_MOTION(copterIp, copterPortOut);

                }
            });

        });

        btnMororOut.setOnClickListener(v -> {

            ObjectAnimator animator = ObjectAnimator.ofInt(btnMororOut, "backgroundColor", Color.GREEN, Color.WHITE);
            animator.setDuration(100);  // Длительность в мс
            animator.start();
            showHeightInputDialogCMD_NAV_MOTORS_OFF();
        });

        btnManualFly.setOnClickListener(v -> {
            ObjectAnimator animator = ObjectAnimator.ofInt(btnManualFly, "backgroundColor", Color.GREEN, Color.WHITE);
            animator.setDuration(100);  // Длительность в мс
            animator.start();
            Fragment btnManualFlyFragment = new ManualControlFragment();
            showFragmentWithHide(btnManualFlyFragment, ControlPanelFragment.class);
        });

    }

    public void showFragmentWithHide(Fragment newFragment, Class<?>... fragmentsToHide) {
        FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();

        // Скрываем указанные фрагменты
        if (fragmentsToHide.length > 0) {
            hideSpecificFragments(transaction, fragmentsToHide);
        } else {
            // По умолчанию скрываем все, кроме новых
            hideAllExcept(transaction, newFragment.getClass());
        }

        String tag = newFragment.getClass().getSimpleName();
        Fragment existingFragment = requireActivity().getSupportFragmentManager().findFragmentByTag(tag);

        if (existingFragment != null) {
            // Если фрагмент существует, показываем его
            transaction.show(existingFragment);
        } else {
            // Иначе добавляем новый фрагмент
            transaction.add(R.id.fragment_container, newFragment, tag);
        }

        transaction.addToBackStack(tag);
        transaction.commit();
    }

    private void hideSpecificFragments(FragmentTransaction transaction, Class<?>... fragmentsToHide) {
        List<Fragment> fragments = requireActivity().getSupportFragmentManager().getFragments();

        for (Fragment fragment : fragments) {
            if (fragment != null && fragment.isVisible()) {
                for (Class<?> fragmentClass : fragmentsToHide) {
                    if (fragmentClass.isInstance(fragment)) {
                        transaction.hide(fragment);
                        break;
                    }
                }
            }
        }
    }

    private void hideAllExcept(FragmentTransaction transaction, Class<?> fragmentToKeep) {
        List<Fragment> fragments = requireActivity().getSupportFragmentManager().getFragments();

        for (Fragment fragment : fragments) {
            if (fragment != null && fragment.isVisible() && !fragmentToKeep.isInstance(fragment)) {
                transaction.hide(fragment);
            }
        }
    }

    private void showHeightInputDialogForMarker(int markerNumber) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Введите параметры для точки №: " + markerNumber);

        // Создаем LinearLayout для размещения EditText
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
        layout.setPadding(padding, padding, padding, padding);

        // Поле для ввода высоты
        final EditText heightInput = new EditText(requireContext());
        heightInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        heightInput.setHint("Введите высоту (м)");
        heightInput.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        layout.addView(heightInput);

        // Поле для ввода максимальной горизонтальной скорости
        final EditText horizontalSpeedInput = new EditText(requireContext());
        horizontalSpeedInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        horizontalSpeedInput.setHint("Макс. горизонт. скорость (м/с)");
        horizontalSpeedInput.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        layout.addView(horizontalSpeedInput);

        // Поле для ввода максимальной вертикальной скорости
        final EditText verticalSpeedInput = new EditText(requireContext());
        verticalSpeedInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        verticalSpeedInput.setHint("Макс. вертик. скорость (м/с)");
        verticalSpeedInput.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        layout.addView(verticalSpeedInput);

        builder.setView(layout);

        builder.setPositiveButton("ОК", (dialog, which) -> {
            String heightStr = heightInput.getText().toString();
            String horizontalSpeedStr = horizontalSpeedInput.getText().toString();
            String verticalSpeedStr = verticalSpeedInput.getText().toString();

            if (!heightStr.isEmpty() && !horizontalSpeedStr.isEmpty() && !verticalSpeedStr.isEmpty()) {
                try {
                    float height = Float.parseFloat(heightStr);
                    float horizontalSpeed = Float.parseFloat(horizontalSpeedStr);
                    float verticalSpeed = Float.parseFloat(verticalSpeedStr);
                    // Вызов метода с новыми параметрами

                } catch (NumberFormatException e) {
                    Toast.makeText(requireContext(), "Некорректное значение", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(requireContext(), "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    @SuppressLint("SuspiciousIndentation")
    private void executeFlyCommand(double latitude, double longitude, float height, float hSpeed, float vSpeed) {
        Log.d("ControlPanelFragment", "Полёт к координатам: " + latitude + ", " + longitude + " на высоту: " + height + "м");
        // Раскомментируйте следующую строку для реального выполнения команды:
        Executors.newSingleThreadExecutor().execute(() -> {
            if (copterIp.equals("000.000.000.000")) {
                systemCommandsUart.CMD_NAV_SET_TARGET_ABS(latitude, longitude, height, hSpeed, vSpeed);

            } else
                systemCommands.CMD_NAV_SET_TARGET_ABS(copterIp, copterPortOut, latitude, longitude, height, hSpeed, vSpeed);

        });
    }

    private void showHeightInputDialogCMD_NAV_MOTORS_OFF() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Вы действитнльно хотите отключить двигатели?");
        builder.setPositiveButton("ОК", (dialog, which) -> {
            Executors.newSingleThreadExecutor().execute(() -> {
                if (copterIp.equals("000.000.000.000")) {
                    systemCommandsUart.CMD_NAV_MOTORS_OFF();
                    systemCommandsUart.CMD_NAV_MOTORS_OFF();
                    systemCommandsUart.CMD_NAV_MOTORS_OFF();
                    systemCommandsUart.CMD_NAV_MOTORS_OFF();
                    systemCommandsUart.CMD_NAV_MOTORS_OFF();
                    systemCommandsUart.CMD_NAV_MOTORS_OFF();
                    systemCommandsUart.CMD_NAV_MOTORS_OFF();
                    systemCommandsUart.CMD_NAV_MOTORS_OFF();
                    systemCommandsUart.CMD_NAV_MOTORS_OFF();
                } else {
                    systemCommands.CMD_NAV_MOTORS_OFF(copterIp, copterPortOut);
                    systemCommands.CMD_NAV_MOTORS_OFF(copterIp, copterPortOut);
                    systemCommands.CMD_NAV_MOTORS_OFF(copterIp, copterPortOut);
                    systemCommands.CMD_NAV_MOTORS_OFF(copterIp, copterPortOut);
                    systemCommands.CMD_NAV_MOTORS_OFF(copterIp, copterPortOut);
                    systemCommands.CMD_NAV_MOTORS_OFF(copterIp, copterPortOut);
                    systemCommands.CMD_NAV_MOTORS_OFF(copterIp, copterPortOut);
                    systemCommands.CMD_NAV_MOTORS_OFF(copterIp, copterPortOut);
                    systemCommands.CMD_NAV_MOTORS_OFF(copterIp, copterPortOut);
                }

            });
            dialog.cancel();
        });
        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showMarkerSelectionDialog() {
        List<MainActivity.PointData> markers = missionPointsViewModel.getPointsLiveData().getValue();

        if (markers == null || markers.isEmpty()) {
            Toast.makeText(requireContext(), "Нет доступных маркеров", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] markerNames = new String[markers.size()];
        for (int i = 0; i < markers.size(); i++) {
            String title = markers.get(i).getName();
            markerNames[i] = title != null ? title : "Маркер " + (i + 1);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Выберите точку полета")
                .setItems(markerNames, (dialog, which) -> {
                    MainActivity.PointData selectedMarker = markers.get(which);

                    showHeightInputDialogForSelectedMarker(selectedMarker);
                })
                .setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showHeightInputDialogForSelectedMarker(MainActivity.PointData marker) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Введите параметры для точки №: " + marker.getName());

        // Создаем LinearLayout для размещения EditText
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
        layout.setPadding(padding, padding, padding, padding);

        // Поле для ввода высоты
        final EditText heightInput = new EditText(requireContext());
        heightInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        heightInput.setHint("Введите высоту (м)");
        heightInput.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        layout.addView(heightInput);

        // Поле для ввода максимальной горизонтальной скорости
        final EditText horizontalSpeedInput = new EditText(requireContext());
        horizontalSpeedInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        horizontalSpeedInput.setHint("Макс. горизонт. скорость (м/с)");
        horizontalSpeedInput.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        layout.addView(horizontalSpeedInput);

        // Поле для ввода максимальной вертикальной скорости
        final EditText verticalSpeedInput = new EditText(requireContext());
        verticalSpeedInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        verticalSpeedInput.setHint("Макс. вертик. скорость (м/с)");
        verticalSpeedInput.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        layout.addView(verticalSpeedInput);

        builder.setView(layout);

        builder.setPositiveButton("ОК", (dialog, which) -> {
            String heightStr = heightInput.getText().toString();
            String horizontalSpeedStr = horizontalSpeedInput.getText().toString();
            String verticalSpeedStr = verticalSpeedInput.getText().toString();
            if (!heightStr.isEmpty() && !horizontalSpeedStr.isEmpty() && !verticalSpeedStr.isEmpty()) {
                try {
                    float height = Float.parseFloat(heightStr);
                    float horizontalSpeed = Float.parseFloat(horizontalSpeedStr);
                    float verticalSpeed = Float.parseFloat(verticalSpeedStr);

                    // Вызов метода с новыми параметрами
                    executeFlyToMarkerCommand(marker, height, horizontalSpeed, verticalSpeed, which);
                } catch (NumberFormatException e) {
                    Toast.makeText(requireContext(), "Некорректное значение", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(requireContext(), "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void executeFlyToMarkerCommand(MainActivity.PointData marker, float height, float hSpeed, float vSpeed, int winch) {

        ByteBuffer bb = ByteBuffer.wrap(marker.getData()).order(ByteOrder.LITTLE_ENDIAN);
        double lat = bb.getDouble(0);
        double lon = bb.getDouble(8);

        executeFlyCommand(lat, lon, height, hSpeed, vSpeed);
    }
}