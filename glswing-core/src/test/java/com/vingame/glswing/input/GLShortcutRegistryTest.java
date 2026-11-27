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
}
