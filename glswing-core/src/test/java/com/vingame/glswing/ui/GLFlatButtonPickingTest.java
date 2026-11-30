package com.vingame.glswing.ui;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import com.jogamp.opengl.*;
import com.vingame.glswing.rendering.*;
class GLFlatButtonPickingTest {
 @Test @EnabledIfSystemProperty(named="glswing.test.gl",matches="true")
 void transparentButtonsOwnPaddingAcrossCachedColorOnlyFrames(){
  var profile=GLProfile.get(GLProfile.GL3);var caps=new GLCapabilities(profile);caps.setOnscreen(false);
  var drawable=GLDrawableFactory.getFactory(profile).createOffscreenAutoDrawable(null,caps,null,180,120);
  drawable.display();drawable.getContext().makeCurrent();var gl=drawable.getGL().getGL3();var renderer=GLRenderer2D.create(gl);
  try{
   gl.glViewport(0,0,180,120);var button=new GLButton("");button.setBounds(20,20,80,40);
   button.setGLStyle(button.getGLStyle().withBackground(new Color(0,0,0,0)).withBorder(0,Color.WHITE));
   for(boolean icon:new boolean[]{false,true}){
    if(icon)button.setIcon(GLIcon.fromSvgResource("/com/vingame/glswing/icons/node_group.svg",GLIcon.Format.RGBA));
    for(boolean colorOnly:new boolean[]{true,false}){
     var frame=renderer.beginFrame(gl,180,120,Projection2D.TOP_LEFT_PIXELS.create(180,120));frame.clear(Color.BLACK);frame.setPickingRenderingEnabled(!colorOnly);button.renderComponent(frame);renderer.endFrame();
    }
    for(int[] point:new int[][]{{21,21},{25,40},{98,58},{60,40}})assertSame(button,renderer.readPickResult(gl,point[0],point[1]).getTarget(),"Icon="+icon);
    assertNotSame(button,renderer.readPickResult(gl,105,40).getTarget());
   }
  }finally{renderer.dispose(gl);drawable.getContext().release();drawable.destroy();}
 }
}
