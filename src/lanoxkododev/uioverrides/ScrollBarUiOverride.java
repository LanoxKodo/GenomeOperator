package lanoxkododev.uioverrides;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class ScrollBarUiOverride extends BasicScrollBarUI {

	@Override
	protected void configureScrollBarColors()
	{
		this.thumbColor = Color.decode("#6c3d09");
		this.trackColor = Color.decode("#1c1207");
	}

	@Override
	protected JButton createDecreaseButton(int orientation)
	{
		return createZeroButton();
	}

	@Override
	protected JButton createIncreaseButton(int orientation)
	{
		return createZeroButton();
	}

	private JButton createZeroButton()
	{
		JButton button = new JButton();
		button.setPreferredSize(new Dimension(0, 0));
		button.setBorderPainted(false);
		button.setFocusPainted(false);
		return button;
	}

	@Override
	protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds)
	{
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		int width = thumbBounds.width;
		int height = thumbBounds.height;
		int minSize = 20;
		if (width < minSize) width = minSize;
		if (height < minSize) height = minSize;

		int stripeWidth = Math.min(width, height) / 6;
		if (width > height) stripeWidth = Math.min(width, height) / 6;
		else stripeWidth = Math.min(width, height) / 10;
		
		int gapWidth = (Math.max(width, height) - 2 * stripeWidth) / 3;

		int remainingSpace = Math.max(width, height) - 2 * stripeWidth - 2 * gapWidth;
		if (remainingSpace > 0) stripeWidth += remainingSpace / 2;

		BufferedImage stripedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D imgG2 = stripedImage.createGraphics();

		imgG2.setColor(Color.decode("#724007"));
		imgG2.fillRect(0, 0, width, height);
		if (width > height)
		{
			int leftStripeX = (width - 2 * stripeWidth - gapWidth) / 2;
			int rightStripeX = leftStripeX + stripeWidth + gapWidth;

			imgG2.setColor(Color.decode("#ab5b03"));
			imgG2.fillRect(leftStripeX, 0, stripeWidth, height);
			imgG2.fillRect(rightStripeX, 0, stripeWidth, height);
		}
		else
		{
			int topStripeY = (height - 2 * stripeWidth - gapWidth) / 2;
			int bottomStripeY = topStripeY + stripeWidth + gapWidth;

			imgG2.setColor(Color.decode("#ab5b03"));
			imgG2.fillRect(0, topStripeY, width, stripeWidth);
			imgG2.fillRect(0, bottomStripeY, width, stripeWidth);
		}

		imgG2.dispose();
		g2.drawImage(stripedImage, thumbBounds.x, thumbBounds.y, null);
	}

	@Override
	protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds)
	{
		g.setColor(trackColor);
		g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
	}
}