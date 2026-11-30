package com.vingame.glswing.node.composite;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import com.vingame.glswing.node.*;
import com.vingame.glswing.node.binding.*;
import com.vingame.glswing.node.model.*;
class GLLeafViewRefreshTest {
 @Test void compositeAdapterDelegatesLeafViewCurrency(){
  var current=new AtomicBoolean(true);var leaf=new GLNodeViewFactory(){
   public GLNode createNode(GLGraphNode n,GLNodeTypeDescriptor t){return new GLNode("Leaf");}
   public boolean isViewCurrent(GLNode v,GLGraphNode n,GLNodeTypeDescriptor t){return current.get();}
  };
  var factory=new GLCompositeNodeViewFactory(new GLCompositeGraphRegistry(),new GLNodeInputEditorRegistry(),leaf);
  var model=new GLGraphNode(GLNodeId.random(),"test.leaf",Map.of());var type=new GLNodeTypeDescriptor("test.leaf");var view=factory.createNode(model,type);
  assertTrue(factory.isViewCurrent(view,model,type));current.set(false);assertFalse(factory.isViewCurrent(view,model,type));
 }
 @Test void reprojectionPreservesSelectedModelIdentitiesAndPrimaryNode(){
  var graph=new GLNodeGraph();var a=new GLGraphNode(GLNodeId.random(),"test.leaf",Map.of());var b=new GLGraphNode(GLNodeId.random(),"test.leaf",Map.of());graph.edit("add",e->{e.addNode(a);e.addNode(b);});
  var types=new GLNodeTypeRegistry();types.register(new GLNodeTypeDescriptor("test.leaf"));var editor=new GLNodeEditor();
  var leaf=new GLNodeViewFactory(){public GLNode createNode(GLGraphNode n,GLNodeTypeDescriptor t){return new GLNode("Leaf");}public boolean isViewCurrent(GLNode v,GLGraphNode n,GLNodeTypeDescriptor t){return false;}};
  try(var binding=new GLNodeEditorBinding(graph,types,editor,leaf,GLGraphCyclePolicy.DELAYED_FEEDBACK)){
   var first=editor.getNodes().get(0);editor.setSelectedNodes(java.util.List.of(editor.getNodes().get(1),first));binding.refresh();
   assertEquals(2,editor.getSelectedNodes().size());assertNotSame(first,editor.getActiveNode());assertEquals(a.id(),binding.findNodeId(editor.getActiveNode()).orElseThrow());
  }
 }
}
