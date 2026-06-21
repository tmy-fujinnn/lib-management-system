package library.ui;

import java.awt.*;

/** Centralised colour and font palette for the Library MS UI. */
public class Theme {

    // ── PALETTE ──────────────────────────────────────────────────────────────
    public static final Color BG_DARK      = new Color(18,  27,  46);   // navy night
    public static final Color BG_PANEL     = new Color(28,  40,  66);   // deep blue panel
    public static final Color BG_CARD      = new Color(38,  55,  90);   // card blue
    public static final Color ACCENT       = new Color(99, 179, 237);   // sky blue
    public static final Color ACCENT_HOVER = new Color(66, 153, 225);
    public static final Color SUCCESS      = new Color(72, 187, 120);
    public static final Color DANGER       = new Color(245, 101, 101);
    public static final Color WARNING      = new Color(246, 173,  85);
    public static final Color TEXT_PRIMARY = new Color(237, 242, 247);
    public static final Color TEXT_MUTED   = new Color(160, 174, 192);
    public static final Color BORDER       = new Color(74,  85, 104);
    public static final Color TABLE_HEAD   = new Color(49,  69, 106);
    public static final Color TABLE_ROW_ALT= new Color(33,  48,  76);

    // ── FONTS ─────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  26);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.PLAIN, 12);
    public static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);

    // ── DIMENSIONS ────────────────────────────────────────────────────────────
    public static final int CORNER_RADIUS = 10;
    public static final Insets FIELD_PAD  = new Insets(6, 10, 6, 10);

    private Theme() {}
}
