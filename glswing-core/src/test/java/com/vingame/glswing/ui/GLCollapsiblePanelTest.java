package com.vingame.glswing.ui;
import static org.junit.jupiter.api.Assertions.*;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import com.vingame.glswing.component.GLContainer;
import com.vingame.glswing.rendering.GLContext2D;
class GLCollapsiblePanelTest {
 @Test void headerTogglesContentPreferredHeightAndNotifiesOnce()throws Exception{
  SwingUtilities.invokeAndWait(()->{
   var content=new GLContainer(){protected void record(GLContext2D c){}};content.setPreferredGLSize(240,80);
   var panel=new GLCollapsiblePanel("Transform",content);panel.setBounds(0,0,320,108);var count=new java.util.concurrent.atomic.AtomicInteger();panel.addChangeListener(e->count.incrementAndGet());
   assertFalse(content.isVisible());assertEquals(panel.headerHeight(),panel.getPreferredGLSize().height());panel.header().doClick();
   assertTrue(panel.isExpanded());assertTrue(content.isVisible());assertEquals(panel.headerHeight()+80,panel.getPreferredGLSize().height());assertEquals(panel.headerHeight(),content.getY());
   panel.setExpanded(true);assertEquals(1,count.get());panel.header().doClick();assertFalse(content.isVisible());assertEquals(2,count.get());
  });
 }
}
