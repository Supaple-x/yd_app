package com.torhristis.astacopter.wifi;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkSpecifier;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.torhristis.astacopter.R;

import java.util.List;

public class WifiFragment extends Fragment {

    private static final int PERMISSIONS_REQUEST_CODE = 1001;

    private WifiManager wifiManager;
    private List<ScanResult> scanResults;
    private ListView listView;
    private ArrayAdapter<String> adapter;

    private View view;
ImageButton btnClosedFrWifi;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "wifi_passwords";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_wifi, container, false);

        listView = view.findViewById(R.id.listViewWiFi);
        btnClosedFrWifi = view.findViewById(R.id.btnClosedFrWifi);
        // Установка обработчика клика
        btnClosedFrWifi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getParentFragmentManager().beginTransaction()
                        .remove(WifiFragment.this)
                        .commit();
            }
        });
        wifiManager = (WifiManager) requireContext().getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        requireContext().registerReceiver(wifiScanReceiver, new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION));

        if (!hasRequiredPermissions()) {
            requestRequiredPermissions();
        } else {
            startScan();
        }

        return view;
    }

    private boolean hasRequiredPermissions() {
        Context context = requireContext();
        boolean fineLocationGranted = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean changeNetworkStateGranted = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            changeNetworkStateGranted = ActivityCompat.checkSelfPermission(context, Manifest.permission.CHANGE_NETWORK_STATE) == PackageManager.PERMISSION_GRANTED;
        }
        return fineLocationGranted && changeNetworkStateGranted;
    }

    private void requestRequiredPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.CHANGE_NETWORK_STATE
            }, PERMISSIONS_REQUEST_CODE);
        } else {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION
            }, PERMISSIONS_REQUEST_CODE);
        }
    }

    private void startScan() {
        boolean success = wifiManager.startScan();
        if (!success) {
            scanFailure();
        }
    }

    @SuppressLint("MissingPermission")
    private void scanSuccess() {
        scanResults = wifiManager.getScanResults();
        String[] ssids = new String[scanResults.size()];
        for (int i = 0; i < scanResults.size(); i++) {
            ssids[i] = scanResults.get(i).SSID;
        }

        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, ssids);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            ScanResult selectedNetwork = scanResults.get(position);
            String ssid = selectedNetwork.SSID;

            String savedPassword = sharedPreferences.getString(ssid, null);

            if (savedPassword != null) {
                // Пароль есть — подключаемся сразу
                connectToNetwork(ssid, savedPassword);
            } else {
                // Пароля нет — показываем диалог для ввода
                showPasswordInputDialog(ssid);
            }
        });
    }

    private void scanFailure() {
        Toast.makeText(requireContext(), "Не удалось получить список сетей", Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("MissingPermission")
    public void connectToNetwork(String ssid, String password) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (!hasRequiredPermissions()) {
                Toast.makeText(requireContext(), "Нет необходимых разрешений для подключения к Wi-Fi", Toast.LENGTH_SHORT).show();
                requestRequiredPermissions();
                return;
            }
            connectToWifi(ssid, password);
        } else {
            connectPreAndroid10(ssid, password);
        }
    }

    private void connectPreAndroid10(String ssid, String password) {
        WifiManager wifiManager = (WifiManager) requireContext().getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        if (!wifiManager.isWifiEnabled()) {
            wifiManager.setWifiEnabled(true);
        }

        @SuppressLint("MissingPermission") List<WifiConfiguration> configuredNetworks = wifiManager.getConfiguredNetworks();
        int netId = -1;
        if (configuredNetworks != null) {
            for (WifiConfiguration existingConfig : configuredNetworks) {
                if (existingConfig.SSID != null && existingConfig.SSID.equals("\"" + ssid + "\"")) {
                    netId = existingConfig.networkId;
                    break;
                }
            }
        }

        if (netId == -1) {
            WifiConfiguration conf = new WifiConfiguration();
            conf.SSID = "\"" + ssid + "\"";

            if (password == null || password.isEmpty()) {
                conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
            } else {
                conf.preSharedKey = "\"" + password + "\"";
                conf.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
                conf.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
                conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
                conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
                conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
                conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
                conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP104);
                conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
                conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
            }

            netId = wifiManager.addNetwork(conf);
            if (netId == -1) {
                Toast.makeText(requireContext(), "Ошибка добавления сети", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        wifiManager.disconnect();
        wifiManager.enableNetwork(netId, true);
        wifiManager.reconnect();

        Toast.makeText(requireContext(), "Подключение к " + ssid, Toast.LENGTH_SHORT).show();
    }

    private ConnectivityManager.NetworkCallback networkCallback;

    @TargetApi(Build.VERSION_CODES.Q)
    private void connectToWifi(String ssid, String password) {
        Context context = requireContext();

        if (networkCallback != null) {
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            connectivityManager.unregisterNetworkCallback(networkCallback);
            networkCallback = null;
        }

        WifiNetworkSpecifier.Builder builder = new WifiNetworkSpecifier.Builder()
                .setSsid(ssid.trim());

        if (password != null && !password.isEmpty()) {
            builder.setWpa2Passphrase(password);
        }

        WifiNetworkSpecifier wifiNetworkSpecifier = builder.build();

        NetworkRequest networkRequest = new NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .setNetworkSpecifier(wifiNetworkSpecifier)
                .build();

        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                connectivityManager.bindProcessToNetwork(network);
                Toast.makeText(context, "Подключено к " + ssid, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onUnavailable() {
                Toast.makeText(context, "Не удалось подключиться к " + ssid, Toast.LENGTH_SHORT).show();
            }
        };

        connectivityManager.requestNetwork(networkRequest, networkCallback);
    }

    private void showPasswordInputDialog(String ssid) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        builder.setTitle("Введите пароль для сети " + ssid);

        final EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint("Пароль");

        FrameLayout container = new FrameLayout(requireContext());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = getResources().getDimensionPixelSize(R.dimen.dialog_margin);
        params.leftMargin = margin;
        params.rightMargin = margin;
        input.setLayoutParams(params);
        container.addView(input);

        builder.setView(container);

        builder.setPositiveButton("Подключиться", (dialog, which) -> {
            String password = input.getText().toString().trim();
            if (!password.isEmpty()) {
                sharedPreferences.edit().putString(ssid, password).apply();
                connectToNetwork(ssid, password);
            } else {
                Toast.makeText(requireContext(), "Пароль не может быть пустым", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());

        android.app.AlertDialog dialog = builder.create();
        dialog.show();
    }

    private final android.content.BroadcastReceiver wifiScanReceiver = new android.content.BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean success = intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false);
            if (success) {
                scanSuccess();
            } else {
                scanFailure();
            }
        }
    };

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        requireContext().unregisterReceiver(wifiScanReceiver);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                startScan();
            } else {
                Toast.makeText(requireContext(), "Необходимо предоставить все разрешения для работы с Wi-Fi", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
