package com.vingame.glswing.node.composite;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import com.vingame.glswing.node.model.*;
import com.vingame.glswing.node.binding.GLNodeEditorViewState;
import com.vingame.glswing.node.document.*;

class GLCompositePortDependenciesTest {
    static GLNodePortDescriptor in(String id){return GLNodePortDescriptor.input(id,"value",false,1);}
    static GLNodePortDescriptor out(String id){return GLNodePortDescriptor.output(id,"value");}
    @Test void onlyTheDelayedInputMayFeedBackThroughTheSameOutput(){
        var types=new GLNodeTypeRegistry();
        types.register(new GLNodeTypeDescriptor("group",in("delayed"),in("direct"),out("out")));
        types.setCurrentInputDependencies("group",n->Map.of("out",Set.of("direct")));
        for(String port:List.of("delayed","direct")){
            var graph=new GLNodeGraph();var node=new GLGraphNode(GLNodeId.random(),"group");
            graph.edit("Feedback",e->{e.addNode(node);e.addConnection(new GLGraphConnection(GLNodeConnectionId.random(),new GLNodeEndpoint(node.id(),"out"),new GLNodeEndpoint(node.id(),port)));});
            var result=GLNodeGraphValidator.validate(graph.snapshot(),types,GLGraphCyclePolicy.DELAYED_FEEDBACK);
            assertEquals(port.equals("delayed"),result.isValid());
            assertFalse(GLNodeGraphValidator.validate(graph.snapshot(),types,GLGraphCyclePolicy.ACYCLIC).isValid());
        }
    }
    @Test void nestedDependenciesIncludeDirectForwardingAndMutedDelays(){
        var types=new GLNodeTypeRegistry();
        types.register(new GLNodeTypeDescriptor("delay",in("in"),GLNodePortDescriptor.output("out","value",GLPortTiming.PREVIOUS_STEP,Integer.MAX_VALUE)));
        var id=GLNodeId.random();var graph=new GLNodeGraph();graph.edit("Delay",e->e.addNode(new GLGraphNode(id,"delay")));
        var descriptor=new GLCompositeNodeDescriptor("inner","asset",1,List.of(
            new GLCompositePortMapping(in("delayed"),new GLNodeEndpoint(id,"in")),
            new GLCompositePortMapping(in("direct"),null),
            new GLCompositePortMapping(out("out"),new GLNodeEndpoint(id,"out")),
            new GLCompositePortMapping(out("through"),GLCompositeForwarding.input("direct"))));
        var asset=new GLNodeGraphAsset("asset",1,GLNodeGraphAssetKind.COMPOSITE,graph.snapshot(),GLNodeEditorViewState.empty(),Map.of(),descriptor);
        assertEquals(Map.of("out",Set.of(),"through",Set.of("direct")),GLCompositePortDependencies.resolve(asset,types));
        types.register(descriptor.nodeType());types.setCurrentInputDependencies("inner",n->GLCompositePortDependencies.resolve(asset,types));
        var nestedId=GLNodeId.random();var outer=new GLNodeGraph();outer.edit("Nested",e->e.addNode(new GLGraphNode(nestedId,"inner")));
        var outerDescriptor=new GLCompositeNodeDescriptor("outer","outer.asset",1,List.of(
            new GLCompositePortMapping(in("in"),new GLNodeEndpoint(nestedId,"direct")),
            new GLCompositePortMapping(out("out"),new GLNodeEndpoint(nestedId,"through"))));
        var outerAsset=new GLNodeGraphAsset("outer.asset",1,GLNodeGraphAssetKind.COMPOSITE,outer.snapshot(),GLNodeEditorViewState.empty(),Map.of(),outerDescriptor);
        assertEquals(Set.of("in"),GLCompositePortDependencies.resolve(outerAsset,types).get("out"));
        graph.edit("Mute",e->e.setProperty(id,GLNodeState.MUTED,GLNodeValue.of(true)));
        var muted=new GLNodeGraphAsset("asset",1,GLNodeGraphAssetKind.COMPOSITE,graph.snapshot(),GLNodeEditorViewState.empty(),Map.of(),descriptor);
        assertEquals(Set.of("delayed"),GLCompositePortDependencies.resolve(muted,types).get("out"));
    }
}
