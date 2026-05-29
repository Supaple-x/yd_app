package com.torhristis.astacopter.control;

import static java.util.concurrent.Executors.newSingleThreadExecutor;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.torhristis.astacopter.R;
import com.torhristis.astacopter.SystemCommands;
import com.torhristis.astacopter.SystemCommandsUart;
import com.torhristis.astacopter.mission.MissionPointsViewModel;
import com.torhristis.astacopter.SettingsViewModel;

public class ManualControlFragment extends Fragment {

    View view;
ImageButton btnClosManualFragment,
        btnLeftRotationManualFragment, btnRightRotationManualFragment,
        btnForwardManualFragment, btnBackwardManualFragment,
        btnMoveLeftManualFragment, btnMoveRightManualFragment,
        btnRiseManualFragment, btnReductionManualFragment,
        btnSettingManualFragment;
    SystemCommands systemCommands;
    MissionPointsViewModel missionPointsViewModel;
    SystemCommandsUart systemCommandsUart;
    SettingsViewModel settingsViewModel;
    private String copterIp;
    private int copterPortOut; // Порт для отправки команд

    @SuppressLint("SuspiciousIndentation")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_manual_control, container, false);

        systemCommands = new SystemCommands();
        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);
        UsbSerialPort serialPort = missionPointsViewModel.getSerialPort(); // замените Object на ваш тип serialPort
        if (serialPort == null) {
            Log.e("MissionCreateFragment", "serialPort не установлен в ViewModel");
            // Можно показать ошибку или попытаться получить serialPort другим способом
        } else {
            systemCommandsUart = new SystemCommandsUart(serialPort);
        }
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

        btnClosManualFragment = view.findViewById(R.id.btnClosManualFragment);
        btnLeftRotationManualFragment = view.findViewById(R.id.btnLeftRotationManualFragment);
        btnRightRotationManualFragment = view.findViewById(R.id.btnRightRotationManualFragment);
        btnForwardManualFragment = view.findViewById(R.id.btnForwardManualFragment);
        btnBackwardManualFragment = view.findViewById(R.id.btnBackwardManualFragment);
        btnMoveLeftManualFragment = view.findViewById(R.id.btnMoveLeftManualFragment);
        btnMoveRightManualFragment = view.findViewById(R.id.btnMoveRightManualFragment);
        btnRiseManualFragment = view.findViewById(R.id.btnRiseManualFragment);
        btnReductionManualFragment = view.findViewById(R.id.btnReductionManualFragment);
        btnSettingManualFragment = view.findViewById(R.id.btnSettingManualFragment);



        btnClosManualFragment.setOnClickListener(v ->{
            FragmentManager fragmentManager = getParentFragmentManager();
            fragmentManager.popBackStack(); // Close current fragment and return to the previous one

        } );
        btnLeftRotationManualFragment.setOnClickListener(v ->{
            newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_NAV_SET_MOVE(0,0,5,1000);
                }else
                systemCommands.CMD_NAV_SET_MOVE(copterIp, copterPortOut,0,0,5,1000);
            } );
        } );
        btnRightRotationManualFragment.setOnClickListener(v ->{
            newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                systemCommandsUart.CMD_NAV_SET_MOVE(0,0,-5,1000);
            }else
                systemCommands.CMD_NAV_SET_MOVE(copterIp, copterPortOut,0,0,-5,1000);
            } );
        } );
        btnForwardManualFragment.setOnClickListener(v ->{
            newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_NAV_SET_MOVE(5,0,0,1000);
                }else
                 systemCommands.CMD_NAV_SET_MOVE(copterIp, copterPortOut,5,0,0,1000);
             //   systemCommands.CMD_NAV_SET_MOVE_ABS(copterIp, copterPortOut,5,0,0,1000);
            } );
        } );
        btnBackwardManualFragment.setOnClickListener(v ->{
            newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_NAV_SET_MOVE(-5,0,0,1000);
                }else
                systemCommands.CMD_NAV_SET_MOVE(copterIp, copterPortOut,-5,0,0,1000);
              //   systemCommands.CMD_NAV_SET_MOVE_ABS(copterIp, copterPortOut,-5,0,0,1000);
            } );
        } );
        btnMoveLeftManualFragment.setOnClickListener(v ->{
            newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_NAV_SET_MOVE(0,5,0,1000);
                }else
                systemCommands.CMD_NAV_SET_MOVE(copterIp, copterPortOut,0,5,0,1000);
              //   systemCommands.CMD_NAV_SET_MOVE_ABS(copterIp, copterPortOut,0,5,0,1000);
            } );
        } );
        btnMoveRightManualFragment.setOnClickListener(v ->{
            newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_NAV_SET_MOVE(0,-5,0,1000);
                }else
                systemCommands.CMD_NAV_SET_MOVE(copterIp, copterPortOut,0,-5,0,1000);
             //    systemCommands.CMD_NAV_SET_MOVE_ABS(copterIp, copterPortOut,0,-5,0,1000);
            } );
        } );
        btnRiseManualFragment.setOnClickListener(v ->{
            newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_NAV_SET_MOVE(0,0,5,1000);
                }else
                systemCommands.CMD_NAV_SET_MOVE(copterIp, copterPortOut,0,0,5,1000);
            //     systemCommands.CMD_NAV_SET_MOVE_ABS(copterIp, copterPortOut,0,0,5,1000);
            } );
        } );
        btnReductionManualFragment.setOnClickListener(v ->{
            newSingleThreadExecutor().execute(() -> {
                if(copterIp.equals("000.000.000.000")){
                    systemCommandsUart.CMD_NAV_SET_MOVE(0,0,5,1000);
                }else
                systemCommands.CMD_NAV_SET_MOVE(copterIp, copterPortOut,0,0,5,1000);
              //  systemCommands.CMD_NAV_SET_MOVE_ABS(copterIp, copterPortOut,0,0,5,1000);
            } );
        } );
        btnSettingManualFragment.setOnClickListener(v ->{
            newSingleThreadExecutor().execute(() -> {

            } );
        } );

        return view;
    }
}