package lanoxkododev.uioverrides;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class ScrollBarOverride extends BasicScrollBarUI {

	private final Dimension d = new Dimension();

	@SuppressWarnings("serial")
	@Override
	protected JButton createDecreaseButton(int orientation)
	{
		return new JButton() {
			@Override
			public Dimension getPreferredSize()
			{
				return d;
			}
		};
	}

	@SuppressWarnings("serial")
	@Override
	protected JButton createIncreaseButton(int orientation)
	{
		return new JButton() {
			@Override
			public Dimension getPreferredSize()
			{
				return d;
			}
		};
	}
	
	protected void generalPainter(Graphics g, JComponent c, Rectangle r)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		Color color = null;
		JScrollBar sb = (JScrollBar) c;
		
		if (!sb.isEnabled() || r.width > r.height) return;
		else if (isDragging) color = Color.DARK_GRAY;
		else if (isThumbRollover()) color = Color.LIGHT_GRAY;
		else color = Color.GRAY;
		
		g2.setPaint(color);
		g2.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
		g2.setPaint(Color.BLACK);
		g2.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);
		g2.dispose();
	}

	@Override
	protected void paintTrack(Graphics g, JComponent c, Rectangle r)
	{
		g.setColor(Color.decode("#2e261d"));
		g.fillRect(r.x, r.y, r.width, r.height);
	}

	@Override
	protected void paintThumb(Graphics g, JComponent c, Rectangle r)
	{
		generalPainter(g, c, r);
	}

	@Override
	protected void setThumbBounds(int x, int y, int width, int height)
	{
		super.setThumbBounds(x, y, width, height);
		scrollbar.repaint();
	}
}