package com.vingame.glswing.ui;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import javax.swing.SwingUtilities;
import com.vingame.glswing.component.*;
import com.vingame.glswing.input.*;
import com.vingame.glswing.rendering.*;

/** Shortcut table with inline chord capture and explicit conflict transfer. */
public final class GLShortcutEditor extends GLContainer {
    private final GLShortcutRegistry registry;
    private final Runnable changed;
    private final GLTextEditor search=new GLTextEditor();
    private final GLList<GLShortcutRegistry.Action> list=new GLList<>();
    private final GLScrollPane scroll=new GLScrollPane(list);
    private final GLButton assign=new GLButton(""),remove=new GLButton(""),reset=new GLButton(""),resetAll=new GLButton("");
    private final GLLabel message=new GLLabel(""),actionHeader=new GLLabel(""),contextHeader=new GLLabel(""),bindingHeader=new GLLabel(""),searchLabel=new GLLabel("");
    private BiFunction<List<GLKeyBinding>,List<GLShortcutRegistry.Action>,CompletionStage<Boolean>> conflictResolver=this::confirmConflict;
    private long editGeneration;
    public GLShortcutEditor(GLShortcutRegistry registry,Runnable changed){
        this.registry=Objects.requireNonNull(registry);this.changed=Objects.requireNonNull(changed);
        for(var c:List.of(search,scroll,assign,remove,reset,resetAll,message,actionHeader,contextHeader,bindingHeader,searchLabel))addGL(c);
        search.addTextChangeListener(e->filter());
        list.getSelectionModel().addSelectionListener((m,a,b)->refreshLabels());
        list.setCellRenderer((c,l,a,i,state,w,h)->{
            var style=l.getGLStyle();var font=l.getGLFont(style.font());var color=state.selected()?style.selectedTextColor():style.textColor();
            float y=(h-font.getLineHeight())*.5f+font.getAscent();
            c.drawUIText(font,GLTextFitter.ellipsize(font,a.label().get(),Math.max(0,w*.48f-12)),8,y,color);
            c.drawUIText(font,GLTextFitter.ellipsize(font,getGLLocalizer().text("shortcuts.context."+a.context()),Math.max(0,w*.2f-8)),w*.49f,y,color);
            String binding=display(a.id())+(registry.isSystemAction(a.id())?" ("+text("system")+")":"");
            c.drawUIText(font,GLTextFitter.ellipsize(font,binding,Math.max(0,w*.3f-8)),w*.7f,y,color);
        });
        list.setCellEditor(new GLList.CellEditor<>(){
            public GLContainer createEditor(GLList<GLShortcutRegistry.Action> l,GLShortcutRegistry.Action a,int i,GLList.EditController controller){
                return new GLShortcutField(display(a.id()),key->controller.commit(),controller::cancel);
            }
            public void layoutEditor(GLList<GLShortcutRegistry.Action> l,GLShortcutRegistry.Action a,int i,GLContainer editor,float w,float h){
                editor.setBounds(w*.7f,1,Math.max(1,w*.3f-2),Math.max(1,h-2));
            }
            public boolean commitEditor(GLList<GLShortcutRegistry.Action> l,GLShortcutRegistry.Action a,int i,GLContainer editor){
                var candidate=((GLShortcutField)editor).candidate();
                if(candidate!=null)requestAssignment(a.id(),candidate);
                return true;
            }
        });
        list.addActivationListener((l,a,i)->startEditing(a.id()));
        assign.addActionListener(e->{var a=selected();if(a!=null)startEditing(a.id());});
        remove.addActionListener(e->{var a=selected();if(a!=null&&!registry.isSystemAction(a.id())){registry.setBindings(a.id(),List.of());update();}});
        reset.addActionListener(e->{var a=selected();if(a!=null)requestBindings(a.id(),a.defaults());});
        resetAll.addActionListener(e->resetAll());
        filter();refreshLabels();
    }
    public void setConflictResolver(BiFunction<List<GLKeyBinding>,List<GLShortcutRegistry.Action>,CompletionStage<Boolean>> resolver){conflictResolver=Objects.requireNonNull(resolver);}
    public void cancelPendingEdits(){editGeneration++;list.cancelEditing();}
    public boolean startEditing(String id){
        if(registry.isSystemAction(id)){message.setText(text("systemHint"));return false;}
        for(int i=0;i<list.getModel().getSize();i++)if(list.getModel().getElementAt(i).id().equals(id)){
            list.setSelectedIndex(i);return list.startEditingAt(i);
        }
        return false;
    }
    private GLShortcutRegistry.Action selected(){return list.getSelectedValue();}
    private String text(String key){return getGLLocalizer().text("shortcuts."+key);}
    private String display(String id){return registry.bindings(id).stream().map(GLKeyBinding::toDisplayString).collect(Collectors.joining(" / "));}
    public void refreshLabels(){
        searchLabel.setText(text("search"));actionHeader.setText(text("action"));contextHeader.setText(text("context"));bindingHeader.setText(text("binding"));
        assign.setText(text("edit"));remove.setText(text("remove"));reset.setText(text("reset"));resetAll.setText(text("resetAll"));
        assign.setToolTipText(text("editHint"));search.setToolTipText(text("search"));
        boolean editable=selected()!=null&&!registry.isSystemAction(selected().id());assign.setEnabled(editable);remove.setEnabled(editable);reset.setEnabled(editable);list.refreshCells();
    }
    private void filter(){
        String query=search.getText().toLowerCase(Locale.ROOT);
        list.setItems(registry.actions().stream().filter(a->(a.label().get()+" "+a.context()+" "+a.id()).toLowerCase(Locale.ROOT).contains(query)).toList());
        if(list.getModel().getSize()>0)list.setSelectedIndex(0);refreshLabels();
    }
    private void update(){message.setText("");changed.run();refreshLabels();}
    private List<GLShortcutRegistry.Action> conflicts(String id,List<GLKeyBinding> keys){return keys.stream().flatMap(k->registry.conflicts(id,k).stream()).distinct().toList();}
    public void resetAll(){cancelPendingEdits();registry.resetAll();update();}
    public boolean resetBinding(String id){var action=registry.actions().stream().filter(a->a.id().equals(id)).findFirst().orElseThrow();return assignWithoutReplacement(id,action.defaults());}
    public boolean assign(String id,GLKeyBinding binding){return assignWithoutReplacement(id,List.of(binding));}
    private boolean assignWithoutReplacement(String id,List<GLKeyBinding> keys){
        if(registry.isSystemAction(id)||keys.stream().anyMatch(GLShortcutRegistry::isSystemBinding)){message.setText(text("systemHint"));return false;}
        var conflicts=conflicts(id,keys);if(!conflicts.isEmpty()){message.setText(text("conflict")+" "+conflicts.stream().map(a->a.label().get()).collect(Collectors.joining(", ")));return false;}
        registry.setBindings(id,keys);update();return true;
    }
    public CompletionStage<Boolean> requestAssignment(String id,GLKeyBinding key){return requestBindings(id,List.of(key));}
    private CompletionStage<Boolean> requestBindings(String id,List<GLKeyBinding> keys){
        if(registry.isSystemAction(id)||keys.stream().anyMatch(GLShortcutRegistry::isSystemBinding)){message.setText(text("systemHint"));return CompletableFuture.completedFuture(false);}
        var conflicts=conflicts(id,keys);if(conflicts.isEmpty()){registry.setBindings(id,keys);update();return CompletableFuture.completedFuture(true);}
        long generation=editGeneration;var result=new CompletableFuture<Boolean>();
        conflictResolver.apply(keys,conflicts).whenComplete((replace,error)->{
            Runnable finish=()->{
                if(error!=null){message.setText(error.getMessage());result.complete(false);return;}
                if(generation!=editGeneration||!Boolean.TRUE.equals(replace)){result.complete(false);return;}
                registry.replaceConflicts(id,keys);update();result.complete(true);
            };
            if(SwingUtilities.isEventDispatchThread())finish.run();else SwingUtilities.invokeLater(finish);
        });return result;
    }
    private CompletionStage<Boolean> confirmConflict(List<GLKeyBinding> keys,List<GLShortcutRegistry.Action> conflicts){
        var answer=new CompletableFuture<Boolean>();var ref=new GLDialog[1];
        String names=conflicts.stream().map(a->a.label().get()).collect(Collectors.joining("\n"));
        var panel=new GLContainer(){
            final GLTextArea body=new GLTextArea();final GLButton replace=new GLButton(text("replace")),cancel=new GLButton(text("cancel"));
            {body.setEditable(false);body.setLineWrap(true);body.setText(getGLLocalizer().text("shortcuts.conflictQuestion",keys.stream().map(GLKeyBinding::toDisplayString).collect(Collectors.joining(" / ")),names));
             addGL(body);addGL(replace);addGL(cancel);replace.addActionListener(e->{answer.complete(true);ref[0].close();});cancel.addActionListener(e->{answer.complete(false);ref[0].close();});}
            protected void record(GLContext2D c){}
            protected void resized(float w,float h){body.setBounds(16,16,Math.max(1,w-32),Math.max(1,h-76));replace.setBounds(Math.max(0,w-318),h-44,190,28);cancel.setBounds(Math.max(0,w-116),h-44,100,28);}
        };
        ref[0]=new GLDialog(text("conflictTitle"),panel);ref[0].setDecoration(GLDialog.Decoration.THEMED);ref[0].setSize(560,260);
        ref[0].closedFuture().whenComplete((v,error)->answer.complete(false));ref[0].show(this);return answer;
    }
    @Override protected void localizerChanged(){super.localizerChanged();if(registry!=null){cancelPendingEdits();refreshLabels();filter();}}
    @Override protected void record(GLContext2D c){}
    @Override protected void resized(float w,float h){
        searchLabel.setBounds(0,0,150,28);search.setBounds(160,0,Math.max(1,w-160),28);
        actionHeader.setBounds(8,36,Math.max(1,w*.48f-12),24);contextHeader.setBounds(w*.49f,36,Math.max(1,w*.2f-8),24);bindingHeader.setBounds(w*.7f,36,Math.max(1,w*.3f-8),24);
        scroll.setBounds(0,64,w,Math.max(1,h-154));float gap=8,width=Math.max(1,(w-gap*3)/4),y=Math.max(80,h-78);
        assign.setBounds(0,y,width,28);remove.setBounds(width+gap,y,width,28);reset.setBounds((width+gap)*2,y,width,28);resetAll.setBounds((width+gap)*3,y,width,28);message.setBounds(0,y+34,w,40);
    }
}
