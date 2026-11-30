package com.vingame.glswing.ui;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.Canvas;
import java.awt.event.*;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import com.vingame.glswing.input.GLKeyEvent;
class GLTextWordNavigationTest {
    private static GLKeyEvent key(int code,boolean shift){return new GLKeyEvent(new KeyEvent(new Canvas(),KeyEvent.KEY_PRESSED,0,InputEvent.CTRL_DOWN_MASK|(shift?InputEvent.SHIFT_DOWN_MASK:0),code,KeyEvent.CHAR_UNDEFINED));}
    @Test void plainEditorsNavigateAndExtendByUnicodeWords()throws Exception{SwingUtilities.invokeAndWait(()->{
        String text="Äußere Größe Steuerung";var field=new GLTextEditor(text);field.setSize(600,32);field.setCaretPosition(0);
        var right=key(KeyEvent.VK_RIGHT,false);field.controlKeyPressed(right);assertTrue(right.isConsumed());assertEquals(7,field.getCaretPosition());
        field.controlKeyPressed(key(KeyEvent.VK_RIGHT,true));assertEquals("Größe ",text.substring(field.getSelectionStart(),field.getSelectionEnd()));
        field.controlKeyPressed(key(KeyEvent.VK_LEFT,false));assertEquals(7,field.getCaretPosition());
        field.controlKeyPressed(key(KeyEvent.VK_LEFT,true));assertEquals("Äußere ",text.substring(field.getSelectionStart(),field.getSelectionEnd()));
        var area=new GLTextArea(text);area.setSize(600,120);area.setCaretPosition(0);area.controlKeyPressed(key(KeyEvent.VK_RIGHT,false));assertEquals(7,area.getCaretPosition());area.controlKeyPressed(key(KeyEvent.VK_RIGHT,true));assertEquals("Größe ",text.substring(area.getSelectionStart(),area.getSelectionEnd()));
        assertEquals(text,field.getText());assertEquals(text,area.getText());
    });}
}
