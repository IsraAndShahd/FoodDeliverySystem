package Presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Domain.BicycleDriver;
import Domain.CarDriver;
import Domain.Driver;
import Domain.ElectricVehicleDriver;
import Domain.MotorcycleDriver;
import Persistence.DriverRepository;

/**
 * Manager screen: add and remove drivers and see their type, limits and status.
 */
public class ManageDrivers extends JPanel {

    private static final String BICYCLE = "Bicycle";
    private static final String MOTORCYCLE = "Motorcycle";
    private static final String CAR = "Car";
    private static final String ELECTRIC = "Electric Vehicle";

    private final DriverRepository driverRepository;

    private final DefaultTableModel model = readOnlyModel(
            "ID", "Name", "Type", "Status", "Max km", "Max items", "Speed km/h", "Location");
    private final JTable table = styledTable(model);
    private final JTextField nameField = new JTextField(12);
    private final JComboBox<String> typeCombo =
            new JComboBox<String>(new String[] {BICYCLE, MOTORCYCLE, CAR, ELECTRIC});
    private final JTextField batteryField = new JTextField("20", 4);
    private final JTextField xField = new JTextField("", 4);
    private final JTextField yField = new JTextField("", 4);

    private List<Driver> shown;

    public ManageDrivers(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;

        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setBackground(ManagerDashboard.LIGHT_BACKGROUND);

        batteryField.setToolTipText("Battery range in km (electric vehicles only)");
        batteryField.setEnabled(false);
        typeCombo.addActionListener(e -> batteryField.setEnabled(ELECTRIC.equals(typeCombo.getSelectedItem())));

        JButton addButton = primaryButton("Add Driver");
        addButton.addActionListener(e -> addDriver());
        JButton removeButton = primaryButton("Remove");
        removeButton.addActionListener(e -> removeSelected());

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setOpaque(false);
        form.add(ManagerDashboard.label("Name"));
        form.add(nameField);
        form.add(ManagerDashboard.label("Type"));
        form.add(typeCombo);
        form.add(ManagerDashboard.label("Battery km"));
        form.add(batteryField);
        JButton mapButton = primaryButton("Choose on Map");
        mapButton.addActionListener(e -> MapLocationPicker.pick(this, (lat, lon) -> {
            xField.setText(String.valueOf(lat));
            yField.setText(String.valueOf(lon));
            mapButton.setText("Location Selected");
        }));
        form.add(mapButton);
        form.add(addButton);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        actions.add(removeButton);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    public void refresh() {
        shown = driverRepository.findAll();
        model.setRowCount(0);
        for (Driver d : shown) {
            model.addRow(new Object[] {d.getId(), d.getName(), typeName(d), d.getStatus(),
                    d.getMaxDistanceKm() == Double.MAX_VALUE ? "No limit" : d.getMaxDistanceKm(),
                    d.getMaxItems(), d.getAverageSpeedKmh(),
                    "(" + d.getLocationX() + ", " + d.getLocationY() + ")"});
        }
    }

    private static String typeName(Driver driver) {
        return driver.getClass().getSimpleName().replace("Driver", "");
    }

    private void addDriver() {
        try {
            int id = driverRepository.nextId();
            String name = nameField.getText();
            Driver driver = createDriver(id, name);
            driver.setLocation(ManagerDashboard.parseNumber(xField.getText(), "X"),
                    ManagerDashboard.parseNumber(yField.getText(), "Y"));
            driverRepository.add(driver);
            nameField.setText("");
            refresh();
        } catch (IllegalArgumentException e) {
            ManagerDashboard.showError(this, e);
        }
    }

    private Driver createDriver(int id, String name) {
        String type = (String) typeCombo.getSelectedItem();
        if (MOTORCYCLE.equals(type)) {
            return new MotorcycleDriver(id, name);
        }
        if (CAR.equals(type)) {
            return new CarDriver(id, name);
        }
        if (ELECTRIC.equals(type)) {
            return new ElectricVehicleDriver(id, name,
                    ManagerDashboard.parseNumber(batteryField.getText(), "Battery range"));
        }
        return new BicycleDriver(id, name);
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            ManagerDashboard.showMessage(this, "Select a driver first.");
            return;
        }
        Driver driver = shown.get(row);
        if (!driver.isAvailable()) {
            ManagerDashboard.showError(this,
                    new IllegalStateException("A busy driver cannot be removed"));
            return;
        }
        driverRepository.remove(driver.getId());
        refresh();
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
