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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import com.formdev.flatlaf.FlatLightLaf;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.swing.FontIcon;
import Domain.MenuItem;
import Domain.Restaurant;
import java.util.function.Consumer;
/**
 * Standalone Create Order screen for Violet.
 * Uses temporary sample data; no backend or other project classes required.
 */
public class CreateOrder extends JFrame {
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
    private final JPanel itemsPanel = new JPanel();
    private final JLabel subtotalValue = valueLabel("$35.00", 13, Font.PLAIN);
    private final JLabel totalValue = valueLabel("$37.10", 23, Font.BOLD);
    private JButton cartButton;
    private final JLabel itemCountLabel = valueLabel("3 items", 12, Font.PLAIN);
    private final JLabel deliveryFeeValue = valueLabel("$0.00", 13, Font.PLAIN);
    private final JLabel serviceFeeValue = valueLabel("$1.50", 13, Font.PLAIN);
    private final JLabel taxValue = valueLabel("$3.11", 13, Font.PLAIN);
    private final JLabel promoValue = valueLabel("−$5.00", 13, Font.PLAIN);
    private final JLabel totalItemsValue = valueLabel("$35.00", 13, Font.PLAIN);
    private final JTextArea instructions = new JTextArea(
            "", 2, 30);
    private final JComboBox<String> deliveryTime = new JComboBox<String>(
            new String[] {"Choose delivery location for estimate", "Schedule for later"});
    private final JComboBox<String> handoff = new JComboBox<String>(
            new String[] {"Leave at my door", "Hand it to me", "Leave with reception"});
    private final JTextField addressField = new JTextField(
            "");
    private Double customerLatitude;
    private Double customerLongitude;
    private boolean deliverySelected = true;
    private boolean promoApplied = true;
    private final Runnable onBack;
    private final Restaurant selectedRestaurant;
    private final OrderRepository orderRepository;
    private JButton deliveryButton;
    private JButton pickupButton;
    /** Standalone preview constructor. */
    public CreateOrder() {
        this(null, null, null);
    }
    /** Creates checkout using the selected restaurant and actual menu items. */
    public CreateOrder(Restaurant restaurant, List<Domain.OrderItem> selectedItems, Runnable onBack) {
        this(restaurant, selectedItems, null, onBack);
    }
    private Runnable onRestaurants;
    public CreateOrder(Restaurant restaurant, List<Domain.OrderItem> selectedItems,
                       OrderRepository orderRepository, Runnable onBack) {
        this(restaurant, selectedItems, orderRepository, onBack, null);
    }
    public CreateOrder(Restaurant restaurant, List<Domain.OrderItem> selectedItems,
                       OrderRepository orderRepository, Runnable onBack,
                       Runnable onRestaurants) {
        this.onRestaurants = onRestaurants;
        this.orderRepository = orderRepository;
        this.selectedRestaurant = restaurant;
        this.onBack = onBack;
        setTitle("Violet | Create order");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (CreateOrder.this.onBack != null) {
                    CreateOrder.this.onBack.run();
                }
            }
        });
        setMinimumSize(new Dimension(1080, 760));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        if (selectedItems == null) {
            seedItems(); // keeps the screen runnable as a standalone preview
        } else {
            for (Domain.OrderItem selected : selectedItems) {
                MenuItem menuItem = selected.getItem();
                items.add(new OrderItem(menuItem.getName(), "", menuItem.getPrice(), selected.getQuantity(), menuItem));
            }
        }
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(createNavigation(), BorderLayout.NORTH);
        root.add(createPage(), BorderLayout.CENTER);
        setContentPane(root);
        refreshItems();
        updateTotals();
        setVisible(true);
    }
    private JPanel createNavigation() {
        JPanel nav = new JPanel(new BorderLayout(20, 0));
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
        mark.setPreferredSize(new Dimension(34, 34));
        JLabel markIcon = new JLabel(icon(Feather.SHOPPING_BAG, 19, Color.WHITE));
        markIcon.setHorizontalAlignment(SwingConstants.CENTER);
        mark.add(markIcon);
        brand.add(mark);
        brand.add(text("violet", 24, Font.BOLD, DARK));
        JPanel address = new JPanel();
        address.setOpaque(false);
        address.setLayout(new BoxLayout(address, BoxLayout.Y_AXIS));
        address.add(text("DELIVER TO HOME", 9, Font.PLAIN, MUTED));
        JPanel addressLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        addressLine.setOpaque(false);
        addressLine.add(new JLabel(icon(Feather.MAP_PIN, 14, PURPLE)));
        addressLine.add(text("Add address at checkout", 12, Font.BOLD, DARK));
        address.add(addressLine);
        left.add(brand);
        left.add(address);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 2));
        right.setOpaque(false);
        right.add(text("Restaurants", 12, Font.PLAIN, MUTED));
        right.add(text("My orders", 12, Font.PLAIN, MUTED));
        right.add(text("Help", 12, Font.PLAIN, MUTED));
        cartButton = iconButton("Cart · " + quantity(), Feather.SHOPPING_BAG);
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
    private JPanel createPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(18, 38, 14, 38));
        String backText = selectedRestaurant == null ? "Back" : "Back to " + selectedRestaurant.getName();
        JButton back = iconButton(backText, Feather.ARROW_LEFT);
        back.addActionListener(e -> dispose());
        back.setHorizontalAlignment(SwingConstants.LEFT);
        back.setBorder(null);
        back.setContentAreaFilled(false);
        back.setForeground(PURPLE);
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel title = text("Create order", 29, Font.BOLD, DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(back);
        header.add(Box.createVerticalStrut(5));
        header.add(title);
        header.add(Box.createVerticalStrut(16));
        header.add(createSteps());
        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 38, 24, 38));
        body.add(createLeftColumn(), BorderLayout.CENTER);
        body.add(createSummarySidebar(), BorderLayout.EAST);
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
        steps.add(step("1", "Create order", true));
        steps.add(step("2", "Order summary", false));
        steps.add(step("3", "Payment", false));
        return steps;
    }
    private JPanel step(String number, String title, boolean active) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        p.setOpaque(false);
        JLabel circle = text(number, 11, Font.BOLD, active ? Color.WHITE : MUTED);
        circle.setOpaque(true);
        circle.setBackground(active ? PURPLE : LILAC);
        circle.setHorizontalAlignment(SwingConstants.CENTER);
        circle.setPreferredSize(new Dimension(28, 28));
        p.add(circle);
        p.add(text(title, 12, active ? Font.BOLD : Font.PLAIN,
                active ? PURPLE : MUTED));
        return p;
    }
    private JPanel createLeftColumn() {
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(createItemsPanel());
        left.add(Box.createVerticalStrut(16));
        left.add(createDeliveryPanel());
        return left;
    }
    private JPanel createItemsPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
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
        restaurant.add(text(selectedRestaurant == null ? "Bella Napoli" : selectedRestaurant.getName(), 16, Font.BOLD, DARK));
        restaurant.add(text("Your selected restaurant", 11, Font.PLAIN, MUTED));
        identity.add(monogram, BorderLayout.WEST);
        identity.add(restaurant, BorderLayout.CENTER);
        identity.add(text("Open now", 11, Font.PLAIN, GREEN), BorderLayout.EAST);
        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        JButton addMore = iconButton("+  Add more items", Feather.PLUS);
        addMore.setForeground(PURPLE);
        addMore.setBorder(null);
        addMore.setContentAreaFilled(false);
        addMore.setHorizontalAlignment(SwingConstants.LEFT);
        addMore.addActionListener(e -> {
            items.add(new OrderItem("Garlic knots", "6 pieces · Marinara dip", 6.50, 1));
            refreshItems();
            updateTotals();
        });
        panel.add(identity);
        panel.add(Box.createVerticalStrut(16));
        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(10));
        panel.add(itemsPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(addMore);
        return panel;
    }
    private JPanel createItemRow(final OrderItem item) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(7, 0, 7, 0));
        JLabel photo = new JLabel(item.initials);
        photo.setOpaque(true);
        photo.setBackground(item.photoColor);
        photo.setForeground(DARK);
        photo.setFont(new Font("Georgia", Font.BOLD, 16));
        photo.setHorizontalAlignment(SwingConstants.CENTER);
        photo.setPreferredSize(new Dimension(210, 170));
        photo.setMinimumSize(new Dimension(210, 170));
        if (item.menuItem != null) {
            ImageIcon savedImage = ImageManager.icon("items", item.menuItem.getId(), 210, 170);
            if (savedImage != null) {
                photo.setText("");
                photo.setIcon(savedImage);
            }
        }
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(text(item.name, 13, Font.BOLD, DARK));
        details.add(Box.createVerticalStrut(3));
        details.add(text(item.description, 10, Font.PLAIN, MUTED));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        actions.setOpaque(false);
        JButton minus = smallButton("−");
        JLabel qty = text(String.valueOf(item.quantity), 12, Font.BOLD, DARK);
        JButton plus = smallButton("+");
        minus.addActionListener(e -> {
            if (item.quantity > 1) item.quantity--;
            else items.remove(item);
            refreshItems();
            updateTotals();
        });
        plus.addActionListener(e -> {
            item.quantity++;
            refreshItems();
            updateTotals();
        });
        actions.add(minus);
        actions.add(qty);
        actions.add(plus);
        JButton remove = iconButton("Remove", Feather.TRASH_2);
        remove.setFont(new Font("Georgia", Font.PLAIN, 10));
        remove.setForeground(PURPLE);
        remove.setBorder(null);
        remove.setContentAreaFilled(false);
        remove.addActionListener(e -> {
            items.remove(item);
            refreshItems();
            updateTotals();
        });
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.add(text(String.format("$%.2f", item.price * item.quantity),
                12, Font.BOLD, DARK));
        right.add(Box.createVerticalStrut(5));
        right.add(actions);
        right.add(remove);
        row.add(photo, BorderLayout.WEST);
        row.add(details, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }
    private JPanel createDeliveryPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(text("Delivery details", 19, Font.BOLD, DARK), BorderLayout.WEST);
        JPanel choices = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        choices.setOpaque(false);
        deliveryButton = choiceButton("Delivery", true);
        pickupButton = choiceButton("Pickup", false);
        deliveryButton.addActionListener(e -> setFulfillment(true));
        pickupButton.addActionListener(e -> setFulfillment(false));
        choices.add(deliveryButton);
        choices.add(pickupButton);
        titleRow.add(choices, BorderLayout.EAST);
        JPanel address = new JPanel(new BorderLayout(12, 0));
        address.setBackground(LILAC);
        address.setBorder(new EmptyBorder(13, 14, 13, 14));
        JLabel homeIcon = new JLabel(icon(Feather.HOME, 18, PURPLE));
        JPanel addressText = new JPanel();
        addressText.setOpaque(false);
        addressText.setLayout(new BoxLayout(addressText, BoxLayout.Y_AXIS));
        addressText.add(text("Delivery address", 12, Font.BOLD, DARK));
        addressField.setFont(new Font("Georgia", Font.PLAIN, 11));
        addressField.setForeground(DARK);
        addressField.setBorder(null);
        addressField.setOpaque(false);
        addressText.add(addressField);
        addressText.add(text("Street, building, city, and apartment (if applicable)", 10, Font.PLAIN, MUTED));
        JButton change = new JButton("Change");
        change.setFont(new Font("Georgia", Font.BOLD, 11));
        change.setForeground(PURPLE);
        change.setBorder(null);
        change.setContentAreaFilled(false);
        address.add(homeIcon, BorderLayout.WEST);
        address.add(addressText, BorderLayout.CENTER);
        change.setText("Choose on Map");
        change.addActionListener(e -> MapLocationPicker.pick(this, (lat, lon) -> {
            customerLatitude = lat;
            customerLongitude = lon;
            addressField.setText(String.format("Map pin: %.5f, %.5f", lat, lon));
            updateTotals();
        }));
        address.add(change, BorderLayout.EAST);
        JPanel timing = new JPanel(new GridLayout(1, 2, 12, 0));
        timing.setOpaque(false);
        timing.add(fieldBlock("Delivery time", deliveryTime));
        timing.add(fieldBlock("Handoff preference", handoff));
        instructions.setFont(new Font("Georgia", Font.PLAIN, 11));
        instructions.setForeground(DARK);
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);
        instructions.setBorder(new EmptyBorder(9, 11, 9, 11));
        instructions.setBackground(new Color(252, 250, 255));
        JPanel notes = new JPanel(new BorderLayout());
        notes.setOpaque(false);
        notes.add(text("Delivery instructions (optional)", 11, Font.BOLD, DARK),
                BorderLayout.NORTH);
        notes.add(instructions, BorderLayout.CENTER);
        panel.add(titleRow);
        panel.add(Box.createVerticalStrut(15));
        panel.add(address);
        panel.add(Box.createVerticalStrut(14));
        panel.add(timing);
        panel.add(Box.createVerticalStrut(14));
        panel.add(notes);
        return panel;
    }
    private JPanel fieldBlock(String title, JComboBox<String> combo) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(text(title, 11, Font.BOLD, DARK), BorderLayout.NORTH);
        combo.setFont(new Font("Georgia", Font.PLAIN, 11));
        combo.setBackground(new Color(252, 250, 255));
        combo.setBorder(new LineBorder(BORDER, 1, true));
        p.add(combo, BorderLayout.CENTER);
        return p;
    }
    private JPanel createSummarySidebar() {
        JPanel panel = cardPanel();
        panel.setPreferredSize(new Dimension(310, 430));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(text("Your order total", 20, Font.BOLD, DARK));
        panel.add(Box.createVerticalStrut(5));
        panel.add(itemCountLabel);
        panel.add(Box.createVerticalStrut(18));
        panel.add(amountRow("Subtotal", subtotalValue));
        panel.add(Box.createVerticalStrut(12));
        panel.add(amountRow("Delivery fee", deliveryFeeValue));
        panel.add(Box.createVerticalStrut(12));
        panel.add(amountRow("Service fee", serviceFeeValue));
        panel.add(Box.createVerticalStrut(12));
        panel.add(amountRow("Tax", taxValue));
        panel.add(Box.createVerticalStrut(12));
        panel.add(amountRow("WELCOME5", promoValue));
        panel.add(Box.createVerticalStrut(16));
        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(16));
        JPanel total = new JPanel(new BorderLayout());
        total.setOpaque(false);
        total.add(text("Total", 16, Font.BOLD, DARK), BorderLayout.WEST);
        total.add(totalValue, BorderLayout.EAST);
        panel.add(total);
        panel.add(Box.createVerticalStrut(18));
        JPanel promo = new JPanel(new BorderLayout(8, 0));
        promo.setBackground(new Color(234, 246, 239));
        promo.setBorder(new EmptyBorder(12, 12, 12, 12));
        promo.add(new JLabel(icon(Feather.CHECK_CIRCLE, 17, GREEN)), BorderLayout.WEST);
        JPanel promoText = new JPanel();
        promoText.setOpaque(false);
        promoText.setLayout(new BoxLayout(promoText, BoxLayout.Y_AXIS));
        promoText.add(text("WELCOME5 applied", 11, Font.BOLD, GREEN));
        promoText.add(text("A little welcome gift: $5 off.", 10, Font.PLAIN, GREEN));
        promo.add(promoText, BorderLayout.CENTER);
        JButton removePromo = new JButton("×");
        removePromo.setForeground(GREEN);
        removePromo.setBorder(null);
        removePromo.setContentAreaFilled(false);
        removePromo.addActionListener(e -> {
            promoApplied = !promoApplied;
            promo.setVisible(promoApplied);
            updateTotals();
        });
        promo.add(removePromo, BorderLayout.EAST);
        panel.add(promo);
        panel.add(Box.createVerticalStrut(18));
        JButton review = new JButton("Review order");
        review.setFont(new Font("Georgia", Font.BOLD, 13));
        review.setForeground(Color.WHITE);
        review.setBackground(PURPLE);
        review.setFocusPainted(false);
        review.setBorder(new EmptyBorder(12, 15, 12, 15));
        review.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel readyMessage = text("", 10, Font.PLAIN, GREEN);
        readyMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        review.addActionListener(e -> {
            if (items.isEmpty()) {
                readyMessage.setText("Add at least one item before continuing.");
                return;
            }
            if (selectedRestaurant == null) {
                readyMessage.setText("Open this screen from a restaurant to review a real order.");
                return;
            }
            if (deliverySelected && (customerLatitude == null || customerLongitude == null)) {
                readyMessage.setText("Please choose your delivery location on the map.");
                addressField.requestFocusInWindow();
                return;
            }
            if (deliverySelected && (selectedRestaurant == null ||
                    !Services.LocationService.valid(selectedRestaurant.getLocationX(), selectedRestaurant.getLocationY()))) {
                readyMessage.setText("Restaurant location is not set. Ask the manager to select it on the map.");
                return;
            }
            readyMessage.setText("");
            List<Domain.OrderItem> checkoutItems = new ArrayList<>();
            for (OrderItem item : items) {
                if (item.menuItem != null) {
                    checkoutItems.add(new Domain.OrderItem(item.menuItem, item.quantity));
                }
            }
            if (checkoutItems.isEmpty()) {
                readyMessage.setText("No valid menu items were selected.");
                return;
            }
            setVisible(false);
            new OrderSummary(selectedRestaurant, checkoutItems,
                    addressField.getText(), deliverySelected,
                    (String) deliveryTime.getSelectedItem(),
                    (String) handoff.getSelectedItem(), instructions.getText(),
                    promoApplied, orderRepository, () -> setVisible(true), onRestaurants,
                    customerLatitude, customerLongitude);
        });
        panel.add(review);
        panel.add(Box.createVerticalStrut(7));
        panel.add(readyMessage);
        return panel;
    }
    private JPanel amountRow(String title, JLabel amount) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(text(title, 11, Font.PLAIN, MUTED), BorderLayout.WEST);
        row.add(amount, BorderLayout.EAST);
        return row;
    }
    private void setFulfillment(boolean delivery) {
        deliverySelected = delivery;
        deliveryButton.setBackground(delivery ? PURPLE : Color.WHITE);
        deliveryButton.setForeground(delivery ? Color.WHITE : DARK);
        pickupButton.setBackground(delivery ? Color.WHITE : PURPLE);
        pickupButton.setForeground(delivery ? DARK : Color.WHITE);
        addressField.setEnabled(delivery);
        handoff.setEnabled(delivery);
        deliveryTime.setEnabled(delivery);
        deliveryFeeValue.setText("$0.00");
        updateTotals();
    }
    private void refreshItems() {
        itemsPanel.removeAll();
        for (OrderItem item : items) {
            itemsPanel.add(createItemRow(item));
        }
        itemsPanel.revalidate();
        itemsPanel.repaint();
        if (cartButton != null) {
            cartButton.setText("Cart · " + quantity());
        }
        itemCountLabel.setText(quantity() + (quantity() == 1 ? " item" : " items"));
    }
    private void updateTotals() {
        double subtotal = 0;
        for (OrderItem item : items) subtotal += item.price * item.quantity;
        double delivery = deliverySelected && customerLatitude != null && selectedRestaurant != null
                && Services.LocationService.valid(selectedRestaurant.getLocationX(), selectedRestaurant.getLocationY())
                ? Services.LocationService.fee(Services.LocationService.distanceKm(
                        selectedRestaurant.getLocationX(), selectedRestaurant.getLocationY(),
                        customerLatitude, customerLongitude)) : 0;
        double service = deliverySelected ? 1.50 : 0;
        double tax = subtotal * 0.0889;
        double discount = promoApplied ? 5.00 : 0;
        double total = Math.max(0, subtotal + delivery + service + tax - discount);
        subtotalValue.setText(String.format("$%.2f", subtotal));
        totalItemsValue.setText(String.format("$%.2f", subtotal));
        // Estimate preparation + travel using approximate straight-line distance.
        // This is not a live traffic or road-routing estimate.
        String estimate = "Choose delivery location for estimate";
        if (!deliverySelected) {
            estimate = "Pickup · approximately 15–25 min";
        } else if (customerLatitude != null && customerLongitude != null && selectedRestaurant != null
                && Services.LocationService.valid(selectedRestaurant.getLocationX(), selectedRestaurant.getLocationY())) {
            double km = Services.LocationService.distanceKm(
                    selectedRestaurant.getLocationX(), selectedRestaurant.getLocationY(),
                    customerLatitude, customerLongitude);
            int minutes = 20 + 5 + (int) Math.ceil(km / 20.0 * 60.0);
            estimate = "As soon as possible · " + Math.max(10, minutes - 5)
                    + "–" + (minutes + 5) + " min (approx.)";
        }
        // Keep the user's scheduling selection if they chose it.
        boolean scheduled = deliveryTime.getSelectedIndex() == 1;
        deliveryTime.setModel(new DefaultComboBoxModel<String>(
                new String[] {estimate, "Schedule for later"}));
        if (scheduled) deliveryTime.setSelectedIndex(1);
        deliveryFeeValue.setText(String.format("$%.2f", delivery));
        serviceFeeValue.setText(String.format("$%.2f", service));
        taxValue.setText(String.format("$%.2f", tax));
        promoValue.setText(String.format("−$%.2f", discount));
        totalValue.setText(String.format("$%.2f", total));
        if (cartButton != null) {
            cartButton.setText("Cart · " + quantity());
        }
    }
    private int quantity() {
        int count = 0;
        for (OrderItem item : items) count += item.quantity;
        return count;
    }
    private void seedItems() {
        items.add(new OrderItem("Margherita pizza", "12-inch · Classic crust", 18.00, 1));
        items.add(new OrderItem("Garlic bread", "4 pieces · Extra garlic butter", 7.00, 1));
        items.add(new OrderItem("Classic tiramisu", "Single serving", 10.00, 1));
    }
    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(20, 20, 20, 20)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
    private JButton choiceButton(String title, boolean selected) {
        JButton b = new JButton(title);
        b.setFont(new Font("Georgia", Font.PLAIN, 11));
        b.setFocusPainted(false);
        b.setBorder(new LineBorder(selected ? PURPLE : BORDER, 1, true));
        b.setBackground(selected ? PURPLE : Color.WHITE);
        b.setForeground(selected ? Color.WHITE : DARK);
        return b;
    }
    private JButton smallButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Georgia", Font.BOLD, 13));
        b.setForeground(PURPLE);
        b.setBackground(LILAC);
        b.setBorder(new EmptyBorder(3, 8, 3, 8));
        b.setFocusPainted(false);
        return b;
    }
    private JButton iconButton(String title, Feather feather) {
        JButton b = new JButton(title, icon(feather, 14, PURPLE));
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
    private static JLabel valueLabel(String value, int size, int style) {
        return text(value, size, style, DARK);
    }
    private static class OrderItem {
        final String name;
        final String description;
        final double price;
        int quantity;
        final String initials;
        final Color photoColor;
        final MenuItem menuItem;
        OrderItem(String name, String description, double price, int quantity) {
            this(name, description, price, quantity, null);
        }
        OrderItem(String name, String description, double price, int quantity, MenuItem menuItem) {
            this.menuItem = menuItem;
            this.name = name;
            this.description = description;
            this.price = price;
            this.quantity = quantity;
            this.initials = name.substring(0, 1).toUpperCase();
            this.photoColor = name.toLowerCase().contains("pizza")
                    ? new Color(247, 211, 180)
                    : name.toLowerCase().contains("bread")
                    ? new Color(232, 190, 140) : new Color(237, 194, 211);
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();
            new CreateOrder();
        });
    }
}
