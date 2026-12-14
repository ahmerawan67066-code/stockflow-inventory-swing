package View;

import DAO.DatabaseConnection;
import DAO.ProductDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Desktop sign-in window with live 3D animated wireframe/particle backdrop and frosted card.
 */
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel dbStatusLabel;
    private UITheme.ModernButton loginButton;
    private UITheme.Animated3DBackgroundPanel bg3D;
    private boolean showPassword = false;
    private float pulsePhase = 0f;
    private Timer pulseTimer;

    public LoginFrame() {
        setTitle("StockFlow — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        setIconImage(createAppIcon());
        initComponents();
    }

    public static Image createAppIcon() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(UITheme.PRIMARY);
        g2.fillRoundRect(2, 2, 28, 28, 8, 8);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(8, 17, 4, 8, 2, 2);
        g2.fillRoundRect(14, 12, 4, 13, 2, 2);
        g2.fillRoundRect(20, 7, 4, 18, 2, 2);
        g2.dispose();
        return img;
    }

    private void initComponents() {
        bg3D = new UITheme.Animated3DBackgroundPanel(true);
        bg3D.setLayout(new GridBagLayout());
        bg3D.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        UITheme.RoundedPanel card = new UITheme.RoundedPanel(18, new Color(255, 255, 255, 185),
                new Color(255, 255, 255, 175), true);
        card.setGlassGradient(new Color(255, 255, 255, 205), new Color(248, 250, 252, 165));
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(390, 420));
        card.setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));

        GridBagConstraints fg = new GridBagConstraints();
        fg.gridx = 0;
        fg.fill = GridBagConstraints.HORIZONTAL;
        fg.weightx = 1.0;

        // Brand row
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        JLabel logoIcon = new JLabel(new ImageIcon(createAppIcon()));
        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 1));
        titleStack.setOpaque(false);
        titleStack.setPreferredSize(new Dimension(210, 36));
        JLabel appName = new JLabel("StockFlow");
        appName.setFont(UITheme.font(Font.BOLD, 18));
        appName.setForeground(UITheme.TEXT_PRIMARY);
        JLabel appSub = new JLabel("Inventory Management");
        appSub.setFont(UITheme.font(Font.PLAIN, 11));
        appSub.setForeground(UITheme.TEXT_MUTED);
        titleStack.add(appName);
        titleStack.add(appSub);
        brandRow.add(logoIcon);
        brandRow.add(titleStack);

        fg.gridy = 0;
        fg.insets = new Insets(0, 0, 14, 0);
        card.add(brandRow, fg);

        // Connection status pill
        JPanel statusPill = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.CANVAS_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        statusPill.setOpaque(false);

        JPanel pulseDot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = dbStatusLabel.getForeground();
                int alpha = (int) (70 + 130 * (0.5 + 0.5 * Math.sin(pulsePhase)));
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
                g2.fillOval(0, 2, 12, 12);
                g2.setColor(c);
                g2.fillOval(3, 5, 6, 6);
                g2.dispose();
            }
        };
        pulseDot.setOpaque(false);
        pulseDot.setPreferredSize(new Dimension(14, 16));

        dbStatusLabel = new JLabel("Checking SQL connection...");
        dbStatusLabel.setFont(UITheme.font(Font.BOLD, 12));
        dbStatusLabel.setForeground(UITheme.TEXT_SECONDARY);
        statusPill.add(pulseDot);
        statusPill.add(dbStatusLabel);

        pulseTimer = new Timer(50, e -> {
            pulsePhase += 0.16f;
            pulseDot.repaint();
        });
        pulseTimer.start();

        fg.gridy = 1;
        fg.insets = new Insets(0, 0, 16, 0);
        card.add(statusPill, fg);

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(UITheme.font(Font.BOLD, 12));
        userLabel.setForeground(UITheme.TEXT_SECONDARY);
        fg.gridy = 2;
        fg.insets = new Insets(0, 0, 5, 0);
        card.add(userLabel, fg);

        usernameField = new JTextField();
        UITheme.styleTextField(usernameField);
        usernameField.setPreferredSize(new Dimension(320, 38));
        usernameField.addActionListener(e -> handleLogin());
        fg.gridy = 3;
        fg.insets = new Insets(0, 0, 12, 0);
        card.add(usernameField, fg);

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UITheme.font(Font.BOLD, 12));
        passLabel.setForeground(UITheme.TEXT_SECONDARY);
        fg.gridy = 4;
        fg.insets = new Insets(0, 0, 5, 0);
        card.add(passLabel, fg);

        JPanel passRow = new JPanel(new BorderLayout(6, 0));
        passRow.setOpaque(false);
        passwordField = new JPasswordField();
        UITheme.styleTextField(passwordField);
        passwordField.setPreferredSize(new Dimension(250, 38));
        passwordField.addActionListener(e -> handleLogin());
        char defaultEcho = passwordField.getEchoChar();

        UITheme.ModernButton togglePassBtn = UITheme.ModernButton.secondary("Show");
        togglePassBtn.setPreferredSize(new Dimension(66, 38));
        togglePassBtn.addActionListener(e -> {
            showPassword = !showPassword;
            passwordField.setEchoChar(showPassword ? (char) 0 : defaultEcho);
            togglePassBtn.setText(showPassword ? "Hide" : "Show");
        });

        passRow.add(passwordField, BorderLayout.CENTER);
        passRow.add(togglePassBtn, BorderLayout.EAST);

        fg.gridy = 5;
        fg.insets = new Insets(0, 0, 18, 0);
        card.add(passRow, fg);

        // Sign In CTA
        loginButton = new UITheme.ModernButton("Sign In", UITheme.PRIMARY, UITheme.PRIMARY_DARK);
        loginButton.setFont(UITheme.font(Font.BOLD, 14));
        loginButton.setPreferredSize(new Dimension(320, 40));
        loginButton.addActionListener(e -> handleLogin());
        fg.gridy = 6;
        fg.insets = new Insets(0, 0, 12, 0);
        card.add(loginButton, fg);

        // Quick fill footer
        JPanel footerBar = new JPanel(new BorderLayout());
        footerBar.setOpaque(false);
        JLabel hintLabel = new JLabel("Default: admin / admin123");
        hintLabel.setFont(UITheme.font(Font.PLAIN, 11));
        hintLabel.setForeground(UITheme.TEXT_MUTED);

        JButton fillBtn = new JButton("Auto-fill");
        fillBtn.setFont(UITheme.font(Font.BOLD, 11));
        fillBtn.setForeground(UITheme.PRIMARY);
        fillBtn.setBorderPainted(false);
        fillBtn.setContentAreaFilled(false);
        fillBtn.setFocusPainted(false);
        fillBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        fillBtn.addActionListener(e -> {
            usernameField.setText("admin");
            passwordField.setText("admin123");
        });

        footerBar.add(hintLabel, BorderLayout.CENTER);
        footerBar.add(fillBtn, BorderLayout.EAST);
        fg.gridy = 7;
        fg.insets = new Insets(0, 0, 0, 0);
        card.add(footerBar, fg);

        bg3D.add(card);
        setContentPane(bg3D);

        usernameField.requestFocus();
        updateDatabaseStatus();
    }

    private void updateDatabaseStatus() {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return DatabaseConnection.testConnection();
            }

            @Override
            protected void done() {
                try {
                    boolean connected = get();
                    if (connected) {
                        dbStatusLabel.setText("MySQL Connected");
                        dbStatusLabel.setForeground(UITheme.EMERALD_TEXT);
                    } else {
                        dbStatusLabel.setText("Local SQL Mode");
                        dbStatusLabel.setForeground(UITheme.PRIMARY_DARK);
                    }
                } catch (Exception e) {
                    dbStatusLabel.setText("Local SQL Mode");
                    dbStatusLabel.setForeground(UITheme.PRIMARY_DARK);
                }
            }
        }.execute();
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        loginButton.setText("Signing in...");
        loginButton.setEnabled(false);

        new SwingWorker<Boolean, Void>() {
            private String userRole = "User";

            @Override
            protected Boolean doInBackground() {
                boolean authenticated = ProductDAO.authenticateUser(username, password);
                if (authenticated) {
                    userRole = ProductDAO.getUserRole(username);
                }
                return authenticated;
            }

            @Override
            protected void done() {
                try {
                    boolean authenticated = get();
                    if (authenticated) {
                        stopTimers();
                        SwingUtilities.invokeLater(() -> {
                            DashboardFrame dashboard = new DashboardFrame(username, userRole);
                            dashboard.setVisible(true);
                            dispose();
                        });
                    } else {
                        JOptionPane.showMessageDialog(LoginFrame.this,
                                "Invalid username or password.\n\nTry:\n• admin / admin123\n• staff / staff123",
                                "Authentication Failed",
                                JOptionPane.ERROR_MESSAGE);
                        passwordField.setText("");
                        usernameField.requestFocus();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            "Authentication error: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    loginButton.setText("Sign In");
                    loginButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void stopTimers() {
        if (pulseTimer != null) pulseTimer.stop();
        if (bg3D != null) bg3D.stopAnimation();
    }

    @Override
    public void dispose() {
        stopTimers();
        super.dispose();
    }
}
