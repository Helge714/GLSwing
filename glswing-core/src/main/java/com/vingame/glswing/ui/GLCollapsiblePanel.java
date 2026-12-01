package com.vingame.glswing.ui;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import com.vingame.glswing.component.GLContainer;
import com.vingame.glswing.layout.GLSize;
import com.vingame.glswing.rendering.*;

/** Inline disclosure panel with a flat, left-aligned header and keyboard activation. */
public final class GLCollapsiblePanel extends GLContainer {
    private final GLContainer content;
    private boolean expanded;
    private final CopyOnWriteArrayList<ChangeListener> listeners=new CopyOnWriteArrayList<>();
    private final GLButton header=new GLButton(""){
        @Override protected void record(GLContext2D c){
            float w=getWidth(),h=getHeight();var theme=getGLTheme();var style=GLListStyle.fromTheme(theme);
            c.addUIHitArea(0,0,w,h);
            var color=isEnabled()?style.textColor():style.disabledTextColor();
            float size=theme.values().getFloat("collapsible.chevronSize",10),x=theme.values().getFloat("collapsible.padding",8),y=(h-size)/2;
            float stroke=theme.values().getFloat("collapsible.chevronStrokeWidth",1.5f);
            if(expanded){
                float old=c.getStrokeWidth();var space=c.getStrokeWidthSpace();c.setStrokeWidth(stroke);c.setStrokeWidthSpace(GLStroke.WidthSpace.SCREEN);
                c.drawUILine(x,y+size*.3f,x+size/2,y+size*.8f,color);c.drawUILine(x+size/2,y+size*.8f,x+size,y+size*.3f,color);c.setStrokeWidth(old);c.setStrokeWidthSpace(space);
            }else c.drawUIChevron(x+size*.25f,y,size*.5f,size,true,stroke,color,GLStroke.WidthSpace.SCREEN);
            var font=getGLFont(theme.labelStyle().font());float textX=x*2+size;
            var textColor=isEnabled()&&(getControlState()!=GLControlState.NORMAL||isFocused())?theme.values().getColor("collapsible.hoverTextColor",style.focusColor()):color;
            c.drawUIText(font,GLTextFitter.ellipsize(font,getText(),Math.max(0,w-textX-x)),textX,(h-font.getLineHeight())/2+font.getAscent(),textColor);
        }
        @Override protected void controlStateChanged(GLControlState old,GLControlState next){invalidateRecording();repaintGL();}
        @Override protected void controlFocusChanged(boolean focused){invalidateRecording();repaintGL();}
    };
    public GLCollapsiblePanel(String title,GLContainer content){
        this.content=Objects.requireNonNull(content);header.setText(title);header.addActionListener(e->setExpanded(!expanded));
        addGL(header);addGL(content);content.setVisible(false);updatePreferredSize();
    }
    public GLButton header(){return header;}
    public GLContainer content(){return content;}
    public boolean isExpanded(){return expanded;}
    public float headerHeight(){return getGLTheme().values().getFloat("collapsible.headerHeight",28);}
    public void setExpanded(boolean value){
        if(expanded==value)return;expanded=value;content.setVisible(value);updatePreferredSize();resized(getWidth(),getHeight());header.invalidateRecording();repaintGL();
        var event=new ChangeEvent(this);listeners.forEach(l->l.stateChanged(event));
    }
    public void addChangeListener(ChangeListener listener){listeners.add(Objects.requireNonNull(listener));}
    public void removeChangeListener(ChangeListener listener){listeners.remove(listener);}
    private void updatePreferredSize(){setIntrinsicPreferredGLSize(new GLSize(Math.max(160,content.getPreferredGLSize().width()),headerHeight()+(expanded?content.getPreferredGLSize().height():0)));}
    @Override protected void themeChangedAfterChildren(){updatePreferredSize();resized(getWidth(),getHeight());}
    @Override protected void record(GLContext2D c){}
    @Override protected void resized(float w,float h){header.setBounds(0,0,w,headerHeight());content.setBounds(8,headerHeight(),Math.max(1,w-8),Math.max(0,h-headerHeight()));}
}
