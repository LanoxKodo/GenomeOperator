package lanoxkododev.uioverrides;

import java.awt.Color;
import java.awt.Graphics;

import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollPaneUI;

public class ScrollPaneUiOverride extends BasicScrollPaneUI {
	
    @Override
    public void paint(Graphics g, JComponent c)
    {
    	g.setColor(Color.black);
        g.fillRect(0, 0, c.getWidth(), c.getHeight());
    }
}
