package wh.ui.hologram;

import arc.graphics.Color;

/**
 * Shared HUD palette. Base colors and named shades are initialized once, outside drawing code.
 */
public final class HologramPalette {
    // Base colors: change these to adjust the theme.
    public static final Color phosphor = Color.valueOf("6aff9a");
    public static final Color brass = Color.valueOf("c4a168");
    public static final Color alertStripe = Color.valueOf("e75d5e");
    public static final Color glass = Color.valueOf("061712");
    public static final Color steel = Color.valueOf("292d2c");

    // Text and separators.
    public static final Color signal = phosphor.cpy().lerp(Color.white, 0.4f);
    public static final Color muted = signal.cpy().lerp(Color.gray, 0.4f);
    public static final Color warning = alertStripe.cpy().lerp(Color.white, 0.48f);
    public static final Color divider = signal.cpy().a(0.3f);

    // Glass, projector and weather surfaces.
    public static final Color glassTop = glass.cpy().lerp(phosphor, 0.14f);
    public static final Color steelEdge = steel.cpy().lerp(brass, 0.25f);
    public static final Color recess = steel.cpy().lerp(Color.black, 0.6f);
    public static final Color weatherBack = glass.cpy().lerp(phosphor, 0.04f);

    // Task rows and progress.
    public static final Color taskBorder = glass.cpy().lerp(signal, 0.27f);
    public static final Color taskBack = glass.cpy().lerp(signal, 0.1f);
    public static final Color taskFill = glass.cpy().lerp(phosphor, 0.38f);

    // Event rows: keep each surface named so it can be tuned independently.
    public static final Color alertBack = recess.cpy().lerp(alertStripe, 0.18f);
    public static final Color alertIconBack = recess.cpy().lerp(alertStripe, 0.32f);
    public static final Color alertBand = recess.cpy().lerp(alertStripe, 0.15f);
    public static final Color eventIconBack = glass.cpy().lerp(signal, 0.21f);

    // Floating notices.
    public static final Color noticeGlass = steel.cpy().lerp(glass, 0.6f);
    public static final Color noticeShade = glass.cpy().lerp(Color.black, 0.5f);
    public static final Color noticeGlassEdge = steel.cpy().lerp(glassTop, 0.5f);

    private HologramPalette() {
    }
}
