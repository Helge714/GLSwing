package com.vingame.glswing.rendering;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
class SvgShapesAndStrokesTest {
    private static GLSvgDocument svg(String body){return GLSvgDocument.parse(new ByteArrayInputStream(("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 20 20\">"+body+"</svg>").getBytes(StandardCharsets.UTF_8)));}
    private static int alpha(java.awt.image.BufferedImage image,int x,int y){return image.getRGB(x,y)>>>24;}
    @Test void editorDoctypeIsAcceptedWithoutLoadingItsExternalDtd(){
        String xml="<!DOCTYPE svg PUBLIC \"-//W3C//DTD SVG 1.1//EN\" \"http://127.0.0.1:9/unavailable.dtd\"><svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 20 20\"><rect width=\"10\" height=\"10\"/></svg>";
        assertEquals(1,GLSvgDocument.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))).getShapeCount());
    }
    @Test void internalEntityDeclarationsRemainRejected(){
        String xml="<!DOCTYPE svg [<!ENTITY value SYSTEM \"file:///not-read\">]><svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 20 20\"/>";
        assertThrows(IllegalArgumentException.class,()->GLSvgDocument.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))));
    }
    @Test void outlinesAndOpenPathsRetainEmptyInteriors(){
        var image=svg("<g fill=\"none\" stroke=\"black\" stroke-width=\"2\"><rect x=\"2\" y=\"2\" width=\"16\" height=\"16\" rx=\"2\"/><path d=\"M5 10H15\"/></g>").rasterize(100,100);
        assertTrue(alpha(image,10,50)>200);assertTrue(alpha(image,50,50)>200);assertEquals(0,alpha(image,50,30));
    }
    @Test void strokesTransformBeforeClipping(){
        var image=svg("<g transform=\"scale(2 1)\"><line x1=\"3\" y1=\"4\" x2=\"3\" y2=\"16\" stroke=\"black\" stroke-width=\"2\"/></g>").rasterize(200,200);
        assertTrue(alpha(image,45,100)>200);assertEquals(0,alpha(image,35,100));
        var clipped=svg("<defs><clipPath id=\"c\"><rect width=\"10\" height=\"20\"/></clipPath></defs><circle cx=\"10\" cy=\"10\" r=\"8\" fill=\"red\" clip-path=\"url(#c)\"/>").rasterize(100,100);
        assertTrue(alpha(clipped,25,50)>200);assertEquals(0,alpha(clipped,75,50));
    }
    @Test void standardEditorShapesAndInlineStrokeStylesParse(){
        var document=svg("<ellipse cx=\"10\" cy=\"10\" rx=\"8\" ry=\"4\"/><polyline points=\"1,2 5,8 10,2\" style=\"fill:none;stroke:black;stroke-width:1;stroke-linecap:round;stroke-linejoin:bevel\"/><polygon points=\"1 1 4 1 2 4\"/>");
        assertEquals(3,document.getShapeCount());assertTrue(document.isMonochrome());
        assertThrows(IllegalArgumentException.class,()->svg("<rect width=\"-1\" height=\"4\"/>"));
    }
}
