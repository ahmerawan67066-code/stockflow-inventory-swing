package View;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Shared design tokens and custom-painted Swing components.
 */
public final class UITheme {
    private UITheme() {}

    // Neutral Zinc & Cobalt Enterprise Palette
    public static final Color SIDEBAR_BG = new Color(24, 24, 27);         // #18181B
    public static final Color SIDEBAR_SURFACE = new Color(39, 39, 42);    // #27272A
    public static final Color SIDEBAR_HOVER = new Color(46, 46, 51);      // #2E2E33
    public static final Color SIDEBAR_TEXT = new Color(212, 212, 216);    // #D4D4D8
    public static final Color SIDEBAR_MUTED = new Color(113, 113, 122);   // #71717A

    public static final Color CANVAS_BG = new Color(247, 248, 250);       // #F7F8FA
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_SUBTLE = new Color(228, 228, 231);   // #E4E4E7
    public static final Color BORDER_FOCUS = new Color(37, 99, 235);      // #2563EB

    public static final Color TEXT_PRIMARY = new Color(24, 24, 27);       // #18181B
    public static final Color TEXT_SECONDARY = new Color(82, 82, 91);     // #52525B
    public static final Color TEXT_MUTED = new Color(113, 113, 122);      // #71717A

    public static final Color PRIMARY = new Color(37, 99, 235);           // #2563EB
    public static final Color PRIMARY_DARK = new Color(29, 78, 216);      // #1D4ED8
    public static final Color PRIMARY_SOFT = new Color(239, 246, 255);    // #EFF6FF
    public static final Color TEAL = new Color(13, 148, 136);             // #0D9488

    public static final Color EMERALD = new Color(16, 185, 129);
    public static final Color EMERALD_BG = new Color(236, 253, 245);
    public static final Color EMERALD_TEXT = new Color(6, 95, 70);

    public static final Color AMBER = new Color(217, 119, 6);
    public static final Color AMBER_BG = new Color(254, 243, 199);
    public static final Color AMBER_TEXT = new Color(146, 64, 14);

    public static final Color ORANGE = new Color(234, 88, 12);
    public static final Color ORANGE_BG = new Color(255, 237, 213);
    public static final Color ORANGE_TEXT = new Color(154, 52, 18);

    public static final Color ROSE = new Color(220, 38, 38);
    public static final Color ROSE_BG = new Color(254, 226, 226);
    public static final Color ROSE_TEXT = new Color(153, 27, 27);

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    public static Color blend(Color c1, Color c2, float ratio) {
        ratio = Math.max(0f, Math.min(1f, ratio));
        int r = (int) (c1.getRed() * (1 - ratio) + c2.getRed() * ratio);
        int g = (int) (c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio);
        int b = (int) (c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio);
        return new Color(r, g, b);
    }

    public static void styleTextField(JTextField field) {
        field.setFont(font(Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        Border normal = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
        Border focused = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_FOCUS, 2, true),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)
        );
        field.setBorder(normal);
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { field.setBorder(focused); }
            @Override public void focusLost(FocusEvent e) { field.setBorder(normal); }
        });
    }

    public static void styleDarkTextField(JTextField field) {
        field.setFont(font(Font.PLAIN, 13));
        field.setForeground(new Color(248, 250, 252));
        field.setCaretColor(new Color(248, 250, 252));
        field.setBackground(new Color(30, 41, 59));
        Border normal = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
        Border focused = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(96, 165, 250), 2, true),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)
        );
        field.setBorder(normal);
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { field.setBorder(focused); }
            @Override public void focusLost(FocusEvent e) { field.setBorder(normal); }
        });
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(font(Font.PLAIN, 12));
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true));
    }

    public static void styleDarkComboBox(JComboBox<String> combo) {
        combo.setFont(font(Font.PLAIN, 12));
        combo.setForeground(new Color(248, 250, 252));
        combo.setBackground(new Color(30, 41, 59));
        combo.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 1, true));

        UIDefaults d = new UIDefaults();
        Painter<JComponent> darkBg = (g, c, w, h) -> {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(30, 41, 59));
            g.fillRect(0, 0, w, h);
        };
        d.put("ComboBox[Enabled].backgroundPainter", darkBg);
        d.put("ComboBox[Focused].backgroundPainter", darkBg);
        d.put("ComboBox[MouseOver].backgroundPainter", (Painter<JComponent>) (g, c, w, h) -> {
            g.setColor(new Color(38, 52, 74));
            g.fillRect(0, 0, w, h);
        });
        combo.putClientProperty("Nimbus.Overrides", d);
        combo.putClientProperty("Nimbus.Overrides.InheritDefaults", Boolean.TRUE);

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? new Color(37, 99, 235) : new Color(30, 41, 59));
                setForeground(new Color(248, 250, 252));
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return this;
            }
        });
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scrollPane.getHorizontalScrollBar().setUI(new ThinScrollBarUI());
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
    }

    public static class ThinScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(212, 212, 216);
            this.trackColor = Color.WHITE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (!c.isEnabled() || r.width > r.height && r.width < 10 || r.height < 10) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging ? new Color(161, 161, 170) : new Color(212, 212, 216));
            g2.fill(new RoundRectangle2D.Double(r.x + 1, r.y + 2, r.width - 2, r.height - 4, 6, 6));
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(15, 23, 42, 70));
            g2.fillRect(r.x, r.y, r.width, r.height);
            g2.dispose();
        }
    }

    /**
     * Crisp rounded card surface with optional glassmorphic gradient, specular highlight rim, and elevation.
     */
    public static class RoundedPanel extends JPanel {
        private final int arc;
        private Color borderColor;
        private final boolean shadow;
        private Color glassTop;
        private Color glassBottom;
        private Color specularRimColor = new Color(255, 255, 255, 195);

        public RoundedPanel(int arc, Color bgColor, Color borderColor, boolean shadow) {
            this.arc = arc;
            this.borderColor = borderColor;
            this.shadow = shadow;
            setBackground(bgColor);
            setOpaque(false);
        }

        public void setGlassGradient(Color top, Color bottom) {
            this.glassTop = top;
            this.glassBottom = bottom;
            repaint();
        }

        public void setSpecularRimColor(Color specularRimColor) {
            this.specularRimColor = specularRimColor;
            repaint();
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int pad = shadow ? 2 : 0;
            int w = getWidth() - pad * 2;
            int h = getHeight() - pad * 2;

            if (shadow) {
                g2.setColor(new Color(0, 0, 0, 55));
                g2.fill(new RoundRectangle2D.Double(pad, pad + 2, w, h, arc, arc));
            }

            Shape cardShape = new RoundRectangle2D.Double(pad, pad, w - 1, h - 1, arc, arc);
            if (glassTop != null && glassBottom != null) {
                g2.setPaint(new GradientPaint(0, pad, glassTop, 0, pad + h, glassBottom));
            } else {
                g2.setColor(getBackground());
            }
            g2.fill(cardShape);

            // Inner specular glass highlight rim
            if (glassTop != null && specularRimColor != null) {
                g2.setColor(specularRimColor);
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Double(pad + 1, pad + 1, w - 3, h - 3, Math.max(2, arc - 2), Math.max(2, arc - 2)));
            }

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(cardShape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Button with smooth animated hover transition and optional hairline border for secondary actions.
     */
    public static class ModernButton extends JButton {
        private Color baseColor;
        private Color hoverColor;
        private Color outlineColor;
        private float hoverProgress = 0f;
        private boolean hovered = false;
        private boolean pressed = false;
        private final Timer animTimer;
        private int arc = 8;

        public ModernButton(String text, Color baseColor, Color hoverColor) {
            this(text, baseColor, hoverColor, Color.WHITE, null);
        }

        public ModernButton(String text, Color baseColor, Color hoverColor, Color fgColor, Color outlineColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.outlineColor = outlineColor;
            setForeground(fgColor);
            setFont(font(Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));

            animTimer = new Timer(16, e -> {
                float target = hovered ? 1f : 0f;
                if (Math.abs(hoverProgress - target) < 0.08f) {
                    hoverProgress = target;
                    ((Timer) e.getSource()).stop();
                } else {
                    hoverProgress += (target > hoverProgress ? 0.14f : -0.14f);
                }
                repaint();
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        animTimer.start();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    animTimer.start();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = true;
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        public static ModernButton secondary(String text) {
            return new ModernButton(text, Color.WHITE, new Color(244, 244, 245), TEXT_PRIMARY, BORDER_SUBTLE);
        }

        public static ModernButton darkGlassSecondary(String text) {
            return new ModernButton(text, new Color(30, 41, 59, 210), new Color(51, 65, 85, 235),
                    new Color(241, 245, 249), new Color(71, 85, 105, 190));
        }

        public static ModernButton darkGlassDanger(String text) {
            return new ModernButton(text, new Color(127, 29, 29, 130), new Color(185, 28, 28, 185),
                    new Color(254, 202, 202), new Color(239, 68, 68, 160));
        }

        public static ModernButton dangerOutline(String text) {
            return new ModernButton(text, new Color(254, 242, 242), ROSE_BG, ROSE_TEXT, new Color(254, 202, 202));
        }

        public void setArc(int arc) {
            this.arc = arc;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = isEnabled()
                    ? blend(baseColor, hoverColor, hoverProgress)
                    : new Color(228, 228, 231);
            if (pressed && isEnabled()) {
                fill = blend(fill, Color.BLACK, 0.06f);
            }

            Shape shape = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setColor(fill);
            g2.fill(shape);
            if (outlineColor != null) {
                g2.setColor(outlineColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Sidebar navigation item with subtle active state and numeric alert pill.
     */
    public static class SidebarNavButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;
        private int badgeCount = 0;

        public SidebarNavButton(String text) {
            super(text);
            setFont(font(Font.BOLD, 13));
            setForeground(SIDEBAR_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : SIDEBAR_TEXT);
            repaint();
        }

        public void setBadgeCount(int count) {
            this.badgeCount = count;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(SIDEBAR_SURFACE);
                g2.fill(new RoundRectangle2D.Double(6, 2, getWidth() - 12, getHeight() - 4, 8, 8));
                g2.setColor(PRIMARY);
                g2.fill(new RoundRectangle2D.Double(6, 9, 3, getHeight() - 18, 3, 3));
            } else if (hovered) {
                g2.setColor(new Color(39, 39, 42, 140));
                g2.fill(new RoundRectangle2D.Double(6, 2, getWidth() - 12, getHeight() - 4, 8, 8));
            }

            if (badgeCount > 0) {
                String badge = String.valueOf(badgeCount);
                g2.setFont(font(Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                int bw = Math.max(20, fm.stringWidth(badge) + 10);
                int bh = 18;
                int bx = getWidth() - bw - 12;
                int by = (getHeight() - bh) / 2;
                g2.setColor(new Color(220, 38, 38));
                g2.fill(new RoundRectangle2D.Double(bx, by, bw, bh, 9, 9));
                g2.setColor(Color.WHITE);
                int tx = bx + (bw - fm.stringWidth(badge)) / 2;
                int ty = by + ((bh - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(badge, tx, ty);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Real-time 3D animated background with perspective-projected rotating wireframe cubes,
     * a 3D wave lattice, and depth-sorted connected nodes.
     */
    public static class Animated3DBackgroundPanel extends JPanel {
        private static final int[][] CUBE_EDGES = {
                {0, 1}, {1, 2}, {2, 3}, {3, 0},
                {4, 5}, {5, 6}, {6, 7}, {7, 4},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };
        private static final double[][] CUBE_VERTS = {
                {-1, -1, -1}, {1, -1, -1}, {1, 1, -1}, {-1, 1, -1},
                {-1, -1, 1},  {1, -1, 1},  {1, 1, 1},  {-1, 1, 1}
        };

        private static class FloatingCube {
            double cx, cy, cz, size, rx, ry, rz, drx, dry, drz, driftPhase, speed;
            Color color;
        }

        private static class Node3D {
            double x, y, z, vx, vy, vz;
        }

        private final List<FloatingCube> cubes = new ArrayList<>();
        private final List<Node3D> nodes = new ArrayList<>();
        private final boolean darkMode;
        private double wavePhase = 0.6;
        private final Timer timer;

        public Animated3DBackgroundPanel(boolean darkMode) {
            this.darkMode = darkMode;
            setOpaque(true);
            initScene();
            timer = new Timer(33, e -> {
                stepAnimation();
                repaint();
            });
            timer.start();
        }

        private void initScene() {
            Random rng = new Random(42L);
            Color[] palette = darkMode
                    ? new Color[]{new Color(96, 165, 250), new Color(45, 212, 191), new Color(148, 163, 184)}
                    : new Color[]{new Color(37, 99, 235), new Color(13, 148, 136), new Color(71, 85, 105)};

            double[][] anchors = {
                    {-0.46, -0.28, 2.7, 0.25},
                    {0.44, -0.24, 3.0, 0.21},
                    {-0.38, 0.30, 3.2, 0.20},
                    {0.40, 0.28, 2.6, 0.26},
                    {0.02, -0.02, 3.7, 0.32}
            };
            for (int i = 0; i < anchors.length; i++) {
                FloatingCube c = new FloatingCube();
                c.cx = anchors[i][0];
                c.cy = anchors[i][1];
                c.cz = anchors[i][2];
                c.size = anchors[i][3];
                c.rx = 0.4 + i * 0.55;
                c.ry = 0.7 + i * 0.45;
                c.rz = 0.2 + i * 0.3;
                c.drx = 0.008 + i * 0.002;
                c.dry = 0.011 + (i % 2) * 0.003;
                c.drz = 0.005;
                c.driftPhase = i * 1.3;
                c.speed = 0.018;
                c.color = palette[i % palette.length];
                cubes.add(c);
            }

            for (int i = 0; i < 26; i++) {
                Node3D n = new Node3D();
                n.x = (rng.nextDouble() - 0.5) * 1.5;
                n.y = (rng.nextDouble() - 0.5) * 1.0;
                n.z = 1.9 + rng.nextDouble() * 2.2;
                n.vx = (rng.nextDouble() - 0.5) * 0.0025;
                n.vy = (rng.nextDouble() - 0.5) * 0.0020;
                n.vz = (rng.nextDouble() - 0.5) * 0.0030;
                nodes.add(n);
            }
        }

        public void stepAnimation() {
            wavePhase += 0.035;
            for (FloatingCube c : cubes) {
                c.rx += c.drx;
                c.ry += c.dry;
                c.rz += c.drz;
                c.driftPhase += c.speed;
            }
            for (Node3D n : nodes) {
                n.x += n.vx;
                n.y += n.vy;
                n.z += n.vz;
                if (n.x < -0.8 || n.x > 0.8) n.vx = -n.vx;
                if (n.y < -0.55 || n.y > 0.55) n.vy = -n.vy;
                if (n.z < 1.7 || n.z > 4.3) n.vz = -n.vz;
            }
        }

        public void stopAnimation() {
            if (timer != null) timer.stop();
        }

        private Point project(double x, double y, double z, int w, int h) {
            double fov = Math.min(w, h) * 1.35;
            double sx = w * 0.5 + (x / z) * fov;
            double sy = h * 0.5 + (y / z) * fov;
            return new Point((int) Math.round(sx), (int) Math.round(sy));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (darkMode) {
                g2.setPaint(new GradientPaint(0, 0, new Color(17, 24, 39), w, h, new Color(24, 24, 27)));
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(233, 239, 249), w, h, new Color(219, 229, 244)));
            }
            g2.fillRect(0, 0, w, h);

            float gx1 = (float) (w * (0.25 + 0.12 * Math.sin(wavePhase * 0.5)));
            float gy1 = (float) (h * (0.25 + 0.10 * Math.cos(wavePhase * 0.4)));
            float rad = Math.max(220f, Math.min(w, h) * 0.55f);
            g2.setPaint(new RadialGradientPaint(gx1, gy1, rad,
                    new float[]{0f, 1f},
                    new Color[]{
                            darkMode ? new Color(37, 99, 235, 65) : new Color(59, 130, 246, 44),
                            new Color(37, 99, 235, 0)
                    }));
            g2.fillRect(0, 0, w, h);

            float gx2 = (float) (w * (0.78 + 0.10 * Math.cos(wavePhase * 0.45)));
            float gy2 = (float) (h * (0.75 + 0.10 * Math.sin(wavePhase * 0.55)));
            g2.setPaint(new RadialGradientPaint(gx2, gy2, rad,
                    new float[]{0f, 1f},
                    new Color[]{
                            darkMode ? new Color(13, 148, 136, 50) : new Color(13, 148, 136, 36),
                            new Color(13, 148, 136, 0)
                    }));
            g2.fillRect(0, 0, w, h);

            // Perspective 3D Wave Grid
            int cols = 13;
            int rows = 7;
            Point[][] gridPts = new Point[rows][cols];
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    double nx = (c / (double) (cols - 1) - 0.5) * 2.5;
                    double nz = 2.0 + r * 0.45;
                    double ny = 0.46 + 0.06 * Math.sin(nx * 2.2 + wavePhase + r * 0.55);
                    gridPts[r][c] = project(nx, ny, nz, w, h);
                }
            }
            g2.setStroke(new BasicStroke(1f));
            for (int r = 0; r < rows; r++) {
                int alpha = darkMode ? Math.max(14, 48 - r * 5) : Math.max(16, 56 - r * 6);
                g2.setColor(darkMode ? new Color(148, 163, 184, alpha) : new Color(71, 85, 105, alpha));
                for (int c = 0; c < cols - 1; c++) {
                    g2.drawLine(gridPts[r][c].x, gridPts[r][c].y, gridPts[r][c + 1].x, gridPts[r][c + 1].y);
                }
                if (r < rows - 1) {
                    for (int c = 0; c < cols; c++) {
                        g2.drawLine(gridPts[r][c].x, gridPts[r][c].y, gridPts[r + 1][c].x, gridPts[r + 1][c].y);
                    }
                }
            }

            // 3D Connected Particle Constellation
            Point[] projNodes = new Point[nodes.size()];
            for (int i = 0; i < nodes.size(); i++) {
                Node3D n = nodes.get(i);
                projNodes[i] = project(n.x, n.y, n.z, w, h);
            }
            for (int i = 0; i < nodes.size(); i++) {
                for (int j = i + 1; j < nodes.size(); j++) {
                    double dist = Math.hypot(projNodes[i].x - projNodes[j].x, projNodes[i].y - projNodes[j].y);
                    if (dist < 185) {
                        int alpha = (int) ((1.0 - dist / 185.0) * (darkMode ? 85 : 64));
                        g2.setColor(darkMode ? new Color(96, 165, 250, alpha) : new Color(37, 99, 235, alpha));
                        g2.drawLine(projNodes[i].x, projNodes[i].y, projNodes[j].x, projNodes[j].y);
                    }
                }
            }
            for (int i = 0; i < nodes.size(); i++) {
                Node3D n = nodes.get(i);
                int r = Math.max(3, (int) Math.round(11.0 / n.z));
                int alpha = Math.min(200, Math.max(50, (int) (220 - n.z * 30)));
                g2.setColor(darkMode ? new Color(147, 197, 253, alpha) : new Color(37, 99, 235, alpha));
                g2.fillOval(projNodes[i].x - r / 2, projNodes[i].y - r / 2, r, r);
            }

            // Rotating 3D Wireframe Cubes
            for (FloatingCube cube : cubes) {
                double bobY = cube.cy + 0.025 * Math.sin(cube.driftPhase);
                Point[] pts = new Point[8];
                double[] zVals = new double[8];

                double cosX = Math.cos(cube.rx), sinX = Math.sin(cube.rx);
                double cosY = Math.cos(cube.ry), sinY = Math.sin(cube.ry);
                double cosZ = Math.cos(cube.rz), sinZ = Math.sin(cube.rz);

                for (int i = 0; i < 8; i++) {
                    double vx = CUBE_VERTS[i][0] * cube.size;
                    double vy = CUBE_VERTS[i][1] * cube.size;
                    double vz = CUBE_VERTS[i][2] * cube.size;

                    double y1 = vy * cosX - vz * sinX;
                    double z1 = vy * sinX + vz * cosX;
                    double x2 = vx * cosY + z1 * sinY;
                    double z2 = -vx * sinY + z1 * cosY;
                    double x3 = x2 * cosZ - y1 * sinZ;
                    double y3 = x2 * sinZ + y1 * cosZ;

                    zVals[i] = cube.cz + z2;
                    pts[i] = project(cube.cx + x3, bobY + y3, zVals[i], w, h);
                }

                Path2D face = new Path2D.Double();
                face.moveTo(pts[0].x, pts[0].y);
                face.lineTo(pts[1].x, pts[1].y);
                face.lineTo(pts[2].x, pts[2].y);
                face.lineTo(pts[3].x, pts[3].y);
                face.closePath();
                g2.setColor(new Color(cube.color.getRed(), cube.color.getGreen(), cube.color.getBlue(), darkMode ? 28 : 22));
                g2.fill(face);

                g2.setStroke(new BasicStroke(1.4f));
                g2.setColor(new Color(cube.color.getRed(), cube.color.getGreen(), cube.color.getBlue(), darkMode ? 115 : 95));
                for (int[] edge : CUBE_EDGES) {
                    g2.drawLine(pts[edge[0]].x, pts[edge[0]].y, pts[edge[1]].x, pts[edge[1]].y);
                }

                g2.setColor(new Color(cube.color.getRed(), cube.color.getGreen(), cube.color.getBlue(), darkMode ? 160 : 135));
                for (int i = 0; i < 8; i++) {
                    if (zVals[i] > 0.5) {
                        g2.fillOval(pts[i].x - 2, pts[i].y - 2, 4, 4);
                    }
                }
            }

            g2.dispose();
        }
    }
}
