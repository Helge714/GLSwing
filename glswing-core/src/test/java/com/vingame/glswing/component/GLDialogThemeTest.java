package com.vingame.glswing.component;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import com.vingame.glswing.ui.*;
import com.vingame.glswing.rendering.GLComponentImageCapture;
class GLDialogThemeTest {
 @Test @EnabledIfSystemProperty(named="glswing.test.gl",matches="true")
 void themedBackgroundFollowsLiveThemeAndExplicitBackgroundStaysFixed()throws Exception{
  var type=Class.forName("com.vingame.glswing.component.GLDialog$ThemedDialogSurface");var ctor=type.getDeclaredConstructors()[0];ctor.setAccessible(true);
  for(boolean follows:new boolean[]{true,false}){
   var surface=(GLContainer)ctor.newInstance(new GLContainer(){protected void record(com.vingame.glswing.rendering.GLContext2D c){}},"Title",32f,4f,Color.RED,(Runnable)()->{},(java.util.function.Supplier<java.awt.Window>)()->null,"Close",follows,follows);
   var theme=GLTheme.DEFAULT.withValues(GLTheme.DEFAULT.values().with("palette.surface","#112233"));surface.setGLTheme(GLTheme.DEFAULT.withValues(GLTheme.DEFAULT.values().with("palette.surface","#ff0000")));surface.setBounds(0,0,240,160);
   var before=GLComponentImageCapture.capture(surface,240,160,240,160,false);assertEquals(Color.RED.getRGB(),before.getRGB(120,100));
   surface.setGLTheme(theme.withCornerRadii(2,20));
   var radius=type.getDeclaredMethod("radius");radius.setAccessible(true);assertEquals(follows?20f:4f,radius.invoke(surface));
   var result=GLComponentImageCapture.capture(surface,240,160,240,160,false);assertEquals((follows?new Color(0x112233):Color.RED).getRGB(),result.getRGB(120,100));
  }
 }
}
