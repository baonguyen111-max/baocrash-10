package com.baosmp.baocrashv10.screen;
import com.baosmp.baocrashv10.modules.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class CrashScreen extends Screen {
    public CrashScreen() { super(Text.literal("BaoCrash Ultimate")); }
    @Override protected void init() {
        int cx = width / 2; int cy = height / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Banshee1 [1.21.9+]"), b -> new Thread(() -> Banshee1.send(100, 32000)).start()).dimensions(cx - 150, cy - 80, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Vortex1 [All Vers]"), b -> new Thread(() -> Vortex1.send(100, 10)).start()).dimensions(cx - 150, cy - 55, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Vortex3 [All Vers]"), b -> new Thread(() -> Vortex3.send(100, 2768, 10, "empty")).start()).dimensions(cx - 150, cy - 30, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Echo1 [1.20+]"), b -> new Thread(() -> Echo1.send(50, 1000, 500, "main1")).start()).dimensions(cx - 150, cy - 5, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Echo2 [All Vers]"), b -> new Thread(() -> Echo2.send(50, 500, 10000, 10, 100)).start()).dimensions(cx - 150, cy + 20, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Nova1 [All Vers]"), b -> new Thread(() -> Nova1.send(100, 100, 500)).start()).dimensions(cx - 150, cy + 45, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Nova2 [All Vers]"), b -> new Thread(() -> Nova2.send(10, 100, 100, 100, "default", 100, 10)).start()).dimensions(cx - 150, cy + 70, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Strong1 [1.20.5+]"), b -> new Thread(() -> Strong1.send(100, 500, 50)).start()).dimensions(cx - 150, cy + 95, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Void1 [All Vers]"), b -> new Thread(() -> Void1.send(100, 5000)).start()).dimensions(cx - 150, cy + 120, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Shock1 [1.21.2+]"), b -> new Thread(() -> Shock1.send(50, 100, 10)).start()).dimensions(cx - 150, cy + 145, 145, 20).build());
        
        addDrawableChild(ButtonWidget.builder(Text.literal("Cipher1 [1.20.5+]"), b -> new Thread(() -> Cipher1.send(100, 2048, 11, false)).start()).dimensions(cx + 5, cy - 80, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cipher2 [1.20.5+]"), b -> new Thread(() -> Cipher2.send(1000, 910, 100, 2000, 15)).start()).dimensions(cx + 5, cy - 55, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cipher3 [1.20.5+]"), b -> new Thread(() -> Cipher3.send(1000, 42, 0, 2048, 2000, 10)).start()).dimensions(cx + 5, cy - 30, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Smite1 [1.21.5+]"), b -> new Thread(() -> Smite1.send(2102, 256, 256, 128, 1500, 10)).start()).dimensions(cx + 5, cy - 5, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Onyx2 [All Vers]"), b -> new Thread(() -> Onyx2.send(500, 5750, 10)).start()).dimensions(cx + 5, cy + 20, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Typhoon1 [1.21.2+]"), b -> new Thread(() -> Typhoon1.send(100, 4192, 11)).start()).dimensions(cx + 5, cy + 45, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Flare1 [All Vers]"), b -> new Thread(() -> Flare1.send(100, 5000)).start()).dimensions(cx + 5, cy + 70, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Nexus1 [1.20.5+]"), b -> new Thread(() -> Nexus1.send(1000, 2645, 11, 1, 1)).start()).dimensions(cx + 5, cy + 95, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Test2 [1.21.9+]"), b -> new Thread(() -> Test2.send(1000)).start()).dimensions(cx + 5, cy + 120, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Bungee [Proxy]"), b -> new Thread(() -> BungeeExploit.send(100, "velocity")).start()).dimensions(cx + 5, cy + 145, 145, 20).build());
    }
    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        ctx.fill(0, 0, width, height, 0x88000000);
        ctx.fill(width/2 - 180, height/2 - 120, width/2 + 180, height/2 + 180, 0xEE0F0F0F);
        ctx.drawBorder(width/2 - 180, height/2 - 120, 360, 300, 0xFF00FFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "§bBaoCrash §fUltimate UI §7(Methods 18)", width/2, height/2 - 110, 0xFFFFFF);
        super.render(ctx, mx, my, d);
    }
    @Override public boolean shouldPause() { return false; }
}