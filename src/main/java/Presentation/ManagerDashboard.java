package Presentation;


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatLightLaf;

import Notification.InMemoryNotificationSender;
import Persistence.DriverRepository;
import Persistence.MenuRepository;
import Persistence.OrderRepository;
import Persistence.RestaurantRepository;
import Services.DeliveryService;
import Services.DriverAssignmentService;
import Services.OrderStatusService;
import Strategy.NearestDriverStrategy;

/**
 * Main window of the manager: one tab per management screen.
 * Wires the repositories and services together.
 */
public class ManagerDashboard extends JFrame {

    static final Color PURPLE = new Color(115, 91, 205);
    static final Color DARK_PURPLE = new Color(43, 38, 76);
    static final Color LIGHT_BACKGROUND = new Color(247, 245, 252);
    static final Color SELECTION = new Color(226, 220, 247);
    static final String FONT = "Georgia"; 

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository menuRepository;
    private final DriverRepository driverRepository;
    private final OrderRepository orderRepository;
    private final InMemoryNotificationSender notificationSender = new InMemoryNotificationSender();

    private final List<Runnable> refreshers = new ArrayList<Runnable>();

    public ManagerDashboard() {
    	    this(new RestaurantRepository(), new MenuRepository(), new OrderRepository());
    	}
    	public ManagerDashboard(RestaurantRepository restaurantRepository, MenuRepository menuRepository) {
            this(restaurantRepository, menuRepository, new OrderRepository());
        }

        public ManagerDashboard(RestaurantRepository restaurantRepository,
                                MenuRepository menuRepository,
                                OrderRepository orderRepository) {
            this(restaurantRepository, menuRepository, orderRepository, new DriverRepository());
        }

        public ManagerDashboard(RestaurantRepository restaurantRepository,
                                MenuRepository menuRepository,
                                OrderRepository orderRepository,
                                DriverRepository driverRepository) {
            if (restaurantRepository == null || menuRepository == null || orderRepository == null || driverRepository == null) {
                throw new IllegalArgumentException("Repositories cannot be null.");
            }
            this.restaurantRepository = restaurantRepository;
            this.menuRepository = menuRepository;
            this.orderRepository = orderRepository;
            this.driverRepository = driverRepository;

        setTitle("Manager Dashboard");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);


        DriverAssignmentService assignmentService =
                new DriverAssignmentService(driverRepository, new NearestDriverStrategy());

        ManageRestaurants restaurants = new ManageRestaurants(restaurantRepository, menuRepository);
        ManageMenu menu = new ManageMenu(restaurantRepository, menuRepository);
        ManageOrders orders = new ManageOrders(orderRepository, assignmentService,
                new OrderStatusService(), new DeliveryService(), notificationSender);
        ManageDrivers drivers = new ManageDrivers(driverRepository);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Georgia", Font.BOLD, 14));
        addTab(tabs, "Orders", orders, orders::refresh);
        addTab(tabs, "Drivers", drivers, drivers::refresh);
        addTab(tabs, "Restaurants", restaurants, restaurants::refresh);
        addTab(tabs, "Menu", menu, menu::refresh);
        tabs.addChangeListener(e -> refreshers.get(tabs.getSelectedIndex()).run());

        JLabel header = new JLabel("Manager Dashboard");
        header.setFont(new Font("Georgia", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DARK_PURPLE);
        headerPanel.setBorder(new EmptyBorder(14, 20, 14, 20));
        headerPanel.add(header, BorderLayout.WEST);

        JButton logoutButton = primaryButton("Logout");
        logoutButton.addActionListener(e -> logout());
        headerPanel.add(logoutButton, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setVisible(true);
    }

    private void logout() {
        dispose();
        new UserLogin();
    }

    private void addTab(JTabbedPane tabs, String title, Component content, Runnable refresher) {
        tabs.addTab(title, content);
        refreshers.add(refresher);
        refresher.run();
    }

    static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Georgia", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Georgia", Font.BOLD, 13));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(DARK_PURPLE);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        return table;
    }

    static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Georgia", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(PURPLE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 10, 34));
        return button;
    } 

    static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Georgia", Font.BOLD, 12));
        label.setForeground(DARK_PURPLE);
        return label;
    }

    static double parseNumber(String text, String fieldName) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number");
        }
    }

    static void showError(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Cannot complete action",
                JOptionPane.WARNING_MESSAGE);
    }

    static void showMessage(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message);
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("TextField.placeholderForeground", new Color(180, 180, 180));
        SwingUtilities.invokeLater(ManagerDashboard::new);
    }
}
