package library.ui;

import java.awt.*;

public class Theme {

    // color palletes
	public static final Color BG_DARK      = new Color(33,  37,  41);  
	public static final Color BG_PANEL     = new Color(40,  44,  52);  
	public static final Color BG_CARD      = new Color(52,  58,  67);  
	public static final Color ACCENT       = new Color(0,  166,  90);  
	public static final Color ACCENT_HOVER = new Color(0,  148,  80);  
	public static final Color SUCCESS      = new Color(0,  166,  90);  
	public static final Color DANGER       = new Color(221,  75,  57);  
	public static final Color WARNING      = new Color(243, 156,  18);  
    public static final Color TEXT_PRIMARY = new Color(237, 242, 247);  
    public static final Color TEXT_MUTED   = new Color(160, 174, 192);  
    public static final Color BORDER       = new Color(60,  66,  76);  
    public static final Color TABLE_HEAD   = new Color(33,  37,  41);  
    public static final Color TABLE_ROW_ALT= new Color(44,  49,  58);  

    // fonts
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  26);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.PLAIN, 12);
    public static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);

    // sizing
    public static final int CORNER_RADIUS = 10;
    public static final Insets FIELD_PAD  = new Insets(6, 10, 6, 10);

    private Theme() {}
}
