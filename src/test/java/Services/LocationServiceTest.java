package Services;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LocationServiceTest {

    @Test
    void testDistanceBetweenSameLocation() {
        assertEquals(0.0, LocationService.distanceKm(32.22, 35.26, 32.22, 35.26), 0.0001);
    }

    @Test
    void testDistanceBetweenTwoLocations() {
        assertEquals(111.19, LocationService.distanceKm(32.0, 35.0, 33.0, 35.0), 0.1);
    }

    @Test
    void testValidLocation() {
        assertTrue(LocationService.valid(32.22, 35.26));
    }

    @Test
    void testInvalidLocation() {
        assertFalse(LocationService.valid(91.0, 35.0));
        assertFalse(LocationService.valid(0.0, 0.0));
    }

    @Test
    void testInvalidDistanceLocation() {
        assertThrows(IllegalArgumentException.class, () -> LocationService.distanceKm(0.0, 0.0, 32.22, 35.26));
    }

    @Test
    void testDeliveryFee() {
        assertEquals(4.5, LocationService.fee(5.0), 0.0001);
    }

    @Test
    void testNegativeDeliveryDistance() {
        assertThrows(IllegalArgumentException.class, () -> LocationService.fee(-1.0));
    }
}
