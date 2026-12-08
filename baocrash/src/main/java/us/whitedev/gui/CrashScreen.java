package us.whitedev.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import us.whitedev.XynisClient;
import us.whitedev.crashers.Crasher;
import us.whitedev.crashers.CrashManager;
import us.whitedev.exploits.Exploit;
import us.whitedev.exploits.ExploitManager;

import java.util.List;

/**
 * BaoCrash GUI  –  F6 to open, Escape to close.
 *
 * Layout
 * ------
 *  Title bar  (black, cyan border, "BaoCrash vX.X" centred in cyan)
 *  Tab row    [CRASHER]  [EXPLOIT]
 *  Scroll area – one button per method, full width of the panel
 *
 * Colors
 * ------
 *  Background fill : 0xDD000000  (black 87% opaque)
 *  Panel border    : 0xFF00FFFF  (cyan)
 *  Title text      : 0xFF00FFFF
 *  Tab selected bg : 0xFF005555
 *  Tab normal bg   : 0xFF002222
 *  Button bg       : 0xFF001A1A
 *  Button hover bg : 0xFF003333
 *  Button text     : 0xFFCCFFFF
 *  Desc text       : 0xFF559999
 */
public class CrashScreen extends Screen {

    // ── Palette ──────────────────────────────────────────────────────────────
    private static final int COLOR_BG          = 0xDD000000;
    private static final int COLOR_BORDER      = 0xFF00FFFF;
    private static final int COLOR_TITLE       = 0xFF00FFFF;
    private static final int COLOR_TAB_SEL_BG  = 0xFF005555;
    private static final int COLOR_TAB_NORM_BG = 0xFF002222;
    private static final int COLOR_TAB_TEXT    = 0xFF00FFFF;
    private static final int COLOR_BTN_BG      = 0xFF001A1A;
    private static final int COLOR_BTN_HOVER   = 0xFF003333;
    private static final int COLOR_BTN_TEXT    = 0xFFCCFFFF;
    private static final int COLOR_DESC_TEXT   = 0xFF559999;

    // ── Layout constants ─────────────────────────────────────────────────────
    private static final int PANEL_W      = 320;
    private static final int PANEL_H      = 260;
    private static final int TITLE_H      = 20;
    private static final int TAB_H        = 18;
    private static final int BTN_H        = 22;
    private static final int BTN_MARGIN   = 3;
    private static final int SCROLL_AREA_H = PANEL_H - TITLE_H - TAB_H - 8; // 8 = bottom padding

    // ── State ─────────────────────────────────────────────────────────────────
    private enum Tab { CRASHER, EXPLOIT }
    private Tab activeTab = Tab.CRASHER;

    /** Pixel offset from top of scroll content (positive = scrolled down). */
    private int scrollOffset = 0;

    // panel origin, computed in init()
    private int panelX, panelY;

    // Tab button widgets (kept for hit-test)
    private ButtonWidget tabCrasher;
    private ButtonWidget tabExploit;

    // ─────────────────────────────────────────────────────────────────────────

    public CrashScreen() {
        super(Text.literal("BaoCrash"));
    }

    @Override
    protected void init() {
        panelX = (width  - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;

        int tabY   = panelY + TITLE_H;
        int tabW   = PANEL_W / 2;

        // Tab buttons
        tabCrasher = addDrawableChild(ButtonWidget.builder(
                Text.literal("CRASHER"),
                btn -> switchTab(Tab.CRASHER))
                .dimensions(panelX, tabY, tabW, TAB_H)
                .build());

        tabExploit = addDrawableChild(ButtonWidget.builder(
                Text.literal("EXPLOIT"),
                btn -> switchTab(Tab.EXPLOIT))
                .dimensions(panelX + tabW, tabY, tabW, TAB_H)
                .build());

        buildMethodButtons();
    }

    private void switchTab(Tab tab) {
        activeTab    = tab;
        scrollOffset = 0;
        clearChildren();
        init();     // re-add all widgets for new tab
    }

    // ── Build one button per method ──────────────────────────────────────────

    private void buildMethodButtons() {
        int scrollTop  = panelY + TITLE_H + TAB_H + 2;
        int btnX       = panelX + 4;
        int btnW       = PANEL_W - 8;
        int y          = scrollTop - scrollOffset;

        if (activeTab == Tab.CRASHER) {
            List<Crasher> list = CrashManager.getManager().getMethodsList();
            for (Crasher crasher : list) {
                final int btnY = y;
                if (btnY + BTN_H > scrollTop && btnY < scrollTop + SCROLL_AREA_H) {
                    addDrawableChild(makeMethodButton(
                            crasher.getName(),
                            crasher.getDescription(),
                            btnX, btnY, btnW,
                            () -> runCrasher(crasher)));
                }
                y += BTN_H + BTN_MARGIN;
            }
        } else {
            List<Exploit> list = ExploitManager.getManager().getExploitList();
            for (Exploit exploit : list) {
                final int btnY = y;
                if (btnY + BTN_H > scrollTop && btnY < scrollTop + SCROLL_AREA_H) {
                    addDrawableChild(makeMethodButton(
                            exploit.getName(),
                            exploit.getDescription(),
                            btnX, btnY, btnW,
                            () -> runExploit(exploit)));
                }
                y += BTN_H + BTN_MARGIN;
            }
        }
    }

    /** Creates a ButtonWidget styled to match the panel design. */
    private ButtonWidget makeMethodButton(String name, String desc,
                                          int x, int y, int w,
                                          Runnable action) {
        String label = name + "  §8[" + (desc != null && !desc.isBlank() ? desc : "?") + "]";
        return ButtonWidget.builder(Text.literal(label), btn -> action.run())
                .dimensions(x, y, w, BTN_H)
                .build();
    }

    // ── Action runners (separate thread so game doesn't freeze) ──────────────

    private void runCrasher(Crasher crasher) {
        // Build empty args array matching expected format: [prefix, name, ...options]
        // getOptions().size() extra slots with empty strings as placeholders.
        int optCount = crasher.getOptions() != null ? crasher.getOptions().size() : 0;
        String[] args = new String[2 + optCount];
        args[0] = ".";
        args[1] = crasher.getName();
        for (int i = 2; i < args.length; i++) args[i] = "";

        new Thread(() -> {
            try {
                crasher.onMethod(args);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "BaoCrash-" + crasher.getName()).start();
    }

    private void runExploit(Exploit exploit) {
        int optCount = exploit.getOptions() != null ? exploit.getOptions().size() : 0;
        String[] args = new String[2 + optCount];
        args[0] = ".";
        args[1] = exploit.getName();
        for (int i = 2; i < args.length; i++) args[i] = "";

        new Thread(() -> {
            try {
                exploit.onExploit(args);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "BaoCrash-" + exploit.getName()).start();
    }

    // ── Mouse scroll ─────────────────────────────────────────────────────────

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int oldOffset = scrollOffset;
        scrollOffset -= (int) (verticalAmount * (BTN_H + BTN_MARGIN));
        scrollOffset  = Math.max(0, scrollOffset);
        if (scrollOffset != oldOffset) {
            clearChildren();
            init();
        }
        return true;
    }

    // ── Rendering ────────────────────────────────────────────────────────────

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Dim the world behind us
        this.renderBackground(context, mouseX, mouseY, delta);

        // ── Panel background ──
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, COLOR_BG);

        // ── Cyan border (1 px) ──
        drawBorder(context, panelX, panelY, PANEL_W, PANEL_H, COLOR_BORDER);

        // ── Title bar ──
        context.fill(panelX + 1, panelY + 1, panelX + PANEL_W - 1, panelY + TITLE_H, 0xEE000000);
        String title = XynisClient.getInstance().getTitle();
        int titleX = panelX + (PANEL_W - textRenderer.getWidth(title)) / 2;
        context.drawText(textRenderer, title, titleX, panelY + 6, COLOR_TITLE, false);

        // ── Tab bar backgrounds ──
        int tabY = panelY + TITLE_H;
        int halfW = PANEL_W / 2;
        // CRASHER tab
        context.fill(panelX,          tabY, panelX + halfW,         tabY + TAB_H,
                activeTab == Tab.CRASHER ? COLOR_TAB_SEL_BG : COLOR_TAB_NORM_BG);
        // EXPLOIT tab
        context.fill(panelX + halfW,  tabY, panelX + PANEL_W,       tabY + TAB_H,
                activeTab == Tab.EXPLOIT ? COLOR_TAB_SEL_BG : COLOR_TAB_NORM_BG);
        // Tab divider line
        context.fill(panelX + halfW - 1, tabY, panelX + halfW, tabY + TAB_H, COLOR_BORDER);

        // ── Enable scissor so buttons don't overflow panel ──
        int scrollTop = panelY + TITLE_H + TAB_H + 2;
        context.enableScissor(panelX + 1, scrollTop, panelX + PANEL_W - 1, panelY + PANEL_H - 1);

        // Draw all child widgets (tab buttons + method buttons)
        super.render(context, mouseX, mouseY, delta);

        context.disableScissor();

        // Re-draw tab labels on top of scissor region (they sit above it, but
        // super.render() already drew them; re-draw text only for color control)
        int crasherTabTextX = panelX + (halfW - textRenderer.getWidth("CRASHER")) / 2;
        int exploitTabTextX = panelX + halfW + (halfW - textRenderer.getWidth("EXPLOIT")) / 2;
        int tabTextY = tabY + (TAB_H - textRenderer.fontHeight) / 2;
        context.drawText(textRenderer, "CRASHER", crasherTabTextX, tabTextY, COLOR_TAB_TEXT, false);
        context.drawText(textRenderer, "EXPLOIT",  exploitTabTextX, tabTextY, COLOR_TAB_TEXT, false);

        // ── Scroll hint ──
        int totalItems = activeTab == Tab.CRASHER
                ? CrashManager.getManager().getMethodsList().size()
                : ExploitManager.getManager().getExploitList().size();
        int totalH = totalItems * (BTN_H + BTN_MARGIN);
        if (totalH > SCROLL_AREA_H) {
            String hint = "▲▼ scroll";
            context.drawText(textRenderer, hint,
                    panelX + PANEL_W - textRenderer.getWidth(hint) - 4,
                    panelY + PANEL_H - textRenderer.fontHeight - 2,
                    0xFF006666, false);
        }
    }

    /** Draw a 1-pixel-wide rectangular border. */
    private static void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x,         y,         x + w,     y + 1,     color); // top
        ctx.fill(x,         y + h - 1, x + w,     y + h,     color); // bottom
        ctx.fill(x,         y,         x + 1,     y + h,     color); // left
        ctx.fill(x + w - 1, y,         x + w,     y + h,     color); // right
    }

    // ── Screen behaviour ─────────────────────────────────────────────────────

    @Override public boolean shouldPause()         { return false; }
    @Override public boolean shouldCloseOnEsc()    { return true;  }
}
