package Persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import Domain.*;

public class DataManagerTest {

    @Test
    void testSaveAll() throws IOException {
        File folder = Files.createTempDirectory("data-manager-test-").toFile();
        try {
            RestaurantRepository restaurants = mock(RestaurantRepository.class);
            MenuRepository menu = mock(MenuRepository.class);
            UserRepository users = mock(UserRepository.class);
            OrderRepository orders = mock(OrderRepository.class);
            DriverRepository drivers = mock(DriverRepository.class);
            Restaurant restaurant = new Restaurant(1, "Trio", true, 2.0, 3.0);
            when(restaurants.findAll()).thenReturn(Arrays.asList(restaurant));
            when(menu.findByRestaurantId(1)).thenReturn(new ArrayList<MenuItem>());
            when(users.findAll()).thenReturn(new ArrayList<User>());
            when(orders.findAll()).thenReturn(new ArrayList<Order>());
            when(drivers.findAll()).thenReturn(new ArrayList<Driver>());
            DataManager manager = new DataManager(restaurants, menu, users, orders, drivers, folder);
            manager.saveAll();
            assertTrue(new File(folder, "restaurants.txt").exists());
            assertTrue(new File(folder, "menu.txt").exists());
            assertTrue(new File(folder, "users.txt").exists());
            assertTrue(new File(folder, "orders.txt").exists());
            assertTrue(new File(folder, "drivers.txt").exists());
            String content = new String(Files.readAllBytes(new File(folder, "restaurants.txt").toPath()), StandardCharsets.UTF_8);
            assertTrue(content.contains("Trio"));
            verify(restaurants, times(2)).findAll();
            verify(menu).findByRestaurantId(1);
            verify(users).findAll();
            verify(orders).findAll();
            verify(drivers).findAll();
        } finally {
            File[] files = folder.listFiles();
            if (files != null) for (File file : files) Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(folder.toPath());
        }
    }

    @Test
    void testLoadAll() throws IOException {
        File folder = Files.createTempDirectory("data-manager-test-").toFile();
        try {
            RestaurantRepository restaurants = mock(RestaurantRepository.class);
            MenuRepository menu = mock(MenuRepository.class);
            UserRepository users = mock(UserRepository.class);
            OrderRepository orders = mock(OrderRepository.class);
            DriverRepository drivers = mock(DriverRepository.class);
            Files.write(new File(folder, "restaurants.txt").toPath(), Arrays.asList("1\tTrio\ttrue\t2.0\t3.0"), StandardCharsets.UTF_8);
            Files.write(new File(folder, "menu.txt").toPath(), Arrays.asList("1\t1\tPizza\t25.0\ttrue"), StandardCharsets.UTF_8);
            Files.write(new File(folder, "users.txt").toPath(), Arrays.asList("isra\t1234\tCUSTOMER"), StandardCharsets.UTF_8);
            Files.write(new File(folder, "drivers.txt").toPath(), Arrays.asList("1\tAhmad\tCar\tAVAILABLE\t2.0\t3.0"), StandardCharsets.UTF_8);
            DataManager manager = new DataManager(restaurants, menu, users, orders, drivers, folder);
            manager.loadAll();
            verify(restaurants).add(any(Restaurant.class));
            verify(menu).add(any(MenuItem.class));
            verify(users).addUser(any(User.class));
            verify(drivers).add(any(Driver.class));
            verify(orders, never()).add(any(Order.class));
        } finally {
            File[] files = folder.listFiles();
            if (files != null) for (File file : files) Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(folder.toPath());
        }
    }

    @Test
    void testLoadInvalidRestaurant() throws IOException {
        File folder = Files.createTempDirectory("data-manager-test-").toFile();
        try {
            RestaurantRepository restaurants = mock(RestaurantRepository.class);
            MenuRepository menu = mock(MenuRepository.class);
            UserRepository users = mock(UserRepository.class);
            OrderRepository orders = mock(OrderRepository.class);
            DriverRepository drivers = mock(DriverRepository.class);
            Files.write(new File(folder, "restaurants.txt").toPath(), Arrays.asList("invalid restaurant data"), StandardCharsets.UTF_8);
            DataManager manager = new DataManager(restaurants, menu, users, orders, drivers, folder);
            assertThrows(IOException.class, () -> manager.loadAll());
            verify(restaurants, never()).add(any(Restaurant.class));
        } finally {
            File[] files = folder.listFiles();
            if (files != null) for (File file : files) Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(folder.toPath());
        }
    }

    @Test
    void testSaveAndLoadOrders() throws IOException {
        File folder = Files.createTempDirectory("data-manager-test-").toFile();
        try {
            RestaurantRepository restaurants = new RestaurantRepository();
            MenuRepository menu = new MenuRepository();
            UserRepository users = mock(UserRepository.class);
            OrderRepository orders = new OrderRepository();
            DriverRepository drivers = new DriverRepository();
            Restaurant restaurant = new Restaurant(1, "Trio", true, 2.0, 3.0);
            MenuItem pizza = new MenuItem(1, 1, "Pizza", 25.0, true); 
            restaurants.add(restaurant);
            menu.add(pizza);
            ArrayList<OrderItem> items = new ArrayList<OrderItem>();
            items.add(new OrderItem(pizza, 2));
            Order order = new Order(1, "Isra", restaurant, items, 5.0);
            order.setDeliveryAddress("Nablus");
            order.setStatus(OrderStatus.CONFIRMED);
            orders.add(order);
            DataManager manager = new DataManager(restaurants, menu, users, orders, drivers, folder);
            manager.saveAll();
            RestaurantRepository loadedRestaurants = new RestaurantRepository();
            MenuRepository loadedMenu = new MenuRepository();
            OrderRepository loadedOrders = new OrderRepository();
            DataManager loadedManager = new DataManager(loadedRestaurants, loadedMenu, mock(UserRepository.class), loadedOrders, new DriverRepository(), folder);
            loadedManager.loadAll();
            Order loaded = loadedOrders.findById(1);
            assertNotNull(loaded);
            assertEquals("Isra", loaded.getCustomerName());
            assertEquals("Nablus", loaded.getDeliveryAddress());
            assertEquals(OrderStatus.CONFIRMED, loaded.getStatus());
            assertEquals(5.0, loaded.getDeliveryDistanceKm(), 0.001);
            assertEquals(1, loaded.getRestaurant().getId());
            assertEquals(1, loaded.getOrderItems().size());
            assertEquals(2, loaded.getOrderItems().get(0).getQuantity());
            assertEquals("Pizza", loaded.getOrderItems().get(0).getItem().getName());
        } finally {
            File[] files = folder.listFiles();
            if (files != null) for (File file : files) Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(folder.toPath());
        }
    }

    @Test
    void testLoadUnavailableOrderItem() throws IOException {
        File folder = Files.createTempDirectory("data-manager-test-").toFile();
        try {
            RestaurantRepository restaurants = new RestaurantRepository();
            MenuRepository menu = new MenuRepository();
            OrderRepository orders = new OrderRepository();
            Restaurant restaurant = new Restaurant(1, "Trio", true, 2.0, 3.0);
            MenuItem pizza = new MenuItem(1, 1, "Pizza", 25.0, false);
            restaurants.add(restaurant);
            menu.add(pizza);
            Files.write(new File(folder, "orders.txt").toPath(), Arrays.asList("1\tIsra\t1\t5.0\tNablus\tDELIVERED\t1:2"), StandardCharsets.UTF_8);
            DataManager manager = new DataManager(restaurants, menu, mock(UserRepository.class), orders, new DriverRepository(), folder);
            manager.loadAll();
            Order loaded = orders.findById(1);
            assertNotNull(loaded);
            assertEquals(OrderStatus.DELIVERED, loaded.getStatus());
            assertEquals(2, loaded.getItemCount());
            assertSame(pizza, loaded.getOrderItems().get(0).getItem());
            assertFalse(pizza.isAvailable());
        } finally {
            File[] files = folder.listFiles();
            if (files != null) for (File file : files) Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(folder.toPath());
        }
    }

    @Test
    void testSaveAndLoadDriverTypes() throws IOException {
        File folder = Files.createTempDirectory("data-manager-test-").toFile();
        try {
            RestaurantRepository restaurants = new RestaurantRepository();
            MenuRepository menu = new MenuRepository();
            UserRepository users = mock(UserRepository.class);
            OrderRepository orders = new OrderRepository();
            DriverRepository drivers = new DriverRepository();
            BicycleDriver bicycle = new BicycleDriver(1, "Ahmad");
            MotorcycleDriver motorcycle = new MotorcycleDriver(2, "Omar");
            CarDriver car = new CarDriver(3, "Ali");
            ElectricVehicleDriver electric = new ElectricVehicleDriver(4, "Sara", 80.0);
            bicycle.setLocation(1.0, 2.0);
            motorcycle.setLocation(3.0, 4.0);
            car.setLocation(5.0, 6.0);
            electric.setLocation(7.0, 8.0);
            car.markBusy();
            drivers.add(bicycle);
            drivers.add(motorcycle);
            drivers.add(car);
            drivers.add(electric);
            DataManager manager = new DataManager(restaurants, menu, users, orders, drivers, folder);
            manager.saveAll();
            DriverRepository loadedDrivers = new DriverRepository();
            DataManager loadedManager = new DataManager(new RestaurantRepository(), new MenuRepository(), mock(UserRepository.class), new OrderRepository(), loadedDrivers, folder);
            loadedManager.loadAll();
            assertEquals(4, loadedDrivers.findAll().size());
            assertInstanceOf(BicycleDriver.class, loadedDrivers.findById(1));
            assertInstanceOf(MotorcycleDriver.class, loadedDrivers.findById(2));
            assertInstanceOf(CarDriver.class, loadedDrivers.findById(3));
            assertInstanceOf(ElectricVehicleDriver.class, loadedDrivers.findById(4));
            assertEquals(5.0, loadedDrivers.findById(3).getLocationX(), 0.001);
            assertEquals(6.0, loadedDrivers.findById(3).getLocationY(), 0.001);
            assertFalse(loadedDrivers.findById(3).isAvailable());
            assertTrue(loadedDrivers.findById(1).isAvailable());
            assertEquals(80.0, loadedDrivers.findById(4).getMaxDistanceKm(), 0.001);
        } finally {
            File[] files = folder.listFiles();
            if (files != null) for (File file : files) Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(folder.toPath());
        }
    }

    @Test
    void testSaveAndLoadUserEmail() throws IOException {
        File folder = Files.createTempDirectory("data-manager-test-").toFile();
        try {
            UserRepository users = new UserRepository();
            users.addUser(new User("isra", "1234", Role.CUSTOMER, "isra@example.com"));
            DataManager manager = new DataManager(new RestaurantRepository(), new MenuRepository(),
                    users, new OrderRepository(), new DriverRepository(), folder);
            manager.saveAll();

            UserRepository loadedUsers = new UserRepository();
            DataManager loadedManager = new DataManager(new RestaurantRepository(), new MenuRepository(),
                    loadedUsers, new OrderRepository(), new DriverRepository(), folder);
            loadedManager.loadAll();

            assertEquals("isra@example.com", loadedUsers.findByUsername("isra").getEmail());
        } finally {
            File[] files = folder.listFiles();
            if (files != null) for (File file : files) Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(folder.toPath());
        }
    }

    @Test
    void testLoadOldUserWithoutEmail() throws IOException {
        File folder = Files.createTempDirectory("data-manager-test-").toFile();
        try {
            Files.write(new File(folder, "users.txt").toPath(),
                    Arrays.asList("isra\t1234\tCUSTOMER"), StandardCharsets.UTF_8);
            UserRepository users = new UserRepository();
            DataManager manager = new DataManager(new RestaurantRepository(), new MenuRepository(),
                    users, new OrderRepository(), new DriverRepository(), folder);
            manager.loadAll();

            assertEquals("", users.findByUsername("isra").getEmail());
        } finally {
            File[] files = folder.listFiles();
            if (files != null) for (File file : files) Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(folder.toPath());
        }
    }
}
