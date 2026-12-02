package com.vingame.glswing.node;
import com.vingame.glswing.node.binding.*;
import com.vingame.glswing.node.model.*;
import com.vingame.glswing.ui.*;
import javax.swing.SwingUtilities;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class GLInspectorVisibilityTest {
    @Test void conditionalRowsFollowProjectedContextAndPreserveValues()throws Exception{
        SwingUtilities.invokeAndWait(()->{
            var graph=new GLNodeGraph();var id=GLNodeId.random();
            graph.edit("Node",e->e.addNode(new GLGraphNode(id,"test",Map.of("setting",GLNodeValue.of(true)))));
            var types=new GLNodeTypeRegistry();types.register(new GLNodeTypeDescriptor("test"));
            var editor=new GLNodeEditor();var schemas=new GLNodePropertySchemaRegistry();
            schemas.register("test",List.of(new GLBooleanNodeProperty("setting","Setting")));
            try(var binding=new GLNodeEditorBinding(graph,types,editor,(m,t)->new GLNode("Test"),GLGraphCyclePolicy.ACYCLIC);var inspector=new GLNodePropertyInspector(binding,schemas)){
                editor.setSelectedNode(binding.findNodeView(id).orElseThrow());
                var show=new boolean[]{true};inspector.setPresentationModel(n->n.withProperty("show",GLNodeValue.of(show[0])));
                inspector.setPropertyVisible((n,p)->((GLNodeValue.BooleanValue)n.properties().get("show")).value());
                assertEquals(1,inspector.getGLChildren().stream().filter(GLCheckBox.class::isInstance).count());
                show[0]=false;inspector.synchronizeCustomProperties();
                assertEquals(0,inspector.getGLChildren().stream().filter(GLCheckBox.class::isInstance).count());
                assertEquals(GLNodeValue.of(true),graph.snapshot().findNode(id).orElseThrow().properties().get("setting"));
                assertFalse(graph.snapshot().findNode(id).orElseThrow().properties().containsKey("show"));
                show[0]=true;inspector.synchronizeCustomProperties();
                assertTrue(inspector.getGLChildren().stream().filter(GLCheckBox.class::isInstance).map(GLCheckBox.class::cast).findFirst().orElseThrow().isSelected());
            }
        });
    }
}
