package com.vingame.glswing.node;
import com.vingame.glswing.rendering.GLComponentImageCapture;
import com.vingame.glswing.ui.GLLabel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import static org.junit.jupiter.api.Assertions.*;
class GLNodeRenderFilterTest {
    @Test @EnabledIfSystemProperty(named="glswing.test.gl",matches="true")
    void filteringOmitsNodesAndWiresWithoutDisconnectingRows(){
        var editor=new GLNodeEditor();editor.setBounds(0,0,600,300);
        editor.setGLTheme(editor.getGLTheme().withValues(editor.getGLTheme().values().with("nodeEditor.gridVisible","false")));
        var source=new GLNode("Source");var output=source.addOutput("out",new GLLabel("Out"));
        var target=new GLNode("Target");var input=target.addInput("in",new GLLabel("In"));
        editor.addNode(source,20,40);editor.addNode(target,350,40);source.setSize(180,120);target.setSize(180,120);
        editor.connect(output,input);source.setContentHidden(true);
        var before=GLComponentImageCapture.capture(editor,600,300,600,300,false);
        assertTrue(editor.getLastCurveSegmentCount()>0);
        editor.setNodeRenderFilter(n->n==target);
        var after=GLComponentImageCapture.capture(editor,600,300,600,300,false);
        assertEquals(0,editor.getLastCurveSegmentCount());
        assertNotEquals(before.getRGB(70,60),after.getRGB(70,60));
        assertEquals(1,input.getConnectionCount());assertEquals(1,output.getConnectionCount());
        assertTrue(output.isVisible());assertFalse(editor.isNodeRendered(source));assertTrue(editor.isNodeRendered(target));
        editor.setNodeRenderFilter(n->true);GLComponentImageCapture.capture(editor,600,300,600,300,false);
        assertTrue(editor.getLastCurveSegmentCount()>0);
    }
}
