package Domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import Domain.BicycleDriver;
import Domain.CarDriver;
import Domain.Driver;
import Domain.DriverStatus;
import Domain.ElectricVehicleDriver;
import Domain.MotorcycleDriver;

class DriverTest {

    @Test
    void newDriverIsAvailable() {
        Driver driver = new BicycleDriver(1, "Ali");

        assertTrue(driver.isAvailable());
        assertEquals(DriverStatus.AVAILABLE, driver.getStatus());
    }

    @Test
    void blankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CarDriver(1, "  "));
    }

    @Test
    void markBusyChangesStatus() {
        Driver driver = new MotorcycleDriver(1, "Sara");

        driver.markBusy();

        assertEquals(DriverStatus.BUSY, driver.getStatus());
    }

    @Test
    void markBusyTwiceIsRejected() {
        Driver driver = new MotorcycleDriver(1, "Sara");
        driver.markBusy();

        assertThrows(IllegalStateException.class, driver::markBusy);
    }

    @Test
    void markAvailableRestoresStatus() {
        Driver driver = new CarDriver(1, "Omar");
        driver.markBusy();

        driver.markAvailable();

        assertTrue(driver.isAvailable());
    }

    @Test
    void bicycleHasLimitedDistance() {
        Driver driver = new BicycleDriver(1, "Ali");

        assertTrue(driver.canDeliver(5, 2));
        assertFalse(driver.canDeliver(5.1, 2));
    }

    @Test
    void motorcycleSupportsMediumDistance() {
        Driver driver = new MotorcycleDriver(1, "Sara");

        assertTrue(driver.canDeliver(15, 2));
        assertFalse(driver.canDeliver(15.1, 2));
    }

    @Test
    void carSupportsLargerOrdersThanBicycle() {
        Driver car = new CarDriver(1, "Omar");
        Driver bicycle = new BicycleDriver(2, "Ali");

        assertTrue(car.canDeliver(40, 20));
        assertFalse(bicycle.canDeliver(3, 20));
    }

    @Test
    void electricVehicleIsLimitedByBatteryRange() {
        Driver driver = new ElectricVehicleDriver(1, "Lina", 12);

        assertTrue(driver.canDeliver(12, 2));
        assertFalse(driver.canDeliver(12.1, 2));
    }

    @Test
    void electricVehicleRequiresPositiveBatteryRange() {
        assertThrows(IllegalArgumentException.class, () -> new ElectricVehicleDriver(1, "Lina", 0));
    }

    @Test
    void invalidDistanceOrItemCountIsRejected() {
        Driver driver = new CarDriver(1, "Omar");

        assertFalse(driver.canDeliver(0, 1));
        assertFalse(driver.canDeliver(-3, 1));
        assertFalse(driver.canDeliver(5, 0));
    }
}
