package Presentation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Domain.MenuItem;
import Domain.Restaurant;
import Persistence.MenuRepository;
import Persistence.OrderRepository;
import Domain.OrderItem;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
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

/** Customer restaurant-menu GUI displaying items from the shared menu repository. */
public class RestaurantMenu extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color PURPLE = new Color(115, 53, 232);
    private static final Color DARK = new Color(33, 20, 66);
    private static final Color MUTED = new Color(128, 118, 143);
    private static final Color BG = new Color(248, 246, 252);
    private static final Color BORDER = new Color(234, 228, 241); 
    private static final Color LILAC = new Color(239, 231, 252);
    private static final Color PEACH = new Color(255, 240, 230);
    private static final String IMAGE_DIR = "images/restaurant-menu/";

    private final Restaurant restaurant;
    private final MenuRepository menuRepository;
    private final OrderRepository orderRepository;
    private final Runnable onBack;
    private final List<Dish> dishes = new ArrayList<Dish>();
    private final Map<Dish, Integer> basket = new LinkedHashMap<Dish, Integer>();
    private final JPanel dishList = new JPanel();
    private final JPanel basketItems = new JPanel();
    private final JLabel basketCount = label("", 12, Font.PLAIN, MUTED);
    private final JLabel subtotalLabel = label("$0.00", 21, Font.BOLD, DARK);
    private JButton cartButton;
    private final JLabel sectionTitle = label("Everyone’s favorites", 21, Font.BOLD, DARK);
    private String selectedCategory = "Popular";

    public RestaurantMenu(Restaurant restaurant, MenuRepository menuRepository) {
        this(restaurant, menuRepository, null, null);
    }

    public RestaurantMenu(Restaurant restaurant, MenuRepository menuRepository, Runnable onBack) {
        this(restaurant, menuRepository, null, onBack);
    }

    private Runnable onRestaurants;

    public RestaurantMenu(Restaurant restaurant, MenuRepository menuRepository,
                          OrderRepository orderRepository, Runnable onBack) {
        this(restaurant, menuRepository, orderRepository, onBack, null);
    }

    public RestaurantMenu(Restaurant restaurant, MenuRepository menuRepository,
                          OrderRepository orderRepository, Runnable onBack,
                          Runnable onRestaurants) {
        this.onRestaurants = onRestaurants;
        this.orderRepository = orderRepository;
        if (restaurant == null || menuRepository == null) {
            throw new IllegalArgumentException("Restaurant and menu repository cannot be null.");
        }

        this.restaurant = restaurant;
        this.menuRepository = menuRepository;
        this.onBack = onBack;

        setTitle("Violet | " + restaurant.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (RestaurantMenu.this.onBack != null) {
                    RestaurantMenu.this.onBack.run();
                }
            }
        });
        setMinimumSize(new Dimension(1050, 720));
        setSize(1440, 900);
        setLocationRelativeTo(null);

        loadMenuItems();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(createNavigation(), BorderLayout.NORTH);
        root.add(createBody(restaurant.getName()), BorderLayout.CENTER);
        setContentPane(root);
        refreshDishes();
        refreshBasket();
        setVisible(true);
    }

    /**
     * Loads the selected restaurant's currently available menu items.
     */
    private void loadMenuItems() {
        dishes.clear();

        for (MenuItem item : menuRepository.findByRestaurantId(restaurant.getId())) {
            if (item.isAvailable()) {
                dishes.add(new Dish(
                        item,
                        item.getName(),
                        "",
                        item.getPrice(),
                        "Popular",
                        "",
                        "",
                        LILAC
                ));
            }
        }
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
        brand.add(label("violet", 24, Font.BOLD, DARK));

        JPanel address = new JPanel();
        address.setOpaque(false);
        address.setLayout(new BoxLayout(address, BoxLayout.Y_AXIS));
        address.add(label("DELIVER TO HOME", 9, Font.PLAIN, MUTED));
        JPanel addressLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        addressLine.setOpaque(false);
        addressLine.add(new JLabel(icon(Feather.MAP_PIN, 14, PURPLE)));
        addressLine.add(label("Add address at checkout", 12, Font.BOLD, DARK));
        address.add(addressLine);
        left.add(brand);
        left.add(address);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 17, 2));
        right.setOpaque(false);
        right.add(label("Restaurants", 12, Font.BOLD, PURPLE));
        right.add(label("My orders", 12, Font.PLAIN, MUTED));
        right.add(label("Help", 12, Font.PLAIN, MUTED));
        cartButton = iconButton("Cart · " + basketQuantity(), Feather.SHOPPING_BAG);
        cartButton.setBackground(LILAC);
        cartButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        right.add(cartButton);
        JLabel profile = label(UserLogin.getLoggedInCustomerInitials(), 12, Font.BOLD, DARK);
        profile.setOpaque(true);
        profile.setBackground(PEACH);
        profile.setHorizontalAlignment(SwingConstants.CENTER);
        profile.setPreferredSize(new Dimension(34, 34));
        right.add(profile);

        nav.add(left, BorderLayout.WEST);
        nav.add(right, BorderLayout.EAST);
        return nav;
    }

    private JPanel createBody(String restaurantName) {
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(12, 38, 16, 38));

        JPanel upper = new JPanel();
        upper.setOpaque(false);
        upper.setLayout(new BoxLayout(upper, BoxLayout.Y_AXIS));
        JPanel crumb = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        crumb.setOpaque(false);

        JButton backButton = new JButton("←  Back to restaurants");
        backButton.setFont(new Font("Georgia", Font.PLAIN, 12));
        backButton.setForeground(PURPLE);
        backButton.setBackground(BG);
        backButton.setBorder(new EmptyBorder(4, 0, 4, 8));
        backButton.setFocusPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> dispose());

        crumb.add(backButton);
        crumb.add(label("Restaurants  /  ", 11, Font.PLAIN, MUTED));
        crumb.add(label(restaurantName, 11, Font.PLAIN, PURPLE));
        crumb.setAlignmentX(Component.LEFT_ALIGNMENT);
        upper.add(crumb);
        upper.add(Box.createVerticalStrut(10));
        upper.add(createCover());
        upper.add(Box.createVerticalStrut(12));
        upper.add(createRestaurantInfo(restaurantName));
        body.add(upper, BorderLayout.NORTH);

        JPanel columns = new JPanel(new BorderLayout(20, 0));
        columns.setOpaque(false);
        columns.add(createMenuColumn(), BorderLayout.CENTER);
        columns.add(createBasket(), BorderLayout.EAST);
        body.add(columns, BorderLayout.CENTER);
        return body;
    }

    private JPanel createCover() {
        JPanel cover = new JPanel(new BorderLayout(12, 0));
        cover.setBackground(PEACH);
        cover.setPreferredSize(new Dimension(100, 104));
        cover.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        cover.setBorder(new EmptyBorder(12, 24, 12, 16));
        JPanel words = new JPanel();
        words.setOpaque(false);
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        JPanel title = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        title.setOpaque(false);
        title.add(label("Made with ", 25, Font.BOLD, DARK));
        title.add(label("amore.", 25, Font.BOLD, PURPLE));
        words.add(Box.createVerticalGlue());
        words.add(title);
        words.add(Box.createVerticalStrut(5));
        words.add(label("Wood-fired pizzas. Family recipes. Your new happy place.", 12, Font.PLAIN, MUTED));
        words.add(Box.createVerticalGlue());
        JLabel photo = imageLabel(IMAGE_DIR + "cover.png", 150, 104);
        photo.setOpaque(true);
        photo.setBackground(new Color(245, 213, 188));
        cover.add(words, BorderLayout.CENTER);
        cover.add(photo, BorderLayout.EAST);
        return cover;
    }

    private JPanel createRestaurantInfo(String restaurantName) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        identity.add(label(restaurantName, 27, Font.BOLD, DARK));
        identity.add(Box.createVerticalStrut(3));
        identity.add(label("★ 4.8 (240+ reviews)    ·    Italian, Pizza, Pasta    ·    1.2 miles away", 11, Font.PLAIN, MUTED));

        JPanel facts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 5));
        facts.setOpaque(false);
        facts.add(fact("25–35 min", "Delivery time"));
        facts.add(fact("$2.49", "Delivery fee"));
        JButton save = iconButton("Save", Feather.HEART);
        save.setBorder(new LineBorder(BORDER, 1, true));
        save.setBackground(Color.WHITE);
        save.addActionListener(e -> {
            boolean saved = "Saved".equals(save.getText());
            save.setText(saved ? "Save" : "Saved");
            save.setIcon(icon(Feather.HEART, 14, saved ? DARK : PURPLE));
        });
        facts.add(save);
        row.add(identity, BorderLayout.WEST);
        row.add(facts, BorderLayout.EAST);
        row.setPreferredSize(new Dimension(100, 62));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        return row;
    }

    private JPanel fact(String value, String caption) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(label(value, 13, Font.BOLD, DARK));
        p.add(label(caption, 10, Font.PLAIN, MUTED));
        return p;
    }

    private JPanel createMenuColumn() {
        JPanel menu = new JPanel(new BorderLayout(0, 9));
        menu.setOpaque(false);
        menu.add(createTabs(), BorderLayout.NORTH);

        JPanel listArea = new JPanel(new BorderLayout(0, 8));
        listArea.setOpaque(false);
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(sectionTitle, BorderLayout.WEST);
        heading.add(label("Made fresh, every time", 11, Font.PLAIN, MUTED), BorderLayout.EAST);
        listArea.add(heading, BorderLayout.NORTH);

        dishList.setOpaque(false);
        dishList.setLayout(new BoxLayout(dishList, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(dishList);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        listArea.add(scroll, BorderLayout.CENTER);
        menu.add(listArea, BorderLayout.CENTER);
        return menu;
    }

    private JPanel createTabs() {
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        tabs.setOpaque(false);
        String[] names = {"Popular", "Pizza", "Pasta", "Sides", "Desserts", "Drinks"};
        for (String name : names) {
            JButton b = new JButton(name);
            styleTab(b, name.equals(selectedCategory));
            b.addActionListener(e -> {
                selectedCategory = name;
                for (Component c : tabs.getComponents()) {
                    JButton tab = (JButton) c;
                    styleTab(tab, tab.getText().equals(selectedCategory));
                }
                refreshDishes();
            });
            tabs.add(b);
        }
        return tabs;
    }

    private JPanel createBasket() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(17, 17, 15, 17)));
        panel.setPreferredSize(new Dimension(285, 100));
        panel.setMinimumSize(new Dimension(250, 100));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = label("Your cart", 20, Font.BOLD, DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        basketCount.setAlignmentX(Component.LEFT_ALIGNMENT);
        basketItems.setOpaque(false);
        basketItems.setLayout(new BoxLayout(basketItems, BoxLayout.Y_AXIS));
        basketItems.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(basketCount);
        panel.add(Box.createVerticalStrut(15));
        panel.add(basketItems);
        panel.add(Box.createVerticalStrut(12));
        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(13));
        JPanel subtotal = new JPanel(new BorderLayout());
        subtotal.setOpaque(false);
        subtotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        subtotal.add(label("Subtotal", 16, Font.BOLD, DARK), BorderLayout.WEST);
        subtotal.add(subtotalLabel, BorderLayout.EAST);
        panel.add(subtotal);
        panel.add(Box.createVerticalGlue());
        JLabel note = label("Delivery fees and taxes calculated at checkout.", 10, Font.PLAIN, MUTED);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(note);
        panel.add(Box.createVerticalStrut(12));
        JButton order = new JButton("Create order", icon(Feather.ARROW_RIGHT, 15, Color.WHITE));
        order.setFont(new Font("Georgia", Font.BOLD, 12));
        order.setForeground(Color.WHITE);
        order.setBackground(PURPLE);
        order.setFocusPainted(false);
        order.setBorder(new EmptyBorder(10, 12, 10, 12));
        order.setAlignmentX(Component.LEFT_ALIGNMENT);
        order.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        order.addActionListener(e -> openCreateOrder());
        panel.add(order);
        return panel;
    }

    /** Opens checkout with the real MenuItems currently in the basket. */
    private void openCreateOrder() {
        if (basket.isEmpty()) {
            basketCount.setForeground(new Color(180, 55, 65));
            basketCount.setText("Please add at least one item to your basket.");
            return;
        }

        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        for (Map.Entry<Dish, Integer> entry : basket.entrySet()) {
            orderItems.add(new OrderItem(entry.getKey().menuItem, entry.getValue()));
        }

        setVisible(false);
        new CreateOrder(restaurant, orderItems, orderRepository,
                () -> setVisible(true), onRestaurants);
    }

    private JPanel createDishCard(Dish dish) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(15, 20, 15, 20)));
        card.setPreferredSize(new Dimension(750, 230));
        card.setMinimumSize(new Dimension(450, 230));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        if (dish.badge.length() > 0) {
            info.add(label(dish.badge, 12, Font.BOLD, PURPLE));
            info.add(Box.createVerticalStrut(2));
        }
        info.add(label(dish.name, 22, Font.BOLD, DARK));
        info.add(Box.createVerticalStrut(2));
        info.add(label(dish.description, 14, Font.PLAIN, MUTED));
        info.add(Box.createVerticalGlue());
        info.add(label(String.format("$%.2f", dish.price), 19, Font.BOLD, DARK));

        JPanel imageAndButton = new JPanel(new BorderLayout(12, 0));
        imageAndButton.setOpaque(false);
        JButton add = new JButton(icon(Feather.PLUS, 23, PURPLE));
        add.setPreferredSize(new Dimension(48, 52));
        add.setBackground(LILAC);
        add.setBorder(null);
        add.setFocusPainted(false);
        add.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        add.addActionListener(e -> {
            Integer old = basket.get(dish);
            basket.put(dish, old == null ? 1 : old + 1);
            refreshBasket();
        });
        JLabel photo = imageLabel(dish.imagePath, 230, 198);
        if (dish.menuItem != null) {
            ImageIcon saved = ImageManager.iconFit("items", dish.menuItem.getId(), 230, 198);
            if (saved != null) photo.setIcon(saved);
        }
        photo.setOpaque(true);
        photo.setBackground(dish.placeholderColor);
        imageAndButton.add(add, BorderLayout.WEST);
        imageAndButton.add(photo, BorderLayout.EAST);
        card.add(info, BorderLayout.CENTER);
        card.add(imageAndButton, BorderLayout.EAST);
        return card;
    }

    private void refreshDishes() {
        dishList.removeAll();
        for (Dish d : dishes) {
            if ("Popular".equals(selectedCategory) || d.category.equals(selectedCategory)) {
                dishList.add(createDishCard(d));
                dishList.add(Box.createVerticalStrut(9));
            }
        }
        sectionTitle.setText("Popular".equals(selectedCategory) ? "Everyone’s favorites" : selectedCategory);
        dishList.revalidate();
        dishList.repaint();
    }

    private void refreshBasket() {
        basketItems.removeAll();
        int count = 0;
        double subtotal = 0;
        for (Map.Entry<Dish, Integer> e : basket.entrySet()) {
            Dish d = e.getKey();
            int qty = e.getValue();
            count += qty;
            subtotal += d.price * qty;
            JPanel row = new JPanel(new BorderLayout(7, 0));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
            JLabel qtyLabel = label(String.valueOf(qty), 10, Font.BOLD, DARK);
            qtyLabel.setOpaque(true);
            qtyLabel.setBackground(LILAC);
            qtyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            qtyLabel.setPreferredSize(new Dimension(22, 22));
            row.add(qtyLabel, BorderLayout.WEST);
            row.add(label(d.name, 10, Font.PLAIN, DARK), BorderLayout.CENTER);

            // Price and remove action stay together at the right of each basket row.
            JPanel rowActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            rowActions.setOpaque(false);
            rowActions.add(label(String.format("$%.2f", d.price * qty),
                    10, Font.BOLD, DARK));

            JButton removeButton = new JButton(icon(Feather.TRASH_2, 13, MUTED));
            removeButton.setToolTipText("Remove " + d.name + " from cart");
            removeButton.setPreferredSize(new Dimension(24, 23));
            removeButton.setBorder(null);
            removeButton.setContentAreaFilled(false);
            removeButton.setFocusPainted(false);
            removeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            removeButton.addActionListener(event -> {
                basket.remove(d);
                refreshBasket();
            });

            rowActions.add(removeButton);
            row.add(rowActions, BorderLayout.EAST);
            basketItems.add(row);
            basketItems.add(Box.createVerticalStrut(7));
        }
        basketCount.setForeground(MUTED);
        basketCount.setText(count + (count == 1
                ? " item from " + restaurant.getName()
                : " items from " + restaurant.getName()));
        subtotalLabel.setText(String.format("$%.2f", subtotal));

        // Keep the navigation cart badge synchronized with the basket quantity.
        if (cartButton != null) {
            cartButton.setText("Cart · " + count);
            cartButton.revalidate();
            cartButton.repaint();
        }
        basketItems.revalidate();
        basketItems.repaint();
    }

    private int basketQuantity() {
        int n = 0;
        for (Integer q : basket.values()) n += q;
        return n;
    }

    private void styleTab(JButton b, boolean selected) {
        b.setFont(new Font("Georgia", Font.PLAIN, 11));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(selected ? PURPLE : BORDER), new EmptyBorder(6, 11, 6, 11)));
        b.setBackground(selected ? PURPLE : Color.WHITE);
        b.setForeground(selected ? Color.WHITE : DARK);
    }

    private JButton iconButton(String text, Feather feather) {
        JButton b = new JButton(text, icon(feather, 14, PURPLE));
        b.setFont(new Font("Georgia", Font.PLAIN, 11));
        b.setForeground(DARK);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setIconTextGap(6);
        b.setBorder(new LineBorder(BORDER));
        return b;
    }

    private FontIcon icon(Feather feather, int size, Color color) {
        FontIcon i = FontIcon.of(feather, size);
        i.setIconColor(color);
        return i;
    }

    private JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Georgia", style, size));
        l.setForeground(color);
        return l;
    }

    private JLabel imageLabel(String file, int width, int height) {
        JLabel l = new JLabel();
        l.setPreferredSize(new Dimension(width, height));
        l.setMinimumSize(new Dimension(width, height));
        l.setMaximumSize(new Dimension(width, height));
        java.net.URL url = getClass().getClassLoader().getResource(IMAGE_DIR + file);
        if (url != null) {
            Image img = new ImageIcon(url).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            l.setIcon(new ImageIcon(img));
        }
        return l;
    }

    private static class Dish {
        final MenuItem menuItem;
        final String name, description, category, badge, imagePath;
        final double price;
        final Color placeholderColor;
        Dish(MenuItem menuItem, String name, String description, double price, String category, String badge,
             String imagePath, Color placeholderColor) {
            this.menuItem = menuItem;
            this.name = name;
            this.description = description;
            this.price = price;
            this.category = category;
            this.badge = badge;
            this.imagePath = imagePath;
            this.placeholderColor = placeholderColor;
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();

            // Sample data for running this screen independently.
            Restaurant sampleRestaurant = new Restaurant(1, "Bella Napoli", true, 0, 0);
            MenuRepository sampleMenuRepository = new MenuRepository();

            sampleMenuRepository.add(new MenuItem(1, 1, "Margherita pizza", 18.00, true));
            sampleMenuRepository.add(new MenuItem(2, 1, "Rigatoni alla vodka", 19.00, true));
            sampleMenuRepository.add(new MenuItem(3, 1, "Garlic bread", 7.00, true));
            sampleMenuRepository.add(new MenuItem(4, 1, "Classic tiramisu", 10.00, true));

            new RestaurantMenu(sampleRestaurant, sampleMenuRepository);
        });
    }

}
