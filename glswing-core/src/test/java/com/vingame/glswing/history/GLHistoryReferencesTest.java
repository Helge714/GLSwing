package com.vingame.glswing.history;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;
class GLHistoryReferencesTest {
 @Test void retainsDeletedResourcesAcrossScopesRedoAndEviction(){
  var live=new HashSet<>(Set.of("plugin"));var h=new GLHistoryManager(1);h.setReferenceProvider(()->live);
  h.perform("delete",live::clear,()->live.add("plugin"));assertEquals(Set.of("plugin"),h.retainedReferences());
  h.undo();assertEquals(Set.of("plugin"),h.retainedReferences());h.redo();h.setActiveScope("nested");
  h.record("edit",()->{},()->{});assertEquals(Set.of("plugin"),h.retainedReferences());
  h.setActiveScope("default");h.record("replace",()->{},()->{});assertTrue(h.retainedReferences().isEmpty());
 }
 @Test void capturesIntermediateNestedTransactionStatesAndReset(){
  var live=new HashSet<String>();var h=new GLHistoryManager();h.setReferenceProvider(()->live);
  try(var a=h.beginTransaction("outer")){try(var b=h.beginTransaction("inner")){
   h.perform("add",()->live.add("plugin"),live::clear);h.perform("delete",live::clear,()->live.add("plugin"));
   assertEquals(Set.of("plugin"),h.retainedReferences());
  }}assertEquals(Set.of("plugin"),h.retainedReferences());h.reset();assertTrue(h.retainedReferences().isEmpty());
 }
 @Test void explicitlyRecordedChangesAfterWithoutRecordingRetainTheirPreviousResources(){
  var live=new HashSet<>(Set.of("plugin"));var h=new GLHistoryManager();h.setReferenceProvider(()->live);
  h.withoutRecording(live::clear);h.record("delete",()->live.add("plugin"),live::clear);
  assertEquals(Set.of("plugin"),h.retainedReferences());
 }
}
