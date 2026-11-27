package com.vingame.glswing.ui;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.vingame.glswing.component.GLContainer;
import com.vingame.glswing.input.*;
import java.util.*;
import java.awt.event.KeyEvent;
class GLSettingsPaneTest {
 @Test void navigationRetainsEachPageAndItsContent(){
  var pane=new GLSettingsPane();var a=new GLTextEditor("kept");var b=new GLTextEditor("other");
  pane.addPage("a",()->"First",a);pane.addPage("b",()->"Second",b);pane.setBounds(0,0,800,500);
  assertEquals("a",pane.selectedPage());assertTrue(a.isVisible());assertFalse(b.isVisible());
  pane.selectPage("b");assertFalse(a.isVisible());assertTrue(b.isVisible());pane.selectPage("a");
  assertEquals("kept",a.getText());assertTrue(a.getX()>150);assertThrows(IllegalArgumentException.class,()->pane.selectPage("missing"));
 }
 @Test void roundingUsesOriginalRadiiWithoutChangingThemeOrMenus(){
  var theme=GLTheme.DEFAULT;var round=theme.withCornerRadiusFactors(0,.5f);
  assertEquals(0,round.values().getFloat("node.cornerRadius",-1));
  assertEquals(theme.sliderStyle().cornerRadius()*.5f,round.sliderStyle().cornerRadius());
  assertEquals(theme.textEditorStyle().cornerRadius()*.5f,round.textEditorStyle().cornerRadius());
  assertEquals(theme.menuStyle(),round.menuStyle());assertEquals(theme,theme.withCornerRadiusFactors(1,1).withValues(theme.values()));
  assertThrows(IllegalArgumentException.class,()->theme.withCornerRadiusFactors(Float.NaN,1));
 }
 @Test void menuHintsFollowBindingChangesAndEmptyOverrides(){
  var registry=new GLShortcutRegistry(GLInputMaps.DEFAULT);registry.register("test",()->"Test","node",List.of(new GLKeyBinding(KeyEvent.VK_D,0)));
  var menu=new GLMenuItem("Test");menu.setGLInputMap(registry.inputMap());menu.setShortcutAction("test");assertFalse(menu.getAcceleratorText().isEmpty());
  registry.setBindings("test",List.of());menu.setGLInputMap(registry.inputMap());assertEquals("",menu.getAcceleratorText());
 }
 @Test void conflictingCaptureDoesNotChangeBindingsAndValidCaptureNotifiesOnce(){
  var registry=new GLShortcutRegistry(GLInputMaps.DEFAULT);
  var used=new GLKeyBinding(KeyEvent.VK_D,0);registry.register("a",()->"A","node",List.of(used));registry.register("b",()->"B","node",List.of());
  var count=new java.util.concurrent.atomic.AtomicInteger();var editor=new GLShortcutEditor(registry,count::incrementAndGet);
  var pages=new GLSettingsPane();pages.addPage("keys",()->"Keys",editor);pages.setBounds(0,0,1,1);pages.setBounds(0,0,800,500);
  assertFalse(editor.assign("b",used));assertTrue(registry.bindings("b").isEmpty());assertEquals(0,count.get());
  assertTrue(editor.assign("b",new GLKeyBinding(KeyEvent.VK_E,0)));assertEquals(1,count.get());
  registry.setBindings("a",List.of());registry.setBindings("b",List.of(used));
  assertFalse(editor.resetBinding("a"));assertTrue(registry.bindings("a").isEmpty());assertEquals(List.of(used),registry.bindings("b"));
 }

 @Test void shortcutCaptureCanBeStartedWithKeyboardAndConsumesTheCapturedKey()throws Exception{
  var r=new GLShortcutRegistry(GLInputMaps.DEFAULT);r.register("test",()->"Test","node",List.of());
  var editor=new GLShortcutEditor(r,()->{});var field=GLShortcutEditor.class.getDeclaredField("assign");field.setAccessible(true);var button=(GLButton)field.get(editor);
  var source=new java.awt.Canvas();
  button.keyPressed(new GLKeyEvent(new java.awt.event.KeyEvent(source,KeyEvent.KEY_PRESSED,0,0,KeyEvent.VK_SPACE,' ')));
  button.keyReleased(new GLKeyEvent(new java.awt.event.KeyEvent(source,KeyEvent.KEY_RELEASED,0,0,KeyEvent.VK_SPACE,' ')));
  assertTrue(button.isKeyboardInputExclusive());
  var captured=new GLKeyEvent(new java.awt.event.KeyEvent(source,KeyEvent.KEY_PRESSED,0,0,KeyEvent.VK_K,'k'));
  button.keyPressed(captured);assertTrue(captured.isConsumed());assertEquals(List.of(new GLKeyBinding(KeyEvent.VK_K,0)),r.bindings("test"));assertFalse(button.isKeyboardInputExclusive());
 }

}
