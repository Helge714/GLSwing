package com.vingame.glswing.rendering;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
class GLBuiltinIconsTest {
    @Test void standardSvgResourcesAreMonochromeAndCached(){
        for(var value:GLBuiltinIcons.values()){
            assertNotNull(GLBuiltinIcons.class.getResource(value.resource()),value.resource());
            var icon=value.icon();assertSame(icon,value.icon());assertEquals(value==GLBuiltinIcons.GROUP||value==GLBuiltinIcons.MIRRORED?GLIcon.Format.RGBA:GLIcon.Format.MSDF,icon.getFormat());
        }
    }
}
