package com.vingame.glswing.ui;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import com.jogamp.opengl.*;
import com.vingame.glswing.input.*;
import com.vingame.glswing.rendering.*;
import java.util.List;
class GLShortcutRowRefreshTest {
 @Test @EnabledIfSystemProperty(named="glswing.test.gl",matches="true")
 @SuppressWarnings("unchecked") void resetAllInvalidatesEveryCachedVisibleRow()throws Exception{
  var registry=new GLShortcutRegistry(GLInputMaps.DEFAULT);var original=new GLKeyBinding(java.awt.event.KeyEvent.VK_A,0);registry.register("a",()->"Action","global",List.of(original));registry.setBindings("a",List.of(new GLKeyBinding(java.awt.event.KeyEvent.VK_B,0)));
  var editor=new GLShortcutEditor(registry,()->{});editor.setBounds(0,0,600,300);var field=GLShortcutEditor.class.getDeclaredField("list");field.setAccessible(true);var list=(GLList<GLShortcutRegistry.Action>)field.get(editor);
  var calls=new java.util.concurrent.atomic.AtomicInteger();var delegate=list.getCellRenderer();list.setCellRenderer((c,l,a,i,state,w,h)->{calls.incrementAndGet();delegate.renderCell(c,l,a,i,state,w,h);});
  var profile=GLProfile.get(GLProfile.GL3);var caps=new GLCapabilities(profile);caps.setOnscreen(false);var drawable=GLDrawableFactory.getFactory(profile).createOffscreenAutoDrawable(null,caps,null,600,300);drawable.display();drawable.getContext().makeCurrent();var gl=drawable.getGL().getGL3();var renderer=GLRenderer2D.create(gl);
  try{
   gl.glViewport(0,0,600,300);var first=renderer.beginFrame(gl,600,300,Projection2D.TOP_LEFT_PIXELS.create(600,300));editor.renderComponent(first);renderer.endFrame();int before=calls.get();assertTrue(before>0);
   editor.resetAll();var second=renderer.beginFrame(gl,600,300,Projection2D.TOP_LEFT_PIXELS.create(600,300));editor.renderComponent(second);renderer.endFrame();assertTrue(calls.get()>before);assertEquals(List.of(original),registry.bindings("a"));
  }finally{renderer.dispose(gl);drawable.getContext().release();drawable.destroy();}
 }
}
