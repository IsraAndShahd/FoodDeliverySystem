package Presentation;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Domain.Order;
import Domain.OrderStatus;
import Notification.InMemoryNotificationSender;
import Persistence.OrderRepository;
import Services.DeliveryService;
import Services.DriverAssignmentService;
import Services.OrderStatusService;
import Strategy.DriverAssignmentStrategy;
import Strategy.FastestDriverStrategy;
import Strategy.NearestDriverStrategy;

/**
 * Manager screen: move orders through their lifecycle, assign drivers and read the notifications.
 */
public class ManageOrders extends JPanel {

    private final OrderRepository orderRepository;
    private final DriverAssignmentService assignmentService;
    private final OrderStatusService statusService;
    private final DeliveryService deliveryService;
    private final InMemoryNotificationSender notificationSender;

    private final DefaultTableModel model = ManagerDashboard.readOnlyModel(
            "Order", "Customer", "Restaurant", "Items", "Distance km", "Fee", "In zone", "Status", "Driver");
    private final JTable table = ManagerDashboard.styledTable(model);
    private final JComboBox<OrderStatus> nextStatusCombo = new JComboBox<OrderStatus>();
    private final JComboBox<DriverAssignmentStrategy> strategyCombo = new JComboBox<DriverAssignmentStrategy>();
    private final JTextArea notificationArea = new JTextArea(6, 40);

    private List<Order> shown;

    public ManageOrders(OrderRepository orderRepository, DriverAssignmentService assignmentService,
            OrderStatusService statusService, DeliveryService deliveryService,
            InMemoryNotificationSender notificationSender) {
        this.orderRepository = orderRepository;
        this.assignmentService = assignmentService;
        this.statusService = statusService;
        this.deliveryService = deliveryService;
        this.notificationSender = notificationSender;

        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setBackground(ManagerDashboard.LIGHT_BACKGROUND);

        strategyCombo.addItem(new NearestDriverStrategy());
        strategyCombo.addItem(new FastestDriverStrategy());
        strategyCombo.setRenderer((list, value, index, selected, focus) -> {
            javax.swing.JLabel label = new javax.swing.JLabel(value.getName());
            label.setOpaque(true);
            label.setBorder(new EmptyBorder(2, 6, 2, 6));
            label.setBackground(selected ? ManagerDashboard.SELECTION : java.awt.Color.WHITE);
            return label;
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadNextStatuses();
            }
        });

        JButton applyButton = ManagerDashboard.primaryButton("Apply Status");
        applyButton.addActionListener(e -> applyStatus());
        JButton assignButton = ManagerDashboard.primaryButton("Assign Driver");
        assignButton.addActionListener(e -> assignDriver());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        actions.add(ManagerDashboard.label("Next status"));
        actions.add(nextStatusCombo);
        actions.add(applyButton);
        actions.add(ManagerDashboard.label("   Strategy"));
        actions.add(strategyCombo);
        actions.add(assignButton);

        notificationArea.setEditable(false);
        notificationArea.setFont(new java.awt.Font(ManagerDashboard.FONT, java.awt.Font.PLAIN, 12));
        JScrollPane notificationScroll = new JScrollPane(notificationArea);
        notificationScroll.setBorder(javax.swing.BorderFactory.createTitledBorder("Notifications"));
        notificationScroll.setPreferredSize(new Dimension(100, 140));

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(actions, BorderLayout.NORTH);
        south.add(notificationScroll, BorderLayout.CENTER);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    public void refresh() {
        int selectedRow = table.getSelectedRow();
        shown = orderRepository.findAll();
        model.setRowCount(0);
        for (Order o : shown) {
            double distance = o.getDeliveryDistanceKm();

            String distanceText = distance > 0
                    ? String.format(Locale.US, "%.2f", distance)
                    : "Not calculated";

            String deliveryFee = distance > 0
                    ? String.format(Locale.US, "%.2f",
                            deliveryService.calculateDeliveryFee(distance))
                    : "2.49";

            String withinZone = distance > 0
                    ? (deliveryService.isWithinDeliveryZone(o) ? "Yes" : "No")
                    : "Unknown";

            model.addRow(new Object[] {
                    "#" + o.getId(),
                    o.getCustomerName(),
                    o.getRestaurant().getName(),
                    o.getItemCount(),
                    distanceText,
                    deliveryFee,
                    withinZone,
                    o.getStatus(),
                    o.getDriver() == null ? "-" : o.getDriver().getName()
            });
        }
        if (selectedRow >= 0 && selectedRow < model.getRowCount()) {
            table.setRowSelectionInterval(selectedRow, selectedRow);
        }
        loadNextStatuses();

        StringBuilder log = new StringBuilder(); 
        for (String message : notificationSender.getMessages()) {
            log.append(message).append('\n');
        }
        notificationArea.setText(log.toString());
    }

    private void loadNextStatuses() {
        nextStatusCombo.removeAllItems();
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            return;
        }
        for (OrderStatus status : statusService.getNextStatuses(shown.get(row).getStatus())) {
            nextStatusCombo.addItem(status);
        }
    }

    private Order selectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0) {
            ManagerDashboard.showMessage(this, "Select an order first.");
            return null;
        }
        return shown.get(row);
    }

    private void applyStatus() {
        Order order = selectedOrder();
        OrderStatus target = (OrderStatus) nextStatusCombo.getSelectedItem();
        if (order == null) {
            return;
        }
        if (target == null) {
            ManagerDashboard.showMessage(this, "This order cannot change status any more.");
            return;
        }
        try {
            statusService.changeStatus(order, target);
            if (target == OrderStatus.OUT_FOR_DELIVERY) {
                UserLogin.notifyOutForDelivery(order);
            }
        } catch (IllegalStateException e) {
            ManagerDashboard.showError(this, e);
        }
        refresh();
    }

    private void assignDriver() {
        Order order = selectedOrder();
        if (order == null) {
            return;
        }
        try {
            assignmentService.setStrategy((DriverAssignmentStrategy) strategyCombo.getSelectedItem());
            assignmentService.assign(order);
        } catch (IllegalStateException e) {
            ManagerDashboard.showError(this, e);
        }
        refresh();
    }
}
