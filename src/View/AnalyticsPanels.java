package View;

import model.Product;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dark glassmorphic animated category valuation bar chart and stock health ring breakdown.
 */
public final class AnalyticsPanels {
    private AnalyticsPanels() {}

    public static class CategoryValuationChartPanel extends UITheme.RoundedPanel {
        private final List<Map.Entry<String, Double>> entries = new ArrayList<>();
        private double maxValue = 1.0;
        private float animProgress = 0f;
        private final Timer animTimer;

        private static final Color[] BAR_COLORS = {
                new Color(59, 130, 246),
                new Color(20, 184, 166),
                new Color(96, 165, 250),
                new Color(245, 158, 11),
                new Color(148, 163, 184)
        };

        public CategoryValuationChartPanel() {
            super(14, new Color(22, 30, 48, 172), new Color(148, 163, 184, 68), true);
            setGlassGradient(new Color(30, 41, 59, 178), new Color(15, 23, 42, 140));
            setSpecularRimColor(new Color(255, 255, 255, 42));
            setPreferredSize(new Dimension(420, 200));
            setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

            animTimer = new Timer(16, e -> {
                animProgress = Math.min(1f, animProgress + 0.06f);
                repaint();
                if (animProgress >= 1f) {
                    ((Timer) e.getSource()).stop();
                }
            });
        }

        public void updateData(List<Product> products) {
            Map<String, Double> map = new LinkedHashMap<>();
            for (Product p : products) {
                String cat = (p.getCategory() == null || p.getCategory().isEmpty()) ? "Uncategorized" : p.getCategory();
                map.put(cat, map.getOrDefault(cat, 0.0) + p.getTotalValue());
            }
            entries.clear();
            entries.addAll(map.entrySet());
            entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
            if (entries.size() > 5) {
                entries.subList(5, entries.size()).clear();
            }
            maxValue = entries.stream().mapToDouble(Map.Entry::getValue).max().orElse(1.0);
            if (maxValue <= 0) maxValue = 1.0;

            animProgress = 0f;
            animTimer.restart();
        }

        public void finishAnimationNow() {
            animTimer.stop();
            animProgress = 1f;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int x = 20;
            int y = 24;
            int w = getWidth() - 40;

            g2.setFont(UITheme.font(Font.BOLD, 13));
            g2.setColor(new Color(248, 250, 252));
            g2.drawString("Valuation by Category", x, y);

            g2.setFont(UITheme.font(Font.PLAIN, 11));
            g2.setColor(new Color(148, 163, 184));
            g2.drawString("Share of inventory value across top categories", x, y + 16);

            if (entries.isEmpty()) {
                g2.setFont(UITheme.font(Font.PLAIN, 12));
                g2.setColor(new Color(148, 163, 184));
                g2.drawString("No inventory data available", x, y + 58);
                g2.dispose();
                return;
            }

            float eased = 1f - (float) Math.pow(1f - animProgress, 3);
            int rowY = y + 36;
            int rowStep = 28;
            int labelWidth = 116;
            int valueWidth = 82;
            int barMaxW = Math.max(80, w - labelWidth - valueWidth - 14);

            for (int i = 0; i < entries.size(); i++) {
                Map.Entry<String, Double> entry = entries.get(i);
                Color barColor = BAR_COLORS[i % BAR_COLORS.length];

                g2.setFont(UITheme.font(Font.PLAIN, 12));
                g2.setColor(new Color(203, 213, 225));
                String cat = entry.getKey();
                if (cat.length() > 15) cat = cat.substring(0, 14) + "…";
                g2.drawString(cat, x, rowY + 11);

                int barX = x + labelWidth;
                int barY = rowY + 3;
                int barH = 8;

                g2.setColor(new Color(51, 65, 85, 130));
                g2.fill(new RoundRectangle2D.Double(barX, barY, barMaxW, barH, 6, 6));

                double ratio = entry.getValue() / maxValue;
                int fillW = Math.max(6, (int) (barMaxW * ratio * eased));
                g2.setColor(barColor);
                g2.fill(new RoundRectangle2D.Double(barX, barY, fillW, barH, 6, 6));

                g2.setFont(UITheme.font(Font.BOLD, 12));
                g2.setColor(new Color(248, 250, 252));
                String valStr = String.format("$%,.0f", entry.getValue());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(valStr, x + w - fm.stringWidth(valStr), rowY + 11);

                rowY += rowStep;
            }

            g2.dispose();
        }
    }

    public static class StockHealthChartPanel extends UITheme.RoundedPanel {
        private int inStock = 0;
        private int lowStock = 0;
        private int critical = 0;
        private int outOfStock = 0;
        private float animProgress = 0f;
        private final Timer animTimer;

        public StockHealthChartPanel() {
            super(14, new Color(22, 30, 48, 172), new Color(148, 163, 184, 68), true);
            setGlassGradient(new Color(30, 41, 59, 178), new Color(15, 23, 42, 140));
            setSpecularRimColor(new Color(255, 255, 255, 42));
            setPreferredSize(new Dimension(360, 200));
            setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

            animTimer = new Timer(16, e -> {
                animProgress = Math.min(1f, animProgress + 0.06f);
                repaint();
                if (animProgress >= 1f) {
                    ((Timer) e.getSource()).stop();
                }
            });
        }

        public void updateData(List<Product> products) {
            inStock = 0;
            lowStock = 0;
            critical = 0;
            outOfStock = 0;
            for (Product p : products) {
                int q = p.getQuantity();
                if (q <= 0) outOfStock++;
                else if (q < 5) critical++;
                else if (q < 10) lowStock++;
                else inStock++;
            }
            animProgress = 0f;
            animTimer.restart();
        }

        public void finishAnimationNow() {
            animTimer.stop();
            animProgress = 1f;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int x = 20;
            int y = 24;

            g2.setFont(UITheme.font(Font.BOLD, 13));
            g2.setColor(new Color(248, 250, 252));
            g2.drawString("Stock Health", x, y);

            g2.setFont(UITheme.font(Font.PLAIN, 11));
            g2.setColor(new Color(148, 163, 184));
            g2.drawString("SKU distribution by reorder threshold", x, y + 16);

            int total = inStock + lowStock + critical + outOfStock;
            int diameter = 104;
            int ringX = x + 8;
            int ringY = y + 36;

            if (total == 0) {
                g2.setColor(new Color(51, 65, 85));
                g2.setStroke(new BasicStroke(12f));
                g2.drawOval(ringX, ringY, diameter, diameter);
            } else {
                float eased = 1f - (float) Math.pow(1f - animProgress, 3);
                int[] counts = {inStock, lowStock, critical, outOfStock};
                Color[] colors = {
                        new Color(52, 211, 153),
                        new Color(251, 191, 36),
                        new Color(251, 146, 60),
                        new Color(248, 113, 113)
                };

                g2.setStroke(new BasicStroke(12f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                double startAngle = 90.0;
                double sweepTotal = 360.0 * eased;
                double consumed = 0.0;

                for (int i = 0; i < counts.length; i++) {
                    if (counts[i] == 0) continue;
                    double slice = 360.0 * counts[i] / total;
                    double drawSlice = Math.min(slice, Math.max(0, sweepTotal - consumed));
                    if (drawSlice > 0.5) {
                        g2.setColor(colors[i]);
                        g2.draw(new Arc2D.Double(ringX, ringY, diameter, diameter, startAngle, -drawSlice, Arc2D.OPEN));
                    }
                    startAngle -= slice;
                    consumed += slice;
                }
            }

            String centerNum = String.valueOf(total);
            g2.setFont(UITheme.font(Font.BOLD, 19));
            g2.setColor(new Color(248, 250, 252));
            FontMetrics fmNum = g2.getFontMetrics();
            int cx = ringX + diameter / 2;
            int cy = ringY + diameter / 2;
            g2.drawString(centerNum, cx - fmNum.stringWidth(centerNum) / 2, cy + 2);

            g2.setFont(UITheme.font(Font.PLAIN, 10));
            g2.setColor(new Color(148, 163, 184));
            String sub = "SKUs";
            FontMetrics fmSub = g2.getFontMetrics();
            g2.drawString(sub, cx - fmSub.stringWidth(sub) / 2, cy + 16);

            String[] labels = {"In Stock", "Low Stock", "Critical", "Out of Stock"};
            int[] counts = {inStock, lowStock, critical, outOfStock};
            Color[] colors = {
                    new Color(52, 211, 153),
                    new Color(251, 191, 36),
                    new Color(251, 146, 60),
                    new Color(248, 113, 113)
            };

            int lx = ringX + diameter + 28;
            int ly = ringY + 14;
            for (int i = 0; i < labels.length; i++) {
                g2.setColor(colors[i]);
                g2.fillOval(lx, ly - 8, 8, 8);

                g2.setFont(UITheme.font(Font.PLAIN, 12));
                g2.setColor(new Color(203, 213, 225));
                g2.drawString(labels[i], lx + 16, ly);

                g2.setFont(UITheme.font(Font.BOLD, 12));
                g2.setColor(new Color(248, 250, 252));
                String countStr = String.valueOf(counts[i]);
                int rx = getWidth() - 22;
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(countStr, rx - fm.stringWidth(countStr), ly);

                ly += 26;
            }

            g2.dispose();
        }
    }
}
