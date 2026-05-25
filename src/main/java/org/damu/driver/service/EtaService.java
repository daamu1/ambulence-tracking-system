package org.damu.driver.service;

import org.springframework.stereotype.Service;

@Service
public class EtaService {

    public int estimateSeconds(double fromLat, double fromLng, double toLat, double toLng) {
        double latDiffKm = Math.abs(fromLat - toLat) * 111.0;
        double lngDiffKm = Math.abs(fromLng - toLng) * 111.0;
        double roughKm = Math.sqrt((latDiffKm * latDiffKm) + (lngDiffKm * lngDiffKm));
        double avgCitySpeedKmPerHour = 28.0;
        return (int) Math.max(120, (roughKm / avgCitySpeedKmPerHour) * 3600);
    }
}

