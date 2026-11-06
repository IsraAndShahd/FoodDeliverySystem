package Presentation;
import Persistence.RestaurantRepository;
import Persistence.MenuRepository;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import Domain.Order;
import Domain.OrderItem;
import Domain.OrderStatus;
import Persistence.OrderRepository;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import com.formdev.flatlaf.FlatLightLaf;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.swing.FontIcon;
/**
 * Standalone Violet My Orders screen.
 * Uses preview data until connected to the order repository.
 */
public class MyOrders extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color PURPLE = new Color(115, 53, 232);
    private static final Color DARK = new Color(33, 20, 66);
    private static final Color MUTED = new Color(128, 118, 143);
    private static final Color BG = new Color(248, 246, 252);
    private static final Color BORDER = new Color(234, 228, 241);
    private static final Color LILAC = new Color(239, 231, 252);
    private static final Color GREEN = new Color(46, 128, 98);
    private static final Color PEACH = new Color(255, 240, 230);
    private final List<OrderPreview> orders = new ArrayList<OrderPreview>();
    private final JPanel ordersList = new JPanel();
    private final JPanel activeOrderHolder = new JPanel();
    private final OrderRepository repository;
    private final RestaurantRepository restaurantRepository;
    private final MenuRepository menuRepository;
    private final String customerName;
    private final JFrame previousScreen;
    private final java.util.Map<String, Order> realOrders = new java.util.HashMap<>();
    private String expandedTrackingOrderId;
    private final javax.swing.Timer trackingRefreshTimer;
    private String activeFilter = "All orders";
    private String activePeriod = "Last 3 months";
    public MyOrders() {
        this(null, null, null);
    }
    public MyOrders(OrderRepository repository, String customerName, JFrame previousScreen) {
        this(repository, customerName, previousScreen, null, null);
    }
    private Runnable onRestaurants;
    public MyOrders(OrderRepository repository, String customerName, JFrame previousScreen,
                    Runnable onRestaurants) {
        this(repository, customerName, previousScreen, null, null);
        this.onRestaurants = onRestaurants;
    }
    public MyOrders(OrderRepository repository, String customerName, JFrame previousScreen,
                    RestaurantRepository restaurantRepository, MenuRepository menuRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuRepository = menuRepository;
        this.repository = repository;
        this.trackingRefreshTimer = new javax.swing.Timer(1500, e -> {
            if (this.repository != null && isVisible() && expandedTrackingOrderId != null) {
                loadSavedOrders();
                refreshOrders();
            }
        });
        this.customerName = customerName;
        this.previousScreen = previousScreen;
        setTitle("Violet | My orders");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 720));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        if (repository == null) addPreviewOrders();
        else loadSavedOrders();
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(createNavigation(), BorderLayout.NORTH);
        root.add(createContent(), BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);
        setContentPane(root);
        refreshOrders();
        trackingRefreshTimer.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) {
                trackingRefreshTimer.stop();
            }
        });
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
        brand.add(label("violet", 24, Font.BOLD, DARK));
        JPanel address = new JPanel();
        address.setOpaque(false);
        address.setLayout(new BoxLayout(address, BoxLayout.Y_AXIS));
        address.add(label("DELIVER TO HOME", 9, Font.PLAIN, MUTED));
        JPanel addressLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        addressLine.setOpaque(false);
        addressLine.add(new JLabel(icon(Feather.MAP_PIN, 14, PURPLE)));
        addressLine.add(label("Address added at checkout", 12, Font.BOLD, DARK));
        address.add(addressLine);
        left.add(brand);
        left.add(address);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 2));
        right.setOpaque(false);
        JLabel restaurantsLink = label("Restaurants", 12, Font.PLAIN, MUTED);
        restaurantsLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        restaurantsLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                returnToRestaurants();
            }
        });
        right.add(restaurantsLink);
        right.add(label("My orders", 12, Font.BOLD, PURPLE));
        right.add(label("Help", 12, Font.PLAIN, MUTED));
        JButton cart = iconButton("Cart · 0", Feather.SHOPPING_BAG);
        cart.setBackground(LILAC);
        cart.setBorder(new EmptyBorder(8, 12, 8, 12));
        right.add(cart);
        JLabel profile = label(UserLogin.getLoggedInCustomerInitials(), 12, Font.BOLD, DARK);
        profile.setOpaque(true);
        profile.setBackground(PEACH);
        profile.setHorizontalAlignment(SwingConstants.CENTER);
        profile.setPreferredSize(new Dimension(36, 36));
        right.add(profile);
        nav.add(left, BorderLayout.WEST);
        nav.add(right, BorderLayout.EAST);
        return nav;
    }
    private void returnToRestaurants() {
        if (previousScreen != null) {
            dispose();
            previousScreen.setVisible(true);
        } else if (onRestaurants != null) {
            dispose();
            onRestaurants.run();
        } else if (restaurantRepository != null && menuRepository != null) {
            dispose();
            new RestaurantList(restaurantRepository, menuRepository, repository);
        }
    }
    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG);
        JPanel page = new JPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(25, 38, 28, 38));
        JLabel title = label("My orders", 30, Font.BOLD, DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(title);
        JButton back = new JButton("← Back to restaurants");
        back.setForeground(PURPLE);
        back.setContentAreaFilled(false);
        back.setBorderPainted(false);
        back.setFocusPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(e -> returnToRestaurants());
        page.add(back);
        page.add(Box.createVerticalStrut(18));
        page.add(createToolbar());
        page.add(Box.createVerticalStrut(22));
        JLabel activeTitle = label("Active order", 21, Font.BOLD, DARK);
        activeTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(activeTitle);
        page.add(Box.createVerticalStrut(12));
        activeOrderHolder.setOpaque(false);
        activeOrderHolder.setLayout(new BoxLayout(activeOrderHolder, BoxLayout.Y_AXIS));
        activeOrderHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(activeOrderHolder);
        page.add(Box.createVerticalStrut(22));
        JPanel pastHeading = new JPanel(new BorderLayout());
        pastHeading.setOpaque(false);
        pastHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        pastHeading.add(label("Past orders", 21, Font.BOLD, DARK), BorderLayout.WEST);
        pastHeading.add(label("Your recent orders", 11, Font.PLAIN, MUTED), BorderLayout.EAST);
        page.add(pastHeading);
        page.add(Box.createVerticalStrut(12));
        ordersList.setOpaque(false);
        ordersList.setLayout(new BoxLayout(ordersList, BoxLayout.Y_AXIS));
        ordersList.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(ordersList);
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        content.add(scroll, BorderLayout.CENTER);
        return content;
    }
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        filters.setOpaque(false);
        filters.add(filterButton("All orders"));
        filters.add(filterButton("Active orders"));
        filters.add(filterButton("Past orders"));
        JButton period = new JButton(activePeriod + "  ▾");
        period.setFont(new Font("Georgia", Font.PLAIN, 11));
        period.setForeground(DARK);
        period.setBackground(Color.WHITE);
        period.setBorder(new LineBorder(BORDER, 1, true));
        period.setFocusPainted(false);
        period.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        period.addActionListener(e -> {
            activePeriod = activePeriod.equals("Last 3 months") ? "All time" : "Last 3 months";
            period.setText(activePeriod + "  ▾");
            refreshOrders();
        });
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(period, BorderLayout.EAST);
        return toolbar;
    }
    private JButton filterButton(String text) {
        JButton b = new JButton(text);
        boolean selected = text.equals(activeFilter) ||
                (text.startsWith("Active") && activeFilter.equals("Active orders")) ||
                (text.equals("Past orders") && activeFilter.equals("Past orders"));
        b.setFont(new Font("Georgia", Font.PLAIN, 11));
        b.setForeground(selected ? Color.WHITE : DARK);
        b.setBackground(selected ? PURPLE : Color.WHITE);
        b.setBorder(new LineBorder(selected ? PURPLE : BORDER, 1, true));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(b.getBorder(), new EmptyBorder(5, 8, 5, 8)));
        b.addActionListener(e -> {
            activeFilter = text.startsWith("Active") ? "Active orders" : text;
            refreshOrders();
        });
        return b;
    }
    private JPanel createActiveOrderCard(OrderPreview order) {
        JPanel card = cardPanel();
        card.setLayout(new BorderLayout(20, 0));
        JPanel foodTile = foodTile("🍕", new Color(247, 211, 184));
        foodTile.setPreferredSize(new Dimension(190, 160));
        addSavedRestaurantImage(foodTile, order.id, 190, 160);
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JPanel restaurant = new JPanel();
        restaurant.setOpaque(false);
        restaurant.setLayout(new BoxLayout(restaurant, BoxLayout.Y_AXIS));
        restaurant.add(label(order.restaurant, 22, Font.BOLD, DARK));
        restaurant.add(label(order.id + " · " + order.date + " · " + order.itemsCount + " items",
                10, Font.PLAIN, MUTED));
        heading.add(restaurant, BorderLayout.WEST);
        heading.add(pill(order.status, PURPLE), BorderLayout.EAST);
        JPanel arrival = new JPanel(new BorderLayout());
        arrival.setOpaque(false);
        JPanel eta = new JPanel();
        eta.setOpaque(false);
        eta.setLayout(new BoxLayout(eta, BoxLayout.Y_AXIS));
        eta.add(label("ESTIMATED ARRIVAL", 9, Font.PLAIN, MUTED));
        eta.add(label(order.eta, 23, Font.BOLD, PURPLE));
        arrival.add(eta, BorderLayout.WEST);
        arrival.add(label(order.total, 21, Font.BOLD, DARK), BorderLayout.EAST);
        JPanel progress = new JPanel(new GridLayout(1, 4, 6, 0));
        progress.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            JPanel segment = new JPanel();
            segment.setBackground(i < 3 ? PURPLE : LILAC);
            segment.setPreferredSize(new Dimension(10, 5));
            progress.add(segment);
        }
        JPanel actionRow = new JPanel(new BorderLayout(10, 0));
        actionRow.setOpaque(false);
        actionRow.add(label("Sam is bringing your favorites to your door.", 10, Font.PLAIN, MUTED),
                BorderLayout.CENTER);
        JButton track = primaryButton("Track order", Feather.ARROW_RIGHT);
        track.addActionListener(e -> {
            expandedTrackingOrderId = order.id.equals(expandedTrackingOrderId) ? null : order.id;
            refreshOrders();
        });
        track.setText(order.id.equals(expandedTrackingOrderId) ? "Hide tracking" : "Track order");
        actionRow.add(track, BorderLayout.EAST);
        details.add(heading);
        details.add(Box.createVerticalStrut(12));
        details.add(arrival);
        details.add(Box.createVerticalStrut(12));
        details.add(progress);
        details.add(Box.createVerticalStrut(12));
        details.add(actionRow);
        if (order.id.equals(expandedTrackingOrderId)) {
            details.add(Box.createVerticalStrut(14));
            details.add(createTrackingPanel(realOrders.get(order.id)));
        }
        card.add(fixedThumbnail(foodTile, 190, 160), BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        return card;
    }
    private JPanel createPastOrderCard(final OrderPreview order) {
        JPanel card = cardPanel();
        card.setLayout(new BorderLayout(18, 0));
        JPanel thumbnail = foodTile(order.emoji, order.tileColor);
        thumbnail.setPreferredSize(new Dimension(150, 120));
        addSavedRestaurantImage(thumbnail, order.id, 150, 120);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(label(order.restaurant, 17, Font.BOLD, DARK));
        info.add(Box.createVerticalStrut(4));
        info.add(label(order.id + " · " + order.date, 10, Font.PLAIN, MUTED));
        info.add(Box.createVerticalStrut(5));
        info.add(label(order.itemsCount + " items · " + order.itemSummary, 10, Font.PLAIN, MUTED));
        JPanel total = new JPanel();
        total.setOpaque(false);
        total.setLayout(new BoxLayout(total, BoxLayout.Y_AXIS));
        total.add(label(order.total, 17, Font.BOLD, DARK));
        total.add(Box.createVerticalStrut(7));
        total.add(label(order.status.equalsIgnoreCase("CANCELLED") ? "Cancelled" : "✓ Delivered",
                10, Font.PLAIN, order.status.equalsIgnoreCase("CANCELLED") ? MUTED : GREEN));
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        JButton again = outlineButton("Order again");
        again.addActionListener(e -> {
            again.setText("Added to cart ✓");
            again.setForeground(GREEN);
        });
        JButton view = new JButton("View details");
        view.setFont(new Font("Georgia", Font.PLAIN, 10));
        view.setForeground(PURPLE);
        view.setBorder(null);
        view.setContentAreaFilled(false);
        view.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        view.setAlignmentX(Component.CENTER_ALIGNMENT);
        view.addActionListener(e -> openOrderDetails(order));
        actions.add(again);
        actions.add(Box.createVerticalStrut(5));
        actions.add(view);
        JPanel right = new JPanel(new BorderLayout(15, 0));
        right.setOpaque(false);
        right.add(total, BorderLayout.WEST);
        right.add(actions, BorderLayout.EAST);
        card.add(fixedThumbnail(thumbnail, 150, 120), BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }
    private void refreshOrders() {
        activeOrderHolder.removeAll();
        ordersList.removeAll();
        int activeCount = 0;
        int pastCount = 0;
        for (OrderPreview order : orders) {
            if (order.active) {
                activeCount++;
                if (!"Past orders".equals(activeFilter)) {
                    JPanel card = createActiveOrderCard(order);
                    card.setAlignmentX(Component.LEFT_ALIGNMENT);
                    activeOrderHolder.add(card);
                    activeOrderHolder.add(Box.createVerticalStrut(12));
                }
            } else {
                pastCount++;
                if (!"Active orders".equals(activeFilter)) {
                    JPanel card = createPastOrderCard(order);
                    card.setAlignmentX(Component.LEFT_ALIGNMENT);
                    ordersList.add(card);
                    ordersList.add(Box.createVerticalStrut(10));
                }
            }
        }
        if (activeCount == 0 && !"Past orders".equals(activeFilter)) {
            activeOrderHolder.add(label("No active orders yet.", 12, Font.PLAIN, MUTED));
        }
        if (pastCount == 0 && !"Active orders".equals(activeFilter)) {
            ordersList.add(label("Completed and cancelled orders will appear here.",
                    12, Font.PLAIN, MUTED));
        }
        activeOrderHolder.revalidate();
        activeOrderHolder.repaint();
        ordersList.revalidate();
        ordersList.repaint();
    }
    private JPanel createTrackingPanel(Order order) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(12, 16, 12, 16)));
        panel.add(label("ORDER PROGRESS", 11, Font.BOLD, DARK));
        panel.add(Box.createVerticalStrut(10));
        if (order == null) {
            panel.add(label("Tracking is available for saved orders.", 11, Font.PLAIN, MUTED));
            return panel;
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            panel.add(label("This order was cancelled.", 12, Font.PLAIN, MUTED));
            return panel;
        }
        OrderStatus[] steps = {OrderStatus.PENDING, OrderStatus.CONFIRMED,
                OrderStatus.PREPARING, OrderStatus.READY,
                OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED};
        int current = java.util.Arrays.asList(steps).indexOf(order.getStatus());
        for (int i = 0; i < steps.length; i++) {
            JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
            line.setOpaque(false);
            boolean reached = i <= current;
            line.add(label(reached ? "●" : "○", 13, Font.BOLD, reached ? PURPLE : MUTED));
            line.add(label(steps[i].toString(), 12,
                    i == current ? Font.BOLD : Font.PLAIN, reached ? DARK : MUTED));
            panel.add(line);
        }
        panel.add(Box.createVerticalStrut(6));
        panel.add(label("Updates reflect the current saved order status.",
                10, Font.PLAIN, MUTED));
        return panel;
    }
    private void openOrderDetails(OrderPreview order) {
        Order selected = realOrders.get(order.id);
        if (selected == null) return; // Preview cards have no persisted order.
        setVisible(false);
        new OrderDetails(selected, this);
    }
    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(17, 38, 17, 38)));
        footer.add(label("© 2026 violet · A little joy, delivered.", 10, Font.PLAIN, MUTED),
                BorderLayout.WEST);
        footer.add(label("Help center       Privacy       Terms", 10, Font.PLAIN, MUTED),
                BorderLayout.EAST);
        return footer;
    }
    // BorderLayout stretches WEST components to the height of the entire card.
    // Keep the thumbnail at its intended size instead of stretching the picture.
    private JPanel fixedThumbnail(JPanel image, int width, int height) {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(width, height));
        image.setPreferredSize(new Dimension(width, height));
        wrapper.add(image);
        return wrapper;
    }
    private void addSavedRestaurantImage(JPanel tile, String orderId, int width, int height) {
        Order savedOrder = realOrders.get(orderId);
        if (savedOrder == null || savedOrder.getRestaurant() == null) return;
        ImageIcon savedImage = ImageManager.icon("restaurants", savedOrder.getRestaurant().getId(), 600, 600);
        if (savedImage == null) return;
        tile.removeAll();
        tile.setLayout(new BorderLayout());
        tile.add(new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics graphics) {
                super.paintComponent(graphics);
                java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
                g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                int iw = savedImage.getIconWidth();
                int ih = savedImage.getIconHeight();
                if (iw > 0 && ih > 0) {
                    double scale = Math.min((double) getWidth() / iw, (double) getHeight() / ih);
                    int w = (int) Math.ceil(iw * scale);
                    int h = (int) Math.ceil(ih * scale);
                    g.drawImage(savedImage.getImage(), (getWidth() - w) / 2,
                            (getHeight() - h) / 2, w, h, null);
                }
                g.dispose();
            }
        }, BorderLayout.CENTER);
    }
    private JPanel foodTile(String emoji, Color background) {
        JPanel tile = new JPanel(new BorderLayout());
        tile.setBackground(background);
        JLabel illustration = new JLabel(emoji, SwingConstants.CENTER);
        illustration.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 39));
        tile.add(illustration, BorderLayout.CENTER);
        return tile;
    }
    private JLabel pill(String text, Color color) {
        JLabel p = label(text, 10, Font.BOLD, Color.WHITE);
        p.setOpaque(true);
        p.setBackground(color);
        p.setBorder(new EmptyBorder(7, 13, 7, 13));
        return p;
    }
    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(16, 18, 16, 18)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
    private JButton primaryButton(String title, Feather feather) {
        JButton b = new JButton(title, icon(feather, 13, Color.WHITE));
        b.setFont(new Font("Georgia", Font.BOLD, 11));
        b.setForeground(Color.WHITE);
        b.setBackground(PURPLE);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    private JButton outlineButton(String title) {
        JButton b = new JButton(title);
        b.setFont(new Font("Georgia", Font.BOLD, 10));
        b.setForeground(PURPLE);
        b.setBackground(Color.WHITE);
        b.setBorder(new LineBorder(BORDER, 1, true));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(130, 34));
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
        FontIcon icon = FontIcon.of(feather, size);
        icon.setIconColor(color);
        return icon;
    }
    private static JLabel label(String value, int size, int style, Color color) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("Georgia", style, size));
        label.setForeground(color);
        return label;
    }
    private void loadSavedOrders() {
        orders.clear();
        realOrders.clear();
        List<Order> saved = repository.findAll();
        for (int i = saved.size() - 1; i >= 0; i--) {
            Order order = saved.get(i);
            if (customerName != null && !customerName.equals(order.getCustomerName())) continue;
            String id = "#VL-" + order.getId();
            boolean active = order.getStatus() != OrderStatus.DELIVERED
                    && order.getStatus() != OrderStatus.CANCELLED;
            StringBuilder summary = new StringBuilder();
            for (OrderItem item : order.getOrderItems()) {
                if (summary.length() > 0) summary.append(", ");
                summary.append(item.getItem().getName());
            }
            orders.add(new OrderPreview(order.getRestaurant().getName(), id,
                    "Order #" + order.getId(), String.valueOf(order.getItemCount()),
                    String.format(java.util.Locale.US, "$%.2f", order.calculateSubtotal()),
                    order.getStatus().toString(), "Status: " + order.getStatus(), active,
                    summary.toString(), "🍽", LILAC));
            realOrders.put(id, order);
        }
    }
    private void addPreviewOrders() {
        orders.add(new OrderPreview("Bella Napoli", "#VL-10482", "Today, 12:10 PM",
                "3", "$40.10", "On the way", "12:35–12:45 PM", true,
                "Margherita pizza, Garlic bread, Classic tiramisu",
                "🍕", new Color(247, 211, 184)));
        orders.add(new OrderPreview("Green & Grain", "#VL-10391", "Oct 28, 2026 · 12:32 PM",
                "2", "$29.80", "Delivered", "", false,
                "Salmon poke bowl, Matcha latte",
                "🥗", new Color(194, 216, 180)));
        orders.add(new OrderPreview("The Burger Club", "#VL-10264", "Oct 24, 2026 · 7:15 PM",
                "3", "$32.45", "Delivered", "", false,
                "Classic burger, Fries, Lemonade",
                "🍔", new Color(235, 190, 139)));
        orders.add(new OrderPreview("Bella Napoli", "#VL-10158", "Oct 19, 2026 · 6:40 PM",
                "2", "$30.22", "Delivered", "", false,
                "Margherita pizza, Garlic bread",
                "🍕", new Color(247, 211, 184)));
    }
    private static class OrderPreview {
        final String restaurant, id, date, itemsCount, total, status, eta, itemSummary;
        final boolean active;
        final String emoji;
        final Color tileColor;
        OrderPreview(String restaurant, String id, String date, String itemsCount,
                String total, String status, String eta, boolean active,
                String itemSummary, String emoji, Color tileColor) {
            this.restaurant = restaurant;
            this.id = id;
            this.date = date;
            this.itemsCount = itemsCount;
            this.total = total;
            this.status = status;
            this.eta = eta;
            this.active = active;
            this.itemSummary = itemSummary;
            this.emoji = emoji;
            this.tileColor = tileColor;
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();
            new MyOrders();
        });
    }
}
