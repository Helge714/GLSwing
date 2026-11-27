package com.vingame.glswing.ui;

import java.awt.event.KeyEvent;
import java.util.*;
import java.util.function.Consumer;
import com.vingame.glswing.input.*;
import com.vingame.glswing.rendering.*;

/** Read-only shortcut capture: old binding is a muted placeholder until a complete chord is pressed. */
public final class GLShortcutField extends GLControl {
    private final String previous;
    private final Consumer<GLKeyBinding> commit;
    private final Runnable cancel;
    private GLKeyBinding candidate;
    private boolean finished;
    public GLShortcutField(String previous, Consumer<GLKeyBinding> commit, Runnable cancel) {
        this.previous=Objects.requireNonNull(previous);this.commit=Objects.requireNonNull(commit);this.cancel=Objects.requireNonNull(cancel);
    }
    public GLKeyBinding candidate(){return candidate;}
    @Override public boolean isKeyboardInputExclusive(){return true;}
    @Override protected void controlKeyPressed(GLKeyEvent e){
        e.consume();int key=e.getKeyCode();
        if(key==KeyEvent.VK_ESCAPE&&e.getModifiersEx()==0){finished=true;cancel.run();return;}
        if(key==KeyEvent.VK_ENTER&&e.getModifiersEx()==0&&candidate!=null){finish();return;}
        if(Set.of(KeyEvent.VK_SHIFT,KeyEvent.VK_ALT,KeyEvent.VK_CONTROL,KeyEvent.VK_META,KeyEvent.VK_ALT_GRAPH).contains(key))return;
        candidate=GLKeyBinding.from(e.getOriginalEvent());invalidateRecording();
    }
    @Override protected void controlKeyReleased(GLKeyEvent e){e.consume();}
    @Override protected void controlKeyTyped(GLKeyEvent e){e.consume();}
    @Override protected void controlFocusChanged(boolean focused){if(!focused)finish();}
    private void finish(){if(finished)return;finished=true;if(candidate!=null)commit.accept(candidate);else cancel.run();}
    @Override protected void record(GLContext2D c){
        var style=getGLTheme().textEditorStyle();float w=getWidth(),h=getHeight();
        c.fillAndDrawUIRoundRect(0,0,w,h,style.cornerRadius(),style.borderWidth(),style.backgroundColor(),
            isFocused()?style.focusedBorderColor():style.borderColor(),GLStroke.WidthSpace.SCREEN);
        var font=getGLFont(style.font());float left=style.padding().left();
        c.drawUIText(font,GLTextFitter.ellipsize(font,candidate==null?previous:candidate.toDisplayString(),Math.max(0,w-left-style.padding().right())),
            left,(h-font.getLineHeight())*.5f+font.getAscent(),candidate==null?style.disabledTextColor():style.textColor());
    }
}
