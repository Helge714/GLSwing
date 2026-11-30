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
}
