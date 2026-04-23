package net.vaprant.firework_indicator.boost;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.RenderPipelines;

public final class BoostHudRenderer {
    private static final Identifier BACKGROUND_ICON_SPRITE = Identifier.fromNamespaceAndPath("firework_indicator", "hud/empty");
    private static final Identifier PROGRESS_ICON_SPRITE = Identifier.fromNamespaceAndPath("firework_indicator", "hud/full");
    
    private static final int ICON_SIZE = 16;
    private static final int CROSSHAIR_SPACING = 8;

    public void onRender(GuiGraphics guiGraphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }

        long currentWorldTick = minecraft.level.getGameTime();
        if (!BoostTracker.isBoostActive(currentWorldTick)) {
            return;
        }

        float progressRatio = BoostTracker.getProgressRatio(currentWorldTick);
        renderIndicator(guiGraphics, progressRatio);
    }

    private void renderIndicator(GuiGraphics guiGraphics, float progressRatio) {
        int screenCenterX = guiGraphics.guiWidth() / 2;
        int screenCenterY = guiGraphics.guiHeight() / 2;

        int renderX = screenCenterX + CROSSHAIR_SPACING;
        int renderY = screenCenterY - (ICON_SIZE / 2);

        drawBackgroundIcon(guiGraphics, renderX, renderY);
        drawProgressIcon(guiGraphics, renderX, renderY, progressRatio);
    }

    private void drawBackgroundIcon(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND_ICON_SPRITE, x, y, ICON_SIZE, ICON_SIZE);
    }

    private void drawProgressIcon(GuiGraphics guiGraphics, int x, int y, float progressRatio) {
        int iconProgressHeight = Math.round(ICON_SIZE * progressRatio);
        
        if (iconProgressHeight <= 0) {
            return;
        }

        int verticalOffset = ICON_SIZE - iconProgressHeight;
        int screenYWithOffset = y + verticalOffset;

        guiGraphics.blitSprite(
            RenderPipelines.GUI_TEXTURED, 
            PROGRESS_ICON_SPRITE, 
            ICON_SIZE, ICON_SIZE,
            0, verticalOffset,
            x, screenYWithOffset,
            ICON_SIZE, iconProgressHeight
        );
    }
}
