package gui;

import model.Order;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;

public class OrderTrackingBar extends JPanel {
    private static final Color DONE = new Color(22, 163, 74);
    private static final Color CURRENT = UITheme.PRIMARY;
    private static final Color TODO = new Color(203, 213, 225);

    private int currentIndex;

    public OrderTrackingBar(int currentIndex) {
        this.currentIndex = currentIndex;
        setOpaque(false);
        setPreferredSize(new Dimension(680, 92));
    }

    public void setCurrentIndex(int index) {
        this.currentIndex = index;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        String[] steps = Order.STATUS_STEPS;
        int n = steps.length;
        int w = getWidth();
        int margin = Math.max(50, w / (n * 2));
        int cy = 24;
        int r = 13;
        boolean allDone = currentIndex >= n - 1;

        int[] cx = new int[n];
        for (int i = 0; i < n; i++) {
            cx[i] = margin + i * (w - 2 * margin) / (n - 1);
        }

        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < n - 1; i++) {
            g.setColor(i < currentIndex ? DONE : TODO);
            g.drawLine(cx[i] + r, cy, cx[i + 1] - r, cy);
        }

        for (int i = 0; i < n; i++) {
            boolean done = i < currentIndex || (allDone && i == n - 1);
            boolean current = i == currentIndex && !done;

            Color fill = done ? DONE : (current ? CURRENT : Color.WHITE);
            g.setColor(fill);
            g.fill(new Ellipse2D.Double(cx[i] - r, cy - r, 2 * r, 2 * r));
            g.setStroke(new BasicStroke(2.5f));
            g.setColor(done ? DONE : (current ? CURRENT : TODO));
            g.draw(new Ellipse2D.Double(cx[i] - r, cy - r, 2 * r, 2 * r));

            if (done) {
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(cx[i] - 6, cy, cx[i] - 2, cy + 5);
                g.drawLine(cx[i] - 2, cy + 5, cx[i] + 6, cy - 5);
            } else if (current) {
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(cx[i] - 4, cy - 4, 8, 8));
            }

            boolean active = done || current;
            g.setFont(active ? UITheme.FONT_BOLD : UITheme.FONT_REGULAR);
            g.setColor(active ? UITheme.TEXT_DARK : UITheme.TEXT_MUTED);
            FontMetrics fm = g.getFontMetrics();
            String label = steps[i];
            g.drawString(label, cx[i] - fm.stringWidth(label) / 2, cy + r + 22);
        }
        g.dispose();
    }
}
