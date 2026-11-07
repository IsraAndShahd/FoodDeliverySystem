
package Presentation;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;

import com.formdev.flatlaf.FlatLightLaf;

import Domain.Role;
import Domain.User;
import Persistence.UserRepository;
import Services.AuthenticationService;
import Persistence.RestaurantRepository;
import Persistence.MenuRepository;
import Persistence.OrderRepository;
import Persistence.DataManager;
import Persistence.DriverRepository;

public class UserLogin extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JLabel feedbackLabel;

    private final Color purple = new Color(115, 91, 205);
    private final Color darkPurple = new Color(43, 38, 76);
    private final Color textColor = new Color(48, 43, 72);
    private final Color gray = new Color(128, 128, 128);

    // Shared repository for login and registration
    private static final RestaurantRepository RESTAURANT_REPOSITORY =
            new RestaurantRepository();

    private static final MenuRepository MENU_REPOSITORY =
            new MenuRepository();
    private static final OrderRepository ORDER_REPOSITORY =
            new OrderRepository(); 

    private static String loggedInCustomerName;

    public static void clearCustomerSession() {
        loggedInCustomerName = null;
    }

    public static String getLoggedInCustomerName() {
        return loggedInCustomerName;
    }

    public static String getLoggedInCustomerInitials() {
        String username = loggedInCustomerName;
        if (username == null || username.trim().isEmpty()) return "?";
        String[] parts = username.trim().split("[\\s._-]+");
        String initials = parts[0].substring(0, 1);
        if (parts.length > 1) {
            initials += parts[parts.length - 1].substring(0, 1);
        } else if (parts[0].length() > 1) {
            initials += parts[0].substring(1, 2);
        }
        return initials.toUpperCase(java.util.Locale.ROOT);
    }


    private static final DriverRepository DRIVER_REPOSITORY = new DriverRepository();

    private static final UserRepository USER_REPOSITORY =
            createUserRepository();

    private static final Services.OrderEmailService ORDER_EMAIL_SERVICE = createOrderEmailService();

    private static Services.OrderEmailService createOrderEmailService() {
        io.github.cdimascio.dotenv.Dotenv dotenv = io.github.cdimascio.dotenv.Dotenv.configure()
                .ignoreIfMissing().load();
        String username = dotenv.get("EMAIL_USERNAME", System.getenv("EMAIL_USERNAME"));
        String password = dotenv.get("EMAIL_PASSWORD", System.getenv("EMAIL_PASSWORD"));
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            System.err.println("Violet email disabled: set EMAIL_USERNAME and EMAIL_PASSWORD in .env");
            return null;
        }
        return new Services.OrderEmailService(USER_REPOSITORY,
                new Services.EmailService(username, password));
    }

    public static void notifyOrderPlaced(Domain.Order order) {
        sendOrderEmail(order, false);
    }

    public static void notifyOutForDelivery(Domain.Order order) {
        sendOrderEmail(order, true);
    }

    private static void sendOrderEmail(Domain.Order order, boolean delivery) {
        if (ORDER_EMAIL_SERVICE == null) return;
        Thread sender = new Thread(() -> {
            try {
                if (delivery) ORDER_EMAIL_SERVICE.outForDelivery(order);
                else ORDER_EMAIL_SERVICE.orderPlaced(order);
            } catch (RuntimeException e) {
                System.err.println("Violet email notification failed: " + e.getMessage());
            }
        }, "violet-email");
        sender.start();
    }

    static void saveRegisteredUsers() throws java.io.IOException {
        DATA_MANAGER.saveRegisteredUsers();
    }

    private static final AuthenticationService AUTHENTICATION_SERVICE =
            new AuthenticationService(USER_REPOSITORY);

    private static final DataManager DATA_MANAGER =
            new DataManager(RESTAURANT_REPOSITORY, MENU_REPOSITORY, USER_REPOSITORY, ORDER_REPOSITORY, DRIVER_REPOSITORY);

    static {
        try {
            DATA_MANAGER.loadAll();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot load saved data: " + e.getMessage(), e);
        }
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                DATA_MANAGER.saveAll();
            } catch (java.io.IOException e) {
                System.err.println("Cannot save data: " + e.getMessage());
            }
        }));
    }



    private static UserRepository createUserRepository() {

        UserRepository repository =
                new UserRepository(new ArrayList<User>());

        // Default manager account
        repository.addUser(
                new User("admin", "1234", Role.MANAGER));

        return repository;
    }

    public UserLogin() {

        setTitle("Violet | Login");
        setSize(1000, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(228, 222, 243), 1),
                new EmptyBorder(30, 32, 28, 32)));

        card.setPreferredSize(new Dimension(430, 550));

        // Title
        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Georgia", Font.BOLD, 28));
        title.setForeground(darkPurple);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Sign in to your account to continue.");

        subtitle.setFont(new Font("Georgia", Font.PLAIN, 14));
        subtitle.setForeground(gray);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalStrut(20));
        card.add(title);
        card.add(Box.createVerticalStrut(7));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(27));

        // Username
        JLabel usernameLabel = createLabel("USERNAME");
        usernameField = createField("Enter your username");

        addField(card, usernameLabel, usernameField);

        // Password
        card.add(Box.createVerticalStrut(16));

        JLabel passwordLabel = createLabel("PASSWORD");

        passwordField = new JPasswordField();
        styleField(passwordField);

        passwordField.putClientProperty(
                "JTextField.placeholderText",
                "Enter your password");

        addField(card, passwordLabel, passwordField);

        // Account type
        card.add(Box.createVerticalStrut(16));

        JLabel roleLabel = createLabel("ACCOUNT TYPE");

        roleComboBox = new JComboBox<>(
                new String[]{"Customer", "Manager"});

        roleComboBox.setFont(new Font("Georgia", Font.PLAIN, 14));
        roleComboBox.setForeground(textColor);
        roleComboBox.setBackground(Color.WHITE);
        roleComboBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        roleComboBox.setMaximumSize(new Dimension(320, 42));
        roleComboBox.setPreferredSize(new Dimension(320, 42));

        card.add(roleLabel);
        card.add(Box.createVerticalStrut(7));
        card.add(roleComboBox);

        // Feedback
        card.add(Box.createVerticalStrut(12));

        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("Georgia", Font.PLAIN, 12));
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(feedbackLabel);
        card.add(Box.createVerticalStrut(8));

        // Login button
        JButton loginButton = new JButton("Login");
        stylePrimaryButton(loginButton);

        loginButton.addActionListener(e -> login());

        card.add(loginButton);

        // Create account section
        card.add(Box.createVerticalStrut(14));

        JLabel accountLabel = new JLabel(
                "Don't have an account yet?");

        accountLabel.setFont(new Font("Georgia", Font.PLAIN, 12));
        accountLabel.setForeground(gray);
        accountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(accountLabel);
        card.add(Box.createVerticalStrut(6));

        JButton createAccountButton =
                new JButton("Create New Account");

        createAccountButton.setFont(
                new Font("Georgia", Font.BOLD, 12));

        createAccountButton.setForeground(purple);
        createAccountButton.setBackground(Color.WHITE);
        createAccountButton.setBorder(new LineBorder(purple, 1));
        createAccountButton.setFocusPainted(false);
        createAccountButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        createAccountButton.setMaximumSize(
                new Dimension(320, 38));

        createAccountButton.setPreferredSize(
                new Dimension(320, 38));

        createAccountButton.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        // Open registration screen using the same repository
        createAccountButton.addActionListener(e -> {
            new UserRegistration(USER_REPOSITORY);
            dispose();
        });

        card.add(createAccountButton);

        // Background panel
        JPanel mainPanel = new JPanel(new GridBagLayout()) {

            private final Image backgroundImage = loadBackground();

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                if (backgroundImage != null) {

                    Graphics2D g2 = (Graphics2D) g.create();

                    g2.setRenderingHint(
                            RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                    g2.drawImage(
                            backgroundImage,
                            0, 0,
                            getWidth(), getHeight(),
                            this);

                    g2.dispose();

                } else {

                    g.setColor(new Color(247, 245, 252));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(0, 0, 0, 25);

        mainPanel.add(card, gbc);

        setContentPane(mainPanel);

        getRootPane().setDefaultButton(loginButton);

        setVisible(true);
    }

    private Image loadBackground() {

        java.net.URL resource =
                getClass().getResource("/images/food_delivery.png");

        return resource == null
                ? null
                : new ImageIcon(resource).getImage();
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Georgia", Font.BOLD, 12));
        label.setForeground(textColor);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setMaximumSize(new Dimension(320, 20));

        return label;
    }

    private JTextField createField(String placeholder) {

        JTextField field = new JTextField();

        styleField(field);

        field.putClientProperty(
                "JTextField.placeholderText", placeholder);

        return field;
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Georgia", Font.BOLD, 15));
        field.setForeground(textColor);
        field.setBackground(new Color(250, 249, 253));
        field.setBorder(new EmptyBorder(8, 10, 8, 10));

        field.setMaximumSize(new Dimension(320, 42));
        field.setPreferredSize(new Dimension(320, 42));
    }

    private void addField(
            JPanel card, JLabel label, JTextField field) {

        card.add(label);
        card.add(Box.createVerticalStrut(7));
        card.add(field);
    }

    private void stylePrimaryButton(JButton button) {

        button.setFont(new Font("Georgia", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(purple);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setMaximumSize(new Dimension(320, 42));
        button.setPreferredSize(new Dimension(320, 42));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void login() {

        String username = usernameField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        Role selectedRole =
                "Manager".equals(roleComboBox.getSelectedItem())
                ? Role.MANAGER
                : Role.CUSTOMER;

        if (username.isEmpty() || password.isEmpty()) {

            showFeedback(
                    "Please enter your username and password.",
                    Color.RED);

            return;
        }

        User user =
                AUTHENTICATION_SERVICE.authenticate(
                        username, password);

        if (user == null || user.getRole() != selectedRole) {

            showFeedback(
                    "Invalid login details.",
                    Color.RED);

            passwordField.setText("");

            return;
        }

        loggedInCustomerName = user.getRole() == Role.CUSTOMER ? user.getUsername() : null;

        if (user.getRole() == Role.MANAGER) {
            new ManagerDashboard(RESTAURANT_REPOSITORY, MENU_REPOSITORY, ORDER_REPOSITORY, DRIVER_REPOSITORY);
        } else {
        	new RestaurantList(RESTAURANT_REPOSITORY, MENU_REPOSITORY, ORDER_REPOSITORY);
        }

        dispose();
    }

    private void showFeedback(String message, Color color) {

        feedbackLabel.setForeground(color);
        feedbackLabel.setText(message);
    }

    public static void main(String[] args) {

        UIManager.put(
                "TextField.placeholderForeground",
                new Color(180, 180, 180));

        UIManager.put(
                "PasswordField.placeholderForeground",
                new Color(180, 180, 180));

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(UserLogin::new);
    }
}
