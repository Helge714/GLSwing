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
 @Test @org.junit.jupiter.api.condition.EnabledIfSystemProperty(named="glswing.test.gl",matches="true")
 void headerBackgroundRemainsTransparentWhileHoveredFocusedAndPressed(){
  var profile=com.jogamp.opengl.GLProfile.get(com.jogamp.opengl.GLProfile.GL3);var caps=new com.jogamp.opengl.GLCapabilities(profile);caps.setOnscreen(false);
  var drawable=com.jogamp.opengl.GLDrawableFactory.getFactory(profile).createOffscreenAutoDrawable(null,caps,null,200,80);drawable.display();drawable.getContext().makeCurrent();var gl=drawable.getGL().getGL3();var renderer=com.vingame.glswing.rendering.GLRenderer2D.create(gl);
  try{
   gl.glViewport(0,0,200,80);var content=new GLContainer(){protected void record(GLContext2D c){}};var panel=new GLCollapsiblePanel("Title",content);panel.setBounds(0,0,200,80);var header=panel.header();
   for(int state=0;state<4;state++){
    if(state==1)header.mouseEntered(event(java.awt.event.MouseEvent.MOUSE_ENTERED,com.vingame.glswing.input.GLPickResult.none()));
    if(state==2)header.focusGained();
    if(state==3)header.mousePressed(event(java.awt.event.MouseEvent.MOUSE_PRESSED,renderer.readPickResult(gl,150,14)));
    var frame=renderer.beginFrame(gl,200,80,com.vingame.glswing.rendering.Projection2D.TOP_LEFT_PIXELS.create(200,80));frame.clear(new java.awt.Color(31,47,63));panel.renderComponent(frame);renderer.endFrame();
    var inside=java.nio.ByteBuffer.allocateDirect(4);var outside=java.nio.ByteBuffer.allocateDirect(4);gl.glReadPixels(150,65,1,1,com.jogamp.opengl.GL.GL_RGBA,com.jogamp.opengl.GL.GL_UNSIGNED_BYTE,inside);gl.glReadPixels(150,10,1,1,com.jogamp.opengl.GL.GL_RGBA,com.jogamp.opengl.GL.GL_UNSIGNED_BYTE,outside);
    for(int channel=0;channel<4;channel++)assertEquals(outside.get(channel),inside.get(channel),"background state="+state);
    assertSame(header,renderer.readPickResult(gl,150,14).getTarget(),"full-row picking state="+state);
   }
  }finally{renderer.dispose(gl);drawable.getContext().release();drawable.destroy();}
 }
 private static com.vingame.glswing.input.GLMouseEvent event(int id,com.vingame.glswing.input.GLPickResult pick){return new com.vingame.glswing.input.GLMouseEvent(new java.awt.event.MouseEvent(new java.awt.Canvas(),id,0,0,150,14,1,false,java.awt.event.MouseEvent.BUTTON1),pick,0,0);}
}
