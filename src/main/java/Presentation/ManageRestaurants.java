package Presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.io.File;
import java.io.IOException;
import javax.swing.JOptionPane;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Domain.Restaurant;
import Persistence.MenuRepository;
import Persistence.RestaurantRepository;

/**
 * Manager screen: add, open/close and remove restaurants.
 */
public class ManageRestaurants extends JPanel {

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository menuRepository;

    private final DefaultTableModel model =
            ManagerDashboard.readOnlyModel("ID", "Name", "Status", "Latitude", "Longitude");
    private final JTable table = ManagerDashboard.styledTable(model);
    private final JTextField nameField = new JTextField(14);
    private final JTextField xField = new JTextField("", 4);
    private final JTextField yField = new JTextField("", 4);

    private List<Restaurant> shown;
    private File selectedImage;

    public ManageRestaurants(RestaurantRepository restaurantRepository, MenuRepository menuRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuRepository = menuRepository;

        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setBackground(ManagerDashboard.LIGHT_BACKGROUND);

        JButton addButton = ManagerDashboard.primaryButton("Add Restaurant");
        addButton.addActionListener(e -> addRestaurant());
        JButton toggleButton = ManagerDashboard.primaryButton("Open / Close");
        toggleButton.addActionListener(e -> toggleOpen());
        JButton removeButton = ManagerDashboard.primaryButton("Remove");
        removeButton.addActionListener(e -> removeSelected());

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setOpaque(false);
        form.add(ManagerDashboard.label("Name"));
        form.add(nameField);
        JButton mapButton = ManagerDashboard.primaryButton("Choose on Map");
        mapButton.addActionListener(e -> MapLocationPicker.pick(this, (lat, lon) -> {
            xField.setText(String.valueOf(lat));
            yField.setText(String.valueOf(lon));
            mapButton.setText("Location Selected");
        }));
        form.add(mapButton);
        JButton imageButton = ManagerDashboard.primaryButton("Choose Image");
        imageButton.addActionListener(e -> {
            File image = ImageManager.choose(this);
            if (image != null) {
                selectedImage = image;
                imageButton.setText("Image Selected");
            }
        });
        form.add(imageButton);
        form.add(addButton);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        JButton editLocationButton = ManagerDashboard.primaryButton("Edit Location");
        editLocationButton.addActionListener(e -> editSelectedLocation());
        actions.add(editLocationButton);
        actions.add(toggleButton);
        actions.add(removeButton);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    public void refresh() {
        shown = restaurantRepository.findAll();
        model.setRowCount(0);
        for (Restaurant r : shown) {
            model.addRow(new Object[] {r.getId(), r.getName(), r.isOpen() ? "Open" : "Closed",
                    r.getLocationX(), r.getLocationY()});
        }
    }

    private void addRestaurant() {
        try {
            Restaurant restaurant = new Restaurant(restaurantRepository.nextId(), nameField.getText(), true,
                    ManagerDashboard.parseNumber(xField.getText(), "Latitude"),
                    ManagerDashboard.parseNumber(yField.getText(), "Longitude"));
            if (selectedImage != null) {
                ImageManager.save(selectedImage, "restaurants", restaurant.getId());
                selectedImage = null;
            }
            restaurantRepository.add(restaurant);
            nameField.setText("");
            refresh();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save image: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            ManagerDashboard.showError(this, e);
        }
    }

    private void editSelectedLocation() {
        Restaurant restaurant = selected();
        if (restaurant == null) return;
        MapLocationPicker.pick(this, (lat, lon) -> {
            try {
                restaurant.setLocation(lat, lon);
                refresh();
                ManagerDashboard.showMessage(this, "Location updated for " + restaurant.getName() + ".");
            } catch (IllegalArgumentException ex) {
                ManagerDashboard.showError(this, ex);
            }
        });
    }

    private void toggleOpen() {
        Restaurant restaurant = selected();
        if (restaurant == null) {
            return;
        }
        restaurant.setOpen(!restaurant.isOpen());
        refresh();
    }

    private void removeSelected() {
        Restaurant restaurant = selected();
        if (restaurant == null) {
            return;
        }
        menuRepository.removeByRestaurantId(restaurant.getId());
        restaurantRepository.remove(restaurant.getId());
        ImageManager.remove("restaurants", restaurant.getId());
        refresh();
    }

    private Restaurant selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            ManagerDashboard.showMessage(this, "Select a restaurant first.");
            return null;
        }
        return shown.get(row);
    }
}
