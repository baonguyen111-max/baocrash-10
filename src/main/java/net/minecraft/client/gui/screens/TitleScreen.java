package net.minecraft.client.gui.screens;

import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;

import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import us.whitedev.XynisClient;
import us.whitedev.gui.clickgui.ClickGui;
import us.whitedev.gui.common.CustomUi;
import us.whitedev.gui.common.CustomButton;
import us.whitedev.gui.common.RenderUtils;
import us.whitedev.gui.screen.AltManagerScreen;

@OnlyIn(Dist.CLIENT)
public class TitleScreen extends Screen {
   public static final Component COPYRIGHT_TEXT = Component.literal("Copyright Mojang AB. Do not distribute!");
   public static final CubeMap CUBE_MAP = new CubeMap(new ResourceLocation("textures/gui/title/background/panorama"));
   private static final ResourceLocation PANORAMA_OVERLAY = new ResourceLocation("textures/gui/title/background/panorama_overlay.png");
   @Nullable
   private SplashRenderer splash;
   @Nullable
   private RealmsNotificationsScreen realmsNotificationsScreen;
   private final PanoramaRenderer panorama = new PanoramaRenderer(CUBE_MAP);
   private final boolean fading;
   private long fadeInStart;
   private long xynisOpenTimeMs;
   private int xynisPanelX;
   private int xynisPanelY;
   private int xynisPanelW;
   private int xynisPanelH;
   @Nullable
   private TitleScreen.WarningLabel warningLabel;
   private final LogoRenderer logoRenderer;

   public TitleScreen() {
      this(false);
   }

   private void initXynisUI() {
      this.xynisOpenTimeMs = Util.getMillis();

      int panelW = (int) Math.round(this.width * 0.42);
      int panelH = (int) Math.round(this.height * 0.52);
      panelW = Mth.clamp(panelW, 320, Math.max(320, this.width - 20));
      panelH = Mth.clamp(panelH, 320, Math.max(320, this.height - 20));

      this.xynisPanelW = panelW;
      this.xynisPanelH = panelH;
      this.xynisPanelX = (this.width - panelW) / 2;
      this.xynisPanelY = (this.height - panelH) / 2;

      int pad = 22;

      int titleSize = 34;
      boolean titleBold = true;
      int subtitleSize = 11;
      boolean subtitleBold = false;

      int headerH = RenderUtils.getCustomFontHeight(titleSize, titleBold) + RenderUtils.getCustomFontHeight(subtitleSize, subtitleBold) + 18;

      int btnW = (int) Math.round(panelW * 0.80);
      int btnH = 40;
      int btnGap = 14;
      int btnX = this.xynisPanelX + (panelW - btnW) / 2;
      int firstBtnY = this.xynisPanelY + pad + headerH;

      Component component = this.getMultiplayerDisabledReason();
      boolean allowMulti = component == null;
      Tooltip tooltip = component != null ? Tooltip.create(component) : null;

      CustomButton single = new CustomButton(btnX, firstBtnY, btnW, btnH, Component.translatable("menu.singleplayer"), b -> {
         this.minecraft.setScreen(new SelectWorldScreen(this));
      });
      single.setRadius(14)
              .setBackground(0xFF101319, 0xFF101319)
              .setBorderColor(0x0AFFFFFF)
              .setGlow(0xFF6C7CFF, 64)
              .setText(0xFFE6EAF2, false, 16)
              .setIcon("👤", CustomButton.IconSide.LEFT)
              .setIconStyle(0xFFE6EAF2, 14)
              .setIconScale(1f);
      this.addRenderableWidget(single);

      CustomButton multi = new CustomButton(btnX, firstBtnY + (btnH + btnGap), btnW, btnH, Component.translatable("menu.multiplayer"), b -> {
         Screen screen = this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this);
         this.minecraft.setScreen(screen);
      });
      multi.setRadius(14)
              .setBackground(0xFF101319, 0xFF101319)
              .setBorderColor(0x0AFFFFFF)
              .setGlow(0xFF6C7CFF, 64)
              .setText(0xFFE6EAF2, false, 16)
              .setIcon("👥", CustomButton.IconSide.LEFT)
              .setIconStyle(0xFFE6EAF2, 14)
              .setIconScale(1f);
      multi.active = allowMulti;
      multi.setTooltip(tooltip);
      this.addRenderableWidget(multi);

      CustomButton realms = new CustomButton(btnX, firstBtnY + (btnH + btnGap) * 2, btnW, btnH, Component.translatable("menu.online"), b -> {
         this.realmsButtonClicked();
      });
      realms.setRadius(14)
              .setBackground(0xFF101319, 0xFF101319)
              .setBorderColor(0x0AFFFFFF)
              .setGlow(0xFF6C7CFF, 64)
              .setText(0xFFE6EAF2, false, 16)
              .setIcon("👑", CustomButton.IconSide.LEFT)
              .setIconStyle(0xFFE6EAF2, 14)
              .setIconScale(1f);
      realms.active = allowMulti;
      realms.setTooltip(tooltip);
      this.addRenderableWidget(realms);

      int smallH = 28;
      int smallW = (int) Math.round(panelW * 0.35);
      int smallGap = 12;
      int smallY = this.xynisPanelY + panelH - pad - smallH;
      int smallRowW = smallW * 2 + smallGap;
      int smallStartX = this.xynisPanelX + (panelW - smallRowW) / 2;

      CustomButton options = new CustomButton(smallStartX, smallY, smallW, smallH, Component.translatable("menu.options"), b -> {
         this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
      });
      options.setRadius(10)
              .setBackground(0xFF101319, 0xFF101319)
              .setBorderColor(0x0AFFFFFF)
              .setGlow(0xFF6C7CFF, 42)
              .setText(0xFFE6EAF2, false, 13);
      this.addRenderableWidget(options);

      CustomButton quit = new CustomButton(smallStartX + smallW + smallGap, smallY, smallW, smallH, Component.translatable("menu.quit"), b -> {
         this.minecraft.stop();
      });
      quit.setRadius(10)
              .setBackground(0xFF101319, 0xFF101319)
              .setBorderColor(0x0AFFFFFF)
              .setGlow(0xFF6C7CFF, 42)
              .setText(0xFFE6EAF2, false, 13);
      this.addRenderableWidget(quit);

      int avatarSize = 40;
      int avatarX = this.xynisPanelX + panelW - pad - avatarSize;
      int avatarY = this.xynisPanelY + pad;

      CustomButton avatar = new CustomButton(avatarX, avatarY, avatarSize, avatarSize, Component.literal("Alt Manager"), b -> {
         this.minecraft.setScreen(new AltManagerScreen());
      });

      avatar.setRadius(10)
              .setDrawLabel(false)
              .setDrawBackground(false)
              .setDrawBorder(false)
              .setRenderer((button, g, mouseX, mouseY, pt, alphaMul) -> {
                 int ax = button.getX();
                 int ay = button.getY();
                 int bg = withAlpha(0xFF101319, (int) (255 * alphaMul));
                 g.fillRounded(ax, ay, avatarSize, avatarSize, 10, bg);

                 if (button.isHovered()) {
                    int glow = withAlpha(0xFF6C7CFF, (int) (54 * alphaMul));
                    RenderUtils.drawRoundedRect(g.pose(), ax - 2, ay - 2, avatarSize + 4, avatarSize + 4, 12, glow);
                 }

                 ResourceLocation skin;
                 try {
                    skin = TitleScreen.this.minecraft.getSkinManager().getInsecureSkinLocation(TitleScreen.this.minecraft.getUser().getGameProfile());
                 } catch (Throwable t) {
                    skin = DefaultPlayerSkin.getDefaultSkin();
                 }

                 int inset = 6;
                 int headSize = avatarSize - inset * 2;
                 PlayerFaceRenderer.draw(g, skin, ax + inset, ay + inset, headSize);

                 int border = withAlpha(0xFFFFFFFF, (int) (13 * alphaMul));
                 RenderUtils.drawRoundedRectOutline(g.pose(), ax, ay, avatarSize, avatarSize, 10, 1, border);
              });
      this.addRenderableWidget(avatar);
   }

   public TitleScreen(boolean p_96733_) {
      this(p_96733_, null);
   }

   public TitleScreen(boolean p_265779_, @Nullable LogoRenderer p_265067_) {
      super(Component.translatable("narrator.screen.title"));
      this.fading = p_265779_;
      this.logoRenderer = Objects.requireNonNullElseGet(p_265067_, () -> new LogoRenderer(false));
   }

   private boolean realmsNotificationsEnabled() {
      return this.realmsNotificationsScreen != null;
   }

   public void tick() {
      if (this.realmsNotificationsEnabled()) {
         this.realmsNotificationsScreen.tick();
      }

      this.minecraft.getRealms32BitWarningStatus().showRealms32BitWarningIfNeeded(this);
   }

   public static CompletableFuture<Void> preloadResources(TextureManager p_96755_, Executor p_96756_) {
      return CompletableFuture.allOf(p_96755_.preload(LogoRenderer.MINECRAFT_LOGO, p_96756_), p_96755_.preload(LogoRenderer.MINECRAFT_EDITION, p_96756_), p_96755_.preload(PANORAMA_OVERLAY, p_96756_), CUBE_MAP.preload(p_96755_, p_96756_));
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   protected void init() {
      this.clearWidgets();
      this.initXynisUI();
      this.minecraft.setConnectedToRealms(false);
      if (this.realmsNotificationsScreen == null) {
         this.realmsNotificationsScreen = new RealmsNotificationsScreen();
      }

      this.realmsNotificationsScreen.init(this.minecraft, this.width, this.height);
   }

   @Nullable
   private Component getMultiplayerDisabledReason() {
      if (this.minecraft.allowsMultiplayer()) {
         return null;
      } else {
         BanDetails bandetails = this.minecraft.multiplayerBan();
         if (bandetails != null) {
            return bandetails.expires() != null ? Component.translatable("title.multiplayer.disabled.banned.temporary") : Component.translatable("title.multiplayer.disabled.banned.permanent");
         } else {
            return Component.translatable("title.multiplayer.disabled");
         }
      }
   }

   private void realmsButtonClicked() {
      this.minecraft.setScreen(new RealmsMainScreen(this));
   }

   public void render(GuiGraphics p_282860_, int p_281753_, int p_283539_, float p_282628_) {
      this.renderXynisUI(p_282860_, p_281753_, p_283539_, p_282628_);
   }

   private void renderXynisUI(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      if (this.xynisOpenTimeMs == 0L) {
         this.xynisOpenTimeMs = Util.getMillis();
      }

      float panelAlpha = Mth.clamp((Util.getMillis() - this.xynisOpenTimeMs) / 400.0F, 0.0F, 1.0F);

      int accent = ClickGui.getCurrentThemeColor();
      CustomUi.renderBackground(g, this.width, this.height, 0, 0, 0, accent);

      int panelX = this.xynisPanelX;
      int panelY = this.xynisPanelY;
      int panelW = this.xynisPanelW;
      int panelH = this.xynisPanelH;
      int radius = 20;

      int panelColor = withAlpha(0xFF0F1116, (int) (190 * panelAlpha));
      g.fillRounded(panelX, panelY, panelW, panelH, radius, panelColor);

      int borderColor = withAlpha(0xFFFFFFFF, (int) (13 * panelAlpha));
      RenderUtils.drawRoundedRectOutline(g.pose(), panelX, panelY, panelW, panelH, radius, 1, borderColor);

      int pad = 16;
      String title = "XynisClient";
      int titleSize = 34;
      boolean titleBold = true;
      float titleW = RenderUtils.getCustomStringWidth(title, titleBold, 34);
      float titleBaseY = panelY + pad;
      float titleX = this.width / 2f - titleW / 2f;

      drawTitleGradient(g, title, titleX, titleBaseY, titleW, titleBold, titleSize, panelAlpha);

      String subtitle = "Exclusive Minecraft Crash/Exploit Client";
      int subtitleSize = 10;
      float subtitleW = RenderUtils.getCustomStringWidth(subtitle, false, subtitleSize);
      float subtitleBaseY = titleBaseY + RenderUtils.getCustomFontHeight(titleSize, titleBold);
      RenderUtils.drawCustomString(g.pose(), subtitle, this.width / 2f - subtitleW / 2f, subtitleBaseY, withAlpha(0xFF9CA3AF, (int) (255 * panelAlpha)), false, subtitleSize);

      String footer = "XynisClient (" + XynisClient.VERSION + ")";
      String footer2 = "Created by: 0WhiteDev & madeq";
      RenderUtils.drawCustomString(g.pose(), footer, 12, this.height - 30, withAlpha(0xFF94A3B8, (int) (255 * panelAlpha)), false, 12);
      RenderUtils.drawCustomString(g.pose(), footer2, 12, this.height - 18, withAlpha(0xFF64748B, (int) (255 * panelAlpha)), false, 12);

      for (GuiEventListener guieventlistener : this.children()) {
         if (guieventlistener instanceof AbstractWidget) {
            ((AbstractWidget) guieventlistener).setAlpha(panelAlpha);
         }
      }

      super.render(g, mouseX, mouseY, partialTick);

      if (this.realmsNotificationsEnabled() && panelAlpha >= 1.0F) {
         RenderSystem.enableDepthTest();
         this.realmsNotificationsScreen.render(g, mouseX, mouseY, partialTick);
      }
   }

   private static void drawTitleGradient(GuiGraphics g, String text, float x, float baselineY, float width, boolean bold, int size, float alphaMul) {
      int left = withAlpha(0xFFE6EAF2, (int) (255 * alphaMul));
      int right = withAlpha(0xFFC7D2FE, (int) (255 * alphaMul));
      int scLeft = (int) Math.floor(x);
      int scRight = (int) Math.ceil(x + width);
      int mid = (scLeft + scRight) / 2;

      g.enableScissor(scLeft, 0, mid, g.guiHeight());
      RenderUtils.drawCustomString(g.pose(), text, x, baselineY, left, bold, size);
      g.disableScissor();

      g.enableScissor(mid, 0, scRight, g.guiHeight());
      RenderUtils.drawCustomString(g.pose(), text, x, baselineY, right, bold, size);
      g.disableScissor();
   }

   private static int withAlpha(int argb, int alpha) {
      alpha = Mth.clamp(alpha, 0, 255);
      return (alpha << 24) | (argb & 0x00FFFFFF);
   }

   public boolean mouseClicked(double p_96735_, double p_96736_, int p_96737_) {
      if (super.mouseClicked(p_96735_, p_96736_, p_96737_)) {
         return true;
      } else {
         return this.realmsNotificationsEnabled() && this.realmsNotificationsScreen.mouseClicked(p_96735_, p_96736_, p_96737_);
      }
   }

   public void removed() {
      if (this.realmsNotificationsScreen != null) {
         this.realmsNotificationsScreen.removed();
      }

   }

   public void added() {
      super.added();
      if (this.realmsNotificationsScreen != null) {
         this.realmsNotificationsScreen.added();
      }

   }

   @OnlyIn(Dist.CLIENT)
   record WarningLabel(Font font, MultiLineLabel label, int x, int y) {
      public void render(GuiGraphics p_281783_, int p_281383_) {
         this.label.renderBackgroundCentered(p_281783_, this.x, this.y, 9, 2, 2097152 | Math.min(p_281383_, 1426063360));
         this.label.renderCentered(p_281783_, this.x, this.y, 9, 16777215 | p_281383_);
      }
   }
}