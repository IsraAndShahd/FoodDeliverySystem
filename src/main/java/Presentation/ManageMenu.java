package Presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.io.File;
import java.io.IOException;
import javax.swing.JOptionPane;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Domain.MenuItem;
import Domain.Restaurant;
import Persistence.MenuRepository;
import Persistence.RestaurantRepository;

/**
 * Manager screen: manage the menu items of a restaurant and their availability.
 */
public class ManageMenu extends JPanel {

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository menuRepository;

    private final JComboBox<Restaurant> restaurantCombo = new JComboBox<Restaurant>();
    private final DefaultTableModel model =
            readOnlyModel("ID", "Item", "Price", "Availability");
    private final JTable table = styledTable(model);
    private final JTextField nameField = new JTextField(14);
    private final JTextField priceField = new JTextField(6);

    private List<MenuItem> shown = new ArrayList<MenuItem>();
    private boolean refreshing;
    private File selectedImage;

    public ManageMenu(RestaurantRepository restaurantRepository, MenuRepository menuRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuRepository = menuRepository;

        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setBackground(ManagerDashboard.LIGHT_BACKGROUND);

        restaurantCombo.addActionListener(e -> {
            if (!refreshing) {
                showItems();
            }
        });

        JButton addButton = primaryButton("Add Item");
        addButton.addActionListener(e -> addItem());
        JButton toggleButton = primaryButton("Available / Unavailable");
        toggleButton.addActionListener(e -> toggleAvailability());
        JButton removeButton = primaryButton("Remove");
        removeButton.addActionListener(e -> removeSelected());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.setOpaque(false);
        top.add(ManagerDashboard.label("Restaurant"));
        top.add(restaurantCombo);
        top.add(ManagerDashboard.label("Item"));
        top.add(nameField);
        top.add(ManagerDashboard.label("Price"));
        top.add(priceField);
        JButton imageButton = primaryButton("Choose Image");
        imageButton.addActionListener(e -> {
            File image = ImageManager.choose(this);
            if (image != null) {
                selectedImage = image;
                imageButton.setText("Image Selected");
            }
        });
        top.add(imageButton);
        top.add(addButton);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        JButton editImageButton = primaryButton("Add / Change Image");
        editImageButton.addActionListener(e -> editSelectedImage());
        actions.add(editImageButton);
        actions.add(toggleButton);
        actions.add(removeButton);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    public void refresh() {
        refreshing = true;
        Restaurant previous = (Restaurant) restaurantCombo.getSelectedItem();
        restaurantCombo.removeAllItems();
        for (Restaurant restaurant : restaurantRepository.findAll()) {
            restaurantCombo.addItem(restaurant);
            if (previous != null && restaurant.getId() == previous.getId()) {
                restaurantCombo.setSelectedItem(restaurant);
            }
        }
        refreshing = false;
        showItems();
    }

    private void showItems() {
        model.setRowCount(0);
        Restaurant restaurant = (Restaurant) restaurantCombo.getSelectedItem();
        shown = restaurant == null
                ? new ArrayList<MenuItem>()
                : menuRepository.findByRestaurantId(restaurant.getId());
        for (MenuItem item : shown) {
            model.addRow(new Object[] {item.getId(), item.getName(),
                    String.format(Locale.US, "%.2f", item.getPrice()),
                    item.isAvailable() ? "Available" : "Unavailable"});
        }
    }

    private void addItem() {
        Restaurant restaurant = (Restaurant) restaurantCombo.getSelectedItem();
        if (restaurant == null) {
            ManagerDashboard.showMessage(this, "Add a restaurant first.");
            return;
        }
        try {
            double price = ManagerDashboard.parseNumber(priceField.getText(), "Price");
            MenuItem item = new MenuItem(menuRepository.nextId(), restaurant.getId(),
                    nameField.getText(), price, true);
            if (selectedImage != null) {
                ImageManager.save(selectedImage, "items", item.getId());
                selectedImage = null;
            }
            menuRepository.add(item);
            nameField.setText("");
            priceField.setText("");
            showItems();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save image: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            ManagerDashboard.showError(this, e);
        }
    }

    private void editSelectedImage() {
        MenuItem item = selected();
        if (item == null) return;

        File image = ImageManager.choose(this);
        if (image == null) return;

        try {
            ImageManager.save(image, "items", item.getId());
            JOptionPane.showMessageDialog(this,
                    "Image saved for " + item.getName() + ".");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not save image: " + e.getMessage());
        }
    }

    private void toggleAvailability() {
        MenuItem item = selected();
        if (item == null) {
            return;
        }
        item.setAvailable(!item.isAvailable());
        showItems();
    }

    private void removeSelected() {
        MenuItem item = selected();
        if (item == null) {
            return;
        }
        menuRepository.remove(item.getId());
        ImageManager.remove("items", item.getId());
        showItems();
    }

    private MenuItem selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            ManagerDashboard.showMessage(this, "Select a menu item first.");
            return null;
        }
        return shown.get(row);
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new java.awt.Font(ManagerDashboard.FONT, java.awt.Font.PLAIN, 13));
        table.getTableHeader().setFont(new java.awt.Font(ManagerDashboard.FONT, java.awt.Font.BOLD, 13));
        table.setSelectionBackground(ManagerDashboard.SELECTION);
        table.setSelectionForeground(ManagerDashboard.DARK_PURPLE);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        return table;
    }

    private static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new java.awt.Font(ManagerDashboard.FONT, java.awt.Font.BOLD, 13));
        button.setForeground(java.awt.Color.WHITE);
        button.setBackground(ManagerDashboard.PURPLE);
        button.setFocusPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setPreferredSize(new java.awt.Dimension(button.getPreferredSize().width + 10, 34));
        return button;
    }
}
