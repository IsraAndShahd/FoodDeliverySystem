package Persistence;

import java.io.*;
import java.util.Scanner;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import Domain.Restaurant;
import Domain.MenuItem;
import Domain.User;
import Domain.Role;
import Domain.Order;
import Domain.OrderItem;
import Domain.OrderStatus;
import Domain.Driver;
import Domain.BicycleDriver;
import Domain.MotorcycleDriver;
import Domain.CarDriver;
import Domain.ElectricVehicleDriver;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DataManager {
    private static final String RESTAURANTS_FILE = "restaurants.txt";
    private static final String MENU_FILE = "menu.txt";

    private final RestaurantRepository restaurants;
    private final MenuRepository menu;
    private final UserRepository users;
    private final OrderRepository orders;
    private final DriverRepository drivers;
    private final File dataFolder;
    
    /**
     * saves the data and manages it
     * @param restaurants gets the restaurents from the repository
     * @param menu gets the menu from the repository
     * @param users gets the users from the repository
     * @param orders gets the order from the repository
     * @param drivers gets the drivers from the repository 
     */
    public DataManager(RestaurantRepository restaurants, MenuRepository menu, UserRepository users,
            OrderRepository orders, DriverRepository drivers) {
        this(restaurants, menu, users, orders, drivers, new File("data"));
    }
    public DataManager(RestaurantRepository restaurants, MenuRepository menu, UserRepository users,
            OrderRepository orders, DriverRepository drivers, File dataFolder) {
        this.restaurants = restaurants;
        this.menu = menu;
        this.users = users;
        this.orders = orders;
        this.drivers = drivers;
        this.dataFolder = dataFolder;
    }
    
    /**
     * loads the previously saved application data from files.
     *
     * @throws IOException if an error occurs while reading the data files
     */
    public void loadAll() throws IOException {
        loadRestaurants();
        loadMenu();
        loadUsers();
        loadOrders();
        loadDrivers();
    }
    /**
     * saves the data 
     * @throws IOException if an error occurs while saving data 
     */
    public void saveAll() throws IOException {
        File folder = dataFolder;
        if (!folder.exists() && !folder.mkdirs()) throw new IOException("Cannot create data folder");
        Map<Integer, List<MenuItem>> menuSnapshot = new LinkedHashMap<Integer, List<MenuItem>>();
        protectExistingData(menuSnapshot);
        saveRestaurants();
        saveMenu(menuSnapshot);
        saveUsers();
        saveOrders();
        saveDrivers();
    }
    /**
     * prevents saved restaurant and menu data from being overwritten
     * by empty repositories.
     *
     * @param menuSnapshot the snapshot of menu data to be preserved
     * @throws IOException if an error occurs while accessing or saving the data files
     */
    private void protectExistingData(Map<Integer, List<MenuItem>> menuSnapshot) throws IOException {
        ArrayList<Restaurant> restaurantSnapshot = new ArrayList<Restaurant>(restaurants.findAll());
        File restaurantFile = new File(dataFolder, RESTAURANTS_FILE);
        File menuFile = new File(dataFolder, MENU_FILE);
        if (restaurantFile.isFile() && restaurantFile.length() > 0
                && restaurantSnapshot.isEmpty()) {
            throw new IOException("Save cancelled: restaurants.txt has data, but no restaurants are loaded. "
                    + "Check that Violet loaded the correct data folder.");
        }
        int menuCount = 0;
        for (Restaurant restaurant : restaurantSnapshot) {
            List<MenuItem> items = menu.findByRestaurantId(restaurant.getId());
            menuSnapshot.put(restaurant.getId(), items);
            menuCount += items.size();
        }
        if (menuFile.isFile() && menuFile.length() > 0 && menuCount == 0) {
            throw new IOException("Save cancelled: menu.txt has data, but no menu items are loaded.");
        }
        // Keep a unique copy of the last saved files before overwriting them.
        backup(restaurantFile);
        backup(menuFile);
    }
    
    /**
     * creates a backup of the application data file.
     *
     * @param file the data file to be backed up
     * @throws IOException if an error occurs while creating the backup
     */

    private void backup(File file) throws IOException {
        if (!file.isFile() || file.length() == 0) return;
        File backups = new File(dataFolder, "backups");
        if (!backups.exists() && !backups.mkdirs()) {
            throw new IOException("Cannot create backup folder");
        }
        File destination = new File(backups, file.getName() + "." + System.currentTimeMillis()
                + "-" + System.nanoTime() + ".bak");
        Files.copy(file.toPath(), destination.toPath(), StandardCopyOption.COPY_ATTRIBUTES);
    }

    /**
     * loads restaurants. 
     * @throws IOException if an error occurs while saving the restaurants
     */
    private void loadRestaurants() throws IOException {
        File file = new File(dataFolder, RESTAURANTS_FILE);
        if (!file.exists()) return;
        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] data = line.split("\t", -1);
                if (data.length != 5) throw new IOException("Invalid restaurant record: " + line);
                try {
                    restaurants.add(new Restaurant(Integer.parseInt(data[0]), data[1],
                            Boolean.parseBoolean(data[2]), Double.parseDouble(data[3]),
                            Double.parseDouble(data[4])));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid restaurant record: " + line, e);
                }
            }
        }
    }
    
    /**
     * loads a menu
     * @throws IOException if an error occurs while loading a menu
     */
    private void loadMenu() throws IOException {
        File file = new File(dataFolder, MENU_FILE);
        if (!file.exists()) return;
        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] data = line.split("\t", -1);
                if (data.length != 5) throw new IOException("Invalid menu record: " + line);
                try {
                    menu.add(new MenuItem(Integer.parseInt(data[0]), Integer.parseInt(data[1]),
                            data[2], Double.parseDouble(data[3]), Boolean.parseBoolean(data[4])));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid menu record: " + line, e);
                }
            }
        }
    }
    
    /**
     * saves a restaurant into the file
     * @throws IOException if an error occurs while saving restaurants
     */
    private void saveRestaurants() throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(new File(dataFolder, RESTAURANTS_FILE)), "UTF-8"))) {
            for (Restaurant r : restaurants.findAll()) {
                writer.println(r.getId() + "\t" + safe(r.getName()) + "\t" + r.isOpen()
                        + "\t" + r.getLocationX() + "\t" + r.getLocationY());
            }
            if (writer.checkError()) throw new IOException("Cannot write restaurants.txt");
        }
    }
    private void saveMenu(Map<Integer, List<MenuItem>> menuSnapshot) throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(new File(dataFolder, MENU_FILE)), "UTF-8"))) {
            for (List<MenuItem> items : menuSnapshot.values()) {
                for (MenuItem item : items) {
                    writer.println(item.getId() + "\t" + item.getRestaurantId() + "\t"
                            + safe(item.getName()) + "\t" + item.getPrice() + "\t" + item.isAvailable());
                }
            }
            if (writer.checkError()) throw new IOException("Cannot write menu.txt");
        }
    }
    
    /**
     * loads users from the file
     * @throws IOException if an error occurs while loading users
     */
    private void loadUsers() throws IOException {
        File file = new File(dataFolder, "users.txt");
        if (!file.exists()) return;
        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] data = line.split("\t", -1);
                if (data.length != 3 && data.length != 4) throw new IOException("Invalid user record: " + line);
                try {
                    if (users.findByUsername(data[0]) == null) {
                        users.addUser(new User(data[0], data[1], Role.valueOf(data[2]),
                                data.length == 4 ? data[3] : ""));
                    }
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid user record: " + line, e);
                }
            }
        }
    }
    
    /**
     * saves new users
     * @throws IOException if an error occurs while saving registered users
     */
    public void saveRegisteredUsers() throws IOException {
        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            throw new IOException("Cannot create data folder");
        }
        saveUsers();
    }
    
    private void saveUsers() throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(new File(dataFolder, "users.txt")), "UTF-8"))) {
            for (User user : users.findAll()) {
                writer.println(safe(user.getUsername()) + "\t"
                        + safe(user.getPassword()) + "\t" + user.getRole() + "\t" + safe(user.getEmail()));
            }
            if (writer.checkError()) throw new IOException("Cannot write users.txt");
        }
    }
    
    /**
     * loads orders from the file
     * @throws IOException if an error occurs while loading orders
     */
    private void loadOrders() throws IOException {
        File file = new File(dataFolder, "orders.txt");
        if (!file.exists()) return;
        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                try {
                    orders.add(parseOrder(line));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid order record: " + line, e);
                }
            }
        }
    }

    private Order parseOrder(String line) throws IOException {
        String[] data = line.split("\t", -1);
        if (data.length != 7) throw new IOException("Invalid order record: " + line);

        int id = Integer.parseInt(data[0]);
        Restaurant restaurant = restaurants.findById(Integer.parseInt(data[2]));
        if (restaurant == null) throw new IOException("Restaurant missing for order " + id);

        List<OrderItem> items = parseOrderItems(data[6], id);
        Order order = restoreOrder(id, data[1], restaurant, items, Double.parseDouble(data[3]));
        order.setDeliveryAddress(data[4]);
        order.setStatus(OrderStatus.valueOf(data[5]));
        return order;
    }

    private List<OrderItem> parseOrderItems(String record, int id) throws IOException {
        List<OrderItem> items = new ArrayList<>();
        if (record.isEmpty()) return items;

        for (String part : record.split(",")) {
            String[] pair = part.split(":", -1);
            if (pair.length != 2) throw new IOException("Invalid items for order " + id);
            MenuItem item = menu.findById(Integer.parseInt(pair[0]));
            if (item == null) throw new IOException("Menu item missing for order " + id);
            items.add(new OrderItem(item, Integer.parseInt(pair[1])));
        }
        return items;
    }

    private Order restoreOrder(int id, String customerName, Restaurant restaurant,
            List<OrderItem> items, double distance) {
        List<MenuItem> unavailable = new ArrayList<>();
        try {
            for (OrderItem item : items) {
                if (!item.getItem().isAvailable()) {
                    item.getItem().setAvailable(true);
                    unavailable.add(item.getItem());
                }
            }
            return new Order(id, customerName, restaurant, items, distance);
        } finally {
            for (MenuItem item : unavailable) item.setAvailable(false);
        }
    }
    
    /**
     * saves orders
     * @throws IOException if an error occurs while saving orders
     */
    private void saveOrders() throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(new File(dataFolder, "orders.txt")), "UTF-8"))) {
            for (Order order : orders.findAll()) {
                StringBuilder items = new StringBuilder();
                for (OrderItem item : order.getOrderItems()) {
                    if (items.length() > 0) items.append(",");
                    items.append(item.getItem().getId()).append(":").append(item.getQuantity());
                }
                writer.println(order.getId() + "\t" + safe(order.getCustomerName()) + "\t"
                        + order.getRestaurant().getId() + "\t" + order.getDeliveryDistanceKm()
                        + "\t" + safe(order.getDeliveryAddress()) + "\t"
                        + order.getStatus().name() + "\t" + items);
            }
            if (writer.checkError()) throw new IOException("Cannot write orders.txt");
        }
    }
    
    /**
     * loads drivers
     * @throws IOException if an error occurs while loading drivers
     */
    private void loadDrivers() throws IOException {
        File file = new File(dataFolder, "drivers.txt");
        if (!file.exists()) return;
        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] data = line.split("\t", -1);
                if (data.length != 6 && data.length != 7) throw new IOException("Invalid driver record: " + line);
                try {
                    int id = Integer.parseInt(data[0]);
                    Driver driver;
                    if (data[2].equals("Bicycle")) {
                        driver = new BicycleDriver(id, data[1]);
                    } else if (data[2].equals("Motorcycle")) {
                        driver = new MotorcycleDriver(id, data[1]);
                    } else if (data[2].equals("Car")) {
                        driver = new CarDriver(id, data[1]);
                    } else if (data[2].equals("ElectricVehicle") && data.length == 7) {
                        driver = new ElectricVehicleDriver(id, data[1], Double.parseDouble(data[6]));
                    } else {
                        throw new IOException("Unknown driver type or missing battery range: " + data[2]);
                    }
                    driver.setLocation(Double.parseDouble(data[4]),
                            Double.parseDouble(data[5]));
                    if (data[3].equals("BUSY")) {
                        driver.markBusy();
                    } else if (!data[3].equals("AVAILABLE")) {
                        throw new IOException("Unknown driver status: " + data[3]);
                    }
                    drivers.add(driver);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid driver record: " + line, e);
                }
            }
        }
    }
    
    /**
     * saves drivers onto the file
     * @throws IOException if an error occurs while saving drivers
     */
    private void saveDrivers() throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(new File(dataFolder, "drivers.txt")), "UTF-8"))) {
            for (Driver driver : drivers.findAll()) {
                String type;
                if (driver instanceof BicycleDriver) type = "Bicycle";
                else if (driver instanceof MotorcycleDriver) type = "Motorcycle";
                else if (driver instanceof CarDriver) type = "Car";
                else if (driver instanceof ElectricVehicleDriver) type = "ElectricVehicle";
                else throw new IOException("Unknown driver type: " + driver.getClass().getName());
                writer.println(driver.getId() + "\t" + safe(driver.getName())
                        + "\t" + type + "\t" + driver.getStatus()
                        + "\t" + driver.getLocationX() + "\t" + driver.getLocationY()
                        + (driver instanceof ElectricVehicleDriver
                            ? "\t" + driver.getMaxDistanceKm() : ""));
            }
            if (writer.checkError()) throw new IOException("Cannot write drivers.txt");
        }
    }
    private String safe(String value) {
        return value.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }
}
