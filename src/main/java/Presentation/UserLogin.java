package Presentation;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import com.formdev.flatlaf.FlatLightLaf;
import org.kordamp.ikonli.swing.FontIcon;
import org.kordamp.ikonli.feather.Feather;



public class UserLogin extends JFrame  {
	private JTextField usernameField; 
	private JPasswordField passwordField;
	private JButton login,forgotPasswordButton, newaccountButton;
	private JComboBox<String> roleComboBox;
    private JLabel feedbackLabel;

	
	JLabel title, usernameLabel, passwordLabel,subtitle, roleLabel, userIconLabel,lockIconLabel, accountLabel ;
	JPanel background, card,usernamePanel, forgotPanel,passwordPanel, mainPanel ;
	
	 Color purple = new Color(115, 91, 205);
     Color darkPurple = new Color(43, 38, 76);
     Color lightBackground = new Color(247, 245, 252);
     Color textColor = new Color(48, 43, 72);
     Color gray = new Color(128, 128, 128);
	

	    
	
	public UserLogin() {
		 setTitle("User Login");
		 setSize(1000, 680);
		 setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		 setLocationRelativeTo(null);
	   
		
	     
		
		card = new JPanel(); 
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(Color.WHITE);
		card.setOpaque(true);
		card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(228, 222, 243), 1),
                new EmptyBorder(30, 32, 28, 32)
        ));
		card.setPreferredSize(new Dimension(430, 550));

		
		title = new JLabel ("Welcome Back");
		title.setFont(new Font("Georgia", Font.BOLD, 28));
		title.setForeground(darkPurple);
		title.setAlignmentX(Component.CENTER_ALIGNMENT);
		title.setPreferredSize(new Dimension(320, 40));
		title.setMaximumSize(new Dimension(320, 40));
		
		subtitle = new JLabel("Sign in to your account to continue."); 
		subtitle.setFont(new Font("Georgia", Font.PLAIN, 14));
		subtitle.setForeground(gray);
		subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
		
		subtitle.setPreferredSize(new Dimension(320, 25));
		subtitle.setMaximumSize(new Dimension(320, 25));
		
		card.add(Box.createVerticalStrut(25));
        card.add(title);
        card.add(Box.createVerticalStrut(7));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(25));
		
        
		usernameLabel = new JLabel ("USERNAME");
		styleLabel(usernameLabel);
		
		
		usernameField = new JTextField();
		stylefield(usernameField);
		
		usernameField.putClientProperty(
			    "JTextField.placeholderText",
			    "Enter your username"  
			);
		
		FontIcon userIcon = FontIcon.of(Feather.USER, 18);
		userIcon.setIconColor(purple);

		
		usernamePanel = new JPanel(new BorderLayout(10, 0));
		usernamePanel.setBackground(new Color(250, 249, 253));

		usernamePanel.setBorder(BorderFactory.createCompoundBorder(
		        new LineBorder(new Color(225, 220, 238), 1),
		        new EmptyBorder(0, 10, 0, 10)));
		
		userIconLabel = new JLabel(userIcon);
		userIconLabel.setPreferredSize(new Dimension(28, 28));
		userIconLabel.setHorizontalAlignment(SwingConstants.CENTER);

		usernamePanel.add(userIconLabel, BorderLayout.WEST);
		usernamePanel.add(usernameField, BorderLayout.CENTER);

		usernamePanel.setMaximumSize(new Dimension(320, 42));
		usernamePanel.setPreferredSize(new Dimension(320, 42));
		usernamePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

		
		usernamePanel.setOpaque(true);
		
		 card.add(usernameLabel);
		 card.add(Box.createVerticalStrut(7));
		 card.add(usernamePanel);
		 card.add(Box.createVerticalStrut(15));

	     forgotPanel = new JPanel(
	    	        new FlowLayout(FlowLayout.CENTER, 0, 0)
	    	);

	    	forgotPanel.setBackground(Color.WHITE);
	    	forgotPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
	    	forgotPanel.setPreferredSize(new Dimension(320, 25));
	    	forgotPanel.setMaximumSize(new Dimension(320, 25));

	    	forgotPasswordButton =
	    	        new JButton("Forgot your password?");

	    	forgotPasswordButton.setFont(
	    	        new Font("Georgia", Font.PLAIN, 11)
	    	);

	    	forgotPasswordButton.setForeground(purple);
	    	forgotPasswordButton.setBorderPainted(false);
	    	forgotPasswordButton.setContentAreaFilled(false);
	    	forgotPasswordButton.setFocusPainted(false);
	    	forgotPasswordButton.setMargin(new Insets(0, 0, 0, 0));
	    	forgotPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

	    	
	    	
		passwordLabel = new JLabel("PASSWORD");
		styleLabel(passwordLabel);
		passwordField = new JPasswordField();
		stylefield(passwordField);
		
		passwordField.putClientProperty(
			    "JTextField.placeholderText",
			    "Enter your password"
			);
		
		
		FontIcon lockIcon = FontIcon.of(Feather.LOCK, 18);
		lockIcon.setIconColor(purple);

		passwordPanel = new JPanel(new BorderLayout(10, 0));
		passwordPanel.setBackground(new Color(250, 249, 253));

		passwordPanel.setBorder(BorderFactory.createCompoundBorder(
		        new LineBorder(new Color(225, 220, 238), 1),
		        new EmptyBorder(0, 10, 0, 10)
		));

		lockIconLabel = new JLabel(lockIcon);
		lockIconLabel.setPreferredSize(new Dimension(28, 28));
		lockIconLabel.setHorizontalAlignment(SwingConstants.CENTER);

		passwordPanel.add(lockIconLabel, BorderLayout.WEST);
		passwordPanel.add(passwordField, BorderLayout.CENTER);

		passwordPanel.setPreferredSize(new Dimension(320, 42));
		passwordPanel.setMinimumSize(new Dimension(320, 42));
		passwordPanel.setMaximumSize(new Dimension(320, 42));
		passwordPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
		passwordPanel.setOpaque(true);
		

		//review this 
		card.add(passwordLabel);
		card.add(Box.createVerticalStrut(7));
		card.add(passwordPanel);
		card.add(Box.createVerticalStrut(15));
	   


	    card.add(Box.createVerticalStrut(10));
	     
	     roleLabel = new JLabel("ACCOUNT TYPE");
	     styleLabel(roleLabel);
	     
	     roleComboBox = new JComboBox<>(
	    		 new String[] {"Customer", "Manager"}
	    		 );
	     
	     roleComboBox.setFont(new Font("Georgia", Font.PLAIN, 14));
	     roleComboBox.setForeground(textColor);
	     roleComboBox.setBackground(Color.WHITE);
	     roleComboBox.setAlignmentX(Component.CENTER_ALIGNMENT);	     
	     roleComboBox.setPreferredSize(new Dimension(320, 42));
	     roleComboBox.setMinimumSize(new Dimension(320, 42));
	     roleComboBox.setMaximumSize(new Dimension(320, 42));
	     
	     card.add(roleLabel);
	     card.add(Box.createVerticalStrut(7));
	     card.add(roleComboBox);
	     card.add(Box.createVerticalStrut(15));
	     forgotPanel.add(forgotPasswordButton);
	     card.add(forgotPanel);
	    	
	     
	     
	     feedbackLabel = new JLabel(" ");
	     feedbackLabel.setFont(new Font("Georgia", Font.PLAIN, 12));
	     feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

	     card.add(feedbackLabel);
	     card.add(Box.createVerticalStrut(8));
	    		 

		login = new JButton("Login"); 
		login.setFont(new Font("Georgia", Font.BOLD, 14));
		login.setForeground(Color.WHITE);
	    login.setBackground(purple);
	    login.setPreferredSize(new Dimension(320, 42));
	    login.setMinimumSize(new Dimension(320, 42));
	    login.setMaximumSize(new Dimension(320, 42));
	    login.setAlignmentX(Component.CENTER_ALIGNMENT);
	    
	    
        accountLabel = new JLabel("Don't have an account yet?");
        accountLabel.setFont(new Font("Georgia", Font.PLAIN, 12));
        accountLabel.setForeground(gray);
        accountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        accountLabel.setHorizontalAlignment(SwingConstants.CENTER);
        accountLabel.setPreferredSize(new Dimension(320, 20));
        accountLabel.setMaximumSize(new Dimension(320, 20));
        
        
        
        newaccountButton = new JButton("Create New Account");
        newaccountButton.setFont(new Font("Georgia", Font.BOLD, 12));
        newaccountButton.setForeground(purple);
        newaccountButton.setBackground(Color.WHITE);
        newaccountButton.setBorder(BorderFactory.createLineBorder(purple, 1));
        
        newaccountButton.setFocusPainted(false);
        newaccountButton.setPreferredSize(new Dimension(320, 38));
        newaccountButton.setMaximumSize(new Dimension(320, 38));
        newaccountButton.setMinimumSize(new Dimension(320, 38));
        newaccountButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        
        card.add(login);
        card.add(Box.createVerticalStrut(12));
        
        card.add(accountLabel);
        card.add(Box.createVerticalStrut(6));
        
        card.add(newaccountButton);
        
        
        
       
        
        
        login.addActionListener(e -> login());
        

        
        ImageIcon backgroundIcon = new ImageIcon(
        	    getClass().getResource("/images/food_delivery.png")
        	);

        	Image backgroundImage = backgroundIcon.getImage();

        	mainPanel = new JPanel(new GridBagLayout()) {
        	    @Override
        	    protected void paintComponent(Graphics g) {
        	        super.paintComponent(g);

        	        Graphics2D g2 = (Graphics2D) g;
        	        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
        	                            RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        	        g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        	    }
        	};

        	GridBagConstraints gbc = new GridBagConstraints();

        	gbc.gridx = 0;
        	gbc.gridy = 0;
        	gbc.weightx = 1.0;
        	gbc.weighty = 1.0;
        	gbc.anchor = GridBagConstraints.EAST;
        	gbc.insets = new Insets(0, 0, 0, 25);

        	mainPanel.add(card, gbc);


        setContentPane(mainPanel);
        
        getRootPane().setDefaultButton(login);

		
		setVisible(true);
	}
	
		private void styleLabel(JLabel label) {
			label.setFont(new Font("Georgia", Font.BOLD, 12));
			label.setForeground(textColor);
			label.setPreferredSize(
			        new Dimension(320, label.getPreferredSize().height));
			label.setMaximumSize(
			        new Dimension(320, label.getPreferredSize().height));

			label.setHorizontalAlignment(SwingConstants.LEFT);
			label.setAlignmentX(Component.CENTER_ALIGNMENT);
		}
		private void stylefield(JTextField field) {
			field.setFont(new Font("Georgia", Font.BOLD, 15));
			field.setForeground(textColor);
			field.setBackground(new Color(250, 249, 253));
			field.setAlignmentX(Component.LEFT_ALIGNMENT);
			
			field.setBorder(new EmptyBorder(8, 5, 8, 5));
				   
			field.setPreferredSize(new Dimension(250, 42));
			field.setMinimumSize(new Dimension(100, 42));
		    field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
			field.setAlignmentX(Component.LEFT_ALIGNMENT);
				}
		
	
		private void login() {
			String username = usernameField.getText().trim();
			String password = new String(passwordField.getPassword());
			String role = roleComboBox.getSelectedItem().toString();
			
			if (username.isEmpty() || password.isEmpty()) {
				feedbackLabel.setForeground(Color.red);
				feedbackLabel.setText("Please enter all fields");
				
			}else if ((username.equals("admin") && password.equals("1234") && role.equals("Manager"))
					  || (username.equals("customer") && password.equals("1234") && role.equals("Customer"))
		    ) {

		        feedbackLabel.setForeground(new Color(40, 140, 95));
		        feedbackLabel.setText("Login successful!");
		        System.out.println("Username: " + username);
	            System.out.println("Role: " + role);

		        if (role.equals("Manager")) {
		            new ManagerDashboard();
		            dispose();
		            return;
		        }
			}
			
			
			
			else {
				 feedbackLabel.setForeground(Color.RED);
			     feedbackLabel.setText("Invalid login details.");

			    }

			    passwordField.setText("");
				  
		        }
			

		public static void main(String [] args) {
			
			UIManager.put("TextField.placeholderForeground",new Color(180, 180, 180));
			UIManager.put("PasswordField.placeholderForeground",new Color(180, 180, 180));
			FlatLightLaf.setup();

			new UserLogin();
		}
		
		
		
		
	}
	


