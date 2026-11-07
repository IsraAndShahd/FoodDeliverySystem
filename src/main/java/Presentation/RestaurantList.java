
package Presentation;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.formdev.flatlaf.FlatLightLaf;
import Domain.MenuItem;
import Domain.Restaurant;
import Persistence.MenuRepository;
import Persistence.OrderRepository;
import Persistence.RestaurantRepository;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.swing.FontIcon;

public class RestaurantList extends JFrame {

    // Colors
    private final Color purple = new Color(115, 53, 232);
    private final Color darkPurple = new Color(33, 20, 66);
    private final Color backgroundColor = new Color(248, 246, 252);
    private final Color mutedPurple = new Color(128, 118, 143);
    private final Color borderColor = new Color(234, 228, 241);
    private final Color fieldBackground = Color.WHITE;

    // Fonts
    private final Font headingFont = new Font("Georgia", Font.BOLD, 30);
    private final Font subheadingFont = new Font("Georgia", Font.BOLD, 23);
    private final Font regularFont = new Font("Georgia", Font.PLAIN, 13);
    private final Font smallFont = new Font("Georgia", Font.PLAIN, 12);

    // Main components
    private final JPanel mainPanel = new JPanel(new CardLayout());
    private final JPanel restaurantGrid = new JPanel(new GridLayout(0, 2, 18, 16));
    private final JTextField searchField = new JTextField();

    private final List<RestaurantData> restaurants = new ArrayList<>();

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository menuRepository;
    private final OrderRepository orderRepository;

    private String selectedCuisine = "All cuisines";
    private boolean ratingFilter;
    private boolean timeFilter;
    private boolean offersFilter;

    private JPanel cuisinePanel;
    private JPanel paginationPanel;
    private int currentPage = 1;

    public RestaurantList() {
        this(new RestaurantRepository(), new MenuRepository(), new OrderRepository());
    }

    public RestaurantList(RestaurantRepository restaurantRepository,
                          MenuRepository menuRepository) {
        this(restaurantRepository, menuRepository, new OrderRepository());
    }

    public RestaurantList(RestaurantRepository restaurantRepository,
                          MenuRepository menuRepository, OrderRepository orderRepository) {

        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.menuRepository = menuRepository;

        setTitle("Violet | Restaurants");
        setSize(1440, 1000);
        setMinimumSize(new Dimension(1100, 800));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadRestaurantsFromRepository();

        mainPanel.add(createRestaurantPage(), "restaurants");

        setContentPane(mainPanel);
        setVisible(true);
    }

    // --------------------------------------------------
    // RESTAURANT PAGE
    // --------------------------------------------------

    private JPanel createRestaurantPage() {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(backgroundColor);

        page.add(createNavigationBar(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(backgroundColor);
        content.setBorder(new EmptyBorder(30, 58, 15, 58));

        content.add(createTopSection(), BorderLayout.NORTH);
        content.add(createRestaurantSection(), BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);

        return page;
    }

    // --------------------------------------------------
    // NAVIGATION BAR
    // --------------------------------------------------

    private JPanel createNavigationBar() {

        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(Color.WHITE);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
                new EmptyBorder(15, 68, 15, 68)
        ));

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoPanel.setOpaque(false);

        JLabel logoIcon = new JLabel(createIcon(Feather.SHOPPING_BAG, 22, Color.WHITE));
        logoIcon.setOpaque(true);
        logoIcon.setBackground(purple);
        logoIcon.setPreferredSize(new Dimension(38, 38));
        logoIcon.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel logoText = new JLabel("violet");
        logoText.setFont(new Font("Georgia", Font.BOLD, 27));
        logoText.setForeground(darkPurple);

        logoPanel.add(logoIcon);
        logoPanel.add(logoText);

        // Delivery address
        JPanel addressPanel = new JPanel();
        addressPanel.setOpaque(false);
        addressPanel.setLayout(new BoxLayout(addressPanel, BoxLayout.Y_AXIS));
        addressPanel.setBorder(new EmptyBorder(0, 65, 0, 0));

        JLabel addressLabel = new JLabel("DELIVER TO HOME");
        addressLabel.setFont(new Font("Georgia", Font.PLAIN, 10));
        addressLabel.setForeground(mutedPurple);

        JPanel addressLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        addressLine.setOpaque(false);

        JLabel locationIcon = new JLabel(createIcon(Feather.MAP_PIN, 15, purple));
        JLabel address = new JLabel("Add address at checkout");
        address.setFont(new Font("Georgia", Font.BOLD, 14));
        address.setForeground(darkPurple);

        addressLine.add(locationIcon);
        addressLine.add(address);

        addressPanel.add(addressLabel);
        addressPanel.add(Box.createVerticalStrut(3));
        addressPanel.add(addressLine);

        JPanel leftSide = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftSide.setOpaque(false);
        leftSide.add(logoPanel);
        leftSide.add(addressPanel);

        // Navigation links
        JPanel links = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 5));
        links.setOpaque(false);

        JLabel restaurantsLink = new JLabel("Restaurants");
        restaurantsLink.setFont(new Font("Georgia", Font.BOLD, 14));
        restaurantsLink.setForeground(purple);

        JLabel ordersLink = new JLabel("My orders");
        ordersLink.setFont(regularFont);
        ordersLink.setForeground(mutedPurple);
        ordersLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        ordersLink.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                setVisible(false);
                new MyOrders(orderRepository,
                        UserLogin.getLoggedInCustomerName(), RestaurantList.this);
            }
        });

        JButton cartButton = createIconButton(
                "Cart · 0", Feather.SHOPPING_CART, purple
        );
        cartButton.setBackground(new Color(242, 235, 255));
        cartButton.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel profile = new JLabel(UserLogin.getLoggedInCustomerInitials());
        profile.setOpaque(true);
        profile.setBackground(new Color(255, 241, 231));
        profile.setForeground(darkPurple);
        profile.setFont(new Font("Georgia", Font.BOLD, 13));
        profile.setHorizontalAlignment(SwingConstants.CENTER);
        profile.setPreferredSize(new Dimension(40, 40));

        links.add(restaurantsLink);
        links.add(ordersLink);
        links.add(cartButton);
        links.add(profile);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(regularFont);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(purple);
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.setBorder(new EmptyBorder(10, 18, 10, 18));
        logoutButton.addActionListener(e -> {
            UserLogin.clearCustomerSession();
            dispose();
            new UserLogin();
        });
        links.add(logoutButton);

        nav.add(leftSide, BorderLayout.WEST);
        nav.add(links, BorderLayout.EAST);

        return nav;
    }

    // --------------------------------------------------
    // TOP SECTION
    // --------------------------------------------------

    private JPanel createTopSection() {

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Restaurants");
        title.setFont(headingFont);
        title.setForeground(darkPurple);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Discover neighborhood favorites, just a few delicious clicks away."
        );
        subtitle.setFont(regularFont);
        subtitle.setForeground(mutedPurple);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        top.add(title);
        top.add(Box.createVerticalStrut(7));
        top.add(subtitle);
        top.add(Box.createVerticalStrut(25));

        // Search
        JPanel searchRow = new JPanel(new BorderLayout(15, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JPanel searchBox = new JPanel(new BorderLayout(12, 0));
        searchBox.setBackground(fieldBackground);
        searchBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(borderColor, 1, true),
                new EmptyBorder(8, 15, 8, 15)
        ));

        JLabel searchIcon = new JLabel(
                createIcon(Feather.SEARCH, 19, mutedPurple)
        );

        searchField.setFont(regularFont);
        searchField.setForeground(darkPurple);
        searchField.setBorder(null);
        searchField.setOpaque(false);

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "What are you craving? Search restaurants or dishes"
        );

        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);

        JButton recommendedButton = createIconButton(
                "Recommended", Feather.CHECK, darkPurple
        );

        JButton filtersButton = createIconButton(
                "Filters", Feather.SLIDERS, darkPurple
        );

        recommendedButton.setPreferredSize(new Dimension(125, 42));
        filtersButton.setPreferredSize(new Dimension(125, 42));

        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        searchActions.setOpaque(false);
        searchActions.add(recommendedButton);
        searchActions.add(filtersButton);

        searchRow.add(searchBox, BorderLayout.CENTER);
        searchRow.add(searchActions, BorderLayout.EAST);

        top.add(searchRow);
        top.add(Box.createVerticalStrut(22));

        // Cuisine filters
        cuisinePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        cuisinePanel.setOpaque(false);
        refreshCuisineButtons();

        top.add(cuisinePanel);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                updateRestaurantGrid();
            }

            public void removeUpdate(DocumentEvent e) {
                updateRestaurantGrid();
            }

            public void changedUpdate(DocumentEvent e) {
                updateRestaurantGrid();
            }
        });

        filtersButton.addActionListener(e -> {
            ratingFilter = !ratingFilter;
            updateRestaurantGrid();
        });

        return top;
    }

    // --------------------------------------------------
    // RESTAURANT SECTION
    // --------------------------------------------------

    private JPanel createRestaurantSection() {

        JPanel section = new JPanel(new BorderLayout());
        section.setOpaque(false);
        section.setBorder(new EmptyBorder(27, 0, 0, 0));

        JPanel headingRow = new JPanel(new BorderLayout());
        headingRow.setOpaque(false);

        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Nearby restaurants");
        heading.setFont(subheadingFont);
        heading.setForeground(darkPurple);

        JLabel description = new JLabel(
                "24 restaurants delivering to 24 Maple Street"
        );
        description.setFont(smallFont);
        description.setForeground(mutedPurple);

        headingText.add(heading);
        headingText.add(Box.createVerticalStrut(5));
        headingText.add(description);

        JPanel quickFilters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        quickFilters.setOpaque(false);

        JButton ratingButton = createIconButton(
                "4.5+ rating", Feather.STAR, darkPurple
        );

        JButton timeButton = createIconButton(
                "Under 30 min", Feather.CLOCK, darkPurple
        );

        JButton offersButton = createIconButton(
                "Offers", Feather.TAG, darkPurple
        );

        ratingButton.addActionListener(e -> {
            ratingFilter = !ratingFilter;
            updateRestaurantGrid();
        });

        timeButton.addActionListener(e -> {
            timeFilter = !timeFilter;
            updateRestaurantGrid();
        });

        offersButton.addActionListener(e -> {
            offersFilter = !offersFilter;
            updateRestaurantGrid();
        });

        quickFilters.add(ratingButton);
        quickFilters.add(timeButton);
        quickFilters.add(offersButton);

        headingRow.add(headingText, BorderLayout.WEST);
        headingRow.add(quickFilters, BorderLayout.EAST);

        restaurantGrid.setOpaque(false);
        restaurantGrid.setBackground(backgroundColor);

        JScrollPane scrollPane = new JScrollPane(restaurantGrid);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        paginationPanel = createPagination();

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(scrollPane, BorderLayout.CENTER);
        center.add(paginationPanel, BorderLayout.SOUTH);

        section.add(headingRow, BorderLayout.NORTH);
        section.add(center, BorderLayout.CENTER);

        updateRestaurantGrid();

        return section;
    }

    // --------------------------------------------------
    // RESTAURANT CARD
    // --------------------------------------------------

    private JPanel createRestaurantCard(RestaurantData restaurant) {

        JPanel card = new JPanel(new BorderLayout(20, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(borderColor, 1, true));
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(borderColor, 1, true),
                new EmptyBorder(16, 17, 16, 17)
        ));
        card.setPreferredSize(new Dimension(600, 190));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Fill the entire left side of the card with the restaurant image.
        // The image is cropped to fit, rather than stretched out of proportion.
        final javax.swing.ImageIcon restaurantPhoto = restaurant.restaurant == null ? null
                : ImageManager.icon("restaurants", restaurant.restaurant.getId(), 600, 600);

        JPanel image = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(restaurant.imageColor);
                g2.fillRect(0, 0, w, h);
                if (restaurantPhoto != null) {
                    Image photo = restaurantPhoto.getImage();
                    int iw = restaurantPhoto.getIconWidth();
                    int ih = restaurantPhoto.getIconHeight();
                    double scale = Math.max((double) w / iw, (double) h / ih);
                    int dw = (int) Math.ceil(iw * scale);
                    int dh = (int) Math.ceil(ih * scale);
                    g2.drawImage(photo, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
                } else {
                    g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 46));
                    g2.setColor(darkPurple);
                    FontMetrics fm = g2.getFontMetrics();
                    String symbol = restaurant.emoji;
                    g2.drawString(symbol, (w - fm.stringWidth(symbol)) / 2,
                            (h - fm.getHeight()) / 2 + fm.getAscent());
                }
                g2.dispose();
            }
        };
        image.setOpaque(false);
        image.setPreferredSize(new Dimension(180, 165));

        // Restaurant details
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(restaurant.name);
        name.setFont(new Font("Georgia", Font.BOLD, 20));
        name.setForeground(darkPurple);

        JLabel category = new JLabel(restaurant.category);
        category.setFont(smallFont);
        category.setForeground(mutedPurple);

        JPanel deliveryInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        deliveryInfo.setOpaque(false);

        deliveryInfo.add(new JLabel(
                createIcon(Feather.CLOCK, 13, mutedPurple)
        ));

        JLabel deliveryTime = new JLabel("Delivery details unavailable");
        deliveryTime.setFont(smallFont);
        deliveryTime.setForeground(mutedPurple);

        deliveryInfo.add(deliveryTime);

        JLabel offer = new JLabel(restaurant.offer);
        offer.setFont(new Font("Georgia", Font.BOLD, 12));
        offer.setForeground(purple);

        details.add(Box.createVerticalStrut(7));
        details.add(name);
        details.add(Box.createVerticalStrut(7));
        details.add(category);
        details.add(Box.createVerticalStrut(8));
        details.add(deliveryInfo);
        details.add(Box.createVerticalStrut(5));
        details.add(offer);

        // Rating and favorite
        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.setOpaque(false);

        JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        ratingPanel.setOpaque(false);

        ratingPanel.add(new JLabel(
                createIcon(Feather.STAR, 13, purple)
        ));

        JLabel rating = new JLabel("—");
        rating.setFont(new Font("Georgia", Font.BOLD, 13));
        rating.setForeground(darkPurple);

        ratingPanel.add(rating);

        JButton favorite = new JButton(
                createIcon(Feather.HEART, 20, mutedPurple)
        );
        favorite.setBorder(null);
        favorite.setContentAreaFilled(false);
        favorite.setFocusPainted(false);
        favorite.setCursor(new Cursor(Cursor.HAND_CURSOR));

        favorite.addActionListener(e -> {
            restaurant.favorite = !restaurant.favorite;
            favorite.setIcon(createIcon(
                    Feather.HEART,
                    20,
                    restaurant.favorite ? purple : mutedPurple
            ));
        });

        rightSide.add(ratingPanel, BorderLayout.NORTH);
        rightSide.add(favorite, BorderLayout.SOUTH);

        card.add(image, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        card.add(rightSide, BorderLayout.EAST);

        // Open menu on card click
        MouseAdapter openMenu = new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    showRestaurantMenu(restaurant);
                }
            }

            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(purple, 1, true),
                        new EmptyBorder(16, 17, 16, 17)));
            }

            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(borderColor, 1, true),
                        new EmptyBorder(16, 17, 16, 17)));
            }
        };

        card.addMouseListener(openMenu);
        image.addMouseListener(openMenu);
        details.addMouseListener(openMenu);
        name.addMouseListener(openMenu);
        category.addMouseListener(openMenu);
        offer.addMouseListener(openMenu);

        return card;
    }

    // --------------------------------------------------
    // RESTAURANT MENU PAGE
    // --------------------------------------------------

    private void showRestaurantMenu(RestaurantData restaurant) {
        setVisible(false);
        new RestaurantMenu(restaurant.restaurant, menuRepository, orderRepository,
                () -> setVisible(true), () -> { setVisible(true); toFront(); });
    }

    // --------------------------------------------------
    // CUISINE BUTTONS
    // --------------------------------------------------

    private void refreshCuisineButtons() {

        cuisinePanel.removeAll();

        String[] cuisines = {
                "All cuisines", "Pizza", "Burgers", "Healthy",
                "Italian", "Asian", "Desserts", "Coffee"
        };

        for (String cuisine : cuisines) {

            JButton button = new JButton(cuisine);
            styleCuisineButton(button, cuisine.equals(selectedCuisine));

            button.addActionListener(e -> {
                selectedCuisine = cuisine;
                refreshCuisineButtons();
                updateRestaurantGrid();
            });

            cuisinePanel.add(button);
        }

        cuisinePanel.revalidate();
        cuisinePanel.repaint();
    }

    // --------------------------------------------------
    // SEARCH AND FILTERING
    // --------------------------------------------------

    private void updateRestaurantGrid() {

        if (restaurantGrid == null) {
            return;
        }

        restaurantGrid.removeAll();

        String query = searchField.getText().trim().toLowerCase();

        for (RestaurantData restaurant : restaurants) {

            boolean matchesSearch =
                    restaurant.name.toLowerCase().contains(query)
                    || restaurant.category.toLowerCase().contains(query)
                    || restaurant.searchTerms.toLowerCase().contains(query);

            // The current Restaurant model does not contain cuisine, rating,
            // delivery-time, or offer data, so only search can be applied.
            boolean matchesCuisine = true;
            boolean matchesRating = true;
            boolean matchesTime = true;
            boolean matchesOffers = true;

            if (matchesSearch && matchesCuisine && matchesRating
                    && matchesTime && matchesOffers) {

                restaurantGrid.add(createRestaurantCard(restaurant));
            }
        }

        restaurantGrid.revalidate();
        restaurantGrid.repaint();
    }

    // --------------------------------------------------
    // PAGINATION
    // --------------------------------------------------

    private JPanel createPagination() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        panel.setOpaque(false);

        refreshPagination(panel);

        return panel;
    }

    private void refreshPagination(JPanel panel) {

        panel.removeAll();

        for (int i = 1; i <= 4; i++) {

            final int pageNumber = i;

            JButton button = new JButton(String.valueOf(i));
            button.setPreferredSize(new Dimension(39, 39));
            button.setFont(regularFont);
            button.setFocusPainted(false);
            button.setBorder(new LineBorder(borderColor, 1, true));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (i == currentPage) {
                button.setBackground(purple);
                button.setForeground(Color.WHITE);
            } else {
                button.setBackground(Color.WHITE);
                button.setForeground(darkPurple);
            }

            button.addActionListener(e -> {
                currentPage = pageNumber;
                refreshPagination(panel);
            });

            panel.add(button);
        }

        JButton next = createIconButton(
                "Next", Feather.ARROW_RIGHT, darkPurple
        );
        next.setPreferredSize(new Dimension(125, 39));

        next.addActionListener(e -> {
            if (currentPage < 4) {
                currentPage++;
                refreshPagination(panel);
            }
        });

        panel.add(next);

        panel.revalidate();
        panel.repaint();
    }

    // --------------------------------------------------
    // ICON AND BUTTON HELPERS
    // --------------------------------------------------

    private FontIcon createIcon(Feather icon, int size, Color color) {

        FontIcon fontIcon = FontIcon.of(icon, size);
        fontIcon.setIconColor(color);

        return fontIcon;
    }

    private JButton createIconButton(String text, Feather icon, Color iconColor) {

        JButton button = new JButton(text, createIcon(icon, 15, iconColor));

        button.setFont(regularFont);
        button.setForeground(darkPurple);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(borderColor, 1, true));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setIconTextGap(7);

        return button;
    }

    private void styleCuisineButton(JButton button, boolean selected) {

        button.setFont(regularFont);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(
                button.getText().length() * 9 + 28, 36
        ));

        if (selected) {
            button.setBackground(purple);
            button.setForeground(Color.WHITE);
            button.setBorder(new LineBorder(purple, 1, true));
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(darkPurple);
            button.setBorder(new LineBorder(borderColor, 1, true));
        }
    }

    // --------------------------------------------------
    // REPOSITORY DATA
    // --------------------------------------------------

    private void loadRestaurantsFromRepository() {
        restaurants.clear();

        for (Restaurant restaurant : restaurantRepository.findAll()) {
            if (!restaurant.isOpen()) {
                continue;
            }

            RestaurantData data = new RestaurantData(
                    restaurant.getName(), "Restaurant",
                    "🍽", new Color(238, 230, 248),
                    0.0, 0, 0.0, "", ""
            );

            data.restaurant = restaurant;

            StringBuilder searchTerms = new StringBuilder();
            for (MenuItem item : menuRepository.findByRestaurantId(restaurant.getId())) {
                if (item.isAvailable()) {
                    data.menuItems.add(new MenuItemData(
                            item.getName(), "", item.getPrice()
                    ));
                    searchTerms.append(item.getName()).append(" ");
                }
            }

            data.searchTerms = searchTerms.toString().toLowerCase();
            restaurants.add(data);
        }
    }

    // --------------------------------------------------
    // DISPLAY DATA
    // --------------------------------------------------

    private class RestaurantData {

        String name;
        String category;
        String emoji;
        Color imageColor;
        double rating;
        int deliveryTime;
        double deliveryFee;
        String offer;
        String searchTerms;
        boolean favorite;
        Restaurant restaurant;
        List<MenuItemData> menuItems = new ArrayList<>();

        RestaurantData(String name, String category, String emoji,
                       Color imageColor, double rating, int deliveryTime,
                       double deliveryFee, String offer, String searchTerms) {
            this.name = name;
            this.category = category;
            this.emoji = emoji;
            this.imageColor = imageColor;
            this.rating = rating;
            this.deliveryTime = deliveryTime;
            this.deliveryFee = deliveryFee;
            this.offer = offer;
            this.searchTerms = searchTerms;
        }
    }

    private class MenuItemData {

        String name;
        String description;
        double price;

        MenuItemData(String name, String description, double price) {
            this.name = name;
            this.description = description;
            this.price = price;
        }
    }

    // --------------------------------------------------
    // MAIN METHOD
    // --------------------------------------------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();
            new RestaurantList();
        });
    }
}
