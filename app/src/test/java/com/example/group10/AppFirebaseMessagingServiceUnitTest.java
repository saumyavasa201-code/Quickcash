package com.example.group10;

import com.example.group10.notifications.AppFirebaseMessagingService;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for AppFirebaseMessagingService.
 * These tests cover utility logic for distance calculation.
 */
public class AppFirebaseMessagingServiceUnitTest {

    private AppFirebaseMessagingService service;

    @Before
    public void setup() {
        service = new AppFirebaseMessagingService();
    }

    @Test
    public void distanceInKm_sameCoordinatesReturnZero() {
        double lat = 44.6488;
        double lon = -63.5752;

        double result = invokeDistanceInKm(lat, lon, lat, lon);
        assertEquals(0.0, result, 0.001);
    }

    @Test
    public void distanceInKm_halifaxToTorontoReturnsCorrectly() {
        double halifaxLat = 44.6488;
        double halifaxLon = -63.5752;
        double torontoLat = 43.651070;
        double torontoLon = -79.347015;

        double result = invokeDistanceInKm(halifaxLat, halifaxLon, torontoLat, torontoLon);
        assertTrue(result > 1260 && result < 1280);
    }

    // Helper method to access distanceInKm
    private double invokeDistanceInKm(double lat1, double lon1, double lat2, double lon2) {
        return new AppFirebaseMessagingService() {
            public double callDistance() {
                return super.distanceInKm(lat1, lon1, lat2, lon2);
            }
        }.callDistance();
    }
}
