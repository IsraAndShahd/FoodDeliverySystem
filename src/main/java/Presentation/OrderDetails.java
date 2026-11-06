package Presentation;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

import Domain.Order;
import Domain.OrderItem;
import com.formdev.flatlaf.FlatLightLaf;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.swing.FontIcon;

/**
 * Standalone Violet Order Details screen.
 * Preview content is sample data; connect it to the order service later.
 */
public class OrderDetails extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color PURPLE = new Color(115, 53, 232);
    private static final Color DARK = new Color(33, 20, 66);
    private static final Color MUTED = new Color(128, 118, 143);
    private static final Color BG = new Color(248, 246, 252);
    private static final Color BORDER = new Color(234, 228, 241);
    private static final Color LILAC = new Color(239, 231, 252);
    private static final Color GREEN = new Color(46, 128, 98);
    private static final Color PEACH = new Color(255, 240, 230);

    private JLabel feedback;
    private final Order order;
    private final JFrame previousScreen;

    public OrderDetails(Order order, JFrame previousScreen) {
        this.order = order;
        this.previousScreen = previousScreen;
        initialize();
    }

    public OrderDetails() {
        this.order = null;
        this.previousScreen = null;
        initialize();
    }

    private void initialize() {
        setTitle("Violet | Order details");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 760));
        setSize(1440, 900);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(createNavigation(), BorderLayout.NORTH);
        root.add(createPage(), BorderLayout.CENTER);
        setContentPane(root);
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
        addressLine.add(label(order == null ? "Preview address" : (order.getDeliveryAddress().isEmpty() ? "Pickup" : order.getDeliveryAddress()), 12, Font.BOLD, DARK));
        address.add(addressLine);
        left.add(brand);
        left.add(address);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 2));
        right.setOpaque(false);
        right.add(label("Restaurants", 12, Font.PLAIN, MUTED));
        right.add(label("My orders", 12, Font.BOLD, PURPLE));
        right.add(label("Help", 12, Font.PLAIN, MUTED));
        JButton cart = iconButton("Cart", Feather.SHOPPING_BAG);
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

    private JComponent createPage() {
        JPanel page = new JPanel();
        page.setBackground(BG);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(24, 38, 22, 38));

        JPanel heading = new JPanel(new BorderLayout(20, 0));
        heading.setOpaque(false);
        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));
        JButton back = textButton("←  Back to my orders", PURPLE);
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(e -> {
            if (previousScreen != null) { dispose(); previousScreen.setVisible(true); }
            else dispose();
        });
        headingText.add(back);
        headingText.add(Box.createVerticalStrut(5));
        headingText.add(label("Order details", 30, Font.BOLD, DARK));
        headingText.add(Box.createVerticalStrut(3));
        headingText.add(label(order == null ? "Order #VL-10482  ·  Preview" : "Order #VL-" + order.getId() + "  ·  " + order.getStatus(), 12, Font.PLAIN, MUTED));
        heading.add(headingText, BorderLayout.CENTER);
        JButton help = outlineButton("Get help", Feather.MESSAGE_CIRCLE);
        help.addActionListener(e -> showFeedback("Help support will be connected later."));
        JPanel helpHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        helpHolder.setOpaque(false);
        helpHolder.add(help);
        heading.add(helpHolder, BorderLayout.EAST);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        page.add(heading);
        page.add(Box.createVerticalStrut(18));

        JPanel eta = new JPanel();
        eta.setLayout(new BoxLayout(eta, BoxLayout.Y_AXIS));
        eta.setBackground(LILAC);
        eta.setBorder(new EmptyBorder(18, 22, 18, 22));
        eta.setAlignmentX(Component.LEFT_ALIGNMENT);
        eta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        eta.add(label(order == null ? "12:35–12:45 PM" : order.getStatus().toString(), 29, Font.BOLD, DARK));
        eta.add(Box.createVerticalStrut(5));
        eta.add(label(order == null ? "Sample delivery update" : "Order from " + order.getRestaurant().getName(), 12, Font.PLAIN, MUTED));
        page.add(eta);
        page.add(Box.createVerticalStrut(14));

        JPanel timeline = createTimeline();
        timeline.setAlignmentX(Component.LEFT_ALIGNMENT);
        timeline.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        page.add(timeline);
        page.add(Box.createVerticalStrut(18));

        JPanel columns = new JPanel(new GridBagLayout());
        columns.setOpaque(false);
        columns.setAlignmentX(Component.LEFT_ALIGNMENT);
        columns.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0; gc.fill = GridBagConstraints.BOTH; gc.anchor = GridBagConstraints.NORTH;
        gc.weighty = 1;
        gc.gridx = 0; gc.weightx = 2.12; gc.insets = new Insets(0, 0, 0, 12);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        left.add(createItemsPanel());
        left.add(Box.createVerticalStrut(14));
        left.add(createAddressPanel());
        columns.add(left, gc);

        gc.gridx = 1; gc.weightx = 1; gc.insets = new Insets(0, 12, 0, 0);
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        right.add(createCourierPanel());
        right.add(Box.createVerticalStrut(14));
        right.add(createReceiptPanel());
        columns.add(right, gc);
        page.add(columns);

        feedback = label(" ", 11, Font.PLAIN, GREEN);
        feedback.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(Box.createVerticalStrut(8));
        page.add(feedback);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private JPanel createTimeline() {
        JPanel panel = cardPanel();
        panel.setLayout(new GridLayout(1, 4, 12, 0));
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));
        String[] names = {"Order confirmed", "In the kitchen", "On the way", "At your door"};
        String[] times = order == null
                ? new String[]{"12:10 PM", "12:13 PM", "12:27 PM", "12:35–12:45 PM"}
                : new String[]{"", "", "", ""};
        Feather[] icons = {Feather.CHECK, Feather.CLOCK, Feather.TRUCK, Feather.HOME};
        for (int i = 0; i < names.length; i++) {
            JPanel step = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 2));
            step.setOpaque(false);
            JLabel circle = new JLabel(icon(icons[i], 17, i < 3 ? PURPLE : MUTED), SwingConstants.CENTER);
            circle.setOpaque(true);
            circle.setBackground(i < 3 ? LILAC : BG);
            circle.setPreferredSize(new Dimension(38, 38));
            JPanel txt = new JPanel();
            txt.setOpaque(false);
            txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
            txt.add(label(names[i], 11, Font.BOLD, i < 3 ? DARK : MUTED));
            txt.add(Box.createVerticalStrut(3));
            txt.add(label(times[i], 9, Font.PLAIN, MUTED));
            step.add(circle); step.add(txt);
            panel.add(step);
        }
        return panel;
    }

    private JPanel createItemsPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(sectionHeading("Order items", order == null ? "3 items" : order.getItemCount() + " items"));
        panel.add(Box.createVerticalStrut(15));

        JPanel restaurant = new JPanel(new BorderLayout(12, 0));
        restaurant.setOpaque(false);
        JLabel monogram = label("B.", 18, Font.BOLD, new Color(182, 106, 32));
        monogram.setOpaque(true); monogram.setBackground(PEACH);
        monogram.setHorizontalAlignment(SwingConstants.CENTER);
        monogram.setPreferredSize(new Dimension(44, 44));
        restaurant.add(monogram, BorderLayout.WEST);
        JPanel name = new JPanel();
        name.setOpaque(false); name.setLayout(new BoxLayout(name, BoxLayout.Y_AXIS));
        name.add(label(order == null ? "Bella Napoli" : order.getRestaurant().getName(), 15, Font.BOLD, DARK));
        name.add(label(order == null ? "Sample restaurant" : "Restaurant", 10, Font.PLAIN, MUTED));
        restaurant.add(name, BorderLayout.CENTER);
        restaurant.add(label("", 10, Font.BOLD, GREEN), BorderLayout.EAST);
        panel.add(restaurant);
        panel.add(Box.createVerticalStrut(14));
        panel.add(separator());
        panel.add(Box.createVerticalStrut(13));

        if (order != null) {
            for (OrderItem item : order.getOrderItems()) {
                panel.add(itemRow("🍽", item.getItem().getName(), "",
                        String.valueOf(item.getQuantity()),
                        String.format(java.util.Locale.US, "$%.2f", item.getSubtotal())));
                panel.add(Box.createVerticalStrut(12));
            }
        } else {
            panel.add(itemRow("🍕", "Margherita pizza", "Sample item", "1", "$16.00"));
        }
        return panel;
    }

    private JPanel itemRow(String emoji, String title, String desc, String qty, String price) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        JLabel image = label(emoji, 26, Font.PLAIN, DARK);
        image.setOpaque(true); image.setBackground(new Color(250, 246, 239));
        image.setHorizontalAlignment(SwingConstants.CENTER);
        image.setPreferredSize(new Dimension(66, 62));
        row.add(image, BorderLayout.WEST);
        JPanel info = new JPanel();
        info.setOpaque(false); info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(label(title, 12, Font.BOLD, DARK));
        info.add(Box.createVerticalStrut(4));
        info.add(label(desc, 10, Font.PLAIN, MUTED));
        row.add(info, BorderLayout.CENTER);
        JPanel amount = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 18));
        amount.setOpaque(false);
        amount.add(label("× " + qty, 11, Font.PLAIN, MUTED));
        amount.add(label(price, 12, Font.BOLD, DARK));
        row.add(amount, BorderLayout.EAST);
        return row;
    }

    private JPanel createAddressPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(label("Delivery address", 17, Font.BOLD, DARK));
        panel.add(Box.createVerticalStrut(15));
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.add(new JLabel(icon(Feather.MAP_PIN, 19, PURPLE)), BorderLayout.WEST);
        JPanel text = new JPanel();
        text.setOpaque(false); text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(label("Home", 12, Font.BOLD, DARK));
        text.add(Box.createVerticalStrut(4));
        text.add(label(order == null ? "24 Maple Street, Brooklyn, NY 11201" : (order.getDeliveryAddress().isEmpty() ? "Pickup at restaurant" : order.getDeliveryAddress()), 11, Font.PLAIN, MUTED));
        text.add(Box.createVerticalStrut(3));
        text.add(label(order == null ? "Leave at the door · Ring the bell" : "", 10, Font.PLAIN, MUTED));
        row.add(text, BorderLayout.CENTER);
        panel.add(row);
        return panel;
    }

    private JPanel createCourierPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(label("Your courier", 17, Font.BOLD, DARK));
        panel.add(Box.createVerticalStrut(15));
        JPanel courier = new JPanel(new BorderLayout(10, 0));
        courier.setOpaque(false);
        JLabel avatar = label("S", 18, Font.BOLD, DARK);
        avatar.setOpaque(true); avatar.setBackground(LILAC);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(44, 44));
        courier.add(avatar, BorderLayout.WEST);
        JPanel details = new JPanel();
        details.setOpaque(false); details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(label(order == null ? "Sam" :
                (order.getDriver() == null ? "Not assigned yet" : order.getDriver().getName()),
                13, Font.BOLD, DARK));
        details.add(label("Your delivery partner", 10, Font.PLAIN, MUTED));
        courier.add(details, BorderLayout.CENTER);
        panel.add(courier);
        panel.add(Box.createVerticalStrut(12));
        JLabel rating = label("★  4.9  ·  Friendly and reliable", 10, Font.PLAIN, MUTED);
        rating.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (order == null) panel.add(rating);
        return panel;
    }

    private JPanel createReceiptPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(label("Price breakdown", 17, Font.BOLD, DARK));
        panel.add(Box.createVerticalStrut(15));
        addAmount(panel, "Items subtotal", order == null ? "$29.50" :
                String.format(java.util.Locale.US, "$%.2f", order.calculateSubtotal()));
        if (order != null) {
            addAmount(panel, "Delivery fee", order.getDeliveryAddress().isEmpty() ? "$0.00" : "$2.49 (flat fee)");
        } else {
            addAmount(panel, "Delivery fee", "$2.50");
            addAmount(panel, "Service fee", "$1.50");
            addAmount(panel, "Tax", "$2.36");
        }
        panel.add(Box.createVerticalStrut(8));
        panel.add(separator());
        panel.add(Box.createVerticalStrut(10));
        JPanel total = new JPanel(new BorderLayout());
        total.setOpaque(false);
        total.add(label("Total", 14, Font.BOLD, DARK), BorderLayout.WEST);
        total.add(label(order == null ? "$35.86" :
                String.format(java.util.Locale.US, "$%.2f (items only)", order.calculateSubtotal()),
                19, Font.BOLD, PURPLE), BorderLayout.EAST);
        panel.add(total);
        panel.add(Box.createVerticalStrut(14));
        JPanel cash = new JPanel(new BorderLayout(9, 0));
        cash.setOpaque(true); cash.setBackground(new Color(247, 251, 248));
        cash.setBorder(new EmptyBorder(10, 10, 10, 10));
        cash.add(new JLabel(icon(Feather.DOLLAR_SIGN, 17, GREEN)), BorderLayout.WEST);
        JPanel cashText = new JPanel();
        cashText.setOpaque(false); cashText.setLayout(new BoxLayout(cashText, BoxLayout.Y_AXIS));
        cashText.add(label("Cash on delivery", 11, Font.BOLD, DARK));
        cashText.add(label("Payment due when your order arrives", 9, Font.PLAIN, MUTED));
        cash.add(cashText, BorderLayout.CENTER);
        panel.add(cash);
        panel.add(Box.createVerticalStrut(12));
        JButton receipt = outlineButton("Download receipt", Feather.DOWNLOAD);
        receipt.setAlignmentX(Component.LEFT_ALIGNMENT);
        receipt.addActionListener(e -> showFeedback("Receipt download will be connected after order services are integrated."));
        panel.add(receipt);
        return panel;
    }

    private void addAmount(JPanel panel, String name, String amount) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(label(name, 11, Font.PLAIN, MUTED), BorderLayout.WEST);
        row.add(label(amount, 11, Font.PLAIN, DARK), BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        panel.add(row);
        panel.add(Box.createVerticalStrut(5));
    }

    private JPanel sectionHeading(String title, String trailing) {
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(label(title, 17, Font.BOLD, DARK), BorderLayout.WEST);
        heading.add(label(trailing, 10, Font.PLAIN, MUTED), BorderLayout.EAST);
        return heading;
    }

    private JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(18, 18, 18, 18)));
        return panel;
    }

    private JPanel separator() {
        JPanel line = new JPanel();
        line.setBackground(BORDER);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setPreferredSize(new Dimension(1, 1));
        return line;
    }

    private JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Georgia", style, size));
        l.setForeground(color);
        return l;
    }

    private Icon icon(Feather feather, int size, Color color) {
        FontIcon fi = FontIcon.of(feather, size);
        fi.setIconColor(color);
        return fi;
    }

    private JButton iconButton(String text, Feather feather) {
        JButton b = new JButton(text, icon(feather, 15, PURPLE));
        styleButton(b, PURPLE, LILAC, null);
        return b;
    }

    private JButton textButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Georgia", Font.BOLD, 11));
        b.setForeground(color); b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        return b;
    }

    private JButton outlineButton(String text, Feather feather) {
        JButton b = new JButton(text, icon(feather, 15, PURPLE));
        styleButton(b, PURPLE, Color.WHITE, BORDER);
        b.setFont(new Font("Georgia", Font.BOLD, 11));
        b.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(9, 14, 9, 14)));
        return b;
    }

    private void styleButton(JButton b, Color foreground, Color background, Color border) {
        b.setFont(new Font("Georgia", Font.BOLD, 11));
        b.setForeground(foreground); b.setBackground(background);
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (border == null) b.setBorder(new EmptyBorder(8, 12, 8, 12));
        else b.setBorder(new CompoundBorder(new LineBorder(border, 1, true), new EmptyBorder(7, 11, 7, 11)));
    }

    private void showFeedback(String message) {
        if (feedback != null) feedback.setText(message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();
            new OrderDetails();
        });
    }
}
