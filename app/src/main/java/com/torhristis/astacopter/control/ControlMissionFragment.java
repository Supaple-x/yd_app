package com.torhristis.astacopter.control;

import static java.lang.Thread.sleep;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.torhristis.astacopter.PointDataAdapter;
import com.torhristis.astacopter.MainActivity;
import com.torhristis.astacopter.R;
import com.torhristis.astacopter.SystemCommands;
import com.torhristis.astacopter.SystemCommandsUart;
import com.torhristis.astacopter.mission.MissionCreateFragment;
import com.torhristis.astacopter.mission.MissionPointsViewModel;
import com.torhristis.astacopter.SettingsViewModel;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class ControlMissionFragment extends Fragment {

    Button btnOk, btnCancel;

    View view;
    SystemCommands systemCommands;
    SystemCommandsUart systemCommandsUart;
    MissionPointsViewModel missionPointsViewModel;
    private RecyclerView recyclerView;
    private PointDataAdapter adapter;
    private List<MainActivity.PointData> pointDataList = new ArrayList<>();
    private MainActivity.PointData selectedPointData;
    SettingsViewModel settingsViewModel;
    private String copterIp;
    private int copterPortOut = 6600;
    private boolean isDialogShown = false;
    private boolean isObservingMission = false; // Флаг для предотвращения повторной подписки

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_control_mission, container, false);

        btnOk = view.findViewById(R.id.btnConMisOk);
        btnCancel = view.findViewById(R.id.btnConMisOut);
        recyclerView = view.findViewById(R.id.recyclerView);

        systemCommands = new SystemCommands();
        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);

        UsbSerialPort serialPort = missionPointsViewModel.getSerialPort();
        if (serialPort == null) {
            Log.e("ControlMissionFragment", "serialPort не установлен в ViewModel");
        } else {
            systemCommandsUart = new SystemCommandsUart(serialPort);
        }

        settingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);

        settingsViewModel.getCopterIp().observe(getViewLifecycleOwner(), ip -> {
            copterIp = ip;
        });

        SharedPreferences prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE);
        copterIp = prefs.getString("copterIp", "");

        // НАБЛЮДАЕМ ЗА ВЫДЕЛЕННОЙ МИССИЕЙ (НОВЫЙ МЕТОД)
        missionPointsViewModel.getSelectedMissionLiveData().observe(getViewLifecycleOwner(), selectedMission -> {
            if (selectedMission != null && !isDialogShown) {
                isDialogShown = true;
                showMissionConfirmDialog(selectedMission);
            }
        });

        // Наблюдаем за списком всех миссий
        missionPointsViewModel.getAllPointsLiveData().observe(getViewLifecycleOwner(), dataList -> {
            if (dataList == null) return;
            if (dataList.get(4) == null) return;

            List<MainActivity.PointData> displayList = new ArrayList<>();
            displayList.addAll(dataList.get(4));

            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new PointDataAdapter(displayList, pointData -> {
                this.selectedPointData = pointData;
            }, getContext());

            recyclerView.setAdapter(adapter);
            adapter.notifyDataSetChanged();
        });

        btnOk.setOnClickListener(v -> {
            if (selectedPointData != null) {
                isDialogShown = true;
                showMissionConfirmDialog(selectedPointData);
            } else {
                // Если ничего не выбрано, берем первую миссию из списка
                List<MainActivity.PointData> missions = missionPointsViewModel.getPointsByTypeSync(4);
                if (missions != null && !missions.isEmpty()) {
                    isDialogShown = true;
                    showMissionConfirmDialog(missions.get(0));
                } else {
                    // Закрываем фрагмент, если нет миссий
                    getParentFragmentManager().popBackStack();
                }
            }
        });

        btnCancel.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack();
        });

        return view;
    }

    /**
     * Показывает диалог подтверждения загрузки миссии
     */
    private void showMissionConfirmDialog(MainActivity.PointData missionData) {
        // Рассчитываем длину маршрута и время полета
        RouteInfo routeInfo = calculateRouteInfo(missionData.getData());
        String missionName = missionData.getName();
        String distanceText = formatDistance(routeInfo.totalDistance);
        String timeText = formatTime(routeInfo.totalTimeSeconds);

        // Инфлейтим XML layout
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_mission_confirm, null);

        // Устанавливаем значения в TextView
        ((TextView) dialogView.findViewById(R.id.mission_name)).setText(missionName);
        ((TextView) dialogView.findViewById(R.id.distance)).setText(distanceText);
        ((TextView) dialogView.findViewById(R.id.time)).setText(timeText);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();

        // Устанавливаем обработчики для кнопок OK и Cancel
        dialogView.findViewById(R.id.btnOK).setOnClickListener(okView -> {
            new Thread(() -> {
                sendMissionToDrone(missionData);
            }).start();
            dialog.dismiss();
            getParentFragmentManager().popBackStack();
        });

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(cancelView -> {
            dialog.dismiss();
            getParentFragmentManager().popBackStack();
        });

        dialog.setOnDismissListener(dialogInterface -> {
            getParentFragmentManager().popBackStack();
        });

        dialog.show();
    }


    /**
     * Отправляет миссию на дрон
     */
    private void sendMissionToDrone(MainActivity.PointData missionData) {
        if (copterIp.equals("000.000.000.000")) {
            systemCommandsUart.CMD_NAV_CLEAR_WP();

            int blockSize = 79;
            byte[] originalData = missionData.getData();
            byte[] modifiedData = originalData;
            int totalBlocks = modifiedData.length / blockSize;
            if (modifiedData.length % blockSize != 0) totalBlocks++;

            for (int i = 0; i < totalBlocks; i++) {
                try {
                    Thread.sleep(250);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                int start = i * blockSize;
                int end = Math.min(start + blockSize, modifiedData.length);
                byte[] data = Arrays.copyOfRange(modifiedData, start, end);
                short blockNumber = (short) i;
                systemCommandsUart.CMD_NAV_WRITE_POINT((short) 1, blockNumber, data);
                if (i == 0) {
                    double targetLat = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).getDouble();
                    double targetLon = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).getDouble(8);
                    float targetAlt = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).getFloat(16);
                    systemCommandsUart.CMD_SET_DAFAULT_COORD(targetLat, targetLon);
                }
            }

            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                systemCommandsUart.CMD_NAV_GET_WP_COUNT();
            });
        } else {
            systemCommands.CMD_NAV_CLEAR_WP(copterIp, copterPortOut);
            int blockSize = 79;
            byte[] originalData = missionData.getData();
            byte[] modifiedData = originalData;
            int totalBlocks = modifiedData.length / blockSize;
            if (modifiedData.length % blockSize != 0) totalBlocks++;

            for (int i = 0; i < totalBlocks; i++) {
                try {
                    Thread.sleep(250);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                int start = i * blockSize;
                int end = Math.min(start + blockSize, modifiedData.length);
                byte[] data = Arrays.copyOfRange(modifiedData, start, end);
                short blockNumber = (short) i;
                systemCommands.CMD_NAV_WRITE_POINT(copterIp, copterPortOut, (short) 1, blockNumber, data);
                if (i == 0) {
                    double targetLat = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).getDouble();
                    double targetLon = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).getDouble(8);
                    float targetAlt = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).getFloat(16);
                    systemCommands.CMD_SET_DAFAULT_COORD(copterIp, copterPortOut, targetLat, targetLon);
                }
            }

            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                systemCommands.CMD_NAV_GET_WP_COUNT(copterIp, copterPortOut);
            });
        }
    }

    /**
     * Рассчитывает информацию о маршруте: общую длину и время полета
     */
    private RouteInfo calculateRouteInfo(byte[] data) {
        if (data == null || data.length == 0) {
            return new RouteInfo(0, 0);
        }

        final int BLOCK_SIZE = 79;
        if (data.length % BLOCK_SIZE != 0) {
            return new RouteInfo(0, 0);
        }

        int pointsCount = data.length / BLOCK_SIZE;
        List<MissionPoint> points = new ArrayList<>();

        ByteBuffer buffer = ByteBuffer.wrap(data);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        for (int i = 0; i < pointsCount; i++) {
            double targetLat = buffer.getDouble();
            double targetLon = buffer.getDouble();
            buffer.getFloat(); // targetAlt - пропускаем для расчета
            buffer.getFloat(); // targetRadius - пропускаем
            int loiterTime = buffer.getInt();
            float maxHorizSpeed = buffer.getFloat();
            float maxVertSpeed = buffer.getFloat();
            buffer.getDouble(); // poiLat - пропускаем
            buffer.getDouble(); // poiLon - пропускаем
            buffer.getFloat(); // poiHeading - пропускаем
            buffer.getFloat(); // poiAltitude - пропускаем
            buffer.getInt(); // flags - пропускаем
            buffer.get(); // photo - пропускаем
            buffer.get(); // panoSectorsCount - пропускаем
            buffer.getFloat(); // panoDeltaAngle - пропускаем
            buffer.getFloat(); // poiPitch - пропускаем
            buffer.getFloat(); // poiRoll - пропускаем
            buffer.get(); // type - пропускаем

            MissionPoint point = new MissionPoint(targetLat, targetLon, maxHorizSpeed, maxVertSpeed, loiterTime);
            points.add(point);
        }

        double totalDistance = 0;
        int totalTimeSeconds = 0;

        for (int i = 0; i < points.size(); i++) {
            MissionPoint point = points.get(i);
            totalTimeSeconds += point.loiterTime / 1000;

            if (i > 0) {
                MissionPoint prev = points.get(i - 1);
                double distance = calculateDistance(
                        prev.targetLat, prev.targetLon,
                        point.targetLat, point.targetLon
                );
                totalDistance += distance;

                if (point.maxHorizSpeed > 0) {
                    double flightTimeSeconds = distance / point.maxHorizSpeed;
                    totalTimeSeconds += flightTimeSeconds;
                }
            }
        }

        return new RouteInfo(totalDistance, totalTimeSeconds);
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000;
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private String formatDistance(double distanceMeters) {
        if (distanceMeters >= 1000) {
            return String.format(Locale.US, "%.2f км", distanceMeters / 1000);
        } else {
            return String.format(Locale.US, "%.0f м", distanceMeters);
        }
    }

    private String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        if (seconds > 0) {
            return String.format(Locale.US, "%d мин %d сек", minutes, seconds);
        } else {
            return String.format(Locale.US, "%d мин", minutes);
        }
    }

    private static class RouteInfo {
        double totalDistance;
        int totalTimeSeconds;
        RouteInfo(double totalDistance, int totalTimeSeconds) {
            this.totalDistance = totalDistance;
            this.totalTimeSeconds = totalTimeSeconds;
        }
    }

    private static class MissionPoint {
        double targetLat;
        double targetLon;
        float maxHorizSpeed;
        float maxVertSpeed;
        int loiterTime;
        MissionPoint(double targetLat, double targetLon, float maxHorizSpeed, float maxVertSpeed, int loiterTime) {
            this.targetLat = targetLat;
            this.targetLon = targetLon;
            this.maxHorizSpeed = maxHorizSpeed;
            this.maxVertSpeed = maxVertSpeed;
            this.loiterTime = loiterTime;
        }
    }
}