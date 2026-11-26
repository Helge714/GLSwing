package com.vingame.glswing.rendering;

/** Shared, theme-tintable SVG assets. Each resource is prepared once before drawing. */
public enum GLBuiltinIcons {
    GROUP("node_group.svg"), MIRRORED("node_mirrored.svg"), MOVE_UP("move_up.svg"), MOVE_DOWN("move_down.svg");
    private final String resource;
    private volatile GLIcon cached;
    GLBuiltinIcons(String name){resource="/com/vingame/glswing/icons/"+name;}
    public String resource(){return resource;}
    public GLIcon icon(){
        var icon=cached;if(icon!=null)return icon;
        synchronized(this){if(cached==null)cached=GLIcon.fromSvgResource(resource,this==GROUP||this==MIRRORED?GLIcon.Format.RGBA:GLIcon.Format.AUTO);return cached;}
    }
}
