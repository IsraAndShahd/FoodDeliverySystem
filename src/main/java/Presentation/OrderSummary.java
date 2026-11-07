package Presentation;
import Persistence.OrderRepository;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import Domain.Restaurant;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import Services.OrderService;
import Services.PricingService;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import com.formdev.flatlaf.FlatLightLaf;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.swing.FontIcon;
/**
 * Standalone Violet Order Summary screen.
 * Uses temporary sample data and does not depend on backend classes.
 */
public class OrderSummary extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color PURPLE = new Color(115, 53, 232);
    private static final Color DARK = new Color(33, 20, 66);
    private static final Color MUTED = new Color(128, 118, 143);
    private static final Color BG = new Color(248, 246, 252);
    private static final Color BORDER = new Color(234, 228, 241);
    private static final Color LILAC = new Color(239, 231, 252);
    private static final Color PEACH = new Color(255, 240, 230);
    private static final Color GREEN = new Color(46, 128, 98);
    private final List<OrderItem> items = new ArrayList<OrderItem>();
    private final JLabel subtotalValue = value("$35.00", 12, Font.PLAIN);
    private final JLabel deliveryValue = value("$2.49", 12, Font.PLAIN);
    private final JLabel serviceValue = value("$1.50", 12, Font.PLAIN);
    private final JLabel taxValue = value("$3.11", 12, Font.PLAIN);
    private final JLabel discountValue = value("−$5.00", 12, Font.PLAIN);
    private final JLabel totalValue = value("$37.10", 23, Font.BOLD);
    private final JLabel itemCount = value("Bella Napoli · 3 items", 11, Font.PLAIN);
    private final JPanel itemRows = new JPanel();
    private final JLabel feedback = text("", 10, Font.PLAIN, GREEN);
    private JButton cartButton;
    private Restaurant selectedRestaurant;
    private List<Domain.OrderItem> backendItems;
    private Runnable onBack;
    private OrderRepository orderRepository;
    private String address;
    private Double customerLatitude;
    private Double customerLongitude;
    private boolean delivery;
    private String deliveryTiming;
    private String handoff;
    private String instructions;
    private boolean discountApplied;
    public OrderSummary(Restaurant restaurant, List<Domain.OrderItem> orderItems,
                        String address, boolean delivery, String deliveryTiming,
                        String handoff, String instructions, boolean discountApplied,
                        Runnable onBack) {
        this(restaurant, orderItems, address, delivery, deliveryTiming, handoff,
                instructions, discountApplied, null, onBack);
    }
    public OrderSummary(Restaurant restaurant, List<Domain.OrderItem> orderItems,
                        String address, boolean delivery, String deliveryTiming,
                        String handoff, String instructions, boolean discountApplied,
                        OrderRepository orderRepository, Runnable onBack) {
        this(restaurant, orderItems, address, delivery, deliveryTiming, handoff,
                instructions, discountApplied, orderRepository, onBack, null);
    }
    private Runnable onRestaurants;
    public OrderSummary(Restaurant restaurant, List<Domain.OrderItem> orderItems,
                        String address, boolean delivery, String deliveryTiming,
                        String handoff, String instructions, boolean discountApplied,
                        OrderRepository orderRepository, Runnable onBack,
                        Runnable onRestaurants) {
        this.onRestaurants = onRestaurants;
        this.orderRepository = orderRepository;
        this.selectedRestaurant = restaurant;
        this.backendItems = new ArrayList<>(orderItems);
        this.address = address;
        this.delivery = delivery;
        this.deliveryTiming = deliveryTiming;
        this.handoff = handoff;
        this.instructions = instructions;
        this.discountApplied = discountApplied;
        this.onBack = onBack;
        initialize(false);
    }
    public OrderSummary(Restaurant restaurant, List<Domain.OrderItem> orderItems,
                        String address, boolean delivery, String deliveryTiming,
                        String handoff, String instructions, boolean discountApplied,
                        OrderRepository orderRepository, Runnable onBack,
                        Runnable onRestaurants, Double customerLatitude, Double customerLongitude) {
        this(restaurant, orderItems, address, delivery, deliveryTiming, handoff,
                instructions, discountApplied, orderRepository, onBack, onRestaurants);
        this.customerLatitude = customerLatitude;
        this.customerLongitude = customerLongitude;
        updateTotals();
    }
    public OrderSummary() {
        initialize(true);
    }
    private void initialize(boolean preview) {
        setTitle("Violet | Order summary");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 760));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                if (onBack != null) onBack.run();
            }
        });
        if (preview) {
        items.add(new OrderItem("Margherita pizza", "12-inch · Classic crust", 18.00, 1,
                new Color(247, 211, 180), "M"));
        items.add(new OrderItem("Garlic bread", "4 pieces · Extra garlic butter", 7.00, 1,
                new Color(232, 190, 140), "G"));
        items.add(new OrderItem("Classic tiramisu", "Single serving", 10.00, 1,
                new Color(237, 194, 211), "T"));
        } else {
            for (Domain.OrderItem entry : backendItems) {
                String name = entry.getItem().getName();
                items.add(new OrderItem(name, "", entry.getItem().getPrice(),
                        entry.getQuantity(), PEACH, name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(),
                        entry.getItem().getId()));
            }
        }
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(createNavigation(), BorderLayout.NORTH);
        root.add(createContent(), BorderLayout.CENTER);
        setContentPane(root);
        refreshItems();
        updateTotals();
        setVisible(true);
    }
    private JPanel createNavigation() {
        JPanel nav = new JPanel(new BorderLayout(22, 0));
        nav.setBackground(Color.WHITE);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(10, 34, 10, 34)));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 0));
        left.setOpaque(false);
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brand.setOpaque(false);
        JPanel mark = new JPanel(new BorderLayout());
        mark.setBackground(PURPLE);
        mark.setPreferredSize(new Dimension(36, 36));
        mark.add(new JLabel(icon(Feather.SHOPPING_BAG, 19, Color.WHITE), SwingConstants.CENTER));
        brand.add(mark);
        brand.add(text("violet", 24, Font.BOLD, DARK));
        JPanel address = new JPanel();
        address.setOpaque(false);
        address.setLayout(new BoxLayout(address, BoxLayout.Y_AXIS));
        address.add(text("DELIVER TO HOME", 9, Font.PLAIN, MUTED));
        JPanel addressLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        addressLine.setOpaque(false);
        addressLine.add(new JLabel(icon(Feather.MAP_PIN, 14, PURPLE)));
        addressLine.add(text(this.address == null || this.address.isBlank() ? "Delivery address not set" : this.address, 12, Font.BOLD, DARK));
        address.add(addressLine);
        left.add(brand);
        left.add(address);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 2));
        right.setOpaque(false);
        right.add(text("Restaurants", 12, Font.PLAIN, MUTED));
        right.add(text("My orders", 12, Font.PLAIN, MUTED));
        right.add(text("Help", 12, Font.PLAIN, MUTED));
        cartButton = iconButton("Cart · 0", Feather.SHOPPING_BAG);
        cartButton.setBackground(LILAC);
        cartButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        right.add(cartButton);
        JLabel profile = text(UserLogin.getLoggedInCustomerInitials(), 12, Font.BOLD, DARK);
        profile.setOpaque(true);
        profile.setBackground(PEACH);
        profile.setHorizontalAlignment(SwingConstants.CENTER);
        profile.setPreferredSize(new Dimension(34, 34));
        right.add(profile);
        nav.add(left, BorderLayout.WEST);
        nav.add(right, BorderLayout.EAST);
        return nav;
    }
    private JPanel createContent() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(18, 38, 15, 38));
        JButton back = iconButton("Back to create order", Feather.ARROW_LEFT);
        back.setForeground(PURPLE);
        back.setBorder(null);
        back.setContentAreaFilled(false);
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(e -> dispose());
        JLabel title = text("Order summary", 29, Font.BOLD, DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(back);
        header.add(Box.createVerticalStrut(5));
        header.add(title);
        header.add(Box.createVerticalStrut(15));
        header.add(createSteps());
        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 38, 24, 38));
        body.add(createReviewColumn(), BorderLayout.CENTER);
        body.add(createPaymentSidebar(), BorderLayout.EAST);
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        page.add(header, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }
    private JPanel createSteps() {
        JPanel steps = new JPanel(new GridLayout(1, 3, 14, 0));
        steps.setOpaque(false);
        steps.add(step("✓", "Create order", true, true));
        steps.add(step("2", "Review & place order", true, false));
        return steps;
    }
    private JPanel step(String number, String title, boolean active, boolean completed) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        p.setOpaque(false);
        JLabel circle = text(number, 11, Font.BOLD, active ? Color.WHITE : MUTED);
        circle.setOpaque(true);
        circle.setBackground(active ? PURPLE : LILAC);
        circle.setHorizontalAlignment(SwingConstants.CENTER);
        circle.setPreferredSize(new Dimension(28, 28));
        p.add(circle);
        p.add(text(title, 11, active ? Font.BOLD : Font.PLAIN, active ? PURPLE : MUTED));
        return p;
    }
    private JPanel createReviewColumn() {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(createItemsCard());
        column.add(Box.createVerticalStrut(15));
        column.add(createDeliveryCard());
        column.add(Box.createVerticalStrut(15));
        column.add(createCashPaymentCard());
        return column;
    }
    private JPanel createItemsCard() {
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(text("Order items", 19, Font.BOLD, DARK), BorderLayout.WEST);
        JButton edit = iconButton("Edit order", Feather.EDIT_2);
        edit.setForeground(PURPLE);
        edit.setBorder(null);
        edit.setContentAreaFilled(false);
        edit.addActionListener(e -> dispose());
        heading.add(edit, BorderLayout.EAST);
        JPanel identity = new JPanel(new BorderLayout(12, 0));
        identity.setOpaque(false);
        JLabel monogram = text("B.", 19, Font.BOLD, new Color(182, 106, 32));
        monogram.setOpaque(true);
        monogram.setBackground(PEACH);
        monogram.setHorizontalAlignment(SwingConstants.CENTER);
        monogram.setPreferredSize(new Dimension(100, 100));
        // Display the restaurant photo instead of the preview monogram when available.
        if (selectedRestaurant != null) {
            ImageIcon restaurantImage = ImageManager.icon("restaurants", selectedRestaurant.getId(), 100, 100);
            if (restaurantImage != null) {
                monogram.setText("");
                monogram.setIcon(restaurantImage);
            }
        }
        JPanel restaurant = new JPanel();
        restaurant.setOpaque(false);
        restaurant.setLayout(new BoxLayout(restaurant, BoxLayout.Y_AXIS));
        restaurant.add(text(selectedRestaurant == null ? "Bella Napoli" : selectedRestaurant.getName(), 15, Font.BOLD, DARK));
        restaurant.add(text(selectedRestaurant == null ? "Italian · Pizza · Comfort food" : selectedRestaurant.getName(), 10, Font.PLAIN, MUTED));
        identity.add(monogram, BorderLayout.WEST);
        identity.add(restaurant, BorderLayout.CENTER);
        identity.add(text("Open now", 10, Font.PLAIN, GREEN), BorderLayout.EAST);
        itemRows.setOpaque(false);
        itemRows.setLayout(new BoxLayout(itemRows, BoxLayout.Y_AXIS));
        card.add(heading);
        card.add(Box.createVerticalStrut(14));
        card.add(identity);
        card.add(Box.createVerticalStrut(12));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(8));
        card.add(itemRows);
        card.add(Box.createVerticalStrut(7));
        card.add(feedback);
        return card;
    }
    private JPanel createItemRow(OrderItem item) {
        JPanel row = new JPanel(new BorderLayout(13, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(6, 0, 6, 0));
        JLabel photo = text(item.initial, 16, Font.BOLD, DARK);
        photo.setOpaque(true);
        photo.setBackground(item.photoColor);
        photo.setHorizontalAlignment(SwingConstants.CENTER);
        photo.setPreferredSize(new Dimension(210, 170));
        photo.setMinimumSize(new Dimension(210, 170));
        if (item.menuItemId > 0) {
            ImageIcon savedImage = ImageManager.icon("items", item.menuItemId, 210, 170);
            if (savedImage != null) {
                photo.setText("");
                photo.setIcon(savedImage);
            }
        }
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(text(item.name, 12, Font.BOLD, DARK));
        info.add(Box.createVerticalStrut(4));
        info.add(text(item.description, 10, Font.PLAIN, MUTED));
        row.add(photo, BorderLayout.WEST);
        row.add(info, BorderLayout.CENTER);
        row.add(text(item.quantity + " ×", 11, Font.PLAIN, MUTED), BorderLayout.EAST);
        JPanel priceRow = new JPanel(new BorderLayout());
        priceRow.setOpaque(false);
        priceRow.add(row, BorderLayout.CENTER);
        priceRow.add(text(String.format("$%.2f", item.price * item.quantity),
                12, Font.BOLD, DARK), BorderLayout.EAST);
        return priceRow;
    }
    private JPanel createDeliveryCard() {
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(text("Delivery details", 19, Font.BOLD, DARK), BorderLayout.WEST);
        JButton edit = iconButton("Edit", Feather.EDIT_2);
        edit.setForeground(PURPLE);
        edit.setBorder(null);
        edit.setContentAreaFilled(false);
        edit.addActionListener(e -> dispose());
        heading.add(edit, BorderLayout.EAST);
        JPanel details = new JPanel(new GridLayout(1, 2, 24, 0));
        details.setOpaque(false);
        JPanel destination = infoBlock(delivery ? "Delivery address" : "Pickup",
                address == null ? "Address not provided" : address,
                delivery ? "Delivery" : "Collect at restaurant");
        JPanel timing = infoBlock(deliveryTiming == null ? "As soon as possible · 25–35 min" : deliveryTiming,
                handoff == null ? "Leave at my door" : handoff,
                instructions == null ? "Ring the buzzer for Apt 4B. Thank you!" : instructions);
        details.add(destination);
        details.add(timing);
        card.add(heading);
        card.add(Box.createVerticalStrut(15));
        card.add(details);
        return card;
    }
    private JPanel createCashPaymentCard() {
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JPanel heading = new JPanel(new BorderLayout(10, 0));
        heading.setOpaque(false);
        heading.add(text("Payment method", 19, Font.BOLD, DARK), BorderLayout.WEST);
        heading.add(text("✓ Selected", 10, Font.BOLD, GREEN), BorderLayout.EAST);
        JPanel method = new JPanel(new BorderLayout(12, 0));
        method.setOpaque(false);
        JLabel iconLabel = new JLabel(icon(Feather.DOLLAR_SIGN, 20, PURPLE));
        iconLabel.setOpaque(true);
        iconLabel.setBackground(LILAC);
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setPreferredSize(new Dimension(48, 48));
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(text("Cash on Delivery", 13, Font.BOLD, DARK));
        details.add(Box.createVerticalStrut(4));
        details.add(text("Pay in cash when your order arrives.", 10, Font.PLAIN, MUTED));
        method.add(iconLabel, BorderLayout.WEST);
        method.add(details, BorderLayout.CENTER);
        card.add(heading);
        card.add(Box.createVerticalStrut(14));
        card.add(method);
        return card;
    }
    private JPanel infoBlock(String title, String line1, String line2) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(text(title, 12, Font.BOLD, DARK));
        p.add(Box.createVerticalStrut(6));
        p.add(text(line1, 10, Font.PLAIN, MUTED));
        p.add(Box.createVerticalStrut(5));
        p.add(text(line2, 10, Font.PLAIN, MUTED));
        return p;
    }
    private JPanel createPaymentSidebar() {
        JPanel panel = card();
        panel.setPreferredSize(new Dimension(330, 490));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(text("Order summary", 20, Font.BOLD, DARK));
        panel.add(Box.createVerticalStrut(5));
        panel.add(itemCount);
        panel.add(Box.createVerticalStrut(18));
        panel.add(amountRow("Subtotal", subtotalValue));
        panel.add(Box.createVerticalStrut(13));
        panel.add(amountRow("Delivery fee", deliveryValue));
        panel.add(Box.createVerticalStrut(13));
        panel.add(amountRow("Service fee", serviceValue));
        panel.add(Box.createVerticalStrut(13));
        panel.add(amountRow("Tax", taxValue));
        panel.add(Box.createVerticalStrut(13));
        panel.add(amountRow("WELCOME5", discountValue));
        panel.add(Box.createVerticalStrut(17));
        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(17));
        JPanel total = new JPanel(new BorderLayout());
        total.setOpaque(false);
        total.add(text("Total", 16, Font.BOLD, DARK), BorderLayout.WEST);
        total.add(totalValue, BorderLayout.EAST);
        panel.add(total);
        panel.add(Box.createVerticalStrut(22));
        JButton placeOrderButton = new JButton("Place order");
        placeOrderButton.setFont(new Font("Georgia", Font.BOLD, 12));
        placeOrderButton.setForeground(Color.WHITE);
        placeOrderButton.setBackground(PURPLE);
        placeOrderButton.setFocusPainted(false);
        placeOrderButton.setBorder(new EmptyBorder(13, 12, 13, 12));
        placeOrderButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        placeOrderButton.addActionListener(e -> placeOrder(placeOrderButton));
        panel.add(placeOrderButton);
        panel.add(Box.createVerticalStrut(13));
        JPanel secure = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        secure.setOpaque(false);
        secure.add(new JLabel(icon(Feather.SHIELD, 13, GREEN)));
        secure.add(text("Secure checkout · Your details are protected", 9, Font.PLAIN, MUTED));
        panel.add(secure);
        return panel;
    }
    private void placeOrder(JButton placeOrderButton) {
        if (selectedRestaurant == null || backendItems == null || backendItems.isEmpty()) {
            feedback.setText("Add items from a restaurant menu before placing an order.");
            return;
        }
        String customerName = UserLogin.getLoggedInCustomerName();
        if (customerName == null || customerName.isBlank()) {
            feedback.setText("Please sign in as a customer before placing an order.");
            return;
        }
        if (delivery && (address == null || address.trim().isEmpty())) {
            feedback.setText("Please go back and enter your delivery address.");
            return;
        }
        if (orderRepository == null) {
            feedback.setText("Order storage is unavailable. Please reopen checkout from Restaurants.");
            return;
        }
        try {
            OrderService service = new OrderService(orderRepository, new PricingService());
            Domain.Order savedOrder;
            if (delivery) {
                if (customerLatitude == null || customerLongitude == null)
                    throw new IllegalArgumentException("Please select a location on the map.");
                double distance = Services.LocationService.distanceKm(
                        selectedRestaurant.getLocationX(), selectedRestaurant.getLocationY(),
                        customerLatitude, customerLongitude);
                savedOrder = service.createStandardOrder(customerName, selectedRestaurant,
                        backendItems, distance);
                savedOrder.setDeliveryAddress(address);
            } else {
                // Pickup orders have no delivery distance or delivery address.
                savedOrder = service.createStandardOrder(customerName, selectedRestaurant, backendItems, 0.0);
            }
            UserLogin.notifyOrderPlaced(savedOrder);
            placeOrderButton.setEnabled(false);
            feedback.setText("Order #" + savedOrder.getId() + " placed successfully!");
            onBack = null;
            dispose();
            new MyOrders(orderRepository, customerName, null, onRestaurants);
        } catch (IllegalArgumentException ex) {
            feedback.setText(ex.getMessage());
        }
    }
    private JPanel amountRow(String title, JLabel amount) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(text(title, 11, Font.PLAIN, MUTED), BorderLayout.WEST);
        row.add(amount, BorderLayout.EAST);
        return row;
    }
    private void refreshItems() {
        itemRows.removeAll();
        for (OrderItem item : items) {
            itemRows.add(createItemRow(item));
        }
        itemRows.revalidate();
        itemRows.repaint();
        int count = quantity();
        itemCount.setText((selectedRestaurant == null ? "Bella Napoli" : selectedRestaurant.getName()) + " · " + count + (count == 1 ? " item" : " items"));
        if (cartButton != null) cartButton.setText("Cart · " + count);
    }
    private void updateTotals() {
        double subtotal = 0;
        for (OrderItem item : items) subtotal += item.price * item.quantity;
        double deliveryFee = delivery && selectedRestaurant != null && customerLatitude != null
                ? Services.LocationService.fee(Services.LocationService.distanceKm(
                        selectedRestaurant.getLocationX(), selectedRestaurant.getLocationY(),
                        customerLatitude, customerLongitude)) : 0;
        double service = backendItems == null || delivery ? 1.50 : 0;
        double tax = backendItems == null ? 3.11 : subtotal * 0.0889;
        double discount = backendItems == null || discountApplied ? 5.00 : 0;
        double total = Math.max(0, subtotal + deliveryFee + service + tax - discount);
        subtotalValue.setText(String.format("$%.2f", subtotal));
        deliveryValue.setText(String.format("$%.2f", deliveryFee));
        serviceValue.setText(String.format("$%.2f", service));
        taxValue.setText(String.format("$%.2f", tax));
        discountValue.setText(String.format("−$%.2f", discount));
        totalValue.setText(String.format("$%.2f", total));
        refreshItems();
    }
    private int quantity() {
        int count = 0;
        for (OrderItem item : items) count += item.quantity;
        return count;
    }
    private JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(20, 20, 20, 20)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
    private JButton iconButton(String title, Feather feather) {
        JButton b = new JButton(title, icon(feather, 13, PURPLE));
        b.setFont(new Font("Georgia", Font.PLAIN, 11));
        b.setForeground(DARK);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setIconTextGap(6);
        return b;
    }
    private static FontIcon icon(Feather feather, int size, Color color) {
        FontIcon i = FontIcon.of(feather, size);
        i.setIconColor(color);
        return i;
    }
    private static JLabel text(String value, int size, int style, Color color) {
        JLabel l = new JLabel(value);
        l.setFont(new Font("Georgia", style, size));
        l.setForeground(color);
        return l;
    }
    private static JLabel value(String value, int size, int style) {
        return text(value, size, style, DARK);
    }
    private static class OrderItem {
        final String name;
        final String description;
        final double price;
        final int quantity;
        final Color photoColor;
        final String initial;
        final int menuItemId;
        OrderItem(String name, String description, double price, int quantity,
                  Color photoColor, String initial) {
            this(name, description, price, quantity, photoColor, initial, -1);
        }
        OrderItem(String name, String description, double price, int quantity,
                  Color photoColor, String initial, int menuItemId) {
            this.menuItemId = menuItemId;
            this.name = name;
            this.description = description;
            this.price = price;
            this.quantity = quantity;
            this.photoColor = photoColor;
            this.initial = initial;
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();
            new OrderSummary();
        });
    }
}
