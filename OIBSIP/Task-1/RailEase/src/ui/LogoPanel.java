package ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/**
 * Custom Java2D vector logo component for RailEase.
 * Draws a modern train icon combined with a railway track,
 * brand name ("RailEase"), and optional tagline ("Your Journey, Made Easy.").
 */
public class LogoPanel extends JPanel {

    private final boolean darkBackground;
    private final boolean showTagline;
    private final int iconSize;

    /**
     * Creates a RailEase logo panel.
     *
     * @param darkBackground true when placed on a dark navy sidebar/header, false on light background
     * @param showTagline    true to show "Your Journey, Made Easy." below the brand name
     * @param iconSize       width/height of the square train badge in pixels
     */
    public LogoPanel(boolean darkBackground, boolean showTagline, int iconSize) {
        this.darkBackground = darkBackground;
        this.showTagline = showTagline;
        this.iconSize = iconSize;
        setOpaque(false);

        int textWidth = showTagline ? 200 : 145;
        int totalWidth = iconSize + 14 + textWidth;
        int totalHeight = Math.max(iconSize + 8, showTagline ? 64 : 48);
        setPreferredSize(new Dimension(totalWidth, totalHeight));
        setMinimumSize(new Dimension(totalWidth, totalHeight));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int padY = (getHeight() - iconSize) / 2;
        int x = 2;
        int y = padY;

        // Badge background gradient (Navy Blue to Royal Blue)
        GradientPaint badgeGrad = new GradientPaint(
                x, y, UITheme.NAVY_BLUE,
                x + iconSize, y + iconSize, UITheme.ROYAL_BLUE
        );
        g2.setPaint(badgeGrad);
        float arc = iconSize * 0.24f;
        g2.fill(new RoundRectangle2D.Float(x, y, iconSize, iconSize, arc, arc));

        // Subtle border highlight on dark backgrounds
        g2.setColor(new Color(56, 189, 248, 85));
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(new RoundRectangle2D.Float(x + 1.5f, y + 1.5f, iconSize - 3f, iconSize - 3f, arc - 2, arc - 2));

        // Scale inner vector drawing relative to 80x80 coordinate space
        double scale = iconSize / 80.0;
        Graphics2D iconG = (Graphics2D) g2.create();
        iconG.translate(x, y);
        iconG.scale(scale, scale);

        // Train body (white rounded cab)
        iconG.setColor(Color.WHITE);
        iconG.fill(new RoundRectangle2D.Double(21, 12, 38, 39, 12, 12));

        // Train windshield (dark navy)
        iconG.setColor(UITheme.NAVY_BLUE);
        iconG.fill(new RoundRectangle2D.Double(25, 17, 30, 17, 6, 6));

        // Windshield reflection
        iconG.setColor(new Color(30, 86, 160, 180));
        int[] rx = {27, 39, 34, 27};
        int[] ry = {19, 19, 32, 32};
        iconG.fillPolygon(rx, ry, 4);

        // Teal accent stripe
        iconG.setColor(UITheme.TEAL);
        iconG.fill(new RoundRectangle2D.Double(25, 37, 30, 3.5, 3, 3));

        // Headlights
        iconG.fillOval(27, 43, 5, 5);
        iconG.fillOval(48, 43, 5, 5);

        // Railway track perspective rails
        iconG.setColor(Color.WHITE);
        iconG.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        iconG.drawLine(29, 53, 18, 70);
        iconG.drawLine(51, 53, 62, 70);

        // Railway sleepers / ties
        iconG.setColor(new Color(56, 189, 248));
        iconG.setStroke(new BasicStroke(2.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        iconG.drawLine(25, 58, 55, 58);
        iconG.drawLine(21, 63, 59, 63);
        iconG.setColor(UITheme.TEAL);
        iconG.drawLine(17, 69, 63, 69);

        iconG.dispose();

        // Brand text next to icon
        int textX = x + iconSize + 12;
        int brandSize = Math.max(18, (int) (iconSize * 0.44));
        Font brandFont = new Font("Segoe UI", Font.BOLD, brandSize);
        g2.setFont(brandFont);
        FontMetrics fm = g2.getFontMetrics();

        int textBlockHeight = fm.getAscent() + (showTagline ? 18 : 0);
        int textY = (getHeight() - textBlockHeight) / 2 + fm.getAscent();

        // "Rail"
        g2.setColor(darkBackground ? Color.WHITE : UITheme.NAVY_BLUE);
        g2.drawString("Rail", textX, textY);
        int railWidth = fm.stringWidth("Rail");

        // "Ease"
        g2.setColor(darkBackground ? new Color(94, 234, 212) : UITheme.ROYAL_BLUE);
        g2.drawString("Ease", textX + railWidth, textY);

        // Tagline
        if (showTagline) {
            Font tagFont = new Font("Segoe UI", Font.PLAIN, Math.max(11, (int) (iconSize * 0.21)));
            g2.setFont(tagFont);
            g2.setColor(darkBackground ? new Color(203, 213, 225) : UITheme.TEAL);
            g2.drawString("Your Journey, Made Easy.", textX, textY + 18);
        }

        g2.dispose();
    }
}
