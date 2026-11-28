package com.vingame.glswing.ui;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.vingame.glswing.component.GLContainer;
import com.vingame.glswing.input.*;
import java.util.*;
import java.awt.event.KeyEvent;
class GLSettingsPaneTest {
 @org.junit.jupiter.api.Test void guiRoundingIncludesMenusAndSurfacesWithoutChangingNodes(){
  var theme=GLTheme.DEFAULT.withCornerRadii(3,12);
  assertEquals(3,theme.values().getFloat("node.cornerRadius",-1));
  assertEquals(12,theme.menuStyle().cornerRadius());
  assertEquals(12,theme.menuBarStyle().itemCornerRadius());
  for(String key:java.util.List.of("numberSpinner.cornerRadius","scrollBar.cornerRadius","scrollPane.cornerRadius","list.cornerRadius","tabbedPane.cornerRadius","layoutGroup.cornerRadius","fileDialog.commandBar.cornerRadius","dialog.cornerRadius"))assertEquals(12,theme.values().getFloat(key,-1),key);
 }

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

 @Test void shortcutFieldDefersCommitUntilEnterOrFocusLossAndEscapeCancels(){
  var values=new java.util.ArrayList<GLKeyBinding>();var cancelled=new java.util.concurrent.atomic.AtomicInteger();
  var field=new GLShortcutField("Old",values::add,cancelled::incrementAndGet);assertNull(field.candidate());assertTrue(field.isKeyboardInputExclusive());
  field.keyPressed(key(KeyEvent.VK_K));assertTrue(values.isEmpty());field.keyPressed(key(KeyEvent.VK_ENTER));assertEquals(1,values.size());
  field.focusLost();assertEquals(1,values.size());
  var blur=new GLShortcutField("Old",values::add,cancelled::incrementAndGet);blur.focusGained();blur.keyPressed(key(KeyEvent.VK_J));blur.focusLost();assertEquals(2,values.size());
  var cancel=new GLShortcutField("Old",values::add,cancelled::incrementAndGet);cancel.keyPressed(key(KeyEvent.VK_K));cancel.keyPressed(key(KeyEvent.VK_ESCAPE));assertEquals(2,values.size());assertEquals(1,cancelled.get());
 }
 private static GLKeyEvent key(int code){return new GLKeyEvent(new KeyEvent(new java.awt.Canvas(),KeyEvent.KEY_PRESSED,0,0,code,KeyEvent.CHAR_UNDEFINED));}
 @Test void confirmedConflictTransfersOnlyThatChordAndDecliningKeepsEverything()throws Exception{
  javax.swing.SwingUtilities.invokeAndWait(()->{
   var r=new GLShortcutRegistry(GLInputMaps.DEFAULT);var first=new GLKeyBinding(KeyEvent.VK_A,0);var second=new GLKeyBinding(KeyEvent.VK_B,0);
   r.register("old",()->"Old","node",List.of(first,second));r.register("new",()->"New","node",List.of());
   var editor=new GLShortcutEditor(r,()->{});editor.setConflictResolver((keys,conflicts)->java.util.concurrent.CompletableFuture.completedFuture(false));
   assertFalse(editor.requestAssignment("new",first).toCompletableFuture().join());assertEquals(List.of(first,second),r.bindings("old"));
   editor.setConflictResolver((keys,conflicts)->java.util.concurrent.CompletableFuture.completedFuture(true));assertTrue(editor.requestAssignment("new",first).toCompletableFuture().join());
   assertEquals(List.of(second),r.bindings("old"));assertEquals(List.of(first),r.bindings("new"));
   assertFalse(editor.requestAssignment("new",new GLKeyBinding(KeyEvent.VK_F4,java.awt.event.InputEvent.ALT_DOWN_MASK)).toCompletableFuture().join());
  });
 }

}
