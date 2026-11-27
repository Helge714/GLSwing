package com.vingame.glswing.node;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class GLNodeTitleIconSizeTest {
    @Test void titleIconsUseIndependentThemeSizeAndUpdateWithTheme() {
        var node = new GLNode("Title");
        var theme = node.getGLTheme();
        node.setGLTheme(theme.withValues(theme.values().with("node.titleHeight", "40")));
        assertEquals(16, node.titleIconSize());
        node.setGLTheme(theme.withValues(theme.values().with("node.titleHeight", "26")
                .with("node.titleIconSize", "20")));
        assertEquals(20, node.titleIconSize());
        assertEquals(26, node.getGLStyle().titleHeight());
        node.setGLTheme(theme);
        assertEquals(16, node.titleIconSize());
    }
}
