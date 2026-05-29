package com.torhristis.astacopter;

import android.util.Log;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class MissionNameManager {
    private static MissionNameManager instance;
    private final Map<String, String> missionNameMapping = new HashMap<>();
    // Ключ: originalName, Значение: currentName

    private MissionNameManager() {
        // Приватный конструктор для Singleton
    }

    public static synchronized MissionNameManager getInstance() {
        if (instance == null) {
            instance = new MissionNameManager();
        }
        return instance;
    }

    public void registerMission(String originalName) {
        missionNameMapping.put(originalName, originalName);
    }

    public void updateMissionName(String originalName, String newName) {
        missionNameMapping.put(originalName, newName);
    }

    public String getCurrentName(String originalName) {
        return missionNameMapping.getOrDefault(originalName, originalName);
    }

    public String findOriginalNameByCurrent(String currentName) {
        for (Map.Entry<String, String> entry : missionNameMapping.entrySet()) {
            if (entry.getValue().equals(currentName)) {
                return entry.getKey();
            }
        }
        return currentName;
    }

    public void removeMission(String name) {
        Iterator<Map.Entry<String, String>> iterator = missionNameMapping.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, String> entry = iterator.next();
            if (entry.getKey().equals(name) || entry.getValue().equals(name)) {
                iterator.remove();
                break;
            }
        }
    }

    public void clear() {
        missionNameMapping.clear();
    }

    public void printAllMappings() {
        for (Map.Entry<String, String> entry : missionNameMapping.entrySet()) {
            Log.d("MissionNameManager", "Original: " + entry.getKey() + " -> Current: " + entry.getValue());
        }
    }
}