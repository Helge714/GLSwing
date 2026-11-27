package com.vingame.glswing.input;

import java.util.*;
import java.util.function.Supplier;

/** Semantic actions, contextual conflicts and reversible user overrides; storage belongs to the application. */
public final class GLShortcutRegistry {
    public record Action(String id, Supplier<String> label, String context, List<GLKeyBinding> defaults) {
        public Action { Objects.requireNonNull(id); Objects.requireNonNull(label); Objects.requireNonNull(context); defaults=List.copyOf(defaults); }
    }
    private final GLInputMap base;
    private final Map<String,Action> actions = new LinkedHashMap<>();
    private final Map<String,List<GLKeyBinding>> overrides = new LinkedHashMap<>();
    public GLShortcutRegistry(GLInputMap base) { this.base=Objects.requireNonNull(base); }
    public void register(String id, Supplier<String> label, String context, List<GLKeyBinding> defaults) {
        if(actions.putIfAbsent(id,new Action(id,label,context,defaults))!=null) throw new IllegalArgumentException("Duplicate action: "+id);
    }
    public List<Action> actions() { return List.copyOf(actions.values()); }
    public List<GLKeyBinding> bindings(String id) { return overrides.getOrDefault(id,action(id).defaults()); }
    private Action action(String id) { var a=actions.get(id); if(a==null)throw new IllegalArgumentException("Unknown action: "+id);return a; }
    public List<Action> conflicts(String id, GLKeyBinding binding) {
        var a=action(id);
        return actions.values().stream().filter(b -> !b.id().equals(id) &&
            (a.context().equals(b.context()) || a.context().equals("global") || b.context().equals("global")) &&
            bindings(b.id()).contains(binding)).toList();
    }
    public void setBindings(String id,List<GLKeyBinding> bindings) {
        var a=action(id); var copy=List.copyOf(bindings);
        if(copy.equals(a.defaults()))overrides.remove(id);else overrides.put(id,copy);
    }
    public void reset(String id) { action(id); overrides.remove(id); }
    public void resetAll() { overrides.clear(); }
    public Map<String,List<GLKeyBinding>> overrides() { return Map.copyOf(overrides); }
    public void restore(Map<String,List<GLKeyBinding>> values) {
        var copy=new LinkedHashMap<String,List<GLKeyBinding>>();
        values.forEach((id,list)->{action(id);copy.put(id,List.copyOf(list));});
        overrides.clear();overrides.putAll(copy);
    }
    public GLInputMap inputMap() {
        var keys=new LinkedHashMap<>(base.getKeyBindings());
        for(var a:actions.values())keys.put(a.id(),bindings(a.id()));
        return new GLInputMap(keys,base.modifierBindings(),base.getValues());
    }
}
