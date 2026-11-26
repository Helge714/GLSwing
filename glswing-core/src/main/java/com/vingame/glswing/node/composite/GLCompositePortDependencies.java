package com.vingame.glswing.node.composite;

import java.util.*;
import com.vingame.glswing.node.document.GLNodeGraphAsset;
import com.vingame.glswing.node.model.*;

/** Current-step public-port dependencies, including nested composites and mute routes. */
public final class GLCompositePortDependencies {
    private GLCompositePortDependencies(){}
    private static final ThreadLocal<Set<String>> visiting=ThreadLocal.withInitial(HashSet::new);
    /** Apply public property mappings before inspecting this particular instance. */
    public static Map<String,Set<String>> resolve(GLNodeGraphAsset asset,GLNodeTypeRegistry types,GLGraphNode instance){
        var descriptor=asset.compositeDescriptor();if(descriptor==null)return Map.of();
        var nodes=new LinkedHashMap<>(asset.graph().nodesById());
        for(var property:descriptor.properties()){
            var value=instance.properties().getOrDefault(property.id(),property.defaultValue());
            if(!property.accepts(value))return Map.of();
            for(var mapping:descriptor.propertyMappings())if(mapping.publicPropertyId().equals(property.id())){
                var target=nodes.get(mapping.internalNodeId());var mapped=mapping.mappedValue(value);
                if(target==null||mapped==null)return Map.of();
                nodes.put(target.id(),target.withProperty(mapping.internalPropertyId(),mapped));
            }
        }
        var graph=new GLNodeGraphSnapshot(asset.graph().graphId(),asset.graph().revision(),List.copyOf(nodes.values()),asset.graph().connections());
        return resolve(new GLNodeGraphAsset(asset.id(),asset.version(),asset.kind(),graph,asset.viewState(),asset.metadata(),descriptor),types);
    }
    public static Map<String,Set<String>> resolve(GLNodeGraphAsset asset,GLNodeTypeRegistry types){
        var descriptor=asset.compositeDescriptor();
        if(descriptor==null)return Map.of();
        var stack=visiting.get();if(!stack.add(descriptor.nodeTypeId()))return Map.of();
        try{
            var publicInputs=new HashMap<GLNodeEndpoint,Set<String>>();
            for(var mapping:descriptor.portMappings())if(mapping.publicPort().direction()==GLPortDirection.INPUT)
                for(var endpoint:mapping.internalEndpoints())publicInputs.computeIfAbsent(endpoint,k->new LinkedHashSet<>()).add(mapping.publicPort().id());
            var wires=new HashMap<GLNodeEndpoint,List<GLNodeEndpoint>>();
            for(var wire:asset.graph().connections())wires.computeIfAbsent(wire.input(),k->new ArrayList<>()).add(wire.output());
            var result=new LinkedHashMap<String,Set<String>>();
            var dependencies=new HashMap<GLNodeId,Map<String,Set<String>>>();
            for(var mapping:descriptor.portMappings())if(mapping.publicPort().direction()==GLPortDirection.OUTPUT){
                var found=new LinkedHashSet<String>();var seen=new HashSet<GLNodeEndpoint>();var pending=new ArrayDeque<>(mapping.internalEndpoints());
                while(!pending.isEmpty()){
                    var endpoint=pending.removeFirst();if(!seen.add(endpoint))continue;
                    if(GLCompositeForwarding.isInput(endpoint)){found.add(endpoint.portId());continue;}
                    found.addAll(publicInputs.getOrDefault(endpoint,Set.of()));
                    var node=asset.graph().findNode(endpoint.nodeId()).orElse(null);if(node==null)continue;
                    var type=types.find(node.typeId()).orElse(null);if(type==null)continue;
                    var port=type.findPort(endpoint.portId()).orElse(null);if(port==null)continue;
                    if(port.direction()==GLPortDirection.INPUT)pending.addAll(wires.getOrDefault(endpoint,List.of()));
                    else for(var input:dependencies.computeIfAbsent(node.id(),id->types.currentInputDependencies(node)).getOrDefault(port.id(),Set.of()))pending.add(new GLNodeEndpoint(node.id(),input));
                }
                result.put(mapping.publicPort().id(),Set.copyOf(found));
            }
            return Map.copyOf(result);
        }finally{stack.remove(descriptor.nodeTypeId());if(stack.isEmpty())visiting.remove();}
    }
}
