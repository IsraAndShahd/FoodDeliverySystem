
package Presentation;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import Domain.Role;
import Domain.User;
import Persistence.UserRepository;

public class UserRegistration extends JFrame {

    private final UserRepository userRepository;

    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JLabel feedbackLabel;

    private final Color purple = new Color(115, 91, 205);
    private final Color darkPurple = new Color(43, 38, 76);
    private final Color textColor = new Color(48, 43, 72);
    private final Color gray = new Color(128, 128, 128);

    public UserRegistration(UserRepository userRepository) {

        if (userRepository == null) {
            throw new IllegalArgumentException(
                    "User repository cannot be null.");
        }

        this.userRepository = userRepository;

        setTitle("Violet | Create Account");
        setSize(1000, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Registration card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(228, 222, 243), 1),
                new EmptyBorder(28, 32, 26, 32)));

        card.setPreferredSize(new Dimension(430, 610));

        // Title
        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Georgia", Font.BOLD, 28));
        title.setForeground(darkPurple);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Join Violet and discover your next favorite meal.");
        subtitle.setFont(new Font("Georgia", Font.PLAIN, 12));
        subtitle.setForeground(gray);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(7));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(27));

        // Username
        usernameField = createTextField("Choose a username");
        addField(card, "USERNAME", usernameField);

        card.add(Box.createVerticalStrut(15));
        emailField = createTextField("Enter your email address");
        addField(card, "EMAIL", emailField);

        // Password
        card.add(Box.createVerticalStrut(15));

        passwordField = new JPasswordField();
        styleField(passwordField);
        passwordField.putClientProperty(
                "JTextField.placeholderText", "Create a password");

        addField(card, "PASSWORD", passwordField);

        // Confirm password
        card.add(Box.createVerticalStrut(15));

        confirmPasswordField = new JPasswordField();
        styleField(confirmPasswordField);
        confirmPasswordField.putClientProperty(
                "JTextField.placeholderText",
                "Enter your password again");

        addField(card, "CONFIRM PASSWORD", confirmPasswordField);

        // Account type
        card.add(Box.createVerticalStrut(15));

        JLabel roleInfo = new JLabel("ACCOUNT TYPE     Customer");
        roleInfo.setFont(new Font("Georgia", Font.BOLD, 12));
        roleInfo.setForeground(textColor);
        roleInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        roleInfo.setMaximumSize(new Dimension(320, 22));

        card.add(roleInfo);

        // Feedback
        card.add(Box.createVerticalStrut(12));

        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("Georgia", Font.PLAIN, 12));
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(feedbackLabel);
        card.add(Box.createVerticalStrut(7));

        // Create account button
        JButton createButton = new JButton("Create Account");
        stylePrimaryButton(createButton);

        createButton.addActionListener(e -> register());

        card.add(createButton);

        // Back to login
        card.add(Box.createVerticalStrut(12));

        JLabel alreadyLabel = new JLabel("Already have an account?");
        alreadyLabel.setFont(new Font("Georgia", Font.PLAIN, 12));
        alreadyLabel.setForeground(gray);
        alreadyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(alreadyLabel);
        card.add(Box.createVerticalStrut(5));

        JButton backButton = new JButton("Back to Login");

        backButton.setFont(new Font("Georgia", Font.BOLD, 12));
        backButton.setForeground(purple);
        backButton.setBackground(Color.WHITE);
        backButton.setBorder(new LineBorder(purple, 1));
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setMaximumSize(new Dimension(320, 38));
        backButton.setPreferredSize(new Dimension(320, 38));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        backButton.addActionListener(e -> {
            new UserLogin();
            dispose();
        });

        card.add(backButton);

        // Background
        JPanel background = new JPanel(new GridBagLayout()) {

            private final Image image = loadBackground();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                if (image != null) {
                    Graphics2D g2 = (Graphics2D) g.create();

                    g2.setRenderingHint(
                            RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                    g2.drawImage(
                            image, 0, 0,
                            getWidth(), getHeight(), this);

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

        background.add(card, gbc);

        setContentPane(background);
        getRootPane().setDefaultButton(createButton);

        setVisible(true);
    }

    // Load background image
    private Image loadBackground() {
        java.net.URL resource =
                getClass().getResource("/images/food_delivery.png");

        return resource == null
                ? null
                : new ImageIcon(resource).getImage();
    }

    // Create text field
    private JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        styleField(field);

        field.putClientProperty(
                "JTextField.placeholderText", placeholder);

        return field;
    }

    // Style input fields
    private void styleField(JTextField field) {
        field.setFont(new Font("Georgia", Font.BOLD, 15));
        field.setForeground(textColor);
        field.setBackground(new Color(250, 249, 253));
        field.setBorder(new EmptyBorder(8, 10, 8, 10));

        field.setMaximumSize(new Dimension(320, 42));
        field.setPreferredSize(new Dimension(320, 42));
    }

    // Add a labeled field to the card
    private void addField(
            JPanel card, String caption, JTextField field) {

        JLabel label = new JLabel(caption);
        label.setFont(new Font("Georgia", Font.BOLD, 12));
        label.setForeground(textColor);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setMaximumSize(new Dimension(320, 20));

        card.add(label);
        card.add(Box.createVerticalStrut(7));
        card.add(field);
    }

    // Style primary button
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

    // Register customer
    private void register() {

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        String confirmation =
                new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || email.isEmpty()
                || password.isEmpty()
                || confirmation.isEmpty()) {

            showFeedback(
                    "Please complete all fields.", Color.RED);
            return;
        }

        if (username.length() < 3) {
            showFeedback(
                    "Username must contain at least 3 characters.",
                    Color.RED);
            return;
        }

        if (password.length() < 6) {
            showFeedback(
                    "Password must contain at least 6 characters.",
                    Color.RED);
            return;
        }

        if (!password.equals(confirmation)) {
            showFeedback(
                    "Passwords do not match.", Color.RED);

            confirmPasswordField.setText("");
            return;
        }

        if (userRepository.findByUsername(username) != null) {
            showFeedback(
                    "That username is already taken.", Color.RED);
            return;
        }

        try {
            User newUser = new User(
                    username,
                    password,
                    Role.CUSTOMER, email);

            userRepository.addUser(newUser);
            try {
                UserLogin.saveRegisteredUsers();
            } catch (java.io.IOException ex) {
                showFeedback("Account created, but could not save it: " + ex.getMessage(), Color.RED);
                return;
            }


            showFeedback(
                    "Account created! You can now log in.",
                    new Color(40, 140, 95));

            usernameField.setText("");
            emailField.setText("");
            passwordField.setText("");
            confirmPasswordField.setText("");

        } catch (IllegalArgumentException ex) {
            showFeedback(ex.getMessage(), Color.RED);
        }
    }

    // Display inline feedback
    private void showFeedback(String message, Color color) {
        feedbackLabel.setForeground(color);
        feedbackLabel.setText(message);
    }
}
