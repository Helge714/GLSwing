package com.vingame.glswing.ui;

import java.awt.event.KeyEvent;
import java.util.*;
import java.util.stream.Collectors;
import com.vingame.glswing.component.GLContainer;
import com.vingame.glswing.input.*;
import com.vingame.glswing.rendering.*;

/** Searchable shortcut table with capture, removal, defaults and non-destructive conflict feedback. */
public final class GLShortcutEditor extends GLContainer {
    private final GLShortcutRegistry registry;
    private final Runnable changed;
    private final GLTextEditor search = new GLTextEditor();
    private final GLList<GLShortcutRegistry.Action> list = new GLList<>();
    private final GLScrollPane scroll = new GLScrollPane(list);
    private final CaptureButton assign = new CaptureButton();
    private final GLButton remove=new GLButton(""), reset=new GLButton(""), resetAll=new GLButton("");
    private final GLLabel message=new GLLabel("");
    private final GLLabel actionHeader=new GLLabel(""),contextHeader=new GLLabel(""),bindingHeader=new GLLabel(""),searchLabel=new GLLabel("");
    private boolean capturing;
    public GLShortcutEditor(GLShortcutRegistry registry, Runnable changed) {
        this.registry=Objects.requireNonNull(registry);this.changed=Objects.requireNonNull(changed);
        for(var c:List.of(search,scroll,assign,remove,reset,resetAll,message,actionHeader,contextHeader,bindingHeader,searchLabel))addGL(c);
        search.addTextChangeListener(e->filter());
        list.getSelectionModel().addSelectionListener((m,a,b)->{capturing=false;refreshLabels();});
        list.setCellRenderer((c,l,a,i,state,w,h)->{
            var style=l.getGLStyle();var font=l.getGLFont(style.font());
            var color=state.selected()?style.selectedTextColor():style.textColor();
            float y=(h-font.getLineHeight())*.5f+font.getAscent();
            c.drawUIText(font,GLTextFitter.ellipsize(font,a.label().get(),w*.48f-12),8,y,color);
            c.drawUIText(font,GLTextFitter.ellipsize(font,context(a.context()),w*.2f-8),w*.49f,y,color);
            c.drawUIText(font,GLTextFitter.ellipsize(font,registry.bindings(a.id()).stream().map(GLKeyBinding::toDisplayString).collect(Collectors.joining(" / ")),w*.3f-8),w*.7f,y,color);
        });
        assign.addActionListener(e->{if(selected()!=null){capturing=true;message.setText("");refreshLabels();requestGLFocus(assign);}});
        remove.addActionListener(e->{var a=selected();if(a!=null){registry.setBindings(a.id(),List.of());update();}});
        reset.addActionListener(e->{var a=selected();if(a!=null)resetBinding(a.id());});
        resetAll.addActionListener(e->{registry.resetAll();update();});
        filter();refreshLabels();
    }
    private GLShortcutRegistry.Action selected(){return list.getSelectedValue();}
    private String context(String key){return getGLLocalizer().text("shortcuts.context."+key);}
    private String text(String key){return getGLLocalizer().text("shortcuts."+key);}
    public void refreshLabels(){
        searchLabel.setText(text("search"));actionHeader.setText(text("action"));contextHeader.setText(text("context"));bindingHeader.setText(text("binding"));
        assign.setText(text(capturing?"press":"assign"));remove.setText(text("remove"));
        reset.setText(text("reset"));resetAll.setText(text("resetAll"));
        search.setToolTipText(text("search"));
        assign.setEnabled(selected()!=null);remove.setEnabled(selected()!=null);reset.setEnabled(selected()!=null);
        list.repaintGL();
    }
    private void filter(){
        String query=search.getText().toLowerCase(Locale.ROOT);
        list.setItems(registry.actions().stream().filter(a->(a.label().get()+" "+a.context()+" "+a.id()).toLowerCase(Locale.ROOT).contains(query)).toList());
        if(list.getModel().getSize()>0)list.setSelectedIndex(0);
        refreshLabels();
    }
    private void update(){capturing=false;message.setText("");changed.run();refreshLabels();}
    public boolean resetBinding(String id){
        var action=registry.actions().stream().filter(a->a.id().equals(id)).findFirst().orElseThrow();
        var conflicts=action.defaults().stream().flatMap(k->registry.conflicts(id,k).stream()).distinct().toList();
        if(!conflicts.isEmpty()){
            message.setText(text("conflict")+" "+conflicts.stream().map(a->a.label().get()).collect(Collectors.joining(", ")));
            return false;
        }
        registry.reset(id);update();return true;
    }
    public boolean assign(String id,GLKeyBinding binding){
        var conflicts=registry.conflicts(id,binding);
        if(!conflicts.isEmpty()){
            message.setText(text("conflict")+" "+conflicts.stream().map(a->a.label().get()).collect(Collectors.joining(", ")));
            return false;
        }
        registry.setBindings(id,List.of(binding));update();return true;
    }
    private final class CaptureButton extends GLButton {
        CaptureButton(){super("");}
        @Override public boolean isKeyboardInputExclusive(){return capturing;}
        @Override protected void controlKeyPressed(GLKeyEvent e){
            if(!capturing){super.controlKeyPressed(e);return;}
            e.consume();int key=e.getKeyCode();
            if(key==KeyEvent.VK_ESCAPE){capturing=false;refreshLabels();return;}
            if(Set.of(KeyEvent.VK_SHIFT,KeyEvent.VK_CONTROL,KeyEvent.VK_ALT,KeyEvent.VK_META,KeyEvent.VK_ALT_GRAPH).contains(key))return;
            var a=selected();if(a!=null)assign(a.id(),GLKeyBinding.from(e.getOriginalEvent()));
        }
        @Override protected void controlKeyReleased(GLKeyEvent e){if(capturing)e.consume();else super.controlKeyReleased(e);}
        @Override protected void controlFocusChanged(boolean focused){super.controlFocusChanged(focused);if(!focused){capturing=false;refreshLabels();}}
    }
    @Override protected void localizerChanged(){super.localizerChanged();if(registry!=null){refreshLabels();filter();}}
    @Override protected void record(GLContext2D c) { }
    @Override protected void resized(float w,float h){
        searchLabel.setBounds(0,0,150,28);search.setBounds(160,0,Math.max(1,w-160),28);
        actionHeader.setBounds(8,36,Math.max(1,w*.48f-12),24);contextHeader.setBounds(w*.49f,36,Math.max(1,w*.2f-8),24);bindingHeader.setBounds(w*.7f,36,Math.max(1,w*.3f-8),24);
        scroll.setBounds(0,64,w,Math.max(1,h-154));
        float gap=8,width=Math.max(1,(w-gap*3)/4),y=Math.max(80,h-78);
        assign.setBounds(0,y,width,28);remove.setBounds(width+gap,y,width,28);
        reset.setBounds((width+gap)*2,y,width,28);resetAll.setBounds((width+gap)*3,y,width,28);
        message.setBounds(0,y+34,w,40);
    }
}
