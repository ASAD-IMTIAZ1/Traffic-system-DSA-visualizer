package com.example.citytrafficvisualizer;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

class TrafficHashMap {
    private final Map<String, String> locationData = new HashMap<>();

    public void put(String key, String value) {
        locationData.put(key, value);
    }

    public String get(String key) {
        return locationData.getOrDefault(key, "Not Found");
    }


    public Set<String> getAllKeys() {
        return locationData.keySet();
    }

}