package net.vaprant.firework_indicator.boost;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.RenderPipelines;

public final class BoostHudRenderer {
    private static final Identifier BACKGROUND_ICON_SPRITE = Identifier.fromNamespaceAndPath("firework_indicator", "hud/empty");
    private static final Identifier PROGRESS_ICON_SPRITE = Identifier.fromNamespaceAndPath("firework_indicator", "hud/full");
    
    private static final int ICON_SIZE = 16;
    private static final int CROSSHAIR_SPACING = 8;

    public void onRender(GuiGraphicsExtractor guiGraphicsExtractor) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }

        long currentWorldTick = minecraft.level.getGameTime();
        if (!BoostTracker.isBoostActive(currentWorldTick)) {
            return;
        }

        float progressRatio = BoostTracker.getProgressRatio(currentWorldTick);
        renderIndicator(guiGraphicsExtractor, progressRatio);
    }

    private void renderIndicator(GuiGraphicsExtractor guiGraphicsExtractor, float progressRatio) {
        int screenCenterX = guiGraphicsExtractor.guiWidth() / 2;
        int screenCenterY = guiGraphicsExtractor.guiHeight() / 2;

        int renderX = screenCenterX + CROSSHAIR_SPACING;
        int renderY = screenCenterY - (ICON_SIZE / 2);

        drawBackgroundIcon(guiGraphicsExtractor, renderX, renderY);
        drawProgressIcon(guiGraphicsExtractor, renderX, renderY, progressRatio);
    }

    private void drawBackgroundIcon(GuiGraphicsExtractor guiGraphicsExtractor, int x, int y) {
        guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND_ICON_SPRITE, x, y, ICON_SIZE, ICON_SIZE);
    }

    private void drawProgressIcon(GuiGraphicsExtractor guiGraphicsExtractor, int x, int y, float progressRatio) {
        int iconProgressHeight = Math.round(ICON_SIZE * progressRatio);
        
        if (iconProgressHeight <= 0) {
            return;
        }

        int verticalOffset = ICON_SIZE - iconProgressHeight;
        int screenYWithOffset = y + verticalOffset;

        guiGraphicsExtractor.blitSprite(
            RenderPipelines.GUI_TEXTURED, 
            PROGRESS_ICON_SPRITE, 
            ICON_SIZE, ICON_SIZE,
            0, verticalOffset,
            x, screenYWithOffset,
            ICON_SIZE, iconProgressHeight
        );
    }
}
