package com.example.crisismap.service;

import org.springframework.stereotype.Service;

@Service
public class GeocodingService {
    // stubbed deterministic values for mock locations
    public double[] geocode(String locationText) {
        if(locationText == null) return null;
        if(locationText.toLowerCase().contains("bandra")) return new double[]{19.049, 72.826};
        if(locationText.toLowerCase().contains("indore")) return new double[]{22.7179,75.8336};
        return null;
    }
}
