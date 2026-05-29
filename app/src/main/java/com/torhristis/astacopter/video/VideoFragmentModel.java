package com.torhristis.astacopter.video;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class VideoFragmentModel extends AndroidViewModel {

    private static final String PREFS_NAME = "CameraPrefs";
    private static final String KEY_CAM1_URL = "cam1_url";
    private static final String KEY_CAM2_URL = "cam2_url";
    private static final String KEY_CAM3_URL = "cam3_url";
    private static final String KEY_CAM1_RES = "cam1_resolution";
    private static final String KEY_CAM2_RES = "cam2_resolution";
    private static final String KEY_CAM3_RES = "cam3_resolution";
    private static final String KEY_CURRENT_CAM = "current_camera";
    private static final String KEY_ZOOM_LEVEL = "zoom_level";
    private static final String KEY_USE_TCP = "use_tcp";
    private static final String KEY_NETWORK_CACHE = "network_cache";

    private final SharedPreferences prefs;

    // Данные о текущей камере
    private final MutableLiveData<Integer> currentCamera = new MutableLiveData<>();
    private final MutableLiveData<String> cameraUrl = new MutableLiveData<>();

    // URL для всех трех камер
    private final MutableLiveData<String> camera1Url = new MutableLiveData<>();
    private final MutableLiveData<String> camera2Url = new MutableLiveData<>();
    private final MutableLiveData<String> camera3Url = new MutableLiveData<>();

    // Разрешения для камер
    private final MutableLiveData<int[]> camera1Resolution = new MutableLiveData<>();
    private final MutableLiveData<int[]> camera2Resolution = new MutableLiveData<>();
    private final MutableLiveData<int[]> camera3Resolution = new MutableLiveData<>();

    // Состояние зума
    private final MutableLiveData<Float> zoomLevel = new MutableLiveData<>();

    // Состояние воспроизведения
    private final MutableLiveData<Boolean> isPlaying = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isBuffering = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);

    // Настройки сети
    private final MutableLiveData<Boolean> useTcp = new MutableLiveData<>();
    private final MutableLiveData<Integer> networkCache = new MutableLiveData<>();

    // Массив разрешений
    public static final int[][] RESOLUTIONS = {
            {640, 480},
            {640, 512},
            {712, 640},
            {800, 600},
            {1024, 768},
            {1280, 720},
            {1920, 1080}
    };

    public VideoFragmentModel(@NonNull Application application) {
        super(application);
        prefs = application.getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE);
        loadSettings();
    }

    private void loadSettings() {
        // Загружаем URL камер
        camera1Url.setValue(prefs.getString(KEY_CAM1_URL, "rtsp://192.168.4.25:8554/main.264"));
        camera2Url.setValue(prefs.getString(KEY_CAM2_URL, "rtsp://192.168.4.25:8554/cam2.264"));
        camera3Url.setValue(prefs.getString(KEY_CAM3_URL, "rtsp://192.168.4.25:8554/cam3.264"));

        // Загружаем разрешения
        loadResolution(KEY_CAM1_RES, camera1Resolution);
        loadResolution(KEY_CAM2_RES, camera2Resolution);
        loadResolution(KEY_CAM3_RES, camera3Resolution);

        // Загружаем текущую камеру
        currentCamera.setValue(prefs.getInt(KEY_CURRENT_CAM, 1));
        updateCurrentUrl();

        // Загружаем зум
        zoomLevel.setValue(prefs.getFloat(KEY_ZOOM_LEVEL, 1.0f));

        // Загружаем сетевые настройки
        useTcp.setValue(prefs.getBoolean(KEY_USE_TCP, true));
        networkCache.setValue(prefs.getInt(KEY_NETWORK_CACHE, 300));
    }

    private void loadResolution(String key, MutableLiveData<int[]> resolution) {
        String resStr = prefs.getString(key, "640x480");
        if (resStr != null && resStr.contains("x")) {
            String[] parts = resStr.split("x");
            if (parts.length == 2) {
                try {
                    int width = Integer.parseInt(parts[0]);
                    int height = Integer.parseInt(parts[1]);
                    resolution.setValue(new int[]{width, height});
                    return;
                } catch (NumberFormatException ignored) {}
            }
        }
        resolution.setValue(new int[]{640, 480});
    }

    public void saveSettings() {
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString(KEY_CAM1_URL, camera1Url.getValue());
        editor.putString(KEY_CAM2_URL, camera2Url.getValue());
        editor.putString(KEY_CAM3_URL, camera3Url.getValue());

        saveResolution(editor, KEY_CAM1_RES, camera1Resolution.getValue());
        saveResolution(editor, KEY_CAM2_RES, camera2Resolution.getValue());
        saveResolution(editor, KEY_CAM3_RES, camera3Resolution.getValue());

        Integer cam = currentCamera.getValue();
        if (cam != null) editor.putInt(KEY_CURRENT_CAM, cam);

        Float zoom = zoomLevel.getValue();
        if (zoom != null) editor.putFloat(KEY_ZOOM_LEVEL, zoom);

        Boolean tcp = useTcp.getValue();
        if (tcp != null) editor.putBoolean(KEY_USE_TCP, tcp);

        Integer cache = networkCache.getValue();
        if (cache != null) editor.putInt(KEY_NETWORK_CACHE, cache);

        editor.apply();
    }

    private void saveResolution(SharedPreferences.Editor editor, String key, int[] resolution) {
        if (resolution != null && resolution.length == 2) {
            editor.putString(key, resolution[0] + "x" + resolution[1]);
        }
    }

    // ===== Текущая камера =====
    public LiveData<Integer> getCurrentCamera() { return currentCamera; }

    public void setCurrentCamera(int cameraNumber) {
        if (cameraNumber >= 1 && cameraNumber <= 3) {
            currentCamera.setValue(cameraNumber);
            updateCurrentUrl();
            saveSettings();
        }
    }

    private void updateCurrentUrl() {
        Integer cam = currentCamera.getValue();
        if (cam == null) return;
        switch (cam) {
            case 1: cameraUrl.setValue(camera1Url.getValue()); break;
            case 2: cameraUrl.setValue(camera2Url.getValue()); break;
            case 3: cameraUrl.setValue(camera3Url.getValue()); break;
        }
    }

    // ===== URL камер =====
    public LiveData<String> getCameraUrl() { return cameraUrl; }
    public LiveData<String> getCamera1Url() { return camera1Url; }
    public LiveData<String> getCamera2Url() { return camera2Url; }
    public LiveData<String> getCamera3Url() { return camera3Url; }

    public void setCameraUrl(int cameraNumber, String url) {
        if (url == null || url.trim().isEmpty()) return;

        switch (cameraNumber) {
            case 1: camera1Url.setValue(url.trim()); break;
            case 2: camera2Url.setValue(url.trim()); break;
            case 3: camera3Url.setValue(url.trim()); break;
        }
        updateCurrentUrl();
        saveSettings();
    }

    // ===== Разрешения =====
    public LiveData<int[]> getCamera1Resolution() { return camera1Resolution; }
    public LiveData<int[]> getCamera2Resolution() { return camera2Resolution; }
    public LiveData<int[]> getCamera3Resolution() { return camera3Resolution; }

    public void setCameraResolution(int cameraNumber, int width, int height) {
        switch (cameraNumber) {
            case 1: camera1Resolution.setValue(new int[]{width, height}); break;
            case 2: camera2Resolution.setValue(new int[]{width, height}); break;
            case 3: camera3Resolution.setValue(new int[]{width, height}); break;
        }
        saveSettings();
    }

    public int[] getCurrentResolution() {
        Integer cam = currentCamera.getValue();
        if (cam == null) return new int[]{640, 480};
        int[] res = null;
        switch (cam) {
            case 1: res = camera1Resolution.getValue(); break;
            case 2: res = camera2Resolution.getValue(); break;
            case 3: res = camera3Resolution.getValue(); break;
        }
        return (res != null && res.length == 2) ? res : new int[]{640, 480};
    }

    public int[] getResolutionForCamera(int cameraNumber) {
        int[] res = null;
        switch (cameraNumber) {
            case 1: res = camera1Resolution.getValue(); break;
            case 2: res = camera2Resolution.getValue(); break;
            case 3: res = camera3Resolution.getValue(); break;
        }
        return (res != null && res.length == 2) ? res : new int[]{640, 480};
    }

    public String getUrlForCamera(int cameraNumber) {
        switch (cameraNumber) {
            case 1: return camera1Url.getValue();
            case 2: return camera2Url.getValue();
            case 3: return camera3Url.getValue();
            default: return camera1Url.getValue();
        }
    }

    // ===== Зум =====
    public LiveData<Float> getZoomLevel() { return zoomLevel; }

    public void setZoomLevel(float zoom) {
        zoomLevel.setValue(Math.max(1.0f, Math.min(zoom, 5.0f)));
        saveSettings();
    }

    public void zoomIn() {
        Float z = zoomLevel.getValue();
        if (z != null) setZoomLevel(z + 0.5f);
    }

    public void zoomOut() {
        Float z = zoomLevel.getValue();
        if (z != null) setZoomLevel(z - 0.5f);
    }

    // ===== Состояние воспроизведения =====
    public LiveData<Boolean> getIsPlaying() { return isPlaying; }
    public void setIsPlaying(boolean playing) { isPlaying.setValue(playing); }

    public LiveData<Boolean> getIsBuffering() { return isBuffering; }
    public void setIsBuffering(boolean buffering) { isBuffering.setValue(buffering); }

    public LiveData<String> getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String error) { errorMessage.setValue(error); }
    public void clearError() { errorMessage.setValue(null); }

    // ===== Сетевые настройки =====
    public LiveData<Boolean> getUseTcp() { return useTcp; }
    public void setUseTcp(boolean tcp) { useTcp.setValue(tcp); saveSettings(); }

    public LiveData<Integer> getNetworkCache() { return networkCache; }
    public void setNetworkCache(int cache) { networkCache.setValue(cache); saveSettings(); }
}