package com.vingame.glswing.input;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.awt.event.KeyEvent;
class GLShortcutRegistryTest {
 @Test void overridesPreserveContextDefaultsAndResetWithoutMutatingBase(){
  var r=new GLShortcutRegistry(GLInputMaps.DEFAULT);var k=new GLKeyBinding(KeyEvent.VK_D,0);
  r.register("one",()->"One","node",List.of(k));r.register("two",()->"Two","node",List.of());
  r.register("text",()->"Text","text",List.of(k));
  assertEquals(List.of("one"),r.conflicts("two",k).stream().map(GLShortcutRegistry.Action::id).toList());
  r.setBindings("one",List.of());assertTrue(r.conflicts("two",k).isEmpty());
  var saved=r.overrides();r.setBindings("two",List.of(k));assertEquals(List.of(k),r.inputMap().getKeyBindings("two"));
  r.restore(saved);assertTrue(r.bindings("two").isEmpty());r.resetAll();assertEquals(List.of(k),r.bindings("one"));
  assertEquals(GLInputMaps.DEFAULT.getValue("slider.precise-factor",0),r.inputMap().getValue("slider.precise-factor",0));
  assertTrue(GLInputMaps.DEFAULT.getKeyBindings("two").isEmpty());
 }
 @Test void conflictTransferRetainsOtherAliasesAndCanBeRolledBack(){
  var r=new GLShortcutRegistry(GLInputMaps.DEFAULT);var a=new GLKeyBinding(KeyEvent.VK_A,0);var b=new GLKeyBinding(KeyEvent.VK_B,0);
  r.register("old",()->"Old","node",List.of(a,b));r.register("new",()->"New","node",List.of());var snapshot=r.overrides();
  r.replaceConflicts("new",List.of(a));assertEquals(List.of(b),r.bindings("old"));assertEquals(List.of(a),r.bindings("new"));
  r.restore(snapshot);assertEquals(List.of(a,b),r.bindings("old"));assertTrue(r.bindings("new").isEmpty());
  assertTrue(GLShortcutRegistry.isSystemBinding(new GLKeyBinding(KeyEvent.VK_F4,java.awt.event.InputEvent.ALT_DOWN_MASK)));
 }

}
