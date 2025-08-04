package lanoxkododev.uioverrides;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicProgressBarUI;

public class ProgressBarOverride extends BasicProgressBarUI {
    @Override
    protected void paintDeterminate(Graphics g, JComponent c) {
        super.paintDeterminate(g, c);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        Rectangle bounds = progressBar.getBounds();
        int progressWidth = (int) (bounds.width * progressBar.getPercentComplete());

        // Draw the custom progress foreground
        GradientPaint gradient = new GradientPaint(0, 0, Color.decode("#004008"), progressWidth, 0, Color.decode("#00FF22"));
        g2.setPaint(gradient);
        g2.fillRect(0, 0, progressWidth, bounds.height);

        // Set the text color (for better visibility)
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Linux Libertine G", Font.BOLD, 14));

        // Draw the text (centered)
        String text = progressBar.getString();
        FontMetrics metrics = g2.getFontMetrics();
        int textWidth = metrics.stringWidth(text);
        int textHeight = metrics.getAscent();

        // Center the text on the progress bar
        int x = (bounds.width - textWidth) / 2;
        int y = ((bounds.height + textHeight) / 2) - 2;

        g2.drawString(text, x, y);
    }
}