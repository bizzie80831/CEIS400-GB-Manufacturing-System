import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * MaintenanceEmployeeWindow - Mobile-Style Interface
 * Provides maintenance employees with a simplified, mobile-app-like interface
 * to view notifications and track their equipment orders
 */
public class MaintenanceEmployeeWindow extends JFrame {
    
	private int employeeID;
	private String employeeName;
	private int unreadNotificationCount;
    
	// Color scheme - Mobile-friendly
	private final Color PRIMARY_COLOR = new Color(41, 128, 185);
	private final Color ACCENT_COLOR = new Color(231, 76, 60);
	private final Color SUCCESS_COLOR = new Color(39, 174, 96);
	private final Color BACKGROUND_COLOR = new Color(245, 247, 250);
	private final Color CARD_COLOR = Color.WHITE;
    
	public MaintenanceEmployeeWindow(int employeeID, String employeeName) {
		this.employeeID = employeeID;
		this.employeeName = employeeName;
        
		setTitle("GB Manufacturing - Mobile Portal");
		setSize(420, 720);  // Mobile phone dimensions
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);
		getContentPane().setBackground(BACKGROUND_COLOR);
        
		// Fetch unread notification count
		NotificationService notificationService = new NotificationService();
		unreadNotificationCount = notificationService.getUnreadCount("MaintenanceEmployee", String.valueOf(employeeID));
        
		// Main panel
		JPanel mainPanel = new JPanel(new BorderLayout());
		mainPanel.setBackground(BACKGROUND_COLOR);
        
		// Add components
		mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
		mainPanel.add(createMenuPanel(), BorderLayout.CENTER);
		mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);
        
		add(mainPanel);
		setVisible(true);
	}
    
	private JPanel createHeaderPanel() {
		JPanel headerPanel = new JPanel();
		headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
		headerPanel.setBackground(PRIMARY_COLOR);
		headerPanel.setBorder(new EmptyBorder(25, 20, 25, 20));
        
		// Welcome message
		JLabel welcomeLabel = new JLabel("Welcome,");
		welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 16));
		welcomeLabel.setForeground(new Color(220, 230, 240));
		welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
		JLabel nameLabel = new JLabel(employeeName);
		nameLabel.setFont(new Font("Arial", Font.BOLD, 24));
		nameLabel.setForeground(Color.WHITE);
		nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
		JLabel roleLabel = new JLabel("Maintenance Employee");
		roleLabel.setFont(new Font("Arial", Font.ITALIC, 14));
		roleLabel.setForeground(new Color(220, 230, 240));
		roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
		headerPanel.add(welcomeLabel);
		headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
		headerPanel.add(nameLabel);
		headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
		headerPanel.add(roleLabel);
        
		return headerPanel;
	}
    
	private JPanel createMenuPanel() {
		JPanel menuPanel = new JPanel();
		menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
		menuPanel.setBackground(BACKGROUND_COLOR);
		menuPanel.setBorder(new EmptyBorder(30, 20, 30, 20));
        
		// Notifications button with badge
		JButton notificationsButton = createMobileButton(
			"🔔 Notifications",
			"View your equipment notifications",
			unreadNotificationCount,
			PRIMARY_COLOR
		);
        
		notificationsButton.addActionListener(e -> {
			dispose();
			new ViewNotificationsWindow(employeeID, employeeName).setVisible(true);
		});
        
		// My Orders button
		JButton ordersButton = createMobileButton(
			"📦 My Orders",
			"Track equipment requests",
			0,
			SUCCESS_COLOR
		);
        
		ordersButton.addActionListener(e -> {
			dispose();
			new ViewMyOrdersWindow(employeeID, employeeName).setVisible(true);
		});
        
		// My Equipment button
		JButton myEquipmentButton = createMobileButton(
			"🔧 My Equipment",
			"View checked out items",
			0,
			new Color(142, 68, 173)
		);
        
		myEquipmentButton.addActionListener(e -> {
			dispose();
			new MyEquipmentWindow(employeeID, employeeName).setVisible(true);
		});
        
		menuPanel.add(notificationsButton);
		menuPanel.add(Box.createRigidArea(new Dimension(0, 20)));
		menuPanel.add(ordersButton);
		menuPanel.add(Box.createRigidArea(new Dimension(0, 20)));
		menuPanel.add(myEquipmentButton);
		menuPanel.add(Box.createVerticalGlue());
        
		return menuPanel;
	}
    
	private JButton createMobileButton(String title, String description, int badgeCount, Color bgColor) {
		JButton button = new JButton() {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2d = (Graphics2D) g.create();
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
				// Draw card background with shadow
				g2d.setColor(new Color(0, 0, 0, 20));
				g2d.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 20, 20);
                
				g2d.setColor(CARD_COLOR);
				g2d.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 20, 20);
                
				// Draw left accent bar
				Color startColor = bgColor;
				Color endColor = new Color(
					Math.min(255, bgColor.getRed() + 30),
					Math.min(255, bgColor.getGreen() + 30),
					Math.min(255, bgColor.getBlue() + 30)
				);
				GradientPaint gradient = new GradientPaint(0, 0, startColor, 0, getHeight(), endColor);
				g2d.setPaint(gradient);
				g2d.fillRoundRect(0, 0, 8, getHeight() - 3, 20, 20);
                
				g2d.dispose();
			}
		};
        
		button.setLayout(new BorderLayout(15, 0));
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setContentAreaFilled(false);
		button.setOpaque(false);
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));
		button.setPreferredSize(new Dimension(360, 100));
		button.setMaximumSize(new Dimension(360, 100));
		button.setBorder(new EmptyBorder(20, 25, 20, 20));
        
		// Extract icon
		String icon = "";
		String buttonText = title;
		if (title.length() > 0 && Character.isHighSurrogate(title.charAt(0))) {
			icon = title.substring(0, 2);
			buttonText = title.substring(2).trim();
		} else if (title.length() > 0) {
			icon = title.substring(0, 1);
			buttonText = title.substring(1).trim();
		}
        
		// Icon label
		JLabel iconLabel = new JLabel(icon);
		iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
		iconLabel.setHorizontalAlignment(JLabel.CENTER);
        
		// Text panel
		JPanel textPanel = new JPanel();
		textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
		textPanel.setOpaque(false);
        
		JLabel titleLabel = new JLabel(buttonText);
		titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
		titleLabel.setForeground(new Color(44, 62, 80));
		titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
		JLabel descLabel = new JLabel(description);
		descLabel.setFont(new Font("Arial", Font.PLAIN, 13));
		descLabel.setForeground(new Color(127, 140, 141));
		descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
		textPanel.add(titleLabel);
		textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
		textPanel.add(descLabel);
        
		// Right panel (badge or arrow)
		JPanel rightPanel = new JPanel(new BorderLayout());
		rightPanel.setOpaque(false);
        
		if (badgeCount > 0) {
			JLabel badgeLabel = createBadgeLabel(badgeCount);
			rightPanel.add(badgeLabel, BorderLayout.CENTER);
		} else {
			JLabel arrowLabel = new JLabel("›");
			arrowLabel.setFont(new Font("Arial", Font.BOLD, 32));
			arrowLabel.setForeground(new Color(189, 195, 199));
			rightPanel.add(arrowLabel, BorderLayout.CENTER);
		}
        
		button.add(iconLabel, BorderLayout.WEST);
		button.add(textPanel, BorderLayout.CENTER);
		button.add(rightPanel, BorderLayout.EAST);
        
		// Hover effect
		button.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseEntered(java.awt.event.MouseEvent evt) {
				button.setBorder(new EmptyBorder(17, 22, 23, 23));
			}
			public void mouseExited(java.awt.event.MouseEvent evt) {
				button.setBorder(new EmptyBorder(20, 25, 20, 20));
			}
		});
        
		return button;
	}
    
	private JLabel createBadgeLabel(int count) {
		JLabel badge = new JLabel(String.valueOf(count)) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2d = (Graphics2D) g.create();
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
				// Draw red circle
				g2d.setColor(ACCENT_COLOR);
				g2d.fillOval(0, 0, getWidth(), getHeight());
                
				g2d.dispose();
				super.paintComponent(g);
			}
		};
        
		badge.setFont(new Font("Arial", Font.BOLD, 14));
		badge.setForeground(Color.WHITE);
		badge.setHorizontalAlignment(JLabel.CENTER);
		badge.setVerticalAlignment(JLabel.CENTER);
		badge.setPreferredSize(new Dimension(32, 32));
		badge.setMinimumSize(new Dimension(32, 32));
		badge.setMaximumSize(new Dimension(32, 32));
		badge.setOpaque(false);
        
		return badge;
	}
    
	private JPanel createFooterPanel() {
		JPanel footerPanel = new JPanel(new BorderLayout());
		footerPanel.setBackground(new Color(44, 62, 80));
		footerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
		JLabel footerLabel = new JLabel("© 2025 GB Manufacturing");
		footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		footerLabel.setForeground(new Color(189, 195, 199));
		footerLabel.setHorizontalAlignment(JLabel.CENTER);
        
		// Logout button
		JButton logoutButton = new JButton("🚪 Logout");
		logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
		logoutButton.setBackground(new Color(192, 57, 43));
		logoutButton.setForeground(Color.WHITE);
		logoutButton.setFocusPainted(false);
		logoutButton.setBorderPainted(false);
		logoutButton.setOpaque(true);
		logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		logoutButton.setPreferredSize(new Dimension(110, 35));
        
		logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseEntered(java.awt.event.MouseEvent evt) {
				logoutButton.setBackground(new Color(231, 76, 60));
			}
			public void mouseExited(java.awt.event.MouseEvent evt) {
				logoutButton.setBackground(new Color(192, 57, 43));
			}
		});
        
		logoutButton.addActionListener(e -> {
			dispose();
			new DepotStaffLoginScreen();
		});
        
		footerPanel.add(footerLabel, BorderLayout.CENTER);
		footerPanel.add(logoutButton, BorderLayout.EAST);
        
		return footerPanel;
	}
}
