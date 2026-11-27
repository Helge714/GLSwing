package com.vingame.glswing.ui;

import java.util.*;
import java.util.function.Supplier;
import com.vingame.glswing.component.GLContainer;
import com.vingame.glswing.rendering.GLContext2D;

/** Settings navigation with horizontal page names on the left and one content page. */
public final class GLSettingsPane extends GLContainer {
    private record Page(String id, Supplier<String> title, GLContainer content) { }
    private final List<Page> pages = new ArrayList<>();
    private final GLList<Page> navigation = new GLList<>();
    private final GLScrollPane navigationScroll = new GLScrollPane(navigation);
    private final GLLabel heading = new GLLabel("");
    public GLSettingsPane() {
        navigationScroll.setContentTracksViewportWidth(true);
        navigationScroll.setHorizontalScrollBarPolicy(GLScrollPane.ScrollBarPolicy.NEVER);
        navigation.setItemTextProvider(p -> p.title().get());
        navigation.getSelectionModel().addSelectionListener((m, before, after) -> updatePage());
        addGL(navigationScroll); addGL(heading);
    }
    public void addPage(String id, Supplier<String> title, GLContainer content) {
        Objects.requireNonNull(title); Objects.requireNonNull(content);
        if (id == null || id.isBlank() || pages.stream().anyMatch(p -> p.id().equals(id)))
            throw new IllegalArgumentException("Unique nonblank page ID required");
        pages.add(new Page(id, title, content)); content.setVisible(false); addGL(content);
        navigation.setItems(pages);
        if (pages.size() == 1) navigation.setSelectedIndex(0);
        updatePage();
    }
    public String selectedPage() {
        int index = navigation.getSelectedIndex();
        return index < 0 ? "" : pages.get(index).id();
    }
    public void selectPage(String id) {
        for (int i=0; i<pages.size(); i++) if (pages.get(i).id().equals(id)) { navigation.setSelectedIndex(i); return; }
        throw new IllegalArgumentException("Unknown settings page: " + id);
    }
    public void refreshLabels() {
        navigationScroll.setContentTracksViewportWidth(true);
        navigationScroll.setHorizontalScrollBarPolicy(GLScrollPane.ScrollBarPolicy.NEVER);
        navigation.setItemTextProvider(p -> p.title().get()); updatePage();
    }
    private void updatePage() {
        int index = navigation.getSelectedIndex();
        for (int i=0; i<pages.size(); i++) pages.get(i).content().setVisible(i == index);
        heading.setText(index < 0 ? "" : pages.get(index).title().get());
        resized(getWidth(), getHeight());
    }
    @Override protected void record(GLContext2D c) { }
    @Override protected void resized(float w, float h) {
        float sidebar = Math.min(180, Math.max(100, w * .26f));
        navigationScroll.setBounds(12,12,sidebar,Math.max(1,h-24));
        heading.setBounds(sidebar+32,12,Math.max(1,w-sidebar-48),28);
        for (var p : pages) p.content().setBounds(sidebar+32,52,Math.max(1,w-sidebar-48),Math.max(1,h-64));
    }
}
